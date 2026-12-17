# Privacy policy

[Deutsch](PRIVACY.de.md) · Last updated: December 17, 2026

This policy covers the Android app **Screenshot Organizer** and its project page on GitHub. Developer and contact: [m41z3](https://github.com/m41z3).

## In short

The app works entirely on your phone. It has no internet permission, no account, no advertising, no analytics and no crash reporting. The developer receives no data from the app and has no access to your images.

## What the app processes on your phone

| Data | Purpose | Stored by the app? |
| --- | --- | --- |
| File name, folder, time and internal number of your images | Group screenshots into sessions, find screenshots from the same app and list folders | No, read again each time |
| The images themselves | Show thumbnails and full-size views | No, only held in memory |
| Up to four recently used folders | Suggest them when moving | Yes, on your phone |
| Settings such as theme and session break, and which hints you have seen | Remember your choices | Yes, on your phone |
| Text recognized in your screenshots (optional, on by default) | Search screenshots by their text | Yes, on your phone and encrypted (AES-256-GCM, key in the Android Keystore), until you turn text recognition off |

When you move images, Android changes their folder. The images themselves are not altered. Apart from the optional text recognition, the app does not evaluate what your images show, and it makes no automated decisions about you. Text recognition (Tesseract) runs entirely on your phone, also in the background, and sends nothing anywhere. You can turn it off in the settings at any time, which deletes all recognized text.

Stored settings and recognized text are excluded from Android’s cloud backup and are deleted when you uninstall the app. If you move to a new phone, the manufacturer’s transfer tool may copy them directly. Images you have moved stay where they are.

## Permissions

- **Photos (all images):** required to show screenshots and folders.
- **Photo location:** Android requires it, together with media management, to move images without asking each time. The app does not read locations.
- **Media management:** optional, skips Android’s confirmation before each move.
- **Notifications:** optional, show the progress of text recognition while it runs in the foreground.

You can withdraw all permissions at any time in Android’s settings.

## When data leaves the app

Only when you trigger it:

- **Open in gallery** passes the selected image to the app that opens it. That app’s privacy policy then applies.
- **Source code, Report a problem and Privacy** open GitHub in your browser. The app does not send any data along with the link.

## GitHub

Downloads, the project page and issues are operated by GitHub, which processes data such as your IP address under its own responsibility. See the [GitHub privacy statement](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).

If you write an issue, your user name and text are public. The developer uses them only to handle your request (Art. 6(1)(f) GDPR, legitimate interest in improving the app). Please do not post private screenshots or personal data, including those of other people.

## Your rights

Because the developer receives no data from the app, there is nothing about your use of it that could be disclosed, corrected or deleted. For issues on GitHub, you can request access, correction, deletion or restriction and object to the processing. You can edit your own contributions yourself. You also have the right to complain to a data protection authority.

To ask a question about privacy, [open an issue](https://github.com/m41z3/screenshot-organizer-android/issues) without personal details. If needed, we will agree on a private way to continue.

## Changes

If the app’s behavior changes, this policy is updated with it. All earlier versions remain visible in the [history](https://github.com/m41z3/screenshot-organizer-android/commits/main/PRIVACY.md).
