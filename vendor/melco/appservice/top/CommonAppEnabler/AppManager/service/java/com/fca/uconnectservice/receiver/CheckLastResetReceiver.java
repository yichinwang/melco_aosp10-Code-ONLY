/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.rtn.RtnExecutor;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

/**
 * Broadcast receiver of AppManagerRTN
 * <p>
 * Used for receiving and processing
 * {@link com.fca.uconnect.appmanager.AppManager#ACTION_CHECK_LAST_RESET}
 * intent
 * @see {@link com.fca.uconnectservice.rtn.CheckLastResetTask}
 */
final class CheckLastResetReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_CHECK_LAST_RESET));
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_CHECK_LAST_RESET),
                AppManager.Permission.CHECK_LAST_RESET, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        RtnExecutor.getInstance().execute(intent, RtnExecutor.ERequestType.CHECK_LAST_RTN_TIMESTAMP);
    }

}
