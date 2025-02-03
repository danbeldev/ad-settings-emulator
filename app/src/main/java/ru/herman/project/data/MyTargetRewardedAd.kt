package ru.herman.project.data

//import android.content.Context
//import com.my.target.ads.Reward
//import com.my.target.ads.RewardedAd
//import com.my.target.common.models.IAdLoadingError
//import ru.herman.project.data.firebase.utils.model.Utils

//class MyTargetRewardedAd(
//    private val context: Context,
//    private val utils: Utils,
//    private val onClicked: () -> Unit,
//    private val onReward: () -> Unit
//) : RewardedAd.RewardedAdListener {
//
//    private var rewardedAd: RewardedAd? = null
//    private var rewarded = false
//
//    fun show() {
//        rewarded = false
//        rewardedAd?.dismiss()
//        init(utils.rewarded_mytarget_ads_id)
//        rewardedAd?.show()
//    }
//
//    fun init(slot: Int) {
//        rewardedAd = RewardedAd(slot, context).also {
//            it.listener = this
//            it.load()
//        }
//    }
//
//    override fun onLoad(p0: RewardedAd) {
//
//    }
//
//    override fun onNoAd(p0: IAdLoadingError, p1: RewardedAd) {
//
//    }
//
//    override fun onClick(p0: RewardedAd) {
//        onClicked()
//    }
//
//    override fun onDismiss(p0: RewardedAd) {
//        if (rewarded) onReward()
//    }
//
//    override fun onReward(p0: Reward, p1: RewardedAd) {
//        rewarded = true
//    }
//
//    override fun onDisplay(p0: RewardedAd) {
//
//    }
//}