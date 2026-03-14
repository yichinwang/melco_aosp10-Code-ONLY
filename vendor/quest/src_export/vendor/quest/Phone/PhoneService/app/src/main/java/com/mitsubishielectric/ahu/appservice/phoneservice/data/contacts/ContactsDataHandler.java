/**
 * @file        ContactsDataHandler.java
 * @brief       This class is used to save cached and new contact list information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This class is used save contact list details.
 */
public class ContactsDataHandler {
    /**
     * Static instance to represent ContactDataHandler
     */
    private static ContactsDataHandler sInstance;

    /**
     * HashMap object to save cached contact data against the connected devices
     */
    private HashMap<String, List<ContactEntry>> mCachedContactList;

    /**
     * HashMap object to save new contact data against the connected devices
     */
    private HashMap<String, List<ContactEntry>> mNewContactList;

    /**
     * @brief Default constructor
     */
    private ContactsDataHandler() {
        mCachedContactList = new HashMap<>();
        mNewContactList = new HashMap<>();
    }

    /**
     * @brief Static method to instantiate the ContactDataHandler class
     * @return ContactsDataHandler object
     */
    public static synchronized ContactsDataHandler getInstance() {
        if (sInstance == null) {
            sInstance = new ContactsDataHandler();
        }

        return sInstance;
    }

    /**
     * @brief Function used to set cached contact list of the corresponding device
     * @param deviceId : Connected device address
     * @param cachedList : cached contact list
     */
    public void setCachedContactList(String deviceId, List<ContactEntry> cachedList) {
        if (cachedList != null) {
            mCachedContactList.remove(deviceId);
            mCachedContactList.put(deviceId, cachedList);
        }
    }

    /**
     * @brief Function used to get cached contact list of a device
     * @param deviceId : Connected device address
     * @return List&lt;ContactEntry&gt;
     */
    public List<ContactEntry> getCachedContactList(String deviceId) {
        return mCachedContactList.get(deviceId);
    }

    /**
     * @brief Function used to remove cached contact list from map
     * @param deviceId : Device address
     */
    public void removeCachedContactList(String deviceId) {
        mCachedContactList.remove(deviceId);
    }

    /**
     * @brief Function used to set New contact list against the device
     * @param deviceId : Connected device address
     * @param newList : New contact list
     */
    public void setNewContactList(String deviceId, List<ContactEntry> newList) {
        if (newList != null) {
            mNewContactList.remove(deviceId);
            mNewContactList.put(deviceId, newList);
        }
    }

    /**
     * @brief Function used to get new Contact list of a device
     * @param deviceId : Connected device address
     * @return List&lt;Contactntry&gt;
     */
    public List<ContactEntry> getNewContactList(String deviceId) {
        return mNewContactList.get(deviceId);
    }

    /**
     * @brief Function used to remove data from new contact list map
     * @param deviceId : Device address
     */
    public void removeNewContactList(String deviceId) {
        mNewContactList.remove(deviceId);
    }

    /**
     * @brief Function used to create hashcode list from input ContactEntry list
     * @param list : ContactEntry list
     * @return List&lt;Integer&gt;
     */
    public List<Integer> getContactHashCodeList(List<ContactEntry> list) {
        List<Integer> hashCodeList = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            for (ContactEntry entry : list) {
                hashCodeList.add(entry.hashCode());
            }
        }
        return hashCodeList;
    }
}
