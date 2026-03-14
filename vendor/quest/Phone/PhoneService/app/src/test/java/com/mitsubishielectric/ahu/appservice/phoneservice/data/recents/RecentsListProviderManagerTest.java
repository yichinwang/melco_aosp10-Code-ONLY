/**
 * @file        RecentsListProviderManagerTest.java
 * @brief       Class used for testing the recents list functions.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.accounts.Account;
import android.app.Application;
import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.CallLog;
import android.provider.ContactsContract;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class used for testing the recent list functions like fetching recent list, recents list count etc.
 */
@RunWith(RobolectricTestRunner.class)
@PrepareForTest(ContactsDbManager.class)
public class RecentsListProviderManagerTest {

    /**
     * Inatance of RecentsListProviderManager.
     */
    private RecentsListProviderManager mRecentsListProviderManager;

    /**
     * Instance of RecentsListProviderManager used in cases where Context of RecentsListProviderManager is null.
     */
    private RecentsListProviderManager mRecentsListProviderManagerNull;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Represents the device id.
     */
    private String mDeviceId = "9C:5H:CR:5T";

    /**
     * @brief Method that run before @Test method.
     */

    @Mock
    RecentDbHandler mRecentDbHandler;

    /**
     * @brief Private Method used to initialize the data members in RecentsListProviderManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{

        Field privateField=mRecentsListProviderManager.getClass().getDeclaredField(fieldName);

        privateField.setAccessible(true);
        privateField.set(mRecentsListProviderManager,value);

    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        mRecentsListProviderManager = new RecentsListProviderManager(mContext);
        mRecentsListProviderManagerNull = new RecentsListProviderManager(null);
        mRecentDbHandler = mock(RecentDbHandler.class);
    }

    /**
     * @brief Method used for testing recent list count with null value.
     */
    @Test
    public void test_getRecentsListCount_deviceIdnull() {
        mRecentsListProviderManager.getRecentsListCount(null);
    }

    /**
     *  @brief Method used for deleting recent data with device id.
     */
    @Test
    public void test_deleteRecentData_deviceIdWithValue() {
        mRecentsListProviderManager.deleteRecentData(mDeviceId);
    }

    /**
     *  @brief Method used for deleting recent data with device id as null.
     */
    @Test
    public void test_deleteRecentData_deviceIdNull() {
        mRecentsListProviderManager.deleteRecentData(null);
    }

