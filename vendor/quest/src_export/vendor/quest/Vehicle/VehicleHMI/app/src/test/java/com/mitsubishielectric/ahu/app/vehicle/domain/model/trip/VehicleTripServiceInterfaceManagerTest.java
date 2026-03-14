/**
 * @file       VehicleTripServiceInterfaceManagerTest.java
 * @brief      This file contains test implementation of VehicleTripServiceInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.VehicleServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTripServiceInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ITripServiceListener.Stub.class, Util.class, TripServiceInterfaceManager.class,
        VehicleServiceInterfaceManager.class, VehicleTripServiceInterfaceManager.class,
        ExtSrvManager.class, KeyPriorityPair.class, IExternalInputKeyServiceListener.Stub.class,
        VsmServiceInterfaceManager.class, ExternalInputKeyServiceInterfaceManager.class,
        LogUtility.class})
public class VehicleTripServiceInterfaceManagerTest {


    /**
     * Variable to store object of ITripServiceInterface
     */

    @Mock
    private ITripServiceInterface mTripServiceInterface;

    /**
     * Variable to store object of VehicleTripProperty
     */
    @Mock
    private VehicleTripProperty mTripId;

    /**
     * Variable to store object of VehicleTripPropertyPool
     */
    @Mock
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * Variable to store object of VehicleMainModel
     */
    @Mock
    private VehicleMainModel mVehicleMainModel;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    private Context mContext;

    @Mock
    Util sUtil;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLoggerInstance;


    /**
     * Variable to store object of SystemSettingsInterfaceManager
     */

    private VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager;

    /**
     * @brief Private Method used to initialize the data members in VehicleTripDetailModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTripServiceInterfaceManager, value);

    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        whenNew(Util.class).withNoArguments().thenReturn(sUtil);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        mVehicleTripServiceInterfaceManager = VehicleTripServiceInterfaceManager.getInstance();
        mVehicleTripPropertyPool =  VehicleTripPropertyPool.getInstance();
        mContext = mock(Context.class);
        setPrivateField("mTripServiceInterface",mTripServiceInterface);
        when(mTripServiceInterface.getTripBTravelTimeHour()).thenReturn(2);
        when(mTripServiceInterface.getTripBTravelTimeMinute()).thenReturn(5);
        when(mTripServiceInterface.getTripBTravelTimeSecond()).thenReturn(50);
        setPrivateField("mUtil",sUtil);
        when(sUtil.convertToString(anyString())).thenReturn("-999");
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleTripServiceInterfaceManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        VehicleTripServiceInterfaceManager result = VehicleTripServiceInterfaceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test addMainModelNotifyListener() method.
     */
    @Test
    public void test_addMainModelNotifyListener() {
        mVehicleTripServiceInterfaceManager.addMainModelNotifyListener(mVehicleMainModel);
        try {
            Field mVehicleTripServiceInterfaceManager = VehicleTripServiceInterfaceManager.class
                    .getDeclaredField("mVehicleMainModel");
            mVehicleTripServiceInterfaceManager.setAccessible(true);

            VehicleMainModel vehicleMainModel =
                    (VehicleMainModel) mVehicleTripServiceInterfaceManager.get(mVehicleTripServiceInterfaceManager);

            Assert.assertSame(vehicleMainModel, mVehicleMainModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test bindService() method.
     */
    @Test
    public void test_bindService()throws Exception{
        WeakReference<VehicleMainModel> weakReferenceVehicleModel =
                new WeakReference<>(mVehicleMainModel);
        setPrivateField("mVehicleMainModel",weakReferenceVehicleModel);
        mVehicleTripServiceInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Method to test getTripList() method.
     */
    @Test
    public void test_getTripList() {
        int[] mock_data = {1, 2, 3};
        ArrayList<Integer> mock_list = new ArrayList<>();
        mock_list.add(1);
        mock_list.add(2);
        mock_list.add(3);

       /* try {
            when(mTripServiceInterface.getTripList()).thenReturn(mock_data);
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        ArrayList<Integer> result = vehicleTripServiceInterfaceManager.getTripList();
        Assert.assertEquals(mock_list, result);*/
    }


    /**
     * @brief Method to test getStatus() method.
     */
    @Test
    public void test_getStatus_invalid() {
        String result = mVehicleTripServiceInterfaceManager.getStatus(1);
        Assert.assertEquals("--", result);
    }


    /**
     * @brief Method to test notifyStatus() method with TRAVEL_TIME_A_HOUR_VALUE.
     */
    @Test
    public void test_notifyStatus_travelTimeA() {
        try {
            //when(mTripServiceInterface.getStatus(anyInt())).thenReturn(3f);
            when(mTripId.getData()).thenReturn(anyInt());
            mVehicleTripServiceInterfaceManager.notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_HOUR_VALUE, 1f);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test notifyStatus() method with TRAVEL_TIME_B_HOUR_VALUE.
     */
    @Test
    public void test_notifyStatus_travelTimeB() {

        try {
            //when(mTripServiceInterface.getStatus(anyInt())).thenReturn(5f);
            when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
            mVehicleTripServiceInterfaceManager.notifyStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_HOUR_VALUE, 1f);
            verify(mVehicleTripPropertyPool, times(1))
                    .setTripDetailList(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_VALUE,"5:5:5");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test notifyStatus() method with invalid data.
     */
    @Test
    public void test_notifyStatus_invalid() {

        try {
            //when(mTripServiceInterface.getStatus(anyInt())).thenReturn(5f);
            when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
            mVehicleTripServiceInterfaceManager.notifyStatus(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B, -999f);
            verify(mVehicleTripPropertyPool, times(1))
                    .setTripDetailList(TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B,"--");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test notifyStatus() method with distance unit.
     */
    @Test
    public void test_notifyStatus_distance() {

        try {
            when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
            mVehicleTripServiceInterfaceManager.notifyStatus(TripServiceInterfaceConstants.Kind.DISTANCE_UNIT, -999f);
            /*verify(mVehicleTripPropertyPool, times(1))
                    .setTripDetailUnit(TripServiceInterfaceConstants.Kind.DISTANCE_UNIT,"--");*/
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getStatusBasedOnKind() method with distance unit.
     */
    @Test
    public void test_getStatusBasedOnKind() throws Exception {
        Method method = mVehicleTripServiceInterfaceManager.getClass().getDeclaredMethod("getStatusBasedOnKind", int.class);
        method.setAccessible(true);
        int kind[] = {0, 1, 2, 18, 20, 22, 4, 5, 6, 19, 21, 23, 9, 8, 12, 13,
                15, 14, 50, 51, 52, 53, 902, 900, 901, 903};
        for (int i = 0; i < kind.length; i++) {
            try {
                method.invoke(mVehicleTripServiceInterfaceManager, kind[i]);
            } catch (Exception ex) {

            }
        }
}

    /**
     * @brief Method to test handelTripBTravelTime() method with distance unit.
     */
    @Test
    public void test_handelTripBTravelTime() throws Exception {
        Method method = mVehicleTripServiceInterfaceManager.getClass().getDeclaredMethod("handelTripBTravelTime");
        method.setAccessible(true);
        method.invoke(mVehicleTripServiceInterfaceManager);
    }


    /**
     * @brief Method to test handelTripBTravelTime() method with distance unit.
     */
    @Test
    public void test_handelTripATravelTime() throws Exception {
        Method method = mVehicleTripServiceInterfaceManager.getClass().getDeclaredMethod("handelTripATravelTime");
        method.setAccessible(true);
        method.invoke(mVehicleTripServiceInterfaceManager);
    }


    /**
     * @brief Method to test getTripAvailabity() method.
     */
    @Test
    public void test_getTripAvailabity() {
        mVehicleTripServiceInterfaceManager.getTripAvailabity();
    }

    /**
     * @brief Method to test unbindService() method.
     */
    @Test
    public void test_unbindService() {
        mVehicleTripServiceInterfaceManager.unbindService(mContext);
    }

    /**
     * @brief Method to test notifyFuelTotalDistance().
     */
    @Test
    public void test_notifyFuelTotalDistance() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyFuelTotalDistance(1.1f);
    }

    /**
     * @brief Method to test notifyFuelAverageEconomy().
     */
    @Test
    public void test_notifyFuelAverageEconomy() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyFuelAverageEconomy(1.1f);
    }

    /**
     * @brief Method to test notifyFuelCurrentEconomy().
     */
    @Test
    public void test_notifyFuelCurrentEconomy() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyFuelCurrentEconomy(1.1f);
    }

    /**
     * @brief Method to test notifyFuelRange().
     */
    @Test
    public void test_notifyFuelRange() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyFuelRange(1);
    }

    /**
     * @brief Method to test notifyTripBTravelTimeHour().
     */
    @Test
    public void test_notifyTripBTravelTimeHour() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripBTravelTimeHour(1);
    }

    /**
     * @brief Method to test notifyTripBTravelTimeMinute().
     */
    @Test
    public void test_notifyTripBTravelTimeMinute() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripBTravelTimeMinute(1);
    }

    /**
     * @brief Method to test notifyTripBTravelTimeSecond().
     */
    @Test
    public void test_notifyTripBTravelTimeSecond() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripBTravelTimeSecond(1);
    }

    /**
     * @brief Method to test notifyTripATravelTimeHour().
     */
    @Test
    public void test_notifyTripATravelTimeHour() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripATravelTimeHour(1);
    }

    /**
     * @brief Method to test notifyTripATravelTimeMinute().
     */
    @Test
    public void test_notifyTripATravelTimeMinute() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripATravelTimeMinute(1);
    }

    /**
     * @brief Method to test notifyTripATravelTimeSecond().
     */
    @Test
    public void test_notifyTripATravelTimeSecond() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripATravelTimeSecond(1);
    }

    /**
     * @brief Method to test notifyDistanceUnit().
     */
    @Test
    public void test_notifyDistanceUnit() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyDistanceUnit(1);
    }

    /**
     * @brief Method to test notifySpeedUnit().
     */
    @Test
    public void test_notifySpeedUnit() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifySpeedUnit(1);
    }

    /**
     * @brief Method to test notifyFuelConsumptionUnit().
     */
    @Test
    public void test_notifyFuelConsumptionUnit() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyFuelConsumptionUnit(1);
    }

    /**
     * @brief Method to test notifyTotalDistance().
     */
    @Test
    public void test_notifyTotalDistance() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTotalDistance(1);
    }

    /**
     * @brief Method to test notifyCurrentFuelConsumption().
     */
    @Test
    public void test_notifyCurrentFuelConsumption() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyCurrentFuelConsumption(1);
    }

    /**
     * @brief Method to test notifyRange().
     */
    @Test
    public void test_notifyRange() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyRange(1);
    }

    /**
     * @brief Method to test notifyTripBDistance().
     */
    @Test
    public void test_notifyTripBDistance() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripBDistance(1);
    }

    /**
     * @brief Method to test notifyTripADistance().
     */
    @Test
    public void test_notifyTripADistance() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripADistance(1.2f);
    }

    /**
     * @brief Method to test notifyTripBAverageSpeed().
     */
    @Test
    public void test_notifyTripBAverageSpeed() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripBAverageSpeed(1);
    }

    /**
     * @brief Method to test notifyTripAAverageSpeed().
     */
    @Test
    public void test_notifyTripAAverageSpeed() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripAAverageSpeed(1);
    }

    /**
     * @brief Method to test notifyTripBAverageFuelConsumption().
     */
    @Test
    public void test_notifyTripBAverageFuelConsumption() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripBAverageFuelConsumption(1);
    }

    /**
     * @brief Method to test notifyTripAAverageFuelConsumption().
     */
    @Test
    public void test_notifyTripAAverageFuelConsumption() throws RemoteException {
        mVehicleTripServiceInterfaceManager.notifyTripAAverageFuelConsumption(1);
    }

    /**
     * @brief Method to test resetTripB().
     */
    @Test
    public void test_resetTripB() throws Exception {
     setPrivateMethod("resetTripB").invoke(mVehicleTripServiceInterfaceManager);
    }

    /**
     * @brief Method to test resetTripA().
     */
    @Test
    public void test_resetTripA() throws Exception {
        setPrivateMethod("resetTripA").invoke(mVehicleTripServiceInterfaceManager);
    }


    /**
     * @brief Method to test onServiceConnected().
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        mVehicleTripServiceInterfaceManager.onServiceConnected(null, null);
    }

    /**
     * @brief Method to test onServiceDisconnected().
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        WeakReference<VehicleMainModel> weakReferenceVehicleModel =
                new WeakReference<>(mVehicleMainModel);
        setPrivateField("mVehicleMainModel",weakReferenceVehicleModel);
        mVehicleTripServiceInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test getIntStatus().
     */
    @Test
    public void test_getIntStatus() {
        mVehicleTripServiceInterfaceManager.getIntStatus(2302);
    }
}