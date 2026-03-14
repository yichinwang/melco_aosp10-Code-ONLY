/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerinstaller.installer.InstallApkFromUriAsyncTask;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

final class InstallFromUriReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        IntentFilter filter = createFilter();
        context.registerReceiver(this, filter);
    }

    @Override
    public void initReceivers(Context context) {
        IntentFilter filter = createFilter();
        context.registerReceiver(this,
                filter, AppManager.Permission.INSTALL_APPS, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        new InstallApkFromUriAsyncTask().
                executeOnExecutor(AsyncTask.SERIAL_EXECUTOR, intent);
    }

    private IntentFilter createFilter() {
        IntentFilter filter = new IntentFilter(AppManager.ACTION_INSTALL_APPS);
        filter.addAction(AppManager.ACTION_INSTALL_APPS);
        filter.addCategory("android.intent.category.DEFAULT");
        filter.addDataScheme("content");
        try {
            filter.addDataType("*/*");
        } catch (IntentFilter.MalformedMimeTypeException e) {
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_MALFORMED_MIME_TYPE,
                    Utils.getLastMethodFromThrowable(e));
            filter = new IntentFilter(AppManager.ACTION_INSTALL_APPS);
        }
        return filter;
    }
}
