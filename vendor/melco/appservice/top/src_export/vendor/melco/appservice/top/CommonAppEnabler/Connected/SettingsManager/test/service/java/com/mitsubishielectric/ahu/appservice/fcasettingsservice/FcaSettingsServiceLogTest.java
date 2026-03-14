/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasettingsservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.fcasettingsservice.FcaSettingsServiceLog;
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
public class FcaSettingsServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_13968_UT_001_constructorFcaSettingsServiceLogClass() {
        FcaSettingsServiceLog logClass = new FcaSettingsServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_13968_UT_002_initializeMLog() {
        MLog.initialize(FcaSettingsServiceLog.FUNC_ID, FcaSettingsServiceLog.logMessageFormats);

        if (FcaSettingsServiceLog.logMessageFormats.isEmpty()) {
            fail("List with log message format can't be empty");
        }
    }
}
