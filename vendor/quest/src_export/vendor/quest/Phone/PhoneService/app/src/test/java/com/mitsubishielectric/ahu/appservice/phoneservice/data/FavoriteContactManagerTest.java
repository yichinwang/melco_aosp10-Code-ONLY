/**
 * @file        FavoriteContactManagerTest.java
 * @brief       Test class for FavoriteContactManager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.app.Application;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.FavoriteContactManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDataHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbHelper;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Matchers;
import org.mockito.Mock;

import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test class for FavoriteContactManager.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({ContactsDataHandler.class, ContactsDbManager.class, PhoneServiceUtilities.class})
@Config(manifest= Config.NONE)
public class FavoriteContactManagerTest {

    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * String constant for Profile id
     */
    private static final String CONST_PROFILE_ID = "Default";

    /**
     * String constant for device id
     */
    private String CONST_DEVICE_ID = "00:1A:05:0B";

    /**
     * Instance of FavoriteContactManager class.
     */
    @InjectMocks
    private FavoriteContactManager mFavoriteContactManager;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of ContactsDataHandler class.
     */
    @Mock
    private ContactsDataHandler mContactsDataHandler;

    /**
     * Instance of ContactsDataHandler class.
     */
    @Mock
    private ContactsDbManager mContactsDbManager;

    /**
     * ContactsDbHelper instance
     */
    @Mock
    private ContactsDbHelper mContactsDbHelper;

    /**
     * Instance of IDeviceManagerServiceStatus class.
     */
    @Mock
    private IDeviceManagerServiceStatus mServiceStatus;

    /**
     * Instance of FavoriteContactData class.
     */
    @Mock
    FavoriteContactData mFavoriteContactData;

    /**
     * Mock object for SQLiteDatabase
     */
    @InjectMocks
    private SQLiteDatabase mDatabase;

    /**
     * String constant for sInstance singleton
     */
    private String CONST_SINGLETON_INSTANCE_NAME = "sDbInstance";

    /**
     * @brief Private Method used to initialize the data members in PhoneServiceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mFavoriteContactManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mFavoriteContactManager, value);

    }

    /**
     * @brief Method that run before @Test method.
     *
     */


    @Before
    public void setUp() throws Exception{
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        mFavoriteContactManager = new FavoriteContactManager(mContext, mServiceStatus);
        mContactsDbHelper = mock(ContactsDbHelper.class);
        mContactsDataHandler = mock(ContactsDataHandler.class);
        mContactsDbManager = mock(ContactsDbManager.class);
        mDatabase = SQLiteDatabase.create(null);
        PowerMockito.mockStatic(ContactsDataHandler.class);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(ContactsDataHandler.getInstance()).thenReturn(mContactsDataHandler);
        PowerMockito.mockStatic(ContactsDbManager.class);
        when(ContactsDbManager.getInstance(mContext)).thenReturn(mContactsDbManager);

        setPrivateField("mContactsDbHelper",mContactsDbHelper);
        setPrivateField("mFavoriteContactHandleTaskMap",null);

    }

    /**
     * @brief This method will run to reset singleton
     * instance and to close Db
     */
    @After
    public void tearDown() throws Exception {
        mDatabase.close();
        Field instance;
        instance = ContactsDbHelper.class.getDeclaredField("sSqLiteDatabase");
        instance.setAccessible(true);
        instance.set(null, null);
        resetSingleton(ContactsDbHelper.class, CONST_SINGLETON_INSTANCE_NAME);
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
     * @brief Method to test add favorite contact data to table.
     */
    @Test
    public void test_addFavoriteContact() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException {

        FavoriteContactData favoriteContactData = mock(FavoriteContactData.class);
        when(favoriteContactData.isShortCut()).thenReturn(true);
        mFavoriteContactManager.addFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to test add favorite contact data to table with count greater than maxFavCount.
     */
    @Test
    public void test_addFavoriteContact_countGreaterMaxFavCount() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException {

        FavoriteContactData favoriteContactData = mock(FavoriteContactData.class);
        when(mContactsDbHelper.getFavoriteContactsCount(favoriteContactData
                .getDeviceId(), favoriteContactData.getProfileId())).thenReturn(20);
        mFavoriteContactManager.addFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to test add favorite contact data to table with count lesser than maxFavCount.
     */
    @Test
    public void test_addFavoriteContact_countLesserMaxFavCount() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException {

        FavoriteContactData favoriteContactData = mock(FavoriteContactData.class);
        when(favoriteContactData.getDeviceId()).thenReturn(CONST_DEVICE_ID);
        ConcurrentHashMap<String, FavoriteContactManager> mFavoriteContactHandleTaskMap
                = new ConcurrentHashMap<>();
        mFavoriteContactHandleTaskMap.put("AAA", mock(FavoriteContactManager.class));
        Field field = mFavoriteContactManager.getClass().getDeclaredField("mFavoriteContactHandleTaskMap");
        field.setAccessible(true);
        field.set(mFavoriteContactManager, mFavoriteContactHandleTaskMap);
        when(mContactsDbHelper.getFavoriteContactsCount(favoriteContactData
                .getDeviceId(), favoriteContactData.getProfileId())).thenReturn(14);
        mFavoriteContactManager.addFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to test add favorite contact data to table with favoriteContactData null.
     */
    @Test
    public void test_addFavoriteContact_withFavoriteContactDatanull() throws Exception {
        mFavoriteContactManager.addFavoriteContact(null);
    }

    /**
     * @brief Method to test remove favorite contact data from table.
     */
    @Test
    public void test_removeFavoriteContact() {
        FavoriteContactData mFavoriteContactData = new FavoriteContactData();
        mFavoriteContactManager.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to test remove favorite contact data from table with FavoriteContactHandleTaskMap.
     */
    @Test
    public void test_removeFavoriteContact_withFavoriteContactHandleTaskMap() throws Exception {
        FavoriteContactData mFavoriteContactData = new FavoriteContactData();
        mFavoriteContactData.setDeviceId(CONST_DEVICE_ID);
        ConcurrentHashMap<String, FavoriteContactManager> mFavoriteContactHandleTaskMap
                = new ConcurrentHashMap<>();
        mFavoriteContactHandleTaskMap.put("AAA", mock(FavoriteContactManager.class));
        Field field = mFavoriteContactManager.getClass().getDeclaredField("mFavoriteContactHandleTaskMap");
        field.setAccessible(true);
        field.set(mFavoriteContactManager, mFavoriteContactHandleTaskMap);
        mFavoriteContactManager.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Method to test removeShortcut method.
     */
    @Test
    public void test_removeShortcut() {
        mFavoriteContactManager.removeShortcut("abc");
    }

    /**
     * @brief Method to test removeShortcut method with ContactsDbHelper instance null
     */
    @Test
    public void test_removeShortcut_withContactsDbHelperInstancenull() throws Exception {
        Field field = mFavoriteContactManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mFavoriteContactManager, null);
        mFavoriteContactManager.removeShortcut("abc");
    }

    /**
     * @brief Method to test removeAllShortcuts method.
     */
    @Test
    public void test_removeAllShortcuts() {
        mFavoriteContactManager.removeAllShortcuts();
    }

    /**
     * @brief Method to test isValidShortcut method.
     */
    @Test
    public void test_isValidShortcut() {
        mFavoriteContactManager.isValidShortcut("AA", 1);
    }

    /**
     * @brief Method to test addShortcuts method.
     */
    @Test
    public void test_addShortcuts() {
        List<FavoriteContactData> shortcutDatas = mock(List.class);
        mFavoriteContactManager.addShortcuts(shortcutDatas);
    }

    /**
     * @breif Method to change favorite position on drag and drop.
     */
    @Test
    public void test_changeFavoriteContactListPosition() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();

        FavoriteContactData Contact_A = new FavoriteContactData();
        Contact_A.setDisplayName("Ajay");
        Contact_A.setContactNumber("456");
        Contact_A.setDeviceId(CONST_DEVICE_ID);
        Contact_A.setProfileId(CONST_PROFILE_ID);
        Contact_A.setPosition(0);

        FavoriteContactData Contact_B = new FavoriteContactData();
        Contact_B.setDisplayName("Arun");
        Contact_B.setContactNumber("123");
        Contact_B.setDeviceId(CONST_DEVICE_ID);
        Contact_B.setProfileId(CONST_PROFILE_ID);
        Contact_B.setPosition(1);

        mFavoriteContactManager.addFavoriteContact(Contact_A);
        mFavoriteContactManager.addFavoriteContact(Contact_B);

        favoriteContactDataList.add(Contact_B);
        favoriteContactDataList.add(Contact_A);

        mFavoriteContactManager.changeFavoriteContactListPosition(1, Contact_A);
    }

    /**
     * @breif Method to change favorite position on drag and drop with mFavoriteContactHandleTaskMap.
     */
    @Test
    public void test_changeFavoriteContactListPosition_withFavoriteContactHandleTaskMap() throws Exception {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData Contact_A = new FavoriteContactData();
        Contact_A.setDisplayName("Ajay");
        Contact_A.setContactNumber("456");
        Contact_A.setDeviceId(CONST_DEVICE_ID);
        Contact_A.setProfileId(CONST_PROFILE_ID);
        Contact_A.setPosition(0);
        FavoriteContactData Contact_B = new FavoriteContactData();
        Contact_B.setDisplayName("Arun");
        Contact_B.setContactNumber("123");
        Contact_B.setDeviceId(CONST_DEVICE_ID);
        Contact_B.setProfileId(CONST_PROFILE_ID);
        Contact_B.setPosition(1);
        mFavoriteContactManager.addFavoriteContact(Contact_A);
        mFavoriteContactManager.addFavoriteContact(Contact_B);
        favoriteContactDataList.add(Contact_B);
        favoriteContactDataList.add(Contact_A);
        ConcurrentHashMap<String, FavoriteContactManager> mFavoriteContactHandleTaskMap
                = new ConcurrentHashMap<>();
        mFavoriteContactHandleTaskMap.put("AAA", mock(FavoriteContactManager.class));
        Field field = mFavoriteContactManager.getClass().getDeclaredField("mFavoriteContactHandleTaskMap");
        field.setAccessible(true);
        field.set(mFavoriteContactManager, mFavoriteContactHandleTaskMap);
        mFavoriteContactManager.changeFavoriteContactListPosition(1, Contact_A);
    }

    /**
     * @breif Method to change favorite position on drag and drop with FavoriteContactData instance null.
     */
    @Test
    public void test_changeFavoriteContactListPosition_withFavoriteContactDataInstancenull() {
        mFavoriteContactManager.changeFavoriteContactListPosition(1, null);
    }

    /**
     * @brief Test method used to test updateCachedContact.
     */
    @Test
    public void test_updateCachedContact() {
        FavoriteContactData favoriteContactData =  new FavoriteContactData();
        favoriteContactData.setContactId(110);
        favoriteContactData.setDeviceId("deviceId");
        favoriteContactData.setContactNumber("9895");
        favoriteContactData.setContactType(10);

        List<ContactEntry> cachedList = new ArrayList<>();
        ContactEntry entry = new ContactEntry();
        ContactNumber contactNumber = new ContactNumber();
        contactNumber.setNumber("9895");
        contactNumber.setType(10);
        entry.setContactId(110);
        entry.addContactNumber(contactNumber);
        cachedList.add(entry);

        when(mContactsDataHandler.getCachedContactList(favoriteContactData.getDeviceId())).thenReturn(cachedList);
        when(mContactsDbManager.getContactListPosition(favoriteContactData.getContactId())).thenReturn(0);
        mFavoriteContactManager.updateCachedContact(favoriteContactData, true);
    }

    /**
     * @brief Test method used to test updateCachedContact with FavoriteContactData instance null.
     */
    @Test
    public void test_updateCachedContact_withFavoriteContactDataInstancenull() {
        mFavoriteContactManager.updateCachedContact(null, false);
    }

    /**
     * @brief Test method used to test addShortcutContact.
     */
    @Test
    public void test_addShortcutContact() {
        FavoriteContactData favoriteContactData =  new FavoriteContactData();
        favoriteContactData.setContactId(110);
        favoriteContactData.setDeviceId("deviceId");
        favoriteContactData.setContactNumber("9895");
        favoriteContactData.setContactType(10);
        mFavoriteContactManager.addShortcutContact(favoriteContactData);
    }

    /**
     * @brief Test method used to test addShortcutContact with FavoriteContactData instance null.
     */
    @Test
    public void test_addShortcutContact_withFavoriteContactDataInstancenull() {
        mFavoriteContactManager.addShortcutContact(null);
    }

    /**
     * @brief Test method used to test getFavoriteContactLimit.
     */
    @Test
    public void test_getFavoriteContactLimit() throws Exception {
        when(PhoneServiceUtilities.getScreenSize(mContext)).thenReturn(6);
        mFavoriteContactManager.getFavoriteContactLimit();
    }

    /**
     * @brief Test method used to test getFavoriteContactLimit with screenSize equals 7.
     */
    @Test
    public void test_getFavoriteContactLimit_screenSizeSeven() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        when(PhoneServiceUtilities.getScreenSize(mContext)).thenReturn(7);
        mFavoriteContactManager.getFavoriteContactLimit();
    }

}