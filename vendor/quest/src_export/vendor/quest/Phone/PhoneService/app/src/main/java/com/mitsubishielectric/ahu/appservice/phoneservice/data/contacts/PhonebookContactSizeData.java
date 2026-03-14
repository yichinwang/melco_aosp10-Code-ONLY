/**
 * @file        PhonebookContactSizeData.java
 * @brief       Class used to keep each Connected BT device contact downloading path and size
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sreelal S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to keep each Connected BT device contacts downloading path and size
 */
public class PhonebookContactSizeData {

    /**
     * keep the contact fav path to ignore the notification of phonebook size
     */
    private static final String CONTACT_FAV_PATH = "fav";

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Map to store the phonebook path & size
     */
    private ConcurrentHashMap<String, Integer> mPhoneBookSizeAndPathMap = new ConcurrentHashMap<>();

    /**
     * keep phonebook downloading status once it gone.
     */
    private boolean mPbNotifyDownloadingStatusToHmi = false;

    /**
     * @brief Constructor of PhonebookContactSizeData.
     */
    public PhonebookContactSizeData() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the total no.of contact size from different paths.
     * @return int : total number of contact
     */
    public int getPhoneBookContactTotalSize() {
        int phoneBookSizeTotal = PhoneServiceConstants.VALUE_ZERO;
        if (mPhoneBookSizeAndPathMap.size() > PhoneServiceConstants.VALUE_ZERO) {
            for (String keys : mPhoneBookSizeAndPathMap.keySet()) {
                //Phone App service ignore the notification of phonebook size of FAV_PATH
                //path - telecom/fav.vcf
                if (!keys.contains(CONTACT_FAV_PATH)) {
                    phoneBookSizeTotal += mPhoneBookSizeAndPathMap.get(keys);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "" + " PB SizePath map is empty ");
            mLoggerInstance.warn(PhoneServiceLogIds.PS_PB_CONTACT_DATA_SIZE_PATH_MAP_EMPTY);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, ""
                + " PB SizePath map total size " + phoneBookSizeTotal);
        mLoggerInstance.info(PhoneServiceLogIds
                .PS_PB_CONTACT_DATA_SIZE_PATH_MAP_TOTAL_CONTACT_COUNT, phoneBookSizeTotal);
        return phoneBookSizeTotal;
    }

    /**
     * @brief Method used to keep the phone book path and contact size to a map
     * @param path : PhoneBook path
     * @param size : Contact size
     */
    public void setPhoneBookSizeAndPath(String path, int size) {
        mPhoneBookSizeAndPathMap.put(path, size);
    }

    /**
     * @brief Method used to get the phone book downloading status
     * @return boolean : Downloading status to HMI
     */
    public boolean getPbDownloadingStatusToHmi() {
        return mPbNotifyDownloadingStatusToHmi;
    }

    /**
     * @brief Method used to set the phone book downloading status
     * @param pbNotifyDownloadingStatusToHmi : Downloading status to HMI
     */
    public void setPbNotifyDownloadingStatusToHmi(boolean pbNotifyDownloadingStatusToHmi) {
        this.mPbNotifyDownloadingStatusToHmi = pbNotifyDownloadingStatusToHmi;
    }

    /**
     * @brief Method used to clear the phone book map on the first time contact syncing
     */
    public void clearPhoneBookSizeAndPathMap() {
        mPhoneBookSizeAndPathMap.clear();
    }

    /**
     * @brief Method used to print the all variable values
     */
    @NonNull
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("PhoneBookSizeAndPathMap");
        sb.append("{").append(mPhoneBookSizeAndPathMap.toString());
        sb.append("}");
        sb.append("PhoneBookDownloadingStatus");
        sb.append("{status:").append(mPbNotifyDownloadingStatusToHmi);
        sb.append("}");
        return sb.toString();
    }
}
