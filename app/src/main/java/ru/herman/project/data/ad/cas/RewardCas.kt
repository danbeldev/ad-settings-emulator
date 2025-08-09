package ru.herman.project.data.ad.cas

import android.app.Activity
import android.content.Context
import android.util.Log
import com.cleversolutions.ads.AdCallback
import com.cleversolutions.ads.AdImpression
import com.cleversolutions.ads.MediationManager


class RewardCas(
    private val context: Context,
    private val manager: MediationManager,
    private val clicked: () -> Unit,
    private val reward: () -> Unit,
    private val shown: () -> Unit,
    private val closed: () -> Unit,
): AdCallback {

    private val activity = context as Activity

    fun show() {
        if(manager.isRewardedAdReady) {
            manager.showRewardedAd(activity, this);
        }
    }

    override fun onShown(ad: AdImpression) {
        shown()
    }

    override fun onClicked() {
        clicked()
    }

    override fun onClosed() {
        closed()
    }

    override fun onComplete() {
        reward()
    }
}

