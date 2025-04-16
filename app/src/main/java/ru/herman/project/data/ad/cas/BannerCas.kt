package ru.herman.project.data.ad.cas

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.cleversolutions.ads.AdSize
import com.cleversolutions.ads.android.CASBannerView
import gatewayprotocol.v1.bannerSize

@Composable
fun BannerCas(
    modifier: Modifier = Modifier,
    adSize: AdSize = AdSize.BANNER
) {
    AndroidView(modifier = modifier, factory = {
        CASBannerView(it).apply {
            bannerSize {
                size = adSize
            }
        }
    })
}