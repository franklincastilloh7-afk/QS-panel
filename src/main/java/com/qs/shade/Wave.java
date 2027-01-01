package com.qs.shade;
import android.content.Context;
import android.graphics.*;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
// barra de progreso en onda: avanza hacia la derecha mientras reproduce o descarga
class Wave extends View {
  final Paint q = new Paint(1); final int color; float frac, held = -1; boolean moving; MediaController live;
  Wave(Context c, int color) { super(c); this.color = color; }
  long total() { MediaMetadata m = live.getMetadata(); return m == null ? 0 : m.getLong(MediaMetadata.METADATA_KEY_DURATION); }
  protected void onDraw(Canvas c) {
    if (live != null) {
      PlaybackState s = live.getPlaybackState(); long all = total();
      moving = s != null && s.getState() == PlaybackState.STATE_PLAYING;
      if (s != null && all > 0) {
        long at = s.getPosition() + (moving ? (long) ((SystemClock.elapsedRealtime() - s.getLastPositionUpdateTime()) * s.getPlaybackSpeed()) : 0);
        frac = Math.max(0, Math.min(1, at / (float) all));
      }
    }
    float d = getResources().getDisplayMetrics().density, mid = getHeight() / 2f, pad = 6 * d;
    float end = pad + (getWidth() - 2 * pad) * (held >= 0 ? held : frac), shift = moving ? SystemClock.uptimeMillis() % 1200 / 1200f * 6.2832f : 0;
    q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(4.5f * d); q.setStrokeCap(Paint.Cap.ROUND); q.setColor(color);
    Path path = new Path(); path.moveTo(pad, mid);
    for (float x = pad; x <= end - 6 * d; x += 2 * d) path.lineTo(x, mid + 4 * d * (float) Math.sin((x / (34 * d)) * 6.2832f - shift));
    c.drawPath(path, q);
    q.setAlpha(60); c.drawLine(end + 8 * d, mid, getWidth() - pad, mid, q);
    q.setAlpha(255); q.setStyle(Paint.Style.FILL); c.drawRoundRect(end - 2.5f * d, mid - 11 * d, end + 2.5f * d, mid + 11 * d, 3 * d, 3 * d, q);
    if (moving && isShown()) postInvalidateDelayed(32);
  }
  public boolean onTouchEvent(MotionEvent e) {
    if (live == null) return false;
    getParent().requestDisallowInterceptTouchEvent(true);
    held = Math.max(0, Math.min(1, e.getX() / getWidth()));
    if (e.getAction() == 1) { live.getTransportControls().seekTo((long) (total() * held)); frac = held; }
    if (e.getAction() == 1 || e.getAction() == 3) held = -1;
    invalidate(); return true;
  }
}
