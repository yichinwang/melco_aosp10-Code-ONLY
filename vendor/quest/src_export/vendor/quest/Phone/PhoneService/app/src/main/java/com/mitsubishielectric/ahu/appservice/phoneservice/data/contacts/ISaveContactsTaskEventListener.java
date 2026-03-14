/**
 * @file        ISaveContactsTaskEventListener.java
 * @brief       Interface to notify contacts save task events
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import java.util.List;

/**
 * @brief Interface used to notofy save contacts task events
 */
public interface ISaveContactsTaskEventListener {
    /**
     * @brief Function executed when contacts saving completed
     * @param deviceId : Device address
     * @param contactEntryList : Contact list which is saved to DB
     */
    void onContactsSavedToDb(String deviceId, List<ContactEntry> contactEntryList);
}
