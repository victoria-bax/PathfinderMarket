package victoria.bakhaeva.pathfindermarket.domain.dictionaries

internal object WeaponBonusPrice {
    const val maxBonus = 5

    val prices = (1..maxBonus).associateWith { (it * it) * 1000 * copperInGold }

    const val mastercraftPrice = 300 * copperInGold
    const val mastercraftDoubleSidedPrice = 600 * copperInGold
    const val mastercraftAmmunitionPrice = 6 * copperInGold // за штуку
}

private const val copperInGold = 100