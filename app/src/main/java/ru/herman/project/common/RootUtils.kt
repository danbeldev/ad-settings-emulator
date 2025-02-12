package ru.herman.project.common

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.icu.text.SimpleDateFormat
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Debug.isDebuggerConnected
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.scottyab.rootbeer.RootBeer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketException
import java.util.Collections
import java.util.Date
import java.util.Locale


object RootUtils {

    val isProbablyRunningOnEmulator: Boolean by lazy {
        // Android SDK emulator
        return@lazy ((Build.MANUFACTURER == "Google" && Build.BRAND == "google" &&
                ((Build.FINGERPRINT.startsWith("google/sdk_gphone_")
                        && Build.FINGERPRINT.endsWith(":user/release-keys")
                        && Build.PRODUCT.startsWith("sdk_gphone_")
                        && Build.MODEL.startsWith("sdk_gphone_"))
                        //alternative
                        || (Build.FINGERPRINT.startsWith("google/sdk_gphone64_")
                        && (Build.FINGERPRINT.endsWith(":userdebug/dev-keys") || Build.FINGERPRINT.endsWith(
                    ":user/release-keys"
                ))
                        && Build.PRODUCT.startsWith("sdk_gphone64_")
                        && Build.MODEL.startsWith("sdk_gphone64_"))))
                //
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                //bluestacks
                || "QC_Reference_Phone" == Build.BOARD && !"Xiaomi".equals(
            Build.MANUFACTURER,
            ignoreCase = true
        )
                //bluestacks
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.HOST.startsWith("Build")
                //MSI App Player
                || Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")
                || Build.PRODUCT == "google_sdk")
    }

    @SuppressLint("HardwareIds")
    fun getMacAddress(context: Context): String {
        val manager =
            context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager?
        val info = manager!!.connectionInfo
        return info.macAddress
    }

    fun checkVpn(): Boolean {
        var iface = ""
        try {
            for (networkInterface in Collections.list<NetworkInterface>(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.isUp) iface = networkInterface.name
                if (iface.contains("tun") || iface.contains("ppp") || iface.contains("pptp")) {
                    return true
                }
            }
        } catch (e1: SocketException) {
            e1.printStackTrace()
        }
        return false
    }

