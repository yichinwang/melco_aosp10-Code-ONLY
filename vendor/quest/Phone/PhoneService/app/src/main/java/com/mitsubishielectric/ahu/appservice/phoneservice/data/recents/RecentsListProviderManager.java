/**
 * @file        RecentsListProviderManager.java
 * @brief       Class used for handling the recents list functions.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.accounts.Account;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * @brief Class used for handling the contact list functions like fetching recent list,
 *        recent list count etc.
 */
public class RecentsListProviderManager {


    /**
     * Used for storing contact selection query.
     */
    private static final String CONTACT_SELECTION_QUERY_FORMAT = " %s IN ( \'%s\', \'%s\' )";

    /**
     * Used for querying recent entries from Android provider DB.
     */
    private static final String RECENTS_SELECTION_QUERY_FORMAT = " %s IN ( \'%s\', \'%s\' ) AND %s > ?";

    /**
     * Used for fetching the recent list.
     */
    private static final String RECENT_FETCH_QUERY = " %s DESC";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_CONTACTNUMBER_INVALID = "mContactNumberCache is invalid!";

    /**
     * Constant value for Tracelog.
     */
    private static final String LOG_DEVICEID = "deviceId =";

    /**
     * Constant vlue for Tracelog.
     */
    private static final String LOG_NULL_CONTACTDATA = "contactData is null!";

    /**
     * Constant value for Tracelog.
     */
    private static final String LOG_SIZE = "size:";

    /**
     * Hash map used for storing the recent contact details.
     */
    private  HashMap<String, RecentData> mContactDetailsCache;

    /**
     * Hash map used for storing the recent contact number list.
     */
    private  HashMap<String, ContactEntry> mContactNumberCache;

    /**
     * Content resolver for recent list.
     */
    private  ContentResolver mContentResolver;

    /**
     * instance of Cyclic Log.
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Context class.
     */
    private final Context mContext;

    /**
     * PhoneServiceUtilities instance.
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Used for storing the id of last fetched recent entry for devices.
     */
    private HashMap<String, Integer> mLastFetchedRecentIdmap = new HashMap<>();

    /**
     * Instance of RecentDbHandler class.
     */
    private RecentDbHandler mRecentDbHandler;


    /**
     * Hashmap used for storing list position.
     */
    private HashMap<Integer, List<Integer>> mListPositionMap = new HashMap<>();

