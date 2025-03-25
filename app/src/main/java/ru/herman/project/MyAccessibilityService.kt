package ru.herman.project

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.ApiInterceptor
import ru.herman.project.data.network.main.MainApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ButtonClickAccessibilityService : AccessibilityService() {

    private lateinit var mainApiService: MainApiService
    private lateinit var userStore: UserStore
    private lateinit var sharedPreference: SharedPreferences

    // Создаем CoroutineScope с Dispatchers.IO для сетевых запросов
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Инициализация Retrofit и других зависимостей
        mainApiService = Retrofit.Builder()
            .baseUrl("https://api.matstart.ru")
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(ApiInterceptor())
                    .build()
            )
            .build()
            .create()

        userStore = UserStore(this)
        sharedPreference = getSharedPreferences("accessibility_user", Context.MODE_PRIVATE)
    }

    fun saveCount(value: Int) {
        sharedPreference.edit()
            .putInt("popup_detector", value)
            .apply()
    }

    fun getCount(): Int {
        return sharedPreference.getInt("popup_detector", 0)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        val rootNode = rootInActiveWindow
        if (rootNode != null) {
            val builder = StringBuilder()
            traverseNode(rootNode, builder)
            Log.e("ButtonTracker", builder.toString())
            if (
                builder.contains("Popup Detector") &&
                builder.contains("Puzzle game - 2048") &&
                builder.contains("Журнал активности")
            ) {
                val count = getCount()
                Log.e("ButtonTracker", count.toString())
                if (count >= 50) {
                    userEnableIsBot()
                } else {
                    saveCount(count + 1)
                }
            }
        }
    }

    private fun traverseNode(node: AccessibilityNodeInfo, builder: StringBuilder) {
        if (node.text != null) {
            builder.append(node.text)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                traverseNode(child, builder)
                child.recycle()
            }
        }
    }

    private fun userEnableIsBot() {
        userStore.getAccessToken()?.let { token ->
            coroutineScope.launch {
                try {
                    mainApiService.userEnableIsBot("Bearer $token")
                } catch (e: Exception) {
                    Log.e("ButtonTracker", "Ошибка при вызове userEnableIsBot", e)
                }
            }
        }
    }

    override fun onInterrupt() {
        Log.d("ButtonTracker", "AccessibilityService прерван")
    }
}