package com.worldclock.app_themes.ads.utils

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.worldclock.app_themes.R
import com.worldclock.app_themes.ads.utils.GetFirebase.adIDOnboarding_FullNative
import com.worldclock.app_themes.ads.utils.GetFirebase.enable_banner_native_ads
import com.worldclock.app_themes.ads.utils.GetFirebase.enable_on_demand_interstitial_onboarding
import com.worldclock.app_themes.ads.utils.GetFirebase.isAppOpenOnDemand
import com.worldclock.app_themes.ads.utils.GetFirebase.purchase_text
import com.worldclock.app_themes.ads.utils.GetFirebase.show_full_screen_native
import com.worldclock.app_themes.ads.utils.GetFirebase.time_delay_for_ondemand_appopen
import org.json.JSONObject

object FetchRemoteConfig {

    private fun parseJson(value: String): JSONObject =
        runCatching { JSONObject(value) }.getOrDefault(JSONObject())

    fun fetchAndApply(onComplete: () -> Unit) {
        val remoteConfig = FirebaseRemoteConfig.getInstance()

        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(0) // 1 hour in production, use 0 for debugging
            .build()

        remoteConfig.setConfigSettingsAsync(configSettings)

        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            applyAll(remoteConfig)
            onComplete()
        }
    }

    fun loadCachedValues() {
        val remoteConfig = FirebaseRemoteConfig.getInstance()




        remoteConfig.activate().addOnCompleteListener {



            applyAll(remoteConfig)
        }
    }

    private fun applyAll(rc: FirebaseRemoteConfig) {
        // ══════════════════════════════════════
        // INTERSTITIAL TRANSITIONS
        // ══════════════════════════════════════

        val interJson = rc.getString("interstitials")
        val jsonInterstitial = parseJson(interJson)

        GetFirebase.transition_PremiumBack = jsonInterstitial.optInt("transition_PremiumBack", 0)
        GetFirebase.transition_AddAlarmBack = jsonInterstitial.optInt("transition_AddAlarmBack", 0)
        GetFirebase.transition_splash_ad_type = jsonInterstitial.optInt("transition_splash_ad_type", 0)
        GetFirebase.transition_AddAllRemindersBack = jsonInterstitial.optInt("transition_AddAllRemindersBack", 0)
        GetFirebase.transition_AddClockBack = jsonInterstitial.optInt("transition_AddClockBack", 0)
        GetFirebase.transition_AddReminderBack = jsonInterstitial.optInt("transition_AddReminderBack", 0)
        GetFirebase.transition_AlarmActivityBack = jsonInterstitial.optInt("transition_AlarmActivityBack", 0)
        GetFirebase.transition_AllRemindersBack = jsonInterstitial.optInt("transition_AllRemindersBack", 0)
        GetFirebase.transition_ClockBack = jsonInterstitial.optInt("transition_ClockBack", 0)
        GetFirebase.transition_CompassBack = jsonInterstitial.optInt("transition_CompassBack", 0)
        GetFirebase.transition_LanguagesBack = jsonInterstitial.optInt("transition_LanguagesBack", 0)
        GetFirebase.transition_MainBack = jsonInterstitial.optInt("transition_MainBack", 0)
        GetFirebase.transition_MenuBack = jsonInterstitial.optInt("transition_MenuBack", 0)
        GetFirebase.transition_PlaySoundBack = jsonInterstitial.optInt("transition_PlaySoundBack", 0)
        GetFirebase.transition_SleepSoundBack = jsonInterstitial.optInt("transition_SleepSoundBack", 0)
        GetFirebase.transition_StopWatchBack = jsonInterstitial.optInt("transition_StopWatchBack", 0)
        GetFirebase.transition_TimerBack = jsonInterstitial.optInt("transition_TimerBack", 0)
        GetFirebase.transition_WidgetBack = jsonInterstitial.optInt("transition_WidgetBack", 0)

        GetFirebase.transition_AddAllRemindersForward = jsonInterstitial.optInt("transition_AddAllRemindersForward", 0)
        GetFirebase.transition_AlarmForward = jsonInterstitial.optInt("transition_AlarmForward", 0)
        GetFirebase.transition_AllRemindersForward = jsonInterstitial.optInt("transition_AllRemindersForward", 0)
        GetFirebase.transition_ClockForward = jsonInterstitial.optInt("transition_ClockForward", 0)
        GetFirebase.transition_ExitForward = jsonInterstitial.optInt("transition_ExitForward", 0)
        GetFirebase.transition_ExitBackpress = jsonInterstitial.optInt("transition_ExitBackpress", 0)
        GetFirebase.transition_LanguageForward = jsonInterstitial.optInt("transition_LanguageForward", 0)
        GetFirebase.transition_MainForward = jsonInterstitial.optInt("transition_MainForward", 0)
        GetFirebase.transition_MenuForward = jsonInterstitial.optInt("transition_MenuForward", 0)
        GetFirebase.transition_OnboardingForward = jsonInterstitial.optInt("transition_OnboardingForward", 0)
        GetFirebase.transition_SleepSoundForward = jsonInterstitial.optInt("transition_SleepSoundForward", 0)

        // ══════════════════════════════════════
        // BANNER AD VISIBILITY PER SCREEN
        // ══════════════════════════════════════

        val bannerJson = rc.getString("native_banner")
        val jsonBanner = parseJson(bannerJson)

        GetFirebase.banner_ad_addalarm_top = jsonBanner.optInt("banner_ad_addalarm_top", 0)
        GetFirebase.banner_ad_addalarm_bottom = jsonBanner.optInt("banner_ad_addalarm_bottom", 0)
        GetFirebase.banner_ad_addallreminders_top = jsonBanner.optInt("banner_ad_addallreminders_top", 0)
        GetFirebase.banner_ad_addallreminders_bottom = jsonBanner.optInt("banner_ad_addallreminders_bottom", 0)
        GetFirebase.banner_ad_addclock_top = jsonBanner.optInt("banner_ad_addclock_top", 0)
        GetFirebase.banner_ad_addclock_bottom = jsonBanner.optInt("banner_ad_addclock_bottom", 0)
        GetFirebase.banner_ad_addreminder_top = jsonBanner.optInt("banner_ad_addreminder_top", 0)
        GetFirebase.banner_ad_addreminder_bottom = jsonBanner.optInt("banner_ad_addreminder_bottom", 0)

        GetFirebase.banner_ad_alarmactivity_top = jsonBanner.optInt("banner_ad_alarmactivity_top", 0)
        GetFirebase.banner_ad_alarmactivity_bottom = jsonBanner.optInt("banner_ad_alarmactivity_bottom", 0)
        GetFirebase.banner_ad_allreminders_top = jsonBanner.optInt("banner_ad_allreminders_top", 0)
        GetFirebase.banner_ad_allreminders_bottom = jsonBanner.optInt("banner_ad_allreminders_bottom", 0)
        GetFirebase.banner_ad_clockactivity_top = jsonBanner.optInt("banner_ad_clockactivity_top", 0)
        GetFirebase.banner_ad_clockactivity_bottom = jsonBanner.optInt("banner_ad_clockactivity_bottom", 0)
        GetFirebase.banner_ad_compassactivity_top = jsonBanner.optInt("banner_ad_compassactivity_top", 0)
        GetFirebase.banner_ad_compassactivity_bottom = jsonBanner.optInt("banner_ad_compassactivity_bottom", 0)
        GetFirebase.banner_ad_exitactivity_top = jsonBanner.optInt("banner_ad_exitactivity_top", 0)
        GetFirebase.banner_ad_exitactivity_bottom = jsonBanner.optInt("banner_ad_exitactivity_bottom", 0)
        GetFirebase.banner_ad_languagesactivity_top = jsonBanner.optInt("banner_ad_languagesactivity_top", 0)
        GetFirebase.banner_ad_languagesactivity_bottom = jsonBanner.optInt("banner_ad_languagesactivity_bottom", 0)
        GetFirebase.banner_ad_mainactivity_top = jsonBanner.optInt("banner_ad_mainactivity_top", 0)
        GetFirebase.banner_ad_mainactivity_bottom = jsonBanner.optInt("banner_ad_mainactivity_bottom", 0)
        GetFirebase.banner_ad_menuactivity_top = jsonBanner.optInt("banner_ad_menuactivity_top", 0)
        GetFirebase.banner_ad_menuactivity_bottom = jsonBanner.optInt("banner_ad_menuactivity_bottom", 0)
        GetFirebase.banner_ad_onboardingactivity_top = jsonBanner.optInt("banner_ad_onboardingactivity_top", 0)
        GetFirebase.banner_ad_onboardingactivity_bottom = jsonBanner.optInt("banner_ad_onboardingactivity_bottom", 0)
        GetFirebase.banner_ad_playsoundactivity_top = jsonBanner.optInt("banner_ad_playsoundactivity_top", 0)
        GetFirebase.banner_ad_playsoundactivity_bottom = jsonBanner.optInt("banner_ad_playsoundactivity_bottom", 0)
        GetFirebase.banner_ad_sleepsoundactivity_top = jsonBanner.optInt("banner_ad_sleepsoundactivity_top", 0)
        GetFirebase.banner_ad_sleepsoundactivity_bottom = jsonBanner.optInt("banner_ad_sleepsoundactivity_bottom", 0)
        GetFirebase.banner_ad_splashactivity_top = jsonBanner.optInt("banner_ad_splashactivity_top", 0)
        GetFirebase.banner_ad_splashactivity_bottom = jsonBanner.optInt("banner_ad_splashactivity_bottom", 0)
        GetFirebase.banner_ad_stopwatchactivity_top = jsonBanner.optInt("banner_ad_stopwatchactivity_top", 0)
        GetFirebase.banner_ad_stopwatchactivity_bottom = jsonBanner.optInt("banner_ad_stopwatchactivity_bottom", 0)
        GetFirebase.banner_ad_timeractivity_top = jsonBanner.optInt("banner_ad_timeractivity_top", 0)
        GetFirebase.banner_ad_timeractivity_bottom = jsonBanner.optInt("banner_ad_timeractivity_bottom", 0)
        GetFirebase.banner_ad_widgetactivity_top = jsonBanner.optInt("banner_ad_widgetactivity_top", 0)
        GetFirebase.banner_ad_widgetactivity_bottom = jsonBanner.optInt("banner_ad_widgetactivity_bottom", 0)

        // ══════════════════════════════════════
        // OTHERS / GLOBAL SETTINGS
        // ══════════════════════════════════════

        val miscJson = rc.getString("misc")
        val jsonMisc = parseJson(miscJson)

        GetFirebase.open_ad_from_background_splash = jsonMisc.optBoolean("open_ad_from_background_splash", false)
        GetFirebase.open_ad_from_background = jsonMisc.optBoolean("open_ad_from_background", false)
        GetFirebase.toastForAds = jsonMisc.optBoolean("toastForAds", false)
        GetFirebase.enable_interstitial_ads = jsonMisc.optBoolean("enable_interstitial_ads", false)
        GetFirebase.enable_appopen_ads = jsonMisc.optBoolean("enable_appopen_ads", false)
        GetFirebase.use_counter = jsonMisc.optBoolean("use_counter", false)
        GetFirebase.MIN_INTERVAL_MS = jsonMisc.optInt("MIN_INTERVAL_MS", 0)
        GetFirebase.time_delay_for_preloaded_interstitial = jsonMisc.optLong("time_delay_for_preloaded_interstitial", 0L)
        GetFirebase.time_delay_for_ondemand_interstitial = jsonMisc.optLong("time_delay_for_ondemand_interstitial", 0L)
        GetFirebase.show_language_for_retained_user = jsonMisc.optBoolean("show_language_for_retained_user", false)
        GetFirebase.show_premium_for_retained_user = jsonMisc.optBoolean("show_premium_for_retained_user", false)
        GetFirebase.enable_on_demand_interstitial = jsonMisc.optInt("enable_on_demand_interstitial", 0)
        GetFirebase.counter_interval = jsonMisc.optInt("counter_interval", 0)
        show_full_screen_native = jsonMisc.optBoolean("show_full_screen_native",false)
        enable_banner_native_ads = jsonMisc.optBoolean("enable_banner_native_ads",false)
        GetFirebase.enable_high_ecpm_ads = jsonMisc.optBoolean("enable_high_ecpm_ads", false)
        time_delay_for_ondemand_appopen = jsonMisc.optInt("time_delay_for_ondemand_appopen",5000)
        isAppOpenOnDemand = jsonMisc.optBoolean("isAppOpenOnDemand",false)
        GetFirebase.enable_on_demand_interstitial_splash = jsonMisc.optInt("enable_on_demand_interstitial_splash",0)
        GetFirebase.enable_on_demand_interstitial_language = jsonMisc.optInt("enable_on_demand_interstitial_language",0)
        GetFirebase.enable_on_demand_interstitial_inapp = jsonMisc.optInt("enable_on_demand_interstitial_inapp",0)
        enable_on_demand_interstitial_onboarding = jsonMisc.optInt("enable_on_demand_interstitial_onboarding",0)
        purchase_text = jsonMisc.optString("purchase_text","Continue")

        // ══════════════════════════════════════
        // NATIVE AD STYLING — SPLASH
        // ══════════════════════════════════════
        GetFirebase.native_ad_buttonheight_for_splash =jsonMisc.optInt("native_ad_buttonheight_for_splash", 40).toDouble()
        GetFirebase.native_ad_buttontextcolor_for_splash =jsonMisc.optString("native_ad_buttontextcolor_for_splash", "#FFFFFF")
        GetFirebase.native_ad_buttontextheight_for_splash =jsonMisc.optInt("native_ad_buttontextheight_for_splash", 14).toDouble()
        GetFirebase.native_ad_buttoncolor_for_splash =jsonMisc.optString("native_ad_buttoncolor_for_splash", "#138BFE")
        GetFirebase.native_ad_headlinecolor_for_splash =jsonMisc.optString("native_ad_headlinecolor_for_splash", "#000000")
        GetFirebase.native_ad_headlinetextheight_for_splash =jsonMisc.optInt("native_ad_headlinetextheight_for_splash", 16).toDouble()
        GetFirebase.native_ad_othertextcolor_for_splash =jsonMisc.optString("native_ad_othertextcolor_for_splash", "#666666")
        GetFirebase.native_ad_bodytextheight_for_splash =jsonMisc.optInt("native_ad_bodytextheight_for_splash", 12).toDouble()
        GetFirebase.native_ad_splash_iconsize =jsonMisc.optInt("native_ad_splash_iconsize", 40)
        GetFirebase.native_ad_backgroundcolor_for_splash =jsonMisc.optString("native_ad_backgroundcolor_for_splash", "#FFFFFF")

        // ══════════════════════════════════════
        // NATIVE AD STYLING — ONBOARDING
        // ══════════════════════════════════════
        GetFirebase.native_ad_buttonheight_for_onboardingscreen =jsonMisc.optInt("native_ad_buttonheight_for_onboardingscreen", 40).toDouble()
        GetFirebase.native_ad_buttontextcolor_for_onboardingscreen =jsonMisc.optString("native_ad_buttontextcolor_for_onboardingscreen", "#FFFFFF")
        GetFirebase.native_ad_buttontextheight_for_onboardingscreen =jsonMisc.optInt("native_ad_buttontextheight_for_onboardingscreen", 14).toDouble()
        GetFirebase.native_ad_buttoncolor_for_onboardingscreen =jsonMisc.optString("native_ad_buttoncolor_for_onboardingscreen", "#138BFE")
        GetFirebase.native_ad_headlinecolor_for_onboardingscreen =jsonMisc.optString("native_ad_headlinecolor_for_onboardingscreen", "#000000")
        GetFirebase.native_ad_headlinetextheight_for_onboarding =jsonMisc.optInt("native_ad_headlinetextheight_for_onboarding", 16).toDouble()
        GetFirebase.native_ad_othertextcolor_for_onboardingscreen =jsonMisc.optString("native_ad_othertextcolor_for_onboardingscreen", "#666666")
        GetFirebase.native_ad_bodytextheight_for_onboarding =jsonMisc.optInt("native_ad_bodytextheight_for_onboarding", 12).toDouble()
        GetFirebase.native_ad_onboarding_iconsize =jsonMisc.optInt("native_ad_onboarding_iconsize", 40)
        GetFirebase.native_ad_backgroundcolor_for_onboardingscreen =jsonMisc.optString("native_ad_backgroundcolor_for_onboardingscreen", "#FFFFFF")

        // ══════════════════════════════════════
        // NATIVE AD STYLING — LANGUAGE
        // ══════════════════════════════════════
        GetFirebase.native_ad_buttonheight_for_languagescreen =jsonMisc.optInt("native_ad_buttonheight_for_languagescreen", 40).toDouble()
        GetFirebase.native_ad_buttontextcolor_for_languagescreen =jsonMisc.optString("native_ad_buttontextcolor_for_languagescreen", "#FFFFFF")
        GetFirebase.native_ad_buttontextheight_for_languagescreen =jsonMisc.optInt("native_ad_buttontextheight_for_languagescreen", 14).toDouble()
        GetFirebase.native_ad_buttoncolor_for_languagescreen =jsonMisc.optString("native_ad_buttoncolor_for_languagescreen", "#138BFE")
        GetFirebase.native_ad_headlinecolor_for_languagescreen =jsonMisc.optString("native_ad_headlinecolor_for_languagescreen", "#000000")
        GetFirebase.native_ad_headlinetextheight_for_languagescreen =jsonMisc.optInt("native_ad_headlinetextheight_for_languagescreen", 16).toDouble()
        GetFirebase.native_ad_othertextcolor_for_languagescreen =jsonMisc.optString("native_ad_othertextcolor_for_languagescreen", "#666666")
        GetFirebase.native_ad_bodytextheight_for_languagescreen =jsonMisc.optInt("native_ad_bodytextheight_for_languagescreen", 12).toDouble()
        GetFirebase.native_ad_language_iconsize =jsonMisc.optInt("native_ad_language_iconsize", 40)
        GetFirebase.native_ad_backgroundcolor_for_languagescreen =jsonMisc.optString("native_ad_backgroundcolor_for_languagescreen", "#FFFFFF")

        GetFirebase.native_ad_buttonheight_for_homescreen =jsonMisc.optInt("native_ad_buttonheight_for_homescreen", 40).toDouble()
        GetFirebase.native_ad_buttontextcolor_for_homescreen =jsonMisc.optString("native_ad_buttontextcolor_for_homescreen", "#FFFFFF")
        GetFirebase.native_ad_buttontextheight_for_homescreen =jsonMisc.optInt("native_ad_buttontextheight_for_homescreen", 14).toDouble()
        GetFirebase.native_ad_buttoncolor_for_homescreen =jsonMisc.optString("native_ad_buttoncolor_for_homescreen", "#138BFE")
        GetFirebase.native_ad_headlinecolor_for_homescreen =jsonMisc.optString("native_ad_headlinecolor_for_homescreen", "#000000")
        GetFirebase.native_ad_headlinetextheight_for_homescreen =jsonMisc.optInt("native_ad_headlinetextheight_for_homescreen", 16).toDouble()
        GetFirebase.native_ad_othertextcolor_for_homescreen =jsonMisc.optString("native_ad_othertextcolor_for_homescreen", "#666666")
        GetFirebase.native_ad_bodytextheight_for_homescreen =jsonMisc.optInt("native_ad_bodytextheight_for_homescreen", 12).toDouble()
        GetFirebase.native_ad_homescreen_iconsize =jsonMisc.optInt("native_ad_homescreen_iconsize", 40)
        GetFirebase.native_ad_backgroundcolor_for_homescreen =jsonMisc.optString("native_ad_backgroundcolor_for_homescreen", "#FFFFFF")





        // ══════════════════════════════════════
        // NATIVE AD STYLING — OTHER SCREENS
        // ══════════════════════════════════════
        GetFirebase.native_ad_buttonheight_for_otherscreens =jsonMisc.optInt("native_ad_buttonheight_for_otherscreens", 40).toDouble()
        GetFirebase.native_ad_buttontextcolor_for_otherscreens =jsonMisc.optString("native_ad_buttontextcolor_for_otherscreens", "#FFFFFF")
        GetFirebase.native_ad_buttontextheight_for_otherscreens =jsonMisc.optInt("native_ad_buttontextheight_for_otherscreens", 14).toDouble()
        GetFirebase.native_ad_buttoncolor_for_otherscreens =jsonMisc.optString("native_ad_buttoncolor_for_otherscreens", "#138BFE")
        GetFirebase.native_ad_headlinecolor_for_otherscreens =jsonMisc.optString("native_ad_headlinecolor_for_otherscreens", "#000000")
        GetFirebase.native_ad_headlinetextheight_for_otherscreens =jsonMisc.optInt("native_ad_headlinetextheight_for_otherscreens", 16).toDouble()
        GetFirebase.native_ad_othertextcolor_for_otherscreens =jsonMisc.optString("native_ad_othertextcolor_for_otherscreens", "#666666")
        GetFirebase.native_ad_bodytextheight_for_otherscreens =jsonMisc.optInt("native_ad_bodytextheight_for_otherscreens", 12).toDouble()
        GetFirebase.native_ad_other_iconsize =jsonMisc.optInt("native_ad_other_iconsize", 40)
        GetFirebase.native_ad_backgroundcolor_for_otherscreens =jsonMisc.optString("native_ad_backgroundcolor_for_otherscreens", "#FFFFFF")

        val adsJson = rc.getString("ad_ids")
        val jsonIds = parseJson(adsJson)

        // ══════════════════════════════════════
        // AD IDs — INTERSTITIAL
        // ══════════════════════════════════════
        GetFirebase.adIdSplash_interstitial =jsonIds.optString("adIdSplash_interstitial", "")
        GetFirebase.adIdLanguage_interstitial =jsonIds.optString("adIdLanguage_interstitial", "")
        GetFirebase.adIdOnboarding_interstitial =jsonIds.optString("adIdOnboarding_interstitial", "")
        GetFirebase.adIdPremium_interstitial = jsonIds.optString("adIdPremium_interstitial", "")
        GetFirebase.adIdOther_interstitial = jsonIds.optString("adIdOther_interstitial", "")
        adIDOnboarding_FullNative = jsonIds.optString("adIDOnboarding_FullNative","")


        // ══════════════════════════════════════
        // AD IDs — APP OPEN
        // ══════════════════════════════════════
        GetFirebase.adIdSplash_appopen = jsonIds.optString("adIdSplash_appopen", "")
        GetFirebase.adIdBackground_appopen = jsonIds.optString("adIdBackground_appopen", "")

        // ══════════════════════════════════════
        // AD IDs — BANNER
        // ══════════════════════════════════════
        GetFirebase.adIdSplash_bannerTop = jsonIds.optString("adIdSplash_bannerTop", "")
        GetFirebase.adIdSplash_bannerBottom = jsonIds.optString("adIdSplash_bannerBottom", "")
        GetFirebase.adIdAddAlarm_bannerTop = jsonIds.optString("adIdAddAlarm_bannerTop", "")
        GetFirebase.adIdAddAlarm_bannerBottom = jsonIds.optString("adIdAddAlarm_bannerBottom", "")
        GetFirebase.adIdAddAllReminders_bannerTop = jsonIds.optString("adIdAddAllReminders_bannerTop", "")
        GetFirebase.adIdAddAllReminders_bannerBottom = jsonIds.optString("adIdAddAllReminders_bannerBottom", "")
        GetFirebase.adIdAddClock_bannerTop = jsonIds.optString("adIdAddClock_bannerTop", "")
        GetFirebase.adIdAddClock_bannerBottom = jsonIds.optString("adIdAddClock_bannerBottom", "")
        GetFirebase.adIdAddReminder_bannerTop = jsonIds.optString("adIdAddReminder_bannerTop", "")
        GetFirebase.adIdAddReminder_bannerBottom = jsonIds.optString("adIdAddReminder_bannerBottom", "")
        GetFirebase.adIdAlarm_bannerTop = jsonIds.optString("adIdAlarm_bannerTop", "")
        GetFirebase.adIdAlarm_bannerBottom = jsonIds.optString("adIdAlarm_bannerBottom", "")
        GetFirebase.adIdAllReminders_bannerTop = jsonIds.optString("adIdAllReminders_bannerTop", "")
        GetFirebase.adIdAllReminders_bannerBottom = jsonIds.optString("adIdAllReminders_bannerBottom", "")
        GetFirebase.adIdClock_bannerTop = jsonIds.optString("adIdClock_bannerTop", "")
        GetFirebase.adIdClock_bannerBottom = jsonIds.optString("adIdClock_bannerBottom", "")
        GetFirebase.adIdCompass_bannerTop = jsonIds.optString("adIdCompass_bannerTop", "")
        GetFirebase.adIdCompass_bannerBottom = jsonIds.optString("adIdCompass_bannerBottom", "")
        GetFirebase.adIdExit_bannerTop = jsonIds.optString("adIdExit_bannerTop", "")
        GetFirebase.adIdExit_bannerBottom = jsonIds.optString("adIdExit_bannerBottom", "")
        GetFirebase.adIdLanguagesActivity_bannerTop = jsonIds.optString("adIdLanguagesActivity_bannerTop", "")
        GetFirebase.adIdLanguagesActivity_bannerBottom = jsonIds.optString("adIdLanguagesActivity_bannerBottom", "")
        GetFirebase.adIdLanguagesActivity_highBanner = jsonIds.optString("adIdLanguagesActivity_highBanner", "")
        GetFirebase.adIdMainActivity_bannerTop = jsonIds.optString("adIdMainActivity_bannerTop", "")
        GetFirebase.adIdMainActivity_bannerBottom = jsonIds.optString("adIdMainActivity_bannerBottom", "")
        GetFirebase.adIdMainActivity_highBanner = jsonIds.optString("adIdMainActivity_highBanner", "")
        GetFirebase.adIdMenu_bannerTop = jsonIds.optString("adIdMenu_bannerTop", "")
        GetFirebase.adIdMenu_bannerBottom = jsonIds.optString("adIdMenu_bannerBottom", "")
        GetFirebase.adIdOnboarding_bannerTop = jsonIds.optString("adIdOnboarding_bannerTop", "")
        GetFirebase.adIdOnboarding_bannerBottom = jsonIds.optString("adIdOnboarding_bannerBottom", "")
        GetFirebase.adIdOnboarding_highBanner = jsonIds.optString("adIdOnboarding_highBanner", "")
        GetFirebase.adIdPlaySound_bannerTop = jsonIds.optString("adIdPlaySound_bannerTop", "")
        GetFirebase.adIdPlaySound_bannerBottom = jsonIds.optString("adIdPlaySound_bannerBottom", "")
        GetFirebase.adIdSleepSound_bannerTop = jsonIds.optString("adIdSleepSound_bannerTop", "")
        GetFirebase.adIdSleepSound_bannerBottom = jsonIds.optString("adIdSleepSound_bannerBottom", "")
        GetFirebase.adIdStopWatch_bannerTop = jsonIds.optString("adIdStopWatch_bannerTop", "")
        GetFirebase.adIdStopWatch_bannerBottom = jsonIds.optString("adIdStopWatch_bannerBottom", "")
        GetFirebase.adIdTimer_bannerTop = jsonIds.optString("adIdTimer_bannerTop", "")
        GetFirebase.adIdTimer_bannerBottom = jsonIds.optString("adIdTimer_bannerBottom", "")
        GetFirebase.adIdWidget_bannerTop = jsonIds.optString("adIdWidget_bannerTop", "")
        GetFirebase.adIdWidget_bannerBottom = jsonIds.optString("adIdWidget_bannerBottom", "")

        // ══════════════════════════════════════
        // AD IDs — NATIVE
        // ══════════════════════════════════════
        GetFirebase.adIdSplash_nativeTop = jsonIds.optString("adIdSplash_nativeTop", "")
        GetFirebase.adIdSplash_nativeBottom = jsonIds.optString("adIdSplash_nativeBottom", "")
        GetFirebase.adIdAddAlarm_nativeTop = jsonIds.optString("adIdAddAlarm_nativeTop", "")
        GetFirebase.adIdAddAlarm_nativeBottom = jsonIds.optString("adIdAddAlarm_nativeBottom", "")
        GetFirebase.adIdAddAllReminders_nativeTop = jsonIds.optString("adIdAddAllReminders_nativeTop", "")
        GetFirebase.adIdAddAllReminders_nativeBottom = jsonIds.optString("adIdAddAllReminders_nativeBottom", "")
        GetFirebase.adIdAddClock_nativeTop = jsonIds.optString("adIdAddClock_nativeTop", "")
        GetFirebase.adIdAddClock_nativeBottom = jsonIds.optString("adIdAddClock_nativeBottom", "")
        GetFirebase.adIdAddReminder_nativeTop = jsonIds.optString("adIdAddReminder_nativeTop", "")
        GetFirebase.adIdAddReminder_nativeBottom = jsonIds.optString("adIdAddReminder_nativeBottom", "")
        GetFirebase.adIdAlarm_nativeTop = jsonIds.optString("adIdAlarm_nativeTop", "")
        GetFirebase.adIdAlarm_nativeBottom = jsonIds.optString("adIdAlarm_nativeBottom", "")
        GetFirebase.adIdAllReminders_nativeTop = jsonIds.optString("adIdAllReminders_nativeTop", "")
        GetFirebase.adIdAllReminders_nativeBottom = jsonIds.optString("adIdAllReminders_nativeBottom", "")
        GetFirebase.adIdClock_nativeTop = jsonIds.optString("adIdClock_nativeTop", "")
        GetFirebase.adIdClock_nativeBottom = jsonIds.optString("adIdClock_nativeBottom", "")
        GetFirebase.adIdCompass_nativeTop = jsonIds.optString("adIdCompass_nativeTop", "")
        GetFirebase.adIdCompass_nativeBottom = jsonIds.optString("adIdCompass_nativeBottom", "")
        GetFirebase.adIdExit_nativeTop = jsonIds.optString("adIdExit_nativeTop", "")
        GetFirebase.adIdExit_nativeBottom = jsonIds.optString("adIdExit_nativeBottom", "")
        GetFirebase.adIdLanguagesActivity_nativeTop = jsonIds.optString("adIdLanguagesActivity_nativeTop", "")
        GetFirebase.adIdLanguagesActivity_nativeBottom = jsonIds.optString("adIdLanguagesActivity_nativeBottom", "")
        GetFirebase.adIdLanguagesActivity_highNative = jsonIds.optString("adIdLanguagesActivity_highNative", "")
        GetFirebase.adIdMainActivity_nativeTop = jsonIds.optString("adIdMainActivity_nativeTop", "")
        GetFirebase.adIdMainActivity_nativeBottom = jsonIds.optString("adIdMainActivity_nativeBottom", "")
        GetFirebase.adIdMainActivity_highNative = jsonIds.optString("adIdMainActivity_highNative", "")
        GetFirebase.adIdMenu_nativeTop = jsonIds.optString("adIdMenu_nativeTop", "")
        GetFirebase.adIdMenu_nativeBottom = jsonIds.optString("adIdMenu_nativeBottom", "")
        GetFirebase.adIdOnboarding_nativeTop = jsonIds.optString("adIdOnboarding_nativeTop", "")
        GetFirebase.adIdOnboarding_nativeBottom = jsonIds.optString("adIdOnboarding_nativeBottom", "")
        GetFirebase.adIdOnboarding_highNative = jsonIds.optString("adIdOnboarding_highNative", "")
        GetFirebase.adIdPlaySound_nativeTop = jsonIds.optString("adIdPlaySound_nativeTop", "")
        GetFirebase.adIdPlaySound_nativeBottom = jsonIds.optString("adIdPlaySound_nativeBottom", "")
        GetFirebase.adIdSleepSound_nativeTop = jsonIds.optString("adIdSleepSound_nativeTop", "")
        GetFirebase.adIdSleepSound_nativeBottom = jsonIds.optString("adIdSleepSound_nativeBottom", "")
        GetFirebase.adIdStopWatch_nativeTop = jsonIds.optString("adIdStopWatch_nativeTop", "")
        GetFirebase.adIdStopWatch_nativeBottom = jsonIds.optString("adIdStopWatch_nativeBottom", "")
        GetFirebase.adIdTimer_nativeTop = jsonIds.optString("adIdTimer_nativeTop", "")
        GetFirebase.adIdTimer_nativeBottom = jsonIds.optString("adIdTimer_nativeBottom", "")
        GetFirebase.adIdWidget_nativeTop = jsonIds.optString("adIdWidget_nativeTop", "")
        GetFirebase.adIdWidget_nativeBottom = jsonIds.optString("adIdWidget_nativeBottom", "")

        GetFirebase.adIdLanguagesActivity_bannerTop_home = jsonIds.optString("adIdLanguagesActivity_bannerTop_home","")
        GetFirebase.adIdLanguagesActivity_bannerBottom_home = jsonIds.optString("adIdLanguagesActivity_bannerBottom_home","")
        GetFirebase.adIdLanguagesActivity_nativeTop_home = jsonIds.optString("adIdLanguagesActivity_nativeTop_home","")
        GetFirebase.adIdLanguagesActivity_nativeBottom_home = jsonIds.optString("adIdLanguagesActivity_nativeBottom_home","")

        // ══════════════════════════════════════
        // AD IDs — COLLAPSIBLE
        // ══════════════════════════════════════
        GetFirebase.adIdSplash_collapsibleTop = jsonIds.optString("adIdSplash_collapsibleTop", "")
        GetFirebase.adIdSplash_collapsibleBottom = jsonIds.optString("adIdSplash_collapsibleBottom", "")
        GetFirebase.adIdAddAlarm_collapsibleTop = jsonIds.optString("adIdAddAlarm_collapsibleTop", "")
        GetFirebase.adIdAddAlarm_collapsibleBottom = jsonIds.optString("adIdAddAlarm_collapsibleBottom", "")
        GetFirebase.adIdAddAllReminders_collapsibleTop = jsonIds.optString("adIdAddAllReminders_collapsibleTop", "")
        GetFirebase.adIdAddAllReminders_collapsibleBottom = jsonIds.optString("adIdAddAllReminders_collapsibleBottom", "")
        GetFirebase.adIdAddClock_collapsibleTop = jsonIds.optString("adIdAddClock_collapsibleTop", "")
        GetFirebase.adIdAddClock_collapsibleBottom = jsonIds.optString("adIdAddClock_collapsibleBottom", "")
        GetFirebase.adIdAddReminder_collapsibleTop = jsonIds.optString("adIdAddReminder_collapsibleTop", "")
        GetFirebase.adIdAddReminder_collapsibleBottom = jsonIds.optString("adIdAddReminder_collapsibleBottom", "")

        GetFirebase.adIdAlarm_collapsibleTop = jsonIds.optString("adIdAlarm_collapsibleTop", "")
        GetFirebase.adIdAlarm_collapsibleBottom = jsonIds.optString("adIdAlarm_collapsibleBottom", "")
        GetFirebase.adIdAllReminders_collapsibleTop = jsonIds.optString("adIdAllReminders_collapsibleTop", "")
        GetFirebase.adIdAllReminders_collapsibleBottom = jsonIds.optString("adIdAllReminders_collapsibleBottom", "")
        GetFirebase.adIdClock_collapsibleTop = jsonIds.optString("adIdClock_collapsibleTop", "")
        GetFirebase.adIdClock_collapsibleBottom = jsonIds.optString("adIdClock_collapsibleBottom", "")
        GetFirebase.adIdCompass_collapsibleTop = jsonIds.optString("adIdCompass_collapsibleTop", "")
        GetFirebase.adIdCompass_collapsibleBottom = jsonIds.optString("adIdCompass_collapsibleBottom", "")
        GetFirebase.adIdExit_collapsibleTop = jsonIds.optString("adIdExit_collapsibleTop", "")
        GetFirebase.adIdExit_collapsibleBottom = jsonIds.optString("adIdExit_collapsibleBottom", "")
        GetFirebase.adIdLanguagesActivity_collapsibleTop = jsonIds.optString("adIdLanguagesActivity_collapsibleTop", "")
        GetFirebase.adIdLanguagesActivity_collapsibleBottom = jsonIds.optString("adIdLanguagesActivity_collapsibleBottom", "")
        GetFirebase.adIdMainActivity_collapsibleTop = jsonIds.optString("adIdMainActivity_collapsibleTop", "")
        GetFirebase.adIdMainActivity_collapsibleBottom = jsonIds.optString("adIdMainActivity_collapsibleBottom", "")
        GetFirebase.adIdMenu_collapsibleTop = jsonIds.optString("adIdMenu_collapsibleTop", "")
        GetFirebase.adIdMenu_collapsibleBottom = jsonIds.optString("adIdMenu_collapsibleBottom", "")
        GetFirebase.adIdOnboarding_collapsibleTop = jsonIds.optString("adIdOnboarding_collapsibleTop", "")
        GetFirebase.adIdOnboarding_collapsibleBottom = jsonIds.optString("adIdOnboarding_collapsibleBottom", "")
        GetFirebase.adIdPlaySound_collapsibleTop = jsonIds.optString("adIdPlaySound_collapsibleTop", "")
        GetFirebase.adIdPlaySound_collapsibleBottom = jsonIds.optString("adIdPlaySound_collapsibleBottom", "")
        GetFirebase.adIdSleepSound_collapsibleTop = jsonIds.optString("adIdSleepSound_collapsibleTop", "")
        GetFirebase.adIdSleepSound_collapsibleBottom = jsonIds.optString("adIdSleepSound_collapsibleBottom", "")
        GetFirebase.adIdStopWatch_collapsibleTop = jsonIds.optString("adIdStopWatch_collapsibleTop", "")
        GetFirebase.adIdStopWatch_collapsibleBottom = jsonIds.optString("adIdStopWatch_collapsibleBottom", "")
        GetFirebase.adIdTimer_collapsibleTop = jsonIds.optString("adIdTimer_collapsibleTop", "")
        GetFirebase.adIdTimer_collapsibleBottom = jsonIds.optString("adIdTimer_collapsibleBottom", "")
        GetFirebase.adIdWidget_collapsibleTop = jsonIds.optString("adIdWidget_collapsibleTop", "")
        GetFirebase.adIdWidget_collapsibleBottom = jsonIds.optString("adIdWidget_collapsibleBottom", "")
    }
}
