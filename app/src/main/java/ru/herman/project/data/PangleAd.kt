//package ru.herman.project.data
//
//import android.app.Activity
//import android.content.Context
//import android.util.Log
//import com.bytedance.sdk.openadsdk.api.init.PAGConfig
//import com.bytedance.sdk.openadsdk.api.init.PAGSdk
//import com.bytedance.sdk.openadsdk.api.reward.PAGRewardItem
//import com.bytedance.sdk.openadsdk.api.reward.PAGRewardedAd
//import com.bytedance.sdk.openadsdk.api.reward.PAGRewardedAdInteractionListener
//import com.bytedance.sdk.openadsdk.api.reward.PAGRewardedAdLoadListener
//import com.bytedance.sdk.openadsdk.api.reward.PAGRewardedRequest
//import ru.herman.project.R
//import ru.herman.project.data.firebase.utils.model.Utils
//
//class PangleAd(
//    private val context: Context,
//    private val utils: Utils,
//    private val onClicked: () -> Unit,
//    private val onReward: () -> Unit
//) : PAGRewardedAdInteractionListener {
//
//    private var pAGSdkReward: PAGRewardedAd? = null
//
//    init {
//        val pAGInitConfig = PAGConfig.Builder()
//            .appId(utils.pangleAppId)
//            .appIcon(R.mipmap.ic_launcher)
//            .debugLog(true)
//            .build()
//
//        PAGSdk.init(context, pAGInitConfig, object : PAGSdk.PAGInitCallback {
//            override fun success() {
//                Log.d("PangleAd", "Pangle SDK initialized successfully")
//                loadAd()
//            }
//
//            override fun fail(code: Int, msg: String) {
//                Log.e("PangleAd", "Pangle SDK initialization failed: Code = $code, Message = $msg")
//            }
//        })
//    }
//
//    private fun loadAd() {
//        val pAGRewardedRequest = PAGRewardedRequest()
//        PAGRewardedAd.loadAd(utils.panglePlacementId, pAGRewardedRequest, object : PAGRewardedAdLoadListener {
//            override fun onError(code: Int, message: String) {
//                Log.e("PangleAd", "Ad load error: Code = $code, Message = $message")
//            }
//
//            override fun onAdLoaded(rewardedAd: PAGRewardedAd) {
//                Log.d("PangleAd", "Ad loaded successfully")
//                pAGSdkReward = rewardedAd
//                pAGSdkReward!!.setAdInteractionListener(this@PangleAd)
//            }
//        })
//    }
//
//    fun show() {
//        if (pAGSdkReward != null) {
//            pAGSdkReward!!.show(context as Activity)
//        } else {
//            loadAd()
//            Log.e("PangleAd", "Ad is not loaded")
//            // Добавьте уведомление для пользователя или повторную попытку загрузки рекламы
//        }
//    }
//
//    override fun onAdShowed() {
//        Log.d("PangleAd", "Ad showed")
//    }
//
//    override fun onAdClicked() {
//        onClicked()
//    }
//
//    override fun onAdDismissed() {
//        Log.d("PangleAd", "Ad dismissed")
//    }
//
//    override fun onUserEarnedReward(p0: PAGRewardItem?) {
//        onReward()
//    }
//
//    override fun onUserEarnedRewardFail(p0: Int, msg: String?) {
//        Log.e("PangleAd", "Reward failed: $msg")
//    }
//}
