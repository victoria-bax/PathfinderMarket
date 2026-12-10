package victoria.bakhaeva.pathfindermarket.ui.weapons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import org.koin.compose.viewmodel.koinViewModel
import androidx.navigation.NavBackStackEntry
import victoria.bakhaeva.pathfindermarket.presentation.UIState
import victoria.bakhaeva.pathfindermarket.presentation.weaponslist.WeaponsViewModel
import victoria.bakhaeva.pathfindermarket.ui.common.StatusBarAppearance

@Composable
internal fun WeaponFilterScreen(
    parentEntry: NavBackStackEntry,
    onBack: () -> Unit,
) {
    val viewModel: WeaponsViewModel = koinViewModel(viewModelStoreOwner = parentEntry)
    val uiState = viewModel.uiState.collectAsState().value
    if (uiState !is UIState.Success) return

    StatusBarAppearance(lightIcons = true)

    FilterContent(
        state = uiState.data.filterState,
        onApply = { selected ->
            viewModel.onFilterApplied(selected)
            onBack()
        },
        onBack = onBack,
    )
}
