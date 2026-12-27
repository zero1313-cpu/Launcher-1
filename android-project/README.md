# KARAL TERMINAL OS

Touch-first Android Home Launcher styled like a clean Linux terminal interface. Users operate their phone entirely through tapping, scrolling, and standard Android gestures—no terminal commands or root access required.

## Core Features

- **Real Android Home Launcher**: Declares `ACTION_MAIN`, `CATEGORY_HOME`, `CATEGORY_DEFAULT`, and `CATEGORY_LAUNCHER` so Android lets you choose it as your default home app.
- **Dynamic App Discovery**: Queries installed launchable apps via `PackageManager` and respects Android 11–16 `<queries>` package visibility rules. Includes visual search, A-Z / Recent sorting, small app icons, app shortcuts (`LauncherApps`), and graceful error messages if an app refuses to launch.
- **7 Dedicated Screens**: Home, Applications, Recent Apps, Device Info, Notifications, Settings & Themes, and About.
- **Local Offline Customization**: Green Terminal, Amber Terminal, White Monochrome, Blue Kali, and custom accent colors, plus light/dark mode, font selection, font size slider, 12h/24h clock format, boot greeting, animation toggle, and wallpaper overlay opacity—persisted locally using AndroidX DataStore.
- **Honest Notification Integration**: Uses `NotificationListenerService` with explicit user consent to display active notifications and open/dismiss actions. Standard third-party launchers cannot replace Android's protected notification shade, lock screen, or status bar.
- **100% Offline**: No Firebase, no backend API, no accounts, no analytics, and no internet permission required.

## Tech Stack

- Kotlin 2.1.20
- Jetpack Compose (BOM 2025.04.01) & Material 3
- Android Gradle Plugin 8.9.1 / Gradle 8.11.1
- Compile & Target SDK 36 (Android 16), Min SDK 26 (Android 8.0)
- AndroidX DataStore Preferences, Coroutines, StateFlow, MVVM

## Building Locally in Android Studio

1. Extract the project archive (or clone your repository containing these files).
2. Open the folder in **Android Studio Meerkat / Narwhal** or newer with **JDK 17**.
3. Ensure **Android SDK Platform 36** and **Build Tools 36.0.0** are installed via *SDK Manager*.
4. Let Gradle sync using `gradle/libs.versions.toml`.
5. Run on an emulator or USB-debugging Android device, or build from a terminal:
   ```bash
   gradle testDebugUnitTest lintDebug assembleDebug
   ```
6. Install `app/build/outputs/apk/debug/app-debug.apk`.
7. Set as default launcher: **Settings > Apps > Default apps > Home app > KARAL TERMINAL OS**.

## Building Automatically with GitHub Actions

This project includes `.github/workflows/android-apk.yml`. It automatically runs on:
- Every push to `main` or `master`
- Every pull request to `main` or `master`
- Manual trigger via **Actions > Build KARAL TERMINAL OS APK > Run workflow**

### Downloading Your APK from GitHub Actions

1. Push this project to a GitHub repository (make sure `.github/workflows/android-apk.yml` is at the root of the repository).
2. Open your repository on GitHub and click the **Actions** tab.
3. Select the latest **Build KARAL TERMINAL OS APK** workflow run.
4. Wait until the **Validate, Test, Lint & Build APK** job completes with a green checkmark.
5. Scroll down to the **Artifacts** section at the bottom of the run summary.
6. Click **`karal-terminal-os-debug-apk`** to download the ZIP containing the installable debug APK.
7. Extract the `.apk` file on your Android phone and open it to install (allow *Install unknown apps* if prompted).

### Optional Signed Release APK

Debug APKs build with zero secrets. To enable signed release APK builds in CI, add these four repository secrets under **Settings > Secrets and variables > Actions**:

- `ANDROID_KEYSTORE_BASE64`: Base64-encoded `.jks` or `.keystore` file (`base64 -w 0 release.keystore`)
- `ANDROID_KEYSTORE_PASSWORD`: Keystore password
- `ANDROID_KEY_ALIAS`: Signing key alias
- `ANDROID_KEY_PASSWORD`: Signing key password

## Troubleshooting

- **Gradle sync fails with SDK 36 missing**: Open *Android Studio > Settings > Languages & Frameworks > Android SDK* and install **Android 16 (API 36)** plus **Build-Tools 36.0.0**.
- **Notifications screen says Access Off**: Open the Notifications tab inside the launcher, tap **Open Notification Access Settings**, and toggle on **KARAL Terminal Notifications**.
- **App does not appear in launcher list**: Only activities declaring `CATEGORY_LAUNCHER` are displayed. Some system packages have no launcher icon and are excluded by Android.
- **GitHub Actions fails on `setup-android`**: Verify `.github/workflows/android-apk.yml` has not modified the `api-level: "36"` or `packages` string. Re-run the job from the Actions tab if a transient Maven/Google mirror timeout occurs.
- **Cannot install APK on phone**: Uninstall any older build signed with a different debug keystore before installing a freshly built APK.
