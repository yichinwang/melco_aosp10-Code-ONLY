package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest(ClimateDriverSeatHandler.class)
public class ClimateDriverSeatHandlerTest {

    /**
     * Instance of IClimateDriverSeatModelNotify.
     */
    @Mock
    IClimateDriverSeatModelNotify mUpdater;

    /**
     * Instance of ClimateDriverSeatHandler.
     */
    ClimateDriverSeatHandler climateDriverSeatHandler;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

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
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = climateDriverSeatHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(climateDriverSeatHandler, value);
    }

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        IClimateDriverSeatModelNotify updater = null;
        suppress(constructor(ClimateDriverSeatHandler.class));
        climateDriverSeatHandler=new ClimateDriverSeatHandler(mUpdater);
        setPrivateField("mUpdater", mUpdater);
    }

    /**
     * @brief test case to run handleMessage method.
     */
    @Test
    public void test_handleMessage() throws Exception {
        when(msg.getData()).thenReturn(mBundle);
        setPrivateField("mLogUtility", mLogUtility);
        int [] propertyType = {100, 102, 104, 106, 108, 110, 111, 112, 105, 107, 101, 103, 109};
        for(int i=0; i < propertyType.length; i++) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(propertyType[i]);
            climateDriverSeatHandler.handleMessage(msg);
        }
    }

    @Test
    public void test_handleMessage_Feature_Not_Available() throws Exception {
        when(msg.getData()).thenReturn(mBundle);
        setPrivateField("mLogUtility", mLogUtility);
        int [] propertyType = {100, 102, 104, 106, 108, 110, 111, 112, 105, 107, 101, 103, 109};
        when(mBundle.getInt(Constants.KEY_STATUS)).thenReturn(-99);
        for(int i=0; i < propertyType.length; i++) {
            when(mBundle.getInt(Constants.KEY_PROPERTY_TYPE)).thenReturn(propertyType[i]);
            climateDriverSeatHandler.handleMessage(msg);
        }
    }

    @Test
    public void test_getDriverSeatZone() throws  Exception{
        Method method = climateDriverSeatHandler.getClass().getDeclaredMethod(
                "getDriverSeatZone");
        method.setAccessible(true);
        method.invoke(climateDriverSeatHandler);
    }
}

