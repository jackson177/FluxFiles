# Flux Files

A native Kotlin + Jetpack Compose Android file manager designed with **Material 3 Expressive (MD3E)** matching the Flux app suite (`Flux Notes`, `Flux Play`, `Flux Gallery`, `Flux Clock`, `Flux Calculator`).

## Features

- **Home**: Search bar with left rounded-pill search button & right filter button, 4 nearly-connected spring-animated segments (`All`, `Images`, `Videos`, `Docs`), Google Photos-style expanding hero carousel with peeking next card, real `StatFs` storage card with animated MD3E wavy progress bar & junk cleaner + expressive Auto-clean switch, and grouped recent files with live image thumbnails.
- **Browse**: Full internal storage directory browser with clickable breadcrumbs, up navigation, list/grid layout toggle, clipboard Copy/Move/Paste bar, real create folder/file, SAF import, rename, share, file details, and move-to-bin.
- **Starred**: Persistent starred files and folders for quick access.
- **Bin**: In-app recycle bin with restore, permanent delete, and empty bin.
- **Header & App Icon**: Floating 30dp folder mark (no outer circle background) with unthemed colorful blue/green/yellow/red vector and dynamically tinted monochrome vector. Toggle **Themed top icon** directly by tapping the icon or in Profile → Settings. Adaptive launcher icon includes a dynamic `<monochrome>` layer for Android 13+ Material You themed icons.
- **Appearance**: System, Dark, Light, and AMOLED modes + Android 12+ Material You wallpaper colors.

## Auto-build on GitHub

Push this folder to a GitHub repository (`main` branch). The included `.github/workflows/build.yml` automatically builds, aligns, signs (using `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, optional `KEY_ALIAS`, optional `KEY_PASSWORD`), and uploads the APK artifact.
