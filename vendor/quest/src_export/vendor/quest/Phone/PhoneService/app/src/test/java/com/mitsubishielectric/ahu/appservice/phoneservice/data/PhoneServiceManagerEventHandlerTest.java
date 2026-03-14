/**
 * @file       PhoneServiceManagerEventHandlerTest.java
 * @brief      Test class for PhoneServiceManagerEventHandler.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.os.Message;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief Class used to test PhoneServiceManagerEventHandler.
 */
public class PhoneServiceManagerEventHandlerTest {


    /**
     * instance of PhoneServiceManagerEventHandler.
     */
    @InjectMocks
    PhoneServiceManagerEventHandler mPhoneServiceManagerEventHandler;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test handleMessage.
     */
    @Test
    public void test_handleMessage() throws Exception {
        Message msg = Mockito.mock(Message.class);
        mPhoneServiceManagerEventHandler.handleMessage(msg);
    }
}

