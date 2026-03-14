/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcafrontcameraservice;

import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaFrontCameraServiceLogTest {

    @Before
    public void setup() {
        mockStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
    }

    @Test
    public void REF_8462_UT_001_verifyInitAndTerminateLogic() {
        FcaFrontCameraServiceLog.MLog.initialize(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.logMessageFormats);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(
                FcaFrontCameraServiceLog.FUNC_ID, FcaFrontCameraServiceLog.logMessageFormats);

        FcaFrontCameraServiceLog.MLog.terminate(FcaFrontCameraServiceLog.FUNC_ID);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(
                FcaFrontCameraServiceLog.FUNC_ID);
    }

    @Test
    public void REF_8462_UT_002_verifyLoggingLogicOfInfoLevel() {
        FcaFrontCameraServiceLog.MLog.i(FcaFrontCameraServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaFrontCameraServiceLog.FUNC_ID, 0);

        FcaFrontCameraServiceLog.MLog.i(FcaFrontCameraServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaFrontCameraServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_8462_UT_003_verifyLoggingLogicOfWarningLevel() {
        FcaFrontCameraServiceLog.MLog.w(FcaFrontCameraServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaFrontCameraServiceLog.FUNC_ID, 0);

        FcaFrontCameraServiceLog.MLog.w(FcaFrontCameraServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaFrontCameraServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_8462_UT_004_verifyLoggingLogicOfErrorLevel() {
        FcaFrontCameraServiceLog.MLog.e(FcaFrontCameraServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(
                FcaFrontCameraServiceLog.FUNC_ID, 0);

        FcaFrontCameraServiceLog.MLog.e(FcaFrontCameraServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(
                FcaFrontCameraServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_8462_UT_005_instantiateClasses() {
        FcaFrontCameraServiceLog serviceLog = new FcaFrontCameraServiceLog();
        FcaFrontCameraServiceLog.MLog mlog = new FcaFrontCameraServiceLog.MLog();
    }
}
