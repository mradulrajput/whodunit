package com.zerocade.whodunit.services

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.zerocade.whodunit.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface RewardedAdState {
    data object Idle : RewardedAdState
    data object Loading : RewardedAdState
    data object Ready : RewardedAdState
    data class Failed(val message: String) : RewardedAdState
}

class RewardedAdManager(context: Context) {
    private val appContext = context.applicationContext
    private val adUnitId = appContext.getString(R.string.admob_rewarded_hint_id)
    private var rewardedAd: RewardedAd? = null

    private val _adState = MutableStateFlow<RewardedAdState>(RewardedAdState.Idle)
    val adState: StateFlow<RewardedAdState> = _adState.asStateFlow()

    fun preload() {
        if (rewardedAd != null) {
            _adState.value = RewardedAdState.Ready
            return
        }
        if (_adState.value is RewardedAdState.Loading) return
        _adState.value = RewardedAdState.Loading

        val request = AdRequest.Builder().build()
        RewardedAd.load(
            appContext,
            adUnitId,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _adState.value = RewardedAdState.Ready
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    _adState.value = RewardedAdState.Failed(error.message)
                }
            }
        )
    }

    fun showAdForHints(
        activity: Activity,
        hintsPerAd: Int = HINTS_REWARD_COUNT,
        onRewardEarned: (Int) -> Unit,
        onDismissed: () -> Unit = {},
        onUnavailable: (String) -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad == null) {
            preload()
            onUnavailable("Ad is loading — please make sure you're online and try again in a moment.")
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _adState.value = RewardedAdState.Idle
                preload()
                if (!earned) onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                _adState.value = RewardedAdState.Failed(adError.message)
                preload()
                onUnavailable("Unable to play ad: ${adError.message}")
            }
        }

        ad.show(activity) {
            earned = true
            onRewardEarned(hintsPerAd)
        }
    }

    companion object {
        const val HINTS_REWARD_COUNT = 2
    }
}
