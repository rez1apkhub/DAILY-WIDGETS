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

## v1.2 — Responsive Calendar
The existing calendar component keeps the same provider identity and saved widget settings. The former proportional-font text calendar is replaced by native equal-weight cells, including blank leading/trailing positions, 4–6 week rows, month/year heading and a bright green selected-today cell. At available sizes of at least 280 × 140 dp, the separate right glass card shows English weekday/date, Bangla date and Hijri date; below that size, it is hidden and the complete month takes the width. The launcher minimum resize dimensions seek to keep all dates readable. Android 12+ size variants and older launcher resize callbacks are supported. A best-effort midnight update and date/time-change refresh supplement the periodic update. Actual launcher layout is not verified in this environment. Other widget providers and approved app icon are unchanged.

Calendar validation: Java source parsing, XML/resource validation, 2,412 month grids (1900–2100) covering leap years and 4/5/6 rows, December 2026 screenshot dates, and the responsive size rule passed. Native layout structure verified to have six rows with exactly seven equal-weight date cells each. APK build/device behavior still requires CI and installation testing.

## v1.3 — Futuristic visual upgrade (cumulative)
The requested clock is a real two-card native layout. Fixed semantic color roles avoid the previous generic Base text-color override. Time, live seconds and AM/PM are green with text shadows, English date and weekday are white, fixed Sunday-first week runs across month/year boundaries, Friday/Saturday are red, and today's green glow takes priority if a holiday is also today. Week is arranged as four + three equal cells. At widths under 250 dp or heights under 94 dp, the week card hides and the left clock remains readable. The same provider identifier and time widget settings survive updates. Inexact midnight/date-change refresh is implemented without an exact alarm permission.

Shared Prism optical renderer v2: body gradients, corrected paint-alpha leakage from the dark shadow into subsequent color shaders, clipping, material-specific chromatic rim, inner bevel, upper specular highlight, and caustic accents. Existing material, custom tint, opacity, thickness, rounded corners and shadow settings remain available. New gloss control and quick presets save globally or per installed widget; backup includes the global gloss setting. Clock semantic text colors remain fixed as requested. True wallpaper blur and physically simulated refraction are not implemented.

To-do widget now uses individually tinted rows, checked styling, completion meter and per-widget page navigation. Up to six task rows per page depending on actual widget height; the full shared task list can be accessed across pages. Existing JSON format retained. Main dashboard has four new glass action tiles; the Gallery lists all 21 registered providers with search, installed count/filter and pin requests. Gallery tiles are categorical artwork, not an exact widget preview.

Validation: Java syntax parsed, XML/resources/manifest checks, calendar and week logic, task-page boundaries, layout IDs and package integrity checked. The last successful deployment was user-reported via screenshots, not a build of this revision. No Android toolchain/device is available locally to confirm APK or launcher rendering.


## v1.4 — DAILY WIDGETS: blended glass, scrolling, Namaz
App title, project label and CI artifact renamed while keeping com.essential.widgets, existing widget components, signing key and approved launcher icon. Version code 6. Restored the exact v1.2 glass renderer; the v1.3 gloss setting is no longer used, but old saved custom material/tint values are preserved. Clock and Calendar share one background across their two sections. Separate single-line weekday and number views eliminate wrapping; adaptive font calculations and compact date selections maintain alignment. The clock week remains Sunday-first with Friday/Saturday holiday coloring and the month remains Monday-first, as in earlier versions. Calendar compact variants show the complete month without the right-side dates.

To-do uses a native launcher ListView and row fill-in intents, with Android 12+ RemoteCollectionItems for small lists and RemoteViewsService for larger/legacy lists. Fonts are capped at 11sp and rows are 28dp with 2dp separation. The right arrow is a size-based overflow indication, not a scroll-position tracker. Existing JSON tasks, checked state, note and completion meter remain intact. A package replacement refresh updates existing instances. Long titles remain ellipsized in the widget and are readable in the main task editor.

The new stand-alone Namaz widget adds provider number 22. It computes solar times from date, configured longitude/latitude, time zone, Fajr/Isha angles and Asr shadow factor. Per-prayer offsets and an editable Dhaka preset are provided. Calculations are approximate; polar/high-latitude schedules, invalid settings and unsupported date-spanning results show unavailable instead of fabricated times. No location permission or network is required for this feature. The legacy manual Tasbih schedule is maintained. New settings participate in backup. Next prayer update is inexact and dependent on Android/launcher power management.

Validation: source/resource/manifest checks, Java 17 parsing, standalone CalendarGrid/WeekGrid/BanglaDate/PrayerSchedule logic checks, package and icon/key verification. Actual compile and launcher behavior remain unverified on this host; GitHub CI and on-phone smoke test are required.
