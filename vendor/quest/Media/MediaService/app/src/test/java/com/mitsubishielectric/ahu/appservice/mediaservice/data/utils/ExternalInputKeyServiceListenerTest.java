/**
 * @file        ExternalInputKeyServiceListenerTest.java
 * @brief       This file contains the Junit test cases for ExternalInputKeyServiceListener class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static org.mockito.Mockito.mock;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
public class ExternalInputKeyServiceListenerTest {

    /**
     * Variable for holding mock instance of ExternalInputKeyServiceListener
     */
    @Mock
    ExternalInputKeyServiceListener externalInputKeyServiceListener;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() throws Exception {
        externalInputKeyServiceListener = new ExternalInputKeyServiceListener();
        Whitebox.setInternalState(externalInputKeyServiceListener, "mListener", mock(ExternalInputKeyServiceListener.IExternalInputKeyServiceListener.class));
    }

    /**
     * @brief Method for testing registerEikServiceCallbackListener method.
     */
    @Test
    public void test_registerEikServiceCallbackListener() throws Exception {
        externalInputKeyServiceListener.registerEikServiceCallbackListener(mock(ExternalInputKeyServiceListener.IExternalInputKeyServiceListener.class));
    }

    /**
     * @brief Method for testing onKeyCB method.
     */
    @Test
    public void test_onKeyCB() throws Exception {
        externalInputKeyServiceListener.onKeyCB(1, 1, 1);
    }

    /**
     * @brief Method for testing onKeyLongPressCB method.
     */
    @Test
    public void test_onKeyLongPressCB() throws Exception {
        externalInputKeyServiceListener.onKeyLongPressCB(1);
    }

    /**
     * @brief Method for testing onKeyShortPressCB method.
     */
    @Test
    public void test_onKeyShortPressCB() throws Exception {
        externalInputKeyServiceListener.onKeyShortPressCB(1);
    }
}