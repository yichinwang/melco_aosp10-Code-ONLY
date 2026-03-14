/**
 * @file        ContactsSortingManager.java
 * @brief       This class is used sort contacts depends on market area and country code.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.provider.ContactsContract;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * @brief This class is used sort contacts depends on market area and country code.
 */
public class ContactsSortingManager {

    /**
     * Instance of ContactsSortingManager
     */
    private static ContactsSortingManager sContactsSortingManager = null;

    /**
     * Instance of Log dog
     */
    private static LogUtility sLoggerInstance;

    /**
     * Order at which contact numbers to be listed
     */
    List<Integer> mContactNumbersOrder = Arrays.asList(ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,
            ContactsContract.CommonDataKinds.Phone.TYPE_HOME,
            ContactsContract.CommonDataKinds.Phone.TYPE_WORK);

    /**
     * Market area code.
     */
    private int mMarketArea;

    /**
     * Country code.
     */
    private int mCountryCode;

    /**
     * Instance of IMarketTypeSorting.
     */
    private IMarketTypeSorting mMarketTypeSorting;

    /**
     * @brief Constructor used to make ContactsSortingManager as singleton class.
     */
    private ContactsSortingManager() {}

    /**
     * @brief Static method to create single instance of ContactsSortingManager class
     * @return ContactsSortingManager : Return the instance of ContactsSortingManager .
     */
    public static synchronized ContactsSortingManager getInstance() {
        TraceLog.entryLog();
        if (sContactsSortingManager == null) {
            sContactsSortingManager = new ContactsSortingManager();
            sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        }
        TraceLog.exitLog();
        return sContactsSortingManager;
    }

    /**
     * @brief Method used to initialise the market area and country code.
     * @param marketArea  : market area code for sorting the contact list.
     * @param countryCode : country code for sorting the contact list.
     */
    public void init(int marketArea, int countryCode) {
        TraceLog.entryLog();
        this.mMarketArea = marketArea;
        this.mCountryCode = countryCode;
        initMarketTypeSorting();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to initialise the type of  market area for sorting
     */
    private void initMarketTypeSorting() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "ContactsSortingManager marketArea: " + mMarketArea);
        sLoggerInstance.info(PhoneServiceLogIds.CONTACTS_SORTING_MANAGER_MARKET_AREA, mMarketArea);
        if (mMarketArea == PhoneServiceConstants.MARKET_TYPE_APAC) {
            mMarketTypeSorting = new ApacMarketArea(mCountryCode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to sort the contact list
     * @param contactEntries : contact entry list for sorting
     */
    public void sortContactList(List<ContactEntry> contactEntries) {
        TraceLog.entryLog();
        if (mMarketTypeSorting != null) {
            mMarketTypeSorting.sort(contactEntries);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to sort the contact numbers
     * @param contactEntries : contact entry list for sorting
     */
    public void sortContactNumbersByType(List<ContactEntry> contactEntries) {
        TraceLog.entryLog();
        if (contactEntries != null) {
            for (ContactEntry contactEntry : contactEntries) {
                List<ContactNumber> contactNumbers = contactEntry.getContactNumbers();
                if (contactNumbers != null) {
                    Collections.sort(contactNumbers, mComparator);
                    contactEntry.setContactNumbers(new ArrayList<>(contactNumbers));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to sort the contact numbers
     * @param contactEntry : contact entry for sorting
     */
    public void sortContactNumbersByType(ContactEntry contactEntry) {
        TraceLog.entryLog();
        if (contactEntry != null) {
            List<ContactNumber> contactNumbers = contactEntry.getContactNumbers();
            if (contactNumbers != null) {
                Collections.sort(contactNumbers, mComparator);
                contactEntry.setContactNumbers(new ArrayList<>(contactNumbers));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Comparator used for sorting contact numbers based on the order provided
     */
    Comparator<ContactNumber> mComparator = (contactNumber1, contactNumber2) -> {
        int index1 = mContactNumbersOrder.indexOf(contactNumber1.getType());
        int index2 = mContactNumbersOrder.indexOf(contactNumber2.getType());
        int value;
        if (index1 == PhoneServiceConstants.INVALID_VALUE && index2 == PhoneServiceConstants.INVALID_VALUE) {
            value = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
        } else if (index1 == PhoneServiceConstants.INVALID_VALUE && index2 > PhoneServiceConstants.INVALID_VALUE) {
            value = PhoneServiceConstants.DEFAULT_VALUE_ONE;
        } else if (index2 == PhoneServiceConstants.INVALID_VALUE) {
            value = PhoneServiceConstants.INVALID_VALUE;
        } else {
            value = Integer.compare(index1, index2);
        }
        return value;
    };
}