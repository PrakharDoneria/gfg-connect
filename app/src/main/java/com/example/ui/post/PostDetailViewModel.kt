package com.example.ui.post

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesStore
import com.example.data.model.BookmarkPost
import com.example.data.model.CommunityPost
import com.example.data.model.PostComment
import com.example.data.repository.GfgRepository
import com.example.util.HtmlUtils
import com.example.util.MediaSaver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostDetailUiState(
    val post: CommunityPost? = null,
    val isLoadingComments: Boolean = true,
    val comments: List<PostComment> = emptyList(),
    val commentsError: String? = null,
    val localSaveMessage: String? = null,
)

class PostDetailViewModel(
    private val postId: Long,
    private val repository: GfgRepository,
    private val preferencesStore: PreferencesStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostDetailUiState(post = repository.getCachedPost(postId)))
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    val isBookmarked: StateFlow<Boolean> = preferencesStore.bookmarkedPostsFlow
        .map { list -> list.any { it.id == postId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        loadComments()
        if (_uiState.value.post == null) {
            viewModelScope.launch {
                // First try offline saved snapshot
                val saved = preferencesStore.bookmarkedPostsFlow.first().firstOrNull { it.id == postId }
                if (saved != null) {
                    val restored = saved.toCommunityPost()
                    repository.cachePost(restored)
                    _uiState.update { it.copy(post = restored) }
                } else {
                    repository.fetchCommunityFeed().onSuccess { res ->
                        res.results.firstOrNull { it.id == postId }?.let { found ->
                            _uiState.update { it.copy(post = found) }
                        }
                    }
                }
            }
        }
    }

    fun loadComments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingComments = true, commentsError = null) }
            repository.fetchPostComments(postId)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoadingComments = false, comments = list) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingComments = false,
                            commentsError = err.localizedMessage ?: "Couldn't load comments.",
                        )
                    }
                }
        }
    }

    fun toggleBookmark() {
        val post = _uiState.value.post ?: return
        viewModelScope.launch {
            val excerpt = HtmlUtils.htmlToPlainText(post.postExcerpt ?: post.content).take(200)
            preferencesStore.toggleBookmarkPost(BookmarkPost.fromPost(post, excerpt))
        }
    }

    fun saveOfflineCopy(context: Context, onResult: (String) -> Unit) {
        val post = _uiState.value.post ?: return
        viewModelScope.launch {
            // Also persist inside DataStore bookmarks so it appears in Saved tab
            val excerpt = HtmlUtils.htmlToPlainText(post.postExcerpt ?: post.content).take(200)
            val existing = preferencesStore.bookmarkedPostsFlow.first().any { it.id == post.id }
            if (!existing) {
                preferencesStore.toggleBookmarkPost(BookmarkPost.fromPost(post, excerpt))
            }
            MediaSaver.savePostLocallyAsText(
                context = context,
                postId = post.id,
                title = post.title,
                author = post.authorName,
                url = post.shareUrl,
                htmlBody = post.content.ifBlank { post.postExcerpt.orEmpty() },
            ).onSuccess { file ->
                onResult("Saved locally (${file.name})")
            }.onFailure {
                onResult("Saved to bookmarks")
            }
        }
    }

    companion object {
        fun factory(
            postId: Long,
            repository: GfgRepository,
            store: PreferencesStore,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PostDetailViewModel(postId, repository, store) as T
            }
        }
    }
}
