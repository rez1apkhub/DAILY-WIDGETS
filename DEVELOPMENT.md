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


## v1.5 — Bengali prayer timetable
Replaced the plain prayer list with a four-column RemoteViews table styled by the existing glass renderer. Introduced pure PrayerTable logic for five start/end windows, Bangla-localized dates, computed Hijri date correction and next/active classification. Sunrise is calculated using the same solar approximation, with its own offset; Isha crosses midnight and previous-night Isha is flagged. Active row renders launcher-native Chronometer countdown; other rows show a dash. At the sunrise-to-Dhuhr gap no row is active. A 24-hour Bengali timetable avoids ambiguous AM/PM; Chronometer uses launcher locale and elapsed realtime. Optional exact-alarm special access and boot refresh improve boundary handling, with inexact fallback and manual tap-to-refresh.

Validation includes all 1,440 minutes of 29 Dec 2026, overnight transition, sunrise, exact boundaries, next-prayer regression at 06:59, date localization and offset checks, existing 365-day prayer checks, resource and XML validation, Java parsing and archive identity checks. Android compilation and launcher rendering remain to be verified by CI/device.


## v1.6 — Larger clock and calendar-style week
Clock left section is 53% of the expanded layout; main time font sizing was increased, with slightly smaller seconds, adaptive font scale and dd.MM.yyyy date format in both 12/24-hour mode. Replaced the 4+3 week split with seven equal-weight columns: one weekday row, one date row, fine translucent table borders and uppercase current month/year heading. Current-day column glow and fixed Sunday-first/Fri-Sat holiday semantics retained; small sizes still show only the time/date section. The table is the current week, not the full month (the separate Calendar widget is unchanged).
Pure week/month heading logic tested over leap-year days and December–January rollover. Other widget logic and original logo, glass renderer and signing key remain unchanged. APK build and actual Android launcher rendering are not verified in this environment.


## v1.7 — Sunday-first Bangladesh Calendar
CalendarGrid offsets now use DayOfWeek.getValue() % 7. All seven weekday headers and the 42 equal-weight cells match Sunday-to-Saturday alignment; a month can use four, five, or six rows. Added the pure BangladeshHolidays snapshot of 29 distinct nationwide government holiday dates in 2026 and 27 in 2027 based on the annual government gazettes and the verified extra 2026 orders (see README for sources). Optional/regional holidays are excluded, and unpublished years are not fabricated. All Fri/Sat stay red by design: this is a weekly color convention, not an assertion that exceptional working weekends are closed. Dates subject to moon sighting and subsequent orders may need updates. Red holiday dates remain red when they are today, using a separate contrasting green-outline highlight. English title removed; existing Gregorian information remains. Hijri is localized using shared PrayerTable formatting and correction; saving its correction refreshes both widgets. The Clock source including seconds and the other widget designs are untouched.

Validation: Sunday-first alignment across 2,412 months, December 2026/January 2027 rollover, 56 holiday dates and exclusion tests, all prior logic checks, XML and Java syntax checks, source ZIP integrity. Android APK build and visual test remain required.


