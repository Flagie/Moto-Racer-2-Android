package org.libsdl.app;

import android.view.InputDevice;
import android.view.KeyEvent;

/** Game berjalan di proses sendiri; tombol Back memunculkan popup keluar. */
public class GameActivity extends SDLActivity {
    private android.app.Dialog exitDialog;

    static native void nativeTouchInput(int mask, int stickX, int stickY);

    private RumbleTouchOverlay touch;
    private final android.os.Handler poll = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable watchPad = new Runnable() {
        @Override
        public void run() {
            boolean pad = false;
            for (int id : InputDevice.getDeviceIds()) {
                InputDevice d = InputDevice.getDevice(id);
                pad |= d != null && !d.isVirtual()
                        && (d.getSources() & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD;
            }
            touch.setMenuOnly(pad); // ada gamepad: tombol sentuh disembunyikan
            poll.postDelayed(this, 1500);
        }
    };

    @Override
    protected void onCreate(android.os.Bundle state) {
        super.onCreate(state);
        android.view.WindowManager.LayoutParams lp = getWindow().getAttributes(); // isi area notch
        lp.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        getWindow().setAttributes(lp);
        if (android.os.Build.VERSION.SDK_INT >= 24) getWindow().setSustainedPerformanceMode(true);
        // sembunyikan bar sistem langsung, jangan tunggu SDL (mencegah layar melar belakangan)
        getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        touch = new RumbleTouchOverlay(this);
        addContentView(touch, new android.view.ViewGroup.LayoutParams(-1, -1));
        poll.post(watchPad);
    }

    /** Pilihan di Settings dikirim ke SDL_main sebagai argumen. */
    @Override
    protected String[] getArguments() {
        android.content.SharedPreferences p = getSharedPreferences("gfx", MODE_PRIVATE);
        java.util.List<String> a = new java.util.ArrayList<>();
        int aspect = p.getInt("aspect", 2); // 0 = 4:3, 1 = 16:9, 2 = 20:9, 3 = 21:9
        if (aspect > 0) {
            a.add("--widescreen");
            a.add("--wide-aspect");
            a.add(new String[] { "16", "20", "21" }[aspect - 1]);
        }
        if (p.getInt("stretch", 0) == 1) a.add("--stretch");
        a.add("--internal-res");
        a.add(String.valueOf(p.getInt("res", 0) + 1));
        a.add("--filter");
        a.add(String.valueOf(p.getInt("filter", 0)));
        if (p.getInt("aa", 0) > 0) { a.add("--aa"); a.add(p.getInt("aa", 0) == 1 ? "2" : "4"); }
        if (p.getInt("pgxp", 0) > 0) a.add("--pgxp");
        if (p.getInt("pgxp", 0) == 2) a.add("--pgxp-light");
        int[] far = { 0, 8000, 4000, 2000 }; // Semua, Jauh, Sedang, Dekat
        a.add("--pgxp-far=" + far[p.getInt("pgxpfar", 2)]);
        if (p.getInt("info", 0) == 1) a.add("--info");
        if (p.getInt("color", 0) == 1) a.add("--true-color");
        if (p.getInt("dither", 1) == 0) a.add("--no-dither");
        if (p.getInt("smooth", 1) == 0) a.add("--sharp");
        int api = p.getInt("api", 0); // 0 = otomatis, 1 = OpenGL ES, 2 = Vulkan
        if (api > 0) { a.add("--present"); a.add(api == 1 ? "opengles2" : "vulkan"); }
        if (p.getInt("gpu", 0) == 1) a.add("--gpu");
        if (getSharedPreferences("rumble", MODE_PRIVATE).getInt("debug_log", 0) == 1) a.add("--log");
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
        return super.dispatchKeyEvent(RumbleGamepadMapping.remap(this, e));
    }

    @Override
    protected void onDestroy() {
        poll.removeCallbacks(watchPad);
        super.onDestroy();
        System.exit(0); // proses :game dimulai bersih setiap kali MAIN
    }
}
