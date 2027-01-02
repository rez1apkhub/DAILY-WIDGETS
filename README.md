# DAILY WIDGETS — v2.8

Native Android home-screen widgets (Android 8.0+, compile/target API 35).
Developed by Md. Rezwanul Islam.

## Deployment (GitHub Actions)
1. Create or open the intended GitHub repository.
2. For the V2.8 cumulative patch, extract and overlay its contents on the existing V2.3.1-or-later project root. Include the hidden `.github/workflows/build.yml`. Keep the existing `app/debug.keystore` and unchanged project files; do not clear the repository. A full source tree can also be uploaded via Git.
3. Open Actions > Build APK. It runs on push or manually via Run workflow.
4. Wait for the build to succeed; download the **DAILY-WIDGETS-V2.8-run-…** artifact. Extract `DAILY-WIDGETS-V2.8.apk` and install it on the phone after allowing installation from that trusted source.

The version is 2.8 (versionCode 23), with the approved Aurora Crystal Glass icon; package ID and the supplied debug signing key are unchanged. This is a private/test debug build, not a production Play Store release. Do not use the provided debug signing key for production.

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


## v1.5 — Bengali Namaz timetable
The existing Namaz provider now renders a four-column table: prayer, start, end, and time remaining. A Bengali Gregorian/Hijri date row, editable city, green currently-active prayer and a next-prayer footer are included. Time values use Bengali digits in 24-hour form; the launcher-native ticking countdown uses the OS number/time format (minutes:seconds or hours:minutes:seconds). Tap the title/footer for a manual refresh; tap the city to open settings. The old prayer widget does not require re-pinning.
- Default convention: Fajr ends at sunrise, Dhuhr at Asr, Asr at Maghrib, Maghrib at Isha, and Isha at the next Fajr. Before today's Fajr, the table identifies the previous night's Isha with an asterisk. Local mosque timetables take priority. Sunrise correction and Hijri date correction are editable.
- Android exact-alarm access is optional under Namaz settings (Android 12+). It is used only for scheduled boundary updates, not notifications. Without access, an inexact idle-aware alarm and periodic widget refresh remain. OS/launcher power management can delay a boundary update, including after a countdown expires; tap the title/footer to refresh immediately. Boot, package replacement, date and time broadcasts reschedule the updates.
- No changes to the app icon, package ID, signing key, unrelated widgets or existing app data. This is a full cumulative source ZIP, not an APK.


## v1.6 — Clock week table
The existing home-screen Clock provider has a larger green live time display with smaller seconds and a white weekday/date; both Android 12/24-hour date formats use dd.MM.yyyy (for example, 29.12.2026). Right section is a compact current-week calendar table with the current month and year in uppercase above seven equally weighted Sunday-to-Saturday columns. Weekday headings and date numbers occupy separate cells; Friday and Saturday stay red and today's column is green, with current-day highlighting taking priority on a holiday. Label sizes adapt to widget width/font scaling. The current week can include dates from an adjacent month. At small widget sizes the week section continues to hide, as before. All other widgets, glass renderer, icon and signing key remain unchanged.


## v1.7 — Bangladesh calendar
- Calendar's seven columns now start with Sunday and end with Saturday. Fridays and Saturdays use red date text and red weekday headings.
- Nationwide Bangladesh government general/executive holiday dates are red. Offline data includes the published 2026 and 2027 annual gazettes, with verified extra 2026 national holidays (11–12 February, 18 March, 25 May). Optional/religion-specific leave and the three hill-district-only Chaitra Sankranti holiday are excluded. Future years without a bundled gazette show weekend red only. Moon-dependent calendar dates may change and new orders require data updates. Fridays/Saturdays stay red as requested even on exceptional declared working weekends.
- Today remains green-highlighted. On a red holiday, the date stays red with a contrasting dark green selection and green outline.
- Removed ENGLISH label; Gregorian weekday/date still displayed. Hijri heading and day/month/year now use Bengali text/numerals, reusing the prayer widget's Hijri correction setting. The smaller month-only layout is preserved.
- Clock widget (including live seconds), all other widget designs, glass renderer, app icon, signing key and package ID are unchanged.

