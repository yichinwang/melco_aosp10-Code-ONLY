/**
 * @file       HvacPageTouchHandlerTest.java
 * @brief      This file contains test implementation of HvacPageTouchHandler class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static org.mockito.Mockito.when;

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
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

@RunWith(RobolectricTestRunner.class)
public class HvacPageTouchHandlerTest {

    @InjectMocks
    HvacPageTouchHandler mHvacPageTouchHandler;

    /**
     * Instance of the listener.
     */
    @Mock
    WeakReference<ITouchUpdater> mListenerWeakReference;

    /**
     * Instance of the Utility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    Bundle mBundle;

    @Mock
    Message msg;

    @Mock
    ITouchUpdater mListener;

    /**
     * @brief Private Method used to initialize the data members in AutoModelHandler class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mHvacPageTouchHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mHvacPageTouchHandler, value);
    }


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_handleMessage() throws Exception {
        setPrivateField("mLogUtility", mLogUtility);
        when(msg.getData()).thenReturn(mBundle);
        mHvacPageTouchHandler.handleMessage(msg);
        when(mBundle.getBoolean(Constants.TouchHandler.KEY_STATUS)).thenReturn(true);
        when(mListenerWeakReference.get()).thenReturn(mListener);
        mHvacPageTouchHandler.handleMessage(msg);
    }

}
