<h1 align="center">Flux Files</h1>
<p align="center">
  A file manager for Android 8.1+ built with Jetpack Compose and Material 3 Expressive
</p>
<p align="center">
  <a href="https://github.com/jackson177/FluxFiles/releases/download/v1.3.1/FluxFiles.apk"><strong>Download Flux Files 1.3.1</strong></a> ·
  <a href="https://github.com/jackson177/FluxFiles/releases/tag/v1.3.1">Changelog and checksum</a> ·
  <a href="https://github.com/jackson177/FluxFiles/issues">Report an issue</a>
</p>

## Find files by type

A PDF in a chat folder and a spreadsheet on an SD card both appear in **Documents**. Tap a card to open its results, then search by name. The count, size and results come from a single scan.



## Screenshots

<p align="center">
  <img src="docs/screenshots/home.jpg" width="31%" alt="Home with the Photos card and category shortcuts">
  <img src="docs/screenshots/downloads.jpg" width="31%" alt="Downloads card after swiping the carousel">
  <img src="docs/screenshots/docs.jpg" width="31%" alt="Documents from multiple folders in one list">
</p>

Captured in an Android 9 simulation with sample files. Storage capacity reflects the test environment.

| Collection | What it includes |
| --- | --- |
| Photos | Supported images across shared storage, including screenshots |
| Downloads | Files inside Download or Downloads folders, including nested folders |
| Screenshots | Images with screenshot-style filenames or in screenshot folders |
| Videos | Supported clips and recordings, including media from messaging apps |
| Documents | PDFs, text, office documents, e-books and supported source files |

Use the six tiles below the carousel to browse **Images**, **Videos**, **Audio**, **Docs**, **Archives** and **APKs**. A file can appear in multiple collections. For example, a downloaded PDF appears in both Downloads and Documents.

## Get started

1. Download the APK above and open it on Android. If you already have a copy signed with the same key, install over it to retain your settings.
2. Grant storage access. The first scan may take a moment, especially on devices with an SD card. Return to the app to refresh the index.
3. Swipe between Home, Browse, Starred and Bin. In Browse, switch between list and grid views, select files, or use the New file button to create a folder, write a text file or import a file.
4. Open Settings to change the theme, wallpaper colors, hidden-file visibility and motion options. Tap the folder mark in the header to switch between colorful and themed icons.

## Storage and privacy

The index runs locally on shared storage, including mounted volumes that Android makes available. It skips symbolic links, private app data, Android/data, Android/obb and known trash folders. Hidden files follow your visibility setting. Some files can be missing if a volume is locked or an app uses an unusual filename or format.

Optional Flux AI features use your Gemini API key. When you use them, the prompt can include filenames or file text. Keep your key private. Back up important files before using cleanup or emptying the Bin.

## Build and test

Use JDK 17, the included Gradle wrapper and Android SDK 37.1.

```sh
./gradlew testDebugUnitTest assembleDebug
```

The [build workflow](https://github.com/jackson177/FluxFiles/actions/workflows/build.yml) tests, builds and signs the release APK. A local debug build uses a different signing key. The application ID is `com.flux.files`.
