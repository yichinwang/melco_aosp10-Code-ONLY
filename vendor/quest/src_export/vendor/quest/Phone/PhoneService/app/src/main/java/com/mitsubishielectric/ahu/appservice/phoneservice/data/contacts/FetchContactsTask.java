/**
 * @file        FetchContactsTask.java
 * @brief       This class is used to handle contact fetch operation from Android DB
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.DEFAULT_INDEX_ZERO;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.DEFAULT_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.DEFAULT_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.SPACE;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Async task used to handle contact fetch operations
 */
public class FetchContactsTask extends AsyncTask<Bundle, Void, Bundle> {

    /**
     * Constant value to indicates contact selection in SQLite query
     */
    private static final String CONTACT_SELECTION = "%s > ?";

    /**
     * Constant value to indicates contact selection sort in SQLite query
     */
    private static final String CONTACT_ID_SORT_ORDER_ASC = "%s ASC";

    /**
     * Constant value to indicate contact ID selection from a list
     */
    private static final String CONTACT_ID_SELECTION_FROM_LIST = "%s IN ( %s )";

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance to store Application context
     */
    private Context mContext;

    /**
     * Listener instance to send contact fetch events
     */
    private IContactsFetchEventListener mListener;

    /**
     * Instance used to store last fetch contact id
     */
    private int mLastContactId;

    /**
     * Instance of market area
     */
    private  int mMarketArea;

    private ArrayList<Integer> mContactWithImageList = new ArrayList<>();

    /**
     * Constructor
     * @param context : Application context
     * @param listener : Contacts fetch event listener
     */
    public FetchContactsTask(Context context, IContactsFetchEventListener listener) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mListener = listener;
        mContext = context;
        mMarketArea = PhoneServiceUtilities.getMarketArea();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method for handling the contacts fetch operation
     * @param bundles : Represents information required for fetch operation
     */
    @Override
    protected Bundle doInBackground(Bundle[] bundles) {
        TraceLog.entryLog();
        Bundle result = new Bundle();

        if (bundles != null && bundles.length > DEFAULT_INDEX_ZERO) {
            String deviceId = PhoneServiceConstants.STRING_EMPTY;
            int lastFetchContactId;
            Bundle deviceBundle = bundles[DEFAULT_INDEX_ZERO];
            ArrayList<ContactEntry> phonebookEntries = new ArrayList<>();

            if (deviceBundle != null) {
                deviceId = deviceBundle.getString(PhoneServiceConstants.ContactBundle.DEVICE_ID);
                lastFetchContactId = deviceBundle.getInt(
                        PhoneServiceConstants.ContactBundle.LAST_FETCH_CONTACT_ID);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device : " + deviceId
                        + ", Last contact ID : " + lastFetchContactId);

                if (deviceId != null) {
                    mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_FETCH_CONTACT_TASK_IN_BG_DEVICE_ID,
                            deviceId);
                } else {
                    mLoggerInstance.warn(PhoneServiceLogIds.FCT_DIB_DEVICE_ID_NULL);
                }

                mLastContactId = lastFetchContactId;
                List<ContactEntry> tempList = getPhoneBook(deviceId, lastFetchContactId);

                // Fetch and save contacts from provider
                if (tempList != null && !tempList.isEmpty()) {
                    phonebookEntries.clear();
                    phonebookEntries.addAll(tempList);
                }
            }
            result.putString(PhoneServiceConstants.ContactBundle.DEVICE_ID, deviceId);

