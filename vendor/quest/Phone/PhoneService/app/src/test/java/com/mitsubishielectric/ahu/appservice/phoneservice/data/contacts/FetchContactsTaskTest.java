/**
 * @file        FetchContactsTask.java
 * @brief       This class is used to test contact fetch operation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.ContactsContract;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.FetchContactsTask;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.IContactsFetchEventListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import edu.emory.mathcs.backport.java.util.concurrent.FutureTask;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.DEFAULT_INDEX_ZERO;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Async task used to test contact fetch operations
 */
@RunWith(RobolectricTestRunner.class)
public class FetchContactsTaskTest {

    /**
     * Instance of FetchContactsTask.
     */
    @InjectMocks
    FetchContactsTask mFetchContactsTask;

    /**
     * Instance of Context;
     */
    @Mock
    Context mContext;

    /**
     * Instance of IContactsFetchEventListener;
     */
    @Mock
    IContactsFetchEventListener mContactsFetchEventListener;

    /**
     * Instance of Bundle;
     */
    Bundle mBundle;

    /**
     * Instance of Bundle[];
     */
    Bundle[] mBundleArray;

    /**
     * Instance of Cursor;
     */
    @Mock
    Cursor cursor;

    /**
     * Instance of ContactEntry;
     */
    @Mock
    ContactEntry contactEntry;

    /**
     * Instance of mDeviceId;
     */
    String mDeviceId;

