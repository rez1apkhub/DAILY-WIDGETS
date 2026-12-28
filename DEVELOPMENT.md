# Development and release notes — v1.1.1

Derived from checkpoint 02. Original source ZIP is not modified. Retains application package, supplied debug keystore, four original widget providers and their layouts. The user-approved Aurora Crystal Glass icon replaces the original launcher icon in v1.1.1. The artwork is unchanged except for required adaptive safe-area padding and size variants. No widget code, signing key, package identity or build workflow changed in this icon-only update.

## Implemented in source
- Shared, bounded-resolution cached liquid-glass bitmap rendering, six materials, gloss and rim shading, transparency, radius, thickness, shadow and tint controls.
- Studio preview and per-widget ID overrides with saved global defaults, text color and new-card font size. Deleted widget overrides are cleaned up.
- Gallery/pin requests, installed counts, content settings, global textual backup/restore.
- 21 registered widget providers total: existing clock/calendar, weather, tasks/notes, combined system; separate calendar (English, Bangla, Hijri), battery, device monitor, quick settings shortcuts, sticky note, date countdown, photo frame, Islamic/Tasbih, daily manual water log, manual budget, network, daily quote, app shortcuts, smart dashboard, world clock, music controls and analog clock.
- Weather forecast expanded; current data and 7-day forecast cache. Optional media-session controls (supported players). Local photo selection, downsampled for widget memory usage.
- Build tooling uses AGP 8.7.3 / Gradle 8.9 / JDK 17 and API 35.

## Limitations / not complete
This is a consolidated **first-deployment candidate**, not verification that every item from the eight-stage roadmap is complete. Full production readiness and 60+ distinct design layouts are not established.
- New card providers share a responsive text-based layout; advanced unique 3D artwork, true liquid refraction and live backdrop blur are not implemented.
- Current studio has six themes but no preset gallery/importable theme packs, drag/drop composition, full font family editor, wallpaper-color extraction, auto day/night or complete bilingual UI.
- Calendar has dates, not event integration, holiday feeds or user calendar permissions; clock variants beyond digital/world/analog remain pending.
- Weather uses manual city; hourly forecast, precise location, AQI, UV, rain probability and sunrise/sunset remain pending.
- Notes currently share one note and task list (six visible tasks on the original card); multiple lists, reminders, task priorities and notification scheduling remain pending.
- Music media controls are optional; album art, progress and vinyl animation remain pending. Photo is a single selected image; slideshow/collage not implemented.
- Countdown is date based; timer/stopwatch/reminders remain pending.
- Islamic schedule is manual, not an automatically calculated prayer timetable; fasting dates and daily verified ayah/hadith library remain pending.
- Fitness is a manual water log, not sensor steps/Health Connect. Budget is manually entered, not transactional. Network is connection type, not live speed/data totals.
- App shortcuts are fixed camera/clock/settings; fully customizable app launcher and configurable dashboard components remain pending.
- System controls open Android settings; direct Wi-Fi/Bluetooth toggles are intentionally not attempted. Torch depends on device support.
- Backup includes supported global text/settings only; app widget placement, per-instance overrides, photo file and production migration remain pending.
- No APK build, lint, instrumentation, emulator, real launcher, network API or device performance testing occurred here. Test before further distribution.

## Test evidence
Java parser: 14 source files parsed with Java 17 language mode (no Android type checking).
XML: 35 resources/manifest files parsed; 21 widget providers and source/resource references checked.
Bangla fixed-calendar boundary checks: 2026-04-14, 2027-04-13, 2024-02-29, 2024-04-14 passed.
Original debug signing key was readable.
Workflow YAML parsed. ZIP integrity checked when packaged.

## Build workflow hotfix (v1.1.1)
The supplied GitHub Actions log failed inside android-actions/setup-android@v3 before Gradle execution: the action downgraded preinstalled command-line tools 20.0 to 16.0 and then requested the retired SDK package "tools". SDK Manager returned exit code 1.

The workflow now uses the preinstalled runner SDK, checks for android-35/android.jar and build-tools 35.0.0, and installs only missing explicit packages via the available sdkmanager. It no longer calls setup-android@v3 or requests the retired package. It runs the source validation script before the Gradle build, and includes stack traces and an explicit missing-artifact error.

App sources, package/version metadata, approved launcher icon, and signing key are unchanged. Workflow and SDK preparation script are statically and mock-tested. Actual GitHub build success is not yet confirmed.
