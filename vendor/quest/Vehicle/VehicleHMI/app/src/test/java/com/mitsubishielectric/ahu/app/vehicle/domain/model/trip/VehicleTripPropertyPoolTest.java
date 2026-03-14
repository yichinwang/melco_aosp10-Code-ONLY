/**
 * @file       VehicleTripPropertyPoolTest.java
 * @brief      This file contains test implementation of VehicleTripPropertyPool class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * @brief Test for VehicleTripPropertyPool class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class VehicleTripPropertyPoolTest {

    /**
     * Variable to store object of VehicleTripProperty
     */
    @Mock
    private VehicleTripProperty mTripView;

    /**
     * Variable to store object of VehicleTripProperty
     */
    @Mock
    private VehicleTripProperty mTripId;

    /**
     * Variable to store object of VehicleTripProperty
     */
    @Mock
    private VehicleTripProperty mChangedTripId;

    /**
     * Variable to store ArrayList of TripItem
     */
    @Mock
    private ArrayList<TripItem> mTripDetailList;

    /**
     * Variable to store object of VehicleTripPropertyPool
     */
    @Mock
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLoggerInstance;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripPropertyPool.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTripPropertyPool, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleTripPropertyPool.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        mVehicleTripPropertyPool = VehicleTripPropertyPool.getInstance();
    }

    @Test
    public void test_getInstance() {
        VehicleTripPropertyPool result = VehicleTripPropertyPool.getInstance();
        Assert.assertNotNull(result);
    }


    @Test
    public void test_getVehicleProperty() throws Exception {
        setPrivateMethod("getVehicleProperty", int.class);
    }


    @Test
    public void test_getTripDetailList() {
        mVehicleTripPropertyPool.getTripDetailList();

    }


    @Test
    public void test_getUnitKind() throws Exception {
        setPrivateMethod("getUnitKind", int.class);

    }

    @Test
    public void test_getObservable() {

        try {
            VehicleTripProperty result = mVehicleTripPropertyPool
                    .getObservable(VehicleHmiConstants.TripPropertyId.VEHICLE_TRIP_VIEW);
            Field fieldTripView = VehicleTripPropertyPool.class.getDeclaredField("mTripView");
            fieldTripView.setAccessible(true);
            VehicleTripProperty vehicleSettingsModel =
                    (VehicleTripProperty) fieldTripView.get(mVehicleTripPropertyPool);

            Assert.assertEquals(vehicleSettingsModel, result);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void test_setTripDetailList(){
        mVehicleTripPropertyPool.setTripDetailList(mTripDetailList);
        try {
            Field fieldTripList = VehicleTripPropertyPool.class.getDeclaredField("mTripDetailList");
            fieldTripList.setAccessible(true);
            ArrayList<TripItem> vehicleTripProperty =
                    (ArrayList<TripItem>) fieldTripList.get(mVehicleTripPropertyPool);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void test_setTripDetailList2() {
        mTripDetailList = new ArrayList<>();
        mTripDetailList.add(new TripItem(10, "10", 10));
        mVehicleTripPropertyPool.setTripDetailList(mTripDetailList);
        mVehicleTripPropertyPool.setTripDetailList(10, "100");

        try {
            Field fieldTripList = VehicleTripPropertyPool.class.getDeclaredField("mTripDetailList");
            fieldTripList.setAccessible(true);
            ArrayList<TripItem> vehicleTripProperty =
                    (ArrayList<TripItem>) fieldTripList.get(mVehicleTripPropertyPool);
            Assert.assertEquals("100", vehicleTripProperty.get(0).getPropertyValue());
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void test_setTripDetailUnit() {
        mTripDetailList = new ArrayList<>();
        mTripDetailList.add(new TripItem(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE, "10", 10));
        mVehicleTripPropertyPool.setTripDetailList(mTripDetailList);
        mVehicleTripPropertyPool.setTripDetailUnit(TripServiceInterfaceConstants.Kind.SPEED_UNIT, "100");

        try {
            Field fieldTripList = VehicleTripPropertyPool.class.getDeclaredField("mTripDetailList");
            fieldTripList.setAccessible(true);
            ArrayList<TripItem> vehicleTripProperty =
                    (ArrayList<TripItem>) fieldTripList.get(mVehicleTripPropertyPool);
            Assert.assertEquals(100, vehicleTripProperty.get(0).getPropertyUnitId());
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }
}
