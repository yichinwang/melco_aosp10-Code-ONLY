/**
 * @file       HvacServiceTest.java
 * @brief      This file contains the Junit test cases for HvacService class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;


import android.app.Service;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimateCallProperty;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCache;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for HvacService class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacServiceManager.class, ScreenResolution.class,LogUtility.class,IHvacServiceInterface.Stub.class})
public class HvacServiceTest {
//    @Rule
//    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * Variable to store object of HvacService
     */
    @Mock
    private HvacService mHvacService;

    /**
     * Variable to store object of HvacServiceManager
     */
    @Mock
    HvacServiceManager mHvacServiceManager;

    @Mock
    ScreenResolution screenResolution;

    @Mock
    IHvacServiceListener hvacServiceListener;

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mHvacService.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mHvacService, value);

    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        LogUtility mLoggerInstance=mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(IHvacServiceInterface.Stub.class));
        //when(LogUtility)
        PowerMockito.mockStatic(HvacServiceManager.class);
        PowerMockito.when(HvacServiceManager.getInstance()).thenReturn(mHvacServiceManager);
        //PowerMockito.mockStatic(ScreenResolution.getInstance();
        try {
            mHvacService = new HvacService();
        }
        catch (Exception ex){

        }
        setPrivateField("mLoggerInstance",mLoggerInstance);
        setPrivateField("mHvacServiceManager",mHvacServiceManager);

    }

    /**
     * @brief Method to get private field HvacServiceInterface.
     */
    private Object getHvacServiceInterfaceObject () throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mHvacService.getClass()
                .getDeclaredField("mHvacServiceInterface");
        field.setAccessible(true);
        Object privateField = field.get(mHvacService);
        return privateField;
    }

    /**
     * @brief Method to test Oncreate
     */
