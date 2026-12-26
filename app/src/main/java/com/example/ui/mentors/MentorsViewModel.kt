package com.example.ui.mentors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesStore
import com.example.data.model.BookmarkMentor
import com.example.data.model.MentorProfile
import com.example.data.repository.GfgRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MentorsUiState(
    val isLoading: Boolean = true,
    val isSearching: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val mentors: List<MentorProfile> = emptyList(),
    val exploreCache: List<MentorProfile> = emptyList(),
    val totalCount: Int = 0,
    val exploreTotalCount: Int = 0,
    val nextPage: Int? = null,
    val searchQuery: String = "",
    val activeSearchQuery: String = "",
    val selectedExpertise: String? = null,
    val selectedOffering: String? = null,
) {
    val isSearchMode: Boolean get() = activeSearchQuery.isNotBlank()

    val availableExpertise: List<String>
        get() = mentors
            .flatMap { it.expertise }
            .map { it.name.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(10)
            .map { it.key }

    val availableOfferings: List<String>
        get() = mentors
            .flatMap { it.offering }
            .map { it.name.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key }

    val filteredMentors: List<MentorProfile>
        get() = mentors.filter { mentor ->
            val matchesExpertise = selectedExpertise == null ||
                mentor.expertise.any { it.name.equals(selectedExpertise, ignoreCase = true) }

            val matchesOffering = selectedOffering == null ||
                mentor.offering.any { it.name.equals(selectedOffering, ignoreCase = true) }

            matchesExpertise && matchesOffering
        }
}

class MentorsViewModel(
    private val repository: GfgRepository,
    private val preferencesStore: PreferencesStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MentorsUiState())
    val uiState: StateFlow<MentorsUiState> = _uiState.asStateFlow()

    val bookmarkedHandles: StateFlow<Set<String>> = preferencesStore.bookmarkedMentorsFlow
        .map { list -> list.map { it.handle.lowercase() }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private var searchJob: Job? = null

    init {
        loadMentors(isRefresh = false)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            // Restore explore feed immediately
            _uiState.update { state ->
                state.copy(
                    isSearching = false,
                    activeSearchQuery = "",
                    mentors = state.exploreCache.ifEmpty { state.mentors },
                    totalCount = if (state.exploreTotalCount > 0) state.exploreTotalCount else state.totalCount,
                    nextPage = if (state.exploreCache.isNotEmpty()) 2 else state.nextPage,
                    error = null,
                )
            }
            if (_uiState.value.exploreCache.isEmpty()) {
                loadMentors(isRefresh = false)
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(350L)
            executeSearch(trimmed, page = 1, append = false)
        }
    }

    private suspend fun executeSearch(query: String, page: Int, append: Boolean) {
        _uiState.update {
            if (append) it.copy(isLoadingMore = true, error = null)
            else it.copy(isSearching = true, activeSearchQuery = query, error = null)
        }
        repository.searchMentors(query = query, page = page)
            .onSuccess { res ->
                _uiState.update { state ->
                    if (state.activeSearchQuery != query) return@update state
                    val list = if (append) {
                        val seen = state.mentors.map { it.handle.lowercase() }.toSet()
                        (state.mentors + res.results.filterNot { it.handle.lowercase() in seen })
                            .distinctBy { it.handle.lowercase() }
                    } else {
                        res.results.distinctBy { it.handle.lowercase() }
                    }
                    state.copy(
                        isSearching = false,
                        isLoadingMore = false,
                        isRefreshing = false,
                        mentors = list,
                        totalCount = res.count,
                        nextPage = if (!res.next.isNullOrBlank()) page + 1 else null,
                        error = null,
                    )
                }
            }
            .onFailure { err ->
                _uiState.update { state ->
                    if (state.activeSearchQuery != query) return@update state
                    state.copy(
                        isSearching = false,
                        isLoadingMore = false,
                        isRefreshing = false,
                        error = err.localizedMessage ?: "Search failed.",
                    )
                }
            }
    }

    fun toggleExpertise(tag: String) {
        _uiState.update { it.copy(selectedExpertise = if (it.selectedExpertise == tag) null else tag) }
    }

    fun toggleOffering(tag: String) {
        _uiState.update { it.copy(selectedOffering = if (it.selectedOffering == tag) null else tag) }
    }

    fun clearFilters() {
        searchJob?.cancel()
        _uiState.update { state ->
            state.copy(
                searchQuery = "",
                activeSearchQuery = "",
                selectedExpertise = null,
                selectedOffering = null,
                isSearching = false,
                mentors = state.exploreCache.ifEmpty { state.mentors },
                totalCount = if (state.exploreTotalCount > 0) state.exploreTotalCount else state.totalCount,
                nextPage = if (state.exploreCache.isNotEmpty()) 2 else state.nextPage,
                error = null,
            )
        }
    }

    fun refresh() {
        val activeQ = _uiState.value.activeSearchQuery
        if (activeQ.isNotBlank()) {
            viewModelScope.launch {
                _uiState.update { it.copy(isRefreshing = true) }
                executeSearch(activeQ, page = 1, append = false)
            }
        } else {
            loadMentors(isRefresh = true)
        }
    }

    fun loadMentors(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (isRefresh) it.copy(isRefreshing = true, error = null)
                else it.copy(isLoading = it.mentors.isEmpty(), error = null)
            }
            repository.fetchMentors(page = 1)
                .onSuccess { res ->
                    val uniqueInitial = res.results.distinctBy { it.handle.lowercase() }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            mentors = uniqueInitial,
                            exploreCache = uniqueInitial,
                            totalCount = res.count,
                            exploreTotalCount = res.count,
                            nextPage = if (!res.next.isNullOrBlank()) 2 else null,
                            error = null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = err.localizedMessage ?: "Failed to load mentors.",
                        )
                    }
                }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        val page = state.nextPage ?: return
        if (state.isLoadingMore || state.isLoading || state.isSearching) return
        if (state.isSearchMode) {
            viewModelScope.launch {
                executeSearch(state.activeSearchQuery, page = page, append = true)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            repository.fetchMentors(page = page)
                .onSuccess { res ->
                    val existing = _uiState.value.mentors.map { it.handle.lowercase() }.toSet()
                    val fresh = res.results
                        .distinctBy { it.handle.lowercase() }
                        .filterNot { it.handle.lowercase() in existing }
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            mentors = (it.mentors + fresh).distinctBy { m -> m.handle.lowercase() },
                            exploreCache = (it.exploreCache + fresh).distinctBy { m -> m.handle.lowercase() },
                            totalCount = maxOf(it.totalCount, res.count),
                            exploreTotalCount = maxOf(it.exploreTotalCount, res.count),
                            nextPage = if (!res.next.isNullOrBlank() && fresh.isNotEmpty()) page + 1 else null,
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoadingMore = false) }
                }
        }
    }

    fun toggleBookmark(mentor: MentorProfile) {
        viewModelScope.launch {
            preferencesStore.toggleBookmarkMentor(
                BookmarkMentor(
                    handle = mentor.handle,
                    name = mentor.name,
                    headline = mentor.headline.orEmpty(),
                    profileImageUrl = mentor.profileImageUrl,
                    rating = mentor.rating,
                    priceDisplay = mentor.formattedInrPrice,
                    isVerified = mentor.isVerified,
                )
            )
        }
    }

    companion object {
        fun factory(repository: GfgRepository, store: PreferencesStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MentorsViewModel(repository, store) as T
                }
            }
    }
}
