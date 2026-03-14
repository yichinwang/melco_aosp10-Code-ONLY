/**
 * @file        DeviceManagerServiceTest.java
 * @brief       This file is for JUNIT testcases of DeviceManagerService
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.Message;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is for JUNIT testcases of PhoneServiceEventHandler
 *
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PhoneServiceEventHandler.class})
public class PhoneServiceEventHandlerTest {

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of PhoneCallbackManagerModel collection
     */
    @Mock
    WeakReference<PhoneCallbackManagerModel> mPhoneCallbackManagerModel;

    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel1;

    /**
     * Instance of PhoneServiceEventHandler
     */
    @InjectMocks
    PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        suppress(constructor(PhoneServiceEventHandler.class));
        mPhoneServiceEventHandler = new PhoneServiceEventHandler(mPhoneCallbackManagerModel1);
        PhoneCallbackManagerModel phoneCallbackManagerModel = Mockito.mock(PhoneCallbackManagerModel.class);
        WeakReference<PhoneCallbackManagerModel> phoneCallbackManagerModelWeakReference
                = new WeakReference<>(phoneCallbackManagerModel);
        Field field = mPhoneServiceEventHandler.getClass().getDeclaredField("mPhoneCallbackManagerModel");
        field.setAccessible(true);
        field.set(mPhoneServiceEventHandler, phoneCallbackManagerModelWeakReference);
    }

    /**
     * @brief Test case for HandleMessage
     */
    @Test
    public void test_handleMessage() throws Exception {
        Message msg=new Message();
        msg.what=4;
        mPhoneServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test case for HandleMessage else case
     */
    @Test
    public void test_handleMessageElseCase() throws Exception {
        Message msg = new Message();
        msg.what = 2;
        mPhoneServiceEventHandler.handleMessage(msg);
    }


    /**
     * @brief Test case for PhoneCallbackManagerModel null case
     */
    @Test
    public void test_handleMessagePCMMNullCase() throws Exception {
        PhoneCallbackManagerModel phoneCallbackManagerModel = null;
        WeakReference<PhoneCallbackManagerModel> phoneCallbackManagerModelWeakReference
                = new WeakReference<>(phoneCallbackManagerModel);
        Field field = mPhoneServiceEventHandler.getClass().getDeclaredField("mPhoneCallbackManagerModel");
        field.setAccessible(true);
        field.set(mPhoneServiceEventHandler, phoneCallbackManagerModelWeakReference);
        Message msg = new Message();
        msg.what = 2;
        mPhoneServiceEventHandler.handleMessage(msg);

    }

    /**
     * @brief Test case for HandleMessage() with mPhoneCallbackManagerModel1 is null
     */
    @Test
    public void test_handleMessage_parameterNull() throws Exception {
        Message msg=new Message();
        msg.what=4;
        mPhoneServiceEventHandler.handleMessage(msg);
    }
}
