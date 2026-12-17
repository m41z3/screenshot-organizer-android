<p align="center">
  <img src="docs/banner.png" alt="Screenshot Organizer: turns one endless screenshot folder into sessions you can sort">
</p>

<p align="center">
  <b>English</b> ·
  <a href="README.id.md">Bahasa Indonesia</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.ar.md">العربية</a> ·
  <a href="README.ur.md">اردو</a> ·
  <a href="README.hi.md">हिन्दी</a> ·
  <a href="README.bn.md">বাংলা</a> ·
  <a href="README.zh.md">简体中文</a>
</p>

<p align="center">
  <a href="https://github.com/m41z3/screenshot-organizer-android/releases/latest"><img src="https://img.shields.io/badge/Download-APK-12544B?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-23806F?style=for-the-badge" alt="Android 11 or later">
  <img src="https://img.shields.io/badge/Internet_access-none-23806F?style=for-the-badge" alt="No internet access">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-23806F?style=for-the-badge" alt="GPL 3.0 license"></a>
</p>

<p align="center">
  <a href="#the-problem">Problem</a> ·
  <a href="#the-idea">Idea</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#features">Features</a> ·
  <a href="#install">Install</a> ·
  <a href="#privacy">Privacy</a> ·
  <a href="#transparency">Transparency</a> ·
  <a href="#development">Development</a>
</p>

## The problem

Screenshots are the quickest way to keep something: a route, a product, a recipe, a step in a tutorial. They are also the quickest way to lose it, because Android puts all of them into the same folder. After a few months it holds thousands of images with no structure, and sorting them one by one is so tedious that it rarely happens.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/problem-dark.svg">
  <img src="docs/problem-light.svg" width="100%" alt="Before: one folder with thousands of mixed screenshots. After: sessions sorted into the folders Trip, Apartment and Recipes.">
</picture></p>

## The idea

Screenshots are rarely taken in isolation. While you plan a trip or compare sofas, you take several within a few minutes, then none for a while. Screenshot Organizer builds on this assumption:

> **Screenshots that belong together were taken close together.** A session is a block of consecutive screenshots, and a longer break starts the next one.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/timeline-dark.svg">
  <img src="docs/timeline-light.svg" width="100%" alt="A timeline with three sessions of screenshots, separated by long breaks.">
</picture></p>

So you no longer sort thousands of images, but a much smaller number of sessions. You can recognize each one by its thumbnails, its time and the apps it came from.

Sometimes, what belongs together is spread over many months, such as everything you saved from the same app. This is where **time travel** comes in: you **explore** similar screenshots across all sessions and see when they were taken. The **travel log** turns exploring into **selecting**. It remembers every image you visited, and you decide which of them to move together.

And if you only remember what a screenshot said, the <b>search</b> finds it by its text, even among screenshots you never sorted. Text recognition on your phone has already read them for you.

## How it works

<table>
  <tr>
    <th width="33%">1. Find a session</th>
    <th width="33%">2. Check the selection</th>
    <th width="33%">3. Choose a folder</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/sessions.png" width="250" alt="List of sessions with thumbnails"></td>
    <td align="center"><img src="docs/selection.png" width="250" alt="All images of a session, one of them deselected"></td>
    <td align="center"><img src="docs/folders.png" width="250" alt="List of folders with a search field"></td>
  </tr>
  <tr>
    <td valign="top">Scroll through your screenshots, newest first. <b>Move</b> takes the whole session.</td>
    <td valign="top">Or open it, view images full size and deselect those that don’t belong.</td>
    <td valign="top">Pick an existing folder or type a new name. A wrong move can be undone right away.</td>
  </tr>
</table>

### You decide what counts as a break

<table>
  <tr>
    <td width="42%" align="center"><img src="docs/slider.gif" width="240" alt="Moving the slider splits and merges sessions immediately"></td>
    <td>
      The right break depends on how you work. The slider covers <b>1 minute to 8 hours</b> and starts at <b>30 minutes</b>. The list regroups while you drag, so you see the effect immediately.
      <br><br>
      <b>Shorter break:</b> more, smaller sessions<br>
      <b>Longer break:</b> fewer, larger sessions
    </td>
  </tr>
</table>

### Travel through time

<b>Swipe up for the past, down towards today.</b> Open any image and travel to similar screenshots from other times, including those you have already sorted. Swiping sideways still moves through the session. The date is always visible, and the bar chart shows when similar screenshots were taken. Tap or drag it to jump.

<p align="center">
  <img src="docs/travel.gif" width="240" alt="Swiping up flies through a star tunnel to older screenshots of the same app while the date counts back">
</p>

Two screenshots count as similar if they come from the **same app**. The app reads its name from the file name, so this needs a phone that stores it there, such as a Samsung Galaxy.