    fun getIPAddress(useIPv4: Boolean): String? {
        try {
            val interfaces: List<NetworkInterface> =
                Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                val addrs: List<InetAddress> = Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress) {
                        val sAddr = addr.hostAddress
                        //boolean isIPv4 = InetAddressUtils.isIPv4Address(sAddr);
                        val isIPv4 = sAddr.indexOf(':') < 0
                        if (useIPv4) {
                            if (isIPv4) return sAddr
                        } else {
                            if (!isIPv4) {
                                val delim = sAddr.indexOf('%') // drop ip6 zone suffix
                                return if (delim < 0) sAddr.uppercase(Locale.getDefault()) else sAddr.substring(
                                    0,
                                    delim
                                ).uppercase(
                                    Locale.getDefault()
                                )
                            }
                        }
                    }
                }
            }
        } catch (ignored: Exception) {
        } // for now eat exceptions
        return ""
    }

    fun getDeviceName(): String? {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        return if (model.lowercase(Locale.getDefault())
                .startsWith(manufacturer.lowercase(Locale.getDefault()))
        ) {
            capitalize(model)
        } else {
            capitalize(manufacturer) + " " + model
        }
    }

    fun getAndroidVersion(): String {
        val release = Build.VERSION.RELEASE
        val sdkVersion = Build.VERSION.SDK_INT
        return "Android SDK: $sdkVersion ($release)"
    }

    private fun capitalize(s: String?): String {
        if (s.isNullOrEmpty()) {
            return ""
        }
        val first = s[0]
        return if (Character.isUpperCase(first)) {
            s
        } else {
            first.uppercaseChar().toString() + s.substring(1)
        }
    }

    fun getCpuName(): String? {
        try {
            val cpuInfo = File("/proc/cpuinfo").readLines()
            return cpuInfo.last().split(":").last().trim()
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    fun getNumberOfCores(): Int? {
        return try {
            Runtime.getRuntime().availableProcessors()
        } catch (e: Exception) {
            null
        }
    }

    fun getTotalRAM(context: Context): String {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager?
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager!!.getMemoryInfo(memoryInfo)

        val totalMemory = memoryInfo.totalMem
        val totalMemoryGb: Double = (totalMemory / 1024.0) / 1024 / 1024
        return "${Math.ceil(totalMemoryGb)} GB"
    }

    fun isDeviceRooted(): Boolean {
        return checkRootMethod1() || checkRootMethod2() || checkRootMethod3()
    }

    private fun checkRootMethod1(): Boolean {
        val buildTags = Build.TAGS
        return buildTags != null && buildTags.contains("test-keys")
    }

    private fun checkRootMethod2(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        )
        for (path in paths) {
            if (File(path).exists()) return true
        }
        return false
    }

    private fun checkRootMethod3(): Boolean {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val `in` = BufferedReader(InputStreamReader(process.inputStream))
            `in`.readLine() != null
        } catch (t: Throwable) {
            false
        } finally {
            process?.destroy()
        }
    }

    fun vpn(): Boolean {
        var iface = ""
        try {
            for (networkInterface in Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.isUp) iface = networkInterface.name
                Log.d("DEBUG", "IFACE NAME: $iface")
                if (iface.contains("tun") || iface.contains("ppp") || iface.contains("pptp")) {
                    return true
                }
            }
        } catch (e1: SocketException) {
            e1.printStackTrace()
        }
        return false
    }

    fun getAdvertisingId(context: Context): String? {
        return try {
            AdvertisingIdClient.getAdvertisingIdInfo(context).id
        } catch (e: Exception) {
            null
        }
    }


    fun setClipboard(context: Context, text: String, toastText: String = "ID скопирован") {
        val clipboard =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = ClipData.newPlainText("Copied Text", text)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
    }

    fun isVirtualSpaceDetected(context: Context): Boolean {
        val virtualAppPackages = listOf(
            "com.lbe.parallel",       // Parallel Space
            "com.excelliance.duala",  // 2Face
            "com.bunty.dualspace",    // Dual Space
            "io.va.exposed",          // VirtualXposed
            "com.vmware.viewclient",  // VMware Horizon
            "com.parallel.space.lite" // Parallel Space Lite
        )

        val pm = context.packageManager
        for (packageName in virtualAppPackages) {
            try {
                pm.getPackageInfo(packageName, 0)
                return true // Обнаружено виртуальное пространство
            } catch (e: PackageManager.NameNotFoundException) {
                // Пакет не найден, продолжаем проверку
            }
        }
        return false
    }

    fun checkVirtualEnvironment(): Boolean {
        val suspiciousFiles = listOf(
            "/data/app/com.parallel.space-1/base.apk",  // Parallel Space
            "/data/app/io.va.exposed-1/base.apk",      // VirtualXposed
            "/data/data/com.vphone.launcher"           // Virtual Phone (VMOS)
        )

        for (filePath in suspiciousFiles) {
            val file = File(filePath)
            if (file.exists()) {
                return true // Обнаружено виртуальное пространство
            }
        }
        return false
    }

    fun checkRunningProcesses(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningProcesses = activityManager.runningAppProcesses

        for (process in runningProcesses) {
            val processName = process.processName
            if (processName.contains("com.parallel.space") || processName.contains("io.va.exposed")) {
                return true // Обнаружено виртуальное пространство
            }
        }
        return false
    }

    fun isFakeDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL

        // Пример проверки на поддельные данные
        if (manufacturer == "unknown" || model == "Android SDK built for x86") {
            return true // Обнаружено виртуальное устройство
        }

        return false
    }

    suspend fun checkAdIdAndBan(context: Context, adIdManager: AdIdManager): Boolean {
        if (isVirtualSpaceDetected(context) || checkVirtualEnvironment() || checkRunningProcesses(
                context
            ) || isFakeDevice() || isDebuggerConnected() || RootBeer(context).isRooted
        ) {
            return true
        }
        return false

        return withContext(Dispatchers.IO) {
            try {
                val adInfo = AdvertisingIdClient.getAdvertisingIdInfo(context)
                val currentAdId = adInfo.id

                if (adIdManager.isBanned()) {
                    // Пользователь забанен
                    return@withContext true
                }

                val savedAdId = adIdManager.getSavedAdId()

                if (currentAdId != savedAdId) {
                    // Рекламный ID изменился, сохраняем новый и накладываем бан
                    adIdManager.saveAdId(currentAdId!!, savedAdId != null)
                    return@withContext savedAdId != null // Пользователь забанен
                }

                // Рекламный ID не изменился и не забанен
                false
            } catch (e: Exception) {
                // Обработка ошибки
                false
            }
        }
    }

    fun Context.isAppInstalled(packageName: String): Boolean {
        return try {
            Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            this.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun Context.isAccessibilityServiceEnabled(packageName: String): Boolean {
        return try {
            val enabledServices = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )

            if (!enabledServices.isNullOrEmpty()) {
                val services = enabledServices.split(":")
                for (service in services) {
                    if (service.contains(packageName, ignoreCase = true)) {
                        Log.d("AccessibilityCheck", "Accessibility Service активен для $packageName")
                        return true
                    }
                }
            }

            Log.d("AccessibilityCheck", "Accessibility Service не найден для $packageName")
            false
        } catch (e: Exception) {
            Log.e("AccessibilityCheck", "Ошибка при проверке Accessibility Service", e)
            false
        }
    }

    fun Context.isMacroDroidRunning(): Boolean {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningServices = activityManager.runningAppProcesses ?: return false

        for (process in runningServices) {
            if (process.processName.contains("com.arlosoft.macrodroid", ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    fun isMacroDroidRecentlyUsed(context: Context): Boolean {
        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 1000 * 60 * 5 // Проверяем последние 5 минут

        val stats =
            usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
        return stats.any { it.packageName == "com.arlosoft.macrodroid" }
    }

//    fun isAccessibilityServiceEnabled(context: Context, service: String): Boolean {
//        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
//        val enabledServices = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
//
//        if (enabledServices.isNullOrEmpty()) {
//            return false  // Если нет включенных сервисов — сразу возвращаем false
//        }
//
//        val colonSplitter = TextUtils.SimpleStringSplitter(':')
//        colonSplitter.setString(enabledServices)
//
//        while (colonSplitter.hasNext()) {
//            val serviceName = colonSplitter.next()
//            if (serviceName == service) {
//                return true
//            }
//        }
//        return false
//    }

    fun Context.getCountApp(): Int {
        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        return packageManager.queryIntentActivities(intent, 0).size
    }

    fun hasUsageAccessPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}