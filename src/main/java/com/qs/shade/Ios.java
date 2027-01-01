package com.qs.shade;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import java.util.List;
// Centro de control estilo iOS: cristal, módulos y edición propia
class Ios extends OneUi {
  boolean waved; FrameLayout sheet;
  Ios(ShadeService s) { super(s); }
  GradientDrawable glass(float radius) {
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x55FFFFFF, 0x18FFFFFF, 0x30FFFFFF});
    g.setCornerRadius(s.dp(radius)); g.setStroke(s.dp(1), 0x66FFFFFF); return g;
  }
  @Override void layout() {
    grid.removeAllViews(); while (s.tiles.size() > count) s.tiles.remove(count);
    float col = (wide - 32) / 4f; boolean[][] used = new boolean[200][4]; int bottom = 0; List<String> list = items();
    for (int i = 0; i < list.size(); i++) {
      String[] it = list.get(i).split(":"); if (it.length < 3) continue;
      String id = it[0]; int w = Integer.parseInt(it[1]), h = Integer.parseInt(it[2]), r = 0, c = 0;
      while (!free(used, r, c, w, h)) if (++c == 4) { c = 0; r++; }
      for (int y = r; y < r + h; y++) for (int x = c; x < c + w; x++) used[y][x] = true;
      bottom = Math.max(bottom, r + h);
      float x = 16 + c * col + 7, y = r * col + 8, bw = w * col - 14, bh = h * col - 14;
      int before = grid.getChildCount();
      if (id.equals("conn")) connect(x, y, bw, bh);
      else if (id.equals("media")) { media(x, y, bw, bh); grid.getChildAt(before).setBackground(glass(34)); }
      else if (id.equals("vol") || id.equals("bri")) pill(grid, bh > bw, id.equals("vol"), x, y, bw, bh);
      else if (s.spec(id) != null) tile(grid, id, w > 1 ? 2 : 1, x, y, bw, bh);
      if (editing && grid.getChildCount() > before) controls(list, i, id, w, h, grid.getChildAt(before), x, y, bw, bh, col);
    }
    if (editing) {
      TextView add = s.text("⊕  Agregar un control", 14); add.setGravity(17); add.setBackground(glass(22)); add.setOnClickListener(v -> v.post(this::catalog));
      place(grid, add, wide / 2 - 100, Math.max(bottom * col + 24, s.H / s.d - 190), 200, 44);
    }
    grid.setOnClickListener(v -> { if (editing) v.post(() -> edit(false)); });
  }
  // módulo de conectividad: cuatro botones redondos dentro de un cristal
  void connect(float x, float y, float w, float h) {
    FrameLayout card = new FrameLayout(s); card.setBackground(glass(34)); place(grid, card, x, y, w, h);
    String[] ids = {"plane", "spot", "wifi", "bt"}; float size = Math.min(w, h) / 2 - 14;
    for (int i = 0; i < 4; i++) tile(card, ids[i], 1, 10 + (i % 2) * (w - size - 20), 10 + (i / 2) * (h - size - 20), size, size);
  }
  void controls(List<String> list, int index, String id, int w, int h, View item, float x, float y, float bw, float bh, float col) {
    item.setScaleX(.96f); item.setScaleY(.96f);
    View cover = new View(s); place(grid, cover, x, y, bw, bh);
    cover.setOnLongClickListener(v -> { item.animate().scaleX(1.12f).scaleY(1.12f).setDuration(150); return v.startDragAndDrop(null, new View.DragShadowBuilder(item), index, 0); });
    cover.setOnDragListener((v, e) -> {
      if (e.getAction() == DragEvent.ACTION_DRAG_ENTERED) item.animate().scaleX(.82f).scaleY(.82f).setDuration(160);
      if (e.getAction() == DragEvent.ACTION_DRAG_EXITED || e.getAction() == DragEvent.ACTION_DRAG_ENDED) item.animate().scaleX(.96f).scaleY(.96f).setDuration(320).setInterpolator(new OvershootInterpolator(4));
      if (e.getAction() == DragEvent.ACTION_DROP) { String moved = list.remove((int) (Integer) e.getLocalState()); list.add(index, moved); v.post(() -> save(list)); }
      return true;
    });
    TextView minus = s.text("−", 17); minus.setTextColor(0xFF1C1C1E); minus.setGravity(17); minus.setIncludeFontPadding(false); minus.setBackground(s.bg(0xFFD1D1D6, 13));
    minus.setOnClickListener(v -> item.animate().scaleX(0).scaleY(0).alpha(0).setDuration(200).withEndAction(() -> { list.remove(index); save(list); }));
    place(grid, minus, x - 7, y - 7, 26, 26);
    // tirador curvo de la esquina inferior derecha
    View grip = new View(s) {
      protected void onDraw(Canvas c) {
        Paint q = new Paint(1); q.setColor(-1); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(5 * s.d); q.setStrokeCap(Paint.Cap.ROUND);
        c.drawArc(-6 * s.d, -6 * s.d, getWidth() - 6 * s.d, getHeight() - 6 * s.d, 12, 66, false, q);
      }
    };
    final float[] from = new float[2];
    grip.setOnTouchListener((v, e) -> {
      v.getParent().requestDisallowInterceptTouchEvent(true);
      float dx = e.getRawX() - from[0], dy = e.getRawY() - from[1];
      if (e.getAction() == 0) { from[0] = e.getRawX(); from[1] = e.getRawY(); }
      if (e.getAction() == 2) {
        item.getLayoutParams().width = Math.max(s.dp(col - 14), s.dp(bw) + (int) dx); item.getLayoutParams().height = Math.max(s.dp(col - 14), s.dp(bh) + (int) dy); item.requestLayout();
        v.setTranslationX(dx); v.setTranslationY(dy);
      }
      if (e.getAction() == 1 || e.getAction() == 3) {
        boolean big = id.equals("media") || id.equals("conn"), bar = id.equals("vol") || id.equals("bri");
        int nw = Math.max(big ? 2 : 1, Math.min(big ? 4 : 2, w + Math.round(dx / s.d / col)));
        int nh = Math.max(big ? 2 : 1, Math.min(big || bar ? 4 : 1, h + Math.round(dy / s.d / col)));
        item.animate().scaleX(1.06f).scaleY(1.06f).setDuration(110).withEndAction(() -> { list.set(index, id + ":" + nw + ":" + nh); save(list); });
      }
      return true;
    });
    place(grid, grip, x + bw - 30, y + bh - 30, 44, 44);
  }
  // catálogo de controles por categoría
  void catalog() {
    sheet = new FrameLayout(s); sheet.setBackground(s.bg(0xF51C1C1E, 36)); sheet.setClickable(true);
    ScrollView scroller = new ScrollView(s); LinearLayout body = new LinearLayout(s); body.setOrientation(1); body.setPadding(s.dp(16), s.dp(16), s.dp(16), s.dp(40));
    scroller.addView(body); sheet.addView(scroller, -1, -1);
    TextView close = s.text("✕", 20); close.setGravity(Gravity.END); close.setOnClickListener(v -> shut()); body.addView(close, -1, -2);
    java.util.Map<String, List<String[]>> groups = new java.util.LinkedHashMap<>();
    List<String[]> modules = new java.util.ArrayList<>();
    modules.add(new String[]{"conn", "Conectividad"}); modules.add(new String[]{"media", "Multimedia"}); modules.add(new String[]{"bri", "Brillo"}); modules.add(new String[]{"vol", "Volumen"});
    groups.put("Módulos", modules);
    for (String[] t : ShadeService.T) groups.computeIfAbsent(s.category(t[0]), k -> new java.util.ArrayList<>()).add(t);
    for (java.util.Map.Entry<String, List<String[]>> g : groups.entrySet()) {
      TextView title = s.text(g.getKey(), 15); title.setPadding(0, s.dp(16), 0, s.dp(8)); body.addView(title);
      GridLayout cells = new GridLayout(s); cells.setColumnCount(4); body.addView(cells);
      for (String[] t : g.getValue()) {
        LinearLayout cell = new LinearLayout(s); cell.setOrientation(1); cell.setGravity(1);
        FrameLayout circle = new FrameLayout(s); circle.setBackground(glass(30));
        if (t.length > 2) circle.addView(s.iconView(t, -1), new FrameLayout.LayoutParams(s.dp(24), s.dp(24), 17));
        cell.addView(circle, s.dp(58), s.dp(58)); TextView name = s.text(t[1], 10); name.setGravity(17); name.setMaxLines(2); cell.addView(name);
        cell.setOnClickListener(v -> {
          List<String> l = items(); boolean there = false;
          for (String item : l) if (item.startsWith(t[0] + ":")) there = true;
          if (!there) l.add(t[0] + (t[0].equals("conn") || t[0].equals("media") ? ":2:2" : t[0].equals("bri") || t[0].equals("vol") ? ":1:2" : ":1:1"));
          shut(); save(l);
        });
        GridLayout.LayoutParams p = new GridLayout.LayoutParams(); p.width = (s.W - s.dp(48)) / 4; p.height = s.dp(94); cells.addView(cell, p);
      }
    }
    full.addView(sheet, -1, -1); sheet.setTranslationY(s.H); sheet.animate().translationY(s.dp(36)).setDuration(360).setInterpolator(new OvershootInterpolator(.7f));
    font(sheet);
  }
  void shut() { FrameLayout old = sheet; if (old != null) old.animate().translationY(s.H).setDuration(240).withEndAction(() -> full.removeView(old)); sheet = null; }
  @Override void set(float value) {
    value = Math.min(1, value); s.p = value; float a = value;
    if (value == 0) { notes = false; waved = false; s.allNotes = false; if (sheet != null) { full.removeView(sheet); sheet = null; } if (big != null) full.removeView(big); }
    s.page.setVisibility(value == 0 ? View.INVISIBLE : View.VISIBLE); s.page.setAlpha(Math.min(1, a * 1.6f)); s.blur.setAlpha(a);
    quick.setVisibility(View.GONE); full.setVisibility(value == 0 || notes ? View.INVISIBLE : View.VISIBLE); full.setAlpha(1); full.setScaleX(fit); full.setScaleY(fit);
    for (View v : heads) v.setAlpha(a);
    // desde la izquierda entra en diagonal; desde la derecha, en vertical
    for (int i = 0; i < grid.getChildCount(); i++) {
      View v = grid.getChildAt(i); v.animate().cancel();
      float k = Math.max(0, Math.min(1, a * 1.4f - i * .02f));
      v.setAlpha(k); v.setTranslationX(corner ? -(1 - k) * s.W * .35f : 0); v.setTranslationY(-(1 - k) * s.dp(160));
      float scale = (editing ? .96f : 1) * (.75f + .25f * k); v.setScaleX(scale); v.setScaleY(scale);
    }
    // onda de rebote de arriba abajo al terminar de entrar
    if (value == 1 && !waved) {
      waved = true;
      for (int i = 0; i < grid.getChildCount(); i++) {
        View v = grid.getChildAt(i); int top = ((FrameLayout.LayoutParams) v.getLayoutParams()).topMargin;
        v.animate().translationY(s.dp(14)).setStartDelay((long) (top / s.d / 3)).setDuration(130)
            .withEndAction(() -> v.animate().translationY(0).setStartDelay(0).setDuration(360).setInterpolator(new OvershootInterpolator(3)));
      }
    }
    s.noteBox.setVisibility(notes ? View.VISIBLE : View.INVISIBLE);
    s.noteBox.getLayoutParams().height = s.H - s.dp(70); s.noteBox.setTranslationY(s.dp(48) - (1 - a) * s.H * .3f); s.noteBox.setAlpha(a); s.noteBox.requestLayout();
    s.root.setVisibility(value == 0 && !s.dragging ? View.GONE : View.VISIBLE);
  }
  @Override void notesMode(boolean on) {
    if (on == notes) return;
    super.notesMode(on);
    if (on) { s.noteBox.setTranslationX(-s.W); s.noteBox.animate().translationX(0).setDuration(320).setInterpolator(new OvershootInterpolator(.8f)); }
    else { s.noteBox.setTranslationX(0); full.setTranslationX(s.W); full.animate().translationX(0).setDuration(320).setInterpolator(new OvershootInterpolator(.8f)); }
  }
}
