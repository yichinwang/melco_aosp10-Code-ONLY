/**
 * @file        ChineseContactListComparator.java
 * @brief       This class is used sort chinese contacts in APAC market.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      AYSHA CN
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Comparator;


/**
 * @brief This class is used sort chinese contacts in APAC market.
 */
public class ChineseContactListComparator implements Comparator<ContactEntry> {

    /************************************** RULES **************************************/
    // Sort non-Chinese contacts by Unicode order. English contacts order shall follow global
    //requirement.
    // System shall use a combination of Chinese character string, sequence by "Last Name" "First
    // Name" without space separator as the secondary sort key.
    // System shall transliterate the secondary sort key to Pinyin according to Han_Latin_Names
    // defined in ICU standard, and use it as the primary sort key.
    // Sort the primary sort key by alphabetical order. Consequently, Chinese contacts and English
    // contacts are mixed.
    // In case that the primary sort keys of 2 contacts are exactly the same, sort their secondary
    // sort keys by Unicode order.
    //
    /************************************** RULES **************************************/

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;


    /**
     * @brief Constructor of ChineseContactListComparator class.
     */
    public ChineseContactListComparator() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mLogerInstance.info(PhoneServiceLogIds.PS_CHINESE_CONTACT_LIST_COMPARATOR);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function of Comparator class used to sort contacts.
     * @param contactEntry1 : First contact to compare.
     * @param contactEntry2 : Second contact to compare.
     * @return int sorted list
     */
    @Override
    public int compare(ContactEntry contactEntry1, ContactEntry contactEntry2) {
        int result;
        String pinyinDisplayName = contactEntry1.getContactName().getPinyinName();

        if (null == pinyinDisplayName) {
            pinyinDisplayName = PhoneServiceConstants.EMPTY_STRING;
        }

        String primaryKey1 = pinyinDisplayName;
        primaryKey1 = primaryKey1.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);

        pinyinDisplayName = contactEntry2.getContactName().getPinyinName();

        if (null == pinyinDisplayName) {
            pinyinDisplayName = PhoneServiceConstants.EMPTY_STRING;
        }

        String primaryKey2 = pinyinDisplayName;
        primaryKey2 = primaryKey2.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);

        String s1 = primaryKey1;
        String s2 = primaryKey2;

        if (s1.isEmpty() && !s2.isEmpty()) {
            // if pinyin name of first contact is empty and that of second contact is non-empty.
            result = PhoneServiceConstants.RETURN_VALUE_ONE;
        } else if (s2.isEmpty() && !s1.isEmpty()) {
            // if pinyin name of first contact is not empty and that of second contact is empty.
            result = PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE;
        } else if (s1.isEmpty() && s2.isEmpty()) {
            // if secondary display name of both the contacts is empty, display name is used for sorting.
            // display name is sorted in unicode order.
            result = String.CASE_INSENSITIVE_ORDER.compare(contactEntry1.getContactName().getDisplayName(),
                    contactEntry2.getContactName().getDisplayName());
        } else {
            //pinyin comparison with default collator
            result = String.CASE_INSENSITIVE_ORDER.compare(s1, s2);
            if (result == PhoneServiceConstants.COUNT_ZERO) {
                //if pinyin name of two contacts are same then secondary display name is used for sorting.
                // secondary display name is sorted in unicode order.
                String secondaryDisplayName = contactEntry1.getContactName().getSecondaryName();
                if (null == secondaryDisplayName) {
                    secondaryDisplayName = PhoneServiceConstants.EMPTY_STRING;
                }
                String secondaryKey1 = secondaryDisplayName;
                secondaryKey1 = secondaryKey1.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);

                secondaryDisplayName = contactEntry2.getContactName().getSecondaryName();

                if (null == secondaryDisplayName) {
                    secondaryDisplayName = PhoneServiceConstants.EMPTY_STRING;
                }

                String secondaryKey2 = secondaryDisplayName;
                secondaryKey2 = secondaryKey2.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);
                result = String.CASE_INSENSITIVE_ORDER.compare(secondaryKey1, secondaryKey2);
            }
        }
        return result;
    }
}
