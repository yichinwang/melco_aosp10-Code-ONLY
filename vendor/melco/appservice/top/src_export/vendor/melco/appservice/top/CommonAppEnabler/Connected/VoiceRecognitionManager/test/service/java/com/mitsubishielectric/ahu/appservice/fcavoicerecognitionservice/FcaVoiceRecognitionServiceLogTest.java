/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice;

import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice.FcaVoiceRecognitionServiceLog;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaVoiceRecognitionServiceLogTest {

    @Before
    public void setup() {
        mockStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
    }

    @Test
    public void REF_19472_UT_001_verifyInitAndTerminateLogic() {
        FcaVoiceRecognitionServiceLog.MLog.initialize(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.logMessageFormats);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(
                FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.logMessageFormats);

        FcaVoiceRecognitionServiceLog.MLog.terminate(FcaVoiceRecognitionServiceLog.FUNC_ID);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(
                FcaVoiceRecognitionServiceLog.FUNC_ID);
    }

    @Test
    public void REF_19472_UT_002_verifyLoggingLogicOfInfoLevel() {
        FcaVoiceRecognitionServiceLog.MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0);

        FcaVoiceRecognitionServiceLog.MLog.i(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_19472_UT_003_verifyLoggingLogicOfWarningLevel() {
        FcaVoiceRecognitionServiceLog.MLog.w(FcaVoiceRecognitionServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0);

        FcaVoiceRecognitionServiceLog.MLog.w(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_19472_UT_004_verifyLoggingLogicOfErrorLevel() {
        FcaVoiceRecognitionServiceLog.MLog.e(FcaVoiceRecognitionServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0);

        FcaVoiceRecognitionServiceLog.MLog.e(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(
                FcaVoiceRecognitionServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_19472_UT_005_instantiateClasses() {
        FcaVoiceRecognitionServiceLog serviceLog = new FcaVoiceRecognitionServiceLog();
        FcaVoiceRecognitionServiceLog.MLog mlog = new FcaVoiceRecognitionServiceLog.MLog();
    }
}
