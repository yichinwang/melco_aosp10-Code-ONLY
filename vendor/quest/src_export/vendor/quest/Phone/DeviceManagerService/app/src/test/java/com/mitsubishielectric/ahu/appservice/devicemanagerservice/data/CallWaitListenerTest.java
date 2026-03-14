/**
 * @file        CallWaitListenerTest.java
 * @brief       This file is for JUNIT testcases of CallWaitListener
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @brief This class is for JUNIT test cases of CallWaitListener
 *
 */
public class CallWaitListenerTest {

    /**
     * Instance of ConnectionPolicyManager
     */
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;


    /**
     * Instance of CallWaitListener
     */
    @Mock
    CallWaitListener callWaitListener;

    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp() {
        int connectionManagerId = 12;
        int profile = 15;
        MockitoAnnotations.initMocks(this);
        callWaitListener = new CallWaitListener(mConnectionPolicyManager,connectionManagerId,profile);
    }


    /**
     * @brief Method to test OnCallEnded()
     */
    @Test
    public void test_onCallEnded() throws Exception {
        callWaitListener.onCallEnded();
    }

    /**
     * @brief Method to test OnCallEnded() with ConnectionPolicyManager null
     */
    @Test
    public void test_onCallEnded_connectionPolicyManagerNull() throws Exception {
        int connectionManagerId = 12;
        int profile = 15;
        mConnectionPolicyManager = null;
        callWaitListener = new CallWaitListener(mConnectionPolicyManager,connectionManagerId,
                profile);
        callWaitListener.onCallEnded();
    }
}

