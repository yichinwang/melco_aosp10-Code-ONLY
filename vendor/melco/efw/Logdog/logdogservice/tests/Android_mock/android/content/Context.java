/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import java.util.logging.Handler;

import android.os.DropBoxManager;
import android.net.ConnectivityManager;

/**
 * Mock of Context class from android.content SDK
 */
public class Context {

    public static int BIND_AUTO_CREATE = 0;
    public static int BIND_DEBUG_UNBIND = 1;

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;

    public static final String CONNECTIVITY_SERVICE = "CONNECTIVITY_SERVICE";
    public static Context context = new Context();

    public static int retMode = TST_RETMODE_TRUE;
    public int bindType;

    public void registerReceiver(BroadcastReceiver _rec, IntentFilter _intentFilter, String str, Handler _handler) {
    }

    public void unregisterReceiver(BroadcastReceiver _rec) {
    }

    public String getPackageName() {
        return "test";
    }

    public Object getSystemService(String service) {
        if (retMode == TST_RETMODE_FALSE)
            return null;
        return new ConnectivityManager();
    }

    public <T> T getSystemService(Class<T> serviceClass) {
        if (retMode == TST_RETMODE_FALSE)
            return null;
        return (T) new DropBoxManager();
    }

    public Context getApplicationContext () {
       return context;
    }

    public boolean bindService(Intent i, ServiceConnection connection, int start) {
        return false;
    }
}
