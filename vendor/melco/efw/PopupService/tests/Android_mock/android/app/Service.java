/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.app;

import android.content.ComponentCallbacks2;
import android.content.ContextWrapper;
import android.view.contentcapture.ContentCaptureManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;

public abstract class Service extends ContextWrapper implements ComponentCallbacks2,
        ContentCaptureManager.ContentCaptureClient {

    public static final int START_STICKY = 1;

    @Override
    public final ComponentName contentCaptureClientGetComponentName() {
        return null;
    }

    public void onCreate() {

    }

    public void onDestroy() {

    }

    public int onStartCommand(Intent intent, int flags, int startId) {
        return 0;
    }

    public abstract IBinder onBind(Intent intent);
}