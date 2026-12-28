# ESSENTIAL WIDGETS — v1.1.1 (deployment candidate)

Native Android home-screen widgets (Android 8.0+, compile/target API 35).
Developed by Md. Rezwanul Islam.

## Deployment (GitHub Actions)
1. Create or open the intended GitHub repository.
2. Extract the complete ZIP. Upload its contents directly to the root of the repository (not a containing folder). Include the hidden `.github/workflows/build.yml` file and `app/debug.keystore`.
3. Open Actions > Build APK. It runs on push or manually via Run workflow.
4. Wait for the build to succeed; download the **EssentialWidgets-apk** artifact. Extract `app-debug.apk` and install it on the phone after allowing installation from that trusted source.

The version is 1.1.1 (versionCode 3), with the approved Aurora Crystal Glass icon; package ID and the supplied debug signing key are unchanged. This is a private/test debug build, not a production Play Store release. Do not use the provided debug signing key for production.

## Use
- Open the Widget Gallery to select and pin any supported widget. If the launcher does not support pinning, long-press the home screen and select Widgets.
- After pinning, open Liquid Glass Studio and select the installed widget ID to customize that instance. Default design applies when the instance does not have its own override.
- Six glass materials, custom text color and tint, opacity, corner radius, thickness, shadow and font size (new cards). The preview is illustrative; launcher padding and device scaling affect the final result.
- Content & preferences configures countdown, manually entered prayer schedule, custom quote, budget, time zone, photo, weather forecast, and optional music access.
- Existing task, note and weather city editor remain on the main page.
- Music controls require optional Android notification-listener permission and an active compatible media session. No notification text is read or stored. If unavailable, the card opens a compatible music player.
- Weather requires internet and uses Open-Meteo; cached data is retained. The forecast dialog contains 7-day high/low, humidity, apparent temperature and wind speed.
- Prayer times are manual; verify them locally. Java's computed Hijri date can differ from local moon sighting. Bangla date follows the fixed Bangladesh civil calendar.
- Export/restore includes supported global settings and text data, not photos, launcher placement or individual widget instances.
- System widgets refresh on demand or at launcher-controlled intervals (normally 30 minutes or longer). Android/launcher support varies. The glass effect is a simulated bitmap material, not live wallpaper refraction.

## Verification status
Java syntax, XML, resource references, manifest/widget registration, workflow YAML, ZIP integrity and the standalone Bangla calendar boundary checks were validated. No Android SDK/Gradle is installed on the development host; the Android APK has NOT been built, and actual launcher behavior has NOT been tested. Successful CI build and on-device testing are deployment gates.

See DEVELOPMENT.md for detailed scope and remaining work.

### CI hotfix
This revision corrects the old SDK installation failure in GitHub Actions. If the repository already contains v1.1.1, replace `.github/workflows/build.yml` and add `scripts/prepare_android_sdk.sh` in the same commit, or upload the full archive. The existing app version, features and signing configuration are unchanged.
