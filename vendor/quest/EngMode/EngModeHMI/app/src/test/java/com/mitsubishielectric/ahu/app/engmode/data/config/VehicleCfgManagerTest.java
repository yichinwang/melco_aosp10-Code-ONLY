/**
 * @file VehicleCfgManager.java
 * @brief Test class for VehicleCfgManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.data.config;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;

import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Assert;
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
 * @brief Junit test class for the VehicleCfgManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleCfgManager.class,VehicleConfigManager.class, EngModeServiceManager.class})
public class VehicleCfgManagerTest {

    /**
     * Variable to store instance of VehicleCfgManager.
     */
    VehicleCfgManager mVehicleCfgManager;

    /**
     * Variable to store instance of VehicleConfigManager.
     */
    @Mock
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Variable to store instance of EngModeServiceManager.
     */
    EngModeServiceManager mEngModeServiceManager;

    /**
     * Variable to store instance of IBinder.
     */
    @Mock
    IBinder iBinder;

    /**
     * Variable to store instance of VCByte.
     */
    VCByte mVcByte;

    /**
     * Variable to store instance of VCString.
     */
    VCString mVcString;

    /**
     * Variable to store instance of byte.
     */
    byte value;

    /**
     * Variable to store instance of Util.
     */
    @Mock
    Util mUtil;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        mVehicleCfgManager = VehicleCfgManager.getInstance();
    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        VehicleCfgManager result = VehicleCfgManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check setVehicleConfigBinder.
     */
    @Test
    public void test_setBinder_parameterNotNull() throws Exception {
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleCfgManager.setVehicleConfigReaderBinder(iBinder);
    }

    /**
     * @brief Method to check setVehicleConfigBinder.
     */
    @Test
    public void test_setBinder_parameterNull() throws Exception {
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleCfgManager.setVehicleConfigReaderBinder(null);
    }
    /**
     * @brief Method to check setVehicleConfigBinder.
     */
    @Test
    public void test_setVehicleConfigWriterBinder_parameterNotNull() throws Exception {
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleCfgManager.setVehicleConfigWriterBinder(iBinder);
    }

    /**
     * @brief Method to check setVehicleConfigBinder.
     */
    @Test
    public void test_setVehicleConfigWriterBinder_parameterNull() throws Exception {
        mVehicleCfgManager.setVehicleConfigWriterBinder(null);
    }
    /**
     * @brief Method to check getByte.
     */
    @Test
    public void test_getByte() throws Exception {
        mVehicleCfgManager.getByte("null",mVcByte);
    }

    /**
     * @brief Method to check getSdarProxiValue.
     */
    @Test
    public void test_getSdarProxiValue() throws Exception {
        when(mUtil.isPnetArchSupport(any())).thenReturn(true);
        Whitebox.setInternalState(mVehicleCfgManager,"mUtil",mUtil);
        mVehicleCfgManager.getSdarProxiValue(mVcByte);
    }
    /**
     * @brief Method to check getSdarProxiValue.
     */
    @Test
    public void test_getSdarProxiValue_else() throws Exception {
        when(mUtil.isPnetArchSupport(any())).thenReturn(false);
        Whitebox.setInternalState(mVehicleCfgManager,"mUtil",mUtil);
        mVehicleCfgManager.getSdarProxiValue(mVcByte);
    }

    /**
     * @brief Method to check getString.
     */
    @Test
    public void test_getString() throws Exception {
        mVehicleCfgManager.getString("null",mVcString);
    }

    /**
     * @brief Method to check getByteArray.
     */
    @Test
    public void test_getByteArray() throws Exception {
        byte[] value = {1,2,3,4,5,6,7};
        mVehicleCfgManager.getByteArray("null",value);
    }

    /**
     * @brief Method to check setByteArray.
     */
    @Test
    public void test_setByteArray() throws Exception {
        byte[] value = {1,2,3,4,5,6,7};
        mVehicleCfgManager.setByteArray("null",value);
    }

    /**
     * @brief Method to check setByte.
     */
    @Test
    public void test_setByte() throws Exception {
        mVehicleCfgManager.setByte("null",value);
    }

    /**
     * @brief Method to check notifyBinderReceived.
     */
    @Test
    public void test_notifyBinderReceived() throws Exception {
        when(EngModeServiceManager.getInstance()).thenReturn(mEngModeServiceManager);
        Whitebox.invokeMethod(mVehicleCfgManager,"notifyBinderReceived");
    }


    }

