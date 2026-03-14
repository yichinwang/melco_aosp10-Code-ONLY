/**
 * @file        ContactsManager.java
 * @brief       Class used for handling contacts list operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.accounts.Account;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.CallLog;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPhoneBookDbDecryptionListener;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneDbHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.KeyType;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.NotificationType;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.SearchType;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.VehiclePowerStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.SharedPreferenceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PbapDownloadState;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @brief Class used for contacts list related operations such as contacts list fetching, count etc.
 */
public class ContactsManager implements IContactsDownloadEventListener,
        ISaveContactsTaskEventListener, DecryptContactTask.IDecryptionContactListener {

    /**
     * Used for call log selection query.
     */
    private static final String CALL_LOG_SELECTION_QUERY_FORMAT = " %s IN ( \'%s\', \'%s\' )";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DOWNLOAD_STATE = "_downloadState_";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_CACHED_CONTACT_AND_NOTIFY = "checkCachedContactAndNotify -> ";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DEVICE_ID = "deviceId ";

    /**
     * Integer instance to hold the Total number of contacts downloaded
     */
    private static HashMap<String, Integer> sTotalDownloadedContacts = new HashMap<>();

    /**
     * constants to denote deviceId
     */
    private static final String DEVICE_ID = "deviceId =";

    /**
     * Constant String for RemoteException.
     */
    private static final String LOG_ARGUMENT_EXCEPTION = "Illegal Argument has occurred";

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of IDeviceManagerServiceStatus.
     */
    private IDeviceManagerServiceStatus mDeviceServiceStatus;

    /**
     * HashMap used for storing device id and contacts list.
     */
    private ConcurrentHashMap<String, List<ContactEntry>> mContactsHashMap =
            new ConcurrentHashMap<>();

    /**
     * Instance of ContactsDbManager to manage all DB operations
     */
    private ContactsDbManager mDbManager;

    /**
     * Instance of ContactsProviderManager to handle android provider operations
     */
    private ContactsProviderManager mProviderManager;

    /**
     * Hashmap instance to store PBAP connection status of devices
     */
    private HashMap<String, Integer> mPbapStatusMap;

    /**
     * Instance of PhoneDbHandler
     */
    private PhoneDbHandler mPhoneDbHandler;

    /**
     * Instance of PhoneServiceManager
     */
    private IPhoneServiceManager mPhoneServiceManager;

    /**
     * HashMap used for storing search result with search text as key.
     */
    private ConcurrentHashMap<String, List<ContactEntry>> mSearchResultHashMap =
            new ConcurrentHashMap<>();

    /**
     * List used for storing the search list for number.
     */
    private List<ContactEntry> mNumberSearchList = new ArrayList<>();

    /**
     * HashMap used to store phone data download state of each connected device
     */
    private HashMap<String, Integer> mPhoneDataDownloadState = new HashMap<>();

    /**
     * List used for storing the search list for number.
     */
    private List<ContactEntry> mPhoneNumberSearchList = new ArrayList<>();

    /**
     * Instance of PhoneServiceUtilities
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Map used to store phone maximum limit shown status.
     */
    private Map<String, Integer> mMaxLimitPopupShownStatus = new HashMap<>();

    /**
     * Instance of EncryptionUtils
     */
    private EncryptionUtils mEncryptionUtils;

    /**
     * Instance of ContactsDbHelper refresh listener
     */
    private IPhoneBookDbDecryptionListener mPhoneBookDbInstanceRefreshListener;

    /**
     * Instance of DecryptConactTask
     */
    private DecryptContactTask mDecryptContactTask;

    /**
     * Boolean used to keep the status of cached contacts
     */
    private boolean mDidSetCachedContactList;

    /**
     * Boolean used to keep status of phonebook db decryption
     */
    private boolean mIsDecryptionTaskOngoing;

    /**
     * Boolean used to keep phonebook db decryption completion status
     */
    private boolean mIsDecryptionCompleted = false;

    /**
     * Map to store the phonebook path & size based on device id
     */
    private ConcurrentHashMap<String, PhonebookContactSizeData> mDevicePhoneBookSizeAndPathMap
            = new ConcurrentHashMap<>();

    /**
     * HashMap used to store phonebook download data status status.
     */
    private ConcurrentHashMap<String, PhonebookStatusData> mPhonebookStatusDataMap = new ConcurrentHashMap<>();

    /**
     * @brief Constructor of ContactsManager.
     * @param context : Context of using class.
     * @param deviceServiceStatus : Instance of IDeviceManagerServiceStatus.
     */
    public ContactsManager(Context context,
                           IDeviceManagerServiceStatus deviceServiceStatus,
                           IPhoneServiceManager phoneServiceManager) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        mEncryptionUtils = new EncryptionUtils();
        mPhoneServiceManager = phoneServiceManager;
        mDeviceServiceStatus = deviceServiceStatus;
        mDbManager = ContactsDbManager.getInstance(mContext);
        mDbManager.setListener(this);
        mProviderManager = ContactsProviderManager.getInstance(mContext, this);
        mPbapStatusMap = new HashMap<>();
        mPhoneDbHandler = PhoneDbHandler.getInstance(mContext);
        mPhoneServiceUtilities = new PhoneServiceUtilities(mContext);
        initialize();

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to initialize contact list on service start up
     */
    private void initialize() {
        TraceLog.entryLog();
        if (mDeviceServiceStatus != null) {
            List<DeviceData> list = mDeviceServiceStatus
                    .getConnectedDeviceList(PhoneServiceConstants.PBAP_PROFILE);
            if (list != null && !list.isEmpty()) {
                // Some devices are connected
                for (DeviceData deviceData : list) {
                    if (deviceData != null) {
                        String deviceId = deviceData.getDeviceId();
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device connected : "
                                + deviceId);
                        if (deviceId != null) {
                            mLoggerInstance.info(PhoneServiceLogIds
                                            .PHONE_SERVICE_CONTACT_MANAGER_INIT_CONNECTED_DEVICE_ID,
                                    deviceData.getDeviceId());
                            ContactsDataHandler dataHandler = ContactsDataHandler.getInstance();
                            dataHandler.removeCachedContactList(deviceId);
                            dataHandler.removeNewContactList(deviceId);

                            mProviderManager.notifyPbapProfileStatusChanged(deviceId,
                                    BluetoothProfile.STATE_CONNECTED);
                            mDbManager.notifyPbapProfileStatusChanged(deviceId,
                                    BluetoothProfile.STATE_CONNECTED);
                        } else {
                            mLoggerInstance.warn(PhoneServiceLogIds.CM_INITIALIZE_DEVICE_ID_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(PhoneServiceLogIds.CM_INITIALIZE_DVC_DATA_IN_DVC_LST_NULL);
                    }
                }
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CM_INITIALIZE_CNCTD_DVC_LST_NULL_OR_EMPTY);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_INITIALIZE_DEVICE_SERVICE_STATUS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying contacts list change status from ContactsObserver class.
     */
    public void onContactsStatusChanged() {
        TraceLog.entryLog();

        // Contacts changed in Raw contacts
        // Run ProviderManager to fetch the contacts from Android DB
        // Identify PBAP connected device list and fetch contacts for each device
        if (mDeviceServiceStatus != null) {

            // Get PBAP connected devices from DeviceManager
            List<DeviceData> list = mDeviceServiceStatus
                    .getConnectedDeviceList(PhoneServiceConstants.PBAP_PROFILE);

            if (list != null && !list.isEmpty()) {

                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PBAP Connected device list count = " + list.size());

                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_ONCONTACTS_STS_CHANGED_PBAP_CONNECTED_LIST_SIZE,
                        "ContactsManager onContactsStatusChanged PBAP Connected device list count:"
                                + list.size());
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CM_OCSC_PBAP_CNCTD_DVC_LST_NULL_OR_EMPTY);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify contact list change.
     * @param deviceId : Device Address.
     */
    private synchronized void notifyContactListChanged(String deviceId, int count) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICE_ID + deviceId
                + " count " + count);
        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_CONTACT_LIST_CHANGED_DEVICE_ID,
                    deviceId);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_CONTACT_LIST_CHANGED_ARG_COUNT,
                    count);
            if (mDeviceServiceStatus != null) {
                Bundle bundle = new Bundle();
                bundle.putString(KeyType.KEY_DEVICE_ID, deviceId);
                bundle.putInt(KeyType.KEY_CONTACTS_COUNT, count);
                mDeviceServiceStatus.broadCastCallbacks(
                        NotificationType.NOTIFY_CONTACTS_LIST_CHANGED, bundle);
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CM_NCLC_MDVC_SRVC_STATUS_NULL);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_NCLC_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the search finished status.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     * @param searchType : Represents the search type.
     *                    1 for keypad search and 2 for keyboard search.
     */
    private synchronized void notifySearchListFinished(String deviceId, String searchText,
                                                       int searchResultCount, int searchType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICE_ID + deviceId
                + "_searchText_" + searchText + "_searchType_" + searchType + "_searchResultCount_"
                + searchResultCount);
        if (deviceId != null && searchText != null && mDeviceServiceStatus != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_SEARCH_LIST_FINISHED_DEVICE_ID,
                    deviceId);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CONTACT_MGR_NOTIF_SEARCH_LIST_FINISHED_SEARCH_TEXT, searchText, Log.INFO);
            mLoggerInstance.info(
                    PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_SEARCH_LIST_FINISHED_SEARCH_RESULT_COUNT_AND_TYPE,
                    new Integer[]{searchResultCount, searchType});
            Bundle bundle = new Bundle();
            bundle.putString(KeyType.KEY_DEVICE_ID, deviceId);
            bundle.putString(KeyType.KEY_SEARCH_TEXT, searchText);
            bundle.putInt(KeyType.KEY_SEARCH_RESULT_COUNT, searchResultCount);
            bundle.putInt(KeyType.KEY_SEARCH_TYPE, searchType);
            mDeviceServiceStatus.broadCastCallbacks(
                    NotificationType.NOTIFY_SEARCH_FINISHED, bundle);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_NSLF_DVC_ID_SRCH_TXT_MDVC_SRVC_STATUS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting contact list count.
     * @param deviceId : Represents the device id.
     * @return int: Returns the contact list count
     */
    public int getContactsListCount(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId: " + deviceId);
        int contactsCount = PhoneServiceConstants.COUNT_ZERO;
        if (deviceId != null && mContactsHashMap != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACT_LIST_COUNT_DEVICE_ID,
                    deviceId);

            List<ContactEntry> list = mContactsHashMap.get(deviceId);
            if (list != null && !list.isEmpty()) {
                contactsCount = list.size();
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CM_GCLC_HASHMAP_CONTACT_LIST_NULL);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contacts count: " + contactsCount);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACT_LIST_COUNT,
                    contactsCount);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_GCLC_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
        return contactsCount;
    }

    /**
     * @brief Method used to get total number of Contacted downloaded
     * @return int: returns total number of downloaded contacts
     */
    public int getTotalDownloadedContacts() {
        TraceLog.entryLog();
        int totalDownloadedContactsCount = PhoneServiceConstants.COUNT_ZERO;
        if (mPhoneServiceManager != null) {
            Map<String, DeviceData> pairedDeviceList = mPhoneServiceManager.getPairedDeviceList();
            if (pairedDeviceList != null && !pairedDeviceList.isEmpty()) {
                for (DeviceData deviceData : pairedDeviceList.values()) {
                    if (deviceData != null) {
                        String deviceId = deviceData.getDeviceId();
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device paired :"
                                + deviceId);
                        mLoggerInstance.info(
                                PhoneServiceLogIds.PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT_DEVICE_ID,
                                deviceId);
                        int totalPairedContactsCount = mDbManager.getContactListCountForDevice(deviceId);
                        if (deviceId != null) {
                            sTotalDownloadedContacts.put(deviceId, totalPairedContactsCount);
                        } else {
                            mLoggerInstance.warn(
                                    PhoneServiceLogIds.PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_DEVICE_ID_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(
                                PhoneServiceLogIds.PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_DEVICE_DATA_NULL);
                    }
                }
                Iterator iterator = sTotalDownloadedContacts.keySet().iterator();
                while (iterator.hasNext()) {
                    int count = sTotalDownloadedContacts.get(iterator.next().toString());
                    totalDownloadedContactsCount += count;
                }
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_DEVICE_LIST_NULL);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_SERVICE_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contacts count: " + totalDownloadedContactsCount);
        mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT,
                totalDownloadedContactsCount);
        TraceLog.exitLog();
        return totalDownloadedContactsCount;
    }

    /**
     * @brief Method used for deleting the contact data.
     * @param deviceId : Represents deviceid.
     */
    public void deleteContactsData(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId: " + deviceId);
        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_DELETE_CONTACT_DATA_DEVICE_ID,
                    deviceId);
            mMaxLimitPopupShownStatus.remove(deviceId);
            SharedPreferenceManager.saveMaxContactsLimitData(mMaxLimitPopupShownStatus, mContext);
            mDbManager.deletePhoneData(deviceId);
            mContactsHashMap.remove(deviceId);
            if (sTotalDownloadedContacts != null && sTotalDownloadedContacts.containsKey(deviceId)) {
                sTotalDownloadedContacts.remove(deviceId);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_DCD_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set DbInstance listener
     * @param phoneBookDbInstanceRefreshListener : instance to notify callbacks to refresh DB instance
     */
    public void setPhoneBookDbInstanceRefreshListener(IPhoneBookDbDecryptionListener
                                                              phoneBookDbInstanceRefreshListener) {
        mPhoneBookDbInstanceRefreshListener = phoneBookDbInstanceRefreshListener;
    }

    /**
     * @brief To get the contacts list based on device id.
     * @param deviceId : Represents the device id.
     * @param startIndex :  Represents the start index.
     * @param count : Represents the count.
     * @return List&lt;ContactEntry&gt; : Returns the list of contacts information.
     */
    @NonNull
    public List<ContactEntry> getContactsList(@NonNull String deviceId, int startIndex, int count) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("CM getContactsList");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId :" + deviceId
                + " startIndex " + startIndex
                + " count " + count);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACT_LIST_DEVICE_ID,
                deviceId);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACT_LIST_START_INDEX_AND_ARG_COUNT,
                new Integer[]{startIndex, count});


        List<ContactEntry> contactList = mContactsHashMap.get(deviceId);
        List<ContactEntry> returnContactList = new ArrayList<>();
        if (contactList != null && contactList.size() >= count) {
            for (int index = startIndex; index < count; index++) {
                returnContactList.add(contactList.get(index));
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactList.size() :"
                    + contactList.size());
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACTS_LIST_RETURN_CONTACT_LIST_COUNT,
                    contactList.size());
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactList is null");
            mLoggerInstance.warn(PhoneServiceLogIds.CM_GCL_HASHMAP_CONTACT_LIST_NULL);
        }

        TraceLog.exitLog();
        return returnContactList;
    }

    /**
     * @brief Function executed when contacts download completed
     * @param deviceId : Connected device address
     * @param contactEntryList : Downloaded list of ContactEntry
     */
    @Override
    public void onContactsDownloadComplete(String deviceId,
                                           List<ContactEntry> contactEntryList) {
        TraceLog.entryLog();
        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CONTACTS_DWNLD_COMPLETE_DEVICE_ID,
                    " Device " + deviceId);
            setPhoneDataDownloadStatus(deviceId, PbapDownloadState.PH_BOOK_DOWNLOAD_END);
            notifyPhoneDataDownloadStateChanged(deviceId, PbapDownloadState.PH_BOOK_DOWNLOAD_END);
            if (contactEntryList != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        " Contact entryList list size " + contactEntryList.size());
                List<ContactEntry> providerList = mProviderManager.getContactEntryList(deviceId);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CONTACTS_DWNLD_COMPLETE_PROV_LIST_SIZE,
                        providerList.size());
                // Save contacts from Android provider to ContactsDataHandler
                ContactsDataHandler dataHandler = ContactsDataHandler.getInstance();
                dataHandler.setNewContactList(deviceId, providerList);
                /*To insert phoneBook size into the DB*/
                if (mPhoneDbHandler != null) {
                    int phoneId = mPhoneDbHandler.getMaxPhoneId();
                    phoneId++;
                    int phoneBookCount = contactEntryList.size();
                    mPhoneDbHandler.addPhoneBookCount(phoneId, deviceId, phoneBookCount);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mPhoneDbHandler is null");
                    mLoggerInstance.warn(PhoneServiceLogIds.CM_OCDC_MPHONE_DB_HELPER_NULL);
                }
                sendPhoneDataDownloadBroadCast(deviceId, PbapDownloadState.PH_BOOK_DOWNLOAD_END);
                checkAndNotifyContactStatus(deviceId);
                if (mDbManager != null) {
                    mDbManager.getSectionIndexListFromDb(deviceId);
                }
                if (mDeviceServiceStatus != null) {
                    mDeviceServiceStatus.notifyContactsSavedToDb(deviceId);
                } else {
                    mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "PhoneService.ContactsManager.onContactsSavedToDb."
                                    + " mDeviceServiceStatus is null");
                }
                if (EncryptionUtils.isFileExists(PhoneServiceConstants.PHONE_DB_FILE_NAME)) {
                    mEncryptionUtils.encryptDatabase(PhoneServiceConstants.PATH_TO_PHONE_DB,
                            PhoneServiceConstants.PATH_TO_ENC_PHONE_DB);
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_OCDC_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when a set contacts saved to DB
     * @param deviceId : Device address
     * @param list : Contact list which is saved to DB
     */
    @Override
    public void onContactsSavedToDb(String deviceId, List<ContactEntry> list) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contacts saved to DB : " + list.size()
                + ", Device : " + deviceId);
        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CONTACTS_SAVED_TO_DB_DEVICE_ID,
                    deviceId);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CONTACTS_SAVED_TO_DB_LIST_SIZE,
                    list.size());
            onContactsDownloadComplete(deviceId, list);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_OCSTD_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get contacts list to delete from DB
     * @param deviceId : Connected device address
     * @return List&lt;Integer&gt; : List of contacts hashcode
     */
    private List<Integer> getContactsToDelete(String deviceId) {
        TraceLog.entryLog();

        ContactsDataHandler dataHandler = ContactsDataHandler.getInstance();

        List<Integer> cachedContactHashCode = new ArrayList<>();
        if (dataHandler.getCachedContactList(deviceId) != null) {
            cachedContactHashCode.addAll(
                    dataHandler.getContactHashCodeList(dataHandler.getCachedContactList(deviceId)));
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "_cachedContactHashCode_ size : "
                + cachedContactHashCode.size());
        List<Integer> newContactHashCode = new ArrayList<>();
        if (dataHandler.getNewContactList(deviceId) != null) {
            newContactHashCode.addAll(
                    dataHandler.getContactHashCodeList(dataHandler.getNewContactList(deviceId)));
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "_newContactHashCode_ size : "
                + newContactHashCode.size());
        // The cachedContactHashCode now represent contact hashcode which is to be deleted
        cachedContactHashCode.removeAll(newContactHashCode);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Number of contacts to be deleted : "
                + cachedContactHashCode.size());
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACTS_TO_DEL_LIST_SIZE,
                cachedContactHashCode.size());
        TraceLog.exitLog();
        return cachedContactHashCode;
    }

    /**
     * @brief Function used to get contact list to remove shortcuts from phonehmi after retaining
     *        the edited shortcut contacts
     * @param deviceId : Connected device address
     * @return List&lt;Integer&gt; : List of shortcuts to delete
     */
    private List<Integer> getShortcutContactsToDelete(String deviceId) {
        TraceLog.entryLog();
        ////CACDF-145387: Fucntion to get shortcuts to delete from hmi
        ContactsDataHandler dataHandler = ContactsDataHandler.getInstance();

        List<ContactEntry> tempContactList = dataHandler.getCachedContactList(deviceId);
        List<ContactEntry> cachedContacts = new ArrayList<>();
        if (tempContactList != null) {
            cachedContacts.addAll(tempContactList);
            tempContactList.clear();
        }

        tempContactList = dataHandler.getNewContactList(deviceId);
        List<ContactEntry> newContacts = new ArrayList<>();
        if (tempContactList != null) {
            newContacts.addAll(tempContactList);
            tempContactList.clear();
        }

        HashMap<Integer, ContactEntry> newContactHash = getPhoneBookMap(newContacts);
        HashMap<Integer, ContactEntry> cachedContactHash = getPhoneBookMap(cachedContacts);

        //List to store hashcode of new contacts
        List<Integer> newContactHashCodes = new ArrayList<>();
        if (!newContactHash.isEmpty()) {
            newContactHashCodes.addAll(newContactHash.keySet());
        }
        //List to store hashcode of cached contacts
        //tempCachedContactHashCode is used to remove common contacts from new contact list
        List<Integer> cachedContactHashCode = new ArrayList<>();
        List<Integer> tempCachedContactHashCode = new ArrayList<>();
        if (!cachedContactHash.isEmpty()) {
            cachedContactHashCode.addAll(cachedContactHash.keySet());
            tempCachedContactHashCode.addAll(cachedContactHash.keySet());
        }
        //This will contain only the initial contact list to be deleted
        cachedContactHashCode.removeAll(newContactHashCodes);
        //This will contain only the new or updated contact list
        //From this list the shortcut that need to retained is found
        newContactHashCodes.removeAll(tempCachedContactHashCode);
        //To clear the list to store new values
        cachedContacts.clear();
        newContacts.clear();
        //This will make sure only required contact will be present in the hashmaps
        if (!cachedContactHash.isEmpty()) {
            cachedContactHash.keySet().retainAll(cachedContactHashCode);
            //initial contact entry list to delete
            cachedContacts.addAll(cachedContactHash.values());
        }
        if (!newContactHash.isEmpty()) {
            newContactHash.keySet().retainAll(newContactHashCodes);
            //new updated contact entry list
            newContacts.addAll(newContactHash.values());
        }
        //Here set is used to avoid duplicate values
        //This function will return the shortcut contact numbers in cached contact list
        //for comparison
        Set<String> cachedShortcutNumbers = cachedContacts.stream()
                .flatMap(contactEntry -> contactEntry.getContactNumbers().stream())
                .filter(contactNumber -> contactNumber.isShortcut())
                .map(contactNumber -> contactNumber.getNumber())
                .collect(Collectors.toSet());
        //This function will return the shortcut contact numbers in new contact list
        //for comparison
        Set<String> newShortcutNumbers = newContacts.stream()
                .flatMap(contactEntry -> contactEntry.getContactNumbers().stream())
                .filter(contactNumber -> contactNumber.isShortcut())
                .map(contactNumber -> contactNumber.getNumber())
                .collect(Collectors.toSet());
        //Stored the set values to list to avoid naming confusions
        //Initially we consider all contacts needs to be retained
        List<String> shortcutNumbersToRetain = new ArrayList<>(cachedShortcutNumbers);
        //This will make sure only shortcut numbers to be retained will be present in the list
        shortcutNumbersToRetain.retainAll(newShortcutNumbers);
        //Initially we consider all contacts needs to be deleted
        List<String> shortcutNumbersToDelete = new ArrayList<>(cachedShortcutNumbers);
        //This will make sure only shortcut numbers to be deleted will be present in the list
        shortcutNumbersToDelete.removeAll(newShortcutNumbers);
        //Here set used to avoid duplication
        //This list will contain the contact id of shortcuts that needs to be deleted
        Set<Integer> shortcutsToDelete = new HashSet<>();
        cachedContacts.forEach(contactEntry -> contactEntry.getContactNumbers().stream()
                .filter(contactNumber -> shortcutNumbersToDelete.contains(contactNumber.getNumber()))
                .findAny().ifPresent(contactNumber -> {
                    shortcutsToDelete.add(contactEntry.getContactId());
                }));

        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CM_CONTACT_NUMBERS_TO_RETAIN,
                shortcutNumbersToRetain.toString(), Log.INFO);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CM_CACHED_CONTACT_NUMBERS_TO_DELETE,
                shortcutNumbersToDelete.toString(), Log.INFO);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CM_FINAL_CONTACTS_TO_DELETE,
                shortcutsToDelete.toString(), Log.INFO);

        //for getting shortcut contact list
        ContactsDbHelper dbHelper = ContactsDbHelper.getDbInstance(mContext);
        List<FavoriteContactData> shortcutContactList = dbHelper.getFavoriteContactsFromTable(deviceId,
                PhoneServiceConstants.DEFAULT_PROFILE_ID, true);

        //This list is used to send broadcast to phonehmi to update personal account
        ArrayList<FavoriteContactData> shortcutContactToRetain = new ArrayList<>(shortcutContactList.stream()
                .filter(shortcut -> shortcutNumbersToRetain.contains(shortcut.getContactNumber()))
                .collect(Collectors.toList()));
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CM_SHORTCUTS_TO_RETAIN,
                shortcutContactToRetain.toString(), Log.INFO);
        //This will send broadcast to phonehmi to update shortcut in personal account
        if (shortcutContactToRetain.size() > PhoneServiceConstants.SIZE_ZERO) {
            sendBroadcastToUpdateShortcutInPersonalAccount(shortcutContactToRetain);
        }
        TraceLog.exitLog();
        return new ArrayList<>(shortcutsToDelete);
    }

    /**
     * @brief Function used to get phonebook map containing
     *        hashcode as key and contactEntry as value
     * @param list : Contact list whose hash and entry mapping is required
     * @return HashMap&ltInteger&gt;&lt ContactEntry&gt; Phonebook hashmap
     */
    private HashMap<Integer, ContactEntry> getPhoneBookMap(List<ContactEntry> list) {
        TraceLog.entryLog();
        HashMap<Integer, ContactEntry> contactHashMap = new HashMap<>();
        if (list != null && !list.isEmpty()) {
            for (ContactEntry entry : list) {
                contactHashMap.put(entry.hashCode(), entry);
            }
        }
        TraceLog.exitLog();

        return contactHashMap;
    }

    /**
     * @brief Function called when the pbap  status changed
     * @param deviceId : Represents the device id.
     * @param profileStatus : Represents the profile status.
     */
    public void notifyPbapProfileStatusChanged(String deviceId, int profileStatus) {
        TraceLog.entryLog();
        if (deviceId != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, deviceId);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_ON_DEVICE_DATA_STATUS_CHANGED_DEVICE_DATA,
                    deviceId);
            boolean changeStatus = isPbapConnectionChanged(profileStatus, deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PBAP connection change status = "
                    + changeStatus);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_ON_DEV_DATA_STATUS_CHANGED_PBAP_CON_CHANGE_STATUS,
                    changeStatus);
            if (changeStatus) {
                mProviderManager.notifyPbapProfileStatusChanged(deviceId, profileStatus);
                mDbManager.notifyPbapProfileStatusChanged(deviceId, profileStatus);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PBAP Connection status = "
                        + profileStatus);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_ON_DEV_DATA_STATUS_CHANGED_PBAP_CON_STATUS,
                        profileStatus);
                switch (profileStatus) {
                    case BluetoothProfile.STATE_CONNECTED:
                        ContactsDataHandler dataHandler = ContactsDataHandler.getInstance();
                        dataHandler.removeCachedContactList(deviceId);
                        dataHandler.removeNewContactList(deviceId);
                        // reset the cached contacts status
                        mDidSetCachedContactList = false;
                        if (mIsDecryptionTaskOngoing) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "notifyPbapProfileStatusChanged mIsDecryptionTaskOngoing");
                            mLoggerInstance.info(PhoneServiceLogIds
                                    .PS_CONTACT_MGR_PBAP_PROF_STATUS_CHNGD_DECRYPT_ONGOING);
                            PhonebookStatusData phonebookStatusData;
                            if (mPhonebookStatusDataMap.containsKey(deviceId)) {
                                phonebookStatusData = mPhonebookStatusDataMap.get(deviceId);
                            } else {
                                phonebookStatusData = new PhonebookStatusData();
                            }
                            phonebookStatusData.setNotifiedPbapStatusChanged(true);
                            mPhonebookStatusDataMap.put(deviceId, phonebookStatusData);
                        } else {
                            checkCachedContactAndNotify(deviceId);
                        }
                        if (mMaxLimitPopupShownStatus.isEmpty() || mMaxLimitPopupShownStatus.get(deviceId) == null) {
                            Map<String, Integer> maxLimitPopupTempStatus
                                    = SharedPreferenceManager.getMaxContactsLimitData(mContext);
                            if (maxLimitPopupTempStatus.isEmpty() || maxLimitPopupTempStatus.get(deviceId) == null) {
                                mMaxLimitPopupShownStatus.put(deviceId, PhoneServiceConstants.COUNT_ZERO);
                                SharedPreferenceManager.saveMaxContactsLimitData(mMaxLimitPopupShownStatus, mContext);
                            } else {
                                // CACDF-113230 : fix for PU0056 not displayed after coldboot,
                                // copy previous data if it is available.
                                mMaxLimitPopupShownStatus.putAll(maxLimitPopupTempStatus);
                            }
                            mLoggerInstance.info(PhoneServiceLogIds.PS_CM_SHARED_PREF_MAX_LIMIT_MAP,
                                    new Integer[]{mMaxLimitPopupShownStatus.size(), maxLimitPopupTempStatus.size()});
                        } else {
                            mLoggerInstance.warn(PhoneServiceLogIds
                                    .CM_NPPSC_MMAX_LIMIT_POPUP_SHOWN_STATUS_EMPTY_OR_DVC_ID_NULL);
                        }
                        break;

                    case BluetoothProfile.STATE_DISCONNECTED:
                        // reset the cached contacts status
                        mDidSetCachedContactList = false;
                        if (mPhoneDataDownloadState.containsKey(deviceId)) {
                            mPhoneDataDownloadState.remove(deviceId);
                        }
                        deleteCallLogOfDisconnectedDevice(deviceId);
                        //delete the Device contact map
                        if (mDevicePhoneBookSizeAndPathMap.containsKey(deviceId)) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    " Device " + deviceId + " Removed from the PB size map list ");
                            mLoggerInstance.info(PhoneServiceLogIds
                                    .PS_CONTACT_MGR_PBAP_PROF_STATUS_DEVICE_ID, deviceId);
                            mDevicePhoneBookSizeAndPathMap.remove(deviceId);
                        }
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                " PB size map size " + mDevicePhoneBookSizeAndPathMap.size());
                        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_PBAP_PROF_STATUS_PB_MAP_SIZE,
                                mDevicePhoneBookSizeAndPathMap.size());
                        break;

                    default:
                        mLoggerInstance.warn(PhoneServiceLogIds.CM_NPPSC_DEFAULT_CASE);
                        break;
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_NPPSC_DEVICE_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to delete recent call logs of disconnected device from calllog.db
     * @param deviceId : Id of disconnected device
     */
    private void deleteCallLogOfDisconnectedDevice(String deviceId) {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneService ContactsManager "
                + "deleteCallLogOfDisconnectedDevice - deviceId : " + deviceId);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_DEL_CALL_LOG_DISCONNECTED_DEVICE, deviceId);
        if (mContext != null && mContext.getContentResolver() != null) {
            try {
                Account account = new Account(deviceId, PhoneServiceConstants.PACKAGE_PBAPSINK);
                String selectionBuilder = String.format(CALL_LOG_SELECTION_QUERY_FORMAT,
                        CallLog.Calls.PHONE_ACCOUNT_ID,
                        String.valueOf(account.hashCode()), deviceId);
                int deleteCount = mContext.getContentResolver().delete(CallLog.Calls.CONTENT_URI,
                        selectionBuilder, null);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "selectionBuilder = " + selectionBuilder
                        + "delete count = " + deleteCount);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_DEL_CALL_LOG_DISCONNECTED_DEVICE_DEL_COUNT,
                        "deleteCount = " + deleteCount + " , selectionBuilder = " + selectionBuilder);
            } catch (IllegalArgumentException exception) {
                String exceptionMessage = LOG_ARGUMENT_EXCEPTION + exception;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call Logs could not be deleted,"
                        + " they may not exist yet. execption : " + exceptionMessage);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_DEL_CALL_LOG_DISCONNECTED_DEVICE_EXCEPTION,
                        exceptionMessage);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CallLog mContext or ContentResolver is null");
            mLoggerInstance.warn(PhoneServiceLogIds.CM_DCLODD_MCONTEXT_OR_CNTNT_RSLVR_NULL);
        }
    }

    /**
     * @brief Method used for searching the contacts from contacts list.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the search type. 1 for keypad and 2 for keyboard search.
     * @param marketArea : Represents the market area.
     */
    public void requestSearch(String deviceId, String searchText, int searchType, int marketArea) {
        TraceLog.entryLog();
        int searchResultCount = PhoneServiceConstants.COUNT_ZERO;
        if (searchType == SearchType.SEARCH_BY_NUMBER && mNumberSearchList != null) {
            mNumberSearchList.clear();
            mNumberSearchList = mDbManager.getSearchResult(deviceId,
                    searchText, searchType, marketArea);
            searchResultCount = mNumberSearchList.size();
        } else if (searchType == SearchType.SEARCH_BY_NAME) {
            mSearchResultHashMap.remove(searchText);
            mSearchResultHashMap.put(searchText, mDbManager.getSearchResult(deviceId,
                    searchText, searchType, marketArea));
            searchResultCount = mSearchResultHashMap.get(searchText).size();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "searchResultCount " + searchResultCount);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_REQUEST_SEARCH_SEARCH_RESULT_COUNT,
                    searchResultCount);
        } else {
            // do nothing.
        }
        notifySearchListFinished(deviceId, searchText, searchResultCount, searchType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting contact data using phone number
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @param isShortcut : boolean flag for search is for make a call shortcut or not.
     * @return ContactEntry : Instance of ContactEntry.
     */
    public ContactEntry getContactDataFromNumber(String deviceId, String number,  boolean isShortcut) {
        TraceLog.entryLog();
        ContactEntry contactEntry;
        if (mPhoneNumberSearchList != null) {
            mPhoneNumberSearchList.clear();
            mPhoneNumberSearchList = mDbManager.getSearchResultForNumber(deviceId, number, isShortcut);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mPhoneNumberSearchList " + mPhoneNumberSearchList.size());
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACT_DATA_FRM_NUMBER_SRCHLIST_SIZE,
                    mPhoneNumberSearchList.size());
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_CE_GCDFN_MPHONE_NMBR_SRCH_LIST_NULL);
        }

        if (mPhoneNumberSearchList != null && !mPhoneNumberSearchList.isEmpty()) {
            contactEntry = mPhoneNumberSearchList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO);
            if (contactEntry != null) {
                String displayName = contactEntry.getContactName().getDisplayName();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "ContactId " + contactEntry.getContactId());
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_CONTACT_DATA_FRM_NUMBER_SRCHLIST_CONTACT_ID,
                        contactEntry.getContactId());

                if (displayName != null) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Display name " + displayName);
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CONTACT_MGR_GET_CONTACT_DATA_FRM_NUM_SRCHLIST_DISP_NAME,
                            displayName, Log.INFO);
                } else {
                    mLoggerInstance.warn(PhoneServiceLogIds.CM_CE_GCDFN_MPHONE_NMBR_DISP_NAME_NULL);
                }
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CM_CE_GCDFN_CONTACT_DATA_NULL);
            }
        } else {
            contactEntry = null;
            mLoggerInstance.warn(PhoneServiceLogIds.CM_CE_GCDFN_SRCH_LIST_FROM_DB_NULL);
        }
        TraceLog.exitLog();
        return contactEntry;
    }

    /**
     * @brief Method to udpate favourite status in ContactsHashMap
     * @param favoriteContactData : Represents the details of Favourite contact data.
     */
    public void updateFavouriteContactData(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (favoriteContactData != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_DATA,
                    favoriteContactData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CNTCT_MGR_UPDATE_FAV_CNTACT_DATA_FAV_PRSNL_DATA,
                    favoriteContactData.favPersonalData(), Log.INFO);
            List<ContactEntry> contactEntries = mContactsHashMap.get(favoriteContactData.getDeviceId());
            if (contactEntries != null) {
                ContactEntry contactEntry = contactEntries.remove(favoriteContactData.getContactPosition());
                if (contactEntry != null) {
                    mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_ENTRY_DATA,
                            contactEntry.toString());
                    List<ContactNumber> contactNumbers = contactEntry.getContactNumbers();
                    contactNumbers.stream()
                            .filter(contactNumber -> contactNumber.getNumber()
                                    .equals(favoriteContactData.getContactNumber()))
                            .forEach(contactNumber -> {
                                contactNumber.setFavorite(!contactNumber.isFavorite());
                                contactNumber.setFavoritePosition(favoriteContactData.getPosition());
                            });
                    contactEntries.add(favoriteContactData.getContactPosition(), contactEntry);
                    mContactsHashMap.put(favoriteContactData.getDeviceId(), contactEntries);
                } else {
                    mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_ENTRY_NULL);
                }
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_ENTRY_LIST_NULL);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting pbap connection status
     * @param deviceId : Represents the device id.
     * @return boolean: returns true if pbap connected otherwise false.
     */
    public boolean getPbapConnectionStatus(String deviceId) {
        TraceLog.entryLog();
        boolean pbapStatus = false;
        if (mPbapStatusMap != null && mPbapStatusMap.containsKey(deviceId)) {
            int connectionStatus = mPbapStatusMap.get(deviceId);
            if (connectionStatus == BluetoothProfile.STATE_CONNECTED) {
                pbapStatus = true;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mPbapStatusMap Connected");
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_PBAPSTATUSMAP_CONNECTED);
            } else {
                pbapStatus = false;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mPbapStatusMap not contain deviceid");
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_PBAPSTATUSMAP_NOT_CONTAIN_DEVICEID);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "pbapStatus " + pbapStatus);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_PBAPCONNECTION_STATUS,
                pbapStatus);
        TraceLog.exitLog();
        return pbapStatus;
    }

    /**
     * @brief Method used for getting the search list based on search text.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the type of search.
     * @param startIndex : Represents the start index.
     * @param count : Represents the count.
     * @return List&lt;ContactData&gt;: List of ContactData.
     */
    public List<ContactEntry> getSearchResult(String deviceId, String searchText, int searchType, int startIndex,
                                             int count) {
        TraceLog.entryLog();
        List<ContactEntry> searchList = null;
        if (searchType == SearchType.SEARCH_BY_NUMBER) {
            searchList = mNumberSearchList;
        } else if (searchType == SearchType.SEARCH_BY_NAME) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "searchText_" + searchText
                    + "_searchType " + searchType
                    + "_startIndex " + startIndex
                    + "_count " + count);
            if (searchText != null) {
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                .PS_CONTACT_MGR_GET_SEARCH_RESULT_ARG_SEARCH_TEXT, searchText, Log.INFO);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_SEARCH_RESULT_ARG_SRCHTYPE_STARTINDEX_COUNT,
                        new Integer[]{searchType, startIndex, count});
                List<ContactEntry> searchResult = mSearchResultHashMap.get(searchText);
                List<ContactEntry> returnSearchResultList = new ArrayList<>();
                if (searchResult != null && searchResult.size() >= count) {
                    for (int index = startIndex; index < count; index++) {
                        returnSearchResultList.add(searchResult.get(index));
                    }
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactList.size() :"
                            + returnSearchResultList.size());
                    mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_SEARCH_RESULT_RETURN_SEARCH_LIST_COUNT,
                            returnSearchResultList.size());

                    searchList = returnSearchResultList;
                } else {
                    mLoggerInstance.warn(PhoneServiceLogIds.CM_GSR_HASHMAP_SRCH_RSLT_NULL_EMPTY);
                }
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.CM_GSR_SRCH_TXT_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Invalid search type!" + searchType);
            mLoggerInstance.warn(PhoneServiceLogIds.CM_GSR_INVALID_SRCH_TYPE);
        }
        TraceLog.exitLog();
        return searchList;
    }

    /**
     * @brief Method used for getting contact list count.
     * @param searchText : Represents the search text.
     * @return int: Returns the search list count.
     */
    public int getSearchResultCount(String searchText) {
        TraceLog.entryLog();
        int searchResultCount = PhoneServiceConstants.COUNT_ZERO;
        if (searchText != null) {
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CONTACT_MGR_GET_SEARCH_RESULT_COUNT_ARG_SEARCH_TEXT,
                    "PhoneService ContactsManager getSearchResultCount searchText : " + searchText, Log.INFO);
            List<ContactEntry> list = mSearchResultHashMap.get(searchText);
            if (list != null && !list.isEmpty()) {
                searchResultCount = list.size();
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Search result count " + searchResultCount
                    + "_searchText_" + searchText);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_GSRC_SEARCH_TEXT_NULL);
        }
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_SEARCH_RESULT_COUNT,
                searchResultCount);

        TraceLog.exitLog();
        return searchResultCount;
    }

    /**
     * @brief Method is called for playing bonk tone for driver distraction.
     */
    public void playBonkTone() {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (phoneAudioManager != null) {
            phoneAudioManager.playBonkTone();
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                DEVICE_ID + deviceId + LOG_DOWNLOAD_STATE + downloadState);

        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_DWNLD_STATE_CHANGED_ARG_DEVICE_ID,
                    deviceId);

            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_DWNLD_STATE_CHANGED_ARG_DWNLD_STATE,
                    downloadState);
            if (downloadState == PbapDownloadState.PH_BOOK_DOWNLOAD_START) {
                // clear and replace previous data based on device id
                if (mDevicePhoneBookSizeAndPathMap.containsKey(deviceId)) {
                    PhonebookContactSizeData phonebookContactSizeData =
                            mDevicePhoneBookSizeAndPathMap.get(deviceId);
                    //Initially set false to setPbNotifyDownloadingStatusToHmi, Once the Downloading start event gone
                    //it will change the variable to true for avoid multiple invokes
                    phonebookContactSizeData.setPbNotifyDownloadingStatusToHmi(false);
                    phonebookContactSizeData.clearPhoneBookSizeAndPathMap();
                    mDevicePhoneBookSizeAndPathMap.put(deviceId, phonebookContactSizeData);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            " Device is not in the phone book size map list ");
                    mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_DWNLD_STATE_MAP_DEVICE_EMPTY);
                }

                setPhoneDataDownloadStatus(deviceId, downloadState);
                notifyPhoneDataDownloadStateChanged(deviceId, PbapDownloadState.PH_BOOK_DOWNLOAD_START);
                // send phonebook download start status to HMI
                sendPhoneDataDownloadBroadCast(deviceId, downloadState);
            } else if (downloadState == PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                //If Decryption task is ongoing saving download state event to a map
                // to process after completing Decryption task.
                if (mIsDecryptionTaskOngoing) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "notifyDownloadStateChanged mIsDecryptionTaskOngoing");
                    mLoggerInstance.info(PhoneServiceLogIds
                            .PS_CONTACT_MGR_NOTIF_DWNLD_STATE_CHANGED_ARG_DECRYPT_ONGOING);
                    PhonebookStatusData phonebookStatusData;
                    if (mPhonebookStatusDataMap.containsKey(deviceId)) {
                        phonebookStatusData = mPhonebookStatusDataMap.get(deviceId);
                    } else {
                        phonebookStatusData = new PhonebookStatusData();
                    }
                    phonebookStatusData.setDownloadState(downloadState);
                    mPhonebookStatusDataMap.put(deviceId, phonebookStatusData);
                } else {
                    mProviderManager.notifyDownloadStateChanged(deviceId, downloadState);
                    // CACDF-152442: sendPhoneDataDownloadBroadCast is called here to show the max limit popup
                    // in PhoneHMI. This method will get triggered imediately after the onContactsFetchCompleted
                    // is triggered in ContactsProviderManager It is handled here to show both max limit
                    // and Download Success popup. We get approx 2sec time gap between onContactsFetchCompleted in
                    // ContactsProviderManager and onContactsDownloadComplete in ContactsManager
                    // send phonebook download end status to HMI.
                    sendPhoneDataDownloadBroadCast(deviceId, downloadState);
                }
            } else {
                //do nothing.
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_NDSC_ARG_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for fetching contacts count from provider.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts count.
     */
    public int getContactsCountFromProvider(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mProviderManager.getContactsCount(deviceId);
    }

    /**
     * @brief Method used to get the download status
     * @param deviceId : Represents the device id.
     * @return boolean : Returns the download status. Returns true, if downloading is ongoing.else returns false.
     */
    public int getPhoneDataDownloadStatus(String deviceId) {
        TraceLog.entryLog();
        int downloadState = PbapDownloadState.PH_BOOK_DOWNLOAD_INVALID;
        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_PHONE_DATA_DWNLD_STATUS_ARG_DEVICE_ID,
                    deviceId);
            if (mPhoneDataDownloadState != null && !mPhoneDataDownloadState.isEmpty()
                    && mPhoneDataDownloadState.get(deviceId) != null) {
                downloadState = mPhoneDataDownloadState.get(deviceId);
            } else {
                //do nothing.
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_MANAGER_GET_PHONE_DATA_STATUS_HASHMAP_NULL);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    DEVICE_ID + deviceId + LOG_DOWNLOAD_STATE + downloadState);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_MANAGER_GET_PHONE_DATA_STATUS_DEVICE_NULL);
        }
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_GET_PHONE_DATA_DWNLD_STATUS_DWNLD_STATE,
                downloadState);

        TraceLog.exitLog();
        return downloadState;
    }

    /**
     * @brief Method used to notify binded app/service about ignition status
     * @param ignitionState Ignition state
     */
    public void notifyVehiclePowerStatus(int ignitionState) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IGNITION_STATUS, ignitionState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Ignition status:" + ignitionState);
        if (ignitionState == VehiclePowerStatus.ON_APP_START
                || ignitionState == VehiclePowerStatus.ON_APP_RESTART
                || ignitionState == VehiclePowerStatus.ON_APP_RESUME) {
            //CACWF-303(CACSS-12960): To initialize the sProductEnabledStatus
            PhoneServiceUtilities.isProductBuildEnabled();
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_DECRYPTION_ONGOING,
                    mIsDecryptionTaskOngoing);
            // CACDF-70182: Reset DBhelper instance when Ignition is on
            mDbManager.resetContactsDbHelper();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIsDecryptionTaskOngoing:"
                    + mIsDecryptionTaskOngoing);
            // CACDF-61734 - Fix for the exception found during multiple execution of decryption task.
            if (!mIsDecryptionTaskOngoing) {
                //CACDF-36197 - Moved the task to AsyncTask
                if ((mDecryptContactTask == null)
                        || !(mDecryptContactTask.getStatus() == AsyncTask.Status.PENDING
                        || mDecryptContactTask.getStatus() == AsyncTask.Status.RUNNING)) {
                    mDecryptContactTask = new DecryptContactTask(mContext, this);
                    mDecryptContactTask.execute();
                } else {
                    mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CONTACT_TASK_NOT_NULL);
                }
            }
        } else if (ignitionState == VehiclePowerStatus.ON_APP_STOP) {
            mIsDecryptionCompleted = false;
            if (mDecryptContactTask != null) {
                mDecryptContactTask.cancel(true);
            }
            mDbManager.updateSqliteDatabaseInstance();
            mContext.deleteDatabase(PhoneServiceConstants.PHONE_DB_FILE_NAME);
        } else {
            //do nothing.
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting phone data download state based on device id..
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts count.
     */
    private void setPhoneDataDownloadStatus(String deviceId, int downloadState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "deviceId_" + deviceId + LOG_DOWNLOAD_STATE + downloadState);

        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_SET_PHONE_DATA_DWNLD_STATUS_ARG_DEVICE_ID,
                    deviceId);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_SET_PHONE_DATA_DWNLD_STATUS_ARG_DWNLD_STATE,
                    downloadState);

            mPhoneDataDownloadState.put(deviceId, downloadState);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_SPDDS_ARG_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check cached contact availability and notify HMI if available
     * @param deviceId : Represents the device id.
     */
    private void checkCachedContactAndNotify(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null) {
            boolean cachedContactsStatus = checkCachedContactAvailability(deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Cached Contacts status = " + cachedContactsStatus);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CHECK_CACHED_CONTACT_NOTIFY_CACHE_CONTACT_STATUS,
                    cachedContactsStatus);
            ContactsDataHandler dataHandler = ContactsDataHandler.getInstance();
            if (cachedContactsStatus) {
                //Reset abc section index to update mAbcSectionIndexHashMap
                mDbManager.resetAbcSectionIndex(deviceId);
                //Fetch the existing contacts from DB and notify Ui
                List<ContactEntry> cachedList = mDbManager.getCachedContactList(deviceId);
                if ((cachedList != null) && (!cachedList.isEmpty())) {
                    mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CHECK_CACHED_CONTACT_NOTIFY_CACHE_LIST_SIZE,
                            cachedList.size());
                    int downloadState = getPhoneDataDownloadStatus(deviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CACHED_CONTACT_AND_NOTIFY
                            + "download state - " + downloadState);
                    mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CHECK_CACHED_CONTACT_NOTIFY_DWNLD_STATE,
                            downloadState);
                    dataHandler.setCachedContactList(deviceId, cachedList);
                    mContactsHashMap.put(deviceId, cachedList);
                    if (downloadState != PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                        notifyContactListChanged(deviceId, cachedList.size());
                        //update section index list in local hashmaps
                        mDbManager.getSectionIndexListFromDb(deviceId);
                    } else {
                        // CACDF-111870 : 5000 contacts to zero contacts issue fix
                        int contactSize = mProviderManager.getContactsCount(deviceId);
                        if (contactSize == PhoneServiceConstants.COUNT_ZERO) {
                            dataHandler.setNewContactList(deviceId, new ArrayList<>());
                            checkAndNotifyContactStatus(deviceId);
                        }
                    }
                } else {
                    mLoggerInstance.warn(PhoneServiceLogIds.CM_CCCAN_CACHED_CNTCT_LST_NULL_OR_EMPTY);
                }
            } else {
                dataHandler.setCachedContactList(deviceId, new ArrayList<>());
                // Nothing to do. Wait for the change event from provider
                // Check the contacts count in the content provider
                // If anything is available - Then fetch
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_CCCAN_ARG_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check cached contact availability
     * @param accountName : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    public boolean checkCachedContactAvailability(String accountName) {
        return mDbManager.checkCachedContactAvailability(accountName);
    }


    /**
     * @brief Function used to check the PBAP connection status change
     * @param currentStatus : Current status of PBAP profile
     * @param deviceId : Connected device information
     * @return boolean: If there is any change, then return TRUE otherwise FALSE
     */
    private boolean isPbapConnectionChanged(int currentStatus, String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        if (mPbapStatusMap.containsKey(deviceId)) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Device ID already available in the Map");
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_IS_PBAP_CONN_CHANGED_DEVICE_ID_ALREADY_IN_MAP,
                    "PhoneService ContactsManager isPbapConnectionChanged Device ID already available in the Map");
            int previousConnection = mPbapStatusMap.get(deviceId);
            if (currentStatus != previousConnection) {
                status = true;
                mPbapStatusMap.put(deviceId, currentStatus);
            }
        } else {
            if (currentStatus == BluetoothProfile.STATE_CONNECTED) {
                status = true;
                mPbapStatusMap.put(deviceId, currentStatus);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "ConnectionChange status = " + status);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_IS_PBAP_CONN_CHANGED_STATUS,
                status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function used to check contact download status
     *        and notify listeners if download completes. Function will be executed only when,
     *        all contacts are available in Android DB.
     * @param deviceId : Device address
     */
    private void checkAndNotifyContactStatus(String deviceId) {
        TraceLog.entryLog();
        // Find whether there is any contacts to delete
        List<Integer> contactsToDelete = getContactsToDelete(deviceId);
        ////CACDF-145387: To retain shortcut contacts
        List<Integer> shortcutContactsToDelete =
                contactsToDelete.size() > PhoneServiceConstants.SIZE_ZERO
                        ? getShortcutContactsToDelete(deviceId) : new ArrayList<>();
        mLoggerInstance.info(PhoneServiceLogIds.PS_SHORTCUT_CONTACTS_TO_DELETE, shortcutContactsToDelete.toString());

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " contactsToDelete_" + contactsToDelete.size());
        List<Integer> contactsIdToDelete = mDbManager.getContactIdForHashcode(deviceId, contactsToDelete);
        if (contactsIdToDelete != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_MANAGER_CHECK_NOTIFY_STATUS_DELETE_LIST_SIZE,
                    contactsIdToDelete.size());
            //Gray-out shortcuts whose source contacts are no longer available
            if (shortcutContactsToDelete.size() > PhoneServiceConstants.SIZE_ZERO) {
                sendBroadcastToGreyOutShortcut(deviceId, shortcutContactsToDelete);
            }
            //Remove deleted contacts from the RAW_CONTACTS Table
            mDbManager.removeDeletedContacts(deviceId, contactsToDelete);
            //Remove deleted contacts from the DATA Table
            mDbManager.removeContactsFromData(contactsIdToDelete);
            //Fix for  CACDF-49563
            //If any contacts are removed, Abc index list is reset to update position
            if (!contactsIdToDelete.isEmpty()) {
                mDbManager.resetAbcSectionIndex(deviceId);
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CM_CONTACTS_ID_TO_DELETE_LIST_NULL);
        }
        // sorted existing contact list from DB
        List<ContactEntry> sortedList = mDbManager.getCachedContactList(deviceId);

        // Get the fetched contact list from provider
        ContactsDataHandler data = ContactsDataHandler.getInstance();
        List<ContactEntry> listFromProvider = data.getNewContactList(deviceId);
        if (listFromProvider != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " checkAndNotifyContactStatus -> "
                    + "sortedList_" + sortedList.size()
                    + "_" + listFromProvider.size());
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_CHECK_NOTIFY_CONTACT_STATUS_LIST_SIZE,
                    new Integer[]{listFromProvider.size(), sortedList.size()});
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CM_LIST_FRM_PRVDR_LIST_NULL);
        }
        data.setNewContactList(deviceId, sortedList);
        mContactsHashMap.put(deviceId, sortedList);
        notifyContactListChanged(deviceId, sortedList.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to send broadcast to hmi to greyout shortcut
     * @param deviceId : Device address
     * @param contactsToDelete : list of contact hashcode to delete
     */
    private void sendBroadcastToGreyOutShortcut(String deviceId, List<Integer> contactsToDelete) {
        TraceLog.entryLog();
        if (contactsToDelete != null && !contactsToDelete.isEmpty()) {
            ArrayList<String> shortcutIds = mDbManager.getShortcutListToGreyout(deviceId, contactsToDelete);
            if (shortcutIds != null && !shortcutIds.isEmpty() && mContext != null) {
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_MANAGER_BROADCAST_TO_GRAYOUT_SHORTCUT_LIST,
                        shortcutIds.toString());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Shortcut id list " + shortcutIds.toString());
                Intent intent = createExplicitIntent();
                intent.putExtra(PhoneConstants.BUNDLE_DEVICE_GRAYOUT_SHORTCUT_IDS, shortcutIds);
                mContext.sendBroadcast(intent, PhoneServiceConstants.BROADCAST_PERMISSION_PHONE_SERVICE);
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_MANAGER_BROADCAST_TO_GRAYOUT_SHORTCUT_LIST_NULL);

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to send broadcast to hmi to update shortcut in personal account
     * @param contactsToUpdate : list of contacts to update in personal account
     */
    private void sendBroadcastToUpdateShortcutInPersonalAccount(ArrayList<FavoriteContactData> contactsToUpdate) {
        TraceLog.entryLog();
        if (contactsToUpdate != null && !contactsToUpdate.isEmpty() && mContext != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACTS_MANAGER_BROADCAST_TO_UPDATE_SHORTCUT_LIST,
                    contactsToUpdate.toString());
            Intent intent = createExplicitIntent();
            intent.putParcelableArrayListExtra(PhoneConstants
                    .BUNDLE_DEVICE_UPDATE_SHORTCUT_IDS_TO_PERSONAL_ACCOUNT, contactsToUpdate);
            mContext.sendBroadcast(intent, PhoneServiceConstants.BROADCAST_PERMISSION_PHONE_SERVICE);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_MANAGER_BROADCAST_TO_UPDATE_SHORTCUT_LIST_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to send broadcast to hmi to greyout shortcut
     * @param decryptionStatus : Represents the decryption status.
     */
    private void sendBroadcastToInformDecryptionCompleted(boolean decryptionStatus) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneServiceLogIds.PS_CM_BROADCAST_TO_INFORM_DECRYPTION_COMPLETED, decryptionStatus);
        Intent intent = createExplicitIntent();
        intent.putExtra(PhoneConstants.BUNDLE_DB_DECRYPTION_COMPLETED, decryptionStatus);
        mContext.sendBroadcast(intent, PhoneServiceConstants.BROADCAST_PERMISSION_PHONE_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for Phone HMI.
     * @return explicit intent for phone HMI
     */
    private Intent createExplicitIntent() {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        if (mContext != null) {
            PackageManager pm = mContext.getPackageManager();
            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                    PhoneServiceConstants.COUNT_ZERO);
            if (resolveInfoList == null || resolveInfoList.size() != PhoneServiceConstants.COUNT_ONE) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "No Receivers found");
                mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NO_RECEIVER_FOUND);
            } else {
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    intent = new Intent();
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    intent.setComponent(componentName);
                    intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                }
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_MANAGER_BROADCAST_TO_GRAYOUT_CONTEXT_NULL);
        }
        TraceLog.exitLog();
        return intent;
    }


    /**
     * @brief Method used for notifying phone data download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    private void notifyPhoneDataDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "deviceId_" + deviceId + LOG_DOWNLOAD_STATE + downloadState);

        if (deviceId != null && mDeviceServiceStatus != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_PH_DATA_DWNLD_STATE_CHANGED_ARG_DEVICE_ID,
                    deviceId);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_PH_DATA_DWNLD_STATE_CHANGED_ARG_DWNLD_STATE,
                    downloadState);
            Bundle bundle = new Bundle();
            bundle.putString(KeyType.KEY_DEVICE_ID, deviceId);
            bundle.putInt(KeyType.KEY_DOWNLOAD_STATE, downloadState);
            mDeviceServiceStatus.broadCastMediaCallbacks(
                    NotificationType.NOTIFY_PHONE_DATA_DOWNLOAD_STATE_CHANGED, bundle);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_NPDDSC_ARG_DVC_ID_NULL_OR_MDVC_SRVC_STTS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get next available keys of contact names based on the search text
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text
     * @param marketArea : Represents the market area
     * @return char[] : an array of characters
     */
    public char[] getNextAvailableKeysOfContactNames(String deviceId, String searchText, int marketArea) {
        TraceLog.entryLog();
        char[] keys = mDbManager.getNextAvailableKeysOfContactNames(deviceId, searchText, marketArea);
        TraceLog.exitLog();
        return keys;
    }

    /**
     * @brief Method used to put size of PBAP based on Path SIM / PhoneBook
     * @param  deviceId , Represents the device id.
     * @param  path , Represents PB contact path ( SIM / PhoneBook)
     * @param  size , Represents PB contact size based on path.
     */
    public void notifyDownloadPhoneBookSize(String deviceId, String path, int size) {
        TraceLog.entryLog();

        // checking of Cached contact availability
        boolean cachedContactAvailabilityStatus = false;
        if (mDbManager != null) {
            cachedContactAvailabilityStatus = mDbManager.checkCachedContactAvailability(deviceId);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "" + " DbManager getting null ");
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIFY_PB_PH_DATA_DB_NULL);
        }
        //CACDF-149687-Fix for Download successful Notification is not displayed
        PhonebookContactSizeData phonebookContactSizeData;
        if (mDevicePhoneBookSizeAndPathMap.containsKey(deviceId)) {
            phonebookContactSizeData = mDevicePhoneBookSizeAndPathMap.get(deviceId);
        } else {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIFY_PB_DEVICE_NOT_IN_MAP_LIST);
            phonebookContactSizeData = new PhonebookContactSizeData();
        }
        phonebookContactSizeData.setPhoneBookSizeAndPath(path, size);
        mDevicePhoneBookSizeAndPathMap.put(deviceId, phonebookContactSizeData);
        mLoggerInstance.info(PhoneServiceLogIds
                .PS_CONTACT_MGR_NOTIFY_PB_DEVICE_MAP_LIST_SIZE, mDevicePhoneBookSizeAndPathMap.size());

        // if its false we need to show the "Downloading" pop-up
        if (!cachedContactAvailabilityStatus) {
            int phoneBookSizeTotal = mDevicePhoneBookSizeAndPathMap.get(deviceId)
                    .getPhoneBookContactTotalSize();
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIFY_PB_TOTAL_COUNT, " Device "
                     + deviceId + " PB total size " + phoneBookSizeTotal);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Device " + deviceId + " PB total size "
                    + phoneBookSizeTotal);
            if (phoneBookSizeTotal > PhoneServiceConstants.VALUE_ZERO) {
                if (mDevicePhoneBookSizeAndPathMap.containsKey(deviceId)) {
                    boolean downloadingStatus = mDevicePhoneBookSizeAndPathMap.get(deviceId)
                            .getPbDownloadingStatusToHmi();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            " PB Downloading Status " + downloadingStatus);
                    mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIFY_PB_DOWNLOADING_STATUS,
                            downloadingStatus);
                    if (!downloadingStatus) {
                        mDevicePhoneBookSizeAndPathMap.get(deviceId)
                                .setPbNotifyDownloadingStatusToHmi(true);
                        Bundle bundle = new Bundle();
                        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE,
                                DeviceConstants.PopupType.DOWNLOADING_PHONEBOOK);
                        notifyDownloadingStatusToHmi(deviceId, bundle);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, ""
                            + " Device is not in the PB map list ");
                    mLoggerInstance.warn(PhoneServiceLogIds
                            .PS_CONTACT_MGR_NOTIFY_PB_PH_DEVICE_NOT_IN_MAP);
                }

            } else {
                // do nothing
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used for sending phone data download status to show the popups.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    private void sendPhoneDataDownloadBroadCast(String deviceId, int downloadState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICE_ID + deviceId + " downloadState "
                + downloadState);

        if (deviceId != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_ARG_DEVICE_ID,
                    deviceId);
            mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_ARG_DWNLD_STATE,
                    downloadState);
            //CACDF-159822: if condition checked to avoid null pointer exception
            if (mMaxLimitPopupShownStatus.containsKey(deviceId)
                    && mMaxLimitPopupShownStatus.get(deviceId) != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mMaxLimitPopupShownStatus_"
                        + mMaxLimitPopupShownStatus.get(deviceId));
                mLoggerInstance.info(PhoneServiceLogIds.PS_MAX_LIMIT_POPUP_STATUS,
                        mMaxLimitPopupShownStatus.get(deviceId));
            }
            Bundle bundle = new Bundle();
            if (downloadState == PbapDownloadState.PH_BOOK_DOWNLOAD_START) {
                boolean cachedStatus = mDbManager.checkCachedContactAvailability(deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CachedStatus_" + cachedStatus);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_CACHED_STATUS,
                        cachedStatus);
                if (cachedStatus) {
                    //'Updating phonebook...' displays if the cached data is there during downloading.
                    bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.UPDATING_PHONEBOOK);
                    notifyDownloadingStatusToHmi(deviceId, bundle);
                } else {
                    // CACSS-13272: 'Downloading phonebook...' display logic is handled inside
                    // notifyDownloadPhoneBookSize() method
                }
            } else if (downloadState == PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                int providerContactCount = getContactsCountFromProvider(deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Provider Contact Count"
                        + providerContactCount);
                mLoggerInstance.info(PhoneServiceLogIds
                                .PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_PROVIDER_CONTACT_COUNT,
                        providerContactCount);
                // CACDF-152442: It is handled here to show both max limit and Download Success popup.
                // getPhoneDataDownloadStatus is true only after the contacts are downloaded to the localdb
                // and hence the else loop get executed for the first time to show max limit popup
                mLoggerInstance.info(PhoneServiceLogIds.PS_CM_PHONE_DOWNLOAD_STATUS,
                        getPhoneDataDownloadStatus(deviceId));
                if (getPhoneDataDownloadStatus(deviceId) == PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                    bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.DOWNLOAD_SUCCESS);
                    // phone book size checking
                    if (mDevicePhoneBookSizeAndPathMap.containsKey(deviceId)) {
                        int totalContactSize = mDevicePhoneBookSizeAndPathMap
                                .get(deviceId).getPhoneBookContactTotalSize();
                        if (totalContactSize > PhoneServiceConstants.VALUE_ZERO) {
                            notifyDownloadingStatusToHmi(deviceId, bundle);
                        } else {
                            mLoggerInstance.info(PhoneServiceLogIds.PS_NOTIFY_PHONE_BOOK_SIZE_ZERO);
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, ""
                                + " Device is not in the PB map list");
                        mLoggerInstance.warn(PhoneServiceLogIds
                                .PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_DEVICE_NOT_IN_MAP);
                    }
                } else if (providerContactCount >= PhoneServiceConstants.PHONE_BOOK_MAX_LIMIT
                        && mMaxLimitPopupShownStatus.containsKey(deviceId)
                        && mMaxLimitPopupShownStatus.get(deviceId) < PhoneServiceConstants.PHONE_BOOK_MAX_LIMIT) {
                    //'Phonebook limit reached...' displays maximum contacts limit is reached
                    bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.MAX_CONTACT_LIMIT);
                    notifyDownloadingStatusToHmi(deviceId, bundle);
                } else {
                    mLoggerInstance.info(PhoneServiceLogIds.PS_MAX_LIMIT_CONDITION_FAIL);
                }
                //CACDF-158150: Fix to show max limit popup on contact size changed from 5000 to 500
                // and then, change from 500 to 5000 for the second time
                mMaxLimitPopupShownStatus.put(deviceId, providerContactCount);
                SharedPreferenceManager.saveMaxContactsLimitData(mMaxLimitPopupShownStatus, mContext);
            } else {
                //do nothing.
            }

        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_SPDDB_ARG_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for sending the phone-book downloading status to the Hmi.
     * @param deviceId : Represents the device id.
     * @param bundle : keep the intent action and downloading status.
     */
    public void notifyDownloadingStatusToHmi(String deviceId, Bundle bundle) {
        TraceLog.entryLog();
        //CACDF-49001 -PB downlaoded popup is displayed after connecting CP
        // PB popup should be displayed only after checking the HFP connection status
        if (isHfpConnectedForDevice(deviceId)) {
            Intent intent = new Intent();
            intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
            intent.putExtras(bundle);
            mPhoneServiceUtilities.sendIntentToHmi(intent, bundle);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, ""
                    + " Device is not connected with HFP profile ");
            mLoggerInstance.warn(PhoneServiceLogIds
                    .PS_CONTACT_NOTIFY_DWNLD_STATUS_HMI_NOT_CONNECTED_HFP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to know the hfp connection status .
     * @param deviceId : represenst the bluetooth address
     * @return boolean : return true, if hfp is connected.
     */
    private boolean isHfpConnectedForDevice(String deviceId) {
        boolean isHfpConnected = false;
        List<DeviceData> connectedList = mPhoneServiceManager.getConnectedList(
                DeviceConstants.PROFILE_HFP);
        if (connectedList != null && !connectedList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICE_ID + deviceId + " isHfpConnected "
                    + isHfpConnected + "  connectedList" + connectedList.size());
            for (DeviceData devicedata : connectedList) {
                if (deviceId != null && devicedata != null
                        && devicedata.getDeviceId() != null
                        && deviceId.equals(devicedata.getDeviceId())) {
                    isHfpConnected = true;
                }
            }
        }
        mLoggerInstance.info(PhoneServiceLogIds.PS_CM_IS_HFP_CONNECTED, isHfpConnected);
        return isHfpConnected;
    }


    /**
     *  @brief To get the entry list based on search text.
     *  @param deviceId : Represents the device id.
     *  @param searchText : Represents the search text.
     *  @param searchType : Represents the type of search.
     *  @param marketArea : Represents the market area.
     *  @return List&lt;ContactEntry&gt;: List of ContactEntry.
     */
    public List<ContactEntry> getContactEntryList(String deviceId, String searchText, int searchType,
                                                  int marketArea) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICE_ID + deviceId
                + ", searchText " + searchText + ", searchType " + searchType);
        List<ContactEntry> searchResult = new ArrayList<>();
        if (deviceId != null && searchText != null) {
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_DEV_ID,
                    deviceId);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PS_CONTACT_DB_MANAGER_GET_SRCH_RESULT_SEARCH_TEXT, searchText, Log.INFO);
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_SEARCH_TYPE,
                    searchType);
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_DB_MANAGER_GET_CONTACT_ENTRY_MARKET_AREA,
                    marketArea);
            searchResult = mDbManager.getSearchResult(deviceId, searchText,
                    searchType, marketArea);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_GCEL_GET_SRCH_RSLT_DVCID_OR_SRCH_TXT_NULL);
        }

        TraceLog.exitLog();
        return searchResult;
    }


    /**
     *  @brief To get the entry list based on search text.
     *  @return List&lt;ContactEntry&gt;: List of ContactEntry.
     */
    public  int getContactListPosition(int contactId) {
        return mDbManager.getContactListPosition(contactId);
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    public List<AbcSectionIndex> getAvailableCharacters(String deviceId) {
        List<AbcSectionIndex> indexList = new ArrayList<>();
        if (deviceId != null && mDbManager != null) {
            indexList = mDbManager.getAvailableCharacters(deviceId);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.CM_GAC_DVCID_OR_MDB_MNGR_NULL);
        }
        return indexList;
    }

    /**
     * @brief Method to update decryption completion status
     */
    @Override
    public void onDecryptionCompleted(boolean decryptionStatus) {
        TraceLog.entryLog();
        mIsDecryptionTaskOngoing = false;
        mIsDecryptionCompleted = decryptionStatus;
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_MANAGER_DECRYPT_COMPLETED, decryptionStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "decryptionStatus:" + decryptionStatus);
        if (decryptionStatus) {
            // CACDF-70182: Reset DBhelper instance only when decryption process completed successfully
            mDbManager.resetContactsDbHelper();
            //CACDF-30312 - R1Low is not starting when Power button is pressed (crash fix)
            if (mPhoneBookDbInstanceRefreshListener != null) {
                mPhoneBookDbInstanceRefreshListener.onPhoneBookDbDecryptionCompleted();
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_REFRESH_LISTENER_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "mPhoneBookDbInstanceRefreshListener is null");
            }
        } else {
            //CACDF-143373: To send broadcast on key exception case
            //send broadcast in decryptionCompletedOperation is blocked to avoid unwanted update on IGN cycle
            sendBroadcastToInformDecryptionCompleted(decryptionStatus);
        }

        decryptionCompletedOperation(decryptionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update decryption cancelled status
     */
    @Override
    public void onDecryptionCancelled() {
        TraceLog.entryLog();
        mIsDecryptionTaskOngoing = false;
        mIsDecryptionCompleted = false;
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_MANAGER_DECRYPT_CANCELLED);
        decryptionCompletedOperation(mIsDecryptionCompleted);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method triggered when decryption task is starts
     */
    @Override
    public void onDecryptionStarted() {
        TraceLog.entryLog();
        mIsDecryptionTaskOngoing = true;
        mIsDecryptionCompleted = false;
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_MANAGER_DECRYPT_STARTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform decryption completed operations
     * @param decryptionStatus : Represents the decryption status.
     */
    private void decryptionCompletedOperation(boolean decryptionStatus) {
        TraceLog.entryLog();
        if (mIsDecryptionCompleted) {
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_MANAGER_DECRYPTION_COMPLETED,
                    mIsDecryptionCompleted);
            sendBroadcastToInformDecryptionCompleted(decryptionStatus);
        }
        if (!mPhonebookStatusDataMap.isEmpty()) {
            String mapData = mPhonebookStatusDataMap.toString();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mPhonebookStatusDataMap:"
                    + mapData);
            mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_MANAGER_DECRYPT_STARTED, mapData);
            for (String deviceId : mPhonebookStatusDataMap.keySet()) {
                PhonebookStatusData phonebookStatusData = mPhonebookStatusDataMap.get(deviceId);
                if (phonebookStatusData.getDownloadState() == PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                    notifyDownloadStateChanged(deviceId, PbapDownloadState.PH_BOOK_DOWNLOAD_END);
                } else if (phonebookStatusData.isNotifiedPbapStatusChanged()) {
                    checkCachedContactAndNotify(deviceId);
                } else {
                    // Do nothing
                }
            }
        }
        mPhonebookStatusDataMap.clear();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f String}: List of characters
     */
    public List<String> getAbcJumpCharactersList(String deviceId) {

        TraceLog.entryLog();
        List<String> characterList = null;
        if (deviceId != null && mDbManager != null) {
            characterList = mDbManager.getAbcJumpKeyboardCharactersList(deviceId);
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACTS_MANAGER_DEVICE_OR_DB_MANAGER_NULL);
        }
        TraceLog.exitLog();
        return characterList;
    }

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    public boolean getDbDecryptionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsDecryptionCompleted;
    }
}
