# Redfield Android App

Native Kotlin + Jetpack Compose client for the existing Quota Manager gateway API. The app UI supports English and Arabic with right-to-left layout when Arabic is selected. The language choice is saved on the device. It includes the existing dark mode, user/device settings, throttle badge, saved login flow, and custom launcher icon.

## Live traffic and usage update

- Overview shows aggregate download/upload traffic for the managed devices visible to the Quota Manager API.
- User cards show the user's period usage and aggregate traffic for that user's devices.
- Telemetry polling runs only while the app is foregrounded and the Overview or Users tab is selected. It polls `/api/dashboard` every 8 seconds but updates only dedicated Compose state for the traffic panel and user usage values; it does not set the full-screen loading state or replace the screen's main dashboard data.
- The server exposes `live_up` and `live_down` as byte deltas collected by its approximately 15-second maintenance sample. The app converts these deltas to **average Mbps over that latest sample window**, not an instantaneous physical-interface bitrate. Values normally change when the server publishes a new counter sample. Data is only for managed devices surfaced by the API; unregistered/static-IP bypass devices are not included.


## Arabic language and server-canonical 30-day forecast

- Settings includes a saved English/Arabic language choice; Arabic enables native Compose RTL direction and Android RTL support.
- Monitoring & Analytics reads the authenticated `GET /api/analytics/monitoring` endpoint. The gateway calculates all forecast fields once; the app does not calculate a separate average, depletion estimate, target pace, or renewal projection.
- The native card renders the same server fields as the web Overview: used, remaining, days left, 30-day average, projected remaining at renewal, risk, depletion timing, and recommended daily target.
- Daily usage bars use the server's own `date` and `total_gb` values, including zero-use days. Raw byte conversion is only a fallback and uses decimal GB (`1 GB = 1,000,000,000 bytes`).
- This requires the Redfield server Forecast API v2 fields: `target_daily_gb`, `projected_remaining_gb`, and `depletion_before_reset_days`, in addition to the core `forecast` and `daily_usage` values.

## Build with GitHub Actions

The workflow is at `.github/workflows/build-apk.yml`. Upload the contents of this project directory to the root of a private GitHub repository, preserving `.github/workflows/build-apk.yml`, then commit. The workflow uses Java 17, Android SDK platform/build tools, and Gradle to run `assembleDebug`, and uploads `app-debug.apk` as the `quota-manager-native-apk` artifact.

## Install

Download the `quota-manager-native-apk` artifact from a successful Actions run, extract the artifact ZIP, and install `app-debug.apk`. Debug APKs generated on different CI runs may use different debug-signing keys. If Android refuses to update the existing debug build because of a signature mismatch, uninstall the older debug build first, then install the new APK.

## Network/security notes

The app does not bundle the server database or backend. It connects to the configured server API. HTTP is allowed for a trusted private LAN; HTTP does not encrypt credentials or session traffic in transit, so do not expose the admin endpoint directly to the public internet. Saved credentials are encrypted using Android Keystore-backed AES-GCM in the app.


## Live traffic display

Redfield checks for a fresh dashboard sample every 3 seconds while Overview or Users is visible. The current backend publishes live byte deltas on its approximately 15-second maintenance tick, so Mbps is an average across that sample window; the Android app does not invent sub-second rates. True 1–2 second per-device rates require a separate lightweight server-side counter sampler.

The Users cards show native download/upload arrow icons and compact Mbps values (no Unicode arrow characters). The Android launcher label is Redfield.


## Redfield navigation update (2.7.0)

- The Overview top bar shows the Redfield icon and name. The server address is no longer repeated in the top bar.
- The bottom navigation now shows Overview, Users, Devices, and More.
- DNS rules are available under More and the More navigation item remains selected while using DNS, Network, Firewall, Logs, or Settings.
- Pressing Back from DNS returns to More.


## Redfield navigation polish (2.7.0)

- Overview's app bar now displays the custom app icon and the Redfield brand instead of the Overview heading.
- The server address is hidden from the app bar and from the More overview card; it remains editable in Settings.
- Bottom navigation is now Overview, Users, Devices, More. DNS rules are available from More only.
- DNS's nested screen has a back action to More, and the More tab remains selected for DNS and other administration pages.

## Redfield 3.1 native refresh

The native app restores the saved English/Arabic language selector in Settings. Arabic mode applies the Android Compose RTL layout direction across the app. The app shell, app bar, navigation bar, Overview hero, shared cards, user cards and device cards use the refreshed Redfield design system.

The Monitoring & Analytics screen requires the authenticated server endpoint `GET /api/analytics/monitoring`. Install the companion server API hotfix before using this screen with older gateway packages. The endpoint calculates the 30-calendar-day forecast on the server from metered household usage; Android renders the server result and does not calculate a replacement forecast locally. A missing endpoint is reported clearly rather than displaying fabricated numbers.

## Monitoring & Analytics

The native **Monitoring & Analytics** screen is available from **More** and uses authenticated server-owned monitoring data. It calls `GET /api/analytics/monitoring`, which must return `{ forecast: {...}, daily_usage: [...] }`; Android renders these values and does not calculate the forecast locally. If the endpoint is unavailable, the screen reports that state rather than showing a client-generated estimate.

The screen combines three read-only views:

- **Smart quota prediction**: estimates average metered GB/day from the latest available daily usage records (up to 30 days), then projects whether the remaining bundle is likely to last until the configured renewal. It is a rolling-average estimate, not a guarantee; short or incomplete history lowers confidence.
- **Device intelligence**: ranks managed devices by their metered usage in the current quota period and shows each device's share of its owning user's usage. This screen deliberately does not display live speed readings or DNS query/domain activity.
- **Daily usage trend**: displays a consistent seven-calendar-day view with a horizontal bar per day, including zero-usage days.

The screen uses the authenticated read-only APIs `/api/dashboard` and `/api/usage/daily`. Per-device usage figures are metered quota-period totals from the dashboard payload. No quota enforcement or accounting rules are changed by these analytics.


## WAN browser and navigation (2.9.3)

- Bottom navigation: Overview, Users, Devices, WAN, and More. User History is available from More.
- WAN embeds the router's own web interface in Android WebView and supports address navigation, back/forward, reload, JavaScript, DOM storage, cookies, zoom, file selection for uploads, downloads, and external links such as mailto/tel.
- Router authentication is handled by the router page itself; the app does not reuse the Redfield Quota API session.
- Default router address: `http://192.168.1.1`. It is saved on this device and can be changed from the WAN address field.
- The app interface is English-only. A previously stored Arabic selection is reset to English at startup.
