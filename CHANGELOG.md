# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/). Entries are grouped from Conventional Commit types.

## [Unreleased]

## [0.47.0] - 2026-12-31

### Changed

- **Speed and gear lever with Android Auto / CarPlay:** while the phone shows in the home screen, the speedometer of the top bar
  goes up to the status bar, without the animated scene, and the gear lever goes down, with the turn signals if they are around
  it: to the always-visible bar or, without it, to the left of the dock. Everything goes back when the phone disconnects.
  With **Larger Android Auto / CarPlay** they no longer disappear. What has no room there (a status bar under 30 dp, a very
  narrow dock) and the turn signals on their own stay in the top bar, which that option covers

### Fixed

- **Notification pill over the dock's icons:** with many icons at one side it covered the first ones; it now moves aside

### Screenshots

Taken on an emulator with a simulated connection, so a message fills the phone's area. Not tried yet on a head unit.

**Speed and gear lever with Android Auto / CarPlay:** the speed in the status bar, and the gear lever with its turn signals
at the left of the dock, clear of the notification pill.

![Home screen with the speed centered in the status bar, and the gear lever, the notification pill and the icons in the dock](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.47.0/dock.png)

**With the always-visible bar and "Larger Android Auto / CarPlay":** the gear lever goes to that bar.

![Dark home screen with the speed in the status bar, the notification pill in the dock and the gear lever in the always-visible bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.47.0/bottom-bar.png)

## [0.46.2] - 2026-12-31

Nothing changes in the launcher itself: this version updates the project website.

### Changed

- **Project website:** it shows what was added since 0.13.2 (always-visible bar, driver assists, Android Auto / CarPlay,
  data from the car, speedometer styles and startup), with new screenshots, and links to the changelog and to the guide to
  add functions from your car

### Screenshots

**Project website:** https://maldos23.github.io/open-car-project/ with the six new features, each one with its own animation.

![Six feature cards of the website: always-visible bar, driver assists, Android Auto and CarPlay, data from the car, speedometer styles and startup](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.46.2/website.png)

## [0.46.1] - 2026-12-31

Nothing changes in the launcher itself: this version is for those who want to add functions from their own car.

### Added

