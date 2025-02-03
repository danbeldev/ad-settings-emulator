package ru.herman.project.data.ad.cas

import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.cleversolutions.ads.AdSize
import com.cleversolutions.ads.android.CASBannerView
import gatewayprotocol.v1.bannerSize

@Composable
fun BannerCas() {
    AndroidView(factory = {
        CASBannerView(it).apply {
            bannerSize {
                size = AdSize.BANNER
            }
        }
    })
}