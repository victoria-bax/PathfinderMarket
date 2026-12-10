package victoria.bakhaeva.pathfindermarket.ui.weapons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel
import victoria.bakhaeva.pathfindermarket.presentation.weaponslist.WeaponsViewModel
import victoria.bakhaeva.pathfindermarket.ui.UiStateContent
import victoria.bakhaeva.pathfindermarket.ui.common.StatusBarAppearance

@Composable
internal fun WeaponListScreen(
    viewModel: WeaponsViewModel = koinViewModel(),
    onOpenDetails: (String) -> Unit,
    onOpenFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusBarAppearance(lightIcons = true)
    UiStateContent(
        state = viewModel.uiState.collectAsState().value,
        success = { state ->
            WeaponListContent(
                state = state,
                onSortSelected = viewModel::onSortSelected,
                onOpenFilter = onOpenFilter,
                onSearch = viewModel::onSearch,
                onOpenDetails = onOpenDetails,
                modifier = modifier,
            )
        }
    )
}