### Travel log: your route through time

<b>Follow the red thread.</b> The travel log lists every image you visited and connects their dates across the charts. Deselect images, filter by period or app, add all images from an app, and move the selection in one go.

<p align="center">
  <img src="docs/trail.gif" width="240" alt="Travel log: visited images in a column, connected by a red thread across bar charts">
</p>

### Search by text

Tap the round <b>magnifying glass</b> on the session list and type a word you remember from a screenshot. The search tolerates small reading errors and lists the best matches first. Tap a result to travel through time from there.

<p align="center">
  <img src="docs/search.gif" width="240" alt="Typing Oslo in the search finds screenshots from many sessions and folders, a tap opens one of them">
</p>

Text recognition is on by default. It reads your screenshots in the background and shows its progress in a notification, where you can pause it. Until it has finished, the results grow more complete. It reads the language you use in the app, plus English for languages with a non-Latin script. After a language change, it reads all screenshots again. Turning it off in the settings deletes all recognized text.

## Features

<table>
  <tr>
    <td width="36%" align="center" rowspan="8"><img src="docs/settings.png" width="250" alt="Settings in the dark theme"></td>
    <td><b>Sorting</b><br>Sessions with thumbnails, time and apps. Move whole sessions or single images into folders in <code>DCIM</code> and <code>Pictures</code>, with undo. Folders that already contain similar screenshots are suggested first.</td>
  </tr>
  <tr><td><b>Time travel</b><br>Similar screenshots across all sessions and a bar chart over time. Swipe, tap or drag to travel.</td></tr>
  <tr><td><b>Travel log</b><br>Your route through time, drawn as a red thread. Review the images you visited, deselect some, filter by period or app, and move many at once.</td></tr>
  <tr><td><b>Search</b><br>Tap the magnifying glass to find screenshots by the text they contain. Text recognition runs entirely on your phone, reads the language you use in the app and can be turned off at any time.</td></tr>
  <tr><td><b>Appearance</b><br>Light and dark theme, wallpaper colors (Android 12 and later) or four fixed colors, three preview sizes.</td></tr>
  <tr><td><b>Accessibility</b><br>High-contrast theme, layouts that adapt to large fonts (tested at 200 %), distinct descriptions for screen readers. The tunnel effect is off if animations are disabled in Android.</td></tr>
  <tr><td><b>Languages</b><br>Twelve languages, selectable in the app: English, Arabic, Bengali, Simplified Chinese, French, German, Hindi, Indonesian, Portuguese, Russian, Spanish and Urdu.</td></tr>
  <tr><td><b>Low maintenance</b><br>No account, no internet, no ads. The app always shows what is on your phone. Only the text recognition reads new screenshots in the background and keeps their text encrypted in a file inside the app, with progress shown in a notification.</td></tr>
</table>

## Install

