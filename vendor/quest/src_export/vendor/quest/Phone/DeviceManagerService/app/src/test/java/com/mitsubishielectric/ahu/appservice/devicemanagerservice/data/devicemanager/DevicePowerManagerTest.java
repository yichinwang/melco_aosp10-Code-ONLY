/**
 * @file        DevicePowerManagerTest.java
 * @brief       This file is for JUNIT testcases of DevicePowerManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief This class is for JUNIT test cases of DevicePowerManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ExtSrvManager.class,VehiclePowerServiceManager.class})
public class DevicePowerManagerTest {

    /**
     * Instance of DevicePowerManager.
     */

    DevicePowerManager mDevicePowerManager;
    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of VehiclePowerServiceManager
     */

    VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * Instance of ExtSrvManager
     */
    @Mock
    ExtSrvManager extSrvManager;
    /**
     * Instance of IVehiclePowerServiceListener.
     */
    @Mock
    IVehiclePowerServiceListener vehiclePowerServiceListener;

    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

        extSrvManager = mock(ExtSrvManager.class);
        mVehiclePowerServiceManager=mock(VehiclePowerServiceManager.class);

        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);

        mDevicePowerManager = DevicePowerManager.getInstance();
        Field field=DevicePowerManager.class.getDeclaredField("mVehiclePowerServiceManager");
        field.setAccessible(true);
        field.set(mDevicePowerManager,mVehiclePowerServiceManager);


    }

    /**
     * @brief Test case for GetInstance()
     */
    @Test
    public void test_getInstance() throws Exception {
        DevicePowerManager result = DevicePowerManager.getInstance();
    }

    /**
     * @brief Test case for Init()
     */
    @Test
    public void test_init() throws Exception {
        mDevicePowerManager.init();
    }

    /**
     * @brief Test case for Subscribe()
     */
    @Test
    public void test_subscribe() throws Exception {
        mDevicePowerManager.subscribe(vehiclePowerServiceListener);
    }

    /**
     * @brief Test case for Subscribe()
     */
    @Test
    public void test_subscribe_exception() throws Exception {
        doThrow(new RemoteException()).when(mVehiclePowerServiceManager).subscribeApp(vehiclePowerServiceListener,
                DeviceServiceConstants.DEVICE_MANAGER_SERVICE_CLASS);
        mDevicePowerManager.subscribe(vehiclePowerServiceListener);
    }


    /**
     * @brief Test case for setVehicleBinder()
     */
    @Test
    public void test_setVehicleBinder() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        mDevicePowerManager.setVehicleBinder(iBinder);
    }

    /**
     * @brief Test case for Subscribe()_With vehiclePowerServiceListener- Null
     */
    @Test
    public void test_subscribe_nullVehiclePowerServiceListener() throws Exception {


        mDevicePowerManager.subscribe(null);
    }

    /**
     * @brief Test case for StopProcessingComplete()
     */
    @Test
    public void test_stopProcessingComplete() throws Exception {
        mDevicePowerManager.stopProcessingComplete();

    }

  /**
     * @brief Test case for StopProcessingComplete() null VehiclePowerServiceManager
     */
    @Test
    public void test_stopProcessingComplete_nullVehiclePowerServiceManager() throws Exception {
        setPrivateField("mVehiclePowerServiceManager",null);
        mDevicePowerManager.stopProcessingComplete();
        setPrivateField("mVehiclePowerServiceManager",mVehiclePowerServiceManager);
    }

    /**
     * @brief Test case for resumeCompleteApp()
     */
    @Test
    public void test_resumeCompleteApp() {
        mDevicePowerManager.resumeCompleteApp(DeviceManagerService.class.getCanonicalName());

    }

    /**
     * @brief Test case for resumeCompleteApp() null VehiclePowerServiceManager
     */
    @Test
    public void test_resumeCompleteApp_nullVehiclePowerServiceManager() throws Exception {
        setPrivateField("mVehiclePowerServiceManager",null);
        mDevicePowerManager.resumeCompleteApp(DeviceManagerService.class.getCanonicalName());
        setPrivateField("mVehiclePowerServiceManager",mVehiclePowerServiceManager);
    }

    /**
     * @brief Test case for restartCompleteApp()
     */
    @Test
    public void test_restartCompleteApp() {
        mDevicePowerManager.restartCompleteApp(DeviceManagerService.class.getCanonicalName());

    }

    /**
     * @brief Test case for restartCompleteApp() null VehiclePowerServiceManager
     */
    @Test
    public void test_restartCompleteApp_nullVehiclePowerServiceManager() throws Exception {
        setPrivateField("mVehiclePowerServiceManager",null);
        mDevicePowerManager.restartCompleteApp(DeviceManagerService.class.getCanonicalName());
        setPrivateField("mVehiclePowerServiceManager",mVehiclePowerServiceManager);

    }

    /**
     * @brief Test case for NotifyStartComplete()
     */
    @Test
    public void test_notifyStartComplete() throws Exception {
        mDevicePowerManager.notifyStartComplete();
    }

    /**
     * @brief Test case for isDmmServiceStarted()
     */
    @Test
    public void test_isDmmServiceStarted() throws Exception {
        mDevicePowerManager.isDmmServiceStarted();
    }

    /**
     * @brief Test case for NotifyStartComplete() null VehiclePowerServiceManager
     */
    @Test
    public void test_notifyStartComplete_nullVehiclePowerServiceManager() throws Exception {
        setPrivateField("mVehiclePowerServiceManager",null);
        mDevicePowerManager.notifyStartComplete();
        setPrivateField("mVehiclePowerServiceManager",mVehiclePowerServiceManager);
    }

    /**
     * @brief Test case for isDmmServiceStarted() null VehiclePowerServiceManager
     */
    @Test
    public void test_isDmmServiceStarted_nullVehiclePowerServiceManager() throws Exception {
        setPrivateField("mVehiclePowerServiceManager",null);
        mDevicePowerManager.isDmmServiceStarted();
        setPrivateField("mVehiclePowerServiceManager",mVehiclePowerServiceManager);
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in DeviceListManager class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mDevicePowerManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mDevicePowerManager, value);


    }
}

