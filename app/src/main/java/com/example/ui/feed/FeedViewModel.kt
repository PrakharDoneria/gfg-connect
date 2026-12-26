package com.example.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesStore
import com.example.data.model.BookmarkPost
import com.example.data.model.CommunityPost
import com.example.data.model.FeedFilter
import com.example.data.repository.GfgRepository
import com.example.util.HtmlUtils
import com.example.util.PostQualityFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val allPosts: List<CommunityPost> = emptyList(),
    val selectedFilter: FeedFilter = FeedFilter.ALL,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val nextPaginatedPage: Int = 1,
    val loadMoreError: String? = null,
    val totalAvailableCount: Int = 0,
) {
    val filteredPosts: List<CommunityPost>
        get() = when (selectedFilter) {
            FeedFilter.ALL -> allPosts
            FeedFilter.INTERVIEWS -> allPosts.filter { it.isInterviewExperience }
            FeedFilter.COMMUNITY -> allPosts.filterNot { it.isInterviewExperience }
        }
}

class FeedViewModel(
    private val repository: GfgRepository,
    private val preferencesStore: PreferencesStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    val bookmarkedPostIds: StateFlow<Set<Long>> = preferencesStore.bookmarkedPostsFlow
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val filteredCountByTab: StateFlow<Map<FeedFilter, Int>> = _uiState
        .map { state ->
            mapOf(
                FeedFilter.ALL to state.allPosts.size,
                FeedFilter.INTERVIEWS to state.allPosts.count { it.isInterviewExperience },
                FeedFilter.COMMUNITY to state.allPosts.count { !it.isInterviewExperience },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    init {
        loadFeed(isRefresh = false)
    }

    fun selectFilter(filter: FeedFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        // Ensure filtered views have plenty of posts by fetching another page if sparse
        if (_uiState.value.filteredPosts.size < 6 && _uiState.value.hasMore) {
            loadMore()
        }
    }

    fun refresh() {
        loadFeed(isRefresh = true)
    }

    fun loadFeed(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (isRefresh) it.copy(isRefreshing = true, error = null, loadMoreError = null)
                else it.copy(isLoading = it.allPosts.isEmpty(), error = null, loadMoreError = null)
            }
            // Load curated v2 feed first, then chain v1 paginated feed (150k+ posts) seamlessly
            val v2Result = repository.fetchCommunityFeed()
            val v1Result = repository.fetchPaginatedFeed(page = 1)

            val combined = LinkedHashMap<Long, CommunityPost>()
            v2Result.getOrNull()?.results
                ?.filter { PostQualityFilter.isUsefulPost(it) }
                ?.forEach { combined[it.id] = it }
            val v1Data = v1Result.getOrNull()
            v1Data?.results
                ?.filter { PostQualityFilter.isUsefulPost(it) }
                ?.forEach { post ->
                    if (!combined.containsKey(post.id)) {
                        combined[post.id] = post
                    }
                }

            if (combined.isNotEmpty()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        allPosts = combined.values.toList(),
                        nextPaginatedPage = 2,
                        hasMore = v1Data == null || !v1Data.next.isNullOrBlank() || v1Data.results.isNotEmpty(),
                        totalAvailableCount = v1Data?.count ?: combined.size,
                        error = null,
                    )
                }
            } else {
                val err = v2Result.exceptionOrNull() ?: v1Result.exceptionOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = err?.localizedMessage ?: "Failed to load community feed.",
                    )
                }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (!state.hasMore || state.isLoadingMore || state.isLoading) return
        val page = state.nextPaginatedPage
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }
            repository.fetchPaginatedFeed(page = page)
                .onSuccess { res ->
                    val existingIds = _uiState.value.allPosts.map { it.id }.toSet()
                    val fresh = res.results
                        .distinctBy { it.id }
                        .filter { it.id !in existingIds && PostQualityFilter.isUsefulPost(it) }
                    val updatedAll = (_uiState.value.allPosts + fresh).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            allPosts = updatedAll,
                            nextPaginatedPage = page + 1,
                            hasMore = !res.next.isNullOrBlank() || res.results.isNotEmpty(),
                            totalAvailableCount = maxOf(it.totalAvailableCount, res.count ?: 0),
                            loadMoreError = null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            loadMoreError = err.localizedMessage ?: "Could not load more posts.",
                        )
                    }
                }
        }
    }

    fun toggleBookmark(post: CommunityPost) {
        viewModelScope.launch {
            val excerpt = HtmlUtils.htmlToPlainText(post.postExcerpt ?: post.content).take(200)
            preferencesStore.toggleBookmarkPost(BookmarkPost.fromPost(post, excerpt))
        }
    }

    companion object {
        fun factory(repository: GfgRepository, store: PreferencesStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FeedViewModel(repository, store) as T
                }
            }
    }
}
