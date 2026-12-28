package com.qs.shade;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
  LinearLayout card, l; TextView status; String picking, screen = "";
  int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
  GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
  SharedPreferences sp() { return getSharedPreferences("qs", 0); }
  void apply() { if (ShadeService.me != null) ShadeService.me.rebuild(); }
  void put(String k, int v) { sp().edit().putInt(k, v).apply(); apply(); }
  protected void onCreate(Bundle b) { super.onCreate(b); show(""); }
  public void onBackPressed() { if (screen.isEmpty()) finish(); else show(""); }
  TextView text(String s, int size) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(0xFF17302E); t.setPadding(0, dp(6), 0, dp(6)); return t; }
  void show(String name) {
    screen = name; status = null;
    l = new LinearLayout(this); l.setOrientation(1); l.setPadding(dp(16), dp(24), dp(16), dp(24)); l.setBackgroundColor(0xFFF4FBF9);
    ScrollView sv = new ScrollView(this); sv.addView(l); setContentView(sv);
    if (!name.isEmpty()) { TextView h = text("←  " + name, 24); h.setOnClickListener(v -> show("")); l.addView(h); }
    switch (name) {
      case "":
        section("Estado y permisos");
        status = text("Servicio: " + (ShadeService.me != null ? "ACTIVO" : "INACTIVO"), 14); card.addView(status);
        link("Accesibilidad", "android.settings.ACCESSIBILITY_SETTINGS");
        link("Brillo y giro", "android.settings.action.MANAGE_WRITE_SETTINGS");
        link("Notificaciones", "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
        link("No molestar", "android.settings.NOTIFICATION_POLICY_ACCESS_SETTINGS");
        link("Batería sin restricciones", "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS");
        button("Nombre del Wi-Fi (permiso de ubicación)", v -> requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 2));
        Switch sw = new Switch(this); sw.setText("Reemplazar panel del sistema (experimental: puede abrirse con las emergentes)"); sw.setChecked(sp().getBoolean("replace2", false));
        sw.setOnCheckedChangeListener((v, on) -> sp().edit().putBoolean("replace2", on).apply()); card.addView(sw);
        button("Probar panel", v -> { if (ShadeService.me != null) ShadeService.me.show(); });
        section("Personalización");
        for (String n : new String[]{"Apariencia", "Tamaños", "Iconos", "Animaciones"}) button(n, v -> show(n));
        section("Información");
        button("Acerca de", v -> show("Acerca de"));
        break;
      case "Apariencia":
        section("Tema");
        String[] names = {"Claro", "Oscuro", "Personalizado"};
        for (int i = 0; i < 3; i++) theme(i, names[i]);
        section("Colores de «" + names[sp().getInt("theme", 0)] + "»");
        color("Fondo del panel", "bg", 0); color("Fondo de los sliders", "sld", 1); color("Relleno / acento", "acc", 2); color("Iconos", "ink", 3); color("Fondo de toggle", "tog", 4);
        section("Forma y efectos");
        slider("Opacidad del panel (%)", "alpha", 96, 30, 100); slider("Radio de las esquinas (dp)", "radius", 28, 8, 40);
        break;
      case "Tamaños":
        section("Tamaños");
        slider("Escala del panel (%)", "scale", 100, 80, 100); slider("Largo del slider (%)", "len", 100, 50, 100);
        slider("Grosor del slider (dp)", "thick", 40, 28, 64); slider("Tamaño de los iconos (dp)", "size", 24, 18, 34);
        break;
      case "Iconos":
        section("Toca para cambiar, ↺ para restablecer");
        Switch ti = new Switch(this); ti.setText("Teñir iconos personalizados"); ti.setChecked(sp().getBoolean("tint", true));
        ti.setOnCheckedChangeListener((v, on) -> { sp().edit().putBoolean("tint", on).apply(); apply(); }); card.addView(ti);
        for (String[] s : ShadeService.T) picker(s);
        for (String[] s : ShadeService.UI) picker(s);
        break;
      case "Animaciones":
        section("Animación de apertura");
        choice("anim", "Estándar", "Deslizar desde el borde", "De píldora a tamaño normal");
        slider("Velocidad (%)", "speed", 100, 50, 200);
        break;
      default:
        section("QuickShade"); card.addView(text("Versión 2.1.4\nPanel de ajustes rápidos", 14));
    }
  }
  void section(String title) {
    card = new LinearLayout(this); card.setOrientation(1); card.setPadding(dp(16), dp(12), dp(16), dp(16)); card.setBackground(bg(0xFFE0F0ED, 28));
    TextView t = text(title, 17); t.setTextColor(0xFF1D6B66); card.addView(t);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(12); l.addView(card, p);
  }
  Button button(String s, View.OnClickListener c) {
    Button b = new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(-1); b.setBackground(bg(0xFF1D6B66, 24)); b.setOnClickListener(c);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(48)); p.topMargin = dp(8); card.addView(b, p); return b;
  }
  void link(String s, String action) { button(s, v -> startActivity(new Intent(action))); }
  void choice(String key, String... names) {
    for (int i = 0; i < names.length; i++) { int n = i; button((sp().getInt(key, 0) == i ? "✓ " : "") + names[i], v -> { put(key, n); show(screen); }); }
  }
  void theme(int m, String name) {
    LinearLayout row = new LinearLayout(this); row.setGravity(16);
    Button b = new Button(this); b.setText((sp().getInt("theme", 0) == m ? "✓ " : "") + name); b.setAllCaps(false); b.setTextColor(-1); b.setBackground(bg(0xFF1D6B66, 24));
    b.setOnClickListener(v -> { put("theme", m); show(screen); }); row.addView(b, new LinearLayout.LayoutParams(0, dp(46), 1));
    TextView r = text("↺", 22); r.setGravity(17); r.setPadding(0, 0, 0, 0); r.setBackground(bg(0xFFC2E2DD, 23));
    r.setOnClickListener(v -> {
      SharedPreferences.Editor ed = sp().edit();
      for (String k : new String[]{"bg", "sld", "acc", "ink", "tog"}) ed.remove("c" + m + "_" + k);
      ed.apply(); apply(); show(screen);
    });
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(46), dp(46)); p.leftMargin = dp(8); row.addView(r, p);
    LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2); rp.topMargin = dp(8); card.addView(row, rp);
  }
  void color(String title, String suffix, int index) {
    int m = sp().getInt("theme", 0); String key = "c" + m + "_" + suffix;
    int now = sp().getInt(key, ShadeService.palette(m)[index]);
    LinearLayout row = new LinearLayout(this); row.setGravity(16); row.setPadding(0, dp(8), 0, dp(8));
    LinearLayout words = new LinearLayout(this); words.setOrientation(1);
    TextView a = text(title, 17); a.setPadding(0, 0, 0, 0); words.addView(a);
    TextView h = text("Toca para elegir un color", 13); h.setPadding(0, 0, 0, 0); words.addView(h);
    row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
    View dot = new View(this); GradientDrawable g = bg(now, 20); g.setStroke(dp(1), 0x44000000); dot.setBackground(g); row.addView(dot, dp(34), dp(34));
    row.setOnClickListener(v -> pick(key, now)); card.addView(row);
  }
  void pick(String key, int start) {
    float[] hsv = new float[3]; Color.colorToHSV(start, hsv);
    LinearLayout box = new LinearLayout(this); box.setOrientation(1); box.setPadding(dp(20), dp(8), dp(20), 0);
    View sample = new View(this); box.addView(sample, new LinearLayout.LayoutParams(-1, dp(56)));
    EditText hex = new EditText(this); hex.setSingleLine();
    SeekBar[] bars = new SeekBar[4]; String[] names = {"Matiz", "Saturación", "Brillo", "Opacidad"};
    int[] max = {360, 100, 100, 255}, val = {Math.round(hsv[0]), Math.round(hsv[1] * 100), Math.round(hsv[2] * 100), Color.alpha(start)};
    int[] result = {start};
    Runnable paint = () -> sample.setBackground(bg(result[0], 14));
    for (int i = 0; i < 4; i++) {
      box.addView(text(names[i], 14)); bars[i] = new SeekBar(this); bars[i].setMax(max[i]); bars[i].setProgress(val[i]); box.addView(bars[i]);
    }
    for (SeekBar bar : bars) bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
      public void onProgressChanged(SeekBar x, int v, boolean user) {
        if (!user) return;
        result[0] = Color.HSVToColor(bars[3].getProgress(), new float[]{bars[0].getProgress(), bars[1].getProgress() / 100f, bars[2].getProgress() / 100f});
        hex.setText(String.format("#%08X", result[0])); paint.run();
      }
      public void onStartTrackingTouch(SeekBar x) {}
      public void onStopTrackingTouch(SeekBar x) {}
    });
    hex.setText(String.format("#%08X", start)); paint.run(); box.addView(hex);
    ScrollView sv = new ScrollView(this); sv.addView(box);
    new AlertDialog.Builder(this).setTitle("Elegir color").setView(sv).setNegativeButton("Cancelar", null).setPositiveButton("Aceptar", (d, w) -> {
      int c = result[0];
      try { c = Color.parseColor(hex.getText().toString().trim()); } catch (Exception ignored) {}
      put(key, c); show(screen);
    }).show();
  }
  void slider(String title, String key, int def, int min, int max) {
    TextView t = text(title + ": " + sp().getInt(key, def), 14); card.addView(t);
    SeekBar s = new SeekBar(this); s.setMax(max - min); s.setProgress(sp().getInt(key, def) - min); card.addView(s);
    s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
      public void onProgressChanged(SeekBar x, int v, boolean user) { t.setText(title + ": " + (v + min)); }
      public void onStartTrackingTouch(SeekBar x) {}
      public void onStopTrackingTouch(SeekBar x) { put(key, x.getProgress() + min); }
    });
  }
  void field(String title, String key) {
    card.addView(text(title, 14));
    EditText e = new EditText(this); e.setSingleLine(); e.setText(sp().getString(key, "")); card.addView(e);
    button("Guardar", v -> sp().edit().putString(key, e.getText().toString()).apply());
  }
  void picker(String[] s) {
    button(s[1], v -> {
      picking = s[0];
      try { startActivityForResult(new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI), 1); }
      catch (Exception e) { Toast.makeText(this, "No encontré una galería", 1).show(); }
    });
    if (getFileStreamPath("ic_" + s[0]).exists()) button("↺ Restablecer " + s[1], v -> { deleteFile("ic_" + s[0]); apply(); show(screen); });
  }
  Bitmap decode(android.net.Uri u, BitmapFactory.Options o) throws java.io.IOException {
    try (java.io.InputStream in = getContentResolver().openInputStream(u)) { return BitmapFactory.decodeStream(in, null, o); }
  }
  protected void onActivityResult(int req, int res, Intent data) {
    if (res != RESULT_OK || data == null) return;
    try {
      BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true; decode(data.getData(), o);
      o.inSampleSize = Math.max(1, Math.max(o.outWidth, o.outHeight) / 192); o.inJustDecodeBounds = false;
      try (java.io.OutputStream out = openFileOutput("ic_" + picking, 0)) { decode(data.getData(), o).compress(Bitmap.CompressFormat.PNG, 100, out); }
    } catch (Exception e) { Toast.makeText(this, "No pude leer la imagen", 1).show(); }
    apply(); show(screen);
  }
  public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (status != null) status.setText("Servicio: " + (ShadeService.me != null ? "ACTIVO" : "INACTIVO")); }
}
