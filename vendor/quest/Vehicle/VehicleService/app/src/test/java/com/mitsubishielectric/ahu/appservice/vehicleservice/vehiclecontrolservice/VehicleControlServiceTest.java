/**
 * @file       VehicleControlServiceTest.java
 * @brief      This file contains the Junit test cases for VehicleControlService class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */
package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

/**
 * Test for VehicleControlService class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleControlServiceManager.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class VehicleControlServiceTest {

    /**
     * Variable to store object of VehicleControlServiceManager
     */
    @Mock
    VehicleControlServiceManager mVehicleControlServiceManager;

    /**
     * Variable to store object of VehicleControlService
     */
    @InjectMocks
    VehicleControlService mVehicleControlService;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleControlServiceManager.class);
        PowerMockito.when(VehicleControlServiceManager.getInstance()).thenReturn(mVehicleControlServiceManager);

        mVehicleControlService = new VehicleControlService();
    }

//    /**
//     * Method to test oncreate
//     */
//    @Test
//    public void testOnCreate() throws Exception {
//        when(mVehicleControlServiceManager.getInstance()).thenReturn(null);
//
//        mVehicleControlService.onCreate();
//    }
//
//    /**
//     * @brief Method to test onStartCommand.
//     */
//    @Test
//    public void testOnStartCommand() throws Exception {
//        int result = mVehicleControlService.onStartCommand(null, 0, 0);
//        Assert.assertEquals(3, result);
//    }
//
//    /**
//     * @brief Method to test onBind.
//     */
//    @Test
//    public void testOnBind() throws Exception {
//        IBinder result = mVehicleControlService.onBind(null);
//        Assert.assertNotNull(result);
//    }
//
//    /**
//     * @brief Method to test VehicleControlsServiceInterface.
//     */
//    @Test
//    public void testIVehicleControlsServiceInterface() throws Exception {
//        IVehicleControlsServiceListener listener = mock(IVehicleControlsServiceListener.class);
//        mVehicleControlService.onCreate();
//        Field field = mVehicleControlService.getClass()
//                .getDeclaredField("mControlsServiceInterface");
//        field.setAccessible(true);
//        Object privateField = field.get(mVehicleControlService);
//
//        Method method = privateField.getClass()
//                .getDeclaredMethod("subscribe", IVehicleControlsServiceListener.class);
//        method.setAccessible(true);
//        method.invoke(privateField, listener);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("unsubscribe", IVehicleControlsServiceListener.class);
//        method.setAccessible(true);
//        method.invoke(privateField, listener);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("subscribeVehicleControlsServiceListener",
//                        int.class, IVehicleControlsServiceListener.class);
//        method.setAccessible(true);
//        method.invoke(privateField, 0, listener);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("unsubscribeVehicleControlsServiceListener", int.class,
//                        IVehicleControlsServiceListener.class);
//        method.setAccessible(true);
//        method.invoke(privateField, 0, listener);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("getEcMirrorStatus");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("setEcMirrorStatus", int.class);
//        method.setAccessible(true);
//        method.invoke(privateField, 0);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("getEcMirrorWorkingCondition");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("getControlTabAvailability");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("getAvailableControlOptions");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("setTirePressureValue", TirePressureValue.class);
//        method.setAccessible(true);
//        method.invoke(privateField, new TirePressureValue());
//
//        method = privateField.getClass()
//                .getDeclaredMethod("getUserPlacardTirePressure");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("getTirePressureAvailability");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//        method = privateField.getClass()
//                .getDeclaredMethod("getTirePressureWorkingCondition");
//        method.setAccessible(true);
//        method.invoke(privateField);
//
//
//    }
}
