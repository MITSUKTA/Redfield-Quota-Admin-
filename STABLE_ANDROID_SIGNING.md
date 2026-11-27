# Redfield stable Android signing

The stable release application ID is `com.ahmed.quotamanager.nativeapp`.

The currently installed debug app uses the separate `.debug` application ID and temporary Android debug signing. Uninstall that old debug app once before installing the first stable release. Later stable releases signed with this keystore can be installed as in-place updates.

## GitHub Actions repository secrets

- `REDFIELD_KEYSTORE_BASE64`: Base64 encoding of the supplied `redfield-release.jks`.
- `REDFIELD_KEYSTORE_PASSWORD`: password supplied privately with the keystore.
- `REDFIELD_KEY_ALIAS`: `redfield-release`.
- `REDFIELD_KEY_PASSWORD`: same password as the keystore password.

PowerShell command to copy the Base64 content:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$env:USERPROFILE\Downloads\redfield-release.jks")) | Set-Clipboard
```

Open GitHub Settings > Secrets and variables > Actions:
https://github.com/MITSUKTA/Redfield-Quota-Admin-/settings/secrets/actions

Never commit the JKS or passwords. Keep two offline backups. Losing this key prevents future in-place updates.

## One-time transition

1. Add all four repository secrets.
2. Run the Build Redfield Native App workflow on `main`.
3. Download the stable-signed APK from the generated release.
4. Uninstall the existing debug Redfield app once and install the signed release.
5. Future signed releases use the same application ID and certificate, so install over the existing app without uninstalling.
