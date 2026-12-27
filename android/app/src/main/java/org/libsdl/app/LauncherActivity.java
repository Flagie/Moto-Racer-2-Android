package org.libsdl.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Menu awal: pilih disc, bahasa, lalu MAIN. */
public class LauncherActivity extends Activity {
    private static final int PICK = 1;
    private boolean importing, settings;
    private int tab;
    private static final int SAVE_OUT = 2, SAVE_IN = 3, LOG_OUT = 4;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        build();
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    private File discDir() {
        return new File(getFilesDir(), "disc");
    }

    private boolean hasDisc() {
        return new File(discDir(), "game.bin").length() > 0
                && new File(discDir(), "game.cue").exists();
    }

    private String t(String en, String id) {
        return RumbleUi.t(this, en, id);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView text(LinearLayout root, String s, int size, int color) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        root.addView(v);
        return v;
    }

    private void button(LinearLayout root, String s, boolean primary, Runnable action) {
        Button b = new Button(this);
        b.setText(s);
        RumbleUi.slant(b, primary);
        b.setEnabled(!importing);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(300), dp(48));
        p.topMargin = dp(10);
        root.addView(b, p);
    }

    private View checker() {
        return new View(this) {
            private final android.graphics.Paint p = new android.graphics.Paint();
            @Override
            protected void onDraw(android.graphics.Canvas c) {
                int s = Math.max(1, getHeight() / 2);
                for (int y = 0; y < 2; y++)
                    for (int x = 0; x * s < getWidth(); x++) {
                        p.setColor((x + y) % 2 == 0 ? Color.WHITE : Color.BLACK);
                        c.drawRect(x * s, y * s, (x + 1) * s, (y + 1) * s, p);
                    }
            }
        };
    }

    private void show(LinearLayout body) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.rgb(30, 30, 34));
        page.addView(checker(), new LinearLayout.LayoutParams(-1, dp(14)));
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(body);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(page);
    }

    private String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    private Button small(LinearLayout row, String s, boolean on, int width, Runnable action) {
        Button b = new Button(this);
        b.setText(s);
        RumbleUi.slant(b, on);
        b.setOnClickListener(v -> action.run());
        row.addView(b, new LinearLayout.LayoutParams(dp(width), dp(42)));
        return b;
    }

    private LinearLayout row(LinearLayout root, String label) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER);
        TextView v = new TextView(this);
        v.setText(label);
        v.setTextColor(Color.WHITE);
        r.addView(v, new LinearLayout.LayoutParams(dp(170), -2));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        root.addView(r, p);
        return r;
    }

    private void option(LinearLayout root, String label, String key, int def, String... values) {
        android.content.SharedPreferences p = getSharedPreferences("gfx", MODE_PRIVATE);
        int now = p.getInt(key, def);
        LinearLayout r = row(root, label);
        small(r, "‹", false, 56, () -> {
            p.edit().putInt(key, (now + values.length - 1) % values.length).commit();
            build();
        });
        TextView v = new TextView(this);
        v.setText(values[now]);
        v.setTextColor(RumbleUi.ACCENT);
        v.setGravity(Gravity.CENTER);
        r.addView(v, new LinearLayout.LayoutParams(dp(120), -2));
        small(r, "›", false, 56, () -> {
            p.edit().putInt(key, (now + 1) % values.length).commit();
            build();
        });
    }

    private void buildSettings() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(0, dp(8), 0, dp(12));
        LinearLayout tabs = new LinearLayout(this);
        tabs.setGravity(Gravity.CENTER);
        small(tabs, t("‹ Back", "‹ Kembali"), false, 130, () -> { settings = false; build(); });
        String[] names = { t("Display", "Tampilan"), t("Picture", "Gambar"), t("Data", "Data") };
        for (int i = 0; i < names.length; i++) {
            final int n = i;
            small(tabs, names[i], tab == i, 130, () -> { tab = n; build(); });
        }
        root.addView(tabs);
        String off = t("Off", "Mati"), on = t("On", "Nyala");
        if (tab == 0) {
            option(root, t("Internal resolution", "Resolusi internal"), "res", 0, "1x", "2x", "3x", "4x");
            option(root, "Widescreen 16:9", "wide", 1, off, on);
            option(root, t("Smooth scaling", "Gambar halus"), "smooth", 1, off, on);
        } else if (tab == 1) {
            option(root, t("Texture filter", "Filter tekstur"), "filter", 0, off, "1", "2");
            option(root, "Anti-aliasing", "aa", 0, off, "2x", "4x");
            option(root, "PGXP", "pgxp", 0, off, on);
            option(root, "True color", "color", 0, off, on);
            option(root, "Dithering", "dither", 1, off, on);
        } else {
            LinearLayout r = row(root, t("Save game", "Save game"));
            small(r, t("Export", "Ekspor"), false, 130, () -> create(SAVE_OUT, "memcard1.mcd"));
            small(r, t("Import", "Impor"), false, 130, this::confirmImport);
            small(row(root, "Debug log"), t("Save", "Simpan"), false, 130, () -> create(LOG_OUT, "nrengine.log"));
        }
        show(root);
    }

    private void create(int request, String name) {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/octet-stream");
        i.putExtra(Intent.EXTRA_TITLE, name);
        startActivityForResult(i, request);
    }

    private void confirmImport() {
        new android.app.AlertDialog.Builder(this)
                .setMessage(t("Import a save? The current save is replaced.", "Impor save? Save sekarang akan diganti."))
                .setPositiveButton(t("Import", "Impor"), (d, w) -> {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    startActivityForResult(i, SAVE_IN);
                })
                .setNegativeButton(t("Cancel", "Batal"), null)
                .show();
    }

    private static File find(File dir, String name) {
        File[] list = dir.listFiles();
        if (list == null) return null;
        for (File f : list) {
            File hit = f.isDirectory() ? find(f, name) : f.getName().equals(name) ? f : null;
            if (hit != null) return hit;
        }
        return null;
    }

    private void transfer(int request, Uri uri) {
        File f = find(getFilesDir(), request == LOG_OUT ? "nrengine.log" : "memcard1.mcd");
        if (f == null) {
            toast(t("No file yet. Play once first.", "Belum ada file. Main dulu sekali."));
            return;
        }
        try {
            if (request == SAVE_IN) {
                byte[] card = new byte[131072];
                try (java.io.DataInputStream in = new java.io.DataInputStream(getContentResolver().openInputStream(uri))) {
                    in.readFully(card);
                    if (in.read() != -1 || card[0] != 'M' || card[1] != 'C') throw new java.io.IOException();
                }
                try (OutputStream out = new FileOutputStream(f)) {
                    out.write(card);
                }
            } else {
                try (InputStream in = new java.io.FileInputStream(f);
                     OutputStream out = getContentResolver().openOutputStream(uri)) {
                    byte[] buf = new byte[65536];
                    for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                }
            }
            toast(t("Done.", "Selesai."));
        } catch (Exception e) {
            toast(t("Failed.", "Gagal."));
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onBackPressed() {
        if (settings) { settings = false; build(); } else super.onBackPressed();
    }

    private void build() {
        if (settings) { buildSettings(); return; }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(30, 30, 34));
        text(root, "NASCAR RUMBLE", 34, RumbleUi.ACCENT)
                .setTypeface(Typeface.DEFAULT, Typeface.BOLD_ITALIC);
        text(root, t("Mod by Flagie", "Mod oleh Flagie"), 14, Color.LTGRAY);
        text(root, importing ? t("Importing disc image…", "Mengimpor disc image…")
                : hasDisc() ? t("Disc image ready", "Disc image dimuat")
                : t("No disc image yet (.bin, SLUS-01068)", "Belum ada disc image (.bin, SLUS-01068)"),
                14, Color.WHITE);
        if (hasDisc()) button(root, t("Play", "Main"), true,
                () -> startActivity(new Intent(this, GameActivity.class)));
        button(root, hasDisc() ? t("Replace disc", "Ganti disc") : t("Select disc", "Pilih disc"),
                !hasDisc(), this::pick);
        button(root, t("Settings", "Pengaturan"), false, () -> { settings = true; build(); });
        button(root, t("Language: English", "Bahasa: Indonesia"), false, () -> {
            RumbleUi.setIndonesian(this, !RumbleUi.indonesian(this));
            build();
        });
        text(root, t("Version ", "Versi ") + version(), 12, Color.GRAY);
        show(root);
    }

    private void pick() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, PICK);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null) return;
        if (request != PICK) { transfer(request, data.getData()); return; }
        final Uri uri = data.getData();
        importing = true;
        build();
        new Thread(() -> {
            final boolean ok = copy(uri);
            runOnUiThread(() -> {
                importing = false;
                build();
                if (!ok) Toast.makeText(this, t("Not a valid raw .bin image", "Bukan file .bin yang valid"),
                        Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    private boolean copy(Uri uri) {
        File dir = discDir(), tmp = new File(dir, "game.tmp");
        dir.mkdirs();
        try {
            long total = 0;
            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[1 << 20];
                for (int n; (n = in.read(buf)) > 0; total += n) out.write(buf, 0, n);
            }
            // sektor mentah PS1 selalu kelipatan 2352 byte
            if (total == 0 || total % 2352 != 0 || !tmp.renameTo(new File(dir, "game.bin"))) return false;
            try (OutputStream cue = new FileOutputStream(new File(dir, "game.cue"))) {
                cue.write("FILE \"game.bin\" BINARY\n  TRACK 01 MODE2/2352\n    INDEX 01 00:00:00\n"
                        .getBytes(StandardCharsets.US_ASCII));
            }
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            tmp.delete();
        }
    }
}
