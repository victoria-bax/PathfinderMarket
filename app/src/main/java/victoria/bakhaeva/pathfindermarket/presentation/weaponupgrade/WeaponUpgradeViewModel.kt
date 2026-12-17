package victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import victoria.bakhaeva.pathfindermarket.R
import victoria.bakhaeva.pathfindermarket.domain.WeaponsInteractor
import victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility
import victoria.bakhaeva.pathfindermarket.domain.model.supports
import victoria.bakhaeva.pathfindermarket.presentation.UIState

internal class WeaponUpgradeViewModel(
    private val getWeaponsInteractor: WeaponsInteractor,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<WeaponUpgradeState>>(UIState.Loading)
    val uiState: StateFlow<UIState<WeaponUpgradeState>> get() = _uiState

    init {
        val alias: String = checkNotNull(savedStateHandle["alias"])
        loadWeapon(alias)
    }

    private fun loadWeapon(alias: String) {
        viewModelScope.launch {
            _uiState.value = UIState.Loading
            try {
                getWeaponsInteractor.getWeapon(alias)?.let { weapon ->
                    _uiState.value = UIState.Success(
                        WeaponUpgradeState(
                            weapon = weapon,
                            isMasterwork = false,
                            abilities = emptyList(),
                            improvements = 0
                        )
                    )
                } ?: run {
                    _uiState.value = UIState.Error(R.string.error_weapon_not_found)
                }
            } catch (e: Exception) {
                Timber.e(e)
                _uiState.value = UIState.Error(R.string.error_generic)
            }
        }
    }

    fun onMasterworkChange(isMasterwork: Boolean) {
        updateState { state ->
            if (isMasterwork) state.copy(isMasterwork = true)
            else state.copy(isMasterwork = false, improvements = 0, abilities = emptyList())
        }
    }

    private fun updateState(update: (WeaponUpgradeState) -> WeaponUpgradeState) {
        _uiState.update { state ->
            if (state is UIState.Success) UIState.Success(update(state.data)) else state
        }
    }

    fun addAbility(ability: WeaponAbility) {
        updateState { state ->
            if (state.canAddAbility(ability)) state.copy(abilities = state.abilities + ability)
            else state
        }
    }

    fun removeAbility(ability: WeaponAbility) {
        updateState { state ->
            val remaining = state.abilities.filterNot { it.alias == ability.alias }
            state.copy(abilities = remaining.filter { state.weapon.supports(it, remaining) })
        }
    }

    fun onImprovementClicked(improvements: Int) {
        updateState { state ->
            when {
                improvements == 0 -> state.copy(improvements = 0, abilities = emptyList())
                state.isMasterwork && improvements in state.availableEnhancements() ->
                    state.copy(improvements = improvements)
                else -> state
            }
        }
    }
}
