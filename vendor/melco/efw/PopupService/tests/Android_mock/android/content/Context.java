/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.os.Handler;
import android.content.res.Resources;

public abstract class Context {

    public static final int BIND_AUTO_CREATE = 0x0001;
    public static final String WINDOW_SERVICE = "window";

    public abstract Intent registerReceiver(BroadcastReceiver receiver,
        IntentFilter filter);
    public abstract Intent registerReceiver(BroadcastReceiver receiver,
        IntentFilter filter, String broadcastPermission, Handler scheduler);
    public abstract void unregisterReceiver(BroadcastReceiver receiver);

    public abstract Context getApplicationContext();
    public abstract void unbindService(ServiceConnection conn);
    public abstract boolean bindService(Intent service, ServiceConnection conn,
        int flags);
    public abstract Object getSystemService(String name);
    public abstract Resources getResources();
}