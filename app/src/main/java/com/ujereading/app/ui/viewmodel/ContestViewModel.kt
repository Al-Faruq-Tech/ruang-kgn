package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.network.ContestDetail
import com.ujereading.app.data.network.ContestItem
import com.ujereading.app.data.network.MySubmission
import com.ujereading.app.data.repository.ContestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContestListState(
    val contests: List<ContestItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ContestDetailState(
    val contest: ContestDetail? = null,
    val mySubmission: MySubmission? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val submitSuccess: Boolean = false
)

@HiltViewModel
class ContestViewModel @Inject constructor(
    private val contestRepository: ContestRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(ContestListState())
    val listState: StateFlow<ContestListState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(ContestDetailState())
    val detailState: StateFlow<ContestDetailState> = _detailState.asStateFlow()

    fun loadContests() {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, error = null)
            contestRepository.getContests()
                .onSuccess { contests ->
                    _listState.value = _listState.value.copy(
                        contests = contests,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
        }
    }

    fun loadContestDetail(contestId: Int) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isLoading = true, error = null)
            
            // Load contest detail and submission in parallel
            val contestResult = contestRepository.getContest(contestId)
            val submissionResult = contestRepository.getMySubmission(contestId)

            contestResult.onSuccess { contest ->
                _detailState.value = _detailState.value.copy(
                    contest = contest,
                    isLoading = false
                )
            }.onFailure { e ->
                _detailState.value = _detailState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }

            submissionResult.onSuccess { submission ->
                _detailState.value = _detailState.value.copy(mySubmission = submission)
            }
        }
    }

    fun submitEntry(contestId: Int, bookId: Int) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isSubmitting = true, error = null)
            contestRepository.submitEntry(contestId, bookId)
                .onSuccess { response ->
                    _detailState.value = _detailState.value.copy(
                        isSubmitting = false,
                        submitSuccess = true
                    )
                    // Reload to get updated submission
                    loadContestDetail(contestId)
                }
                .onFailure { e ->
                    _detailState.value = _detailState.value.copy(
                        isSubmitting = false,
                        error = e.message
                    )
                }
        }
    }

    fun clearSubmitSuccess() {
        _detailState.value = _detailState.value.copy(submitSuccess = false)
    }

    fun clearError() {
        _detailState.value = _detailState.value.copy(error = null)
        _listState.value = _listState.value.copy(error = null)
    }
}
