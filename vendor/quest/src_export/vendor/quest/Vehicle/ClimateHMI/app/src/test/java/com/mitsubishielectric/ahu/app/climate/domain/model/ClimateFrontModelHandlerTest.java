/**
 * @file       ClimateFrontModelHandlerTest.java
 * @brief      This file contains test implementation of ClimateFrontModelHandler class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;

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

import android.os.Bundle;
import android.os.Message;

/**
 * @brief Test class for ClimateFrontModelHandlerTest.
 */
@RunWith(RobolectricTestRunner.class)
public class ClimateFrontModelHandlerTest {

    /**
     * Instance of the IClimateFrontModelNotify.
     */
    @Mock
    WeakReference<IClimateFrontModelNotify> mPresenterInstance;

    /**
     * Instance of the ClimateFrontModelHandler.
     */
    @InjectMocks
    ClimateFrontModelHandler climateFrontModelHandler;

    /**
     * Instance of the IClimateFrontModelNotify.
     */
    @Mock
    IClimateFrontModelNotify mIClimateFrontModelNotify;

    /**
     * Instance of the Message.
     */
    @Mock
    Message msg;

    /**
     * Instance of the Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief test case to run disableListener method.
     */
    @Test
    public void test_disableListener() {
        climateFrontModelHandler.disableListener();
    }

    /**
     * @brief test case to run enableListener method.
     */
    @Test
    public void test_enableListener() {
        climateFrontModelHandler.enableListener(mIClimateFrontModelNotify);
    }

    /**
     * @brief test case to run handleMessage method.
     */
    @Test
    public void test_handleMessage() {
        when(msg.getData()).thenReturn(mBundle);
        when(mPresenterInstance.get()).thenReturn(mIClimateFrontModelNotify);
        int [] propertyType = {11, 1, 2, 15, 10, 5, 13, 14, 3, 23, 6, 7, 8, 25, 24, 19, 18, 22, 20, 21, 35, 36, 3001};
        for (int j : propertyType) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(j);
            climateFrontModelHandler.handleMessage(msg);
        }

        for (int j : propertyType) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(j);
            when(mBundle.getInt(KEY_STATUS)).thenReturn(Constants.FEATURE_NOT_AVAILABLE);
            climateFrontModelHandler.handleMessage(msg);
        }
    }

}

