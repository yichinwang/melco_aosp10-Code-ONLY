/**
 * @file        DeviceListManagerTest.java
 * @brief       Class to test DeviceListManager.java
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.app.Application;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.RemoteException;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

import org.junit.After;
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
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class to test DeviceListManager.java
 */
@Config(manifest = Config.NONE)
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DeviceListManager.class, DeviceInfoDbHandler.class,
        BluetoothDevice.class, BidiFormatter.class})
public class DeviceListManagerTest {

    /**
     * String constant for sInstance singleton
     */
    private String CONST_SINGLETON_INSTANCE_NAME = "sInstance";

    /**
     * Instance of DeviceData;
     */
    DeviceData deviceDataPixel;

    /**
     * Instance of DeviceInfoDbHandler;
     */
    DeviceInfoDbHandler mDeviceInfoDbHandler;


    /**
     * Collection of DeviceList;
     */
    @Mock
    CopyOnWriteArrayList<String> mFavoriteDeviceList;

    /**
     * String constant for device id
     */
    private String CONST_DEVICE_ID = "AA:00:11:22";

    /**
     * Sample List to hold favorite devices list.
     */
    CopyOnWriteArrayList<String> mFavoriteDeviceListSampleData = new CopyOnWriteArrayList<>();

    String deviceIdPixel = "00:02:04:Pixel";
    String deviceIdIphone = "00:02:FF:IPhone";
    String deviceIdIphoneX = "00:02:RR:VV:X";
    String deviceIdGalaxy = "00:02:RR:VV:Galaxy";
    String deviceIdTest = "00:02:RR:VV:Test";

    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;
    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;
    /**
     * Instance of DeviceListManager
     */
    private DeviceListManager mDeviceListManager;

