package com.example.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object AppIntents {

    fun openDialer(context: Context): Boolean {
        return launchSafe(context, Intent(Intent.ACTION_DIAL))
    }

    fun openNavigation(context: Context, query: String = ""): Boolean {
        val uri = if (query.isBlank()) {
            Uri.parse("geo:0,0?q=")
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        }
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        return launchSafe(context, mapIntent)
    }

    fun openMusicApp(context: Context): Boolean {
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

    private fun launchSafe(context: Context, intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
