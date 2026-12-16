package org.neteinstein.wifidoctor.core.model

import kotlin.math.abs

/**
 * Whether [other] is broadcast by the same radio as this access point: another SSID that one router sends
 * on the same channel, such as a guest network or an ISP's public hotspot (MEO WiFi, NOS_WIFI_Fon, …).
 *
 * Such a network is not a neighbour: it moves whenever this one does. Counting it as interference makes
 * the current channel look busy wherever the router is, so the advice would send it away and, once there,
 * straight back. Routers give these virtual access points BSSIDs a few apart, usually in the last octet,
 * often with the first octet changed too (locally administered addresses), so the first octet is ignored
 * and the other five must be within [MAX_VIRTUAL_BSSID_SPAN] of each other. Coming from one antenna, they
 * also reach the phone equally strong, which tells them apart from neighbours whose routers happen to have
 * nearby addresses.
 */
fun WifiNetwork.sharesRadioWith(other: WifiNetwork): Boolean {
    if (band != other.band || channel != other.channel || occupiedRanges != other.occupiedRanges) return false
    if (abs(rssiDbm - other.rssiDbm) > MAX_SIGNAL_GAP_DB) return false
    if (bssid.equals(other.bssid, ignoreCase = true)) return false
    val mine = bssidTail(bssid) ?: return false
    val theirs = bssidTail(other.bssid) ?: return false
    return abs(mine - theirs) <= MAX_VIRTUAL_BSSID_SPAN
}

/**
 * The radios among [networks] the user controls: their own access points and every other network one of
 * them broadcasts ([sharesRadioWith]). Those all move together, so none is interference to the others.
 */
fun OwnedNetworks.radiosIn(networks: List<WifiNetwork>): List<WifiNetwork> {
    val own = networks.filter(::isOwned)
    return networks.filter { network -> isOwned(network) || own.any { it.sharesRadioWith(network) } }
}

/** How far apart the BSSIDs of one radio's virtual access points can be. */
private const val MAX_VIRTUAL_BSSID_SPAN = 15L

/** How much the signals of one radio's virtual access points can differ, allowing for scan noise. */
private const val MAX_SIGNAL_GAP_DB = 6

private const val BSSID_OCTETS = 6
private const val HEX = 16
private const val OCTET_BITS = 8

/** The last five octets of a BSSID as a number, or `null` when it is not a MAC address. */
private fun bssidTail(bssid: String): Long? {
    val octets = bssid.split(':', '-')
    if (octets.size != BSSID_OCTETS || octets.any { it.length != 2 }) return null
    return octets.drop(1).fold(0L) { tail, octet -> (tail shl OCTET_BITS) or (octet.toIntOrNull(HEX) ?: return null).toLong() }
}
