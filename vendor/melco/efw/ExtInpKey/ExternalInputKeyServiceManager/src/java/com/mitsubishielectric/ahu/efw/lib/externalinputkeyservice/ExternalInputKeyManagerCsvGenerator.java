/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Generates CSV files for Logdog.
 *
 * <p>Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../out/host/linux-x86/lib64" to VM options in Run Configuration.
 */
public class ExternalInputKeyManagerCsvGenerator {
    public static void main(String[] args) {
        ExternalInputKeyServiceLibLog.initialize();
        MLog.dumpToCsv(MLog.EXTERNALINPUTKEY_MANAGER_FUNCTION_ID, "EIK_MANAGER.csv");
        MLog.terminate(MLog.EXTERNALINPUTKEY_MANAGER_FUNCTION_ID);
    }
}
