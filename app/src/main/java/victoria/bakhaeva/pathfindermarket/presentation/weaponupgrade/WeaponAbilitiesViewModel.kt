package victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import victoria.bakhaeva.pathfindermarket.R
import victoria.bakhaeva.pathfindermarket.domain.WeaponsAbilitiesInteractor
import victoria.bakhaeva.pathfindermarket.domain.model.RangeAlias
import victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility
import victoria.bakhaeva.pathfindermarket.presentation.UIState

internal class WeaponAbilitiesViewModel(
    private val abilitiesInteractor: WeaponsAbilitiesInteractor,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<List<WeaponAbility>>>(UIState.Loading)
    val uiState: StateFlow<UIState<List<WeaponAbility>>> get() = _uiState

    init {
        val range: String = checkNotNull(savedStateHandle["range"])
        loadAbilities(range)
    }

    private fun loadAbilities(range: String) {
        viewModelScope.launch {
            _uiState.value = UIState.Loading
            try {
                var abilities = abilitiesInteractor.getAbilities(range).orEmpty()
                // Returning is listed under ranged properties and also works on melee weapons that can be thrown.
                if (range == RangeAlias.MELEE.value && abilities.none { it.alias == "returning" }) {
                    abilities += listOfNotNull(abilitiesInteractor.getAbility("returning"))
                }
                _uiState.value = UIState.Success(abilities)
            } catch (e: Exception) {
                Timber.e(e)
                _uiState.value = UIState.Error(R.string.error_generic)
            }
        }
    }
}