            if (!phonebookEntries.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contact list after fetching : "
                        + phonebookEntries.size() + ", last contact id : " + mLastContactId);
                mLoggerInstance.info(PhoneServiceLogIds.PS_FETCH_CONTACT_TASK_INBG_CONTACT_LIST_SIZE_AND_LAST_CNTCT_ID,
                        new Integer[]{phonebookEntries.size(), mLastContactId});
                result.putInt(PhoneServiceConstants.ContactBundle.LAST_FETCH_CONTACT_ID, mLastContactId);
                result.putParcelableArrayList(PhoneServiceConstants.ContactBundle.PHONEBOOK_LIST,
                        phonebookEntries);
            }
        }
        TraceLog.exitLog();
        return result;
    }


    /**
     * @brief Overridden method invoked when contact fetch is completed.
     * @param bundle : Instance of bundle to store the result of contact fetching.
     */
    @Override
    protected void onPostExecute(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null && mListener != null) {
            String deviceId = bundle.getString(
                    PhoneServiceConstants.ContactBundle.DEVICE_ID, PhoneServiceConstants.STRING_EMPTY);
            int lastFetchContactId = bundle.getInt(
                    PhoneServiceConstants.ContactBundle.LAST_FETCH_CONTACT_ID,
                    PhoneServiceConstants.DEFAULT_VALUE);
            ArrayList<ContactEntry> phoneBookList =
                    bundle.getParcelableArrayList(PhoneServiceConstants.ContactBundle.PHONEBOOK_LIST);
            mListener.onContactsFetchCompleted(deviceId, phoneBookList, lastFetchContactId, mContactWithImageList);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.FCT_OPE_BUNDLE_OR_MLISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get Phonebook from provider
     * @param deviceId : Device address
     * @param index : Contact id from which the next fetch has to be happened
     * @return List&lt;ContactEntry&gt;
     */
    private synchronized List<ContactEntry> getPhoneBook(String deviceId, int index) {
        TraceLog.entryLog();

        List<ContactEntry> phoneBookEntries = new ArrayList<>();
        List<Integer> contactIdList = new ArrayList<>();

        if (deviceId != null && !deviceId.trim().isEmpty()) {

            Uri uri = ContactsContract.RawContacts.CONTENT_URI.buildUpon()
                    .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_NAME, deviceId)
                    .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_TYPE,
                            PhoneServiceConstants.PACKAGE_PBAPSINK).build();

            String[] projection = {ContactsContract.RawContacts.CONTACT_ID};
            String selection = String.format(CONTACT_SELECTION,
                    ContactsContract.RawContacts.CONTACT_ID);
            String[] selectionArg = {String.valueOf(index)};
            String sortOrder = String.format(CONTACT_ID_SORT_ORDER_ASC,
                    ContactsContract.RawContacts.CONTACT_ID);

            if (mContext != null && mContext.getContentResolver() != null) {
                Cursor cursor = mContext.getContentResolver().query(uri, projection, selection,
                        selectionArg, sortOrder);
                try {
                    if ((cursor != null) && !cursor.isClosed() && (cursor.getCount()
                            > DEFAULT_INDEX_ZERO)
                            && (cursor.moveToFirst())) {

                        do {
                            int id = cursor.getInt(cursor.getColumnIndex(
                                    ContactsContract.RawContacts.CONTACT_ID));
                            contactIdList.add(id);
                        } while (cursor.moveToNext());
                        // At the end of the loop, need to change index to last index of cursor
                        cursor.moveToLast();
                        mLastContactId = cursor.getInt(cursor.getColumnIndex(
                                ContactsContract.RawContacts.CONTACT_ID));
                    } else {
                        // Cursor does not contain any data,
                        // ie: there is no contacts after the specified ID
                        // No update for RawContacts DB
                        mLoggerInstance.warn(PhoneServiceLogIds.FCT_GPB_CURSOR_NULL_OR_EMPTY);
                    }
                } finally {
                    if (cursor != null && !cursor.isClosed()) {
                        cursor.close();
                    }
                }
                phoneBookEntries = getPhoneBookData(contactIdList);
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mContext or mContext.getContentResolver() is null");
                mLoggerInstance.warn(PhoneServiceLogIds.FCT_GPB_MCONTEXT_OR_MCONTEXT_GET_CONTENT_RESOLVER_NULL);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.FCT_GPB_DEVICE_ID_NULL);
        }

        if (phoneBookEntries != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phonebook list size : "
                    + phoneBookEntries.size());
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_FETCH_CONTACT_TASK_GET_PHN_BOOK_LIST_SIZE,
                    phoneBookEntries.size());
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.FCT_GPB_PHONE_BOOK_ENTRIES_NULL);
        }
        TraceLog.exitLog();

        return phoneBookEntries;
    }

    /**
     * @brief Function used to get phonebook data of contacts in the corresponding contact id list
     * @param contactIdList : Represents list of contact id
     * @return List&lt;ContactEntry&gt;
     */
    private List<ContactEntry> getPhoneBookData(List<Integer> contactIdList) {
        TraceLog.entryLog();
        List<ContactEntry> phoneBookList = new ArrayList<>();
        HashMap<Integer, ContactEntry> phoneBookMap = new HashMap<>();
        if (contactIdList != null && !contactIdList.isEmpty()) {
            int contactIdListSize = contactIdList.size();
            Integer[] rawContacts = new Integer[contactIdListSize];
            rawContacts = contactIdList.toArray(rawContacts);
            String[] projection = null;
            if (mMarketArea == PhoneServiceConstants.MARKET_TYPE_APAC) {
                projection = new String[]{ContactsContract.Data.RAW_CONTACT_ID,
                    ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                    ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                    ContactsContract.Data.DATA5, ContactsContract.Data.DATA7,
                    ContactsContract.Data.DATA8, ContactsContract.Data.DATA9,
                    ContactsContract.Data.DATA11, ContactsContract.Data.DATA15};
            } else {
                projection = new String[]{ContactsContract.Data.RAW_CONTACT_ID,
                    ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1,
                    ContactsContract.Data.DATA2, ContactsContract.Data.DATA3,
                    ContactsContract.Data.DATA5, ContactsContract.Data.DATA15};
            }
            String selection = String.format(CONTACT_ID_SELECTION_FROM_LIST,
                    ContactsContract.Data.RAW_CONTACT_ID,
                    TextUtils.join(",", rawContacts));
            if (mContext != null && mContext.getContentResolver() != null) {

                Cursor cursor = mContext.getContentResolver().query(ContactsContract.Data.CONTENT_URI,
                        projection, selection, null, null);
                try {
                    if (cursor != null && !cursor.isClosed()) {
                        if (cursor.moveToFirst()) {
                            do {
                                ContactEntry contactEntry;
                                int contactId = cursor.getInt(cursor.getColumnIndex(
                                        ContactsContract.Data.RAW_CONTACT_ID));
                                if (phoneBookMap.get(contactId) == null) {
                                    contactEntry = new ContactEntry();
                                } else {
                                    contactEntry = phoneBookMap.get(contactId);
                                }
                                contactEntry.setContactId(contactId);
                                String mimeType = cursor.getString(cursor.getColumnIndex(
                                        ContactsContract.Data.MIMETYPE));
                                switch (mimeType) {
                                    case ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE:
                                        setNameDetails(contactEntry, cursor);

                                        break;
                                    case ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE:
                                        setNumberDetails(contactEntry, cursor);

                                        break;
                                    case ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE:
                                        setContactImage(contactEntry, cursor);
                                        mContactWithImageList.add(contactEntry.hashCode());
                                        break;

                                    default:
                                        break;
                                }
                                phoneBookMap.put(contactId, contactEntry);
                            } while (cursor.moveToNext());
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Cursor is null or closed");
                            mLoggerInstance.warn(PhoneServiceLogIds
                                    .PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_CURSOR_NULL_CLOSED);
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Cursor is empty");
                        mLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_CURSOR_EMPTY);
                    }
                } finally {
                    if (cursor != null && !cursor.isClosed()) {
                        cursor.close();
                    }
                }
            } else  {
                mLoggerInstance.warn(PhoneServiceLogIds
                        .PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_CONTEXT_NULL);
            }
            if (phoneBookMap.size() > PhoneServiceConstants.COUNT_ZERO) {
                phoneBookList.clear();
                phoneBookList.addAll(phoneBookMap.values());
            } else {
                //do nothing.
            }

        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phonebook data size : "
                + phoneBookList.size());

        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_FETCH_CONTACT_TASK_GET_PHN_BOOK_DATA_LIST_SIZE,
                phoneBookList.size());
        TraceLog.exitLog();
        return phoneBookList;
    }

    /**
     * @brief Function used to set ContactName details
     * @param contactEntry : Object of ContactEntry
     * @param cursor : Cursor whose row indicates contact name data
     */
    private void setNameDetails(ContactEntry contactEntry, Cursor cursor) {
        TraceLog.entryLog();
        ContactName name = new ContactName();
        name.setDisplayName(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME)));
        name.setGivenName(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME)));
        name.setFamilyName(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME)));
        name.setMiddleName(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME)));
        if (mMarketArea == PhoneServiceConstants.MARKET_TYPE_APAC) {
            String phoneticFirstName = cursor.getString(cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.StructuredName.PHONETIC_GIVEN_NAME));
            String phoneticMiddleName = cursor.getString(cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.StructuredName.PHONETIC_MIDDLE_NAME));
            String phoneticFamilyName = cursor.getString(cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.StructuredName.PHONETIC_FAMILY_NAME));
            int phoneticNameStyle = cursor.getInt(cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.StructuredName.PHONETIC_NAME_STYLE));
            name.setPhoneticNameStyle(phoneticNameStyle);


            // we are splitting the Phonetic First name if phonetic middle and family name are empty
            // We are doing this because in Android devices all phonetic names are clubbed
            // into one single column in Android database

            if (phoneticMiddleName == null && phoneticFamilyName == null) {
                if (phoneticFirstName != null) {
                    String[] nameSplit = phoneticFirstName.split(SPACE);
                    if (nameSplit != null && nameSplit.length > DEFAULT_INDEX_ZERO) {
                        if (nameSplit.length == DEFAULT_VALUE_ONE) {
                            name.setPhoneticGivenName(nameSplit[DEFAULT_INDEX_ZERO]);
                            name.setPhoneticMiddleName(EMPTY_STRING);
                            name.setPhoneticFamilyName(EMPTY_STRING);
                        } else if (nameSplit.length == DEFAULT_VALUE_TWO) {
                            name.setPhoneticGivenName(nameSplit[DEFAULT_INDEX_ZERO]);
                            name.setPhoneticMiddleName(EMPTY_STRING);
                            name.setPhoneticFamilyName(nameSplit[DEFAULT_VALUE_ONE]);
                        } else if (nameSplit.length > DEFAULT_VALUE_TWO) {
                            name.setPhoneticGivenName(nameSplit[DEFAULT_INDEX_ZERO]);
                            name.setPhoneticMiddleName(nameSplit[DEFAULT_VALUE_ONE]);
                            name.setPhoneticFamilyName(nameSplit[DEFAULT_VALUE_TWO]);
                        } else {
                            //Do nothing.
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phonetic name is empty");
                    mLoggerInstance.warn(PhoneServiceLogIds.FETCH_CONTACT_TASK_PHONETIC_NAME_EMPTY);
                }
            } else {
                name.setPhoneticGivenName(phoneticFirstName);
                name.setPhoneticMiddleName(phoneticMiddleName);
                name.setPhoneticFamilyName(phoneticFamilyName);
            }
        }
        contactEntry.setContactName(name);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set Contact number details
     * @param contactEntry : Instance of contact entry
     * @param cursor : Cursor whose row indicates number data
     */
    private void setNumberDetails(ContactEntry contactEntry, Cursor cursor) {
        ContactNumber number = new ContactNumber();
        number.setType(cursor.getInt(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.TYPE)));
        number.setNumber(cursor.getString(cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.NUMBER)));
        contactEntry.addContactNumber(number);
    }

    /**
     * @brief Method used for setting for contact image.
     * @param entry : Instance of ContactEntry.
     * @param cursor : Instance of Cursor.
     */
    private void setContactImage(ContactEntry entry, Cursor cursor) {
        if (entry != null && cursor != null) {
            byte[] imageByteArray = cursor.getBlob(cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Photo.PHOTO));
            if (imageByteArray != null && imageByteArray.length > PhoneServiceConstants.DEFAULT_VALUE) {
                int lengthBefore =  imageByteArray.length;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "Image size before compression " + lengthBefore);
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageByteArray,
                        PhoneServiceConstants.DEFAULT_VALUE, imageByteArray.length);
                int byteCount = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
                if (bitmap != null) {
                    byteCount = bitmap.getByteCount();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Image bitmap size "
                            + byteCount);
                    ByteArrayOutputStream blob = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG,
                            PhoneServiceConstants.BITMAP_COMPRESSION_QUALITY, blob);
                    imageByteArray = blob.toByteArray();
                } else {
                    mLoggerInstance.warn(PhoneServiceLogIds.FCT_SCI_BITMAP_NULL);
                }
                entry.setContactImage(imageByteArray);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "Image size after compression " + imageByteArray.length);
                mLoggerInstance.info(PhoneServiceLogIds.PS_FETCH_CONTACT_TASK_SET_CONTACT_IMAGE_SIZE_AFTR_COMPRESS,
                        new Integer[]{lengthBefore, byteCount, imageByteArray.length});

            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.FCT_SCI_IMAGE_BYTE_ARRAY_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Entry or cursor is null!git status");
            mLoggerInstance.warn(PhoneServiceLogIds.FCT_SCI_CONTACT_ENTRY_OR_CURSOR_NULL);
        }
    }
}
