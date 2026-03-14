/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.app;

import android.content.Intent;
import android.os.IBinder;
import android.content.Context;

/**
 * Mock of Service class from android.content SDK
 */
public abstract class Service extends Context{

    public static final int START_FLAG_REDELIVERY = 1;
    public static final int START_STICKY = 3;
    public static boolean Test;

    public abstract IBinder onBind(Intent intent);

    public int onStartCommand(Intent intent, int flags, int startId) {
        return 0;
    }

    public void sendBroadcast(Intent intent, String receiverPermission) {
        return;
    }

    public void sendBroadcast(Intent intent) {
        return;
    }

    public void sendBroadcastAsUser(Intent intent, int value, String receiverPermission) {
        return;
    }

    public void onCreate(){ Test = true; };

    public void onDestroy(){ Test = true; };
}
