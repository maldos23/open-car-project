# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/). Entries are grouped from Conventional Commit types.

## [Unreleased]

## [0.31.0] - 2026-12-26

### Added

- **Undo when removing:** after taking a card, widget or shortcut off the home screen or the bar, a
  message lets you put it back where it was for 6 seconds. Widgets keep their configuration
- **Clear notifications:** each one that can be dismissed has a button to clear it, with "Clear all"
  when there are several and 5 seconds to undo

### Screenshots

**Undo when removing:** the message appears just above the bar for 6 seconds.

![Message above the bar offering to undo after removing a card](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.31.0/undo-removal.png)

**Clear notifications:** one by one with the x, or all at once; the ones that can't be dismissed stay.

![Notifications with a clear button on each, and the undo after clearing one](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.31.0/clear-notifications.png)

## [0.30.0] - 2026-12-25

### Added

- **Edit home screen (Settings):** a visible way to start editing, besides holding a finger on the
  home screen
- **Lock home screen (Settings, off by default):** holding a finger on the home screen no longer
  starts editing it
- **Music card:** with nothing playing, tapping it opens your music app

### Changed

- **Editing the home screen** now needs a longer hold (0.8 s), so a slow press on a bumpy road doesn't
  start it by accident. Over the built-in map it stays as it was

### Fixed

- **Shortcuts to uninstalled or disabled apps** no longer stay blank and dead: they are marked as not
  available, and tapping one offers to remove it from the home screen and the bar

### Screenshots

**Edit and lock:** both are in Settings, below the grid size.

![Edit home screen button and Lock home screen switch in Settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.30.0/edit-and-lock-settings.png)

**On the home screen:** a shortcut whose app is gone keeps its name and gets a mark, here and in the bar.
Tapping the idle music card opens your music app.

![A marked shortcut next to the music card with nothing playing](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.30.0/idle-player-and-missing-app.png)

**Clean up with a tap:** tapping a marked shortcut offers to remove it.

![Dialog offering to remove the shortcuts of an app that is not available](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.30.0/remove-shortcut.png)

## [0.29.2] - 2026-12-25

### Fixed

- **Docked climate bar:** on units with back, home and recents buttons, it no longer hides behind them:
  the whole bar now sits below the buttons, and apps end above both. It also works on units rooted with
  `su`; before, it needed root adb. Units without buttons keep it as it was

### Screenshots

**Below the buttons:** the whole climate bar at the bottom, with the buttons and the app above it.

![The climate bar below the navigation buttons on the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.29.2/climate-below-buttons.png)

## [0.29.1] - 2026-12-25

### Fixed

- **Centered speedometer:** the notification bubble no longer covers it; it opens on the free side of the
  top bar, or just below the bar on narrow screens

### Screenshots

**The bubble beside the speedometer:** at rest and open.

![The notification bubble on the free side of a centered speedometer](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.29.1/bubble-beside-speedometer.png)

## [0.29.0] - 2026-12-25

### Added

- **Navigation bar (Settings, off by default):** the launcher's own back, home and recents buttons,
  simpler and matching its theme, drawn exactly over Android's in every app. Turn it on with one tap
  on units with root, or in Accessibility. It uses an accessibility service that can't read the
  screen; Android's own buttons stay underneath, so you are never left without them
- **Your buttons, your way:** three icon styles, three sizes, four positions, black or theme-colored
  bar, accent color, back on the right, fading when idle, and a fourth button for notifications, quick
  settings or the assistant
- **Gestures on the navigation bar:** hold Home for the assistant or Recents for split screen, and
  swipe along the bar for the previous app. Every icon has its own small animation, the back arrow
  turns down while the keyboard is open, and a dot tells you about new notifications

### Screenshots

**The new buttons:** simple icons on the launcher's own background; the home icon fills in on the home screen.

