/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.launcher;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.restore.RestoreApplication;
import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Context;
import android.os.AsyncTask;

/**
 * This task do restore apps and
 * sends Shutdown Timer Request ON to InfortaimentStateManager
 */
final class LaunchTask extends AsyncTask<Void, Void, Void> {

    protected Void doInBackground(Void... voids) {
        SuspendToRamController strController =
                SuspendToRamController.getInstance();
        Context context = AppManagerService.getContext();

        new RestoreApplication(ERestoreCause.COLDBOOT).restore();
        if (!strController.isRestoreMustBeInterrupted()) {
            new InfortaimentStateManager().sendShutDownRequestOn(context);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_LAUNCHER_LAUNCH_DONE);
        }

        return null;
    }

}
