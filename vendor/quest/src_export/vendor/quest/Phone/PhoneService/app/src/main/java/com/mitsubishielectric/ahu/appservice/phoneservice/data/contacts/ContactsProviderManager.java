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
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PbapDownloadState;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class is used manage all DB operations
 */
public class ContactsProviderManager implements IContactsFetchEventListener {

    /**
     * Static instance to save ContactsProviderManager object
     */
    private static ContactsProviderManager sInstance;

    /**
     * Instance of Log dog
     */
    private static LogUtility sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance to save Application context
     */
    private Context mContext;

    /**
     * Map used to perform fetch contacts task
     */
    private ConcurrentHashMap<String, FetchContactsTask> mFetchContactsTaskMap = new ConcurrentHashMap<>();

    /**
     * Hashmap instance to store list contacts against device
     */
    private HashMap<String, List<ContactEntry>> mContactEntryMap;

    /**
     * List of device addresses to identify the updating status
     */
    private List<String> mUpdatingDeviceList;

    /**
     * Hashmap to store download complete events fired from devices
     */
    private HashMap<String, Integer> mDownloadCountMap;

    /**
     * Listener object to notify contacts download events
     */
    private IContactsDownloadEventListener mListener;

    /**
     * Represents the map for storing download state.
     */
    private HashMap<String, Integer> mDownloadStateMap = new HashMap<>();

