package victoria.bakhaeva.pathfindermarket.data.db

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import victoria.bakhaeva.pathfindermarket.data.api.PathfinderApi
import victoria.bakhaeva.pathfindermarket.data.mapper.WeaponMapper
import victoria.bakhaeva.pathfindermarket.data.model.WeaponResponse
import victoria.bakhaeva.pathfindermarket.domain.WeaponCache
import victoria.bakhaeva.pathfindermarket.domain.model.WeaponAbility

internal class DatabaseSeeder(
    private val context: Context,
    private val weaponCache: WeaponCache,
    private val weaponMapper: WeaponMapper,
    private val pathfinderApi: PathfinderApi,
    private val json: Json,
    private val appScope: CoroutineScope,
) {
    internal fun seedIfEmpty() {
        appScope.launch {
            seedWeapons()
            seedAbilities()
            refreshWeaponsFromApi()
            refreshAbilitiesFromApi()
        }
    }

    private inline fun <reified T> readAsset(file: String): T =
        context.assets.open(file).bufferedReader().use { json.decodeFromString<T>(it.readText()) }

    private suspend fun seedWeapons() {
        try {
            if (weaponCache.getWeapons() != null) return
            val responses: List<WeaponResponse> = readAsset("weapons.json")
            weaponCache.saveWeapons(weaponMapper.map(responses))
        } catch (e: Exception) {
            Timber.e(e, "Failed to seed weapons from assets")
        }
    }

    private suspend fun seedAbilities() {
        try {
            if (weaponCache.getWeaponAbilities(MELEE) == null) {
                val melee: List<WeaponAbility> = readAsset("abilities_melee.json")
                if (melee.isNotEmpty()) weaponCache.saveWeaponAbilities(MELEE, melee.convertPrices())
            }
            if (weaponCache.getWeaponAbilities(RANGED) == null) {
                val ranged: List<WeaponAbility> = readAsset("abilities_ranged.json")
                if (ranged.isNotEmpty()) weaponCache.saveWeaponAbilities(RANGED, ranged.convertPrices())
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to seed abilities from assets")
        }
    }

    private suspend fun refreshWeaponsFromApi() {
        try {
            val weapons = weaponMapper.map(pathfinderApi.getWeapons())
            weaponCache.saveWeapons(weapons)
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh weapons from API, using cached data")
        }
    }

    private suspend fun refreshAbilitiesFromApi() {
        try {
            val melee = pathfinderApi.getAbilities("meeleWeapon")
            if (melee.isNotEmpty()) weaponCache.saveWeaponAbilities(MELEE, melee.convertPrices())
            val ranged = pathfinderApi.getAbilities("rangeWeapon")
            if (ranged.isNotEmpty()) weaponCache.saveWeaponAbilities(RANGED, ranged.convertPrices())
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh abilities from API, using cached data")
        }
    }

    private fun List<WeaponAbility>.convertPrices() = map {
        it.copy(moneyPrice = it.moneyPrice?.let { gp -> gp * 100 })
    }

    companion object {
        const val MELEE = "melee"
        const val RANGED = "ranged"
    }
}
