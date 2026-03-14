/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecurekeyservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.fcasecurekeyservice.FcaSecureKeyServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaSecureKeyServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_8403_UT_001_constructorFcaSecureKeyServiceLogClass() {
        FcaSecureKeyServiceLog logClass = new FcaSecureKeyServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_8403_UT_002_initializeMLog() {
        MLog.initialize(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.logMessageFormats);

        if (FcaSecureKeyServiceLog.logMessageFormats.isEmpty()) {
            fail("List with log message format can't be empty");
        }
    }

}
