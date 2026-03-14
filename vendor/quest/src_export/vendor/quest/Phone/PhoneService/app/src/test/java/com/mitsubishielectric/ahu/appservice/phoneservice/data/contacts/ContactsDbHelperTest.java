/**
 * @file        ContactsDbHelperTest.java
 * @brief       This class includes JUNIT testcase for ContactsDbHelper and all its related methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.app.Application;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;


import com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbHelper;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.apache.tools.ant.taskdefs.Length;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief This class includes JUNIT testcase for ContactsDbHelper
 *         and all its related methods
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EncryptionUtils.class,PhoneServiceUtilities.class})
public class ContactsDbHelperTest {

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * String constant for Profile id
     */
    private static final String CONST_PROFILE_ID = "123456";

    /**
     * String constant for device id
     */
    private String CONST_DEVICE_ID = "00:1A:05:0B";

    /**
     * String constant for sInstance singleton
     */
    private String CONST_SINGLETON_INSTANCE_NAME = "sDbInstance";

    /**
     * ContactsDbHelper instance
     */
    @Mock
    private ContactsDbHelper mContactsDbHelper;

    /**
     * Cursor instance
     */
    @Mock
    private Cursor mCursor;

    /**
     * ContactEntry instance
     */
    @Mock
    private ContactEntry mContactEntry;

    /**
     * Cursor Context
     */
    @Mock
    private Context mContext;

    /**
     * EncryptionUtils instance
     */
    @Mock
    private EncryptionUtils mEncryptionUtils;

    /**
     * Application instance
     */
    private Application mApplication;

    /**
     * Hashmap to keep list of characters for abc jump keyboard
     */
    @Mock
    private HashMap<String, List<String>> mAbcCharactersListMap = new HashMap<>();

    /**
     * Hashmap used for storing list position.
     */
    private HashMap<Integer, Integer> mListPositionMap = new HashMap<>();

    /**
     * Mock object for SQLiteDatabase
     */
    @Mock
    private SQLiteDatabase mDatabase;

    /**
     * Integer list for contactId
     */
    @Mock
    private List<Integer> mContactIdList;

    /**
     * @brief This method will run to
     * initialise the member variables before running test
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mApplication = RuntimeEnvironment.application;
        mContactsDbHelper = ContactsDbHelper.getDbInstance(mContext);

        PowerMockito.mockStatic(EncryptionUtils.class);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);

        when(EncryptionUtils.isDecryptionStatus()).thenReturn(true);

        Field sqLiteDatabase = ContactsDbHelper.class.getDeclaredField("sSqLiteDatabase");
        sqLiteDatabase.setAccessible(true);
        sqLiteDatabase.set(ContactsDbHelper.class, mDatabase);
        mContactsDbHelper = ContactsDbHelper.getDbInstance(mContext);

        when(EncryptionUtils.isDecryptionStatus()).thenReturn(false);

        sqLiteDatabase = ContactsDbHelper.class.getDeclaredField("sSqLiteDatabase");
        sqLiteDatabase.setAccessible(true);
        sqLiteDatabase.set(mContactsDbHelper, mDatabase);
        when(mDatabase.rawQuery(any(), any())).thenReturn(mCursor);
        when(mDatabase.isOpen()).thenReturn(true);
        when(mCursor.getCount()).thenReturn(1);
        when(mCursor.isClosed()).thenReturn(false);
        when(mCursor.moveToFirst()).thenReturn(true);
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
     * @brief This method will run to reset singleton instance and to close Db onFinish
     */
    @After
    public void finishComponentTesting() {
        // sInstance is the static variable name which holds the singleton instance
        mDatabase.close();
        resetSingleton(ContactsDbHelper.class, "sDbInstance");
    }
    /**
     * @brief test case for resetDbHelperInstance Method
     */
    @Test
    public void test_resetDbHelperInstance() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("resetDbHelperInstance", Context.class);
        method.setAccessible(true);
        method.invoke(mContactsDbHelper, mContext);
    }

    /**
     * @brief test case for onCreate Method
     */
    @Test
    public void test_onCreate() {
        mContactsDbHelper.onCreate(mDatabase);
    }

    /**
     * @brief test case for onConfigure Method
     */
    @Test
    public void test_onConfigure() {
        mContactsDbHelper.onConfigure(mDatabase);
    }

    /**
     * @brief test case for onUpgrade Method
     */
    @Test
    public void test_onUpgrade() {
        mContactsDbHelper.onUpgrade(mDatabase, 1, 2);
    }

    /**
     * @brief Method to reset Singleton instance
     * @param className: The SingleTon class name
     * @param fieldName: SingleTon field name
     */
    private void resetSingleton( Class className, String fieldName ) {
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
     * @brief Method to test inserting favorite contact data to table.
     */
    @Test
    public void test_insertFavoriteContactToTable() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("FC");
        favoriteContactData.setContactNumber("123");
        favoriteContactData.setContactId(0);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        favoriteContactDataList.add(favoriteContactData);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
        assertNotEquals(0, mContactsDbHelper
                .getFavoriteContactsFromTable(CONST_DEVICE_ID, CONST_PROFILE_ID, false).size());
    }

    /**
     * @brief Method to test inserting favorite contact data to table with setIsShortCut true.
     */
    @Test
    public void test_insertFavoriteContactToTable_withIsShortcutTrue() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("FC");
        favoriteContactData.setContactNumber("123");
        favoriteContactData.setContactId(0);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setIsShortCut(true);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        favoriteContactDataList.add(favoriteContactData);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
        assertNotEquals(0, mContactsDbHelper
                .getFavoriteContactsFromTable(CONST_DEVICE_ID, CONST_PROFILE_ID, false).size());
    }

    /**
     * @brief Method to test inserting favorite contact data to table with favoriteContactData null.
     */
    @Test
    public void test_insertFavoriteContactToTable_favoriteContactDatanull() {
        mContactsDbHelper.insertFavoriteContactToTable(null);
    }

    /**
     * @brief Method to test removeAllShortcuts method.
     */
    @Test
    public void test_removeAllShortcuts() {
        mContactsDbHelper.removeAllShortcuts();
    }

    /**
     * @brief Method to test isValidShortcut method.
     */
    @Test
    public void test_isValidShortcut() {
        mContactsDbHelper.isValidShortcut("AAA", 1);
    }

    /**
     * @brief Method to test favorite contact count data.
     */
    @Test
    public void test_getFavoriteContactsCount() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("FC");
        favoriteContactData.setContactNumber("123");
        favoriteContactData.setContactId(0);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        favoriteContactDataList.add(favoriteContactData);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
        assertEquals(1, mContactsDbHelper.getFavoriteContactsCount(CONST_DEVICE_ID,
                CONST_PROFILE_ID));
    }

    /**
     * @brief Method to test removing a favorite contact data from table.
     */
    @Test
    public void test_removeFavoriteContactFromTable() {
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("FC");
        favoriteContactData.setContactNumber("123");
        favoriteContactData.setContactId(0);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        assertEquals(1, mContactsDbHelper
                .removeFavoriteContactFromTable(favoriteContactData).size());
    }

    /**
     * @brief Method to test removing a favorite contact data from table with favoriteContactData null.
     */
    @Test
    public void test_removeFavoriteContactFromTable_favoriteContactDatanull() {
        mContactsDbHelper.removeFavoriteContactFromTable(null);
    }

    /**
     * @brief Method to test removing deleted contact's favorites from table.
     */
    @Test
    public void test_removeDeletedContactFavorites() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("FC");
        favoriteContactData.setContactNumber("123");
        favoriteContactData.setContactId(5);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
        List<Integer> contactsToDelete = new ArrayList();
        contactsToDelete.add(5);
