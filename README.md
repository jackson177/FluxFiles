<p align="center">
  <img src="docs/icon.svg" width="128" alt="Flux Files app icon">
</p>

<h1 align="center">Flux Files</h1>

<p align="center">A file manager that brings your files together by type.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.1%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.1 or newer">
  <img src="https://img.shields.io/badge/Jetpack-Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-Expressive-6750A4?style=flat-square" alt="Material 3 Expressive">
</p>

<p align="center">
  <a href="https://github.com/jackson177/FluxFiles/releases/download/v1.3.1/FluxFiles.apk"><img src="https://img.shields.io/badge/Download-Flux%20Files%201.3.1-3188FF?style=for-the-badge&logo=android&logoColor=white" alt="Download Flux Files 1.3.1"></a>
</p>

<p align="center">
  <a href="https://github.com/jackson177/FluxFiles/releases/tag/v1.3.1">Changelog and checksum</a> ·
  <a href="https://github.com/jackson177/FluxFiles/issues">Report an issue</a>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> ·
  <a href="#find-files-by-type">Features</a> ·
  <a href="#get-started">Get started</a> ·
  <a href="#storage-and-privacy">Privacy</a> ·
  <a href="#build-and-test">Build</a>
</p>

## Screenshots

<table>
  <tr>
    <td align="center" valign="top" width="33%">
      <a href="docs/screenshots/home.png"><img src="docs/screenshots/home.png" width="250" alt="Home screen in Flux Files"></a><br>
      <strong>Home</strong><br>
      <sub>Swipe through collections and check storage at a glance.</sub>
    </td>
    <td align="center" valign="top" width="33%">
      <a href="docs/screenshots/downloads.png"><img src="docs/screenshots/downloads.png" width="250" alt="Downloads screen in Flux Files"></a><br>
      <strong>Downloads</strong><br>
      <sub>See files from Download folders, including nested ones.</sub>
    </td>
    <td align="center" valign="top" width="33%">
      <a href="docs/screenshots/docs.png"><img src="docs/screenshots/docs.png" width="250" alt="Documents screen in Flux Files"></a><br>
      <strong>Documents</strong><br>
      <sub>PDFs and text files from different folders in one list.</sub>
    </td>
  </tr>
</table>

Captured in an Android 9 simulation with sample files. Storage capacity reflects the test environment.

## Find files by type

A PDF in a chat folder and a spreadsheet on an SD card both appear in **Documents**. Tap a card to open its results, then search by name. The count, size and results come from a single scan.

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
