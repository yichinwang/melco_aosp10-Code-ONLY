/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extendedservicemanager;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Generates CSV files for Logdog.
 *
 * <p>Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class ExtSrvMngServiceCsvGenerator {
    public static final int FUNC_ID = 2000;

    public static void main(String[] args) {
        MLog.initialize(FUNC_ID, ExtSrvMngServiceLog.getLogMessageFormats());
        MLog.dumpToCsv(FUNC_ID, "ESM_SRV_INFO.csv");
        MLog.terminate(FUNC_ID);
    }
}