![The launcher's back, home and recents buttons under the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.29.0/nav-bar-home.png)

**In every app:** the back arrow turns down while the keyboard is open.

![The navigation bar under the keyboard in another app](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.29.0/nav-bar-keyboard.png)

**The setting:** a live preview, with one tap to turn it on with root.

![Navigation bar options in Settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.29.0/nav-bar-setting.png)

## [0.28.0] - 2026-12-25

### Added

- **Routes in the notification bubble:** while Google Maps, Waze or another navigation app guides you,
  the bubble shows the next turn and opens a preview at each new one. Tap it for the full instruction,
  the arrival and the app's buttons; tap again to open the app, or swipe it away until the next turn

### Fixed

- **News and other grouped notifications:** those sent only as a group summary now appear, and the open
  preview no longer cuts off the buttons under a picture with long text

### Changed

- **Android Auto / CarPlay:** while the phone is on the home screen, the notification bubble moves to
  the bottom, in the assistant button's place, and opens upward. The assistant returns when there is
  nothing to show; swipe the bubble down to dismiss it. It now also shows with the larger view

### Screenshots

**In the assistant's place:** with a phone on the home screen, the bubble rests in the dock. Shown here
with a simulated route, before the phone sends its picture.

![Next turn in the bubble at the center of the dock](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.28.0/route-in-dock.png)

**Open route:** tap the bubble for the instruction, the arrival and the app's buttons.

![Open route above the dock, with an exit button](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.28.0/route-open-in-dock.png)

**Without a phone:** the bubble stays at the top, as before.

![Open route at the top of the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.28.0/route-open.png)

## [0.27.0] - 2026-12-25

### Added

- **Takeoff at ultra speed (Settings, off by default):** when the car reaches the speed you choose
  (120 km/h by default), the whole screen lifts off, shows your speed in big numbers for about three
  seconds while stars, planets and alien ships go by, and lands back in place. It plays once per run,
  a tap skips it, and it never plays over a connected phone. The Test button tries it with the car
  parked

### Screenshots

**The speed in big numbers:** planets, stars and alien ships go by while the screen is away.

![The speed in big numbers in space, with a planet and two alien ships](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.27.0/takeoff-speed.png)

**Takeoff:** the whole screen lifts off when you reach the speed you choose.

![The home screen lifting off over a warm light](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.27.0/takeoff-lift.png)

**The setting:** choose the speed, or try it with the Test button.

![Takeoff at ultra speed in Settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.27.0/takeoff-setting.png)

## [0.26.0] - 2026-12-25

### Added

- **20 new speedometer styles (Settings → Speedometer style):** pixel art (digits, tachometer, bars,
  hearts, handheld console), minimalist (just the number, thin arc, needle, line, dots), tachometers
  (classic, racing, shift lights, 80s) and LED display, neon, head-up, vintage, odometer and terminal.
  Pick them from a catalog with previews. Their red zone starts at the rocket speed. The circle stays
  the default
- **Speedometer on its own, wherever you want it:** with the speed scene off, place the speedometer on
  the left, center or right of the top bar. If the weather is already there, they swap places

### Screenshots

**20 new styles:** pixel art, minimalist, tachometers and more.

![The 20 new speedometer styles](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.26.0/speedometer-styles.png)

**Only the speedometer:** in the center, on the right or on the left of the top bar.

![Speedometer in the center, right and left of the top bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.26.0/speedometer-position.png)

**The settings:** choose the position and the style from a catalog with previews.

![Speedometer position and style in Settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.26.0/speedometer-settings.png)

## [0.25.2] - 2026-12-25

### Changed

- **Releases:** every merge into `main` is now tagged and published automatically. The app itself is the same as 0.25.1, whose startup animation fix is included

## [0.25.1] - 2026-12-25

### Fixed

- **Startup animation:** it now covers the whole screen when the climate bar is docked; a strip was left uncovered at the bottom

## [0.25.0] - 2026-12-23

### Added

- **Startup animation (Settings, off by default):** a full-screen animation plays when the car turns
  on and the head unit wakes up. Choose Kia GT-Line, Kia, Jeep, Chevrolet, Ford, Toyota, Nissan,
  Suzuki or Honda, or your own video or picture. A tap skips it and reverse gear always removes it.
  Needs "display over other apps"

### Screenshots

**When the car turns on:** the animation covers the whole screen, system bars included, then fades
to the app you left open. Shown here with Kia GT-Line.

![Kia GT-Line startup animation](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.25.0/startup-animation.png)

**Nine animations:** each one follows its brand's emblem.

![The nine built-in startup animations](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.25.0/startup-animation-brands.png)

**The setting:** choose an animation, or your own video or picture, and try it with the Test button.

![Startup animation options in Settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.25.0/startup-animation-setting.png)

## [0.24.1] - 2026-12-23

### Fixed

- **Climate bar:** it no longer covers the on-screen keyboard while typing in any app; the keyboard now opens over the bar. The docked strip hides while the keyboard is open and comes back when it closes

## [0.24.0] - 2026-12-23

### Added

- **Android Auto and CarPlay in the home screen:** when your phone connects through the head unit's
  ZLink app, its screen appears by itself between the top bar and the dock, above the climate strip.
  Your home screen comes back when it disconnects. Needs root adb, like the embedded map
- **Larger Android Auto / CarPlay (Settings, off by default):** the phone also takes the place of the
  weather and speedometer, which stop updating (GPS included) until it disconnects

### Screenshots

**Phone between the bars:** the phone's view takes the place of the modules, under the weather and
speedometer. Shown here with ZLink's start page, before the phone sends its picture.

![Phone view between the top bar and the dock](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.24.0/phone-between-bars.png)

**Larger view:** the phone also covers the weather and speedometer. Car alerts, like an open door,
still show on top.

![Larger phone view with an open door alert on top](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.24.0/phone-larger.png)

**The setting:** off by default, in Settings below the embedded map options.

![Larger Android Auto / CarPlay switch in Settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.24.0/phone-larger-setting.png)

## [0.23.0] - 2026-12-23

### Changed

- **Climate bar:** the blue-to-red temperature bars now sit below each zone's temperature (driver
  and passenger) instead of next to it, and only for the zones the car reports

### Screenshots

**Docked climate strip:** the bars sit below each zone's temperature.

![Docked climate strip with a bar row below each temperature](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.23.0/climate-bars-docked.png)

**Climate popup:** same bars, in the dark and light themes.

![Climate popup in the dark and light themes](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.23.0/climate-bars-popup.png)

## [0.22.0] - 2026-12-15

### Added

- **Volume indicator:** the launcher's volume indicator can now go at the top, center or bottom,
  in three sizes, and stay on screen 1.5 to 6 seconds (Settings, under the indicator switch). The
  stereo's own bar is part of its firmware and still shows.

### Screenshots

**Volume indicator at the top, small:** sits below the stereo's own bar.

![Volume indicator at the top, small](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.22.0/volume-top-small.png)

**Volume indicator in the center, large:** easy to read at a glance.

![Volume indicator in the center, large](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.22.0/volume-center-large.png)

## [0.21.0] - 2026-12-08

### Added

- **Background color:** with the flat background, pick the theme color, one of the presets or any custom color (hue, saturation and brightness sliders) in Settings
- **Car tell-tales:** in the docked climate strip (or in the dock when the strip is off), a green headlight icon while the headlights are on and an **R** badge in reverse, read from the head unit (QF firmware). Turn signals and P/N/D don't reach this head unit, so they aren't shown

