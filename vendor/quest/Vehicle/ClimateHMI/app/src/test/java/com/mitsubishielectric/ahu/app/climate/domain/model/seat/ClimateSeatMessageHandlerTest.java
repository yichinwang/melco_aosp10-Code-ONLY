package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;

@RunWith(RobolectricTestRunner.class)
public class ClimateSeatMessageHandlerTest {

    /**
     * Instance of IClimateSeatBaseModelNotify.
     */
    @Mock
    IClimateSeatBaseModelNotify presenter;

    /**
     * Instance of ClimateSeatMessageHandler.
     */
    @InjectMocks
    ClimateSeatMessageHandler mClimateSeatMessageHandler;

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
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(msg.getData()).thenReturn(mBundle);
        mClimateSeatMessageHandler =new ClimateSeatMessageHandler(presenter);
    }

    /**
     * @brief Method to check the testHandleMessage method.
     */
    @Test
    public void testHandleMessage() {
        doThrow(IllegalStateException.class).when(presenter).statusUpdateCompleted(Constants.STATUS_ON);
        int[] propertyType = {2000, 4000};
        for (int i = 0; i < propertyType.length; i++) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(propertyType[i]);
            when(mBundle.getInt(Constants.KEY_STATUS)).thenReturn(Constants.STATUS_ON);
            mClimateSeatMessageHandler.handleMessage(msg);
        }
    }
}

