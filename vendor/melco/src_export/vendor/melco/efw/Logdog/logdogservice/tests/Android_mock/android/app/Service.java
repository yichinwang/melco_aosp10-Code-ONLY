/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.app;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * Mock of Service class from android.content SDK
 */
public abstract class Service extends Context {

    public static final int START_FLAG_REDELIVERY = 1;
    public static final int START_STICKY = 3;
    public static boolean Test;
    public ServiceConnection esmConnection;

    public abstract IBinder onBind(Intent intent);

    public int onStartCommand(Intent intent, int flags, int startId) {
        return 0;
    }

    public void sendBroadcast(Intent intent, String receiverPermission) {
        return;
    }

    public void sendBroadcastAsUser(Intent intent, int value, String receiverPermission) {
        return;
    }

    @Override
    public boolean bindService(Intent intent, ServiceConnection mESMServiceConnection, int i) {
        esmConnection = mESMServiceConnection;
        return true;
    }

    public void unbindService(ServiceConnection mESMServiceConnection) {
        if (mESMServiceConnection == esmConnection) {
            esmConnection = null;
        }
    }

    public void onCreate() {
        Test = true;
    }

    ;

    public void onDestroy() {
        Test = true;
    }

    ;
}
