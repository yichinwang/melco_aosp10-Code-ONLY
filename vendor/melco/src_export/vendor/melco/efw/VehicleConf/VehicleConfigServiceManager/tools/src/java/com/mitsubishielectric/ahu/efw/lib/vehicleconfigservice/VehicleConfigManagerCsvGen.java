package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManagerLog;

/**
 * Generates CSV files for Logdog.
 *
 * <p>Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class VehicleConfigManagerCsvGen {
    public static void main(String[] args) {
        MLog.initialize(
                MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID, VehicleConfigManagerLog.logMessageFormats);
        MLog.dumpToCsv(MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID, "VC_MANAGER.csv");
        MLog.terminate(MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID);
    }
}
