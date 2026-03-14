/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerdrm.VerifyDrmAsyncTask;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Messenger;

/**
 * DRM verification
 */
final class VerifyDrmReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_VERIFY_DRM));
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_VERIFY_DRM),
                AppManager.Permission.VERIFY_DRM, null);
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
        final Messenger callback = intent.getParcelableExtra(
                AppManager.EXTRA_CALLBACK);
        final String packageName = intent.getStringExtra(
                Intent.EXTRA_PACKAGE_NAME);

        new VerifyDrmAsyncTask(requestCode, packageName, callback).
                executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }
}
