/**
 * @file ContactsManagerTest.java
 * @brief Class used for handling contacts list operations.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED.
 * @author Chinchu Jose A
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.app.Application;
import android.bluetooth.BluetoothProfile;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.phoneservice.BuildConfig;
import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPhoneBookDbDecryptionListener;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneDbHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.SharedPreferenceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.charThat;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief This class used for testing the methods in ContactsManager class.
 */
//@RunWith(RobolectricTestRunner.class)
@RunWith(PowerMockRunner.class)
@PrepareForTest({EncryptionUtils.class,ContactsDbManager.class,ContactsManager.class,ContactsDataHandler.class, ContactsManager.class, SharedPreferenceManager.class})
public class ContactsManagerTest {

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing device id null.
     */
    private static final String mDeviceIdNull = null;

    /**
     * Array list  for storing the contacts list.
     */
    private final List<ContactEntry> mContactEntry = new ArrayList<>();

    /**
     * Instance of ContactsDataHandler class.
     */
    @Mock
    private ContactsDataHandler mContactsDataHandler;

    /**
     * Instance of ContactsManager class.
     */
    @Mock
    private ContactsManager mContactsManager;

    /**
     * Instance of ContactsManager class.
     */
    @Mock
    private PhoneDbHandler mPhoneDbManager;

    /**
     * Instance of ContactsDbManager
     */

    @Mock
    ContactsDbManager mDbManager;

    /**
     * Instance of ContactsDbManager
     */
    @Mock
    private Uri mUri;

    @Mock
    private ContactsObserver mContactsObserver;

    /**
     * Instance of ContactsProviderManager
     */
    @Mock
    ContactsProviderManager mProviderManager;

    /**
     * Instance of IDeviceManagerServiceStatus
     */
    @Mock
    IDeviceManagerServiceStatus mDeviceServiceStatus;

    /**
     * Instance of IPhoneBookDbInstanceRefreshListener
     */
    @Mock
    IPhoneBookDbDecryptionListener mIPhoneBookDbDecryptionListener;

    /**
     * Instance of PhoneDbHandler
     */
    @Mock
    PhoneDbHandler mPhoneDbHandler;

    /**
     * Instance of EncryptionUtils
     */

    @Mock
    EncryptionUtils mEncryptionUnits;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of ContactDbManager class.
     */
    @Mock
    private ContactsDbManager mContactDbManager;

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * Instance of IDeviceServiceStatus interface.
     */
    @Mock
    private IDeviceManagerServiceStatus mIDeviceServiceStatus;

    /**
     * Instance of PhoneServiceManager
     */
    @Mock
    private IPhoneServiceManager mPhoneServiceManager;

    /**
     * Instance of PackageManager interface.
     */
    @Mock
    private PackageManager mPackageManager;

    /**
     * Instance of ISaveContactsTaskEventListener interface.
     */
    @Mock
    private ISaveContactsTaskEventListener mISaveContactsTaskEventListener;

    /**
     * Instance of DecryptConactTask
     */
    @Mock
    private DecryptContactTask mDecryptContactTask;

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
     * Instance of IPhoneServiceManager interface.
     */
    @Mock
    private IPhoneServiceManager mIPhoneServiceManager;

    @Mock
    private SharedPreferenceManager mSharedPreferenceManager;

    @Mock
    private ConcurrentHashMap<String, List<ContactEntry>> mContactsHashMap;

    /**
     * @brief Method that run before @Test method.
     *
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(EncryptionUtils.class);
        Field instance = ContactsDbManager.class.getDeclaredField("sInstance");
        instance.setAccessible(true);
        instance.set(mContactDbManager, mContactDbManager);
        PowerMockito.whenNew(ContactsObserver.class).withArguments(any()).thenReturn(mContactsObserver);
        doNothing().when(mContactsObserver).registerObserver(mContext);
        PowerMockito.whenNew(EncryptionUtils.class).withNoArguments().thenReturn(mEncryptionUnits);
        mContactsManager = new ContactsManager(mContext, mIDeviceServiceStatus,mIPhoneServiceManager);
        Map<String, DeviceData> pairedDeviceList=new HashMap<>();
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceId);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        pairedDeviceList.put("device",mDeviceData);
        when(mIPhoneServiceManager.getPairedDeviceList()).thenReturn(pairedDeviceList);

        PowerMockito.mockStatic(ContactsDataHandler.class);
        PowerMockito.mockStatic(SharedPreferenceManager.class);
        Field providerManager = ContactsManager.class.getDeclaredField("mDbManager");
        providerManager.setAccessible(true);
        providerManager.set(mContactsManager, mDbManager);

        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.isDefault = true;
        ActivityInfo activityInfo = new ActivityInfo();
        ApplicationInfo applicationInfo = new ApplicationInfo();
        applicationInfo.packageName = "com.mitsubishielectric.ahu.appservice.phoneservice.data";
        activityInfo.applicationInfo = applicationInfo;
        resolveInfo.activityInfo = new ActivityInfo();
        resolveInfo.activityInfo = activityInfo;
        resolveInfo.activityInfo.name = "Example";
        resolveInfoList.add(resolveInfo);
        when(mPackageManager.queryBroadcastReceivers(anyObject(), anyInt())).thenReturn(resolveInfoList);

        Method sharedPreferenceManager = SharedPreferenceManager.class.getDeclaredMethod("getSharedPreferenceObject", Context.class);
        providerManager.setAccessible(true);
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
       // when(sharedPreferenceManager.invoke(mSharedPreferenceManager, mContext)).thenReturn(sharedPreferences);

    }

    /**
     * @brief Test method used to test setPhoneBookDbInstanceRefreshListener function.
     */
    @Test
    public void test_setPhoneBookDbInstanceRefreshListener() {
        mContactsManager.setPhoneBookDbInstanceRefreshListener(mIPhoneBookDbDecryptionListener);
    }

    /**
     * @brief Test method used to test getContactsList function.
     */
    @Test
    public void test_getContactsList() {
        int startIndex = 0;
        int count = 3;
        mContactsManager.getContactsList(mDeviceId, startIndex, count);
    }

    /**
     * @brief Test method used to test getContactsList function with contactList not null.
     */
    @Test
    public void test_getContactsList_withContactList() throws Exception {
        int startIndex = 0;
        int count = 3;
        Field field = ContactsManager.class.getDeclaredField("mContactsHashMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, List<ContactEntry>> contactsHashMap = mock(ConcurrentHashMap.class);
        field.set(mContactsManager, contactsHashMap);
        List<ContactEntry> contactList = mock(List.class);
        when(contactsHashMap.get("mDeviceId")).thenReturn(contactList);
        when(contactList.size()).thenReturn(4);
        mContactsManager.getContactsList("mDeviceId", startIndex, count);
    }

    /**
     * @brief Test method used to test notifyPbapProfileStatusChanged function.
     */
    @Test
    public void test_notifyPbapProfileStatusChanged() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mIsDecryptionTaskOngoing");
        field.setAccessible(true);
        field.set(mContactsManager, true);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        Field field1 = ContactsManager.class.getDeclaredField("mMaxLimitPopupShownStatus");
        field1.setAccessible(true);
        Map<String, Integer> mMaxLimitPopupShownStatus = mock(Map.class);
        field1.set(mContactsManager, mMaxLimitPopupShownStatus);
        when(mMaxLimitPopupShownStatus.isEmpty()).thenReturn(false);
        when(mMaxLimitPopupShownStatus.get("mDeviceId")).thenReturn(1);
        mContactsManager.notifyPbapProfileStatusChanged("mDeviceId", BluetoothProfile.STATE_CONNECTED);
    }

