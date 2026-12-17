package victoria.bakhaeva.pathfindermarket.data

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import victoria.bakhaeva.pathfindermarket.BuildConfig
import victoria.bakhaeva.pathfindermarket.data.api.PathfinderApi
import victoria.bakhaeva.pathfindermarket.data.db.AppDatabase
import victoria.bakhaeva.pathfindermarket.data.db.DatabaseSeeder
import victoria.bakhaeva.pathfindermarket.data.db.RoomWeaponCache
import victoria.bakhaeva.pathfindermarket.data.db.weaponAbilityRangeMigration
import victoria.bakhaeva.pathfindermarket.data.gson.BookAliasJsonDeserializer
import victoria.bakhaeva.pathfindermarket.data.gson.EncumbranceJsonDeserializer
import victoria.bakhaeva.pathfindermarket.data.gson.ProficientJsonDeserializer
import victoria.bakhaeva.pathfindermarket.data.gson.RangeJsonDeserializer
import victoria.bakhaeva.pathfindermarket.data.mapper.WeaponMapper
import victoria.bakhaeva.pathfindermarket.domain.WeaponCache
import victoria.bakhaeva.pathfindermarket.domain.WeaponsAbilitiesInteractor
import victoria.bakhaeva.pathfindermarket.domain.WeaponsInteractor
import victoria.bakhaeva.pathfindermarket.domain.model.BookAlias
import victoria.bakhaeva.pathfindermarket.domain.model.EncumbranceAlias
import victoria.bakhaeva.pathfindermarket.domain.model.ProficientAlias
import victoria.bakhaeva.pathfindermarket.domain.model.RangeAlias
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
    single<Gson> {
        GsonBuilder()
            .registerTypeAdapter(EncumbranceAlias::class.java, EncumbranceJsonDeserializer())
            .registerTypeAdapter(ProficientAlias::class.java, ProficientJsonDeserializer())
            .registerTypeAdapter(RangeAlias::class.java, RangeJsonDeserializer())
            .registerTypeAdapter(BookAlias::class.java, BookAliasJsonDeserializer())
            .create()
    }
    single { GsonConverterFactory.create(get<Gson>()) }
    single {
        Retrofit.Builder()
            .baseUrl("https://pathfinder.family/api/")
            .client(get())
            .addConverterFactory(get<GsonConverterFactory>())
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
