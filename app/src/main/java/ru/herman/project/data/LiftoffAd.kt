//package ru.herman.project.data
//
//import android.app.Activity
//import android.content.Context
//import android.util.Log
////import com.vungle.warren.InitCallback
////import com.vungle.warren.LoadAdCallback
////import com.vungle.warren.PlayAdCallback
////import com.vungle.warren.Vungle
////import com.vungle.warren.error.VungleException
//import ru.herman.project.data.firebase.utils.model.Utils
//
////class LiftoffAd(
////    private val context: Context,
////    private val utils: Utils,
////    private val onClicked: () -> Unit,
////    private val onReward: () -> Unit
////): LoadAdCallback, PlayAdCallback {
////
////    init {
////        Vungle.init(utils.vungleAppId, (context as Activity).applicationContext, object :
////            InitCallback {
////            override fun onSuccess() {
////                Log.e("Vungle-init", "onSuccess")
////            }
////
////            override fun onError(exception: VungleException?) {
////                Log.e("Vungle-init", exception?.localizedMessage ?: "onError")
////            }
////
////            override fun onAutoCacheAdAvailable(placementId: String?) {
////                Log.e("Vungle-init", "onAutoCacheAdAvailable - " + placementId.toString())
////            }
////        })
////    }
////
////    fun show() {
////        Vungle.loadAd(utils.vungleRewardedAdPlacementId, this)
////    }
////
////    override fun onAdLoad(placementId: String?) {
////        Log.e("Vungle-init", placementId.toString())
////        if (Vungle.canPlayAd("DEFAULT-3807218")) {
////            Vungle.playAd("DEFAULT-3807218", null, this)
////        }
////    }
////
////    override fun creativeId(creativeId: String?) {
////
////    }
////
////    override fun onAdStart(placementId: String?) {
////
////    }
////
////    override fun onAdEnd(placementId: String?, completed: Boolean, isCTAClicked: Boolean) {
////
////    }
////
////    override fun onAdEnd(placementId: String?) {
////
////    }
////
////    override fun onAdClick(placementId: String?) {
////        onClicked()
////    }
////
////    override fun onAdRewarded(placementId: String?) {
////        onReward()
////    }
////
////    override fun onAdLeftApplication(placementId: String?) {
////
////    }
////
////    override fun onError(placementId: String?, exception: VungleException?) {
////        Log.e("Vungle-init", exception?.message.toString())
////    }
////
////    override fun onAdViewed(placementId: String?) {
////
////    }
////}