package victoria.bakhaeva.pathfindermarket.domain

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import victoria.bakhaeva.pathfindermarket.data.FilterPreferencesRepository

class WeaponsInteractorTest {
    private val preferences = mockk<FilterPreferencesRepository>()
    private val interactor = WeaponsInteractor(mockk(), preferences)

    @Test
    fun `uses defaults before the first selection`() = runTest {
        coEvery { preferences.loadSelectedFilters() } returns null

        assertEquals(
            setOf("melee", "ranged", "simple", "martial", "light", "twoHanded", "oneHanded", "coreRulebook"),
            interactor.loadFilters().toSet(),
        )
    }

    @Test
    fun `restores saved filters including an empty selection`() = runTest {
        for (selection in listOf(listOf("exotic"), emptyList())) {
            coEvery { preferences.loadSelectedFilters() } returns selection
            assertEquals(selection, interactor.loadFilters())
        }
    }
}
