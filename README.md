# CleanLink Keyboard

**Clean links. Share privately.**

![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android&logoColor=white)
![Privacy](https://img.shields.io/badge/URL%20processing-Offline-1B4332)
![Status](https://img.shields.io/badge/Status-Experimental-orange)

## Download APK

[![Download APK](https://img.shields.io/badge/Download-APK-brightgreen)](https://github.com/sphoorthi1979/cleanlink-keyboard/releases)

- Version: v0.2.0 (upcoming release)
- Requirements: Android 13 or above
- Status: Experimental pre-release

Download the APK from GitHub Releases once published.

CleanLink Keyboard is a privacy-focused Android keyboard that detects URLs containing common tracking parameters and suggests a cleaner version before you share them.

Built with Kotlin and Android's `InputMethodService`, CleanLink processes links locally on the device without requiring a backend, API key, or internet connection for URL cleaning.

## What's New in v0.2.0

- Added LinkedIn `rcm` tracking parameter removal.
- Added YouTube `si` tracking parameter removal.
- Added Instagram `igsh` tracking parameter removal.
- Expanded support from 11 to 14 tracking parameter names.
- Added domain-specific URL cleaning rules.
- Preserved unrelated URL parameters on other websites.
- All 15 automated unit tests passed.
- Tested on an Android emulator and a physical Android 13 device.
- Verified offline URL cleaning.

This is an experimental release intended for testing and feedback.  
## Why CleanLink?

Links shared from websites, social media, and advertisements often contain additional parameters used for marketing attribution and tracking. These parameters can make URLs longer and may disclose information about where a link came from.

CleanLink helps remove supported tracking parameters directly from an editable text field, without requiring users to switch to a separate link-cleaning app.

## Features

- Custom Android keyboard with a dark interface and green accents.
- Automatic link detection in supported text fields, including typed or pasted URLs.
- One-tap suggestion to replace a tracking URL with a cleaned version.
- Removal of 11 commonly used tracking parameters.
- Preservation of other query parameters and URL fragments.
- QWERTY keyboard, uppercase letters, numbers, symbols, space, backspace, and paste.
- Built-in keyboard setup and sample URL testing screen.
- Offline URL cleaning with no external cleaning service.
- Link-cleaning suggestions disabled in recognized password fields.
- Unit tests for the core URL-cleaning logic.

## Example

**Original URL**

```text
https://example.com/product?id=42&utm_source=facebook&fbclid=abc123&gclid=xyz
```

**Cleaned URL**

```text
https://example.com/product?id=42
```

CleanLink removes `utm_source`, `fbclid`, and `gclid` while preserving `id=42`, which may be needed to identify the product.

## How It Works

```mermaid
flowchart TD
    A[User types or pastes a URL] --> B[CleanKeyboardService]
    B --> C[LinkDetector]
    C --> D[LinkCleaner]
    D --> E{Tracking parameters removed?}
    E -->|Yes| F[Show clean link suggestion]
    E -->|No| G[Keep original text]
    F --> H[User taps suggestion]
    H --> I[Recheck and replace original URL]
```

CleanLink suggests a replacement rather than silently changing or sending the user's message. Link detection depends on the text access provided by the active Android application.

## Supported Tracking Parameters

| Category | Parameters |
| --- | --- |
| Campaign tracking | `utm_source`, `utm_medium`, `utm_campaign`, `utm_term`, `utm_content` |
| Facebook / Meta | `fbclid` |
| Google Ads | `gclid` |
| Yandex | `yclid` |
| Mailchimp | `mc_cid`, `mc_eid` |
| Instagram | `igshid` |

## Project Structure

```text
CleanLinkKeyboard/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/cleanlink/keyboard/
│       │   │   ├── MainActivity.kt
│       │   │   ├── CleanKeyboardService.kt
│       │   │   ├── LinkDetector.kt
│       │   │   └── LinkCleaner.kt
│       │   └── res/
│       │       └── xml/
│       │           ├── method.xml
│       │           ├── backup_rules.xml
│       │           └── data_extraction_rules.xml
│       └── test/java/com/cleanlink/keyboard/
│           ├── ExampleUnitTest.kt
│           └── LinkCleanerTest.kt
├── gradle/
├── gradlew
├── gradlew.bat
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

The tree highlights the main files and omits generated files and other Android resources.

| File | Responsibility |
| --- | --- |
| `MainActivity.kt` | Keyboard onboarding, setup controls, and sample link testing. |
| `CleanKeyboardService.kt` | Custom keyboard UI, input handling, clipboard paste, suggestions, and link replacement. |
| `LinkDetector.kt` | Finds a URL near the cursor and identifies a possible replacement. |
| `LinkCleaner.kt` | Removes supported tracking parameters from URLs. |
| `LinkCleanerTest.kt` | Tests the URL-cleaning logic. |
| `AndroidManifest.xml` | Declares the application and keyboard service. |
| `method.xml` | Defines the Android input method configuration. |

## Tech Stack

| Technology | Purpose |
| --- | --- |
| Kotlin | Application and URL-processing logic |
| Android SDK | Native Android development |
| InputMethodService | Custom Android keyboard |
| InputConnection | Reading and updating supported editable text fields |
| Android Views | Native application and keyboard UI |
| Gradle | Build and dependency management |
| JUnit | Automated unit testing |

Minimum supported Android version configured: **Android 13 (API 33)**.

## Getting Started

### Build from source

1. Clone or download this repository from GitHub.
2. Open the project folder in Android Studio.
3. Install the Android SDK and build tools requested by the project, if necessary.
4. Sync Gradle.
5. Select an Android emulator or connect a compatible Android device.
6. Click **Run** to build and install the app.

### Build an APK

From the project root on macOS or Linux:

```bash
./gradlew assembleDebug
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

This APK is intended for development and personal testing, not a production release.

### Enable and use the keyboard

1. Open the CleanLink application.
2. Tap **Enable keyboard** and enable CleanLink in Android keyboard settings.
3. Return to the app and tap **Select keyboard**.
4. Choose CleanLink Keyboard as the active input method.
5. Tap **Insert sample tracking link**, or type or paste a URL into a supported text field.
6. Tap the green **Replace with clean link** suggestion when it appears.
7. Review the cleaned URL before sharing it.

To return to your usual keyboard, use Android's keyboard picker or keyboard settings.

## Testing

Run the unit tests from the project root:

```bash
./gradlew testDebugUnitTest
```

On Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest
```

Test report:

```text
app/build/reports/tests/testDebugUnitTest/index.html
```

The recorded development test run passed **8 of 8 unit tests**: seven CleanLink-specific tests and one default example test.

| CleanLink unit test | Recorded result |
| --- | --- |
| Remove a single tracker | Passed |
| Remove multiple trackers | Passed |
| Preserve important parameters | Passed |
| Preserve clean links | Passed |
| Handle invalid input | Passed |
| Preserve URL fragments | Passed |
| Remove all 11 supported trackers | Passed |

Manual development testing also demonstrated:

- Link detection and replacement on Android emulators.
- Installation and link replacement on a Samsung device running Android 13.
- Link detection and replacement inside WhatsApp.
- URL cleaning in airplane mode on the physical device.
- No cleaning suggestion in a tested password field on an emulator.

These results cover the tested cases, not every application, URL format, or device. Repeat the tests after making changes.

## Privacy and Security

CleanLink is designed around local processing and minimal data handling.

- The reviewed keyboard service contains no network requests, analytics calls, or persistent keystroke history.
- The installed development build was checked for the Android `INTERNET` permission and no match was reported.
- Clipboard text is read when the user explicitly taps the Paste key in the reviewed implementation.
- The keyboard checks the active editor type before inspecting surrounding text for URLs and excludes recognized password fields.
- Suggestions use temporary in-memory state, with cleanup implemented when input finishes.
- Application backup has been disabled in the main manifest; the backup rules and full project still require review.

As an Android input method, CleanLink receives input while it is active and may inspect surrounding text in supported fields. Other apps, browsers, websites, and the Android system have their own privacy behavior. CleanLink does not control their network requests or data collection.

This is an experimental project. A complete privacy and security audit has not been performed. Avoid using this development build for real passwords or sensitive information. Do not include personal text, private links, or clipboard contents in public bug reports.

## Current Limitations

- Requires Android 13 or newer in the current configuration.
- Removes only supported tracking parameters; it cannot prevent all forms of online tracking.
- Does not resolve shortened links or follow redirects offline.
- Some applications may restrict access to surrounding text or link replacement.
- Removing query parameters from signed or unusual URLs may affect their validity. Review suggestions before applying them.
- It is a basic English keyboard, not yet a full replacement for mature keyboards with autocorrect, swipe typing, or multilingual support.

## Roadmap

- [x] Build the core URL-cleaning engine.
- [x] Implement the Android keyboard and suggestion bar.
- [x] Add numbers, symbols, and clipboard paste.
- [x] Create the onboarding and sample testing screen.
- [x] Add Android 13 compatibility.
- [x] Add URL-cleaning unit tests.
- [x] Test on a physical Android phone and in WhatsApp.
- [x] Demonstrate offline link cleaning.
- [ ] Complete the privacy and reliability review.
- [ ] Expand tests for URL detection, unusual URLs, and keyboard lifecycle behavior.
- [ ] Add a custom launcher icon and project screenshots.
- [ ] Choose and add an open-source license.
- [ ] Prepare a signed, versioned release.

## Contributing

Feedback, bug reports, and improvement ideas are welcome. Once the repository is public, use GitHub Issues to report problems or suggest features. After an open-source license has been added, code contributions can be made through forks and pull requests.

Please include the Android version, app used for testing, steps to reproduce the issue, and a synthetic example URL. Never include real passwords or private user data.

## License

CleanLink Keyboard is intended to be an open-source project. A license has not yet been finalized. Review the repository's `LICENSE` file once one is added; until then, no open-source reuse permissions are implied.

---

Built with Kotlin, with privacy and simplicity in mind.

**CleanLink Keyboard — Clean links. Share privately.**

