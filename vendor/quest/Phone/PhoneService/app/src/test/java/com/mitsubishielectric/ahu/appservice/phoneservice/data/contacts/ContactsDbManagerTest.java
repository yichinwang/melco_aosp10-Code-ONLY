/**
 * @file      ContactsDbManagerTest.java
 * @brief     Test class used to manage all DB operations.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha C N
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;


import android.content.Context;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Message;
import android.provider.ContactsContract;

import com.google.common.escape.Escaper;
import com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbHelper;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.floatThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test class used to manage all DB operations.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EncryptionUtils.class,ContactsDbHelper.class, PhoneServiceUtilities.class, ContactsDbManager.class})
public class ContactsDbManagerTest {

    /**
     * Instance of ContactsDbManager class.
     */

    private ContactsDbManager mContactsDbManager;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of Context class.
     */
    @Mock
    private AbcSectionIndex mAbcSectionIndex;

    /**
     * Instance of Context class.
     */
    @Mock
    private ISaveContactsTaskEventListener mListener;

    /**
     * Instance of Cursor class.
     */
    @Mock
    private Cursor mCursor;

    /**
     * Instance of EncryptionUtils class.
     */
    @Mock
    private EncryptionUtils mEncryptionUnits;

    /**
     * Instance of ContactsDbHelper class.
     */
    @Mock
    private ContactsDbHelper mContactsDbHelper;

    /**
     * Represent contact list.
     */
    private ArrayList<ContactEntry> mContactDataList;

    /**
     *  Represent the image list.
     */
    private ArrayList<Integer> mImageList;

    /**
     * Represent contact Entry.
     */
    @Mock
    private ContactEntry mContactEntry;

    /**
     * Instance of ContactsDbManager class.
     */
    @Mock
    ContactsDbManager sInstance;

    /**
     * HashMap instance to store save task count started for each device
     */
    private HashMap<String, List<AbcSectionIndex>> mAbcSectionIndexHashMap;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing device id as null.
     */
    private static final String mDeviceIdNull = null;

    /**
     * Existing contact list entries.
     */
    @Mock
    private HashMap<String, List<ContactEntry>> mExistingContactListHashMap;

    /**
     * Variable for contact entry list .
     */
    @Mock
    private List<ContactEntry> mContactList = new ArrayList<>();

    /**
     * @brief Private Method used to initialize the data members in PhoneServiceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{

        Field privateField=mContactsDbManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mContactsDbManager,value);

    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception{
        PowerMockito.mockStatic(EncryptionUtils.class);
        PowerMockito.mockStatic(ContactsDbHelper.class);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        PowerMockito.when(mEncryptionUnits.isDecryptionStatus()).thenReturn(true);
        PowerMockito.whenNew(EncryptionUtils.class).withNoArguments().thenReturn(mEncryptionUnits);

        mContactsDbManager = ContactsDbManager.getInstance(mContext);
        mContactDataList = new ArrayList<>();
        mImageList = new ArrayList<>();
        List<AbcSectionIndex> abcSectionIndices = new ArrayList<>();
        mAbcSectionIndexHashMap = new HashMap<>();
        mAbcSectionIndexHashMap.put("FC:AA:B6:DA:95:CC", abcSectionIndices);
        Field field = mContactsDbManager.getClass().getDeclaredField("mAbcSectionIndexHashMap");
        field.setAccessible(true);
        field.set(mContactsDbManager, mAbcSectionIndexHashMap);
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        field1.set(mContactsDbManager, mContactsDbHelper);
    }

    /**
     * @brief Test method to get the search list based on search text.
     */
    @Test
    public void test_getSearchResult() {
        String searchText = "hello";
        int searchType = 1;
        mContactsDbHelper.getSearchResult(mDeviceId, searchText, searchType);
    }

    /**
     * @brief Test method to test OnContactsSavedToDb.
     */
    @Test
    public void test_onContactsSavedToDb() throws Exception {
        mContactsDbManager.setListener(mListener);
        mContactsDbManager.onContactsSavedToDb("deviceId", mContactDataList);
    }

    /**
     * @brief Test method to test OnContactsSavedToDb with deviceId null.
     */
    @Test
    public void test_onContactsSavedToDb_deviceIdNull() throws Exception {
        mContactsDbManager.setListener(mListener);
        mContactsDbManager.onContactsSavedToDb(null, mContactDataList);
    }

    /**
     * @brief Test method to test CheckCachedContactAvailability.
     */
    @Test
    public void test_checkCachedContactAvailability() throws Exception {
        mContactsDbManager.checkCachedContactAvailability("AAA");
    }

    /**
     * @brief Test method to test CheckCachedContactAvailability with ContactsDbHelper instance null.
     */
    @Test
    public void test_checkCachedContactAvailability_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        mContactsDbManager.checkCachedContactAvailability("AAA");
    }

    /**
     * @brief Test method to test notifyPbapProfileStatusChanged.
     */
    @Test
    public void test_notifyPbapProfileStatusChanged() throws Exception {
        for(int i=0;i<4;i++) {
            Field field = ContactsDbManager.class.getDeclaredField("mSaveTaskMap");
            field.setAccessible(true);
            ConcurrentHashMap<String, SavePhoneBookTask> mSaveTaskMap = mock( ConcurrentHashMap.class);
            field.set(mContactsDbManager, mSaveTaskMap);
            when(mSaveTaskMap.containsKey("AAA")).thenReturn(true);
            SavePhoneBookTask value = mock(SavePhoneBookTask.class);
            when(mSaveTaskMap.get("AAA")).thenReturn(value);
            when(mSaveTaskMap.get("AAA").getStatus()).thenReturn(AsyncTask.Status.RUNNING);
            mContactsDbManager.notifyPbapProfileStatusChanged("AAA", i);
        }
    }

    /**
     * @brief Test method to test notifyPbapProfileStatusChanged with ExistingAccount.
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_isExistingAccountTrue() throws Exception {
        when(mContactsDbHelper.checkAccountExistance("AAA")).thenReturn(true);
        for(int i=0;i<4;i++) {
            mContactsDbManager.notifyPbapProfileStatusChanged("AAA", i);
        }
    }

    /**
     * @brief Test method to test notifyPbapProfileStatusChanged with ContactsDbHelper instance null.
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        for(int i=0;i<4;i++) {
            mContactsDbManager.notifyPbapProfileStatusChanged("AAA", i);
        }
    }

    /**
     * @brief Test method to test insertPhoneBookEntries.
     */
    @Test
    public void test_insertPhoneBookEntries() throws Exception {
        mContactDataList = new ArrayList<ContactEntry>();
        mContactDataList.add(mContactEntry);
        mImageList = new ArrayList<Integer>();
        mImageList.add(mContactEntry.hashCode());
        Field field = mContactsDbManager.getClass().getDeclaredField("mSaveTaskMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, SavePhoneBookTask> mSaveTaskMap = mock( ConcurrentHashMap.class);
        field.set(mContactsDbManager, mSaveTaskMap);
        when(mSaveTaskMap.containsKey("AAA")).thenReturn(true);
        SavePhoneBookTask value = mock(SavePhoneBookTask.class);
        when(mSaveTaskMap.get("AAA")).thenReturn(value);
        when(mSaveTaskMap.get("AAA").getStatus()).thenReturn(AsyncTask.Status.RUNNING);
        mContactsDbManager.insertPhoneBookEntries(mContactDataList, "AAA", mImageList);

    }

    /**
     * @brief Test method to test insertPhoneBookEntries with async task to perform contact save operations null.
     */
    @Test
    public void test_insertPhoneBookEntries_withSaveTaskMapnull() throws Exception {
        mContactDataList = new ArrayList<ContactEntry>();
        mContactDataList.add(mContactEntry);
        mImageList = new ArrayList<Integer>();
        mImageList.add(mContactEntry.hashCode());
        Field field = mContactsDbManager.getClass().getDeclaredField("mSaveTaskMap");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        mContactsDbManager.insertPhoneBookEntries(mContactDataList, "AAA", mImageList);
    }

    /**
     * @brief Test method to test deletePhoneData.
     */
    @Test
    public void test_deletePhoneData() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mAbcSectionIndexHashMap");
        field.setAccessible(true);
        HashMap<String, List<AbcSectionIndex>> mAbcSectionIndexHashMap = mock(HashMap.class);
        field.set(mContactsDbManager, mAbcSectionIndexHashMap);
        when(mAbcSectionIndexHashMap.containsKey("AAA")).thenReturn(true);

        Field field1 = mContactsDbManager.getClass().getDeclaredField("mAbcCharListHashMap");
        field1.setAccessible(true);
        HashMap<String, List<String>> mAbcCharListHashMap = mock(HashMap.class);
        field1.set(mContactsDbManager, mAbcCharListHashMap);
        when(mAbcCharListHashMap.containsKey("AAA")).thenReturn(true);

        Field field2 = mContactsDbManager.getClass().getDeclaredField("mExistingContactListHashMap");
        field2.setAccessible(true);
        HashMap<String, List<ContactEntry>> mExistingContactListHashMap = mock(HashMap.class);
        field2.set(mContactsDbManager, mExistingContactListHashMap);
        when(mExistingContactListHashMap.containsKey("AAA")).thenReturn(true);

        mContactsDbManager.deletePhoneData("AAA");
    }

    /**
     * @brief Test method to test deletePhoneData with deviceId null.
     */
    @Test
    public void test_deletePhoneData_deviceIdNull() throws Exception {
        mContactsDbManager.deletePhoneData(null);
    }

    /**
     * @brief Test method to test GetCachedContactList.
     */
    @Test
    public void test_getCachedContactList() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        ContactsDbHelper contactsDbHelper = mock(ContactsDbHelper.class);
        field.set(mContactsDbManager, contactsDbHelper);
        mContactsDbManager.getCachedContactList(mDeviceId);
    }

    /**
     * @brief Test method to test GetCachedContactList with ContactEntries Not Empty.
     */
    @Test
    public void test_getCachedContactList_withContactEntriesNotEmpty() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        ContactsDbHelper contactsDbHelper = mock(ContactsDbHelper.class);
        field.set(mContactsDbManager, contactsDbHelper);
        int marketType = 1;
        int countryCode = 1;
        List<ContactEntry> existingContactEntries = new ArrayList<>();
        when(PhoneServiceUtilities.getMarketArea()).thenReturn(marketType);
        when(PhoneServiceUtilities.getCountryCode()).thenReturn(countryCode);
        ContactEntry contactEntry = mock(ContactEntry.class);
        existingContactEntries.add(contactEntry);
        when(contactsDbHelper.getExistingContactList(mDeviceId, marketType, countryCode)).thenReturn(existingContactEntries);
        mContactsDbManager.getCachedContactList(mDeviceId);
    }

    /**
     * @brief Test method to test GetCachedContactList with ContactsDbHelper instance null.
     */
    @Test
    public void test_getCachedContactList_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        mContactsDbManager.getCachedContactList(mDeviceId);
    }

    /**
     * @brief Test method to test getContactList.
     */
    @Test
    public void test_getContactList() throws Exception {

        Method privatemethod = ContactsDbManager.class.getDeclaredMethod("getContactList", String.class);
        privatemethod.setAccessible(true);
        Field field = mContactsDbManager.getClass().getDeclaredField("mExistingContactListHashMap");
        field.setAccessible(true);
        field.set(mContactsDbManager,mExistingContactListHashMap);
        when(mExistingContactListHashMap.containsKey(mDeviceId)).thenReturn(true);
        Assert.assertEquals(mContactList, privatemethod.invoke(mContactsDbManager, "deviceId"));
    }

    /**
     * @brief Test method to test getContactList with mExistingContactListHashMap not empty.
     */
    @Test
    public void test_getContactList_withExistingContactListHashMap() throws Exception {
        Method privatemethod = ContactsDbManager.class.getDeclaredMethod("getContactList", String.class);
        privatemethod.setAccessible(true);
        Field field = mContactsDbManager.getClass().getDeclaredField("mExistingContactListHashMap");
        field.setAccessible(true);
        HashMap<String, List<ContactEntry>> mExistingContactListHashMap = mock(HashMap.class);
        field.set(mContactsDbManager,mExistingContactListHashMap);
        when(mExistingContactListHashMap.containsKey("deviceId")).thenReturn(true);
        List<ContactEntry> contactList = new ArrayList<>();
        when(mExistingContactListHashMap.get("deviceId")).thenReturn(contactList);
        Assert.assertEquals(mContactList, privatemethod.invoke(mContactsDbManager, "deviceId"));
    }

    /**
     * @brief Test method to test removeDeletedContacts.
     */
    @Test
    public void test_removeDeletedContacts() throws Exception {
        List<Integer> list=new ArrayList<Integer>();
        list.add(22);
        list.add(333);
        mContactsDbManager.removeDeletedContacts("AAA",list);

    }

    /**
     * @brief Test method to test removeDeletedContacts with ContactsDbHelper instance null.
     */
    @Test
    public void test_removeDeletedContacts_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        List<Integer> list=new ArrayList<Integer>();
        list.add(22);
        list.add(333);
        mContactsDbManager.removeDeletedContacts("AAA",list);
    }

    /**
     * @brief Test method to test getFavoriteContactsForDevice.
     */
    @Test
    public void test_getFavoriteContactsForDevice() throws Exception {
        mContactsDbManager.getFavoriteContactsForDevice("AAA","SSS");
    }

    /**
     * @brief Test method to test getFavoriteContactsForDevice with ContactsDbHelper instance null.
     */
    @Test
    public void test_getFavoriteContactsForDevice_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        mContactsDbManager.getFavoriteContactsForDevice("AAA","SSS");
    }

    /**
     * @brief Test method to test getSearchResult with deviceId.
     */
    @Test
    public void test_getSearchResult_deviceIdNotnull() throws Exception {
        Assert.assertEquals(mContactDataList ,mContactsDbManager.getSearchResult("AAA", "SSS", 1, 1));
    }

    /**
     * @brief Test method to test getSearchResult with deviceId null.
     */
    @Test
    public void test_getSearchResult_deviceIdnull() throws Exception {
        Assert.assertEquals(mContactDataList ,mContactsDbManager.getSearchResult(null, "SSS", 1, 1));
    }

    /**
     * @brief Test method to test getContactListPosition.
     */
    @Test
    public void test_getContactListPosition() throws Exception {

       int result= mContactsDbManager.getContactListPosition(1);
        Assert.assertEquals(0,result);
    }

    /**
     * @brief Test method to test getContactListPosition with ContactsDbHelper instance null.
     */
    @Test
    public void test_getContactListPosition_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        int result= mContactsDbManager.getContactListPosition(1);
        Assert.assertEquals(-1,result);
    }

    /**
     * @brief Test method to test getContactEntryById.
     */
    @Test
    public void test_getContactEntryById() throws Exception {
        when(mContactsDbHelper.getContactEntryById(anyString(), anyString())).thenReturn(mCursor);
        when(mCursor.isClosed()).thenReturn(false);
        when(mCursor.moveToFirst()).thenReturn(true,false);
        mContactsDbManager.getContactEntryById("AAA","SSS");
    }

    /**
     * @brief Test method to test getContactListPosition with ContactsDbHelper instance null.
     */
    @Test
    public void test_getContactEntryById_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        when(mContactsDbHelper.getContactEntryById(anyString(), anyString())).thenReturn(mCursor);
        when(mCursor.isClosed()).thenReturn(false);
        when(mCursor.moveToFirst()).thenReturn(true,false);
        mContactsDbManager.getContactEntryById("AAA","SSS");
    }

    /**
     * @brief Test method to test getNextAvailableKeysOfContactNames.
     */
    @Test
    public void test_getNextAvailableKeysOfContactNames() throws Exception {
        mContactsDbManager.getNextAvailableKeysOfContactNames("AAA","SSS",1);
    }

    /**
     * @brief Test method to test getNextAvailableKeysOfContactNames with ContactsDbHelper instance null.
     */
    @Test
    public void test_getNextAvailableKeysOfContactNames_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        mContactsDbManager.getNextAvailableKeysOfContactNames("AAA","SSS",1);
    }

    /**
     * @brief Test method to test getAvailableCharacters.
     */
    @Test
    public void test_getAvailableCharacters() throws Exception {
        List<AbcSectionIndex> index = new ArrayList<>();
        Assert.assertEquals(index, mContactsDbManager.getAvailableCharacters("AAA"));
    }

    /**
     * @brief Test method to test getAvailableCharacters with deviceId null.
     */
    @Test
    public void test_getAvailableCharacters_deviceIdnull() throws Exception {
        List<AbcSectionIndex> index = new ArrayList<>();
        Assert.assertEquals(index, mContactsDbManager.getAvailableCharacters(null));
    }

    /**
     * @brief Test method to test updateSqliteDatabaseInstance.
     */
    @Test
    public void test_updateSqliteDatabaseInstance() throws Exception {
        List<AbcSectionIndex> index=new ArrayList<>();
        index.add(mAbcSectionIndex);
        mContactsDbManager.updateSqliteDatabaseInstance();
    }

    /**
     * @brief Test method to test updateSqliteDatabaseInstance with ContactsDbHelper instance null.
     */
    @Test
    public void test_updateSqliteDatabaseInstance_withContactsDbHelperInstancenull() throws Exception {
        Field field = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        field.set(mContactsDbManager, null);
        List<AbcSectionIndex> index=new ArrayList<>();
        index.add(mAbcSectionIndex);
        mContactsDbManager.updateSqliteDatabaseInstance();
    }

    /**
     * @brief Test method to test calculateBandwidthForCharIndexList.
     */
    @Test
    public void test_calculateBandwidthForCharIndexList() throws Exception {
        List<AbcSectionIndex> index = new ArrayList<>();
        index.add(mAbcSectionIndex);
        Method privatemethod = ContactsDbManager.class.getDeclaredMethod("calculateBandwidthForCharIndexList", List.class);
        privatemethod.setAccessible(true);
        when(mAbcSectionIndex.getCharacter()).thenReturn("A22");
        when(PhoneServiceUtilities.checkAlphaNumericCharacters(any())).thenReturn(true);
        privatemethod.invoke(mContactsDbManager, index);

    }

    /**
     * @brief Test method to test calculateBandwidthForApacIndexList.
     */
    @Test
    public void test_calculateBandwidthForApacIndexList() throws Exception {
        List<AbcSectionIndex> index  = new ArrayList<>();
        List<AbcSectionIndex> sortedList = new ArrayList<>();
        index.add(mAbcSectionIndex);
        Method privatemethod = ContactsDbManager.class.getDeclaredMethod("calculateBandwidthForApacIndexList", List.class);
        privatemethod.setAccessible(true);
        when(mAbcSectionIndex.getCharacter()).thenReturn("A22");
        when(PhoneServiceUtilities.checkApacCharacters(any())).thenReturn(true);
        privatemethod.invoke(mContactsDbManager, index);

    }

    /**
     * @brief Test method to test calculateBandwidthForApacIndexList with List of AbcSectionIndex null.
     */
    @Test
    public void test_calculateBandwidthForApacIndexList_indexnull() throws Exception {
        List<AbcSectionIndex> index  = null;
        List<AbcSectionIndex> sortedList = new ArrayList<>();
        Method privatemethod = ContactsDbManager.class.getDeclaredMethod("calculateBandwidthForApacIndexList", List.class);
        privatemethod.setAccessible(true);
        Assert.assertEquals(sortedList, privatemethod.invoke(mContactsDbManager, index));

    }

    /**
     * @brief Test method to test getContactIdForHashcode.
     */
    @Test
    public void test_getContactIdForHashcode() throws Exception {
        ArrayList<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(999);
        List<Integer> list = new ArrayList<Integer>();
        list.add(22);
        list.add(333);
        setPrivateField("mContactsDbHelper", mContactsDbHelper);
        when(mContactsDbHelper.getContactIdListFromHashcode(mDeviceId, list)).thenReturn(contactIdList);

        assertEquals(contactIdList, mContactsDbManager.getContactIdForHashcode(mDeviceId, list));
    }

    /**
     * @brief Test method to test getContactIdForHashcode with ContactsDbHelper instance null.
     */
    @Test
    public void test_getContactIdForHashcode_withContactsDbHelperInstancenull() throws Exception {
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        field1.set(mContactsDbManager, null);
        ArrayList<Integer> contactIdList = new ArrayList<>();
        List<Integer> list = new ArrayList<Integer>();
        list.add(22);
        list.add(333);
        assertEquals(contactIdList, mContactsDbManager.getContactIdForHashcode(mDeviceId, list));
    }

    /**
     * @brief Test method to test getShortcutListToGreyout.
     */
    @Test
    public void test_getShortcutListToGreyout() throws Exception {
        ArrayList<String> shortCutIdList=new ArrayList<>();
        shortCutIdList.add("Shortcut ");
        List<Integer> list=new ArrayList<Integer>();
        list.add(22);
        list.add(333);

        setPrivateField("mContactsDbHelper",mContactsDbHelper);
        when(mContactsDbHelper.getShortcutListToGreyout(mDeviceId, list)).thenReturn(shortCutIdList);
        assertEquals(shortCutIdList, mContactsDbManager.getShortcutListToGreyout(mDeviceId,list));
    }

    /**
     * @brief Test method to test getContactIdForHashcode with ContactsDbHelper instance null.
     */
    @Test
    public void test_test_getShortcutListToGreyout_withContactsDbHelperInstancenull() throws Exception {
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        field1.set(mContactsDbManager, null);
        ArrayList<String> shortCutIdList=new ArrayList<>();
        List<Integer> list=new ArrayList<Integer>();
        list.add(22);
        list.add(333);

        when(mContactsDbHelper.getShortcutListToGreyout(mDeviceId, list)).thenReturn(shortCutIdList);
        assertEquals(shortCutIdList, mContactsDbManager.getShortcutListToGreyout(mDeviceId,list));
    }

    /**
     * @brief Test method to test resetAbcSectionIndex.
     */
    @Test
    public void test_resetAbcSectionIndex() throws Exception {
        Field field = ContactsDbManager.class.getDeclaredField("mAbcCharListHashMap");
        field.setAccessible(true);
        HashMap<String, List<String>> mAbcCharListHashMap = mock(HashMap.class);
        field.set(mContactsDbManager, mAbcCharListHashMap);
        when(mAbcCharListHashMap.containsKey("AAA")).thenReturn(true);

        Field field1 = ContactsDbManager.class.getDeclaredField("mExistingContactListHashMap");
        field1.setAccessible(true);
        HashMap<String, List<ContactEntry>> mExistingContactListHashMap = mock(HashMap.class);
        field1.set(mContactsDbManager, mAbcCharListHashMap);
        when(mExistingContactListHashMap.containsKey("AAA")).thenReturn(true);

        Field field2 = ContactsDbManager.class.getDeclaredField("mAbcSectionIndexHashMap");
        field2.setAccessible(true);
        HashMap<String, List<AbcSectionIndex>> mAbcSectionIndexHashMap = mock(HashMap.class);
        field2.set(mContactsDbManager, mAbcCharListHashMap);
        when(mAbcSectionIndexHashMap.containsKey("AAA")).thenReturn(true);
        mContactsDbManager.resetAbcSectionIndex("AAA");
    }

    /**
     * @brief Test method to test resetAbcSectionIndex with all map value null.
     */
    @Test
    public void test_resetAbcSectionIndex_withHashmapnull() throws Exception {
        Field field = ContactsDbManager.class.getDeclaredField("mAbcCharListHashMap");
        field.setAccessible(true);
        HashMap<String, List<String>> mAbcCharListHashMap = mock(HashMap.class);
        field.set(mContactsDbManager, mAbcCharListHashMap);
        when(mAbcCharListHashMap.containsKey("AAA")).thenReturn(false);

        Field field1 = ContactsDbManager.class.getDeclaredField("mExistingContactListHashMap");
        field1.setAccessible(true);
        HashMap<String, List<ContactEntry>> mExistingContactListHashMap = mock(HashMap.class);
        field1.set(mContactsDbManager, mAbcCharListHashMap);
        when(mExistingContactListHashMap.containsKey("AAA")).thenReturn(false);

        Field field2 = ContactsDbManager.class.getDeclaredField("mAbcSectionIndexHashMap");
        field2.setAccessible(true);
        HashMap<String, List<AbcSectionIndex>> mAbcSectionIndexHashMap = mock(HashMap.class);
        field2.set(mContactsDbManager, mAbcCharListHashMap);
        when(mAbcSectionIndexHashMap.containsKey("AAA")).thenReturn(false);
        mContactsDbManager.resetAbcSectionIndex("AAA");
    }

    /**
     * @brief Test method to test resetAbcSectionIndex when device id is Null.
     */
    @Test
    public void test_resetAbcSectionIndex_null() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String deviceId = null;
        Method privatemethod=ContactsDbManager.class.getDeclaredMethod("resetAbcSectionIndex", String.class);
        privatemethod.setAccessible(true);
        privatemethod.invoke(mContactsDbManager,deviceId);
    }

    /**
     * @brief Test method for resetContactsDbHelper.
     */
    @Test
    public void test_resetContactsDbHelper() throws Exception {
        mContactsDbManager.resetContactsDbHelper();
    }

    /**
     * @brief Test method for setListener.
     */
    @Test
    public void test_setListener() throws Exception {
        mContactsDbManager.setListener(mListener);
    }

    /**
     * @brief Test method for removeContactsFromData.
     */
    @Test
    public void test_removeContactsFromData() throws Exception {
        List<Integer> contactsToDelete = new ArrayList<>();
        mContactsDbManager.removeContactsFromData(contactsToDelete);
    }

    /**
     * @brief Test method for removeContactsFromData with ContactsDbHelper instance null.
     */
    @Test
    public void test_removeContactsFromData_withContactsDbHelperInstancenull() throws Exception {
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        field1.set(mContactsDbManager, null);
        List<Integer> contactsToDelete = new ArrayList<>();
        mContactsDbManager.removeContactsFromData(contactsToDelete);
    }

    /**
     * @brief Test method for updateContactImage.
     */
    @Test
    public void test_updateContactImage() throws Exception {
        mContactsDbManager.updateContactImage(new byte[0], 1);
    }


    /**
     * @brief Test method for getSearchResultForNumber.
     */
    @Test
    public void test_getSearchResultForNumber() throws Exception {
        Assert.assertEquals(mContactDataList, mContactsDbManager.getSearchResultForNumber(
                "deviceId", "9898989898", false));
    }

    /**
     * @brief Test method for getSearchResultForNumber with deviceId null.
     */
    @Test
    public void test_getSearchResultForNumber_deviceIdnull() throws Exception {
        Assert.assertEquals(mContactDataList, mContactsDbManager.getSearchResultForNumber(null, "9898989898",
                false));
    }

    /**
     * @brief Test method for getContactListCountForDevice.
     */
    @Test
    public void test_getContactListCountForDevice() throws Exception {
        Assert.assertEquals(0, mContactsDbManager.getContactListCountForDevice(mDeviceId));
    }

    /**
     * @brief Test method for getContactListCountForDevice with deviceId null.
     */
    @Test
    public void test_getContactListCountForDevice_deviceIdnull() throws Exception {
        Assert.assertEquals(0, mContactsDbManager.getContactListCountForDevice(null));
    }

    /**
     * @brief Test method for getIndexListFromIndexName.
     */
    @Test
    public void test_getIndexListFromIndexName() throws Exception {
        List<ContactEntry> entryList= new ArrayList<>();
        Method method = mContactsDbManager.getClass().
                getDeclaredMethod("getIndexListFromIndexName", List.class, String.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mContactsDbManager, entryList, "deviceId"));
    }

    /**
     * @brief Test method for getIndexListFromIndexName with entryList not null.
     */
    @Test
    public void test_getIndexListFromIndexName_withEntryListNotnull() throws Exception {
        List<ContactEntry> entryList= new ArrayList<>();
        ContactEntry value = mock(ContactEntry.class);
        entryList.add(value);
        when(value.getIndexName()).thenReturn("AA");
        Method method = mContactsDbManager.getClass().
                getDeclaredMethod("getIndexListFromIndexName", List.class, String.class);
        method.setAccessible(true);
        Assert.assertNotNull(method.invoke(mContactsDbManager, entryList, "deviceId"));
    }

    /**
     * @brief Test method for getSectionIndexListFromDb.
     */
    @Test
    public void test_getSectionIndexListFromDb() throws Exception {
        List<ContactEntry> entryList= new ArrayList<>();
        ContactEntry value = mock(ContactEntry.class);
        entryList.add(value);
        when(value.getIndexName()).thenReturn("AA");
        Method method = mContactsDbManager.getClass().
                getDeclaredMethod("getSectionIndexListFromDb", String.class);
        method.setAccessible(true);
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        ContactsDbHelper mContactsDbHelper = mock(ContactsDbHelper.class);
        field1.set(mContactsDbManager, mContactsDbHelper);
        List<AbcSectionIndex> unSortedIndexList = mock(List.class);
        when(mContactsDbHelper.getAvailableCharactersFromDb("deviceId")).thenReturn(unSortedIndexList);
        when(unSortedIndexList.size()).thenReturn(1);
        AbcSectionIndex abcSectionIndex = mock(AbcSectionIndex.class);
        when(unSortedIndexList.get(0)).thenReturn(abcSectionIndex);
        when(abcSectionIndex.getCharacter()).thenReturn("SS");

        when(PhoneServiceUtilities.checkAlphaNumericCharacters("SS")).thenReturn(true);
        Assert.assertNotNull(method.invoke(mContactsDbManager, "deviceId"));
    }

    /**
     * @brief Test method for getSectionIndexListFromDb with indexListFromDb empty.
     */
    @Test
    public void test_getSectionIndexListFromDb_withIndexListFromDbEmpty() throws Exception {
        List<ContactEntry> entryList= new ArrayList<>();
        ContactEntry value = mock(ContactEntry.class);
        entryList.add(value);
        when(value.getIndexName()).thenReturn("AA");
        Method method = mContactsDbManager.getClass().
                getDeclaredMethod("getSectionIndexListFromDb", String.class);
        method.setAccessible(true);
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        ContactsDbHelper mContactsDbHelper = mock(ContactsDbHelper.class);
        field1.set(mContactsDbManager, mContactsDbHelper);
        Assert.assertNotNull(method.invoke(mContactsDbManager, "deviceId"));
    }

    /**
     * @brief Test method for getSectionIndexListFromDb with marketArea Apac.
     */
    @Test
    public void test_getSectionIndexListFromDb_withMarketArea() throws Exception {
        List<ContactEntry> entryList= new ArrayList<>();
        ContactEntry value = mock(ContactEntry.class);
        entryList.add(value);
        when(value.getIndexName()).thenReturn("AA");
        Method method = mContactsDbManager.getClass().
                getDeclaredMethod("getSectionIndexListFromDb", String.class);
        method.setAccessible(true);
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        ContactsDbHelper mContactsDbHelper = mock(ContactsDbHelper.class);
        field1.set(mContactsDbManager, mContactsDbHelper);
        when(PhoneServiceUtilities.getMarketArea()).thenReturn(3);
        Assert.assertNotNull(method.invoke(mContactsDbManager, "deviceId"));
    }

    /**
     * @brief Test method for getSectionIndexListFromDb with mAbcSectionIndexHashMap not empty.
     */
    @Test
    public void test_getSectionIndexListFromDb_withAbcSectionIndexHashMap() throws Exception {
        List<ContactEntry> entryList= new ArrayList<>();
        ContactEntry value = mock(ContactEntry.class);
        entryList.add(value);
        when(value.getIndexName()).thenReturn("AA");
        Method method = mContactsDbManager.getClass().
                getDeclaredMethod("getSectionIndexListFromDb", String.class);
        method.setAccessible(true);
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        ContactsDbHelper mContactsDbHelper = mock(ContactsDbHelper.class);
        field1.set(mContactsDbManager, mContactsDbHelper);
        Field field2 = mContactsDbManager.getClass().getDeclaredField("mAbcSectionIndexHashMap");
        field2.setAccessible(true);
        HashMap<String, List<AbcSectionIndex>> mAbcSectionIndexHashMap = mock(HashMap.class);
        field2.set(mContactsDbManager, mAbcSectionIndexHashMap);
        when(mAbcSectionIndexHashMap.containsKey("deviceId")).thenReturn(true);
        List<AbcSectionIndex> indexListFromDb = mock(List.class);
        when(mAbcSectionIndexHashMap.get("deviceId")).thenReturn(indexListFromDb);
        when(indexListFromDb.size()).thenReturn(1);
        Assert.assertNotNull(method.invoke(mContactsDbManager, "deviceId"));
    }

    /**
     * @brief Test method for getSectionIndexListFromDb with mContactsDbHelper null.
     */
    @Test
    public void test_getSectionIndexListFromDb_withContactsDbHelpernull() throws Exception {
        Method method = mContactsDbManager.getClass().
                getDeclaredMethod("getSectionIndexListFromDb", String.class);
        method.setAccessible(true);
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        field1.set(mContactsDbManager, null);
        Assert.assertNotNull(method.invoke(mContactsDbManager, "deviceId"));
    }


    /**
     * @brief Test method for getAbcJumpKeyboardCharactersList.
     */
    @Test
    public void test_getAbcJumpKeyboardCharactersList() throws Exception {
        List<String> result = mContactsDbManager.getAbcJumpKeyboardCharactersList("deviceId");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test method for getAbcJumpKeyboardCharactersList with mAbcCharListHashMap not empty.
     */
    @Test
    public void test_getAbcJumpKeyboardCharactersList_withAbcCharListHashMap() throws Exception {
        Field field = ContactsDbManager.class.getDeclaredField("mAbcCharListHashMap");
        field.setAccessible(true);
        HashMap<String, List<String>> mAbcCharListHashMap = mock(HashMap.class);
        field.set(mContactsDbManager, mAbcCharListHashMap);
        when(mAbcCharListHashMap.containsKey("deviceId")).thenReturn(true);
        List<String> characterList = mock(List.class);
        when(mAbcCharListHashMap.get("deviceId")).thenReturn(characterList);
        when(characterList.toString()).thenReturn("AA");
        List<String> result = mContactsDbManager.getAbcJumpKeyboardCharactersList("deviceId");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test method for getAbcJumpKeyboardCharactersList with characterList not empty.
     */
    @Test
    public void test_getAbcJumpKeyboardCharactersList_withCharacterList() throws Exception {
        Field field = ContactsDbManager.class.getDeclaredField("mContactsDbHelper");
        field.setAccessible(true);
        ContactsDbHelper mContactsDbHelper = mock(ContactsDbHelper.class);
        field.set(mContactsDbManager, mContactsDbHelper);
        List<String> characterList = mock(List.class);
        when(mContactsDbHelper.getAbcCharactersList("deviceId")).thenReturn(characterList);
        when(characterList.toString()).thenReturn("AA");
        List<String> result = mContactsDbManager.getAbcJumpKeyboardCharactersList("deviceId");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test method for getAbcJumpKeyboardCharactersList with mContactsDbHelper null.
     */
    @Test
    public void test_getAbcJumpKeyboardCharactersList_withContactsDbHelpernull() throws Exception {
        Field field1 = mContactsDbManager.getClass().getDeclaredField("mContactsDbHelper");
        field1.setAccessible(true);
        field1.set(mContactsDbManager, null);
        List<String> result = mContactsDbManager.getAbcJumpKeyboardCharactersList("deviceId");
        Assert.assertNotNull(result);
    }

}
