/**
 * @file        DeviceInfoDbHandlerTest.java
 * @brief       This class includes JUNIT
 *              testcase for DeviceInfoDb Handler and
 *              all its related methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.app.Application;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerData;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerDbEventHandler;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class includes JUNIT testcase for DeviceInfoDb Handler
 *         and all its related methods
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({BidiFormatter.class, LogUtility.class, DeviceInfoDbHandler.class})
public class DeviceInfoDbHandlerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of Cursor
     */
    @Mock
    Cursor mCursor;

    /**
     * Instance of DeviceData
     */
    DeviceData mDeviceData;

    /**
     * Instance of DeviceManagerDbEventHandler
     */
    DeviceManagerDbEventHandler mDeviceManagerDbEventHandler;

    /**
     * String constant for Profile id
     */
    private static final String CONST_PROFILE_ID = "Default";

    /**
     * String constant for device id
     */
    private String CONST_DEVICE_ID = "00:1A:05:0B";

    /**
     * String constant for device id - Blank
     */
    private String CONST_DEVICE_ID_BLANK = "";

    /**
     * String constant for device id - Blank
     */
    private String CONST_DEVICE_ID_NOT_ADDED = "00:RR:66:OO";


    /**
     * String constant for sInstance singleton
     */
    private String CONST_SINGLETON_INSTANCE_NAME = "sInstance";

    /**
     * DeviceInfoDbHandler instance
     */
    private DeviceInfoDbHandler mDeviceInfoDbHandler;

    @Mock
    private IDeviceListManagerListener mDeviceListManagerListener;

    /**
     * Mock object for SQLiteDatabase
     */
    @Mock
    private SQLiteDatabase mDatabase;

    /**
     * @brief Method to set value to private fields in {@link DeviceInfoDbHandler}
     */
    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mDeviceInfoDbHandler.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mDeviceInfoDbHandler, value);

    }

    /**
     * @brief This method will run to
     * initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mContext = mock(Context.class);
        mDatabase = mock(SQLiteDatabase.class);
        mCursor = mock(Cursor.class);
        BidiFormatter bidiFormatter = Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        suppress(constructor(DeviceInfoDbHandler.class));
        mDeviceInfoDbHandler = DeviceInfoDbHandler.getInstance(mContext, mDeviceListManagerListener);
        mDeviceManagerDbEventHandler = mock(DeviceManagerDbEventHandler.class);

        setPrivateField("sSqLiteDatabase", mDatabase);
        setPrivateField("mDeviceManagerDbEventHandler", mDeviceManagerDbEventHandler);

        when(mDatabase.rawQuery(anyString(), anyObject())).thenReturn(mCursor);

        when(mCursor.isAfterLast()).thenReturn(false, true);
        when(mCursor.getCount()).thenReturn(1);
        when(mCursor.moveToNext()).thenReturn(true, false);
        setPrivateField("mDeviceManagerDbEventHandler", mock(DeviceManagerDbEventHandler.class));
    }

    /**
     * @brief This method will run to reset singleton
     * instance and to close Db
     */
    @After
    public void tearDown() throws Exception {
        //mDatabase.close();
       resetSingleton(DeviceInfoDbHandler.class, CONST_SINGLETON_INSTANCE_NAME);
   }

    /**
     * @brief test case for onCreate Method
     */
    @Test
    public void test_onCreate() {
        mDeviceInfoDbHandler.onCreate(mDatabase);
    }

    /**
     * @brief test case for getDeviceIdFromUsbSerialNumberQuery Method
     */
    @Test
    public void test_getDeviceIdFromUsbSerialNumberQuery() throws Exception {
        String usbSerialNumber = "a12";
        Method method = mDeviceInfoDbHandler.getClass()
                .getDeclaredMethod("getDeviceIdFromUsbSerialNumberQuery",
                        String.class);
        method.setAccessible(true);
        method.invoke(mDeviceInfoDbHandler, usbSerialNumber);
        mDeviceInfoDbHandler.onCreate(mDatabase);
    }

    /**
     * @brief test case for updateFavoriteData Method
     */
    @Test
    public void test_updateFavoriteData() throws Exception {
        String userProfileId = "userProfileId";
        int favUniqueId = 21;
        String deviceId = "d2";
        Method method = mDeviceInfoDbHandler.getClass()
                .getDeclaredMethod("updateFavoriteData",
                        String.class, int.class, String.class);
        method.setAccessible(true);
        method.invoke(mDeviceInfoDbHandler, userProfileId, favUniqueId, deviceId);
        mDeviceInfoDbHandler.onCreate(mDatabase);
    }

    /**
     * @brief test case for onConfigure Method
     */
    @Test
    public void test_onConfigure() {
        mDeviceInfoDbHandler.onConfigure(mDatabase);
    }

    /**
     * @brief test case for onUpgrade Method
     */
    @Test
    public void test_onUpgrade() {
        mDeviceInfoDbHandler.onUpgrade(mDatabase, 1, 2);
    }

    /**
     * @brief test case for getSortedDeviceListQuery
     */
    @Test
    public void test_getSortedDeviceListQuery() {
        String actualQuery = "SELECT * FROM (SELECT * FROM (SELECT * FROM (SELECT   " +
                "s.device_id ,  s.last_active_state ,  s.last_active_time , s.bluetooth_address , " +
                "s.projection_capabilities , " +
                "f.id FROM table_settings  s LEFT JOIN table_favorites  f ON   " +
                "s.device_id=  f.device_id) ORDER BY last_active_time  DESC) " +
                "ORDER BY last_active_state  DESC) ORDER BY  CASE WHEN id IS  " +
                "NULL  THEN  1 ELSE  0   END  ,id";
        assertEquals(mDeviceInfoDbHandler.getSortedDeviceListQuery(),
                actualQuery);

    }

    /**
     * @brief test case for getFavoriteDeviceListQuery()
     */
    @Test
    public void test_getFavoriteDeviceListQuery() {
        String actualQuery = "SELECT device_id FROM table_favorites " +
                "where user_profile='Default' ";
        assertEquals(mDeviceInfoDbHandler
                .getFavoriteDeviceListQuery(CONST_PROFILE_ID), actualQuery);
    }

    /**
     * @brief test case for getHuNameQuery()
     */
    @Test
    public void test_getHuNameQuery() {
        String actualQuery = String.format("SELECT * FROM %s ",
                DeviceServiceConstants.TABLE_NAME_HU_NAME);
        assertEquals(mDeviceInfoDbHandler.getHuNameQuery(), actualQuery);
    }

    /**
     * @brief test case for getSettingsIdFromDeviceIdQuery()
     */
    @Test
    public void test_getSettingsIdFromDeviceIdQuery() {
        String actualQuery = "SELECT settings_id FROM " +
                "table_settings WHERE device_id='" + CONST_DEVICE_ID + "'";
        assertEquals(mDeviceInfoDbHandler
                .getSettingsIdFromDeviceIdQuery(CONST_DEVICE_ID), actualQuery);

    }

    /**
     * @brief test case for  checkUniqueIdFavoriteDbQuery()
     */
    @Test
    public void test_checkUniqueIdFavoriteDbQuery() {
        String actualQuery = "SELECT id FROM table_favorites " +
                "WHERE device_id='" +
                CONST_DEVICE_ID +
                "' AND user_profile='" +
                CONST_PROFILE_ID +
                "'";
        assertEquals(mDeviceInfoDbHandler
                .checkUniqueIdFavoriteDbQuery(CONST_DEVICE_ID, CONST_PROFILE_ID), actualQuery);
    }

    /**
     * @brief test case for getSupportedProfilesQuery()
     */
    @Test
    public void test_getSupportedProfilesQuery() {
        String actualQuery = "SELECT connection_profile " +
                "FROM table_supported_profiles " +
                "WHERE settings_id=";
        assertEquals(mDeviceInfoDbHandler.getSupportedProfilesQuery(), actualQuery);
    }

    /**
     * brief test case for addSettings
     */
    @Test
    public void test_addSettings(){

        when(mCursor.moveToNext()).thenReturn(true,false);
        mDeviceInfoDbHandler
                .addSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID,1,2);
        when(mCursor.getInt(anyInt())).thenReturn(2);
        when(mCursor.moveToNext()).thenReturn(true,false);
        int actualValue = mDeviceInfoDbHandler
                .getGlobalSettings(DeviceServiceConstants.USER_PROFILE_DEFAULT_ID,1);

        Assert.assertEquals(2,actualValue);

    }

    /**
     * @brief test case for getAllDeviceSettingsQuery()
     */
    @Test
    public void test_getAllDeviceSettingsQuery() {
        String actualQuery = "SELECT * FROM table_settings";
        assertEquals(mDeviceInfoDbHandler.getAllDeviceSettingsQuery(), actualQuery);
    }

    /**
     * @brief test case for checkDeviceIdInDbQuery()
     */
    @Test
    public void test_checkDeviceIdInDbQuery() {
        String actualQuery = "SELECT * FROM table_devices WHERE device_id = '" +
                CONST_DEVICE_ID +
                "'";
        assertEquals(mDeviceInfoDbHandler.checkDeviceIdInDbQuery(CONST_DEVICE_ID), actualQuery);

    }

    /**
     * @brief test case for checkDeviceFavoriteInDbQuery()
     */
    @Test
    public void test_checkDeviceFavoriteInDbQuery() {
        String actualQuery = "SELECT * FROM table_favorites WHERE device_id = '" +
                CONST_DEVICE_ID +
                "' AND user_profile = '" +
                CONST_PROFILE_ID +
                "'";
        assertEquals(mDeviceInfoDbHandler
                .checkDeviceFavoriteInDbQuery(CONST_DEVICE_ID, CONST_PROFILE_ID), actualQuery);
    }

    /**
     * @brief test case for getFavoriteConditions()
     */
    @Test
    public void test_getFavoriteConditions() {
        String actualCondition = "user_profile = ? AND device_id = ?";
        assertEquals(mDeviceInfoDbHandler.getFavoriteConditions()
                , actualCondition);
    }

    /**
     * @brief test case for getFavoriteUpdateConditions()
     */
    @Test
    public void test_getFavoriteUpdateConditions() {
        String actualCondition = "user_profile = ? AND id = ?";
        assertEquals(mDeviceInfoDbHandler.getFavoriteUpdateConditions(), actualCondition);
    }


    /**
     * @brief test case for getSortedDeviceList() with USB device
     */
    @Test
    public void test_getSortedDeviceList_withUSB() {

        DeviceInfoDbHandler deviceInfoDbHandler = mDeviceInfoDbHandler;


        String deviceIdIphone = "IphoneID";
        String deviceIdUsbDevice = "USB_DEVICE";
        ArrayList<String> deviceList = new ArrayList<>();
        deviceList.add(deviceIdIphone);
        deviceList.add(deviceIdUsbDevice);

        when(mCursor.moveToNext()).thenReturn(true, true, false);
        when(mCursor.getCount()).thenReturn(1);
        when(mCursor
                .getColumnIndex(DeviceServiceConstants.COLUMN_BLUETOOTH_DEVICE_ADDRESS)).thenReturn(1, 2);
        when(mCursor
                .getColumnIndex(DeviceServiceConstants.COLUMN_DEVICE_ID)).thenReturn(3, 4);
        when(mCursor.getString(2)).thenReturn(deviceIdIphone);
        when(mCursor.getString(1)).thenReturn(deviceIdUsbDevice);
        when(mCursor.getString(3)).thenReturn(deviceIdIphone);
        when(mCursor.getString(4)).thenReturn(deviceIdUsbDevice);

        Assert.assertEquals(deviceList,
                deviceInfoDbHandler.getSortedDeviceList());


    }

    /**
     * @brief test case for insertDeviceFavorite()
     */
    @Test
    public void test_insertDeviceFavorite() {

        DeviceInfoDbHandler deviceInfoDbHandler = mDeviceInfoDbHandler;
        deviceInfoDbHandler.removeDevice(CONST_DEVICE_ID);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
       // deviceData.setDeviceName("Test Device");
        deviceInfoDbHandler.addDevice(deviceData);
        assertEquals(true,
                deviceInfoDbHandler.insertDeviceFavorite(CONST_PROFILE_ID, CONST_DEVICE_ID));
    }

    /**
     * @brief test case for updateDeviceFavorite()
     */
    @Test
    public void test_updateDeviceFavorite() {


        when(mCursor.getCount()).thenReturn(1);
        when(mCursor
                .getColumnIndex(DeviceServiceConstants.COLUMN_UNIQUE_ID)).thenReturn(1);
        when(mCursor.getInt(1)).thenReturn(123);
        when(mCursor.isAfterLast()).thenReturn(false, true);
        assertEquals(123, mDeviceInfoDbHandler.getUniqueIdFromFavorite(CONST_DEVICE_ID, CONST_PROFILE_ID));
    }


    /**
     * @brief test case for addDevice()
     */
    @Test
    public void test_addDevice() {
        DeviceInfoDbHandler deviceInfoDbHandler = mDeviceInfoDbHandler;
        deviceInfoDbHandler.removeDevice(CONST_DEVICE_ID);
        assertNotNull(mDeviceInfoDbHandler.addDevice(new DeviceData()));
    }

    /**
     * @brief test case for getMaxIgnitionId()
     */
    @Test
    public void test_getMaxIgnitionId() {
        mDeviceInfoDbHandler.addDisconnectionCount(1, 1);
        mDeviceInfoDbHandler.addDisconnectionCount(2, 2);
        mDeviceInfoDbHandler.addDisconnectionCount(3, 3);
        when(mCursor.getInt(DeviceServiceConstants.ARRAY_INDEX_ZERO)).thenReturn(3);
        assertEquals(3, mDeviceInfoDbHandler.getMaxIgnitionId());
    }

    /**
     * @brief test case for getFavoriteList()
     */
    @Test
    public void test_getFavoriteList() {
        Application application = RuntimeEnvironment.application;
        DeviceInfoDbHandler deviceInfoDbHandler = mDeviceInfoDbHandler;
        deviceInfoDbHandler.removeDevice(CONST_DEVICE_ID);
        deviceInfoDbHandler.insertDeviceFavorite(CONST_PROFILE_ID, CONST_DEVICE_ID);
        assertNotNull(mDeviceInfoDbHandler.getFavoriteList(CONST_PROFILE_ID));

    }

    /**
     * @brief test case for removeDevice()
     */
    @Test
    public void test_removeDevice() {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
       // deviceData.setDeviceName("Test Device");
        mDeviceInfoDbHandler.addDevice(deviceData);
        mDeviceInfoDbHandler.removeDevice(CONST_DEVICE_ID);

    }

    /**
     * @brief test case for getProfileEnableStatus()
     */
    @Test
    public void test_getProfileEnableStatus() {
        when(mCursor.isAfterLast()).thenReturn(false, true);
        when(mCursor.getCount()).thenReturn(1);
        when(mCursor.getColumnIndex(DeviceServiceConstants
                .COLUMN_ENABLE_PROFILE_STATUS)).thenReturn(2);
        when(mCursor.getString(2)).thenReturn(" 0:false, 1:true, 2:false, 4:false, 5:false, 6:true, 7:false, 8:false ");

        Assert.assertNotNull(mDeviceInfoDbHandler.getProfileEnableStatus(CONST_DEVICE_ID));
    }

    /**
     * @brief test case for setProfileEnableStatus()
     */
    @Test
    public void test_setProfileEnableStatus() {
        HashMap<Integer, Boolean> profileEnableStatus = null;
        mDeviceInfoDbHandler.setProfileEnableStatus("deviceId", profileEnableStatus);
    }

    /**
     * @brief test case for getMapFromString
     */
    @Test
    public void test_getMapFromString() {
        Map<Integer, Boolean> actualMap = new HashMap<>();
        actualMap.put(DeviceConstants.PROFILE_HFP, true);
        actualMap.put(DeviceConstants.PROFILE_PBAP, true);
        actualMap.put(DeviceConstants.PROFILE_MAP, true);
        String actualMapString = actualMap.toString();
        Map<Integer, Boolean> receivedMap = DeviceInfoDbHandler.getMapFromString(actualMapString);
        assertEquals(actualMapString, receivedMap.toString());

    }

    /**
     * @brief test case for setLastActiveTime
     */
    @Test
    public void test_setLastActiveTime() {
        mDeviceInfoDbHandler.removeDevice(CONST_DEVICE_ID);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
       // deviceData.setDeviceName("Test Device");
        mDeviceInfoDbHandler.addDevice(deviceData);
        assertNotNull(mDeviceInfoDbHandler.setLastActiveTime(CONST_DEVICE_ID,
                1000));

    }

    /**
     * @brief test case for removeSupportedProfiles()
     */
    @Test
    public void test_removeSupportedProfiles() {
        List<Integer> supportedProfiles = new ArrayList<>();
        supportedProfiles.add(DeviceConstants.PROFILE_HFP);
        supportedProfiles.add(DeviceConstants.PROFILE_PBAP);
        supportedProfiles.add(DeviceConstants.PROFILE_MAP);
        mDeviceInfoDbHandler.setSupportedProfiles(CONST_DEVICE_ID,
                supportedProfiles);
        mDeviceInfoDbHandler.removeSupportedProfiles(CONST_DEVICE_ID);
    }


    /**
     * @brief test case for checkDeviceInFavorite()
     */
    @Test
    public void test_checkDeviceInFavorite() {
        mDeviceInfoDbHandler.insertDeviceFavorite(CONST_PROFILE_ID, CONST_DEVICE_ID);
        assertEquals(true,
                mDeviceInfoDbHandler.checkDeviceInFavorite(CONST_DEVICE_ID, CONST_PROFILE_ID));
    }

    /**
     * @brief test case for getAllDeviceSettings()
     */
    @Test
    public void test_getAllDeviceSettings() {
        when(mCursor.moveToNext()).thenReturn(true, false);
        when(mCursor.isAfterLast()).thenReturn(false, true);
        when(mCursor.getCount()).thenReturn(1);
        when(mCursor
                .getColumnIndex(anyString())).thenReturn(1);
        when(mCursor.getString(1)).thenReturn(CONST_DEVICE_ID);
        when(mCursor.getColumnIndex(DeviceServiceConstants
                .COLUMN_ENABLE_PROFILE_STATUS)).thenReturn(2);
        when(mCursor.getString(2)).thenReturn(" 0:false, 1:true, 2:false, 4:false, 5:false, 6:true, 7:false, 8:false ");
        mDeviceInfoDbHandler.getAllDeviceSettings();

    }

    /**
     * @brief test case for checkDeviceIdInDb()
     */
    @Test
    public void test_checkDeviceIdInDb() {
        assertEquals(true,
                mDeviceInfoDbHandler.checkDeviceIdInDb(CONST_DEVICE_ID));

    }


    /**
     * @brief test case for checkDeviceFavoriteInDb()
     */
    @Test
    public void test_checkDeviceFavoriteInDb() {
        mDeviceInfoDbHandler.insertDeviceFavorite(CONST_PROFILE_ID, CONST_DEVICE_ID);
        mDeviceInfoDbHandler.checkDeviceFavoriteInDb(CONST_DEVICE_ID, CONST_PROFILE_ID);
        assertEquals(true,
                mDeviceInfoDbHandler
                        .checkDeviceFavoriteInDb(CONST_DEVICE_ID, CONST_PROFILE_ID));
    }

    /**
     * @brief test case for getUniqueIdFromFavorite()
     */
    @Test
    public void test_getUniqueIdFromFavorite() {
        mDeviceInfoDbHandler.removeDevice(CONST_DEVICE_ID);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId(CONST_DEVICE_ID);
       // deviceData.setDeviceName("Test Device");
        mDeviceInfoDbHandler.addDevice(deviceData);
        mDeviceInfoDbHandler.insertDeviceFavorite(CONST_PROFILE_ID, CONST_DEVICE_ID);
        mDeviceInfoDbHandler.getUniqueIdFromFavorite(CONST_DEVICE_ID, CONST_PROFILE_ID);

    }

    /**
     * @brief test case for closeDb()
     */
    @Test
    public void test_closeDb() {
        mDeviceInfoDbHandler.closeDb();
    }


    /**
     * @brief Method to reset Singleton instance
     * @param className:  The SingleTon class name
     * @param fieldName: SingleTon field name
     */
    private void resetSingleton(Class className, String fieldName) {
        Field instance;
        try {
            instance = className.getDeclaredField(fieldName);
            instance.setAccessible(true);
            instance.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief test case for getMaxId()
     */
    @Test
    public void getMaxId() {
        mDeviceInfoDbHandler.getMaxIgnitionId();
    }

    /**
     * @brief test case for getDisconnectionCountFromDb()
     */
    @Test
    public void test_getDisconnectionCountFromDb() {
        Assert.assertNotNull(mDeviceInfoDbHandler.getDisconnectionCountFromDb());
    }

    /**
     * @brief test case for addLastPairingStatus()
     */
    @Test
    public void test_addLastPairingStatus() {
        when(mCursor.moveToNext()).thenReturn(true, false);
        when(mCursor.getColumnIndex(DeviceServiceConstants.COLUMN_PAIRING_STATUS)).thenReturn(1);
        Assert.assertEquals(mDeviceInfoDbHandler.addLastPairingStatus(CONST_DEVICE_ID,1),0);
    }
    /**
     * @brief test case for addLastPairingStatus()
     */
    @Test
    public void test_addLastPairingStatusHuName() throws Exception {
        when(mCursor.moveToNext()).thenReturn(false, false);
        when(mCursor.getColumnIndex(DeviceServiceConstants.COLUMN_PAIRING_STATUS)).thenReturn(1);
        Assert.assertEquals(mDeviceInfoDbHandler.addLastPairingStatus(CONST_DEVICE_ID,1),0);
    }

    /**
     * @brief test case for setHuName()
     */
    @Test
    public void test_setHuName() {
        when(mCursor.moveToNext()).thenReturn(true, false);
        when(mCursor.getColumnIndex(DeviceServiceConstants.COLUMN_HU_NAME)).thenReturn(1);
        when(mCursor.getString(1)).thenReturn("");
        mDeviceInfoDbHandler.setHuName("Uconnect-123456");
    }

    /**
     * @brief test case for setHuName()
     */
    @Test
    public void test_setHuName_nullHuName() {
        mDeviceInfoDbHandler.setHuName(null);
    }

    /**
     * @brief test case for setHuName()
     */
    @Test
    public void test_setHuName_nonEmptyNameExist() {
        when(mCursor.moveToNext()).thenReturn(true, false);
        when(mCursor.getColumnIndex(DeviceServiceConstants.COLUMN_HU_NAME)).thenReturn(1);
        when(mCursor.getString(1)).thenReturn("Uconnect-12345");
        mDeviceInfoDbHandler.setHuName("Uconnect-123456");
    }

    /**
     * @brief test case for setHuName()
     */
    @Test
    public void test_setHuName_nonEmptyNameExist_throws() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("sSqLiteDatabase", mock(SQLiteDatabase.class));
        mDeviceInfoDbHandler.setHuName("Uconnect-123456");
    }

    /**
     * @brief test case for getHuName()
     */
    @Test
    public void test_getHuName() {
        when(mCursor.moveToNext()).thenReturn(true, false);
        when(mCursor.getColumnIndex(DeviceServiceConstants.COLUMN_HU_NAME)).thenReturn(1);
        when(mCursor.getString(1)).thenReturn("Uconnect-123456");
        Assert.assertEquals(mDeviceInfoDbHandler.getHuName(),"Uconnect-123456");
    }

    /**
     * @brief test case for getHuName()
     */
    @Test
    public void test_getHuName_emptyCursor() {
        when(mCursor.isClosed()).thenReturn(true);
        Assert.assertEquals(mDeviceInfoDbHandler.getHuName(),"");
    }

    /**
     * @brief test case for deleteDeviceFavoriteData()
     */
    @Test
    public void test_deleteDeviceFavoriteData() {

        Assert.assertEquals(mDeviceInfoDbHandler.deleteDeviceFavoriteData(),true);
    }

    /**
     * @brief test case for updateProjectionCapabilities()
     */
    @Test
    public void test_updateProjectionCapabilities() throws Exception {
       mDeviceData=new DeviceData();
       mDeviceData.setDeviceId(CONST_DEVICE_ID);
       mDeviceData.setProjectionCapabilities("projection_capabilities");
       Assert.assertNotNull(mDeviceInfoDbHandler.updateProjectionCapabilities(mDeviceData));
    }

    /**
     * @brief test case for updateDeviceName()
     */
    @Test
    public void test_updateDeviceName() throws Exception {
        Assert.assertNotNull(mDeviceInfoDbHandler.updateDeviceName(mDeviceData));
    }

    /**
     * @brief test case for updateDeviceName()
     */
    @Test
    public void test_updateDeviceNameWithDeviceData() throws Exception {
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(CONST_DEVICE_ID);
        mDeviceData.setProjectionCapabilities("projection_capabilities");
       // mDeviceData.setDeviceName("Test");
        Assert.assertNotNull(mDeviceInfoDbHandler.updateDeviceName(mDeviceData));
    }

    /**
     * @brief test case for updateDisconnectionCount()
     */
    @Test
    public void test_updateDisconnectionCount() throws Exception {

        Assert.assertNotNull(mDeviceInfoDbHandler.updateDisconnectionCount(1,1));
    }

    /**
     * @brief test case for getDeviceIdFromUsbSerialNumber()
     */
    @Test
    public void test_getDeviceIdFromUsbSerialNumber() throws Exception {

        when(mCursor.isAfterLast()).thenReturn(false,true);
        when(mCursor.getCount()).thenReturn(1);
        when(mCursor
                .getColumnIndex(DeviceServiceConstants.COLUMN_DEVICE_ID)).thenReturn(1);
        when(mCursor.getString(1)).thenReturn(CONST_DEVICE_ID);
        Assert.assertEquals(mDeviceInfoDbHandler.getDeviceIdFromUsbSerialNumber("22:11"),CONST_DEVICE_ID);
    }

    /**
     * @brief test case for getAllDeviceListInDb()
     */
    @Test
    public void test_getAllDeviceListInDb() throws Exception {

        List<String> deviceList = new ArrayList<>();
        deviceList.add(CONST_DEVICE_ID);
        when(mCursor.moveToNext()).thenReturn(true,false);
        when(mCursor.getCount()).thenReturn(1);
        when(mCursor
                .getColumnIndex(DeviceServiceConstants.COLUMN_DEVICE_ID)).thenReturn(1);
        when(mCursor.getString(1)).thenReturn(CONST_DEVICE_ID);
        Assert.assertEquals(mDeviceInfoDbHandler.getAllDeviceListInDb(),deviceList);
    }

    /**
     * @brief test case for handleSetConnectionManagerDevId()
     */
    @Test
    public void test_handleSetConnectionManagerDevId() throws Exception {

       mDeviceInfoDbHandler.handleSetConnectionManagerDevId(CONST_DEVICE_ID,1);
    }

    /**
     * @brief test case for handleSetProfileEnableStatus()
     */
    @Test
    public void test_handleSetProfileEnableStatus() throws Exception {

        HashMap<Integer,Boolean> profileEnableList=new HashMap<>();
        profileEnableList.put(0,false);

        mDeviceInfoDbHandler.handleSetProfileEnableStatus(CONST_DEVICE_ID,profileEnableList);
    }

    /**
     * @brief test case for handleSetDndAutoReplyOption()
     */
    @Test
    public void test_handleSetDndAutoReplyOption() throws Exception {

        mDeviceInfoDbHandler.handleSetDndAutoReplyOption(CONST_DEVICE_ID,1);
    }

    /**
     * @brief test case for handleSetDndCustomAutoReplyMessage()
     */
    @Test
    public void test_handleSetDndCustomAutoReplyMessage() throws Exception {

        mDeviceInfoDbHandler.handleSetDndCustomAutoReplyMessage(CONST_DEVICE_ID,"Autoreply");
    }

    /**
     * @brief test case for handleSetDndAutoReplyMsgOption()
     */
    @Test
    public void test_handleSetDndAutoReplyMsgOption() throws Exception {

        mDeviceInfoDbHandler.handleSetDndAutoReplyMsgOption(CONST_DEVICE_ID,1);
    }

    /**
     * @brief test case for handleSetDndAutoReplyStatus()
     */
    @Test
    public void test_handleSetDndAutoReplyStatus() throws Exception {

        mDeviceInfoDbHandler.handleSetDndAutoReplyStatus(CONST_DEVICE_ID,true);
    }

    /**
     * @brief test case for handleSetSupportedProfiles()
     */
    @Test
    public void test_handleSetSupportedProfiles() throws Exception {

        List<Integer> list=new ArrayList<>();
        list.add(0);

        mDeviceInfoDbHandler.handleSetSupportedProfiles(CONST_DEVICE_ID,list);
    }

    /**
     * @brief test case for notifyDbHandler()
     */
    @Test
    public void test_notifyDbHandler() throws Exception {
        DeviceManagerData deviceManagerData=mock(DeviceManagerData.class);
        HashMap<String,DeviceManagerData> hashMap=new HashMap<>();
        hashMap.put("DB_HANDLER_SET_SUPPORTED_PROFILES",deviceManagerData);

        hashMap.put("DB_HANDLER_SET_DND_AUTO_REPLY_STATUS",deviceManagerData);
        hashMap.put("DB_HANDLER_SET_DND_AUTO_REPLY_MESSAGE_OPTION",deviceManagerData);
        hashMap.put("DB_HANDLER_SET_DND_CUSTOM_AUTO_REPLY_MESSAGE",deviceManagerData);
        hashMap.put("DB_HANDLER_SET_DND_AUTO_REPLY_OPTION",deviceManagerData);
        hashMap.put("DB_HANDLER_SET_PROFILE_ENABLE_STATUS",deviceManagerData);
        hashMap.put("DB_HANDLER_SET_CONNECTION_MANAGER_DEVICE_ID",deviceManagerData);
        for(int i=1;i<9;i++)
        mDeviceInfoDbHandler.notifyDbHandler(i,hashMap);
    }

    /**
     * @brief test case for updateIphoneStatusDb
     */
    @Test
    public void test_updateIphoneStatusDb() throws Exception {
        mDeviceInfoDbHandler.updateIphoneStatusDb(true,"deviceid");
        mDeviceInfoDbHandler.updateDeviceFavorite("profile2","deviceid",2);
        mDeviceInfoDbHandler.updateDeviceFavorite("userid","deviceid",2);
    }

    /**
     * @brief test case for setLastActiveState
     */
    @Test
    public void test_setLastActiveState() throws Exception {
        mDeviceInfoDbHandler.setLastActiveState("deviceid",2);
    }

    /**
     * @brief test case for getCurrentActiveState
     */
    @Test
    public void test_getCurrentActiveState() throws Exception {
        mDeviceInfoDbHandler.getCurrentActiveState("deviceid");

    }

    /**
     * @brief test case for updateDeviceFavorite
     */
    @Test
    public void test_updateDeviceFavoriteid() throws Exception {
        mDeviceInfoDbHandler.updateDeviceFavorite("userid", "deviceid", 2);
    }

    /**
     * @brief test case for setDndAutoReplyStatus
     */
    @Test
    public void test_setDndAutoReplyStatus() throws Exception {
        mDeviceInfoDbHandler.setDndAutoReplyStatus("deviceid", true);
    }

    /**
     * @brief test case for setDndAutoReplyMsgOption
     */
    @Test
    public void test_setDndAutoReplyMsgOption() throws Exception {
        mDeviceInfoDbHandler.setDndAutoReplyMsgOption("deviceid", 2);
    }


    /**
     * @brief test case for setDndCustomAutoReplyMessage
     */
    @Test
    public void test_setDndCustomAutoReplyMessage() throws Exception {
        mDeviceInfoDbHandler.setDndCustomAutoReplyMessage("deviceid", "iam busy Please try later");
    }

    /**
     * @brief test case for setDndAutoReplyOption
     */
    @Test
    public void test_setDndAutoReplyOption() throws Exception {
        mDeviceInfoDbHandler.setDndAutoReplyOption("deviceid", 2);
    }


    /**
     * @brief test case for setChargeOnlyMode
     */
    @Test
    public void test_setChargeOnlyMode() throws Exception {
        mDeviceInfoDbHandler.setChargeOnlyMode("deviceid", true);
    }

    /**
     * @brief test case for removeConnectedProfiles
     */
    @Test
    public void test_removeConnectedProfiles() throws Exception {
        mDeviceInfoDbHandler.removeConnectedProfiles("deviceid", 2);
    }

    /**
     * @brief test case for checkConnectionManagerIdInDb
     */
    @Test
    public void test_checkConnectionManagerIdInDb() throws Exception {
        mDeviceInfoDbHandler.checkConnectionManagerIdInDb(9);
    }

    /**
     * @brief test case for setConnectedProfile
     */
    @Test
    public void test_setConnectedProfile() throws Exception {
        mDeviceInfoDbHandler.setConnectedProfile("deviceid", 2);
    }

    /**
     * @brief test case for deleteDeviceFavorite
     */
    @Test
    public void test_deleteDeviceFavorite() throws Exception {
        mDeviceInfoDbHandler.deleteDeviceFavorite("userprofile", "deviceid");
    }


    /**
     * @brief test case for checkConnectionIdInDbQuery
     */
    @Test
    public void test_checkConnectionIdInDbQuery() throws Exception {
        mDeviceInfoDbHandler.checkConnectionIdInDbQuery(2);
    }


    /**
     * @brief test case for setConnectionManagerDevId
     */
    @Test
    public void test_setConnectionManagerDevId() throws Exception {
        mDeviceInfoDbHandler.setConnectionManagerDevId("deviceid", 2);
    }

    /**
     * @brief test case for getLargestActiveTime
     */
    @Test
    public void test_getLargestActiveTime() throws Exception {
        mDeviceInfoDbHandler.getLargestActiveTime();
    }

    /**
     * @brief test case for getSupportedProfiles
     */
    @Test
    public void test_getSupportedProfiles() throws Exception {
        mDeviceInfoDbHandler.getSupportedProfiles("device Id");
    }


    /**
     * @brief test case for resetDeviceActiveTime Method
     */
    @Test
    public void test_resetDeviceActiveTime() throws Exception {
        Method method = mDeviceInfoDbHandler.getClass()
                .getDeclaredMethod("resetDeviceActiveTime");
        method.setAccessible(true);
        method.invoke(mDeviceInfoDbHandler);
    }
}