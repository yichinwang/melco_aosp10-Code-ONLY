/**
 * @file      DdServiceEventListenerTest.java
 * @brief     Test class for DdServiceEventListener
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief test class for DdServiceEventHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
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
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        ddServiceEventListener =new DdServiceEventListener(mDdServiceEventHandler);

    }

    /**
     * @brief test method to notify the driver distraction state changed
     */
    @Test
    public void testOnStateChanged_if() throws Exception {
        ddServiceEventListener.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }

    @Test
    public void testOnStateChanged_else() throws Exception {
        ddServiceEventListener =new DdServiceEventListener(null);
        ddServiceEventListener.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);
    }
}