### Changed

- **Docked climate strip:** black, thinner (52 dp) and without the card: driver temperature at the left edge, passenger at the right, fan or "Off" in the middle. It shows the climate as off until the car reports it, instead of an empty strip

## [0.20.0] - 2026-12-08

### Added

- **Music bars follow the music:** the bars in the music widget, the island and the floating bubble
  move with the audio actually playing. Turn on "Bars follow the music" in settings (it asks for
  the microphone permission to read the audio output; nothing is recorded). Off, or without the
  permission, they keep their usual animation.

### Screenshots

**Bars follow the music.** With a beat playing, the equalizer in the music widget and the level
meter in the island rise and fall with the audio instead of a fixed loop.
![Music bars following the audio](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.20.0/music-bars-follow-music.png)

**The setting.** "Bars follow the music" sits under the floating island switch; turning it on asks
for the microphone permission, used only to read the audio output.
![Bars follow the music setting](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.20.0/music-bars-setting.png)

## [0.19.2] - 2026-12-08

### Fixed

- **Floating music island:** it hides while you are inside the app that is playing (Apple Music,
  Spotify…) and comes back when you leave it. Needs "usage access": grant it from the button under
  the island switch in settings; without it the island behaves as before.

## [0.19.1] - 2026-12-08

### Fixed

- **Stereo AC popup:** once turned off in Climate settings, the launcher keeps the stereo's own AC popup off after the car is switched off and on (turn the switch off once more after updating)

## [0.19.0] - 2026-12-08

### Added

- **Docked climate bar:** with the climate bar over every app, "Always visible" keeps it fixed at
  the bottom of the screen and shrinks every app above it, so it never covers maps or buttons.
  Uses the head unit's root adb (`wm overscan`), so it needs Android 10 or older.

### Screenshots

**Docked climate bar.** The climate bar stays fixed at the bottom over any app, here the stereo's
sound settings, and the app is resized so its tabs end right above the bar instead of under it.
![Docked climate bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.19.0/docked-climate-bar.png)

## [0.18.0] - 2026-10-28

### Added

- **Launcher door alert:** a setting in Climate to show open doors, trunk and hood over every app
  with the launcher's design (a car from above with what's open in red) instead of the stereo's
  own view, read live from the CAN app. The stereo's view comes back when it's switched off.
- **Launcher volume indicator:** an optional pill over every app with the launcher's design when
  the volume changes (knob, steering wheel or dock). The stereo's own bar can't be switched off by
  a regular app, so it still shows at the top.
- **Resume the last track:** the player keeps the last song and app after the car restarts; Play
  wakes that app up and resumes it.

### Fixed

- **Volume:** on QF head units the dock volume shows and changes the stereo's real volume (the one
  its own bar shows), not Android's music stream.

### Screenshots

**Launcher door alert.** Open doors, trunk and hood slide down from the top over any app, here
over Maps, and the stereo's own door view stays hidden.

![Launcher door alert](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.18.0/door-alert.png)

**Launcher volume indicator.** A pill near the bottom while the volume changes, over any app.

![Launcher volume indicator](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.18.0/volume-pill.png)

**Resume the last track.** After a restart the player shows the last song in pause; Play wakes
that app up and resumes it.

![Last track remembered](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.18.0/media-restored.png)

## [0.17.0] - 2026-10-28

### Added

- Settings → "Updates": shows the installed version, checks the latest GitHub release and, if it
  is newer, downloads and installs it in place (Android asks to confirm, and the first time to
  allow installing from Open Car Project). Updating keeps your settings and layout.
- "Notify me about updates" (on by default): checks GitHub once a day and posts a notification,
  also shown in the island, when a new version is out; tapping it starts the update.

### Screenshots

**Updates in Settings.** Settings → "Updates" shows the installed version; "Check for updates"
looks at the latest GitHub release and, when it is newer, "Download and install" updates the
launcher in place, keeping your settings and layout.

![Updates section in Settings with a newer version available](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.17.0/updates-settings.png)

**Update notification.** Once a day the launcher checks GitHub and, when a new version is out,
posts a notification (here in the island and the notifications card). Tapping it starts the update.

![Update available notification on the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.17.0/update-notification.png)

## [0.16.0] - 2026-10-28

### Added

- Settings → Climate → "Over every app" (off by default, under "Climate bar"): the climate bar
  also slides up over other apps, such as a map, with the same show and hide animation. It never
  takes the keyboard and only covers itself. Needs "display over other apps".

### Changed

- With the air going only to the windshield ("FRONT"), the climate bar and card show the usual
  front defrost symbol (windshield with rising arrows) instead of the seated person.

### Screenshots

**Climate bar over every app.** With "Over every app" on, a climate change slides the bar up over
the app in front (here, Google Maps) for a few seconds, then it slides away. Here the air goes to
the windshield, shown with the new front defrost symbol.

![Climate bar over Google Maps with the front defrost symbol](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.16.0/climate-bar-over-apps.png)

## [0.15.1] - 2026-10-28

### Fixed

- The floating music island expands and shrinks much faster, and when shrunk the whole bubble
  (except the cover, which opens the music app) expands it again, not just the level meter.

### Screenshots

**Faster floating island.** The island over Google Maps now resizes in a fraction of the time,
and a tap anywhere on the shrunk bubble (except the cover) expands it.

![Floating music island over Google Maps](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.15.1/floating-island-snappy.png)

## [0.15.0] - 2026-10-28

### Added

