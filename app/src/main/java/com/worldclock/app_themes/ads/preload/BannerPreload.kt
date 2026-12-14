package com.worldclock.app_themes.ads.preload

import android.content.Context
import android.util.DisplayMetrics
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.view.doOnLayout
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.worldclock.app_themes.ads.utils.GetFirebase
import com.worldclock.app_themes.ads.utils.Utils
import com.worldclock.app_themes.ads.utils.Utils.getSdpHeightInPx
import com.worldclock.app_themes.ads.utils.Utils.splashAdLoaded
import com.worldclock.app_themes.core.analytics.AppEventLogger
import com.worldclock.app_themes.presentation.activities.LanguagesActivity
import com.worldclock.app_themes.presentation.activities.MainActivity
import com.worldclock.app_themes.presentation.activities.Splash

internal fun preloadAdCandidates(highId: String, standardId: String): List<String> =
    listOf(highId.trim(), standardId.trim()).filter { it.isNotEmpty() }.distinct()

object BannerPreload {

    var bannerAdTopLoaded: AdView? = null
    var bannerAdBottomLoaded: AdView? = null


    //ad live data
    var adBannerTopLiveData: MutableLiveData<Boolean> = MutableLiveData(false)
    var adBannerBottomLiveData: MutableLiveData<Boolean> = MutableLiveData(false)


    private fun getAdSize(context: Context): AdSize {
        val outMetrics = DisplayMetrics()
        (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
            .defaultDisplay.getMetrics(outMetrics)
        val adWidth = (outMetrics.widthPixels / outMetrics.density).toInt()
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth)
    }

    internal fun preloadBanner(
        context: Context,
        isTop: Boolean,
        standardId: String,
        highId: String,
        isCurrent: () -> Boolean,
        trace: ((String) -> Unit)? = null
    ) {
        val candidates = preloadAdCandidates(highId, standardId)
        val ready = if (isTop) adBannerTopLiveData else adBannerBottomLiveData
        if (candidates.isEmpty()) trace?.invoke("skipped: no banner unit ID configured")

        fun load(index: Int) {
            val id = candidates.getOrNull(index) ?: return
            if (!isCurrent() || Utils.isPremium || !GetFirebase.enable_banner_native_ads) {
                trace?.invoke("banner attempt skipped current=${isCurrent()} premium=${Utils.isPremium} " +
                    "bannerNativeEnabled=${GetFirebase.enable_banner_native_ads}")
                return
            }
            val unit = id.substringAfterLast('/')
            val tier = if (id == highId.trim()) "high" else "standard"
            trace?.invoke("banner load tier=$tier unit=$unit")

            val adView = AdView(context)
            adView.adUnitId = id
            adView.setAdSize(getAdSize(context))
            var pending = true
            adView.adListener = object : com.google.android.gms.ads.AdListener() {
                override fun onAdLoaded() {
                    if (!pending) return
                    pending = false
                    if (!isCurrent()) {
                        trace?.invoke("discarded loaded banner from superseded request tier=$tier unit=$unit")
                        adView.destroy()
                        return
                    }

                    trace?.invoke("banner loaded tier=$tier unit=$unit")
                    if (isTop) bannerAdTopLoaded = adView else bannerAdBottomLoaded = adView
                    ready.value = true
                    if (GetFirebase.toastForAds) Utils.showMessage(context, "banner loaded")
                    if (context is Splash) splashAdLoaded.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (!pending) return
                    pending = false
                    trace?.invoke("banner failed tier=$tier unit=$unit code=${error.code} domain=${error.domain} " +
                        "current=${isCurrent()} message=${error.message}")
                    adView.destroy()
                    if (!isCurrent()) return

                    if (index + 1 < candidates.size) {
                        load(index + 1)
                    } else if (GetFirebase.toastForAds) {
                        Utils.showMessage(context, "banner failed to load")
                    }
                }

                override fun onAdImpression() {
                    trace?.invoke("banner impression tier=$tier unit=$unit")
                }
            }
            adView.loadAd(AdRequest.Builder().build())
        }

        load(0)
    }

