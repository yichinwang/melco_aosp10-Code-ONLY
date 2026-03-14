/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.suppress;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class,})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaUserDataServiceLogTest {

    private final int TEST_FUNC_ID = FcaUserDataServiceLog.FUNC_ID;
    private final int TEST_LOG_ID = FcaUserDataServiceLog.LOG_ID_ON_CREATE;
    private final int TEST_INT_ARG = 352612;
    private final String TEST_STRING_ARG = "StringArg";
    private final double TEST_DOUBLE_ARG = 352.612D;

    @Before
    public void resetStaticMLog() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_19466_UT_001_static() {
        assertNotNull(FcaUserDataServiceLog.logMessageFormats);
    }

    @Test
    public void REF_19466_UT_002_MLogWrapper_i() {
        FcaUserDataServiceLog.MLog.i(TEST_FUNC_ID, TEST_LOG_ID);

        verifyStatic(MLog.class);
        MLog.i(TEST_FUNC_ID, TEST_LOG_ID);
    }

    @Test
    public void REF_19466_UT_003_MLogWrapper_i_varargs() {
        FcaUserDataServiceLog.MLog.i(TEST_FUNC_ID, TEST_LOG_ID, TEST_INT_ARG, TEST_STRING_ARG, TEST_DOUBLE_ARG);

        verifyStatic(MLog.class);
        MLog.i(TEST_FUNC_ID, TEST_LOG_ID, TEST_INT_ARG, TEST_STRING_ARG, TEST_DOUBLE_ARG);
    }

    @Test
    public void REF_19466_UT_004_MLogWrapper_w() {
        FcaUserDataServiceLog.MLog.w(TEST_FUNC_ID, TEST_LOG_ID);

        verifyStatic(MLog.class);
        MLog.w(TEST_FUNC_ID, TEST_LOG_ID);
    }

    @Test
    public void REF_19466_UT_005_MLogWrapper_w_varargs() {
        FcaUserDataServiceLog.MLog.w(TEST_FUNC_ID, TEST_LOG_ID, TEST_INT_ARG, TEST_STRING_ARG, TEST_DOUBLE_ARG);

        verifyStatic(MLog.class);
        MLog.w(TEST_FUNC_ID, TEST_LOG_ID, TEST_INT_ARG, TEST_STRING_ARG, TEST_DOUBLE_ARG);
    }

    @Test
    public void REF_19466_UT_006_MLogWrapper_e() {
        FcaUserDataServiceLog.MLog.e(TEST_FUNC_ID, TEST_LOG_ID);

        verifyStatic(MLog.class);
        MLog.e(TEST_FUNC_ID, TEST_LOG_ID);
    }

    @Test
    public void REF_19466_UT_007_MLogWrapper_e_varargs() {
        FcaUserDataServiceLog.MLog.e(TEST_FUNC_ID, TEST_LOG_ID, TEST_INT_ARG, TEST_STRING_ARG, TEST_DOUBLE_ARG);

        verifyStatic(MLog.class);
        MLog.e(TEST_FUNC_ID, TEST_LOG_ID, TEST_INT_ARG, TEST_STRING_ARG, TEST_DOUBLE_ARG);
    }

    @Test
    public void REF_19466_UT_008_MLogWrapper_initialize() {
        List<LogFormat> logMessageFormats = new ArrayList<>();
        FcaUserDataServiceLog.MLog.initialize(TEST_FUNC_ID, logMessageFormats);

        verifyStatic(MLog.class);
        MLog.initialize(TEST_FUNC_ID, logMessageFormats);
    }

    @Test
    public void REF_19466_UT_009_MLogWrapper_terminate() {
        FcaUserDataServiceLog.MLog.terminate(TEST_FUNC_ID);

        verifyStatic(MLog.class);
        MLog.terminate(TEST_FUNC_ID);
    }

    @Test
    public void REF_19466_UT_010_createClasses() {
        FcaUserDataServiceLog fcaUserDataServiceLog = new FcaUserDataServiceLog();
        FcaUserDataServiceLog.MLog fcaUserDataServiceLogMLog = new FcaUserDataServiceLog.MLog();

        assertNotNull(fcaUserDataServiceLog);
        assertNotNull(fcaUserDataServiceLogMLog);
    }
}
