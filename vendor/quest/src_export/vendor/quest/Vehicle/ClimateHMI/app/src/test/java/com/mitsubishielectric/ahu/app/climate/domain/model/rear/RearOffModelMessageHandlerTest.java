/**
 * @file       RearOffModelMessageHandlerTest.java
 * @brief      This file contains test implementation of RearOffModelMessageHandler class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import static org.mockito.Mockito.when;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;

@RunWith(RobolectricTestRunner.class)
public class RearOffModelMessageHandlerTest {

    /**
     * Instance of RearOffModelMessageHandler.
     */
    @InjectMocks
    RearOffModelMessageHandler mRearOffModelMessageHandler;

    /**
     * Instance of IRearOffModelNotifier.
     */
    @Mock
    IRearOffModelNotifier mIRearOffModelNotifier;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Message.
     */
    @Mock
    Message msg;

    /**
     * Instance of IRearOffModelNotifier.
     */
    @Mock
    WeakReference<IRearOffModelNotifier> mPresenterInstance;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief test case to run handleMessage method.
     */
    @Test
    public void test_handleMessage() throws Exception {
        when(msg.getData()).thenReturn(mBundle);
        when(mPresenterInstance.get()).thenReturn(mIRearOffModelNotifier);
        int [] propertyType = {15, 14, 54};
        for (int j : propertyType) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(j);
            mRearOffModelMessageHandler.handleMessage(msg);
        }
    }
}
