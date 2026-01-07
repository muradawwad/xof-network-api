# xof-network-api

A minimal Kotlin Multiplatform (KMP) network contract used by XoF engine.

This module contains only interfaces + small shared utilities, so the app can plug any HTTP stack:
- Ktor (multiplatform)
- Retrofit/OkHttp (Android)
- NSURLSession (iOS)

Coordinates:
- group: `com.xof`
- artifact: `xof-network-api`
- version: `0.1.0`
