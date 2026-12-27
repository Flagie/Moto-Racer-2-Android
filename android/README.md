# NASCAR Rumble Android (unofficial)

Android port of the NR Engine. No game data is included: you need your own
NASCAR Rumble (USA, SLUS-01068) disc image (`.bin`).

## What you need
- A Windows PC with internet access
- An arm64 Android phone, Android 9 or newer

## 1. Install the tools (once)
1. Install [Android Studio](https://developer.android.com/studio) and finish
   the first-run setup wizard.
2. Open **More Actions > SDK Manager > SDK Tools** and tick
   **Show Package Details**.
3. Select these, then click **Apply** and accept the licenses:
   - NDK (Side by side): **27.2.12479018**
   - CMake: **3.22.1**
   - Android SDK Platform-Tools

## 2. Build
1. On this repository's GitHub page: **Code > Download ZIP**, then extract it.
2. Open the extracted `android` folder, click the address bar, type
   `powershell` and press Enter.
3. Run:

       powershell -ExecutionPolicy Bypass -File .\build.ps1

The first build takes a while. The result is `NascarRumble.apk` in the same
folder. If it fails, open an issue and attach `build-log.txt`.

## 3. Install and play
- With USB debugging on and the phone connected, the script installs the APK
  for you. (Enable it: Settings > About phone > tap **Build number** 7 times,
  then Developer options > **USB debugging**.)
- Otherwise copy the APK to the phone and open it.
- On first launch, choose your `.bin` file. It is copied once into the app.

Uninstalling the app also deletes your saves.

Android port by Flagie. Engine by ChromusMaster, MIT License.
