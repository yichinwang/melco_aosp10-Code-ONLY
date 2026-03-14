package com.mitsubishielectric.ahu.efw.externalinputkeyservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Generates CSV files for Logdog.
 *
 * <p>Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class ExternalInputKeyServiceCsvGenerator {
    public static void main(String[] args) {
        MLog.initialize(
                MLog.EXTERNALINPUTKEY_SERVICE_FUNCTION_ID,
                ExternalInputKeyServiceLog.logMessageFormats);
        MLog.dumpToCsv(MLog.EXTERNALINPUTKEY_SERVICE_FUNCTION_ID, "EIK_SERVICE.csv");
        MLog.terminate(MLog.EXTERNALINPUTKEY_SERVICE_FUNCTION_ID);
    }
}
