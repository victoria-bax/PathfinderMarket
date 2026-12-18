package victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade

import org.junit.Assert.assertEquals
import org.junit.Test
import victoria.bakhaeva.pathfindermarket.presentation.makeAbility
import victoria.bakhaeva.pathfindermarket.presentation.makeWeapon

class WeaponUpgradeStateTest {

    private fun state(
        cost: Int? = 1500,
        isMasterwork: Boolean = false,
        abilities: List<victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility> = emptyList(),
        improvements: Int = 0,
    ) = WeaponUpgradeState(
        weapon = makeWeapon(cost = cost),
        isMasterwork = isMasterwork,
        abilities = abilities,
        improvements = improvements,
    )

    // countAttackBonus

    @Test
    fun `countAttackBonus returns 0 when no masterwork and no improvements`() {
        assertEquals(0, state().countAttackBonus())
    }

    @Test
    fun `countAttackBonus returns 1 when only masterwork`() {
        assertEquals(1, state(isMasterwork = true).countAttackBonus())
    }

    @Test
    fun `countAttackBonus returns improvements value when improvements set`() {
        assertEquals(3, state(isMasterwork = true, improvements = 3).countAttackBonus())
    }

    @Test
    fun `ability prices show the increase in total in selection order`() {
        val fixed = makeAbility("fixed", bonusPrice = null, moneyPrice = 1_000_000)
        val first = makeAbility("first", bonusPrice = 1, moneyPrice = null)
        val second = makeAbility("second", bonusPrice = 1, moneyPrice = null)
        val base = state(cost = 5000, isMasterwork = true, improvements = 2)
        val selected = base.copy(abilities = listOf(fixed, first))

        assertEquals(listOf(fixed to 1_000_000, first to 1_000_000), selected.pricedAbilities())
        assertEquals(2_835_000, selected.countSum())

        assertEquals(1_000_000, base.availableAbilityPrice(fixed))
        assertEquals(1_000_000, base.availableAbilityPrice(first))
        assertEquals(1_400_000, selected.availableAbilityPrice(second))
        assertEquals(null, selected.availableAbilityPrice(first))

        val extended = selected.copy(abilities = selected.abilities + second)
        assertEquals(second to 1_400_000, extended.pricedAbilities().last())
        assertEquals(extended.countSum(), base.countSum() + extended.pricedAbilities().sumOf { it.second })
    }

    // countSum

    @Test
    fun `countSum equals weapon cost when nothing added`() {
        assertEquals(1500, state(cost = 1500).countSum())
    }

    @Test
    fun `countSum is zero when weapon cost is null`() {
        assertEquals(0, state(cost = null).countSum())
    }

    @Test
    fun `countSum adds masterwork price`() {
        val withMasterwork = state(cost = 0, isMasterwork = true).countSum()
        // mastercraftPrice = 30000 (300 gp * 100)
        assertEquals(victoria.bakhaeva.pathfindermarket.domain.dictionaries.WeaponBonusPrice.mastercraftPrice, withMasterwork)
    }

    @Test
    fun `countSum prices plus one flaming longsword at 8315 gold`() {
        val flaming = makeAbility(moneyPrice = null)
        val weapon = state(isMasterwork = true, improvements = 1, abilities = listOf(flaming))

        assertEquals(831_500, weapon.countSum())
    }

    @Test
    fun `countSum prices an effective bonus of ten`() {
        val vorpal = makeAbility(alias = "vorpal", bonusPrice = 5, moneyPrice = null)
        val weapon = state(isMasterwork = true, improvements = 5, abilities = listOf(vorpal))

        assertEquals(20_031_500, weapon.countSum())
    }

    @Test
    fun `countSum adds ability moneyPrice`() {
        val ability = makeAbility(moneyPrice = 200000, bonusPrice = null)
        val result = state(cost = 0, isMasterwork = true, improvements = 1, abilities = listOf(ability)).countSum()
        assertEquals(430_000, result)
    }

    @Test
    fun `countSum sums multiple ability moneyPrices`() {
        val a1 = makeAbility("a1", moneyPrice = 100000, bonusPrice = null)
        val a2 = makeAbility("a2", moneyPrice = 50000, bonusPrice = null)
        val result = state(cost = 0, isMasterwork = true, improvements = 1, abilities = listOf(a1, a2)).countSum()
        assertEquals(380_000, result)
    }
}
