/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice;

import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;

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
public class FcaAudioServiceLogTest {

    @Before
    public void setup() {
        mockStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
    }

    @Test
    public void REF_13985_UT_001_verifyInitAndTerminateLogic() {
        FcaAudioServiceLog.MLog.initialize(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.logMessageFormats);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(
                FcaAudioServiceLog.FUNC_ID, FcaAudioServiceLog.logMessageFormats);

        FcaAudioServiceLog.MLog.terminate(FcaAudioServiceLog.FUNC_ID);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(
                FcaAudioServiceLog.FUNC_ID);
    }

    @Test
    public void REF_13985_UT_002_verifyLoggingLogicOfInfoLevel() {
        FcaAudioServiceLog.MLog.i(FcaAudioServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaAudioServiceLog.FUNC_ID, 0);

        FcaAudioServiceLog.MLog.i(FcaAudioServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaAudioServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_13985_UT_003_verifyLoggingLogicOfWarningLevel() {
        FcaAudioServiceLog.MLog.w(FcaAudioServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaAudioServiceLog.FUNC_ID, 0);

        FcaAudioServiceLog.MLog.w(FcaAudioServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaAudioServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_13985_UT_004_verifyLoggingLogicOfDebugLevel() {
        FcaAudioServiceLog.MLog.d(FcaAudioServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.d(
                FcaAudioServiceLog.FUNC_ID, 0);

        FcaAudioServiceLog.MLog.d(FcaAudioServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.d(
                FcaAudioServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_13985_UT_005_verifyLoggingLogicOfErrorLevel() {
        FcaAudioServiceLog.MLog.e(FcaAudioServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(
                FcaAudioServiceLog.FUNC_ID, 0);
    }

    @Test
    public void REF_13985_UT_006_instantiateClasses() {
        FcaAudioServiceLog serviceLog = new FcaAudioServiceLog();
        FcaAudioServiceLog.MLog mlog = new FcaAudioServiceLog.MLog();
    }
}
