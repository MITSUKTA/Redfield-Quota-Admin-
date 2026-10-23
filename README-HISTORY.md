# Redfield History analytics

This branch adds a native **History** destination to the bottom navigation. It calls the authenticated Quota Manager APIs:

- `GET /api/history/users?days=30&limit=100`
- `GET /api/users/{user_id}/history/analytics?days=30`

Supported windows: 24 hours, 3 days, 7 days, 14 days, and 30 days. The screen displays DNS query counts, known application/service share, unclassified queries, top websites, and top application/service groups, where returned by the server.

**Interpretation:** these are DNS query counts and domain-classification insights. They must not be labeled as MB/GB consumption or as definitive proof of foreground app use. Existing login/session handling is reused through the app's authenticated API client.

The screen is English-only and uses the existing Material 3 palette, dark/light theme, and spacing conventions.