//    @Test(expected = Exception.class)
//    public void testOnCreate() {
//        mHvacService.onCreate();
//    }
//
    /**
     * @brief Method to test StartCommand service.
     */
    @Test(expected = Exception.class)
    public void test_onStartCommand() {
        int result = mHvacService.onStartCommand(null, 0, 0);
      //  Assert.assertEquals(Service.START_REDELIVER_INTENT, result);
    }

    /**
     * @brief Method to test bind service.
     */
    @Test
    public void test_onBind() {
        IBinder result = mHvacService.onBind(null);
        Assert.assertNotNull(result);
    }



    /**
     * @brief Method to test bind service.
     */
    @Test
    public void testClearRecentListByType() throws Exception {


       // mHvacService.onCreate();
        Field field = mHvacService.getClass()
                .getDeclaredField("mHvacServiceInterface");
        field.setAccessible(true);
        Object privateField = field.get(mHvacService);
        Method method=null;

        method= privateField.getClass().getDeclaredMethod("subscribe",IHvacServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField,hvacServiceListener);

        method= privateField.getClass().getDeclaredMethod("unsubscribe",IHvacServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField,hvacServiceListener);

        method= privateField.getClass().getDeclaredMethod("subscribeHvacServiceListener",int.class,IHvacServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField,2,hvacServiceListener);

        method= privateField.getClass().getDeclaredMethod("unsubscribeHvacServiceListener",int.class,IHvacServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField,2,hvacServiceListener);

        Method privateMethod = privateField.getClass().getDeclaredMethod("setComfortScreenAvailability", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(privateField, true);

        method = privateField.getClass()
                .getDeclaredMethod("getDriverSide");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getWorkingCondition");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass().getDeclaredMethod("getRearLockStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("setRearLockPressStatus",int.class);
        method.setAccessible(true);
        method.invoke(privateField,2);


        method = privateField.getClass()
                .getDeclaredMethod("getHvacAvailabilityComplete");
        method.setAccessible(true);
        method.invoke(privateField);


        method = privateField.getClass()
                .getDeclaredMethod("subscribeHvacServiceListener",
                        int.class, IHvacServiceListener.class);
        method.setAccessible(true);
       // method.invoke(privateField, 0, listener);

        method = privateField.getClass()
                .getDeclaredMethod("unsubscribeHvacServiceListener", int.class, IHvacServiceListener.class);
        method.setAccessible(true);
        //method.invoke(privateField, 0, listener);

        method = privateField.getClass()
                .getDeclaredMethod("getAirCondStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("setAirCondPressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0,0);

        method = privateField.getClass()
                .getDeclaredMethod("getAutoTempContStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("setAutoTempContPressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0,0);

        method = privateField.getClass()
                .getDeclaredMethod("getDefrostStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("setDefrostPressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0,0);

        method = privateField.getClass()
                .getDeclaredMethod("getRecirculationStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("setRecirculationPressStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

        method = privateField.getClass()
                .getDeclaredMethod("getTriModeStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("setTriModePressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0,0);

        method = privateField.getClass()
                .getDeclaredMethod("getAirflowModeStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("setAirflowModePressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,0,0);

        method = privateField.getClass()
                .getDeclaredMethod("getBlowerFanSpeed", int.class);
        method.setAccessible(true);
        method.invoke(privateField,0);

        method = privateField.getClass()
                .getDeclaredMethod("setBlowerPressStatus", int.class, int.class, int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,0,0,0,0);

        method = privateField.getClass()
                .getDeclaredMethod("getRearModeStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("setRearModePressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,0,0);

        method = privateField.getClass()
                .getDeclaredMethod("getTemperature", int.class);
        method.setAccessible(true);
        method.invoke(privateField,0);

        method = privateField.getClass()
                .getDeclaredMethod("setTemperature", int.class, int.class, int.class,
                        TemperatureValue.class);
        method.setAccessible(true);
        method.invoke(privateField,0,0,0,new TemperatureValue());

        method = privateField.getClass()
                .getDeclaredMethod("getTempUnit");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("getTempWorkingCondition", int.class);
        method.setAccessible(true);
        method.invoke(privateField,0);

        method = privateField.getClass()
                .getDeclaredMethod("getSyncStatus");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("setSyncPressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,0, 0);

        method = privateField.getClass()
                .getDeclaredMethod("getHvacPowerStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField,0);

        method = privateField.getClass()
                .getDeclaredMethod("setHvacPowerPressStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,0,0);
    }


    /**
     * @brief Method to test getAvailabilityHVACSubfunction().
     */
    @Test
    public void test_getAvailabilityHVACSubfunction() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("getAvailabilityHVACSubfunction");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test setRearScreenVisibility().
     */
    @Test
    public void test_setRearScreenVisibility() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("setRearScreenVisibility", boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, true);
    }

    /**
     * @brief Method to test setClimateWidgetAvailability().
     */
    @Test
    public void test_setClimateWidgetAvailability() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("setClimateWidgetAvailability", boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, true);
    }

    /**
     * @brief Method to test setUserCurrentPageIndex().
     */
    @Test
    public void test_setUserCurrentPageIndex() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("setUserCurrentPageIndex", int.class, boolean.class,
                        boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, 22, true, true);
    }

    /**
     * @brief Method to test getTempDriverSide().
     */
    @Test
    public void test_getTempDriverSide() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("getTempDriverSide");
        method.setAccessible(true);
        method.invoke(privateField);
    }


    /**
     * @brief Method to test getSeatAvailibilityStatus().
     */
    @Test
    public void test_getSeatAvailibilityStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("getSeatAvailibilityStatus");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test getVehicleModel().
     */
    @Test
    public void test_getVehicleModel() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("getVehicleModel");
        method.setAccessible(true);
        method.invoke(privateField);
    }

    /**
     * @brief Method to test getAlternateRearBlowerStatus().
     */
    @Test
    public void test_getAlternateRearBlowerStatus() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("getAlternateRearBlowerStatus");
        method.setAccessible(true);
        method.invoke(privateField);
    }


    /**
     * @brief Method to test getCanArchitecture().
     */
    @Test
    public void test_getCanArchitecture() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object privateField = getHvacServiceInterfaceObject();
        Method method = privateField.getClass()
                .getDeclaredMethod("getCanArchitecture");
        method.setAccessible(true);
        method.invoke(privateField);
    }

}
