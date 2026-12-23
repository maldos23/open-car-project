# Embedding other apps' windows (research notes)

Goal: show another app (e.g. a navigation app) *running inside* an area of the launcher.
This is **not possible for a regular third-party launcher**; these notes collect the options for
OEMs or system-app builds. On head units whose adbd runs as root the launcher does it with a
VirtualDisplay (`data/embed/EmbeddedAppSession.kt`: the embedded map and Android Auto modules);
elsewhere it reads next-turn guidance from notifications and opens the nav app full-screen.

> API names below are a guide. Several are `@SystemApi`/hidden and change between platform
> releases — use the AOSP source for your branch as the reference.

## Options

| Approach | Who can use it | Notes |
|---|---|---|
| **Activity Embedding** (Jetpack WindowManager, API 32+) | Any app, for **its own** activities; other apps' activities only if they opt in (`android:allowUntrustedActivityEmbedding` or `knownActivityEmbeddingCerts`) | Split the task side-by-side. Navigation apps don't opt in, so not useful here. |
| **TaskView / TaskFragmentOrganizer** (API 33+) | System apps (platform-signed) | What Android Automotive's `CarLauncher` uses to host the map. |
| **VirtualDisplay + SurfaceView** | Needs `CAPTURE_VIDEO_OUTPUT`/system privileges to launch third-party apps on a private display | Launch with `ActivityOptions.setLaunchDisplayId(...)`; input forwarding is up to you. |
| **Android Auto / Car App Library templates** | Apps that implement them | Rendering requires the Android Auto host, not a launcher. |

## Requirements for the system-app route

1. Sign with the platform key (or ship it in the OEM image).
2. Install in `/system/priv-app` with a privapp-permissions allow-list
   (see [HOTSPOT.md](HOTSPOT.md) for the procedure).
3. Build against the platform SDK if you need hidden APIs. Reflection does **not** bypass the
   permission checks.

### VirtualDisplay sketch

```kotlin
val dm = context.getSystemService(DisplayManager::class.java)
val display = dm.createVirtualDisplay("embedded-app", width, height, densityDpi, surface, 0)
val options = ActivityOptions.makeBasic().setLaunchDisplayId(display.display.displayId)
context.startActivity(appIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), options.toBundle())
```

Without system privileges the launch is rejected with a `SecurityException` for apps that
aren't yours.

## Android Automotive OS

On AAOS the OEM launcher already embeds apps (`CarLauncher` + `TaskView`). The practical
path there is to extend the system launcher rather than replace it.

## Decision: Android Auto module

**Status:** accepted, 2026-12-23. **Goal:** the phone's Android Auto inside the home screen,
without covering the climate strip.

| Option | Result |
|---|---|
| **Host an installed receiver app** in a card | **Chosen.** Reuses `EmbeddedAppSession`; the receiver's authors keep up with protocol changes. Needs root adb and a second app. |
| Copy a receiver's code (Open Headunit) | Rejected: it is AGPL-3.0 and this project is Apache-2.0, so the combined APK would have to be AGPL. |
| Write our own receiver | Rejected: large (USB, Bluetooth, Wi-Fi, TLS, video, audio) and Google changes the undocumented protocol. |

- **Climate:** the card is part of the grid, so it ends above the docked strip; the pop-up bar is
  drawn over it. No Android Auto-specific code is needed.
- **Full screen:** receivers open their projection themselves when the phone connects. If that
  covers Home (also when opened by hand), the app is moved back to the card; over another app, on the next return to Home.
- **Unverified:** how each receiver behaves while its card is hidden (its display is off then).
