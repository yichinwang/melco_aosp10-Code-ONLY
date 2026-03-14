/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.launcher.Launcher;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

/**
 * Broadcast receiver of AppManager
 * <p>
 * Used for receiving and processing
 * {@link AppManagerConstants#ACTION_ALL_APP_SUSPENDED}
 * intent
 */
final class StatePrepareSuspendReceiver extends AppManagerReceiver {

    @Override
    public void initDebugReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManagerConstants.ACTION_ALL_APP_SUSPENDED),
                AppManagerConstants.PERMISSION_ALL_APP_SUSPENDED, null);
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(AppManagerConstants.ACTION_ALL_APP_SUSPENDED),
                AppManagerConstants.PERMISSION_ALL_APP_SUSPENDED, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Context appManagerContext = AppManagerService.getContext();

        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_ISM_SDTROFF_RECEIVED);

        new InfortaimentStateManager().sendShutDownRequestOff(appManagerContext);
    }

}