    fun showPreloadedBannerTop(
        layoutAd: FrameLayout,
        adViewContainer: RelativeLayout,
        textLayout: TextView,
        contextAd: Context,
        canRender: () -> Boolean
    ) {
        val traceLanguageTop = contextAd is LanguagesActivity
        val banner = bannerAdTopLoaded ?: run {
            if (traceLanguageTop) Log.w(LANGUAGE_TOP_BANNER_TAG, "render skipped: no cached banner")
            return
        }
        try {

            val topPadding =  contextAd.getSdpHeightInPx(2)

            adViewContainer.setPadding(
                adViewContainer.paddingLeft,
                topPadding,
                adViewContainer.paddingRight,
                adViewContainer.paddingBottom
            )

            textLayout.visibility = View.GONE

            layoutAd.removeAllViews()

            layoutAd.post {
                val matchesDestination = canRender()
                val matchesCache = bannerAdTopLoaded === banner
                val ready = adBannerTopLiveData.value == true
                if (!matchesDestination || !matchesCache || !ready) {
                    if (traceLanguageTop) {
                        Log.d(LANGUAGE_TOP_BANNER_TAG, "attach skipped destinationMatches=$matchesDestination " +
                            "cacheMatches=$matchesCache ready=$ready")
                    }
                    return@post
                }
                (banner.parent as? ViewGroup)?.removeView(banner)
                layoutAd.addView(banner)
                if (traceLanguageTop) {
                    banner.doOnLayout {
                        Log.d(LANGUAGE_TOP_BANNER_TAG, "attached unit=${banner.adUnitId.substringAfterLast('/')} " +
                            "size=${banner.width}x${banner.height} shown=${banner.isShown} " +
                            "windowVisibility=${banner.windowVisibility}")
                    }
                }
            }

            banner.setOnPaidEventListener { adValue ->
                // Then pass it
                AppEventLogger.logCustomImpressions(
                    contextAd, // 'this' in Activity
                    adValue = adValue,
                    adUnitId = banner.adUnitId,
                    adFormat = "banner"
                )
            }

        } catch (e: Exception) {
            if (traceLanguageTop) Log.e(LANGUAGE_TOP_BANNER_TAG, "render setup failed", e)
        }
    }

    fun showPreloadedBannerBottom(
        layoutAd: FrameLayout,
        adViewContainer: RelativeLayout,
        textLayout: TextView,
        contextAd: Context,
        canRender: () -> Boolean
    ) {
        val traceHomeBottom = contextAd is MainActivity
        val banner = bannerAdBottomLoaded ?: run {
            if (traceHomeBottom) Log.w(HOME_BOTTOM_AD_TAG, "banner render skipped: no cached banner")
            return
        }
        try {

            val topPadding = contextAd.getSdpHeightInPx(2)

            adViewContainer.setPadding(
                adViewContainer.paddingLeft,
                topPadding,
                adViewContainer.paddingRight,
                adViewContainer.paddingBottom
            )

            textLayout.visibility = View.GONE

            layoutAd.removeAllViews()

            layoutAd.post {
                val matchesDestination = canRender()
                val matchesCache = bannerAdBottomLoaded === banner
                val ready = adBannerBottomLiveData.value == true
                if (!matchesDestination || !matchesCache || !ready) {
                    if (traceHomeBottom) {
                        Log.d(HOME_BOTTOM_AD_TAG, "banner attach skipped destinationMatches=$matchesDestination " +
                            "cacheMatches=$matchesCache ready=$ready")
                    }
                    return@post
                }
                (banner.parent as? ViewGroup)?.removeView(banner)
                layoutAd.addView(banner)
                if (traceHomeBottom) {
                    banner.doOnLayout {
                        Log.d(HOME_BOTTOM_AD_TAG, "banner attached unit=${banner.adUnitId.substringAfterLast('/')} " +
                            "size=${banner.width}x${banner.height} shown=${banner.isShown} " +
                            "windowVisibility=${banner.windowVisibility}")
                    }
                }
            }

            banner.setOnPaidEventListener { adValue ->
                // Then pass it
                AppEventLogger.logCustomImpressions(
                    contextAd, // 'this' in Activity
                    adValue = adValue,
                    adUnitId = banner.adUnitId,
                    adFormat = "banner"
                )
            }

        } catch (e: Exception) {
            if (traceHomeBottom) Log.e(HOME_BOTTOM_AD_TAG, "banner render setup failed", e)
        }
    }

}
