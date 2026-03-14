/**
 * @file        SavePhoneBookTask.java
 * @brief       Class used to save contacts to DB
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Async task used to save contacts to DB
 */
public class SavePhoneBookTask extends AsyncTask<Bundle, Void, Bundle> {

    /**
     * List of contacts to insert
     */
    private List<ContactEntry> mListToInsert;

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance to save Application context
     */
    private Context mContext;

    /**
     * Listener instance to notify contact save task events
     */
    private ISaveContactsTaskEventListener mListener;

    /**
     * @brief Constructor for SavePhoneBookTask.
     * @param context : Application context
     * @param listener : Listener to notify save task events
     */
    public SavePhoneBookTask(Context context, ISaveContactsTaskEventListener listener) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        mListener = listener;
        mListToInsert = new ArrayList<>();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method for handling the contacts save operation
     * @param bundles :  Represents information required for save operation
     */
    @Override
    protected Bundle doInBackground(Bundle[] bundles) {
        TraceLog.entryLog();
        int listSize = PhoneServiceConstants.DEFAULT_INDEX_ZERO;
        mListToInsert.clear();
        Bundle bundle = bundles[PhoneServiceConstants.DEFAULT_INDEX_ZERO];
        String accountName = bundle.getString(PhoneServiceConstants.ContactBundle.DEVICE_ID);
        ArrayList<ContactEntry> phoneBookEntries = bundle.getParcelableArrayList(
                PhoneServiceConstants.ContactBundle.PHONEBOOK_LIST);
        ContactsDbHelper dbHelper = ContactsDbHelper.getDbInstance(mContext);

        if (phoneBookEntries != null && !phoneBookEntries.isEmpty()) {
            ContactsDbManager dbManager = ContactsDbManager.getInstance(mContext);
            List<ContactEntry> existingContactList = dbManager.getCachedContactList(accountName);
            List<ContactEntry> cachedList = new ArrayList<>();
            if (existingContactList != null) {
                cachedList.addAll(existingContactList);
            }
            if (!cachedList.isEmpty()) {
                mListToInsert.addAll(processPhonebookToInsert(accountName, phoneBookEntries, cachedList));
            } else {
                HashMap<Integer, ContactEntry> currentContactHash = getPhoneBookMap(phoneBookEntries);
                List<Integer> currentHashCode = new ArrayList<>(currentContactHash.keySet());
                List<ContactEntry> insertList = new ArrayList<>();
                for (int hashCode : currentHashCode) {
                    insertList.add(currentContactHash.get(hashCode));
                }
                mLoggerInstance.info(PhoneServiceLogIds
                        .PHONE_SERVICE_SAVE_PHONE_BOOK_TASK_IN_BG_CURRENT_CONTACT_HASH_SIZE, currentHashCode.size());
                mListToInsert.addAll(insertList);
            }
            if (!mListToInsert.isEmpty() && dbHelper != null) {
                dbHelper.insertContactList(mListToInsert, accountName);
                listSize = mListToInsert.size();
            }
        } else {
            mLoggerInstance.warn(PhoneServiceLogIds.SPBT_DIB_PHNBOOK_ENTRIES_LIST_NULL);
        }

        Bundle saveComplete = new Bundle();
        saveComplete.putString(PhoneServiceConstants.ContactBundle.DEVICE_ID, accountName);

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "List size saved : " + listSize);
        mLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SAVE_PHONE_BOOK_TASK_IN_BG_SAVED_LIST_SIZE,
                listSize,
                "PhoneService SavePhoneBookTask doInBackground List size saved : " + listSize);
        TraceLog.exitLog();
        return saveComplete;
    }

    /**
     * @brief Function used to process the list, so that only new entries are added to the DB
     * @param deviceId : deviceId of the device to which insertion to be performed
     * @param currentList : New contact list obtained from provider
     * @param cachedList : cached contact list already available in DB
     * @return List&lt;ContactEntry&gt; New contact list entry list
     */
    private List<ContactEntry> processPhonebookToInsert(String deviceId, List<ContactEntry> currentList,
                                                List<ContactEntry> cachedList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "currentList=" + currentList.size() + ",cachedList=" + cachedList.size());
        mLoggerInstance.info(PhoneServiceLogIds.PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_DEVICE_ID,
                deviceId);
        mLoggerInstance.info(PhoneServiceLogIds
                        .PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_CURRENT_CACHED_LIST,
                new Integer[]{currentList.size(), cachedList.size()});
        HashMap<Integer, ContactEntry> currentContactHash;
        HashMap<Integer, ContactEntry> cachedContactHash;

        currentContactHash = getPhoneBookMap(currentList);
        cachedContactHash = getPhoneBookMap(cachedList);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "currentContactHash:" + currentContactHash.keySet().size());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "cachedContactHash:" + cachedContactHash.keySet().size());

        List<Integer> currentHashCode = new ArrayList<>();
        currentHashCode.addAll(currentContactHash.keySet());
        List<Integer> cachedHashCode = new ArrayList<>();
        cachedHashCode.addAll(cachedContactHash.keySet());
        currentHashCode.removeAll(cachedHashCode);
        List<ContactEntry> insertList = new ArrayList<>();
        insertList.clear();
        ContactsDbHelper dbHelper = ContactsDbHelper.getDbInstance(mContext);
        ////CACDF-145387: To retain the both shortcuts and favorites
        List<FavoriteContactData> favoriteContactList = new ArrayList<>();
        //To add favorite contact to list
        favoriteContactList.addAll(dbHelper.getFavoriteContactsFromTable(deviceId,
                PhoneServiceConstants.DEFAULT_PROFILE_ID, false));
        //To add shortcut contact to list
        favoriteContactList.addAll(dbHelper.getFavoriteContactsFromTable(deviceId,
                PhoneServiceConstants.DEFAULT_PROFILE_ID, true));

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Available fav list : "
                + favoriteContactList.size());
        mLoggerInstance.info(PhoneServiceLogIds.PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_FAV_LIST_SIZE,
                favoriteContactList.size());
        //List used for printing shortcuts and favorites
        List<String> favoritedNumbers = new ArrayList<>();
        List<String> shortcutNumbers = new ArrayList<>();

        for (int hashCode : currentHashCode) {
            ContactEntry entry = currentContactHash.get(hashCode);
            /*  Used to check and set if the newly added number is already available in cache and is favorited in HU,
             *  Fix done as part of CACDF-51011
             */
            if (!favoriteContactList.isEmpty()) {
                entry.getContactNumbers()
                        .forEach(newEntry -> favoriteContactList.stream()
                                .filter(favContact -> favContact.getContactNumber().equals(newEntry.getNumber()))
                                .limit(1)
                                .forEach(favContact -> {
                                    //Here contact number edit case will not be updated.
                                    if (!favoritedNumbers.contains(favContact.getContactNumber())) {
                                        if (favContact.isShortCut()) {
                                            ///CACDF-145387: To remove old shortcut before updating with new contact
                                            dbHelper.removeShortcutContactFromTable(favContact.getShortcutId());

                                            newEntry.setShortcut(true);
                                            newEntry.setShortcutId(favContact.getShortcutId());
                                            shortcutNumbers.add(favContact.getContactNumber());
                                        } else {
                                            newEntry.setFavorite(true);
                                            newEntry.setFavoritePosition(favContact.getPosition());
                                            favoritedNumbers.add(favContact.getContactNumber());
                                        }
                                    }
                                }));
            } else {
                //Do nothing
            }
            insertList.add(entry);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Favourited Numbers : "
                + favoritedNumbers.toString());
        mLoggerInstance.info(PhoneServiceLogIds.PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_FAVORITED_LIST_SIZE,
                favoritedNumbers.size());

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Shortcut Numbers : "
                + shortcutNumbers.toString());
        mLoggerInstance.info(PhoneServiceLogIds.PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_SHORTCUT_SIZE,
                shortcutNumbers.size());

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Contacts to insert count : "
                + insertList.size());
        mLoggerInstance.info(PhoneServiceLogIds.PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_LIST_SIZE,
                insertList.size());
        TraceLog.exitLog();
        return insertList;
    }

    /**
     * @brief Overridden method invoked when contact save is completed.
     * @param bundle : Instance of bundle to store the result of contact saving.
     */
    @Override
    protected void onPostExecute(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null) {
            String deviceId = bundle.getString(PhoneServiceConstants.ContactBundle.DEVICE_ID);
            //List<ContactEntry> list = bundle.getParcelableArrayList(PhoneServiceConstants.BUNDLE_SAVED_CONTACTS_SIZE);
            //Fix for  CACDF-49563
            //If any contacts are added, Abc index list is reset to update position
            if (mListToInsert.size() > PhoneServiceConstants.COUNT_ZERO) {
                ContactsDbManager dbManager = ContactsDbManager.getInstance(mContext);
                dbManager.resetAbcSectionIndex(deviceId);
            }
            mListener.onContactsSavedToDb(deviceId, mListToInsert);
        }
        TraceLog.exitLog();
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
}