    /**
     * @brief Constructor
     * @param context : Application context
     * @param listener : Instance of IContactsDownloadEventListener
     */
    private ContactsProviderManager(Context context, IContactsDownloadEventListener listener) {
        TraceLog.entryLog();
        mContext = context;
        mUpdatingDeviceList = new ArrayList<>();
        mContactEntryMap = new HashMap<>();
        mDownloadCountMap = new HashMap<>();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor
     * @param context : Application context
     */
    public ContactsProviderManager(Context context) {
        TraceLog.entryLog();
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Static method to create ContactsProviderManager instance
     * @param context : Application context
     * @param listener : instance of IContactsDownloadEventListener to notify download events
     * @return ContactsProviderManager instance
     */
    public static synchronized ContactsProviderManager getInstance(
            Context context, IContactsDownloadEventListener listener) {
        TraceLog.entryLog();

        if (sInstance == null) {
            sInstance = new ContactsProviderManager(context, listener);
        }

        TraceLog.exitLog();

        return sInstance;
    }

    /**
     * @brief Function called when PBAP profile status is changed
     * @param deviceId : Device address
     * @param connectionStatus : connection status
     */
    public void notifyPbapProfileStatusChanged(String deviceId, int connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device : "
                + deviceId + ", Connection status : " + connectionStatus);
        if (deviceId != null) {
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_CON_STATUS_CHANGED_DEV_ID,
                    deviceId);
            sLoggerInstance.info(PhoneServiceLogIds
                            .PS_CONTACT_PROVIDER_MANAGER_ONDEVCONNSTSCHANGED_ARG_CONNECTION_STATUS, connectionStatus);

            switch (connectionStatus) {
                case BluetoothProfile.STATE_CONNECTED:
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device CONNECTED");
                    List<ContactEntry> list = new ArrayList<>();
                    mContactEntryMap.put(deviceId, list);
                    break;
                case BluetoothProfile.STATE_DISCONNECTED:
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device DISCONNECTED");
                    mContactEntryMap.remove(deviceId);
                    mDownloadStateMap.remove(deviceId);
                    if (mFetchContactsTaskMap != null) {
                        if (mFetchContactsTaskMap.containsKey(deviceId)
                                && mFetchContactsTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                            mFetchContactsTaskMap.get(deviceId).cancel(true);
                        }
                        mFetchContactsTaskMap.remove(deviceId);
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CPM_NPPSC_MAP_NULL);
                    }
                    break;
                default:
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "default case");
                    break;
            }
            mUpdatingDeviceList.remove(deviceId);
            mDownloadCountMap.put(deviceId, PhoneServiceConstants.DEFAULT_VALUE);
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CPM_NPPSC_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to fetch contacts from Android ContactsProvider
     * @param deviceId : Device address
     */
    public void fetchContactsFromProvider(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device id : " + deviceId);

        if (deviceId != null) {
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_DEV_ID,
                    deviceId);
            if (mDownloadStateMap.containsKey(deviceId)) {
                if (mDownloadStateMap.get(deviceId) == PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                    int providerCount = getContactsCount(deviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contacts available in Provider : "
                            + providerCount);
                    sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_CNCT_AVAIL_COUNT,
                            providerCount);
                    if (providerCount == PhoneServiceConstants.DEFAULT_VALUE) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Provider count < "
                                + "Contacts in Hashmap");
                        sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_PROVIDER_MGR_PROVDR_COUNT_LESS);
                        mListener.onContactsDownloadComplete(deviceId, new ArrayList<>());
                    } else {
                        Bundle bundle = new Bundle();
                        bundle.putString(PhoneServiceConstants.ContactBundle.DEVICE_ID, deviceId);
                        bundle.putInt(PhoneServiceConstants.ContactBundle.LAST_FETCH_CONTACT_ID,
                                PhoneServiceConstants.DEFAULT_VALUE);
                        if (mFetchContactsTaskMap != null) {
                            if (mFetchContactsTaskMap.containsKey(deviceId)
                                    && mFetchContactsTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                                mFetchContactsTaskMap.get(deviceId).cancel(true);
                                mFetchContactsTaskMap.remove(deviceId);
                            }
                            mFetchContactsTaskMap.put(deviceId, new FetchContactsTask(mContext, this));
                            mFetchContactsTaskMap.get(deviceId).execute(bundle);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Fetch task started for "
                                    + deviceId);
                            sLoggerInstance.info(
                                    PhoneServiceLogIds.PS_CONTACT_PROVIDER_MGR_FETCH_FRM_PROV_FETCH_TASK_STARTED,
                                    deviceId);
                        } else {
                            sLoggerInstance.warn(PhoneServiceLogIds.CPM_FCFP_MAP_NULL);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Phonebook downloading ongoing for : " + deviceId);
                    sLoggerInstance.info(PhoneServiceLogIds
                            .PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_DWNLD_ONGOING, deviceId);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "DownloadStateMap entry not available for: " + deviceId);
                sLoggerInstance.info(PhoneServiceLogIds
                        .PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_STATEMAP_ENTRY_NA, deviceId);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CPM_FCFP_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download status change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        mDownloadStateMap.put(deviceId, downloadState);
        if (downloadState == PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
            notifyPhonebookDownloadStateEnd(deviceId, downloadState);
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get contact list count of specified device
     * @param deviceId : Device address
     * @return int : Contact list count
     */
    public int getContactsCount(String deviceId) {
        TraceLog.entryLog();
        int count = PhoneServiceConstants.DEFAULT_VALUE;

        if (deviceId != null && deviceId.trim().length() != PhoneServiceConstants.DEFAULT_VALUE) {

            Uri uri = ContactsContract.RawContacts.CONTENT_URI.buildUpon()
                    .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_NAME, deviceId)
                    .appendQueryParameter(ContactsContract.RawContacts.ACCOUNT_TYPE,
                            PhoneServiceConstants.PACKAGE_PBAPSINK).build();
            if (mContext != null && mContext.getContentResolver() != null) {
                Cursor cursor = mContext.getContentResolver().query(uri, null, null,
                        null);
                try {
                    if (cursor != null && !cursor.isClosed() && cursor.moveToFirst()) {
                        count = cursor.getCount();
                    } else {
                        sLoggerInstance.warn(PhoneServiceLogIds.CPM_GCC_CURSOR_NULL_OR_INVALID);
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                    }
                }
            } else {

                sLoggerInstance.warn(PhoneServiceLogIds.CPM_GCC_MCONTEXT_OR_MCONTEXT_GET_CONTENT_RESOLVER_NULL);
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.CPM_GCC_DEVICE_ID_NULL_OR_INVALID);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contacts count in provider : " + count);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_GET_CON_COUNT_IN_PROVIDER,
                count);
        TraceLog.exitLog();
        return count;
    }

    /**
     * @breif Function return the status if list update is ongoing
     * @param deviceId : Device address of the list is updating
     * @return boolean: True if updating, otherwise false;
     */
    public boolean isUpdating(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;

        if (mUpdatingDeviceList != null && !mUpdatingDeviceList.isEmpty()
                && mUpdatingDeviceList.contains(deviceId)) {
            status = true;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Updating status : " + status);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_IS_LIST_UPDATING,
                status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function called when contact fetch is completed
     * @param deviceId : Device address
     * @param phonebookList : contacts list obtained from provider
     * @param lastFetchContactId : Last contact id fetched from provider
     * @param imageList : list of contacts with images
     */
    @Override
    public void onContactsFetchCompleted(final String deviceId, List<ContactEntry> phonebookList,
                                         int lastFetchContactId, ArrayList<Integer> imageList) {
        TraceLog.entryLog();
        if (phonebookList != null && !phonebookList.isEmpty()) {
            // Append the new phonebook entries to the hashmap corresponding to device
            List<ContactEntry> phonebookEntries = mContactEntryMap.get(deviceId);
            if (phonebookEntries == null) {
                phonebookEntries = new ArrayList<>();
            }
            phonebookEntries.addAll(phonebookList);
            mContactEntryMap.put(deviceId, phonebookEntries);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Phonebook size = "
                    + phonebookEntries.size() + ", Last fetch ID : " + lastFetchContactId);

            sLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_PROVIDER_MGR_CNCT_FETCH_COMPLTD_PHNBOOK_SIZE_LASTCNCTID,
                    new Integer[] {phonebookEntries.size(), lastFetchContactId});

            // Save contacts to contact DB
            ArrayList<ContactEntry> list = new ArrayList<>(phonebookList);
            ContactsDbManager dbManager = ContactsDbManager.getInstance(mContext);
            dbManager.insertPhoneBookEntries(list, deviceId, imageList);
        } else {
            mListener.onContactsDownloadComplete(deviceId, new ArrayList<>());
            sLoggerInstance.warn(PhoneServiceLogIds.CPM_OCFC_ARG_PHONEBOOK_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden Method to update contact image.
     * @param contactImage : contact image
     * @param hashCode  : contact hashcode
     */
    @Override
    public void updateContactImage(byte[] contactImage, int hashCode) {
        ContactsDbManager dbManager = ContactsDbManager.getInstance(mContext);
        dbManager.updateContactImage(contactImage, hashCode);
    }

    /**
     * @brief Function called when contacts downloading is completed.
     * @param deviceId : Device address
     * @param downloadStatus : Represents the download status.
     */
    public void notifyPhonebookDownloadStateEnd(final String deviceId, int downloadStatus) {
        TraceLog.entryLog();
        int contactsCount = getContactsCount(deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contactsCount_" + contactsCount);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_NOTIF_DWNLD_END_CONTACT_COUNT,
                contactsCount);
        fetchContactsFromProvider(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get contact entry list
     * @param deviceId : deviceId
     * @return List&lt;ContactEntry&gt; : List of contacts
     */
    @NonNull
    public List<ContactEntry> getContactEntryList(String deviceId) {
        TraceLog.entryLog();
        List<ContactEntry> contactList = new ArrayList<>();
        if (mContactEntryMap.containsKey(deviceId)) {
            contactList.addAll(mContactEntryMap.get(deviceId));
        }
        TraceLog.exitLog();
        return contactList;
    }
}
