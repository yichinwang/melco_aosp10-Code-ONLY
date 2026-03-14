/**
 * @file       VehicleCfgManagerTest.java
 * @brief      Test class for VehicleCfgManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessageManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the VehicleCfgManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleCfgManager.class, VehicleConfigManager.class, Util.class, TelematicInfoMessageManager.class
        , NavigationManager.class, VCByte.class, VCString.class})
public class VehicleCfgManagerTest {

    /**
     * Variable to store instance of VehicleCfgManager.
     */
    VehicleCfgManager sVehicleCfgManager;

    @Mock
    Util util;

    @Mock
    VehicleConfigManager vehicleConfigManager;

    @Mock
    VCByte vcByte;

    @Mock
    VCString vcString;

    @Mock
    NavigationManager navigationManager;

    @Mock
    TelematicInfoMessageManager telematicInfoMessageManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        PowerMockito.mockStatic(NavigationManager.class);
        when(NavigationManager.getInstance()).thenReturn(navigationManager);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        PowerMockito.mockStatic(TelematicInfoMessageManager.class);
        when(TelematicInfoMessageManager.getInstance()).thenReturn(telematicInfoMessageManager);
        sVehicleCfgManager = VehicleCfgManager.getInstance();

    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(sVehicleCfgManager);
    }

    /**
     * @brief Method to check setVehicleConfigBinder.
     */
    @Test
    public void test_setBinder_parameterNull() throws Exception {
        sVehicleCfgManager.setVehicleConfigBinder(null);
    }


    /**
     * @brief Method to check setVehicleConfigBinder.
     */
    @Test
    public void test_setBinder_parameter() throws Exception {
        sVehicleCfgManager.setVehicleConfigBinder(mock(IBinder.class));
    }

    /**
     * @brief Method to check notifyBinderReceived.
     */
    @Test
    public void test_notifyBinderReceived() throws Exception {
        Method method = sVehicleCfgManager.getClass().getDeclaredMethod("notifyBinderReceived");
        method.setAccessible(true);
        method.invoke(sVehicleCfgManager);
    }

    @Test
    public void test_getByte() throws Exception {
        when(vehicleConfigManager.getByte("key",vcByte)).thenReturn(1);
        sVehicleCfgManager.getByte("key",vcByte);
    }

    @Test
    public void test_getString() throws Exception {
        when(vehicleConfigManager.getString("key",vcString)).thenReturn(1);
        sVehicleCfgManager.getString("key",vcString);
    }


}