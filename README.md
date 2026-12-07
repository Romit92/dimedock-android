# Dime Dock for Android

The Android app for [Dime Dock](https://github.com/Romit92/dimedock), a money tracker that keeps everything on your phone.

This repo is the native layer: a small Java activity that hosts the web app, opens the Android share sheet and file picker, and receives shared text and images. The app itself (screens, storage, logic) lives in the [dimedock](https://github.com/Romit92/dimedock) repo.

There is no server. Data stays in the phone's local storage.

## Install

Download `DimeDock.apk` from [Releases](https://github.com/Romit92/dimedock-android/releases), open it and allow installs from your browser or file manager.

## Build

Needs JDK 17 and the Android SDK (platform 34).

```
./sync-web.sh                      # copies the web app into app/src/main/assets
cp keystore.properties.example keystore.properties   # then fill in your own signing key
gradle assembleRelease
```

The APK is written to `app/build/outputs/apk/release/`. Keep your keystore and `keystore.properties` out of version control.
