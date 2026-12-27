package com.karal.terminalos

import android.app.Application
import com.karal.terminalos.data.AppRepository
import com.karal.terminalos.data.DeviceInfoProvider
import com.karal.terminalos.data.PreferencesRepository

class KaralApplication : Application() {
    lateinit var preferencesRepository: PreferencesRepository
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var deviceInfoProvider: DeviceInfoProvider
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = PreferencesRepository(this)
        appRepository = AppRepository(this)
        deviceInfoProvider = DeviceInfoProvider(this)
    }
}
