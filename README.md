# Redfield Android App

Native Kotlin + Jetpack Compose client for the Quota Manager gateway API.

## Language and interface

- English and Egyptian Arabic are supported throughout the native interface.
- Arabic uses natural Egyptian wording (عامية مصرية) and right-to-left layout.
- Technical identifiers and protocol names (IP, MAC, DNS, PPPoE, WAN, VPN, Mbps) stay unchanged for clarity.
- The native visual system follows the Redfield web dashboard: deep navy surfaces, cobalt actions, rounded status cards, and consistent spacing.
- Theme, palette, gauge, language, navigation, and existing server/API behavior remain local/native.

## Screens

- Network Quality: live Ping/P95/jitter/packet-loss status, general and game tests, manual monitoring cycle, worker health, monitoring settings, target readings, 24-hour history, state events and latency trend.

- Overview: monthly quota, remaining allowance, daily usage and live managed-device traffic.
- Users and Devices: account/device policy, quotas, speed limits and connection controls.
- WAN: router/PPPoE/DSL state and existing router controls.
- More: DNS, network, firewall, system logs, quota accounts, analytics, browsing history, appearance and settings.
- Analytics and User History are native Compose screens and share Egyptian Arabic wording when Arabic is enabled.

## Build

The GitHub Actions workflow at `.github/workflows/build-apk.yml` builds the debug APK with Java 17, Android SDK 35 and Gradle 8.9.

The build runs `gradle --no-daemon assembleDebug` and uploads `app-debug.apk` as `redfield-native-apk`.

## Install

Download the `redfield-native-apk` artifact from a successful Actions run, extract it and install `app-debug.apk`. Debug APKs from different runs may use different signing keys.

## Network and security

The app connects to the configured Quota Manager gateway API and does not bundle the server database or backend. HTTP is permitted for a trusted private LAN only; do not expose the admin endpoint directly to the public internet. Saved credentials use Android Keystore-backed AES-GCM encryption.

## Stable Android updates

Redfield Android builds use a fixed project signing key from `signing/redfield-debug.keystore`, matching the Quota app workflow. The repository must remain private. The first APK signed with this key replaces the earlier temporary-debug-signed APK once; subsequent builds install over the app without uninstalling.
