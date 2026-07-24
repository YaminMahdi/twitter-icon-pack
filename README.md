# Twitter Icon Pack for Android

An Android icon pack containing 35 classic Twitter-style icons. Supported launchers can apply the default icon to X/Twitter, and every included variant is available in compatible launchers' manual icon pickers.

The app also includes an adaptive icon gallery. Tap **Save** on any icon to export the original 512 × 512 PNG to:

`Downloads/Twitter Icon Pack`

## Launcher use

1. Install the app.
2. Open your launcher's icon-pack or theme settings.
3. Select **Twitter Icon Pack**, or long-press the X app icon and choose an individual icon from the pack.

Launcher support varies. Launchers known to understand the included `appfilter.xml`/drawable catalog formats include Nova-compatible and ADW-compatible launchers. Some stock launchers, including the Google Pixel Launcher, do not support third-party icon packs.

## Build

Open the project in Android Studio, or run:

```shell
./gradlew assembleDebug
```

The debug APK is written under `app/build/outputs/apk/debug/`.

## Project details

- Package: `com.mlab.twitter.icpack`
- Minimum Android version: Android 7.0 (API 24)
- UI: Kotlin and Jetpack Compose
- Modern Android exports use MediaStore and require no storage permission.
- Android 7–9 request legacy write permission only when the user saves an icon.

## Adding icons

Add a PNG to `app/src/main/res/drawable`, then add its drawable resource to:

- the `packIcons` list in `MainActivity.kt`;
- `app/src/main/assets/drawable.xml`; and
- `app/src/main/res/values/icon_pack.xml`.

Use lowercase resource names with underscores.

## Trademark note

This is an independent, unofficial project. Twitter, X, their names, and their logos are trademarks of their respective owners. The project is not affiliated with or endorsed by X Corp.