1. Download the APK from the [latest release](https://github.com/m41z3/screenshot-organizer-android/releases/latest).
2. Open it and allow your browser or file manager to install apps. On Samsung phones, **Auto Blocker** may have to be turned off during the installation.
3. Start the app and allow access to **all** images. With access to selected images only, screenshots and folders would be missing.

**Requirements:** Android 11 or later. The app was developed for Samsung Galaxy phones, whose file names contain the app a screenshot came from (`Screenshot_20261215_120500_Chrome.jpg`). On other phones sessions work the same way, but the app name may be missing. Time travel then finds no similar images.

## Privacy

The app has **no internet permission**. It cannot upload anything, and your images stay on your phone. The developer receives no data from it. Details are in the [privacy policy](PRIVACY.md) ([Deutsch](PRIVACY.de.md)).

| Permission | Purpose |
| --- | --- |
| Photos (all images) | Show screenshots and folders |
| Photo location | Required by Android to move images without asking each time; the app does not read locations |
| Media management (optional) | Skip Android’s confirmation before each move |
| Notifications (optional) | Show the progress of text recognition |

## Transparency

### Why it is free

I built this app to solve my own screenshot problem and share it because others probably have the same one. There is no price, no advertising, no donation link and no tracking, and I do not intend to make money with it. I maintain it in my spare time, so please do not expect fixed release dates or guaranteed support. The GPL allows anyone to continue the project independently.

### Why the GPL

I chose the GNU General Public License (GPL) so that this goodwill is not exploited. Everyone may use, study, change and share the app. Whoever passes on a version of it, modified or not, must also offer its source code and grant everyone the same freedoms. Charging money is not forbidden, but nobody may turn the app into a closed product and lock others out in order to earn from it.

### How this app was made

This app was developed with AI. The ideas (sessions, time travel and travel log), the decisions and the tests on a real phone are mine. Most of the code, the tests, the translations, the illustrations and this documentation were written by **Claude Opus 5.5** (`claude-opus-5-5`), an AI model by Anthropic, following my instructions. Commits name the model as co-author (`Co-Authored-By: Claude Opus 5.5`). The app was developed privately before it was published, so the history begins with the first public version.

**Apart from the optional text recognition, the app contains no AI.** For the search, the open-source engine Tesseract reads the text in your screenshots with a small neural network, entirely on your phone. Turning it off deletes all recognized text. Sessions are based only on the time of each screenshot, and the app names come from the file names. Time travel compares only these names.

### What has been checked, and what has not

- Automated tests cover grouping, time travel, moving, undo, text search, settings, languages and large fonts. They run in a simulated Android environment.
- On real hardware, the app has so far only been used on a Samsung Galaxy phone.
- Nobody independent has reviewed the code yet. Reviews are very welcome.
- Apart from German, none of the texts have been checked by native speakers.

### Verify your download

Every release is signed with the same key. The SHA-256 fingerprint of its certificate is:

```
4f862c0e95e0782d9a8a63b92f9f2edcaa7160ac365ad9324040bee4a99449a3
```

To compare it, run `apksigner verify --print-certs` on the APK. The tool is part of the Android SDK.

## Good to know

- **Mixed topics:** If you researched two things at once, they end up in the same session. Deselect images before moving, or try a shorter break.
- **Source folder:** The app reads every folder named `Screenshots`. Images you have moved elsewhere no longer appear in the list, but you can still reach them by time travel.
- **Empty folders:** Android only reports folders that contain images. To use an empty folder in `DCIM`, type its name.
- <b>Backup:</b> The app moves images and does not delete any. Back up important images first anyway, because even tested software can have bugs. Use is without warranty, see the [license](LICENSE) for details.

## Development

Written in Kotlin with Jetpack Compose and Material 3. Besides Google’s AndroidX libraries and Kotlin’s own libraries, only the text recognition [Tesseract](https://github.com/tesseract-ocr/tesseract) is used, built from source via [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android). All versions are listed in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

<p align="center"><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/code-dark.svg">
  <img src="docs/code-light.svg" width="560" alt="How the parts of the app work together.">
</picture></p>

| Path | Purpose |
| --- | --- |
| `data/Session.kt` | Parses file names and groups screenshots into sessions |
| `data/TimeTravel.kt` | Finds similar screenshots and folders, divides time into bars |
| `data/Folder.kt` | Folders and rules for new folder names |
| `data/MediaRepository.kt` | The only access to Android’s media library |
| `data/TextSearch.kt`, `data/TextIndex.kt` | Simplifies recognized text, finds matches despite small reading errors and stores the text |
| `ocr/` | Text recognition with Tesseract in the background |
| `data/SettingsRepository.kt` | Appearance and session break; Android stores the language |
| `MainViewModel.kt` | Loading, moving, undo |
| `ui/` | Compose interface |

### Build and test

Open the project in Android Studio, or run:

```
./gradlew testDebugUnitTest assembleDebug
```

Tesseract comes as a Git submodule in `third_party/`. Clone with `git clone --recurse-submodules`, or run `git submodule update --init` afterwards. Building it needs the Android NDK.

<details>
<summary><b>Signed release builds</b></summary>

Place `release.jks` and a `keystore.properties` file with `storeFile`, `storePassword`, `keyAlias` and `keyPassword` in the project root, then run `./gradlew assembleRelease`. Both files are excluded from Git.

</details>

<details>
<summary><b>If the tests crash on startup</b></summary>

The UI tests use Robolectric. With OpenJDK 21 it sometimes stops with `Class not found: java/nio/...Buffer` before the first test. Running the tests again helps.

</details>

<details>
<summary><b>Adding a language</b></summary>

Texts are in `app/src/main/res/values*/strings.xml`, with English as the default. Add a folder for the language, its code in `localeFilters` (`app/build.gradle.kts`) and its name in `ui/SettingsScreen.kt`. This README exists once per language, and the English version is authoritative. Some translations omit this section.

</details>

<details>
<summary><b>Updating the images in this README</b></summary>

`ReadmeImagesTest` renders the app with invented sample images, and [`docs/make_images.py`](docs/make_images.py) turns them into the pictures above. Both cover all languages.

</details>

### Contributing

Bug reports, ideas, code reviews and better translations are welcome. Please remember that issues are public and do not attach private screenshots. [Open an issue](https://github.com/m41z3/screenshot-organizer-android/issues).

## License

[GPL 3.0 or later](LICENSE) © 2026 m41z3

The app also contains libraries from Google, JetBrains and others as well as icons from Google’s Material Icons, all licensed under Apache 2.0. The full list is in the app under Settings, Licenses.
