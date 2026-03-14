/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaEventNotificationServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_13828_UT_001_constructorFcaEventNotificationServiceLog() {
        FcaEventNotificationServiceLog logClass = new FcaEventNotificationServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_13828_UT_002_FcaEventNotificationServiceLog_initializeMLog() {
        MLog.initialize(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.logMessageFormats);

        if (FcaEventNotificationServiceLog.logMessageFormats.isEmpty()) {
            fail("List with log message format can't be empty");
        }
    }
}
