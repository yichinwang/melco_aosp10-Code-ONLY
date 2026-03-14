/**
 * @file        DdServiceEventListenerTest.java
 * @brief       test class for DdServiceEventListener.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for DdServiceEventListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class DdServiceEventListenerTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of DdServiceEventListener.
     */
    @Mock
    DdServiceEventListener mDdServiceEventListener;

    /**
     * Instance of DdServiceEventHandler.
     */
    @Mock
    DdServiceEventHandler mDdServiceEventHandler;

    /**
     * @brief method which runs before the test begins.
     */
    @Before
    public void setup() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mDdServiceEventListener = new DdServiceEventListener(mDdServiceEventHandler);
    }


    /**
     * @brief method to test onStateChanged().
     */
    @Test
    public void test_onStateChanged_if() throws Exception {
        mDdServiceEventListener.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field ddServiceEventHandler = DdServiceEventListener.class.getDeclaredField("mDdServiceEventHandler");
        ddServiceEventHandler.setAccessible(true);
        ddServiceEventHandler.set(mDdServiceEventListener,null);
        mDdServiceEventListener.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }
}