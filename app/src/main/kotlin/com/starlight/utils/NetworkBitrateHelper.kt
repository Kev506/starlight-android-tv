package com.starlight.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import java.io.File
import kotlin.math.roundToInt

enum class ConnectionType {
    ETHERNET,
    WIFI,
    CELLULAR,
    UNKNOWN
}

data class NetworkBitrateInfo(
    val connectionType: ConnectionType,
    val detectedLinkSpeedMbps: Int?,
    val maxBitrateKbps: Int,
)

object NetworkBitrateHelper {

    const val MIN_BITRATE_KBPS = 500
    const val ABSOLUTE_MAX_BITRATE_KBPS = 900_000
    const val MIN_ETHERNET_MAX_BITRATE_KBPS = 10_000
    const val MIN_WIFI_MAX_BITRATE_KBPS = 50_000
    const val MIN_CELLULAR_MAX_BITRATE_KBPS = 50_000

    const val DEFAULT_ETHERNET_MAX_BITRATE_KBPS = 350_000
    const val DEFAULT_WIFI_MAX_BITRATE_KBPS = 350_000
    const val DEFAULT_CELLULAR_MAX_BITRATE_KBPS = 150_000
    const val DEFAULT_UNKNOWN_MAX_BITRATE_KBPS = 350_000

    // Practical usable throughput ratios relative to physical link speed
    private const val ETHERNET_USABLE_RATIO = 0.90
    private const val WIFI_USABLE_RATIO = 0.60
    private const val CELLULAR_USABLE_RATIO = 0.70

    // AOSP EthernetTracker defaults to 100 Mbps when OEM overlays omit link speed
    private const val AOSP_DEFAULT_ETHERNET_KBPS = 100_000

    // Round dynamic max caps to clean 5 Mbps increments (exact multiple of 500 Kbps & 1000 Kbps)
    private const val CAP_ROUNDING_STEP_KBPS = 5_000

    private val VALID_IFACE_REGEX = Regex("^[a-zA-Z0-9._-]+$")

