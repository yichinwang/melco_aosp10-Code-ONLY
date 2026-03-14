/**
 * @file        ContactsSortingManager.java
 * @brief       This class is used sort contacts of ApacMarket region.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.EmergencyConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.Collator;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * @brief This class is used sort contacts of ApacMarket region.
 */
public class ApacMarketArea implements IMarketTypeSorting {

    /**
     * Country code.
     */
    private int mCountryCode;

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Constructor used to initialise the country code.
     * @param countryCode : country code
     */
    public ApacMarketArea(int countryCode) {
        TraceLog.entryLog();
        this.mCountryCode = countryCode;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Override function used to sort contact entries for Apac market.
     * @param contactEntries : contact list for sorting
     */
    @Override
    public void sort(List<ContactEntry> contactEntries) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "ApacMarketArea sort contact entries size: " + contactEntries.size());
        mLoggerInstance.info(PhoneServiceLogIds.APAC_MARKET_AREA_SORT_CONTACT_ENTRIES_SIZE,
                contactEntries.size());
        Comparator<ContactEntry> comparator = decideCountrySorting();
        Collections.sort(contactEntries, comparator);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to decide the country code for sorting.
     * @return Comparator&lt;ContactEntry>&gt;: comparator according to country code.
     */
    private Comparator<ContactEntry> decideCountrySorting() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "ApacMarketArea countryCode: " + mCountryCode);
        mLoggerInstance.info(PhoneServiceLogIds.APAC_MARKET_AREA_COUNTRY_CODE, mCountryCode);
        Comparator<ContactEntry> comparator;
        switch (mCountryCode) {
            case EmergencyConstants.COUNTRY_CODE_JAPAN:
                comparator = new JapaneseContactListComparator();
                break;
            case EmergencyConstants.COUNTRY_CODE_CHINA_MAINLAND:
                comparator = new ChineseContactListComparator();
                break;
            case EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA:
                comparator = new KoreanContactListComparator();
                break;
            default:
                comparator = getDefaultComparator();
                break;
        }
        TraceLog.exitLog();
        return comparator;
    }

    /**
     * @brief Function used to get the default comparator.
     * @return Comparator&lt;ContactEntry>&gt;: default comparator.
     */
    private Comparator<ContactEntry> getDefaultComparator() {
        TraceLog.entryLog();
        Collator collator = Collator.getInstance();
        TraceLog.exitLog();
        return (o1, o2) -> collator.compare(o1.getContactName().getDisplayName(),
                o2.getContactName().getDisplayName());
    }
}
