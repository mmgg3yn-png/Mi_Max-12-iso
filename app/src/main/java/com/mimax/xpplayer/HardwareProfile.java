package com.mimax.xpplayer;

import android.app.ActivityManager;
import android.content.Context;
import android.os.StatFs;
import android.os.Build;

import java.io.File;
import java.util.Locale;

/** Conservative first-boot profile for an x86 Windows XP guest on low-memory ARM phones. */
public final class HardwareProfile {
    public final long totalRamMb;
    public final long availableRamMb;
    public final long freeStorageMb;
    public final int guestRamMb;
    public final int guestCpus;
    public final int guestWidth;
    public final int guestHeight;
    public final boolean storageWarning;
    public final String abi;

    private HardwareProfile(long total, long available, long free, int guestRam,
                             int cpus, int width, int height, String abi) {
        this.totalRamMb = total;
        this.availableRamMb = available;
        this.freeStorageMb = free;
        this.guestRamMb = guestRam;
        this.guestCpus = cpus;
        this.guestWidth = width;
        this.guestHeight = height;
        this.storageWarning = free < 2048;
        this.abi = abi;
    }

    public static HardwareProfile detect(Context context) {
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager != null) manager.getMemoryInfo(memory);

        long total = Math.max(512L, memory.totalMem / (1024L * 1024L));
        long available = Math.max(0L, memory.availMem / (1024L * 1024L));

        // Keep memory for Android Go, the launcher, graphics and the emulator itself.
        int guestRam;
        if (total < 1400 || available < 450) guestRam = 128;
        else if (total < 2200 || available < 700) guestRam = 192;
        else guestRam = 256;
        guestRam = Math.min(guestRam, (int) Math.max(128L, total / 5L));

        StatFs stats = new StatFs(context.getFilesDir().getAbsolutePath());
        long free = (stats.getAvailableBytes()) / (1024L * 1024L);

        String abi = "unknown";
        if (Build.VERSION.SDK_INT >= 21 && Build.SUPPORTED_ABIS.length > 0) {
            abi = Build.SUPPORTED_ABIS[0];
        }

        // Bochs is a single guest CPU software emulator; more guest cores do not
        // make this ARM32 device faster and can increase overhead.
        return new HardwareProfile(total, available, free, guestRam, 1, 640, 480, abi);
    }

    public String summary() {
        return String.format(Locale.US,
                "Host: %s • RAM: %d MB total / %d MB available\n" +
                "Guest: Windows XP x86 • %d MB RAM • %d CPU • %d×%d\n" +
                "App storage free: %d MB",
                abi, totalRamMb, availableRamMb, guestRamMb, guestCpus,
                guestWidth, guestHeight, freeStorageMb);
    }
}
