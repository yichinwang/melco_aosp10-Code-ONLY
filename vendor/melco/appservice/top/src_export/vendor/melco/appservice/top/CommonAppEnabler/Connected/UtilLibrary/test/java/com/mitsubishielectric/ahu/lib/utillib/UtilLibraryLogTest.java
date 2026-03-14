/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.times;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.suppress;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest({com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class,
        UtilLibraryLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class UtilLibraryLogTest {

    private final int TEST_FUNC_ID = UtilLibraryLog.FUNC_ID;

    @Before
    public void resetStatic() {
        mockStatic(MLog.class);
        Whitebox.setInternalState(UtilLibraryLog.class, "mInitialized", new AtomicBoolean(false));
    }

    @Test
    public void REF_28855_UT_001_static() {
        assertNotNull(UtilLibraryLog.logMessageFormats);
    }

    @Test
    public void REF_28855_UT_002_initialize_first() {
        UtilLibraryLog.initialize();

        verifyStatic(MLog.class);
        MLog.initialize(TEST_FUNC_ID, UtilLibraryLog.logMessageFormats);
    }

    @Test
    public void REF_28855_UT_003_initialize_second() {
        UtilLibraryLog.initialize();
        UtilLibraryLog.initialize();

        verifyStatic(MLog.class, times(1));
        MLog.initialize(TEST_FUNC_ID, UtilLibraryLog.logMessageFormats);
    }

    @Test
    public void REF_28855_UT_004_terminate_first() {
        UtilLibraryLog.initialize();
        UtilLibraryLog.terminate();

        verifyStatic(MLog.class);
        MLog.terminate(TEST_FUNC_ID);
    }

    @Test
    public void REF_28855_UT_005_terminate_second() {
        UtilLibraryLog.initialize();
        UtilLibraryLog.terminate();
        UtilLibraryLog.terminate();

        verifyStatic(MLog.class, times(1));
        MLog.terminate(TEST_FUNC_ID);
    }

    @Test
    public void REF_28855_UT_006_createClasses() {
        UtilLibraryLog utilLibraryLog = new UtilLibraryLog();

        assertNotNull(utilLibraryLog);
    }
}
