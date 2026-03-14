package com.mitsubishielectric.ahu.efw.usbcomplianceservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Generates CSV files for Logdog.
 *
 * Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class UsbComplianceServiceCsvGenerator {
    public static void main(String[] args) {
        MLog.initialize(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, UsbComplianceServiceLog.logMessageFormats);
        MLog.dumpToCsv(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID, "USBCOMPLIANCE_SERVICE.csv");
        MLog.terminate(MLog.USBCOMPLIANCE_SERVICE_FUNCTION_ID);
    }
}
