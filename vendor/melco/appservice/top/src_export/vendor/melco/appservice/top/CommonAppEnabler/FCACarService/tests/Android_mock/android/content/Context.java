/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import java.util.Map;
import java.util.HashMap;

import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * Mock of Context class from android.content SDK
 */
public class Context {

  public static boolean mThrow = false;
  public static IBinder mBinder;
  public static IComfortSeatServiceInterface mComfortSeatServiceInterface;
  public static Iipcmanagerserviceinterface mIipcmanagerserviceinterface;
  public static boolean mBind = true;
  public static Map<String, ServiceConnection> mConns = new HashMap();
  public static Map<String, ComponentName> mConnsNames = new HashMap();
  public static Map<String, BroadcastReceiver> mReceivers = new HashMap();

  public boolean bindService(Intent service, ServiceConnection conn, int flags) {
    ComponentName comp = new ComponentName(service.mPack, service.mAction);
    String key = service.mPack + ":" + service.mAction;
    mConns.put(key, conn);
    mConnsNames.put(key, comp);

    if (service.mAction.equals(ComfortSeatInterfaceConstants.COMFORT_SEAT_PACKAGE_NAME + ComfortSeatInterfaceConstants.COMFORT_SEAT_CLASS_NAME)) {
      conn.onServiceConnected(comp, mComfortSeatServiceInterface);
    } else
    if (service.mAction.equals(IpcManagerConstants.ServiceInfo.CLASS_NAME)) {
      conn.onServiceConnected(comp, mIipcmanagerserviceinterface);
    } else {
      conn.onServiceConnected(comp, mBinder);
    }
    return mBind;
  }

  public void unbindService(ServiceConnection conn) {
    ComponentName comp = new ComponentName();
    if (mConns.containsValue(conn)) {
      String key = null;
      for (Map.Entry<String, ServiceConnection> entry : mConns.entrySet()) {
        if (entry.getValue() == conn) {
          key = entry.getKey();
        }
      }
      if (key != null) {
        comp = mConnsNames.get(key);
        mConns.remove(key);
        mConnsNames.remove(key);
      }
    }

    conn.onServiceDisconnected(comp);
  }

  public Intent registerReceiver (BroadcastReceiver receiver,
      IntentFilter filter, 
      String broadcastPermission, 
      Object scheduler) {
    for (String action : filter.mActions) {
      mReceivers.put(action, receiver);
    }
    return new Intent();
  }

  public void unregisterReceiver (BroadcastReceiver receiver) {
    mReceivers.values().removeIf(v -> v == receiver);
  }

  public void sendBroadcast(Intent intent) {
    for (Map.Entry<String, BroadcastReceiver> entry : mReceivers.entrySet()) {
      if (entry.getKey().equals(intent.mAction)) {
        entry.getValue().onReceive(this, intent);
      }
    }
  }

  public void enforceCallingPermission(String permission, String message) throws SecurityException {
    if (mThrow) {
      mThrow = false;
      throw new SecurityException();
    }
  }

  public String getPackageName() {
    return getClass().getPackage().toString();
  }

  public static final int BIND_AUTO_CREATE = 0x00000001;
}
