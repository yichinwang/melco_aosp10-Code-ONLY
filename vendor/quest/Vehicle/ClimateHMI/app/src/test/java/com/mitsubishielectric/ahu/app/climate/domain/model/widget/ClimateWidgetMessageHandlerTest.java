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
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;

import java.lang.ref.WeakReference;


@RunWith(RobolectricTestRunner.class)
public class ClimateWidgetMessageHandlerTest {

    /**
     * Instance of IClimateWidgetDetailsModelNotifier.
     */
    @Mock
    WeakReference<IClimateWidgetDetailsModelNotifier> mPresenterInstance;

    /**
     * Instance of IClimateWidgetDetailsModelNotifier.
     */
    @Mock
    IClimateWidgetDetailsModelNotifier mIClimateWidgetDetailsModelNotifier;

    /**
     * Instance of ClimateWidgetMessageHandler.
     */
    @InjectMocks
    ClimateWidgetMessageHandler mClimateWidgetMessageHandler;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;


    @Mock
    Message msg;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(msg.getData()).thenReturn(mBundle);
        when(mPresenterInstance.get()).thenReturn(mIClimateWidgetDetailsModelNotifier);
    }

    @Test
    public void test_handleMessage() throws Exception {
        int[] propertyType = {2, 10, 3, 6, 7, 8, 19, 18, 22, 20, 21, 35, 36, 11, 3001};
        for (int i = 0; i < propertyType.length; i++) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(propertyType[i]);
            when(mBundle.getInt(Constants.KEY_STATUS)).thenReturn(propertyType[i]);
            mClimateWidgetMessageHandler.handleMessage(msg);
        }
        for (int i = 0; i < propertyType.length; i++) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(propertyType[i]);
            when(mBundle.getInt(Constants.KEY_STATUS)).thenReturn(Constants.FEATURE_NOT_AVAILABLE);
            mClimateWidgetMessageHandler.handleMessage(msg);
        }
    }
}

