package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortFeature;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Test class for ComfortServiceInitialState.
 *
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimatePropertyPool.class})
public class ComfortServiceInitialStateTest {

    /**
     * Instance of ComfortServiceInitialState.
     */
    @InjectMocks
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of IComfortSeatServiceInterface.
     */
    @Mock
    IComfortSeatServiceInterface mServiceInterface;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Private Method used to initialize the data members.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mComfortServiceInitialState.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mComfortServiceInitialState, value);
    }

    /**
     * @brief test case to run setComfortServiceInterface method.
     */
    @Test
    public void test_setComfortServiceInterface() throws Exception {
        setPrivateField("mServiceInterface", mServiceInterface);
        mComfortServiceInitialState.setComfortServiceInterface(mServiceInterface);
    }

    /**
     * @brief test case to run updateAvailabilityState method.
     */
    @Test
    public void test_updateAvailabilityState() throws Exception {
        setPrivateField("mServiceInterface", mServiceInterface);
        mComfortServiceInitialState.updateAvailabilityState();
    }

    /**
     * @brief test case to run updateAvailabilityState method.
     */
    @Test
    public void test_updateAvailabilityState_null() throws Exception {
        setPrivateField("mServiceInterface", null);
        mComfortServiceInitialState.updateAvailabilityState();
    }
    
    /**
     * @brief test case to run updateStatus method.
     */
    @Test
    public void test_updateStatus() throws Exception {
        ClimateProperty property = Mockito.mock(ClimateProperty.class);
        int [] featureId = {1, 2, 3, 100, 102,104, 106, 108, 4000};
        Method method = mComfortServiceInitialState.getClass()
                .getDeclaredMethod("updateStatus", ClimateProperty.class);
        method.setAccessible(true);
        for (int i= 0; i < featureId.length; i++){
            when(property.getPropertyType()).thenReturn(featureId[i]);
            method.invoke(mComfortServiceInitialState, property);
        }
    }

    /**
     * @brief test case to run updateStatus method.
     */
    @Test
    public void test_updateStatus_featureUnavialable() throws Exception {
        ClimateProperty property = Mockito.mock(ClimateProperty.class);
        int [] featureId = {1, 2, 3, 100, 102,104, 106, 108, 4000};
        Method method = mComfortServiceInitialState.getClass()
                .getDeclaredMethod("updateStatus", ClimateProperty.class);
        method.setAccessible(true);
        when(property.getAvailability()).thenReturn(true);
        when(mServiceInterface.getHeatedSeatWorkingCondition()).thenReturn(false);
        when(mServiceInterface.getVentedSeatWorkingCondition()).thenReturn(false);
        when(mServiceInterface.getHeatedSteeringWorkingCondition()).thenReturn(false);
        for (int i= 0; i < featureId.length; i++){
            when(property.getPropertyType()).thenReturn(featureId[i]);
            method.invoke(mComfortServiceInitialState, property);
        }
    }

    /**
     * @brief test case to run updateStatus method.
     */
    @Test
    public void test_updateStatus_isAvailableTrue() throws Exception {
        ClimateProperty property = Mockito.mock(ClimateProperty.class);
        int [] featureId = {1, 2, 3, 100, 102,104, 106, 108, 4000};
        when(property.getAvailability()).thenReturn(true);
        when(mServiceInterface.getHeatedSeatWorkingCondition()).thenReturn(true);
        when(mServiceInterface.getVentedSeatWorkingCondition()).thenReturn(true);
        when(mServiceInterface.getHeatedSteeringWorkingCondition()).thenReturn(true);
        Method method = mComfortServiceInitialState.getClass()
                .getDeclaredMethod("updateStatus", ClimateProperty.class);
        method.setAccessible(true);
        for (int i= 0; i < featureId.length; i++){
            when(property.getPropertyType()).thenReturn(featureId[i]);
            method.invoke(mComfortServiceInitialState, property);
        }
    }
    
    /**
     * @brief test case to run updateCurrentStatus method with paramter null.
     */
    @Test
    public void test_updateCurrentStatus_parameterNull() throws Exception {
        mComfortServiceInitialState.updateCurrentState(null);
    }

    /**
     * @brief test case to run updateCurrentStatus method.
     */
    @Test
    public void test_updateCurrentState() throws Exception {
        mComfortServiceInitialState.updateCurrentState(Arrays.<ClimateProperty>asList(
                new ClimateProperty(0, 0)));
    }
}
