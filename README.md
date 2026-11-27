# Mi_Max XP Player

An Android x86 virtual-machine player project targeting Windows XP 32-bit guests on ARM32 and ARM64 Android devices.

## Current status — early foundation

This repository now contains an initial Android application shell and a GitHub Actions debug-APK build workflow. The current app can select a local ISO through Android's Storage Access Framework and persist access to that document.

**Important:** QEMU system emulation is not integrated yet. The native bridge intentionally reports the engine as unavailable, and the Start button explains this. This is not yet a working Windows emulator and must not be presented as one.

## Planned implementation

- Real QEMU i386 system emulation using TCG (software emulation).
- Windows XP 32-bit ISO boot and installation.
- Persistent virtual hard disk and VM configuration.
- Touch mouse, scrolling, external keyboard/mouse, and movable on-screen special-key panel.
- Display scaling, full screen, and VM resource settings.
- Consistent full, incremental, verified, and exportable backups; restore with integrity checks.
- ARM32 (armeabi-v7a) and ARM64 (arm64-v8a) Android builds.

## Build

GitHub Actions builds the Android debug APK for ARM32 and ARM64 on pushes to `main` and manual workflow dispatch. Download the artifact named `Mi_Max-XP-Player-debug` from the Actions run.

## Requirements and limitations

- Android 8.0+ (API 26+).
- Windows XP x86 ISO must be supplied by the user; this project does not distribute Windows installation media.
- x86-on-ARM software emulation can be slow, especially on low-memory ARM32 devices.
- Backups must be made from a safely stopped VM or a consistent QEMU snapshot; copying a live disk image blindly can produce an unusable backup.

## Package

`com.mimax.xpplayer`