- Settings → "Floating music island" (off by default): while music plays and you're in another
  app, such as a map, the player floats over it as a small black island with the cover, title
  and controls. Drag it anywhere and it stays there, also after a restart. Only the cover opens
  the music app; with "Shrinkable island" (off by default) a tap on the title shrinks it to a
  bubble. It covers nothing but itself, hides when you go back Home and 15 s after the music
  pauses. Needs "display over other apps".

### Screenshots

**Floating music island.** With music playing, the player floats over the app in front (here,
Google Maps) with its cover, title and controls. Drag it anywhere: it stays there next time.
Only the cover opens the music app.

![Floating music island over Google Maps](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.15.0/floating-island.png)

**Shrinkable island.** With "Shrinkable island" on, a tap on the title shrinks it to a bubble
with the cover and a level meter; a tap on the bubble expands it again.

![Floating music island shrunk to a bubble](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.15.0/floating-island-shrunk.png)

**Settings.** Settings → "Floating music island" and, below it, "Shrinkable island". Both are
off by default.

![Floating music island settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.15.0/floating-island-settings.png)

## [0.14.1] - 2026-10-27

### Added

- Settings → "Smooth animations" (off by default): backgrounds, glows, weather and player
  effects animate at full frame rate again instead of the lighter ~12 fps, at the cost of more
  CPU and GPU (on a K706 the home screen went from ~83% to ~177% total CPU).

### Screenshots

**Smooth animations.** Settings → "Smooth animations" brings the decorative animations back to
full frame rate for units with CPU to spare. Off by default to keep the lighter ~12 fps.

![Smooth animations setting turned on](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.14.1/smooth-animations.png)

## [0.14.0] - 2026-10-27

### Changed

- Much lower CPU and GPU use on head units:
  - The embedded map no longer runs while you're in another app or the screen is off (the
    navigation app keeps guiding in the background, as when you switch to it).
  - Map frames are shown as their own layer instead of redrawing the whole home screen every frame.
  - Decorative animations (background, glows, weather, player) run at a lower frame rate.
  - The speed scene holds still while the car is parked under a dry sky.
- Settings → "Embedded map resolution" (100% by default; 75% or 50%): the navigation app draws
  the card at a lower resolution and the system scales it up, for less CPU/GPU at the cost of a
  softer map. Touches are scaled to match.

### Screenshots

**Lighter home screen.** The same home screen with Waze live in its card, now at a fraction of
the cost. Measured on a K706: in another app total CPU went from ~215% to ~60% (the embedded map
stops drawing when nobody sees it), and the launcher redraws ~15 times a second at ~19 ms per
frame instead of ~28 at ~69 ms.

![Home screen with the embedded Waze card](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.14.0/embedded-map-light.png)

**Embedded map resolution.** Settings → "Embedded map resolution" lets the navigation app draw
the card at 75% or 50% and the system scales it up: a bit softer, a bit lighter. 100% by default.

![Embedded map resolution setting at 50%](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.14.0/embedded-map-resolution.png)

## [0.13.2] - 2026-10-27

### Fixed

- Assistant "App logo" style: on head units with no default assistant set in the system, the
  pill (and its preview in Settings) showed the animated bars instead of a logo; it now shows the
  logo of the app that answers the assistant button (usually Google).
- Media player card: the artwork no longer disappears when the card is resized. Small sizes show
  it beside the text (up to 40% of the width), and the smallest one shows it behind the play button.

### Screenshots

**Assistant with the Google logo.** With "App logo" chosen, the assistant pill at the bottom shows
the Google "G" even on head units that have no default assistant set in the system.

![Assistant pill with the Google logo](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.13.2/assistant-google-logo.png)

**Artwork at every size.** Resizing the music card no longer drops the cover: in a short card it
sits beside the title and controls, and in the smallest size it fills the card behind the play button.

![Short music card keeping its artwork while resized](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.13.2/media-cover-compact.png)

![Smallest music card with the artwork behind the play button](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.13.2/media-cover-mini.png)

## [0.13.1] - 2026-10-27

### Fixed

- Embedded map: opening the app drawer and coming back no longer restarts the map app.
- Embedded map: after using the navigation app full screen (or after the head unit closes it in
  the background), the card puts it back within a couple of seconds, with its current state,
  instead of freezing on an old frame.

### Screenshots

**Embedded map stays live.** Back on the home screen after using Waze full screen, the card shows
the app as it was left (here the "Going home?" prompt dismissed in the full app) within a couple
of seconds. Opening the app drawer no longer restarts it, and if the head unit closes the app in
the background the card relaunches it by itself.

![Embedded Waze card showing the state left in the full app](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.13.1/embedded-map-restored.png)

## [0.13.0] - 2026-10-27

### Added

- Settings → Reverse camera → "Clean up the image" (off by default): the analog reverse video is
  processed on the GPU before it's shown: interlacing lines blended, edge-preserving and temporal
  denoise (removes most of the analog grain, colour speckles included), and a light sharpen.
  "Noise reduction", "Sharpness", "Brightness" and "Contrast" sliders tune it live while the
  camera is open. Falls back to
  the plain preview if the GPU can't run it.

### Changed

- Reverse overlay radar: a one-color top view of the car with three proximity arcs in front and
  behind. The installed sensors are counted and their readings interpolated across the bumper, so
  the arcs grow towards the car right where the obstacle is, with smooth transitions.

### Fixed

- With "Hide the system camera" on, the head unit's full-screen reverse view is closed the moment
  it appears (it announces itself), instead of staying on screen for up to a few seconds.
- The reverse overlay shows even if reverse was engaged right as the launcher started, and its
  radar panel is no longer squeezed into a thin strip.
