package ru.herman.project.common

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.ui.screens.ModernAppScreenState

class UserStatusManager(
    private val mainApiService: MainApiService,
    private val userStore: UserStore,
    private val onIsOnline: () -> Unit,
    private val onBlock: (ModernAppScreenState) -> Unit
) : DefaultLifecycleObserver {

    private var updateInOnlineSuccess = false

    // When the app comes to the foreground
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        CoroutineScope(Dispatchers.IO).launch { sendUserStatus(true) }
    }

    // When the app stops entirely (app is closed or backgrounded)
    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        CoroutineScope(Dispatchers.IO).launch {
            if (updateInOnlineSuccess) sendUserStatus(false)
        }
    }

    private suspend fun sendUserStatus(isOnline: Boolean) {
        try {
//            userStore.getAccessToken()?.let {
//                val isSuccess = mainApiService.updateStatus(isOnline, "Bearer $it")
//                if (isSuccess.code() == 504) {
//                    onBlock(ModernAppScreenState.BLOCK_COUNTRY)
//                } else if (isSuccess.body() == false) {
//                    onBlock(ModernAppScreenState.BLOCK_IP_ADDRESS)
//                }else {
//
//                }

                updateInOnlineSuccess = true
                onIsOnline()
//            }
        }catch (_: Exception) {}
    }
}