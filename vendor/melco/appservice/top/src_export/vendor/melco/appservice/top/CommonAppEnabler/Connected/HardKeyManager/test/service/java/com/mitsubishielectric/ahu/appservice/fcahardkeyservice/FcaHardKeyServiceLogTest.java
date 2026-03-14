/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcahardkeyservice;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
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
public class FcaHardKeyServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_8415_UT_001_constructorFcaHardKeyServiceLogClass() {
        FcaHardKeyServiceLog logClass = new FcaHardKeyServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_8415_UT_002_initializeMLog() {
        MLog.initialize(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.logMessageFormats);

        assertFalse(FcaHardKeyServiceLog.logMessageFormats.isEmpty());
    }
}
