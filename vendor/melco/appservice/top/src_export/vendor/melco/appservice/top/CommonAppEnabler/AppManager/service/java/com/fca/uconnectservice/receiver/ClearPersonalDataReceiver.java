/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.rtn.RtnExecutor;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

/**
 * Broadcast receiver of AppManagerRTN
 * <p>
 * Used for receiving and processing
 * {@link com.fca.uconnect.appmanager.AppManager#ACTION_CLEAR_PERSONAL_DATA_RTN}
 * intent
 * @see {@link com.fca.uconnectservice.rtn.ClearPersonalDataTask}
 */
final class ClearPersonalDataReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_CLEAR_PERSONAL_DATA_RTN));
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManager.ACTION_CLEAR_PERSONAL_DATA_RTN),
                AppManager.Permission.CLEAR_PERSONAL_DATA_RTN, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        SuspendToRamController strController =
                SuspendToRamController.getInstance();
        if (strController.isRestoreMustBeInterrupted()) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_DECLINE_CLEAR_PERSONAL_DATA_RTN);
            return;
        }
        RtnExecutor.getInstance().execute(intent, RtnExecutor.ERequestType.CLEAR_PERSONAL_DATA_RTN);
    }

}
