package victoria.bakhaeva.pathfindermarket.data

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import victoria.bakhaeva.pathfindermarket.data.mapper.WeaponMapper
import victoria.bakhaeva.pathfindermarket.data.model.WeaponResponse
import victoria.bakhaeva.pathfindermarket.domain.model.EncumbranceAlias
import victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility
import java.io.File

class CatalogJsonTest {
    @Test
    fun bundledWeaponsKeepCatalogOrderAndChildren() {
        val raw = asset("weapons")
        val responses = catalogJson.decodeFromString<List<WeaponResponse>>(raw)
        val weapons = WeaponMapper().map(responses)
        assertEquals(255, weapons.size)
        assertEquals(catalogJson.parseToJsonElement(raw).jsonArray.aliases(), weapons.map { it.alias })
        assertEquals(139, weapons.sumOf { it.children.orEmpty().size })
        catalogJson.parseToJsonElement(raw).jsonArray.zip(weapons).forEach { (entry, weapon) ->
            val children = entry.jsonObject["childs"] as? JsonArray
            assertEquals(children?.aliases().orEmpty(), weapon.children.orEmpty().map { it.alias })
            assertEquals(entry.jsonObject["capacity"]?.jsonPrimitive?.contentOrNull, weapon.capacity)
        }
    }

    @Test
    fun bothAbilityCatalogsKeepAliasesAndPrices() {
        for ((file, count) in listOf("abilities_melee" to 42, "abilities_ranged" to 25)) {
            val raw = asset(file)
            val abilities = catalogJson.decodeFromString<List<WeaponAbility>>(raw)
            assertEquals(count, abilities.size)
            assertEquals(catalogJson.parseToJsonElement(raw).jsonArray.aliases(), abilities.map { it.alias })
            val holy = abilities.single { it.alias == "holy" }
            assertEquals(2, holy.bonusPrice)
            assertNull(holy.moneyPrice)
        }
    }

    @Test
    fun acceptsNestedAliasesStringCapacityAndExtraFields() {
        val raw = """
            {
                "alias":"sample", "name":"Sample", "capacity":"1+1", "book":null,
                "proficientCategory":{"alias":"simple"},
                "rangeCategory":{"alias":{"alias":"melee"}},
                "encumbranceCategory":{"alias":{"alias":"twoHanded"}, "extra":true},
                "unknown":[42]
            }
        """.trimIndent()
        val weapon = WeaponMapper().map(catalogJson.decodeFromString<WeaponResponse>(raw))
        assertEquals(EncumbranceAlias.TWO_HANDED, weapon.encumbranceCategory?.alias)
        assertEquals("1+1", weapon.capacity)
        assertNull(weapon.book)
    }

    private fun asset(name: String) = File("src/main/assets/$name.json").readText()

    private fun JsonArray.aliases() = map { it.jsonObject.getValue("alias").jsonPrimitive.content }
}
