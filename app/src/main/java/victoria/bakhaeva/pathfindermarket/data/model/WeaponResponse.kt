package victoria.bakhaeva.pathfindermarket.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import victoria.bakhaeva.pathfindermarket.domain.model.BookAlias
import victoria.bakhaeva.pathfindermarket.domain.model.EncumbranceAlias
import victoria.bakhaeva.pathfindermarket.domain.model.ProficientAlias
import victoria.bakhaeva.pathfindermarket.domain.model.RangeAlias

@Serializable
data class WeaponResponse(
    val alias: String,
    val name: String,
    val engName: String? = null,
    val type: String? = null,
    val cost: Double? = null,
    val damageS: String? = null,
    val damageM: String? = null,
    val criticalRoll: String? = null,
    val criticalDamage: String? = null,
    val range: String? = null,
    val misfire: String? = null,
    @Serializable(with = CapacitySerializer::class)
    val capacity: String? = null,
    val weight: Double? = null,
    val special: String? = null,
    val description: String? = null,
    val proficientCategory: ProficientCategoryResponse,
    val rangeCategory: RangeCategoryResponse,
    val encumbranceCategory: EncumbranceCategoryResponse? = null,
    val parents: List<String>? = null,
    @SerialName("childs") val children: List<WeaponResponse>? = null,
    val book: BookResponse? = null,
)

@Serializable
data class ProficientCategoryResponse(
    val name: String? = null,
    @Serializable(with = ProficientAliasSerializer::class)
    val alias: ProficientAlias,
)

@Serializable
data class RangeCategoryResponse(
    val name: String? = null,
    @Serializable(with = RangeAliasSerializer::class)
    val alias: RangeAlias,
)

@Serializable
data class EncumbranceCategoryResponse(
    val name: String? = null,
    @Serializable(with = EncumbranceAliasSerializer::class)
    val alias: EncumbranceAlias,
)

@Serializable
data class BookResponse(
    val alias: BookAlias,
    val name: String,
    val order: Int,
    val abbreviation: String,
)