- The floating reverse camera is no longer mirrored compared to the head unit's own view: it
  applies the same flip the system camera app does (`persist.sys.backcar_mirror`).

### Screenshots

**Top-view radar.** The reverse overlay shows the car from above in one color, with three
proximity arcs in front and behind. The sensors the car has are counted and their readings
interpolated across the bumper, so the arcs light up right where the obstacle is and grow
towards the car (green, amber, red) as it gets closer.

![Reverse radar as a top view of the car](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.13.0/reverse-radar.png)

**Cleaner reverse camera.** "Clean up the image" processes the analog video on the GPU. Left:
noise reduction at 0%; right: at 100%, same night scene on a K706. Colour speckles and flicker
are gone (frame-to-frame noise 13.6 → 3.4). Noise reduction, sharpness, brightness and contrast
are sliders applied live.

![Reverse camera before and after the cleanup](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.13.0/reverse-clean-image.png)

## [0.12.0] - 2026-10-27

### Added

- "Maps (embedded)" module: Google Maps (or Waze) runs live inside a home-screen card and
  responds to touch. It needs a head unit whose adbd runs as root on TCP port 9876 (for example
  the K706); the first time, allow USB debugging for the launcher in the system prompt. On
  other devices the card explains it isn't available and offers to open the map normally.
  Settings → "Embedded map app" picks Google Maps or Waze (Automatic uses the default
  navigation app).

### Screenshots

**Maps inside a card.** Add "Maps (embedded)" from "+" and Google Maps or Waze runs live in the
card and responds to touch like the real app. Captured on a K706 head unit, where adb runs as
root on port 9876.

![Google Maps running inside a home-screen card](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.12.0/embedded-map.png)

**Choose the map app.** Settings → "Embedded map app" switches the card between Google Maps and
Waze; Automatic keeps the default navigation app.

![Embedded map app picker in Settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.12.0/embedded-map-setting.png)

## [0.11.1] - 2026-10-27

### Fixed

- The player no longer stays on "Nothing playing" when the car wakes up with music already
  playing: some head units (seen on a Unisoc K706) skip the system's session-change event after
  sleep, so the launcher now re-checks the active media session while it's on screen.

### Screenshots

**Player recovers after the car wakes up.** When the head unit wakes from sleep and the music app
starts a new session without the system telling the launcher, the player card picks it up on its
own within a few seconds instead of staying on "Nothing playing".

![Player showing the current track after waking](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.11.1/player-after-wake.png)

## [0.11.0] - 2026-10-27

### Added

- Climate module for head units with a QF CAN app (`com.qf.vehicle`): cabin temperatures,
  power, A/C, AUTO, recirculation, air direction, defrosters and fan. The launcher follows the
  car configured in the head unit (`persist.sys.car_mode`) and sends the same commands as the
  vendor's own AC panel, so it works with every car and CAN box that app supports.
- Climate card redesign: ice flakes blowing with the fan (they settle and fade when the climate
  is off), fan level as bars with the car's own number of levels, and the air direction icon.
- Settings → Climate: switch the head unit's own AC popup on or off, and an optional climate bar
  at the bottom of the home screen with blue-to-red temperature bars.
- Reverse camera overlay (Settings → Reverse camera, off by default): in reverse, a floating,
  draggable window over any app shows the rear camera next to the CAN parking sensors (front,
  rear and side bars plus the nearest rear distance). The camera is captured at its native
  720x480 with high-quality edge and noise processing, sharper than the system's upscaled view.
  Needs "display over other apps"; the settings row opens that permission and has a Test button.
  "Hide the system camera" closes the head unit's own full-screen reverse view so the floating
  one is visible; the floating camera reopens as soon as the system releases it.


### Screenshots

**Climate module.** On head units with a QF CAN app, the climate card shows both cabin
temperatures, power, fan level and air direction, with ice flakes blowing while the A/C is on.
The optional climate bar (Settings → Climate) slides up at the bottom of the home screen when the
climate changes, and the same section can hide the head unit's own A/C popup.

![Climate card](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.11.0/climate-card.png)

**Reverse camera.** In reverse, a floating window over any app shows the rear camera next to the
parking sensors, which turn green, amber or red as an obstacle gets closer. Captured on the
emulator with its virtual camera (no CAN radar there, hence "No sensors").

![Floating reverse camera with parking sensors](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.11.0/reverse-camera.png)

## [0.10.4] - 2026-10-27

### Fixed

- Notifications and the media player no longer stay empty or frozen on head units whose system
  kills the launcher and never reconnects its notification listener (seen on a Unisoc K706):
  the launcher now detects the dropped listener and binds it again.

### Screenshots

**Player and notifications keep working after a restart.** When the system kills the launcher in
the background, the player card, the notifications card and the island reconnect on their own
instead of staying on "Nothing playing" until the head unit reboots.

![Player and notifications after the launcher restarts](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.10.4/media-after-restart.png)

## [0.10.3] - 2026-10-26

### Changed

- The project website is redeployed on every release, not only when its own files change.
  No app changes in this release, so there are no new screenshots.

## [0.10.2] - 2026-10-26

### Changed

- README (English, Spanish and Chinese) links to the project website and the latest APK.

### Screenshots

**Website link in the README.** The README now links to the project website and to the
latest APK, right under the language selector.

![README with the website and APK links](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.10.2/readme-links.png)

## [0.10.1] - 2026-10-26

### Added

- Project website (GitHub Pages) in English, Spanish and Chinese with a download button for the
  latest APK, plus a friendlier contributor guide with ready-to-paste AI prompts and a
  skills/agents reference.

### Screenshots

