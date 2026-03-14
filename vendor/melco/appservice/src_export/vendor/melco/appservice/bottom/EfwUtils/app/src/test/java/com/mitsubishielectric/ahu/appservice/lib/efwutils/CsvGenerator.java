/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.efwutils;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Ignore;
import org.junit.Test;

import static com.mitsubishielectric.ahu.appservice.lib.efwutils.ServiceConnecterLog.FUNCTION_ID;

/**
 * Generates CSV files for Logdog Cyclic.
 *
 * Use Android Studio to run this class.
 * It's needed to prepare real libraries. (not stub libraries)
 *
 * [How to Use]
 * 0. Comment out to @Ignore.
 * 1. Click a triangle button at left side of CsvGenerator{} and select "Create/Edit CsvGenerator".
 * 2. Add "-Djava.library.path={your environment}/out/host/linux-x86/lib64" to VM options.
 * 3. Click a triangle button at left side of CsvGenerator{} and select "Run CsvGenerator".
 *
 */
public class CsvGenerator {

    @Ignore
    @Test
    public void csvGenerator() {
        MLog.initialize(FUNCTION_ID, ServiceConnecterLog.logMessageFormats);
        MLog.dumpToCsv(FUNCTION_ID, "EFWUTILS_FOR_APP_SERVICE.csv");
        MLog.terminate(FUNCTION_ID);
    }
}