### Holiday source documents
- 2026 annual government gazette, 12 November 2025: https://www.dpp.gov.bd/upload_file/gazettes/59216_19984.pdf
- 2027 annual government gazette, 13 November 2026: https://www.dpp.gov.bd/upload_file/gazettes/63490_17920.pdf
- 2026 national election holiday extension, 11–12 February: https://www.supremecourt.gov.bd/resources/contents/notice_20260127_01.pdf
- 2026 additional 18 March holiday: https://www.bb.org.bd/mediaroom/circulars/fid/mar102026dfiml06.pdf
- 2026 additional 25 May holiday: https://mopa.gov.bd/pages/go-ultimates/6a05a5f37aa29b4dab96c229


## v1.8 — Bangladesh Holiday Widget
A separate native home-screen widget combines a large remaining-day count with the next government holiday name, weekday and Bengali Gregorian date, plus the current month's government holidays on a continuous glass panel. From 29 December 2026 the bundled schedule gives Shab-e-Barat on Sunday 24 January 2027 (26 days remaining). All dates in the current month are included even after they pass. Consecutive dates with the same event are grouped into ranges; overlapping occasions retain both names. Ordinary weekends are not included in the holiday list or countdown (an official public holiday falling on a weekend is included). If today is a public holiday it shows “আজ”; after the known schedule ends it asks for a new list rather than inventing a date.

Tap the widget to open the complete, readable current-month list with individual dates. The widget refreshes according to Bangladesh local dates at midnight, on date/time/boot/package-change events and on periodic/foreground refresh. Android may delay inexact alarm updates; tapping the widget refreshes its content. Optional exact alarm access from Namaz settings is reused if already granted, with no new permission prompt.

The holiday data uses the same dates as v1.7, with event descriptions and moon-dependent markers. The 2026–2027 government gazettes are linked above. 2027 holiday names were cross-checked against the published government notice and its reporting, including Jumuatul Wida on 5 March and Eid-ul-Fitr on 10 March; religious dates remain subject to change. No new unofficial dates were added. The other widgets, signature, glass renderer and app icon are unchanged. The obsolete v1.3 TaskPaging class and unused widget_todo_prism layout were removed to keep the full ZIP under 100 files; the live scrollable Todo widget is unchanged.

### V2.2 cumulative upgrade
42 native widget providers (19 new). Find them in the Widget Gallery and Android's widget picker. Tap each new widget or open **New widget settings** for its preferences. Smart Widget Composer: add to home, tap, choose its four modules, save. One Touch Lock requires the optional force-lock device admin setup. Calendar/usage/step/reminder permissions are opt-in. Existing icon, name, key and default glass style retained. See DEVELOPMENT.md for the test checklist and limitations. Build all changes once via the existing GitHub Actions Build APK workflow.

### V2.2.1 — widget discovery repair
New widgets now have separate, named launcher previews and appear first in the app Gallery. The home screen provides direct Add One Touch Screen Lock, its settings, and an Android registration report. The APK verification gate checks the packaged version and all 42 provider registrations/classes. Use the V2.2.1 build artifact; update over V2.2 without uninstalling. Direct pinning remains launcher-dependent. See DEVELOPMENT.md.

### V2.3
Responsive IPV-inspired glass dashboard; normal (optional lock-only Accessibility) and secure Device Admin locking; green glow; Smart Alarm with three app-owned on/off alarm slots and phone Clock shortcut; Live Stopwatch, Quick Timer and Day Progress. Includes the V2.2.1 widget discovery improvements, 45 providers in total. Review DEVELOPMENT.md for permissions, testing boundaries and deployment.

### V2.3.1 verification hotfix
Apply to the existing V2.3 source tree. Replaces SDK text-manifest parsing with direct binary manifest validation, keeps the 45-provider and DEX-class verification gate, and changes the expected version/artifact to V2.3.1. No app feature or appearance changes. See DEVELOPMENT.md.

### V2.4 — Compact and Calendar update
One cumulative overlay with the earlier build fixes: centered green lock, smaller responsive glass widgets, five saved alarm slots with compact paging, previous/next month calendar + reset, wrapped scrollable tasks, compact holiday and prayer tables, live next-prayer countdown and compact Composer. Keep the original signing key and update in place. Long-press and resize widgets; launcher grid determines actual side-by-side placement. See DEVELOPMENT.md for setup and test notes.

