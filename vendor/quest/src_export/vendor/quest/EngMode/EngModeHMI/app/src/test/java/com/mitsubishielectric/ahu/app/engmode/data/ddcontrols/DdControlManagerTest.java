/**
 * @file DdControlManager.java
 * @brief Test class for DdControlManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.data.ddcontrols;

import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.data.EngModeServiceManager;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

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
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the DdControlManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DdControlManager.class, VehicleConfigManager.class, IBinder.class,DDControlDiagnosticManager.class})
public class DdControlManagerTest {

    /**
     * Variable to store instance of DdControlManager .
     */
    @InjectMocks
    DdControlManager mDdControlManager;

    /**
     * Instance of DDControlDiagnosticManager.
     */
    @Mock
    DDControlDiagnosticManager mDdControlDiagnosticManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(DDControlDiagnosticManager.class);
        when(DDControlDiagnosticManager.getInstance()).thenReturn(mDdControlDiagnosticManager);
        mDdControlManager= DdControlManager.getInstance();

    }

    /**
     * Method to test disableVehicleSpeedLockOut method
     */
    @Test
    public void test_disableVehicleSpeedLockOut()throws Exception{
        mDdControlManager.disableVehicleSpeedLockOut();
        Mockito.doThrow(RemoteException.class).when(mDdControlDiagnosticManager).disable();
        mDdControlManager.disableVehicleSpeedLockOut();
    }

    /**
     * Method to test disableVehicleSpeedLockOut method
     */
    @Test
    public void test_disableVehicleSpeedLockOut_else()throws Exception{
        when(DDControlDiagnosticManager.getInstance()).thenReturn(null);
        mDdControlManager.disableVehicleSpeedLockOut();
    }

    /**
     * Method to test enableVehicleSpeedLockOut method
     */
    @Test
    public void test_enableVehicleSpeedLockOut()throws Exception{
        mDdControlManager.enableVehicleSpeedLockOut();
        Mockito.doThrow(RemoteException.class).when(mDdControlDiagnosticManager).enable();
        mDdControlManager.enableVehicleSpeedLockOut();
    }

    /**
     * Method to test enableVehicleSpeedLockOut method
     */
    @Test
    public void test_enableVehicleSpeedLockOut_else()throws Exception{
        when(DDControlDiagnosticManager.getInstance()).thenReturn(null);
        mDdControlManager.enableVehicleSpeedLockOut();
    }

    /**
     * Method to test setDdBinder method
     */
    @Test
    public void test_setDdBinder()throws Exception{
        IBinder iBinder =mock(IBinder.class);
        mDdControlManager.setDdBinder(iBinder);
    }

    /**
     * Method to test setDdBinder method
     */
    @Test
    public void test_setDdBinder_else()throws Exception{
        IBinder iBinder =mock(IBinder.class);
        iBinder = null;
        mDdControlManager.setDdBinder(iBinder);
    }

    /**
     * Method to test isDdControlEnabled method
     */
    @Test
    public void test_isDdControlEnabled()throws Exception{
        mDdControlManager.isDdControlEnabled();
        Mockito.doThrow(RemoteException.class).when(mDdControlDiagnosticManager).isDdControlEnabled();
        mDdControlManager.isDdControlEnabled();
    }

    /**
     * Method to test isDdControlEnabled method
     */
    @Test
    public void test_isDdControlEnabled_else()throws Exception{
        when(DDControlDiagnosticManager.getInstance()).thenReturn(null);
        mDdControlManager.isDdControlEnabled();
    }



}