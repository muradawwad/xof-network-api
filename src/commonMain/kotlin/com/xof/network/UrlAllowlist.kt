package com.xof.network

/**
 * KMP-safe host parsing (simple, but reliable enough for allowlist checks).
 */
fun extractHost(url: String): String {
    val noScheme = url.substringAfter("://", url)
    val hostPort = noScheme.substringBefore('/')
    return hostPort.substringBefore(':')
}

fun requireAllowedHost(url: String, config: NetworkConfig) {
    if (config.allowedHosts.isEmpty()) return
    val host = extractHost(url)
    if (!config.allowedHosts.contains(host)) {
        throw NetworkException.DisallowedHost(host = host, url = url)
    }
}
