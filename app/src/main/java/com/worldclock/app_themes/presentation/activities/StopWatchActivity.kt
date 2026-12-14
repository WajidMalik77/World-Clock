package com.worldclock.app_themes.presentation.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.worldclock.app_themes.R
import com.worldclock.app_themes.presentation.adapter.LapTimeAdaptor
import com.worldclock.app_themes.databinding.ActivityPurchaseBinding
import com.worldclock.app_themes.databinding.ActivityStopWatchBinding
import com.worldclock.app_themes.core.utils.GradientTextHelper
import com.worldclock.app_themes.core.utils.TimeFormatUtil
import com.worldclock.app_themes.core.analytics.AppEventLogger
import java.util.Timer
import java.util.TimerTask
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.worldclock.app_themes.ads.helpers.ui.NativeAdOrchestrator
import com.worldclock.app_themes.ads.helpers.models.NativeAdConfig
import androidx.lifecycle.lifecycleScope
import com.worldclock.app_themes.ads.preload.AdLoadMode
import com.worldclock.app_themes.ads.preload.BannerPreload
import com.worldclock.app_themes.ads.preload.InterstitialAdManager
import com.worldclock.app_themes.ads.preload.InterstitialScreen
import com.worldclock.app_themes.ads.preload.NativePreload
import com.worldclock.app_themes.ads.preload.PreloadController
import com.worldclock.app_themes.ads.utils.GetFirebase
import com.worldclock.app_themes.ads.utils.Utils
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StopWatchActivity : BaseActivity() {
    @Inject
    lateinit var bannerAdOrchestrator: com.worldclock.app_themes.ads.helpers.ui.BannerAdOrchestrator


    lateinit var binding: ActivityStopWatchBinding

    @Inject
    lateinit var nativeAdOrchestrator: NativeAdOrchestrator
    private var timer: Timer? = null
    private var currentTime = 0
    private var lapTime = 0
    private var lapCounter = 0
    private val mId = 1
    private var lapViewExists = false
    private var isButtonStartPressed = false
    private var isStarted = false
    lateinit var lapTimeAdaptor: LapTimeAdaptor
    lateinit var counterList: ArrayList<String>
    lateinit var lapTimeList: ArrayList<String>
    var stopWatchProgress = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStopWatchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdgePadding(R.id.main)
        AppEventLogger.trackScreenCreate(this, savedInstanceState, "StopwatchScreen", "activity_lifecycle")


        binding.toolbar.back.setOnClickListener {

            PreloadController.loadAdInBannerPosition(GetFirebase.banner_ad_mainactivity_top,"top",this@StopWatchActivity,
                GetFirebase.adIdMainActivity_bannerTop,
                GetFirebase.adIdMainActivity_nativeTop, PreloadController.HighEcpmDestination.HOME)

            PreloadController.loadAdInBannerPosition(GetFirebase.banner_ad_mainactivity_bottom,"bottom",this@StopWatchActivity,
                GetFirebase.adIdMainActivity_bannerBottom,
                GetFirebase.adIdMainActivity_nativeBottom, PreloadController.HighEcpmDestination.HOME)


            InterstitialAdManager.showIfReady(
                this@StopWatchActivity,
                InterstitialScreen.OTHER,
                GetFirebase.adIdOther_interstitial,
                if (GetFirebase.enable_on_demand_interstitial == 0) AdLoadMode.ON_DEMAND else AdLoadMode.PRELOADED,
                GetFirebase.transition_StopWatchBack,
                GetFirebase.counter_interval,
                Utils.isPremium,
                GetFirebase.enable_interstitial_ads,
                {
                    startActivity(Intent(this@StopWatchActivity, MainActivity::class.java))
                    finish()
                },
                {
                    startActivity(Intent(this@StopWatchActivity, MainActivity::class.java))
                    finish()
                })

        }

        onBackPressedDispatcher.addCallback {

            PreloadController.loadAdInBannerPosition(GetFirebase.banner_ad_mainactivity_top,"top",this@StopWatchActivity,
                GetFirebase.adIdMainActivity_bannerTop,
                GetFirebase.adIdMainActivity_nativeTop, PreloadController.HighEcpmDestination.HOME)

            PreloadController.loadAdInBannerPosition(GetFirebase.banner_ad_mainactivity_bottom,"bottom",this@StopWatchActivity,
                GetFirebase.adIdMainActivity_bannerBottom,
                GetFirebase.adIdMainActivity_nativeBottom, PreloadController.HighEcpmDestination.HOME)



            InterstitialAdManager.showIfReady(
                this@StopWatchActivity,
                InterstitialScreen.OTHER,
                GetFirebase.adIdOther_interstitial,
                if (GetFirebase.enable_on_demand_interstitial == 0) AdLoadMode.ON_DEMAND else AdLoadMode.PRELOADED,
                GetFirebase.transition_StopWatchBack,
                GetFirebase.counter_interval,
                Utils.isPremium,
                GetFirebase.enable_interstitial_ads,
                {
                    startActivity(Intent(this@StopWatchActivity, MainActivity::class.java))
                    finish()
                },
                {
                    startActivity(Intent(this@StopWatchActivity, MainActivity::class.java))
                    finish()
                })
        }

        binding.toolbar.title.text = getString(R.string.stop_watch)


        PreloadController.observeBanner(this,
            BannerPreload.adBannerTopLiveData,
            binding.bannerContainer.bannerTopContainer,binding.bannerContainer.adVeiwTop,binding.bannerContainer.adTextAdvertisementTop,
            GetFirebase.banner_ad_stopwatchactivity_top,"top",
            window,
            NativePreload.adNativeTopLiveData){

        }

        PreloadController.observeBanner(this,
            BannerPreload.adBannerBottomLiveData,
            binding.adsContainer.bannerBottomContainer,binding.adsContainer.adVeiwBottom,binding.adsContainer.adTextAdvertisementBottom,
            GetFirebase.banner_ad_stopwatchactivity_bottom,"bottom",
            window,
            NativePreload.adNativeBottomLiveData){

        }


        GradientTextHelper.apply(
            binding.stopWatchTime,
            Color.parseColor("#7441D0"),
            Color.parseColor("#EF4A9A"),
            direction = GradientTextHelper.Direction.LEFT_RIGHT
        )

        counterList = arrayListOf<String>()
        lapTimeList = arrayListOf<String>()
        binding.progressBar.isEnabled = false
        binding.lapTimeRv.layoutManager = GridLayoutManager(this, 2)

        binding.startBtn.setOnClickListener {

            if (isButtonStartPressed) {
                onSWatchStop()
            } else {


                isButtonStartPressed = true
                isStarted = true
                binding.startBtn.setImageResource(R.drawable.pause_btn)
                binding.lapsBtn.visibility = View.VISIBLE
                binding.resetBtn.visibility = View.INVISIBLE
                timer = Timer()
                timer?.schedule(object : TimerTask() {
                    override fun run() {
                        runOnUiThread(Runnable {
                            currentTime += 1
                            lapTime += 1
                            stopWatchProgress += 1
                            if (stopWatchProgress > 5999) {
                                stopWatchProgress = 0
                            } else {
                                binding.progressBar.progress = stopWatchProgress.toFloat()
                            }
                            binding.stopWatchTime.text = TimeFormatUtil.toDisplayString(currentTime)
                        })
                    }
                }, 0, 10)
            }

        }

        binding.resetBtn.setOnClickListener {
            if (!isButtonStartPressed) {
                onSWatchReset()
            }
        }

        binding.lapsBtn.setOnClickListener {
            if (isButtonStartPressed) {
                onSWatchLap()
            }
        }

    }

    fun onSWatchStop() {


        binding.startBtn.setImageResource(R.drawable.play_btn)
        binding.resetBtn.visibility = View.VISIBLE
        binding.lapsBtn.visibility = View.INVISIBLE
        isButtonStartPressed = false
        timer?.cancel()
        timer = null
    }

    fun onSWatchReset() {
        if (isStarted) {
            timer?.cancel()
            timer = null

            currentTime = 0
            lapTime = 0
            stopWatchProgress = 0

            binding.stopWatchTime.text = TimeFormatUtil.toDisplayString(currentTime)
            binding.startBtn.setImageResource(R.drawable.play_btn)
            binding.lapsBtn.visibility = View.INVISIBLE
            binding.resetBtn.visibility = View.INVISIBLE
            binding.progressBar.progress = 0F
        }
    }

    fun onSWatchLap() {


        lapViewExists = true
        lapCounter++

        counterList.add(0, lapCounter.toString())
        lapTimeList.add(0, TimeFormatUtil.toDisplayString(lapTime))

        lapTimeAdaptor = LapTimeAdaptor(counterList, lapTimeList)
        binding.lapTimeRv.adapter = lapTimeAdaptor
        lapTimeAdaptor.notifyDataSetChanged()

    }

    override fun onDestroy() {
        AppEventLogger.trackScreenDestroy(this, "StopwatchScreen")
        super.onDestroy()
        timer?.cancel()
    }
}
