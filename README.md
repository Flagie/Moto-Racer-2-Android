# NASCAR Rumble Android

Unofficial Android port of [NR Engine](https://github.com/ChromusMaster/Nascar-Rumble-PC) by **Flagie**.

Play NASCAR Rumble (PlayStation, 2000) natively on your phone, using your own disc.

## Features
- 16:9 widescreen and 1x–4x internal resolution
- Fullscreen with automatic landscape
- Launcher in English or Indonesian
- Picture settings, save export/import and debug log
- Touch controls and gamepad support

## Requirements
- arm64 phone with Android 9 or newer
- Your own `.bin` image of NASCAR Rumble USA (SLUS-01068)

This repository contains **no game data**.

## Installation
1. Install the APK.
2. Open the app, tap **Select disc** and choose your `.bin` file.
3. Tap **Play**.

## Building
Open the **Actions** tab, choose **Build APK**, tap **Run workflow**, then download the APK from **Artifacts**.

The workflow needs a repository secret named `KUNCI_APK` (a base64 signing keystore).

## Credits
Engine by **ChromusMaster** ([MIT License](LICENSE)). SDL3 is under the [zlib License](android/LICENSE-SDL.txt).
