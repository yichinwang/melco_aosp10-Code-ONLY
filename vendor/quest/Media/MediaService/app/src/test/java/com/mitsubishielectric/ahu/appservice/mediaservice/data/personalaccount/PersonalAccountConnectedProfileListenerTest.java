/**
 * @file        PersonalAccountCloudDataManagerTest.java
 * @brief       This file contains the Junit test cases for PersonalAccountManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import static org.mockito.Mockito.mock;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
public class PersonalAccountConnectedProfileListenerTest {

    /**
     * Variable store mock object of PersonalAccountConnectedProfileListener
     */
    @Mock
    PersonalAccountConnectedProfileListener mPersonalAccountConnectedProfileListener;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() throws Exception {
        mPersonalAccountConnectedProfileListener = new PersonalAccountConnectedProfileListener();
        Whitebox.setInternalState(mPersonalAccountConnectedProfileListener, "mListener", mock(PersonalAccountConnectedProfileListener.IPersonalAccountConnectedProfileListener.class));
    }

    /**
     * @brief Method for testing notifyProfilePropertyChangeFromCloud method.
     */
    @Test
    public void test_notifyProfilePropertyChangeFromCloud() throws Exception {
        mPersonalAccountConnectedProfileListener.notifyProfilePropertyChangeFromCloud("");
    }

    /**
     * @brief Method for testing notifyProfilePropertyChanges method.
     */
    @Test
    public void test_notifyProfilePropertyChanges() throws Exception {
        mPersonalAccountConnectedProfileListener.notifyProfilePropertyChanges(1);
    }

    /**
     * @brief Method for testing register method.
     */
    @Test
    public void test_register() throws Exception {
        mPersonalAccountConnectedProfileListener.register(mock(PersonalAccountConnectedProfileListener.IPersonalAccountConnectedProfileListener.class));
    }
}