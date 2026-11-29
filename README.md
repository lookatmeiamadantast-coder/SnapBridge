# SnapBridge

An Android Camera Kit sample app that previews the front camera and applies Snap Camera Kit lenses inside SnapBridge.

## Important limitation

This app does **not** create a system-wide virtual camera and cannot inject its processed camera stream into OmeTV. Android apps generally receive camera frames through their own camera APIs; a normal third-party app cannot force another app to use its camera output. The project is a real Camera Kit integration starting point, not a guaranteed OmeTV camera bridge.

## Requirements

- Android device with Android 7.0 or newer.
- Snap Camera Kit app registration and API token.
- Lens Group ID and Lens IDs published/available to your Camera Kit app.
- JDK 17 and Gradle 8.13 (or GitHub Actions workflow).

## Configure

Edit the root `gradle.properties`:

```properties
CAMERA_KIT_API_TOKEN=your_token
CAMERA_KIT_LENS_GROUP_ID=your_lens_group_id
CAMERA_KIT_LENS_IDS=lens_id_one,lens_id_two,lens_id_three
```

Do not commit a real API token to a public repository. For a public GitHub repository, use GitHub Actions secrets and inject the token at build time instead.

## Build

```bash
gradle --no-daemon assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Or push to GitHub and run **Actions → Build SnapBridge APK**. Download the `SnapBridge-debug` artifact.

## Snap setup

1. Register your app in Snap's Camera Kit developer portal.
2. Obtain the Camera Kit API token.
3. Create/select a Lens Group and publish the lenses for Camera Kit.
4. Copy the Lens Group ID and Lens IDs into `gradle.properties`.

Official docs:
- https://github.com/Snapchat/camera-kit-android-sdk
- https://docs.snap.com/snap-kit/camera-kit/overview

## Current scope

- Camera permission handling.
- Camera Kit session and CameraX input.
- Runtime lens selection from configured Lens IDs.
- GitHub Actions debug APK build.

Not included: system-wide virtual camera, guaranteed OmeTV integration, Snapchat consumer-app account lens import, or a background floating controller that can manipulate another app's camera stream.
