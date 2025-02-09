//package ru.herman.project.data
//
//import android.app.Activity
//import android.content.Context
//import android.util.Log
//import android.widget.Toast
//import com.unity3d.ads.IUnityAdsInitializationListener
//import com.unity3d.ads.IUnityAdsLoadListener
//import com.unity3d.ads.IUnityAdsShowListener
//import com.unity3d.ads.UnityAds
//import com.unity3d.ads.UnityAds.UnityAdsLoadError
//import com.unity3d.ads.UnityAds.UnityAdsShowError
//import ru.herman.project.data.firebase.utils.model.Utils
//
//class UnityAd(
//    private val context: Context,
//    private val utils: Utils,
//    private val onClicked: () -> Unit,
//    private val onReward: () -> Unit
//) {
//
//    private val gameId = utils.unityGameID
//    private val adUnitId = utils.unityAdUnitId
//    private var testMode = false
//    private var isAdLoaded = false
//
//    init {
//        initializeUnityAds()
//    }
//
//    private fun initializeUnityAds() {
//        UnityAds.initialize(context, gameId, testMode, object : IUnityAdsInitializationListener {
//            override fun onInitializationComplete() {
//                Log.d("UnityAds", "Initialization complete")
//                loadAd()
//            }
//
//            override fun onInitializationFailed(
//                error: UnityAds.UnityAdsInitializationError?,
//                message: String?
//            ) {
//                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
//                Log.e("UnityAds", "Initialization failed: $message")
//            }
//        })
//    }
//
//    private fun loadAd() {
//        UnityAds.load(adUnitId, object : IUnityAdsLoadListener {
//            override fun onUnityAdsAdLoaded(placementId: String) {
//                Log.d("UnityAds", "Ad loaded")
//                isAdLoaded = true
//            }
//
//            override fun onUnityAdsFailedToLoad(placementId: String, error: UnityAdsLoadError?, message: String?) {
//                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
//                Log.e("UnityAds", "Ad failed to load: $message")
//                isAdLoaded = false
//            }
//        })
//    }
//
//    fun show(onComplete: (Boolean) -> Unit = {}) {
//        if (isAdLoaded) {
//            UnityAds.show(context as Activity, adUnitId, object : IUnityAdsShowListener {
//                override fun onUnityAdsShowFailure(
//                    placementId: String,
//                    error: UnityAdsShowError?,
//                    message: String?
//                ) {
//                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
//                    Log.e("UnityAds", "Ad failed to show: $message")
//                    onComplete(false)
//                }
//
//                override fun onUnityAdsShowStart(placementId: String) {
//                    Log.d("UnityAds", "Ad started")
//                }
//
//                override fun onUnityAdsShowClick(placementId: String) {
//                    onClicked()
//                }
//
//                override fun onUnityAdsShowComplete(
//                    placementId: String,
//                    state: UnityAds.UnityAdsShowCompletionState
//                ) {
//                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
//                        Log.d("UnityAds", "Reward the user")
//                        onReward()
//                        onComplete(true)  // Вознаграждаем пользователя
//                    } else {
//                        onComplete(false)
//                    }
//                    // После показа рекламы необходимо снова загрузить объявление
//                    loadAd()
//                }
//            })
//        } else {
//            Toast.makeText(context, "Ad not ready", Toast.LENGTH_SHORT).show()
//            Log.d("UnityAds", "Ad not ready")
//            onComplete(false)
//        }
//    }
//}
