package com.qs.shade;
import android.app.Notification;
import android.graphics.*;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
// Estilo One UI: panel sencillo, panel desplegado y reproductor
class OneUi {
  final ShadeService s; final FrameLayout quick, full; final float wide, fit;
  final List<TextView> clocks = new ArrayList<>(); final List<View> sliders = new ArrayList<>();
  TextView title, artist, battery; ImageView art; FrameLayout play; MediaController player;

  OneUi(ShadeService s) {
    this.s = s; wide = s.W / s.d; fit = Math.min(1, (s.H / s.d - 16) / 612f);
    quick = new FrameLayout(s); full = new FrameLayout(s);
    s.page.addView(quick, -1, -1); s.page.addView(full, -1, -1); s.pages = 1;
    s.toast = s.text("", 12); s.toast.setVisibility(View.GONE); s.page.addView(s.toast);
    header(quick, false); header(full, true);
    float half = (wide - 44) / 2, right = 28 + half, slot = half / 2;
    // panel sencillo
    String[] row = {"wifi", "bt", "sound", "rotate", "plane", "torch"};
    float each = (wide - 32) / row.length, size = Math.min(48, each - 6);
    for (int i = 0; i < row.length; i++) tile(quick, row[i], 1, 16 + i * each + (each - size) / 2, 80, size, size);
    pill(quick, false, false, 16, 144, wide - 32, 40);
    button(quick, "Control de dispositivos", "SETTINGS", 16, 196, half, 40);
    button(quick, "Salida multimedia", "SOUND_SETTINGS", right, 196, half, 40);
    // panel desplegado
    float in = (slot - 64) / 2;
    tile(full, "wifi", 1, 16 + in, 80, 64, 64); tile(full, "bt", 1, 16 + slot + in, 80, 64, 64);
    tile(full, "loc", 2, 16, 156, half, 64); tile(full, "cast", 2, 16, 232, half, 64);
    tile(full, "plane", 1, 16 + in, 308, 64, 64); tile(full, "torch", 1, 16 + slot + in, 308, 64, 64);
    tile(full, "record", 1, 16 + in, 384, 64, 64); tile(full, "dnd", 1, 16 + slot + in, 384, 64, 64);
    tile(full, "spot", 2, 16, 460, half, 64); tile(full, "data", 2, 16, 536, half, 64);
    media(right, 80, half, 216);
    pill(full, true, true, right + in, 308, 64, 140); pill(full, true, false, right + slot + in, 308, 64, 140);
    tile(full, "sound", 1, right + in, 460, 64, 64); tile(full, "dark", 1, right + slot + in, 460, 64, 64);
    tile(full, "batt", 2, right, 536, half, 64);
    full.setPivotX(s.W / 2f); full.setPivotY(0);
    s.noteBox.setBackground(null);
    place(s.page, s.noteBox, 0, 0, wide, s.H / s.d - 264);
  }
  void place(FrameLayout to, View v, float x, float y, float w, float h) {
    FrameLayout.LayoutParams l = new FrameLayout.LayoutParams(s.dp(w), h < 0 ? -2 : s.dp(h));
    l.leftMargin = s.dp(x); l.topMargin = s.dp(y); to.addView(v, l);
  }
  void tile(FrameLayout to, String id, int span, float x, float y, float w, float h) {
    s.forced = span; ShadeService.Tile t = s.new Tile(s.spec(id)); s.forced = 0;
    t.row = 10 * s.tiles.size(); s.tiles.add(t); place(to, t, x, y, w, h);
  }
  void button(FrameLayout to, String label, String action, float x, float y, float w, float h) {
    TextView t = s.text(label, 13); t.setGravity(17); t.setBackground(s.bg(0x40FFFFFF, 24)); t.setOnClickListener(v -> s.open(action)); place(to, t, x, y, w, h);
  }
  void header(FrameLayout to, boolean expanded) {
    TextView c = s.text("", 18); clocks.add(c); place(to, c, 20, 38, wide - 150, -1);
    float x = wide - 48;
    icon(to, 1, x, v -> s.open("SETTINGS"));
    if (expanded) icon(to, 2, x - 40, v -> { s.go(0); s.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_POWER_DIALOG); });
    if (!expanded) { battery = s.text("", 12); battery.setGravity(Gravity.END); place(to, battery, wide - 100, 10, 80, -1); }
  }
  void icon(FrameLayout to, int which, float x, View.OnClickListener c) {
    FrameLayout f = new FrameLayout(s); f.setOnClickListener(c);
    f.addView(s.iconView(ShadeService.UI[which], -1), new FrameLayout.LayoutParams(s.dp(22), s.dp(22), 17)); place(to, f, x, 34, 36, 36);
  }
  void pill(FrameLayout to, boolean vertical, boolean volume, float x, float y, float w, float h) {
    View v = new View(s) {
      final Paint q = new Paint(1);
      protected void onDraw(Canvas c) {
        float W = getWidth(), H = getHeight(), r = s.dp(vertical ? 30 : 20), f = level(volume);
        Path clip = new Path(); clip.addRoundRect(0, 0, W, H, r, r, Path.Direction.CW); c.clipPath(clip);
        c.drawColor(0x40FFFFFF); q.setColor(0xF2FFFFFF);
        if (vertical) c.drawRoundRect(0, H * (1 - f), W, H + r, r / 2, r / 2, q); else c.drawRoundRect(-r, 0, W * f, H, r, r, q);
        q.setColor(0xFF37505C); q.setTextSize(s.dp(20)); q.setTextAlign(Paint.Align.CENTER);
        c.drawText(volume ? "♪" : "☀", vertical ? W / 2 : s.dp(24), vertical ? H - s.dp(16) : H / 2 + s.dp(7), q);
      }
      public boolean onTouchEvent(MotionEvent e) {
        getParent().requestDisallowInterceptTouchEvent(true);
        float f = Math.max(0, Math.min(1, vertical ? 1 - e.getY() / getHeight() : e.getX() / getWidth()));
        if (volume) {
          AudioManager am = (AudioManager) s.getSystemService(ShadeService.AUDIO_SERVICE);
          am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(f * am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)), 0);
        } else {
          if (e.getAction() == 0 && !s.can()) return false;
          if (Settings.System.canWrite(s)) Settings.System.putInt(s.getContentResolver(), "screen_brightness", Math.max(1, Math.round(f * 255)));
        }
        for (View o : sliders) o.invalidate();
        return true;
      }
    };
    sliders.add(v); place(to, v, x, y, w, h);
  }
  float level(boolean volume) {
    if (!volume) return Settings.System.getInt(s.getContentResolver(), "screen_brightness", 128) / 255f;
    AudioManager am = (AudioManager) s.getSystemService(ShadeService.AUDIO_SERVICE);
    return am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
  }
  void media(float x, float y, float w, float h) {
    FrameLayout card = new FrameLayout(s); card.setBackground(s.bg(0x40FFFFFF, 32)); card.setClipToOutline(true);
    art = new ImageView(s); art.setScaleType(ImageView.ScaleType.CENTER_CROP); art.setColorFilter(0x66000000, PorterDuff.Mode.SRC_ATOP); card.addView(art, -1, -1);
    title = s.text("", 15); artist = s.text("", 12); title.setSingleLine(); artist.setSingleLine(); title.setGravity(17); artist.setGravity(17);
    place(card, title, 10, 40, w - 20, -1); place(card, artist, 10, 64, w - 20, -1);
    String[] paths = {"M6 6h2v12H6zM20 6v12l-10-6z", "M8 5l11 7-11 7z", "M16 6h2v12h-2zM4 6l10 6-10 6z"};
    for (int i = 0; i < 3; i++) {
      int which = i; FrameLayout b = new FrameLayout(s);
      b.addView(s.iconView(new String[]{"ou" + i, "", paths[i]}, -1), new FrameLayout.LayoutParams(s.dp(24), s.dp(24), 17));
      b.setOnClickListener(v -> {
        if (player == null) return;
        PlaybackState st = player.getPlaybackState();
        if (which == 0) player.getTransportControls().skipToPrevious();
        else if (which == 2) player.getTransportControls().skipToNext();
        else if (st != null && st.getState() == PlaybackState.STATE_PLAYING) player.getTransportControls().pause();
        else player.getTransportControls().play();
        v.postDelayed(this::refresh, 500);
      });
      place(card, b, w / 2 - 72 + i * 48, h - 76, 48, 48);
    }
    place(full, card, x, y, w, h);
  }
  void refresh() {
    CharSequence now = android.text.format.DateFormat.format("H:mm   EEE, d MMM", System.currentTimeMillis());
    for (TextView c : clocks) c.setText(now);
    for (View v : sliders) v.invalidate();
    android.os.BatteryManager bm = (android.os.BatteryManager) s.getSystemService(ShadeService.BATTERY_SERVICE);
    battery.setText(bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY) + " %");
    player = null; title.setText("Sin reproducción"); artist.setText(""); art.setImageDrawable(null);
    try {
      if (Notifs.me != null) for (StatusBarNotification n : Notifs.me.getActiveNotifications()) {
        if (s.media(n) == null) continue;
        player = new MediaController(s, s.media(n));
        title.setText(n.getNotification().extras.getCharSequence(Notification.EXTRA_TITLE));
        artist.setText(n.getNotification().extras.getCharSequence(Notification.EXTRA_TEXT));
        MediaMetadata m = player.getMetadata();
        Bitmap cover = m == null ? null : m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (cover != null) art.setImageBitmap(cover); else art.setImageIcon(n.getNotification().getLargeIcon());
        break;
      }
    } catch (Exception ignored) {}
  }
  void set(float value) {
    s.p = value; float a = Math.min(1, value), e = Math.max(0, value - 1);
    if (value == 0) s.allNotes = false;
    s.page.setVisibility(value == 0 ? View.INVISIBLE : View.VISIBLE); s.page.setAlpha(a); s.blur.setAlpha(a);
    quick.setAlpha(1 - e); quick.setVisibility(e == 1 ? View.INVISIBLE : View.VISIBLE); quick.setTranslationY(-s.dp(30) * (1 - a));
    full.setAlpha(e); full.setVisibility(e == 0 ? View.INVISIBLE : View.VISIBLE);
    full.setScaleX(fit * (.92f + .08f * e)); full.setScaleY(fit * (.92f + .08f * e));
    s.noteBox.setTranslationY(s.dp(248 + 60 * (1 - a)) + e * s.H); s.noteBox.setAlpha(a);
    s.root.setVisibility(value == 0 && !s.dragging ? View.GONE : View.VISIBLE);
  }
}
