//package ru.herman.project.data
//
//import android.content.Context
//import com.ironsource.mediationsdk.IronSource
//import com.ironsource.mediationsdk.adunit.adapter.utility.AdInfo
//import com.ironsource.mediationsdk.logger.IronSourceError
//import com.ironsource.mediationsdk.model.Placement
//import com.ironsource.mediationsdk.sdk.LevelPlayRewardedVideoListener
//import ru.herman.project.data.firebase.utils.model.Utils
//
//class IronSourceAd(
//    private val context: Context,
//    private val utils: Utils,
//    private val onClicked: () -> Unit,
//    private val onReward: () -> Unit
//): LevelPlayRewardedVideoListener {
//
//    init {
//        IronSource.init(context, utils.ironSourceAppKey) {
//            IronSource.loadRewardedVideo()
//        }
//        IronSource.setLevelPlayRewardedVideoListener(this)
//    }
//
//    private var rewarded = false
//
//    override fun onAdOpened(p0: AdInfo?) {
//
//    }
//
//    override fun onAdShowFailed(p0: IronSourceError?, p1: AdInfo?) {
//
//    }
//
//    override fun onAdClicked(p0: Placement?, p1: AdInfo?) {
//        onClicked()
//    }
//
//    override fun onAdRewarded(p0: Placement?, p1: AdInfo?) {
//        rewarded = true
//    }
//
//    override fun onAdClosed(p0: AdInfo?) {
//        if(rewarded) onReward()
//    }
//
//    override fun onAdAvailable(p0: AdInfo?) {
//
//    }
//
//    override fun onAdUnavailable() {
//
//    }
//
//    fun show() {
//        if (IronSource.isRewardedVideoAvailable()) {
//            rewarded = false
//            IronSource.showRewardedVideo()
//        }
//    }
//}