# Security report

## Current controls

- Application backup is disabled.
- Cleartext traffic is disabled.
- Only the launcher Activity is explicitly exported.
- The application currently uses no WebView, dynamic code loading, native libraries, shell execution, analytics, ads, or third-party network SDKs.
- LAN permissions are present because the later LAN specification explicitly requires UDP sockets and Wi-Fi discovery.
- Release builds are non-debuggable and minified; CI uses the Android debug signing key only for test-installable artifacts.
- Gitleaks completed successfully in the latest security workflow.

## Findings and limitations

- Latest CodeQL run failed during autobuild configuration: without a Gradle wrapper, the CodeQL autobuilder invoked Gradle 2.13, which is incompatible with Java 17. The workflow now performs a manual Gradle 8.9 build before CodeQL analysis; this configuration must pass in the next run.
- Map JSON is not yet parsed into runtime geometry; bounded parser validation is unimplemented.
- LAN networking is not implemented. Packet authentication, HMAC, session tags, private-IP filtering, anti-replay, rate limiting, and fuzz tests must exist before online play is enabled.
- No production signing key is stored in the repository. The current test release must not be distributed as a production release.
- Gradle dependency verification metadata and a committed Gradle wrapper are not present.
- OSV scanning and on-device network tests have not been executed.

Do not treat this prototype as production-ready until these gaps are closed and verified.