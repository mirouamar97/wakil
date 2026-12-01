package app.wakil.agent.ui.jobs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.wakil.agent.data.integrations.JobRadarOffer
import app.wakil.agent.data.integrations.JobRadarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class JobsUiState(
    val offers: List<JobRadarOffer> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

class JobsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = JobRadarRepository()
    private val _uiState = MutableStateFlow(JobsUiState(isLoading = true))
    val uiState: StateFlow<JobsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = repository.load()) {
                is JobRadarRepository.Result.Success ->
                    _uiState.value = JobsUiState(offers = result.offers)
                is JobRadarRepository.Result.Error ->
                    _uiState.value = JobsUiState(error = result.message)
            }
        }
    }
}
