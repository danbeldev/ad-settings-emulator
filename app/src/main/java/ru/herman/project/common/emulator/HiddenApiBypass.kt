package ru.herman.project.common.emulator

import android.annotation.SuppressLint
import android.os.Build

/**
 * Класс для обхода ограничений доступа к скрытым API Android
 */
object HiddenApiBypass {

    private var isInitialized = false

    /**
     * Инициализирует обход ограничений скрытых API
     */
    fun init(): Boolean {
        if (isInitialized) return true

        return try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
                    // Для Android 9+ используем double reflection
                    bypassHiddenApiRestrictions()
                }
                else -> {
                    // Для более старых версий ограничений нет
                    true
                }
            }.also {
                isInitialized = it
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Обходит ограничения скрытых API через double reflection
     */
    @SuppressLint("SoonBlockedPrivateApi")
    private fun bypassHiddenApiRestrictions(): Boolean {
        return try {
            // Получаем VMRuntime
            val vmRuntimeClass = Class.forName("dalvik.system.VMRuntime")
            val getRuntime = vmRuntimeClass.getDeclaredMethod("getRuntime")
            val vmRuntime = getRuntime.invoke(null)

            // Пытаемся установить скрытые API как доступные
            try {
                val setHiddenApiExemptions = vmRuntimeClass.getDeclaredMethod(
                    "setHiddenApiExemptions",
                    Array<String>::class.java
                )
                setHiddenApiExemptions.invoke(vmRuntime, arrayOf("L"))
                true
            } catch (e: Exception) {
                // Если не получилось, пробуем другой метод
                try {
                    val setHiddenApiAccessLogSamplingRate = vmRuntimeClass.getDeclaredMethod(
                        "setHiddenApiAccessLogSamplingRate",
                        Int::class.javaPrimitiveType
                    )
                    setHiddenApiAccessLogSamplingRate.invoke(vmRuntime, 0)
                    true
                } catch (e2: Exception) {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Безопасно вызывает скрытый метод
     */
    fun <T> invokeHiddenMethod(
        obj: Any?,
        className: String,
        methodName: String,
        parameterTypes: Array<Class<*>> = emptyArray(),
        args: Array<Any?> = emptyArray()
    ): T? {
        return try {
            val clazz = if (obj != null) obj.javaClass else Class.forName(className)
            val method = clazz.getDeclaredMethod(methodName, *parameterTypes)
            method.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            method.invoke(obj, *args) as? T
        } catch (e: Exception) {
            null

        }
    }

    /**
     * Получает скрытое поле
     */
    fun <T> getHiddenField(obj: Any?, className: String, fieldName: String): T? {
        return try {
            val clazz = if (obj != null) obj.javaClass else Class.forName(className)
            val field = clazz.getDeclaredField(fieldName)
            field.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            field.get(obj) as? T
        } catch (e: Exception) {
            null
        }
    }
}