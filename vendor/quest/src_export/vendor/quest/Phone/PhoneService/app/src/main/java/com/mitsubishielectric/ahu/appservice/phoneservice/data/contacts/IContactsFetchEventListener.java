/**
 * @file        IContactsFetchEventListener.java
 * @brief       Interface to notify contacts fetch events from android provider
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Inteface to notify contacts fetch events
 */
public interface IContactsFetchEventListener {
    /**
     * @brief Function executed when contacts fetch from provider is completed
     * @param deviceId : Device address
     * @param phonebookList : Fetched phonebook list
     * @param lastFetchContactId : Last contact id
     */
    void onContactsFetchCompleted(String deviceId, @Nullable List<ContactEntry> phonebookList,
                                  int lastFetchContactId, ArrayList<Integer> imageList);

    /**
     * @brief Method to update contact image.
     * @param contactImage : contact image
     * @param hashCode  : contact hashcode
     */
    void updateContactImage(byte[] contactImage, int hashCode);


}