### V2.5 — Smart Alarm Sound & Snooze
Each of the five alarms now has its own ringtone or local audio file, 10-second preview, vibration, volume cap, optional 30-second gradual volume and selectable Snooze duration. Existing saved alarms, timer, widget designs and all V2.4 features remain. Grant precise-alarm and notification permissions, test real alarm delivery on your device, and use an update in place. See DEVELOPMENT.md.


### V2.6 — Smart To-do management
The home-screen To-do widget shows only pending tasks. Tapping a pending task immediately marks it completed and refreshes the list; the new item count and progress bar still count all tasks. Completed tasks remain saved. Tap the widget pencil/header to open Productivity → To-do & Sticky notes, or use + to open the same editor with the new-task field focused. Under Completed, uncheck a task to restore it to the widget. Edit text, move tasks up/down within their status group, and explicitly confirm permanent deletion. Legacy tasks and status are retained; stable IDs prevent wrong-task completion after reordering or duplicate names. Both native scroll adapters filter the pending list. No launcher long-press gesture is required.

The patch retains all V2.4–V2.5 changes, version 20, the same package and signing key. Update the existing repository in one commit and install over the previous APK without uninstalling. Local model, source, date/alarm and synthetic APK tests passed; actual APK and launcher behavior still require GitHub Actions and phone testing.


### V2.7 — Widget Theme Studio (includes V2.6)
Open **Widget Theme Studio** from the dashboard or Settings. Four visual presets use the real glass renderer: Clear Multicolor, Pure Transparent, Frosted Multicolor and Single Color Glass. The six original glass materials remain selectable, and the current design is unchanged until saved. Choose a tint from the color palette or enter a custom hex value, adjust opacity, rounded corners, rim thickness and depth, and customize supported text color/size. Pure Transparent removes the outer card and decorative to-do row backgrounds; functional icons, table dividers and state highlights still appear. Frosting is a simulated static satin material, not a live blur of the phone wallpaper.

Select **Global theme — all widgets** and Save global theme to change defaults while preserving individually styled instances. **Apply this design to EVERY widget** explicitly resets design overrides only. To mix themes, select an already pinned widget by name, ID and reported size, make changes, then choose Save this widget only; Use global theme again removes that instance's customization. Widget positions are launcher-owned and are not available to the app. Preview shows a sample wallpaper and generic text rather than the actual launcher wallpaper. Existing global themes remain supported by backup; device-specific widget IDs/overrides are kept on in-place update, not included in a portable backup.

V2.7 retains V2.6 smart task filtering/edit/reorder/restore/deletion protection, all five alarm slots and their sound/snooze settings, 45 providers, app icon, app ID and signing key. Local theme/task/date/alarm logic and source checks passed. The Android APK build and on-device visuals must be tested with GitHub Actions and an installed APK.


### V2.7.1 — Transparent glass border
Pure Transparent now has a fully clear center and a thin neutral luminous glass rim, without fill or shadow. Its corner radius and rim thickness are editable; existing transparent zero-thickness settings render with a thin default rim. Other themes and V2.6 To-do improvements remain unchanged.


### V2.8 — Auto-height To-do card
The visible glass card adapts to the number of pending tasks with one, two, three or four row slots (81, 114, 147 or 180 dp). Four is the maximum number of fully visible rows; additional tasks stay in the native scrollable list and show the down-arrow overflow cue. A smaller launcher slot may fit fewer than four. Completing a task shrinks the card when the pending count falls below four; restoring a task expands it again. If all tasks are complete, one compact message row remains. Sticky notes remain saved and accessible in the separate Note widget/editor; they no longer enlarge the task card, and a short note can appear in the empty state. On standard Android launchers only the visible card can resize automatically; the home-screen grid cells remain allocated until manually resized. The minimum requested resize height is 81 dp and the visual maximum is 180 dp, with allowance for launcher grid rounding.
All V2.7.1 glass themes and prior cumulative changes remain included.
