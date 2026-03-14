/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcarseservice;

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
public class FcaRseServiceLogTest {

    @Before
    public void setup() {
        mockStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
    }

    @Test
    public void REF_13997_UT_001_verifyInitAndTerminateLogic() {
        FcaRseServiceLog.MLog.initialize(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.logMessageFormats);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(
                FcaRseServiceLog.FUNC_ID, FcaRseServiceLog.logMessageFormats);

        FcaRseServiceLog.MLog.terminate(FcaRseServiceLog.FUNC_ID);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(
                FcaRseServiceLog.FUNC_ID);
    }

    @Test
    public void REF_13997_UT_002_verifyLoggingLogicOfInfoLevel() {
        FcaRseServiceLog.MLog.i(FcaRseServiceLog.FUNC_ID, 0);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(FcaRseServiceLog.FUNC_ID, 0);

        FcaRseServiceLog.MLog.i(FcaRseServiceLog.FUNC_ID, 0, "A", "B", 123);

        verifyStatic(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class);
        com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(
                FcaRseServiceLog.FUNC_ID, 0, "A", "B", 123);
    }

    @Test
    public void REF_13997_UT_003_instantiateClasses() {
        FcaRseServiceLog serviceLog = new FcaRseServiceLog();
        FcaRseServiceLog.MLog mlog = new FcaRseServiceLog.MLog();
    }
}
