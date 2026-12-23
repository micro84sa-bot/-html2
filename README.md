# Free HTML to APK Builder

This repository contains the Android source project for the APK builder. It can turn an HTML file or website ZIP into an installable APK, edit separate HTML/CSS/JavaScript source, preview it, and build an APK directly from an app description.

## AI and privacy

AI generation uses a free hosted model endpoint and does not require the user to enter an API key. It does require internet access; prompts are sent to that provider, and its free service can be unavailable or rate-limited. APK packaging itself runs on the phone.

## Build

Use JDK 17, Gradle 8.11.1, and Android SDK platform/build tools 35:

```sh
gradle --no-daemon :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The GitHub Actions workflow builds and uploads the same artifact. A debug build has a different signing key from the uploaded v2.9 APK; uninstall the old app before installing the rebuilt app if Android reports a signature conflict.

When an APK is saved, the app opens Android's installer. Android may require the user to allow installs from this app in system settings and always asks the user to confirm installation.