**Project website.** https://maldos23.github.io/open-car-project/ shows what the launcher does
with animated cards and screenshots, in English, Spanish and Chinese, and the download button
always points to the latest APK.

![Project website with the download button and the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.10.1/website.png)

## [0.10.0] - 2026-10-26

### Added

- Settings: shape of the built-in module cards (navigation, media, notifications): rounded or
  a wavy "flower" edge, with adjustable corners (0–32 dp).
- Settings: assistant button style with live previews: the animated Google pill, a pill with
  the default assistant app's logo, or just three animated sparkles in Google colors. The
  pills' colored halo and border can be turned off.

### Screenshots

**Flower-shaped modules.** Settings → Module shape → Flower gives the navigation, media and
notification cards a wavy edge; Module corners sets how round their corners are (0–32 dp).
The bottom bar shows the new sparkles assistant button.

![Module cards with the flower edge and the sparkles assistant button](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.10.0/flower-sparkles.png)

**Assistant style.** Settings → Assistant style picks the animated Google pill, a pill with
the default assistant's logo, or three animated sparkles, each with a live preview. Colored
border turns the pills' Google-colored halo and border on or off.

![Assistant style catalog with live previews and the colored border switch](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.10.0/assistant-styles.png)

## [0.9.0] - 2026-10-26

### Added

- Speed scene: past the rocket speed the vehicle shakes and sparks, turns into a rocket and
  lifts off into space; it lands back on the road when you slow down.
- Speed scene: a picture catalog of silhouettes, with new sports car, van, bus, motorbike and
  an 8-bit pixel cat with a rainbow trail.
- Speed scene: selectable animated scenery: city, pixel art, countryside, beach, desert, snow
  and jungle (the sky still follows the time and the weather).
- More detail on vehicles (doors, mirrors, exhaust, brake light, night headlight beam), cats
  (stripes, whiskers, blinking) and dogs (spots, collar, flapping ear, tongue out when fast).

### Screenshots

**Rocket launch.** Past the rocket speed (Settings → Speed scene → Rocket from) the car
shakes and throws sparks, a rocket grows out of it in the car's color, then it tilts and lifts
off while the city fades into space. When you slow down it plays backwards and lands.

![Vehicle turning into a rocket](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.9.0/rocket-launch.png)

**Pixel cat and pixel art scenery.** An original 8-bit cat that runs with a waving rainbow and
twinkling stars. Instead of a rocket it flies into space with a thicker rainbow. The pixel art
city has a banded sky, blocky clouds and windows that blink at night.

![Pixel cat on the pixel art city and flying in space](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.9.0/pixel-cat.png)

**Silhouette catalog.** Settings → Speed scene → Silhouette is now a row of picture cards
that you scroll sideways. It has 10 options, shown in the chosen color (the pixel cat keeps
its own colors).

![Silhouette catalog](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.9.0/silhouettes.png)

**Scenery.** Pick where you drive: city (default), pixel art, countryside (windmill, trees,
fence), beach (waves, palms, sailboat), desert (mesas, cacti, tumbleweed, heat haze), snow
(peaks, pines, snowfall) or jungle (vines, fireflies at night). Each one scrolls with your speed.

![Scenery catalog](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.9.0/sceneries.png)

The catalogs follow the light and dark themes.

![Catalogs in dark theme](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.9.0/catalog-dark.png)

## [0.8.0] - 2026-10-26

### Added

- Long-press an app in the app drawer to enter edit mode: icons jiggle and a trash button
  uninstalls them; tap outside an icon to finish.

## [0.7.0] - 2026-10-26

### Added

- The player shows the playing app's queue ("Up next") when the app publishes one: tap the list
  button, then a song to play it.
- The player's background is an animated gradient of the cover's colors that blends into the next
  track's.

### Changed

- The logo of the app that is playing moved to the player's bottom-right corner.

## [0.6.1] - 2026-10-26

### Fixed

- Touching anywhere outside the open notification island (or pressing Back) collapses it, and
  the touch no longer reaches what is underneath.
- The notification island no longer overlaps the weather or the speed scene: it only takes the
  free space between them, also on smaller screens, and the open preview grows downward.

## [0.6.0] - 2026-10-26

### Added

- The media player shows the logo of the app that is playing.

### Fixed

- Apps whose logo lives in the icon's background layer, such as Chrome, no longer show up as a
  blank square on the desktop and in the dock.
- After installing or updating the launcher, the player picks up audio from other apps right
  away instead of showing "Nothing playing".

## [0.5.0] - 2026-10-26

### Changed

- Tapping the notification island expands it into the full preview, the same one the
  notifications module shows: long text, picture, progress and the app's buttons, and Android's
  own view for special notifications such as playback, radio or calls. The music bubble shows
  player controls. Tap again to open the app; swipe up to close it.

## [0.4.1] - 2026-10-25

### Fixed

- The weather comes back as soon as the internet does after an outage, instead of up to 30 minutes later.
- The weather and city follow the car: refreshed every 15 minutes and after driving about 5 km.
- The weather icon and colors switch between day and night by the local sunrise and sunset, also
  when the last update is old.

## [0.4.0] - 2026-10-25

### Added

- Motion glow setting "Turn source": sensors + GPS (default) or GPS only.
- Motion glow setting "Glow smoothness": how softly the light glides between directions.

### Changed

- The motion glow glides smoothly between directions and reacts about a second sooner to
  turns read from the GPS.

## [0.3.3] - 2026-10-25

### Changed

- The notification island keeps an ongoing call (pulsing green dot) or the music playing (a small
  level meter) pinned, and returns to it after each alert and when the screen wakes.

