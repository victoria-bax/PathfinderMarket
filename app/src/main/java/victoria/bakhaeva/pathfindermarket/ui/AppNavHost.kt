package victoria.bakhaeva.pathfindermarket.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import victoria.bakhaeva.pathfindermarket.presentation.UIState
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.WeaponUpgradeViewModel
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.canAddAbility
import victoria.bakhaeva.pathfindermarket.ui.upgrade.WeaponAbilitiesListScreen
import victoria.bakhaeva.pathfindermarket.ui.upgrade.WeaponAbilityDetailsScreen
import victoria.bakhaeva.pathfindermarket.ui.upgrade.WeaponUpgradeScreen
import victoria.bakhaeva.pathfindermarket.ui.weapons.WeaponDetailScreen
import victoria.bakhaeva.pathfindermarket.ui.weapons.WeaponFilterScreen
import victoria.bakhaeva.pathfindermarket.ui.home.HomeScreen
import victoria.bakhaeva.pathfindermarket.ui.home.SplashScreen
import victoria.bakhaeva.pathfindermarket.ui.weapons.WeaponListScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Splash,
    ) {
        composable<Screen.Splash> {
            SplashScreen(
                onFinished = {
                    navController.navigate(Screen.Home) {
                        popUpTo(Screen.Splash) { inclusive = true }
                    }
                }
            )
        }
        composable<Screen.Home> {
            HomeScreen(
                onWeaponListClick = {
                    navController.navigate(Screen.Filter)
                }
            )
        }
        composable<Screen.Filter> {
            WeaponFilterScreen(
                onApplied = { navController.navigate(Screen.WeaponList) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<Screen.WeaponList> {
            val filterEntry = remember(it) {
                navController.getBackStackEntry(Screen.Filter)
            }
            WeaponListScreen(
                viewModel = koinViewModel(viewModelStoreOwner = filterEntry),
                onOpenDetails = {
                    navController.navigate(Screen.WeaponDetails(it))
                },
                onOpenFilter = { navController.popBackStack() },
                modifier = Modifier,
            )
        }
        composable<Screen.WeaponDetails> { backStackEntry ->
            val screen: Screen.WeaponDetails = backStackEntry.toRoute()
            WeaponDetailScreen(
                onBackClick = { navController.popBackStack() },
                onUpgradeClick = {
                    navController.navigate(Screen.WeaponUpgrade(screen.alias))
                },
                modifier = Modifier,
            )
        }
        composable<Screen.WeaponUpgrade> {
            val viewModel: WeaponUpgradeViewModel = koinViewModel()
            WeaponUpgradeScreen(
                modifier = Modifier,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onAddAbilityClick = { range ->
                    navController.navigate(Screen.WeaponAbilities(range))
                },
            )
        }
        composable<Screen.WeaponAbilities> { entry ->
            val upgradeEntry = remember(entry) { navController.getBackStackEntry<Screen.WeaponUpgrade>() }
            val upgradeViewModel: WeaponUpgradeViewModel = koinViewModel(viewModelStoreOwner = upgradeEntry)
            val upgradeState = (upgradeViewModel.uiState.collectAsState().value as? UIState.Success)?.data
            WeaponAbilitiesListScreen(
                onBackClick = { navController.popBackStack() },
                isAbilityAvailable = { ability -> upgradeState?.canAddAbility(ability) == true },
                onAbilitySelected = { ability ->
                    upgradeViewModel.addAbility(ability)
                    navController.popBackStack()
                },
                onAbilityDetails = {
                    navController.navigate(Screen.AbilityDetails(it.alias))
                }
            )
        }
        composable<Screen.AbilityDetails> {
            WeaponAbilityDetailsScreen(
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}

@Serializable
internal sealed class Screen {
    @Serializable
    object Splash : Screen()

    @Serializable
    object Home : Screen()

    @Serializable
    object WeaponList : Screen()

    @Serializable
    data class WeaponDetails(val alias: String) : Screen()

    @Serializable
    data class WeaponUpgrade(val alias: String) : Screen()

    @Serializable
    data class WeaponAbilities(val range: String) : Screen()

    @Serializable
    data class AbilityDetails(val alias: String) : Screen()

    @Serializable
    object Filter : Screen()
}