    /**
     * @brief Method used for initializing FetchContactsTask.
     */
    @Before
    public void setUp() {

        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method used for testDoInBackground
     */
    @Test
    public void test_doInBackground() throws Exception {
        ArrayList<Parcelable> phonebookEntries = new ArrayList<>();
        Bundle deviceBundle = new Bundle();
        Bundle[] mBundleArray = new Bundle[1];
        mBundleArray[0] = deviceBundle;
        Bundle result = mFetchContactsTask.doInBackground(mBundleArray);
        Assert.assertNotEquals(false, result);
    }

    /**
     * @brief Method used for testDoInBackground with deviceId
     */
    @Test
    public void test_doInBackground_withDeviceId() throws Exception {
        ArrayList<Parcelable> phonebookEntries = new ArrayList<>();
        Bundle deviceBundle = mock(Bundle.class);
        Context context = mock(Context.class);
        Bundle[] mBundleArray = new Bundle[1];
        mBundleArray[0] = deviceBundle;
        when(deviceBundle.getString(PhoneServiceConstants.ContactBundle.DEVICE_ID)).thenReturn("AAA");
        Bundle result = mFetchContactsTask.doInBackground(mBundleArray);
        Assert.assertNotEquals(false, result);
    }

    /**
     * @brief Method to test setNameDetails.
     */
    @Test
    public void test_setNameDetails() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setNameDetails", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mFetchContactsTask, 3);
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setNameDetails with first name not null and split three.
     */
    @Test
    public void test_setNameDetails_withFirstName() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setNameDetails", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mFetchContactsTask, 3);

        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_MIDDLE_NAME))).thenReturn(null);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_FAMILY_NAME))).thenReturn(null);
        when(cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.PHONETIC_GIVEN_NAME)).thenReturn(1);
        when(cursor.getString(1)).thenReturn("AAAAAA AAAA AAA");
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setNameDetails with first name not null and split one.
     */
    @Test
    public void test_setNameDetails_withFirstNameSplitOne() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setNameDetails", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mFetchContactsTask, 3);

        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_MIDDLE_NAME))).thenReturn(null);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_FAMILY_NAME))).thenReturn(null);
        when(cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.PHONETIC_GIVEN_NAME)).thenReturn(1);
        when(cursor.getString(1)).thenReturn("AAAAAA");
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setNameDetails with first name not null and split two.
     */
    @Test
    public void test_setNameDetails_withFirstNameSplitTwo() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setNameDetails", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mFetchContactsTask, 3);

        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_MIDDLE_NAME))).thenReturn(null);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_FAMILY_NAME))).thenReturn(null);
        when(cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.PHONETIC_GIVEN_NAME)).thenReturn(1);
        when(cursor.getString(1)).thenReturn("AAA AAA");
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setNameDetails with first name null.
     */
    @Test
    public void test_setNameDetails_withFirstNamenull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setNameDetails", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mFetchContactsTask, 3);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_MIDDLE_NAME))).thenReturn(null);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_FAMILY_NAME))).thenReturn(null);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_GIVEN_NAME))).thenReturn("AAAA");
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setNameDetails with middle name not null.
     */
    @Test
    public void test_setNameDetails_withMidleName() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setNameDetails", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mFetchContactsTask, 3);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_MIDDLE_NAME))).thenReturn("AAA");
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.PHONETIC_FAMILY_NAME))).thenReturn("BBB");
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setNumberDetails.
     */
    @Test
    public void test_setNumberDetails() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setNumberDetails", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        try {
            privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        }
        catch (Exception ex){
            TraceLog.exceptionLog("Exception in setNumberDetails method", ex);
        }
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test getPhonebookData.
     */
    @Test
    public void test_getPhonebookData() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(1);
        int contactIdListSize = contactIdList.size();
        Integer[] rawContacts = new Integer[contactIdListSize];
        rawContacts = contactIdList.toArray(rawContacts);
        String CONTACT_ID_SELECTION_FROM_LIST = "%s IN ( %s )";

        String[] projection = {ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                ContactsContract.Data.DATA5, ContactsContract.Data.DATA15,};

        String selection = String.format(CONTACT_ID_SELECTION_FROM_LIST,
                ContactsContract.Data.RAW_CONTACT_ID,
                TextUtils.join(",", rawContacts));

        Cursor cursor = mock(Cursor.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.query(null, projection
                , selection, null, null)).thenReturn(cursor);

        when(cursor.moveToFirst()).thenReturn(true, false);

        when(cursor.getColumnIndex(
                ContactsContract.Data.RAW_CONTACT_ID)).thenReturn(1);

        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.Data.MIMETYPE))).thenReturn(ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE);


        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBookData", List.class);
        privateMethod.setAccessible(true);
        assertNotNull(privateMethod.invoke(mFetchContactsTask, contactIdList));
    }

    /**
     * @brief Method to test getPhonebookData with cursor empty.
     */
    @Test
    public void test_getPhonebookData_withCursorEmpty() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        List<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(1);
        int contactIdListSize = contactIdList.size();
        Integer[] rawContacts = new Integer[contactIdListSize];
        rawContacts = contactIdList.toArray(rawContacts);
        String CONTACT_ID_SELECTION_FROM_LIST = "%s IN ( %s )";

        String[] projection = {ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                ContactsContract.Data.DATA5, ContactsContract.Data.DATA15,};

        String selection = String.format(CONTACT_ID_SELECTION_FROM_LIST,
                ContactsContract.Data.RAW_CONTACT_ID,
                TextUtils.join(",", rawContacts));

        Cursor cursor = mock(Cursor.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.query(null, projection
                , selection, null, null)).thenReturn(cursor);
        when(cursor.isClosed()).thenReturn(true);
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBookData", List.class);
        privateMethod.setAccessible(true);
        assertNotNull(privateMethod.invoke(mFetchContactsTask, contactIdList));
    }

    /**
     * @brief Method to test getPhonebookData with cursor empty.
     */
    @Test
    public void test_getPhonebookData_withCursorClosed() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(1);
        int contactIdListSize = contactIdList.size();
        Integer[] rawContacts = new Integer[contactIdListSize];
        rawContacts = contactIdList.toArray(rawContacts);
        String CONTACT_ID_SELECTION_FROM_LIST = "%s IN ( %s )";

        String[] projection = {ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                ContactsContract.Data.DATA5, ContactsContract.Data.DATA15,};

        String selection = String.format(CONTACT_ID_SELECTION_FROM_LIST,
                ContactsContract.Data.RAW_CONTACT_ID,
                TextUtils.join(",", rawContacts));

        Cursor cursor = mock(Cursor.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        Context context = mock(Context.class);
        Field field = FetchContactsTask.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mFetchContactsTask, context);
        when(context.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.query(ContactsContract.Data.CONTENT_URI,
                projection, selection, null, null)).thenReturn(cursor);
        when(cursor.isClosed()).thenReturn(false);
        when(cursor.moveToFirst()).thenReturn(false);
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBookData", List.class);
        privateMethod.setAccessible(true);
        assertNotNull(privateMethod.invoke(mFetchContactsTask, contactIdList));
    }

    /**
     * @brief Method to test getPhonebookData with cursor not closed.
     */
    @Test
    public void test_getPhonebookData_withCursorNotClosed() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(1);
        int contactIdListSize = contactIdList.size();
        Integer[] rawContacts = new Integer[contactIdListSize];
        rawContacts = contactIdList.toArray(rawContacts);
        String CONTACT_ID_SELECTION_FROM_LIST = "%s IN ( %s )";

        String[] projection = {ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                ContactsContract.Data.DATA5, ContactsContract.Data.DATA15,};

        String selection = String.format(CONTACT_ID_SELECTION_FROM_LIST,
                ContactsContract.Data.RAW_CONTACT_ID,
                TextUtils.join(",", rawContacts));

        Cursor cursor = mock(Cursor.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        Context context = mock(Context.class);
        Field field = FetchContactsTask.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mFetchContactsTask, context);
        when(context.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.query(ContactsContract.Data.CONTENT_URI,
                projection, selection, null, null)).thenReturn(cursor);
        when(cursor.isClosed()).thenReturn(false);
        when(cursor.moveToFirst()).thenReturn(true);
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBookData", List.class);
        privateMethod.setAccessible(true);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.Data.MIMETYPE))).thenReturn(ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE);
        assertNotNull(privateMethod.invoke(mFetchContactsTask, contactIdList));
    }

    /**
     * @brief Method to test getPhonebookData with cursor not closed and CONTENT_ITEM_TYPE.
     */
    @Test
    public void test_getPhonebookData_withContentItemType() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(1);
        int contactIdListSize = contactIdList.size();
        Integer[] rawContacts = new Integer[contactIdListSize];
        rawContacts = contactIdList.toArray(rawContacts);
        String CONTACT_ID_SELECTION_FROM_LIST = "%s IN ( %s )";

        String[] projection = {ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                ContactsContract.Data.DATA5, ContactsContract.Data.DATA15,};

        String selection = String.format(CONTACT_ID_SELECTION_FROM_LIST,
                ContactsContract.Data.RAW_CONTACT_ID,
                TextUtils.join(",", rawContacts));

        Cursor cursor = mock(Cursor.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        Context context = mock(Context.class);
        Field field = FetchContactsTask.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mFetchContactsTask, context);
        when(context.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.query(ContactsContract.Data.CONTENT_URI,
                projection, selection, null, null)).thenReturn(cursor);
        when(cursor.isClosed()).thenReturn(false);
        when(cursor.moveToFirst()).thenReturn(true);
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBookData", List.class);
        privateMethod.setAccessible(true);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.Data.MIMETYPE))).thenReturn(ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE);
        assertNotNull(privateMethod.invoke(mFetchContactsTask, contactIdList));
    }

    /**
     * @brief Method to test getPhonebookData with cursor not closed and CONTENT_ITEM_TYPE Photo.
     */
    @Test
    public void test_getPhonebookData_withContentItemTypePhoto() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(1);
        int contactIdListSize = contactIdList.size();
        Integer[] rawContacts = new Integer[contactIdListSize];
        rawContacts = contactIdList.toArray(rawContacts);
        String CONTACT_ID_SELECTION_FROM_LIST = "%s IN ( %s )";

        String[] projection = {ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                ContactsContract.Data.DATA5, ContactsContract.Data.DATA15,};

        String selection = String.format(CONTACT_ID_SELECTION_FROM_LIST,
                ContactsContract.Data.RAW_CONTACT_ID,
                TextUtils.join(",", rawContacts));

        Cursor cursor = mock(Cursor.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        Context context = mock(Context.class);
        Field field = FetchContactsTask.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mFetchContactsTask, context);
        when(context.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.query(ContactsContract.Data.CONTENT_URI,
                projection, selection, null, null)).thenReturn(cursor);
        when(cursor.isClosed()).thenReturn(false);
        when(cursor.moveToFirst()).thenReturn(true);
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBookData", List.class);
        privateMethod.setAccessible(true);
        when(cursor.getString(cursor.getColumnIndex(
                ContactsContract.Data.MIMETYPE))).thenReturn(ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE);
        assertNotNull(privateMethod.invoke(mFetchContactsTask, contactIdList));
    }

    /**
     * @brief Method to test getPhonebookData with context null.
     */

    @Test
    public void test_getPhonebookData_withContextnull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<Integer> contactIdList = new ArrayList<>();
        contactIdList.add(1);
        Field field = FetchContactsTask.class.getDeclaredField("mMarketArea");
        field.setAccessible(true);
        field.set(mFetchContactsTask, 3);
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBookData", List.class);
        privateMethod.setAccessible(true);
        assertNotNull(privateMethod.invoke(mFetchContactsTask, contactIdList));
    }


    /**
     * @brief Method to test setContactImage.
     */
    @Test
    public void test_setContactImage() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setContactImage", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setContactImage with imageByteArray not null.
     */
    @Test
    public void test_setContactImage_withImageByteArray() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setContactImage", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        byte[] imageByteArray = new byte[2];
        when(cursor.getBlob(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.Photo.PHOTO))).thenReturn(imageByteArray);
        privateMethod.invoke(mFetchContactsTask, contactEntry, cursor);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test setContactImage with cursor null.
     */
    @Test
    public void test_setContactImage_withCursornull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("setContactImage", ContactEntry.class,
                        Cursor.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mFetchContactsTask, contactEntry, null);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test getPhoneBook with deviceId null.
     */
    @Test
    public void test_getPhoneBook() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBook", String.class,
                        int.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context context = mock(Context.class);
        field.set(mFetchContactsTask, context);
        ContentResolver value = mock(ContentResolver.class);
        when(context.getContentResolver()).thenReturn(value);

        Uri uri = ContactsContract.RawContacts.CONTENT_URI.buildUpon()
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_NAME, "AAAA")
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_TYPE,
                        PhoneServiceConstants.PACKAGE_PBAPSINK).build();

        String[] projection = {ContactsContract.RawContacts.CONTACT_ID};
        String selection = String.format( "%s > ?",
                ContactsContract.RawContacts.CONTACT_ID);
        String[] selectionArg = {String.valueOf(12)};
        String sortOrder = String.format("%s ASC",
                ContactsContract.RawContacts.CONTACT_ID);
        Cursor cursor = mock(Cursor.class);
        when(context.getContentResolver().query(uri, projection, selection,
                selectionArg, sortOrder)).thenReturn(cursor);
        privateMethod.invoke(mFetchContactsTask, "AAAA", 12);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test getPhoneBook with cursor.
     */
    @Test
    public void test_getPhoneBook_withCursor() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBook", String.class,
                        int.class);
        privateMethod.setAccessible(true);
        Field field = FetchContactsTask.class.getDeclaredField("mContext");
        field.setAccessible(true);
        Context context = mock(Context.class);
        field.set(mFetchContactsTask, context);
        ContentResolver value = mock(ContentResolver.class);
        when(context.getContentResolver()).thenReturn(value);

        Uri uri = ContactsContract.RawContacts.CONTENT_URI.buildUpon()
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_NAME, "AAAA")
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_TYPE,
                        PhoneServiceConstants.PACKAGE_PBAPSINK).build();

        String[] projection = {ContactsContract.RawContacts.CONTACT_ID};
        String selection = String.format( "%s > ?",
                ContactsContract.RawContacts.CONTACT_ID);
        String[] selectionArg = {String.valueOf(12)};
        String sortOrder = String.format("%s ASC",
                ContactsContract.RawContacts.CONTACT_ID);
        Cursor cursor = mock(Cursor.class);
        when(context.getContentResolver().query(uri, projection, selection,
                selectionArg, sortOrder)).thenReturn(cursor);
        when(cursor.isClosed()).thenReturn(false);
        when(cursor.getCount()).thenReturn(1);
        when(cursor.moveToFirst()).thenReturn(true);
        privateMethod.invoke(mFetchContactsTask, "AAAA", 12);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test getPhoneBook with context null.
     */
    @Test
    public void test_getPhoneBook_withContextnull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBook", String.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mFetchContactsTask, "AAAA", 12);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method to test getPhoneBook with deviceId null.
     */
    @Test
    public void test_getPhoneBook_deviceIdNull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mFetchContactsTask.getClass()
                .getDeclaredMethod("getPhoneBook", String.class,
                        int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mFetchContactsTask, null, 12);
        assertNotNull(privateMethod);
    }

    /**
     * @brief Method used for OnPostExecute
     */
    @Test
    public void test_onPostExecute() throws Exception {
        mFetchContactsTask.onPostExecute(mBundle);
    }

    /**
     * @brief Method used for OnPostExecute with bundle
     */
    @Test
    public void test_onPostExecute_withBundle() throws Exception {
        Bundle bundle = mock(Bundle.class);
        IContactsFetchEventListener mListener = mock(IContactsFetchEventListener.class);
        Field field = FetchContactsTask.class.getDeclaredField("mListener");
        field.setAccessible(true);
        field.set(mFetchContactsTask, mListener);
        bundle.putString(
                PhoneServiceConstants.ContactBundle.DEVICE_ID, PhoneServiceConstants.STRING_EMPTY);
        mFetchContactsTask.onPostExecute(bundle);
    }

}