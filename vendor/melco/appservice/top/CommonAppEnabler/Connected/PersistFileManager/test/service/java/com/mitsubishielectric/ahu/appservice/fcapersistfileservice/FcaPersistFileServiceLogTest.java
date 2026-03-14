/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcapersistfileservice;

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
public class FcaPersistFileServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_8432_UT_001_constructorFcaPersistFileServiceLogClass() {
        FcaPersistFileServiceLog logClass = new FcaPersistFileServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_8432_UT_002_initializeMLog() {
        MLog.initialize(FcaPersistFileServiceLog.FUNC_ID,
                FcaPersistFileServiceLog.logMessageFormats);

        assertFalse(FcaPersistFileServiceLog.logMessageFormats.isEmpty());
    }
}
