/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecuretimeservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaSecureTimeServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_8411_UT_001_constructorFcaSecureTimeServiceLog() {
        FcaSecureTimeServiceLog logClass = new FcaSecureTimeServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_8411_UT_002_initializeMLog() {
        MLog.initialize(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.logMessageFormats);

        if (FcaSecureTimeServiceLog.logMessageFormats.isEmpty()) {
            fail("List with log message format can't be empty");
        }
    }
}