### Fixed

- Song changes no longer go unannounced when the player loads the next track before it starts.
- Notifications keep arriving after the system disconnects the notification listener.

## [0.3.2] - 2026-10-25

### Fixed

- The motion glow lights the side edges in turns again when the gyroscope is idle or missing
  (emulator, some head units) or the GPS gives no bearing: turns then come from the GPS track.

## [0.3.1] - 2026-10-25

### Changed

- The assistant opens faster: it is shown as a system overlay instead of launching the Google app.
- Dependencies: datastore-preferences 1.3.0 (the 0.1.1 notes listed it, but the build still used 1.1.1).

## [0.3.0] - 2026-10-25

### Fixed

- Two quick changes to the home screen (e.g. deleting two items) no longer undo each other.
- Cancelling a widget's setup screen removes the half-added widget.
- Pressing Back in edit mode also closes the add panel.
- Adding an app or module that is already on the home screen no longer creates a broken copy.
- Adding a widget whose app was just uninstalled shows a message instead of crashing.
- A corrupt layout file falls back to the default menu instead of crashing the launcher.
- The sensor speedometer no longer jumps to ~50 km/h for a moment on start.
- With both Waze and Google Maps navigating, the navigation card prefers Waze, as intended.
- Newly installed or removed apps show up in the app menu without restarting the launcher.
- The speed scene no longer keeps the GPS or accelerometer running while another app is in
  front, saving battery.

### Changed

- Smoother home screen with less battery use: the speed scene, weather pill, assistant button,
  player and navigation cards and card dragging now animate by redrawing instead of rebuilding
  the screen on every frame.
- Settings switches toggle by tapping anywhere on their row; color swatches and the dock's
  remove badge have full 48 dp touch targets and announce their selected state.
- With the system wallpaper in light theme, the bars' scrim is light so their text stays readable.

## [0.2.0] - 2026-10-25

### Added

- UI translations: English, Spanish, Simplified Chinese, Portuguese and French. Settings →
  Language picks one or follows the system (default); units and regional formats keep
  following the device region.
- Settings → Zoom slider (80–130 %) scales the whole interface, settings and dialogs included.
- Settings → App menu icon size slider (75–150 %) for the app menu and its full-page variant.
- Motion glow (off by default): a neon light travels along the screen border towards where the
  car is going, brightest at that point and fading along the edge. Left/right in turns
  (gyroscope, GPS bearing as fallback), up when speeding up, down and red when braking (GPS),
  corners when combined. Adjustable sensitivity and color, and a Test button that sweeps it
  around the border.

### Changed

- New app icon: an open steering wheel with a neon arc (also shown at the top of the READMEs).
- The notification island stays at the top center as a bubble with the newest notification's
  icon and a one-line summary; it hides when there are none, or until a newer one arrives after
  a swipe up.

### Fixed

- No crash on Android 8–10 when the GPS provider changes state (location listeners now
  implement every callback).
- Home starts even if the settings file is slow to read or corrupted.
- Home-screen widgets keep updating after the language or zoom changes.

## [0.1.2] - 2026-10-25

### Fixed

- Widget picker shows each widget's real preview (generated preview, `previewLayout` or
  `previewImage`) instead of a generic icon.
- Widgets added through the system permission dialog get their suggested size and land in free
  cells (they were always 1×1 and could overlap another item when the grid was full).
- Edit-mode delete and resize controls are smaller and sit on the card corners, so 1×1 icons
  can still be dragged (touch targets stay 48 dp).
- Weather keeps showing the city when a geocoder lookup fails, and retries it later.
- Bottom bar measures the real assistant pill width, so free shortcut slots are no longer hidden.

## [0.1.1] - 2026-10-25

### Changed

- Build toolchain upgraded: Gradle 9.8.2, Android Gradle Plugin 9.4.1 (built-in Kotlin),
  Kotlin 2.4.21, Compose BOM 2026.09.00, kotlinx-serialization 1.12.0. The API 37
  `compileSdkMinor` / `suppressUnsupportedCompileSdk` workarounds are gone.
- Dependabot groups related dependencies so coupled upgrades arrive in a single PR.
- Dependencies: androidx core-ktx 1.19.1, datastore-preferences 1.3.0, kotlinx-coroutines-test
  1.11.0; CI actions (checkout, setup-java, setup-android, setup-gradle, upload-artifact) to
  their latest majors.

### Fixed

- Speed units follow locale changes (observable locale in Compose).
- Instrumented drag test: pre-grants startup permissions and drives the Compose clock
  manually so infinite animations don't block idling.

## [0.1.0] - 2026-10-24

First public release.

### Added

- Customizable home grid for car head units: long-press to edit, drag, resize with push-aside,
  delete; half-cell app icons without background; system App Widgets (bind + configure flow).
- Built-in modules: **Navigation** (next-turn guidance from Google Maps / Waze notifications,
  animated *Navigate* button), **Media player** (cover art, progress, vibrant animated
  background, controls), **Notifications** (cards, previews, actions, native rendering).
- Notification island (Dynamic-Island style) for new notifications and track changes.
- Top bar: animated weather pill (Open-Meteo, gradient per condition, city name) and speed
  scene (car / SUV / pickup / cat / dog, sky by time of day and weather, rocket mode) with an
  optional circular or inline speedometer; GPS or sensor speed source.
- Bottom dock: clock, app drawer with search, Google Assistant button with rotating
  suggestions, app shortcuts, hotspot, signal (4G/5G, Wi-Fi standard), volume, notifications,
  settings.
