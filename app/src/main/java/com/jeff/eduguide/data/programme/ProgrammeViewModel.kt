package com.jeff.eduguide.data.programme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgrammeViewModel @Inject constructor(
    private val repository: ProgrammeRepository
) : ViewModel() {

    data class ProgrammeUiState(
        val isLoading: Boolean = false,
        val isSyncing: Boolean = false,
        val syncProgress: String = "",
        val programmes: List<Programme> = emptyList(),
        val trendingProgrammes: List<Programme> = emptyList(),
        val selectedProgramme: Programme? = null,
        val stats: Map<String, Any> = emptyMap(),
        val totalProgrammes: Int = 0,
        val totalInstitutions: Int = 0,
        val error: String? = null,
        val syncComplete: Boolean = false
    )

    private val _uiState = MutableStateFlow(ProgrammeUiState())
    val uiState: StateFlow<ProgrammeUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val filteredProgrammes: StateFlow<List<Programme>> = combine(
        _searchQuery.debounce(300),
        _selectedCategory
    ) { query, category -> query to category }
        .flatMapLatest { (query, category) ->
            repository.searchProgrammes(query, category).map { result ->
                when (result) {
                    is Result.Success -> result.data
                    else -> emptyList()
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedProgrammeResult = MutableStateFlow<Result<Programme>>(Result.Loading)
    val selectedProgramme: StateFlow<Result<Programme>> = _selectedProgrammeResult.asStateFlow()

    init {
        syncData()
        loadProgrammes()
        loadTrending()
        loadStats()
    }

    fun syncData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSyncing = true, syncProgress = "Syncing KUCCPS data...", error = null)
            }

            when (val result = repository.syncIfNeeded()) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            syncComplete = true,
                            syncProgress = "",
                            totalProgrammes = result.data
                        )
                    }
                    loadStats()
                }
                is Result.Error -> {
                    val hasCachedData = repository.getTotalCount() > 0
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            syncProgress = "",
                            syncComplete = hasCachedData,
                            error = if (hasCachedData) null else result.message
                        )
                    }
                }
                Result.Loading -> Unit
            }
        }
    }

    private fun loadProgrammes() {
        viewModelScope.launch {
            repository.getAllProgrammes().collect { result ->
                when (result) {
                    is Result.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Result.Success -> _uiState.update {
                        it.copy(isLoading = false, programmes = result.data, totalProgrammes = result.data.size)
                    }
                    is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    private fun loadTrending() {
        viewModelScope.launch {
            repository.getTrendingProgrammes().collect { result ->
                if (result is Result.Success) {
                    _uiState.update { it.copy(trendingProgrammes = result.data) }
                }
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            val totalProgrammes = repository.getTotalCount()
            val totalInstitutions = repository.getInstitutionCount()
            _uiState.update {
                it.copy(
                    totalProgrammes = totalProgrammes,
                    totalInstitutions = totalInstitutions,
                    stats = mapOf(
                        "totalProgrammes" to totalProgrammes,
                        "totalInstitutions" to totalInstitutions
                    )
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun getProgrammeById(id: String) = flowOf(_uiState.value.programmes.find { it.id == id })

    fun loadProgrammeDetail(id: String) {
        viewModelScope.launch {
            _selectedProgrammeResult.value = Result.Loading
            when (val result = repository.getProgrammeById(id)) {
                is Result.Success -> {
                    _selectedProgrammeResult.value = result
                    _uiState.update { it.copy(selectedProgramme = result.data) }
                }
                is Result.Error -> {
                    _selectedProgrammeResult.value = result
                    _uiState.update { it.copy(error = result.message) }
                }
                Result.Loading -> Unit
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
