package com.xof.network

/** Lightweight request model used by the engine. */
data class HttpRequest(
    val method: HttpMethod = HttpMethod.GET,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray? = null
)

enum class HttpMethod { GET, POST, PUT, DELETE }

/** Lightweight response model returned by clients. */
data class HttpResponse(
    val statusCode: Int,
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray
)

/**
 * Shared config (used by all implementations).
 *
 * - If [allowedHosts] is empty => allow any host.
 * - Otherwise, [url] host must be in the allowlist.
 */
data class NetworkConfig(
    val allowedHosts: Set<String> = emptySet(),
    val defaultHeaders: Map<String, String> = emptyMap(),
    val connectTimeoutMs: Long = 15_000,
    val readTimeoutMs: Long = 20_000,
    val enableLogging: Boolean = false
)

sealed class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class DisallowedHost(val host: String, val url: String) : NetworkException("Host '$host' not allowed for url '$url'")
    class HttpFailure(val statusCode: Int, val url: String, val bodyPreview: String? = null) :
        NetworkException("HTTP $statusCode for '$url'" + (bodyPreview?.let { " ($it)" } ?: ""))
    class Transport(message: String, cause: Throwable? = null) : NetworkException(message, cause)
}