- Settings: theme, accent color (incl. Material You), background (solid / wallpaper / animated
  gradient with particles), °C/°F, km/h/mph, 12/24 h, bar contents, app-menu style, dock size.
- Docs in English, Spanish and Simplified Chinese; CI, gitflow/commit checks and signed release
  builds.

[Unreleased]: https://github.com/maldos23/open-car-project/compare/v0.31.0...develop
[0.31.0]: https://github.com/maldos23/open-car-project/compare/v0.30.0...v0.31.0
[0.30.0]: https://github.com/maldos23/open-car-project/compare/v0.29.2...v0.30.0
[0.29.2]: https://github.com/maldos23/open-car-project/compare/v0.29.1...v0.29.2
[0.29.1]: https://github.com/maldos23/open-car-project/compare/v0.29.0...v0.29.1
[0.29.0]: https://github.com/maldos23/open-car-project/compare/v0.28.0...v0.29.0
[0.28.0]: https://github.com/maldos23/open-car-project/compare/v0.27.0...v0.28.0
[0.27.0]: https://github.com/maldos23/open-car-project/compare/v0.26.0...v0.27.0
[0.26.0]: https://github.com/maldos23/open-car-project/compare/v0.25.2...v0.26.0
[0.25.2]: https://github.com/maldos23/open-car-project/compare/v0.25.1...v0.25.2
[0.25.1]: https://github.com/maldos23/open-car-project/compare/v0.25.0...v0.25.1
[0.25.0]: https://github.com/maldos23/open-car-project/compare/v0.24.1...v0.25.0
[0.24.1]: https://github.com/maldos23/open-car-project/compare/v0.24.0...v0.24.1
[0.24.0]: https://github.com/maldos23/open-car-project/compare/v0.23.0...v0.24.0
[0.23.0]: https://github.com/maldos23/open-car-project/compare/v0.22.0...v0.23.0
[0.22.0]: https://github.com/maldos23/open-car-project/compare/v0.21.0...v0.22.0
[0.21.0]: https://github.com/maldos23/open-car-project/compare/v0.20.0...v0.21.0
[0.20.0]: https://github.com/maldos23/open-car-project/compare/v0.19.2...v0.20.0
[0.19.2]: https://github.com/maldos23/open-car-project/compare/v0.19.1...v0.19.2
[0.19.1]: https://github.com/maldos23/open-car-project/compare/v0.19.0...v0.19.1
[0.19.0]: https://github.com/maldos23/open-car-project/compare/v0.18.0...v0.19.0
[0.18.0]: https://github.com/maldos23/open-car-project/compare/v0.17.0...v0.18.0
[0.17.0]: https://github.com/maldos23/open-car-project/compare/v0.16.0...v0.17.0
[0.16.0]: https://github.com/maldos23/open-car-project/compare/v0.15.1...v0.16.0
[0.15.1]: https://github.com/maldos23/open-car-project/compare/v0.15.0...v0.15.1
[0.15.0]: https://github.com/maldos23/open-car-project/compare/v0.14.1...v0.15.0
[0.14.1]: https://github.com/maldos23/open-car-project/compare/v0.14.0...v0.14.1
[0.14.0]: https://github.com/maldos23/open-car-project/compare/v0.13.2...v0.14.0
[0.13.2]: https://github.com/maldos23/open-car-project/compare/v0.13.1...v0.13.2
[0.13.1]: https://github.com/maldos23/open-car-project/compare/v0.13.0...v0.13.1
[0.13.0]: https://github.com/maldos23/open-car-project/compare/v0.12.0...v0.13.0
[0.12.0]: https://github.com/maldos23/open-car-project/compare/v0.11.1...v0.12.0
[0.11.1]: https://github.com/maldos23/open-car-project/compare/v0.11.0...v0.11.1
[0.11.0]: https://github.com/maldos23/open-car-project/compare/v0.10.4...v0.11.0
[0.10.4]: https://github.com/maldos23/open-car-project/compare/v0.10.3...v0.10.4
[0.10.3]: https://github.com/maldos23/open-car-project/compare/v0.10.2...v0.10.3
[0.10.2]: https://github.com/maldos23/open-car-project/compare/v0.10.1...v0.10.2
[0.10.1]: https://github.com/maldos23/open-car-project/compare/v0.10.0...v0.10.1
[0.10.0]: https://github.com/maldos23/open-car-project/compare/v0.9.0...v0.10.0
[0.9.0]: https://github.com/maldos23/open-car-project/compare/v0.8.0...v0.9.0
[0.8.0]: https://github.com/maldos23/open-car-project/compare/v0.7.0...v0.8.0
[0.7.0]: https://github.com/maldos23/open-car-project/compare/v0.6.1...v0.7.0
[0.6.1]: https://github.com/maldos23/open-car-project/compare/v0.6.0...v0.6.1
[0.6.0]: https://github.com/maldos23/open-car-project/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/maldos23/open-car-project/compare/v0.4.1...v0.5.0
[0.4.1]: https://github.com/maldos23/open-car-project/compare/v0.4.0...v0.4.1
[0.4.0]: https://github.com/maldos23/open-car-project/compare/v0.3.3...v0.4.0
[0.3.3]: https://github.com/maldos23/open-car-project/compare/v0.3.2...v0.3.3
[0.3.2]: https://github.com/maldos23/open-car-project/compare/v0.3.1...v0.3.2
[0.3.1]: https://github.com/maldos23/open-car-project/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/maldos23/open-car-project/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/maldos23/open-car-project/compare/v0.1.2...v0.2.0
[0.1.2]: https://github.com/maldos23/open-car-project/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/maldos23/open-car-project/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/maldos23/open-car-project/releases/tag/v0.1.0
