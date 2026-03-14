/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import android.os.IBinder;

/**
 * Mock of ServiceConnection class from android.content SDK
 */
public interface ServiceConnection {


    public void onServiceConnected(ComponentName componentName, IBinder iBinder);

    public void onServiceDisconnected(ComponentName componentName);
}
