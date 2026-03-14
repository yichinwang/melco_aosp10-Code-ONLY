/**
 * @file       VehicleControlManagerTest.java
 * @brief      Test class for VehicleControlManagerTest.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */
package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vehiclecontrol;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vsm.VsmServiceManager;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @breif junit test class for the VehicleControlManagerTest.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({IVehicleControlsServiceInterface.class, VehicleControlManager.class})
public class VehicleControlManagerTest {

    /**
     * Variable to store mock object of IVehicleControlsServiceInterface
     */
    @Mock
    IVehicleControlsServiceInterface mIVehicleControlsServiceInterface;

    /**
     * Variable to store mock object of VehicleControlManager
     */
    @InjectMocks
    VehicleControlManager vehicleControlManager;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        vehicleControlManager = VehicleControlManager.getInstance();
        Field privateFeild = vehicleControlManager.getClass().getDeclaredField("mIVehicleControlsServiceInterface");
        privateFeild.setAccessible(true);
        privateFeild.set(vehicleControlManager,mIVehicleControlsServiceInterface);
    }


    /**
     * @brief Method to test BindService() method.
     */
    @Test
    public void test_bindService() throws Exception {
        Context context = mock(Context.class);
        vehicleControlManager.bindService(context);
        Field privateFeild = vehicleControlManager.getClass().getDeclaredField("mIVehicleControlsServiceInterface");
        privateFeild.setAccessible(true);
        privateFeild.set(vehicleControlManager,null);


        when(context.bindService(any(Intent.class),any(ServiceConnection.class),anyInt())).thenReturn(true);
        vehicleControlManager.bindService(context);
        when(context.bindService(any(Intent.class),any(ServiceConnection.class),anyInt())).thenReturn(false);
        vehicleControlManager.bindService(context);
    }


    /**
     * @brief Method to test getEcMirrorStatus() method.
     */

    @Test
    public void test_getEcMirrorStatus() throws Exception {
        when(mIVehicleControlsServiceInterface.getEcMirrorStatus()).thenReturn(0);
        int result = vehicleControlManager.getEcMirrorStatus();
        Assert.assertEquals(0, result);

    }
 /**
     * @brief Method to test getEcMirrorStatus() method.
     */

    @Test
    public void test_getEcMirrorStatus_else() throws Exception {
        Field privateFeild = vehicleControlManager.getClass().getDeclaredField("mIVehicleControlsServiceInterface");
        privateFeild.setAccessible(true);
        privateFeild.set(vehicleControlManager,null);
        int result = vehicleControlManager.getEcMirrorStatus();
        Assert.assertEquals(VehicleControlServiceInterfaceConstants.INVALID_VALUE, result);
    }


    /**
     * @brief Method to test getEcMirrorStatus() method.
     */
    @Test
    public void test_getEcMirrorStatusReturnOne() throws Exception {
        when(mIVehicleControlsServiceInterface.getEcMirrorStatus()).thenReturn(1);
        int result = vehicleControlManager.getEcMirrorStatus();
        Assert.assertEquals(1, result);
        doThrow(RemoteException.class).when(mIVehicleControlsServiceInterface).getEcMirrorStatus();
        int result1 = vehicleControlManager.getEcMirrorStatus();
        Assert.assertEquals(-1, result1);
    }

    /**
     * @brief Method to test onServiceConnected() method.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        vehicleControlManager.onServiceConnected(null, null);
        Field privateFeild = vehicleControlManager.getClass().getDeclaredField("mContext");
        privateFeild.setAccessible(true);
        privateFeild.set(vehicleControlManager,mock(Context.class));
        vehicleControlManager.onServiceConnected(null, null);
    }

    /**
     * @brief Method to test onServiceDisconnected() method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        vehicleControlManager.onServiceDisconnected(null);
    }
}
