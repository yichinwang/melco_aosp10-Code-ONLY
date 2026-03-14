package com.mitsubishielectric.ahu.app.climate.domain.model;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;


/**
 * @brief Test class for HvacServiceInitialState.
 *
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimatePropertyPool.class})
public class HvacServiceInitialStateTest {

    /**
     * Instance of IHvacServiceInterface.
     */
    @Mock
    IHvacServiceInterface mHvacServiceInterface;

    /**
     * Instance of HvacServiceInitialState.
     */
    @InjectMocks
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of ClimatePropertyPool.
     */
    @Mock
    ClimatePropertyPool mClimatePropertyPool;

    /**
     * Instance of IUtil.
     */
    @Mock
    IUtil mIUtil;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief test case to run setHvacServiceInterface method.
     */
    @Test
    public void test_setHvacServiceInterface() {
        mHvacServiceInitialState.setHvacServiceInterface(null);
    }

    /**
     * @brief test case to run updateAirFlowAuto method.
     */
    @Test
    public void test_updateAirFlowAuto() {
        mHvacServiceInitialState.updateAirFlowAuto();
    }

    /**
     * @brief test case to run updateAirFlowAuto method with triModeAvailability true.
     */
    @Test
    public void test_updateAirFlowAuto_triModeAvailabilityTrue() {
        PowerMockito.mockStatic(ClimatePropertyPool.class);
        ClimateProperty climateProperty = Mockito.mock(ClimateProperty.class);
        Mockito.when(ClimatePropertyPool.getInstance()).thenReturn(mClimatePropertyPool);
        Mockito.when(mClimatePropertyPool.getObservable(Mockito.anyInt()))
                .thenReturn(climateProperty);
        Mockito.when(climateProperty.getAvailability()).thenReturn(true);
        mHvacServiceInitialState.updateAirFlowAuto();
    }

    /**
     * @brief test case to run updateRearAirFlowAuto method.
     */
    @Test
    public void test_updateRearAirFlowAuto() {
        mHvacServiceInitialState.updateRearAirFlowAuto();
    }

    /**
     * @brief test case to run disableAirFlowAuto method.
     */
    @Test
    public void test_disableAirFlowAuto() {
        mHvacServiceInitialState.disableAirFlowAuto(0, true);
    }

    /**
     * @brief test case to run disableAirFlowAuto method with isTriMode false.
     */
    @Test
    public void test_disableAirFlowAuto_isTriModeFalse() {
        mHvacServiceInitialState.disableAirFlowAuto(0, false);
    }

    /**
     * @brief test case to run disableRearAirFlowAuto method.
     */
    @Test
    public void test_disableRearAirFlowAuto() {
        mHvacServiceInitialState.disableRearAirFlowAuto(0);
    }

    /**
     * @brief test case to run updateTriModeStatus method.
     */
    @Test
    public void test_updateTriModeStatus() throws Exception {
        Method method = mHvacServiceInitialState.getClass()
                .getDeclaredMethod("updateTriModeStatus", int.class);
        method.setAccessible(true);
        for (int i=0; i<=14; i+=2) {
            method.invoke(mHvacServiceInitialState, i);
        }
    }

    /**
     * @brief test case to run updateAirFlowModeStatus method.
     */
    @Test
    public void test_updateAirFlowModeStatus() throws Exception {
        Method method = mHvacServiceInitialState.getClass()
                .getDeclaredMethod("updateAirFlowModeStatus", int.class);
        method.setAccessible(true);
        int[] status = {0, 1, 2, 4, 6, 8, 15};
        for (int i : status) {
            method.invoke(mHvacServiceInitialState, i);
            if(i == 8){
                i = 13;
            }
        }
    }

    /**
     * @brief test case to run updateRearModeStatus method.
     */
    @Test
    public void test_updateRearModeStatus() throws Exception {
        Method method = mHvacServiceInitialState.getClass()
                .getDeclaredMethod("updateRearModeStatus", int.class, boolean.class);
        method.setAccessible(true);
        int[] status = {0, 2, 4, 6 };
        when(mIUtil.isPnetArchitecture()).thenReturn(true);
        for (int i :status) {
            method.invoke(mHvacServiceInitialState, i, true);
        }
        when(mIUtil.isPnetArchitecture()).thenReturn(false);
        for (int i :status) {
            method.invoke(mHvacServiceInitialState, i, true);
        }
    }

    /**
     * @brief test case to run updateCurrentStatus method.
     */
    @Test
    public void test_updateCurrentStatus() throws Exception {
        List<ClimateProperty> propertyList = new ArrayList<>();
        ClimateProperty property = Mockito.mock(ClimateProperty.class);
        propertyList.add(property);
        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);
        assertNotNull(temperatureValue);
        mHvacServiceInitialState.updateCurrentStatus(propertyList);
    }

    /**
     * @brief test case to run updateCurrentStatus method with paramter null.
     */
    @Test
    public void test_updateCurrentStatus_parameterNull() throws Exception {
        mHvacServiceInitialState.updateCurrentStatus(null);
    }

    /**
     * @brief test case to run updateAvailabilityState method.
     */
    @Test
    public void test_updateAvailabilityState() throws Exception {
        mHvacServiceInitialState.updateAvailabilityState();
    }

    /**
     * @brief test case to run updateAvailabilityState method with HvacServiceInterface
     * instance null.
     */
    @Test
    public void test_updateAvailabilityState_hvacServiceInterfaceNull() throws Exception {
        Field privateField = mHvacServiceInitialState.getClass().getDeclaredField(
                "mHvacServiceInterface");
        privateField.setAccessible(true);
        privateField.set(mHvacServiceInitialState, null);
        mHvacServiceInitialState.updateAvailabilityState();
    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(mHvacServiceInitialState.getInstance());
    }

    /**
     * @brief test case to run updateCurrentState method.
     */
    @Test
    public void test_updateCurrentState() throws Exception {
        ClimateProperty property = Mockito.mock(ClimateProperty.class);
        int [] featureId = {1, 2, 3, 4, 5, 6, 23, 24, 5, 10, 15, 14, 13, 25, 35, 36, 37, 53, 54, 66,
               67,  12, 29, 46, 47, 48, 63, 11, 3001, 3002, 3003};
        Method method = mHvacServiceInitialState.getClass()
                .getDeclaredMethod("updateCurrentState", ClimateProperty.class);
        method.setAccessible(true);

        for (int i=0; i < featureId.length; i++){
            when(property.getPropertyType()).thenReturn(featureId[i]);
            method.invoke(mHvacServiceInitialState, property);
        }
    }

    /**
     * @brief test case to run updateCurrentState method with isAvailable true.
     */
    @Test
    public void test_updateCurrentState_isAvailableTrue() throws Exception {
        ClimateProperty property = Mockito.mock(ClimateProperty.class);
        when(property.getAvailability()).thenReturn(true);
        int [] featureId = {1, 2, 3, 4, 5, 6, 23, 24, 5, 10, 15, 14, 13, 25, 35, 36, 37, 53, 54,
                66, 67, 12, 29, 46, 47, 48, 63, 11, 3001, 3002, 3003};
        Method method = mHvacServiceInitialState.getClass()
                .getDeclaredMethod("updateCurrentState", ClimateProperty.class);
        method.setAccessible(true);

        for (int i=0; i < featureId.length; i++){
            when(property.getPropertyType()).thenReturn(featureId[i]);
            method.invoke(mHvacServiceInitialState, property);
        }
    }
}
