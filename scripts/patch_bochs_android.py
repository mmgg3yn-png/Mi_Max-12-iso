from pathlib import Path
import re

root = Path("../bochs/build/android/BochsLauncher/app/src/main")
storage = root / "java/net/sourceforge/bochs/StorageTabFragment.java"
s = storage.read_text()
start = s.index("    @RequiresApi(api = Build.VERSION_CODES.KITKAT)\n    private String getRealPathByUri(Uri uri) {")
end = s.index("    @Override\n    @RequiresApi(api = Build.VERSION_CODES.KITKAT)\n    public void onActivityResult", start)
replacement = """    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private String getRealPathByUri(Uri uri) {
        if (uri == null || getActivity() == null) return null;
        String name = "selected-image";
        android.database.Cursor cursor = null;
        try {
            cursor = getActivity().getContentResolver().query(uri,
                    new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                if (index >= 0) name = cursor.getString(index);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        name = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (name.length() == 0) name = "selected-image";
        File dir = new File(getActivity().getFilesDir(), "vm-media");
        if (!dir.exists() && !dir.mkdirs()) return null;
        File target = new File(dir, name);
        File temp = new File(dir, name + ".copying");
        try (java.io.InputStream in = getActivity().getContentResolver().openInputStream(uri);
             java.io.OutputStream out = new java.io.FileOutputStream(temp)) {
            if (in == null) return null;
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            out.flush();
            if (target.exists() && !target.delete()) return null;
            if (!temp.renameTo(target)) return null;
            return target.getAbsolutePath();
        } catch (Exception e) {
            temp.delete();
            Log.e("BOCHS", "Could not import selected file", e);
            return null;
        }
    }

"""
s = s[:start] + replacement + s[end:]
s = s.replace('            String filename = filepath.substring(filepath.lastIndexOf("/") + 1);',
              '            if (filepath == null) { android.widget.Toast.makeText(getActivity(), "تعذر نسخ الملف إلى مساحة التطبيق", android.widget.Toast.LENGTH_LONG).show(); return; }\n            String filename = filepath.substring(filepath.lastIndexOf("/") + 1);')
s = s.replace('.setAction(Intent.ACTION_GET_CONTENT);',
              '.setAction(Intent.ACTION_OPEN_DOCUMENT)\n                    .addCategory(Intent.CATEGORY_OPENABLE)\n                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);')
storage.write_text(s)

main = root / "java/net/sourceforge/bochs/MainActivity.java"
m = main.read_text()
m = m.replace('''        if (!Config.configLoaded)
            Config.setDefaulValues();''', '''        if (!Config.configLoaded) {
            Config.setDefaulValues();
            android.app.ActivityManager.MemoryInfo info = new android.app.ActivityManager.MemoryInfo();
            android.app.ActivityManager am = (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (am != null) am.getMemoryInfo(info);
            long availableMb = info.availMem / (1024L * 1024L);
            long totalMb = info.totalMem / (1024L * 1024L);
            // Conservative Windows XP profile for low-memory Android Go phones.
            Config.megs = (availableMb < 450 || totalMb < 1400) ? 128 :
                    ((availableMb < 700 || totalMb < 2200) ? 192 : 256);
            Config.vgaUpdateFreq = 10;
            Config.useSb16 = false;
            Config.useEs1370 = false;
            Config.useVoodoo = false;
        }''')
m = m.replace('''        ImageView downloadBtn = (ImageView) findViewById(R.id.download);
        downloadBtn.setOnClickListener(this);''', '''        ImageView downloadBtn = (ImageView) findViewById(R.id.download);
        if (downloadBtn != null) downloadBtn.setVisibility(View.GONE);''')
main.write_text(m)

strings = root / "res/values/strings.xml"
t = strings.read_text()
t = t.replace('<string name="app_name">Bochs</string>', '<string name="app_name">Mi_Max XP Player</string>')
t = t.replace('<string name="storage">Storage</string>', '<string name="storage">ملفات النظام</string>')
t = t.replace('<string name="hardware">Hardware</string>', '<string name="hardware">المواصفات</string>')
t = t.replace('<string name="misc">Misc</string>', '<string name="misc">إعدادات</string>')
strings.write_text(t)

gradle = Path("../bochs/build/android/BochsLauncher/app/build.gradle")
g = gradle.read_text().replace('targetSdkVersion 28', 'targetSdkVersion 28')
gradle.write_text(g)
print("Patched SAF import, conservative automatic guest RAM, and Arabic Mi_Max labels.")

layout = root / "res/layout/main.xml"
xml = layout.read_text()
needle = '''    <LinearLayout
        android:id="@+id/container"'''
if needle not in xml:
    raise SystemExit("Main layout insertion point missing")
xml = xml.replace(needle, needle, 1)
viewpager = '''        <android.support.v4.view.ViewPager
            android:id="@+id/viewpager"'''
banner = '''        <TextView
            android:id="@+id/smart_profile"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_margin="10dp"
            android:padding="12dp"
            android:background="#20252D"
            android:textColor="#FFFFFF"
            android:textSize="13sp"
            android:text="Mi_Max Smart PC: preparing device profile..."
            />
'''
if viewpager not in xml:
    raise SystemExit("ViewPager insertion point missing")
xml = xml.replace(viewpager, banner + viewpager, 1)
layout.write_text(xml)

needle = '''        setContentView(R.layout.main);

        appPath ='''
replacement = '''        setContentView(R.layout.main);
        android.widget.TextView smartProfile = findViewById(R.id.smart_profile);
        if (smartProfile != null) {
            android.app.ActivityManager.MemoryInfo profileInfo = new android.app.ActivityManager.MemoryInfo();
            android.app.ActivityManager profileManager = (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (profileManager != null) profileManager.getMemoryInfo(profileInfo);
            long totalProfileMb = profileInfo.totalMem / (1024L * 1024L);
            long availableProfileMb = profileInfo.availMem / (1024L * 1024L);
            int guestProfileMb = (availableProfileMb < 450 || totalProfileMb < 1400) ? 128 :
                    ((availableProfileMb < 700 || totalProfileMb < 2200) ? 192 : 256);
            smartProfile.setText("Mi_Max Smart PC  •  Windows XP x86\\n" +
                    "Host RAM: " + totalProfileMb + " MB  |  Available: " + availableProfileMb + " MB\\n" +
                    "Automatic profile: " + guestProfileMb + " MB guest RAM  •  1 CPU  •  VGA");
        }

        appPath ='''
if needle not in m:
    raise SystemExit("MainActivity profile insertion point missing")
m = m.replace(needle, replacement, 1)
main.write_text(m)
print("Added Smart PC profile banner to the Mi_Max main screen.")
