/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.fcaappeventservice.FcaAppEventServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaAppEventServiceLogTets {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_13967_UT_001_constructorAppEventServiceLogClass() {
        FcaAppEventServiceLog logClass = new FcaAppEventServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_13967_UT_002_initializeMLog() {
        MLog.initialize(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.logMessageFormats);

        if (FcaAppEventServiceLog.logMessageFormats.isEmpty()) {
            fail("List with log message format can't be empty");
        }
    }
}
