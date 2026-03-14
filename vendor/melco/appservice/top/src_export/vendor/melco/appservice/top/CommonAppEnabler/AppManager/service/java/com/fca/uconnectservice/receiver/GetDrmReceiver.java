/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerdrm.GetDrmAsyncTask;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Messenger;

final class GetDrmReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_GET_DRM));
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_GET_DRM),
                AppManager.Permission.GET_DRM, null);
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
        final Messenger callback =
                intent.getParcelableExtra(AppManager.EXTRA_CALLBACK);
        String packageName =
                intent.getStringExtra(AppManager.EXTRA_PACKAGE_NAME);
        if (packageName == null) {
            packageName = intent.getStringExtra(Intent.EXTRA_PACKAGE_NAME);
        }

        new GetDrmAsyncTask(requestCode, callback, packageName).
                executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }
}
