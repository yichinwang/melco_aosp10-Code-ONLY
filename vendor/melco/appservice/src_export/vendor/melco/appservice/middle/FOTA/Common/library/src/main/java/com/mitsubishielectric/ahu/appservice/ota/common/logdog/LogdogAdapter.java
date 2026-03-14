/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

import android.os.IBinder;
import android.os.RemoteException;


import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;

import static com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog.LogID.LD_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog.LogID.LD_SNAPSHOT_REQUESTED;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.LOGDOG_LOG_REQUEST_SERVICE;

public class LogdogAdapter {
    private LogdogLogRequestManager mLogdogManager;

    public LogdogAdapter() {
        init();
    }

    public void doSnapshot(String tag) {
        try {
            mLogdogManager.requestSnapshotLog(LogdogConstants.OUTPUT_KIND_STANDARD,
                    LogdogConstants.PRIORITY_RESET, false, tag);
            CommonLog.d(LD_SNAPSHOT_REQUESTED);
        } catch (RemoteException e) {
            CommonLog.e(LD_REMOTE_EXCEPTION, e.toString());
        }
    }

    private void init() {
        CommonLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, "LogdogLogRequestService init");
        IBinder logdogBinder = ExtSrvManager.getInstance().getService(LOGDOG_LOG_REQUEST_SERVICE);
        if (logdogBinder != null) {
            LogdogLogRequestManager.setBinder(logdogBinder);
            mLogdogManager = LogdogLogRequestManager.getInstance();
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Esm get service return null");
        }
    }
}
