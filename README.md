# Feedback

[![Build](https://github.com/Karl2018/Feedback/actions/workflows/build.yml/badge.svg)](https://github.com/Karl2018/Feedback/actions/workflows/build.yml)

An Android app that lets customers rate a service desk visit in one tap. Leave it on a tablet or phone at the desk, and see how people feel at a glance.

I built the first version in 2016 for the library helpdesk while working at Queen's University Belfast. In 2026 I rebuilt it for current Android, with better security and automated tests.

| Tap a face | Say why (optional) | Staff results |
|---|---|---|
| ![Two large faces, one happy and one sad, under the question How was your experience today?](docs/screenshots/main.png) | ![A comment box with Skip and Send buttons](docs/screenshots/comment.png) | ![80% satisfied, with recent comments and an Export CSV button](docs/screenshots/results.png) |

*Sample data.*

## What it does

- **One tap to rate**, with an optional comment
- **Resets itself** after a minute, so the next customer starts fresh. The rating still counts; a half-typed comment is discarded
- **Staff results** behind the device's own screen lock: satisfaction score, totals and recent comments
- **CSV export** for Excel

## What changed in the rebuild

| | 2016 version | Now |
|---|---|---|
| **Sending feedback** | Emailed through Gmail, with the password stored in the app | Saved on the device, exported by staff. No password anywhere |
| **Encryption** | Home-made DES that wrote passwords to the log | Removed, as there is no longer a secret to protect |
| **Permissions** | Internet, network state and storage | None of these |
| **Export safety** | None | Comments can't run as formulas in Excel |
| **Android** | 6.0 (API 23), libraries now retired | Android 8 and later, targeting Android 16 (API 36) |
| **Tests** | Template only | Unit and screen tests on every change |

The original code is in the [first commit](https://github.com/Karl2018/Feedback/tree/a7cf168).

## Privacy

Comments can contain personal information, even though the app asks people not to include any. Export only what you need, then use **Delete all**. Feedback isn't included in Android backups.

## Build it

Open the folder in Android Studio, or with JDK 21 and the Android SDK installed:

```bash
./gradlew assembleDebug testDebugUnitTest
```

To change the question or wording, edit [`strings.xml`](app/src/main/res/values/strings.xml).

Written in Java with Material 3 and SQLite. Tested with JUnit and Robolectric.

---

By **Karl McKay-Ritchie** · [karlmckay-ritchie.com](https://karlmckay-ritchie.com). A personal project, not affiliated with or endorsed by Queen's University Belfast.
