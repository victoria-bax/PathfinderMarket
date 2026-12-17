package victoria.bakhaeva.pathfindermarket.presentation.weaponslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import victoria.bakhaeva.pathfindermarket.R
import victoria.bakhaeva.pathfindermarket.domain.WeaponsInteractor
import victoria.bakhaeva.pathfindermarket.presentation.UIState
import victoria.bakhaeva.pathfindermarket.presentation.mapper.WeaponUiStateMapper
import victoria.bakhaeva.pathfindermarket.presentation.model.WeaponListUiState
import victoria.bakhaeva.pathfindermarket.domain.model.Order

internal class WeaponsViewModel(
    private val interactor: WeaponsInteractor,
    private val mapper: WeaponUiStateMapper,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<WeaponListUiState>>(UIState.Loading)
    val uiState: StateFlow<UIState<WeaponListUiState>> get() = _uiState

    init {
        loadWeapons()
    }

    private fun loadWeapons() {
        viewModelScope.launch {
            _uiState.value = UIState.Loading
            try {
                val savedFilters = interactor.loadFilters()
                val weaponList = interactor.getWeapons() ?: emptyList()
                val base = mapper.map(weaponList)
                _uiState.value = UIState.Success(
                    if (savedFilters.isEmpty()) base
                    else base.withFilters(savedFilters)
                )
            } catch (e: Exception) {
                Timber.e(e)
                _uiState.value = UIState.Error(R.string.error_generic)
            }
        }
    }

    fun onSortSelected(sort: Order) {
        val data = (_uiState.value as? UIState.Success<WeaponListUiState>)?.data ?: return
        _uiState.value = UIState.Success(data.copy(sort = data.sort.copy(selected = sort)))
        viewModelScope.launch { reapplyCurrentFilters() }
    }

    fun onSearch(searchQuery: String) {
        if (searchQuery.isEmpty()) {
            viewModelScope.launch { reapplyCurrentFilters() }
            return
        }
        viewModelScope.launch {
            val data = (_uiState.value as? UIState.Success<WeaponListUiState>)?.data ?: return@launch
            val results = interactor.searchWeapons(searchQuery, data.sort.selected)
            updateWeapons { it.copy(weapons = with(mapper) { results.toUiStates() }) }
        }
    }

    fun onFilterApplied(selectedAliases: List<String>) {
        val data = (_uiState.value as? UIState.Success<WeaponListUiState>)?.data ?: return
        _uiState.value = UIState.Loading
        viewModelScope.launch {
            try {
                interactor.saveFilters(selectedAliases)
                _uiState.value = UIState.Success(data.withFilters(selectedAliases))
            } catch (e: Exception) {
                Timber.e(e)
                _uiState.value = UIState.Error(R.string.error_generic)
            }
        }
    }

    private suspend fun reapplyCurrentFilters() {
        val data = (_uiState.value as? UIState.Success<WeaponListUiState>)?.data ?: return
        _uiState.value = UIState.Success(data.withFilters(data.filterState.selectedFilters))
    }

    private suspend fun WeaponListUiState.withFilters(selectedAliases: List<String>): WeaponListUiState {
        val filtered = interactor.filterWeapons(filterState.allFilters, selectedAliases, sort.selected)
        return copy(
            weapons = with(mapper) { filtered.toUiStates() },
            filterState = filterState.copy(selectedFilters = selectedAliases),
        )
    }

    private fun updateWeapons(update: (WeaponListUiState) -> WeaponListUiState) {
        val data = (_uiState.value as? UIState.Success<WeaponListUiState>)?.data ?: return
        _uiState.value = UIState.Success(update(data))
    }
}
