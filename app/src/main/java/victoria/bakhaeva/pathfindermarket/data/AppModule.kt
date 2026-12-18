package victoria.bakhaeva.pathfindermarket.data

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import victoria.bakhaeva.pathfindermarket.BuildConfig
import victoria.bakhaeva.pathfindermarket.data.api.PathfinderApi
import victoria.bakhaeva.pathfindermarket.data.db.AppDatabase
import victoria.bakhaeva.pathfindermarket.data.db.DatabaseSeeder
import victoria.bakhaeva.pathfindermarket.data.db.RoomWeaponCache
import victoria.bakhaeva.pathfindermarket.data.db.weaponAbilityRangeMigration
import victoria.bakhaeva.pathfindermarket.data.mapper.WeaponMapper
import victoria.bakhaeva.pathfindermarket.domain.WeaponCache
import victoria.bakhaeva.pathfindermarket.domain.WeaponsAbilitiesInteractor
import victoria.bakhaeva.pathfindermarket.domain.WeaponsInteractor
import victoria.bakhaeva.pathfindermarket.presentation.mapper.WeaponUiStateMapper
import victoria.bakhaeva.pathfindermarket.presentation.weapondetail.WeaponDetailViewModel
import victoria.bakhaeva.pathfindermarket.presentation.weaponslist.WeaponsViewModel
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.WeaponAbilitiesViewModel
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.WeaponAbilityDetailsViewModel
import victoria.bakhaeva.pathfindermarket.presentation.weaponupgrade.WeaponUpgradeViewModel

private val Context.dataStore by preferencesDataStore(name = "filter_prefs")

val appModule = module {
    single {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                    else HttpLoggingInterceptor.Level.NONE
        }
    }
    single { OkHttpClient.Builder().addInterceptor(get<HttpLoggingInterceptor>()).build() }
    single { catalogJson }
    single {
        Retrofit.Builder()
            .baseUrl("https://pathfinder.family/api/")
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }
    single { get<Retrofit>().create(PathfinderApi::class.java) }
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "pathfinder.db")
            .addMigrations(weaponAbilityRangeMigration)
            .fallbackToDestructiveMigration()
            .build()
    }
    factory { get<AppDatabase>().bookDao() }
    factory { get<AppDatabase>().weaponDao() }
    factory { get<AppDatabase>().weaponAbilityDao() }
    single { RoomWeaponCache(get(), get(), get()) } bind WeaponCache::class
    single { androidContext().dataStore }
    single { CoroutineScope(SupervisorJob()) }
    singleOf(::FilterPreferencesRepository)
    singleOf(::WeaponMapper)
    singleOf(::DatabaseSeeder)
    singleOf(::WeaponsInteractor)
    singleOf(::WeaponsAbilitiesInteractor)
    singleOf(::WeaponUiStateMapper)
    viewModelOf(::WeaponsViewModel)
    viewModelOf(::WeaponDetailViewModel)
    viewModelOf(::WeaponUpgradeViewModel)
    viewModelOf(::WeaponAbilitiesViewModel)
    viewModelOf(::WeaponAbilityDetailsViewModel)
}
