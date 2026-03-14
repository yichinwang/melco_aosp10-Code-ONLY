/**
 * @file      DdServiceEventListenerTest.java
 * @brief     Test class for DdServiceEventListener
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

/**
 * @brief test class for DdServiceEventHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DdServiceEventHandler.class})
public class DdServiceEventListenerTest {


    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of DdServiceEventHandler.
     */
    @Mock
    DdServiceEventHandler mDdServiceEventHandler;

    /**
     * Instance of DdServiceEventListener.
     */

    DdServiceEventListener ddServiceEventListener;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);

        ddServiceEventListener =new DdServiceEventListener(mDdServiceEventHandler);

    }

    /**
     * @brief test method to notify the driver distraction state changed
     */
    @Test
    public void testOnStateChanged() throws Exception {
        ddServiceEventListener.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }
}
