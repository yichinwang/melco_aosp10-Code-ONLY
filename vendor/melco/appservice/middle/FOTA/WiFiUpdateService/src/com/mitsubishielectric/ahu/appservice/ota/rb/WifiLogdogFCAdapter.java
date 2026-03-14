/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb;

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

public class WifiLogdogFCAdapter {
    public static final String LOGDOG_FILE_COLLECTION_WIFI_DIR = "wifiupdatelogger";
    private static final Pattern VDM_LOG_FILES_PATTERN = Pattern.compile("^vdm.*\\.log$");
    private static final Pattern LOG_FILES_PATTERN = Pattern.compile(".+_WIFI\\.txt$");

    private final OnLogsWriteSuccessListener mLogsWriteSuccessListener = (int backupId) -> {
        try {
            LogdogFileCollectionManager.getInstance().notifyLoggingComplete(backupId);
        } catch (RemoteException e) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "WifiLogdogFCAdapter: " +
                    "Access to logdog failed due to remote exception: %s: " + e.toString());
        }
    };

    private LogFileProvider mLogFileProvider = new LogFileProvider(
            LogdogFileCollectionManager.LOG_COLLECTION_PATH + LOGDOG_FILE_COLLECTION_WIFI_DIR,
            mLogsWriteSuccessListener);

    private final ILogdogFileCollectionNotificationListener mOnBackupTriggerListener
            = new LogdogFileCollectionNotificationListener() {
        @Override
        public void onBackupTriggerd(int backupId) {
            extendFilePermissions(UAHelper.getUpdateDir() + File.separator + "tree.xml");
            mLogFileProvider.addFileToBackup(UAHelper.getUpdateDir() + File.separator + "tree.xml");
            mLogFileProvider.addFileToBackup(UAHelper.getUAExecPath() + File.separator +  "shared_fota_debug_mode.bool");
            mLogFileProvider.addFileToBackup(UAHelper.getUpdateDir() + File.separator +  "ua.log");
            mLogFileProvider.addFileToBackup(UAHelper.getUpdateDir() + File.separator + "result.txt");
            mLogFileProvider.addFileToBackup(UAHelper.getUpdateDir(UAHelper.UAType.WIFI) + File.separator + "dma_config.txt");
            mLogFileProvider.addFileToBackup(UAHelper.getUpdateDir(UAHelper.UAType.WIFI) + File.separator + "reg.conf");
            mLogFileProvider.addFilesToBackup(UAHelper.getUAExecPath(), VDM_LOG_FILES_PATTERN);
            mLogFileProvider.addFilesToBackup(UAHelper.getUpdateDir(), LOG_FILES_PATTERN);
            mLogFileProvider.copyLogs(backupId);
        }
    };

    public WifiLogdogFCAdapter() {
        init();
    }

    private void init() {
        IBinder logdogCollectionBinder = ExtSrvManager.getInstance().getService(Const.LOGDOG_FILE_COLLECTION_SERVICE);
        if (logdogCollectionBinder != null) {
            try {
                LogdogFileCollectionManager.setBinder(logdogCollectionBinder);
                LogdogFileCollectionManager.getInstance().registerListener(mOnBackupTriggerListener, LOGDOG_FILE_COLLECTION_WIFI_DIR);
            } catch (RemoteException e) {
                OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "WifiLogdogFCAdapter: " +
                        "Access to logdog failed due to remote exception: %s: " + e.toString());
            }
        } else {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Can't get service LOGDOG_FILE_COLLECTION_SERVICE from ESM");
        }
    }

    // Extend file permissions in order to allow 'other' processes to read it
    private void extendFilePermissions(String path) {
        new File(path).setReadable(true, false);
        new File(path).setWritable(true, false);
    }
}

