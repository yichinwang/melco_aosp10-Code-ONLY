/**
 * @file        DeviceStatusManagerTest.java
 * @brief       Test class for  Device status manager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 *@brief   This class is for JUNIT testcases of  DeviceStatusManager.
 */

@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, ExtSrvManager.class, BidiFormatter.class, VehiclePowerServiceManager.class})
public class DeviceStatusManagerTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Bluetooth device instance
     */
    @Mock
    private BluetoothDevice mDevice;

    /**
     * Instance of intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Instance of IDeviceConnectionStatus to notify device status change
     */
    @Mock
    private  IDeviceConnectionStatus mDeviceConnectionStatus;

    /**
     * HashMap to store device status
     */
    private HashMap<String, DeviceData> mDeviceStatusMap = new HashMap<>();

    /**
     * Instance of  A2dpConnectionManager class
     */

    private  DeviceStatusManager mDeviceStatusManager;

    /**
     * @brief   Constructor of Test class to inject the mock objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mDeviceStatusManager=new DeviceStatusManager(mDeviceConnectionStatus);

        BidiFormatter bidiFormatter = Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);

        when(mIntent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(mDevice);
    }

    /**
     * @brief  Test case to notify connected device details.
     */
    @Test
    public void test_notifyDeviceDetailsChange(){
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.EXTRA_OPERATOR_NAME,"abcd");
        bundle.putInt(DeviceServiceConstants.EXTRA_NETWORK_SIGNAL_STRENGTH,1);
        bundle.putInt(DeviceServiceConstants.EXTRA_BATTERY_LEVEL,100);
        bundle.putInt(DeviceServiceConstants.EXTRA_NETWORK_STATUS,1000);
        bundle.getInt(DeviceServiceConstants.EXTRA_NETWORK_ROAMING,500);
        mIntent.putExtras(bundle);
        mDeviceStatusManager.notifyDeviceDetailsChange(mIntent);
        mDeviceStatusManager.notifyDeviceDetailsChange(null);
    }

    /**
     * @brief  Test case to notify  AG  events change.
     */
    @Test
    public void test_notifyAgEventsChange() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.EXTRA_OPERATOR_NAME,"abcd");
        bundle.putInt(DeviceServiceConstants.EXTRA_NETWORK_SIGNAL_STRENGTH,1);
        bundle.putInt(DeviceServiceConstants.EXTRA_BATTERY_LEVEL,100);
        bundle.putInt(DeviceServiceConstants.EXTRA_NETWORK_STATUS,1000);
        bundle.getInt(DeviceServiceConstants.EXTRA_NETWORK_ROAMING,500);
        bundle.getString(DeviceServiceConstants.EXTRA_NETWORK_ROAMING,"");
        mIntent.putExtras(bundle);
       /* DeviceStatusManager mDeviceStatusManagerMock = mock(DeviceStatusManager.class);
        DeviceData deviceData = new DeviceData();
        PowerMockito.doReturn(deviceData)
                .when(mDeviceStatusManagerMock, "getDeviceDetails", mDevice);*/
        mDeviceStatusManager.notifyAgEventsChange(bundle, mDevice);
    }

    /**
     * @brief   Test case to get the details of connected device.
     */
    @Test
    public void test_getDeviceDetails() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method mMethod =  mDeviceStatusManager.getClass()
                .getDeclaredMethod("getDeviceDetails", BluetoothDevice.class);
        mMethod.setAccessible(true);
        mMethod.invoke(mDeviceStatusManager, mDevice);

    }

    /**
     * @brief   Test case to get the details of connected device with null device.
     */
    @Test
    public void test_getDeviceDetails_nullDevice() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method mMethod =  mDeviceStatusManager.getClass()
                .getDeclaredMethod("getDeviceDetails", BluetoothDevice.class);
        mMethod.setAccessible(true);
        mDevice = null;
        mMethod.invoke(mDeviceStatusManager, mDevice);
        mDevice = mock(BluetoothDevice.class);
        mMethod.invoke(mDeviceStatusManager, mDevice);


    }

    /**
     * @brief   Test case to get the getConnectedDeviceDetails
     */
    @Test
    public void test_getConnectedDeviceDetails() throws NoSuchFieldException, IllegalAccessException {
        DeviceData deviceDataPixel = new DeviceData();
        deviceDataPixel.setDeviceId("00:02:04:Pixel");
      //  deviceDataPixel.setDeviceName("Pixel 2");
        deviceDataPixel.setChargeOnlyMode(true);
        deviceDataPixel.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        deviceDataPixel.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceDataPixel.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceDataPixel.setAutoReplyStatus(false);
        Field privateFiled = mDeviceStatusManager.getClass()
                .getDeclaredField("mDeviceStatusMap");
        privateFiled.setAccessible(true);
        privateFiled.set(mDeviceStatusManager, mDeviceStatusMap);
        mDeviceStatusMap.put("00:02:04:Pixel", deviceDataPixel);
        mDeviceStatusManager.getConnectedDeviceDetails("00:02:04:Pixel");
    }

    /**
     * @brief Test case to remove device from deviceStatusMap when empty device status map
     */
    @Test
    public void test_getConnectedDeviceDetails_emptyDeviceStatusMap() throws NoSuchFieldException, IllegalAccessException {
        Field privateFiled = mDeviceStatusManager.getClass()
                .getDeclaredField("mDeviceStatusMap");
        privateFiled.setAccessible(true);
        mDeviceStatusMap.clear();
        privateFiled.set(mDeviceStatusManager, mDeviceStatusMap);
        mDeviceStatusManager.getConnectedDeviceDetails("DeviceId");
    }

    /**
     * @brief   Test case to remove device from deviceStatusMap
     */
    @Test
    public void test_removeDeviceFromStatusMap() throws NoSuchFieldException, IllegalAccessException {
        Field privateFiled = mDeviceStatusManager.getClass()
                .getDeclaredField("mDeviceStatusMap");
        privateFiled.setAccessible(true);
        DeviceData deviceDataPixel = new DeviceData();
        deviceDataPixel.setDeviceId("00:02:04:Pixel");
       // deviceDataPixel.setDeviceName("Pixel 2");
        deviceDataPixel.setChargeOnlyMode(true);
        deviceDataPixel.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        deviceDataPixel.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceDataPixel.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceDataPixel.setAutoReplyStatus(false);
        mDeviceStatusMap.put("00:02:04:Pixel", deviceDataPixel);
        privateFiled.set(mDeviceStatusManager, mDeviceStatusMap);
        mDeviceStatusManager.removeDeviceFromStatusMap("DeviceId");
        mDeviceStatusManager.removeDeviceFromStatusMap(null);
    }

    /**
     * @brief   Test case to remove device from deviceStatusMap
     */
    @Test
    public void test_removeDeviceFromStatusMap_deviceIdNull() throws NoSuchFieldException, IllegalAccessException {
        Field privateFiled = mDeviceStatusManager.getClass()
                .getDeclaredField("mDeviceStatusMap");
        privateFiled.setAccessible(true);
        privateFiled.set(mDeviceStatusManager, mDeviceStatusMap);
        DeviceData deviceDataPixel = new DeviceData();
        deviceDataPixel.setDeviceId("00:02:04:Pixel");
       // deviceDataPixel.setDeviceName("Pixel 2");
        deviceDataPixel.setChargeOnlyMode(true);
        deviceDataPixel.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        deviceDataPixel.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceDataPixel.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceDataPixel.setAutoReplyStatus(false);
        mDeviceStatusMap.put("00:02:04:Pixel", deviceDataPixel);
        mDeviceStatusManager.removeDeviceFromStatusMap(null);
    }
}