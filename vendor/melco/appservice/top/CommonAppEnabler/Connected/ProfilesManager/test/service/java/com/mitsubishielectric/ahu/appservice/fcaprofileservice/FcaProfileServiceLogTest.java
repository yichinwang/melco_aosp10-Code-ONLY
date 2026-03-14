/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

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
@PrepareForTest(MLog.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaProfileServiceLogTest {

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_9013_UT_001_constructorProfilesManagerLogClass() {
        FcaProfileServiceLog logClass = new FcaProfileServiceLog();
        assertNotNull(logClass);
    }

    @Test
    public void REF_9013_UT_002_initializeMLogFuncId() {
        MLog.initialize(FcaProfileServiceLog.FUNC_ID, FcaProfileServiceLog.logMessageFormats);

        assertFalse(FcaProfileServiceLog.logMessageFormats.isEmpty());
    }

    @Test
    public void REF_9013_UT_003_initializeMLogFuncIdCaeProfileData() {
        MLog.initialize(FcaProfileServiceLog.FUNC_ID_CAE_PROFILE_DATA,
                FcaProfileServiceLog.caeProfileData);

        assertFalse(FcaProfileServiceLog.logMessageFormats.isEmpty());
    }
}
