/**
 * @file        FavoriteContactManager.java
 * @brief       Class to handle all favorite contacts related actions.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDataHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbHelper;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.EncryptionUtils;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class to handle all favorite contacts related actions.
 */
public class FavoriteContactManager {

    /**
     * Constant String for Traelog
     */
    private static final String LOG_FAVORITE_CONTACTTASK_NULL = " Favorite contacttask null ";

    /**
     * instance of Cyclic Log
     */
    private  LogUtility mLogerInstance;

    /**
     * PhoneServiceUtilities instance.
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Variable to store the context instance.
     */
    private Context mContext;

    /**
     * Saves the list of callbacks to send notifications to HMI.
     */
    private IDeviceManagerServiceStatus mServiceStatusListener;

    /**
     * Instance of ContactsDbHelper.
     */
    private ContactsDbHelper mContactsDbHelper;

    /**
     * Map used to handle favorite contact task
     */
    private ConcurrentHashMap<String, FavoriteContactHandleTask> mFavoriteContactHandleTaskMap
            = new ConcurrentHashMap<>();

    /**
     * @brief Constructor for FavoriteContactManager.
     * @param context : Context of the using class.
     * @param deviceServiceStatus : Listener for favorites change.
     * */
    public FavoriteContactManager(Context context,
                                  IDeviceManagerServiceStatus deviceServiceStatus) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        mPhoneServiceUtilities = new PhoneServiceUtilities(mContext);
        mServiceStatusListener = deviceServiceStatus;
        init();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for setting ContactsDbHelper.
     */
    public void setContactsDbHelper() {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_CONTACT_FAV_CNT_MGR_SETDB_HELPER_NEW_INSTANCE);
        mContactsDbHelper = ContactsDbHelper.getDbInstance(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        boolean isAddPossible = false;
        if (favoriteContactData != null && mContactsDbHelper != null) {
            if (!favoriteContactData.isShortCut()) {
                int count = mContactsDbHelper.getFavoriteContactsCount(favoriteContactData
                        .getDeviceId(), favoriteContactData.getProfileId());
                int maxFavCount = getFavoriteContactLimit();
                if (count >= maxFavCount) {
                    isAddPossible = false;
                } else {
                    isAddPossible = true;
                    favoriteContactData.setPosition(count);
                    String deviceId = favoriteContactData.getDeviceId();
                    // cancel favorite contact handle task if it is already running and execute as new one
                    if (mFavoriteContactHandleTaskMap != null) {
                        if (mFavoriteContactHandleTaskMap.containsKey(deviceId)
                                && mFavoriteContactHandleTaskMap.get(deviceId) != null
                                && mFavoriteContactHandleTaskMap.get(deviceId).getStatus()
                                != AsyncTask.Status.FINISHED) {
                            mFavoriteContactHandleTaskMap.get(deviceId).cancel(true);
                        }
                        mFavoriteContactHandleTaskMap.put(deviceId,
                                new FavoriteContactHandleTask(deviceId));
                        mFavoriteContactHandleTaskMap.get(deviceId)
                                .executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR,
                                        FavoriteTask.ADD, favoriteContactData);
                    } else {
                        mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAVORITE_CONTACT_TASK_MAP_IS_NULL,
                                "FavouriteContactMananger addFavoriteContact"
                                        + LOG_FAVORITE_CONTACTTASK_NULL);
                    }
                    updateCachedContact(favoriteContactData, true);
                }
            } else {
                addShortcutContact(favoriteContactData);
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_ADD_FAVORITE_DBHELPER_IS_NULL,
                    "FavouriteContactMananger addFavoriteContact DbHelper null ");
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAVORITE_CONTACT_IS_NULL,
                    "FavouriteContactMananger addFavoriteContact Favorite contact null ");
        }
        mLogerInstance.info(PhoneServiceLogIds.PS_FAVORITE_CONTACT_MANAGER_IS_ADD_POSSIBLE, isAddPossible);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isAddpossible: " + isAddPossible);
        TraceLog.exitLog();
        return isAddPossible;
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {

        String deviceId = favoriteContactData.getDeviceId();
        // cancel favorite contact handle task if it is already running and execute as new one
        if (mFavoriteContactHandleTaskMap != null) {
            if (mFavoriteContactHandleTaskMap.containsKey(deviceId)
                    && mFavoriteContactHandleTaskMap.get(deviceId).getStatus()
                    != AsyncTask.Status.FINISHED) {
                mFavoriteContactHandleTaskMap.get(deviceId).cancel(true);
            }
            mFavoriteContactHandleTaskMap.put(deviceId,
                    new FavoriteContactHandleTask(deviceId));
            mFavoriteContactHandleTaskMap.get(deviceId)
                    .executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, FavoriteTask.REMOVE, favoriteContactData);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAVORITE_CONTACT_TASK_MAP_IS_NULL,
                    "FavouriteContactMananger addFavoriteContact"
                            + LOG_FAVORITE_CONTACTTASK_NULL);
        }
        updateCachedContact(favoriteContactData, false);
    }

    /**
     * @brief Method to add shortcut contact to the device.
     * @param favoriteContactData : Details of the contact.
     */
    public void addShortcutContact(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        if (mContactsDbHelper != null && favoriteContactData != null) {
            new FavoriteContactHandleTask(favoriteContactData.getDeviceId())
                    .executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, FavoriteTask.ADD_SHORTCUT, favoriteContactData);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_FAVORITE_CONTACT_MANAGER_ADD_SHORTCUT_DATA_NULL,
                    "FavoriteContactManager.addShortcutContact mContactsDbHelper is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the shortcut contact from table.
     * @param shortcutId : Id of shortcut data
     * @return FavoriteContactData :  Shortcut data.
     */
    public synchronized FavoriteContactData getShortcut(String shortcutId) {
        mPhoneServiceUtilities.enforcePersonalInfoPermission("FCM getShortcut");
        TraceLog.entryLog();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        if (mContactsDbHelper != null) {
            favoriteContactData = mContactsDbHelper.getShortcutFromTable(shortcutId);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.FCM_FCD_GS_MCONTACTS_DB_HELPER_NULL);
        }
        TraceLog.exitLog();
        return favoriteContactData;
    }

    /**
     * @brief Method to remove the shortcut contact from table.
     * @param shortcutId : Id of shortcut data
     */
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        if (mContactsDbHelper != null) {
            mContactsDbHelper.removeShortcutContactFromTable(shortcutId);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.FCM_RS_MCONTACTS_DB_HELPER_NULL);
        }
    }

    /**
     * @brief Method to remove all shortcuts
     */
    public void removeAllShortcuts() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        if (mContactsDbHelper != null) {
            mContactsDbHelper.removeAllShortcuts();
        }
    }

    /**
     * @brief Method to fetch all favorite contacts saved for the given device.
     * @param deviceId  : Device id of the connected phone.
     * @param profileId : User profile id on the connected phone.
     * @return List&lt;FavoriteContactData&gt; : List of favorite contacts.
     */
    public synchronized List<FavoriteContactData> getFavoriteContacts(String deviceId, String profileId) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("FCM getFavoriteContacts");
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        if (mContactsDbHelper != null && deviceId != null && profileId != null) {
            favoriteContactDataList = mContactsDbHelper.getFavoriteContactsFromTable(deviceId,
                    profileId, false);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.FCM_GFC_MCONTACTS_DB_HELPER_NULL);
        }
        TraceLog.exitLog();
        return favoriteContactDataList;
    }

    /**
     * @brief Method to fetch all shortcuts contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @return List&lt;FavoriteContactData&gt; : List of shortcut contacts.
     */
    public synchronized List<FavoriteContactData> getShortCutContacts(String deviceId) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("FCM getShortCutContacts");
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        if (mContactsDbHelper != null) {
            favoriteContactDataList = mContactsDbHelper.getFavoriteContactsFromTable(deviceId,
                    PhoneServiceConstants.DEFAULT_PROFILE_ID, true);
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_FAVORITE_CONTACT_MANAGER_GET_SHORTCUT_CONTACTS_DB_HELPER_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " mContactsDbHelper is null");
        }
        mLogerInstance.info(PhoneServiceLogIds.PS_FAVORITE_CONTACT_MANAGER_SHORTCUT_CONTACTS_SIZE,
                favoriteContactDataList.size());
        TraceLog.exitLog();
        return favoriteContactDataList;
    }

    /**
     * @brief Method used to update DB  when favorite list is changed.
     * @param newPosition : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    public void changeFavoriteContactListPosition(int newPosition,
                                                  FavoriteContactData favoriteContactData) {
        if (favoriteContactData != null) {

            String deviceId = favoriteContactData.getDeviceId();
            // cancel favorite contact handle task if it is already running and execute as new one
            if (mFavoriteContactHandleTaskMap != null) {
                if (mFavoriteContactHandleTaskMap.containsKey(deviceId)
                        && mFavoriteContactHandleTaskMap.get(deviceId).getStatus()
                        != AsyncTask.Status.FINISHED) {
                    mFavoriteContactHandleTaskMap.get(deviceId).cancel(true);
                }
                mFavoriteContactHandleTaskMap.put(deviceId,
                        new FavoriteContactHandleTask(deviceId));
                mFavoriteContactHandleTaskMap.get(deviceId)
                        .executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, FavoriteTask.REORDER, newPosition,
                        favoriteContactData);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAVORITE_CONTACT_TASK_MAP_IS_NULL,
                        "FavouriteContactMananger changeFavoriteContactListPosition"
                                + LOG_FAVORITE_CONTACTTASK_NULL);
            }

        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAVORITE_CONTACT_IS_NULL,
                    "FavouriteContactMananger changeFavoriteContactListPosition"
                            + " Favorite contact null ");
        }
    }

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @return boolean : return true if specific contact is available
     */
    public boolean isValidShortcut(String deviceId, int contactId) {
        TraceLog.entryLog();
        boolean isValid = false;
        if (mContactsDbHelper != null) {
            isValid = mContactsDbHelper.isValidShortcut(deviceId, contactId);
        }
        TraceLog.exitLog();
        return isValid;
    }

    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutDatas : represents shortcut ids from db insertion
     */
    public void addShortcuts(List<FavoriteContactData> shortcutDatas) {
        TraceLog.entryLog();
        if (mContactsDbHelper != null) {
            mContactsDbHelper.addShortcuts(shortcutDatas);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialize values.
     */
    private void init() {
        TraceLog.entryLog();
        setContactsDbHelper();
        TraceLog.exitLog();
    }

    /**
     * @brief AsyncTask Class to handle all background operations in Favorite Contacts .
     */
    private class FavoriteContactHandleTask extends AsyncTask<Object, Void, Object> {
        /**
         * Constant to represent Zero Index value.
         */
        static final int TASK_OBJECT_INDEX = PhoneServiceConstants.DEFAULT_INDEX_ZERO;

        /**
         * Constant to represent  Index One value.
         */
        static final int FIRST_INPUT_PARAM_INDEX = PhoneServiceConstants.INDEX_ONE;

        /**
         * Constant to represent Index Two value.
         */
        static final int SECOND_INPUT_PARAM_INDEX = PhoneServiceConstants.INDEX_TWO;
        String mDeviceId;
        FavoriteTask mTask;


        public FavoriteContactHandleTask(String deviceId) {
            this.mDeviceId = deviceId;
        }

        /**
         * @brief Method to handle background processes.
         * @param objects : List of input objects.
         */
        @Override
        protected Object doInBackground(Object[] objects) {
            TraceLog.entryLog();
            Object result = null;
            if (mContactsDbHelper != null && objects != null) {
                mTask = (FavoriteTask) objects[TASK_OBJECT_INDEX];
                switch (mTask) {
                    case ADD:
                        result = mContactsDbHelper.insertFavoriteContactToTable((FavoriteContactData)
                                objects[FIRST_INPUT_PARAM_INDEX]);
                        break;


                    case REMOVE:
                        result = mContactsDbHelper.removeFavoriteContactFromTable((FavoriteContactData)
                                objects[FIRST_INPUT_PARAM_INDEX]);
                        break;

                    case REORDER:
                        result = mContactsDbHelper.changeFavoriteContactListPosition((Integer)
                                objects[FIRST_INPUT_PARAM_INDEX], (FavoriteContactData)
                                objects[SECOND_INPUT_PARAM_INDEX]);
                        break;

                    case ADD_SHORTCUT:
                        result = mContactsDbHelper.insertFavoriteContactToTable((FavoriteContactData)
                                objects[FIRST_INPUT_PARAM_INDEX]);
                        break;

                    default:
                        mLogerInstance.warn(PhoneServiceLogIds
                                        .PHONE_SERVICE_UNHANDLED_TASK_IN_FAVORITE_CONTACTS,
                                "FavouriteContactMananger Unhandled Task in favorite contacts");
                        break;

                }
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.FCM_DIB_MCONTACTS_DB_HELPER_NULL);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "DoInBg result: " + result);
            TraceLog.exitLog();
            return result;
        }

        /**
         * @brief Method to handle background processes.
         * @param result : Result from DB transaction.
         */
        @Override
        protected void onPostExecute(Object result) {
            super.onPostExecute(result);
            TraceLog.entryLog();
            if (result != null) {
                //Changed the check to two blocks in order to perform encryption
                // only if the task was successful.
                if (mServiceStatusListener != null) {
                    if (mTask != FavoriteTask.ADD_SHORTCUT) {
                        ArrayList<FavoriteContactData> favoriteContactDataList =
                                (ArrayList<FavoriteContactData>) result;
                        Bundle dataBundle = new Bundle();
                        dataBundle.putString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID, mDeviceId);
                        dataBundle.putParcelableArrayList(PhoneServiceConstants.KeyType
                                .KEY_FAVORITES_CONTACTS_LIST, favoriteContactDataList);
                        mServiceStatusListener.broadCastCallbacks(PhoneServiceConstants.NotificationType
                                .NOTIFY_FAVORITE_CONTACTS_CHANGED, dataBundle);
                    }
                }
                //Fix for 61745
                //If the task to manipulate favorites was successful, encrypt the change.
                //During ign on/off, the db may be null and task will return null value
                // so encryption should not occur
                Thread encryptionThread = new Thread(() -> {
                    //encryption of favorites are done in a separate thread to avoid delay.
                    if (EncryptionUtils.isFileExists(PhoneServiceConstants.PHONE_DB_FILE_NAME)) {
                        EncryptionUtils encryptionUtils = new EncryptionUtils();
                        encryptionUtils.encryptDatabase(PhoneServiceConstants.PATH_TO_PHONE_DB,
                                PhoneServiceConstants.PATH_TO_ENC_PHONE_DB);
                    }
                });
                encryptionThread.start();
            }
            // remove favorite contact handle task from mFavoriteContactHandleTaskMap when the task is finished
            if (mFavoriteContactHandleTaskMap != null && mFavoriteContactHandleTaskMap.get(mDeviceId) != null) {
                mFavoriteContactHandleTaskMap.remove(mDeviceId);
            }
            TraceLog.exitLog();
        }
    }

    enum FavoriteTask {
        ADD,
        REMOVE,
        REORDER,
        ADD_SHORTCUT
    }

    /**
     * @brief Method to update the cached list in service with respective favorite status.
     * @param favoriteContactData : Favorite contact instance.
     * @param isFavorite : boolean indicating favorite or not
     */
    public void updateCachedContact(FavoriteContactData favoriteContactData, boolean isFavorite) {
        TraceLog.entryLog();
        ContactsDbManager contactsDbManager = ContactsDbManager.getInstance(mContext);
        ContactsDataHandler dataHandler = ContactsDataHandler.getInstance();
        if (favoriteContactData != null) {
            int contactPosition = contactsDbManager.getContactListPosition(favoriteContactData.getContactId());
            List<ContactEntry> cachedList = dataHandler.getCachedContactList(favoriteContactData.getDeviceId());
            if ((cachedList != null) && (!cachedList.isEmpty()) && cachedList.size() > contactPosition) {
                ContactEntry data = cachedList.get(contactPosition);
                if (data != null) {
                    if (data.getContactNumbers() != null && data.getContactNumbers().isEmpty()) {
                        mLogerInstance.info(PhoneServiceLogIds.PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_LIST_EMPTY);
                    } else {
                        if (data.getContactNumbers() != null) {
                            for (ContactNumber number : data.getContactNumbers()) {
                                if (number != null && number.getNumber().equals(favoriteContactData.getContactNumber())
                                        && number.getType() == favoriteContactData.getContactType()
                                        && data.getContactId() == favoriteContactData.getContactId()) {
                                    int numPosition = data.getContactNumbers().indexOf(number);
                                    number.setFavorite(isFavorite);
                                    data.getContactNumbers().set(numPosition, number);
                                    cachedList.set(contactPosition, data);
                                    dataHandler.setCachedContactList(favoriteContactData.getDeviceId(), cachedList);
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "cached size: "
                                            + cachedList.size() + " contactPos: " + contactPosition
                                            + " cachedItem: " + cachedList.get(contactPosition));
                                    mLogerInstance.info(PhoneServiceLogIds
                                            .PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_LIST_SIZE, cachedList.size());
                                    break;
                                }
                            }
                        }
                    }

                } else {
                    mLogerInstance.info(PhoneServiceLogIds.PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_CONTACT_ENTRY_NULL);
                }
            }
        } else {
            mLogerInstance.info(PhoneServiceLogIds.PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_FAVORITE_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "favorite contact is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the favorite contact limit for different screen sizes
     */
    public int getFavoriteContactLimit() {
        TraceLog.entryLog();
        int maxFavorites = PhoneServiceConstants.FAVORITE_CONTACTS_MAX_COUNT;
        int screenSize = PhoneServiceUtilities.getScreenSize(mContext);
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            maxFavorites = PhoneServiceConstants.FAVORITE_CONTACTS_MAX_COUNT_WL;
        } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            maxFavorites = PhoneServiceConstants.FAVORITE_CONTACTS_MAX_COUNT_TEN_DOT_ONE;
        } else {
            //Do nothing.
        }
        TraceLog.exitLog();
        return maxFavorites;
    }
}
