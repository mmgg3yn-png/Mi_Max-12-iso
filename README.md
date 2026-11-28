# Mi_Max Virtual Engine

Android x86 PC emulator for booting ISO images on Android ARM devices.

## Engine

- Emulator: Bochs Android port (IA-32/x86).
- Host ABI: ARM32 (armeabi-v7a).
- Guest: x86 32-bit PC operating systems.
- Firmware: Bochs BIOS and VGA BIOS supplied by the upstream engine.
- Storage: virtual disk images configured as IDE disks.
- No device root, bootloader unlock, or changes to Android partitions.
- No QEMU.

## Build

GitHub Actions builds the ARM32 APK from the pinned Bochs Android source and the SDL Android port.

1. Open the Actions tab.
2. Run **Build Mi_Max Virtual Engine (Bochs ARM32)**, or push a commit to `main`.
3. Download the APK from the workflow artifact.

## Important compatibility limits

This is an x86 PC emulator, not an Android GSI installer. An ISO must contain an x86-compatible bootable operating system. ARM-only Android GSIs and phone firmware images are not bootable in this PC emulator.

Bochs uses software CPU emulation. Performance depends heavily on the phone and guest OS; modern desktop systems may be extremely slow or unusable on low-memory ARM32 devices. The build workflow verifies the APK and ARM32 native library packaging; it does not prove that every ISO boots on every phone.

## Upstream and license

The emulator is based on the Android port of [Bochs](https://github.com/lubomyr/bochs) and the [SDL Android port](https://github.com/pelya/commandergenius). Bochs is distributed under LGPL-2.1. Upstream source and license notices are retained in the build inputs.
