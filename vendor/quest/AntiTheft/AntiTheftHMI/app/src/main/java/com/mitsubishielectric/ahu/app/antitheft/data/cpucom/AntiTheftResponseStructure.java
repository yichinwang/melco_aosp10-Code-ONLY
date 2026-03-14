/**
 * @file        AntiTheftResponseStructure.java
 * @brief       This class represents the structure for AntiTheft response.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class represents the structure for AntiTheft response.
 */
public class AntiTheftResponseStructure {

    /**
     * Anti-theft notification data constants
     */
    private static final int ANTI_THEFT_DATA_LENGTH = 3;
    private static final int ANTI_THEFT_DATA_RESULT_INDEX = 0;
    private static final int ANTI_THEFT_DATA_STATUS_INDEX = 1;
    private static final int ANTI_THEFT_DATA_REMAINING_TIME_INDEX = 2;

    /**
     * Member variable to hold the value of byte Result.
     */
    private byte mResult;

    /**
     * Member variable to hold the value of byte status.
     */
    private byte mStatus;

    /**
     * Member variable to hold the value of byte remainingTime until user is blocked.
     */
    private byte mRemainingTime;

    /* instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public AntiTheftResponseStructure(byte[] data) {
        entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
        if (data != null) {
            if (data.length == ANTI_THEFT_DATA_LENGTH) {
                mResult = data[ANTI_THEFT_DATA_RESULT_INDEX];
                mStatus = data[ANTI_THEFT_DATA_STATUS_INDEX];
                mRemainingTime = data[ANTI_THEFT_DATA_REMAINING_TIME_INDEX];
            } else {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTRESPONSESTRUCTURE_DATALENGTH,
                        "AntiTheftResponseStructure length : " + data.length);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get the mResult of the entered code.
     * @return int : Result of the entered code.
     */
    public int getResult() {
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTRESPONSESTRUCTURE_GETRESULT, mResult);
        return mResult;
    }

    /**
     * @brief Method to get the mStatus of the entered code.
     * @return int : Status of entered code.
     */
    public int getStatus() {
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTRESPONSESTRUCTURE_GETSTATUS, mStatus);
        return mStatus;
    }

    /**
     * @brief Method to get remaining time for blocked .
     * @return int : Remaining time until is user is blocked.
     */
    public int getRemainingTime() {
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTRESPONSESTRUCTURE_GETREMAININGTIME, mRemainingTime);
        return mRemainingTime;
    }
}
