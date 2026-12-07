package com.academymanager.app

import android.app.Application
import com.academymanager.core.ui.theme.ThemeController
import com.academymanager.core.ui.theme.ThemeStorage
import com.academymanager.shared.di.initKoin
import org.koin.android.ext.koin.androidContext

class AcademyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeStorage.init(this)
        ThemeController.init()
        initKoin {
            androidContext(this@AcademyApp)
        }
    }
}
