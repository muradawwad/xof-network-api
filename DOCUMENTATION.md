# xof-network-api Module Documentation

## Overview

The `xof-network-api` module defines the network abstraction layer for the XoF engine. It provides a platform-agnostic interface for HTTP operations and security controls.

## Purpose

This module:
- Defines the HttpClient interface for HTTP operations
- Provides request/response models
- Implements URL allowlist security
- Defines network configuration
- Provides error handling for network operations

## Key Components

### HttpClient Interface

**Location**: `src/commonMain/kotlin/com/xof/network/HttpClient.kt`

Platform-agnostic interface for HTTP operations.

```kotlin
interface HttpClient {
    suspend fun execute(
        request: HttpRequest, 
        config: NetworkConfig = NetworkConfig()
    ): HttpResponse
}
```

#### Methods

##### `suspend fun execute(request: HttpRequest, config: NetworkConfig): HttpResponse`

Executes an HTTP request and returns the response.

**Parameters**:
- `request`: HTTP request to execute
- `config`: Network configuration (security, timeouts, headers)

**Returns**: HttpResponse with status code, headers, and body

**Throws**: NetworkException on errors

### HttpRequest

**Location**: `src/commonMain/kotlin/com/xof/network/Models.kt`

Represents an HTTP request.

```kotlin
data class HttpRequest(
    val method: HttpMethod = HttpMethod.GET,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray? = null
)
```

**Fields**:
- `method`: HTTP method (GET, POST, PUT, DELETE)
- `url`: Request URL
- `headers`: HTTP headers
- `body`: Request body (optional)

**Example**:
```kotlin
HttpRequest(
    method = HttpMethod.POST,
    url = "https://api.example.com/data",
    headers = mapOf("Content-Type" to "application/json"),
    body = jsonString.toByteArray()
)
```

### HttpResponse

**Location**: `src/commonMain/kotlin/com/xof/network/Models.kt`

Represents an HTTP response.

```kotlin
data class HttpResponse(
    val statusCode: Int,
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray
)
```

**Fields**:
- `statusCode`: HTTP status code (200, 404, 500, etc.)
- `headers`: Response headers
- `body`: Response body as ByteArray

### HttpMethod

**Location**: `src/commonMain/kotlin/com/xof/network/Models.kt`

Enumeration of HTTP methods.

```kotlin
enum class HttpMethod { 
    GET, 
    POST, 
    PUT, 
    DELETE 
}
```

### NetworkConfig

**Location**: `src/commonMain/kotlin/com/xof/network/Models.kt`

Configuration for network operations.

```kotlin
data class NetworkConfig(
    val allowedHosts: Set<String> = emptySet(),      // URL allowlist
    val defaultHeaders: Map<String, String> = emptyMap(),  // Default headers
    val connectTimeoutMs: Long = 15_000,            // Connection timeout
    val readTimeoutMs: Long = 20_000,              // Read timeout
    val enableLogging: Boolean = false              // Enable request logging
)
```

**Fields**:
- `allowedHosts`: Set of allowed hostnames (empty = allow all)
- `defaultHeaders`: Headers added to all requests
- `connectTimeoutMs`: Connection timeout in milliseconds
- `readTimeoutMs`: Read timeout in milliseconds
- `enableLogging`: Enable debug logging

**Security**:
- If `allowedHosts` is empty, all hosts are allowed
- If `allowedHosts` is non-empty, only listed hosts are allowed
- URL host is extracted and checked before request

**Example**:
```kotlin
NetworkConfig(
    allowedHosts = setOf("api.example.com", "cdn.example.com"),
    defaultHeaders = mapOf("User-Agent" to "XoF-Engine/1.0"),
    connectTimeoutMs = 10_000,
    readTimeoutMs = 15_000,
    enableLogging = true
)
```

### NetworkException

**Location**: `src/commonMain/kotlin/com/xof/network/Models.kt`

Exception hierarchy for network errors.

```kotlin
sealed class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class DisallowedHost(val host: String, val url: String) : 
        NetworkException("Host '$host' not allowed for url '$url'")
    
    class HttpFailure(val statusCode: Int, val url: String, val bodyPreview: String? = null) :
        NetworkException("HTTP $statusCode for '$url'" + (bodyPreview?.let { " ($it)" } ?: ""))
    
    class Transport(message: String, cause: Throwable? = null) : 
        NetworkException(message, cause)
}
```

**Types**:
- `DisallowedHost`: URL host not in allowlist
- `HttpFailure`: HTTP error status (4xx, 5xx)
- `Transport`: Network/transport error (timeout, connection failed)

### Extension Functions

#### `suspend fun HttpClient.getBytes(...)`

Convenience function for GET requests returning ByteArray.

