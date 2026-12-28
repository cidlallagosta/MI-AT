package com.example.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object AppIntents {

    fun openDialer(context: Context): Boolean {
        return launchSafe(context, Intent(Intent.ACTION_DIAL))
    }

    fun openNavigation(
        context: Context,
        query: String = "",
        preferredPackage: String = "",
    ): Boolean {
        val uri = if (query.isBlank()) {
            Uri.parse("geo:0,0?q=")
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        }

        if (preferredPackage.isNotBlank()) {
            if (query.isNotBlank()) {
                val targeted = Intent(Intent.ACTION_VIEW, uri).setPackage(preferredPackage)
                if (launchSafe(context, targeted)) return true
            }
            val launch = context.packageManager.getLaunchIntentForPackage(preferredPackage)
            if (launch != null && launchSafe(context, launch)) return true
        }

        val knownMaps = listOf(
            "com.google.android.apps.maps",
            "com.generalmagic.magicearth",
            "com.waze",
        )
        if (query.isNotBlank()) {
            for (pkg in knownMaps) {
                val targeted = Intent(Intent.ACTION_VIEW, uri).setPackage(pkg)
                if (launchSafe(context, targeted)) return true
            }
            if (launchSafe(context, Intent(Intent.ACTION_VIEW, uri))) return true
        }
        for (pkg in knownMaps) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null && launchSafe(context, launch)) return true
        }
        return launchSafe(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun openMusicApp(context: Context, preferredPackage: String = ""): Boolean {
        if (preferredPackage.isNotBlank()) {
            val launch = context.packageManager.getLaunchIntentForPackage(preferredPackage)
            if (launch != null && launchSafe(context, launch)) return true
        }
        val knownMedia = listOf(
            "com.miradio.v2",
            "com.aistudio.miradio.v2",
            "com.spotify.music",
            "com.audible.application",
            "com.syu.radio",
            "com.xyauto.radio",
            "com.android.fmradio",
        )
        for (pkg in knownMedia) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null && launchSafe(context, launch)) return true
        }
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MUSIC)
        }
        return launchSafe(context, intent)
    }

    fun openMessagesApp(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MESSAGING)
        }
        return launchSafe(context, intent) || launchSafe(
            context,
            Intent(Intent.ACTION_VIEW, Uri.parse("sms:"))
        )
    }

    fun openCalendarApp(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALENDAR)
        }
        return launchSafe(context, intent)
    }

    fun openAndroidAutoOrSettings(context: Context): Boolean {
        val gearhead = context.packageManager.getLaunchIntentForPackage(
            "com.google.android.projection.gearhead"
        )
        if (gearhead != null && launchSafe(context, gearhead)) {
            return true
        }
        val aaSettings = Intent("com.google.android.projection.gearhead.SETTINGS")
        if (launchSafe(context, aaSettings)) {
            return true
        }
        return launchSafe(context, Intent(Settings.ACTION_WIRELESS_SETTINGS)) ||
            launchSafe(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openCastSettings(context: Context): Boolean {
        return launchSafe(context, Intent(Settings.ACTION_CAST_SETTINGS)) ||
            launchSafe(context, Intent(Settings.ACTION_WIRELESS_SETTINGS))
    }

    fun openWifiSettings(context: Context): Boolean {
        return launchSafe(context, Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openBluetoothSettings(context: Context): Boolean {
        return launchSafe(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openHotspotSettings(context: Context): Boolean {
        val tethering = Intent().apply {
            setClassName("com.android.settings", "com.android.settings.TetherSettings")
        }
        return launchSafe(context, tethering) ||
            launchSafe(context, Intent(Settings.ACTION_WIRELESS_SETTINGS)) ||
            launchSafe(context, Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    /**
     * Returns to CAR-LAUNCHER-V2, stock XYAuto/Topway/FYT launcher, or Android HOME.
     */
    fun openCarLauncher(context: Context): Boolean {
        val knownLaunchers = listOf(
            "com.carlauncher.v2",
            "com.aistudio.carlauncher.v2",
            "com.xyauto.launcher",
            "com.tw.carlauncher",
            "com.syu.launcher",
            "com.ts.launcher",
        )
        for (pkg in knownLaunchers) {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null && launchSafe(context, intent)) return true
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        return launchSafe(context, homeIntent)
    }

    /**
     * Opens MI-RADIO-V2 or common XYAuto / Topway / FYT FM Radio packages.
     */
    fun openCarRadio(context: Context): Boolean {
        val knownRadios = listOf(
            "com.miradio.v2",
            "com.aistudio.miradio.v2",
            "com.syu.radio",
            "com.xyauto.radio",
            "com.tw.radio",
            "com.ts.mainui",
            "com.android.fmradio",
        )
        for (pkg in knownRadios) {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null && launchSafe(context, intent)) return true
        }
        return launchSafe(context, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC))
    }

    /**
     * Launches voice call / voice assistant intent (Llamada-por-voz fallback chain).
     */
    fun openVoiceCall(context: Context): Boolean {
        val voicePackages = listOf(
            "com.llamadaporvoz.app",
            "com.aistudio.llamadaporvoz",
        )
        for (pkg in voicePackages) {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null && launchSafe(context, intent)) return true
        }
        return launchSafe(context, Intent(Intent.ACTION_VOICE_COMMAND)) ||
            launchSafe(context, Intent(Intent.ACTION_ASSIST)) ||
            launchSafe(context, Intent(Intent.ACTION_DIAL))
    }

    /**
     * Launches system speech recognizer (Assistant / RecognizerIntent) or falls back to Llamada por voz.
     */
    fun openVoiceAssistantOrRecognizer(context: Context): Boolean {
        val recognizer = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "MI🤖AT")
        }
        if (launchSafe(context, Intent(Intent.ACTION_ASSIST))) return true
        if (launchSafe(context, Intent(Intent.ACTION_VOICE_COMMAND))) return true
        if (launchSafe(context, recognizer)) return true
        return openVoiceCall(context)
    }

    fun openInstalledApp(context: Context, packageName: String, activityName: String = ""): Boolean {
        if (activityName.isNotBlank()) {
            val explicit = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setClassName(packageName, activityName)
            }
            if (launchSafe(context, explicit)) return true
        }
        val fallback = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return launchSafe(context, fallback)
    }

    fun openSystemAppSettings(context: Context): Boolean {
        return launchSafe(context, Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)) ||
            launchSafe(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openNotificationListenerSettings(context: Context): Boolean {
        return launchSafe(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) ||
            launchSafe(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openOverlayPermissionSettings(context: Context): Boolean {
        return launchSafe(
            context,
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            ),
        ) || launchSafe(context, Intent(Settings.ACTION_SETTINGS))
    }

    private fun launchSafe(context: Context, intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
