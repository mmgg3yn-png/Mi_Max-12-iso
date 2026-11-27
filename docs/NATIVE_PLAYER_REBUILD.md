# Mi_Max XP Player — Native player rebuild

## Goal
Build a native Android application that boots user-supplied x86 Windows XP ISO images on ARM32 Android devices. The app must not be a rebranded Limbo UI. It will have its own touch-first interface and a separately integrated emulation engine.

## Target device constraints
- Android 14 Go
- ARM32 userspace: `armeabi-v7a`
- Approximately 1.8 GiB physical RAM; Android and background services need a reserve
- No root, no bootloader unlock, no KVM assumption
- Guest: 32-bit x86 PC (i386/i686), Windows XP
- Engine mode: QEMU TCG software emulation

## Architecture
1. **Android app (Java/Kotlin):** ISO picker through Storage Access Framework, VM profile, lifecycle, settings, logs, backup UI.
2. **Native engine (C/C++):** QEMU system emulation built specifically for Android `armeabi-v7a`, TCG only. No KVM.
3. **Display/input bridge:** A dedicated Android rendering surface and input bridge. Touch gestures map to relative/absolute pointer events; hardware keyboard and a floating soft-key panel map to PC key events.
4. **Storage:** Persistent qcow2/raw virtual disk in app-private storage, with import/export through SAF. Never copy an actively written disk for a backup.
5. **Resource policy:** Conservative default guest RAM (initial test profile 256 MiB; allow adjustment only after device testing), one guest CPU, and explicit low-memory warnings.

## Required implementation sequence
- [ ] Remove the old Limbo-based build path from the product release workflow.
- [ ] Build and inspect an ARM32 QEMU system binary/library with the i386 PC machine and TCG enabled.
- [ ] Run an engine smoke test on Android: start, report version/target, create a tiny disk, and exit cleanly.
- [ ] Implement a real VM session lifecycle and connect QEMU to the app process.
- [ ] Implement video output and verify frames reach the Android display.
- [ ] Implement touch mouse, floating keyboard, and external input.
- [ ] Implement ISO boot and persistent virtual disk.
- [ ] Add pause/resume/shutdown, logs, settings, backup/restore.
- [ ] Test on the target ARM32 Android 14 Go device before publishing an APK.

## Acceptance gates
A successful Gradle build is not proof of a working emulator. A release candidate is not accepted until:
- APK contains the expected `lib/armeabi-v7a` native engine.
- Native smoke test passes on an ARM32 Android device.
- ISO is opened through a persisted SAF permission.
- QEMU actually enters guest execution (not a placeholder screen).
- Display and input are connected to the running guest.
- Windows XP setup reaches its first installer screen on the target device.

## Honest limitations
x86-on-ARM TCG is software emulation and may be slow. A lightweight guest helps, but does not remove the CPU and memory cost of emulation. The application must detect/report low-memory conditions rather than claim compatibility without a device test.

## Licensing
Keep QEMU and all bundled dependency license notices. Do not copy Limbo's application UI or rebrand its APK. Any dependency or source integration must retain its required notices and license terms.
