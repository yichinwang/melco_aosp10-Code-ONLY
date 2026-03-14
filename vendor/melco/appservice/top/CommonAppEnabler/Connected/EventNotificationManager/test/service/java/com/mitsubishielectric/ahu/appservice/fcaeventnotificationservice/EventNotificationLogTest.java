/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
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
public class EventNotificationLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_13828_UT_001_constructorEventNotificationLog() {
        EventNotificationLog logClass = new EventNotificationLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_13828_UT_002_EventNotificationLog_initializeMLog() {
        MLog.initialize(EventNotificationLog.FUNC_ID,
                EventNotificationLog.logMessageFormats);

        if (EventNotificationLog.logMessageFormats.isEmpty()) {
            fail("List with log message format can't be empty");
        }
    }
}
