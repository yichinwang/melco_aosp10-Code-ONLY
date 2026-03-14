/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.app;

import android.content.Intent;
import android.os.IBinder;
import android.content.Context;
import android.content.ServiceConnection;

public abstract class Service extends Context {

    public static final int START_STICKY = 3;
    public ServiceConnection esmConnection;

    public abstract IBinder onBind(Intent intent);

    public int onStartCommand(Intent intent, int flags, int startId) {
        return 0;
    }

    public boolean bindService(Intent intent, ServiceConnection mESMServiceConnection, Object obj) {
        esmConnection = mESMServiceConnection;
        return true;
    }

    public void unbindService(ServiceConnection mESMServiceConnection) {
        if (mESMServiceConnection == esmConnection) {
            esmConnection = null;
        }
    }

    public void onCreate() {};

    public void onDestroy() {};
}
