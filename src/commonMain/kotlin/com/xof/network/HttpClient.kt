package com.xof.network

/**
 * Small pluggable contract.
 * The engine depends only on this interface.
 */
interface HttpClient {
    suspend fun execute(request: HttpRequest, config: NetworkConfig = NetworkConfig()): HttpResponse
}

suspend fun HttpClient.getBytes(
    url: String,
    headers: Map<String, String> = emptyMap(),
    config: NetworkConfig = NetworkConfig()
): ByteArray = execute(HttpRequest(HttpMethod.GET, url, headers), config).body
