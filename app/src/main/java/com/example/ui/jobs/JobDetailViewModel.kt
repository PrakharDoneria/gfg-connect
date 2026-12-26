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

data class JobDetailUiState(
    val post: CommunityPost? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class JobDetailViewModel(
    private val postId: Long,
    private val repository: GfgRepository,
    initialPost: CommunityPost? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        JobDetailUiState(
            post = initialPost ?: repository.getCachedPost(postId),
            isLoading = (initialPost ?: repository.getCachedPost(postId))?.jobDetails == null,
        )
    )
    val uiState: StateFlow<JobDetailUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.post?.jobDetails == null) {
            fetchJobDetails()
        }
    }

    fun fetchJobDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.findJobPostById(postId)
                .onSuccess { found ->
                    if (found != null) {
                        _uiState.update { it.copy(post = found, isLoading = false, error = null) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = if (it.post == null) "This job posting may have expired or been removed." else null,
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = if (it.post == null) err.localizedMessage ?: "Couldn't load job details." else null,
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(
            postId: Long,
            repository: GfgRepository,
            initialPost: CommunityPost? = null,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return JobDetailViewModel(postId, repository, initialPost) as T
            }
        }
    }
}
