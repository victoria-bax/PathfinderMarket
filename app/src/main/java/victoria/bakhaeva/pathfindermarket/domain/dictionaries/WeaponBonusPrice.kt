package victoria.bakhaeva.pathfindermarket.domain.dictionaries

internal object WeaponBonusPrice {
    const val maxEnhancementBonus = 5
    const val maxEffectiveBonus = 10

    val prices = (0..maxEffectiveBonus).associateWith { it * it * 2_000 * copperInGold }

    const val mastercraftPrice = 300 * copperInGold
    const val mastercraftDoubleSidedPrice = 600 * copperInGold
    const val mastercraftAmmunitionPrice = 6 * copperInGold // за штуку
}

private const val copperInGold = 100
