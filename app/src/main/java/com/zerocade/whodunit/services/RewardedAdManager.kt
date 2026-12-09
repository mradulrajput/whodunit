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

enum class AdRewardType {
    HINTS,
    PLACE_PERSON
}

class RewardedAdManager(context: Context) {
    private val appContext = context.applicationContext
    private val hintAdUnitId = appContext.getString(R.string.admob_rewarded_hint_id)
    private val placeAdUnitId = appContext.getString(R.string.admob_rewarded_place_id)

    private var hintAd: RewardedAd? = null
    private var placeAd: RewardedAd? = null

    private val _hintAdState = MutableStateFlow<RewardedAdState>(RewardedAdState.Idle)
    val hintAdState: StateFlow<RewardedAdState> = _hintAdState.asStateFlow()

    private val _placeAdState = MutableStateFlow<RewardedAdState>(RewardedAdState.Idle)
    val placeAdState: StateFlow<RewardedAdState> = _placeAdState.asStateFlow()

    fun preloadAll() {
        preload(AdRewardType.HINTS)
        preload(AdRewardType.PLACE_PERSON)
    }

    fun preload(type: AdRewardType = AdRewardType.HINTS) {
        val currentAd = if (type == AdRewardType.HINTS) hintAd else placeAd
        val stateFlow = if (type == AdRewardType.HINTS) _hintAdState else _placeAdState
        val unitId = if (type == AdRewardType.HINTS) hintAdUnitId else placeAdUnitId

        if (currentAd != null) {
            stateFlow.value = RewardedAdState.Ready
            return
        }
        if (stateFlow.value is RewardedAdState.Loading) return
        stateFlow.value = RewardedAdState.Loading

        RewardedAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    if (type == AdRewardType.HINTS) hintAd = ad else placeAd = ad
                    stateFlow.value = RewardedAdState.Ready
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (type == AdRewardType.HINTS) hintAd = null else placeAd = null
                    stateFlow.value = RewardedAdState.Failed(error.message)
                }
            }
        )
    }

    fun showAdForReward(
        activity: Activity,
        type: AdRewardType,
        onRewardEarned: (Int) -> Unit,
        onDismissed: () -> Unit = {},
        onUnavailable: (String) -> Unit = {}
    ) {
        val ad = if (type == AdRewardType.HINTS) hintAd else placeAd
        val stateFlow = if (type == AdRewardType.HINTS) _hintAdState else _placeAdState
        val rewardAmount = if (type == AdRewardType.HINTS) HINTS_REWARD_COUNT else PLACE_REWARD_COUNT

        if (ad == null) {
            preload(type)
            onUnavailable("Ad is loading — please make sure you're online and try again in a moment.")
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                if (type == AdRewardType.HINTS) hintAd = null else placeAd = null
                stateFlow.value = RewardedAdState.Idle
                preload(type)
                if (!earned) onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                if (type == AdRewardType.HINTS) hintAd = null else placeAd = null
                stateFlow.value = RewardedAdState.Failed(adError.message)
                preload(type)
                onUnavailable("Unable to play ad: ${adError.message}")
            }
        }

        ad.show(activity) {
            earned = true
            onRewardEarned(rewardAmount)
        }
    }

    companion object {
        const val HINTS_REWARD_COUNT = 2
        const val PLACE_REWARD_COUNT = 1
    }
}
