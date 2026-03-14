/**
 * @file       ClimateRearMessageHandlerTest.java
 * @brief      This file contains test implementation of ClimateRearMessageHandler class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */
package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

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

import static org.mockito.Mockito.*;

@RunWith(RobolectricTestRunner.class)
public class ClimateRearMessageHandlerTest {

    /**
     * Instance of ClimateRearMessageHandler.
     */
    @InjectMocks
    ClimateRearMessageHandler climateRearMessageHandler;

    /**
     * Instance of IClimateRearModelNotifier.
     */
    @Mock
    WeakReference<IClimateRearModelNotifier> mPresenterInstance;

    /**
     * Instance of IClimateRearModelNotifier.
     */
    @Mock
    IClimateRearModelNotifier mModelNotifier;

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
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Message handler method
     */
    @Test
    public void test_handleMessage() {
        when(msg.getData()).thenReturn(mBundle);
        when(mPresenterInstance.get()).thenReturn(mModelNotifier);
        int [] propertyType = {3002, 12, 53, 4, 54, 63, 48, 29, 46, 33, 34, 62, 80, 67, 24};
        for (int j : propertyType) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(j);
            climateRearMessageHandler.handleMessage(msg);
        }

        for (int j : propertyType) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(j);
            when(mBundle.getInt(Constants.KEY_STATUS)).thenReturn(Constants.FEATURE_NOT_AVAILABLE);
            climateRearMessageHandler.handleMessage(msg);
        }
    }
}

