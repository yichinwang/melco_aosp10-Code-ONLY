/**
 * @file      RecentsModelTest.java
 * @brief     Test class for RecentsModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.res.Resources;
import android.os.RemoteException;
import android.provider.CallLog;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief This class is used for testing device connection and recents status changes.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({BidiFormatter.class, ScreenResolution.class, PhoneUtilities.class})
@RunWith(RobolectricTestRunner.class)
public class RecentsModelTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of RecentsModel class.
     */
    @InjectMocks
    private RecentsModel mRecentsModel;

    /**
     * Instance of FavoriteContactData class.
     */
    private FavoriteContactData mFavoriteContactData;

    private IRecentsModel.IPersonalActStatusChange mPersonalActStatusChangeListener;

    private ConcurrentHashMap<String, List<RecentData>> mRecentsMap = new ConcurrentHashMap<>();

    /**
     * Context instance.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of IStatusChange class.
     */
    @Mock
    IRecentsModel.IStatusChange mListener;

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * Represents the device id.
     */
    private String mDeviceId = "TestDeviceId";


    /**
     * Represents the device id.
     */
    private String mDeviceName = "TestDeviceName";

    /**
     * Represents the device id.
     */
    private String mPrivateMethod = "updateRecentsList";

    /**
     * Instance of PhoneServiceInterface
     */
    @Mock
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of IDeviceDetailsModel class.
     */
    @Mock
    private IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * Instance of DeviceServiceInterface
     */
    @Mock
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Represents the PhoneService.
     */
    private String mService = "mPhoneServiceInterface";

    /**
     * Represents the Device manager Service.
     */
    private String mDeviceService = "mDeviceServiceInterface";

    /**
     * Represents the profileMap.
     */
    private HashMap<Integer,Integer> profileMap;

    /**
     * Represent recent list.
     */
    private List<RecentData> mRecentsList=new ArrayList<>();

    /**
     * Hashmap for storing recents list.
     */
    @Mock
    private ConcurrentHashMap<String, List<RecentData>> mRecentMap = new ConcurrentHashMap<>();


    /**
     * Instance of RecentData class.
     */
    private RecentData recentsData;

    @Mock
    ICallDetailsModel mCallDetailsModel;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Field phoneService = mRecentsModel.getClass().getDeclaredField(mService);
        phoneService.setAccessible(true);
        phoneService.set(mRecentsModel, mPhoneServiceInterface);
        Field deviceService = mRecentsModel.getClass().getDeclaredField(mDeviceService);
        deviceService.setAccessible(true);
        deviceService.set(mRecentsModel, mDeviceServiceInterface);
        Field privateField = mRecentsModel.getClass().getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mRecentsModel, mListener);
        mFavoriteContactData= new FavoriteContactData();
        recentsData = new RecentData();
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("1");
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_HFP_PROFILE, true);
        profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,BluetoothProfile.STATE_DISCONNECTED);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,BluetoothProfile.STATE_DISCONNECTED);
        mDeviceData.setProfileMap(profileMap);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = RecentsModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mRecentsModel);
    }

    /**
     * @breif Test method getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        mRecentsModel.getInstance(mContext);
    }

    /**
     * @brief Test function to test GetInstance.
     */
    @Test
    public void test_getInstance_null() throws Exception {
        mRecentsModel.getInstance(null);
    }

    /**
     * @brief Method used for testing connection status of the device when device list is null.
     */
    @Test
    public void test_getConnectionStatus_deviceListNull() {
        when(mDeviceServiceInterface.getConnectedDeviceList(
                PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(null);
        assertEquals(BluetoothProfile.STATE_DISCONNECTED, mRecentsModel.getActiveDeviceConnectionStatus());
    }

    /**
     * @brief Method used for testing connection status of the device.
     * @throws NoSuchFieldException: Exception occurs when no field is there.
     * @throws IllegalAccessException: Exception occurs on illegal access.
     * @throws RemoteException: Exception for RemoteException.
     */
    @Test
    public void test_getConnectionStatus_deviceListValue() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        List<DeviceData> list = new ArrayList<>();
        profileMap.put(DeviceConstants.PROFILE_HFP,BluetoothProfile.STATE_CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_PBAP,BluetoothProfile.STATE_CONNECTED);
        mDeviceData.setProfileMap(profileMap);
        list.add(mDeviceData);
        Map<String, DeviceData> mPairedDeviceListMap = new HashMap<>();
        mPairedDeviceListMap.put(mDeviceId, mDeviceData);
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn(mDeviceId);
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(mPairedDeviceListMap);
        when(mDeviceServiceInterface.getConnectedDeviceList(DeviceConstants.
                PROFILE_HFP)).thenReturn(list);
        assertEquals(BluetoothProfile.STATE_CONNECTED, mRecentsModel.getActiveDeviceConnectionStatus());
    }

    /**
     * @breif Test method to  test getActivePhoneConnectionStatus.
     */
    @Test
    public void test_getActivePhoneConnectionStatus_listNull() {
        int result = mRecentsModel.getActivePhoneConnectionStatus("Id");
        Assert.assertEquals(BluetoothProfile.STATE_DISCONNECTED, result);
    }

    /**
     * @breif Test method to  test getActivePhoneConnectionStatus.
     */
    @Test
    public void test_getActivePhoneConnectionStatusNull() {
        int result = mRecentsModel.getActivePhoneConnectionStatus(null);
        Assert.assertEquals(BluetoothProfile.STATE_DISCONNECTED, result);
    }

    /**
     * @breif Test method to  test getActivePhoneConnectionStatus.
     * @throws NoSuchFieldException: Exception occurs when no field is there. :
     */
    @Test
    public void test_getActivePhoneConnectionStatusConneted() throws NoSuchFieldException, IllegalAccessException {
        Field deviceDetailsModel = mRecentsModel.getClass().getDeclaredField("mDeviceDetailsModel");
        deviceDetailsModel.setAccessible(true);
        deviceDetailsModel.set(mRecentsModel, mDeviceDetailsModel);
        profileMap.put(DeviceConstants.PROFILE_PBAP,BluetoothProfile.STATE_CONNECTED);
        mDeviceData.setProfileMap(profileMap);
        when(mDeviceDetailsModel.getDeviceDataFromDeviceId(mDeviceId)).thenReturn(mDeviceData);
        int result = mRecentsModel.getActivePhoneConnectionStatus(mDeviceId);
        Assert.assertEquals(BluetoothProfile.STATE_CONNECTED, result);
    }

    /**
     * @brief Method used for testing recents list as null.
     * @throws NoSuchFieldException: Exception occurs when no field is there.
     * @throws IllegalAccessException: Exception occurs on illegal access.
     */
    @Test
    public void test_getRecentsListCount_listNull() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mRecentsModel.getClass().getDeclaredField("mRecentsMap");
        privateField.setAccessible(true);
        privateField.set(mRecentsModel, null);
    }

    /**
     * @brief Method used for testing recents list count.
     * @throws NoSuchFieldException: Exception occurs when no field is there.
     * @throws IllegalAccessException: Exception occurs on illegal access.
     */
    @Test
    public void test_getRecentsListCount_listValue() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mRecentsModel.getClass().getDeclaredField("mRecentsMap");
        privateField.setAccessible(true);
        recentsData.setRecentCallType(String.valueOf(CallLog.Calls.INCOMING_TYPE));
        recentsData.setRecentContactName("TestName");
        mRecentsList.add(recentsData);
        mRecentMap.put(mDeviceId,mRecentsList);
        assertNotNull(mRecentMap);
        privateField.set(mRecentsModel, mRecentMap);
        assertEquals(PhoneHmiConstants.CALL_COUNT_SINGLE, mRecentsList.size());
    }

    /**
     * @brief Method used for testing recents list count.
     */
    @Test
    public void test_getRecentsListCountAfterPhoneChanged_listValue() {
        mRecentsModel.getRecentsListCountAfterPhoneChanged(mDeviceId);
    }

    /**
     * @brief Method invoked for testing connection status as connected.
     */
    @Test
    public void test_onConnectionStatusChanged_connected() {
        //mDeviceData.setDeviceID(mDeviceId);
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP, true);
        profileMap=new HashMap<>();
        profileMap.put(DeviceConstants.PROFILE_HFP,BluetoothProfile.STATE_CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_PBAP,BluetoothProfile.STATE_CONNECTED);
        mDeviceData.setProfileMap(profileMap);
        mRecentsModel.onDeviceDataStatusChanged(mDeviceData);

    }

    /**
     * @brief Method invoked for testing connection status as disconnected.
     */
    @Test
    public void test_onConnectionStatusChanged_disconnected() {
        mRecentsModel.onDeviceDataStatusChanged(mDeviceData);
    }
    /**
     * @brief Method invoked for test onActivePhoneChangeInDisconnection
     */
    @Test
    public void test_onActivePhoneChangeInDisconnection() {
        mRecentsModel.onActivePhoneChangeInDisconnection(mDeviceId);
    }
    /**
     * @brief Method invoked for testing profile as HFP..
     */
    @Test
    public void test_onConnectionStatusChanged_profileHfp() {
        profileMap.put(DeviceConstants.PROFILE_HFP,BluetoothProfile.STATE_CONNECTED);
        profileMap.put(DeviceConstants.PROFILE_PBAP,BluetoothProfile.STATE_CONNECTED);
        mDeviceData.setProfileMap(profileMap);
        mRecentsModel.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Method to test the connection status and download data with value.
     * @throws NoSuchMethodException: Reperesents NoSuchMethodException.
     * @throws InvocationTargetException: Reperesents InvocationTargetException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws RemoteException: Represents RemoteException.
     */
    @Test
    public void test_updateRecentsList_withNullValue() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException,
            RemoteException {
        Method m = mRecentsModel.getClass().getDeclaredMethod("updateRecentsList", String.class);
        m.setAccessible(true);
        String deviceId = null;
        m.invoke(mRecentsModel, deviceId);
    }

    /**
     * @brief Method to test the connection status and download data with value as null.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws RemoteException: Represents RemoteException.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     */
    @Test
    public void test_updateRecentsList_withValue() throws NoSuchFieldException,
            IllegalAccessException, RemoteException, NoSuchMethodException,
            InvocationTargetException {
        Field field = mRecentsModel.getClass().getDeclaredField("mDeviceDetailsModel");
        field.setAccessible(true);
        IDeviceDetailsModel mDeviceDetailsModel = mock(IDeviceDetailsModel.class);
        field.set(mRecentsModel, mDeviceDetailsModel);
        DeviceData deviceData = new DeviceData();
        when(mDeviceDetailsModel.getDeviceDataFromDeviceId("AAA")).thenReturn(deviceData);
        HashMap<Integer, Integer> value = new HashMap<>();
        deviceData.setProfileMap(value);
        value.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 2);
        Method m = mRecentsModel.getClass().getDeclaredMethod("updateRecentsList", String.class);
        m.setAccessible(true);
        m.invoke(mRecentsModel, "AAA");
    }

    /**
     * @brief Test Method used for fetching the single recent entry detail based on index.
     */
    @Test
    public void test_getRecentData() {
        int index=1;
        int contact_count=2;
        mRecentsModel.getRecentData(index,mDeviceId);
        when(mPhoneServiceInterface.getContactsListCount(mDeviceId)).thenReturn(contact_count);

    }

    /**
     * @brief Test Method used for notifying recents status changes.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     */
    @Test
    public void test_notifyRecentsListChanged() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        int recentListSize = 1;
        mRecentsModel.notifyRecentsListChanged(mDeviceId, recentListSize);
        Method method = mRecentsModel.getClass().getDeclaredMethod("fetchRecentsList", String.class);
        method.setAccessible(true);
        method.invoke(mRecentsModel,mDeviceId);
    }

    /**
     * @brief Test method will be invoked when active phone change is received
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_onActivePhoneChanged() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mRecentsModel.getClass().getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mRecentsModel, mListener);
        mRecentsModel.onActivePhoneChanged(mDeviceId);
        verify(mListener,atLeastOnce()).onActivePhoneChanged(mDeviceId);
    }
    @Test
    public void test_onActivePhoneChangedElse() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mRecentsModel.getClass().getDeclaredField("mIStatusChangeListener");
        privateField.setAccessible(true);
        privateField.set(mRecentsModel, null);
        mRecentsModel.onActivePhoneChanged(mDeviceId);
    }

    /**
     * @brief Test function used to remove listener of CallbackManager.
     */
    @Test
    public void test_removeListener() {
        mRecentsModel.removeListener();
    }

    /**
     * @brief Test Method used to set call status change listener object.
     */
    @Test
    public void test_setStatusChangeListener() {
        mRecentsModel.setStatusChangeListener(mListener);
    }

    /**
     * @brief Method to check recents list fetching when count is less than maximum count.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_fetchRecentsList_recentsCountLessThanMaxCount() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int recentsCount = 50;
        Method method = mRecentsModel.getClass()
                .getDeclaredMethod("fetchRecentsList", String.class);
        method.setAccessible(true);
        method.invoke(mRecentsModel, mDeviceId);
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        when(mPhoneServiceInterface.getRecentsListCount(mDeviceId)).thenReturn(recentsCount);
    }

    /**
     * @brief Method to check recents list fetching when count reaches the maximum count.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws InvocationTargetException: Represents InvocationTargetException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_fetchRecentsList_recentsMaxCount() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int recentsCount = 200;
        Method method = mRecentsModel.getClass()
                .getDeclaredMethod("fetchRecentsList", String.class);
        method.setAccessible(true);
        method.invoke(mRecentsModel, mDeviceId);
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        when(mPhoneServiceInterface.getRecentsListCount(mDeviceId)).thenReturn(recentsCount);
    }

    /**
     * @brief Method to check remove favorite contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_removeFavoriteContact() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mRecentsModel.getClass()
                .getDeclaredMethod("removeFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        mRecentsModel.removeFavoriteContact(mFavoriteContactData);
        verify(mPhoneServiceInterface, atLeastOnce()).removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to check remove favorite contact data with device id null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_removeFavoriteContact_deviceId_null() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        Class[] arguments = new Class[2];
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ZERO] = int.class;
        arguments[PhoneHmiConstants.DEFAULT_INDEX_ONE] = String.class;
        Method method = mRecentsModel.getClass()
                .getDeclaredMethod("removeFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        mRecentsModel.removeFavoriteContact(mFavoriteContactData);
        verify(mPhoneServiceInterface, atLeastOnce()).removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to check add favorite contact data is invoked at least once.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_addFavoriteContact() throws NoSuchMethodException, IllegalAccessException,
            NoSuchFieldException {
        Method method = mRecentsModel.getClass()
                .getDeclaredMethod("addFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        mRecentsModel.addFavoriteContact(mFavoriteContactData);
        when(mPhoneServiceInterface.addFavoriteContact(mFavoriteContactData)).thenReturn(true);
        verify(mPhoneServiceInterface, atLeastOnce()).addFavoriteContact(mFavoriteContactData);
        assertEquals(true, mPhoneServiceInterface.addFavoriteContact(mFavoriteContactData));
    }

    /**
     * @brief Method to check add favorite contact data with FavoriteContactData parameter null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_addFavoriteContact_favoriteContactData_null() throws NoSuchMethodException,
            IllegalAccessException,
            NoSuchFieldException {
        Method method = mRecentsModel.getClass()
                .getDeclaredMethod("addFavoriteContact", FavoriteContactData.class);
        method.setAccessible(true);
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        mRecentsModel.addFavoriteContact(null);
        when(mPhoneServiceInterface.addFavoriteContact(mFavoriteContactData)).thenReturn(true);
        verify(mPhoneServiceInterface, atLeastOnce()).addFavoriteContact(null);
        assertEquals(false, mPhoneServiceInterface.addFavoriteContact(null));
    }

    /**
     * @brief Method to check set contact data is invoked at least once.
     */
    @Test
    public void test_setRecentData() {
        int index = 1;
        mRecentsModel.setRecentData(index , recentsData, mDeviceId);
    }

    /**
     * @brief Method to check set contact data when contact data is null.
     */
    @Test
    public void test_setRecentData_contactData_null() {
        int index = 1;
        mRecentsModel.setRecentData(index , null, mDeviceId);
    }

    /**
     * @brief Method to check set Recent data when device id is null.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     */
    @Test
    public void test_setRecentData_deviceId_null() throws NoSuchFieldException {
        int index = 0;
        Field privateField = mRecentsModel.getClass().getDeclaredField("mRecentsMap");
        privateField.setAccessible(true);
        recentsData.setRecentCallType(String.valueOf(CallLog.Calls.INCOMING_TYPE));
        recentsData.setRecentContactName("TestName");
        mRecentsList.add(recentsData);
        mRecentMap.put(mDeviceId,mRecentsList);
        mRecentsModel.setRecentData(index , recentsData, "Device");
    }

    /**
     * @brief Method to check update contact data when recent details is empty.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_updateRecentData_recentDeatilsEmpty() throws NoSuchFieldException,
            IllegalAccessException {
        boolean isFavorite = false;
        Field privateField = mRecentsModel.getClass().getDeclaredField("mRecentsMap");
        privateField.setAccessible(true);
        privateField.set(mRecentsModel, mRecentMap);
        recentsData = new RecentData();
        recentsData.setRecentCallType(String.valueOf(CallLog.Calls.OUTGOING_TYPE));
        recentsData.setRecentContactName("melco_iphone");
        recentsData.setRecentContactNumber("9895723299");
        recentsData.setRecentCallType("2");
        ContactNumber contactNumber = new ContactNumber();
        List<ContactNumber> contactNumDetailsList = new ArrayList<>();
        contactNumDetailsList.add(contactNumber);
        recentsData.setContactNumDetails(contactNumDetailsList);
        mRecentsList.add(recentsData);
        mRecentMap.put(mDeviceId,mRecentsList);
        List<RecentData> list = new ArrayList<>();
        RecentData recentData = new RecentData();
        recentData.setRecentContactNumber("012345");
        mFavoriteContactData.setContactNumber("012345");
        mFavoriteContactData.setContactId(1);
        list.add(recentData);
        when(mRecentMap.get(mDeviceId)).thenReturn(list);
        mPhoneServiceInterface = mock(PhoneServiceInterface.class);
        int[] positionArray = new int[]{-1,-2,-3,-4,-5,-6};
        Field field = RecentsModel.class.getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        int[] value = new int[1];
        when(mPhoneServiceInterface.getRecentPositionList(anyInt())).thenReturn(value);
        mRecentsModel.updateRecentData(mFavoriteContactData , mDeviceId, isFavorite);
    }

    /**
     * @brief Method to check update contact data when recent details is not empty.
     * @throws NoSuchMethodException: Represents NoSuchMethodException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_updateRecentData_recentDeatilsNotEmpty() throws NoSuchFieldException,
            IllegalAccessException {
        boolean isFavorite = false;
        Field privateField = mRecentsModel.getClass().getDeclaredField("mRecentsMap");
        privateField.setAccessible(true);
        privateField.set(mRecentsModel, mRecentMap);
        recentsData = new RecentData();
        recentsData.setRecentCallType(String.valueOf(CallLog.Calls.OUTGOING_TYPE));
        recentsData.setRecentContactName("melco_iphone");
        ContactNumber contactNumber = new ContactNumber();
        List<ContactNumber> contactNumDetailsList = new ArrayList<>();
        contactNumDetailsList.add(contactNumber);
        recentsData.setContactNumDetails(contactNumDetailsList);
        mRecentsList.add(recentsData);
        mRecentMap.put(mDeviceId,mRecentsList);
        Field field = RecentsModel.class.getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        int[] value = new int[1];
        when(mPhoneServiceInterface.getRecentPositionList(anyInt())).thenReturn(value);
        mRecentsModel.updateRecentData(mFavoriteContactData , mDeviceId, isFavorite);
    }

    /**
     * @brief Method to check update Recent data when device id.
     */
    @Test
    public void test_updateRecentData() throws Exception{
        Field field = RecentsModel.class.getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        int[] value = new int[1];
        when(mPhoneServiceInterface.getRecentPositionList(anyInt())).thenReturn(value);
        mRecentsModel.updateRecentData(mFavoriteContactData,mDeviceId,false);
    }

    /**
     * @brief Method to check update Recent data when device id is null.
     */
    @Test
    public void test_updateRecentData_deviceId_null() throws Exception {
        boolean isFavorite = false;
        Field field = RecentsModel.class.getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, mPhoneServiceInterface);
        int[] value = new int[1];
        when(mPhoneServiceInterface.getRecentPositionList(anyInt())).thenReturn(value);
        mRecentsModel.updateRecentData(mFavoriteContactData , mDeviceId, isFavorite);
    }

    /**
     * @brief Test method invoked when PBAP connection status change is received
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_onPbapConnectionStatusChanged() throws IllegalAccessException, NoSuchFieldException {
        Field deviceDetailsModel=mRecentsModel.getClass().getDeclaredField("mDeviceDetailsModel");
        deviceDetailsModel.setAccessible(true);
        deviceDetailsModel.set(mRecentsModel, mDeviceDetailsModel);
        int pbapStatus = mRecentsModel.getActiveDeviceConnectionStatus();
        when(mDeviceDetailsModel.getDeviceConnectionStatus(mDeviceId)).thenReturn(mDeviceData);
        mRecentsModel.onPbapConnectionStatusChanged(mDeviceId, pbapStatus);
    }

    /**
     * @breif Test method to get & set last screen id.
     */
    @Test
    public void test_getLastViewedScreen() {
        int screenId = PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT;
        mRecentsModel.setLastViewedScreen(screenId);
        assertEquals(mRecentsModel.getLastViewedScreen(),
                PhoneHmiConstants.SCREEN_ID_RECENTS_BOOK_FRAGMENT);
    }

    /**
     * @breif Test method to test SetPersonalActStatusChangeListener.
     */
    @Test
    public void test_setPersonalActStatusChangeListener() throws Exception {
        mRecentsModel.setPersonalActStatusChangeListener( null);
    }

    /**
     * @breif Test method to test setMissedCallAlertAndDndListener.
     */
    @Test
    public void test_setMissedCallAlertAndDndListener() throws Exception {
        mRecentsModel.setMissedCallAlertAndDndListener(null);
    }

    /**
     * @breif Test method to test AddListener.
     */
    @Test
    public void test_addListener() throws Exception {
        mRecentsModel.addListener();
    }

    /**
     * @breif Test method to test GetActiveDeviceConnectionStatus .
     */
    @Test
    public void test_getActiveDeviceConnectionStatus() throws Exception {
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", new DeviceData(null, null, Arrays.<String>asList("String")));
        }});
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("getActivePhoneIdResponse");
        int result = mRecentsModel.getActiveDeviceConnectionStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Test method to test getRecentsDataDownloadStatus .
     */
    @Test
    public void test_getRecentsDataDownloadStatus() throws Exception {
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", new DeviceData(null, null, Arrays.<String>asList("String")));
        }});
        boolean result = mRecentsModel.getRecentsDataDownloadStatus(null);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_getRecentsDataDownloadStatuselse() throws Exception {
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, null);
        mRecentsModel.getRecentsDataDownloadStatus(mDeviceId);

    }

    /**
     * @breif Test method to test GetRecentsListCount.
     */
    @Test
    public void test_getRecentsListCount() throws Exception {
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(2);
        when(mPhoneServiceInterface.getRecentsListCount(anyString())).thenReturn(0);
        int result = mRecentsModel.getRecentsListCount("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Test method to test OnDeviceDataStatusChanged.
     */
    @Test
    public void test_onDeviceDataStatusChanged() throws Exception {
        mRecentsModel.onDeviceDataStatusChanged(new DeviceData(null, null, Arrays.<String>asList
                ("String")));
    }

    /**
     * @breif Test method to test OnSupportedProfileListChanged .
     */
    @Test
    public void test_onSupportedProfileListChanged() throws Exception {
        mRecentsModel.onSupportedProfileListChanged(new DeviceData(null, null, Arrays
                .<String>asList("String")));
    }

    /**
     * @breif Test method to test OnHfpConnectionStatusChanged .
     */
    @Test
    public void test_onHfpConnectionStatusChanged() throws Exception {
        when(mDeviceServiceInterface.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", new DeviceData(null, null, Arrays.<String>asList("String")));
        }});
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("getActivePhoneIdResponse");
        when(mPhoneServiceInterface.getRecentsListCount(anyString())).thenReturn(0);
        when(mDeviceDetailsModel.getDeviceConnectionStatus(anyString())).thenReturn(new DeviceData("deviceName", "deviceId", Arrays.<String>asList("String")));
        mRecentsModel.onHfpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @breif Test method to test OnA2dpConnectionStatusChanged.
     */
    @Test
    public void test_onA2dpConnectionStatusChanged() throws Exception {
        mRecentsModel.onA2dpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @breif Test method to test OnProjectionConnectionStatusChanged .
     */
    @Test
    public void test_onProjectionConnectionStatusChanged() throws Exception {
        mRecentsModel.onProjectionConnectionStatusChanged("deviceId", 0, 0);
    }

    /**
     * @breif Test method to test OnBtDeviceCapabilitiesChanged .
     */
    @Test
    public void test_onBtDeviceCapabilitiesChanged() throws Exception {
        mRecentsModel.onBtDeviceCapabilitiesChanged("deviceId");
    }

    /**
     * @breif Test method to test OnDeviceDeletion .
     */
    @Test
    public void test_onDeviceDeletion() throws Exception {
        mRecentsModel.onDeviceDeletion("deviceId",true,mDeviceData);
    }

    /**
     * @breif Test method to test rebindSuccessDeviceManager .
     */
    @Test
    public void test_rebindSuccessDeviceManager() throws Exception {
        mRecentsModel.rebindSuccessDeviceManager();
    }

    /**
     * @breif Test method to test CheckIsFavoriteContact.
     */
    @Test
    public void test_checkIsFavoriteContact() throws Exception {
        boolean result = mRecentsModel.checkIsFavoriteContact(0, 0, "deviceId");
        Assert.assertNotEquals(true, result);
    }

    /**
     * @breif Test method to test NotifyZeroRecentList.
     */
    @Test
    public void test_notifyZeroRecentList() throws Exception {
        mRecentsModel.notifyZeroRecentList("deviceId");
    }

    @Test
    public void test_notifyZeroRecentListElse() throws Exception {
        Field field = mRecentsModel.getClass().getDeclaredField("mIStatusChangeListener");
        field.setAccessible(true);
        field.set(mRecentsModel, null);
        mRecentsModel.notifyZeroRecentList("deviceId");
    }

    /**
     * @breif Test method to test OnBindSuccess.
     */
    @Test
    public void test_onBindSuccess() throws Exception {
        when(mDeviceServiceInterface.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", new DeviceData(null, null, Arrays.<String>asList("String")));
        }});
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("getActivePhoneIdResponse");
        when(mPhoneServiceInterface.getRecentsListCount(anyString())).thenReturn(0);

        mRecentsModel.onBindSuccess();
    }

    /**
     * @breif Test method to test onRebindSuccess.
     */
    @Test
    public void test_onRebindSuccess() throws Exception {
        when(mDeviceServiceInterface.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(new DeviceData(null, null, Arrays.<String>asList("String"))));
        when(mDeviceServiceInterface.getPairedDeviceList()).thenReturn(new HashMap<String,
                DeviceData>() {{
            put("String", new DeviceData(null, null, Arrays.<String>asList("String")));
        }});
        when(mDeviceServiceInterface.getActivePhoneId()).thenReturn("getActivePhoneIdResponse");
        when(mPhoneServiceInterface.getRecentsListCount(anyString())).thenReturn(0);
        mRecentsModel.onRebindSuccess();
    }

    /**
     * @breif Test method to test OnAudioGatewayStateChanged.
     */
    @Test
    public void test_onAudioGatewayStateChanged() throws Exception {
        mRecentsModel.onAudioGatewayStateChanged(new DeviceData(null, null, Arrays.<String>asList
                ("String")));
    }

    /**
     * @breif Test method to test SetActivePhoneOnCall.
     */
    @Test
    public void test_setActivePhoneOnCall() throws Exception {
        mRecentsModel.setActivePhoneOnCall("deviceId");
    }

    /**
     * @breif Test method to test GetEmergencyNumbers.
     */
    @Test
    public void test_getEmergencyNumbers() throws Exception {
        when(mPhoneServiceInterface.getEmergencyNumbers()).thenReturn(Arrays.<String>asList
                ("String"));

        List<String> result = mRecentsModel.getEmergencyNumbers();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @breif Test method to  test SetLastViewedScreen.
     */
    @Test
    public void test_setLastViewedScreen() throws Exception {
        mRecentsModel.setLastViewedScreen(0);
    }

    /**
     * @breif Test method to  test GetMarketArea.
     */
    @Test
    public void test_getMarketArea() throws Exception {
        when(mPhoneServiceInterface.getMarketArea()).thenReturn(0);
        int result = mRecentsModel.getMarketArea();
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_getMarketAreaElse() throws Exception {
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, null);
        mRecentsModel.getMarketArea();
    }
    @Test
    public void test_getMarketAreaElseElse() throws Exception {
        Field field = mRecentsModel.getClass().getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mRecentsModel, 2);
        mRecentsModel.getMarketArea();
    }

    /**
     * @breif Test method to  test OnPersonalAccountStatusChanged.
     */
    @Test
    public void test_onPersonalAccountStatusChanged() throws Exception {
        mRecentsModel.onPersonalAccountStatusChanged(0);
    }

    @Test
    public void test_onPersonalAccountStatusChangedIf() throws Exception {
        Field field = mRecentsModel.getClass().getDeclaredField("mPersonalActStatusChangeListener");
        field.setAccessible(true);
        field.set(mRecentsModel, mPersonalActStatusChangeListener);
        mRecentsModel.onPersonalAccountStatusChanged(2);
    }

    /**
     * @breif Test method to  test notifyDndStatusChanged.
     */
    @Test
    public void test_notifyDndStatusChanged() throws Exception {
        mRecentsModel.notifyDndStatusChanged(true,"0");
    }

    /**
     * @breif Test method to  test notifyMissedCallCounterChanged.
     */
    @Test
    public void test_notifyMissedCallCounterChanged() throws Exception {
        mRecentsModel.notifyMissedCallCounterChanged(1,"0");
    }


    /**
     * @breif Test method to  test setRecentListType.
     */
    @Test
    public void test_setRecentListType() throws Exception {
        mRecentsModel.setRecentListType(1);
    }

    /**
     * @breif Test method to  test getRecentListType.
     */
    @Test
    public void test_getRecentListType() throws Exception {
        mRecentsModel.getRecentListType();
    }

    /**
     * @breif Test method to test getRecentMissedCallData .
     */
    @Test
    public void test_getRecentMissedCallData() throws Exception {
        RecentData result = mRecentsModel.getRecentMissedCallData(0, mDeviceId);
        Assert.assertNotEquals(new RecentData(), result);
    }

    /**
     * @breif Test method to test getRecentIncomingCallData .
     */
    @Test
    public void test_getRecentIncomingCallData() throws Exception {
        RecentData result = mRecentsModel.getRecentIncomingCallData(0, mDeviceId);
        Assert.assertNotEquals(new RecentData(), result);
    }

    /**
     * @breif Test method to test getRecentOutgoingCallData .
     */
    @Test
    public void test_getRecentOutgoingCallData() throws Exception {
        RecentData result = mRecentsModel.getRecentOutgoingCallData(0, mDeviceId);
        Assert.assertNotEquals(new RecentData(), result);
    }

    /**
     * @brief Test Method used to on avrcp connection status changed.
     */
    @Test
    public void test_onAvrcpConnectionStatusChanged() {
        mRecentsModel.onAvrcpConnectionStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test Method used to notify tbm call state changed.
     */
    @Test
    public void test_notifyTbmCallStateChanged() {
        mRecentsModel.notifyTbmCallStateChanged(0);
    }

    /**
     * @brief Test Method used to set active phone on missed call.
     */
    @Test
    public void test_setActivePhoneOnMissedCall() {
        mRecentsModel.setActivePhoneOnMissedCall(mDeviceId);
    }
    @Test
    public void test_setActivePhoneOnMissedCallElse() {
        mRecentsModel.setActivePhoneOnMissedCall(null);
    }

    /**
     * @brief Test Method used to set notifyMarketTypeChanged.
     */
    @Test
    public void test_notifyMarketTypeChanged() {
        mRecentsModel.notifyMarketTypeChanged(1);
    }


    /**
     * @brief Test Method used to set setCurrentHmiScreen.
     */
    @Test
    public void test_setCurrentHmiScreen() {
        mRecentsModel.setCurrentHmiScreen(0);
    }


    @Test
    public void test_setCurrentHmiScreenElse() throws Exception{
        Field field = mRecentsModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mRecentsModel, null);
        mRecentsModel.setCurrentHmiScreen(0);
    }

    /**
     * @brief Test Method used to set getCurrentHmiScreen.
     */
    @Test
    public void test_getCurrentHmiScreen() {
        mRecentsModel.getCurrentHmiScreen();
    }

    /**
     * @brief Test Method used to set getRecentsHashMapCount.
     */
    @Test
    public void test_getRecentsHashMapCount() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = mRecentsModel.getClass().getDeclaredMethod("getRecentsHashMapCount",
                String.class);
        method.setAccessible(true);
        method.invoke(mRecentsModel, mDeviceId);
    }

    /**
     * @brief Test Method used to getRecentsHashMapMissedCallCount
     */
    @Test
    public void test_getRecentsHashMapMissedCallCount() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = mRecentsModel.getClass().getDeclaredMethod("getRecentsHashMapMissedCallCount",
                String.class);
        method.setAccessible(true);
        method.invoke(mRecentsModel, mDeviceId);
    }
    @Test
    public void test_getRecentsHashMapMissedCallCountElse() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, Exception{
        Method method = mRecentsModel.getClass().getDeclaredMethod("getRecentsHashMapMissedCallCount",
                String.class);
        method.setAccessible(true);
        Field field = mRecentsModel.getClass().getDeclaredField("mRecentsMissedMap");
        field.setAccessible(true);
        field.set(mRecentsModel, null);
        String deviceId = null;
        method.invoke(mRecentsModel, deviceId);
    }

    /**
     * @brief Test Method used to getRecentsHashMapIncomingCallCount
     */
    @Test
    public void test_getRecentsHashMapIncomingCallCount() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = mRecentsModel.getClass().getDeclaredMethod("getRecentsHashMapIncomingCallCount",
                String.class);
        method.setAccessible(true);
        method.invoke(mRecentsModel, mDeviceId);
    }

    /**
     * @brief Test Method used to getRecentsHashMapOutgoingCallCount
     */
    @Test
    public void test_getRecentsHashMapOutgoingCallCount() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = mRecentsModel.getClass().getDeclaredMethod("getRecentsHashMapOutgoingCallCount",
                String.class);
        method.setAccessible(true);
        method.invoke(mRecentsModel, mDeviceId);
    }

    /**
     * @brief Private method to create innerclass object for FetchRecentsTask
     */

    private Object recentBookModel_InnerClass(String innerclass) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel$"+innerclass);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(RecentsModel.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mRecentsModel);

    }

    /**
     * @brief Test method used to test doInBackground() in innerclass FetchRecentsTask.
     */
    @Test
    public void test_fetchRecentsTask_doInBackground() throws Exception {
        Object fetchRecentsTask = recentBookModel_InnerClass("FetchRecentsTask");
        Method mMethod = fetchRecentsTask.getClass().getDeclaredMethod("doInBackground", String[].class);
        mMethod.setAccessible(true);
        mMethod.invoke(fetchRecentsTask,new String[]{"ff","ff"});
    }

    /**
     * @brief Test method used to test onPostExecute() in innerclass FetchRecentsTask.
     */
    @Test
    public void test_fetchRecentsTask_onPostExecute() throws Exception {
        String deviceID="AA:BB:CC:DD";
        Object fetchRecentsTask = recentBookModel_InnerClass("FetchRecentsTask");
        Method mMethod = fetchRecentsTask.getClass().getDeclaredMethod("onPostExecute",Void.class);
        Void voidobject= PowerMockito.mock(Void.class);
        ConcurrentHashMap<String, List<RecentData>> recentMap = new ConcurrentHashMap<>();

        recentsData = new RecentData();
        recentsData.setRecentCallType(String.valueOf(CallLog.Calls.OUTGOING_TYPE));
        recentsData.setRecentContactName("melco_iphone");
        ContactNumber contactNumber = new ContactNumber();
        List<ContactNumber> contactNumDetailsList = new ArrayList<>();
        contactNumDetailsList.add(contactNumber);
        recentsData.setContactNumDetails(contactNumDetailsList);

        Field field = fetchRecentsTask.getClass().getDeclaredField("mRecentsList");
        field.setAccessible(true);
        field.set(fetchRecentsTask, mRecentsList);
        mRecentsList.add(recentsData);
        recentMap.put(mDeviceId,mRecentsList);
        Field fieldDeviceId = fetchRecentsTask.getClass().getDeclaredField(("mDeviceId"));
        fieldDeviceId.setAccessible(true);
        fieldDeviceId.set(fetchRecentsTask,deviceID);
        PowerMockito.mockStatic(PhoneUtilities.class);

        when(PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)).thenReturn(true);
        mMethod.invoke(fetchRecentsTask, voidobject);

    }

    /**
     * @brief Test method used to test NotifyEmergencyNumberChanged.
     */
    @Test
    public void test_notifyEmergencyNumberChanged() throws Exception {
        mRecentsModel.notifyEmergencyNumberChanged(Arrays.<String>asList("String"));
    }
}