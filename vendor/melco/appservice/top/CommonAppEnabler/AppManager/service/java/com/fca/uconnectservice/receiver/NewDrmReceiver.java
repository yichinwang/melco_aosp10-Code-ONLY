/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerdrm.NewDrmAsyncTask;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Messenger;

final class NewDrmReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                IntentFilter.create(AppManager.ACTION_PROCESS_NEW_DRM, "*/*"));
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                IntentFilter.create(AppManager.ACTION_PROCESS_NEW_DRM, "*/*"),
                AppManager.Permission.PROCESS_NEW_DRM, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }

        final int requestCode = intent.getIntExtra(
                AppManager.EXTRA_REQUEST_CODE, -1);
        final Messenger callback = intent.getParcelableExtra(AppManager.EXTRA_CALLBACK);
        final Uri newDRMUri = intent.getData();

        new NewDrmAsyncTask(requestCode, callback, newDRMUri).
                executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }
}
