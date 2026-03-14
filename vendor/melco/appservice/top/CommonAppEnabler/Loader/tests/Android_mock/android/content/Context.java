package android.content;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

public final class Context {
  boolean mThrow = false;

  public void toThrow(boolean flags) {
    mThrow = flags;
  }

  public boolean bindService(Intent service, ServiceConnection conn, int flags) throws SecurityException {
    if (mThrow) {
      throw new SecurityException();
    }
    return true;
  }

  public static final int BIND_AUTO_CREATE = 0x00000001;
}
