# Redfield stable Android signing (Quota-style)

Redfield now follows the same fixed-project-key approach as the Quota Android app.

- The signing keystore is stored at `signing/redfield-debug.keystore` in this **private** repository.
- Both Debug and Release build types use this keystore.
- The distributed Debug APK keeps the package ID `com.ahmed.quotamanager.nativeapp.debug`.
- Certificate SHA-256: `EF:97:6D:49:DF:C0:E8:75:36:00:56:9C:09:BB:1F:5C:F5:C8:6D:A8:0F:E0:2E:AB:D4:32:A2:81:3A:D0:82:92`.

## One-time installation

The previous APK used GitHub's temporary runner debug key. Uninstall that old Redfield Debug app once, then install the APK from the latest successful workflow. Future builds use the same package ID and certificate and can be installed over the existing app.

## Important repository security

This mirrors Quota's signing setup. Because the keystore is stored in the repository, the repository must remain private. Anyone with repository read access can retrieve the signing key. Do not make this repository public or grant access to people who should not be able to sign Redfield builds.

Keep an offline backup of `signing/redfield-debug.keystore`. If the key is lost, Android will not accept future in-place updates signed by a different key.
