package com.qs.shade;
import android.service.notification.*;
public class Notifs extends NotificationListenerService {
  static Notifs me; static long lastPost;
  public void onListenerConnected() { me = this; }
  public void onListenerDisconnected() { me = null; }
  public void onNotificationPosted(StatusBarNotification n) { if (!n.isOngoing()) lastPost = System.currentTimeMillis(); update(); }
  public void onNotificationRemoved(StatusBarNotification n) { update(); }
  void update() { ShadeService s = ShadeService.me; if (s != null && s.p > 0) s.refresh(); }
}
