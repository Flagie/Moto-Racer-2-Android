package org.libsdl.app;

import android.view.InputDevice;
import android.view.KeyEvent;

/** Game berjalan di proses sendiri; tombol Back memunculkan popup keluar. */
public class GameActivity extends SDLActivity {
    private android.app.Dialog exitDialog;

    /** Pilihan di Settings dikirim ke SDL_main sebagai argumen. */
    @Override
    protected String[] getArguments() {
        android.content.SharedPreferences p = getSharedPreferences("gfx", MODE_PRIVATE);
        java.util.List<String> a = new java.util.ArrayList<>();
        if (p.getInt("wide", 1) == 1) a.add("--widescreen");
        a.add("--internal-res");
        a.add(String.valueOf(p.getInt("res", 0) + 1));
        a.add("--filter");
        a.add(String.valueOf(p.getInt("filter", 0)));
        if (p.getInt("aa", 0) > 0) { a.add("--aa"); a.add(p.getInt("aa", 0) == 1 ? "2" : "4"); }
        if (p.getInt("pgxp", 0) == 1) a.add("--pgxp");
        if (p.getInt("color", 0) == 1) a.add("--true-color");
        if (p.getInt("dither", 1) == 0) a.add("--no-dither");
        if (p.getInt("smooth", 1) == 0) a.add("--sharp");
        return a.toArray(new String[0]);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        boolean pad = (e.getSource() & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD;
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK && !pad) {
            if (e.getAction() == KeyEvent.ACTION_UP
                    && (exitDialog == null || !exitDialog.isShowing())) {
                exitDialog = RumbleExitDialog.create(this, this::finish);
                exitDialog.show();
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        System.exit(0); // proses :game dimulai bersih setiap kali MAIN
    }
}
