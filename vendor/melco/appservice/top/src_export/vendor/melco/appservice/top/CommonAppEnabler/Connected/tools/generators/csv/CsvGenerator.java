/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tools;

import com.mitsubishielectric.ahu.appservice.fcaappeventservice.FcaAppEventServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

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
        MLog.initialize(EventNotificationLog.FUNC_ID, EventNotificationLog.logMessageFormats);
        MLog.dumpToCsv(EventNotificationLog.FUNC_ID, "EVENT_NOTIFICATION.csv");
        MLog.terminate(EventNotificationLog.FUNC_ID);

        MLog.initialize(FcaEventNotificationServiceLog.FUNC_ID, FcaEventNotificationServiceLog.logMessageFormats);
        MLog.dumpToCsv(FcaEventNotificationServiceLog.FUNC_ID, "EVENT_NOTIFICATION_MANAGER.csv");
        MLog.terminate(FcaEventNotificationServiceLog.FUNC_ID);

        MLog.initialize(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.logMessageFormats);
        MLog.dumpToCsv(FcaAppEventServiceLog.FUNC_ID, "APP_EVENT_MANAGER.csv");
        MLog.terminate(FcaAppEventServiceLog.FUNC_ID);

        MLog.initialize(UtilLibraryLog.FUNC_ID, UtilLibraryLog.logMessageFormats);
        MLog.dumpToCsv(UtilLibraryLog.FUNC_ID, "CAE_UTILLIB.csv");
        MLog.terminate(UtilLibraryLog.FUNC_ID);

        MLog.initialize(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.logMessageFormats);
        MLog.dumpToCsv(FcaUserDataServiceLog.FUNC_ID, "USER_DATA_MANAGER.csv");
        MLog.terminate(FcaUserDataServiceLog.FUNC_ID);
    }
}
