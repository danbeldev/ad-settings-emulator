package ru.herman.project.common

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService

class UserStatusManager(
    private val mainApiService: MainApiService,
    private val userStore: UserStore
) : DefaultLifecycleObserver {

    // When the app comes to the foreground
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        CoroutineScope(Dispatchers.IO).launch { sendUserStatus(true) }
    }

    // When the app stops entirely (app is closed or backgrounded)
    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        CoroutineScope(Dispatchers.IO).launch { sendUserStatus(false) }
    }

    private suspend fun sendUserStatus(isOnline: Boolean) {
        try {
            mainApiService.updateStatus(isOnline, "Bearer " + userStore.getAccessToken())
        }catch (_: Exception) {}
    }
}