    /**
     * Instance of IDeviceConnectionStatus
     */
    // @InjectMocks
    private IDeviceListCallbacks mDeviceListCallbacks;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in DeviceListManager class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mDeviceListManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mDeviceListManager, value);


    }


    /**
     * @brief This method will run to
     * initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        mDeviceListCallbacks = mock(IDeviceListCallbacks.class);
        IDeviceListManagerListener iDeviceListManagerListener = Mockito
                .mock(IDeviceListManagerListener.class);
        suppress(constructor(DeviceInfoDbHandler.class));
        mDeviceInfoDbHandler = Mockito.mock(DeviceInfoDbHandler.class);
        mDeviceListManager = new DeviceListManager
                (mContext, mDeviceListCallbacks);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
        deviceDataPixel = new DeviceData();
        deviceDataPixel.setDeviceId(deviceIdPixel);
        deviceDataPixel.setBluetoothAddress(deviceIdPixel);
        deviceDataPixel.setChargeOnlyMode(true);
        deviceDataPixel.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        deviceDataPixel.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceDataPixel.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceDataPixel.setAutoReplyStatus(false);
        mFavoriteDeviceListSampleData.add(deviceIdPixel);
        mFavoriteDeviceList = mock(CopyOnWriteArrayList.class);
        when(mFavoriteDeviceList.indexOf(anyObject())).thenReturn(1);
        BidiFormatter bidiFormatter = Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
    }

    /**
     * @brief Method to test setMultiPhoneSupport with status true
     */
    @Test
    public void test_setMultiPhoneSupport_statusTrue() {
        mDeviceListManager.setMultiPhoneSupport(true);

    }

    /**
     * @brief Method to test setMultiPhoneSupport with status false and empty connected list
     */
    @Test
    public void test_setMultiPhoneSupport_statusFalseWithEmptyConnectedList() throws
            RemoteException {
        when(mDeviceListCallbacks.getConnectedDeviceList(DeviceConstants.PROFILE_HFP))
                .thenReturn(new ArrayList<DeviceData>());
        // method call
        mDeviceListManager.setMultiPhoneSupport(false);
        verify(mDeviceListCallbacks, times(0))
                .disconnectDevice(anyString(), anyInt());
    }

    /**
     * @brief Method to test setMultiPhoneSupport with status false and connected list size 2
     * with device 1 as active
     */
    @Test
    public void test_setMultiPhoneSupport_statusFalseWithConnectedListSize2Device1Active()
            throws Exception {
        ArrayList<DeviceData> connectedDeviceList = new ArrayList<>();
        DeviceData deviceData1 = new DeviceData();
        String deviceID1 = "111";
        deviceData1.setDeviceId(deviceID1);
        connectedDeviceList.add(deviceData1);
        DeviceData deviceData2 = new DeviceData();
        String deviceID2 = "222";
        deviceData2.setDeviceId(deviceID2);
        connectedDeviceList.add(deviceData2);
        when(mDeviceListCallbacks.getConnectedDeviceList(DeviceConstants.PROFILE_HFP))
                .thenReturn(connectedDeviceList);
        when(mDeviceListCallbacks.getActivePhone()).thenReturn(deviceID1);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        // method call
        mDeviceListManager.setMultiPhoneSupport(false);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID2, DeviceConstants.PROFILE_HFP);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID2, DeviceConstants.PROFILE_HFP);
    }

    /**
     * brief test case for addSettings
     */
    @Test
    public void test_addSettings() {
        mDeviceListManager
                .addSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID, 1, 2);
        int actualValue = mDeviceListManager
                .getGlobalSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID, 1);

        mDeviceListManager
                .addSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID, 1, 3);
        int actualValue2 = mDeviceListManager
                .getGlobalSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID, 1);
        System.out.println(actualValue2);
        assertEquals(0, actualValue2);
    }

    /**
     * @throws RemoteException
     * @brief Method to test setMultiPhoneSupport with status false and connected list size 2
     * with device 2 as active
     */
    @Test
    public void test_setMultiPhoneSupport_statusFalseWithConnectedListSize2Device2Active()
            throws Exception {
        ArrayList<DeviceData> connectedDeviceList = new ArrayList<>();
        DeviceData deviceData1 = new DeviceData();
        String deviceID1 = "111";
        deviceData1.setDeviceId(deviceID1);
        connectedDeviceList.add(deviceData1);
        DeviceData deviceData2 = new DeviceData();
        String deviceID2 = "222";
        deviceData2.setDeviceId(deviceID2);
        connectedDeviceList.add(deviceData2);
        when(mDeviceListCallbacks.getConnectedDeviceList(DeviceConstants.PROFILE_HFP))
                .thenReturn(connectedDeviceList);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        when(mDeviceListCallbacks.getActivePhone()).thenReturn(deviceID2);
        // method call
        mDeviceListManager.setMultiPhoneSupport(false);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID1, DeviceConstants.PROFILE_HFP);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID1, DeviceConstants.PROFILE_HFP);
    }

    /**
     * @throws RemoteException
     * @brief Method to test setMultiPhoneSupport with status false and connected list size 3
     * with device 1 as active
     */
    @Test
    public void test_setMultiPhoneSupport_statusFalseWithConnectedListSize3Device1Active()
            throws Exception {
        ArrayList<DeviceData> connectedDeviceList = new ArrayList<>();
        DeviceData deviceData1 = new DeviceData();
        String deviceID1 = "111";
        deviceData1.setDeviceId(deviceID1);
        connectedDeviceList.add(deviceData1);
        DeviceData deviceData2 = new DeviceData();
        String deviceID2 = "222";
        deviceData2.setDeviceId(deviceID2);
        connectedDeviceList.add(deviceData2);
        DeviceData deviceData3 = new DeviceData();
        String deviceID3 = "333";
        deviceData3.setDeviceId(deviceID3);
        connectedDeviceList.add(deviceData3);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        when(mDeviceListCallbacks.getConnectedDeviceList(DeviceConstants.PROFILE_HFP))
                .thenReturn(connectedDeviceList);
        when(mDeviceListCallbacks.getActivePhone()).thenReturn(deviceID1);
        // method call
        mDeviceListManager.setMultiPhoneSupport(false);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID2, DeviceConstants.PROFILE_HFP);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID2, DeviceConstants.PROFILE_HFP);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID3, DeviceConstants.PROFILE_HFP);
        verify(mDeviceListCallbacks, times(1))
                .disconnectDevice(deviceID3, DeviceConstants.PROFILE_HFP);
    }

    /**
     * @throws RemoteException
     * @brief Method to test setMultiPhoneSupport with status false and null connected list
     */
    @Test
    public void test_setMultiPhoneSupport_statusFalseWithNullConnectedList() throws
            RemoteException {
        ArrayList<DeviceData> connectedList = null;
        when(mDeviceListCallbacks.getConnectedDeviceList(DeviceConstants.PROFILE_HFP))
                .thenReturn(connectedList);
        // method call
        mDeviceListManager.setMultiPhoneSupport(false);
        verify(mDeviceListCallbacks, times(0))
                .disconnectDevice(anyString(), anyInt());
    }


    /**
     * @brief Test case to check getSortedDeviceList with favorite()
     */
    @Test
    public void test_getSortedDeviceListWithFavorite() {
        mDeviceListManager.addDevice(deviceDataPixel);
        DeviceData deviceDataIphoneGalaxy = new DeviceData();
        deviceDataIphoneGalaxy.setDeviceId(deviceIdGalaxy);
        deviceDataIphoneGalaxy.setBluetoothAddress(deviceIdGalaxy);
        deviceDataIphoneGalaxy.setBluetoothAddress(deviceIdGalaxy);
        deviceDataIphoneGalaxy.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceDataIphoneGalaxy.setAutoReplyStatus(false);
        mDeviceListManager.addDevice(deviceDataIphoneGalaxy);
        DeviceData deviceDataTest = new DeviceData();
        deviceDataTest.setDeviceId(deviceIdTest);
        deviceDataTest.setBluetoothAddress(deviceIdTest);
        deviceDataTest.setBluetoothAddress(deviceIdTest);
        deviceDataTest.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceDataTest.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceDataTest.setAutoReplyStatus(false);
        mDeviceListManager.addDevice(deviceDataTest);
        mDeviceListManager.setLastActiveState(deviceIdPixel, DeviceConstants.PROFILE_HFP,
                BluetoothProfile.STATE_CONNECTED);
        mDeviceListManager.setLastActiveState(deviceIdGalaxy, DeviceConstants.PROFILE_HFP,
                BluetoothProfile.STATE_DISCONNECTED);
        mDeviceListManager.setLastActiveState(deviceIdIphone, DeviceConstants.PROFILE_HFP,
                BluetoothProfile.STATE_CONNECTED);
        mDeviceListManager.setLastActiveState(deviceIdIphoneX, DeviceConstants.PROFILE_HFP,
                BluetoothProfile.STATE_DISCONNECTED);
        mDeviceListManager.setLastActiveState(deviceIdTest, DeviceConstants.PROFILE_HFP,
                BluetoothProfile.STATE_DISCONNECTED);

        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");
        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);

        mDeviceListManager.setDeviceFavorite(1, deviceIdIphoneX);
        mDeviceListManager.setDeviceFavorite(2, deviceIdGalaxy);
        mDeviceListManager.setDeviceFavorite(2, deviceIdPixel);
        mDeviceListManager.setDeviceFavorite(0, deviceIdPixel);


    }

    /**
     * @brief Test case to check getSortedDeviceList with favorite()
     */
    @Test
    public void test_getSortedDeviceList() {
        mDeviceListManager.getSortedDeviceList();

    }

    /**
     * @brief Test case to check getSortedDeviceList with Null mDeviceInfoDbHandler
     */
    @Test
    public void test_getSortedDeviceListNull() {
        mDeviceListManager.getSortedDeviceList();

    }


    /**
     * @brief Test case to check getSortedConnectedDeviceList()
     */
    @Test
    public void test_getSortedConnectedDeviceList() throws Exception {
        ArrayList<BluetoothDevice> bluetoothDevices = new ArrayList<>();
        ArrayList<String> sSortedArrayList = new ArrayList<>();
        sSortedArrayList.add("a");
        setPrivateField("sSortedArrayList",sSortedArrayList);
        assertNotNull(mDeviceListManager
                .getSortedConnectedDeviceList(bluetoothDevices));
    }

    /**
     * @brief test case for setDndCustomAutoReplyMessage()
     */
    @Test
    public void test_setDndCustomAutoReplyMessage() {
        mDeviceListManager.setDndCustomAutoReplyMessage(CONST_DEVICE_ID,
                "Custom message");
    }

    /**
     * @brief test case for setDndAutoReplyMsgOption() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_setDndAutoReplyMsgOptionInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.setDndAutoReplyMsgOption("", 0);
        setPrivateField("mDeviceInfoDbHandler", null);
    }


    /**
     * @brief test case for setDndCustomAutoReplyMessage() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_setDndCustomAutoReplyMessageInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.setDndCustomAutoReplyMessage(CONST_DEVICE_ID,
                "Custom message");
        setPrivateField("mDeviceInfoDbHandler", null);
    }

    /**
     * @brief test case for setDndAutoReplyOption()
     */
    @Test
    public void test_setDndAutoReplyOption() {
        mDeviceListManager.setDndAutoReplyOption(CONST_DEVICE_ID,
                1);

    }

    /**
     * @brief test case for setDndAutoReplyOption() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_setDndAutoReplyOptionInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.setDndAutoReplyOption(CONST_DEVICE_ID,
                1);
        setPrivateField("mDeviceInfoDbHandler", null);

    }

    /**
     * @brief test case for releaseResources()
     */
    @Test
    public void releaseResources() {
        mDeviceListManager.releaseResources();
    }

    /**
     * @brief test case for getAllDeviceSettings()
     */
    @Test
    public void test_getAllDeviceSettings() throws Exception {
        ArrayList<DeviceData> deviceDataArrayList
                = mDeviceListManager.getAllDeviceSettings();
        Assert.assertTrue(deviceDataArrayList.isEmpty());

    }

    /**
     * @brief test case for getAllDeviceSettings() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_getAllDeviceSettingsInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        ArrayList<DeviceData> deviceDataArrayList
                = mDeviceListManager.getAllDeviceSettings();
        Assert.assertTrue(deviceDataArrayList.isEmpty());
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for setLastActiveState() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_setLastActiveStateInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.setLastActiveState("", 0,
                DeviceConstants.ConnectionState.CONNECTED);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief Test case to check set phone Status function with device id value as null.
     */
    @Test
    public void test_setPhoneStatus_deviceIdNull() {
        String deviceId = null;
        boolean status = false;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:00:22:33:CC");
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        // method call
        HashMap<Integer, Boolean> actualMap = new HashMap<>();
        actualMap.put(DeviceConstants.PROFILE_HFP, false);
        actualMap.put(DeviceConstants.PROFILE_PBAP, true);
        mDeviceListManager.setProfileEnableStatus(deviceId, actualMap);
    }

    /**
     * @brief Test case to check set phone Status function with mDeviceInfoDbHandler value as null.
     */
    @Test
    public void test_setProfileEnableStatusInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.setProfileEnableStatus("", null);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief Test case to check set phone Status function with device id value as empty.
     */
    @Test
    public void test_setPhoneStatus_deviceIdEmpty() {
        String deviceId = DeviceServiceConstants.CONST_EMPTY;
        boolean status = false;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:00:22:33:CC");
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        // method call
        HashMap<Integer, Boolean> actualMap = new HashMap<>();
        actualMap.put(DeviceConstants.PROFILE_HFP, false);
        actualMap.put(DeviceConstants.PROFILE_PBAP, true);
        mDeviceListManager.setProfileEnableStatus(deviceId, actualMap);
    }

    /**
     * @brief Test case to check set phone Status function with valid device id.
     */
    @Test
    public void test_setProfileEnableStatus_validDeviceIdEnabledOrDisabled() {
        String deviceId = "AA:00:22:33:CC";
        boolean status = true;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        HashMap<Integer, Boolean> actualMap = new HashMap<>();
        actualMap.put(DeviceConstants.PROFILE_HFP, false);
        actualMap.put(DeviceConstants.PROFILE_PBAP, true);
        mDeviceListManager.setProfileEnableStatus(deviceId, actualMap);
        // method call
        mDeviceListManager.setProfileEnableStatus(deviceId, deviceData.getProfileEnableStatus());
    }

    /**
     * @brief Test case to check setDeviceFavorite with device id as null.
     */
    @Test
    public void test_setDeviceFavorite_deviceIdNull() throws Exception {
        String deviceId = null;
        int favoriteIndex = DeviceConstants.DEVICE_FAVORITE_INDEX_ONE;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:00:22:33:CC");
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        // method call
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
    }

    /**
     * @brief Test case to check setDeviceFavorite with
     * same device id multiple times
     */
    @Test
    public void test_setDeviceFavorite_deviceIdMuliple() throws Exception {
        String deviceId = "AA:00:22:33:CC";
        int favoriteIndex = DeviceConstants.DEVICE_FAVORITE_INDEX_ONE;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
        mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
    }

    /**
     * @brief Test case to check setDeviceFavorite with device id as null.
     */
    @Test
    public void test_setDeviceFavorite_replaceDeviceFavorite() throws Exception {
        int favoriteIndex = DeviceConstants.DEVICE_FAVORITE_INDEX_ONE;
        setPrivateField("mFavoriteDeviceList", mFavoriteDeviceList);
        when(mFavoriteDeviceList.size()).thenReturn(2);
        when(mDeviceInfoDbHandler
                .deleteDeviceFavorite(anyString(), anyString())).thenReturn(true);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        when(mFavoriteDeviceList.get(anyInt())).thenReturn("AA:00:22:33:DD");
        mDeviceListManager
                .setDeviceFavorite(1, "AA:00:22:33:CC");
        when(mDeviceInfoDbHandler.checkDeviceInFavorite(anyString(), anyString())).thenReturn(true);
        when(mDeviceInfoDbHandler
                .updateDeviceFavorite(anyString(), anyString(), anyInt())).thenReturn(true);
        mDeviceListManager
                .setDeviceFavorite(1, "AA:00:22:33:CC");


    }

    /**
     * @brief Test case to check setDeviceFavorite with device id as null.
     */
    @Test
    public void test_setDeviceFavorite_replaceDeviceFavoriteFav1() throws Exception {
        String deviceIdIphone8 = "AA:00:22:33:CC";
        String deviceIdIphoneX = "AA:00:22:33:DD";
        String deviceIdPixel = "AA:00:22:33:EE";
        DeviceData iphone8 = new DeviceData();
        iphone8.setDeviceId(deviceIdIphone8);
        iphone8.setDeviceName("Iphone 8");
        DeviceData iphoneX = new DeviceData();
        iphoneX.setDeviceId(deviceIdIphoneX);
        iphoneX.setDeviceName("Iphone x");
        DeviceData pixel = new DeviceData();
        pixel.setDeviceId(deviceIdPixel);
        pixel.setDeviceName("Pixel");
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        mDeviceListManager.addDevice(iphone8);
        mDeviceListManager.addDevice(iphoneX);
        mDeviceListManager.addDevice(pixel);
        // method call
        mDeviceListManager
                .setDeviceFavorite(1, deviceIdIphone8);
        mDeviceListManager
                .setDeviceFavorite(2, deviceIdIphoneX);
        mDeviceListManager
                .setDeviceFavorite(1, deviceIdPixel);
    }

    /**
     * @brief Test case to check setDeviceFavorite with device id as empty.
     */
    @Test
    public void test_setDeviceFavorite_deviceIdEmpty() throws Exception {
        String deviceId = "";
        int favoriteIndex = DeviceConstants.DEVICE_FAVORITE_INDEX_ONE;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:00:22:33:CC");
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        // method call
        mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
    }

    /**
     * @brief Test case to check setDeviceFavorite with valid device id and
     * negative favorite index.
     */
    @Test
    public void test_setDeviceFavorite_validDeviceIdNegativeFavoriteIndex() throws Exception {
        String deviceId = "AA:00:11:22:33";
        int favoriteIndex = DeviceServiceConstants.INDEX_MINUS_ONE;
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        // method call
        mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
    }

    /**
     * @brief Test case to check setDeviceFavorite with valid device id and
     * favorite index as zero.
     */
    @Test
    public void test_setDeviceFavorite_validDeviceIdDefaultFavoriteIndex() throws Exception {
        String deviceId = "AA:00:11:22:33";
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        int favoriteIndex = DeviceServiceConstants.DEFAULT_INDEX_ZERO;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:00:22:33:CC");
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        // method call
        mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
    }

    /**
     * @brief Test case to check setDeviceFavorite with valid device id and
     * valid favorite index.
     */
    @Test
    public void test_setDeviceFavorite_validDeviceIdValidFavoriteIndex() throws Exception {
        String deviceId = "AA:00:11:22:33";
        int favoriteIndex = DeviceConstants.DEVICE_FAVORITE_INDEX_ONE;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA:00:11:22:33");
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        // method call
        mDeviceListManager.setDeviceFavorite(favoriteIndex, deviceId);
    }

    /**
     * @brief Test case to check addDevice function with  Device Data value as null.
     */
    @Test
    public void test_addDevice_deviceDataNull() {
        DeviceData deviceData = null;
        // method call
        mDeviceListManager.addDevice(deviceData);
    }


    /**
     * @brief Test case to check addDevice update
     */
    @Test
    public void test_add_device_update() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceName("Iphone Via USB");
        deviceData.setDeviceId("IPhoneID");
        // method call
        mDeviceListManager.addDevice(deviceData);
        DeviceData deviceDataUpdata = new DeviceData();
        deviceDataUpdata.setDeviceName("Iphone Via USB");
        deviceDataUpdata.setDeviceId("IPhoneID");
        deviceDataUpdata.setBluetoothAddress("IphoneBluetoothID");
        mDeviceListManager.addDevice(deviceDataUpdata);
        System.out.println(mDeviceListManager.getSortedDeviceList());
    }

    /**
     * @brief Test case to check addDevice function with valid Device Data.
     */
    @Test
    public void test_addDevice_validDeviceData() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        deviceData.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceData.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceData.setAutoReplyStatus(false);
        // method call
        mDeviceListManager.addDevice(deviceData);
    }

    /**
     * @brief Test case to check set checkDeviceIdInDb function with device id value as null.
     */
    @Test
    public void test_checkDeviceIdInDb_deviceIdNull() {
        String deviceId = null;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        mDeviceListManager.addDevice(deviceData);
        // method call
        assertFalse(mDeviceListManager.checkDeviceIdInDb(deviceId));
    }

    /**
     * @brief Test case to check set checkDeviceIdInDb function with mDeviceInfoDbHandler value as null.
     */
    @Test
    public void test_checkDeviceIdInDbInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler",null);
        assertFalse(mDeviceListManager.checkDeviceIdInDb(""));
        setPrivateField("mDeviceInfoDbHandler",mDeviceInfoDbHandler);
    }

    /**
     * @brief Test case to check set checkDeviceIdInDb function with device id value as empty.
     */
    @Test
    public void test_checkDeviceIdInDb_deviceIdEmpty() {
        String deviceId = DeviceServiceConstants.CONST_EMPTY;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        mDeviceListManager.addDevice(deviceData);
        // method call
        assertEquals(false,
                mDeviceListManager.checkDeviceIdInDb(deviceId));
    }

    /**
     * @brief Test case to check set checkDeviceIdInDb function with proper device id
     * and available in table.
     */
    @Test
    public void test_checkDeviceIdInDb_validDeviceIdAvailableInDb() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        deviceData.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceData.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceData.setAutoReplyStatus(false);
        mDeviceListManager.addDevice(deviceData);
        // method call
        assertEquals(false, mDeviceListManager
                .checkDeviceIdInDb(CONST_DEVICE_ID));
    }

    /**
     * @brief Test case to check set checkDeviceIdInDb function with proper device id
     * and not available in table.
     */
    @Test
    public void test_checkDeviceIdInDb_validDeviceIdNotAvailableInDb() {
        String deviceId = "AA:00:11:23";
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
        deviceData.setCustomAutoReplyMessage("Call you later I am in driving");
        deviceData.setAutoReplyMsgOption(DeviceServiceConstants.INDEX_ONE);
        deviceData.setAutoReplyStatus(false);
        mDeviceListManager.addDevice(deviceData);
        // method call
        assertEquals(false, mDeviceListManager.checkDeviceIdInDb(deviceId));
    }

    /**
     * @brief Test case to check removeDevice function with  Device id value as null.
     */
    @Test
    public void test_removeDevice_deviceIdNull() throws Exception {
        String deviceId = null;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        // method call
        mDeviceListManager.removeDevice(deviceId);
    }

    /**
     * @brief Test case to check removeDevice function with mDeviceInfoDbHandler null
     */
    @Test
    public void test_removeDeviceInfoDbNulll() throws Exception {
        setPrivateField("mDeviceInfoDbHandler",null);
        String deviceId = null;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        // method call
        mDeviceListManager.removeDevice(deviceId);
        setPrivateField("mDeviceInfoDbHandler",mDeviceInfoDbHandler);
    }

    /**
     * @brief Test case to check removeDevice function with  Device id value as empty.
     */
    @Test
    public void test_removeDevice_deviceIdEmpty() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        // method call
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        mDeviceListManager.removeDevice(CONST_DEVICE_ID);
    }

    /**
     * @brief Test case to check removeDevice function with valid device id and available in table.
     */
    @Test
    public void test_removeDevice_validDeviceIdAvailableInDb() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        when(mDeviceInfoDbHandler.getFavoriteList("1234")).thenReturn(mFavoriteDeviceListSampleData);
        setPrivateField("mUserProfileId", "1234");
        // method call
        mDeviceListManager.removeDevice(CONST_DEVICE_ID);
    }

    /**
     * @brief Test case to check removeDevice function with valid device id and
     * not available in table.
     */
    @Test
    public void test_removeDevice_validDeviceIdNotAvailableInDb() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        mDeviceListManager.addDevice(deviceData);
        // method call
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");
        when( mDeviceInfoDbHandler.getFavoriteList(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID)).thenReturn(list);
        mDeviceListManager.removeDevice(CONST_DEVICE_ID);
    }

    /**
     * @brief Test case to check handleDeviceDisconnection
     */
    @Test
    public void test_handleDeviceDisconnection() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        DeviceData deviceData2 = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        deviceData2.setDeviceId(CONST_DEVICE_ID);
        deviceData2.setDeviceName("Iphone 11");
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        connectedDeviceList.add(deviceData);
        connectedDeviceList.add(deviceData2);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");
        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        mDeviceListManager.handleDeviceDisconnection(true,connectedDeviceList);
    }

    /**
     * @brief Test case to check handleDeviceDisconnection
     */
    @Test
    public void test_handleDeviceDisconnection_ifCondition() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        DeviceData deviceData2 = new DeviceData();
        deviceData.setDeviceId("AA:00:11:23");
        deviceData.setDeviceName("Iphone 8");
        deviceData2.setDeviceId(CONST_DEVICE_ID);
        deviceData2.setDeviceName("Iphone 11");
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        connectedDeviceList.add(deviceData);
        connectedDeviceList.add(deviceData2);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");

        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        when(mDeviceListCallbacks.getCurrentCallList()).thenReturn(callDataList);
        when(callData.getCallStatus()).thenReturn(2, 0);
        when(callData.getDeviceId()).thenReturn("", "AA:00:11:23");

        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        mDeviceListManager.handleDeviceDisconnection(true, connectedDeviceList);
    }

    /**
     * @brief Test case to check handleDeviceDisconnection
     */
    @Test
    public void test_handleDeviceDisconnection_elseIfCondition() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        DeviceData deviceData2 = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        deviceData2.setDeviceId("AA:00:11:23");
        deviceData2.setDeviceName("Iphone 11");
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        connectedDeviceList.add(deviceData);
        connectedDeviceList.add(deviceData2);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");

        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        when(mDeviceListCallbacks.getCurrentCallList()).thenReturn(callDataList);
        when(callData.getCallStatus()).thenReturn(2, 0);
        when(callData.getDeviceId()).thenReturn("", "AA:00:11:23");

        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        mDeviceListManager.handleDeviceDisconnection(true, connectedDeviceList);
    }

    /**
     * @brief Test case to check handleDeviceDisconnection
     */
    @Test
    public void test_handleDeviceDisconnection_elseCondition() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        DeviceData deviceData2 = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
        deviceData.setDeviceName("Iphone 8");
        deviceData2.setDeviceId(CONST_DEVICE_ID);
        deviceData2.setDeviceName("Iphone 11");
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        connectedDeviceList.add(deviceData);
        connectedDeviceList.add(deviceData2);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add(CONST_DEVICE_ID);

        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        when(mDeviceListCallbacks.getCurrentCallList()).thenReturn(callDataList);
        when(callData.getCallStatus()).thenReturn(2, 0);
        when(callData.getDeviceId()).thenReturn("", "AA:00:11:23");

        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        mDeviceListManager.handleDeviceDisconnection(true, connectedDeviceList);
    }

    /**
     * @brief Test case to check handleDeviceDisconnection
     */
    @Test
    public void test_handleDeviceDisconnection_noDevice() throws RemoteException {
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");
        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        mDeviceListManager.handleDeviceDisconnection(true, connectedDeviceList);
    }

    /*
     * @brief Testcase for method setSupportedProfiles
     */
    @Test
    public void test_setSupportedProfiles() {
        String deviceId = "AA:00:11:23";
        List<Integer> supportedProfiles = new ArrayList<>();
        supportedProfiles.add(DeviceConstants.PROFILE_HFP);
        supportedProfiles.add(DeviceConstants.PROFILE_PBAP);
        supportedProfiles.add(DeviceConstants.PROFILE_MAP);
        mDeviceListManager.setSupportedProfiles(deviceId, supportedProfiles);
    }

    /**
     * @brief test case for setSupportedProfiles() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_setSupportedProfilesInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler",null);
        String deviceId = "AA:00:11:23";
        List<Integer> supportedProfiles = new ArrayList<>();
        supportedProfiles.add(DeviceConstants.PROFILE_HFP);
        supportedProfiles.add(DeviceConstants.PROFILE_PBAP);
        supportedProfiles.add(DeviceConstants.PROFILE_MAP);
        mDeviceListManager.setSupportedProfiles(deviceId, supportedProfiles);
        setPrivateField("mDeviceInfoDbHandler",mDeviceInfoDbHandler);
    }

    /*
     * @brief Testcase for method setDndAutoReplyStatus
     *                      true case
     */
    @Test
    public void test_setDndAutoReplyStatus_true() {
        String deviceId = "AA:00:11:23";
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        deviceData.setDeviceName("Test Device");
        mDeviceListManager.addDevice(deviceData);
        mDeviceListManager.setDndAutoReplyStatus(deviceId, true);
    }

    /*
     * @brief Testcase for method setDndAutoReplyStatus
     *                      false case
     */
    @Test
    public void test_setDndAutoReplyStatus_false() {
        String deviceId = "AA:00:11:23";
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        deviceData.setDeviceName("Test Device");
        mDeviceListManager.addDevice(deviceData);
        mDeviceListManager.setDndAutoReplyStatus(deviceId, false);
    }

    /**
     * @brief test case for setDndAutoReplyStatus() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_setDndAutoReplyStatusInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        String deviceId = "AA:00:11:23";
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        deviceData.setDeviceName("Test Device");
        mDeviceListManager.addDevice(deviceData);
        mDeviceListManager.setDndAutoReplyStatus(deviceId, false);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for setDndAutoReplyMsgOption()
     */
    @Test
    public void test_setDndAutoReplyMsgOption() {
        String deviceId = "AA:00:11:23";
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(deviceId);
        deviceData.setDeviceName("Test Device");
        mDeviceListManager.addDevice(deviceData);
        mDeviceListManager.setDndAutoReplyMsgOption(deviceId, BluetoothProfile.STATE_CONNECTED);

    }

    /**
     * @brief test case for updateDeviceListSort()
     */
    @Test
    public void test_updateDeviceListSort() throws Exception {
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");
        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        mDeviceListManager.updateDeviceListSort();

    }

    /**
     * @brief test case for insertPersonalActFavData()
     */
    @Test
    public void test_insertPersonalActFavData() {
        String deviceId = "m23";
        mDeviceListManager.insertPersonalActFavData(deviceId);

    }

    /**
     * @brief test case for insertPersonalActFavData() with favoriteInsertStatus true
     */
    @Test
    public void test_insertPersonalActFavData_favTrue() {
        when( mDeviceInfoDbHandler
                        .insertDeviceFavorite(anyString(), anyString())).thenReturn(true);
        String deviceId = "m23";
        mDeviceListManager.insertPersonalActFavData(deviceId);

    }

    /**
     * @brief test case for setConnectionManagerDevId()
     */
    @Test
    public void test_setConnectionManagerDevId() {
        String deviceId = "m23";
        int connectionManagerDeviceId = 12;
        mDeviceListManager.setConnectionManagerDevId(deviceId, connectionManagerDeviceId);

    }

    /**
     * @brief test case for setConnectionManagerDevId() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_setConnectionManagerDevIdInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler",null);
        String deviceId = "m23";
        int connectionManagerDeviceId = 12;
        mDeviceListManager.setConnectionManagerDevId(deviceId, connectionManagerDeviceId);
        setPrivateField("mDeviceInfoDbHandler",mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for setChargeOnlyMode() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_setChargeOnlyModeInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler",null);
        mDeviceListManager.setChargeOnlyMode("", false);
        setPrivateField("mDeviceInfoDbHandler",mDeviceInfoDbHandler);

    }


    /**
     * @brief test case for getDeviceWithActiveCall()
     */
    @Test
    public void test_getDeviceWithActiveCall() {
        CallData callData = mock(CallData.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(callData);
        when(mDeviceListCallbacks.getCurrentCallList()).thenReturn(callDataList);
        when(callData.getCallStatus()).thenReturn(2, 0);
        when(callData.getDeviceId()).thenReturn("", "AA:00:11:23");
        assertEquals("AA:00:11:23", mDeviceListManager.getDeviceWithActiveCall());

    }

    /**
     * @brief test case for getConnectedProfiles()
     */
    @Test
    public void test_getConnectedProfiles() {
        List<Integer> profileList = new ArrayList<>();
        profileList.add(0);
        when(mDeviceInfoDbHandler.getConnectedProfiles("AA:00:11:23")).thenReturn(profileList);
        assertEquals(profileList, mDeviceListManager.getConnectedProfiles("AA:00:11:23"));

    }

    /**
     * @brief test case for getConnectedProfiles() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getConnectedProfilesNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        assertEquals(null, mDeviceListManager.getConnectedProfiles("AA:00:11:23"));
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for getProfileEnableStatus()
     */
    @Test
    public void test_getProfileEnableStatus() {
        Map<Integer, Boolean> profileEnableStatus = new HashMap<>();
        profileEnableStatus.put(0, true);
        when(mDeviceInfoDbHandler.getProfileEnableStatus("AA:00:11:23")).thenReturn(profileEnableStatus);
        assertEquals(profileEnableStatus, mDeviceListManager.getProfileEnableStatus("AA:00:11:23"));

    }

    /**
     * @brief test case for getProfileEnableStatus() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getProfileEnableStatusNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        Map<Integer, Boolean> profileEnableStatus = new HashMap<>();
        assertEquals(profileEnableStatus, mDeviceListManager.getProfileEnableStatus("AA:00:11:23"));
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for getFavoriteList() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getFavoriteListNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.getFavoriteList();
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for addSettings() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_addSettingstNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.addSettings("", 0, 0);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for addDisconnectionCount()
     */
    @Test
    public void test_addDisconnectionCount() {
        mDeviceListManager.addDisconnectionCount(1, 1);

    }

    /**
     * @brief test case for addDisconnectionCount() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_addDisconnectionCountNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.addDisconnectionCount(1, 1);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for addDevice() with null DeviceData
     */
    @Test
    public void test_addDeviceNullDeviceData() throws Exception {
        mDeviceListManager.addDevice(null);
    }

    /**
     * @brief test case for updateDisconnectionCount()
     */
    @Test
    public void test_updateDisconnectionCount() {
        mDeviceListManager.updateDisconnectionCount(1, 1);

    }

    /**
     * @brief test case for updateDisconnectionCount() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_updateDisconnectionCountNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.updateDisconnectionCount(1, 1);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for getMaxIgnitionId()
     */
    @Test
    public void test_getMaxIgnitionId() {
        int maxId = 1;
        when(mDeviceInfoDbHandler.getMaxIgnitionId()).thenReturn(maxId);
        assertEquals(maxId, mDeviceListManager.getMaxIgnitionId());

    }

    /**
     * @brief test case for getMaxIgnitionId() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getMaxIgnitionIdNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        assertEquals(DeviceConstants.DEFAULT_INITIALIZE_VALUE, mDeviceListManager.getMaxIgnitionId());
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for getDisconnectionCountFromDb()
     */
    @Test
    public void test_getDisconnectionCountFromDb() {
        int[] disconnectionCount = new int[]{2, 3};
        when(mDeviceInfoDbHandler.getDisconnectionCountFromDb()).thenReturn(disconnectionCount);
        assertEquals(disconnectionCount, mDeviceListManager.getDisconnectionCountFromDb());

    }

    /**
     * @brief test case for getDisconnectionCountFromDb() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getDisconnectionCountFromDbNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        int[] disconnectionCount = new int[DeviceServiceConstants.ROW_LIMIT_TABLE];
        mDeviceListManager.getDisconnectionCountFromDb();
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for getDisconnectionCountFromDb() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getGlobalSettingsNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.getGlobalSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID, 1);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for addLastPairingStatus()
     */
    @Test
    public void test_addLastPairingStatus() {
        mDeviceListManager.addLastPairingStatus(CONST_DEVICE_ID, 1);

    }

    /**
     * @brief test case for addLastPairingStatus() with null mDeviceInfoDbHandler
     */
    @Test
    public void test_addLastPairingStatusNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.addLastPairingStatus(CONST_DEVICE_ID, 1);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);

    }

    /**
     * @brief test case for getLastPairingStatus()
     */
    @Test
    public void test_getLastPairingStatus() {
        when(mDeviceInfoDbHandler.getLastPairingStatus()).thenReturn(5);
        assertEquals(mDeviceListManager.getLastPairingStatus(), 5);
        assertNotEquals(mDeviceListManager.getLastPairingStatus(), null);


    }

    /**
     * @brief test case for getLastPairingStatus() with null
     */
    @Test
    public void test_getLastPairingStatusNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.getLastPairingStatus();
        when(mDeviceInfoDbHandler.getLastPairingStatus()).thenReturn(DeviceServiceConstants.DEFAULT_FINAL_STATUS);
        assertEquals(mDeviceListManager.getLastPairingStatus(), DeviceServiceConstants.DEFAULT_FINAL_STATUS);
        assertNotEquals(mDeviceListManager.getLastPairingStatus(), null);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for getDeviceIdFromUsbSerialNumber()
     */
    @Test
    public void test_getDeviceIdFromUsbSerialNumber() {
        when(mDeviceInfoDbHandler.getDeviceIdFromUsbSerialNumber(anyString())).thenReturn(CONST_DEVICE_ID);
        assertEquals(mDeviceListManager.getDeviceIdFromUsbSerialNumber("12345"), CONST_DEVICE_ID);

    }

    /**
     * @brief test case for getDeviceIdFromUsbSerialNumber() with null UsbSerial
     */
    @Test
    public void test_getDeviceIdFromNullUsbSerialNumber() {
        when(mDeviceInfoDbHandler.getDeviceIdFromUsbSerialNumber(anyString())).thenReturn(CONST_DEVICE_ID);
        assertEquals(mDeviceListManager.getDeviceIdFromUsbSerialNumber("12345"), CONST_DEVICE_ID);

    }

    /**
     * @brief test case for updateProjectionCapabilities()
     */
    @Test
    public void test_updateProjectionCapabilities() {
        mDeviceListManager.updateProjectionCapabilities(deviceDataPixel);

    }

    /**
     * @brief test case for updateDeviceName()
     */
    @Test
    public void test_updateDeviceName() {
        mDeviceListManager.updateDeviceName(deviceDataPixel);

    }

    /**
     * @brief test case for updateDeviceName()
     */
    @Test
    public void test_updateDeviceName_null() {
        mDeviceListManager.updateDeviceName(null);

    }

    /**
     * @brief test case for notifySortedDeviceListChange()
     */
    @Test
    public void test_notifySortedDeviceListChange() {
        mDeviceListManager.notifySortedDeviceListChange();

    }

    /**
     * @brief test case for getBondedDeviceListFromHu
     */
    @Test
    public void test_getBondedDeviceListFromHu() {
        mDeviceListManager.getBondedDeviceListFromHu();

    }

    /**
     * @brief test case for getBondedDeviceListFromHu
     */
    @Test
    public void test_getBondedDeviceListFromHuCallbackNull() throws Exception {
        setPrivateField("mDeviceListCallbacks", null);
        mDeviceListManager.getBondedDeviceListFromHu();
        setPrivateField("mDeviceListCallbacks", mDeviceListCallbacks);

    }

    /**
     * @brief test case for updateIphoneStatusDbData
     */
    @Test
    public void test_updateIphoneStatusDbData() throws Exception {
        mDeviceListManager.updateIphoneStatusDbData(true, "deviceid");
    }

    /**
     * @brief test case for updateIphoneStatusDbData with insert status as true
     */
    @Test
    public void test_updateIphoneStatusDbDataInsertStatusTrue() throws Exception {
        when(mDeviceInfoDbHandler.updateIphoneStatusDb(true, "deviceid"))
                .thenReturn(true);
        mDeviceListManager.updateIphoneStatusDbData(true, "deviceid");
    }

    /**
     * @brief test case fordeleteDeviceFavoriteData
     */
    @Test
    public void test_deleteDeviceFavoriteData() throws Exception {
        mDeviceListManager.deleteDeviceFavoriteData();
    }

    /**
     * @brief test case for checkConnectionManagerIdInDb
     */
    @Test
    public void test_checkConnectionManagerIdInDb() throws Exception {
        mDeviceListManager.checkConnectionManagerIdInDb(9);

    }

    /**
     * @brief test case for checkConnectionManagerIdInDb with null mDeviceInfoDbHandler
     */
    @Test
    public void test_checkConnectionManagerIdInDbInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.checkConnectionManagerIdInDb(9);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for getAllDeviceList
     */
    @Test
    public void test_getAllDeviceList() throws Exception {

        List result = mDeviceListManager.getAllDeviceList();
        Assert.assertEquals(mDeviceInfoDbHandler.getAllDeviceListInDb(), result);
    }

    /**
     * @brief test case for getAllDeviceList with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getAllDeviceListNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        Assert.assertEquals(mDeviceListManager.getAllDeviceList(), null);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for setHuName
     */
    @Test
    public void test_setHuName() {
        mDeviceListManager.setHuName("Uconnect-123456");
    }

    /**
     * @brief test case for getHuName
     */
    @Test
    public void test_getHuName() {
        mDeviceListManager.getHuName();
    }

    /**
     * @brief test case for getHuName with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getHuNameNullInfoDb() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.getHuName();
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for disconnectDevice
     */
    @Test
    public void test_disconnectDevice() throws NoSuchFieldException, NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("disconnectDevice", String.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, "deviceId", true);
    }

    /**
     * @brief test case for disconnectDevice
     */
    @Test
    public void test_notifySortedListChanged() throws Exception {
        setPrivateField("mDeviceListCallbacks",null);
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("notifySortedListChanged");
        method.setAccessible(true);
        method.invoke(mDeviceListManager);
        setPrivateField("mDeviceListCallbacks",mDeviceListCallbacks);
    }

    /**
     * @brief test case for favoriteDeviceListChanged
     */
    @Test
    public void test_favoriteDeviceListChanged() throws Exception {
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("favoriteDeviceListChanged");
        method.setAccessible(true);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");
        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        method.invoke(mDeviceListManager);
    }

    /**
     * @brief test case for favoriteDeviceListChanged with null mDeviceListCallbacks
     */
    @Test
    public void test_favoriteDeviceListChanged_nullDeviceListCallback() throws Exception {
        setPrivateField("mDeviceListCallbacks", null);
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("favoriteDeviceListChanged");
        method.setAccessible(true);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();
        list.add("test");
        when(mDeviceInfoDbHandler.getFavoriteList(anyString())).thenReturn(list);
        method.invoke(mDeviceListManager);
        setPrivateField("mDeviceListCallbacks",mDeviceListCallbacks);
    }

    /**
     * @brief test case for disconnectDeviceAndRemoveFromList
     */
    @Test
    public void test_disconnectDeviceAndRemoveFromList() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("disconnectDeviceAndRemoveFromList", boolean.class,
                        List.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, true, deviceIdList, "device Id");
    }

    /**
     * @brief test case for getDeviceIdFromFavoriteIndex
     */
    @Test
    public void test_getDeviceIdFromFavoriteIndex() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("getDeviceIdFromFavoriteIndex", int.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, 23);
    }

    /**
     * @brief test case for getUniqueIdFromFavorite
     */
    @Test
    public void test_getUniqueIdFromFavorite() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("getUniqueIdFromFavorite", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, "deviceId", "userProfileId");
    }

    /**
     * @brief test case for getUniqueIdFromFavorite() with mDeviceInfoDbHandler null
     */
    @Test
    public void test_getUniqueIdFromFavoriteInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("getUniqueIdFromFavorite", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, "deviceId", "userProfileId");
        setPrivateField("mDeviceInfoDbHandler", null);
    }

    /**
     * @brief test case for checkDeviceInFavorite
     */
    @Test
    public void test_checkDeviceInFavorite() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("checkDeviceInFavorite", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, "deviceId", "userProfileId");
    }

    /**
     * @brief test case for checkDeviceInFavorite with null mDeviceInfoDbHandler
     */
    @Test
    public void test_checkDeviceInFavoriteInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("checkDeviceInFavorite", String.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, "deviceId", "userProfileId");
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for validateAndReplaceFavoriteIndex with null mDeviceInfoDbHandler
     */
    @Test
    public void test_validateAndReplaceFavoriteIndexInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("validateAndReplaceFavoriteIndex", int.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, 23, "deviceId");
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for validateAndReplaceFavoriteIndex
     */
    @Test
    public void test_validateAndReplaceFavoriteIndex() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("validateAndReplaceFavoriteIndex", int.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, 23, "deviceId");
    }

    /**
     * @brief test case for replaceDeviceFavorite
     */
    @Test
    public void test_replaceDeviceFavorite() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("replaceDeviceFavorite", int.class, String.class,
                        boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, 23, "deviceId", true);
    }

    /**
     * @brief test case for replaceDeviceFavorite with no deviceFavoriteAvailable
     */
    @Test
    public void test_replaceDeviceFavoriteNoFavDevice() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("replaceDeviceFavorite", int.class, String.class,
                        boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, 23, "deviceId", false);
    }

    /**
     * @brief test case for replaceDeviceFavorite with null mDeviceInfoDbHandler
     */
    @Test
    public void test_replaceDeviceFavoriteInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("replaceDeviceFavorite", int.class, String.class,
                        boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, 23, "deviceId", false);
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for getSupportedProfiles
     */
    @Test
    public void test_getSupportedProfiles() {
        mDeviceListManager.getSupportedProfiles("deviceId");
    }

    /**
     * @brief test case for getSupportedProfiles with null mDeviceInfoDbHandler
     */
    @Test
    public void test_getSupportedProfilesInfoDbNull() throws Exception {
        setPrivateField("mDeviceInfoDbHandler", null);
        mDeviceListManager.getSupportedProfiles("deviceId");
        setPrivateField("mDeviceInfoDbHandler", mDeviceInfoDbHandler);
    }

    /**
     * @brief test case for validateFavoriteIndex
     */
    @Test
    public void test_validateFavoriteIndex() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<String> deviceIdList = new ArrayList<>();
        deviceIdList.add("A3DE");
        Method method = mDeviceListManager.getClass()
                .getDeclaredMethod("validateFavoriteIndex", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceListManager, 23, 23);
    }

}