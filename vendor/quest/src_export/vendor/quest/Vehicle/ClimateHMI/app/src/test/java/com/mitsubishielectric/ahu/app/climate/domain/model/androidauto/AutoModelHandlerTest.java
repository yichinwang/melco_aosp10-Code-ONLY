/**
 *@file       AutoModelHandlerTest.java
 * @brief      This file contains test implementation of AutoModelHandler class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Binet B.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.androidauto;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Class to do the unit testing of the class AutoModelHandler.
 */
@RunWith(RobolectricTestRunner.class)
public class AutoModelHandlerTest {

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of the AutoModelHandler.
     */
    @InjectMocks
    AutoModelHandler mAutoModelHandler;

    /**
     * Instance of IhvacAutoModelNotifier.
     */
    @Mock
    IhvacAutoModelNotifier mIhvacAutoModelNotifier;

    /**
     * Instance of IhvacAutoModelNotifier.
     */
    @Mock
    WeakReference<IhvacAutoModelNotifier> mPresenterInstance;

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
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        when(msg.getData()).thenReturn(mBundle);
    }

    /**
     * @brief Private Method used to initialize the data members in AutoModelHandler class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) {
        Whitebox.setInternalState(mAutoModelHandler, fieldName, value);
    }

    /**
     * @brief test case to run enableListener method.
     */
    @Test
    public void test_enableListener() {
        mAutoModelHandler.enableListener(mIhvacAutoModelNotifier);
    }

    /**
     * @brief test case to run disableListener method.
     */
    @Test
    public void test_disableListener() {
        mAutoModelHandler.disableListener();
    }

    /**
     * @brief test case to run handleMessage method.
     */
    @Test
    public void test_handleMessage() throws Exception {
        setPrivateField("mLogUtility", mLogUtility);
        PowerMockito.stub(method(LogUtility.class, "isUnitTest"))
                .toReturn(true);
        when(mPresenterInstance.get()).thenReturn(mIhvacAutoModelNotifier);
        int [] propertyType = {57, 3003, 11, 0};
        for (int j : propertyType) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(j);
            mAutoModelHandler.handleMessage(msg);
        }
    }

    /**
     * @brief test case to run handleMessage method.
     */
    @Test
    public void test_handleMessage_nullPeristance() {
        setPrivateField("mPresenterInstance", null);
        when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(0);
        mAutoModelHandler.handleMessage(msg);
    }
}

