/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.app;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;


public abstract class Service extends Context {

    public static final int START_STICKY = 1;
    public static final int START_REDELIVER_INTENT = 3;


    public void onCreate() {
    }

    public int onStartCommand(Intent intent, int flags, int startId) {
        return 0;
    }

    public void onDestroy() {
    }

    @Nullable
    public abstract IBinder onBind(Intent intent);
}
