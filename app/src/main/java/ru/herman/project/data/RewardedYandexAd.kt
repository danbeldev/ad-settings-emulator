package ru.herman.project.data

//import android.app.Activity
//import android.content.Context
//import com.yandex.mobile.ads.common.AdError
//import com.yandex.mobile.ads.common.AdRequestConfiguration
//import com.yandex.mobile.ads.common.AdRequestError
//import com.yandex.mobile.ads.common.ImpressionData
//import com.yandex.mobile.ads.rewarded.Reward
//import com.yandex.mobile.ads.rewarded.RewardedAd
//import com.yandex.mobile.ads.rewarded.RewardedAdEventListener
//import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener
//import com.yandex.mobile.ads.rewarded.RewardedAdLoader
//import org.joda.time.LocalDateTime
//
//class RewardedYandexAd(
//    private val context: Context,
//    private val adId: String,
//    private val onClicked: () -> Unit = {},
//    private val onStarted: () -> Unit = {},
//    private val onDismissed: (
//        adClickedDate: LocalDateTime?,
//        rewarded: Boolean
//    ) -> Unit = { _, _ -> },
//    private val onRewarded: () -> Unit = {}
//) : RewardedAdEventListener, RewardedAdLoadListener {
//
//    private var rewardedAd: RewardedAd? = null
//    private var rewardedAdLoader: RewardedAdLoader?
//
//    private var adClickedDate: LocalDateTime? = null
//    private var rewarded = false
//
//    init {
//        rewardedAdLoader = RewardedAdLoader(context).apply {
//            setAdLoadListener(this@RewardedYandexAd)
//        }
//
//        loadInterstitialAd()
//    }
//
//    fun show() {
//        adClickedDate = null
//        rewarded = false
//
//        rewardedAd?.setAdEventListener(this)
//        rewardedAd?.show(context as Activity)
//    }
//
//    private fun loadInterstitialAd() {
//        rewardedAdLoader?.loadAd(createAdRequestConfiguration())
//    }
//
//    private fun createAdRequestConfiguration(): AdRequestConfiguration {
//        return AdRequestConfiguration.Builder(adId).build()
//    }
//
//    override fun onAdLoaded(rewardedAd: RewardedAd) {
//        this.rewardedAd = rewardedAd
//    }
//
//    override fun onAdFailedToLoad(p0: AdRequestError) {
////        Toast.makeText(context, p0.code.toString() + p0.description, Toast.LENGTH_SHORT).show()
////        Log.e("onAdFailedToLoad",p0.code.toString() + p0.description)
//    }
//
//    override fun onAdShown() {
//        onStarted()
//    }
//
//    override fun onAdFailedToShow(p0: AdError) = Unit
//
//    override fun onAdDismissed() {
//        loadInterstitialAd()
//        onDismissed(adClickedDate, rewarded)
//        if(rewarded) onRewarded()
//    }
//
//    override fun onRewarded(p0: Reward) {
//        rewarded = true
//    }
//
//    override fun onAdClicked() {
//        adClickedDate = LocalDateTime.now()
//        onClicked()
//    }
//
//    override fun onAdImpression(p0: ImpressionData?) = Unit
//
////    @SuppressLint("NewApi")
////    override fun onReturnedToApplication() {
////        returnedToDate = LocalDateTime.now()
////    }
//
//    fun destroy() {
//        rewardedAdLoader?.setAdLoadListener(null)
//        rewardedAdLoader = null
//        rewardedAd?.setAdEventListener(null)
//        rewardedAd = null
//    }
//}