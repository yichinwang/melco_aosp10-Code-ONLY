/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.FcaVariantInfoServiceLog;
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
public class FcaVariantInfoServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_8407_UT_001_constructorVariantInfoServiceLogClass() {
        FcaVariantInfoServiceLog logClass = new FcaVariantInfoServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_8407_UT_002_initializeMLog() {
        MLog.initialize(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.logMessageFormats);

        if (FcaVariantInfoServiceLog.logMessageFormats.isEmpty()) {
            fail("List with log message format can't be empty");
        }
    }
}
