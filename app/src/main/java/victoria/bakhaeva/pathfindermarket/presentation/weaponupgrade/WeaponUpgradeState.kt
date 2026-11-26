package victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade

import victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility
import victoria.bakhaeva.pathfindermarket.domain.model.Weapon
import victoria.bakhaeva.pathfindermarket.domain.dictionaries.WeaponBonusPrice
import victoria.bakhaeva.pathfindermarket.domain.model.ProficientAlias

data class WeaponUpgradeState(
    val weapon: Weapon,
    val isMasterwork: Boolean,
    val abilities: List<WeaponAbility>,
    val improvements: Int,
)

internal fun WeaponUpgradeState.mastercraftCost(): Int = when {
    weapon.proficientCategory.alias == ProficientAlias.AMMUNITION -> WeaponBonusPrice.mastercraftAmmunitionPrice
    weapon.special?.contains("двустороннее", ignoreCase = true) == true -> WeaponBonusPrice.mastercraftDoubleSidedPrice
    else -> WeaponBonusPrice.mastercraftPrice
}

internal fun WeaponUpgradeState.countSum(): Int =
    (weapon.cost ?: 0) +
            abilities.sumOf { it.moneyPrice ?: 0 } +
            (if (isMasterwork) mastercraftCost() else 0) +
            (WeaponBonusPrice.prices[improvements + abilities.sumOf { it.bonusPrice ?: 0 }] ?: 0)

internal fun WeaponUpgradeState.countAttackBonus(): Int =
    when {
        improvements > 0 -> improvements + 1
        isMasterwork -> 1
        else -> 0
    }