    /**
     * @brief Method used for test getRecentsListCount.
     */
    @Test
    public void test_getRecentsListCount() throws Exception {
        Field field = mRecentsListProviderManager.getClass().getDeclaredField("mContentResolver");
        field.setAccessible(true);
        field.set(mRecentsListProviderManager, mock(ContentResolver.class));
        int result = mRecentsListProviderManager.getRecentsListCount(mDeviceId);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case for test getRecentsCallLogList
     */
    @Test
    public void test_getRecentsCallLogList() throws Exception {
        HashMap<String, Integer> mLastFetchedRecentIdmap = mock(HashMap.class);
        setPrivateField("mLastFetchedRecentIdmap", mLastFetchedRecentIdmap);
        when(mLastFetchedRecentIdmap.containsKey(mDeviceId)).thenReturn(true);
        when(mLastFetchedRecentIdmap.get(mDeviceId)).thenReturn(0);
        mRecentsListProviderManager.getRecentsCallLogList(mDeviceId);
    }

    /**
     * @brief Test case for test getRecentsCallLogList with ContentResolver null
     */
    @Test
    public void test_getRecentsCallLogList_withContentResolvernull() throws Exception {
        HashMap<String, Integer> mLastFetchedRecentIdmap = mock(HashMap.class);
        setPrivateField("mLastFetchedRecentIdmap", mLastFetchedRecentIdmap);
        when(mLastFetchedRecentIdmap.containsKey(mDeviceId)).thenReturn(true);
        when(mLastFetchedRecentIdmap.get(mDeviceId)).thenReturn(0);
        setPrivateField("mContentResolver", null);
        mRecentsListProviderManager.getRecentsCallLogList(mDeviceId);
    }

    /**
     * @brief Test case for test getRecentsCallLogList with recentCursor not null
     */
    @Test
    public void test_getRecentsCallLogList_withRecentCursor() throws Exception {
        HashMap<String, Integer> mLastFetchedRecentIdmap = mock(HashMap.class);
        setPrivateField("mLastFetchedRecentIdmap", mLastFetchedRecentIdmap);
        when(mLastFetchedRecentIdmap.containsKey(mDeviceId)).thenReturn(true);
        when(mLastFetchedRecentIdmap.get(mDeviceId)).thenReturn(0);
        ContentResolver contentResolver = mock(ContentResolver.class);
        setPrivateField("mContentResolver", contentResolver);
        Uri uri = CallLog.Calls.CONTENT_URI.buildUpon()
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_NAME, mDeviceId)
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_TYPE,
                        PhoneServiceConstants.PACKAGE_PBAPSINK)
                .build();
        Account account = new Account(mDeviceId, PhoneServiceConstants.PACKAGE_PBAPSINK);
        String selectionBuilder = String.format(" %s IN ( \'%s\', \'%s\' ) AND %s > ?",
                CallLog.Calls.PHONE_ACCOUNT_ID, String.valueOf(account.hashCode()), mDeviceId, CallLog.Calls._ID);
        String[] selectionArg = {String.valueOf(0)};
        String sortOrder = String.format(Locale.US, " %s DESC", CallLog.Calls._ID);
        Cursor cursor = mock(Cursor.class);
        when(contentResolver.query(uri, null, selectionBuilder,
                selectionArg, sortOrder, null)).thenReturn(cursor);
        mRecentsListProviderManager.getRecentsCallLogList(mDeviceId);
    }

    /**
     * @brief Test case for test resetRecentDataCache
     */
    @Test
    public void test_resetRecentDataCache() throws Exception {
        mRecentsListProviderManager.resetRecentDataCache(mDeviceId);
    }

    /**
     * @brief Test case for test resetRecentDataCache with mContactDetailsCache not null.
     */
    @Test
    public void test_resetRecentDataCache_withContactDetailsCache() throws Exception {
        HashMap<String, RecentData> mContactDetailsCache = mock(HashMap.class);
        setPrivateField("mContactDetailsCache", mContactDetailsCache);
        HashMap<String, ContactEntry> mContactNumberCache = mock(HashMap.class);
        setPrivateField("mContactNumberCache", mContactNumberCache);
        mRecentsListProviderManager.resetRecentDataCache(mDeviceId);
    }

    /**
     * @brief Test case for test deleteRecentData
     */
    @Test
    public void test_deleteRecentData() throws Exception {
        mRecentsListProviderManager.deleteRecentData(mDeviceId);
    }

    /**
     * @brief Test case for test deleteRecentDataSuceess
     */
    @Test
    public void test_deleteRecentData_success() throws Exception {
        mRecentsListProviderManager.deleteRecentData("AAAA");
    }

    /**
     * @brief Test case for test getRecentDataFromDb with mContactNumberCache not null
     */
    @Test
    public void test_getRecentDataFromDb_withContactNumberCache() throws Exception {
        Cursor recentGroupCursor = mock(Cursor.class);
        setPrivateField("mRecentDbHandler", mRecentDbHandler);
        when(mRecentDbHandler.getRecentGroupByData(anyString())).thenReturn(recentGroupCursor);
        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("getRecentDataFromDb", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, mDeviceId);

        when(recentGroupCursor.getCount()).thenReturn(1);
        when(recentGroupCursor.moveToNext()).thenReturn(true, false);
        when(recentGroupCursor.getString(PhoneServiceConstants
                .CONTACT_NAME_INDEX)).thenReturn("Melco");
        when(recentGroupCursor.getString(
                PhoneServiceConstants.CONTACT_NUMBER_INDEX)).thenReturn("9999");
        when(recentGroupCursor.getString(PhoneServiceConstants
                .CONTACT_ID_INDEX)).thenReturn("1111");
        HashMap<String, ContactEntry> mContactNumberCache = mock(HashMap.class);
        setPrivateField("mContactNumberCache", mContactNumberCache);
        Assert.assertNotNull(privateMethod.invoke(mRecentsListProviderManager, mDeviceId));
    }

    /**
     * @brief Test case for test getRecentDataFromDb with mContactNumberCache contains contactId key
     */
    @Test
    public void test_getRecentDataFromDb_withContactNumberCacheContainsKey() throws Exception {
        Cursor recentGroupCursor = mock(Cursor.class);
        setPrivateField("mRecentDbHandler", mRecentDbHandler);
        when(mRecentDbHandler.getRecentGroupByData(anyString())).thenReturn(recentGroupCursor);
        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("getRecentDataFromDb", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, mDeviceId);

        when(recentGroupCursor.getCount()).thenReturn(1);
        when(recentGroupCursor.moveToNext()).thenReturn(true, false);
        when(recentGroupCursor.getString(PhoneServiceConstants
                .CONTACT_NAME_INDEX)).thenReturn("Melco");
        when(recentGroupCursor.getString(
                PhoneServiceConstants.CONTACT_NUMBER_INDEX)).thenReturn("9999");
        when(recentGroupCursor.getString(PhoneServiceConstants
                .CONTACT_ID_INDEX)).thenReturn("1111");
        HashMap<String, ContactEntry> mContactNumberCache = mock(HashMap.class);
        setPrivateField("mContactNumberCache", mContactNumberCache);
        when(mContactNumberCache.containsKey("1111")).thenReturn(true);
        ContactEntry contactEntry = mock(ContactEntry.class);
        when(mContactNumberCache.get("1111")).thenReturn(contactEntry);
        Assert.assertNotNull(privateMethod.invoke(mRecentsListProviderManager, mDeviceId));
    }

    /**
     * @brief Test case for test getRecentDataFromDb with contactId null
     */
    @Test
    public void test_getRecentDataFromDb_withContactIDnull() throws Exception {
        Cursor recentGroupCursor = mock(Cursor.class);
        setPrivateField("mRecentDbHandler", mRecentDbHandler);
        when(mRecentDbHandler.getRecentGroupByData(anyString())).thenReturn(recentGroupCursor);
        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("getRecentDataFromDb", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, mDeviceId);

        when(recentGroupCursor.getCount()).thenReturn(1);
        when(recentGroupCursor.moveToNext()).thenReturn(true, false);
        when(recentGroupCursor.getString(PhoneServiceConstants
                .CONTACT_NAME_INDEX)).thenReturn("Melco");
        when(recentGroupCursor.getString(
                PhoneServiceConstants.CONTACT_NUMBER_INDEX)).thenReturn("9999");
        when(recentGroupCursor.getString(PhoneServiceConstants
                .CONTACT_ID_INDEX)).thenReturn(null);
        Assert.assertNotNull(privateMethod.invoke(mRecentsListProviderManager, mDeviceId));
    }

    /**
     * @brief Test case for test getRecentDataFromDb with recentGroupCursor null.
     */
    @Test
    public void test_getRecentDataFromDb_withRecentGroupCursor() throws Exception {
        setPrivateField("mRecentDbHandler", mRecentDbHandler);
        when(mRecentDbHandler.getRecentGroupByData(mDeviceId)).thenReturn(null);
        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("getRecentDataFromDb", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, mDeviceId);
        Assert.assertNotNull(privateMethod.invoke(mRecentsListProviderManager, mDeviceId));
    }

    /**
     * @brief Test case for test getRecentTypeFromDb with recentGroupCursor null.
     */
    @Test
    public void test_getRecentTypeFromDb_withRecentGroupCursor() throws Exception {
        setPrivateField("mRecentDbHandler", mRecentDbHandler);
        when(mRecentDbHandler.getRecentGroupByType(anyString(), anyInt())).thenReturn(null);
        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("getRecentTypeFromDb", String.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, mDeviceId, 1);
        Assert.assertNotNull(privateMethod.invoke(mRecentsListProviderManager, mDeviceId, 1));

    }

    /**
     * @brief Test case for test getRecentPositionList
     */
    @Test
    public void test_getRecentPositionList() throws Exception {
        int[] position = new int[]{};
        HashMap<Integer, List<Integer>> mListPositionMap = mock(HashMap.class);
        List<Integer> positionList = mock(List.class);
        when(mListPositionMap.get(1)).thenReturn(positionList);
        setPrivateField("mListPositionMap", mListPositionMap);
        Assert.assertNotEquals(position, mRecentsListProviderManager.getRecentPositionList(1));
    }

    /**
     * @brief Test case for test identifyFavorite
     */
    @Test
    public void test_identifyFavorite() throws Exception {
        RecentData recentData = new RecentData();

        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("identifyFavorite", RecentData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, recentData);
    }

    /**
     * @brief Test case for test insertRecentData
     */
    @Test
    public void test_insertRecentData() throws Exception {
        RecentData recentData = new RecentData();
        recentData.setDeviceId(mDeviceId);
        Cursor cursor = mock(Cursor.class);
        when(cursor.getString(cursor.getColumnIndex(CallLog.Calls.DATE))).thenReturn("76774747");
        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("insertRecentData", Cursor.class, RecentData.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, cursor, recentData, mDeviceId);
    }

    /**
     * @brief Test case for test insertRecentData with recentData equals null
     */
    @Test
    public void test_insertRecentData_recentDatanull() throws Exception {
        RecentData recentData = new RecentData();
        recentData.setDeviceId(mDeviceId);
        Cursor cursor = mock(Cursor.class);
        Method privateMethod = mRecentsListProviderManager.getClass()
                .getDeclaredMethod("insertRecentData", Cursor.class, RecentData.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRecentsListProviderManager, cursor, null, mDeviceId);
    }

}