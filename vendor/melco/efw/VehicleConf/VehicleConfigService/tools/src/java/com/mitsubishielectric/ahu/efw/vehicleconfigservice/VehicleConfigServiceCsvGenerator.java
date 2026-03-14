package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Generates CSV files for Logdog.
 *
 * <p>Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class VehicleConfigServiceCsvGenerator {
    public static void main(String[] args) {
        MLog.initialize(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.logMessageFormats);
        MLog.dumpToCsv(MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID, "VC_READER_SERVICE.csv");
        MLog.terminate(MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID);

        MLog.initialize(
                MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceWriterLog.logMessageFormats);
        MLog.dumpToCsv(MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID, "VC_WRITER_SERVICE.csv");
        MLog.terminate(MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID);
    }
}
