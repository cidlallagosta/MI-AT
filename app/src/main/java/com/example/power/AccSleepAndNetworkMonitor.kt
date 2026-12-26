package com.example.power

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.core.content.ContextCompat

/**
 * Monitors ACC OFF / ACC ON (deep sleep via ACTION_SCREEN_OFF / ACTION_SCREEN_ON)
 * and network reconnect transitions via ConnectivityManager.NetworkCallback.
 * Designed for Unisoc SC9863A (XYAuto / Topway / FYT) head units to prevent battery drain.
 */
class AccSleepAndNetworkMonitor(
    context: Context,
    private val onAccSleep: () -> Unit,
    private val onAccWake: () -> Unit,
    private val onNetworkChanged: (isOnline: Boolean) -> Unit,
) {
    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private var screenReceiverRegistered = false
    private var networkCallbackRegistered = false
    private var lastKnownOnline = isCurrentlyOnline()

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> onAccSleep()
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> onAccWake()
            }
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            if (!lastKnownOnline) {
                lastKnownOnline = true
                onNetworkChanged(true)
            }
        }

        override fun onLost(network: Network) {
            val stillOnline = isCurrentlyOnline()
            if (lastKnownOnline != stillOnline) {
                lastKnownOnline = stillOnline
                onNetworkChanged(stillOnline)
            }
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            val online = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            if (online != lastKnownOnline) {
                lastKnownOnline = online
                onNetworkChanged(online)
            }
        }
    }

    fun start() {
        if (!screenReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            runCatching {
                ContextCompat.registerReceiver(
                    appContext,
                    screenReceiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED,
                )
                screenReceiverRegistered = true
            }
        }

        val cm = connectivityManager
        if (!networkCallbackRegistered && cm != null) {
            runCatching {
                cm.registerDefaultNetworkCallback(networkCallback)
                networkCallbackRegistered = true
            }
        }
    }

    fun stop() {
        if (screenReceiverRegistered) {
            runCatching { appContext.unregisterReceiver(screenReceiver) }
            screenReceiverRegistered = false
        }
        val cm = connectivityManager
        if (networkCallbackRegistered && cm != null) {
            runCatching { cm.unregisterNetworkCallback(networkCallback) }
            networkCallbackRegistered = false
        }
    }

    fun isCurrentlyOnline(): Boolean {
        val cm = connectivityManager ?: return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
