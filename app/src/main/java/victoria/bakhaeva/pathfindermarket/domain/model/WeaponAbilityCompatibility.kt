package victoria.bakhaeva.pathfindermarket.domain.model

private val damageTypeSeparator = Regex("[^\\p{L}]+")

// Ranged weapons in the catalog include both thrown weapons and launchers.
private val thrownRangedWeapons = setOf(
    "bolas", "boomerang", "chakram", "dart", "hungaMunga", "javelin", "lasso", "net",
    "pilum", "ropeDart", "shoantiBolas", "shuriken5", "snagNet", "throwingShield",
)

private val nonLightFinesseWeapons = setOf(
    "aldoriDuelingSword", "bladedScarf", "chainSpiked", "curveBladeElven", "rapier", "swordCane", "whip",
)

internal fun Weapon.supports(ability: WeaponAbility, selectedAbilities: List<WeaponAbility>): Boolean {
    val isMelee = rangeCategory.alias == RangeAlias.MELEE
    val isAmmunition = proficientCategory.alias == ProficientAlias.AMMUNITION
    return when (ability.alias) {
        "keen" -> isMelee && (dealsDamageType("К") || dealsDamageType("Р"))
        "vorpal" -> isMelee && dealsDamageType("Р")
        "disruption" -> isMelee && dealsDamageType("Д")
        "distance" -> !isMelee && !isAmmunition
        "seeking" -> !isMelee
        "returning" -> if (isMelee) {
            (range?.toIntOrNull() ?: 0) > 0 || selectedAbilities.any { it.alias == "throwing" }
        } else {
            alias in thrownRangedWeapons
        }
        "brilliantEnergy" -> isMelee || isAmmunition || alias in thrownRangedWeapons
        "dueling" -> isMelee &&
            (encumbranceCategory?.alias == EncumbranceAlias.LIGHT || alias in nonLightFinesseWeapons)
        "throwing", "kiFocus", "mightyCleaving", "spellStoring", "vicious",
        "transformative", "mimetic", "furious", "menacing" -> isMelee
        else -> true
    }
}

private fun Weapon.dealsDamageType(code: String): Boolean =
    type?.split(damageTypeSeparator)?.contains(code) == true
