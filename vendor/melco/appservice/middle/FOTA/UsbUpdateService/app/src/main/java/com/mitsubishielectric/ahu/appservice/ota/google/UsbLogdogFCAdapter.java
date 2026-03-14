/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.logdog.LogFileProvider;
import com.mitsubishielectric.ahu.appservice.ota.common.logdog.OnLogsWriteSuccessListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollectionNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionNotificationListener;

import java.io.File;
import java.util.regex.Pattern;

import static com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper.UAType.USB;

public class UsbLogdogFCAdapter {
    public static final String LOGDOG_FILE_COLLECTION_USB_DIR = "usbupdatelogger";
    private static final Pattern LOG_FILES_PATTERN = Pattern.compile(".+_USB\\.txt$");

    private final OnLogsWriteSuccessListener mLogsWriteSuccessListener = (int backupId) -> {
        try {
            LogdogFileCollectionManager.getInstance().notifyLoggingComplete(backupId);
        } catch (RemoteException e) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UsbLogdogFCAdapter: " +
                    "Access to logdog failed due to remote exception: %s: " + e.toString());
        }
    };

    private LogFileProvider mLogFileProvider = new LogFileProvider(
            LogdogFileCollectionManager.LOG_COLLECTION_PATH + LOGDOG_FILE_COLLECTION_USB_DIR,
            mLogsWriteSuccessListener);

    private final ILogdogFileCollectionNotificationListener mOnBackupTriggerListener
            = new LogdogFileCollectionNotificationListener() {
        @Override
        public void onBackupTriggerd(int backupId) {
            mLogFileProvider.addFileToBackup(UAHelper.getUpdateDir(USB) + File.separator + "sync_result.txt");
            mLogFileProvider.addFilesToBackup(UAHelper.getUpdateDir(USB), LOG_FILES_PATTERN);
            mLogFileProvider.copyLogs(backupId);
        }
    };

    public UsbLogdogFCAdapter() {
        init();
    }

    private void init() {
        IBinder logdogCollectionBinder = ExtSrvManager.getInstance().getService(Const.LOGDOG_FILE_COLLECTION_SERVICE);
        if (logdogCollectionBinder != null) {
            try {
                LogdogFileCollectionManager.setBinder(logdogCollectionBinder);
                LogdogFileCollectionManager.getInstance().registerListener(mOnBackupTriggerListener, LOGDOG_FILE_COLLECTION_USB_DIR);
            } catch (RemoteException e) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UsbLogdogFCAdapter: " +
                        "Access to logdog failed due to remote exception: %s: " + e.toString());
            }
        } else {
            UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "Can't get service LOGDOG_FILE_COLLECTION_SERVICE from ESM");
        }

    }
}

