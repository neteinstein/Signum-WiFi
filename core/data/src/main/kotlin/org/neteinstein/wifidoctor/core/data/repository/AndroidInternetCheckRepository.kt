@file:ExcludeFromCoverage

package org.neteinstein.wifidoctor.core.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.neteinstein.wifidoctor.core.domain.repository.InternetCheckRepository
import org.neteinstein.wifidoctor.core.model.ExcludeFromCoverage

/**
 * Asks a connectivity-check server for an empty `204` over the active network, the same test Android
 * runs itself. A captive portal answers with a page instead, and a dead uplink does not answer at all.
 */
internal class AndroidInternetCheckRepository(private val context: Context, private val ioDispatcher: CoroutineDispatcher) :
    InternetCheckRepository {
    override suspend fun hasInternetAccess(): Boolean = withContext(ioDispatcher) {
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        val network = connectivity.activeNetwork ?: return@withContext false
        if (connectivity.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true) {
            return@withContext false
        }
        runCatching {
            val connection = network.openConnection(URL(CHECK_URL)) as HttpURLConnection
            try {
                connection.connectTimeout = TIMEOUT_MILLIS
                connection.readTimeout = TIMEOUT_MILLIS
                connection.instanceFollowRedirects = false
                connection.useCaches = false
                connection.responseCode == HttpURLConnection.HTTP_NO_CONTENT
            } finally {
                connection.disconnect()
            }
        }.getOrDefault(false)
    }

    private companion object {
        const val CHECK_URL = "https://connectivitycheck.gstatic.com/generate_204"
        const val TIMEOUT_MILLIS = 5_000
    }
}
