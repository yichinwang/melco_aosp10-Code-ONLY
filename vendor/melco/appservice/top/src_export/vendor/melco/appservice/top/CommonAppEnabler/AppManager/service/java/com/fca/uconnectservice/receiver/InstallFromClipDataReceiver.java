/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerinstaller.installer.InstallApkFromClipDataAsyncTask;

final class InstallFromClipDataReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_INSTALL_APPS));

    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_INSTALL_APPS),
                        AppManager.Permission.INSTALL_APPS, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        new InstallApkFromClipDataAsyncTask().
                executeOnExecutor(AsyncTask.SERIAL_EXECUTOR, intent);
    }

}