- **Guide to add functions from your car:** how to find where your model keeps the doors, lights or gear lever with an AI
  assistant, an ELM327 adapter or the head unit, sending only reads to the car. In
  [English](https://github.com/maldos23/open-car-project/blob/main/docs/CAR_SIGNALS.md),
  [Spanish](https://github.com/maldos23/open-car-project/blob/main/docs/CAR_SIGNALS.es.md) and
  [Chinese](https://github.com/maldos23/open-car-project/blob/main/docs/CAR_SIGNALS.zh-CN.md). With it come the
  `map-car-signal` and `diagnose-car-data` skills. Not tried yet on another car
- **Fake OBD readings in debug builds:** speed, rpm, turn signals, brake and gear lever without an adapter, to work on their
  modules and bars

### Screenshots

**Fake OBD readings:** the RPM and Car status modules on an emulator, without a car: 2100 rpm, left turn signal, brake and D.

![RPM and Car status modules with fake readings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.46.1/fake-obd.png)

## [0.46.0] - 2026-12-31

### Added

- **Speed from the car:** the speed source can now be a Bluetooth LE ELM327 adapter in the OBD port. The GPS takes over
  while the adapter isn't connected. The default is still the GPS
- **RPM module:** a tachometer for the home screen with the engine speed from the same adapter
- **Car status module:** turn signals, hazard lights, brake pedal and gear lever. Read from a 2016 Kia Sportage; other
  cars may not report them. P and N show as one position
- **Turn signals and gear lever always in sight:** green arrows that blink like the dashboard's, and the lever's position.
  They go at the bottom left or right, in the always-visible bar over every app, or at the top left or right of the home
  screen, next to the weather and the speedometer. The arrows go around the lever or in a place of their own. The lever has
  four styles: plate, outline, letter only and all gears.
  Two new switches, off by default. The car is only asked for what is on screen
- **Position of the notification pill:** at the top as until now, in the status bar (at the height of the navigation
  buttons on some head units) or in the middle of the dock

### Fixed

- **Notification pill over the top bar:** with little room between the weather and the speedometer it covered part of them.
  It now goes to the free side, or below the bar

### Screenshots

**Turn signals and gear lever:** the arrows go next to the lever, at the top of the home screen or at the bottom, and the
lever has four styles.

![Settings with the places of the turn signals and the styles of the gear lever](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.46.0/turn-signals.png)

In the top bar of the home screen, with every gear, and in the always-visible bar, on a plate. The car was in P with the
turn signals off.

![Turn signals around the gears in the top bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.46.0/top-bar.png)

![Turn signals around the gear lever in the always-visible bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.46.0/bottom-bar.png)

**Position of the notification pill:** at the top, in the status bar or in the dock, each with a drawing of where it goes.

![Settings with the places of the gear lever and of the notification pill](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.46.0/places.png)

## [0.45.6] - 2026-12-30

### Fixed

- **Empty band above the always-visible bar:** on Android 10, Home, the settings and the app drawer ended one bar's height
  too early, and other apps (Google Maps, YouTube, Waze) did too. The launcher now measures each app and keeps free only what
  it needs. The first time an app is opened, the band may show for a moment until it is measured

### Screenshots

**Nothing empty above the bar:** the launcher's settings and an app that takes the reserved area twice, both ending right
where the bar begins. Taken on a K706.

![The launcher's settings ending right above the always-visible bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.6/settings.png)

![The unit's settings ending right above the always-visible bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.6/app.png)

## [0.45.5] - 2026-12-30

### Fixed

- **Always-visible bar twice as tall:** on units that take the reserved area twice (seen on a K706), version 0.45.4 left an
  empty band under the bar, as tall as the bar itself. The launcher now checks what the unit does and reserves half there,
  so the bar is back at the bottom edge and apps end right above it

### Screenshots

**The bar at the bottom edge:** nothing below it, and the app ends right above. Taken on an emulator.

![The always-visible bar at the bottom edge of the screen, below an app](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.5/bar.png)

## [0.45.4] - 2026-12-30

### Fixed

- **Always-visible bar over the apps:** on units without back, home and recents buttons at the bottom, such as the K706, the
  bar covered the last rows of the apps, because only half of its height was kept free. Apps now end where the bar begins.
  If the unit's root access isn't ready when the launcher starts, it is asked again instead of leaving the bar on top

### Screenshots

**Apps end where the bar begins:** the end of an app, and the home screen with its whole dock above the bar.

![The end of an app right above the always-visible bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.4/app.png)

![Home screen with its dock above the always-visible bar](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.4/home.png)

## [0.45.3] - 2026-12-29

### Changed

- **Less work while nobody uses the screen:** the decorative animations of the home screen (weather, player colors,
  gradient background, assistant button) stop after 30 seconds without touching it and with no music playing, and go on
  at the next touch. They redrew the whole screen all the time. With **Smooth animations** on they never stop

### Screenshots

**Home screen:** it looks the same, but after 30 seconds without a touch and with no music playing the weather, the
player colors and the glow of the assistant button stay still until the next touch.

![Home screen with the player paused and the assistant button](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.3/home.png)

## [0.45.2] - 2026-12-29

### Fixed

- **Player in the always-visible bar:** a change in the air conditioning no longer takes its place: the player stays, and
  the change slides up above the bar for 5 seconds. The same goes for a view chosen by tapping the bar and for the next
  turn; with nothing of that on, the bar itself shows the change, as until now

### Screenshots

**A change in the air conditioning with music playing:** the player stays in the bar and the change slides up above it.

![Always-visible bar with the player, and the air conditioning popup above it](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.2/bar-player-climate-popup.png)

## [0.45.1] - 2026-12-29

### Fixed

- **Navigation bar on head units with the buttons in the status bar:** Settings > Bars > **Navigation bar** did nothing
  where back, home and recents are at the top, next to the clock (QF firmware, such as the K706). They now change their
  icons, size and color in the same places, and step aside while the notification shade is open. The options that don't
  apply there (position, order and fourth button) are hidden

### Screenshots

**Buttons in the status bar:** the head unit's own home, recents and back, and below them the launcher's in the same places.

![Status bar with the head unit's own home, recents and back buttons](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.1/nav-buttons-before.png)

![Status bar with the launcher's simpler home, recents and back buttons](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.1/nav-buttons-after.png)

Turn them on in Settings > Bars > **Navigation bar**, and tap **Turn on with root** or **Turn on in Accessibility**.

## [0.45.0] - 2026-12-29

### Added

- **Weather in the always-visible bar:** choose it in Settings > Bars > **What the bar shows**. The temperature outside
  over any app, from the weather service and not from the car's own thermometer, and rain, snow or possible ice in the
  next 3 hours: each warning also comes up by itself once, for 8 seconds. When the last weather report is more than
  45 minutes old it goes away instead of showing old weather. So that Android allows the location over other apps, the
  location service and its fixed notification run while this view is chosen, even with every driver assist off
- **Volume in the always-visible bar:** the level, with − and + at hand. It follows the knob and the steering wheel, and
  while it shows, the launcher's floating volume indicator doesn't repeat it

### Changed

- **Location service notification:** it now says what the location is used for: the speed, the road or the weather

### Screenshots

**Weather in the always-visible bar:** the temperature outside, and the warnings of possible ice and rain.

![Bottom bar with 21 °C and Partly cloudy, with Possible ice in about 2 h, and with Rain in about 2 h](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.0/bar-weather.png)

**Volume in the always-visible bar:** − and + at hand over any app.

![Bottom bar with the volume at 60 %, between the buttons − and +](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.0/bar-volume.png)

Choose them in Settings > Bars > **What the bar shows**.

![What the bar shows setting with Weather and Volume on](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.45.0/setting.png)

## [0.44.0] - 2026-12-29

### Added

- **Next turn in the always-visible bar:** choose it in Settings > Bars > **What the bar shows**. While a navigation app
  guides on the stereo, each new turn shows for 8 seconds with its arrow, distance and street; tap the middle of the
  bar to keep it there, and the arrow to open the navigation. It can't show a route running inside CarPlay / Android Auto
- **Speed in the always-visible bar:** measured by GPS, large and over any app; red while you are above the speed you
  chose, if **Red speedometer** is on. Without a recent GPS signal it goes away instead of showing an old speed.
  While it is chosen, a fixed notification keeps the GPS working over other apps

### Screenshots

**Next turn in the always-visible bar:** the arrow opens the navigation.

![Bottom bar over another app with an arrow to the right, 200 m and Turn right onto Main Street](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.44.0/bar-turn.png)

**Speed in the always-visible bar:** normal, and red above the speed you chose.

![Bottom bar with 72 km/h, and with 90 km/h on a red background](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.44.0/bar-speed.png)

Choose them in Settings > Bars > **What the bar shows**.

![What the bar shows setting with Next turn and Speedometer on](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.44.0/setting.png)

## [0.43.0] - 2026-12-29

### Added

- **Status of the driver assists (Settings → Car):** what they are receiving right now (GPS, motion sensor,
  turns), how many places they have learned and how many are ready to warn, and why the last place was silent
- **Always announce learned places (off by default):** warns before every learned bump, even if you are
  already slowing down, and before curves above a comfortable speed
- **Map of Mexico for the driver assists (off by default):** Settings → Car → **Map of Mexico (OpenStreetMap)** adds
  the speed bumps and curves already on the map, so the assists can warn the first time you pass. The whole map is
  downloaded and renewed once a month, and it works without a connection; without a map, the assists go on with what
  they learn. What you drive corrects it: a place that isn't there stops warning

### Fixed

- **Speed bumps:** wide ones and those crossed slowly are now felt. Each shake is compared with how the road
  was already moving the car, so cobblestones are no longer taken for bumps
- **Driver assists that didn't start:** they try again while Home is in front, and so does the GPS when it
  isn't ready after the car starts

### Screenshots

**Map of Mexico for the driver assists:** a curve announced the first time it is reached, without a connection.

![Warning of a curve to the left with the speed to slow down to, over Home](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.43.0/map-warning.png)

Turn it on in Settings > Car.

![Map of Mexico setting, with the date and the size of the saved map](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.43.0/map-setting.png)

**Status of the driver assists:** what they receive, what they have learned and what happened at the last place, in Settings > Car.

![Status with the GPS, the motion sensor, the learned bumps and curves, and the last place](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.43.0/status.png)

**Always announce learned places:** the switch is in Settings > Car, off by default.

![Always announce learned places setting](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.43.0/always-announce.png)

## [0.42.0] - 2026-12-29

### Added

- **Air conditioning buttons in the always-visible bar:** front and rear defoggers, A/C, AUTO and recirculation at
  hand also below CarPlay / Android Auto, as far as the car accepts them. Each one lights up only when the car says it
  is on. Turn them on in Settings > Bars > **Air conditioning buttons**; where not all fit, the defoggers stay

### Screenshots

**Air conditioning buttons in the always-visible bar:** over any app; what the car says is on lights up.

![Bottom bar over another app with the front defogger, rear defogger and A/C buttons lit, and AUTO and recirculation off](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.42.0/bar-climate-buttons.png)

With the air conditioning off, and in a car that only accepts two of them.

![The bar with the air conditioning off and its five buttons, and another with only the rear defogger and AUTO](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.42.0/bar-climate-states.png)

Turn them on in Settings > Bars.

![Air conditioning buttons switch below what the always-visible bar shows](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.42.0/setting.png)

## [0.41.0] - 2026-12-29

### Added

- **Player in the always-visible bar:** choose it in Settings > Bars > **What the bar shows**. It comes up by itself
  when the stereo's own music starts, also below CarPlay / Android Auto, with the cover, the title and large buttons,
  and gives way 15 seconds after a pause. The music of the connected phone doesn't bring it up. The floating music
  island and the one in the dock don't repeat the same track

### Screenshots

**Player in the always-visible bar:** the stereo's own music, over any app.

![Bottom bar with the cover, the title and the controls of the music, over another app](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.41.0/bar-player.png)

With a long title and the headlights and reverse gear on, and paused.

![The player in the bar with a long title next to both indicators, and paused](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.41.0/bar-player-states.png)

Choose it in Settings > Bars.

![Always-visible bar setting with a switch for the time and one for the player](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.41.0/setting.png)

## [0.40.0] - 2026-12-29

### Added

- **The always-visible bar can show the time:** choose it in Settings > Bars > **What the bar shows**, next to the
  air conditioning. Tap the middle of the bar to change it; the time also shows by itself while the air
  conditioning is off, and a change in the air conditioning shows for 5 seconds. Without choosing it, the bar stays as it was
- **Always-visible bar on stereos without a climate service:** it shows the time, without temperatures

### Changed

- The **Always visible** switch of the air conditioning bar is now in Settings > Bars, as **Always-visible bar**,
  and turns on by itself the options it needs

### Fixed

- The clock is right at once after the stereo wakes up or its time changes, not up to a minute later

### Screenshots

**The always-visible bar can show the time:** the bar with the air conditioning and, after a tap on its middle, with the time.

![Bottom bar with the air conditioning, and the same bar with the time](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.40.0/bar-views.png)

Choose what it shows in Settings > Bars.

![Always-visible bar setting with a switch for the air conditioning and one for the time](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.40.0/setting.png)

**Stereos without a climate service:** the bar shows the time, over any app.

![Bottom bar with only the time, over another app](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.40.0/bar-no-climate.png)

## [0.39.0] - 2026-12-27

Published together with 0.34.0 to 0.38.0, which have no download of their own. New since 0.33.0:

- **0.34.0:** day / night theme that follows the sun and the headlights
- **0.35.0:** red speedometer above the speed you choose
- **0.36.0:** rain and ice warnings, and a weather card with the next hours
- **0.37.0:** backup and restore to a file
- **0.38.0:** volume limit and music when the car starts
- **0.39.0:** shortcuts to screens inside apps

### Added

- **Shortcuts to screens inside apps:** "Add to desktop" has **App screens**, to put a card that opens, for
  example, the offline maps of your navigation app. It lists the screens each app lets others open; try them
  before adding one, and give it the name you want. If an update of the app removes that screen, tapping
  the card says so and offers to remove it

### Screenshots

**Shortcuts to screens inside apps:** the screens a demo app lets others open, to try or add.

![List of the screens of an app with Try and Add buttons](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.39.0/app-screens.png)

Each shortcut has the name you give it and opens that screen directly.

![Home screen with a shortcut to the offline maps of the demo app](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.39.0/shortcut.png)

## 0.38.0 - 2026-12-27

### Added

- **When the car starts (Settings → Car, off by default):** lowers the volume if it was left louder than the
  limit you choose, and plays the music where it was after a few seconds, with a large button that cancels
  both. It counts as a start when the head unit boots or wakes up after more than 5 minutes, and does nothing
  if music is already playing. Settings says whether a start has been noticed on your unit

### Screenshots

**When the car starts:** a few seconds to cancel before the music plays. Cancel also brings the volume back.

![Home screen in Spanish with a notice counting down to the music and a Cancel button](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.38.0/notice-light.png)

You choose the highest volume, and Settings says whether this head unit lets the launcher notice a start.

![Settings to limit the volume and play the music when the car starts](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.38.0/settings.png)

## 0.37.0 - 2026-12-27

### Added

- **Backup (Settings):** saves the home screen, the bar shortcuts and the settings to a file, and restores
  them after reinstalling or on another head unit. It checks the file, says what it holds before replacing
  anything, and the restore can be undone. Widgets that Android asks about come back in their place and are
  added again with a tap. It has no places, trips or accounts, and another head unit model keeps its own
  reverse camera settings. Without the system's file picker it uses the launcher's folder and says where

### Screenshots

**Restore:** it says what the file holds before replacing anything.

![Dialog to replace the home screen with the date, the cards and the version of the backup](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.37.0/restore.png)

Widgets that need Android's permission keep their place and come back with a tap.

![Home screen after a restore with a widget waiting for a tap](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.37.0/pending-widget.png)

## 0.36.0 - 2026-12-27

### Added

- **Rain and ice warnings (Settings, off by default):** when the forecast has rain, snow, a storm or
  possible ice in the next 3 hours, the weather in the top bar says so and the island announces it once.
  A forecast older than 3 hours warns of nothing. Having no warning doesn't mean the road is clear
- **Weather card:** the weather now and the next hours, with the chance of rain and how old the forecast is

### Changed

- **Weather after starting the car:** the last forecast is kept, if it is less than 3 hours old, so it
  shows before there is internet

### Screenshots

| Weather card | Possible ice announced |
|---|---|
| ![Weather card with the next hours and rain coming](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.36.0/weather-card.png) | ![Island and weather pill announcing possible ice](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.36.0/ice-warning.png) |

## 0.35.0 - 2026-12-27

### Added

- **Red speedometer (Settings → Car, off by default):** the speedometer turns red after two seconds more than
  3 km/h over the speed you choose, and stays red until you slow down to it. It shares that speed with the
  speed alert of the driver assists, which says it once over any app; each can be on without the other. It
  doesn't know the road's limit, needs the speed from GPS and shows on the home screen

### Screenshots

**Red speedometer:** driving at 90 km/h with the alert at 80. The speedometer and the edge of the scene turn red.

![Home screen with the speed scene outlined in red at 90 km/h](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.35.0/speed-alert.png)

It works with every speedometer style and in the light theme.

![Number speedometer on a red plate in the light theme](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.35.0/speed-alert-light.png)

With the speed alert of the driver assists on too, the alert says it once and the speedometer stays red.

![Home screen at 117 km/h with the Slow down alert and the speedometer in red](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.35.0/speed-alert-both.png)

Both are in Settings → Car, with one speed.

![Driver assists in settings with the speed alert and the red speedometer on](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.35.0/speed-alert-settings.png)

## 0.34.0 - 2026-12-27

### Added

- **Day / night theme (Settings, off by default):** a fourth theme option that turns dark at sunset and
  light at sunrise wherever the car is, even without internet. On head units that report the headlights,
  turning them on also makes it dark, with a switch for cars that always drive with their lights on. A
  short tunnel doesn't change it

### Screenshots

**Day / night theme:** the same place before and after sunset, without touching anything.

![Home screen with the light theme at 5:45 pm, before sunset](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.34.0/theme-day.png)

![The same home screen with the dark theme at 6:25 pm, after sunset](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.34.0/theme-night.png)

**Dark with the headlights on:** the switch shows only on head units that report the headlights.

![Theme options in settings with Day / night chosen and the headlights switch](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.34.0/theme-settings.png)

## [0.33.0] - 2026-12-27

### Added

- **Driver assists (Settings → Car, off by default):** short alerts over any app, from the GPS and the motion
  sensors. Each one has its own switch, and what they learn never leaves the device
  - **Curves:** learns the curves on your routes and how you usually brake for them, and warns you when
    you reach one clearly too fast
  - **Speed bumps and potholes:** feels them as you drive over them and warns you from the third pass
  - **Speed alert:** above the speed you choose; it doesn't know the limit of each road
  - **Lights off at night:** on units connected to the car's lights
  - **Take a break:** after 2 hours at the wheel without a 15-minute stop

### Fixed

- **GPS receivers that stamp their fixes with the wrong clock** no longer leave the motion glow lit when
  the signal is lost

### Screenshots

**Curves:** the alert appears over whatever is on screen and says how much to slow down.

![Curve to the left, slow down to 50 km/h, over the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.33.0/assist-curve.png)

**Speed bumps and potholes:** in the places where you have felt them before.

![Speed bump or pothole coming up, over the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.33.0/assist-bump.png)

**Take a break:** a calmer color, because there is no hurry.

![Time for a break after 2 hours at the wheel, over the home screen](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.33.0/assist-break.png)

**Settings → Car:** a switch for each assist, and the speed you choose.

![Driver assists in the Car page of the settings](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.33.0/assist-settings.png)

## [0.32.0] - 2026-12-27

### Added

- **Search in settings:** type what you want to change ("neon", "Toyota", "zoom") and tap a result to
  go to that setting, which stays marked for a moment. If it depends on another one, it says which

### Changed

- **Settings in seven categories:** Appearance, Home screen, Bars, Speed and effects, Car, Music and
  maps, and General, beside their settings (on narrow screens, first the list and then each page).
  Options that depend on another one appear right under it, only when they apply
- **Settings open faster:** only what is on screen is prepared, not every setting at once
- **Clearer controls:** they answer at the first tap, sliders have − and + buttons, colors say their
  name, names and descriptions are shorter, and a missing permission stands out with its button
- **Accessibility in settings:** TalkBack reads each setting once with its value and announces results
  and errors, and the focus is visible when using a rotary knob or keys

### Screenshots

**Settings in seven categories:** the list stays on the left and each page has only its own settings.

![Settings with the categories on the left and the Appearance page open](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.32.0/settings-categories.png)

**Search in settings:** it also finds the options inside a setting and says where they are.

![Search for "neon" showing Speedometer style as the result](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.32.0/settings-search.png)

Tapping the result opens that setting, marked for a moment.

![Speedometer style marked with a border inside its page](https://raw.githubusercontent.com/maldos23/open-car-project/main/docs/screenshots/releases/0.32.0/settings-search-result.png)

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

[Unreleased]: https://github.com/maldos23/open-car-project/compare/v0.47.0...develop
[0.47.0]: https://github.com/maldos23/open-car-project/compare/v0.46.2...v0.47.0
[0.46.2]: https://github.com/maldos23/open-car-project/compare/v0.46.1...v0.46.2
[0.46.1]: https://github.com/maldos23/open-car-project/compare/v0.46.0...v0.46.1
[0.46.0]: https://github.com/maldos23/open-car-project/compare/v0.45.6...v0.46.0
[0.45.6]: https://github.com/maldos23/open-car-project/compare/v0.45.5...v0.45.6
[0.45.5]: https://github.com/maldos23/open-car-project/compare/v0.45.4...v0.45.5
[0.45.4]: https://github.com/maldos23/open-car-project/compare/v0.45.3...v0.45.4
[0.45.3]: https://github.com/maldos23/open-car-project/compare/v0.45.2...v0.45.3
[0.45.2]: https://github.com/maldos23/open-car-project/compare/v0.45.1...v0.45.2
[0.45.1]: https://github.com/maldos23/open-car-project/compare/v0.45.0...v0.45.1
[0.45.0]: https://github.com/maldos23/open-car-project/compare/v0.44.0...v0.45.0
[0.44.0]: https://github.com/maldos23/open-car-project/compare/v0.43.0...v0.44.0
[0.43.0]: https://github.com/maldos23/open-car-project/compare/v0.42.0...v0.43.0
[0.42.0]: https://github.com/maldos23/open-car-project/compare/v0.41.0...v0.42.0
[0.41.0]: https://github.com/maldos23/open-car-project/compare/v0.40.0...v0.41.0
[0.40.0]: https://github.com/maldos23/open-car-project/compare/v0.39.0...v0.40.0
[0.39.0]: https://github.com/maldos23/open-car-project/compare/v0.33.0...v0.39.0
[0.33.0]: https://github.com/maldos23/open-car-project/compare/v0.32.0...v0.33.0
[0.32.0]: https://github.com/maldos23/open-car-project/compare/v0.31.0...v0.32.0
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
