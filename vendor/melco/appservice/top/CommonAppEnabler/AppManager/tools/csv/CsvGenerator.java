/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.tools;

import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class is used for CSV files generation from provided LogFormat
 * To generate CSV you need to:
 * 1) setup environment in which script will be executed
 *     1.1) $ . build/envsetup.sh
 *     1.2) $ lunch
 * 2) $ . generate-csv.sh
 */
public class CsvGenerator {
    public static void main(String[] args) {
        // Generate csv files for each *Log.java file here

        MLog.initialize(AppManagerInstallerLog.FUNC_ID, AppManagerInstallerLog.logMessageFormats);
        MLog.dumpToCsv(AppManagerInstallerLog.FUNC_ID, "APP_MANAGER_INSTALLER.csv");
        MLog.terminate(AppManagerInstallerLog.FUNC_ID);

        MLog.initialize(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.logMessageFormats);
        MLog.dumpToCsv(AppManagerDrmLog.FUNC_ID, "APP_MANAGER_DRM.csv");
        MLog.terminate(AppManagerDrmLog.FUNC_ID);

        MLog.initialize(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.logMessageFormats);
        MLog.dumpToCsv(AppManagerServiceLog.FUNC_ID, "APP_MANAGER.csv");
        MLog.terminate(AppManagerServiceLog.FUNC_ID);
    }
}
