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

private enum class FeedSource {
    TRENDING,
    OFFICIAL_GFG,
    DONE,
}

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val allPosts: List<CommunityPost> = emptyList(),
    val selectedFilter: FeedFilter = FeedFilter.ALL,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val nextPage: Int = 1,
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

    private var currentSource: FeedSource = FeedSource.TRENDING
    private val seenIds = HashSet<Long>()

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
        if (_uiState.value.filteredPosts.size < 6 && _uiState.value.hasMore && _uiState.value.loadMoreError == null) {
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

            // Load curated v2 feed + real paginated trending pages 1 & 2 concurrently
            val (v2Result, trend1Result, trend2Result) = coroutineScope {
                val v2Def = async { repository.fetchCommunityFeed() }
                val t1Def = async { repository.fetchTrendingFeed(page = 1) }
                val t2Def = async { repository.fetchTrendingFeed(page = 2) }
                Triple(v2Def.await(), t1Def.await(), t2Def.await())
            }

            val combined = LinkedHashMap<Long, CommunityPost>()
            val newSeenIds = HashSet<Long>()

            fun addUseful(posts: List<CommunityPost>?) {
                posts.orEmpty().forEach { post ->
                    newSeenIds.add(post.id)
                    if (PostQualityFilter.isUsefulPost(post) && !combined.containsKey(post.id)) {
                        combined[post.id] = post
                    }
                }
            }

            // Trending interview experiences first, then latest curated v2 posts
            val t1 = trend1Result.getOrNull()
            val t2 = trend2Result.getOrNull()
            addUseful(t1?.results)
            addUseful(v2Result.getOrNull()?.results)
            addUseful(t2?.results)

            if (combined.isNotEmpty()) {
                seenIds.clear()
                seenIds.addAll(newSeenIds)

                val lastTrend = t2 ?: t1
                val nextPage: Int
                val hasMore: Boolean
                when {
                    lastTrend == null -> {
                        currentSource = FeedSource.OFFICIAL_GFG
                        nextPage = 1
                        hasMore = true
                    }
                    !lastTrend.next.isNullOrBlank() -> {
                        currentSource = FeedSource.TRENDING
                        nextPage = if (t2 != null) 3 else 2
                        hasMore = true
                    }
                    else -> {
                        currentSource = FeedSource.OFFICIAL_GFG
                        nextPage = 1
                        hasMore = true
                    }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        allPosts = combined.values.toList(),
                        nextPage = nextPage,
                        hasMore = hasMore,
                        totalAvailableCount = maxOf(t1?.count ?: 0, t2?.count ?: 0, combined.size),
                        error = null,
                        loadMoreError = null,
                    )
                }
            } else {
                val err = trend1Result.exceptionOrNull()
                    ?: v2Result.exceptionOrNull()
                    ?: trend2Result.exceptionOrNull()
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

    fun loadMore(isManualRetry: Boolean = false) {
        val state = _uiState.value
        if (!state.hasMore || state.isLoadingMore || state.isLoading || currentSource == FeedSource.DONE) return
        if (!isManualRetry && state.loadMoreError != null) return

        val page = state.nextPage
        val source = currentSource

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }

            val result = when (source) {
                FeedSource.TRENDING -> repository.fetchTrendingFeed(page = page)
                FeedSource.OFFICIAL_GFG -> repository.fetchUserPosts(handle = "geeksforgeeks", page = page)
                FeedSource.DONE -> {
                    _uiState.update { it.copy(isLoadingMore = false, hasMore = false) }
                    return@launch
                }
            }

            result.onSuccess { res ->
                val rawIds = res.results.map { it.id }
                val unseenRawCount = rawIds.count { it !in seenIds }

                // Duplicate-page circuit breaker: if an endpoint stops advancing and repeats
                // the same page IDs, transition cleanly to the next source or end.
                val endpointExhausted = res.results.isEmpty() ||
                    res.next.isNullOrBlank() ||
                    unseenRawCount == 0

                val fresh = res.results
                    .distinctBy { it.id }
                    .filter { it.id !in seenIds }
                    .onEach { seenIds.add(it.id) }
                    .filter { PostQualityFilter.isUsefulPost(it) }

                val nextSource: FeedSource
                val nextPageNumber: Int
                val stillHasMore: Boolean
                if (endpointExhausted) {
                    if (source == FeedSource.TRENDING) {
                        nextSource = FeedSource.OFFICIAL_GFG
                        nextPageNumber = 1
                        stillHasMore = true
                    } else {
                        nextSource = FeedSource.DONE
                        nextPageNumber = page
                        stillHasMore = false
                    }
                } else {
                    nextSource = source
                    nextPageNumber = page + 1
                    stillHasMore = true
                }

                currentSource = nextSource
                val totalCount = if (source == FeedSource.TRENDING) {
                    maxOf(_uiState.value.totalAvailableCount, res.count ?: 0)
                } else {
                    _uiState.value.totalAvailableCount + fresh.size
                }

                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        allPosts = (it.allPosts + fresh).distinctBy { p -> p.id },
                        nextPage = nextPageNumber,
                        hasMore = stillHasMore,
                        totalAvailableCount = totalCount,
                        loadMoreError = null,
                    )
                }
            }.onFailure { err ->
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
