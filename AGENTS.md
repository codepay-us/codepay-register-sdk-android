# AGENTS.md

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK (SDK module)
./gradlew :codepay_register_sdk:assembleRelease
```

- Uses `gradlew.bat` on Windows, `gradlew` on macOS/Linux
- **Windows**: `local.properties` must contain valid `sdk.dir` path (currently hardcoded to `C:\\InstallSoftware\\AndroidStudioSDK`)

## Environment Requirements

- **Java**: JDK 11
- **Kotlin**: 1.3.41
- **Gradle**: 6.5 (via wrapper)
- **Android Gradle Plugin**: 4.1.2
- **Android Studio**: Giraffe | 2022.3.1 Patch 3
- **Android SDK**: API 29 build-tools, minSdkVersion 21/27 depending on module

## Project Structure

```
codepay-register-sdk-android/
├── app/                          # Demo application (depends on SDK)
│   └── src/main/java/com/codepay/register/sdk/demo/
│       ├── MainActivity.kt        # Entry point
│       ├── PaymentActivity.kt     # Sale transaction demo
│       ├── RefundActivity.kt
│       ├── QueryActivity.kt
│       └── ...
└── codepay_register_sdk/         # SDK library module (published to Maven)
    └── src/main/java/com/codepay/register/sdk/
        ├── client/
        │   ├── ECRHubClient.java       # Singleton WebSocket client
        │   ├── ECRHubConfig.java
        │   └── payment/
        │       ├── Payment.java
        │       └── WlanPayment.java
        ├── device/
        │   ├── ECRHubWebSocketDiscoveryService.java  # mDNS device discovery
        │   └── ECRHubDevice.java
        └── listener/
            ├── ECRHubConnectListener.java
            ├── ECRHubPairListener.java
            └── ECRHubResponseCallBack.java
```

## Key SDK APIs

```kotlin
// Initialize client (Application class)
val config = ECRHubConfig()
mClient = ECRHubClient.getInstance()
mClient.init(config, connectListener, context, ECRHubType.WLAN)

// Connect to POS terminal
mClient.connect("ws://xxxxxx")

// Payment operations
mClient.payment.sale(params, callback)      // Sale
mClient.payment.cancel(params, callback)    // Void
mClient.payment.refund(params, callback)    // Refund
mClient.payment.query(params, callback)     // Query
mClient.payment.auth(params, callback)      // Pre-auth
mClient.payment.completion(params, callback) // Pre-auth completion
mClient.payment.close(params, callback)     // Batch close

// Device discovery (mDNS)
val discoveryService = ECRHubWebSocketDiscoveryService(context)
discoveryService.start(pairListener)
discoveryService.stop()
```

## SDK Dependencies

| Library | Version |
|---------|---------|
| OkHttp | 4.9.2 |
| Java-WebSocket | 1.4.0 |
| Retrofit | 2.7.1 |
| fastjson (retrofit converter) | 2.1.0 |
| jmdns | 3.5.9 |

## Notes

- **No tests exist** in this repository - only demo activities
- **No CI/CD** workflows (no `.github` directory)
- SDK is published via `maven-publish` plugin to JitPack/Maven Central as `com.github.codepay-us:codepay-register-sdk-android`
- `local.properties` contains local-only SDK path and **should not be committed** with real paths
- Demo app requires location permissions for mDNS discovery to work properly
