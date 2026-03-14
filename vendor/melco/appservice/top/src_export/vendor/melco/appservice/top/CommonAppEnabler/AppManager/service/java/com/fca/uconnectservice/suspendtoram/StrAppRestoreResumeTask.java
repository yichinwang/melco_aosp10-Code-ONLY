/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.suspendtoram;

import static com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause.COLDBOOT;
import static com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause.RTN;

import android.content.Context;
import android.os.AsyncTask;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.restore.RestoreApplication;
import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

class StrAppRestoreResumeTask extends AsyncTask<Void, Void, Void> {

    protected Void doInBackground(Void... voids) {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_STR_RESTORE_RESUME_STARTED);

        SuspendToRamController strController =
                SuspendToRamController.getInstance();

        strController.resetRestoreMustBeInterrupted();

        boolean fcaCarService = new FcaCarServiceManager().isConnected();
        boolean tbmController = new TbmControllerManager().isConnected();
        boolean variantInfo = VarianInfoManager.getInstance().isConnected();
        if (!fcaCarService || !tbmController || !variantInfo) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_STR_DECLINE_RESUME_TASK_NO_CONNECTION,
                    Boolean.compare(fcaCarService, false),
                    Boolean.compare(tbmController, false),
                    Boolean.compare(variantInfo, false));
            return null;
        }

        Context context = AppManagerService.getContext();
        ERestoreCause restoreCause = new RestoreApplicationSaver(context).getLastRestoreCause();
        boolean isFirstBoot = new FirstBootSaver(context).isFirstBoot();

        boolean restoreCauseIsRtn = RTN.equals(restoreCause);
        boolean restoreCauseIsFirstColdBoot = COLDBOOT.equals(restoreCause) && isFirstBoot;

        if (restoreCauseIsRtn || restoreCauseIsFirstColdBoot) {
            new Uninstaller().uninstallAll(true);
            new AppManagerDRM(context).deleteDRMProperties();
        }

        new RestoreApplication(restoreCause).restore();

        if (!strController.isRestoreMustBeInterrupted()) {
            strController.sendShutDownRequestOn();
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_STR_RESTORE_RESUME_FINISHED);
        }

        return null;
    }

}
