package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AdMobManager(context: Context) {
    private val appContext = context.applicationContext
    private val interstitialUnitId = appContext.getString(R.string.admob_interstitial_unit_id)
    private val rewardedUnitId = appContext.getString(R.string.admob_rewarded_unit_id)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var interstitialAd: InterstitialAd? = null
    @Volatile
    private var rewardedAd: RewardedAd? = null
    @Volatile
    private var isLoadingInterstitial = false
    @Volatile
    private var isLoadingRewarded = false
    @Volatile
    private var isInitialized = false

    fun initialize() {
        if (isInitialized) return
        isInitialized = true
        initScope.launch {
            try {
                MobileAds.initialize(appContext) {
                    mainHandler.post {
                        loadInterstitial()
                        loadRewarded()
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "MobileAds initialization warning: ${t.message}")
            }
        }
    }

    fun loadInterstitial() {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        mainHandler.post {
            try {
                InterstitialAd.load(
                    appContext,
                    interstitialUnitId,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            isLoadingInterstitial = false
                            interstitialAd = ad
                            Log.d(TAG, "AdMob Interstitial loaded")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            isLoadingInterstitial = false
                            interstitialAd = null
                            Log.w(TAG, "AdMob Interstitial failed to load: ${error.message}")
                        }
                    }
                )
            } catch (t: Throwable) {
                isLoadingInterstitial = false
                Log.w(TAG, "AdMob Interstitial load error: ${t.message}")
            }
        }
    }

    fun loadRewarded() {
        if (isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        mainHandler.post {
            try {
                RewardedAd.load(
                    appContext,
                    rewardedUnitId,
                    AdRequest.Builder().build(),
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(ad: RewardedAd) {
                            isLoadingRewarded = false
                            rewardedAd = ad
                            Log.d(TAG, "AdMob Rewarded loaded")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            isLoadingRewarded = false
                            rewardedAd = null
                            Log.w(TAG, "AdMob Rewarded failed to load: ${error.message}")
                        }
                    }
                )
            } catch (t: Throwable) {
                isLoadingRewarded = false
                Log.w(TAG, "AdMob Rewarded load error: ${t.message}")
            }
        }
    }

    fun showInterstitialAd(
        activity: Activity?,
        onAdFinished: () -> Unit
    ): Boolean {
        val ad = interstitialAd
        if (activity == null || ad == null) {
            loadInterstitial()
            return false
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial()
                onAdFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitial()
                onAdFinished()
            }
        }
        ad.show(activity)
        return true
    }

    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onAdDismissed: () -> Unit
    ): Boolean {
        val ad = rewardedAd
        if (activity == null || ad == null) {
            loadRewarded()
            return false
        }
        var rewardGranted = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewarded()
                if (rewardGranted) {
                    onRewardEarned()
                }
                onAdDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                loadRewarded()
                onAdDismissed()
            }
        }
        ad.show(activity) {
            rewardGranted = true
        }
        return true
    }

    private companion object {
        const val TAG = "AdMobManager"
    }
}

@Composable
fun AdMobBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val adView = remember(context) {
        runCatching {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = context.getString(R.string.admob_banner_unit_id)
                loadAd(AdRequest.Builder().build())
            }
        }.getOrNull()
    }

    DisposableEffect(adView) {
        onDispose {
            runCatching { adView?.destroy() }
        }
    }

    if (adView != null) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { adView }
        )
    } else {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { ctx -> FrameLayout(ctx) }
        )
    }
}
