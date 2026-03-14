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

public class ContextWrapper extends Context {

    public static Context TEST_getApplicationContext_ret = null;
    public static Resources TEST_getResources_ret = null;
    public static ServiceConnection TEST_bindService_conn = null;

    public static BroadcastReceiver TEST_registerReceiver_ext_receiver = null;
    public static BroadcastReceiver TEST_registerReceiver_change_receiver = null;
    public static Object TEST_getSystemService = null;

    public Intent registerReceiver(BroadcastReceiver receiver,
        IntentFilter filter) {
        TEST_registerReceiver_change_receiver = receiver;
        return null;
    }

    public Intent registerReceiver(BroadcastReceiver receiver,
        IntentFilter filter, String broadcastPermission, Handler scheduler) {
          TEST_registerReceiver_ext_receiver = receiver;
          return null;
    }

    public void unregisterReceiver(BroadcastReceiver receiver) {
    }

    @Override
    public Context getApplicationContext() {
        return TEST_getApplicationContext_ret;
    }

    @Override
    public void unbindService(ServiceConnection conn) {

    }

    @Override
    public boolean bindService(Intent service, ServiceConnection conn, int flags) {
        TEST_bindService_conn = conn;
        return false;
    }

    @Override
    public Object getSystemService(String name) {
        return TEST_getSystemService;
    }

    @Override
    public Resources getResources() {
        return TEST_getResources_ret;
    }
}