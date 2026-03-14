/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import static java.lang.System.out;

import android.os.Binder;
import android.os.IBinder;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.lib.common.Const;

import android.content.Intent;
import android.content.ServiceConnection;

/**
 * Mock of Context class from android.content SDK
 */
public class Context {

    public static int BIND_AUTO_CREATE = 0;
    public static int BIND_DEBUG_UNBIND = 1;

    public static boolean doThrow = false;

    public int bindType;

    public boolean bindService(Intent intent, ServiceConnection serviceConnection, int bindType) {
        IBinder serviceBinder = new Binder();
        ComponentName componentName = new ComponentName(Const.TBM_PACKAGE, Const.TBM_SERVICE);
        serviceConnection.onServiceConnected(componentName, serviceBinder);
        if (this.bindType == BIND_AUTO_CREATE) {
            return false;
        }
        return true;
    }

    public void enforceCallingPermission(String permission, String message) throws SecurityException {
        if (doThrow) {
            throw new SecurityException();
        }
    }

    public Intent registerReceiver(
            BroadcastReceiver receiver, IntentFilter filter,
            String broadcastPermission, Handler scheduler) {
        return null;
    }

    public void unregisterReceiver(BroadcastReceiver receiver) {
    }

    public String getPackageName() {
        return "Pkg";
    }
}
