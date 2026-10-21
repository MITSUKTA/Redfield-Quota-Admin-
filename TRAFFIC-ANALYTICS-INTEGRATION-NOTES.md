# Per-user traffic analytics integration

This branch adds a user-detail analytics panel to Redfield. It intentionally consumes a read-only Quota Manager endpoint and does not change quota enforcement.

## Endpoint contract required from the Quota Manager backend

GET /api/analytics/users/{user_id}?days=7

Response:
{
  "user_id": 12,
  "period_days": 7,
  "items": [
    {
      "category": "Social networks / messaging",
      "app": "WhatsApp",
      "basis": "SNI/domain",
      "bytes": 21820000,
      "download_bytes": 21225000,
      "upload_bytes": 595000,
      "flows": 3,
      "confidence": "direct"
    }
  ]
}

## Required backend semantics

- Resolve a user by Quota Manager's existing user ID and aggregate across only devices currently or historically assigned to that user, using the device-to-user association from the server's authoritative database.
- Keep analytics in the separate quota-traffic-analytics database. Do not modify the quota database's usage, counters, quota units, blocking policy, nftables or tc rules.
- Treat the existing daily_totals/daily_categories analytics as read-only source data. Do not run nDPI in the API request.
- Return app/category aggregate bytes, download/upload bytes, provenance (SNI/domain, DNS estimate/domain, nDPI app protocol, visible but unmapped, unknown), and quality totals from the collector's recorded windows.
- Never attribute Unattributed (capture mismatch) to an app. Keep that traffic visible separately as an unassigned/quality metric.
- Mark unknown/poor-quality windows in the response. Avoid describing an estimated DNS IP match as proven domain ownership.
- Require the same authenticated Quota Manager admin session as other /api/* endpoints. Do not expose a separate port or unauthenticated dashboard.
- The endpoint does not yet exist on the server based on the inspected Redfield repository alone; until the backend implements this contract, the app will display the API error and existing quota controls remain unchanged.
