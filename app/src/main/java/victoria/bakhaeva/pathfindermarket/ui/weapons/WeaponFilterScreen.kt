package victoria.bakhaeva.pathfindermarket.ui.weapons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import org.koin.compose.viewmodel.koinViewModel
import victoria.bakhaeva.pathfindermarket.ui.UiStateContent
import victoria.bakhaeva.pathfindermarket.presentation.weaponslist.WeaponsViewModel
import victoria.bakhaeva.pathfindermarket.ui.common.StatusBarAppearance

@Composable
internal fun WeaponFilterScreen(
    onApplied: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: WeaponsViewModel = koinViewModel()
    StatusBarAppearance(lightIcons = true)
    UiStateContent(
        state = viewModel.uiState.collectAsState().value,
        success = { state ->
            FilterContent(
                state = state.filterState,
                onApply = { selected ->
                    viewModel.onFilterApplied(selected)
                    onApplied()
                },
                onBack = onBack,
            )
        },
    )
}
