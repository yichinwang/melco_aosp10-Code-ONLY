package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Bundle.class, Message.class})
public class ComfortWidgetMessageHandlerTest {

    /**
     * Instance of IComfortWidgetDetailsModelNotifier.
     */
    @Mock
    IComfortWidgetDetailsModelNotifier mPresenterInstance;

    /**
     * Instance of Message.
     */
    @Mock
    Message msg;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of ComfortWidgetMessageHandler.
     */
    @InjectMocks
    ComfortWidgetMessageHandler mComfortWidgetMessageHandler;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mComfortWidgetMessageHandler=new ComfortWidgetMessageHandler(mPresenterInstance);
    }

    /**
     * @brief Method to check the testHandleMessage method.
     */
    @Test
    public void test_handleMessage() {
        int[] propertyType = {21, 100, 102, 104, 106, 108, 110, 111, 105, 107, 101, 103, 109, 112};

        when(msg.getData()).thenReturn(mBundle);
        for (int i = 0; i < propertyType.length; i++) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(propertyType[i]);
            when(mBundle.getInt(Constants.KEY_STATUS)).thenReturn(propertyType[i]);
            mComfortWidgetMessageHandler.handleMessage(msg);
        }

        for (int i = 0; i < propertyType.length; i++) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(propertyType[i]);
            when(mBundle.getInt(Constants.KEY_STATUS)).thenReturn(Constants.FEATURE_NOT_AVAILABLE);
            mComfortWidgetMessageHandler.handleMessage(msg);
        }
    }
}

