package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import android.os.Bundle;
import android.os.Message;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;

import static org.mockito.Mockito.*;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;

@RunWith(RobolectricTestRunner.class)
public class ClimateRearBaseHandlerTest {

    /**
     * Instance of the IClimateRearBaseModelNotifier.
     */
    @Mock
    WeakReference<IClimateRearBaseModelNotifier> mPresenterInstance;

    /**
     * Instance of the IClimateRearBaseModelNotifier.
     */
    @Mock
    IClimateRearBaseModelNotifier iClimateRearBaseModelNotifier;

    /**
     * Instance of the ClimateRearBaseHandler.
     */
    @InjectMocks
    ClimateRearBaseHandler climateRearBaseHandler;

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
    }

    /**
     * @brief Message handler method
     */
    @Test
    public void test_handleMessage() throws Exception {
        when(msg.getData()).thenReturn(mBundle);
        when(mPresenterInstance.get()).thenReturn(iClimateRearBaseModelNotifier);
        int [] propertyType = {12, 66};
        for (int j : propertyType) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(j);
            climateRearBaseHandler.handleMessage(msg);
        }
    }
}

