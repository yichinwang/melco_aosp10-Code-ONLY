/**
 * @file        IContactsDownloadEventListener.java
 * @brief       Interface to notify contacts download events
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import java.util.List;

/**
 * @brief Inteface to notify contacts download event status
 */
public interface IContactsDownloadEventListener {
    /**
     * @brief Function executed when contacts download completed
     * @param deviceId : Device address
     * @param contactEntryList : Contacts list
     */
    void onContactsDownloadComplete(String deviceId, List<ContactEntry> contactEntryList);
}
