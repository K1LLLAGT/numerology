package net.k1lllagt.numerology

import android.app.Application
import net.k1lllagt.numerology.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NumerisApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NumerisApplication)
            modules(appModule)
        }
    }
}
