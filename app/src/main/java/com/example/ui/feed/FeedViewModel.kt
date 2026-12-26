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
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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
        // Ensure filtered views have plenty of posts ahead of scrolling
        if (_uiState.value.filteredPosts.size < 10 && _uiState.value.hasMore) {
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
            // Fetch curated v2 feed + paginated v1 pages 1 & 2 concurrently for a rich, fast start
            val (v2Result, v1Page1Result, v1Page2Result) = coroutineScope {
                val v2Def = async { repository.fetchCommunityFeed() }
                val p1Def = async { repository.fetchPaginatedFeed(page = 1) }
                val p2Def = async { repository.fetchPaginatedFeed(page = 2) }
                Triple(v2Def.await(), p1Def.await(), p2Def.await())
            }

            val combined = LinkedHashMap<Long, CommunityPost>()
            v2Result.getOrNull()?.results
                ?.filter { PostQualityFilter.isUsefulPost(it) }
                ?.forEach { combined[it.id] = it }

            val p1Data = v1Page1Result.getOrNull()
            p1Data?.results
                ?.filter { PostQualityFilter.isUsefulPost(it) }
                ?.forEach { post -> combined.putIfAbsent(post.id, post) }

            val p2Data = v1Page2Result.getOrNull()
            p2Data?.results
                ?.filter { PostQualityFilter.isUsefulPost(it) }
                ?.forEach { post -> combined.putIfAbsent(post.id, post) }

            val lastPageData = p2Data ?: p1Data
            val nextPage = if (p2Data != null) 3 else 2

            if (combined.isNotEmpty()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        allPosts = combined.values.toList(),
                        nextPaginatedPage = nextPage,
                        hasMore = lastPageData == null || !lastPageData.next.isNullOrBlank() || lastPageData.results.isNotEmpty(),
                        totalAvailableCount = maxOf(p1Data?.count ?: 0, p2Data?.count ?: 0, combined.size),
                        error = null,
                    )
                }
            } else {
                val err = v2Result.exceptionOrNull()
                    ?: v1Page1Result.exceptionOrNull()
                    ?: v1Page2Result.exceptionOrNull()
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
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }

            var currentPage = state.nextPaginatedPage
            var hasMore = true
            var totalCount = state.totalAvailableCount
            val existingIds = state.allPosts.mapTo(HashSet()) { it.id }
            val collected = ArrayList<CommunityPost>()
            var lastError: Throwable? = null

            // Fetch ahead up to 3 pages (or until we gather >= 8 quality posts) so spam-heavy
            // pages never stall scrolling or force repeated manual "Load more" taps.
            val maxPagesPerBatch = 3
            val targetFreshPosts = 8
            var fetchedPages = 0

            while (hasMore && fetchedPages < maxPagesPerBatch && collected.size < targetFreshPosts) {
                val result = repository.fetchPaginatedFeed(page = currentPage)
                val res = result.getOrNull()
                if (res == null) {
                    lastError = result.exceptionOrNull()
                    break
                }
                fetchedPages++
                totalCount = maxOf(totalCount, res.count ?: 0)
                val fresh = res.results
                    .distinctBy { it.id }
                    .filter { it.id !in existingIds && PostQualityFilter.isUsefulPost(it) }
                fresh.forEach {
                    existingIds.add(it.id)
                    collected.add(it)
                }
                currentPage++
                hasMore = !res.next.isNullOrBlank() && res.results.isNotEmpty()
            }

            if (collected.isNotEmpty() || fetchedPages > 0) {
                _uiState.update {
                    val updatedAll = (it.allPosts + collected).distinctBy { p -> p.id }
                    it.copy(
                        isLoadingMore = false,
                        allPosts = updatedAll,
                        nextPaginatedPage = currentPage,
                        hasMore = hasMore,
                        totalAvailableCount = maxOf(it.totalAvailableCount, totalCount),
                        loadMoreError = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        loadMoreError = lastError?.localizedMessage ?: "Could not load more posts.",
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
