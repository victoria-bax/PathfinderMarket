package victoria.bakhaeva.pathfindermarket

import android.app.Application
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber
import victoria.bakhaeva.pathfindermarket.data.appModule
import victoria.bakhaeva.pathfindermarket.data.db.DatabaseSeeder

class PathfinderApp : Application() {

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        startKoin {
            androidContext(this@PathfinderApp)
            modules(appModule)
        }
        get<DatabaseSeeder>().seedIfEmpty()
    }
}
