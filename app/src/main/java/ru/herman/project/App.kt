package ru.herman.project

import android.app.Application
import android.content.Context
import com.cleversolutions.ads.AdType
import com.cleversolutions.ads.ConsentFlow
import com.cleversolutions.ads.MediationManager
import com.cleversolutions.ads.android.CAS

/**
 * MyTarget
 * Admin
 * */

//var isBlocking = false
//var ipDelete = false

class App : Application() {

    companion object {
        const val CAS_ID = "ru.inovategames.extraball"

        lateinit var adManager: MediationManager
    }

    override fun onCreate() {
        super.onCreate()
        adManager = getAdManager()
    }

    private fun getAdManager(): MediationManager {
        return CAS.buildManager() // Set your CAS ID
            .withManagerId("ru.inovategames.extraball")
            .withCasId("ru.inovategames.extraball")
//            .withCompletionListener { config: InitialConfiguration ->
//                val initErrorOrNull = config.error
//                val userCountryISO2OrNull = config.countryCode
//                val protectionApplied = config.isConsentRequired
//                val manager = config.manager
//            } // List Ad formats used in app
            .withAdTypes(
                AdType.Banner,
                AdType.Interstitial,
                AdType.Rewarded,
                AdType.AppOpen
            ) // Use Test ads or live ads
            .withTestAdMode(false)
            .withConsentFlow(
                ConsentFlow(isEnabled = true)
            )
            .build(this)
    }
}