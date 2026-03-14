/**
 * @file        IMarketTypeSorting.java
 * @brief       This class is used to invoke market type sorting.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import java.util.List;

/**
 * @brief This class is used sort contacts depends on market area and country code.
 */
public interface IMarketTypeSorting {

    /**
     * @brief Override function used to sort contact entries for Apac market.
     * @param contactEntries : contact list for sorting
     */
    void sort(List<ContactEntry> contactEntries);
}