    /**
     * @brief Test method used to test notifyPbapProfileStatusChanged function with IsDecryptionTaskOngoing false.
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_withIsDecryptionTaskOngoingFalse() throws Exception {
        Field providerManager = ContactsManager.class.getDeclaredField("mProviderManager");
        providerManager.setAccessible(true);
        providerManager.set(mContactsManager, mProviderManager);
        providerManager = ContactsManager.class.getDeclaredField("mDbManager");
        providerManager.setAccessible(true);
        providerManager.set(mContactsManager, mDbManager);
        doNothing().when(mProviderManager).fetchContactsFromProvider(anyString());
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        when(mDbManager.checkCachedContactAvailability(anyString())).thenReturn(true);
        mContactEntry.add(new ContactEntry());
        when(mDbManager.getCachedContactList(anyString())).thenReturn(mContactEntry);
        Field field = mContactsManager.getClass().getDeclaredField("mIsDecryptionTaskOngoing");
        field.setAccessible(true);
        field.set(mContactsManager, false);
        mContactsManager.notifyPbapProfileStatusChanged(mDeviceId, BluetoothProfile.STATE_CONNECTED);
    }

    /**
     * @brief Test method used to test notifyPbapProfileStatusChanged function with profileStatus 0
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_profileStatusZero() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mPbapStatusMap");
        field.setAccessible(true);
        HashMap<String, Integer> mPbapStatusMap = mock(HashMap.class);
        field.set(mContactsManager, mPbapStatusMap);
        when(mPbapStatusMap.containsKey("AAA")).thenReturn(true);
        when(mPbapStatusMap.get("AAA")).thenReturn(3);
        Field field1 = ContactsManager.class.getDeclaredField("mPhoneDataDownloadState");
        field1.setAccessible(true);
        HashMap<String, Integer> mPhoneDataDownloadState = mock(HashMap.class);
        field1.set(mContactsManager, mPhoneDataDownloadState);
        when(mPhoneDataDownloadState.containsKey("AAA")).thenReturn(true);
        Field field2 = ContactsManager.class.getDeclaredField("mDevicePhoneBookSizeAndPathMap");
        field2.setAccessible(true);
        ConcurrentHashMap<String, PhonebookContactSizeData> mDevicePhoneBookSizeAndPathMap = mock(ConcurrentHashMap.class);
        field2.set(mContactsManager, mDevicePhoneBookSizeAndPathMap);
        when(mDevicePhoneBookSizeAndPathMap.containsKey("AAA")).thenReturn(true);
        mContactsManager.notifyPbapProfileStatusChanged("AAA", BluetoothProfile.STATE_DISCONNECTED);
    }

    /**
     * @brief Test method used to test notifyPbapProfileStatusChanged function with deviceId null.
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_deviceIdnull() throws Exception {
        mContactsManager.notifyPbapProfileStatusChanged(null, BluetoothProfile.STATE_CONNECTED);
    }

    /**
     * @brief Test method used to test notifyPbapProfileStatusChanged function with profileStatus not 1 or 2.
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_withProfileStatusOther() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mPbapStatusMap");
        field.setAccessible(true);
        HashMap<String, Integer> mPbapStatusMap = mock(HashMap.class);
        field.set(mContactsManager, mPbapStatusMap);
        when(mPbapStatusMap.containsKey("AAA")).thenReturn(true);
        when(mPbapStatusMap.get("AAA")).thenReturn(5);
        mContactsManager.notifyPbapProfileStatusChanged("AAA", 3);
    }

    /**
     * @brief Test Method used for searching the contacts from contacts list using keypad search.
     */
    @Test
    public final void test_requestSearch_searchByNumber() {
        String searchText = "hello";
        int searchType = 1;
        mContactsManager.requestSearch(mDeviceId, searchText, searchType,13);
    }

    /**
     * @brief Test Method used for searching the contacts from contacts list using keyboard search.
     */
    @Test
    public final void test_requestSearch_searchByName() {
        String searchText = "hello";
        int searchType = 2;
        mContactsManager.requestSearch(mDeviceId, searchText, searchType,16);
    }

