package com.zerocade.whodunit

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.games.PlayGamesSdk

class WhodunitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching { MobileAds.initialize(this) {} }
        val projectId = getString(R.string.game_services_project_id)
        if (projectId.isNotBlank() && projectId != "000000000000") {
            runCatching { PlayGamesSdk.initialize(this) }
        }
    }
}