    fun detectMaxBitrate(context: Context): NetworkBitrateInfo {
        val connectivityManager =
            (context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager)
                ?: return fallbackInfo(ConnectionType.UNKNOWN, DEFAULT_UNKNOWN_MAX_BITRATE_KBPS)

        val activeNetwork = connectivityManager.activeNetwork
            ?: return fallbackInfo(ConnectionType.UNKNOWN, DEFAULT_UNKNOWN_MAX_BITRATE_KBPS)

        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            ?: return fallbackInfo(ConnectionType.UNKNOWN, DEFAULT_UNKNOWN_MAX_BITRATE_KBPS)

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                detectEthernetInfo(connectivityManager, activeNetwork, capabilities)
            }

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                detectWifiInfo(context, capabilities)
            }

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                detectCellularInfo(capabilities)
            }

            else -> {
                fallbackInfo(ConnectionType.UNKNOWN, DEFAULT_UNKNOWN_MAX_BITRATE_KBPS)
            }
        }
    }

    private fun detectEthernetInfo(
        connectivityManager: ConnectivityManager,
        network: Network,
        capabilities: NetworkCapabilities
    ): NetworkBitrateInfo {
        val ifaceName = connectivityManager.getLinkProperties(network)?.interfaceName ?: "eth0"
        val sysfsSpeedMbps = readEthernetSysfsSpeedMbps(ifaceName)
        val downstreamKbps = capabilities.linkDownstreamBandwidthKbps

        val linkSpeedMbps: Int?
        val maxBitrateKbps: Int
        when {
            sysfsSpeedMbps != null && sysfsSpeedMbps > 0 -> {
                linkSpeedMbps = sysfsSpeedMbps
                maxBitrateKbps = computeMaxBitrateKbps(
                    linkSpeedMbps = sysfsSpeedMbps,
                    usableRatio = ETHERNET_USABLE_RATIO,
                    minCapKbps = MIN_ETHERNET_MAX_BITRATE_KBPS,
                    maxCapKbps = ABSOLUTE_MAX_BITRATE_KBPS
                )
            }

            // If sysfs is blocked by SELinux, trust NetworkCapabilities only when it differs
            // from AOSP's hardcoded 100 Mbps placeholder (e.g., OEM explicitly reported 1 Gbps).
            downstreamKbps > AOSP_DEFAULT_ETHERNET_KBPS -> {
                val speedMbps = downstreamKbps / 1000
                linkSpeedMbps = speedMbps
                maxBitrateKbps = computeMaxBitrateKbps(
                    linkSpeedMbps = speedMbps,
                    usableRatio = ETHERNET_USABLE_RATIO,
                    minCapKbps = MIN_ETHERNET_MAX_BITRATE_KBPS,
                    maxCapKbps = ABSOLUTE_MAX_BITRATE_KBPS
                )
            }

            else -> {
                linkSpeedMbps = null
                maxBitrateKbps = DEFAULT_ETHERNET_MAX_BITRATE_KBPS
            }
        }

        LimeLog.info(
            "NetworkBitrateHelper: Ethernet iface=$ifaceName, sysfsMbps=$sysfsSpeedMbps, " +
                "downstreamKbps=$downstreamKbps -> maxBitrateKbps=$maxBitrateKbps"
        )

        return NetworkBitrateInfo(
            connectionType = ConnectionType.ETHERNET,
            detectedLinkSpeedMbps = linkSpeedMbps,
            maxBitrateKbps = maxBitrateKbps
        )
    }

    private fun detectWifiInfo(
        context: Context,
        capabilities: NetworkCapabilities
    ): NetworkBitrateInfo {
        val wifiInfo = extractWifiInfo(context, capabilities)
        val linkSpeedMbps = extractBestWifiSpeedMbps(wifiInfo)

        val maxBitrateKbps = when {
            linkSpeedMbps != null && linkSpeedMbps > 0 -> {
                computeMaxBitrateKbps(
                    linkSpeedMbps = linkSpeedMbps,
                    usableRatio = WIFI_USABLE_RATIO,
                    minCapKbps = MIN_WIFI_MAX_BITRATE_KBPS,
                    maxCapKbps = ABSOLUTE_MAX_BITRATE_KBPS
                )
            }

            else -> {
                inferWifiCapFromStandard(wifiInfo)
                    ?: capabilities.linkDownstreamBandwidthKbps
                        .takeIf { it > 0 }
                        ?.let { kbps ->
                            computeMaxBitrateKbps(
                                linkSpeedMbps = kbps / 1000,
                                usableRatio = WIFI_USABLE_RATIO,
                                minCapKbps = MIN_WIFI_MAX_BITRATE_KBPS,
                                maxCapKbps = ABSOLUTE_MAX_BITRATE_KBPS
                            )
                        }
                    ?: DEFAULT_WIFI_MAX_BITRATE_KBPS
            }
        }

        LimeLog.info(
            "NetworkBitrateHelper: Wi-Fi linkSpeedMbps=$linkSpeedMbps, " +
                "downstreamKbps=${capabilities.linkDownstreamBandwidthKbps} -> maxBitrateKbps=$maxBitrateKbps"
        )

        return NetworkBitrateInfo(
            connectionType = ConnectionType.WIFI,
            detectedLinkSpeedMbps = linkSpeedMbps,
            maxBitrateKbps = maxBitrateKbps
        )
    }

    private fun detectCellularInfo(capabilities: NetworkCapabilities): NetworkBitrateInfo {
        val downstreamKbps = capabilities.linkDownstreamBandwidthKbps
        val linkSpeedMbps = (downstreamKbps / 1000).takeIf { it > 0 }
        val maxBitrateKbps = linkSpeedMbps?.let { speedMbps ->
            computeMaxBitrateKbps(
                linkSpeedMbps = speedMbps,
                usableRatio = CELLULAR_USABLE_RATIO,
                minCapKbps = MIN_CELLULAR_MAX_BITRATE_KBPS,
                maxCapKbps = DEFAULT_CELLULAR_MAX_BITRATE_KBPS
            )
        } ?: DEFAULT_CELLULAR_MAX_BITRATE_KBPS

        LimeLog.info(
            "NetworkBitrateHelper: Cellular downstreamKbps=$downstreamKbps -> maxBitrateKbps=$maxBitrateKbps"
        )

        return NetworkBitrateInfo(
            connectionType = ConnectionType.CELLULAR,
            detectedLinkSpeedMbps = linkSpeedMbps,
            maxBitrateKbps = maxBitrateKbps
        )
    }

    private fun extractWifiInfo(context: Context, capabilities: NetworkCapabilities): WifiInfo? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (capabilities.transportInfo as? WifiInfo)?.let { return it }
        }
        val wifiManager =
            context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        @Suppress("DEPRECATION")
        return runCatching { wifiManager?.connectionInfo }.getOrNull()
    }

    private fun extractBestWifiSpeedMbps(wifiInfo: WifiInfo?): Int? {
        if (wifiInfo == null) return null

        val candidates = mutableListOf<Int>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val maxSupportedRx = wifiInfo.maxSupportedRxLinkSpeedMbps
            if (maxSupportedRx != WifiInfo.LINK_SPEED_UNKNOWN && maxSupportedRx > 0) {
                candidates += maxSupportedRx
            }
        }
        val rxSpeed = wifiInfo.rxLinkSpeedMbps
        if (rxSpeed != WifiInfo.LINK_SPEED_UNKNOWN && rxSpeed > 0) {
            candidates += rxSpeed
        }
        val txSpeed = wifiInfo.linkSpeed
        if (txSpeed != WifiInfo.LINK_SPEED_UNKNOWN && txSpeed > 0) {
            candidates += txSpeed
        }
        return candidates.maxOrNull()
    }

    private fun inferWifiCapFromStandard(wifiInfo: WifiInfo?): Int? {
        if (wifiInfo == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            wifiInfo.wifiStandard == ScanResult.WIFI_STANDARD_11BE
        ) {
            return ABSOLUTE_MAX_BITRATE_KBPS
        }

        return when (wifiInfo.wifiStandard) {
            ScanResult.WIFI_STANDARD_11AX -> 600_000
            ScanResult.WIFI_STANDARD_11AC -> 350_000
            ScanResult.WIFI_STANDARD_11N -> 100_000
            else -> null
        }
    }

    private fun readEthernetSysfsSpeedMbps(ifaceName: String): Int? {
        if (!VALID_IFACE_REGEX.matches(ifaceName)) return null
        return runCatching {
            File("/sys/class/net/$ifaceName/speed")
                .readText()
                .trim()
                .toIntOrNull()
                ?.takeIf { it > 0 }
        }.getOrNull()
    }

    internal fun computeMaxBitrateKbps(
        linkSpeedMbps: Int,
        usableRatio: Double,
        minCapKbps: Int,
        maxCapKbps: Int = ABSOLUTE_MAX_BITRATE_KBPS
    ): Int {
        val rawKbps = (linkSpeedMbps.toDouble() * 1000.0 * usableRatio).roundToInt()
        val roundedKbps =
            ((rawKbps.toDouble() / CAP_ROUNDING_STEP_KBPS).roundToInt()) * CAP_ROUNDING_STEP_KBPS
        return roundedKbps.coerceIn(minCapKbps, maxCapKbps)
    }

    private fun fallbackInfo(connectionType: ConnectionType, maxBitrateKbps: Int) =
        NetworkBitrateInfo(
            connectionType = connectionType,
            detectedLinkSpeedMbps = null,
            maxBitrateKbps = maxBitrateKbps
        )
}
