/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import java.util.logging.Handler;
import android.util.DisplayMetrics;

/**
 * Mock of Context class from android.content SDK
 */
public class Context {

  public static int BIND_AUTO_CREATE = 0;


  public void registerReceiver(BroadcastReceiver _rec, IntentFilter _intentFilter,
                            String str, Handler _handler) {
  }

  public void unregisterReceiver(BroadcastReceiver _rec) {
  }

  public String getPackageName() {
      return "test";
  }

  public Context getResources() {
    return new Context();
  }

  public DisplayMetrics getDisplayMetrics() {
    return new DisplayMetrics();
  }
}
