/**
 * @file      RecentCallsManagerTest.java
 * @brief     Test class for RecentCallsManager class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.app.Application;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.provider.CallLog;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.IpcPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.apache.tools.ant.taskdefs.XSLTProcess;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertNotSame;
import static junit.framework.Assert.assertNull;
import static org.mockito.ArgumentMatchers.floatThat;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.anyVararg;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief This class used for testing the methods in RecentCallsManager class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({RecentCallsManager.class,ClassLoader.class,RecentsListObserver.class, PhoneServiceUtilities.class})
public class RecentCallsManagerTest {


    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing device id null.
     */
    private static final String mDeviceIdNull = null;

    /**
     * Variable used for storing device id null.
     */
    private static final RecentData mRecentDataNull = null;

    /**
     * Instance of RecentCallsManager
     */

    private RecentCallsManager mRecentCallsManager;

    /**
     * Instance of IDeviceManagerServiceStatus
     */
    @Mock
    private IDeviceManagerServiceStatus mIDeviceManagerServiceStatus;

    /**
     * HashMap used for storing device id and recents list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();

    /**
     * HashMap used for storing device id and recents outgoing list.
     */
    private ConcurrentHashMap<String, List<RecentData>> mRecentsOutgoingHashMap = new ConcurrentHashMap<>();

    /**
     * Map used for outgoing call end received status.
     */
    private HashMap<String, Boolean> mOutgoingCallEndReceivedMap = new HashMap<>();

    /**
     * Map used for incoming call end received status.
     */
    private HashMap<String, Boolean> mIncomingCallEndReceivedMap = new HashMap<>();


    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of  DeviceData
     */

    private DeviceData mDeviceData;

    /**
     * Instance of  RecentsListProviderManager
     */
    @Mock
    RecentsListProviderManager mRecentsListProviderManager;

    /**
     * Instance of  IDeviceManagerServiceStatus
     */
    @Mock
    IDeviceManagerServiceStatus mDeviceServiceStatus;

    /**
     * Device name for testing
     */
    private final String mDeviceName = "Melco Device";

    /**
     * Device address for testing
     */
    private final String mDeviceAddress = "00:11:22";

    /**
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;

    /**
     * Instance of List<RecentData>
     */

    private List<RecentData> mRecentDataList;

    /**
     * Instance of List<String>
     */

    private List<String> mUpdatingRecentsList = new ArrayList<>();

    /**
     * @brief Private Method used to initialize the data members in RecentCallManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{

        Field privateField=mRecentCallsManager.getClass().getDeclaredField(fieldName);

        privateField.setAccessible(true);
        privateField.set(mRecentCallsManager,value);

    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup() throws Exception{
        mContext = mock(Context.class);
        mIDeviceManagerServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Uri uri = CallLog.Calls.CONTENT_URI;
        PowerMockito.mockStatic(ClassLoader.class);
        RecentsListObserver recentsListObserver = mock(RecentsListObserver.class);
        PowerMockito.whenNew(RecentsListObserver.class).withAnyArguments().thenReturn(recentsListObserver);
        mRecentCallsManager = new RecentCallsManager(mContext, mIDeviceManagerServiceStatus);
        mDeviceData = new DeviceData();
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceAddress);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);
        when(mIDeviceManagerServiceStatus.getConnectedDeviceList(PhoneServiceConstants.PBAP_PROFILE)).thenReturn(deviceDataList);
        RecentData recentData = new RecentData();
        recentData.setRecentCallType("1");
        mRecentDataList = new ArrayList<>();
        recentData.setDeviceId(mDeviceAddress);
        mRecentDataList.add(recentData);
        mRecentsHashMap.put("deviceId", mRecentDataList);
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        mIncomingCallEndReceivedMap.put("deviceId", true);
        mOutgoingCallEndReceivedMap.put("deviceId", true);
        setPrivateField("mIncomingCallEndReceivedMap", mIncomingCallEndReceivedMap);
        setPrivateField("mOutgoingCallEndReceivedMap", mOutgoingCallEndReceivedMap);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        PowerMockito.when(PhoneServiceUtilities.isWlVariant(mContext)).thenReturn(true);
    }

    /**
     * @brief Test case for test onRecentsListChanged
     */
    @Test
    public void test_onRecentsListChanged(){

        mRecentCallsManager.onRecentsListChanged();
    }

    /**
     * @brief Test case for the deleteRecentsData
     */
    @Test
    public void test_deleteRecentsData() throws Exception {
        setPrivateField("mRecentsListProviderManager", mRecentsListProviderManager);
        mRecentCallsManager.deleteRecentsData("deviceId");
    }

    /**
     * @brief Test case for the updateRecentsList
     */
    @Test
    public void test_updateRecentsList() throws Exception {
        DeviceData data = new DeviceData();
        String deviceId = "AAA";
        data.setDeviceId(deviceId);
        List<RecentData> list1 = new ArrayList<>();
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        mRecentsHashMap.put(deviceId, list1);
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        setPrivateField("mDeviceServiceStatus", mDeviceServiceStatus);
        HashMap<String, Integer> mDownloadStateMap = new HashMap<>();
        List<DeviceData> list = new ArrayList<>();
        list.add(data);
        when(mDeviceServiceStatus.getConnectedDeviceList(
                PhoneServiceConstants.PBAP_PROFILE)).thenReturn(list);
        mDownloadStateMap.put(deviceId, 0xFA);
        setPrivateField("mDownloadStateMap", mDownloadStateMap);
        HashMap<String, Boolean> mContactsDownloadCompleteStatus = new HashMap<>();
        mContactsDownloadCompleteStatus.put(deviceId, true);
        setPrivateField("mContactsDownloadCompleteStatus", mContactsDownloadCompleteStatus);
        when(PhoneServiceUtilities.isWlVariant(mContext)).thenReturn(false);
        mRecentCallsManager.updateRecentsList();
    }

    /**
     * @brief Test case for the updateRecentsList with list null.
     */
    @Test
    public void test_updateRecentsList_withListnull() throws Exception {
        DeviceData data = new DeviceData();
        String deviceId = "AAA";
        data.setDeviceId(deviceId);
        List<RecentData> listNull = null;
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        setPrivateField("mDeviceServiceStatus", mDeviceServiceStatus);
        HashMap<String, Integer> mDownloadStateMap = new HashMap<>();
        List<DeviceData> list = new ArrayList<>();
        list.add(data);
        when(mDeviceServiceStatus.getConnectedDeviceList(
                PhoneServiceConstants.PBAP_PROFILE)).thenReturn(list);
        mDownloadStateMap.put(deviceId, 0xFA);
        setPrivateField("mDownloadStateMap", mDownloadStateMap);
        HashMap<String, Boolean> mContactsDownloadCompleteStatus = new HashMap<>();
        mContactsDownloadCompleteStatus.put(deviceId, true);
        setPrivateField("mContactsDownloadCompleteStatus", mContactsDownloadCompleteStatus);
        when(PhoneServiceUtilities.isWlVariant(mContext)).thenReturn(false);
        mRecentCallsManager.updateRecentsList();
    }

    /**
     * @brief Test case for the updateRecentsList with mDeviceServiceStatus null
     */
    @Test
    public void test_updateRecentsList_withDeviceServiceStatus() throws Exception {
        setPrivateField("mDeviceServiceStatus", null);
        mRecentCallsManager.updateRecentsList();
    }

    /**
     * @brief Test case for the updateRecentsList with mRecentsMissedHashMap not null
     */
    @Test
    public void test_updateRecentsList_withRecentsMissedHashMap() throws Exception {
        ConcurrentHashMap<String, List<RecentData>> mRecentsMissedHashMap = new ConcurrentHashMap<>();
        setPrivateField("mRecentsMissedHashMap", mRecentsMissedHashMap);
        setPrivateField("mRecentsIncomingHashMap", null);
        setPrivateField("mRecentsOutgoingHashMap", null);
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        List<RecentData> value = new ArrayList<>();
        mRecentsHashMap.put("mDeviceId", value);
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        mRecentCallsManager.updateRecentsList();
    }

    /**
     * @brief Test case for the updateRecentsList with mRecentsOutgoingHashMap not null
     */
    @Test
    public void test_updateRecentsList_withRecentsOutgoingHashMap() throws Exception {
        ConcurrentHashMap<String, List<RecentData>> mRecentsOutgoingHashMap = new ConcurrentHashMap<>();
        List<RecentData> list = null;
        setPrivateField("mRecentsMissedHashMap", null);
        setPrivateField("mRecentsIncomingHashMap", null);
        setPrivateField("mRecentsOutgoingHashMap", mRecentsOutgoingHashMap);
        mRecentCallsManager.updateRecentsList();
    }

    /**
     * @brief Test case for the updateRecentsList with all HashMap null
     */
    @Test
    public void test_updateRecentsList_withHashMapnull() throws Exception {
        setPrivateField("mRecentsMissedHashMap", null);
        setPrivateField("mRecentsIncomingHashMap", null);
        setPrivateField("mRecentsOutgoingHashMap", null);
        mRecentCallsManager.updateRecentsList();
    }

    /**
     * @brief Test case for the setContactCompletionStatus
     */
    @Test
    public void test_setContactCompletionStatus() throws Exception {
        mRecentCallsManager.setContactCompletionStatus("AA", true);
    }

    /**
     * @brief Test case for the setContactCompletionStatus with mContactsDownloadCompleteStatus null
     */
    @Test
    public void test_setContactCompletionStatus_withContactsDownloadCompleteStatus() throws Exception {
        HashMap<String, Boolean> mContactsDownloadCompleteStatus = new HashMap<>();
        mContactsDownloadCompleteStatus.put("AA", true);
        setPrivateField("mContactsDownloadCompleteStatus", mContactsDownloadCompleteStatus);
        mRecentCallsManager.setContactCompletionStatus("AA", true);
    }

    /**
     * @brief Test case for the getRecentsDownloadStatus
     */
    @Test
    public void test_getRecentsDownloadStatus() throws Exception {
        HashMap<String, Integer> mDownloadStateMap = new HashMap<>();
        mDownloadStateMap.put("AA", 1);
        setPrivateField("mDownloadStateMap", mDownloadStateMap);
        mRecentCallsManager.getRecentsDownloadStatus("AA");
    }

    /**
     * @brief Test case for getContactDetailsFromNumber
     */
    @Test
    public void test_getContactDetailsFromNumber() {
        PackageManager value = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(value);
        assertNotNull(mRecentCallsManager.getContactDetailsFromNumber("deviceId","9999999999"));

    }

    /**
     * @brief Test case for getRecentsListCount
     */
    @Test
    public void test_getRecentsListCount() {
        mRecentCallsManager.getRecentsListCount(mDeviceAddress);
        assertNotNull(mRecentCallsManager.getRecentsListCount("deviceId"));
    }

    /**
     * @brief Test case for getRecentTypeListCount with callType equals 1
     */
    @Test
    public void test_getRecentTypeListCount_callTypeOne() {
        mRecentCallsManager.getRecentsListCount(mDeviceAddress);
        assertNotNull(mRecentCallsManager.getRecentTypeListCount("deviceId",1));
    }

    /**
     * @brief Test case for getRecentTypeListCount with callType equals 2
     */
    @Test
    public void test_getRecentTypeListCount_callTypeTwo() {
        mRecentCallsManager.getRecentsListCount(mDeviceAddress);
        assertNotNull(mRecentCallsManager.getRecentTypeListCount("deviceId",2));
    }

    /**
     * @brief Test case for getRecentTypeListCount with callType equals 3
     */
    @Test
    public void test_getRecentTypeListCount_callTypeThree() {
        mRecentCallsManager.getRecentsListCount(mDeviceAddress);
        assertNotNull(mRecentCallsManager.getRecentTypeListCount("deviceId",3));
    }

    /**
     * @brief Test case for test getRecentsList
     */
    @Test
    public void test_getRecentsList() throws Exception {
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        List<RecentData> recentsList = new ArrayList<>(1);
        RecentData data = new RecentData();
        recentsList.add(data);
        mRecentsHashMap.put("deviceId", recentsList);
        setPrivateField("mRecentsHashMap",mRecentsHashMap);
        PackageManager value = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(value);
        mRecentCallsManager.getRecentsList("deviceId", 0, 1);
    }

    /**
     * @brief Test case for test getRecentsList with RecentsList null
     */
    @Test
    public void test_getRecentsList_withRecentsListnull() throws Exception {
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        List<RecentData> returnRecentsList = null;
        setPrivateField("mRecentsHashMap",mRecentsHashMap);
        PackageManager value = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(value);
        assertNotSame(returnRecentsList, mRecentCallsManager .getRecentsList("deviceId", 0, 1));
    }

    /**
     * @brief Test case for test getRecentListByType with callType equals 1
     */
    @Test
    public void test_getRecentListByType_callTypeOne() throws Exception {
        setPrivateField("mRecentsIncomingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsOutgoingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsMissedHashMap",mRecentsHashMap);
        assertEquals(mRecentDataList, mRecentCallsManager .getRecentListByType("deviceId", 0, 1,1));
    }

    /**
     * @brief Test case for test getRecentListByType with callType equals 2
     */
    @Test
    public void test_getRecentListByType_callTypeTwo() throws Exception {
        setPrivateField("mRecentsIncomingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsOutgoingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsMissedHashMap",mRecentsHashMap);
        assertEquals(mRecentDataList, mRecentCallsManager .getRecentListByType("deviceId", 0, 1,2));
    }

    /**
     * @brief Test case for test getRecentListByType with callType equals 3
     */
    @Test
    public void test_getRecentListByType_callTypeThree() throws Exception {
        setPrivateField("mRecentsIncomingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsOutgoingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsMissedHashMap",mRecentsHashMap);
        assertEquals(mRecentDataList, mRecentCallsManager .getRecentListByType("deviceId", 0, 1,3));
    }

    /**
     * @brief Test case for test getRecentListByType with deviceId null
     */
    @Test
    public void test_getRecentListByType_deviceIdnull() throws Exception {
        Assert.assertNotEquals(mRecentDataList, mRecentCallsManager .getRecentListByType(null, 0, 1,3));
    }

    /**
     * @brief Test case for test getRecentsList with device id: Null
     */
    @Test
    public void test_getRecentsList_null() {
        List<RecentData> recentLists = new ArrayList<>();
        PackageManager value = Mockito.mock(PackageManager.class);
        Mockito.when(mContext.getPackageManager()).thenReturn(value);
        recentLists = mRecentCallsManager .getRecentsList(null, 0, 5);
        assertNotNull(recentLists);
    }

    /**
     * @brief Test case for test notifyPbapProfileStatusChanged with connected state.
     */
    @Test
    public void test_notifyPbapProfileStatusChangedConnected(){
        mRecentCallsManager.notifyPbapProfileStatusChanged(mDeviceId, BluetoothProfile.STATE_CONNECTED);
    }

    /**
     * @brief Test case for test notifyPbapProfileStatusChanged with deviceId null
     */
    @Test
    public void test_notifyPbapProfileStatusChangedConnected_deviceIdnull(){
        mRecentCallsManager.notifyPbapProfileStatusChanged(mDeviceIdNull, BluetoothProfile.STATE_CONNECTED);
    }

    /**
     * @brief Test case for test notifyPbapProfileStatusChanged with profileStatus equals 1
     */
    @Test
    public void test_notifyPbapProfileStatusChangedConnected_profileStatusOne(){
        mRecentCallsManager.notifyPbapProfileStatusChanged(mDeviceId, 1);
    }

    /**
     * @brief Test case for test notifyPbapProfileStatusChanged with profileStatus equals 0
     */
    @Test
    public void test_notifyPbapProfileStatusChangedConnected_profileStatusZero() throws Exception{
        HashMap<String, Boolean> mContactsDownloadCompleteStatus = new HashMap<>();
        mContactsDownloadCompleteStatus.put(mDeviceId, true);
        setPrivateField("mContactsDownloadCompleteStatus", mContactsDownloadCompleteStatus);
        mRecentCallsManager.notifyPbapProfileStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test case for  removeRecentDataFromMap method.
     */
    @Test
    public void test_removeRecentDataFromMap() throws Exception {
        Field deviceId = mRecentCallsManager.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(mRecentCallsManager, "deviceId_1");

        RecentData recentData = new RecentData();
        mRecentDataList = new ArrayList<>();
        mRecentDataList.add(recentData);
        mRecentsHashMap.put("deviceId_1", mRecentDataList);
        setPrivateField("mRecentsIncomingHashMap", mRecentsHashMap);

        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("removeRecentDataFromMap", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentCallsManager, "deviceId");
    }

    /**
     * @brief Test case for  removeRecentDataFromMap method with deviceId null
     */
    @Test
    public void test_removeRecentDataFromMap_deviceIdnull() throws Exception {
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("removeRecentDataFromMap", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentCallsManager, mDeviceIdNull);
    }

    /**
     * @brief Test case for removeRecentDataFromMap method with RecentsOutgoingHashMap.
     */
    @Test
    public void test_removeRecentDataFromMap_withOutGoingList() throws Exception {
        Field deviceId = mRecentCallsManager.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(mRecentCallsManager, "deviceId_2");

        mRecentDataList = new ArrayList<>();
        mRecentDataList.add(new RecentData());
        mRecentsOutgoingHashMap.put("deviceId_2", mRecentDataList);
        setPrivateField("mRecentsOutgoingHashMap", mRecentsOutgoingHashMap);

        setPrivateField("mDeviceServiceStatus", null);

        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("removeRecentDataFromMap", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentCallsManager, "deviceId");
    }

    /**
     * @brief Test case for removeRecentDataFromMap method with RecentsOutgoingHashMap.
     */
    @Test
    public void test_removeRecentDataFromMap_withMissedList() throws Exception {
        Field deviceId = mRecentCallsManager.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(mRecentCallsManager, "deviceId");
        ConcurrentHashMap<String, List<RecentData>> mRecentsMissedHashMap = new ConcurrentHashMap<>();
        List<RecentData> mMissedList = new ArrayList<>();
        mRecentsMissedHashMap.put("deviceId", mMissedList);
        setPrivateField("mRecentsMissedHashMap", mRecentsMissedHashMap);

        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("removeRecentDataFromMap", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentCallsManager, "deviceId");
    }

    /**
     * @brief Test case for  removeRecentDataFromMap method with deviceId null
     */
    @Test
    public void test_removeRecentDataFromMap_withAllMapnull() throws Exception {
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("removeRecentDataFromMap", String.class);
        privateMethod.setAccessible(true);
        Field deviceId = mRecentCallsManager.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(mRecentCallsManager, "deviceId");
        privateMethod.invoke(mRecentCallsManager, "deviceId");
    }

    /**
     * @brief Test case for test getRecentData
     */
    @Test
    public void test_getRecentData() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentData", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentCallsManager, mDeviceId);
    }

    /**
     * @brief Test case for test getRecentData with recentCount greater than 0
     */
    @Test
    public void test_getRecentData_withRecentCount() throws Exception {
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentData", String.class);
        privateMethod.setAccessible(true);
        RecentsListProviderManager mRecentsListProviderManager = mock(RecentsListProviderManager.class);
        setPrivateField("mRecentsListProviderManager", mRecentsListProviderManager);
        when(mRecentsListProviderManager.getRecentsListCount(mDeviceId)).thenReturn(1);
        privateMethod.invoke(mRecentCallsManager, mDeviceId);
    }

    /**
     * @brief Test case for test getRecentData with mDeviceServiceStatus null
     */
    @Test
    public void test_getRecentData_withDeviceServiceStatusnull() throws Exception {
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentData", String.class);
        privateMethod.setAccessible(true);
        setPrivateField("mDeviceServiceStatus", null);
        privateMethod.invoke(mRecentCallsManager, mDeviceId);
    }

    /**
     * @brief Test case for test getRecentsHashMapCount
     */
    @Test
    public void test_getRecentsHashMapCount() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentsHashMapCount", String.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(0, privateMethod.invoke(mRecentCallsManager, mDeviceId));
    }

    /**
     * @brief Test case for test getRecentsHashMapCount with deviceId null
     */
    @Test
    public void test_getRecentsHashMapCount_deviceIdnull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentsHashMapCount", String.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(0, privateMethod.invoke(mRecentCallsManager, mDeviceIdNull));
    }

    /**
     * @brief Test case for test getRecentsTypeListCount with deviceId null
     */
    @Test
    public void test_getRecentsTypeListCount_deviceIdnull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {

        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentsTypeListCount", String.class, int.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(0, privateMethod.invoke(mRecentCallsManager, null, 1));
    }

    /**
     * @brief Test case for test getRecentsTypeListCount
     */
    @Test
    public void test_getRecentsTypeListCount() throws Exception {

        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentsTypeListCount", String.class, int.class);
        privateMethod.setAccessible(true);
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        List<RecentData> list = new ArrayList<>();
        mRecentsHashMap.put(mDeviceId, list);
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        Assert.assertEquals(0, privateMethod.invoke(mRecentCallsManager, mDeviceId, 4));
    }

    /**
     * @brief Test case for test getRecentPositionList
     */
    @Test
    public void test_getRecentPositionList() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        int[] positionArray = new int[]{};
        Method privateMethod = mRecentCallsManager.getClass()
                .getDeclaredMethod("getRecentPositionList", int.class);
        privateMethod.setAccessible(true);
        Assert.assertNotEquals(positionArray, privateMethod.invoke(mRecentCallsManager, 1));
    }

    /**
     * @brief Test case for test notifyPbapProfileStatusChanged with disconnected status.
     */
    @Test
    public void test_notifyPbapProfileStatusChangedDisconnected() {

        mRecentCallsManager.notifyPbapProfileStatusChanged(mDeviceId, BluetoothProfile.STATE_DISCONNECTED);
    }

    /**
     * @brief Test case for test NotifyDownloadStateChanged with downloadState equals 0xF8.
     */
    @Test
    public void test_notifyDownloadStateChanged() throws Exception {
        mRecentCallsManager.notifyDownloadStateChanged("AAAa", 0xF8);
    }

    /**
     * @brief Test case for test NotifyDownloadStateChanged with downloadState equals 0xFA.
     */
    @Test
    public void test_notifyDownloadStateChanged_downloadState() throws Exception {
        HashMap<String, Boolean> mContactsDownloadCompleteStatus = new HashMap<>();
        mContactsDownloadCompleteStatus.put("AAAa", true);
        setPrivateField("mContactsDownloadCompleteStatus", mContactsDownloadCompleteStatus);
        mRecentCallsManager.notifyDownloadStateChanged("AAAa", 0xFA);
    }

    /**
     * @brief Test case for test getLastRecentCallEntry
     */
    @Test
    public void test_getLastRecentCallEntry() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.isWlVariant(mContext)).thenReturn(true);
        Assert.assertNotNull(mRecentCallsManager.getLastRecentCallEntry("deviceId"));
    }

    /**
     * @brief Test case for test getLastRecentCallEntry with not wl variant
     */
    @Test
    public void test_getLastRecentCallEntry_withNotWl() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.isWlVariant(mContext)).thenReturn(false);
        Assert.assertNotNull(mRecentCallsManager.getLastRecentCallEntry("deviceId"));
    }

    /**
     * @brief Test case for test getLastRecentCallEntry with not wl variant and recentData null
     */
    @Test
    public void test_getLastRecentCallEntry_withNotWlRecentDatanull() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.isWlVariant(mContext)).thenReturn(false);
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        List<RecentData> recentsList = new ArrayList<>();
        RecentData data = null;
        recentsList.add(data);
        mRecentsHashMap.put("deviceId", recentsList);
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        Assert.assertNotNull(mRecentCallsManager.getLastRecentCallEntry("deviceId"));
    }

    /**
     * @brief Test case for test getLastRecentCallEntry with deviceId null
     */
    @Test
    public void test_getLastRecentCallEntry_deviceIdnull() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.isWlVariant(mContext)).thenReturn(false);
        Assert.assertNotEquals(null, mRecentCallsManager.getLastRecentCallEntry(mDeviceIdNull));
    }

    /**
     * @brief Test case for test getReccentDataOfLastEntry
     */
    @Test
    public void test_getReccentDataOfLastEntry() throws Exception {

        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.convertIntoIpcCallType(anyInt())).thenReturn(1);
        CallListItem callListItem=mock(CallListItem.class);
        PowerMockito.whenNew(CallListItem.class).withNoArguments().thenReturn(callListItem);

        Assert.assertNotEquals(null, mRecentCallsManager.getReccentDataOfLastEntry("deviceId"));
    }

    /**
     * @brief Test case for test getReccentDataOfLastEntry
     */
    @Test
    public void test_getReccentDataOfLastEntry_() throws Exception {
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>();
        List<RecentData> recentsList = new ArrayList<>();
        RecentData data = null;
        recentsList.add(data);
        mRecentsHashMap.put("deviceId", recentsList);
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        Assert.assertNotEquals(null, mRecentCallsManager.getReccentDataOfLastEntry("deviceId"));
    }

    /**
     * @brief Test case for test getReccentDataOfLastEntry with deviceId null
     */
    @Test
    public void test_getReccentDataOfLastEntry_deviceIdnull() throws Exception {

        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.convertIntoIpcCallType(anyInt())).thenReturn(1);
        CallListItem callListItem=mock(CallListItem.class);
        PowerMockito.whenNew(CallListItem.class).withNoArguments().thenReturn(callListItem);

        Assert.assertNotEquals(null, mRecentCallsManager.getReccentDataOfLastEntry(mDeviceIdNull));
    }

    /**
     * @brief Test case for test getLatestCallDetails with Null Parameter
     */
    @Test
    public void test_getLatestCallDetails_parameternull() throws Exception {

       Assert.assertEquals(0, mRecentCallsManager.getLatestCallDetails(null).size());
    }


    /**
     * @brief Test case for test getLatestCallDetails
     */
    @Test
    public void test_getLatestCallDetails_parameterNotnull() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.convertIntoIpcCallType(anyInt())).thenReturn(1);
        CallListItem callListItem = mock(CallListItem.class);
        PowerMockito.whenNew(CallListItem.class).withNoArguments().thenReturn(callListItem);
        Assert.assertNotNull(mRecentCallsManager.getLatestCallDetails("deviceId"));
    }

    /**
     * @brief Test case for test convertRecentDataToCallListItem with RecentData null.
     */
    @Test
    public void test_convertRecentDataToCallListItem() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.convertIntoIpcCallType(anyInt())).thenReturn(1);
        CallListItem callListItem = mock(CallListItem.class);
        PowerMockito.whenNew(CallListItem.class).withNoArguments().thenReturn(callListItem);
        Method method = mRecentCallsManager.getClass().getDeclaredMethod("convertRecentDataToCallListItem", RecentData.class);
        method.setAccessible(true);
        Assert.assertEquals(callListItem, method.invoke(mRecentCallsManager, mRecentDataNull));
    }

    /**
     * @brief Testcase for test getLatestCallDetailsFullLastList method
     */
    @Test
    public void test_getLatestCallDetailsFullLastList() throws Exception {
        Method privateMethod = mRecentCallsManager.getClass().getDeclaredMethod("getLatestCallDetailsFullLastList",String.class);
        privateMethod.setAccessible(true);
        Assert.assertNotEquals(null, privateMethod.invoke(mRecentCallsManager, mDeviceIdNull));
    }

    /**
     * @brief Testcase for test fetchLatestTenCallDetails method
     */
    @Test
    public void test_fetchLatestTenCallDetails() throws Exception {
        Method privateMethod = mRecentCallsManager.getClass().getDeclaredMethod("fetchLatestTenCallDetails", List.class);
        privateMethod.setAccessible(true);
        List<RecentData> recentsList = new ArrayList<>();
        RecentData data1 = new RecentData();
        data1.setRecentCallType("44");
        recentsList.add(data1);
        Assert.assertNotEquals(null, privateMethod.invoke(mRecentCallsManager, recentsList));
    }

    /**
     * @brief Testcase for test fetchLatestTenCallDetails method with list size > 10
     */
    @Test
    public void test_fetchLatestTenCallDetails_withListSize() throws Exception {
        Method privateMethod = mRecentCallsManager.getClass().getDeclaredMethod("fetchLatestTenCallDetails", List.class);
        privateMethod.setAccessible(true);
        List<RecentData> recentsList = new ArrayList<>(13);
        RecentData data1 = new RecentData();
       // data1.setRecentCallType("44");
        for (int i = 0; i< 13; i++) {
            data1.setRecentCallType("44");
            recentsList.add(data1);
            data1 = new RecentData();
        }
        Assert.assertNotEquals(null, privateMethod.invoke(mRecentCallsManager, recentsList));
    }

    /**
     * @brief Private method to create Object for  InnerClass of IpcPhoneServiceManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.recents.RecentCallsManager$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(RecentCallsManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mRecentCallsManager);
    }

    /**
     * @brief Testcase for test doInBackground method
     */
    @Test
    public void test_doInBackground() throws Exception {

        Object saveCallLogDataTask = createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("doInBackground",String[].class);
        privateMethod.setAccessible(true);
        setPrivateField("mRecentsListProviderManager", mRecentsListProviderManager);
        setPrivateField("mDeviceId", mDeviceId);
        String[] strAr1 = new String[] {mDeviceId};
        privateMethod.invoke(saveCallLogDataTask, (Object) strAr1);

    }

    /**
     * @brief Testcase for test onPostExecute method
     */
    @Test
    public void test_onPostExecute() throws Exception {
        setPrivateField("mRecentsIncomingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsOutgoingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsMissedHashMap",mRecentsHashMap);

        Object saveCallLogDataTask = createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("onPostExecute", Void.class);
        privateMethod.setAccessible(true);

        Field deviceId = saveCallLogDataTask.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(saveCallLogDataTask, "deviceId");
        Void aVoid = mock(Void.class);
        privateMethod.invoke(saveCallLogDataTask, aVoid);
    }

    /**
     * @brief Testcase for test onPostExecute method with mRecentsHashMap not contains deviceId
     */
    @Test
    public void test_onPostExecute_withRecentsHashMap() throws Exception {
        ConcurrentHashMap<String, List<RecentData>> mRecentsHashMap = new ConcurrentHashMap<>(1);
        List<RecentData> list = new ArrayList<>();
        mRecentsHashMap.put("mDeviceId", list);
        setPrivateField("mRecentsIncomingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsOutgoingHashMap",mRecentsHashMap);
        setPrivateField("mRecentsMissedHashMap",mRecentsHashMap);
        setPrivateField("mRecentsHashMap", mRecentsHashMap);
        setPrivateField("mDeviceServiceStatus", null);

        Object saveCallLogDataTask = createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("onPostExecute", Void.class);
        privateMethod.setAccessible(true);

        Field deviceId = saveCallLogDataTask.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(saveCallLogDataTask, "deviceId");
        Void aVoid = mock(Void.class);
        privateMethod.invoke(saveCallLogDataTask, aVoid);
    }

    /**
     * @brief Testcase for test clearRecentListByType method
     */
    @Test
    public void test_clearRecentListByType() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("clearRecentListByType");
        privateMethod.setAccessible(true);

        Field deviceId = saveCallLogDataTask.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(saveCallLogDataTask, "deviceId");

        privateMethod.invoke(saveCallLogDataTask);

    }

    /**
     * @brief Testcase for test addRecentListByType method
     */
    @Test
    public void test_addRecentListByType() throws Exception {
        mRecentsListProviderManager=mock(RecentsListProviderManager.class);
        setPrivateField("mRecentsListProviderManager",mRecentsListProviderManager);

        Object saveCallLogDataTask = createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("addRecentListByType");
        privateMethod.setAccessible(true);

        Field deviceId = saveCallLogDataTask.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(saveCallLogDataTask, "deviceId");

        privateMethod.invoke(saveCallLogDataTask);
    }

    /**
     * @brief Testcase for test addRecentListByType method with mRecentsListProviderManager null
     */
    @Test
    public void test_addRecentListByType_withRecentsListProviderManagernull() throws Exception {
        mRecentsListProviderManager=mock(RecentsListProviderManager.class);
        setPrivateField("mRecentsListProviderManager",null);

        Object saveCallLogDataTask = createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("addRecentListByType");
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask);
    }

    /**
     * @brief Testcase for test onCancelled method
     */
    @Test
    public void test_onCancelled() throws Exception {
        mRecentsListProviderManager=mock(RecentsListProviderManager.class);
        setPrivateField("mRecentsListProviderManager",mRecentsListProviderManager);

        Object saveCallLogDataTask = createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("onCancelled", Void.class);
        privateMethod.setAccessible(true);

        Field deviceId = saveCallLogDataTask.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(saveCallLogDataTask, "deviceId");
        Void aVoid = mock(Void.class);
        privateMethod.invoke(saveCallLogDataTask, aVoid);
    }

    /**
     * @brief Testcase for test notifyIpcManagerServiceRecentsListDownLoadCompleted method
     */
    @Test
    public void test_notifyIpcManagerServiceRecentsListDownLoadCompleted() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("SaveCallLogDataTask");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyIpcManagerServiceRecentsListDownLoadCompleted");
        privateMethod.setAccessible(true);

        HashMap<String, Boolean> mIncomingCallEndReceivedMap = new HashMap<>();
        HashMap<String, Boolean> mOutgoingCallEndReceivedMap = new HashMap<>();
        mIncomingCallEndReceivedMap.put("AA", true);
        mOutgoingCallEndReceivedMap.put("AA", true);

        Field deviceId = saveCallLogDataTask.getClass().getDeclaredField("mDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(saveCallLogDataTask, "AA");

        setPrivateField("mIncomingCallEndReceivedMap", mIncomingCallEndReceivedMap);
        setPrivateField("mOutgoingCallEndReceivedMap", mOutgoingCallEndReceivedMap);

        RecentsListProviderManager mRecentsListProviderManager = mock(RecentsListProviderManager.class);
        setPrivateField("mRecentsListProviderManager", mRecentsListProviderManager);
        when(mRecentsListProviderManager.getRecentsListCount("AA")).thenReturn(1);
        privateMethod.invoke(saveCallLogDataTask);
    }

}
