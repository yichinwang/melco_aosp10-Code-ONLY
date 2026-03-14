/**
 * @file        KoreanContactListComparator.java
 * @brief       This class is used sort korean contacts in APAC market.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      AYSHA CN
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import java.util.Comparator;


/**
 * @brief This class is used sort korean contacts in APAC market.
 */
public class KoreanContactListComparator implements Comparator<ContactEntry> {

    /************************************** RULES **************************************/
    // For Korean contacts, system shall use a combination of Korean character strings,
    // sequence by "Last Name" "First Name" without space separator as the sort key.
    //
    // Sort Korean contacts and Non-Korean contacts together by Unicode order.
    // English contacts order shall follow global requirement.
    //
    /************************************** RULES **************************************/

    /**
     * @brief Constructor of JapaneseContactListComparator class.
     */
    public KoreanContactListComparator() {
    //Empty Constructor.
    }

    /**
     * @brief Overridden function of Comparator class used to sort contacts.
     * @return int sorted list
     */
    @Override
    public int compare(ContactEntry o1, ContactEntry o2) {
        //In case of korean market, both korean and non-korean contacts are sorted in unicode order.
        int result;
        String primaryKey1 = o1.getContactName().getSecondaryName();
        String primaryKey2 = o2.getContactName().getSecondaryName();
        if (null == primaryKey1) {
            primaryKey1 = PhoneServiceConstants.EMPTY_STRING;
        }
        if (null == primaryKey2) {
            primaryKey2 = PhoneServiceConstants.EMPTY_STRING;
        }
        if (primaryKey1.isEmpty() && !primaryKey2.isEmpty()) {
            // if secondary display name of first contact is empty and that of second contact is non-empty.
            result = PhoneServiceConstants.RETURN_VALUE_ONE;
        } else if (!primaryKey1.isEmpty() && primaryKey2.isEmpty()) {
            // if secondary display name of first contact is not empty and that of second contact is empty.
            result = PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE;
        } else if (primaryKey1.isEmpty() && primaryKey2.isEmpty()) {
            // if secondary display name of both the contacts is empty, display name is used for sorting.
            // display name is sorted in unicode order.
            result = String.CASE_INSENSITIVE_ORDER.compare(o1.getContactName().getDisplayName(),
                    o2.getContactName().getDisplayName());
        } else {
            //If both secondary display name is non-empty then these are sorted in unicode order.
            result = String.CASE_INSENSITIVE_ORDER.compare(primaryKey1, primaryKey2);
        }
        return result;
    }
}
