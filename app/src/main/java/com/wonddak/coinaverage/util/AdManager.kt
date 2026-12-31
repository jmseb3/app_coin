package com.wonddak.coinaverage.util

import android.app.Activity
import android.util.Log
import android.widget.Toast
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.wonddak.coinaverage.R

class AdManager(
    private val context: Activity
) {
    companion object {
        private const val TAG = "JWH"
    }

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false
    private var isShowing = false

    fun initAd() {
        MobileAds.initialize(context) {}
        loadRewardAd()
    }

    private fun loadRewardAd() {
        if (isLoading || rewardedAd != null || context.isFinishing || context.isDestroyed) return

        isLoading = true
        RewardedAd.load(
            context,
            context.getString(R.string.reward_ad_unit_id),
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    isLoading = false
                    Log.d(TAG, adError.toString())
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    isLoading = false
                    if (!context.isFinishing && !context.isDestroyed) {
                        rewardedAd = ad
                    }
                }
            }
        )
    }

    fun showRewardAd(action: (RewardItem) -> Unit) {
        if (isShowing) return

        val ad = rewardedAd
        if (ad == null) {
            loadRewardAd()
            Toast.makeText(context, "광고를 준비하고 있습니다. 잠시 후 다시 눌러 주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        rewardedAd = null
        isShowing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                loadRewardAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowing = false
                Log.e(TAG, adError.toString())
                Toast.makeText(context, "광고를 표시할 수 없습니다. 잠시 후 다시 눌러 주세요.", Toast.LENGTH_SHORT).show()
                loadRewardAd()
            }
        }
        ad.show(context) { rewardItem -> action(rewardItem) }
    }
}
