# NullKey

A minimal, always-white glassmorphism Android keyboard (`InputMethodService`) built as an offline-only, privacy-first replacement for Gboard.

## Core Principles

- **Zero History & Zero Learning**: No personalized word learning, no autocorrect dictionaries, no n-gram caches, and no typing logs.
- **Strictly Offline**: Declares **zero Android permissions** (no `INTERNET` permission, no network calls, no telemetry, no clipboard snooping, `android:allowBackup="false"`).
- **Always-White Frosted Glassmorphism UI**: Crisp light frosted surfaces across both the system keyboard and the companion configuration app.
- **System-Wide Gboard Replacement**: Registers a full `InputMethodService` (`NullKeyImeService`) for all Android apps.

## Keyboard Features

### Normal Mode vs. Flex Mode
- **Normal Mode (Default)**: Clean, minimal 4-row QWERTY keyboard with `?123` / `=\\<` symbol layers and an optional dedicated number row.
- **Flex Mode**: Toggle `FLEX` directly from the keyboard header (or in Settings) to expand the advanced control bar:
  - `ESC`, `TAB`, `CTRL`, `ALT`, `SHFT`, `FN`, and `← ↓ ↑ →` arrow keys
  - Pressing `FN` opens the full **Function & Navigation Layer**: `F1`–`F12`, `ESC`, `TAB`, `HOME`, `END`, `PGUP`, `PGDN`, `INS`, and `FWD DEL`

### Multi-Action Modifier Toggle (`Ctrl`, `Alt`, `Shift`)
- **Multi-Action Toggle Mode (`MULTI ON`)**: Tap `CTRL`, `ALT`, or `SHIFT` once to keep it toggled on across multiple consecutive actions (e.g., `Ctrl+A`, `Ctrl+C`, `Ctrl+V`, `Shift+Arrow` selection, `Alt+Tab`), then tap again to turn it off.
- **1-Shot Mode (`1-SHOT`)**: Tap once to latch for a single key press, or long-press (or double-tap `Shift`) to lock.
- Dispatches real Android `KeyEvent`s with `META_CTRL_ON`, `META_ALT_ON`, and `META_SHIFT_ON` so terminals, code editors, and standard text fields work natively.

## Setup on Android

1. Install and open **NullKey**.
2. Tap **1. Enable** to enable **NullKey (Offline)** in Android *Language & Input* settings.
3. Tap **2. Select** to switch your active system keyboard from Gboard to **NullKey**.

## Building

### Local Build
Ensure `debug.keystore` exists (decode `debug.keystore.base64` if needed) and run:

```bash
gradle assembleDebug
gradle testDebugUnitTest --tests com.example.KeyboardControllerTest
```

### GitHub Actions
The workflow at `.github/workflows/build.yml` runs automatically on push, pull requests, and manual `workflow_dispatch`, builds the debug APK, runs unit tests, and uploads `NullKey-debug-apk` as a build artifact.
