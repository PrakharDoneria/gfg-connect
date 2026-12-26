package com.example.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesStore
import com.example.data.model.BookmarkMentor
import com.example.data.model.BookmarkPost
import com.example.data.model.CommunityPost
import com.example.data.model.PostUserDetails
import com.example.data.model.SolvedProblemsSummary
import com.example.data.model.SubmissionsHeatmapData
import com.example.data.model.UserArticle
import com.example.data.repository.GfgRepository
import com.example.util.HtmlUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class UserProfileUiState(
    val handle: String = "",
    val profileHeader: PostUserDetails? = null,
    val isRefreshing: Boolean = false,
    // API #4: Posts
    val isLoadingPosts: Boolean = true,
    val isLoadingMorePosts: Boolean = false,
    val postsError: String? = null,
    val posts: List<CommunityPost> = emptyList(),
    val postsTotalCount: Int = 0,
    val postsNextPage: Int? = null,
    // API #5: Articles
    val isLoadingArticles: Boolean = true,
    val articlesError: String? = null,
    val articles: List<UserArticle> = emptyList(),
    val articlesTotalCount: Int = 0,
    // API #6: Solved Problems
    val isLoadingProblems: Boolean = true,
    val problemsError: String? = null,
    val solvedSummary: SolvedProblemsSummary? = null,
    val selectedDifficultyFilter: String = "All",
    // API #7: Submissions Heatmap
    val selectedYear: String = Calendar.getInstance().get(Calendar.YEAR).toString(),
    val selectedMonth: String = "",
    val availableYears: List<String> = buildYearsList(),
    val isLoadingHeatmap: Boolean = true,
    val heatmap: SubmissionsHeatmapData? = null,
)

private fun buildYearsList(): List<String> {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    return (0..4).map { (currentYear - it).toString() }
}

