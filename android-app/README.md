# Jio App Installer

Android companion app for installing APK files on an Android TV / Jio Set-Top Box over the same Wi-Fi or mobile hotspot.

## Features
- Enter the Jio Box IP address and ADB TCP port.
- Test ADB connection and read device model / Android version.
- Choose an APK from the phone using Android's document picker.
- Install the selected APK over ADB.
- List third-party packages and uninstall by package name.

## Requirements
- Android 8.0 or newer.
- Phone and Jio Box connected to the same local Wi-Fi / hotspot.
- ADB over TCP enabled on the Jio Box (often port 5555).
- The Jio Box must authorize this app's own ADB key. Accept the RSA authorization prompt on the TV when it appears.

This app does not enable ADB, bypass Android authorization, unlock the bootloader, or flash firmware. An open port alone does not prove that it is an ADB service. If the Jio Box does not expose ADB over TCP, wireless installation will not work until TCP ADB is enabled by an authorized method.

## Build

The GitHub Actions workflow uses the Android SDK preinstalled on the hosted Ubuntu runner and installs the required SDK platform/build-tools packages directly.

Open this `android-app` folder in Android Studio, or use Gradle 8.9 and JDK 17:

```bash
gradle :app:assembleDebug
```

Output APK:

```
app/build/outputs/apk/debug/app-debug.apk
```

ADB protocol implementation: [Kadb](https://github.com/flyfishxu/Kadb).

Build workflow maintenance: command-line SDK manager bootstrap added to support GitHub runners where `sdkmanager` is not in PATH.