    /**
     * @brief Constructor for RecentsListProviderManager.
     * @param context : Context of the using class.
     */
    public RecentsListProviderManager(Context context) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        if (mContext != null) {
            mPhoneServiceUtilities = new PhoneServiceUtilities(context);
            mContentResolver = mContext.getContentResolver();
            mRecentDbHandler = new RecentDbHandler(mContext);

        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_RLPM_CONSTRUCTOR_CONTEXT_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for getting the Recent list count.
     * @param deviceId : Represents the deviceId of connected device.
     * @return int: Returns the recent list item count.
     */
    public int getRecentsListCount(String deviceId) {
        TraceLog.entryLog();
        int recentsCount = PhoneServiceConstants.CONTACTS_EMPTY;
        try {
            if (deviceId != null) {
                mLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENT_LIST_COUNT_DEVICE_ID, deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
                Account account = new Account(deviceId, PhoneServiceConstants.PACKAGE_PBAPSINK);
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACCOUNT, "account" + account);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "account :" + account);

                Uri uri = CallLog.Calls.CONTENT_URI;
                String sortOrder = String.format(Locale.US, RECENT_FETCH_QUERY, CallLog.Calls.DATE);
                String selectionBuilder = String.format(CONTACT_SELECTION_QUERY_FORMAT,
                        CallLog.Calls.PHONE_ACCOUNT_ID,
                        String.valueOf(account.hashCode()), deviceId);
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SELECTION_BUILDER, selectionBuilder);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "selectionBuilder"
                        + selectionBuilder);
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACCOUNT_HASHCODE, account.hashCode());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "account hashCode:"
                        + account.hashCode());
                if (mContentResolver != null) {
                    Cursor cursor = mContentResolver.query(uri, null, selectionBuilder,
                            null, sortOrder, null);
                    try {
                        if ((cursor != null) && (cursor.moveToFirst())) {
                            recentsCount = cursor.getCount();
                        } else {
                            mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRLC_CURSOR_NULL);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Cursor is null");
                        }
                    } finally {
                        if (cursor != null && !cursor.isClosed()) {
                            cursor.close();
                        }
                    }
                } else {
                    mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRLC_CONTENT_RESOLVER_NULL);
                }
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRLC_DEVICE_ID_NULL);
            }
            mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_GET_RECENTS_LIST_COUNT_RECENTS_COUNT, recentsCount);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recent count:" + recentsCount);
        } catch (SecurityException securityException) {
            TraceLog.exceptionLog("getRecentListCount securityException :",
                    securityException);
            mLogerInstance.error(PhoneServiceLogIds.PS_RLPM_GET_RECENT_LIST_COUNT_SECURITY_EXCEPTION,
                    securityException.getMessage());
        }
        TraceLog.exitLog();
        return recentsCount;
    }

    /**
     * @brief This method is used for fetching the recents list.
     * @param deviceId : Represents the device id.
     * @return ArrayList: Returns the recent data list.
     */
    public List<RecentData> getRecentsCallLogList(String deviceId) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENT_CALL_LOG_LIST_DEVICE_ID, deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        Account account = new Account(deviceId, PhoneServiceConstants.PACKAGE_PBAPSINK);
        mLogerInstance.info(PhoneServiceLogIds.PS_RCM_GET_RECENT_CALL_LOG_LIST_ACCOUNT,
                " account" + account);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "account :" + account);
        int recentsCount = PhoneServiceConstants.INVALID_POSITION_OF_RESULT_SET;
        List<RecentData> recentDataList = new ArrayList<>();
        String sortOrder = String.format(Locale.US, RECENT_FETCH_QUERY, CallLog.Calls._ID);
        if (deviceId != null) {
            Cursor recentCursor = null;
            int lastFetchedRecentId = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
            if (mLastFetchedRecentIdmap.containsKey(deviceId)) {
                lastFetchedRecentId = mLastFetchedRecentIdmap.get(deviceId);
            }
            String[] selectionArg = {String.valueOf(lastFetchedRecentId)};
            mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_GT_RECENTS_CALL_LOG_LIST_ACCOUNT_HASHCODE,
                    account.hashCode());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "account.hashCode :"
                    + account.hashCode());
            String selectionBuilder = String.format(RECENTS_SELECTION_QUERY_FORMAT,
                    CallLog.Calls.PHONE_ACCOUNT_ID, String.valueOf(account.hashCode()), deviceId, CallLog.Calls._ID);
            mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_GT_RECENTS_CALL_LOG_LIST_SELECTION_BUILDER,
                    selectionBuilder);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "selectionBuilder"
                    + selectionBuilder);
            Uri uri = CallLog.Calls.CONTENT_URI.buildUpon()
                    .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_NAME, deviceId)
                    .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_TYPE,
                            PhoneServiceConstants.PACKAGE_PBAPSINK)
                    .build();
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_URI, "uri:" + uri, "Uri:" + uri);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Uri:" + uri);
            try {
                if (mContentResolver != null) {
                    recentCursor = mContentResolver.query(uri, null, selectionBuilder,
                            selectionArg, sortOrder, null);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mLastFetchedRecentId:"
                            + lastFetchedRecentId);
                    mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_GET_RCNT_CALL_LOG_LIST_LAST_FETCH_TIME,
                            String.valueOf(lastFetchedRecentId));
                    if (recentCursor != null) {
                        recentsCount = recentCursor.getCount();
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "recent entries to insert:"
                                + recentsCount);
                        mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_GET_RCNT_CALL_LOG_LIST_RECENTS_COUNT,
                                recentsCount);
                        if (recentCursor.moveToFirst()) {
                            // Delete recent data for device only when mLastFetchedTimeStamp is 0.
                            // Because, mLastFetchedTimeStamp is set to 0 only when device is diconnected.
                            // Once device is disconnected, we are clearing the recent's DB.
                            // For all other case, we won't clear instead,
                            // we insert the last entry only from Android DB
                            if (lastFetchedRecentId == PhoneServiceConstants.DEFAULT_VALUE_ZERO) {
                                mRecentDbHandler.deleteRecentData(deviceId);
                            }
                            do {
                                String callNumber = recentCursor.getString(recentCursor
                                        .getColumnIndex(CallLog.Calls.NUMBER));
                                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                .PS_RLPM_GET_RECENT_CALL_LOG_LIST_CALL_NUMBER,
                                        "callNumber:" + callNumber, Log.INFO);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "callNumber:" + callNumber);

                                RecentData recentData = getContactDetailsFromNumber(deviceId, callNumber);
                                insertRecentData(recentCursor, recentData, deviceId);
                            } while (recentCursor.moveToNext());
                            // Since the cursor itself returns the entries in descending order based on date time,
                            // we are storing date time of first entry
                            if (recentCursor.moveToFirst()) {
                                lastFetchedRecentId
                                        = recentCursor.getInt(recentCursor.getColumnIndex(CallLog.Calls._ID));
                                mLastFetchedRecentIdmap.put(deviceId, lastFetchedRecentId);
                            }
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Latest Fetched Id:"
                                    + lastFetchedRecentId);
                            mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_GET_RCNT_CALL_LOG_LIST_LATEST_FETCHED_TIME,
                                    String.valueOf(lastFetchedRecentId));
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Cursor empty");
                            mLogerInstance.warn(PhoneServiceLogIds.PS_RLPM_GET_RCNT_CALL_LOG_LIST_CURSOR_EMPTY);
                        }
                    } else {
                        // Delete recents Data for the device only when, cursor is null and device is reconnecting
                        if (lastFetchedRecentId == PhoneServiceConstants.DEFAULT_VALUE_ZERO) {
                            mRecentDbHandler.deleteRecentData(deviceId);
                        }
                        mLogerInstance.warn(PhoneServiceLogIds.PS_RCM_GET_RECENT_CALL_LOG_LIST_CURSOR_NULL);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Cursor is null");
                    }
                } else {
                    mLogerInstance.warn(PhoneServiceLogIds.PS_RLPM_GET_RECENTS_CALL_LOG_LIST_CONTENT_RESOLVER_NULL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "ContentResolver is null");
                }
            } finally {
                if (recentCursor != null) {
                    recentCursor.close();
                }
            }

        } else {
            mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRCLL_DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device id is null!");
        }
        recentDataList = getRecentDataFromDb(deviceId);
        TraceLog.exitLog();
        return recentDataList;
    }


    /**
     * @brief This method is used for fetching the recent contact name from number.
     * @param number : Represents the recent call number.
     * @return RecentData: Returns the instance of RecentData.
     */
    public RecentData getContactDetailsFromNumber(String deviceId, String number) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("RLPM getContactDetailsFromNumber");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "number :" + number
                + ", deviceId : " + deviceId);
        RecentData recentData = null;
        if (number != null && !number.isEmpty() && deviceId != null && !deviceId.isEmpty()) {
            //Checks whether the number exists in the Local HashMap
            if (mContactDetailsCache == null) {
                mContactDetailsCache = new HashMap<>();
            } else if (mContactDetailsCache.containsKey(number)) {
                recentData = mContactDetailsCache.get(number);
                if (recentData == null
                        || recentData.getDeviceId() == null
                        || !(recentData.getDeviceId().equals(deviceId))) {
                    recentData = null;
                    mLogerInstance.warn(PhoneServiceLogIds.RLPM_GCDFN_RCNT_DATA_NULL_OR_DVC_ID_MISMATCH);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                 "recent data is null or device id mismatch");
                }
            } else {
                //Do nothing.
            }
            if (recentData == null) {
                recentData = getRecentDetailsFromDb(deviceId, number);
                mLogerInstance.warn(PhoneServiceLogIds
                                            .PHONE_SERVICE_CONTACT_DETAILS_CACHE_IS_INVALID);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mContactDetailsCache is "
                        + "invalid!");
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.RLPM_GCDFN_NMBR_OR_DVC_ID_NULL_OR_EMPTY);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "number or deviceId is null or "
                    + "empty!");
        }
        TraceLog.exitLog();
        return recentData;
    }

    /**
     * @brief This method is used for fetching the recent contact details from database.
     * @param deviceId : device address
     * @param number : Represents the recent call number.
     * @return RecentData: Returns the instance of RecentData.
     */
    @NonNull
    private RecentData getRecentDetailsFromDb(String deviceId, String number) {
        RecentData recentData = new RecentData();
        ContactsDbManager dbManager = ContactsDbManager.getInstance(mContext);
        List<ContactEntry> contactDataList = dbManager.getSearchResultForNumber(deviceId, number, false);
        ContactEntry contactEntry = null;
        if (contactDataList != null && contactDataList.size() > PhoneServiceConstants.COUNT_ZERO) {
            contactEntry = contactDataList.get(PhoneServiceConstants.ARRAY_INDEX_ZERO);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "RecentsListProviderManager getContactDetailsFromNumber contactDataList == null"
                            + " or size is 0 ");
            mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRDFD_CONTACT_DATA_LIST_NULL);
        }

        int marketType = PhoneServiceUtilities.getMarketArea();
        if (contactEntry != null) {
            String displayName = PhoneServiceUtilities.getContactNameForRegion(marketType,
                    contactEntry.getContactName().getGivenName(),
                    contactEntry.getContactName().getFamilyName());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PHONE_SERVICE_CONTACT_DETAILS, "Contact details"
                            + (displayName + " : " + contactEntry.getContactId()), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contact details "
                    + (displayName + " : " + contactEntry.getContactId()));
            recentData.setRecentContactName(displayName);
            recentData.setRecentContactId(contactEntry.getContactId() + PhoneServiceConstants.STRING_EMPTY);
            recentData.setContactId(contactEntry.getContactId());
            recentData.setDeviceId(deviceId);
            mContactDetailsCache.put(number, recentData);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "RecentsListProviderManager getContactDetailsFromNumber contact data == null");
            mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRDFD_CONTACT_DATA_NULL);
        }
        return recentData;
    }

    /**
     * @brief This function is to reset recent list data object entities.
     * @param deviceId : DeviceId
     */
    public void resetRecentDataCache(String deviceId) {
        TraceLog.entryLog();
        mLastFetchedRecentIdmap.remove(deviceId);
        mRecentDbHandler.deleteRecentData(deviceId);
        if (mContactDetailsCache != null) {
            mContactDetailsCache.clear();
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DETAILS_CACHE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mContactDetailsCache is null");
        }

        if (mContactNumberCache != null) {
            mContactNumberCache.clear();
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_NUMBER_CACHE_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mContactNumberCache is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the recent data.
     * @param deviceId : Represents deviceid.
     */
    public void deleteRecentData(String deviceId) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_RCM_DELETE_RECENT_DATA_DEVICE_ID, deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        Uri uri = CallLog.Calls.CONTENT_URI.buildUpon()
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_NAME, deviceId)
                .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_TYPE,
                        PhoneServiceConstants.PACKAGE_PBAPSINK)
                .build();
        ContentResolver contentResolver = mContext.getContentResolver();
        contentResolver.delete(uri, null, null);
        TraceLog.exitLog();
    }


    /**
     * @brief This method is used to insert call log values from Android table to local table.
     * @param cursor : Database query cursor
     * @param recentData : Represents the contact details such as name and id.
     * @param deviceId : Represents the device id value.
     */
    private void insertRecentData(Cursor cursor, RecentData recentData, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        String dateString = "";
        String dateValue = "";
        String contactName = "";
        String contactId = "";
        String date = cursor.getString(cursor.getColumnIndex(CallLog.Calls.DATE));
        String contactNumber = cursor.getString(cursor.getColumnIndex(CallLog.Calls.NUMBER));
        if (date != null) {
            SimpleDateFormat dateTimeFormatter = new SimpleDateFormat(
                    PhoneServiceConstants.DATE_TIME_PATTERN, Locale.getDefault());
            SimpleDateFormat dateFormatter = new SimpleDateFormat(PhoneServiceConstants
                    .DATE_PATTERN, Locale.getDefault());

            dateString = dateTimeFormatter.format(new Date(Long
                    .parseLong(date)));
            dateValue = dateFormatter.format(new Date(Long
                    .parseLong(date)));
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RECENT_DATE_TIMES, dateString,
                    "Recent DateTime:" + dateString
                    + "Date : " + dateValue);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Recent DateTime:" + dateString
                    + "Date : " + dateValue);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.RLPM_IRD_DATE_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Date is null");
        }

        if (recentData != null) {
            if (recentData.getRecentContactName() != null) {
                contactName = recentData.getRecentContactName();
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.RLPM_IRD_CONTACT_NAME_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactName is null");
            }

            if (recentData.getRecentContactId() != null) {
                contactId = recentData.getRecentContactId();
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.RLPM_IRD_CONTACT_ID_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactID is null");
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.RLPM_IRD_RECENT_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "recentData is null");
        }

        if (contactNumber != null) {
            contactNumber = contactNumber.replaceAll(PhoneServiceConstants.SINGLE_HYPHEN,
                    PhoneServiceConstants.EMPTY_CONTACT_NAME);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.RLPM_IRD_CONTACT_NMBR_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactNumber is null");
        }
        int type = cursor.getInt(cursor.getColumnIndex(CallLog.Calls.TYPE));
        ContentValues recentValues = new ContentValues();
        recentValues.put(PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL,
                contactNumber != null ? contactNumber : "");
        recentValues.put(PhoneServiceConstants.RECENT_CONTACT_NAME_COL, contactName);
        recentValues.put(PhoneServiceConstants.RECENT_CALL_DATE_TIME_COL, dateString);
        recentValues.put(PhoneServiceConstants.RECENT_CALL_DATE_COL, dateValue);
        recentValues.put(PhoneServiceConstants.RECENT_CONTACT_ID_COL, contactId);
        recentValues.put(PhoneServiceConstants.RECENT_DEVICE_ID_COL, deviceId);
        recentValues.put(PhoneServiceConstants.RECENT_CALL_TYPE_COL, type);

        mRecentDbHandler.insertRecentData(recentValues);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to retrieve recent values from local table.
     * @param deviceId : Represents the device id value.
     * @return List&lt;RecentData&gt; : Returns the recent data list.
     */
    private List<RecentData> getRecentDataFromDb(String deviceId) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_INSERT_RECENT_DATA_FROM_DB_DEVICE_ID, deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        List<RecentData> recentDetails = new ArrayList<>();
        Cursor recentGroupCursor = mRecentDbHandler.getRecentGroupByData(deviceId);
        try {
            if (recentGroupCursor != null) {
                if (recentGroupCursor.getCount() == PhoneServiceConstants.COUNT_ZERO) {
                    // show message
                    mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IS_EMPTY,
                            "RecentsListProviderManager getRecentDataFromDb is empty");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "; is empty");
                } else {
                    int position = PhoneServiceConstants.DEFAULT_INDEX_ZERO;
                    while (recentGroupCursor.moveToNext()) {
                        String contactName = recentGroupCursor.getString(PhoneServiceConstants
                                .CONTACT_NAME_INDEX);
                        String phoneNumber = recentGroupCursor.getString(
                                PhoneServiceConstants.CONTACT_NUMBER_INDEX);

                        RecentData recentData = new RecentData();
                        recentData.setRecentContactNumber(phoneNumber);

                        if (contactName != null && (contactName.trim().length()
                                != PhoneServiceConstants.DEFAULT_INDEX_ZERO)) {
                            recentData.setRecentContactName(contactName);
                        }
                        recentData.setRecentCallType(
                                recentGroupCursor.getString(PhoneServiceConstants.RECENT_TYPE_INDEX));
                        recentData.setRecentCallDateTime(
                                recentGroupCursor.getString(PhoneServiceConstants.DATE_TIME_INDEX));
                        recentData.setRecentCallDate(
                                recentGroupCursor.getString(PhoneServiceConstants.DATE_INDEX));
                        recentData.setRecentCallLogCount(
                                recentGroupCursor.getString(PhoneServiceConstants.CALL_COUNT_INDEX));
                        recentData.setDeviceId(deviceId);
                        String contactId = recentGroupCursor.getString(PhoneServiceConstants
                                .CONTACT_ID_INDEX);
                        if (contactId != null && !contactId.isEmpty()) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " contactId: "
                                    + contactId);
                            List<Integer> positionList;
                            if (mListPositionMap.get(Integer.valueOf(contactId)) != null) {
                                positionList = mListPositionMap.get(Integer.valueOf(contactId));
                            } else {
                                positionList = new ArrayList<>();
                            }
                            positionList.add(position);
                            mListPositionMap.put(Integer.valueOf(contactId), positionList);
                            ContactEntry contactEntry = null;

                            //Checks whether the number exists in the Local HashMap
                            if (mContactNumberCache == null) {
                                mContactNumberCache = new HashMap<>();
                            } else if (mContactNumberCache.containsKey(contactId)) {
                                contactEntry = mContactNumberCache.get(contactId);
                                if (contactEntry != null) {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Number size:"
                                            + contactEntry.getContactNumbers().size());
                                } else {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactData is null");
                                }
                            } else {
                                mLogerInstance.warn(PhoneServiceLogIds
                                                .PS_RLPM_INSERT_RECENT_DATA_FROM_DB_CONTACT_DETAILS_CACHE_IS_INVALID);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        LOG_CONTACTNUMBER_INVALID);
                            }
                            if (contactEntry == null) {
                                ContactsDbManager contactsDbManager = ContactsDbManager.getInstance(mContext);
                                contactEntry = contactsDbManager.getContactEntryById(contactId, deviceId);
                                mContactNumberCache.put(contactId, contactEntry);
                            }

                            if (contactEntry != null) {
                                recentData.setContactNumDetails(
                                        contactEntry.getContactNumbers());
                                recentData.setContactId(contactEntry.getContactId());

                            } else {
                                mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRDFDB_CONTACT_DATA_NULL);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        LOG_NULL_CONTACTDATA);
                            }
                        } else {
                            mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRDFDB_CONTACT_ID_NULL_OR_EMPTY);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "contactId is null or empty");
                        }
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_SIZE
                                + recentData.getContactNumbers().size());
                        identifyFavorite(recentData);
                        recentDetails.add(recentData);
                        position++;
                    }
                }
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRDFDB_RCNT_GRP_CURSOR_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "recentGroupCursor is null");
            }

        } finally {
            if (recentGroupCursor != null) {
                recentGroupCursor.close();
            }
        }
        TraceLog.exitLog();
        return recentDetails;
    }

    /**
     * @brief Method to identify the favorite number in recent data.
     * @param recentData : recent data item.
     */
    private void identifyFavorite(RecentData recentData) {
        TraceLog.entryLog();
        for (ContactNumber contactNumber : recentData.getContactNumbers()) {
            String hashString = recentData.getRecentContactName() + contactNumber.getNumber()
                    + contactNumber.getType()
                    + PhoneServiceConstants.DEFAULT_PROFILE_ID + recentData.getDeviceId();
            contactNumber.setFavorite(checkIsFavorite(hashString.hashCode(),
                    recentData.getDeviceId(), PhoneServiceConstants.DEFAULT_PROFILE_ID));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether number is favorite or not.
     * @param hashcode : Hashcode for contact
     * @param deviceId : Represents the device id value.
     * @param profileId : Profile id
     * @return boolean : True if number is favorite else false.
     */
    private boolean checkIsFavorite(int hashcode, String deviceId, String profileId) {
        List<FavoriteContactData> favoriteContactDataList = ContactsDbManager
                .getInstance(mContext).getFavoriteContactsForDevice(deviceId,
                        profileId);
        boolean isNumFavorite = false;
        if (favoriteContactDataList != null) {
            for (FavoriteContactData favoriteContact : favoriteContactDataList) {
                if (favoriteContact.hashCode() == hashcode) {
                    isNumFavorite = true;
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "status " + isNumFavorite);
        return isNumFavorite;
    }


    /**
     * @brief To get the  position list for contact id.
     * @return int []  : array of contact positions.
     */
    public int[] getRecentPositionList(int contactId) {
        int[] positionArray = new int[]{};
        List<Integer> positionList = mListPositionMap.get(contactId);
        if (positionList != null) {
            positionArray = positionList.stream().mapToInt(i -> i).toArray();
        }
        return positionArray;
    }

    /**
     * @brief This method is used to retrieve recent values from local table.
     * @param deviceId : Represents the device id value.
     * @param callType : Represents callType.
     * @return List&lt;RecentData&gt; : Returns the recent data list.
     */
    public ArrayList<RecentData> getRecentTypeFromDb(String deviceId, int callType) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_RLPM_INSERT_RECENT_DATA_FROM_DB_DEVICE_ID,
                            deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callType =" + callType);
        ArrayList<RecentData> recentDetails = new ArrayList<>();
        Cursor recentGroupCursor = mRecentDbHandler.getRecentGroupByType(deviceId, callType);
        try {
            if (recentGroupCursor != null) {
                if (recentGroupCursor.getCount() == PhoneServiceConstants.COUNT_ZERO) {
                    // show message
                    mLogerInstance.warn(
                            PhoneServiceLogIds.PHONE_SERVICE_IS_EMPTY,
                            "RecentsListProviderManager getRecentTypeFromDb recentGroupCursor is empty");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "; Recent Cursor based on type is empty");
                } else {
                    int position = PhoneServiceConstants.DEFAULT_INDEX_ZERO;
                    while (recentGroupCursor.moveToNext()) {
                        String contactName = recentGroupCursor.getString(PhoneServiceConstants
                                                                                 .CONTACT_NAME_INDEX);
                        String phoneNumber = recentGroupCursor.getString(
                                PhoneServiceConstants.CONTACT_NUMBER_INDEX);

                        RecentData recentData = new RecentData();
                        recentData.setRecentContactNumber(phoneNumber);

                        if (contactName != null && (contactName.trim().length()
                                != PhoneServiceConstants.DEFAULT_INDEX_ZERO)) {
                            recentData.setRecentContactName(contactName);
                        }
                        recentData.setRecentCallType(
                                recentGroupCursor.getString(PhoneServiceConstants
                                                                    .RECENT_TYPE_INDEX));
                        recentData.setRecentCallDateTime(
                                recentGroupCursor.getString(PhoneServiceConstants.DATE_TIME_INDEX));
                        recentData.setRecentCallDate(
                                recentGroupCursor.getString(PhoneServiceConstants.DATE_INDEX));
                        recentData.setRecentCallLogCount(
                                recentGroupCursor.getString(PhoneServiceConstants
                                                                    .CALL_COUNT_INDEX));
                        recentData.setDeviceId(deviceId);

                        String hashString = recentData.getRecentContactName() + recentData
                                .getRecentContactNumber() + recentData.getRecentCallType()
                                + PhoneServiceConstants.DEFAULT_PROFILE_ID + deviceId;
                        String contactId = recentGroupCursor.getString(PhoneServiceConstants
                                                                               .CONTACT_ID_INDEX);

                        recentData.setIsFavorite(checkIsFavorite(hashString.hashCode(),
                                                                 deviceId, PhoneServiceConstants
                                                                         .DEFAULT_PROFILE_ID));
                        if (contactId != null && !contactId.isEmpty()) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " contactId: "
                                    + contactId);
                            List<Integer> positionList;
                            if (mListPositionMap.get(Integer.valueOf(contactId)) != null) {
                                positionList = mListPositionMap.get(Integer.valueOf(contactId));
                            } else {
                                positionList = new ArrayList<>();
                            }
                            positionList.add(position);
                            mListPositionMap.put(Integer.valueOf(contactId), positionList);
                            ContactEntry contactEntry = null;

                            //Checks whether the number exists in the Local HashMap
                            if (mContactNumberCache == null) {
                                mContactNumberCache = new HashMap<>();
                            } else if (mContactNumberCache.containsKey(contactId)) {
                                contactEntry = mContactNumberCache.get(contactId);
                                if (contactEntry != null) {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Number size:"
                                            + contactEntry.getContactNumbers().size());
                                } else {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactData is null");
                                }
                            } else {
                                mLogerInstance.warn(
                                        PhoneServiceLogIds
                                                .PS_RLPM_INSERT_RECENT_DATA_FROM_DB_CONTACT_DETAILS_CACHE_IS_INVALID);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                             LOG_CONTACTNUMBER_INVALID);
                            }
                            if (contactEntry == null) {
                                ContactsDbManager contactsDbManager = ContactsDbManager.getInstance(mContext);
                                contactEntry = contactsDbManager.getContactEntryById(contactId, deviceId);
                                mContactNumberCache.put(contactId, contactEntry);
                                mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRTFD_CONTACT_DATA_NULL);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                             LOG_NULL_CONTACTDATA);
                            } else {
                                recentData.setContactNumDetails(
                                        contactEntry.getContactNumbers());
                                recentData.setContactId(contactEntry.getContactId());

                            }
                        } else {
                            mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRTFD_CONTACT_ID_NULL_OR_EMPTY);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                         "contactId is null or empty");
                        }
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_SIZE
                                + recentData.getContactNumbers().size());
                        recentDetails.add(recentData);
                        position++;
                    }
                }
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.RLPM_GRTFD_RCNT_GRP_CURSOR_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Cursor based on Recent Type is null");
            }

        } finally {
            if (recentGroupCursor != null) {
                recentGroupCursor.close();
            }
        }
        TraceLog.exitLog();
        return recentDetails;
    }

}