class UserProfileViewModel(
    private val fixedHandle: String?,
    private val repository: GfgRepository,
    private val preferencesStore: PreferencesStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileUiState(handle = fixedHandle.orEmpty()))
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()

    val bookmarkedPosts: StateFlow<List<BookmarkPost>> = preferencesStore.bookmarkedPostsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarkedMentors: StateFlow<List<BookmarkMentor>> = preferencesStore.bookmarkedMentorsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarkedPostIds: StateFlow<Set<Long>> = bookmarkedPosts
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        if (fixedHandle != null) {
            loadAllForHandle(fixedHandle.trim().removePrefix("@"))
        } else {
            viewModelScope.launch {
                preferencesStore.savedHandleFlow
                    .distinctUntilChanged()
                    .collect { savedHandle ->
                        loadAllForHandle(savedHandle)
                    }
            }
        }
    }

    fun updateSavedHandle(newHandle: String) {
        val clean = newHandle.trim().removePrefix("@")
        if (clean.isBlank()) return
        viewModelScope.launch {
            preferencesStore.saveHandle(clean)
        }
    }

    fun refresh() {
        val h = _uiState.value.handle
        if (h.isNotBlank()) loadAllForHandle(h, isRefresh = true)
    }

    fun selectDifficultyFilter(diff: String) {
        _uiState.update { it.copy(selectedDifficultyFilter = diff) }
    }

    fun selectYear(year: String) {
        val h = _uiState.value.handle
        _uiState.update { it.copy(selectedYear = year, selectedMonth = "") }
        if (h.isNotBlank()) loadHeatmap(h, year, "")
    }

    fun selectMonth(month: String) {
        val h = _uiState.value.handle
        val year = _uiState.value.selectedYear
        _uiState.update { it.copy(selectedMonth = month) }
        if (h.isNotBlank()) loadHeatmap(h, year, month)
    }

    private fun loadAllForHandle(handle: String, isRefresh: Boolean = false) {
        val clean = handle.trim().removePrefix("@")
        if (clean.isBlank()) return
        val currentYear = _uiState.value.selectedYear
        val currentMonth = if (isRefresh) _uiState.value.selectedMonth else ""

        _uiState.update {
            it.copy(
                handle = clean,
                profileHeader = if (it.handle.equals(clean, ignoreCase = true)) it.profileHeader else null,
                isRefreshing = isRefresh,
                isLoadingPosts = !isRefresh,
                postsError = null,
                isLoadingArticles = !isRefresh,
                articlesError = null,
                isLoadingProblems = !isRefresh,
                problemsError = null,
                isLoadingHeatmap = true,
                selectedMonth = currentMonth,
            )
        }

        // Parallel loads for APIs #4, #5, #6, #7
        loadUserPosts(clean, page = 1, append = false)
        loadUserArticles(clean)
        loadSolvedProblems(clean)
        loadHeatmap(clean, currentYear, currentMonth)
    }

    private fun loadUserPosts(handle: String, page: Int, append: Boolean) {
        viewModelScope.launch {
            if (append) _uiState.update { it.copy(isLoadingMorePosts = true) }
            repository.fetchUserPosts(handle, page = page)
                .onSuccess { res ->
                    _uiState.update { state ->
                        if (!state.handle.equals(handle, ignoreCase = true)) return@update state
                        val merged = if (append) {
                            val seen = state.posts.map { it.id }.toSet()
                            (state.posts + res.results.filterNot { it.id in seen }).distinctBy { it.id }
                        } else {
                            res.results.distinctBy { it.id }
                        }
                        val header = state.profileHeader ?: merged.firstOrNull { !it.isUserAnonymous }?.userDetails
                        state.copy(
                            isLoadingPosts = false,
                            isLoadingMorePosts = false,
                            isRefreshing = false,
                            posts = merged,
                            postsTotalCount = maxOf(res.count ?: merged.size, merged.size),
                            postsNextPage = if (!res.next.isNullOrBlank() && res.results.isNotEmpty()) page + 1 else null,
                            profileHeader = header,
                            postsError = null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        if (!it.handle.equals(handle, ignoreCase = true)) return@update it
                        it.copy(
                            isLoadingPosts = false,
                            isLoadingMorePosts = false,
                            isRefreshing = false,
                            postsError = err.localizedMessage ?: "Couldn't load posts.",
                        )
                    }
                }
        }
    }

    fun loadMorePosts() {
        val state = _uiState.value
        val next = state.postsNextPage ?: return
        if (state.isLoadingMorePosts || state.isLoadingPosts) return
        loadUserPosts(state.handle, page = next, append = true)
    }

    private fun loadUserArticles(handle: String) {
        viewModelScope.launch {
            repository.fetchUserArticles(handle, pageNum = 1, pageSize = 20)
                .onSuccess { res ->
                    _uiState.update {
                        if (!it.handle.equals(handle, ignoreCase = true)) return@update it
                        it.copy(
                            isLoadingArticles = false,
                            articles = res.data?.data.orEmpty(),
                            articlesTotalCount = res.data?.totalArticleCount ?: 0,
                            articlesError = null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        if (!it.handle.equals(handle, ignoreCase = true)) return@update it
                        it.copy(
                            isLoadingArticles = false,
                            articlesError = err.localizedMessage ?: "Couldn't load articles.",
                        )
                    }
                }
        }
    }

    private fun loadSolvedProblems(handle: String) {
        viewModelScope.launch {
            repository.fetchSolvedProblems(handle)
                .onSuccess { summary ->
                    _uiState.update {
                        if (!it.handle.equals(handle, ignoreCase = true)) return@update it
                        it.copy(
                            isLoadingProblems = false,
                            solvedSummary = summary,
                            problemsError = null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        if (!it.handle.equals(handle, ignoreCase = true)) return@update it
                        it.copy(
                            isLoadingProblems = false,
                            problemsError = err.localizedMessage ?: "Couldn't load solved problems.",
                        )
                    }
                }
        }
    }

    private fun loadHeatmap(handle: String, year: String, month: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHeatmap = true) }
            repository.fetchSubmissionsHeatmap(handle, year, month)
                .onSuccess { data ->
                    _uiState.update {
                        if (!it.handle.equals(handle, ignoreCase = true)) return@update it
                        it.copy(isLoadingHeatmap = false, heatmap = data)
                    }
                }
                .onFailure {
                    _uiState.update {
                        if (!it.handle.equals(handle, ignoreCase = true)) return@update it
                        it.copy(isLoadingHeatmap = false, heatmap = null)
                    }
                }
        }
    }

    fun cacheBookmarkPost(bookmark: BookmarkPost) {
        repository.cachePost(bookmark.toCommunityPost())
    }

    fun toggleBookmarkPost(post: CommunityPost) {
        viewModelScope.launch {
            val excerpt = HtmlUtils.htmlToPlainText(post.postExcerpt ?: post.content).take(200)
            preferencesStore.toggleBookmarkPost(BookmarkPost.fromPost(post, excerpt))
        }
    }

    fun removeBookmarkedPost(post: BookmarkPost) {
        viewModelScope.launch { preferencesStore.toggleBookmarkPost(post) }
    }

    fun removeBookmarkedMentor(mentor: BookmarkMentor) {
        viewModelScope.launch { preferencesStore.toggleBookmarkMentor(mentor) }
    }

    companion object {
        fun factory(
            fixedHandle: String?,
            repository: GfgRepository,
            store: PreferencesStore,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UserProfileViewModel(fixedHandle, repository, store) as T
            }
        }
    }
}
