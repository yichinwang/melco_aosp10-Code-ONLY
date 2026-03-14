/**
 * @file      PersonalAccountServiceEventHandlerTest.java
 * @brief     Test class for PersonalAccountServiceEventHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.Message;

import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;

import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  PersonalAccountServiceEventHandler.
 */
@RunWith(RobolectricTestRunner.class)
public class PersonalAccountServiceEventHandlerTest {

    /**
     * Instance of PersonalAccountServiceEventHandler class.
     */
    @InjectMocks
    PersonalAccountServiceEventHandler personalAccountServiceEventHandler;

    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test function used to test HandleMessage
     */
    @Test
    public void test_handleMessage() throws Exception {
        personalAccountServiceEventHandler = new PersonalAccountServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = 4;
        personalAccountServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test function used to test HandleMessage when phone callback manager is null
     */
    @Test
    public void test_handleMessageNull() throws Exception {
        personalAccountServiceEventHandler = new PersonalAccountServiceEventHandler(null);
        Message msg = new Message();
        msg.what = 4;
        personalAccountServiceEventHandler.handleMessage(msg);
    }
}