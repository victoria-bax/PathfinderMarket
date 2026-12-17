package victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade

import androidx.lifecycle.SavedStateHandle
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import victoria.bakhaeva.pathfindermarket.R
import victoria.bakhaeva.pathfindermarket.domain.WeaponsInteractor
import victoria.bakhaeva.pathfindermarket.presentation.UIState
import victoria.bakhaeva.pathfindermarket.presentation.makeAbility
import victoria.bakhaeva.pathfindermarket.presentation.makeWeapon

@OptIn(ExperimentalCoroutinesApi::class)
class WeaponUpgradeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val weaponsInteractor: WeaponsInteractor = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(alias: String = "sword") = WeaponUpgradeViewModel(
        getWeaponsInteractor = weaponsInteractor,
        savedStateHandle = SavedStateHandle(mapOf("alias" to alias)),
    )

    @Test
    fun `emits Success with empty abilities on load`() = runTest {
        val weapon = makeWeapon()
        coEvery { weaponsInteractor.getWeapon("sword") } returns weapon

        val vm = viewModel()
        advanceUntilIdle()

        val state = (vm.uiState.value as UIState.Success).data
        assertEquals(weapon, state.weapon)
        assertTrue(state.abilities.isEmpty())
        assertEquals(false, state.isMasterwork)
    }

    @Test
    fun `emits Error when weapon not found`() = runTest {
        coEvery { weaponsInteractor.getWeapon("sword") } returns null

        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(UIState.Error(R.string.error_weapon_not_found), vm.uiState.value)
    }

    @Test
    fun `emits Error on exception`() = runTest {
        coEvery { weaponsInteractor.getWeapon("sword") } throws RuntimeException()

        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(UIState.Error(R.string.error_generic), vm.uiState.value)
    }

    @Test
    fun `onMasterworkChange updates isMasterwork`() = runTest {
        coEvery { weaponsInteractor.getWeapon("sword") } returns makeWeapon()

        val vm = viewModel()
        advanceUntilIdle()

        vm.onMasterworkChange(true)

        val state = (vm.uiState.value as UIState.Success).data
        assertEquals(true, state.isMasterwork)
    }

    @Test
    fun `onImprovementClicked updates improvements`() = runTest {
        coEvery { weaponsInteractor.getWeapon("sword") } returns makeWeapon()

        val vm = viewModel()
        advanceUntilIdle()

        vm.onMasterworkChange(true)
        vm.onImprovementClicked(3)

        val state = (vm.uiState.value as UIState.Success).data
        assertEquals(3, state.improvements)
    }

    @Test
    fun `special abilities require masterwork and a magic bonus`() = runTest {
        val ability = makeAbility()
        coEvery { weaponsInteractor.getWeapon("sword") } returns makeWeapon()

        val vm = viewModel()
        advanceUntilIdle()

        vm.onImprovementClicked(1)
        vm.addAbility(ability)
        assertTrue((vm.uiState.value as UIState.Success).data.abilities.isEmpty())
        vm.onMasterworkChange(true)
        vm.addAbility(ability)
        assertTrue((vm.uiState.value as UIState.Success).data.abilities.isEmpty())
        vm.onImprovementClicked(1)
        vm.addAbility(ability)

        val state = (vm.uiState.value as UIState.Success).data
        assertEquals(listOf(ability), state.abilities)
    }

    @Test
    fun `addAbility does not duplicate existing ability`() = runTest {
        val weapon = makeWeapon()
        val ability = makeAbility()
        coEvery { weaponsInteractor.getWeapon("sword") } returns weapon

        val vm = viewModel()
        advanceUntilIdle()

        vm.onMasterworkChange(true)
        vm.onImprovementClicked(1)
        vm.addAbility(ability)
        vm.addAbility(ability)

        val state = (vm.uiState.value as UIState.Success).data
        assertEquals(1, state.abilities.size)
    }

    @Test
    fun `removing enhancement or masterwork clears dependent properties`() = runTest {
        val flaming = makeAbility(moneyPrice = null)
        coEvery { weaponsInteractor.getWeapon("sword") } returns makeWeapon()
        val vm = viewModel()
        advanceUntilIdle()

        vm.onMasterworkChange(true)
        vm.onImprovementClicked(1)
        vm.addAbility(flaming)
        vm.onImprovementClicked(0)
        assertEquals(31_500, (vm.uiState.value as UIState.Success).data.countSum())

        vm.onImprovementClicked(1)
        vm.addAbility(flaming)
        vm.onMasterworkChange(false)
        vm.onMasterworkChange(true)
        val state = (vm.uiState.value as UIState.Success).data
        assertEquals(0, state.improvements)
        assertTrue(state.abilities.isEmpty())
    }

    @Test
    fun `adding a property and changing enhancement both respect the effective bonus limit`() = runTest {
        val vorpal = makeAbility("vorpal", bonusPrice = 5, moneyPrice = null)
        val flaming = makeAbility(moneyPrice = null)
        val transformative = makeAbility("transformative", bonusPrice = null, moneyPrice = 1_000_000)
        coEvery { weaponsInteractor.getWeapon("sword") } returns makeWeapon().copy(type = "Р")
        val vm = viewModel()
        advanceUntilIdle()

        vm.onMasterworkChange(true)
        vm.onImprovementClicked(6)
        assertEquals(0, (vm.uiState.value as UIState.Success).data.improvements)
        vm.onImprovementClicked(5)
        vm.addAbility(vorpal)
        vm.addAbility(flaming)
        vm.addAbility(transformative)
        assertEquals(listOf(vorpal, transformative), (vm.uiState.value as UIState.Success).data.abilities)

        vm.onImprovementClicked(4)
        vm.addAbility(flaming)
        vm.onImprovementClicked(5)
        assertEquals(4, (vm.uiState.value as UIState.Success).data.improvements)
        vm.removeAbility(flaming)
        vm.onImprovementClicked(5)
        assertEquals(5, (vm.uiState.value as UIState.Success).data.improvements)
    }

    @Test
    fun `bludgeoning weapon cannot be keen and loses returning when throwing is removed`() = runTest {
        val keen = makeAbility("keen", moneyPrice = null)
        val throwing = makeAbility("throwing", moneyPrice = null)
        val returning = makeAbility("returning", moneyPrice = null)
        coEvery { weaponsInteractor.getWeapon("sword") } returns makeWeapon().copy(type = "Д")
        val vm = viewModel()
        advanceUntilIdle()

        vm.onMasterworkChange(true)
        vm.onImprovementClicked(1)
        vm.addAbility(keen)
        vm.addAbility(returning)
        assertTrue((vm.uiState.value as UIState.Success).data.abilities.isEmpty())
        vm.addAbility(throwing)
        vm.addAbility(returning)
        assertEquals(listOf(throwing, returning), (vm.uiState.value as UIState.Success).data.abilities)
        vm.removeAbility(throwing)
        assertTrue((vm.uiState.value as UIState.Success).data.abilities.isEmpty())
    }
}
