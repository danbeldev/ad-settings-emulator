package ru.herman.project.data.ad.cas

import com.cleversolutions.ads.MediationManager
import ru.herman.project.App

class CasManager {
    private val manager = App.adManager

    fun getManager(): MediationManager = manager
}