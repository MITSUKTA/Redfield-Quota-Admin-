# Quota Manager Native Android App

This is a separate, native Android client for the existing Quota Manager server. It uses Kotlin and Jetpack Compose; it does not embed the website in a WebView.

## Features

- Native English-only interface: Overview, Devices, Users, DNS, Network, Firewall, System Logs, and Settings.
- Connects to the existing Quota Manager REST API.
- Persistent sign-in using the server-issued `qmsession` token, encrypted with the Android Keystore.
- Supports the server's optional two-factor login flow.
- Device controls: search, access block/unblock, quota top-up, create and remove device.
- User controls: search, access block/unblock, quota top-up, create user.
- DNS rules: list, enable/disable, add and delete manual rules.
- Network settings: shaping rates, VPN share and randomized-MAC policy.
- Firewall status, temporary IP bans/unbans and recent server logs.
- Configurable server URL.

## Build an APK with GitHub Actions

1. Create a new **private** GitHub repository.
2. Extract this ZIP on your computer.
3. Upload the **contents** of the `QuotaManagerNative` folder to the repository root, including `.github/workflows/build-apk.yml`.
4. Commit the files. The `Build Quota Manager Native APK` workflow should start automatically.
5. Open **Actions**, choose the latest successful run, and download the `quota-manager-native-apk` artifact.
6. Extract the downloaded artifact ZIP to get `app-debug.apk`.

The GitHub Actions workflow builds the debug APK using Java 17, Gradle 8.9, Android SDK platform 35, and build tools 35.0.0.

## Server setup

- The default server URL is `http://192.168.1.100:8080`. Change it on the sign-in screen if your server uses a different address or port.
- The phone and server must be able to reach one another. A private LAN address normally requires the phone to be connected to the same network.
- HTTP traffic is not encrypted. Use it only on a trusted private network. For remote access, configure HTTPS and do not expose the administration API directly to the public internet.
- The backend currently maintains one active administrator session token; another login from a different client may invalidate the app's stored session.
- This project is a native client, not a copy of the server. The existing server and API must remain online for administration actions to work.

## Important

The current version implements common administration operations exposed by the source API. It intentionally does not include server credentials, the server database, backend code, or secrets in the APK. Test changes against the server before relying on them for critical network access.
