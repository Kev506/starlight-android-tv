package com.starlight.video_player.player.utils

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresPermission

/** Class used to observe changes to network state */
internal class NetworkObserver(private val context: Context) {

    interface Listener {
        fun onNetworkAvailable()
        fun onNetworkUnavailable()
    }

    val listeners = mutableListOf<Listener>()

    private var networkBroadcastReceiver: NetworkBroadcastReceiver? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    /** Start observing network changes */
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    fun observeNetwork() {
        doObserveNetwork(context)
    }

    /** Stop observing network changes and cleanup */
    fun destroy() {
        // Min API for `unregisterNetworkCallback` is L, but we use `registerDefaultNetworkCallback` only for N and above.
        val callback = networkCallback ?: return
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        connectivityManager.unregisterNetworkCallback(callback)

        listeners.clear()
        networkCallback = null
        networkBroadcastReceiver = null
    }

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    private fun doObserveNetwork(context: Context) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            private val mainThreadHandler = Handler(Looper.getMainLooper())
            override fun onAvailable(network: Network) {
                // the callback is not on the main thread
                mainThreadHandler.post {
                    listeners.forEach { it.onNetworkAvailable() }
                }
            }

            override fun onLost(network: Network) {
                // the callback is not on the main thread
                mainThreadHandler.post {
                    listeners.forEach { it.onNetworkUnavailable() }
                }
            }
        }
        networkCallback = callback

        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        connectivityManager.registerDefaultNetworkCallback(callback)
    }

}

/** Broadcast receiver used to react to changes in internet connectivity */
private class NetworkBroadcastReceiver(
    private val onNetworkAvailable: () -> Unit,
    private val onNetworkUnavailable: () -> Unit
) : BroadcastReceiver() {

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    override fun onReceive(context: Context, intent: Intent) {
        if (isConnectedToInternet(context)) {
            onNetworkAvailable()
        } else {
            onNetworkUnavailable()
        }
    }
}

@RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
fun isConnectedToInternet(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork = connectivityManager.activeNetwork
    val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)

    return networkCapabilities != null && networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

