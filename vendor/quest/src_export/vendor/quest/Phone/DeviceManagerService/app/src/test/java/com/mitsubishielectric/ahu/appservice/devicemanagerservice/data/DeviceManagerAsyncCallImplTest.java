/**
 * @file DeviceManagerAsyncCallImplTest.java
 * @brief This file is for JUNIT testcases of DeviceManagerAsyncCallImpl
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.ParameterizedRobolectricTestRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief This class is for JUNIT testcases of mDeviceManagerAsyncCallImpl
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, BluetoothAdapter.class})
public class DeviceManagerAsyncCallImplTest {
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    @Mock
    LogUtility mLogUtility;
    @Mock
    Handler mDeviceManagerCallBackEventHandler;
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;
    @InjectMocks
    DeviceManagerAsyncCallImpl mDeviceManagerAsyncCallImpl;


    /**
     * Hash map instance of paired device list
     */
    private static HashMap<String, DeviceData>  sPairedDeviceListMap;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

    }

    @Test
    public void test_changeProfileEnableStatus() throws Exception {
        mDeviceManagerAsyncCallImpl.changeProfileEnableStatus("deviceId", 0, true, true);
    }

    @Test
    public void test_setMultiPhoneSupport() throws Exception {
        mDeviceManagerAsyncCallImpl.setMultiPhoneSupport(true);
    }

    @Test
    public void test_startProjectionWithId() throws Exception {
        mDeviceManagerAsyncCallImpl.startProjectionWithId(0, 0);
    }

    @Test
    public void test_disconnectDevice() throws Exception {
        mDeviceManagerAsyncCallImpl.disconnectDevice("deviceId", 0);
    }

    @Test
    public void test_changeProfileConnectionState() throws Exception {
        mDeviceManagerAsyncCallImpl.changeProfileConnectionState("deviceId", 0, 0);
    }

    @Test
    public void test_deviceConnectionStatusChange() throws Exception {
        mDeviceManagerAsyncCallImpl.deviceConnectionStatusChange("deviceId", 0, 0, true);
    }

    @Test
    public void test_changeChargeOnlyMode() throws NoSuchFieldException,
            IllegalAccessException {
        mDeviceManagerAsyncCallImpl.changeChargeOnlyMode("deviceId", false, false);
    }

    @Test
    public void test_changeDeviceConnectionStatus() throws Exception {
        mDeviceManagerAsyncCallImpl.changeDeviceConnectionStatus("deviceId", true);
    }
    /**
     * @brief Test case  for requestPbapConnectionChange .

     */
    @Test
    public void test_requestPbapConnectionChange() throws Exception {
        mDeviceManagerAsyncCallImpl.requestPbapConnectionChange("deviceId", true);
    }

    @Test
    public void test_setDndStatus() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {

        mDeviceManagerAsyncCallImpl.setDndStatus("deviceId", true);
    }

    /**
     * @brief Test case to  set auto reply status of device.
     * */
    @Test
    public void test_setAutoReplyStatus() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {
        mDeviceManagerAsyncCallImpl.setAutoReplyStatus("deviceId", true);
    }

    /**
     * @brief Test case to  set auto reply option
     */@Test
    public void test_setAutoReplyType() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {
        mDeviceManagerAsyncCallImpl.setAutoReplyType("deviceId", 0);
    }

    /**
     * @brief Test case for setCustomAutoReplyMessage
     */
    @Test
    public void test_setCustomAutoReplyMessage() throws Exception {
        String deviceId = "00:55:AA";
        mDeviceManagerAsyncCallImpl.setCustomAutoReplyMessage(new DeviceData(null, null,
                Arrays.<String>asList("String")));
    }

    /**
     * @brief Test case for setDeviceFavorite
     */
    @Test
    public void test_setDeviceFavorite() throws Exception {
        mDeviceManagerAsyncCallImpl.setDeviceFavorite(0, "message");
    }

    @Test
    public void test_replaceDevice() throws Exception {
        mDeviceManagerAsyncCallImpl.replaceDevice("deviceIdToDisconnect", "deviceIdToConnect", 0);
    }

    @Test
    public void test_setActivePhone() throws Exception {
        mDeviceManagerAsyncCallImpl.setActivePhone("deviceId");
    }

    @Test
    public void test_startProjection() throws Exception {

        int profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(profileType);
        mDeviceManagerAsyncCallImpl.startProjection(new DeviceData(null, null,
                Arrays.<String>asList("String")), 0);
    }

    @Test
    public void test_resetAutoConnection() throws Exception {
        mDeviceManagerAsyncCallImpl.resetAutoConnection();
    }

    @Test
    public void test_setGlobalDndStatus() throws Exception {
        mDeviceManagerAsyncCallImpl.setGlobalDndStatus(true);
    }

    @Test
    public void test_setAutoReplyMsgOptionStatus() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {

        mDeviceManagerAsyncCallImpl.setAutoReplyMsgOptionStatus("deviceId",DeviceConstants
                .SUCCESS);
    }

    @Test
    public void test_handleBtReceiverActions() throws Exception {
        mDeviceManagerAsyncCallImpl.handleBtReceiverActions(null);
    }

    /**
     * @brief Test switchToHfp method
     */
    @Test
    public void test_switchToHfp(){
        int deviceId = 0;
        DeviceData devicedata = new DeviceData("Test", "123",
                Arrays.<String>asList("String"));
//        ConnectionManager connectionManager = Mock(ConnectionManager.class);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(0,DeviceConstants.ConnectionState.CONNECTED);
        devicedata.setProfileMap(profileMap);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(1)).thenReturn(devicedata);
        mDeviceManagerAsyncCallImpl.switchToHfp(1);
    }

    @Test
    public void test_switchToHfpElse(){
        int deviceId = 0;
        DeviceData devicedata = new DeviceData("Test", "123",
                Arrays.<String>asList("String"));
//        ConnectionManager connectionManager = Mock(ConnectionManager.class);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(0,DeviceConstants.ConnectionState.DISCONNECTED);
        devicedata.setProfileMap(profileMap);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(1)).thenReturn(devicedata);
        mDeviceManagerAsyncCallImpl.switchToHfp(1);
    }
    @Test
    public void test_switchToHfpNullCase(){
        int deviceId = 0;
        DeviceData devicedata = new DeviceData(null, null,
                null);
        when(mConnectionPolicyManager.getDeviceDataFromDevId(anyInt())).thenReturn(null);
        mDeviceManagerAsyncCallImpl.switchToHfp(1);
    }



    /**
     * @brief Method used to test setGlobalDndForceStatus() method.
     */
    @Test
    public void test_setGlobalDndForceStatus() {
        mDeviceManagerAsyncCallImpl.setGlobalDndForceStatus(false);
    }

    /**
     * @brief Method to test startHandleProjectionTimer()
     */
    @Test
    public void test_startHandleProjectionTimer() throws Exception{
        Method method = mDeviceManagerAsyncCallImpl.getClass().getDeclaredMethod
                ("startHandleProjectionTimer", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceManagerAsyncCallImpl, 0,0);
    }

    /**
     * @brief Method to test cancelHandleProjectionTimer()
     */
    @Test
    public void test_cancelHandleProjectionTimer() throws Exception{
        Method method = mDeviceManagerAsyncCallImpl.getClass().getDeclaredMethod
                ("cancelHandleProjectionTimer");
        method.setAccessible(true);
        method.invoke(mDeviceManagerAsyncCallImpl);
    }

    /**
     * @brief Method to test setHandleProjectionEventReceived()
     */
    @Test
    public void test_setHandleProjectionEventReceived() {
        mDeviceManagerAsyncCallImpl.setHandleProjectionEventReceived(true);
    }

    /**
     * @brief Method to test isProjectionRequestHandled()
     */
    @Test
    public void test_isProjectionRequestHandled() throws Exception {
        int connectionManagerId = 5;
        int profileType = DeviceConstants.PROFILE_CAR_PLAY;
        boolean result = mDeviceManagerAsyncCallImpl.isProjectionRequestHandled(connectionManagerId, profileType);
        Assert.assertEquals(false, result);
    }
}
