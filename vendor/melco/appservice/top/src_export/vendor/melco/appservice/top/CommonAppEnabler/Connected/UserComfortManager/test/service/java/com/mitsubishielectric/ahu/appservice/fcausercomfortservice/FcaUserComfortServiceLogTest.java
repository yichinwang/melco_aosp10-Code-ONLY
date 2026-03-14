/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcausercomfortservice;

import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.appservice.fcausercomfortservice.FcaUserComfortServiceLog;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaUserComfortServiceLogTest {

    @Before
    public void setup() {
        mockStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
    }

    @Test
    public void REF_19460_UT_001_verifyInitAndTerminateLogic() {
        FcaUserComfortServiceLog.MLog.initialize(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.logMessageFormats);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(
                FcaUserComfortServiceLog.FUNC_ID, FcaUserComfortServiceLog.logMessageFormats);

        FcaUserComfortServiceLog.MLog.terminate(FcaUserComfortServiceLog.FUNC_ID);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(
                FcaUserComfortServiceLog.FUNC_ID);
    }

    @Test
    public void REF_19460_UT_002_verifyLoggingLogicOfInfoLevel() {
        FcaUserComfortServiceLog.MLog.i(FcaUserComfortServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaUserComfortServiceLog.FUNC_ID, 0);

        FcaUserComfortServiceLog.MLog.i(FcaUserComfortServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaUserComfortServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_19460_UT_003_verifyLoggingLogicOfWarningLevel() {
        FcaUserComfortServiceLog.MLog.w(FcaUserComfortServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaUserComfortServiceLog.FUNC_ID, 0);

        FcaUserComfortServiceLog.MLog.w(FcaUserComfortServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaUserComfortServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_19460_UT_004_verifyLoggingLogicOfErrorLevel() {
        FcaUserComfortServiceLog.MLog.e(FcaUserComfortServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(
                FcaUserComfortServiceLog.FUNC_ID, 0);

        FcaUserComfortServiceLog.MLog.e(FcaUserComfortServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(
                FcaUserComfortServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_19460_UT_005_instantiateClasses() {
        FcaUserComfortServiceLog serviceLog = new FcaUserComfortServiceLog();
        FcaUserComfortServiceLog.MLog mlog = new FcaUserComfortServiceLog.MLog();
    }
}
