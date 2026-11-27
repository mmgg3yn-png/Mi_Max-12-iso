package com.mimax.xpplayer;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_ISO = 41;
    private static final String PREFS = "vm_state";
    private TextView isoStatus, engineStatus;
    private Uri selectedIso;
    private boolean keyboardVisible = true;
    private LinearLayout keyboardPanel;

    static { System.loadLibrary("mimax_vm_bridge"); }
    private static native boolean nativeIsQemuReady();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String saved = prefs.getString("iso_uri", null);
        if (saved != null) {
            try { selectedIso = Uri.parse(saved); getContentResolver().takePersistableUriPermission(selectedIso, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
            catch (Exception ignored) { selectedIso = null; }
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 18, 24, 18);
        root.setBackgroundColor(0xFF101319);

        TextView title = text("Mi_Max XP Player", 27, 0xFFFFFFFF);
        root.addView(title);
        root.addView(text("Windows XP x86 virtual machine", 14, 0xFFB8C2D2));

        engineStatus = text(nativeIsQemuReady() ? "QEMU engine: ready" : "QEMU engine: not integrated yet", 15, nativeIsQemuReady() ? 0xFF70D6A0 : 0xFFFFC66D);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.topMargin = 22; root.addView(engineStatus, sp);

        isoStatus = text(selectedIso == null ? "No Windows XP ISO selected" : "Selected ISO: " + selectedIso.getLastPathSegment(), 14, 0xFFFFFFFF);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2); ip.topMargin = 16; root.addView(isoStatus, ip);
        Button choose = button("Choose Windows XP ISO");
        choose.setOnClickListener(v -> chooseIso()); root.addView(choose);

        Button start = button("Start Windows XP");
        start.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("QEMU engine unavailable")
                .setMessage("The ISO can be selected and remembered, but Windows cannot boot until the real QEMU system-emulation backend is integrated and tested. This build will not pretend to start Windows.")
                .setPositiveButton("OK", null).show());
        root.addView(start);

        Button backup = button("Backup & Restore");
        backup.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Backup Center")
                .setMessage("Full VM backup and restore are planned for the persistent virtual disk and VM configuration. They become active after the virtual disk engine is integrated.")
                .setPositiveButton("OK", null).show()); root.addView(backup);

        TextView display = text("VM display area\n\nThe virtual screen will appear here when QEMU is integrated.", 16, 0xFF9AA7B8);
        display.setGravity(Gravity.CENTER); display.setBackgroundColor(0xFF080A0E);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, 0, 1f); dp.topMargin = 18; dp.bottomMargin = 12; root.addView(display, dp);

        LinearLayout bar = new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL); bar.setGravity(Gravity.CENTER_VERTICAL);
        Button toggle = button("Hide keys"); toggle.setOnClickListener(v -> { keyboardVisible = !keyboardVisible; keyboardPanel.setVisibility(keyboardVisible ? View.VISIBLE : View.GONE); toggle.setText(keyboardVisible ? "Hide keys" : "Show keys"); });
        bar.addView(toggle); root.addView(bar);
        keyboardPanel = new LinearLayout(this); keyboardPanel.setOrientation(LinearLayout.HORIZONTAL); keyboardPanel.setGravity(Gravity.CENTER_VERTICAL);
        String[] keys = {"Esc", "Tab", "Ctrl", "Alt", "Shift", "Win", "←", "↑", "↓", "→", "Enter", "⌫"};
        for (String key : keys) { Button b = new Button(this); b.setText(key); b.setTextSize(10); keyboardPanel.addView(b, new LinearLayout.LayoutParams(0, 48, 1)); b.setOnClickListener(v -> Toast.makeText(this, "Keyboard input becomes active with the QEMU backend", Toast.LENGTH_SHORT).show()); }
        root.addView(keyboardPanel);
        ScrollView scroll = new ScrollView(this); scroll.addView(root); setContentView(scroll);
    }

    private void chooseIso() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("application/octet-stream");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i, PICK_ISO);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_ISO && result == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                selectedIso = uri; getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("iso_uri", uri.toString()).apply();
                isoStatus.setText("Selected ISO: " + uri.getLastPathSegment());
            } catch (Exception e) { Toast.makeText(this, "Could not keep ISO access: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
        }
    }
    private TextView text(String value, int size, int color) { TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t; }
    private Button button(String value) { Button b = new Button(this); b.setText(value); return b; }
}
