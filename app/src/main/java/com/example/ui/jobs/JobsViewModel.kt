package com.example.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CommunityPost
import com.example.data.repository.GfgRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class JobFilter(val label: String) {
    ALL("All"),
    ONSITE("Onsite"),
    REMOTE("Remote"),
    HYBRID("Hybrid"),
    FRESHER("Fresher"),
    EXPERIENCED("Experienced"),
}

data class JobsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val loadMoreError: String? = null,
    val jobs: List<CommunityPost> = emptyList(),
    val totalCount: Int = 0,
    val nextPage: Int? = 1,
    val searchQuery: String = "",
    val selectedFilter: JobFilter = JobFilter.ALL,
) {
    val filteredJobs: List<CommunityPost>
        get() = jobs.filter { post ->
            val job = post.jobDetails ?: return@filter false
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                job.displayTitle.lowercase().contains(q) ||
                job.companyName.lowercase().contains(q) ||
                job.location.any { it.lowercase().contains(q) } ||
                job.skills.any { it.lowercase().contains(q) } ||
                post.title.lowercase().contains(q)

            val matchesFilter = when (selectedFilter) {
                JobFilter.ALL -> true
                JobFilter.ONSITE -> job.locationType.equals("Onsite", ignoreCase = true)
                JobFilter.REMOTE -> job.locationType.equals("Remote", ignoreCase = true)
                JobFilter.HYBRID -> job.locationType.equals("Hybrid", ignoreCase = true)
                JobFilter.FRESHER -> job.experienceLevel.orEmpty().contains("fresher", ignoreCase = true) ||
                    job.experienceLevel.orEmpty().contains("intern", ignoreCase = true) ||
                    job.experience.orEmpty().contains("0", ignoreCase = true)
                JobFilter.EXPERIENCED -> job.experienceLevel.orEmpty().contains("experience", ignoreCase = true)
            }
            matchesQuery && matchesFilter
        }
}

class JobsViewModel(
    private val repository: GfgRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobsUiState())
    val uiState: StateFlow<JobsUiState> = _uiState.asStateFlow()

    init {
        loadJobs(isRefresh = false)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: JobFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun refresh() = loadJobs(isRefresh = true)

    fun cacheJob(post: CommunityPost) {
        repository.cachePost(post)
    }

    fun getJobById(postId: Long): CommunityPost? =
        _uiState.value.jobs.firstOrNull { it.id == postId }
            ?: repository.getCachedPost(postId)

    fun loadJobs(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (isRefresh) it.copy(isRefreshing = true, error = null, loadMoreError = null)
                else it.copy(isLoading = it.jobs.isEmpty(), error = null, loadMoreError = null)
            }
            repository.fetchJobsFeed(page = 1)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            jobs = res.results
                                .filter { p -> p.jobDetails != null || p.postType == 7 }
                                .distinctBy { it.id },
                            totalCount = res.count ?: res.results.size,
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
                            error = err.localizedMessage ?: "Failed to load jobs.",
                        )
                    }
                }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        val page = state.nextPage ?: return
        if (state.isLoadingMore || state.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }
            repository.fetchJobsFeed(page = page)
                .onSuccess { res ->
                    val existing = _uiState.value.jobs.map { it.id }.toSet()
                    val fresh = res.results
                        .filter { p -> p.jobDetails != null || p.postType == 7 }
                        .distinctBy { it.id }
                        .filterNot { it.id in existing }
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            jobs = (it.jobs + fresh).distinctBy { p -> p.id },
                            totalCount = maxOf(it.totalCount, res.count ?: 0),
                            nextPage = if (!res.next.isNullOrBlank() && res.results.isNotEmpty()) page + 1 else null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            loadMoreError = err.localizedMessage ?: "Couldn't load more jobs.",
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(repository: GfgRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return JobsViewModel(repository) as T
                }
            }
    }
}
