/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.app;

import android.content.Intent;
import android.os.IBinder;
import android.content.Context;

public abstract class Service extends Context {

    public static final int START_FLAG_REDELIVERY = 1;
    public static final int START_STICKY = 3;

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

    public void onCreate() {
    }

    public void onDestroy() {
    }
}
