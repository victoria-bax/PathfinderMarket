package victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade

import victoria.bakhaeva.pathfindermarket.domain.dictionaries.WeaponBonusPrice
import victoria.bakhaeva.pathfindermarket.domain.model.ProficientAlias
import victoria.bakhaeva.pathfindermarket.domain.model.Weapon
import victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility
import victoria.bakhaeva.pathfindermarket.domain.model.supports

data class WeaponUpgradeState(
    val weapon: Weapon,
    val isMasterwork: Boolean,
    val abilities: List<WeaponAbility>,
    val improvements: Int,
)

private fun WeaponUpgradeState.specialAbilityBonus(): Int = abilities.sumOf { it.bonusPrice ?: 0 }

internal fun WeaponUpgradeState.availableEnhancements(): IntRange = 1..minOf(
    WeaponBonusPrice.maxEnhancementBonus,
    WeaponBonusPrice.maxEffectiveBonus - specialAbilityBonus(),
)

internal fun WeaponUpgradeState.canAddAbility(ability: WeaponAbility): Boolean {
    val abilityBonus = ability.bonusPrice ?: 0
    val effectiveBonus = improvements + specialAbilityBonus()
    return isMasterwork && improvements > 0 &&
        (ability.bonusPrice != null || ability.moneyPrice != null) &&
        abilityBonus in 0..(WeaponBonusPrice.maxEffectiveBonus - effectiveBonus) &&
        (ability.moneyPrice ?: 0) >= 0 &&
        abilities.none { it.alias == ability.alias } && weapon.supports(ability, abilities)
}

internal fun WeaponUpgradeState.mastercraftCost(): Int = when {
    weapon.proficientCategory.alias == ProficientAlias.AMMUNITION -> WeaponBonusPrice.mastercraftAmmunitionPrice
    weapon.special?.contains("двустороннее", ignoreCase = true) == true -> WeaponBonusPrice.mastercraftDoubleSidedPrice
    else -> WeaponBonusPrice.mastercraftPrice
}

private fun WeaponAbility.priceAtBonus(bonus: Int): Int {
    val prices = WeaponBonusPrice.prices
    val surcharge = prices.getValue(bonus + (bonusPrice ?: 0)) - prices.getValue(bonus)
    return surcharge + (moneyPrice ?: 0)
}

internal fun WeaponUpgradeState.availableAbilityPrice(ability: WeaponAbility): Int? =
    if (canAddAbility(ability)) ability.priceAtBonus(improvements + specialAbilityBonus()) else null

internal fun WeaponUpgradeState.pricedAbilities(): List<Pair<WeaponAbility, Int>> {
    var bonus = improvements
    return abilities.map { ability ->
        val price = ability.priceAtBonus(bonus)
        bonus += ability.bonusPrice ?: 0
        ability to price
    }
}

internal fun WeaponUpgradeState.countSum(): Int =
    (weapon.cost ?: 0) +
            abilities.sumOf { it.moneyPrice ?: 0 } +
            (if (isMasterwork) mastercraftCost() else 0) +
            WeaponBonusPrice.prices.getValue(improvements + specialAbilityBonus())

internal fun WeaponUpgradeState.countAttackBonus(): Int =
    when {
        improvements > 0 -> improvements
        isMasterwork -> 1
        else -> 0
    }