```kotlin
suspend fun HttpClient.getBytes(
    url: String,
    headers: Map<String, String> = emptyMap(),
    config: NetworkConfig = NetworkConfig()
): ByteArray
```

**Example**:
```kotlin
val bytes = httpClient.getBytes("https://api.example.com/data")
val json = bytes.decodeToString()
```

### URL Security

**Location**: `src/commonMain/kotlin/com/xof/network/UrlAllowlist.kt`

Functions for URL host extraction and validation.

#### `fun extractHost(url: String): String`

Extracts the hostname from a URL.

**Process**:
1. Removes scheme (http://, https://)
2. Extracts host:port
3. Removes port number
4. Returns hostname

**Example**:
```kotlin
extractHost("https://api.example.com:443/path?query=value")
// Returns: "api.example.com"
```

#### `fun requireAllowedHost(url: String, config: NetworkConfig)`

Validates that the URL host is in the allowlist.

**Throws**: `NetworkException.DisallowedHost` if host not allowed

**Behavior**:
- If `allowedHosts` is empty, allows all hosts
- Otherwise, checks if host is in allowlist

## Usage Examples

### Basic HTTP Request

```kotlin
val httpClient: HttpClient = KtorHttpClientFactory.create(networkConfig)

val request = HttpRequest(
    method = HttpMethod.GET,
    url = "https://api.example.com/data"
)

val response = httpClient.execute(request, networkConfig)
val json = response.body.decodeToString()
```

### POST Request with Body

```kotlin
val request = HttpRequest(
    method = HttpMethod.POST,
    url = "https://api.example.com/create",
    headers = mapOf("Content-Type" to "application/json"),
    body = jsonString.toByteArray()
)

val response = httpClient.execute(request, networkConfig)
```

### Using getBytes Extension

```kotlin
val bytes = httpClient.getBytes(
    url = "https://api.example.com/data",
    headers = mapOf("Authorization" to "Bearer token"),
    config = networkConfig
)
```

### Security Configuration

```kotlin
val networkConfig = NetworkConfig(
    allowedHosts = setOf(
        "api.example.com",
        "cdn.example.com"
    ),
    defaultHeaders = mapOf(
        "User-Agent" to "XoF-Engine/1.0",
        "Accept" to "application/json"
    ),
    connectTimeoutMs = 10_000,
    readTimeoutMs = 15_000,
    enableLogging = true
)
```

### Error Handling

```kotlin
try {
    val response = httpClient.execute(request, config)
    // Handle success
} catch (e: NetworkException.DisallowedHost) {
    // Host not in allowlist
    println("Disallowed host: ${e.host}")
} catch (e: NetworkException.HttpFailure) {
    // HTTP error (4xx, 5xx)
    println("HTTP ${e.statusCode}: ${e.url}")
} catch (e: NetworkException.Transport) {
    // Network error (timeout, connection failed)
    println("Transport error: ${e.message}")
}
```

## Platform Implementations

The HttpClient interface is implemented by platform-specific modules:

- **xof-network-ktor**: Ktor-based implementation (Android, iOS, Desktop)
- **xof-network-retrofit-android**: Retrofit implementation (Android only)
- **xof-network-urlsession-ios**: URLSession implementation (iOS only)

## Integration with FeatureEngine

The engine uses HttpClient for `http.getJson` data sources:

```kotlin
val engine = FeatureEngine(
    bytesStore = bytesStore,
    analytics = analytics,
    httpClient = KtorHttpClientFactory.create(networkConfig),
    networkConfig = networkConfig
)
```

When a screen has an `http.getJson` data source, the engine:
1. Resolves the URL (with bindings)
2. Validates host against allowlist
3. Makes HTTP GET request
4. Parses JSON response
5. Stores in dataStore

## Security Best Practices

1. **Always use allowlist**: Set `allowedHosts` in production
2. **Validate URLs**: Check URLs before making requests
3. **Use HTTPS**: Always use HTTPS for production APIs
4. **Set timeouts**: Configure appropriate timeouts
5. **Handle errors**: Gracefully handle network errors

## Testing

```kotlin
@Test
fun testUrlAllowlist() {
    val config = NetworkConfig(allowedHosts = setOf("api.example.com"))
    
    // Should allow
    requireAllowedHost("https://api.example.com/data", config)
    
    // Should throw
    assertThrows<NetworkException.DisallowedHost> {
        requireAllowedHost("https://evil.com/data", config)
    }
}

@Test
fun testHostExtraction() {
    assertEquals("api.example.com", extractHost("https://api.example.com:443/path"))
    assertEquals("example.com", extractHost("http://example.com"))
}
```

## Dependencies

- No external dependencies (pure Kotlin)
- Platform implementations depend on network libraries (Ktor, Retrofit, URLSession)

---

*Last updated: Based on XoF Engine v1.0*