## v1.8 — Holiday countdown and monthly list
New independent HolidayWidget provider (#23), native layout, widget-picker registration and Gallery/Studio inclusion. Replaced the date-only BangladeshHolidays set with an immutable sorted map holding Bengali event names and provisional flags; the 56 date keys are identical to v1.7. All dates in the selected current month are listed, grouped by contiguous matching names; tested that all 24 published months fit up to five grouped rows. Next holiday selection includes today (zero remaining) and traverses year boundaries; regular weekends do not qualify unless they are also declared public holidays. Uses Asia/Dhaka local dates for countdown and midnight rescheduling. Optional exact access is reused if granted; otherwise inexact idle-aware alarms and periodic updates. Tap opens Details (full individual dates and names), also refreshing the widget. No year beyond the published snapshot is inferred. Moon-dependent dates are marked *.

Static and pure-logic checks cover resource registration, Java syntax, current-month grouping, 26-day countdown from 29 Dec 2026, year rollover and unknown years, as well as all prior checks. Original glass, logo, package, keys and active widget designs unchanged. Removed two unused v1.3 legacy task paging sources (no active references) to keep the full ZIP below 100 files. No Android APK build or launcher test executed on this host.

## V2.2 — cumulative four-stage upgrade (versionCode 14)

Base: V1.8 Holiday Countdown, all previous 23 providers retained. App label DAILY WIDGETS, application ID, approved launcher icon, debug keystore and default Glass material are unchanged.

- V1.9: 1×1 one-touch force-lock (optional Device Administrator, force-lock only); shift schedule including overnight duty and next boundary; read-only synced Android calendar agenda; timed reminders with notification and exact-alarm settings.
- V2.0: Ramadan Fajr/Sehri-end & Maghrib/Iftar countdown, approximate next Ramadan date; sunrise/sunset and daylight duration; Qibla true-north bearing and live compass screen with declination; daily rotating six-entry Quran/hadith collection with Bengali meanings and references.
- V2.1: Pomodoro-style work/break timer with Start/Pause/Reset; three name/number contact buttons with picker and system dialer; three daily habit checkboxes & streak; next system alarm; Android network counters; physical step sensor tracker with optional foreground service and goal; ZXing text/URL/WPA QR; online BDT/USD/SAR/EUR reference exchange rates with offline cache; annually recurring birthdays/anniversaries; bill due-date tracking with paid/unpaid toggles.
- V2.2: Four independently selectable Smart Composer modules per widget instance (12 module options). Shared glass style, searchable widget gallery, local settings directory, explicit backup whitelist expansion for non-sensitive user-entered records; existing tasks and weather refresh composer when they change.

### Device and deployment notes
The package contains full source, not an APK. CI uses API 35 and Gradle 8.9, existing debug signing key, and Maven Central for ZXing 3.5.3. Do not change application ID or signing key if updating the existing installation. The local executor has no Android SDK or Gradle; resource references and Java syntax were checked and pure logic tests ran, but APK build, launcher rendering, permissions and phone behavior require GitHub Actions and physical testing. The old obsolete alternate clock and task layouts plus three unused glass layer drawables were removed; active layouts and icon assets preserved.

### Functional test checklist (physical device)
1. Install over V1.8, verify task data, existing widgets, approved icon and glass appearance remain. Test resize and Friday/Saturday/holiday colors.
2. Add One Touch Lock, tap, approve optional device admin, return home and tap once; verify lock. Disable device admin in app/system settings before uninstall. Device may require PIN/pattern/password after admin lock.
3. Set shift 22:00–06:00 and verify midnight and end rollover. Add future reminder and test permission/exact vs delayed fallback.
4. Grant and revoke Calendar access; confirm agenda shows locally synced events and no stale data when revoked. Test usage access and missing network stats.
5. Confirm Ramadan, sun and Qibla settings use the same configured location as Namaz. Verify locally; actual lunar visibility varies. Compass needs compatible sensor and calibration. Faith widget rotates curated excerpts, not a full scripture library.
6. Start/pause/resume/reset focus timer; complete habit buttons; choose a contact and confirm dialer opens without direct calling. Three contacts use text buttons, not portraits.
7. Test system next alarm, physical steps with permission and service (counts only while tracking; no retroactive step recovery), QR scanning with another phone, online rate refresh followed by offline cache. Rate reference: https://www.exchangerate-api.com/ (daily reference rates, not bank quotations). No network permission is needed for offline-only widgets.
8. Add annual dates, bill dates; mark bills paid/unpaid. Add two Composer widgets, set different modules and verify independent configurations. Non-clock slots are snapshots; refresh at update boundaries, source change or app refresh.
9. Verify battery restrictions and launcher-dependent widget resize. Android can defer background alarms and terminate sensor tracking; no always-running service except opted-in step tracking.

## V2.2.1 — launcher discoverability hotfix (versionCode 15)
User reported V2.2 is installed and the new widgets appear in DAILY WIDGETS' internal Gallery, but not in the launcher's long-press widget picker. This does not establish that the older APK is installed, or prove why the OEM launcher omits the entries.

- Give each of the 19 V2.2 providers individual provider-info metadata and a distinct named preview, while retaining the original provider component names, the existing 23 providers, and all stored data.
- One Touch Screen Lock has a visible green lock preview, a smaller 1×1 minimum size, and direct add/setup controls on the main screen. The widget works after the user enables the force-lock device admin policy. The optional pinned *shortcut* is separate from the widget and uses the same permission.
- Gallery shows new widgets first and obtains the actual current-user provider registry from AppWidgetManager; its availability report distinguishes Android registration from launcher pin support. A successful pin request is not represented as a successful placement.
- CI verifies the actual packaged APK version and exactly 42 manifest widget providers, then checks all 42 provider class definitions in the APK DEX files. Artifact is uniquely versioned. A failing verification prevents publication of the APK artifact.
- No change to the 23 previous widgets, approved launcher icon, package name, debug signing key or existing glass renderer.
- Tests executed locally: Java parsing, source resource checks and pure date/time logic; Android SDK / OEM launcher was unavailable. Actual APK compile and packaged-APK verification run in CI. Unique previews and direct pinning improve discoverability, but the launcher may still cache or restrict widget entries.

### Deployment
Overlay the V2.2.1 hotfix ZIP on the V2.2 source repository (replace files in app/, scripts/, and .github/workflows/). Do not delete the existing source, change the keystore, or uninstall the existing app. Commit once, wait for Build APK and its "Verify packaged APK widget registration" step, then install the new DAILY-WIDGETS-V2.2.1.apk.
Open DAILY WIDGETS → Check Android widget availability. A successfully registered build should report 42/42 and 19/19; copy the report for troubleshooting. Tap Add One Touch Screen Lock and accept the launcher's confirmation if supported. Tap the widget and enable only the screen-lock device admin permission; subsequent taps should lock the screen. If the native picker remains stale after the update, restart the phone (do not clear launcher storage, which may reset the layout). If direct pinning is unavailable, the separate optional lock shortcut may work when supported.

## V2.3 — glass dashboard, lock modes, smart alarms and new tools (versionCode 16)
- Main screen redesigned from the user's provided IPV PRODUCT INFO visual reference: original DAILY WIDGETS app icon and title, illuminated green developer credit, search, eight distinct glass tiles and four bottom navigation destinations. Portrait home fits the available screen; compact/landscape heights allow scrolling. Existing app data/content/preferences, Studio and Gallery remain accessible. This uses lightweight native Android gradients and system feature glyphs, not the pharmaceutical background or icon artwork.
- Screen Lock keeps its existing provider/component and shortcut ID. Green neon glow is fixed independent of Studio text color. On Android 9+, Normal lock is the default and uses an explicitly user-enabled Accessibility service with no event subscription, no window-content retrieval, no notification access, and no automatic clicking. Only a user tap triggers GLOBAL_ACTION_LOCK_SCREEN. Actual biometric availability follows OS/OEM security rules; no lock-screen authentication is bypassed. The separate Secure mode explicitly uses Device Admin lockNow, which requires PIN/pattern/password; no automatic fallback to secure mode. Old admin can be disabled in Lock settings. On Android 8 or OEMs restricting accessibility, secure mode remains optional.
- Smart Alarm upgrades the existing AlarmCard component: default Clock shortcut and three independent local saved alarm slots, once/daily/Sunday–Thursday repeats, named times, direct ON/OFF on the widget. Third-party Clock alarm lists are not copied or controlled. System next alarm is read using Android's public AlarmManager API. Own schedules use setAlarmClock and explicit broadcast PendingIntents, cancel by slot, re-arm recurring alarms across reboot/timezone/clock changes, and ring using the device's default alarm tone with foreground notification Stop action (maximum two minutes). Exact-alarm and notification access are required; blocked alarms display WAIT or a permission prompt rather than ON. The alarm rows resize responsively; expand to view all three. Until tested on the actual device, use the system Clock for important wake-up alarms.
- Added three new native providers: Live Stopwatch (monotonic Chronometer, pause/reset; reboot stops active elapsed segment), Quick Timer (1/5/15-minute presets and 1–180 minute custom duration, exact elapsed-time alarm, cancel; reboot cancels timer), Day Progress (day/month/year elapsed percentages and manual refresh).
- 45 providers total, 22 V1.9+ distinct launcher registrations. Previous discovery patch incorporated, individual previews preserved, dynamic registry checks updated. Old widget designs, package ID, original app icon, keystore and existing preferences preserved.
- Local checks: Java syntax via JDK parser, XML/resource and provider reference checks, alarm recurrence/rollover, day progress and all previous pure logic tests. No Android SDK/Gradle/emulator in this workspace. GitHub Actions verifies actual APK version, manifest provider set and DEX classes. Biometric behavior, ring tones, launcher pinning and layout on Nubia still require device testing.

### Setup after install
1. Update in place; no uninstall. In the app open One Touch Screen Lock, choose Normal lock / enable Accessibility. In Android's Accessibility service settings select DAILY WIDGETS — Screen lock only and enable it only if you accept the stated scope. Do not choose Secure mode for fingerprint-friendly locking. Optional: deactivate the old Device Admin permission. Try the previously pinned Lock widget. Android may require a PIN periodically or after reboot even in normal mode.
2. Open Smart Alarm & Timer → Smart Alarm settings. Grant precise alarm and notification access if desired, save labels/times/repeats and toggle the slots. Test a one-time alarm a few minutes ahead while the phone is asleep. Test OFF cancels it. Alarm icon opens the phone Clock; the gear opens the app's own saved alarms. The widget only toggles these three app-owned alarms.
3. Try the three new widgets from the Gallery. Size Smart Alarm at 3×2 (or larger) to see every slot; smaller widgets hide lower rows.
4. Check the 45/45 registration report from Settings. Verify old task and widget data, app icon, layout and signature.

## V2.3.1 — packaged APK verification hotfix (versionCode 17)

The V2.3 GitHub Actions screenshot showed Java/Android build had reached the post-build gate, but the SDK tool's printed manifest was rejected as malformed XML. The precise invalid character is not available in the screenshot. The workflow now reads the packaged binary AndroidManifest.xml from the APK itself. The independent verification still requires the correct package, version, exact 45 widget provider declarations, expected screen-lock/alarm components, and every expected DEX class. No verification failure is skipped. Added regression fixtures for UTF-8 and UTF-16 strings (including long strings, ampersands and multilingual text), wrong version, missing provider/class and malformed binary data. The fixtures are synthetic, not actual compiled APKs. Actual packaged-APK verification runs in CI.

Overlay this small hotfix on the already updated V2.3 repository (including the hidden .github/workflows/build.yml path), commit once, wait for the uniquely named V2.3.1 artifact, and update in place. The Java source, user data, icon, widgets and signing key are unchanged. Do not delete the existing repository.

## V2.4 — compact widgets, calendar navigation and five alarms (versionCode 18)

- Keep the approved launcher icon, package, signing key, 45 provider component names, full-size clock layout, existing glass renderer, and all user preference keys. Smaller launcher resize minimums (116dp for main widgets and most utility cards, with lock remaining 1×1). Default full-size placement is unchanged. Compact modes adapt content; actual side-by-side sizes depend on the launcher grid and padding.
- Lock: centered square glass background, symmetric lock geometry and a narrow soft green halo with sharp core. Normal vs Secure lock behavior and explicit user-granted permissions are unchanged. Launcher controls the outer cell position.
- Smart Alarm: five persistent configurable local slots. Existing three IDs/labels/times and the legacy timer wire ID 3 are preserved; the two new alarm slots use wire IDs 4 and 5. ON/OFF and independent schedule/cancel/re-arm are retained. Full-size widgets show all five when tall enough; compact widgets show a subset with a footer paging button (e.g. 1–2/5 ›) cycling all slots. Settings and backup now support five labels/times/repeat modes. New slots default OFF. Default phone Clock remains separate.
- Calendar: previous/next month buttons and month-heading reset to today. Each pinned instance stores its own chosen month (1900–2100); no stored selection follows the actual current month. Sunday-first month layout, green current-day status only on actual today, and red Friday/Saturday plus known Bangladesh government holidays are preserved. Wider layout continues showing current English, Bangla and Hijri date details, even while browsing another month; compact shows month grid only.
- To-do: two-line wrapping before ellipsis, adaptive text size, native scrolling and estimated overflow cue based on wrapped row measurements. Tap arrow or + to open full app task list. Very long task text remains stored and accessible in the app.
- Holiday: expanded layout kept, narrower cards use compact countdown/name/date and monthly list summary. If all groups cannot fit, tap the card for the full list. Tentative lunar dates retain asterisk. Known government holiday data does not extend beyond the already published list in the source.
- Namaz: stronger green current-prayer row, soft cyan next-prayer row, existing end countdown and additional native live next-start countdown. Compact width shows start/end and the next countdown; full width shows Hijri and the full remaining-time column. Exact refresh depends on Android permission and power management; verify local prayer times.
- Utility cards: narrower resize options, adaptive type, compact one-column Composer, compact weather and system cards. Core clock and widget glass appearance preserved.
- Build: V2.3 compatibility hotfix is cumulative. Both old CI invocation with --apk-manifest and updated invocation work; the real binary manifest and DEX classes are verified, not the potentially malformed SDK text. Update hidden .github/workflows/build.yml for correct V2.4 artifact naming.
- Tests: XML/reference/id/resize validation, Java syntax parsing and JDK-only logic regressions; five-slot ID round trip, all page sizes, calendar year/leap/month boundaries and 1440-minute next prayer calculation; four synthetic binary-manifest and DEX verification regression tests. Android SDK/Gradle and actual Nubia launcher not available here; build and device tests remain necessary.

### Deployment
Overlay the V2.4 cumulative patch on V2.2, V2.2.1, V2.3 or V2.3.1 existing repository; do not delete other files. Replace the hidden workflow file as well, commit once, wait for APK VERIFIED: version 2.4 (18) and download the artifact. Install as an update, not an uninstall. Long-press the existing widget and drag its resize handles to test neighboring cards. If the launcher caches provider resize metadata, remove/re-add only that widget (not the app) after noting its individual style/settings. Test alarm slots 4 and 5 and the quick timer independently; ensure exact-alarm/notification access and test on-device before relying on alarms. For Calendar, test December ↔ January and tap month title to return to current month.
