//package ru.herman.project.data
//
//import android.content.Context
//import android.util.Log
//import android.widget.Toast
//import com.chartboost.sdk.Chartboost
//import com.chartboost.sdk.ads.Rewarded
//import com.chartboost.sdk.callbacks.RewardedCallback
//import com.chartboost.sdk.events.CacheError
//import com.chartboost.sdk.events.CacheEvent
//import com.chartboost.sdk.events.ClickError
//import com.chartboost.sdk.events.ClickEvent
//import com.chartboost.sdk.events.DismissEvent
//import com.chartboost.sdk.events.ImpressionEvent
//import com.chartboost.sdk.events.RewardEvent
//import com.chartboost.sdk.events.ShowError
//import com.chartboost.sdk.events.ShowEvent
//import ru.herman.project.data.firebase.utils.model.Utils
//
//class ChartbootAd(
//    private val context: Context,
//    private val utils: Utils,
//    private val onClicked: () -> Unit,
//    private val onReward: () -> Unit
//) : RewardedCallback {
//
//    private val chartboostRewarded = Rewarded("start", this)
//    private var rewarded = false
//
//    init {
//        Chartboost.startWithAppId(
//            context,
//            utils.chartboostAppId,
//            utils.chartboostAppSignature
//        ) {
//            if (it != null) {
//                Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
//                Log.e("Chartboost", "Initialization error: $it")
//            }
//            chartboostRewarded.cache()
//        }
//    }
//
//    fun show() {
//        rewarded = false
//        chartboostRewarded.show()
//    }
//
//    override fun onAdClicked(event: ClickEvent, error: ClickError?) {
//        onClicked()
//    }
//
//    override fun onAdDismiss(event: DismissEvent) {
//        if (rewarded) onReward()
//    }
//
//    override fun onAdLoaded(event: CacheEvent, error: CacheError?) {
//        Log.e("Chartboost", "Initialization error: $error")
//    }
//
//    override fun onAdRequestedToShow(event: ShowEvent) = Unit
//
//    override fun onAdShown(event: ShowEvent, error: ShowError?) {
//        Log.e("Chartboost", "Initialization error: $error")
//    }
//
//    override fun onImpressionRecorded(event: ImpressionEvent) = Unit
//
//    override fun onRewardEarned(event: RewardEvent) {
//        rewarded = true
//    }
//}