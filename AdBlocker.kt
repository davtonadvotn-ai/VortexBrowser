package com.vortex.browser

import java.util.Locale

/**
 * Lightweight starter filter. This is a small domain deny-list, not a complete
 * EasyList implementation. Add/maintain domains carefully to reduce false positives.
 */
class AdBlocker {
    private val blockedDomains = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adnxs.com",
        "adsrvr.org",
        "advertising.com",
        "adform.net",
        "taboola.com",
        "outbrain.com",
        "scorecardresearch.com",
        "quantserve.com",
        "zedo.com",
        "criteo.com",
        "amazon-adsystem.com",
        "adcolony.com",
        "unityads.unity3d.com",
        "applovin.com"
    )

    fun isBlocked(host: String): Boolean {
        val normalized = host.lowercase(Locale.ROOT).trimEnd('.')
        if (normalized.isBlank()) return false
        return blockedDomains.any { normalized == it || normalized.endsWith(".$it") }
    }
}
