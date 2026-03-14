/**
 * @file        ContactsDbManager.java
 * @brief       This class is used to manage all phonebook DB operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class is used manage all DB operations
 */
public class ContactsDbManager implements ISaveContactsTaskEventListener {

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DEVICE_ID = "deviceId ";

    /**
     * Static instance used to represent ContactManager
     */
    private static ContactsDbManager sInstance;

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance to store Application context
     */
    private Context mContext;

    /**
     * Instance of ContactsDbHelper to perform Db operations
     */
    private ContactsDbHelper mContactsDbHelper;

    /**
     * Map of async task to perform contact save operations
     */
    private ConcurrentHashMap<String, SavePhoneBookTask> mSaveTaskMap = new ConcurrentHashMap<>();

    /**
     * Listener instance to notify save complete event
     */
    private ISaveContactsTaskEventListener mListener;

    /**
     * HashMap instance to store save task count started for each device
     */
    private HashMap<String, List<AbcSectionIndex>> mAbcSectionIndexHashMap;

    /**
     * HashMap instance to store character list for each device
     */
    private HashMap<String, List<String>> mAbcCharListHashMap;

    /**
     * Existing contact list entries.
     */
    private HashMap<String, List<ContactEntry>> mExistingContactListHashMap;

    /**
     * @brief Constructor
     * @param context : Application context
     */
    private ContactsDbManager(Context context) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        setContactsDbHelper();
        mAbcSectionIndexHashMap = new HashMap<>();
        mAbcCharListHashMap = new HashMap<>();
        mExistingContactListHashMap = new HashMap<>();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting ContactsDbHelper.
     */
    private void setContactsDbHelper() {
        TraceLog.entryLog();
        mContactsDbHelper = ContactsDbHelper.getDbInstance(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for resetting ContactsDbHelper.
     */
    public void resetContactsDbHelper() {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_RESET_DBHELPER_NEW_INSTANCE);
        ContactsDbHelper.resetDbHelperInstance(mContext);
        mContactsDbHelper = ContactsDbHelper.getDbInstance(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Status function to get the instance of ContactDbManager
     * @param context : Application context
     * @return ContactsDbManager instance
     */
    public static synchronized ContactsDbManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new ContactsDbManager(context);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Function used to set listener instance
     * @param listener : Listener instance to send notifications
     */
    public void setListener(ISaveContactsTaskEventListener listener) {
        mListener = listener;
    }

    /**
     * @brief Function used to check the cached contact availability for a device.
     * @param accountName : Device address
     * @return boolean: TRUE if available, else FALSE
     */
    public boolean checkCachedContactAvailability(String accountName) {
        TraceLog.entryLog();
        boolean status = false;
        if (mContactsDbHelper != null) {
            status = mContactsDbHelper.checkCachedContactAvailability(accountName);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Status = " + status);
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_CACHED_CONTACT_AVAILABILITY,
                    status);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_CCCA_MCONTACTS_DB_HELPER_NULL);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function called when the device connection status changed
     * @param deviceId : Device address
     * @param connectionStatus : Bluetooth connection status.
     */
    public void notifyPbapProfileStatusChanged(String deviceId, int connectionStatus) {
        TraceLog.entryLog();
        if (mContactsDbHelper != null) {
            boolean isExistingAccount = mContactsDbHelper.checkAccountExistance(deviceId);
            if (connectionStatus == BluetoothProfile.STATE_CONNECTED) {
                if (!isExistingAccount) {
                    mContactsDbHelper.addAccount(deviceId);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Account entry already available");
                    mLoggerInstance.info(PhoneServiceLogIds
                                    .PHONE_SERVICE_CONTACT_DB_MANAGER_ACCOUNT_IS_ALREADY_AVAILABLE,
                            "PhoneService ContactsDbManager Account entry already available");
                }
            } else if (connectionStatus == BluetoothProfile.STATE_DISCONNECTED) {
                if (mSaveTaskMap != null && mSaveTaskMap.containsKey(deviceId)
                        && mSaveTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                    mSaveTaskMap.get(deviceId).cancel(true);
                    mSaveTaskMap.remove(deviceId);
                }
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CDM_NPPSC_INVALID_CONNECTION_STATUS);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_NPPSC_MCONTACTS_DB_HELPER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to call DB function to insert data
     * @param contactEntryList : Contact list insert to the DB
     * @param accountName : Device address
     * @param imageList : list of contacts with images
     */
    public void insertPhoneBookEntries(ArrayList<ContactEntry> contactEntryList,
                                       String accountName, ArrayList<Integer> imageList) {
        TraceLog.entryLog();
        if (mSaveTaskMap != null) {
            if (mSaveTaskMap.containsKey(accountName)
                    && mSaveTaskMap.get(accountName).getStatus() != AsyncTask.Status.FINISHED) {
                mSaveTaskMap.get(accountName).cancel(true);
            }
            mSaveTaskMap.put(accountName, new SavePhoneBookTask(mContext, this));
            Bundle bundle = new Bundle();
            bundle.putString(PhoneServiceConstants.ContactBundle.DEVICE_ID, accountName);
            bundle.putParcelableArrayList(PhoneServiceConstants.ContactBundle.PHONEBOOK_LIST,
                    contactEntryList);
            bundle.putIntegerArrayList(PhoneServiceConstants.ContactBundle.IMAGE_LIST,
                    imageList);

            if (mSaveTaskMap.containsKey(accountName)) {
                mSaveTaskMap.get(accountName).execute(bundle);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_IPBE_MSAVE_TASK_MAP_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function called to get the cached contact list of the specified device
     * @param deviceId : Device address
     * @return List&lt;ContactEntry&gt;: Represents cached contact list
     */
    public List<ContactEntry> getCachedContactList(String deviceId) {
        int marketType = PhoneServiceUtilities.getMarketArea();
        int countryCode = PhoneServiceUtilities.getCountryCode();
        List<ContactEntry> existingContactEntries = new ArrayList<>();
        if (mContactsDbHelper != null) {
            existingContactEntries = mContactsDbHelper.getExistingContactList(deviceId, marketType, countryCode);
            if (!existingContactEntries.isEmpty()) {
                mExistingContactListHashMap.put(deviceId, existingContactEntries);
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CDM_GCCL_ECE_NULL);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GCCL_MCONTACTS_DB_HELPER_NULL);
        }
        return new ArrayList<>(existingContactEntries);
    }

    /**
     * @brief Function called to get the contact list of the specified device
     * @param deviceId : Device address
     * @return List&lt;ContactEntry&gt;: Represents cached contact list
     */
    private List<ContactEntry> getContactList(String deviceId) {
        TraceLog.entryLog();
        List<ContactEntry> contactList = new ArrayList<>();
        if (!mExistingContactListHashMap.isEmpty()
                && mExistingContactListHashMap.containsKey(deviceId)) {
            contactList = mExistingContactListHashMap.get(deviceId);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GE_CONTACTS_NULL, deviceId);
        }
        TraceLog.exitLog();
        return new ArrayList<>(contactList);
    }

    /**
     * @brief Function executed to remove deleted contacts from Raw contacts table
     * @param deviceId : Device address
     * @param contactsToDelete : list of contact hashcode to delete
     */
    public void removeDeletedContacts(String deviceId, List<Integer> contactsToDelete) {

        if (mContactsDbHelper != null) {
            mContactsDbHelper.removeDeletedContacts(deviceId, contactsToDelete);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_RDC_MCONTACTS_DB_HELPER_NULL);
        }
    }

    /**
     * @brief Function executed to remove deleted contacts from Data Table
     * @param contactsToDelete : list of contact ids to delete
     */
    public void removeContactsFromData(List<Integer> contactsToDelete) {
        if (mContactsDbHelper != null) {
            mContactsDbHelper.removeContactsFromData(contactsToDelete);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACTS_DB_MANAGER_REMOVE_CONTACTS_FROM_DATA_DBHELPER_NULL);
        }
    }

    /**
     * @brief Function executed to remove deleted contacts from DB
     * @param deviceId : Device address
     * @param contactsHashcode : list of contact id to delete
     * @return List&lt;ContactEntry&gt;: list of contact ids to delete
     */
    public ArrayList<Integer> getContactIdForHashcode(String deviceId, List<Integer> contactsHashcode) {
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_GET_CONTACT_IDS_PARAM_DEVICE_ID,
                deviceId);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_GET_CONTACT_IDS_PARAM_CONTACT_LIST,
                contactsHashcode.toString());
        ArrayList<Integer> contactIdList = new ArrayList<>();
        if (mContactsDbHelper != null) {
            contactIdList = mContactsDbHelper.getContactIdListFromHashcode(deviceId, contactsHashcode);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_GET_CONTACT_IDS_DBHELPER_NULL);
        }
        return contactIdList;
    }

    /**
     * @brief Function executed to get shortcut list to greyout
     * @param deviceId : Device address
     * @param contactsToDelete : list of contact hashcode to delete
     * @return List&lt;ContactEntry&gt;: list of shortcut ids to greyout
     */
    public ArrayList<String> getShortcutListToGreyout(String deviceId, List<Integer> contactsToDelete) {
        ArrayList<String> shortcutIdList = new ArrayList<>();
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_GET_SHORTCUT_FOR_GRAYOUT_PARAM_DEVICE_ID,
                deviceId);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_GET_SHORTCUT_FOR_GRAYOUT_PARAM_CONTACT_LIST,
                contactsToDelete.toString());
        if (mContactsDbHelper != null) {
            shortcutIdList = mContactsDbHelper.getShortcutListToGreyout(deviceId, contactsToDelete);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_GET_SHORTCUT_FOR_GRAYOUT_DBHELPER_NULL);
        }
        return shortcutIdList;
    }

    /**
     * @brief Function used to delete phonebook of the specified device
     * @param deviceId : Device address
     */
    public void deletePhoneData(String deviceId) {
        if (deviceId != null && mContactsDbHelper != null) {
            EncryptionUtils encryptionUtils = new EncryptionUtils();
            mContactsDbHelper.removeAccount(deviceId);
            mContactsDbHelper.deletePhoneData(deviceId);
            encryptionUtils.encryptDatabase(PhoneServiceConstants.PATH_TO_PHONE_DB,
                    PhoneServiceConstants.PATH_TO_ENC_PHONE_DB);
            if (mAbcSectionIndexHashMap != null && mAbcSectionIndexHashMap.containsKey(deviceId)) {
                mAbcSectionIndexHashMap.remove(deviceId);
                mLoggerInstance.info(PhoneServiceLogIds
                        .CONTACT_DB_MANAGER_ABC_JUMP_CHARACTERS_REMOVED_FOR_DEVICE, deviceId);
            }
            //Fix for CACDF-73813
            //Remove abc character list when Index list is removed
            if (mAbcCharListHashMap != null && mAbcCharListHashMap.containsKey(deviceId)) {
                mAbcCharListHashMap.remove(deviceId);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CDBM_DPD_CHAR_LIST_REMOVED_FOR_DEVICE,
                        deviceId);
            }
            //Remove cached contact list
            if (mExistingContactListHashMap != null && mExistingContactListHashMap.containsKey(deviceId)) {
                mExistingContactListHashMap.remove(deviceId);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CDBM_DPD_CCL_LIST_REMOVED_FOR_DEVICE,
                        deviceId);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_DPD_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Method to fetch the favorite contacts from db.
     * @param deviceId : Device id .
     * @param profileId : User profile id.
     * @return List&lt;FavoriteContactData&gt;:  List of favorite contacts.
     */
    public List<FavoriteContactData>  getFavoriteContactsForDevice(String deviceId,
                                                                   String profileId) {
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        if (mContactsDbHelper != null) {
            favoriteContactDataList = mContactsDbHelper.getFavoriteContactsFromTable(deviceId,
                    profileId, false);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GFCFD_MCONTACTS_DB_HELPER_NULL);
        }
        return favoriteContactDataList;
    }

    /**
     * @brief Function called when the contacts are saved to DB
     * @param deviceId : Device address
     * @param list : Contact list which is saved to DB
     */
    @Override
    public void onContactsSavedToDb(String deviceId, List<ContactEntry> list) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Device : " + deviceId
                + ", Phonebook size : " + list.size());
        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_CONTACT_SAVED_TO_DB_DEV_ID,
                    deviceId);
            if (mListener != null) {
                mListener.onContactsSavedToDb(deviceId, list);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_OCSTD_DEVICE_ID_NULL);
        }
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_CONTACT_SAVED_TO_DB_LIST_SIZE,
                list.size());

        TraceLog.exitLog();
    }

    /**
     *  @brief To get the search list based on search text.
     *  @param deviceId : Represents the device id.
     *  @param searchText : Represents the search text.
     *  @param searchType : Represents the type of search.
     *  @param marketArea : Represents the market area.
     * @return List&lt;ContactEntry&gt;: List of ContactEntry.
     */
    public List<ContactEntry> getSearchResult(String deviceId, String searchText, int searchType,
                                              int marketArea) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICE_ID + deviceId
                + ", searchText " + searchText + ", searchType " + searchType + ", market area = " + marketArea);
        List<ContactEntry> searchResult = new ArrayList<>();
        if (deviceId != null && searchText != null && mContactsDbHelper != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_DEV_ID,
                    deviceId);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PS_CONTACT_DB_MANAGER_GET_SRCH_RESULT_SEARCH_TEXT, searchText, Log.INFO);
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_SEARCH_TYPE,
                    searchType);
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_MARKET_AREA,
                    marketArea);
            searchResult = mContactsDbHelper.getSearchResult(deviceId, searchText,
                    searchType);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GSR_DEVICE_ID_OR_SEARCH_TEXT_NULL);
        }

        TraceLog.exitLog();
        return searchResult;
    }

    /**
     * @brief To get the list position for contact id.
     * @return int  : contact position in list.
     */
    public  int getContactListPosition(int contactId) {
        int position = PhoneServiceConstants.INVALID_POSITION_OF_RESULT_SET;
        if (mContactsDbHelper != null) {
            position = mContactsDbHelper.getContactListPosition(contactId);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GCLP_MCONTACTS_DB_HELPER_NULL);
        }
        return position;
    }

    /**
     * @brief Method to update contact image.
     * @param contactImage : contact image
     * @param hashCode  : contact hashcode
     */
    public void updateContactImage(byte[] contactImage, int hashCode) {
        Bundle bundle = new Bundle();
        bundle.putByteArray(PhoneServiceConstants.ContactBundle.IMAGE_ARRAY, contactImage);
        bundle.putInt(PhoneServiceConstants.ContactBundle.HASH_CODE, hashCode);
        new UpdateContactImageTask(mContext).execute(bundle);
    }

    /**
     * @brief Method to get contact data for given contact id
     * @param contactId : Id of contact
     * @param deviceId : Represents the id of device
     * @return ContactEntry : ContactData for the respective contact Id
     */
    @Nullable
    public ContactEntry getContactEntryById(String contactId, String deviceId) {
        TraceLog.entryLog();
        ContactEntry contactEntry = null;
        ContactName contactName;
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_CONTACT_DATA_BY_ID_PARAMS,
                "contactId = " + contactId + ", deviceId = " + deviceId);
        if (mContactsDbHelper != null) {
            Cursor cursor = mContactsDbHelper.getContactEntryById(deviceId, contactId);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.moveToFirst()) {
                        contactEntry = new ContactEntry();
                        contactName = new ContactName();
                        int id = cursor.getInt(cursor.getColumnIndex(PhoneConstants.DataColumn.RAW_CONTACT_ID));
                        String displayName = cursor.getString(cursor
                                .getColumnIndex(PhoneServiceConstants.RawContactsColumn
                                        .DISPLAY_NAME));
                        contactName.setDisplayName(displayName);
                        contactEntry.setContactName(contactName);
                        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                        .PS_GET_CONTACT_DATA_BY_ID_DETAILS,
                                "id = " + id + ", displayName = " + displayName, Log.INFO);
                        do {
                            String mimeType = cursor.getString(cursor.getColumnIndex(
                                    PhoneConstants.DataColumn.MIME_TYPE));

                            if (ContactsContract.CommonDataKinds.Phone
                                    .CONTENT_ITEM_TYPE.equals(mimeType)) {
                                String phoneNumber = cursor.getString(cursor
                                        .getColumnIndex(PhoneConstants.DataColumn.DATA1));
                                int contactType = cursor.getInt(cursor
                                        .getColumnIndex(PhoneConstants.DataColumn.DATA2));

                                ContactNumber contactNumber = new ContactNumber();
                                contactNumber.setNumber(phoneNumber);
                                contactNumber.setType(contactType);
                                contactNumber.setFavorite(cursor.getInt(cursor.getColumnIndex(
                                        PhoneConstants.DataColumn.IS_FAVORITE))
                                        == PhoneServiceConstants.COUNT_ONE);
                                contactEntry.addContactNumber(contactNumber);
                                contactEntry.setContactId(id);
                                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                .PS_GET_CONTACT_DATA_BY_ID_NUMBER_DETAILS,
                                        "mimeType = " + mimeType + ", contactNumber = "
                                                + contactNumber, Log.INFO);
                            } else {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "Mime type is not number!");
                            }
                        } while (cursor.moveToNext());
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                "cursor == null");
                        mLoggerInstance.warn(PhoneServiceLogIds.CDM_GCEBI_CURSOR_MOVE_TO_NEXT);
                    }
                } else {
                    mLoggerInstance.warn(PhoneServiceLogIds.CDM_GCEBI_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GCEBI_MCONTACTS_DB_HELPER_NULL);
        }
        // CACDF-76678 : Sorting contact numbers based phone number type
        ContactsSortingManager sortingManager = ContactsSortingManager.getInstance();
        sortingManager.sortContactNumbersByType(contactEntry);
        TraceLog.exitLog();
        return contactEntry;
    }

    /**
     * @brief Method to query next available keys of contact names based on the search text
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text
     * @param marketArea : Represents the market area
     * @return char[] : an array of characters
     */
    public char[] getNextAvailableKeysOfContactNames(String deviceId, String searchText, int marketArea) {
        TraceLog.entryLog();
        char[] nextAvailableCharacters = null;
        if (mContactsDbHelper != null) {
            int startIndex = searchText.length() + PhoneServiceConstants.CONST_CONTACT_NAME_NEXT_CHAR_START_INDEX;
            int numberOfCharacters = PhoneServiceConstants.CONST_NUMBER_OF_NEXT_AVAILABLE_CHARS_TO_FETCH;
            nextAvailableCharacters = mContactsDbHelper.getNextAvailableCharactersOfContactNames(deviceId,
                    searchText, startIndex, numberOfCharacters, marketArea);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GNAKOCN_MCONTACTS_DB_HELPER_NULL);
        }
        TraceLog.exitLog();
        return nextAvailableCharacters;
    }

    /**
     *  @brief To get the search list based on phone number and device id.
     *  @param deviceId : Represents the device id.
     *  @param number : Represents the phone number.
     *  @param isShortcut : boolean flag for search is for make a call shortcut or not.
     *  @return List&lt;ContactEntry&gt;: List of ContactEntry.
     */
    public List<ContactEntry> getSearchResultForNumber(String deviceId, String number, boolean isShortcut) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICE_ID + deviceId
                + ", searchText " + number);
        List<ContactEntry> searchResult = new ArrayList<>();
        if (deviceId != null && number != null && mContactsDbHelper != null) {
            mLoggerInstance.info(PhoneServiceLogIds
                    .PS_CONTACT_DB_MNGR_GET_SRCH_RSLT_FR_NUM_DEV_ID, deviceId);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PS_CONTACT_DB_MNGR_GET_SRCH_RSLT_FR_NUM_NUMBER, number, Log.INFO);
            searchResult = mContactsDbHelper.getSearchResultForNumber(deviceId, number, isShortcut);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GSRFN_DEVICE_ID_OR_NUMBER_NULL);
        }
        TraceLog.exitLog();
        return searchResult;
    }

    /**
     * @brief Method to reset section index if new contacts are added/removed
     * @param  deviceId : represents the device Id.
     */
    public void resetAbcSectionIndex(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null) {
            if (!mAbcSectionIndexHashMap.isEmpty()
                    && mAbcSectionIndexHashMap.containsKey(deviceId)) {
                mAbcSectionIndexHashMap.remove(deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Reset status "
                        + mAbcSectionIndexHashMap.containsKey(deviceId));
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_RESET_INDEX_STATUS,
                        mAbcSectionIndexHashMap.containsKey(deviceId));
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_RESET_INDEX_HASHMAP_EMPTY);
            }
            //Fix for CACDF-73813
            //reset character list as well when clearing index hashmap
            if (!mAbcCharListHashMap.isEmpty() && mAbcCharListHashMap.containsKey(deviceId)) {
                mAbcCharListHashMap.remove(deviceId);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CDBM_RASI_CHAR_LIST_RESET_STATUS,
                        mAbcSectionIndexHashMap.containsKey(deviceId));
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Char list empty "
                        + mAbcCharListHashMap.containsKey(deviceId));
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CDBM_RASI_CHAR_LIST_EMPTY);
            }
            //Remove cached contact list
            if (!mExistingContactListHashMap.isEmpty() && mExistingContactListHashMap.containsKey(deviceId)) {
                mExistingContactListHashMap.remove(deviceId);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CDBM_RASI_ECL_RESET_STATUS,
                        mExistingContactListHashMap.containsKey(deviceId));
            } else {
                mLoggerInstance.info(PhoneServiceLogIds.PS_CDBM_RASI_ECL_EMPTY, deviceId);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_DB_MANAGER_RESET_INDEX_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    public List<AbcSectionIndex> getAvailableCharacters(String deviceId) {
        List<AbcSectionIndex> indexList = new ArrayList<>();
        if (deviceId != null) {
            indexList = getSectionIndexListFromDb(deviceId);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GAC_DEVICE_ID_NULL);
        }
        mLoggerInstance.info(PhoneServiceLogIds.CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_SIZE,
                indexList.size());
        TraceLog.log(Log.INFO, "getAvailableCharacters", "Index list "
                + Arrays.toString(indexList.toArray()) + "Size" + indexList.size());
        return indexList;
    }

    /**
     * @brief Function used to get the contacts count for a device
     * @param deviceId : Device address
     * @return int : contact count
     */
    public int getContactListCountForDevice(String deviceId) {
        int totalContactsCount = PhoneServiceConstants.DEFAULT_DEVICE_INDEX;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICE_ID + deviceId);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_DB_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT_DEVICE_ID,
                deviceId);
        if (deviceId != null && mContactsDbHelper != null) {
            totalContactsCount = mContactsDbHelper.getContactListCountForDevice(deviceId);
        } else {
            mLoggerInstance.warn(
                    PhoneServiceLogIds.PS_CONTACT_DB_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT_DEVICE_ID_NULL,
                    "PhoneService ContactsDbManager getSearchResultForNumber deviceId or number is null");
        }
        return totalContactsCount;
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump from index name
     * @param entryList : list of contacts.
     * @param deviceId : device address
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    private List<AbcSectionIndex> getIndexListFromIndexName(List<ContactEntry> entryList,
                                                                      String deviceId) {
        // In APAC market, we have to combine pinyin, phonetic name etc for find ABC jump position.
        // hence we are writing all these values to a single column index_name.
        // The first character is extracted then to calculate bandwidth.
        TraceLog.entryLog();
        List<AbcSectionIndex> indexList = new ArrayList<>();
        ArrayList<String> indexNameList = new ArrayList<>();
        List<String> characterList = new ArrayList<>();
        //Extract index names from contact list
        if (entryList != null && !entryList.isEmpty()) {
            for (ContactEntry entry:entryList) {
                if (entry != null && entry.getIndexName() != null) {
                    indexNameList.add(entry.getIndexName());
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Input is empty");
            mLoggerInstance.info(PhoneServiceLogIds
                    .CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_FROM_INDEX_EMPTY_ENTRY);
        }
        //Creating a list of first character
        ArrayList<Character> characterArray = new ArrayList<>();
        for (String index:indexNameList) {
            if (index != null && !index.isEmpty()) {
                characterArray.add(index.trim().charAt(PhoneServiceConstants.DEFAULT_INDEX_ZERO));
            }
        }
        //Identifying unique characters and their count
        LinkedHashSet<Character> uniqueChar = new LinkedHashSet<>(characterArray);
        for (Character indexChar:uniqueChar) {
            AbcSectionIndex abcSectionIndex = new AbcSectionIndex(indexChar.toString(),
                    Collections.frequency(characterArray, indexChar));
            indexList.add(abcSectionIndex);
            characterList.add(indexChar.toString());
        }
        //Setting the abclist to dbhelper since our logic to get characters for
        // APAC market is exclusively handled in this class.
        mLoggerInstance.info(PhoneServiceLogIds.CDM_GANI_DEVICE_ID, deviceId);
        mContactsDbHelper.setAbcCharacterList(characterList, deviceId);
        indexList = calculateBandwidthForApacIndexList(indexList);
        TraceLog.log(Log.INFO, "getAvailableCharactersFromIndexName", "Index list "
                + Arrays.toString(indexList.toArray()) + " Size " + indexList.size());
        mLoggerInstance.info(PhoneServiceLogIds
                .CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_FROM_INDEX, indexList.size());
        TraceLog.exitLog();
        return indexList;
    }


    /**
     * @brief Method to get the section index list for abc jump from DB
     * @param deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    public List<AbcSectionIndex> getSectionIndexListFromDb(String deviceId) {
        TraceLog.entryLog();
        int marketArea = PhoneServiceUtilities.getMarketArea();
        List<AbcSectionIndex> indexListFromDb = new ArrayList<>();
        if (deviceId != null && mContactsDbHelper != null) {
            if (!mAbcSectionIndexHashMap.isEmpty()
                    && mAbcSectionIndexHashMap.containsKey(deviceId)) {
                //if index list is already saved, we pass the saved values
                indexListFromDb = mAbcSectionIndexHashMap.get(deviceId);
            } else {
                if (marketArea == PhoneServiceConstants.MARKET_TYPE_APAC) {
                    //if market area is apac, we need to parse the sorted contact list to get the ABC indexes
                    indexListFromDb = getIndexListFromIndexName(getContactList(deviceId),
                            deviceId);
                    //check retrieved indexlist is not empty then need to store the indexlist in
                    // mAbcSectionIndexHashMap for future reference.
                    if (!indexListFromDb.isEmpty()) {
                        mAbcSectionIndexHashMap.put(deviceId, indexListFromDb);
                        TraceLog.log(Log.INFO, "Apac mkt mAbcSectionIndexHashMap updated", "Index list "
                                + Arrays.toString(indexListFromDb.toArray()));
                        mLoggerInstance.info(PhoneServiceLogIds
                                        .CONTACT_DB_MANAGER_CHARACTERS_FROM_INDEXNAME_FOR_APAC,
                                indexListFromDb.size());
                    } else {
                        mLoggerInstance.warn(PhoneServiceLogIds
                                        .CONTACT_DB_MANAGER_CHARACTERS_FROM_INDEXNAME_FOR_APAC_EMPTY,
                                "indexListFromDb is null for Apac mkt");
                    }
                } else {
                    //ABC index obtained directly from db for all other markets
                    List<AbcSectionIndex> unSortedIndexList = mContactsDbHelper
                            .getAvailableCharactersFromDb(deviceId);
                    indexListFromDb = calculateBandwidthForCharIndexList(unSortedIndexList);
                    if (!indexListFromDb.isEmpty()) {
                        mAbcSectionIndexHashMap.put(deviceId, indexListFromDb);
                        TraceLog.log(Log.INFO, "getAvailableCharactersFromDb", "Index list "
                                + Arrays.toString(indexListFromDb.toArray()));
                        mLoggerInstance.info(PhoneServiceLogIds
                                .CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_SIZE_FROM_DB, indexListFromDb.size());
                    } else {
                        mLoggerInstance.info(PhoneServiceLogIds
                                        .PHONE_CONTACT_DB_MANAGER_ABC_JUMP_FROM_DB_IS_EMPTY,
                                "getAvailableCharactersFromDb >> list from DB is null");
                    }
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_GACFD_MCONTACTS_DB_HELPER_OR_DEVICE_ID_NULL);
        }
        mLoggerInstance.info(PhoneServiceLogIds
                        .CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_SIZE_FINAL, indexListFromDb.size());
        TraceLog.log(Log.INFO, "getAvailableCharacters", "Index list "
                + Arrays.toString(indexListFromDb.toArray()) + "Size" + indexListFromDb.size());
        TraceLog.exitLog();
        return indexListFromDb;
    }

    /**
     * @brief Method to get the characters which can be passed to keyboard for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f String}: List of characters
     */
    public List<String> getAbcJumpKeyboardCharactersList(String deviceId) {
        TraceLog.entryLog();
        List<String> characterList = new ArrayList<>();
        if (deviceId != null && mContactsDbHelper != null) {
            //Fix for CACDF-73813
            //Abc character list is stored in Hashmap incase db instance is reset on Ignition
            if (!mAbcCharListHashMap.isEmpty() && mAbcCharListHashMap.containsKey(deviceId)) {
                characterList = mAbcCharListHashMap.get(deviceId);
                TraceLog.log(Log.INFO, "getAbcJumpCharactersList", "char list from map"
                        + characterList);
            } else {
                characterList = mContactsDbHelper.getAbcCharactersList(deviceId);
                if (!characterList.isEmpty()) {
                    mAbcCharListHashMap.put(deviceId, characterList);
                    TraceLog.log(Log.INFO, "getAbcJumpCharactersList", "char list "
                            + Arrays.toString(characterList.toArray()));
                    mLoggerInstance.info(PhoneServiceLogIds
                                    .PS_CDBM_GACL_CHAR_LIST_FROM_DB_SIZE,
                            characterList.size());
                } else {
                    TraceLog.log(Log.INFO, "getAbcJumpCharactersList", "List from db is empty "
                            + deviceId);
                    mLoggerInstance.info(PhoneServiceLogIds
                            .PS_CDBM_GACL_CHAR_LIST_FROM_DB_EMPTY);
                }
            }
        } else {
            TraceLog.log(Log.INFO, "getAbcJumpCharactersList", "Device or db is null "
                    + deviceId);
            mLoggerInstance.info(PhoneServiceLogIds
                    .PHONE_SERVICE_CDBM_GAJCL_DEVICE_DB_NULL);
        }
        mLoggerInstance.info(PhoneServiceLogIds.PS_DBMANAGER_ABC_JUMP_CHAR_LIST,
                "characterList :" + characterList.toString());
        TraceLog.exitLog();
        return characterList;
    }

    /**
     * @brief Function used to update sqlite database isntance.
     */
    public void updateSqliteDatabaseInstance() {
        TraceLog.entryLog();
        if (mContactsDbHelper != null) {
            mContactsDbHelper.updateSqliteDatabaseInstance();
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_USDI_MCONTACTS_DB_HELPER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to calculate the bandwidth for every characters in index list.
     * @param unSortedIndexList : List of SectionIndex
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    private List<AbcSectionIndex> calculateBandwidthForCharIndexList(
            List<AbcSectionIndex> unSortedIndexList) {
        List<AbcSectionIndex> sortedList = new ArrayList<>();
        if (unSortedIndexList != null && !unSortedIndexList.isEmpty()) {
            int indexPosition = PhoneServiceConstants.ABC_CHARACTER_INDEX_POSITION_ZERO;
            for (int index = PhoneServiceConstants.ABC_CHARACTER_INDEX_POSITION_ZERO;
                 index < unSortedIndexList.size(); index++) {
                AbcSectionIndex abcSectionIndex = unSortedIndexList.get(index);
                if (abcSectionIndex != null) {
                    int bandwidth = abcSectionIndex.getIndex();
                    abcSectionIndex.setIndex(indexPosition);
                    if (PhoneServiceUtilities.checkAlphaNumericCharacters(abcSectionIndex.getCharacter())) {
                        sortedList.add(abcSectionIndex);
                    }
                    indexPosition += bandwidth;
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_CBFCIL_UNSORTED_INDEX_LIST_NULL);
        }
        return sortedList;
    }

    /**
     * @brief Method to calculate the bandwidth for every characters in index list APAC market.
     * @param unSortedIndexList : List of SectionIndex
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    private List<AbcSectionIndex> calculateBandwidthForApacIndexList(
            List<AbcSectionIndex> unSortedIndexList) {
        List<AbcSectionIndex> sortedList = new ArrayList<>();
        if (unSortedIndexList != null && !unSortedIndexList.isEmpty()) {
            int indexPosition = PhoneServiceConstants.ABC_CHARACTER_INDEX_POSITION_ZERO;
            for (int index = PhoneServiceConstants.ABC_CHARACTER_INDEX_POSITION_ZERO;
                 index < unSortedIndexList.size(); index++) {
                AbcSectionIndex abcSectionIndex = unSortedIndexList.get(index);
                if (abcSectionIndex != null) {
                    int bandwidth = abcSectionIndex.getIndex();
                    abcSectionIndex.setIndex(indexPosition);
                    if (PhoneServiceUtilities.checkApacCharacters(abcSectionIndex.getCharacter())) {
                        sortedList.add(abcSectionIndex);
                    }
                    indexPosition += bandwidth;
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CDM_CBFAIL_UNSORTED_INDEX_LIST_NULL);
        }
        return sortedList;
    }
}
