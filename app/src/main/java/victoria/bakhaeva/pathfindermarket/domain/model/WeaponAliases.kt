package victoria.bakhaeva.pathfindermarket.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class EncumbranceAlias(val value: String) {
    @SerialName("light") LIGHT("light"),
    @SerialName("oneHanded") ONE_HANDED("oneHanded"),
    @SerialName("twoHanded") TWO_HANDED("twoHanded"),
    @SerialName("siege") SIEGE("siege"),
}

@Serializable
enum class ProficientAlias(val value: String) {
    @SerialName("ammunition") AMMUNITION("ammunition"),
    @SerialName("simple") SIMPLE("simple"),
    @SerialName("martial") MARTIAL("martial"),
    @SerialName("exotic") EXOTIC("exotic"),
    @SerialName("earlyFirearm") EARLY_FIREARM("earlyFirearm"),
    @SerialName("alchemical") ALCHEMICAL("alchemical"),
    @SerialName("advancedFirearm") ADVANCED_FIREARM("advancedFirearm"),
}

@Serializable
enum class RangeAlias(val value: String) {
    @SerialName("melee") MELEE("melee"),
    @SerialName("ranged") RANGED("ranged"),
}

@Serializable
enum class BookAlias(val value: String) {
    @SerialName("coreRulebook") CORE_RULEBOOK("coreRulebook"),
    @SerialName("advancedPlayerGuide") ADVANCED_PLAYER_GUIDE("advancedPlayerGuide"),
    @SerialName("adventurersGuide") ADVENTURERS_GUIDE("adventurersGuide"),
    @SerialName("ultimateCombat") ULTIMATE_COMBAT("ultimateCombat"),
    @SerialName("ultimateEquipment") ULTIMATE_EQUIPMENT("ultimateEquipment"),
    @SerialName("riseOfTheRunelords") RISE_OF_THE_RUNELORDS("riseOfTheRunelords"),
    @SerialName("innerSeaWorldGuide") INNER_SEA_WORLD_GUIDE("innerSeaWorldGuide"),
    @SerialName("varisiaBirthplaceOfLegends") VARISIA_BIRTHPLACE_OF_LEGENDS("varisiaBirthplaceOfLegends"),
    @SerialName("shatteredStarShardsOfSin") SHATTERED_STAR_SHARDS_OF_SIN("shatteredStarShardsOfSin"),
}
