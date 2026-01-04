# NFC-Tools — Code Flow 📋

## Overview ✅

This document summarizes the main code flow of the NFC-Tools Android app and explains how the pieces interact: app startup, UI/navigation, NFC detection (reading), tag saving, and HCE (emulation) behavior.

---

## Entry points 🔧

- `MainActivity.kt` — App entry activity. Sets up the navigation host and NFC foreground dispatch and receives NFC `Intent`s via `onNewIntent`.
- `NfcToolsApplication.kt` — Application class that lazily initializes the Room database (`NfcTagDatabase`).

## UI & Navigation 🧭

- Navigation graph: `res/navigation/nav_graph.xml` — start destination is `FirstFragment`.
- `activity_main.xml` + `content_main.xml` — host the `NavHostFragment` and toolbar.
- `FirstFragment.kt` — main UI: lists saved tags, allows adding tags, and shows dialogs for saving/emulating tags.
- `SecondFragment.kt` — placeholder fragment included by template (unused in core NFC flow).
- `RecyclerviewItemBinding` + `NfcTagListAdapter.kt` — adapter that binds `NfcTag` items to the RecyclerView; clicking an item triggers the emulate flow.

## Data layer (Room) 🗄️

- `data/NfcTag.kt` — entity describing a saved tag (id, name, tagId).
- `data/NfcTagDao.kt` — DAO exposing `insert` and `getAllTags()` as a Flow.
- `data/NfcTagDatabase.kt` — Room database; `getDatabase(context)` returns singleton DB instance.
- `ui/NfcTagViewModel.kt` — ViewModel exposing `allTags: Flow<List<NfcTag>>` and `insert` method.

## NFC Read Flow (Saving Tags) 🔍

1. `MainActivity` obtains `NfcAdapter.getDefaultAdapter(this)` and registers foreground dispatch in `onResume()` and disables it in `onPause()`.
2. When a tag is discovered, `MainActivity.onNewIntent(intent)` is called.
3. `onNewIntent` extracts the `Tag` from `intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)`.
4. `Tag.id` is converted to a hex string by the `ByteArray.toHexString()` extension in `MainActivity`.
5. The activity finds the `FirstFragment` instance (via the nav host) and calls `showSaveTagDialog(tagId)` on it.
6. `FirstFragment.showSaveTagDialog` prompts the user for a name and, if confirmed, constructs `NfcTag(name, tagId)` and calls `nfcTagViewModel.insert(newTag)`.
7. The `NfcTagDao.insert` stores the entity in the Room DB.
8. `FirstFragment` observes `nfcTagViewModel.allTags` (a Flow) and submits the latest list to the `NfcTagListAdapter` to update the UI.

## HCE (Emulation) Flow 🪪

1. Selecting an item in the `RecyclerView` triggers `showEmulateTagDialog` in `FirstFragment`.
2. If the user confirms **Emulate**, the code sets `MyHostApduService.selectedTagId = tag.tagId`.
3. `MyHostApduService` is declared in `AndroidManifest.xml` with `android:permission="android.permission.BIND_NFC_SERVICE"` and uses `@xml/apduservice` metadata.
4. `res/xml/apduservice.xml` defines an AID group (AID: `F0010203040506`) that the device will respond to.
5. When an NFC reader selects the AID, the platform delivers APDU commands to `MyHostApduService.processCommandApdu(...)` which currently responds with the selected tag ID bytes (or an empty byte array when none selected).

### APDU examples 🔬

- SELECT AID (example): 00 A4 04 00 07 F0 01 02 03 04 05 06 -> response: 90 00 (SW_OK)
- GET_TAG (custom INS 0xCA): 00 CA 00 00 00 -> response: <tag id bytes> 90 00 (if tag selected) or 90 00 (if no tag selected)
- Unknown INS -> response: 6F 00 (SW_UNKNOWN)

The project now includes `ApduHandler` (pure, testable) and unit tests that validate these behaviors.

## Manifest & Permissions ⚠️

- Manifest shows required features and permission:
  - `<uses-permission android:name="android.permission.NFC" />`
  - `<uses-feature android:name="android.hardware.nfc" android:required="true" />`
  - `<uses-feature android:name="android.hardware.nfc.hce" android:required="true" />`

## Key files & responsibilities (quick map) 📁

| File | Responsibility |
|------|----------------|
| `MainActivity.kt` | NFC foreground dispatch, `onNewIntent`, navigation host
| `NfcToolsApplication.kt` | App init; Room DB provider
| `FirstFragment.kt` | Tag list UI, add/save dialogs, emulate flow
| `NfcTagDatabase.kt` | Room DB singleton
| `NfcTagDao.kt` | DB access (insert, getAllTags)
| `NfcTag.kt` | Room entity
| `NfcTagViewModel.kt` | Exposes Flow of tags and insert API
| `NfcTagListAdapter.kt` | RecyclerView adapter
| `MyHostApduService.kt` | HCE service; responds to APDUs
| `res/xml/apduservice.xml` | AID filter for HCE

## How to run & test 🧪

- Install the app on an NFC-capable Android device (HCE support required).
- To save a physical NFC tag: open the app (FirstFragment visible) and tap a tag — a "Save NFC Tag" dialog appears to add a name.
- To emulate a saved tag: tap a tag in the list, choose **Emulate**, then use an NFC reader/emulator to send APDU commands for the configured AID (`F0010203040506`). `MyHostApduService.processCommandApdu` will return the stored tag ID as bytes.

### Tests added ✅

- `app/src/test/java/com/example/nfc_tools/hce/ApduHandlerTest.kt` — unit tests for `ApduHandler` (SELECT AID, GET_TAG, unknown INS behavior).
- `app/src/test/java/com/example/nfc_tools/util/TagIdValidatorTest.kt` — tests for the tag-id validation logic used before saving/emulating tags.
- Run tests locally with Gradle: `./gradlew test` (or `gradlew test` on Windows).

### Validation & small behavior changes 🔧

- `util/TagIdValidator.kt` enforces the tag-id format (e.g., `_AA_BB_CC`) and is used by `FirstFragment` when saving tags (both from NFC discovery and manual add dialog). Invalid tag IDs are rejected and the user is told to correct them.
- `MyHostApduService` now delegates APDU logic to `ApduHandler` to keep HCE behavior testable and small.

## Notes & potential improvements 💡


---
```mermaid
sequenceDiagram
  participant User
  participant App as App / MainActivity
  participant First as FirstFragment
  participant DB as Room DB
  participant HCE as MyHostApduService
  participant Reader as NFC Reader

  User->>App: Open app
  Reader->>App: NFC tag discovered (foreground dispatch)
  App->>First: showSaveTagDialog(tagId)
  First->>DB: insert(NfcTag)
  User->>First: tap tag -> Emulate
  First->>HCE: set selectedTagId
  Reader->>HCE: send APDU (e.g. SELECT, GET_TAG)
  HCE-->>Reader: tag bytes + SW_OK (90 00)
```

---
If you'd like, I can also add a simple sequence diagram or expand the HCE implementation notes and tests. 🔧
