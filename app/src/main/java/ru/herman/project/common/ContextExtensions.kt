package ru.herman.project.common

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

@SuppressLint("HardwareIds")
fun Context.getUUID(): String {
    return Settings.Secure.getString(this.contentResolver, Settings.Secure.ANDROID_ID).toString()
}

fun Context.openBrowser(url: String) {

    var validUrl = url

    if (!validUrl.startsWith("http://") && !validUrl.startsWith("https://"))
        validUrl = "https://$validUrl";

    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(validUrl))
    this.startActivity(browserIntent)
}