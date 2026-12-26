package com.example.ui.mentor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesStore
import com.example.data.model.BookmarkMentor
import com.example.data.model.MentorProfile
import com.example.data.repository.GfgRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MentorDetailUiState(
    val mentor: MentorProfile? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class MentorDetailViewModel(
    private val handle: String,
    private val repository: GfgRepository,
    private val preferencesStore: PreferencesStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MentorDetailUiState(mentor = repository.getCachedMentor(handle))
    )
    val uiState: StateFlow<MentorDetailUiState> = _uiState.asStateFlow()

    val isBookmarked: StateFlow<Boolean> = preferencesStore.bookmarkedMentorsFlow
        .map { list -> list.any { it.handle.equals(handle, ignoreCase = true) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        if (_uiState.value.mentor == null) {
            fetchMentorFromExplore()
        }
    }

    private fun fetchMentorFromExplore() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.fetchMentors(page = 1)
                .onSuccess { res ->
                    val found = res.results.firstOrNull { it.handle.equals(handle, ignoreCase = true) }
                    _uiState.update {
                        it.copy(
                            mentor = found,
                            isLoading = false,
                            error = if (found == null) "Mentor details not found in feed." else null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, error = err.localizedMessage ?: "Failed to load mentor.")
                    }
                }
        }
    }

    fun toggleBookmark() {
        val mentor = _uiState.value.mentor ?: return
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
        fun factory(
            handle: String,
            repository: GfgRepository,
            store: PreferencesStore,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MentorDetailViewModel(handle, repository, store) as T
            }
        }
    }
}
