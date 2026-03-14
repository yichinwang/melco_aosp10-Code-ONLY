/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.UninstallerAsyncTask;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

final class UninstallReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_UNINSTALL_APPS));
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_UNINSTALL_APPS),
                AppManager.Permission.UNINSTALL_APPS, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        new UninstallerAsyncTask().executeOnExecutor(AsyncTask.SERIAL_EXECUTOR, intent);
    }

}
