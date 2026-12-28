# DAILY WIDGETS — v1.4

Native Android home-screen widgets (Android 8.0+, compile/target API 35).
Developed by Md. Rezwanul Islam.

## Deployment (GitHub Actions)
1. Create or open the intended GitHub repository.
2. Extract the complete ZIP. Upload its contents directly to the root of the repository (not a containing folder). Include the hidden `.github/workflows/build.yml` file and `app/debug.keystore`.
3. Open Actions > Build APK. It runs on push or manually via Run workflow.
4. Wait for the build to succeed; download the **DailyWidgets-apk** artifact. Extract `app-debug.apk` and install it on the phone after allowing installation from that trusted source.

The version is 1.4 (versionCode 6), with the approved Aurora Crystal Glass icon; package ID and the supplied debug signing key are unchanged. This is a private/test debug build, not a production Play Store release. Do not use the provided debug signing key for production.

## Use
- Open the Widget Gallery to select and pin any supported widget. If the launcher does not support pinning, long-press the home screen and select Widgets.
- After pinning, open Liquid Glass Studio and select the installed widget ID to customize that instance. Default design applies when the instance does not have its own override.
- Six glass materials, custom text color and tint, opacity, corner radius, thickness, shadow and font size (new cards). The preview is illustrative; launcher padding and device scaling affect the final result.
- Content & preferences configures countdown, manually entered Tasbih-card prayer schedule and automatic Namaz widget settings, custom quote, budget, time zone, photo, weather forecast, and optional music access.
- Existing task, note and weather city editor remain on the main page.
- Music controls require optional Android notification-listener permission and an active compatible media session. No notification text is read or stored. If unavailable, the card opens a compatible music player.
- Weather requires internet and uses Open-Meteo; cached data is retained. The forecast dialog contains 7-day high/low, humidity, apparent temperature and wind speed.
- The older Islamic/Tasbih card retains its manual schedule. The separate Namaz times widget calculates five daily prayer times offline using the configured city coordinates, time zone, twilight angles, Asr convention, and minute adjustments. Verify with your local mosque; high-latitude or invalid schedules may be unavailable. Java's computed Hijri date can differ from local moon sighting. Bangla date follows the fixed Bangladesh civil calendar.
- Export/restore includes supported global settings and text data, not photos, launcher placement or individual widget instances.
- System widgets refresh on demand or at launcher-controlled intervals (normally 30 minutes or longer). Android/launcher support varies. The glass effect is a simulated bitmap material, not live wallpaper refraction.

## Verification status
Java syntax, XML, resource references, manifest/widget registration, ZIP integrity and standalone date/prayer calculation checks were validated. No Android SDK/Gradle is installed on the development host; the Android APK has NOT been built, and actual launcher behavior has NOT been tested. Successful CI build and on-device testing are deployment gates.

See DEVELOPMENT.md for detailed scope and remaining work.

### CI hotfix
This revision corrects the old SDK installation failure in GitHub Actions. If the repository already contains v1.1.1, replace `.github/workflows/build.yml` and add `scripts/prepare_android_sdk.sh` in the same commit, or upload the full archive. The existing app version, features and signing configuration are unchanged.

### v1.2 Calendar update
The Calendar widget automatically rearranges on resize. Full size displays two cards (a complete month grid plus English, Bangla and Hijri dates); compact size displays only the month grid. Today is highlighted green. The previous provider ID and style settings are preserved. Launcher resize behavior and inexact midnight update timing depend on the device.

### v1.3 — Futuristic visual upgrade
- Clock: independent glass clock and Sunday-first week cards. Time and current day use a fixed green glow; date and weekday are white, Friday/Saturday red unless they are today. In compact sizes the week hides and time/date remain visible. The week uses two rows (Sunday–Wednesday, Thursday–Saturday) for small-screen readability.
- New shared optical material rendering, including stronger chromatic rim and layered specular reflections. The glass is a simulated static material rather than actual live wallpaper blur. Studio has Optical reflection control and Prism/Crystal/Night presets; press Save to apply.
- To-do: contrasting glass task rows, completion progress, strikethrough checks, and pages for long lists. Existing tasks and completion status are preserved.
- Compact main action cards and searchable visual Gallery with installed-only filtering. Gallery cards display categories and installed counts, not real-time widget previews.


## v1.4 — Daily Widgets
- Renamed app to DAILY WIDGETS. Existing package ID, provider IDs, launcher icon, debug signing key and stored task/settings data are unchanged.
- Restored the V1.2 translucent glass renderer (no separate V1.3 prism rim or gloss control); retained the six materials and adjustable settings.
- Clock and calendar use one continuous background with subtle section dividers. Clock displays Sunday–Saturday, red Friday/Saturday, green current day/time and white date. The month grid maintains aligned dates, compact green today highlight, and responsive hiding of the multilingual detail section.
- To-do has actual native ListView scrolling, smaller fonts, existing completion count/progress, a right-side overflow arrow, and tap-to-toggle. The arrow indicates list overflow, not the current scroll position; swipe inside the widget. Android 12+ uses inline collection data for up to 40 tasks; other cases use the native collection service. Launcher collection support and scroll behavior must be checked on the actual phone.
- Namaz times: select from Widget Gallery or native widget picker. Dhaka preset (18°/18°, Hanafi Asr) is editable under Content & preferences → Namaz times (automatic), or by tapping the widget. Supports Fajr, Dhuhr, Asr, Maghrib and Isha; green highlight for next prayer, 12/24-hour format and local corrections. Updates at prayer boundaries and midnight are best-effort/inexact due to Android power management. These are approximate calculated times, not an official religious authority timetable.
- Build result still requires GitHub Actions and device validation. No deployment performed here.
