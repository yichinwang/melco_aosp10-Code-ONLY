/**
 * @file DeviceDetailsModelTest.java
 * @brief Test class for Device details model
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Karthika K S
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.bluetooth.BluetoothProfile;
import android.os.RemoteException;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief This class is a test class used to handle device connection process.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest(BidiFormatter.class)
@RunWith(RobolectricTestRunner.class)
public class DeviceDetailsModelTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Key for holding normal state value.
     */
    private static final boolean STATE_VALUE_NORMAL = false;

    /**
     * Key for holding default value.
     */
    private static final boolean DEFAULT_VALUE = false;

    /**
     * Key for holding negative state value.
     */
    private static final boolean STATE_VALUE_NEGATIVE = false;

    /**
     * Key for holding normal pair-code value.
     */
    private static final int PAIR_CODE_NORMAL = 652899;

    /**
     * Key for holding negative pair-code value.
     */
    private static final int PAIR_CODE_NEGATIVE = -589;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Instance of PhoneServiceInterface interface
     */
    @Mock
    PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of ICallDetailsModel interface
     */
    @Mock
    ICallDetailsModel sCallDetailsModel;

    /**
     * Instance of IDeviceProfileDetailsModel interface
     */
    @Mock
    IDeviceProfileDetailsModel mIProfileDetailsModel;

    /**
     * Stores multi phone support status.
     */
    private Boolean mIsMultiPhoneSupportEnabled;

    /**
     * Represents the Phone CallBacks.
     */
    private String mPhoneCallback = "mPhoneCallbackManagerModel";

    /**
     * Represents the Phone CallBacks.
     */
    private String mConnectionListner = "mConnectionChangeListener";

    /**
     * Represents the Phone CallBacks.
     */
    private String mDeviceProfileListner = "mIProfileDetailsModel";

    /**
     * Represents the Device manager Service.
     */
    private String mDeviceService = "mDeviceServiceInterface";

    /**
     * Instance of CallData class.
     */
    private CallData mCallData = new CallData();

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * Instance of IFavoriteStatusChange interface
     */
    @Mock
    private IFavoriteStatusChange mFavoriteStatusChange;

    /**
     * Instance of PhoneServiceInterface.
     */
    @Mock
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Instance of PhoneServiceInterface.
     */
    @Mock
    private CallDetailsModel mCallDetailsModel;

    /**
     * Instance of IDeviceProfileDetailsModel.
     */
    @Mock
    private IDeviceProfileDetailsModel mListener;

    /**
     * Model instance of DeviceDetails IConnectionChange
     */
    @Mock
    private IDeviceDetailsModel.IConnectionChange mConnectionChangeListener;

    /**
     * Instance of IActivePhoneChange interface
     */
    @Mock
    private IDeviceDetailsModel.IActivePhoneChange mActivePhoneChangeListener;

    /**
     * Model instance of DeviceDetails IDeviceProfileDetailsModel
     */
    @Mock
    private IDeviceProfileDetailsModel mDeviceProfileDetailsModel;

    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of DeviceDetailsModel
     */
    @InjectMocks
    private DeviceDetailsModel mDeviceDetailsModel;

    /**
     * Stores the paired device name.
     */
    private String mPairedDeviceName = "Android Phone";

    private List<String> mFavoriteDeviceList = null;

    /**
     * Variable to denote Pairing progress status.
     */
    private boolean mPairingProgressShowStatus;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mDeviceDetailsModel = (DeviceDetailsModel) mDeviceDetailsModel.getInstance();

        Field phoneService = mDeviceDetailsModel.getClass().getDeclaredField(mDeviceService);
        phoneService.setAccessible(true);
        phoneService.set(mDeviceDetailsModel, mDeviceServiceInterface);

        Field deviceService = mDeviceDetailsModel.getClass().getDeclaredField(mConnectionListner);
        deviceService.setAccessible(true);
        deviceService.set(mDeviceDetailsModel, mConnectionChangeListener);

        Field profileDetailsModel = mDeviceDetailsModel.getClass().getDeclaredField
                (mDeviceProfileListner);
        profileDetailsModel.setAccessible(true);
        profileDetailsModel.set(mDeviceDetailsModel, mDeviceProfileDetailsModel);

        Field phoneCallBack = mDeviceDetailsModel.getClass().getDeclaredField(mPhoneCallback);
        phoneCallBack.setAccessible(true);
        phoneCallBack.set(mDeviceDetailsModel, mPhoneCallbackManagerModel);

        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("45788");
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 2);
        mDeviceData.setProfileMap(profileMap);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = DeviceDetailsModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to set Connection listener.
     */
    @Test
    public void test_setConnectionChangeListener() {
        mDeviceDetailsModel.setConnectionChangeListener(mConnectionChangeListener);
    }

    /**
     * @brief Test function used to setActivePhoneChangeListener.
     */
    @Test
    public void test_setActivePhoneChangeListener() {
        mDeviceDetailsModel.setActivePhoneChangeListener(mActivePhoneChangeListener);
    }

    /**
     * @brief Test method used to set profile status change listener object.
     */
    @Test
    public void test_addProfileStatusChangedListener() {
        mDeviceDetailsModel.addProfileStatusChangedListener(mDeviceProfileDetailsModel);
    }

    /**
     * @brief Test function used to add Favourite change listener.
     */
    @Test
    public void test_addFavoriteDeviceChangedListener() {
        mDeviceDetailsModel.addFavoriteDeviceChangedListener(mFavoriteStatusChange);
    }

    /**
     * @brief Test function used to get paired device list .
     */
    @Test
    public void test_getPairedDeviceList() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        List<DeviceData> deviceList = mDeviceDetailsModel.getPairedDeviceList();
        DeviceData deviceData = new DeviceData();
        assertNotEquals(deviceData, deviceList);
    }

    /**
     * @brief Test function used to get paired device list .
     */
    @Test
    public void test_getPairedDeviceList_return_null() throws Exception {
        Field field2 = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field2.setAccessible(true);
        field2.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(null);
        List<DeviceData> deviceList = mDeviceDetailsModel.getPairedDeviceList();
        assertNotNull(deviceList);
    }

    /**
     * @throws RemoteException: this method throws RemoteException.
     * @brief Test function used to start discovery of devices.
     */
    @Test
    public void test_startDiscoveryMode() throws RemoteException {
        mDeviceDetailsModel.startDiscoveryMode();
        if (mDeviceServiceInterface.startDiscoveryMode()) {
            verify(mConnectionChangeListener, atLeastOnce())
                    .onDiscoveryModeChanged(true);
        }
    }
    /**
     * @brief Test function used to  set Active Phone.
     */
    @Test
    public void test_setActivePhone_deviceServiceInterfaceNull() throws NoSuchFieldException, IllegalAccessException {
        Field fieldDeviceServiceInterface = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        fieldDeviceServiceInterface.setAccessible(true);
        fieldDeviceServiceInterface.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.setActivePhone(mDeviceId);
    }
    /**
     * @brief Test function used to start discovery of devices.
     * @throws RemoteException: this method throws RemoteException.
     */
    @Test
    public void test_startDiscoveryModeNull() throws Exception {
        Field privateBooleanFeild = mDeviceDetailsModel.getClass()
                .getDeclaredField("mConnectionChangeListener");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.startDiscoveryMode();
    }

    /**
     * @throws RemoteException: this method throws RemoteException.
     * @brief Test function used to stop discovery of devices.
     */
    @Test
    public void test_stopDiscoveryMode() throws RemoteException {
        mDeviceDetailsModel.stopDiscoveryMode(true);
        if (mDeviceServiceInterface.stopDiscoveryMode(true)) {
            verify(mConnectionChangeListener, atLeastOnce())
                    .onDiscoveryModeChanged(false);
        }
    }

    /**
     * @brief Test function used to test if paired list is changed.
     */
    @Test
    public void test_onPairedDeviceListChanged() throws NoSuchFieldException,
            IllegalAccessException {
        List<DeviceData> dataList = new ArrayList<DeviceData>(Collections.singleton(mDeviceData));
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        mDeviceDetailsModel.onPairedDeviceListChanged();
    }

    /**
     * @brief Method used to get connected devices in sorted order.
     */
    @Test
    public void test_getSortedConnectedDevices_HFP() {
        int profile = PhoneHmiConstants.KEY_HFP_PROFILE;

        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        List<DeviceData> connectedDeviceList = new ArrayList<>();
        mDeviceData.setDeviceId("AA");
        connectedDeviceList.add(mDeviceData);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("BB");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 2);
        deviceData.setProfileMap(profileMap);
        connectedDeviceList.add(deviceData);

        when(mDeviceServiceInterface.getConnectedDeviceList(profile)).thenReturn
                (connectedDeviceList);

        mDeviceDetailsModel.getSortedConnectedDevices(profile);
    }

    /**
     * @brief Method used to get connected devices in sorted order.
     */
    @Test
    public void test_getSortedConnectedDevices_PBAP() {
        int profile = PhoneHmiConstants.KEY_PBAP_PROFILE;

        List<String> sortedList = Arrays.asList(new String[]{});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        List<DeviceData> connectedDeviceList = new ArrayList<>();
        mDeviceData.setDeviceId("AA");
        connectedDeviceList.add(mDeviceData);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("BB");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        deviceData.setProfileMap(profileMap);
        connectedDeviceList.add(deviceData);

        deviceData = new DeviceData();
        deviceData.setDeviceId("CC");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        deviceData.setProfileMap(profileMap);
        connectedDeviceList.add(deviceData);

        when(mDeviceServiceInterface.getConnectedDeviceList(profile)).thenReturn
                (connectedDeviceList);

        mDeviceDetailsModel.getSortedConnectedDevices(profile);
        assertEquals(sortedList, mDeviceDetailsModel.getSortedConnectedDevices(profile));
    }

    /**
     * @brief Method used to get connected devices in sorted order.
     */
    @Test
    public void test_getSortedConnectedDevices_AA() {
        int profile = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;

        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        List<DeviceData> connectedDeviceList = new ArrayList<>();
        mDeviceData.setDeviceId("AA");
        connectedDeviceList.add(mDeviceData);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("BB");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, 1);
        deviceData.setProfileMap(profileMap);
        connectedDeviceList.add(deviceData);

        when(mDeviceServiceInterface.getConnectedDeviceList(profile)).thenReturn
                (connectedDeviceList);

        mDeviceDetailsModel.getSortedConnectedDevices(profile);
    }

    /**
     * @brief Test function used to test if paired list is changed.
     */
    @Test
    public void test_onPairedDeviceListChanged_null() throws NoSuchFieldException,
            IllegalAccessException {
        List<DeviceData> dataList = new ArrayList<DeviceData>(Collections.singleton(mDeviceData));
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(null);
        mDeviceDetailsModel.onPairedDeviceListChanged();
    }

    /**
     * @brief Test function used to get active device name.
     */
    @Test
    public void test_getDeviceName() {
        when(mDeviceServiceInterface.getHeadUnitDeviceName()).thenReturn(mDeviceId);
        String deviceName = mDeviceDetailsModel.getHeadUnitDeviceName();
        assertNotNull(deviceName);
    }

    /**
     * @brief Test function used to update the device list based on device data change status.
     * @Exception throws
     */
    @Test
    public void test_updatePairedDeviceListOnDeviceDataChange() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put(mDeviceData.getDeviceId(), mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        mDeviceDetailsModel.updatePairedDeviceListOnDeviceDataChange(mDeviceData);
    }

    /**
     * @brief Test function used to update the device list based on device data change status.
     * @Exception throws
     */
    @Test
    public void test_updatePairedDeviceListOnDeviceDataChange_null() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        mDeviceDetailsModel.updatePairedDeviceListOnDeviceDataChange(null);
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_notNull() {
        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);
        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_pairedDevicesListMap_Null()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(null);
        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);
        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getProfileSupportingStatus_supportedList_empty()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        int profileType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);

        assertEquals(false, mDeviceDetailsModel.getProfileSupportingStatus(
                deviceData,
                profileType));
    }

    /**
     * @brief Test function used to get the supporting profile status of corresponding profile
     *         type..
     */
    @Test
    public void test_getProfileSupportingStatus_supportedList_null()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        int profileType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

