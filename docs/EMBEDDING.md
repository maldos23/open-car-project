# Embedding other apps' windows (research notes)

Goal: show another app (e.g. a navigation app) *running inside* an area of the launcher.
This is **not possible for a regular third-party launcher**; these notes collect the options for
OEMs or system-app builds. On head units whose adbd runs as root the launcher does it with a
VirtualDisplay (`data/embed/EmbeddedAppSession.kt`: the embedded map module and the
connected phone's Android Auto / CarPlay);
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

## Decision: Android Auto / CarPlay in the home screen

**Status:** accepted, 2026-12-23. **Goal:** the connected phone's screen inside the launcher,
automatically, without covering the climate strip.

| Option | Result |
|---|---|
| **Host the installed receiver app (ZLink)** | **Chosen.** Reuses `EmbeddedAppSession`; the receiver's authors keep up with protocol changes. Needs root adb. |
| Copy a receiver's code (Open Headunit) | Rejected: it is AGPL-3.0 and this project is Apache-2.0, so the combined APK would have to be AGPL. |
| Write our own receiver | Rejected: large (USB, Bluetooth, Wi-Fi, TLS, video, audio) and Google changes the undocumented protocol. |
| A card the user adds to the grid | Rejected after trying it: small, and empty while no phone is connected. |

- **When it shows:** `PhoneLinkSource` follows ZLink's `com.zjinnova.zlink` broadcasts (`status` =
  `CONNECTED` / `DISCONNECT`) and `PhoneProjection` takes the grid's place between the top bar and
  the dock. Without root adb nothing changes: ZLink keeps its own full screen.
- **Larger view:** `phoneCoversTopBar` (off by default) removes the top bar
  from composition, so its weather and animation work stops too, and freezes the background. The motion glow
  keeps running (with its own GPS and sensors) if enabled. The bar goes at once,
  not animated: every step would resize ZLink's display.
- **Speed and gear lever:** what the top bar shows of them moves out of the phone's way (`core/pure/PhonePlacement`). The
  speedometer goes to the middle of the status bar, without the scene, if that is at least 30 dp tall. The lever goes to the
  docked bar, at the same side, or to a slot of fixed width at the left of the dock; the turn signals go with it only if they
  are around it. A narrow dock shows one gear instead of all, then gives up the clock. Nothing shares a place: with the speed
  in the status bar the island is in the dock, whose middle the lever's slot never reaches. All of it changes at once and
  the bars keep their height, or ZLink's display would be resized.
- **Notifications:** while the phone shows, the notification island rests in the middle of the dock, in
  the assistant's place, clear of the phone's own top edge. The dock keeps its height, or ZLink's
  display would be resized.
- **Full screen:** if the phone connects while ZLink is in front, Home comes forward and takes it in.
  If ZLink covers Home later, it is moved back; over another app, on the next return to Home.
- **ZLink crash:** it dies ("Fragment not attached to a context") if its activity is recreated a few
  seconds after a cold start, so it is moved to its display right after starting.
- **Other receivers:** not detected; each needs its own connection signal.
