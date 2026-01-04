# NFC-Tools

Lightweight Android sample for reading, saving, and emulating NFC tags (HCE).

## Overview

NFC-Tools demonstrates:

- Discovering NFC tags via Android's foreground dispatch and saving tag IDs to a Room database.
- Emulating a saved tag using Host-based Card Emulation (HCE) with a small, testable APDU handler.

This repository is intentionally small and focused for learning and experimentation with NFC/HCE and Android Jetpack components.

---

## Features

- NFC tag discovery and quick-save dialog
- List of saved tags (Room + Flow + ViewModel)
- Emulation via HCE (AID defined in `res/xml/apduservice.xml`)
- Testable APDU handling logic (`ApduHandler`) with unit tests
- Tag-id validation for saved tags (`TagIdValidator`)

---

## Quick start

Prerequisites:

- Android SDK and a device with NFC and HCE support
- JDK 11+ and Gradle (the project includes Gradle wrapper)

Build and run:

```bash
# On Windows PowerShell
./gradlew assembleDebug
# Install and run via Android Studio or adb
```

Run unit tests:

```bash
# On Windows PowerShell
./gradlew test
```

---

## Usage

1. Open the app (first fragment shows saved tags).
2. To save a physical tag: tap the NFC tag to the device while the app is in foreground. A save dialog appears.
3. To emulate a saved tag: tap an entry in the list and choose **Emulate**. The HCE service will return the tag id when a reader issues the custom GET_TAG APDU.

APDU examples:

- SELECT AID (example) -> `00 A4 04 00 07 F0 01 02 03 04 05 06` -> response: `90 00` (SW_OK)
- GET_TAG (custom INS 0xCA) -> `00 CA 00 00 00` -> response: `<tag id bytes> 90 00` (if tag selected)
- Unknown INS -> response: `6F 00` (SW_UNKNOWN)

---

## Important files

- `app/src/main/java/com/example/nfc_tools/MainActivity.kt` — NFC foreground dispatch & onNewIntent handling
- `app/src/main/java/com/example/nfc_tools/FirstFragment.kt` — UI to list/add tags and initiate emulation
- `app/src/main/java/com/example/nfc_tools/hce/MyHostApduService.kt` — HCE service (delegates to `ApduHandler`)
- `app/src/main/java/com/example/nfc_tools/hce/ApduHandler.kt` — APDU parsing & response logic (unit-tested)
- `app/src/main/java/com/example/nfc_tools/util/TagIdValidator.kt` — tag-id validation logic (unit-tested)
- `app/src/main/java/com/example/nfc_tools/data/` — Room entities/DAO/DB
- `CODE_FLOW.md` — high-level code flow and diagrams

---

## Tests

- Unit tests for APDU behavior: `app/src/test/java/com/example/nfc_tools/hce/ApduHandlerTest.kt`
- Unit tests for tag-id validation: `app/src/test/java/com/example/nfc_tools/util/TagIdValidatorTest.kt`

Run tests locally with:

```bash
./gradlew test
```

---

## Contribution

Contributions welcome. Suggested steps:

1. Fork the repository.
2. Create a feature branch (e.g., `feature/my-change`).
3. Commit changes, push to your fork, and open a pull request.

Notes: keep changes focused, add tests for logic, and update `CODE_FLOW.md` / `README.md` when you change behavior.

---

If you'd like, I can open a PR for the branch I created earlier (`feature/apdu-hce-tests-docs`) or draft the PR message for you to review.
