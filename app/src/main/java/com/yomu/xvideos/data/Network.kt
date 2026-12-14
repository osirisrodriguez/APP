package com.yomu.xvideos.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** Tipo de conexión activa en el dispositivo. */
enum class ConnectionType { NONE, WIFI, CELLULAR, OTHER }

/** Utilidades de red basadas en ConnectivityManager (requiere ACCESS_NETWORK_STATE). */
object Network {

    fun type(context: Context): ConnectionType {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return ConnectionType.NONE
        val network = manager.activeNetwork ?: return ConnectionType.NONE
        val capabilities = manager.getNetworkCapabilities(network) ?: return ConnectionType.NONE
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return ConnectionType.NONE
        }
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.CELLULAR
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.OTHER
            else -> ConnectionType.OTHER
        }
    }

    fun isOnline(context: Context): Boolean = type(context) != ConnectionType.NONE

    fun isWifi(context: Context): Boolean = type(context) == ConnectionType.WIFI

    fun isCellular(context: Context): Boolean = type(context) == ConnectionType.CELLULAR
}
