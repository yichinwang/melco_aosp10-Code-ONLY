/**
 * @file        PersonalAccountCloudDataManagerTest.java
 * @brief       This file contains the Junit test cases for PersonalAccountManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import static org.mockito.Mockito.mock;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
public class PersonalAccountListenerTest {

    /**
     * Variable store mock object of PersonalAccountListener
     */
    @Mock
    PersonalAccountListener mPersonalAccountListener;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() throws Exception {
        mPersonalAccountListener = new PersonalAccountListener();
        Whitebox.setInternalState(mPersonalAccountListener, "mListener", mock(PersonalAccountListener.IPersonalAccountListener.class));
    }

    /**
     * @brief Method for testing register method.
     */
    @Test
    public void test_register() throws Exception {
        mPersonalAccountListener.register(mock(PersonalAccountListener.IPersonalAccountListener.class));
    }

    /**
     * @brief Method for testing notifyPersonalAccountChange method.
     */
    @Test
    public void test_notifyPersonalAccountChange() throws Exception {
        mPersonalAccountListener.notifyPersonalAccountChange(1);
    }
}