# QA report

## Latest verified GitHub Actions result

- Run #20 (`49143629884`, commit `0540aa3d14eaf1cbc071d8399805c49c81ba5270`) completed successfully.
- `lintDebug` and `testDebugUnitTest`: passed.
- `assembleDebug` and `assembleRelease`: passed.
- APK artifacts were uploaded as `HeyYoSwing-20`.
- Debug APK SHA-256: `e20262c9e317eb2ec85bd9488ddf51643fe96d702f47a73734ffa675092db86f`.
- Test-signed release APK SHA-256: `de94b34df9922d3f895f06046e353be506c2335ab3f2ec54360be5efa4784dca`.
- Run #19 failed at Lint dependency resolution; run #20 succeeded after adding independent Maven Central mirrors and retrying transient resolution failures.

## Known implementation gaps

- Locomotion remains a floor-only prototype; swept sphere/capsule collision and surface materials are not implemented.
- Renderer still draws a single triangle; no perspective camera, avatar, level geometry, HUD, or visual hand model.
- The 12 map JSON files are metadata placeholders and do not instantiate playable geometry.
- Gyroscope integration, settings/menu, game modes, and local-network multiplayer are not implemented.
- No Gradle wrapper is committed; CI currently installs Gradle 8.9.
- The release variant is signed with the debug key for test installation only. No production keystore or production release exists.
- No physical-device or real Wi-Fi/router testing has been performed.

## Verification gate

CI green confirms current code compiles and existing lint/unit tests pass. It does not establish completion of the game specification. Do not mark this project feature-complete or production-ready until the missing systems and their tests are implemented.