//        mContactsDbHelper.removeDeletedContactFavorites(CONST_DEVICE_ID, contactsToDelete);
        assertNotNull( mContactsDbHelper
                .getFavoriteContactsFromTable(CONST_DEVICE_ID, CONST_PROFILE_ID, false));
    }

    /**
     * @brief Method to test removing favorite contacts for a device.
     */
    @Test
    public void test_removeFavoriteContactsForDevice() {
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setContactId(0);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
     //   mContactsDbHelper.removeFavoriteContactsForDevice(CONST_DEVICE_ID);
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        assertEquals(1, mContactsDbHelper
                .getFavoriteContactsFromTable(CONST_DEVICE_ID, CONST_PROFILE_ID, false).size());
    }

    /**
     * @brief Method to test fetching favorite contacts data from table.
     */
    @Test
    public void test_getFavoriteContactsFromTable() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("FC");
        favoriteContactData.setContactNumber("123");
        favoriteContactData.setContactId(0);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        favoriteContactDataList.add(favoriteContactData);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
        assertNotNull(mContactsDbHelper.getFavoriteContactsFromTable(CONST_DEVICE_ID, CONST_PROFILE_ID, false));
    }

    /**
     * @brief Method to test fetching favorite contacts data from table.
     */
    @Test
    public void test_getFavoriteContactsFromTable_isShortcutTrue() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("FC");
        favoriteContactData.setContactNumber("123");
        favoriteContactData.setContactId(0);
        favoriteContactData.setDeviceId(CONST_DEVICE_ID);
        favoriteContactData.setProfileId(CONST_PROFILE_ID);
        favoriteContactDataList.add(favoriteContactData);
        mContactsDbHelper.insertFavoriteContactToTable(favoriteContactData);
        assertNotNull(mContactsDbHelper.getFavoriteContactsFromTable(CONST_DEVICE_ID, CONST_PROFILE_ID, true));
    }

    /**
     * @brief Test method to get the search list based on search text by number.
     */
    @Test
    public void test_getSearchResult_byNumber() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactNumber contactNumber = new ContactNumber();
        contactNumber.setNumber("556644");
        contactNumber.setType(1);
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(1);
        ContactName contactName = new ContactName();
        contactName.setDisplayName("FC");
        contactEntry.getContactNumbers().add(contactNumber);
        contactEntries.add(contactEntry);
        mContactsDbHelper.insertContactList(contactEntries, CONST_DEVICE_ID);
        String searchText = "556644";
        int searchType = 1;
        mContactsDbHelper.getSearchResult(CONST_DEVICE_ID, searchText, searchType);
    }

    /**
     * @brief Test method to get the search list based on search text by name.
     */
    @Test
    public void test_getSearchResult_byName() {
        String searchText = "hello";
        int searchType = 2;
        mContactsDbHelper.getSearchResult(CONST_DEVICE_ID, searchText, searchType);
    }

    /**
     * @brief Test method to get the search list based on searchType not 1 or 2.
     */
    @Test
    public void test_getSearchResult_withSearchType() throws Exception{
        String searchText = "hello";
        int searchType = 3;
        mContactsDbHelper.getSearchResult(CONST_DEVICE_ID, searchText, searchType);
    }

    /**
     * @brief Test method to get the search list based on search text by number.
     */
    @Test
    public void test_getSearchListByNumber() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<ContactEntry> searchList = new ArrayList<>();
        Method method = ContactsDbHelper.class.getDeclaredMethod(
                "getSearchListByNumber", Cursor.class);
        method.setAccessible(true);

        when(mCursor.getString(mCursor.getColumnIndex(PhoneConstants.DataColumn.MIME_TYPE))).thenReturn(PhoneServiceConstants.MimeType.NUMBER);
        method.invoke(mContactsDbHelper, mCursor);
    }

    /**
     * @brief Test method to get the search list based on search text by number with mimeType null.
     */
    @Test
    public void test_getSearchListByNumber_withMimeTypenull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<ContactEntry> searchList = new ArrayList<>();
        Method method = ContactsDbHelper.class.getDeclaredMethod(
                "getSearchListByNumber", Cursor.class);
        method.setAccessible(true);

        when(mCursor.getString(mCursor.getColumnIndex(PhoneConstants.DataColumn.MIME_TYPE))).thenReturn(null);
        method.invoke(mContactsDbHelper, mCursor);
    }

    /**
     * @brief Method to test inserting  contact data to table.
     */
    @Test
    public void test_insertContactList() throws Exception {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactNumber contactNumber = new ContactNumber();
        contactNumber.setNumber("556644");
        contactNumber.setType(1);
        ContactEntry contactEntry = mock(ContactEntry.class);
        contactEntry.setContactId(1);
        ContactName contactName = mock(ContactName.class);
        contactName.setDisplayName("FC");
        List<ContactNumber> numbers = new ArrayList<>();
        numbers.add(contactNumber);
        when(contactEntry.getContactNumbers()).thenReturn(numbers);
        when(contactEntry.getContactName()).thenReturn(contactName);
        when(contactEntry.getContactName().getGivenName()).thenReturn("");
        when(contactName.getFamilyName()).thenReturn("");
        contactEntries.add(contactEntry);
        when(EncryptionUtils.isDecryptionStatus()).thenReturn(false);
        when(PhoneServiceUtilities.getMarketArea()).thenReturn(3);
        Field field = mContactsDbHelper.getClass().getDeclaredField("sMarketArea");
        field.setAccessible(true);
        field.set(mContactsDbHelper, 3);
        when(PhoneServiceUtilities.getContactNameForRegion(3, "",
                "")).thenReturn("");
        mContactsDbHelper.insertContactList(contactEntries, CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test inserting  contact data to table with phonetic name Japanese.
     */
    @Test
    public void test_insertContactList_withJapanesePhoneticName() throws Exception {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactNumber contactNumber = new ContactNumber();
        contactNumber.setNumber("556644");
        contactNumber.setType(1);
        ContactEntry contactEntry = mock(ContactEntry.class);
        contactEntry.setContactId(1);
        ContactName contactName = mock(ContactName.class);
        contactName.setDisplayName("FC");
        List<ContactNumber> numbers = new ArrayList<>();
        numbers.add(contactNumber);
        when(contactEntry.getContactNumbers()).thenReturn(numbers);
        when(contactEntry.getContactName()).thenReturn(contactName);
        when(contactEntry.getContactName().getGivenName()).thenReturn("");
        when(contactEntry.getContactName().getPhoneticNameStyle()).thenReturn(4);
        when(contactName.getFamilyName()).thenReturn("");
        contactEntries.add(contactEntry);
        when(EncryptionUtils.isDecryptionStatus()).thenReturn(false);
        when(PhoneServiceUtilities.getMarketArea()).thenReturn(3);
        Field field = mContactsDbHelper.getClass().getDeclaredField("sMarketArea");
        field.setAccessible(true);
        field.set(mContactsDbHelper, 3);
        when(PhoneServiceUtilities.getContactNameForRegion(3, "",
                "")).thenReturn("");
        mContactsDbHelper.insertContactList(contactEntries, CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test inserting  contact data to table with phonetic name Chinese.
     */
    @Test
    public void test_insertContactList_withChinesePhoneticName() throws Exception {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactNumber contactNumber = mock(ContactNumber.class);
        contactNumber.setNumber("556644");
        contactNumber.setType(1);
        when(contactNumber.isFavorite()).thenReturn(true);
        when(contactNumber.isShortcut()).thenReturn(true);
        ContactEntry contactEntry = mock(ContactEntry.class);
        contactEntry.setContactId(1);
        ContactName contactName = mock(ContactName.class);
        contactName.setDisplayName("FC");
        List<ContactNumber> numbers = new ArrayList<>();
        numbers.add(contactNumber);
        byte[] contactImage = new byte[1];
        when(contactEntry.getContactImage()).thenReturn(contactImage);
        when(contactEntry.getContactNumbers()).thenReturn(numbers);
        when(contactEntry.getContactName()).thenReturn(contactName);
        when(contactEntry.getContactName().getGivenName()).thenReturn("");
        when(contactEntry.getContactName().getPhoneticNameStyle()).thenReturn(3);
        when(contactName.getFamilyName()).thenReturn("");
        contactEntries.add(contactEntry);
        when(EncryptionUtils.isDecryptionStatus()).thenReturn(false);
        when(PhoneServiceUtilities.getMarketArea()).thenReturn(3);
        Field field = mContactsDbHelper.getClass().getDeclaredField("sMarketArea");
        field.setAccessible(true);
        field.set(mContactsDbHelper, 3);
        when(PhoneServiceUtilities.getContactNameForRegion(3, "",
                "")).thenReturn("");
        mContactsDbHelper.insertContactList(contactEntries, CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test inserting  contact data to table with arguments null.
     */
    @Test
    public void test_insertContactList_accountNamenull() {
        mContactsDbHelper.insertContactList(null, null);
    }

    /**
     * @brief Method to test getSearchResult with searchType other than 0 or 1.
     */
    @Test
    public void test_getSearchResult() {
        when(PhoneServiceUtilities.getMarketArea()).thenReturn(3);
        mContactsDbHelper.getSearchResult(mDeviceId, "abc", 2);
    }

    /**
     * @brief Method to test getSearchResult with deviceId null.
     */
    @Test
    public void test_getSearchResult_deviceIdnull() {
        mContactsDbHelper.getSearchResult(null, "abc", 3);
    }

    /**
     * @brief Method to test getNormalisedSearchText.
     */
    @Test
    public void test_getNormalisedSearchText() throws Exception {
        String text = null;
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getNormalisedSearchText", String.class);
        method.setAccessible(true);
        Assert.assertEquals("", method.invoke(mContactsDbHelper,text));
    }

    /**
     * @brief Method to test getPhoneticDisplayName.
     */
    @Test
    public void test_getPhoneticDisplayName() throws Exception {
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getPhoneticDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("xyzabc", method.invoke(mContactsDbHelper,"abc", "xyz"));
    }

    /**
     * @brief Method to test getPhoneticDisplayName with both phoneticGivenName and phoneticFamilyName null.
     */
    @Test
    public void test_getPhoneticDisplayName_null() throws Exception {
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getPhoneticDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("", method.invoke(mContactsDbHelper,null, null));
    }

    /**
     * @brief Method to test getPhoneticDisplayName with  phoneticFamilyName null.
     */
    @Test
    public void test_getPhoneticDisplayName_phoneticFamilyNamenull() throws Exception {
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getPhoneticDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("abc", method.invoke(mContactsDbHelper,"abc", null));
    }

    /**
     * @brief Method to test getSecondaryDisplayName.
     */
    @Test
    public void test_getSecondaryDisplayName() throws Exception {
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getSecondaryDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("xyzabc", method.invoke(mContactsDbHelper,"abc", "xyz"));
    }

    /**
     * @brief Method to test getSecondaryDisplayName with both givenName and familyName null.
     */
    @Test
    public void test_getSecondaryDisplayName_null() throws Exception {
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getSecondaryDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("", method.invoke(mContactsDbHelper,null, null));
    }

    /**
     * @brief Method to test getSecondaryDisplayName with familyName null.
     */
    @Test
    public void test_getSecondaryDisplayName_familyNamenull() throws Exception {
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getSecondaryDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("abc", method.invoke(mContactsDbHelper,"abc", null));
    }

    /**
     * @brief Method to test getSelectionArgsForApacMarket.
     */
    @Test
    public void test_getSelectionArgsForApacMarket() throws Exception {
        String[] selectionArgs = null;
        String searchText ="abc";
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getSelectionArgsForApacMarket", int.class, String.class, String.class);
        method.setAccessible(true);
        Assert.assertNotEquals(selectionArgs, method.invoke(mContactsDbHelper, 176, searchText, mDeviceId));
    }

    /**
     * @brief Method to test getSelectionArgsForApacMarket with countryCode 16.
     */
    @Test
    public void test_getSelectionArgsForApacMarket_countryCodeSixteen() throws Exception {
        String[] selectionArgs = null;
        String searchText ="abc";
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getSelectionArgsForApacMarket", int.class, String.class, String.class);
        method.setAccessible(true);
        Assert.assertNotEquals(selectionArgs, method.invoke(mContactsDbHelper, 16, searchText, mDeviceId));
    }

    /**
     * @brief Method to test getSelectionArgsForApacMarket with countryCode 6.
     */
    @Test
    public void test_getSelectionArgsForApacMarket_countryCodeSix() throws Exception {
        String[] selectionArgs = null;
        String searchText ="abc";
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getSelectionArgsForApacMarket", int.class, String.class, String.class);
        method.setAccessible(true);
        Assert.assertNotEquals(selectionArgs, method.invoke(mContactsDbHelper, 6, searchText, mDeviceId));
    }

    /**
     * @brief Method to test getQueryForSearchApacMarket.
     */
    @Test
    public void test_getQueryForSearchApacMarket() throws Exception {
        String searchText ="abc";
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getQueryForSearchApacMarket", int.class, String.class);
        method.setAccessible(true);
        Assert.assertNotEquals("", method.invoke(mContactsDbHelper, 176, searchText));
    }

    /**
     * @brief Method to test getQueryForSearchApacMarket with countryCode 16.
     */
    @Test
    public void test_getQueryForSearchApacMarket_countryCodeSixteen() throws Exception {
        String searchText ="abc";
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getQueryForSearchApacMarket", int.class, String.class);
        method.setAccessible(true);
        Assert.assertNotEquals("", method.invoke(mContactsDbHelper, 16, searchText));
    }

    /**
     * @brief Method to test getQueryForSearchApacMarket with countryCode 6.
     */
    @Test
    public void test_getQueryForSearchApacMarket_countryCodeSix() throws Exception {
        String searchText ="abc";
        Method method = mContactsDbHelper.getClass().getDeclaredMethod("getQueryForSearchApacMarket", int.class, String.class);
        method.setAccessible(true);
        Assert.assertNotEquals("", method.invoke(mContactsDbHelper, 6, searchText));
    }

    /**
     * @brief Method to test deleting favorite contact data to table.
     */
    @Test
    public void test_deleteContactData() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(1);
        ContactName contactName = new ContactName();
        contactName.setDisplayName("FC");
        contactEntry.setContactName(contactName);
        contactEntries.add(contactEntry);
        mContactsDbHelper.insertContactList(contactEntries, CONST_DEVICE_ID);
        mContactsDbHelper.deletePhoneData(CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test deletePhoneData.
     */
    @Test
    public void test_deletePhoneData() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(1);
        ContactName contactName = new ContactName();
        contactName.setDisplayName("FC");
        mContactsDbHelper.insertContactList(contactEntries, CONST_DEVICE_ID);
        mContactsDbHelper.deletePhoneData(CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test getExistingContactList.
     */
    @Test
    public void test_getExistingContactList() {
        List<ContactEntry> contactEntryList = new ArrayList<>();
        Assert.assertEquals(contactEntryList, mContactsDbHelper.getExistingContactList("abc", 1, 2));
    }

    /**
     * @brief Method to test removeDeletedContacts.
     */
    @Test
    public void test_removeDeletedContacts() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactNumber contactNumber = new ContactNumber();
        contactNumber.setNumber("556644");
        contactNumber.setType(1);
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(1);
        ContactName contactName = new ContactName();
        contactName.setDisplayName("FC");
        contactEntry.setContactName(contactName);
        contactEntry.getContactNumbers().add(contactNumber);
        ContactEntry secondEntry = new ContactEntry();
        secondEntry.setContactId(2);
        contactName.setDisplayName("FC");
        secondEntry.setContactName(contactName);
        secondEntry.getContactNumbers().add(contactNumber);

        contactEntries.add(contactEntry);
        contactEntries.add(secondEntry);
        List<Integer> contactIds = new ArrayList<>();
        contactIds.add(1);
        mContactsDbHelper.insertContactList(contactEntries, CONST_DEVICE_ID);
        mContactsDbHelper.removeDeletedContacts(CONST_DEVICE_ID, contactIds);
    }


    /**
     * @brief Method to test account existance.
     */
    @Test
    public void test_checkAccountExistance() {
        mContactsDbHelper.checkAccountExistance(CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test account existance with accountName null.
     */
    @Test
    public void test_checkAccountExistance_accountNamenull() {
        mContactsDbHelper.checkAccountExistance(null);
    }

    /**
     * @brief Method to test add account.
     */
    @Test
    public void test_addAccount() {
        mContactsDbHelper.addAccount(CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test add account with accountName null.
     */
    @Test
    public void test_addAccount_accountNamenull() {
        mContactsDbHelper.addAccount(null);
    }

    /**
     * @brief Method to test remove account.
     */
    @Test
    public void test_removeAccount() {
        mContactsDbHelper.removeAccount(CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test checkCachedContactAvailability.
     */
    @Test
    public void test_checkCachedContactAvailability() {
        mContactsDbHelper.checkCachedContactAvailability(CONST_DEVICE_ID);
    }

    /**
     * @breif Method to test changeFavoriteContactListPosition.
     */
    @Test
    public void test_changeFavoriteContactListPosition() throws Exception {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData Contact_D = new FavoriteContactData();
        Contact_D.setDisplayName("Sam");
        Contact_D.setContactNumber("895");
        Contact_D.setDeviceId(CONST_DEVICE_ID);
        Contact_D.setProfileId(CONST_PROFILE_ID);
        Contact_D.setPosition(3);

        mContactsDbHelper.insertFavoriteContactToTable(Contact_D);
        Assert.assertEquals(null, mContactsDbHelper.changeFavoriteContactListPosition(1, null));
    }

    /**
     * @breif Method to test DB while drag and drop upwards.
     */
    @Test
    public void test_changeFavoriteContactListPosition_upwards() throws Exception {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData contact = mock(FavoriteContactData.class);
        when(contact.getDeviceId()).thenReturn("DeviceId");
        mContactsDbHelper.insertFavoriteContactToTable(contact);
        Assert.assertEquals(null, mContactsDbHelper.changeFavoriteContactListPosition(1, contact));
    }

    /**
     * @breif Method to test DB while drag and drop DownWards.
     */
    @Test
    public void test_changeFavoriteContactListPosition_downwards() {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData Contact_A = new FavoriteContactData();
        Contact_A.setDisplayName("Ajay");
        Contact_A.setContactNumber("456");
        Contact_A.setDeviceId(CONST_DEVICE_ID);
        Contact_A.setProfileId(CONST_PROFILE_ID);
        Contact_A.setPosition(0);

        mContactsDbHelper.insertFavoriteContactToTable(Contact_A);
        Assert.assertEquals(null, mContactsDbHelper.changeFavoriteContactListPosition(3, Contact_A));
    }

    /**
     * @brief Method to test getAvailableCharactersFromDb with deviceId null.
     */
    @Test
    public void test_getAvailableCharactersFromDb_deviceIdnull() throws Exception {
        List<AbcSectionIndex> sectionIndexFromDb = new ArrayList<>();
        Assert.assertNotEquals(null, mContactsDbHelper.getAvailableCharactersFromDb(null));
    }

    /**
     * @brief Method to test getContactEntryById.
     */
    @Test
    public void test_getContactEntryById() throws Exception {
        Assert.assertNotNull(mContactsDbHelper.getContactEntryById("AAA", "SSS"));
    }

    /**
     * @brief Method to test getNextAvailableCharactersOfContactNames.
     */
    @Test
    public void test_getNextAvailableCharactersOfContactNames() throws Exception {
        Assert.assertNotNull(mContactsDbHelper.getNextAvailableCharactersOfContactNames("AAA", "SSS", 1, 2, 14));
    }

    /**
     * @brief Method to test updateSqliteDatabaseInstance.
     */
    @Test
    public void test_updateSqliteDatabaseInstance() {
        mContactsDbHelper.updateSqliteDatabaseInstance();
    }

    /**
     * @brief Method to test getQueryBasedOnMarketArea with marketArea equals 1.
     */
    @Test
    public void test_getQueryBasedOnMarketArea_marketAreaOne() throws Exception {
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getQueryBasedOnMarketArea", int.class);
        privateMethod.setAccessible(true);
        Assert.assertNotNull(privateMethod.invoke(mContactsDbHelper, 1));
    }

    /**
     * @brief Method to test formatPhoneNumber.
     */
    @Test
    public void test_formatPhoneNumber() throws Exception {
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("formatPhoneNumber", String.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals("", privateMethod.invoke(mContactsDbHelper, "abc"));
    }

    /**
     * @brief Method to test formatPhoneNumber with more than 8 digits.
     */
    @Test
    public void test_formatPhoneNumber_withDigits() throws Exception {
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("formatPhoneNumber", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsDbHelper, "9898765432");
    }

    /**
     * @brief Method to test getSearchResultForNumber.
     */
    @Test
    public void test_getSearchResultForNumber() throws Exception {
        List<ContactEntry> searchList = new ArrayList<>();
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getSearchResultForNumber", String.class, String.class, boolean.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(searchList, privateMethod.invoke(mContactsDbHelper, "abc", "xyz", true));
    }

    /**
     * @brief Method to test getSearchResultForNumber with more than 8 digits.
     */
    @Test
    public void test_getSearchResultForNumber_withDigits() throws Exception {
        List<ContactEntry> searchList = new ArrayList<>();
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getSearchResultForNumber", String.class, String.class, boolean.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(searchList, privateMethod.invoke(mContactsDbHelper, "abc", "9898765432", true));
    }

    /**
     * @brief Method to test getSearchResultForNumber with deviceId null.
     */
    @Test
    public void test_getSearchResultForNumber_deviceIdnull() throws Exception {
        List<ContactEntry> searchList = new ArrayList<>();
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getSearchResultForNumber", String.class, String.class, boolean.class);
        privateMethod.setAccessible(true);
        Assert.assertEquals(searchList, privateMethod.invoke(mContactsDbHelper, null, "xyz", true));
    }

    /**
     * @brief Method to test getQueryBasedOnMarketArea with marketArea equals 0.
     */
    @Test
    public void test_getQueryBasedOnMarketArea_marketAreaZero() throws Exception {
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getQueryBasedOnMarketArea", int.class);
        privateMethod.setAccessible(true);
        Assert.assertNotNull(privateMethod.invoke(mContactsDbHelper, 0));
    }

    /**
     * @brief Method to test getContactListFromId with MimeType equals NAME.
     */
    @Test
    public void test_getContactListFromId_withMimeTypeName() throws Exception {
        List<Integer> list = new ArrayList<>();
        list.add(2);
        list.add(3);
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getContactListFromId", List.class,int.class,int.class);
        privateMethod.setAccessible(true);

        when(mCursor.getString(anyInt())).thenReturn(PhoneServiceConstants.MimeType.NAME);
        Assert.assertNotNull(privateMethod.invoke(mContactsDbHelper, list, 3, 1));
    }

    /**
     * @brief Method to test getContactListFromId with MimeType equals NUMBER.
     */
    @Test
    public void test_getContactListFromId_withMimeTypeNumber() throws Exception {
        List<Integer> list = new ArrayList<>();
        list.add(2);
        list.add(3);
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getContactListFromId", List.class,int.class,int.class);
        privateMethod.setAccessible(true);

        when(mCursor.getString(anyInt())).thenReturn(PhoneServiceConstants.MimeType.NUMBER);
        Assert.assertNotNull(privateMethod.invoke(mContactsDbHelper, list, 1, 1));
    }

    /**
     * @brief Method to test getContactListFromId with MimeType equals PHOTO.
     */
    @Test
    public void test_getContactListFromId_withMimeTypePhoto() throws Exception {
        List<Integer> list = new ArrayList<>();
        list.add(2);
        list.add(3);
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getContactListFromId", List.class,int.class,int.class);
        privateMethod.setAccessible(true);

        when(mCursor.getString(anyInt())).thenReturn(PhoneServiceConstants.MimeType.PHOTO);
        Assert.assertNotNull(privateMethod.invoke(mContactsDbHelper, list, 1, 1));
    }

    /**
     * @brief Method to test updateContactListPosition.
     */
    @Test
    public void test_updateContactListPosition() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        ArrayList<ContactEntry> entryList = new ArrayList<>();
        Method method = ContactsDbHelper.class.getDeclaredMethod("updateContactListPosition", ArrayList.class);
        method.setAccessible(true);
        method.invoke(mContactsDbHelper, entryList);
    }

    /**
     * @brief Method to test processMimeTypeName.
     */
    @Test
    public void test_processMimeTypeName() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, NullPointerException, NoSuchFieldException {
        Method method = ContactsDbHelper.class.getDeclaredMethod("processMimeTypeName", ContactEntry.class, Cursor.class);
        method.setAccessible(true);
        Field field = ContactsDbHelper.class.getDeclaredField("sMarketArea");
        field.setAccessible(true);
        int value = 3;
        field.set(mContactsDbHelper, value);
        when(PhoneServiceUtilities.getMarketArea()).thenReturn(value);
        method.invoke(mContactsDbHelper, mContactEntry, mCursor);
    }

    /**
     * @brief Method to test processMimeTypePhoto.
     */
    @Test
    public void test_processMimeTypePhoto() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException,NullPointerException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("processMimeTypePhoto", ContactEntry.class, Cursor.class);
        method.setAccessible(true);
        method.invoke(mContactsDbHelper, mContactEntry, mCursor);
    }

    /**
     * @brief Method to test removeShortcutContactFromTable.
     */
    @Test
    public void test_removeShortcutContactFromTable() throws Exception {
        mContactsDbHelper.removeShortcutContactFromTable("AAA");
    }

    /**
     * @brief Method to test removeShortcutContactFromTable with phonebook_db file exists.
     */
    @Test
    public void test_removeShortcutContactFromTable_phonebookdbFileExists() throws Exception {
        when(EncryptionUtils.isFileExists(PhoneServiceConstants.PHONE_DB_FILE_NAME)).thenReturn(true);
        mContactsDbHelper.removeShortcutContactFromTable("AAA");
    }

    /**
     * @brief Method to test removeShortcutContactFromTable with shortcutId null.
     */
    @Test
    public void test_removeShortcutContactFromTable_shortcutIdnull() throws Exception {
        mContactsDbHelper.removeShortcutContactFromTable(null);
    }

    /**
     * @brief Method to test getShortcutFromTable.
     */
    @Test
    public void test_getShortcutFromTable() throws Exception {
        mContactsDbHelper.getShortcutFromTable("AAA");
    }

    /**
     * @brief Method to test getContactDataFromNumber.
     */
    @Test
    public void test_getContactDataFromNumber() throws Exception {
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getContactDataFromNumber", Cursor.class);

        // (mContactsDbHelper.getQueryBasedOnMarketArea(14));
        privateMethod.setAccessible(true);

        when(mCursor.getString(anyInt())).thenReturn(PhoneServiceConstants.MimeType.NUMBER);
        privateMethod.invoke(mContactsDbHelper, mCursor);
    }

    /**
     * @brief Method to test getContactDataFromNumber with mimeType null.
     */
    @Test
    public void test_getContactDataFromNumber_withMimeTypenull() throws Exception {
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getContactDataFromNumber", Cursor.class);
        privateMethod.setAccessible(true);
        when(mCursor.getString(anyInt())).thenReturn(null);
        privateMethod.invoke(mContactsDbHelper, mCursor);
    }

    /**
     * @breif Method to test addShortcuts method.
     */
    @Test
    public void test_addShortcuts() throws Exception {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        FavoriteContactData Contact_D = new FavoriteContactData();
        Contact_D.setDisplayName("Sam");
        Contact_D.setContactNumber("895");
        Contact_D.setDeviceId(CONST_DEVICE_ID);
        Contact_D.setProfileId(CONST_PROFILE_ID);
        Contact_D.setPosition(3);
        favoriteContactDataList.add(Contact_D);
        mContactsDbHelper.addShortcuts(favoriteContactDataList);
    }

    /**
     * @brief Method to test getSearchListByName.
     */
    @Test
    public void test_getSearchListByName() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);

        List<ContactEntry> searchList = new ArrayList<>();
        when(PhoneServiceUtilities.getContactNameForRegion(anyInt(), anyString(), any())).thenReturn("FormatedString");
        when(PhoneServiceUtilities
                .getContactNameForApacRegionWithSpace(anyString(), anyString())).thenReturn("AAAAA");
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getSearchListByName", Cursor.class, String.class, int.class);

        privateMethod.setAccessible(true);
        when(mCursor.getString(anyInt())).thenReturn(PhoneServiceConstants.MimeType.NAME);
        Assert.assertNotEquals(searchList, privateMethod.invoke(mContactsDbHelper, mCursor, "SSS", 3));
    }

    /**
     * @brief Method to test getSearchListByName with cursor null.
     */
    @Test
    public void test_getSearchListByName_cursornull() throws Exception {
        PowerMockito.mockStatic(PhoneServiceUtilities.class);

        List<ContactEntry> searchList = new ArrayList<>();
        when(PhoneServiceUtilities.getContactNameForRegion(anyInt(), anyString(), any())).thenReturn("FormatedString");
        Method privateMethod = ContactsDbHelper.class.getDeclaredMethod("getSearchListByName", Cursor.class, String.class, int.class);

        privateMethod.setAccessible(true);
        when(mCursor.getString(anyInt())).thenReturn(PhoneServiceConstants.MimeType.NAME);
        Assert.assertEquals(searchList, privateMethod.invoke(mContactsDbHelper, null, "SSS", 3));
    }

    /**
     * @brief Method to test getContactListPosition.
     */
    @Test
    public void test_getContactListPosition() throws Exception {
        mContactsDbHelper.getContactListPosition(1);
        Assert.assertEquals(-1, mContactsDbHelper.getContactListPosition(1));
    }

    /**
     * @brief Method to test getContactListPosition with list position hashmap not null.
     */
    @Test
    public void test_getContactListPosition_withListPositionMap() throws Exception {
        mListPositionMap.put(1,24);
        Field field = mContactsDbHelper.getClass().getDeclaredField("mListPositionMap");
        field.setAccessible(true);
        field.set(mContactsDbHelper, mListPositionMap);
        Assert.assertEquals(24, mContactsDbHelper.getContactListPosition(1));
    }

    /**
     * @brief Method to test ContactIdListFromHashcode method.
     */
    @Test
    public void test_getContactIdListFromHashcode() throws Exception {
        List<Integer> contactHashcodeList=new ArrayList<>();
        contactHashcodeList.add(0);
        contactHashcodeList.add(1);
        mContactsDbHelper.getContactIdListFromHashcode(mDeviceId,contactHashcodeList);
    }

    /**
     * @brief Method to test getContactListCountForDevice.
     */
    @Test
    public void test_getContactListCountForDevice() {
        Assert.assertEquals(1, mContactsDbHelper.getContactListCountForDevice(mDeviceId));
    }

    /**
     * @brief Method to test removeContactsFromData.
     */
    @Test
    public void test_removeContactsFromData() {
        mContactsDbHelper.removeContactsFromData(mContactIdList);
    }

    /**
     * @brief Method to test getShortcutListToGreyout.
     */
    @Test
    public void test_getShortcutListToGreyout() {
        mContactsDbHelper.getShortcutListToGreyout(mDeviceId, mContactIdList);
        Assert.assertNotEquals(mContactIdList, mContactsDbHelper.getShortcutListToGreyout(mDeviceId, mContactIdList));
    }

    /**
     * @brief Method to test checkDirection.
     */
    @Test
    public void test_checkDirection() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("checkDirection", int.class, int.class);
        method.setAccessible(true);
        Assert.assertEquals(true, method.invoke(mContactsDbHelper, 2, 3));
    }

    /**
     * @brief Method to test checkDirection with newPosition greater than previousPosition.
     */
    @Test
    public void test_checkDirection_newPositionGreater() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("checkDirection", int.class, int.class);
        method.setAccessible(true);
        Assert.assertEquals(false, method.invoke(mContactsDbHelper, 3, 2));
    }

    /**
     * @brief Method to test setting character list.
     */
    @Test
    public void test_setCharacterList() throws Exception {
        List<String> characterList=new ArrayList<>();
        mContactsDbHelper.setAbcCharacterList(characterList, CONST_DEVICE_ID);
    }

    /**
     * @brief Method to test setting character list with deviceId null.
     */
    @Test
    public void test_setCharacterList_deviceIdnull() throws Exception {
        List<String> characterList=new ArrayList<>();
        mContactsDbHelper.setAbcCharacterList(characterList, null);
    }

    /**
     * @brief Method to test getAbcCharactersList.
     */
    @Test
    public void test_getAbcCharactersList() throws Exception {
        List<String> characterList = new ArrayList<>();
        Field field = mContactsDbHelper.getClass().getDeclaredField("mAbcCharactersListMap");
        field.setAccessible(true);
        field.set(mContactsDbHelper, mAbcCharactersListMap);
        when(mAbcCharactersListMap.get(mDeviceId)).thenReturn(characterList);
        Assert.assertEquals(characterList, mContactsDbHelper.getAbcCharactersList( mDeviceId));
    }

    /**
     * @brief Method to test getContactIdForHashcode.
     */
    @Test
    public void test_getContactIdForHashcode() throws Exception {
        Assert.assertEquals(0, mContactsDbHelper.getContactIdForHashcode( 1));
    }

    /**
     * @brief Method to test getContactImageForId.
     */
    @Test
    public void test_getContactImageForId() throws Exception {
        byte[] contactImage = null;
        Assert.assertEquals(contactImage, mContactsDbHelper.getContactImageForId( 1));
    }

    /**
     * @brief Method to test updateContactImage with contactImage null.
     */
    @Test
    public void test_updateContactImage_contactImagenull() throws Exception {
        byte[] contactImage = null;
        mContactsDbHelper.updateContactImage(contactImage, 1, true);
    }

    /**
     * @brief Method to test updateContactImage.
     */
    @Test
    public void test_updateContactImage() throws Exception {
        byte[] contactImage = {1,2};
        mContactsDbHelper.updateContactImage(contactImage, 1, false);
    }

    /**
     * @brief Method to test updateContactImage with update true.
     */
    @Test
    public void test_updateContactImage_updateTrue() throws Exception {
        byte[] contactImage = {1,2};
        mContactsDbHelper.updateContactImage(contactImage, 1, true);
    }
    
    /**
     * @brief Method to test removeImageForIds.
     */
    @Test
    public void test_removeImageForIds() throws Exception {
        ArrayList<Integer> hashcodeList = new ArrayList<>();
        mContactsDbHelper.removeImageForIds(mDeviceId, hashcodeList);
    }

    /**
     * @brief Method to test removeImageForIds with deviceId null.
     */
    @Test
    public void test_removeImageForIds_deviceIdnull() throws Exception {
        ArrayList<Integer> hashcodeList = new ArrayList<>();
        mContactsDbHelper.removeImageForIds(null, hashcodeList);
    }

    /**
     * @brief Method to test getIdForExistingContactWithImages.
     */
    @Test
    public void test_getIdForExistingContactWithImages() throws Exception {
        ArrayList<Integer> contactIds = new ArrayList<>();
        Assert.assertEquals(contactIds, mContactsDbHelper.getIdForExistingContactWithImages(mDeviceId));
    }

    /**
     * @brief Method to test getDisplayName.
     */
    @Test
    public void test_getDisplayName() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("getDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("abc xyz", method.invoke(mContactsDbHelper, "abc", "xyz"));
    }

    /**
     * @brief Method to test getDisplayName with givenName null.
     */
    @Test
    public void test_getDisplayName_givenNamenull() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("getDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("", method.invoke(mContactsDbHelper, "", ""));
    }

    /**
     * @brief Method to test getDisplayName with familyName null.
     */
    @Test
    public void test_getDisplayName_familyNamenull() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("getDisplayName", String.class, String.class);
        method.setAccessible(true);
        Assert.assertEquals("abc", method.invoke(mContactsDbHelper, "abc", ""));
    }

    /**
     * @brief Method to test getHashCodeForExistingContactWithImages.
     */
    @Test
    public void test_getHashCodeForExistingContactWithImages() throws Exception {
        ArrayList<Integer> hashCodeList = new ArrayList<>();
        Assert.assertEquals(hashCodeList, mContactsDbHelper.getHashCodeForExistingContactWithImages(mDeviceId));
    }

    /**
     * @brief Method to test resetDbInstanceOnException.
     */
    @Test
    public void test_resetDbInstanceOnException() throws NoSuchMethodException,IllegalAccessException,InvocationTargetException{
        Method method = ContactsDbHelper.class.getDeclaredMethod("resetDbInstanceOnException");
        method.setAccessible(true);
        method.invoke(mContactsDbHelper);
    }

}