package com.mitsubishielectric.ahu.appservice.ota.csvgenerator;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Generates CSV files for Logdog.
 *
 * Use generate-csv.sh script to build and run this application.
 *
 * You can run this class from Android Studio as well. In order for JNI libs to be found add
 * "-Djava.library.path=../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class CsvGenerator {
    public static void main(String[] args) {
        MLog.initialize(MLog.LIB_OTA_COMMON_FUNCTION_ID, LibOtaCommonLog.logMessageFormats);
        MLog.dumpToCsv(MLog.LIB_OTA_COMMON_FUNCTION_ID, "FOTA_COMMON_LIB.csv");
        MLog.terminate(MLog.LIB_OTA_COMMON_FUNCTION_ID);

        MLog.initialize(MLog.OTA_USB_UPDATE_FUNCTION_ID, OtaUsbUpdateLog.logMessageFormats);
        MLog.dumpToCsv(MLog.OTA_USB_UPDATE_FUNCTION_ID, "FOTA_USBU_SERVICE.csv");
        MLog.terminate(MLog.OTA_USB_UPDATE_FUNCTION_ID);

        MLog.initialize(MLog.OTA_WIFI_RB_UPDATE_FUNCTION_ID, OtaWifiRBUpdateLog.logMessageFormats);
        MLog.dumpToCsv(MLog.OTA_WIFI_RB_UPDATE_FUNCTION_ID, "FOTA_WIFI_RB_SERVICE.csv");
        MLog.terminate(MLog.OTA_WIFI_RB_UPDATE_FUNCTION_ID);
    }
}