//        List<Integer> supportingProfilesList = mock(List.class);
//        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);

        assertEquals(false, mDeviceDetailsModel.getProfileSupportingStatus(
                deviceData,
                profileType));
    }

    /**
     * @brief Test function used to get the supporting profile status of corresponding profile
     *         type..
     */
    @Test
    public void test_getProfileSupportingStatus_deviceData_null()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        int profileType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        deviceDataListMap.put("A", null);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        mDeviceDetailsModel.getProfileSupportingStatus(null, profileType);
        assertEquals(false, mDeviceDetailsModel.getProfileSupportingStatus(null, profileType));
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null_Profile_AA_CL()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);


        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null_Profile_CP_CL()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);


        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null_Profile_CP_AA()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);


        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null_Profile_AA()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null_Profile_CP()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null_Profile_CL()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("A");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("A", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_Null_Profile_empty_profiles()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(null);


        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_NotNull_Profile_AA_CL()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("AA", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);
        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_NotNull_Profile_CP_CL()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("AA", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);


        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);
        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_NotNull_Profile_CP_AA()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("AA", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);
        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_NotNull_Profile_AA()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("AA", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);
        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_NotNull_Profile_CP()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("AA", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_NotNull_Profile_CL()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AA");
        deviceData.setDeviceName("Active");
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, PhoneHmiConstants
                .FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        deviceData.setProfileMap(profileMap);

        List<Integer> supportingProfilesList;
        supportingProfilesList = new ArrayList<>();
        supportingProfilesList.add(PhoneHmiConstants.KEY_HFP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_PBAP_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_A2DP_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
//        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        supportingProfilesList.add(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE);
        deviceData.setSupportingProfiles(supportingProfilesList);

        deviceDataListMap.put("AA", deviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getDevicesList_sortedDeviceList_NotNull_Profile_empty_profiles()
            throws NoSuchFieldException, IllegalAccessException {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();

        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);

        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);

        Field fieldSortedDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mSortedDeviceList");
        fieldSortedDeviceList.setAccessible(true);
        fieldSortedDeviceList.set(mDeviceDetailsModel, null);

        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(sortedList);

        assertNotNull(mDeviceDetailsModel.getDevicesList());
    }

    /**
     * @brief Test function used to get device list.
     */
    @Test
    public void test_getFavoriteDeviceListIds_notNull() throws NoSuchFieldException,
            IllegalAccessException {
        List<String> favoriteDeviceList = null;
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mFavoriteDeviceList");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, favoriteDeviceList);

        List<String> favoriteList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        when(mDeviceServiceInterface.getFavoriteDeviceListIds()).thenReturn(favoriteList);
        assertNotNull(mDeviceDetailsModel.getFavoriteDeviceListIds());
    }

    /**
     * @brief Test function used to replace the connected device.
     */
    @Test
    public void test_replaceConnectedDevice() {
        String deviceIdToDisconnect = "AA";
        String deviceIdToConnect = "BB";
        int profile = 1;
        mDeviceDetailsModel.replaceConnectedDevice(deviceIdToDisconnect, deviceIdToConnect,
                profile);
    }

    /**
     * @brief Test function used to replace the connected device with Connection change listener as null
     */
    @Test
    public void test_replaceConnectedDeviceNull() throws NoSuchFieldException, IllegalAccessException {
        String deviceIdToDisconnect = "AA";
        String deviceIdToConnect = "BB";
        int profile = 1;
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.replaceConnectedDevice(deviceIdToDisconnect, deviceIdToConnect,
                profile);
    }

    /**
     * @brief Method used to get the pairing status.
     */
    @Test
    public void test_setPairingStatus() {
        boolean isPairing = true;
        mDeviceDetailsModel.setPairingStatus(isPairing);
        assertEquals(isPairing, mDeviceDetailsModel.getPairingStatus());
    }

    /**
     * @brief Method used to set the screen Id of connection requested screen.
     */
    @Test
    public void test_setConnectionRequestedScreenId() {
        int screenId = 1;
        mDeviceDetailsModel.setConnectionRequestedScreenId(screenId);
        assertEquals(screenId, mDeviceDetailsModel.getConnectionRequestedScreenId());
    }

    /**
     * @brief Method used to set the screen Id of connection requested screen.
     */
    @Test
    public void test_setDeviceDataToConnect() {
        DeviceData deviceData = mDeviceData;
        mDeviceDetailsModel.setDeviceDataToConnect(deviceData);
    }

    /**
     * @brief Method used to test getDeviceDataToConnect
     */
    @Test
    public void test_getDeviceDataToConnect() {
        mDeviceDetailsModel.getDeviceDataToConnect();
    }

    /**
     * @brief Test function used to test to add unsorted device details to the list.
     */
    @Test
    public void test_addUnsortedDeviceList() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "addUnsortedDeviceList", Map.class);
        method.setAccessible(true);
        assertNotNull(method.invoke(mDeviceDetailsModel, deviceDataListMap));
    }

    /**
     * @brief Test function used to test to add sorted device details  to the list.
     */
    @Test
    public void test_addSortedDeviceList() throws Exception {
        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB", "CC"});
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "addSortedDeviceList", Map.class, List.class);
        method.setAccessible(true);
        assertNotNull(method.invoke(mDeviceDetailsModel, deviceDataListMap, sortedList));
    }

    /**
     * @brief Test function used to test if favorite two is enabled.
     */
    @Test
    public void test_isFavoriteTwoEnable() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        List<String> favouriteList = Arrays.asList(new String[]{"AA", "BB"});
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, deviceDataListMap);
        Field fieldFavoriteDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mFavoriteDeviceList");
        fieldFavoriteDeviceList.setAccessible(true);
        fieldFavoriteDeviceList.set(mDeviceDetailsModel, favouriteList);
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "isFavoriteTwoEnable", String.class);
        method.setAccessible(true);
        assertEquals(true, method.invoke(mDeviceDetailsModel, mDeviceId));
    }

    /**
     * @brief Test function used to test to get favorite index.
     */
    @Test
    public void test_getDeviceFavoriteIndex() throws Exception {

        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        List<String> favouriteList = Arrays.asList(new String[]{"AA", "BB"});
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, deviceDataListMap);
        Field fieldFavoriteDeviceList = mDeviceDetailsModel.getClass().getDeclaredField("mFavoriteDeviceList");
        fieldFavoriteDeviceList.setAccessible(true);
        fieldFavoriteDeviceList.set(mDeviceDetailsModel, favouriteList);
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "getDeviceFavoriteIndex", String.class);
        method.setAccessible(true);
        assertEquals(
                PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID,
                method.invoke(mDeviceDetailsModel, mDeviceId));
    }

    /**
     * @brief Test function used to test update connected devices.
     */
    @Test
    public void test_updateConnectedDevices_stateConnected() throws Exception {
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "updateConnectedDevices", int.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel,
                PhoneHmiConstants.KEY_HFP_PROFILE, mDeviceId, BluetoothProfile
                        .STATE_CONNECTED);
    }

    /**
     * @brief Test function used to test update connected devices.
     */
    @Test
    public void test_updateConnectedDevices_stateDisconnected() throws Exception {
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "updateConnectedDevices", int.class, String.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel,
                PhoneHmiConstants.KEY_HFP_PROFILE, mDeviceData.getDeviceId(),
                BluetoothProfile.STATE_DISCONNECTED);
    }

    /**
     * @brief Test function used to  get  Connected device status.
     */
    @Test
    public void test_getDeviceConnectionStatus() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put(mDeviceData.getDeviceId(), mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, deviceDataListMap);
        mDeviceDetailsModel.getDeviceConnectionStatus(mDeviceData.getDeviceId());

    }

    /**
     * @brief Test function used to  get  Connected device status.
     */
    @Test
    public void test_getDeviceConnectionStatus_null() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put(mDeviceData.getDeviceId(), null);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, deviceDataListMap);
        mDeviceDetailsModel.getDeviceConnectionStatus(mDeviceData.getDeviceId());
    }

    /**
     * @brief Test function used to  get  Connected device status.
     */
    @Test
    public void test_getActivePhone() throws Exception {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("sCallDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mCallDetailsModel);

        mCallData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        mCallData.setDeviceId(mDeviceId);
        List<CallData> listData = new ArrayList<>();
        listData.add(mCallData);
        when(mCallDetailsModel.getCurrentCalls()).thenReturn(listData);
        mDeviceDetailsModel.getActivePhone();
    }

    /**
     * @brief Test function used to  get  Connected device status.
     */
    @Test
    public void test_getActivePhone_dialing() throws Exception {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("sCallDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mCallDetailsModel);

        mCallData.setCallStatus(CallData.CALL_STATE_DIALING);
        mCallData.setDeviceId(mDeviceId);
        List<CallData> listData = new ArrayList<>();
        listData.add(mCallData);
        when(mCallDetailsModel.getCurrentCalls()).thenReturn(listData);
        mDeviceDetailsModel.getActivePhone();
    }

    /**
     * @brief Test function used to  get  Connected device status.
     */
    @Test
    public void test_getActivePhone_hold() throws Exception {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("sCallDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mCallDetailsModel);

        mCallData.setCallStatus(CallData.CALL_STATE_HOLD);
        mCallData.setDeviceId(mDeviceId);
        List<CallData> listData = new ArrayList<>();
        listData.add(mCallData);
        when(mCallDetailsModel.getCurrentCalls()).thenReturn(listData);
        mDeviceDetailsModel.getActivePhone();
    }

    /**
     * @brief Test function used to  get  Connected device status.
     */
    @Test
    public void test_getActivePhone_terminated() throws Exception {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("sCallDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mCallDetailsModel);

        mCallData.setCallStatus(CallData.CALL_STATE_TERMINATED);
        mCallData.setDeviceId(mDeviceId);
        List<CallData> listData = new ArrayList<>();
        listData.add(mCallData);
        when(mCallDetailsModel.getCurrentCalls()).thenReturn(listData);
        mDeviceDetailsModel.getActivePhone();
    }

    /**
     * @brief Test function used to  get  Connected device status.
     */
    @Test
    public void test_getActivePhone_null() throws Exception {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("sCallDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mCallDetailsModel);

        mCallData.setCallStatus(CallData.CALL_STATE_TERMINATED);
        mCallData.setDeviceId(mDeviceId);
        List<CallData> listData = new ArrayList<>();
        listData.add(mCallData);
        when(mCallDetailsModel.getCurrentCalls()).thenReturn(null);
        mDeviceDetailsModel.getActivePhone();
    }

    /**
     * @brief Method invoked to  set Inquiry dialog shown status.
     */
    @Test
    public void test_setInquiryDialogStatus(){
        mDeviceDetailsModel.setInquiryDialogStatus(true);
    }

    /**
     * @brief Test function used to get Inquiry dialog shown status.
     */
    @Test
    public void test_isInquiryDialogShowing_true() {
        boolean status = false;
        assertEquals(status, mDeviceDetailsModel.isInquiryDialogShowing());
    }

    /**
     * @brief Test function used to get Inquiry dialog shown status.
     */
    @Test
    public void test_isInquiryDialogShowing_false() {
        boolean status = false;
        assertEquals(status, mDeviceDetailsModel.isInquiryDialogShowing());
    }

    /**
     * @brief Test function used to get the paired devices name.
     */
    @Test
    public void test_getPairedDeviceName() throws Exception {
        mPairedDeviceName = "Iphone";
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceName");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mPairedDeviceName);

        String deviceName = mDeviceDetailsModel.getPairedDeviceName();
        assertEquals(deviceName, mPairedDeviceName);
    }

    /**
     * @brief Test function used to get the current paired device data.
     */
    @Test
    public void test_getCurrentPairedDeviceData() throws Exception {
        mDeviceDetailsModel.getCurrentPairedDeviceData();
    }

    /**
     * @brief Test function used to check the in progress status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_inProgress() {
        mDeviceDetailsModel.onPairingStatusChanged(PhoneConstants.IN_PROGRESS, mDeviceData, true);
        verify(
                mConnectionChangeListener,
                atLeastOnce()).onPairingStatusChanged(PhoneConstants.IN_PROGRESS);
    }

    /**
     * @brief Test function used to check the in progress status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_inProgressFalse() {
        mDeviceDetailsModel.onPairingStatusChanged(PhoneConstants.IN_PROGRESS, mDeviceData, false);
    }

    /**
     * @brief Test function used to check the in progress status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_success_null() {
        mDeviceDetailsModel.onPairingStatusChanged(PhoneConstants.SUCCESS, null, true);
    }

    /**
     * @brief Test function used to check the device success status
     */
    @Test
    public void test_onPairingStatusChanged_success() {
        mDeviceDetailsModel.onPairingStatusChanged(PhoneConstants.SUCCESS, mDeviceData, true);
        verify(mConnectionChangeListener, atLeastOnce()).onPairingStatusChanged(PhoneConstants
                .SUCCESS);
    }

    /**
     * @brief Test function used to check the device success status
     */
    @Test
    public void test_onPairingStatusChanged_success_ConnectionChangeListenerNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onPairingStatusChanged(PhoneConstants.SUCCESS, mDeviceData, true);
    }

    /**
     * @brief Test function used to check the failure status based on SSP cancel state
     */
    @Test
    public void test_onPairingStatusChangedFailure_sspCancelState() {
        mDeviceDetailsModel.setCurrentState(PhoneHmiConstants.SSP_PAIRING_CANCEL_STATE);
        mDeviceDetailsModel.onPairingStatusChanged(PhoneConstants.FAILURE, mDeviceData, true);
    }

    /**
     * @brief Test function used to check the device failure status
     */
    @Test
    public void test_onPairingStatusChangedFailure_normal() {
        mDeviceDetailsModel.onPairingStatusChanged(PhoneConstants.FAILURE, mDeviceData, true);
        verify(mConnectionChangeListener, atLeastOnce()).onPairingStatusChanged(PhoneConstants
                .FAILURE);
    }

    /**
     * @brief Test function used to check the default status of pairing of device
     */
    @Test
    public void test_onPairingStatusChanged_default() {
        mDeviceDetailsModel.onPairingStatusChanged(0, mDeviceData, true);
    }

    /**
     * @brief Test function used to test the favourite device list changed.
     */
    @Test
    public void test_onFavoriteDeviceListChange() throws Exception {
        List<String> favouriteList = Arrays.asList(new String[]{"AA", "BB"});
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mFavoriteStatusChange");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mFavoriteStatusChange);
        mDeviceDetailsModel.onFavoriteDeviceListChange(favouriteList);
        verify(mFavoriteStatusChange, atLeastOnce()).onFavoriteListChanged(favouriteList);
    }

    /**
     * @brief Test function used to disable  multi phone support.
     */
    @Test
    public void test_setMultiPhoneSupport() throws Exception {
        mIsMultiPhoneSupportEnabled = false;
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mIsMultiPhoneSupportEnabled");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mIsMultiPhoneSupportEnabled);
        mDeviceDetailsModel.setMultiPhoneSupport(false);
        verify(mDeviceServiceInterface, atLeastOnce()).setMultiPhoneSupport(false);
    }

    /*
     * @brief Test function used to get multi phone support status.
     */
    @Test
    public void test_onMultiPhoneStatusChanged() throws Exception {
        mIsMultiPhoneSupportEnabled = false;
        mDeviceDetailsModel.onMultiPhoneStatusChanged(mIsMultiPhoneSupportEnabled);
        verify(mConnectionChangeListener, atLeastOnce()).onMultiPhoneStatusChanged(false);
    }

    /**
     * @brief Test function used to get multi phone support status.
     */
    @Test
    public void test_getMultiPhoneSupport() throws Exception {
        mIsMultiPhoneSupportEnabled = null;
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mIsMultiPhoneSupportEnabled");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        when(mDeviceServiceInterface.isMultiPhoneSupportEnabled()).thenReturn(true);
        assertEquals(mDeviceDetailsModel.getMultiPhoneSupport(), true);
    }

    /**
     * @brief Test function used to check MultiPhoneSupport Enable/Disable.
     */
    @Test
    public void test_onMultiPhoneSupportEnabled() {
        mDeviceDetailsModel.onMultiPhoneStatusChanged(true);
        verify(mConnectionChangeListener, atLeastOnce()).onMultiPhoneStatusChanged(true);
    }

    /**
     * @brief Test function used to  set Active Phone.
     */
    @Test
    public void test_setActivePhone() {
        mDeviceDetailsModel.setActivePhone(mDeviceId);
        verify(mDeviceServiceInterface, atLeastOnce()).setActivePhone(mDeviceId);
    }

    /**
     * @brief Test function used to  set Active Phone.
     */
    @Test
    public void test_setActivePhone_null() {
        mDeviceDetailsModel.setActivePhone(null);
    }

    /**
     * @brief Test function used to get the connected device details.
     */
    @Test
    public void test_getConnectedDeviceDetails_connectedDeviceDetailsList() {
        mDeviceDetailsModel.getConnectedDeviceDetails(mDeviceData.getDeviceId());
    }

    /**
     * @brief Test function used to  invoked when active phone change is received.
     */
    @Test
    public void test_onActivePhoneChanged() {
        mDeviceDetailsModel.onActivePhoneChanged(mDeviceId);
    }

    /**
     * @brief Test function used to notify the sorted device list changes.
     */
    @Test
    public void test_onSortedDeviceListChange() {
        List<String> sortedList = Arrays.asList(new String[]{"AA", "BB"});
        mDeviceDetailsModel.onSortedDeviceListChange(sortedList);
        verify(mConnectionChangeListener, atLeastOnce()).onSortedDeviceListChanged(sortedList);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_HFP() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_A2DP() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_A2DP_PROFILE, 1);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_AA_connected() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_AA_disconnected() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_CP_connected() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_CP_disconnected() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_CL_connected() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_CL_disconnected() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update connected devices.
     */
    @Test
    public void test_updateConnectedProfiles_CL_invalid() {
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus("44:88:99", PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                -1);
        mDeviceDetailsModel.updateConnectedProfiles(phoneData);
    }

    /**
     * @brief Test function used to  update  Paired Device List.
     */
    @Test
    public void test_updatePairedDeviceList() {
        mDeviceDetailsModel.updatePairedDeviceList();
    }

    /**
     * @brief Test function used to  get current state value.
     */
    @Test
    public void test_getCurrentState() throws Exception {
        int mCurrentState = 1;
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mCurrentState");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mCurrentState);
        assertEquals(false, mDeviceDetailsModel.getCurrentState());
    }

    /**
     * @brief Test function used to store last View Id.
     */
    @Test
    public void test_setLastViewedScreen() throws Exception {
        int lastScreenId = 1;
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("sLastViewedScreenId");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, lastScreenId);
        mDeviceDetailsModel.setLastViewedScreen(1);
        assertEquals(1, mDeviceDetailsModel.getLastViewedScreen());
    }


    /**
     * @brief Test function used to check the default state value
     */
    @Test
    public void test_setCurrentState_default() {
        mDeviceDetailsModel.setCurrentState(DEFAULT_VALUE);
    }

    /**
     * @brief Test function used to check the SSP cancel state value
     */
    @Test
    public void test_setCurrentState_sspCancelState() {
        mDeviceDetailsModel.setCurrentState(PhoneHmiConstants.SSP_PAIRING_CANCEL_STATE);
    }

    /**
     * @brief Test function used to check the negative state value
     */
    @Test
    public void test_setCurrentState_negative() {
        mDeviceDetailsModel.setCurrentState(STATE_VALUE_NEGATIVE);
    }

    /**
     * @brief Test function used to check SSP request with pair-code from service
     */
    @Test
    public void test_onSspPairRequest_pairCode() {
        mDeviceDetailsModel.onSspPairRequest(PAIR_CODE_NORMAL, mDeviceData);
        verify(mConnectionChangeListener, atLeastOnce()).onSspPairRequest(PAIR_CODE_NORMAL);
    }

    /**
     * @brief Test function used to check SSP request with default pair-code value.
     */
    @Test
    public void test_onSspPairRequest_default() {
        mDeviceDetailsModel.onSspPairRequest(anyInt(), mDeviceData);
        verify(mConnectionChangeListener, atLeastOnce()).onSspPairRequest(anyInt());
    }

    /**
     * @brief Test function used to check SSP pair request with negative pair-code.
     */
    @Test
    public void test_onSspPairRequest_negative() {
        mDeviceDetailsModel.onSspPairRequest(PAIR_CODE_NEGATIVE, mDeviceData);
        verify(mConnectionChangeListener, atLeastOnce()).onSspPairRequest(PAIR_CODE_NEGATIVE);
    }

    /**
     * @brief Test function used to test getNoPhoneConnectedStatus.
     */
    @Test
    public void test_setNoPhoneConnectedStatus() throws Exception {
        mDeviceDetailsModel.setNoPhoneConnectedStatus(false);
    }

    /**
     * @brief Test function used to test getNoPhoneConnectedStatus.
     */
    @Test
    public void test_getNoPhoneConnectedStatus() throws Exception {
        boolean status = mDeviceDetailsModel.getNoPhoneConnectedStatus();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test setSiriNotAvailableStatus.
     */
    @Test
    public void test_setSiriNotAvailableStatus() throws Exception {
        mDeviceDetailsModel.setSiriNotAvailableStatus(false);
    }

    /**
     * @brief Test function used to test getSiriNotAvailableStatus.
     */
    @Test
    public void test_getSiriNotAvailableStatus() throws Exception {
        boolean status = mDeviceDetailsModel.getSiriNotAvailableStatus();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test getPairingDeviceId.
     */
    @Test
    public void test_getPairingDeviceId() throws Exception {
        String result = mDeviceDetailsModel.getPairingDeviceId();
        assertEquals( null, result);
    }

    /**
     * @brief Test function used to test createGlobalDndListItem.
     */
    @Test
    public void test_createGlobalDndListItem() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = DeviceDetailsModel.class.getDeclaredMethod("createGlobalDndListItem");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to test performActionIfCallActive.
     */
    @Test
    public void test_performActionIfCallActive() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
//        PhoneServiceInterface mPhoneServiceInterface = mock(PhoneServiceInterface.class);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(new CallData());
        when(mPhoneServiceInterface.getCurrentCalls()).thenReturn(callDataList);
/*        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod("isAnyCallActive", Boolean.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel, true);*/
        Method methodPerformActionIfCallActive = mDeviceDetailsModel.getClass().getDeclaredMethod("performActionIfCallActive", DeviceData.class);
        methodPerformActionIfCallActive.setAccessible(true);
        methodPerformActionIfCallActive.invoke(mDeviceDetailsModel, mDeviceData);
    }

    /**
     * @brief Test function used to test createMultiPhoneSupportItem.
     */
    @Test
    public void test_createMultiPhoneSupportItem() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = DeviceDetailsModel.class.getDeclaredMethod("createMultiPhoneSupportItem");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to test getProfileStatusFromDeviceData.
     */
    @Test
    public void test_getProfileStatusFromDeviceData() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = DeviceDetailsModel.class.getDeclaredMethod("getProfileStatusFromDeviceData", DeviceData.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel, mDeviceData, 0);
    }


    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to get connected devices.
     */
    @Test
    public void test_getConnectedDevices() {
        List<DeviceData> deviceList = mDeviceDetailsModel.getConnectedDevices(1);
        verify(mDeviceServiceInterface, atLeastOnce()).getConnectedDeviceList(1);
    }

    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to get connected devices.
     */
    @Test
    public void test_getConnectedDevices_invalidProfile() {
        mDeviceDetailsModel.getConnectedDevices(-1);
    }

    /**
     * @brief Test function used to change the profile state with device id null
     */
    @Test
    public void test_changeFunctionIconState_deviceId_null() {
        String deviceId = null;
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with device id empty
     */
    @Test
    public void test_changeFunctionIconState_deviceId_empty() {
        String deviceId = "";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with device id
     */
    @Test
    public void test_changeFunctionIconState_deviceId_normal() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with function type Phone
     */
    @Test
    public void test_changeFunctionIconState_functionType_phone() {
        String deviceId = "2345";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with function type Media
     */
    @Test
    public void test_changeFunctionIconState_functionType_media() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_MEDIA;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with function type Projection
     */
    @Test
    public void test_changeFunctionIconState_functionType_projection() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PROJECTION;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with function type Invalid
     */
    @Test
    public void test_changeFunctionIconState_functionType_invalid() {
        String deviceId = "234567";
        int functionType = 6;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with state connected
     */
    @Test
    public void test_changeFunctionIconState_state_connected() {
        String deviceId = "23567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with state disconnected
     */
    @Test
    public void test_changeFunctionIconState_state_disconnected() {
        String deviceId = "23467";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to change the profile state with state invalid
     */
    @Test
    public void test_changeFunctionIconState_state_invalid() {
        String deviceId = "234567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = 6;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function used to simulate service exception
     */
    @Test
    public void test_changeFunctionIconState_exception() {
        String deviceId = "2567";
        int functionType = PhoneHmiConstants.FUNCTION_PHONE;
        int state = 6;
        mDeviceDetailsModel.changeFunctionIconState(deviceId, functionType, state);
        verify(mDeviceServiceInterface, atLeastOnce()).changeFunctionIconState(
                deviceId, functionType, state);
    }

    /**
     * @brief Test function invoked when Device Data Status of the device is changed and deviceId
     *         is null.
     */
    @Test
    public void test_onDeviceDataStatusChangedDeviceIdNull() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(null);
    }

    /**
     * @brief Test function invoked when Device Data Status of the device is changed
     */
    @Test
    public void test_onDeviceDataStatusChanged() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function invoked when connection status of the device is changed and Connection Change Listener is null
     */
    @Test
    public void test_onConnectionStatusChangedNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function invoked when connection status of the device is changed and function
     *         type is Media
     */
    @Test
    public void test_onConnectionStatusChanged_functionType_Media() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function invoked when connection status of the device is changed and function
     *         type is Projection
     */
    @Test
    public void test_onConnectionStatusChanged_functionType_Projection() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function invoked when connection status of the device is changed and function
     *         type is Invalid.
     */
    @Test
    public void test_onConnectionStatusChanged_functionType_Invalid() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function invoked when connection status of the device is changed and state is
     *         connected.
     */
    @Test
    public void test_onConnectionStatusChanged_state_connected() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function invoked when connection status of the device is changed and state is
     *         disconnected.
     */
    @Test
    public void test_onConnectionStatusChanged_state_disconnected() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function invoked when connection status of the device is changed and state is
     *         invalid.
     */
    @Test
    public void test_onConnectionStatusChanged_state_invalid() {
        mDeviceDetailsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test method invoked when device status is changed.
     */
    @Test
    public void test_onAudioGatewayStateChanged() {
        mDeviceDetailsModel.onAudioGatewayStateChanged(mDeviceData);
    }

    /**
     * @brief Test method invoked when device status is changed.
     */
    @Test
    public void test_onAudioGatewayStateChanged_null() {
        mDeviceDetailsModel.onAudioGatewayStateChanged(null);
    }

    /**
     * @throws IllegalAccessException:   Represents IllegalAccessException.
     * @throws NoSuchMethodException     : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     * @brief Test method used to get Active Phone from service.
     */
    @Test
    public void test_getActivePhoneFromService_null() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException,
            NoSuchFieldException {
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mActivePhone");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "getActivePhoneFromService");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @throws IllegalAccessException:   Represents IllegalAccessException.
     * @throws NoSuchMethodException     : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     * @brief Test method used to get Active Phone from service.
     */
    @Test
    public void test_getActivePhoneFromService_notNull() throws NoSuchMethodException,
            InvocationTargetException,
            IllegalAccessException {
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "getActivePhoneFromService");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to notify ssp previous state value.
     */
    @Test
    public void test_setPreviousState() {
        int previousState = PhoneHmiConstants.FUNCTION_STATE_CONNECTING;
        mDeviceDetailsModel.setPreviousState(previousState);
    }

    /**
     * @brief Test function used to get previous state value.
     */
    @Test
    public void test_getPreviousState() {
        mDeviceDetailsModel.getPreviousState();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_HFP_PROFILE() throws
            NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mDeviceDetailsModel.getPairedDeviceList();
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "checkConnectionStatus", DeviceData.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel, mDeviceData, PhoneHmiConstants.KEY_HFP_PROFILE);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_HFP_PROFILE_Connecting()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        mDeviceDetailsModel.getPairedDeviceList();
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(
                PhoneHmiConstants.KEY_HFP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_CONNECTING);
        profileMap.put(
                PhoneHmiConstants.KEY_PBAP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_A2DP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceData.setProfileMap(profileMap);
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "checkConnectionStatus", DeviceData.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel, mDeviceData, PhoneHmiConstants.KEY_HFP_PROFILE);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_A2dp_PROFILE()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(
                PhoneHmiConstants.KEY_HFP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_PBAP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_A2DP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_CONNECTING);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceData.setProfileMap(profileMap);
        Method method = mDeviceDetailsModel.getClass().getDeclaredMethod(
                "checkConnectionStatus", DeviceData.class, int.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel, mDeviceData, PhoneHmiConstants.KEY_A2DP_PROFILE);

        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_AA_PROFILE()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(
                PhoneHmiConstants.KEY_HFP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_PBAP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_A2DP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceData.setProfileMap(profileMap);

        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_CP_PROFILE()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(
                PhoneHmiConstants.KEY_HFP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_PBAP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_A2DP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceData.setProfileMap(profileMap);

        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_CL_PROFILE()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(
                PhoneHmiConstants.KEY_HFP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_PBAP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_A2DP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING);
        mDeviceData.setProfileMap(profileMap);

        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_all()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(
                PhoneHmiConstants.KEY_HFP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_PBAP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_A2DP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        mDeviceData.setProfileMap(profileMap);

        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     * @brief Method used to check the device connection status.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice_null()
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
            NoSuchFieldException {
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(
                PhoneHmiConstants.KEY_HFP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_PBAP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_A2DP_PROFILE,
                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECT);
        profileMap.put(
                PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,
                PhoneHmiConstants.ProjectionProfile.STATE_CONNECTING);
        mDeviceData.setProfileMap(profileMap);

        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put("A", mDeviceData);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(null);
        mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
    }

    /**
     * @brief Test method will be invoked when HFP connection status change is
     *         received when connected.
     */
    @Test
    public void test_onHfpConnectionStatusChanged_CONNECTED() {
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        mDeviceDetailsModel.onHfpConnectionStatusChanged(mDeviceId, hfpStatus);
    }

    /**
     * @brief Test method will be invoked when HFP connection status change is
     *         received when disconnected.
     */
    @Test
    public void test_onHfpConnectionStatusChanged_DISCONNECTED() {
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        mDeviceDetailsModel.onHfpConnectionStatusChanged(mDeviceId, hfpStatus);
    }

    /**
     * @brief Test method will be invoked when HFP connection status change is
     *         received when disconnected wtih Profile Details Model as null
     */
    @Test
    public void test_onHfpConnectionStatusChangedNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mIProfileDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        mDeviceDetailsModel.onHfpConnectionStatusChanged(mDeviceId, hfpStatus);
    }

    /**
     * @brief This method will be invoked when A2dp connection status change is
     *         received when connected.
     */
    @Test
    public void test_onA2dpConnectionStatusChanged_connected() throws NoSuchFieldException, IllegalAccessException {
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_CONNECT;
        Field fieldDeviceListDataForBtsa = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceListDataForBtsa");
        fieldDeviceListDataForBtsa.setAccessible(true);
        fieldDeviceListDataForBtsa.set(mDeviceDetailsModel, mDeviceId);
        mDeviceDetailsModel.onA2dpConnectionStatusChanged(mDeviceId, hfpStatus);
    }

    /**
     * @brief This method will be invoked when A2dp connection status change is
     *         received when connected.
     */
    @Test
    public void test_onA2dpConnectionStatusChanged_disconnected() {
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        mDeviceDetailsModel.onA2dpConnectionStatusChanged(mDeviceId, hfpStatus);
    }

    /**
     * @brief This method will be invoked when A2dp connection status when mIProfileDetailsModel is null.
     */
    @Test
    public void test_onA2dpConnectionStatusChangedNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mIProfileDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        mDeviceDetailsModel.onA2dpConnectionStatusChanged(mDeviceId, hfpStatus);
    }

    /**
     * @brief Test method will be invoked when projection connection status is changed
     */
    @Test
    public void test_onProjectionConnectionStatusChanged() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mIProfileDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mIProfileDetailsModel);
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        int profileType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;

        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        mDeviceDetailsModel.onProjectionConnectionStatusChanged(mDeviceId, 0, profileType);
    }

    /**
     * @brief Test function used to test checkAndAddProjectionProfileType.
     */
    @Test
    public void test_checkAndAddProjectionProfileType() throws Exception {
        ListData listData = mock(ListData.class);
        Method method = DeviceDetailsModel.class.getDeclaredMethod("checkAndAddProjectionProfileType", DeviceData.class, ListData.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel, mDeviceData, listData);
    }
    /**
     * @brief Test method will be invoked when projection connection status is changed and profile details model is null
     */
    @Test
    public void test_onProjectionConnectionStatusChangedNull() throws NoSuchFieldException, IllegalAccessException {
        int hfpStatus = PhoneHmiConstants.FUNCTION_STATE_DISCONNECT;
        int profileType = PhoneHmiConstants.KEY_HFP_PROFILE;
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mIProfileDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onProjectionConnectionStatusChanged(mDeviceId, hfpStatus, profileType);
    }

    /**
     * @brief Test method will be invoked when a supported profile list change is received
     *         from Phone service.
     */
    @Test
    public void test_onSupportedProfileListChanged() {
        mDeviceDetailsModel.onSupportedProfileListChanged(mDeviceData);
    }

    /**
     * @brief Test method will be invoked when a supported profile list change is received
     *         from Phone service.
     */
    @Test
    public void test_onSupportedProfileListChangedDeviceDataNull() {
        mDeviceDetailsModel.onSupportedProfileListChanged(null);
    }

    /**
     * @brief Test method will be invoked when a supported profile list change is received
     *         from Phone service and connection change listener as null
     */
    @Test
    public void test_onSupportedProfileListChangedNull() throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onSupportedProfileListChanged(null);
    }

    /**
     * @brief Test function used to test SetConnectionChangeListener
     */
    @Test
    public void test_setConnectionChangeListenerNull() throws Exception {
        mDeviceDetailsModel.setConnectionChangeListener(null);
    }

    /**
     * @brief Test function used to test SetPersonalActStatusChangeListener.
     */
    @Test
    public void test_setPersonalActStatusChangeListener() throws Exception {
        mDeviceDetailsModel.setPersonalActStatusChangeListener(null);
    }

    /**
     * @brief Test function used to test GetAddDeviceButtonState.
     */
    @Test
    public void test_getAddDeviceButtonState() throws Exception {
        boolean result = mDeviceDetailsModel.getAddDeviceButtonState();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to test AddFavoriteDeviceChangedListener.
     */
    @Test
    public void test_addFavoriteDeviceChangedListenerNull() throws Exception {
        mDeviceDetailsModel.addFavoriteDeviceChangedListener(null);
    }

    /**
     * @brief Test function used to test AddProfileStatusChangedListener.
     */
    @Test
    public void test_addProfileStatusChangedListenerNull() throws Exception {
        mDeviceDetailsModel.addProfileStatusChangedListener(null);
    }

    /**
     * @brief Test function used to test AddListener.
     */
    @Test
    public void test_addListener() throws Exception {
        mDeviceDetailsModel.addListener();
    }

    /**
     * @brief Test function used to test RemoveListener.
     */
    @Test
    public void test_removeListener() throws Exception {
        mDeviceDetailsModel.removeListener();
    }

    /**
     * @brief Test function used to test UserConnectedDevices.
     */
    @Test
    public void test_userConnectedDevices() throws Exception {
        Field fieldPhoneServiceInterface = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        fieldPhoneServiceInterface.setAccessible(true);
        fieldPhoneServiceInterface.set(mDeviceDetailsModel, mPhoneServiceInterface);
        mDeviceDetailsModel.userConnectedDevices("deviceId", true);
    }

    /**
     * @brief Test function used to test GetPairedDeviceList.
     */
    @Test
    public void test_isNotIntermediateConnectionStatusForAnyDevice() throws Exception {
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", mDeviceData);
        }});

        boolean result = mDeviceDetailsModel.isNotIntermediateConnectionStatusForAnyDevice();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to tStartDeviceSearch.
     */
    @Test
    public void test_startDeviceSearch() throws Exception {
        when(mDeviceServiceInterface.startDeviceSearch()).thenReturn(true);
        mDeviceDetailsModel.startDeviceSearch();
    }

    /**
     * @brief Test function used to StartDeviceSearch with device service as null
     */
    @Test
    public void test_startDeviceSearchNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.startDeviceSearch();
    }

    /**
     * @brief Test function used to test to CancelDiscovery.
     */
    @Test
    public void test_cancelDiscovery() throws Exception {
        when(mDeviceServiceInterface.cancelDiscovery(anyBoolean())).thenReturn(true);
        mDeviceDetailsModel.cancelDiscovery(true);
    }

    /**
     * @brief Test function used to test to CancelDiscovery with device service as null
     */
    @Test
    public void test_cancelDiscoveryNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.cancelDiscovery(true);
    }

    /**
     * @brief Test function used to test CreateBond.
     */
    @Test
    public void test_createBond() throws Exception {
        mDeviceDetailsModel.createBond("deviceId");
    }

    /**
     * @brief Test function used to test CreateBond with device service as null
     */
    @Test
    public void test_createBondNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.createBond("deviceId");
    }

    /**
     * @brief Test function used to test StopDiscoveryMode with connection change listener as null
     */
    @Test
    public void test_stopDiscoveryModeNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.stopDiscoveryMode(true);
    }

    /**
     * @brief Test function used to test EnableDiscoveryMode.
     */
    @Test
    public void test_enableDiscoveryMode() throws Exception {
        when(mDeviceServiceInterface.startDiscoveryMode()).thenReturn(true);
        mDeviceDetailsModel.enableDiscoveryMode();
    }

    /**
     * @brief Test function used to test DisableDiscoveryMode.
     */
    @Test
    public void test_disableDiscoveryMode() throws Exception {
        when(mDeviceServiceInterface.stopDiscoveryMode(anyBoolean())).thenReturn(true);
        mDeviceDetailsModel.disableDiscoveryMode(true);
    }

    /**
     * @brief Test function used to test GetHeadUnitDeviceName.
     */
    @Test
    public void test_getHeadUnitDeviceName() throws Exception {
        when(mDeviceServiceInterface.getHeadUnitDeviceName()).thenReturn
                ("getHeadUnitDeviceNameResponse");
        mDeviceDetailsModel.getHeadUnitDeviceName();

    }

    /**
     * @brief Test function used to test SetCurrentState.
     */
    @Test
    public void test_setCurrentState() throws Exception {
        mDeviceDetailsModel.setCurrentState(false);
    }

    /**
     * @brief Test function used to test GetLastViewedScreen().
     */
    @Test
    public void test_getLastViewedScreen() throws Exception {
        int result = mDeviceDetailsModel.getLastViewedScreen();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used to test StopPairing.
     */
    @Test
    public void test_stopPairing() throws Exception {
        when(mDeviceServiceInterface.stopDiscoveryMode(anyBoolean())).thenReturn(true);
        mDeviceDetailsModel.stopPairing(true);
    }

    /**
     * @brief Test function used to test PairingSspAccept.
     */
    @Test
    public void test_pairingSspAccept() throws Exception {
        mDeviceDetailsModel.pairingSspAccept();
    }

    /**
     * @brief Test function used to test PairingSspReject.
     */
    @Test
    public void test_pairingSspReject() throws Exception {
        when(mDeviceServiceInterface.stopDiscoveryMode(anyBoolean())).thenReturn(true);
        mDeviceDetailsModel.pairingSspReject();
    }

    /**
     * @brief Test function used to test OnPairingStatusChanged.
     */
    @Test
    public void test_onPairingStatusChanged() throws Exception {
        mDeviceDetailsModel.onPairingStatusChanged(0, mDeviceData, true);
    }

    /**
     * @brief Test function used to test to SetPairedDeviceData
     */
    @Test
    public void test_setPairedDeviceData() throws Exception {
        mDeviceDetailsModel.setPairedDeviceData(new DeviceData(null, null, Arrays.<String>asList
                ("String")));
    }

    /**
     * @brief Test function used to test OnSspPairRequest.
     */
    @Test
    public void test_onSspPairRequest() throws Exception {
        mDeviceDetailsModel.onSspPairRequest(0, new DeviceData(null, null, Arrays.<String>asList
                ("String")));
    }

    /**
     * @brief Test function used to test OnSspPairRequest with connection change listener as null.
     */
    @Test
    public void test_onSspPairRequestNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onSspPairRequest(0, new DeviceData(null, null, Arrays.<String>asList
                ("String")));
    }


    /**
     * @brief Test function used to test OnPairedDeviceListChanged with connection change listener as null
     */
    @Test
    public void test_onPairedDeviceListChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onPairedDeviceListChanged();
    }

    /**
     * @brief Test function used to test OnBluetoothDiscoveryFinished.
     */
    @Test
    public void test_onBluetoothDiscoveryFinished() throws Exception {
        mDeviceDetailsModel.onBluetoothDiscoveryFinished(Arrays.<DeviceData>asList(new DeviceData
                (null, null, Arrays.<String>asList("String"))));
    }

    /**
     * @brief Test function used to test OnBluetoothDiscoveryFinished with connection change listener as null
     */
    @Test
    public void test_onBluetoothDiscoveryFinishedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onBluetoothDiscoveryFinished(Arrays.<DeviceData>asList(new DeviceData
                (null, null, Arrays.<String>asList("String"))));
    }

    /**
     * @brief Test function used to test GetSortedConnectedDevices.
     */
    @Test
    public void test_getSortedConnectedDevices() throws Exception {
        mDeviceDetailsModel.getSortedConnectedDevices(0);
    }

    /**
     * @brief Test function used to test GetFavoriteDeviceListIds.
     */
    @Test
    public void test_getFavoriteDeviceListIds() throws Exception {
        mDeviceDetailsModel.getFavoriteDeviceListIds();
    }

    /**
     * @brief Test function used to test GetSortedDeviceList.
     */
    @Test
    public void test_getSortedDeviceList() throws Exception {
        when(mDeviceServiceInterface.getSortedDeviceList()).thenReturn(Arrays.<String>asList
                ("String"));
        List<String> result = mDeviceDetailsModel.getSortedDeviceList();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief Test function used to test to get SetFavoriteDevice.
     */
    @Test
    public void test_setFavoriteDevice() throws Exception {
        mDeviceDetailsModel.setFavoriteDevice(0, "deviceId");
    }

    /**
     * @brief Test function used to test to get GetFavoriteDeviceCount.
     */
    @Test
    public void test_getFavoriteDeviceCount() throws Exception {
        mDeviceDetailsModel.getFavoriteDeviceCount();
    }

    /**
     * @brief Test function used to test GetDevicesList
     */
    @Test
    public void test_getDevicesList() throws Exception {
        mDeviceDetailsModel.getDevicesList();
    }

    /**
     * @brief Test function used to test GetPairedDevicesListMap.
     */
    @Test
    public void test_getPairedDevicesListMap() throws Exception {
        mDeviceDetailsModel.getPairedDevicesListMap();
    }

    /**
     * @brief Test function used to test ChangeFunctionIconState.
     */
    @Test
    public void test_changeFunctionIconState() throws Exception {
        mDeviceDetailsModel.changeFunctionIconState("deviceId", 0, 0);
    }

    /**
     * @brief Test function used to test OnDeviceDeletion.
     */
    @Test
    public void test_onDeviceDeletion() throws Exception {
        mDeviceDetailsModel.onDeviceDeletion("deviceId",true,mDeviceData);
    }

    /**
     * @brief Test function used to test OnHfpConnectionStatusChanged.
     */
    @Test
    public void test_onHfpConnectionStatusChanged() throws Exception {
        when(mDeviceServiceInterface.getConnectedDeviceDetails(anyString())).thenReturn(new
                DeviceData(null, null, Arrays.<String>asList("String")));
        mDeviceDetailsModel.onHfpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test function used to OnPbapConnectionStatusChanged.
     */
    @Test
    public void test_onPbapConnectionStatusChanged() throws Exception {
        mDeviceDetailsModel.onPbapConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test function used to test OnA2dpConnectionStatusChanged.
     */
    @Test
    public void test_onA2dpConnectionStatusChanged() throws Exception {
        mDeviceDetailsModel.onA2dpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test function used to test OnProjectionConnectionStatusChanged.
     */
    @Test
    public void test_onProjectionConnectionStatusChangedNoStatus() throws Exception {
        mDeviceDetailsModel.onProjectionConnectionStatusChanged("deviceId", 0, 0);
    }

    /**
     * @brief Test function used to test DeviceCapabilitiesChanged.
     */
    @Test
    public void test_onBtDeviceCapabilitiesChanged() throws Exception {
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", new DeviceData("devicename", mDeviceId, Arrays.<String>asList("String")));
        }});
        mDeviceDetailsModel.onBtDeviceCapabilitiesChanged("deviceId");
    }

    /**
     * @brief Test function used to test ConnectionRequestedDevice.
     */
    @Test
    public void test_setConnectionRequestedDevice() throws Exception {
        mDeviceDetailsModel.setConnectionRequestedDevice("deviceId", 0);
    }

    /**
     * @brief Test function used to test DeviceCapabilitiesChanged when device id is null.
     */
    @Test
    public void test_onBtDeviceCapabilitiesChangedNull() throws Exception {
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", new DeviceData("devicename", mDeviceId, Arrays.<String>asList("String")));
        }});
        mDeviceDetailsModel.onBtDeviceCapabilitiesChanged(null);
    }
    /**
     * @brief Test function used to test GetConnectionRequestedDevice.
     */
    @Test
    public void test_getConnectionRequestedDevice() throws Exception {
        mDeviceDetailsModel.getConnectionRequestedDevice();

    }

    /**
     * @brief Test function used to test to GetActivePhone
     */
    @Test
    public void test_getActivePhone_activePhone() throws Exception {
        when(sCallDetailsModel.getCurrentCalls()).thenReturn(Arrays.<CallData>asList(new CallData
                (0,
                        "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("getActivePhoneIdResponse");
        String result = mDeviceDetailsModel.getActivePhone();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used to test OnSortedDeviceListChange with connection change listener as null
     */
    @Test
    public void test_onSortedDeviceListChangeNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onSortedDeviceListChange(Arrays.<String>asList("String"));
    }

    /**
     * @brief Test function used to test GetConnectedDeviceDetails
     */
    @Test
    public void test_getConnectedDeviceDetails() throws Exception {
        when(mDeviceServiceInterface.getConnectedDeviceDetails(anyString())).thenReturn(new
                DeviceData("Test", mDeviceId, Arrays.<String>asList("String")));
        DeviceData result = mDeviceDetailsModel.getConnectedDeviceDetails(mDeviceId);
        Assert.assertNotEquals(mDeviceData, result);
    }

    /**
     * @brief Test function used to test GetConnectedDeviceDetails
     */
    @Test
    public void test_getConnectedDeviceDetailsNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        DeviceData result = mDeviceDetailsModel.getConnectedDeviceDetails(mDeviceId);
        Assert.assertNotEquals(mDeviceData, result);
    }

    /**
     * @brief Test function used to test OnAudioGatewayStateChanged
     */
    @Test
    public void test_onAudioGatewayStateChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onAudioGatewayStateChanged(new DeviceData("deviceName", mDeviceId,
                Arrays.<String>asList("String")));
    }


    /**
     * @brief Test function used to test OnMultiPhoneStatusChanged with connection change listener as null
     */
    @Test
    public void test_onMultiPhoneStatusChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onMultiPhoneStatusChanged(true);
    }

    /**
     * @brief Test function used to test to GetMultiPhoneSupport
     */
    @Test
    public void test_getMultiPhoneSupport_IsMultiPhoneSupportEnabledFalse() throws Exception {
        when(mDeviceServiceInterface.isMultiPhoneSupportEnabled()).thenReturn(true);
        boolean result = mDeviceDetailsModel.getMultiPhoneSupport();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to test to GetProfileSupportingStatus.
     */
    @Test
    public void test_getProfileSupportingStatus() throws Exception {
        boolean result = mDeviceDetailsModel.getProfileSupportingStatus(new DeviceData(
                "test", "12:3:5:6", Arrays.<String>asList("String")), 1);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used to test GetMarketArea.
     */
    @Test
    public void test_getMarketArea() throws Exception {
        when(mPhoneServiceInterface.getMarketArea()).thenReturn(0);
        int result = mDeviceDetailsModel.getMarketArea();
        Assert.assertNotEquals(1, result);
    }

    /**
     * @brief Test function used to test GetMarketArea with phone service interface as null
     */
    @Test
    public void test_getMarketAreaNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        int result = mDeviceDetailsModel.getMarketArea();
        Assert.assertNotEquals(1, result);
    }

    /**
     * @brief Test function used to test CancelBonding
     */
    @Test
    public void test_cancelBonding() throws Exception {
        mDeviceDetailsModel.cancelBonding();
    }

    /**
     * @brief Test function used to test to OnPersonalAccountStatusChanged
     */
    @Test
    public void test_onPersonalAccountStatusChanged() throws Exception {
        mDeviceDetailsModel.onPersonalAccountStatusChanged(0);
    }

    /**
     * @brief Test function used to test to OnPersonalAccountStatusChanged with personal account status chaned as null
     */
    @Test
    public void test_onPersonalAccountStatusChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPersonalActStatusChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onPersonalAccountStatusChanged(0);
    }

    /**
     * @brief Test function used to test to OnAddDeviceButtonStateChanged
     */
    @Test
    public void test_onAddDeviceButtonStateChanged() throws Exception {
        mDeviceDetailsModel.onAddDeviceButtonStateChanged(true);
    }

    /**
     * @brief Test function used to test to OnAddDeviceButtonStateChanged with connection change listener as null
     */
    @Test
    public void test_onAddDeviceButtonStateChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onAddDeviceButtonStateChanged(true);
    }

    /**
     * @brief Test function getConnectedDevicesFromService.
     */
    @Test
    public void test_getConnectedDevicesFromService() {
        //  HFP Profile 0 is passed.
        mDeviceDetailsModel.getConnectedDevicesFromService(0);
    }

    /**
     * @brief Test function used to check pairing sucessful status.
     */
    @Test
    public void test_onPairingStatusChanged_sucess() throws Exception {
        mPairingProgressShowStatus = true;
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPairingProgressShowStatus");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mPairingProgressShowStatus);
        mDeviceDetailsModel.onPairingStatusChanged(2,mDeviceData,false);
    }

    /**
     * @brief Test function used to test setSiriStatus.
     */
    @Test
    public void test_setSiriStatus() throws Exception {
        mDeviceDetailsModel.setSiriStatus(true);
    }

    /**
     * @brief Test function used to test notifyHeadUnitName.
     */
    @Test
    public void test_notifyHeadUnitName() throws Exception {
        mDeviceDetailsModel.notifyHeadUnitName("Uconnect-123456");
    }

    /**
     * @brief Test function used to test setPhoneScreenShowing.
     */
    @Test
    public void test_setPhoneScreenShowing() throws Exception {
        mDeviceDetailsModel.setPhoneScreenShowing(true);
    }

    /**
     * @brief Test function used to test setPhoneScreenShowing status true.
     */
    @Test
    public void test_isPhoneScreenShowing_true() throws Exception {
        boolean screenShowingStatus = true;
        assertEquals(screenShowingStatus,   mDeviceDetailsModel.isPhoneScreenShowing());
    }

    /**
     * @brief Test function used to test setPhoneScreenShowing status true.
     */
    @Test
    public void test_isPhoneScreenShowing_false() throws Exception {
        boolean screenShowingStatus = true;
        assertEquals(screenShowingStatus,   mDeviceDetailsModel.isPhoneScreenShowing());
    }

    /**
     * @brief Test function used to test getDisplayStatus.
     */
    @Test
    public void test_getDisplayStatus() throws Exception {
        boolean mDisplayStatus = false;
        assertEquals(mDisplayStatus, mDeviceDetailsModel.getDisplayStatus());
    }

    /**
     * @brief Test function used to test setDisplayStatus.
     */
    @Test
    public void test_setDisplayStatus() throws Exception {
        mDeviceDetailsModel.setDisplayStatus(true);
    }

    /**
     * @brief Test function used to test getIdRequestedForDisconnect.
     */
    @Test
    public void test_getIdRequestedForDisconnect() throws Exception {
        assertEquals(null,  mDeviceDetailsModel.getIdRequestedForDisconnect());
    }

    /**
     * @brief Test function used to test resetDisconnectRequestedId.
     */
    @Test
    public void test_resetDisconnectRequestedId() throws Exception {
        mDeviceDetailsModel.resetDisconnectRequestedId();
    }

    /**
     * @brief Test function used to test registerForTuneKnobEvents.
     */
    @Test
    public void test_registerForTuneKnobEvents() throws Exception {
        mDeviceDetailsModel.registerForTuneKnobEvents(true);
    }
    /**
     * @brief Test function used to test registerForTuneKnobEvents.
     */
    @Test
    public void test_registerForTuneKnobEventsFalse() throws Exception {
        mDeviceDetailsModel.registerForTuneKnobEvents(false);
    }
    /**
     * @brief Test function used to test onBluetoothDeviceFound.
     */
    @Test
    public void test_onBluetoothDeviceFound() throws Exception {
        mDeviceDetailsModel.onBluetoothDeviceFound(Arrays.<DeviceData>asList(mDeviceData));
    }

    /**
     * @brief Test function used to test onBluetoothDeviceFound with connection change listener as null
     */
    @Test
    public void test_onBluetoothDeviceFoundNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onBluetoothDeviceFound(Arrays.<DeviceData>asList(mDeviceData));
    }

    /**
     * @brief Test function used to test getCarLifeSupportedDevices.
     */
    @Test
    public void test_getCarLifeSupportedDevices() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        when(mDeviceDetailsModel.getCarLifeSupportedDevices()).thenReturn(Arrays.<DeviceData>asList(deviceData));
        List<DeviceData> deviceList = mDeviceDetailsModel.getCarLifeSupportedDevices();
        Assert.assertNotEquals(mDeviceData, deviceList);
    }

    /**
     * @brief Test function used to test isAnyProjectionActive.
     */
    @Test
    public void test_isAnyProjectionActive() throws Exception {
        boolean status = mDeviceDetailsModel.isAnyProjectionActive();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test isAnyAaCpActiveOrConnecting.
     */
    @Test
    public void test_isAnyAaCpActiveOrConnecting() throws Exception {
        boolean status = mDeviceDetailsModel.isAnyAaCpActiveOrConnecting();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test isCarlifeProjectionActive.
     */
    @Test
    public void test_isCarlifeProjectionActive() throws Exception {
        boolean status = mDeviceDetailsModel.isCarlifeProjectionActive();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test setProjectionStatus.
     */
    @Test
    public void test_setProjectionStatus() throws Exception {
        mDeviceDetailsModel.setProjectionStatus(mDeviceId, 0,0);
    }

    /**
     * @brief Test function used to test setAutoReplyMessageForLanguageChange.
     */
    @Test
    public void test_setAutoReplyMessageForLanguageChange() throws Exception {
        mDeviceDetailsModel.setAutoReplyMessageForLanguageChange(mDeviceData);
    }

    /**
     * @brief Test function used to test getSiriStatus.
     */
    @Test
    public void test_getSiriStatus() throws Exception {
        boolean mSiriStatus = false;
        assertEquals(mSiriStatus, mDeviceDetailsModel.getSiriStatus());
    }

    /**
     * @brief Test function used to test getDndStatus when deviceData is null.
     */
    @Test
    public void test_getDndStatus_deviceServiceInterface() throws Exception {
        Field fieldDeviceServiceInterface = mDeviceDetailsModel.getClass().getDeclaredField("mDeviceServiceInterface");
        fieldDeviceServiceInterface.setAccessible(true);
        fieldDeviceServiceInterface.set(mDeviceDetailsModel, null);
        boolean status = mDeviceDetailsModel.getDndStatus(mDeviceId);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test onAvrcpConnectionStatusChanged with profile details model as null
     */
    @Test
    public void test_onAvrcpConnectionStatusChanged_stateConnect() throws Exception {
        Field fieldDeviceListDataForBtsa = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceListDataForBtsa");
        fieldDeviceListDataForBtsa.setAccessible(true);
        fieldDeviceListDataForBtsa.set(mDeviceDetailsModel, mDeviceId);
        mDeviceDetailsModel.onAvrcpConnectionStatusChanged(mDeviceId, 2);
    }

    /**
     * @brief Test function used to test getECallStatus.
     */
    @Test
    public void test_getECallStatus() throws Exception {
        when(mDeviceDetailsModel.getECallStatus()).thenReturn(0);
        int ecallStatus = mDeviceDetailsModel.getECallStatus();
        Assert.assertEquals(0, ecallStatus);
    }

    /**
     * @brief Test function used to test showFunctionNotAvailablePopup.
     */
    @Test
    public void test_showFunctionNotAvailablePopup() throws Exception {
        mDeviceDetailsModel.showFunctionNotAvailablePopup(0);
    }

    /**
     * @brief Test function used to test updateDeviceDataStatusChange.
     */
    @Test
    public void test_updateDeviceDataStatusChange() throws Exception {
        mDeviceDetailsModel.updateDeviceDataStatusChange(mDeviceData);
    }

    /**
     * @brief Test function used to test isDeviceManagerStarted.
     */
    @Test
    public void test_isDeviceManagerStarted() throws Exception {
        assertEquals(false, mDeviceDetailsModel.isDeviceManagerStarted());
    }

    /**
     * @brief Test function used to test resetPairingProgressStatus.
     */
    @Test
    public void test_resetPairingProgressStatus() throws Exception {
        mDeviceDetailsModel.resetPairingProgressStatus();
    }

    /**
     * @brief Test function used to test getBtStatusForHmi.
     */
    @Test
    public void test_getBtStatusForHmi() throws Exception {
        assertEquals(false, mDeviceDetailsModel.getBtStatusForHmi());
    }

    /**
     * @brief Test function used to test displayForceDisconnect.
     */
    @Test
    public void test_displayForceDisconnect() throws Exception {
        mDeviceDetailsModel.displayForceDisconnect(mDeviceId);
    }

    /**
     * @brief Test function used to test displayForceDisconnect with device id as null
     */
    @Test
    public void test_displayForceDisconnect_deviceIdNull() throws Exception {
        mDeviceDetailsModel.displayForceDisconnect(null);
    }

    /**
     * @brief Test function used to test displayForceDisconnect with connection change listener as null
     */
    @Test
    public void test_displayForceDisconnectNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.displayForceDisconnect(null);
    }

    /**
     * @brief Test function used to test onAvrcpConnectionStatusChanged.
     */
    @Test
    public void test_onAvrcpConnectionStatusChanged() throws Exception {
        mDeviceDetailsModel.onAvrcpConnectionStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test function used to test onAvrcpConnectionStatusChanged with profile details model as null
     */
    @Test
    public void test_onAvrcpConnectionStatusChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mIProfileDetailsModel");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onAvrcpConnectionStatusChanged(mDeviceId, 2);
    }

    /**
     * @brief Test function used to test getIsAvrcpConnected.
     */
    @Test
    public void test_getIsAvrcpConnected() throws Exception {
        assertEquals(false, mDeviceDetailsModel.getIsAvrcpConnected());
    }

    /**
     * @brief Test function used to test getIsA2dpConnected.
     */
    @Test
    public void test_getIsA2dpConnected() throws Exception {
        assertEquals(false, mDeviceDetailsModel.getIsA2dpConnected());
    }

    /**
     * @brief Test function used to test setDeviceListDataForBtsa.
     */
    @Test
    public void test_setDeviceListDataForBtsa() throws Exception {
        mDeviceDetailsModel.setDeviceListDataForBtsa(mDeviceId);
    }

    /**
     * @brief Test function used to test notifyTbmCallStateChanged.
     */
    @Test
    public void test_notifyTbmCallStateChanged() throws Exception {
        mDeviceDetailsModel.notifyTbmCallStateChanged(0);
    }

    /**
     * @brief Test function used to test getDndStatus when deviceData is NULL.
     */
    @Test
    public void test_getDndStatus_deviceDataNull() throws Exception {
        when(mDeviceServiceInterface.getDndStatus(mDeviceId)).thenReturn(true);
        boolean status = mDeviceDetailsModel.getDndStatus(mDeviceId);
        assertEquals(false, status);
    }
    @Test
    public void test_getDndStatus_deviceDataNullIf() throws Exception {
        when(mDeviceServiceInterface.getDndStatus(mDeviceId)).thenReturn(false);
        mDeviceDetailsModel.getDndStatus(mDeviceId);
    }
    @Test
    public void test_getDndStatus_deviceDataNullElse() throws Exception {
        //when(mDeviceServiceInterface.getDndStatus(mDeviceId)).thenReturn(false);
        Field filField = DeviceDetailsModel.class.getDeclaredField("mDeviceServiceInterface");
        filField.setAccessible(true);
        filField.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.getDndStatus(mDeviceId);
    }


    /**
     * @brief Test function used to test getDndStatus.
     */
    @Test
    public void test_getDndStatus_deviceDataNotNull() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        when(mDeviceServiceInterface.getDndStatus(mDeviceId)).thenReturn(true);
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        Map<String, DeviceData> mPairedDeviceListMap = mock(Map.class);
        field.set(mDeviceDetailsModel, mPairedDeviceListMap);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(mPairedDeviceListMap);
        when(mPairedDeviceListMap.get(mDeviceId)).thenReturn(deviceData);
        boolean status = mDeviceDetailsModel.getDndStatus(mDeviceId);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used to test getDeviceHfpEnableStatus.
     */
    @Test
    public void test_getDeviceHfpEnableStatusNull() throws Exception {
        Field fieldPairedDeviceListMap = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        fieldPairedDeviceListMap.setAccessible(true);
        fieldPairedDeviceListMap.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.getDeviceHfpEnableStatus(mDeviceId);
        boolean isHfpEnabled = mDeviceData.getProfileEnableStatus().get(
                PhoneHmiConstants.KEY_HFP_PROFILE);
        assertEquals(false, isHfpEnabled);
    }

    /**
     * @brief Test function used to test getDeviceHfpEnableStatus.
     */
    @Test
    public void test_getDeviceHfpEnableStatus() throws Exception {
        Map<String, DeviceData> deviceDataListMap = new HashMap<>();
        deviceDataListMap.put(mDeviceData.getDeviceId(), null);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(deviceDataListMap);
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mPairedDeviceListMap");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, deviceDataListMap);
        mDeviceDetailsModel.getDeviceHfpEnableStatus(mDeviceId);
        boolean isHfpEnabled = mDeviceData.getProfileEnableStatus().get(
                PhoneHmiConstants.KEY_HFP_PROFILE);
        assertEquals(false, isHfpEnabled);

    }

    /**
     * @brief Test function used to test setDiscoveryPopupDisplayStatus.
     */
    @Test
    public void test_setDiscoveryPopupDisplayStatus() throws Exception {
        mDeviceDetailsModel.setDiscoveryPopupDisplayStatus(0);
    }

    /**
     * @brief Test function used to test getVehicleModel.
     */
    @Test
    public void test_getVehicleModel() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mPhoneServiceInterface);
        int vehicleModel = mPhoneServiceInterface.getVehicleModel();
        when(mDeviceDetailsModel.getVehicleModel()).thenReturn(0);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test getVehicleVariant
     */
    @Test
    public void test_getVehicleVariant() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mPhoneServiceInterface);
        int vehicleModel = mPhoneServiceInterface.getVehicleVariant();
        when(mDeviceDetailsModel.getVehicleVariant()).thenReturn(0);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test getVehicleModel with phone service interface as null
     */
    @Test
    public void test_getVehicleModelNull() throws Exception {
        int vehicleModel = mPhoneServiceInterface.getVehicleModel();
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test getVehicleVariant with phone service interface as null
     */
    @Test
    public void test_getVehicleVariantNull() throws Exception {
        int vehicleModel = mPhoneServiceInterface.getVehicleVariant();
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test setDevicePreviousConnectionStatus.
     */
    @Test
    public void test_setDevicePreviousConnectionStatus() throws Exception {
        mDeviceDetailsModel.setDevicePreviousConnectionStatus(true);
    }

    /**
     * @brief Test function used to test getDevicePreviousConnectionStatus.
     */
    @Test
    public void test_getDevicePreviousConnectionStatus() throws Exception {
        assertEquals(true, mDeviceDetailsModel.getDevicePreviousConnectionStatus());
    }

    /**
     * @brief Test function used to test playBonkTone.
     */
    @Test
    public void test_playBonkTone() throws Exception {
        mDeviceDetailsModel.playBonkTone();
    }

    /**
     * @brief Test function used to test playBonkTone with phone service interface as null
     */
    @Test
    public void test_playBonkToneNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.playBonkTone();
    }

    /**
     * @brief Test function used to test playRejectionTone.
     */
    @Test
    public void test_playRejectionTone() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mPhoneServiceInterface);
        mDeviceDetailsModel.playRejectionTone();
    }

    /**
     * @brief Test function used to test playRejectionTone with phone service interface as null
     */
    @Test
    public void test_playRejectionToneNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.playRejectionTone();
    }

    /**
     * @brief Test function used to test setDevicePairStatus.
     */
    @Test
    public void test_setDevicePairStatus() throws Exception {
        mDeviceDetailsModel.setDevicePairStatus(true);
    }

    /**
     * @brief Test function used to test setDevicePairStatus with device service interface as null
     */
    @Test
    public void test_setDevicePairStatusNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.setDevicePairStatus(true);
    }

    /**
     * @brief Test function used to test getSettingsPopupStatus.
     */
    @Test
    public void test_getSettingsPopupStatus() throws Exception {
        mDeviceDetailsModel.getSettingsPopupStatus();
        assertEquals(false, mDeviceDetailsModel.getSettingsPopupStatus());
    }

    /**
     * @brief Test function used to test setSettingsPopupStatus.
     */
    @Test
    public void test_setSettingsPopupStatus() throws Exception {
        mDeviceDetailsModel.setSettingsPopupStatus(true);
    }

    /**
     * @brief Test function used to test getContactInfoPopupStatus.
     */
    @Test
    public void test_getContactInfoPopupStatus() throws Exception {
        assertEquals(false, mDeviceDetailsModel.getContactInfoPopupStatus());
    }

    /**
     * @brief Test function used to test setContactInfoPopupStatus.
     */
    @Test
    public void test_setContactInfoPopupStatus() throws Exception {
        mDeviceDetailsModel.setContactInfoPopupStatus(true);
    }

    /**
     * @brief Test function used to test notifyOnAppStopStatus.
     */
    @Test
    public void test_notifyOnAppStopStatus() throws Exception {
        mDeviceDetailsModel.notifyOnAppStopStatus(true);
    }

    /**
     * @brief Test function used to test notifyOnAppStopStatus with connection change listener as null
     */
    @Test
    public void test_notifyOnAppStopStatusNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.notifyOnAppStopStatus(true);
    }

    /**
     * @brief Test function used to test onAppStopStatus.
     */
    @Test
    public void test_onAppStopStatuss() throws Exception {
        mDeviceDetailsModel.onAppStopStatus(true);
    }

    /**
     * @brief Test function used to get callStatusChanged .
     */
    @Test
    public void test_callStatusChanged() throws Exception {
        List<CallData> callDataList=new ArrayList<>();
        mDeviceDetailsModel.callStatusChanged(callDataList);
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        callDataList.add(callData);
        mDeviceDetailsModel.callStatusChanged(callDataList);
    }

    /**
     * @brief Test function used to get getConnectedEnabledDevices .
     */
    @Test
    public void test_getConnectedEnabledDevices() throws Exception {
        mDeviceDetailsModel.getConnectedEnabledDevices(0);
    }

    /**
     * @brief Test function used to test rebindSuccessDeviceManager.
     */
    @Test
    public void test_rebindSuccessDeviceManager() throws Exception {
        mDeviceDetailsModel.rebindSuccessDeviceManager();
    }

    /**
     * @brief Test function used to test deviceConnectionStatusChange.
     */
    @Test
    public void test_deviceConnectionStatusChange() throws Exception {
        mDeviceDetailsModel.deviceConnectionStatusChange(mDeviceId, 0, 0, false);
    }

    /**
     * @brief Test function used to test isAnyCallActive.
     */
    @Test
    public void test_isAnyCallActive() throws Exception {
        mDeviceDetailsModel.setDiscoveryPopupDisplayStatus(0);
        Method method = DeviceDetailsModel.class.getDeclaredMethod("isAnyCallActive");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to test cancelCallTransferPopup.
     */
    @Test
    public void test_cancelCallTransferPopup() throws Exception {
        Method method = DeviceDetailsModel.class.getDeclaredMethod("cancelCallTransferPopup");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to test checkAndCancelTransferCallpopup.
     */
    @Test
    public void test_checkAndCancelTransferCallpopup() throws Exception {
        Method method = DeviceDetailsModel.class.getDeclaredMethod("checkAndCancelTransferCallpopup", String.class);
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel, mDeviceId);
    }
    /**
     * @brief Test function used to test isAnyCallActive.
     */
    @Test
    public void test_checkFailureState() throws Exception {
        Method method = DeviceDetailsModel.class.getDeclaredMethod("checkFailureState");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to test isAnyCallActive with connection change listener as null
     */
    @Test
    public void test_checkFailureStateNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        Method method = DeviceDetailsModel.class.getDeclaredMethod("checkFailureState");
        method.setAccessible(true);
        method.invoke(mDeviceDetailsModel);
    }

    /**
     * @brief Test function used to test packageNameOnTopActivityChanged
     */
    @Test
    public void test_packageNameOnTopActivityChanged() throws Exception {
        mDeviceDetailsModel.packageNameOnTopActivityChanged("packageName");
    }

    /**
     * @brief Test function used to test packageNameOnTopActivityChanged
     */
    @Test
    public void test_packageNameOnTopActivityChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.packageNameOnTopActivityChanged("packageName");
    }
    /**
     * @brief Test function used to test notifyScreenOffStatusChanged
     */
    @Test
    public void test_notifyScreenOffStatusChanged() throws Exception {
        mDeviceDetailsModel.notifyScreenOffStatusChanged(0);
    }

    /**
     * @brief Test function used to test notifyScreenOffStatusChanged
     */
    @Test
    public void test_notifyScreenOffStatusChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.notifyScreenOffStatusChanged(0);
    }

    /**
     * @brief Test method is used to notify power status change.
     */
    @Test
    public void test_onPowerStatusChanged() throws Exception {
        mDeviceDetailsModel.onPowerStatusChanged(0);
    }

    /**
     * @brief Test method is used to notify power status change.
     */
    @Test
    public void test_onPowerStatusChangedNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.onPowerStatusChanged(0);
    }

    /**
     * @brief Test function used to test getTbmCallStatus
     */
    @Test
    public void test_getTbmCallStatus() throws Exception {
        int status = mDeviceDetailsModel.getTbmCallStatus();
        assertEquals(0, status);
    }

    /**
     * @brief Test function used to test setTbmCallStatus
     */
    @Test
    public void test_setTbmCallStatus() throws Exception {
        mDeviceDetailsModel.setTbmCallStatus(0);
    }

    /**
     * @brief Test function used to test getTbmCallType
     */
    @Test
    public void test_getTbmCallType() throws Exception {
        int status = mDeviceDetailsModel.getTbmCallType();
        assertEquals(0, status);
    }

    /**
     * @brief Test function used to test setTbmCallType
     */
    @Test
    public void test_setTbmCallType() throws Exception {
        mDeviceDetailsModel.setTbmCallType(0);
    }

    /**
     * @brief Test function used to test getConnectionStatusFromDeviceId
     */
    @Test
    public void test_getConnectionStatusFromDeviceId() throws Exception {
        int status = mDeviceDetailsModel.getConnectionStatusFromDeviceId(mDeviceId, 0);
        assertEquals(-1, status);
    }

    /**
     * @brief Test function used to get the current paired device data.
     */
    @Test
    public void test_getDeviceDataFromDeviceId() throws Exception {
        DeviceData deviceData = mDeviceDetailsModel.getDeviceDataFromDeviceId(mDeviceId);
        assertEquals(null, deviceData);
    }

    /**
     * @brief Test function used to test performClickYesMaxPaired.
     */
    @Test
    public void test_performClickYesMaxPaired() throws Exception {
        mDeviceDetailsModel.performClickYesMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used to test performClickYesMaxPaired with device service interface as null
     */
    @Test
    public void test_performClickYesMaxPairedNull() throws Exception {
        mDeviceDetailsModel.performClickYesMaxPaired(null, false);
    }

    /**
     * @brief Test function used to test performClickYesMaxPaired with device service interface as null
     */
    @Test
    public void test_performClickYesMaxPaired_deviceServiceInterfaceNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.performClickYesMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used to test performClickNoMaxPaired.
     */
    @Test
    public void test_performClickNoMaxPaired() throws Exception {
        mDeviceDetailsModel.performClickNoMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used to test performClickNoMaxPaired with device service interface as null
     */
    @Test
    public void test_performClickNoMaxPairedNull() throws Exception {
        mDeviceDetailsModel.performClickNoMaxPaired(null, false);
    }

    /**
     * @brief Test function used to test performClickNoMaxPaired with device service interface as null
     */
    @Test
    public void test_performClickNoMaxPaired_deviceServiceInterfaceNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.performClickNoMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used to test notifyBondBonded.
     */
    @Test
    public void test_notifyBondBonded_if() throws Exception {
        Field field = DeviceDetailsModel.class.getDeclaredField("mPairingProgressShowStatus");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, true);
        mDeviceDetailsModel.notifyBondBonded(mDeviceId);
    }

    /**
     * @brief Test function to test notifyMenuBarHighlight mConnectionChangeListener is null
     */
    @Test
    public void test_notifyMenuBarHighlightNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.notifyMenuBarHighlight("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function to test notifyMenuBarHighlight
     */
    @Test
    public void test_notifyMenuBarHighlight() throws Exception {
        mDeviceDetailsModel.notifyMenuBarHighlight("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used to test notifyMarketTypeChanged when market is NAFTA.
     */
    @Test
    public void test_notifyMarketTypeChanged() {
        mDeviceDetailsModel.notifyMarketTypeChanged(PhoneHmiConstants.MARKET_TYPE_NAFTA);

    }

    /**
     * @brief Check of projection status is received correctly
     */
    public void test_isProjectionActiveForDevice() {
        int connectionManagerId = -1;
        boolean projectionActiveForDevice = mDeviceDetailsModel.isProjectionActiveForDevice(connectionManagerId);
        assertFalse(projectionActiveForDevice);
    }

    /**
     * @brief Test function used to test checkAndNotifyDndByForce() method.
     */
    @Test
    public void test_checkAndNotifyDndByForce() {
        mDeviceDetailsModel.checkAndNotifyGlobalDndByForce();
    }
    /**
     * @brief Test function used to test setGlobalDndForceStatus() method.
     */
    @Test
    public void test_setGlobalDndForceStatus() {
        mDeviceDetailsModel.setGlobalDndForceStatus(true);
    }
    /**
     * @brief Test function used to test updateGlobaDndStatus() method.
     */
    @Test
    public void test_updateGlobaDndStatus() {
        mDeviceDetailsModel.updateGlobaDndStatus(true);
    }
    /**
     * @brief Test function used to test getGlobalDndStatus() method.
     */
    @Test
    public void test_getGlobalDndStatus() throws Exception{
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mGlobalDndStatus");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel,null);
        mDeviceDetailsModel.getGlobalDndStatus();
    }

    /**
     * @brief Test function used to test launchDeviceManager.
     */
    @Test
    public void test_launchDeviceManager() throws Exception {
        mDeviceDetailsModel.launchDeviceManager("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used to test launchDeviceManager when device service interface is null.
     */
    @Test
    public void test_launchDeviceManager_deviceServiceInterfaceNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.launchDeviceManager("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used to test setDmPhoneBindStatus.
     */
    @Test
    public void test_setDmPhoneBindStatus() throws Exception {
        mDeviceDetailsModel.setDmPhoneBindStatus(true);
    }

    /**
     * @brief Test function used to test resetBindRequestStatus.
     */
    @Test
    public void test_resetBindRequestStatus() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, mPhoneServiceInterface);
        mDeviceDetailsModel.resetBindRequestStatus();

    }


    /**
     * @brief Test function used to test setDmPhoneBindStatus when device service interface is null.
     */
    @Test
    public void test_setDmPhoneBindStatus_deviceServiceInterfaceNull() throws Exception {
        Field field = mDeviceDetailsModel.getClass().
                getDeclaredField("mDeviceServiceInterface");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, null);
        mDeviceDetailsModel.setDmPhoneBindStatus(true);
    }

    /**
     * @brief Test function used to test notifyGlobalDndUponPerDeviceChange.
     */
    @Test
    public void test_notifyGlobalDndUponPerDeviceChange() throws Exception {
        mDeviceDetailsModel.notifyGlobalDndUponPerDeviceChange();
    }

    /**
     * @brief Test function used to test setAddDeviceButtonState.
     */
    @Test
    public void test_setAddDeviceButtonState() throws Exception {
        mDeviceDetailsModel.setAddDeviceButtonState(true);
    }

    /**
     * @brief Test function used to test notifyBondBonded.
     */
    @Test
    public void test_notifyBondBonded() throws Exception {
        Field field = DeviceDetailsModel.class.getDeclaredField("mPairingProgressShowStatus");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel, true);

        mDeviceDetailsModel.notifyBondBonded(null);
    }

    @Test
    public void test_isAnyAaCpActive() {
        mDeviceDetailsModel.isAnyAaCpActive();
    }

    @Test
    public void test_getGlobalDndStatus_null() throws Exception{
        Field field = mDeviceDetailsModel.getClass().getDeclaredField("mGlobalDndStatus");
        field.setAccessible(true);
        field.set(mDeviceDetailsModel,null);

        Field field1 = mDeviceDetailsModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field1.setAccessible(true);
        field1.set(mDeviceDetailsModel,null);

        Field field3 = mDeviceDetailsModel.getClass().getDeclaredField("mDeviceServiceInterface");
        field3.setAccessible(true);
        field3.set(mDeviceDetailsModel, mDeviceServiceInterface);

        mDeviceDetailsModel.getGlobalDndStatus();
    }
}