package com.mimax.xpplayer;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.database.Cursor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;

/**
 * Streams a user-selected ISO into app-private storage without loading it into RAM.
 * The temporary file is renamed only after a complete copy, so an interrupted import
 * never replaces a previously imported image.
 */
public final class IsoStore {
    public interface Progress {
        void onProgress(long copiedBytes, long totalBytes);
    }

    private static final int BUFFER_SIZE = 1024 * 1024;
    private IsoStore() {}

    public static String displayName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) return cursor.getString(column);
            }
        } catch (Exception ignored) { }
        String segment = uri.getLastPathSegment();
        return segment == null ? "windows-xp.iso" : segment;
    }

    public static File importIso(Context context, Uri uri, Progress progress) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        String name = displayName(context, uri);
        if (!name.toLowerCase(java.util.Locale.ROOT).endsWith(".iso")) {
            throw new IOException("الملف المحدد ليس ISO");
        }

        long total = -1;
        try (ParcelFileDescriptor pfd = resolver.openFileDescriptor(uri, "r")) {
            if (pfd != null) total = pfd.getStatSize();
        }
        File dir = new File(context.getFilesDir(), "virtual-machine");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("تعذر إنشاء مجلد الجهاز الافتراضي");
        File target = new File(dir, "windows-xp.iso");
        File temp = new File(dir, "windows-xp.iso.importing");

        long usable = dir.getUsableSpace();
        if (total > 0 && usable > 0 && total > usable - (16L * 1024L * 1024L)) {
            throw new IOException("المساحة الداخلية غير كافية لنسخ ملف ISO");
        }

        long copied = 0;
        byte[] buffer = new byte[BUFFER_SIZE];
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) throw new IOException("تعذر فتح ملف ISO");
            try (FileOutputStream out = new FileOutputStream(temp, false)) {
                int count;
                while ((count = in.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
                    copied += count;
                    if (progress != null) progress.onProgress(copied, total);
                }
                out.getFD().sync();
            }
            if (total >= 0 && copied != total) {
                throw new IOException("حجم الملف المنسوخ لا يطابق حجم المصدر");
            }
            File backup = new File(dir, "windows-xp.iso.previous");
            if (backup.exists() && !backup.delete()) {
                throw new IOException("تعذر تنظيف النسخة الاحتياطية المؤقتة");
            }
            boolean hadTarget = target.exists();
            if (hadTarget && !target.renameTo(backup)) {
                throw new IOException("تعذر حفظ نسخة ISO السابقة");
            }
            if (!temp.renameTo(target)) {
                if (hadTarget) backup.renameTo(target);
                throw new IOException("تعذر إنهاء استيراد ملف ISO");
            }
            if (backup.exists()) backup.delete();
            return target;
        } catch (IOException e) {
            // Keep any previous complete ISO intact.
            // If the final rename failed after target deletion, the temp remains for recovery.
            throw e;
        } finally {
            if (temp.exists() && temp.length() == 0) temp.delete();
        }
    }
}
