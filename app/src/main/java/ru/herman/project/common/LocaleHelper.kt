package ru.herman.project.common

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

class LanguageManager(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun setLocale(context: Context, language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration()
        config.setLocale(locale)

        context.resources.updateConfiguration(config, context.resources.displayMetrics)

        prefs.edit().putString("language", language).apply()

        // Проверяем, является ли context Activity, и перезапускаем её
        (context as? Activity)?.let { activity ->
            val intent = activity.intent
            activity.finish()
            activity.startActivity(intent)
        }
    }



    fun getLanguage(): String {
        return prefs.getString("language", Locale.getDefault().language) ?: "en"
    }
}
