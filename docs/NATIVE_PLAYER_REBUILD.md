# Mi_Max XP Player — Bochs ARM32 rebuild

## Product goal
A touch-first Android application with Mi_Max branding that boots a user-selected Windows XP 32-bit ISO in an emulated x86 PC. No Windows ISO is bundled.

## Target device profile
- Android 14 Go
- ARM32 userspace (armeabi-v7a)
- Roughly 1.8 GiB physical RAM, with Android services requiring a reserve
- No root, no bootloader unlock, no KVM
- Guest: 32-bit x86 Windows XP
- Engine: Bochs 2.6.11 Android port, using software CPU emulation and SDL 1.2

## Engine source and integration
- Android Bochs port: https://github.com/lubomyr/bochs
- SDL Android runtime: https://github.com/pelya/commandergenius (sdl_android branch)
- The engine build uses Bochs AndroidBuild.sh and the SDL Android packaging scripts.
- Keep the original LGPL-2.1 and SDL license notices, source availability and attribution obligations.
- Do not copy the third-party app branding or claim its code as original Mi_Max work.

## Current work in this branch
- HardwareProfile.java detects host ABI, total/available RAM and app-private free storage.
- It selects a conservative first-boot profile: one guest CPU, 640x480 display, and 128/192/256 MiB guest RAM based on available host memory.
- The ARM32 workflow fetches pinned Bochs source and the SDL Android runtime, configures an ARM32-only package, and attempts to build the actual Bochs native engine and Android runtime.
- This workflow is an engine integration/build baseline. It is not yet the final custom Mi_Max user interface and does not yet prove Windows XP boots on the target phone.

## Required implementation still outstanding
- [ ] Verify the Bochs/SDL ARM32 workflow builds successfully.
- [ ] Port the verified native runtime into the dedicated Mi_Max application module, preserving licenses.
- [ ] Replace the original complex configuration UI with a purpose-built Mi_Max start screen.
- [ ] Connect the ISO picker to a Bochs configuration file using app-private copies or valid SAF-backed file access.
- [ ] Create and manage a persistent virtual disk; do not overwrite an existing disk on failed setup.
- [ ] Connect start, pause, resume, graceful shutdown and logs to the emulator lifecycle.
- [ ] Add touch-to-mouse, long-press right click, scroll, floating keyboard and hardware keyboard support.
- [ ] Add safe backup/export/restore while the VM is stopped.
- [ ] Test installation, startup, ISO boot and Windows XP setup on the actual ARM32 Android 14 Go phone.

## Initial automatic profile policy
The profile is deliberately conservative and is not a performance guarantee:
- 128 MiB guest RAM when host memory is constrained.
- 192 MiB for moderate available memory.
- 256 MiB when the host has more headroom.
- One guest CPU. Bochs is a software emulator; assigning extra guest CPUs is not assumed to improve performance.
- 640x480 initial display.
- Disk capacity must be chosen only after checking real free storage. The app must not silently allocate a large image on a nearly full phone.

## Acceptance criteria
A successful Gradle build alone is not acceptance. The app is considered usable only after it:
1. installs and opens on the user's ARM32 device without crashing;
2. loads the Bochs engine and initializes SDL;
3. opens the selected ISO and begins guest execution;
4. displays the guest screen and accepts touch/keyboard input;
5. reaches the Windows XP installer screen on the target phone.

## Performance and compatibility
Bochs interprets x86 instructions in software. Windows XP is lighter than newer Windows versions, but performance may still be slow on an entry-level ARM32 phone. The app must show honest low-memory and storage warnings and must not promise compatibility before device testing.
