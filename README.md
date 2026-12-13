# HeyYo Swing

**Swing. Climb. Race.**

An original Android movement-game prototype using Kotlin, Gradle and OpenGL ES 3.0. It is not affiliated with Gorilla Tag or its creators and does not use their assets.

## Build status

The GitHub Actions run [#20](https://github.com/Dennisggaaa/yahas/actions/runs/49143629884) passed lint, JVM unit tests, debug APK assembly and release APK assembly.

## Download a test APK

1. Open the [successful Actions run](https://github.com/Dennisggaaa/yahas/actions/runs/49143629884).
2. Scroll to **Artifacts** and download `HeyYoSwing-20`.
3. Extract the ZIP. It contains `app-debug.apk`, `app-release.apk` and `SHA256SUMS.txt`.
4. Verify the APK with `sha256sum -c SHA256SUMS.txt` from the extracted directory.

The release variant is signed with the Android debug key only to make CI test builds installable. It is not a production signing identity. Replace it with a private release keystore before distributing a public release.

## Project status and limitations

This is still an early playable-systems prototype, not the finished game from the full specification. Hand locomotion, swept sphere/capsule collision, moving platforms, gyro input, the procedural 3D level, the 12 playable maps, HUD/settings/game modes and LAN multiplayer are not yet complete. See `docs/QA_REPORT.md`, `docs/SECURITY_REPORT.md` and `docs/ROADMAP.md`.

## Package

- Application ID: `com.heyyo.swing`
- Minimum Android: 8.0 (API 26)
- Target/compile SDK: 35
- JVM: 17
- Rendering: OpenGL ES 3.0