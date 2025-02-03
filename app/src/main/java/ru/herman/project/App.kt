package ru.herman.project

import android.app.Application
import android.content.ComponentCallbacks2
import ru.herman.project.common.RootUtils.getPublicIP
import ru.herman.project.common.getUUID
import ru.herman.project.data.firebase.user.UserDataStore

/**
 * MyTarget
 * Admin
 * */

//var isBlocking = false
//var ipDelete = false

class App : Application() {

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
//        if (level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN && ipDelete) {
//            val deviceId = getUUID()
//            getPublicIP {
//                if (it != null)
//                    UserDataStore.updateIsOnline(false, it, deviceId)
//            }
//        }
    }
}