    /**
     * @brief Test method used to test OnContactsStatusChanged
     */
    @Test
    public void test_onContactsStatusChanged() throws Exception {
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mContactsManager, mDeviceServiceStatus);
        List<DeviceData> list = mock(List.class);
        when(list.size()).thenReturn(1);
        when(list.isEmpty()).thenReturn(false);
        when(mDeviceServiceStatus.getConnectedDeviceList(1)).thenReturn(list);
        mContactsManager.onContactsStatusChanged();
    }

    /**
     * @brief Test method used to test OnContactsStatusChanged with list empty
     */
    @Test
    public void test_onContactsStatusChanged_withListEmpty() throws Exception {
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mContactsManager, mDeviceServiceStatus);
        List<DeviceData> list = mock(List.class);
        when(list.size()).thenReturn(1);
        when(list.isEmpty()).thenReturn(true);
        when(mDeviceServiceStatus.getConnectedDeviceList(1)).thenReturn(list);
        mContactsManager.onContactsStatusChanged();
    }

    /**
     * @brief Test method used to test getContactsListCount
     */
    @Test
    public void test_getContactsListCount() throws Exception {
        int result = mContactsManager.getContactsListCount(mDeviceId);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test getContactsListCount with list not empty.
     */
    @Test
    public void test_getContactsListCount_withList() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mContactsHashMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, List<ContactEntry>> contactsHashMap = mock(ConcurrentHashMap.class);
        field.set(mContactsManager, contactsHashMap);
        List<ContactEntry> list = mock(List.class);
        when(contactsHashMap.get("mDeviceId")).thenReturn(list);
        int result = mContactsManager.getContactsListCount("mDeviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test getContactsListCount with deviceId null
     */
    @Test
    public void test_getContactsListCount_deviceIdnull() throws Exception {
        int resultNull = mContactsManager.getContactsListCount(null);
        Assert.assertEquals(0, resultNull);
    }

    /**
     * @brief Test method used to test DeleteContactsData
     */
    @Test
    public void test_deleteContactsData() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("sTotalDownloadedContacts");
        field.setAccessible(true);
        HashMap<String, Integer> totalDownloadedContacts = mock(HashMap.class);
        field.set(mContactsManager, totalDownloadedContacts);
        when(totalDownloadedContacts.containsKey("mDeviceId")).thenReturn(true);
        mContactsManager.deleteContactsData("mDeviceId");
    }

    /**
     * @brief Test method used to test DeleteContactsData with deviceId null.
     */
    @Test
    public void test_deleteContactsData_deviceIdnull() throws Exception {
        mContactsManager.deleteContactsData(null);
    }

    /**
     * @brief Test method used to test OnContactsDownloadComplete
     */
    @Test
    public void test_onContactsDownloadComplete() throws Exception {
        Field phoneDbHandler = ContactsManager.class.getDeclaredField("mPhoneDbHandler");
        phoneDbHandler.setAccessible(true);
        phoneDbHandler.set(mContactsManager,mPhoneDbHandler);
        when(mPhoneDbHandler.getMaxPhoneId()).thenReturn(5);
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneDbHandler");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        Field field1 = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field1.setAccessible(true);
        field1.set(mContactsManager, null);
        when(EncryptionUtils.isFileExists(PhoneServiceConstants.PHONE_DB_FILE_NAME)).thenReturn(true);
        Field field2 = mContactsManager.getClass().getDeclaredField("mProviderManager");
        field2.setAccessible(true);
        ContactsProviderManager providerManager = mock(ContactsProviderManager.class);
        field2.set(mContactsManager, providerManager);
        List<ContactEntry> providerList = mock(List.class);
        when(providerManager.getContactEntryList("mDeviceId")).thenReturn(providerList);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field4 = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field4.setAccessible(true);
        field4.set(mContactsManager, mDeviceServiceStatus);
        mContactsManager.onContactsDownloadComplete("mDeviceId", mContactEntry);
    }

    /**
     * @brief Test method used to test OnContactsDownloadComplete with mPhoneDbHandler not null.
     */
    @Test
    public void test_onContactsDownloadComplete_withPhoneDbHandler() throws Exception {
        Field phoneDbHandler = ContactsManager.class.getDeclaredField("mPhoneDbHandler");
        phoneDbHandler.setAccessible(true);
        phoneDbHandler.set(mContactsManager,mPhoneDbHandler);
        when(mPhoneDbHandler.getMaxPhoneId()).thenReturn(5);
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneDbHandler");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        Field field1 = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field1.setAccessible(true);
        field1.set(mContactsManager, null);
        when(EncryptionUtils.isFileExists(PhoneServiceConstants.PHONE_DB_FILE_NAME)).thenReturn(true);
        Field field2 = mContactsManager.getClass().getDeclaredField("mProviderManager");
        field2.setAccessible(true);
        ContactsProviderManager providerManager = mock(ContactsProviderManager.class);
        field2.set(mContactsManager, providerManager);
        List<ContactEntry> providerList = mock(List.class);
        when(providerManager.getContactEntryList("mDeviceId")).thenReturn(providerList);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        Field field3 = mContactsManager.getClass().getDeclaredField("mPhoneDbHandler");
        field3.setAccessible(true);
        PhoneDbHandler mPhoneDbHandler = mock(PhoneDbHandler.class);
        field3.set(mContactsManager, mPhoneDbHandler);
        Field field4 = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field4.setAccessible(true);
        field4.set(mContactsManager, null);
        mContactsManager.onContactsDownloadComplete("mDeviceId", mContactEntry);
    }

    /**
     * @brief Test method used to test updateFavouriteContactData
     */
    @Test
    public void test_UpdateFavouriteContactData() throws Exception {
        mContactsHashMap = new ConcurrentHashMap<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("AC:CD:EF:GH");
        favoriteContactData.setContactPosition(0);
        favoriteContactData.setContactNumber("9895896520");
        List<ContactEntry> contactEntryList = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        ArrayList<ContactNumber> mContactNumbers = new ArrayList<>();
        ContactNumber number = new ContactNumber();
        number.setFavorite(false);
        number.setNumber("9895896520");
        mContactNumbers.add(number);
        contactEntry.setContactNumbers(mContactNumbers);
        contactEntryList.add(contactEntry);
        mContactsHashMap.put("AC:CD:EF:GH", contactEntryList);
        Field field = ContactsManager.class.getDeclaredField("mContactsHashMap");
        field.setAccessible(true);
        field.set(mContactsManager,mContactsHashMap);
        mContactsManager.updateFavouriteContactData(favoriteContactData);
    }

    /**
     * @brief Test method used to test updateFavouriteContactData
     */
    @Test
    public void test_UpdateFavouriteContactData_withFavoriteContactDatanull() throws Exception {
        mContactsManager.updateFavouriteContactData(null);
    }

    /**
     * @brief Test method used to test updateFavouriteContactData with contactEntries null
     */
    @Test
    public void test_UpdateFavouriteContactData_withContactEntriesnull() throws Exception {
        mContactsHashMap = new ConcurrentHashMap<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("AC:CD:EF:GH");
        Field field = ContactsManager.class.getDeclaredField("mContactsHashMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, List<ContactEntry>> mContactsHashMap = mock(ConcurrentHashMap.class);
        field.set(mContactsManager,mContactsHashMap);
        when(mContactsHashMap.get("AC:CD:EF:GH")).thenReturn(null);
        mContactsManager.updateFavouriteContactData(favoriteContactData);
    }

    /**
     * @brief Test method used to test updateFavouriteContactData with contactEntry null
     */
    @Test
    public void test_UpdateFavouriteContactData_withContactEntrynull() throws Exception {
        mContactsHashMap = new ConcurrentHashMap<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("AC:CD:EF:GH");
        favoriteContactData.setContactPosition(0);
        favoriteContactData.setContactNumber("9895896520");
        List<ContactEntry> contactEntryList = mock(List.class);
        Field field = ContactsManager.class.getDeclaredField("mContactsHashMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, List<ContactEntry>> mContactsHashMap = mock(ConcurrentHashMap.class);
        field.set(mContactsManager,mContactsHashMap);
        when(mContactsHashMap.get(favoriteContactData.getDeviceId())).thenReturn(contactEntryList);
        when(contactEntryList.remove(favoriteContactData.getContactPosition())).thenReturn(null);
        mContactsManager.updateFavouriteContactData(favoriteContactData);
    }

    /**
     * @brief Test method used to test OnContactsDownloadComplete with deviceId null
     */
    @Test
    public void test_onContactsDownloadComplete_deviceIdnull() throws Exception {
        Field phoneDbHandler = ContactsManager.class.getDeclaredField("mPhoneDbHandler");
        phoneDbHandler.setAccessible(true);
        phoneDbHandler.set(mContactsManager,mPhoneDbHandler);
        when(mPhoneDbHandler.getMaxPhoneId()).thenReturn(5);
        mContactsManager.onContactsDownloadComplete(null, mContactEntry);
    }

    /**
     * @brief Test method used to test OnContactsSavedToDb
     */
    @Test
    public void test_onContactsSavedToDb() throws Exception {
        Field phoneDbHandler = ContactsManager.class.getDeclaredField("mPhoneDbHandler");
        phoneDbHandler.setAccessible(true);
        phoneDbHandler.set(mContactsManager,mPhoneDbHandler);
        when(mPhoneDbHandler.getMaxPhoneId()).thenReturn(5);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        Field field2 = mContactsManager.getClass().getDeclaredField("mProviderManager");
        field2.setAccessible(true);
        ContactsProviderManager providerManager = mock(ContactsProviderManager.class);
        field2.set(mContactsManager, providerManager);
        List<ContactEntry> providerList = mock(List.class);
        when(providerManager.getContactEntryList("mDeviceId")).thenReturn(providerList);
        mContactsManager.onContactsSavedToDb("deviceId", new ArrayList<ContactEntry>());
    }

    /**
     * @brief Test method used to test OnContactsSavedToDb with deviceId null
     */
    @Test
    public void test_onContactsSavedToDb_deviceIdnull() throws Exception {
        Field phoneDbHandler = ContactsManager.class.getDeclaredField("mPhoneDbHandler");
        phoneDbHandler.setAccessible(true);
        phoneDbHandler.set(mContactsManager,mPhoneDbHandler);
        when(mPhoneDbHandler.getMaxPhoneId()).thenReturn(5);
        mContactsManager.onContactsSavedToDb(null, new ArrayList<ContactEntry>());
    }

    /**
     * @brief Test method used to test RequestSearch
     */
    @Test
    public void test_requestSearch() throws Exception {
        mContactsManager.requestSearch("deviceId", "searchText", 0,17);
    }

    /**
     * @brief Test method used to test GetContactDataFromNumber
     */
    @Test
    public void test_getContactDataFromNumber() throws Exception {
        ContactEntry result = mContactsManager.getContactDataFromNumber("deviceId", "number",true);
        Assert.assertNull(result);
    }

    /**
     * @brief Test method used to test GetContactDataFromNumber with mPhoneNumberSearchList not empty.
     */
    @Test
    public void test_getContactDataFromNumber_withPhoneNumberSearchList() throws Exception {
        Field field1 = mContactsManager.getClass().getDeclaredField("mDbManager");
        field1.setAccessible(true);
        ContactsDbManager mDbManager = mock(ContactsDbManager.class);
        field1.set(mContactsManager, mDbManager);
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneNumberSearchList");
        field.setAccessible(true);
        List<ContactEntry> phoneNumberSearchList = mock(List.class);
        field.set(mContactsManager, phoneNumberSearchList);
        when(mDbManager.getSearchResultForNumber("deviceId", "number", true)).thenReturn(phoneNumberSearchList);
        when(phoneNumberSearchList.isEmpty()).thenReturn(false);
        ContactEntry result = mContactsManager.getContactDataFromNumber("deviceId", "number",true);
        Assert.assertNull(result);
    }

    /**
     * @brief Test method used to test GetContactDataFromNumber with contactEntry not empty.
     */
    @Test
    public void test_getContactDataFromNumber_withContactEntry() throws Exception {
        Field field1 = mContactsManager.getClass().getDeclaredField("mDbManager");
        field1.setAccessible(true);
        ContactsDbManager mDbManager = mock(ContactsDbManager.class);
        field1.set(mContactsManager, mDbManager);
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneNumberSearchList");
        field.setAccessible(true);
        List<ContactEntry> phoneNumberSearchList = mock(List.class);
        field.set(mContactsManager, phoneNumberSearchList);
        when(mDbManager.getSearchResultForNumber("deviceId", "number", true)).thenReturn(phoneNumberSearchList);
        when(phoneNumberSearchList.isEmpty()).thenReturn(false);
        ContactEntry value = mock(ContactEntry.class);
        when(phoneNumberSearchList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO)).thenReturn(value);
        ContactName name = mock(ContactName.class);
        when(value.getContactName()).thenReturn(name);
        when(name.getDisplayName()).thenReturn("AA");
        mContactsManager.getContactDataFromNumber("deviceId", "number",true);
    }

    /**
     * @brief Test method used to test GetContactDataFromNumber with displayName null.
     */
    @Test
    public void test_getContactDataFromNumber_withDisplayNamenull() throws Exception {
        Field field1 = mContactsManager.getClass().getDeclaredField("mDbManager");
        field1.setAccessible(true);
        ContactsDbManager mDbManager = mock(ContactsDbManager.class);
        field1.set(mContactsManager, mDbManager);
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneNumberSearchList");
        field.setAccessible(true);
        List<ContactEntry> phoneNumberSearchList = mock(List.class);
        field.set(mContactsManager, phoneNumberSearchList);
        when(mDbManager.getSearchResultForNumber("deviceId", "number", true)).thenReturn(phoneNumberSearchList);
        when(phoneNumberSearchList.isEmpty()).thenReturn(false);
        ContactEntry value = mock(ContactEntry.class);
        when(phoneNumberSearchList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO)).thenReturn(value);
        ContactName name = mock(ContactName.class);
        when(value.getContactName()).thenReturn(name);
        when(name.getDisplayName()).thenReturn(null);
        mContactsManager.getContactDataFromNumber("deviceId", "number",true);
    }

    /**
     * @brief Test method used to test GetContactDataFromNumber with PhoneNumberSearchList null
     */
    @Test
    public void test_getContactDataFromNumber_phoneNumberSearchListnull() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneNumberSearchList");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        ContactEntry result = mContactsManager.getContactDataFromNumber("deviceId", "number",true);
        Assert.assertNull(result);
    }

    /**
     * @brief Test method used to test getPbapConnectionStatus
     */
    @Test
    public void test_getPbapConnectionStatus() throws Exception {
        Assert.assertEquals(false, mContactsManager.getPbapConnectionStatus(mDeviceId));
    }

    /**
     * @brief Test method used to test getPbapConnectionStatus with connectionStatus 2.
     */
    @Test
    public void test_getPbapConnectionStatus_withConnectionStatusConnected() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mPbapStatusMap");
        field.setAccessible(true);
        HashMap<String, Integer> mPbapStatusMap = mock(HashMap.class);
        field.set(mContactsManager, mPbapStatusMap);
        when(mPbapStatusMap.containsKey("mDeviceId")).thenReturn(true);
        when(mPbapStatusMap.get("mDeviceId")).thenReturn(2);
        Assert.assertEquals(true, mContactsManager.getPbapConnectionStatus("mDeviceId"));
    }

    /**
     * @brief Test method used to test getPbapConnectionStatus with connectionStatus disconnected.
     */
    @Test
    public void test_getPbapConnectionStatus_withConnectionStatusDisConnected() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mPbapStatusMap");
        field.setAccessible(true);
        HashMap<String, Integer> mPbapStatusMap = mock(HashMap.class);
        field.set(mContactsManager, mPbapStatusMap);
        when(mPbapStatusMap.containsKey("mDeviceId")).thenReturn(true);
        when(mPbapStatusMap.get("mDeviceId")).thenReturn(1);
        Assert.assertEquals(false, mContactsManager.getPbapConnectionStatus("mDeviceId"));
    }

    /**
     * @brief Test method used to test GetSearchResult
     */
    @Test
    public void test_getSearchResult() throws Exception {
        List<ContactEntry> result = mContactsManager.getSearchResult("deviceId", "searchText", 2,
                1, 14);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used to test GetSearchResult
     */
    @Test
    public void test_getSearchResult_() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mSearchResultHashMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, List<ContactEntry>> mSearchResultHashMap = mock(ConcurrentHashMap.class);
        field.set(mContactsManager, mSearchResultHashMap);
        List<ContactEntry> searchResult = mock(List.class);
        when(mSearchResultHashMap.get("searchText")).thenReturn(searchResult);
        when(searchResult.size()).thenReturn(15);
        mContactsManager.getSearchResult("deviceId", "searchText", 2,
                1, 14);
    }

    /**
     * @brief Test method used to test GetSearchResult with searchText null
     */
    @Test
    public void test_getSearchResult_searchTextnull() throws Exception {
        List<ContactEntry> result = mContactsManager.getSearchResult("deviceId", null, 2,
                1, 14);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used to test GetSearchResult with searchType 1
     */
    @Test
    public void test_getSearchResult_searchTypeOne() throws Exception {
        List<ContactEntry> result = mContactsManager.getSearchResult("deviceId", "searchText", 1,
                1, 14);
        Assert.assertEquals(mContactEntry, result);
    }

    /**
     * @brief Test method used to test GetSearchResult searchType 3
     */
    @Test
    public void test_getSearchResult_searchTypeThree() throws Exception {
        List<ContactEntry> result = mContactsManager.getSearchResult("deviceId", "searchText", 3,
                1, 14);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used to test GetSearchResultCount
     */
    @Test
    public void test_getSearchResultCount() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mSearchResultHashMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, List<ContactEntry>> mSearchResultHashMap = mock(ConcurrentHashMap.class);
        field.set(mContactsManager, mSearchResultHashMap);
        List<ContactEntry> list = mock(List.class);
        when(mSearchResultHashMap.get("searchText")).thenReturn(list);
        when(list.isEmpty()).thenReturn(false);
        int result = mContactsManager.getSearchResultCount("searchText");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test GetSearchResultCount with searchText null
     */
    @Test
    public void test_getSearchResultCount_searchTextnull() throws Exception {
        int result = mContactsManager.getSearchResultCount(null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to test PlayBonkTone
     */
    @Test
    public void test_playBonkTone() throws Exception {
        mContactsManager.playBonkTone();
    }

    /**
     * @brief Test method used to test NotifyDownloadStateChanged
     */
    @Test
    public void test_notifyDownloadStateChanged() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mIsDecryptionTaskOngoing");
        field.setAccessible(true);
        field.set(mContactsManager, true);
        mContactsManager.notifyDownloadStateChanged(mDeviceId, 0xF2);
    }

    /**
     * @brief Test method used to test NotifyDownloadStateChanged with mPhonebookStatusDataMap
     */
    @Test
    public void test_notifyDownloadStateChanged_withPhonebookStatusDataMap() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mIsDecryptionTaskOngoing");
        field.setAccessible(true);
        field.set(mContactsManager, true);
        Field field1 = mContactsManager.getClass().getDeclaredField("mPhonebookStatusDataMap");
        field1.setAccessible(true);
        ConcurrentHashMap<String, PhonebookStatusData> mPhonebookStatusDataMap = mock(ConcurrentHashMap.class);
        field1.set(mContactsManager, mPhonebookStatusDataMap);
        when(mPhonebookStatusDataMap.containsKey("mDeviceId")).thenReturn(true);
        PhonebookStatusData phonebookStatusData = mock(PhonebookStatusData.class);
        when(mPhonebookStatusDataMap.get("mDeviceId")).thenReturn(phonebookStatusData);
        mContactsManager.notifyDownloadStateChanged("mDeviceId", 0xF2);
    }

    /**
     * @brief Test method used to test NotifyDownloadStateChanged with status of phonebook db decryption false
     */
    @Test
    public void test_notifyDownloadStateChanged_decryptionTaskOngoingFalse() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mIsDecryptionTaskOngoing");
        field.setAccessible(true);
        field.set(mContactsManager, false);
        Field field2 = mContactsManager.getClass().getDeclaredField("mProviderManager");
        field2.setAccessible(true);
        ContactsProviderManager providerManager = mock(ContactsProviderManager.class);
        field2.set(mContactsManager, providerManager);
        mContactsManager.notifyDownloadStateChanged(mDeviceId, 0xF2);
    }

    /**
     * @brief Test method used to test NotifyDownloadStateChanged with deviceId null
     */
    @Test
    public void test_notifyDownloadStateChanged_deviceIdnull() throws Exception {
        mContactsManager.notifyDownloadStateChanged(null, 0);
    }

    /**
     * @brief Test method used to test NotifyDownloadStateChanged with downloadState 0xF1
     */
    @Test
    public void test_notifyDownloadStateChanged_0xF1() throws Exception {
        mContactsManager.notifyDownloadStateChanged(mDeviceId, 0xF1);
    }

    /**
     * @brief Test method used to test NotifyDownloadStateChanged with downloadState 0xF1
     */
    @Test
    public void test_notifyDownloadStateChanged_() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mDevicePhoneBookSizeAndPathMap");
        field.setAccessible(true);
        ConcurrentHashMap<String, PhonebookContactSizeData> mDevicePhoneBookSizeAndPathMap = mock(ConcurrentHashMap.class);
        field.set(mContactsManager, mDevicePhoneBookSizeAndPathMap);
        when(mDevicePhoneBookSizeAndPathMap.containsKey("mDeviceId")).thenReturn(true);
        PhonebookContactSizeData phonebookContactSizeData = mock(PhonebookContactSizeData.class);
        when(mDevicePhoneBookSizeAndPathMap.get("mDeviceId")).thenReturn(phonebookContactSizeData);
        mContactsManager.notifyDownloadStateChanged("mDeviceId", 0xF1);
    }

    /**
     * @brief Test method used to test GetContactsCountFromProvider
     */
    @Test
    public void test_getContactsCountFromProvider() throws Exception {
        Field providerManager = ContactsManager.class.getDeclaredField("mProviderManager");
        providerManager.setAccessible(true);
        providerManager.set(mContactsManager, mProviderManager);
        mContactsManager.getContactsCountFromProvider("deviceId");

    }

    /**
     * @brief Test method used to test notifyDownloadingStatusToHmi()
     */
    @Test
    public void test_notifyDownloadingStatusToHmi() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.UPDATING_PHONEBOOK);
        mContactsManager.notifyDownloadingStatusToHmi(mDeviceId,bundle);
    }

    /**
     * @brief Test method used to test notifyDownloadingStatusToHmi method with Hfp connected for the device.
     */
    @Test
    public void test_notifyDownloadingStatusToHmi_withHfpConnected() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.UPDATING_PHONEBOOK);
        List<DeviceData> connectedList = new ArrayList<>();
        mDeviceData.setDeviceId(mDeviceId);
        connectedList.add(mDeviceData);
        Field field = ContactsManager.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mContactsManager, phoneServiceManager);
        when(phoneServiceManager.getConnectedList(
                DeviceConstants.PROFILE_HFP)).thenReturn(connectedList);
        mContactsManager.notifyDownloadingStatusToHmi(mDeviceId, bundle);
    }

    /**
     * @brief Test method used to test notifyDownloadPhoneBookSize
     */
    @Test
    public void test_notifyDownloadPhoneBookSize() throws Exception {
        mContactsManager.notifyDownloadPhoneBookSize(mDeviceId,"telecom/pb.vcf",2);
    }

    /**
     * @brief Test method used to test notifyDownloadPhoneBookSize with mDbManager null.
     */
    @Test
    public void test_notifyDownloadPhoneBookSize_withDbManagernull() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mDbManager");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        Field field1 = ContactsManager.class.getDeclaredField("mDevicePhoneBookSizeAndPathMap");
        field1.setAccessible(true);
        ConcurrentHashMap<String, PhonebookContactSizeData> devicePhoneBookSizeAndPathMap = mock(ConcurrentHashMap.class);
        field1.set(mContactsManager, devicePhoneBookSizeAndPathMap);
        when(devicePhoneBookSizeAndPathMap.containsKey(mDeviceId)).thenReturn(true);
        PhonebookContactSizeData phonebookContactSizeData = mock(PhonebookContactSizeData.class);
        when(devicePhoneBookSizeAndPathMap.get(mDeviceId)).thenReturn(phonebookContactSizeData);
        mContactsManager.notifyDownloadPhoneBookSize(mDeviceId,"telecom/pb.vcf",2);
    }

    /**
     * @brief Test method used to test notifyDownloadPhoneBookSize with device not in map.
     */
    @Test
    public void test_notifyDownloadPhoneBookSize_withDeviceNotInMap() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mDbManager");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        Field field1 = ContactsManager.class.getDeclaredField("mDevicePhoneBookSizeAndPathMap");
        field1.setAccessible(true);
        ConcurrentHashMap<String, PhonebookContactSizeData> devicePhoneBookSizeAndPathMap = mock(ConcurrentHashMap.class);
        field1.set(mContactsManager, devicePhoneBookSizeAndPathMap);
        when(devicePhoneBookSizeAndPathMap.containsKey(mDeviceId)).thenReturn(false);
        PhonebookContactSizeData phonebookContactSizeData = mock(PhonebookContactSizeData.class);
        when(devicePhoneBookSizeAndPathMap.get(mDeviceId)).thenReturn(phonebookContactSizeData);
        when(phonebookContactSizeData.getPhoneBookContactTotalSize()).thenReturn(1);
        mContactsManager.notifyDownloadPhoneBookSize(mDeviceId,"telecom/pb.vcf",2);
    }

    /**
     * @brief Test method used to test GetPhoneDataDownloadStatus
     */
    @Test
    public void test_getPhoneDataDownloadStatus() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mPhoneDataDownloadState");
        field.setAccessible(true);
        HashMap<String, Integer> mPhoneDataDownloadState = mock(HashMap.class);
        field.set(mContactsManager, mPhoneDataDownloadState);
        when(mPhoneDataDownloadState.isEmpty()).thenReturn(false);
        when(mPhoneDataDownloadState.get("deviceId")).thenReturn(1);
        int result = mContactsManager.getPhoneDataDownloadStatus("deviceId");
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test method used to test GetPhoneDataDownloadStatus with deviceId null
     */
    @Test
    public void test_getPhoneDataDownloadStatus_deviceIdnull() throws Exception {
        int result = mContactsManager.getPhoneDataDownloadStatus(null);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test method used to test GetNextAvailableKeysOfContactNames
     */
    @Test
    public void test_getNextAvailableKeysOfContactNames() throws Exception {
        char[] result = mContactsManager.getNextAvailableKeysOfContactNames(
                mDeviceId, "searchText",12);
    }

    /**
     * @brief Test method used to test getContactsToDelete
     */
    @Test
    public void test_getContactsToDelete() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("getContactsToDelete",String.class);
        privateMethod.setAccessible(true);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        privateMethod.invoke(mContactsManager,"AAA");
    }

    /**
     * @brief Test method used to test getContactsToDelete
     */
    @Test
    public void test_getShortcutContactsToDelete() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("getShortcutContactsToDelete",String.class);
        privateMethod.setAccessible(true);
        when(ContactsDataHandler.getInstance()).thenReturn(mContactsDataHandler);
        privateMethod.invoke(mContactsManager,"AAA");
    }

    /**
     * @brief Test method used to test getPhoneBookMap
     */
    @Test
    public void test_getPhoneBookMap() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("getPhoneBookMap", List.class);
        privateMethod.setAccessible(true);
        List<ContactEntry> list = new ArrayList<>();
        ContactEntry entry = new ContactEntry();
        entry.setContactId(1);
        list.add(entry);
        privateMethod.invoke(mContactsManager,list);
    }

    /**
     * @brief Test method used to test initialize
     */
    @Test
    public void test_initialize() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("initialize");
        privateMethod.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mContactsManager, mDeviceServiceStatus);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("AAA");
        list.add(deviceData);
        when(mDeviceServiceStatus.getConnectedDeviceList(1)).thenReturn(list);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        privateMethod.invoke(mContactsManager);
    }

    /**
     * @brief Test method used to test initialize with mDeviceServiceStatus null.
     */
    @Test
    public void test_initialize_withDeviceServiceStatusnull() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("initialize");
        privateMethod.setAccessible(true);
        Field field = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        privateMethod.invoke(mContactsManager);
    }

    /**
     * @brief Test method used to test initialize with deviceId null.
     */
    @Test
    public void test_initialize_withDeviceIdnull() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("initialize");
        privateMethod.setAccessible(true);
        IDeviceManagerServiceStatus mDeviceServiceStatus = mock(IDeviceManagerServiceStatus.class);
        Field field = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mContactsManager, mDeviceServiceStatus);
        List<DeviceData> list = new ArrayList<>();
        DeviceData deviceData = new DeviceData();
        list.add(deviceData);
        when(mDeviceServiceStatus.getConnectedDeviceList(1)).thenReturn(list);
        privateMethod.invoke(mContactsManager);
    }

    /**
     * @brief Test method used to test deleteCallLogOfDisconnectedDevice
     */
    @Test
    public void test_deleteCallLogOfDisconnectedDevice() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("deleteCallLogOfDisconnectedDevice",String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager,"AAA");
    }

    /**
     * @brief Test method used to test deleteCallLogOfDisconnectedDevice with context not null.
     */
    @Test
    public void test_deleteCallLogOfDisconnectedDevice_withContextNotnull() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("deleteCallLogOfDisconnectedDevice",String.class);
        privateMethod.setAccessible(true);
        Field field = ContactsManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context context = mock(Context.class);
        field.set(mContactsManager, context);
        ContentResolver value = mock(ContentResolver.class);
        when(context.getContentResolver()).thenReturn(value);
        privateMethod.invoke(mContactsManager,"AAA");
    }


    /**
     * @brief Test method used to test notifyVehiclePowerStatus with ignitionState 4
     */
    @Test
    public void test_notifyVehiclePowerStatus_ignitionStateFour() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mDecryptContactTask");
        field.setAccessible(true);
        field.set(mContactsManager, mDecryptContactTask);
        mContactsManager.notifyVehiclePowerStatus(4);
    }

    /**
     * @brief Test method used to test setPhoneDataDownloadStatus with deviceId null
     */
    @Test
    public void test_setPhoneDataDownloadStatus() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("setPhoneDataDownloadStatus", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager,null, 1);
    }

    /**
     * @brief Test method used to test checkCachedContactAndNotify
     */
    @Test
    public void test_checkCachedContactAndNotify() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("checkCachedContactAndNotify", String.class);
        privateMethod.setAccessible(true);
        when(mContactsManager.checkCachedContactAvailability(mDeviceId)).thenReturn(false);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        privateMethod.invoke(mContactsManager, mDeviceId);
    }

    /**
     * @brief Test method used to test checkCachedContactAndNotify with cachedContactsStatus true.
     */
    @Test
    public void test_checkCachedContactAndNotify_withCachedContactsStatus() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("checkCachedContactAndNotify", String.class);
        privateMethod.setAccessible(true);
        when(mContactsManager.checkCachedContactAvailability(mDeviceId)).thenReturn(true);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        privateMethod.invoke(mContactsManager, mDeviceId);
    }

    /**
     * @brief Test method used to test checkCachedContactAndNotify with cachedContactsStatus true.
     */
    @Test
    public void test_checkCachedContactAndNotify_withCachedList() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("checkCachedContactAndNotify", String.class);
        privateMethod.setAccessible(true);
        when(mContactsManager.checkCachedContactAvailability(mDeviceId)).thenReturn(true);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        Field field = mContactsManager.getClass().getDeclaredField("mDbManager");
        field.setAccessible(true);
        ContactsDbManager mDbManager = mock(ContactsDbManager.class);
        field.set(mContactsManager, mDbManager);
        List<ContactEntry> cachedList = mock(List.class);
        when(mDbManager.checkCachedContactAvailability(mDeviceId)).thenReturn(true);
        when(mDbManager.getCachedContactList(mDeviceId)).thenReturn(cachedList);
        when(cachedList.isEmpty()).thenReturn(false);
        privateMethod.invoke(mContactsManager, mDeviceId);
    }

    /**
     * @brief Test method used to test checkCachedContactAndNotify with downloadState 0xF2.
     */
    @Test
    public void test_checkCachedContactAndNotify_withdownloadState() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("checkCachedContactAndNotify", String.class);
        privateMethod.setAccessible(true);
        when(mContactsManager.checkCachedContactAvailability(mDeviceId)).thenReturn(true);
        ContactsDataHandler dataHandler = mock(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(dataHandler);
        Field field = mContactsManager.getClass().getDeclaredField("mDbManager");
        field.setAccessible(true);
        ContactsDbManager mDbManager = mock(ContactsDbManager.class);
        field.set(mContactsManager, mDbManager);
        List<ContactEntry> cachedList = mock(List.class);
        when(mDbManager.checkCachedContactAvailability(mDeviceId)).thenReturn(true);
        when(mDbManager.getCachedContactList(mDeviceId)).thenReturn(cachedList);
        when(cachedList.isEmpty()).thenReturn(false);

        Field field1 = mContactsManager.getClass().getDeclaredField("mPhoneDataDownloadState");
        field1.setAccessible(true);
        HashMap<String, Integer> mPhoneDataDownloadState = mock(HashMap.class);
        field1.set(mContactsManager, mPhoneDataDownloadState);
        when(mPhoneDataDownloadState.isEmpty()).thenReturn(false);
        when(mPhoneDataDownloadState.get(mDeviceId)).thenReturn(0xF2);
        Field field2 = mContactsManager.getClass().getDeclaredField("mProviderManager");
        field2.setAccessible(true);
        ContactsProviderManager providerManager = mock(ContactsProviderManager.class);
        field2.set(mContactsManager, providerManager);
        privateMethod.invoke(mContactsManager, mDeviceId);
    }

    /**
     * @brief Test method used to test checkCachedContactAndNotify with deviceId null
     */
    @Test
    public void test_checkCachedContactAndNotify_deviceIdnull() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("checkCachedContactAndNotify", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager, mDeviceIdNull);
    }

    /**
     * @brief Test method used to test checkAndNotifyContactStatus
     */
    @Test
    public void test_checkAndNotifyContactStatus() throws Exception {
        PowerMockito.mockStatic(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(mContactsDataHandler);
        when(mContactsDataHandler.getNewContactList("DeviceId")).thenReturn(mContactEntry);
        Method privateMethod = ContactsManager.class.getDeclaredMethod("checkAndNotifyContactStatus", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager,"DeviceId");
    }

    /**
     * @brief Test method used to test checkAndNotifyContactStatus with ContactEntry list null.
     */
    @Test
    public void test_checkAndNotifyContactStatus_withContactEntryListnull() throws Exception {
        PowerMockito.mockStatic(ContactsDataHandler.class);
        when(ContactsDataHandler.getInstance()).thenReturn(mContactsDataHandler);
        when(mContactsDataHandler.getNewContactList("DeviceId")).thenReturn(null);
        Method privateMethod = ContactsManager.class.getDeclaredMethod("checkAndNotifyContactStatus", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager,"DeviceId");
    }

    /**
     * @brief Test method used to test notifyContactListChanged
     */
    @Test
    public void test_notifyContactListChanged() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("notifyContactListChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        Field field = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        privateMethod.invoke(mContactsManager,"DeviceId",1);
    }

    /**
     * @brief Test method used to test notifyContactListChanged with deviceId null
     */
    @Test
    public void test_notifyContactListChanged_deviceIdnull() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("notifyContactListChanged", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager,null,1);
    }

    /**
     * @brief Test method used to test notifySearchListFinished
     */
    @Test
    public void test_notifySearchListFinished() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("notifySearchListFinished", String.class, String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        Field field = mContactsManager.getClass().getDeclaredField("mDeviceServiceStatus");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        privateMethod.invoke(mContactsManager,null, null, 1, 2);
    }

    /**
     * @brief Test method used to test getTotalDownloadedContacts
     */
    @Test
    public void test_getTotalDownloadedContacts() throws Exception {
        Assert.assertEquals(mContactsManager.getTotalDownloadedContacts(),0);

    }

    /**
     * @brief Test method used to test getTotalDownloadedContacts with pairedDeviceList null
     */
    @Test
    public void test_getTotalDownloadedContacts_withpairedDeviceListnull() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        field.set(mContactsManager, phoneServiceManager);
        when(phoneServiceManager.getPairedDeviceList()).thenReturn(null);
        Assert.assertEquals(mContactsManager.getTotalDownloadedContacts(),0);
    }

    /**
     * @brief Test method used to test getTotalDownloadedContacts
     */
    @Test
    public void test_getTotalDownloadedContacts_() throws Exception {
        Field field = mContactsManager.getClass().getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        Assert.assertEquals(mContactsManager.getTotalDownloadedContacts(),0);

    }

    /**
     * @brief Test method used to test getTotalDownloadedContacts
     */
    @Test
    public void test_getContactEntryList() throws Exception {
        List<ContactEntry> contactEntryList = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(100);
        contactEntryList.add(contactEntry);
        when(mDbManager.getSearchResult(mDeviceId,"SSS",1,1)).thenReturn(contactEntryList);
        Assert.assertEquals(contactEntryList, mContactsManager.getContactEntryList(mDeviceId,"SSS",1,1));
    }

    /**
     * @brief Test method used to test getTotalDownloadedContacts with deviceId null
     */
    @Test
    public void test_getContactEntryList_deviceIdnull() throws Exception {
        List<ContactEntry> contactEntryList = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(100);
        contactEntryList.add(contactEntry);
        when(mDbManager.getSearchResult(mDeviceId,"SSS",1,1)).thenReturn(contactEntryList);
        Assert.assertNotEquals(contactEntryList, mContactsManager.getContactEntryList(null,"SSS",1,1));
    }

    /**
     * @brief Test method used to test getContactListPosition
     */
    @Test
    public void test_getContactListPosition() throws Exception {
        mContactsManager.getContactListPosition(1);
        Assert.assertEquals(0, mContactsManager.getContactListPosition(1));

    }

    /**
     * @brief Test method used to test getAvailableCharacters
     */
    @Test
    public void test_getAvailableCharacters() throws Exception {
        List<AbcSectionIndex> indexList = new ArrayList<>();
        Assert.assertEquals(indexList, mContactsManager.getAvailableCharacters(mDeviceId));
    }

    /**
     * @brief Test method used to test getAvailableCharacters with deviceId null
     */
    @Test
    public void test_getAvailableCharacters_deviceIdnull() throws Exception {
        List<AbcSectionIndex> indexList = new ArrayList<>();
        Assert.assertEquals(indexList, mContactsManager.getAvailableCharacters(null));
    }

    /**
     * @brief Test method used to test onDecryptionCompleted
     */
    @Test
    public void test_onDecryptionCompleted() throws Exception {
        mContactsManager.onDecryptionCompleted(true);
    }

    /**
     * @brief Test method used to test onDecryptionCompleted mPhoneBookDbInstanceRefreshListener not null
     */
    @Test
    public void test_onDecryptionCompleted_withPhoneBookDbInstanceRefreshListener() throws Exception {
        Field field = ContactsManager.class.getDeclaredField("mPhoneBookDbInstanceRefreshListener");
        field.setAccessible(true);
        IPhoneBookDbDecryptionListener  phoneBookDbInstanceRefreshListener = mock(IPhoneBookDbDecryptionListener.class);
        field.set(mContactsManager, phoneBookDbInstanceRefreshListener);
        mContactsManager.onDecryptionCompleted(true);
    }

    /**
     * @brief Test method used to test onDecryptionCompleted with decryptionStatus false
     */
    @Test
    public void test_onDecryptionCompleted_withDecryptionStatus() throws Exception {
        mContactsManager.onDecryptionCompleted(false);
    }

    /**
     * @brief Test method used to test onDecryptionCancelled
     */
    @Test
    public void test_onDecryptionCancelled() throws Exception {
        mContactsManager.onDecryptionCancelled();
    }

    /**
     * @brief Test method used to test onDecryptionStarted
     */
    @Test
    public void test_onDecryptionStarted() throws Exception {
        mContactsManager.onDecryptionStarted();
    }


    /**
     * @brief Test method used to test decryptionCompletedOperation
     */
    @Test
    public void test_decryptionCompletedOperation() throws Exception {
        ConcurrentHashMap<String, PhonebookStatusData> phonebookStatusDataMap =
                new ConcurrentHashMap<>();
        PhonebookStatusData phonebookStatusData = new PhonebookStatusData();
        phonebookStatusData.setDownloadState(0);
        phonebookStatusDataMap.put("AA", phonebookStatusData);

        Field privateField = mContactsManager.getClass()
                .getDeclaredField("mPhonebookStatusDataMap");
        privateField.setAccessible(true);
        privateField.set(mContactsManager,phonebookStatusDataMap);
        Method method = ContactsManager.class.getDeclaredMethod("decryptionCompletedOperation", boolean.class);
        method.setAccessible(true);
        Field field = mContactsManager.getClass()
                .getDeclaredField("mIsDecryptionCompleted");
        field.setAccessible(true);
        field.set(mContactsManager, true);
        method.invoke(mContactsManager, true);
    }

    /**
     * @brief Test method used to test sendBroadcastToGreyOutShortcut
     */
    @Test
    public void test_sendBroadcastToGreyOutShortcut() throws Exception {
        when(mContactsDataHandler.getNewContactList("DeviceId")).thenReturn(mContactEntry);
        List<Integer> contactsToDelete = new ArrayList<>();
        contactsToDelete.add(1);
        contactsToDelete.add(2);
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add(mDeviceName);
        when(mDbManager.getShortcutListToGreyout(mDeviceId, contactsToDelete)).thenReturn(arrayList);
        Method privateMethod = ContactsManager.class.getDeclaredMethod("sendBroadcastToGreyOutShortcut", String.class, List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager, mDeviceId, contactsToDelete);
    }

    /**
     * @brief Test method used to test sendBroadcastToGreyOutShortcut
     */
    @Test
    public void test_sendBroadcastToGreyOutShortcut_() throws Exception {
        when(mContactsDataHandler.getNewContactList("DeviceId")).thenReturn(mContactEntry);
        List<Integer> contactsToDelete = new ArrayList<>();
        contactsToDelete.add(1);
        contactsToDelete.add(2);
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add(mDeviceName);
        when(mDbManager.getShortcutListToGreyout(mDeviceId, contactsToDelete)).thenReturn(null);
        Method privateMethod = ContactsManager.class.getDeclaredMethod("sendBroadcastToGreyOutShortcut", String.class, List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager, mDeviceId, contactsToDelete);
    }

    /**
     * @brief Test method used to test sendBroadcastToUpdateShortcutInPersonalAccount
     */
    @Test
    public void test_sendBroadcastToUpdateShortcutInPersonalAccount() throws Exception {
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add(mDeviceName);
        Method privateMethod = ContactsManager.class.getDeclaredMethod("sendBroadcastToUpdateShortcutInPersonalAccount", ArrayList.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager, arrayList);
    }

    /**
     * @brief Test method used to test sendBroadcastToUpdateShortcutInPersonalAccount with array list null.
     */
    @Test
    public void test_sendBroadcastToUpdateShortcutInPersonalAccount_withArrayListnull() throws Exception {
        ArrayList<String> arrayList = new ArrayList<>();
        Method privateMethod = ContactsManager.class.getDeclaredMethod("sendBroadcastToUpdateShortcutInPersonalAccount", ArrayList.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager, arrayList);
    }

    /**
     * @brief Test method used to test createExplicitIntent
     */
    @Test
    public void test_createExplicitIntent() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("createExplicitIntent");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager);
    }

    /**
     * @brief Test method used to test createExplicitIntent with resolveInfoList not null
     */
    @Test
    public void test_createExplicitIntent_withResolveInfoList() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("createExplicitIntent");
        privateMethod.setAccessible(true);
        PackageManager value = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(value);
        Intent intent = mock(Intent.class);
        List<ResolveInfo> resolveInfoList = mock(List.class);
        when(value.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO)).thenReturn(resolveInfoList);
        privateMethod.invoke(mContactsManager);
    }

    /**
     * @brief Test method used to test createExplicitIntent
     */
    @Test
    public void test_createExplicitIntent_withContextnull() throws Exception {
        Method privateMethod = ContactsManager.class.getDeclaredMethod("createExplicitIntent");
        privateMethod.setAccessible(true);
        Field field = ContactsManager.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mContactsManager, null);
        privateMethod.invoke(mContactsManager);
    }

    /**
     * @brief Test method used to test notifyPhoneDataDownloadStateChanged
     */
    @Test
    public void test_notifyPhoneDataDownloadStateChanged() throws Exception {
        Method method = ContactsManager.class.getDeclaredMethod("notifyPhoneDataDownloadStateChanged", String.class, int.class);
        method.setAccessible(true);
        method.invoke(mContactsManager, null, 1);
    }

    /**
     * @brief Test method used to test sendPhoneDataDownloadBroadCast
     */
    @Test
    public void test_sendPhoneDataDownloadBroadCast() throws Exception {
        Method method = ContactsManager.class.getDeclaredMethod("sendPhoneDataDownloadBroadCast", String.class, int.class);
        method.setAccessible(true);
        method.invoke(mContactsManager, null, 0);
    }

    /**
     * @brief Test method used to test sendPhoneDataDownloadBroadCast with deviceId not null.
     */
    @Test
    public void test_sendPhoneDataDownloadBroadCast_withDeviceId() throws Exception {
        Method method = ContactsManager.class.getDeclaredMethod("sendPhoneDataDownloadBroadCast", String.class, int.class);
        method.setAccessible(true);
        Field field = ContactsManager.class.getDeclaredField("mMaxLimitPopupShownStatus");
        field.setAccessible(true);
        Map<String, Integer> maxLimitPopupShownStatus = mock(Map.class);
        field.set(mContactsManager, maxLimitPopupShownStatus);
        when(maxLimitPopupShownStatus.containsKey(mDeviceId)).thenReturn(true);
        when(maxLimitPopupShownStatus.get(mDeviceId)).thenReturn(1);
        when(mDbManager.checkCachedContactAvailability(mDeviceId)).thenReturn(true);
        method.invoke(mContactsManager, mDeviceId, 0xF1);
    }

    /**
     * @brief Test method used to test sendPhoneDataDownloadBroadCast with downloadState 0xF2.
     */
    @Test
    public void test_sendPhoneDataDownloadBroadCast_withDownloadState() throws Exception {
        Method method = ContactsManager.class.getDeclaredMethod("sendPhoneDataDownloadBroadCast", String.class, int.class);
        method.setAccessible(true);
        Field field = ContactsManager.class.getDeclaredField("mMaxLimitPopupShownStatus");
        field.setAccessible(true);
        Map<String, Integer> maxLimitPopupShownStatus = mock(Map.class);
        field.set(mContactsManager, maxLimitPopupShownStatus);
        when(maxLimitPopupShownStatus.containsKey(mDeviceId)).thenReturn(true);
        when(maxLimitPopupShownStatus.get(mDeviceId)).thenReturn(1);
        Field field2 = mContactsManager.getClass().getDeclaredField("mProviderManager");
        field2.setAccessible(true);
        ContactsProviderManager providerManager = mock(ContactsProviderManager.class);
        field2.set(mContactsManager, providerManager);
        when(providerManager.getContactsCount(mDeviceId)).thenReturn(1);
        method.invoke(mContactsManager, mDeviceId, 0xF2);
    }

    /**
     * @brief Test method used to test isHfpConnectedForDevice
     */
    @Test
    public void test_isHfpConnectedForDevice() throws Exception {
        List<DeviceData> connectedList = new ArrayList<>();
        mDeviceData.setDeviceId(mDeviceId);
        connectedList.add(mDeviceData);
        when(mIPhoneServiceManager.getConnectedList(DeviceConstants.PROFILE_HFP)).thenReturn(connectedList);
        Method privateMethod = ContactsManager.class.getDeclaredMethod("isHfpConnectedForDevice", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mContactsManager, mDeviceId);
    }

    /**
     * @brief Test method used to test getAbcJumpCharactersList
     */
    @Test
    public void test_getAbcJumpCharactersList() throws Exception {
        List<String> characterList = new ArrayList<>();
        Assert.assertEquals(characterList, mContactsManager.getAbcJumpCharactersList(mDeviceId));
    }

    /**
     * @brief Test method used to test getAbcJumpCharactersList with deviceId null
     */
    @Test
    public void test_getAbcJumpCharactersList_deviceIdnull() throws Exception {
        Assert.assertNull(null, mContactsManager.getAbcJumpCharactersList(null));
    }

    /**
     * @brief Test method used to test getDbDecryptionStatus
     */
    @Test
    public void test_getDbDecryptionStatus() throws Exception {
        Assert.assertEquals(false, mContactsManager.getDbDecryptionStatus());
    }

}
