/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class EpmsCsvGenerator {
    public static void main(String[] args) {
        EndPointServiceLog.initialize();
        TestServiceLog.initialize();
        MLog.dumpToCsv(EPMS_FUNCTION_ID, "EPMS.csv");
        EndPointServiceLog.terminate();
        TestServiceLog.terminate();
    }
}
