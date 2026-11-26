package victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import victoria.bakhaeva.pathfindermarket.R
import victoria.bakhaeva.pathfindermarket.domain.WeaponsAbilitiesInteractor
import victoria.bakhaeva.pathfindermarket.domain.WeaponsInteractor
import victoria.bakhaeva.pathfindermarket.presentation.UIState
import javax.inject.Inject

@HiltViewModel
internal class WeaponUpgradeViewModel @Inject constructor(
    private val getWeaponsInteractor: WeaponsInteractor,
    private val abilitiesInteractor: WeaponsAbilitiesInteractor,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<WeaponUpgradeState>>(UIState.Loading)
    val uiState: StateFlow<UIState<WeaponUpgradeState>> get() = _uiState

    init {
        val alias: String = checkNotNull(savedStateHandle["alias"])
        loadWeapon(alias)
        observeAbilityResult()
    }

    private fun observeAbilityResult() {
        viewModelScope.launch {
            savedStateHandle.getStateFlow<String?>(ABILITY_RESULT_KEY, null)
                .filterNotNull()
                .collect { abilityAlias ->
                    savedStateHandle.remove<String>(ABILITY_RESULT_KEY)
                    addAbility(abilityAlias)
                }
        }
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
            state.copy(isMasterwork = isMasterwork)
        }
    }

    private fun updateState(update: (WeaponUpgradeState) -> WeaponUpgradeState) {
        val data = (_uiState.value as? UIState.Success<WeaponUpgradeState>)?.data ?: return
        _uiState.value = UIState.Success(update(data))
    }

    fun addAbility(abilityAlias: String) {
        viewModelScope.launch {
            _uiState.first { it is UIState.Success }
            val ability = abilitiesInteractor.getAbility(abilityAlias) ?: return@launch
            updateState { state ->
                if (state.abilities.none { it.alias == abilityAlias }) {
                    state.copy(abilities = state.abilities + ability)
                } else {
                    state
                }
            }
        }
    }

    fun onImprovementClicked(improvements: Int) {
        updateState { it.copy(improvements = improvements) }
    }

    companion object {
        const val ABILITY_RESULT_KEY = "ability_result_key"
    }
}
