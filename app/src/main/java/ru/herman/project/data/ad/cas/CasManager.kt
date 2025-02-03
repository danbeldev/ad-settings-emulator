package ru.herman.project.data.ad.cas

import android.content.Context
import com.cleversolutions.ads.AdType
import com.cleversolutions.ads.MediationManager
import com.cleversolutions.ads.android.CAS
import ru.herman.project.BuildConfig

class CasManager(
    private val context: Context
) {
    private val manager = getAdManager()

    fun getManager(): MediationManager = manager

    private fun getAdManager(): MediationManager {
        return CAS.buildManager() // Set your CAS ID
            .withCasId(BuildConfig.APPLICATION_ID)
//            .withCompletionListener { config: InitialConfiguration ->
//                val initErrorOrNull = config.error
//                val userCountryISO2OrNull = config.countryCode
//                val protectionApplied = config.isConsentRequired
//                val manager = config.manager
//            } // List Ad formats used in app
            .withAdTypes(
                AdType.Banner,
                AdType.Interstitial,
                AdType.Rewarded
            ) // Use Test ads or live ads
            .withTestAdMode(false)
            .initialize(context)
    }
}