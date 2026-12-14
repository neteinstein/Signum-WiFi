package org.neteinstein.wifidoctor.core.domain.repository

interface InternetCheckRepository {
    /** Whether the active network really reaches the internet: a captive portal or a dead uplink answers `false`. */
    suspend fun hasInternetAccess(): Boolean
}
