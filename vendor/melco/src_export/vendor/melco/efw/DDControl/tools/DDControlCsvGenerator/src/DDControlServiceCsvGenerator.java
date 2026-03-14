package com.mitsubishielectric.ahu.efw.ddcontrol;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Generates CSV files for Logdog.
 *
 * <p>Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class DDControlServiceCsvGenerator {
    public static void main(String[] args) {
        MLog.initialize(DDC_SRV_FUNCTION_ID, Log.logMessageFormats);
        MLog.dumpToCsv(DDC_SRV_FUNCTION_ID, "DDC_SRV.csv");
        MLog.terminate(DDC_SRV_FUNCTION_ID);
    }
}
