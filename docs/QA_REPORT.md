# QA report

## Latest verified GitHub Actions results

- Android CI run #31 (`49143981029`, commit `f06de00c341fc3588913eb11cc2cdd9e7da81de9`) completed successfully.
- `lintDebug` and `testDebugUnitTest`: passed.
- `assembleDebug` and `assembleRelease`: passed, including R8 minification and resource shrinking.
- APK artifacts were uploaded as `HeyYoSwing-31`.
- Debug APK SHA-256: `54a30c134b5f509024fedb5f253e1f55c4fcb57009883ad4beead9947811543a`.
- Release test APK SHA-256: `0c3bdadabdb1cba68ea9d2599262f2786cdd1fa2cbb0f6e3cec70f8680e6e814`.
- The release variant uses the Android debug signing configuration for test installation only; it is not production-signed.
- Security run `49143981189`: Gitleaks passed. CodeQL autobuild failed because no Gradle wrapper exists and its auto-builder fell back to Gradle 2.13, which cannot parse Java 17. The CodeQL workflow was changed to manual build with the installed Gradle 8.9; that fix still requires a successful rerun.

## Known implementation gaps

- Locomotion remains a floor-only prototype; swept sphere/capsule collision and surface materials are not implemented.
- Renderer still draws a single triangle; no perspective camera, avatar, level geometry, HUD, or visual hand model.
- The 12 map JSON files are metadata placeholders and do not instantiate playable geometry.
- Gyroscope integration, settings/menu, game modes, and local-network multiplayer are not implemented.
- No Gradle wrapper is committed; CI currently installs Gradle 8.9.
- No production signing key or GitHub Release exists. Release publication is configured for version tags but no tag has been created.
- No physical-device or real Wi-Fi/router testing has been performed.

CI green confirms only the current code compiles and the existing lint/unit tests pass. It does not establish completion of the game specification.