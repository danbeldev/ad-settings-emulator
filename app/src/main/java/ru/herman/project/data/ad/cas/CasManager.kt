package ru.herman.project.data.ad.cas

import android.content.Context
import com.cleversolutions.ads.AdType
import com.cleversolutions.ads.ConsentFlow
import com.cleversolutions.ads.MediationManager
import com.cleversolutions.ads.android.CAS
import com.yandex.mobile.ads.impl.tr
import ru.herman.project.App
import ru.herman.project.BuildConfig

class CasManager(
    private val context: Context,
) {
    private val manager = App.adManager

    fun getManager(): MediationManager = manager
}