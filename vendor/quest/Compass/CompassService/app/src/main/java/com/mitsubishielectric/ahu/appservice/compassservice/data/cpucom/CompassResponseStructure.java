/**
 * @file        CompassResponseStructure.java
 * @brief       This class represents the structure for Compass response.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Mounika
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


public class CompassResponseStructure {

    /**
     * Member variable to hold the byte value of compass direction status.
     */
    private byte mDirectionStatus;

    /**
     * Member variable to hold the byte value of compass direction raw(high) status.
     */
    private byte mDirectionRawHighStatus;

    /**
     * Member variable to hold the byte value of compass direction raw(low) status.
     */
    private byte mDirectionRawLowStatus;

    /**
     * Member variable to hold the byte value of compass calibration mode.
     */
    private byte mCalibrationMode;

    /**
     * Member variable to hold the byte value of compass variable value.
     */
    private byte mVariableValue;

    /* instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public CompassResponseStructure(byte[] data) {
        entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_SRV_FUNCTION_ID);
        if (data != null) {
            if (data.length == CompassServiceConstants.COMPASSDATALENGTH) {
                mDirectionStatus = data[CompassServiceConstants.COMPASSDIRECTIONINDEX];
                mDirectionRawHighStatus = data[CompassServiceConstants.COMPASSDIRECTIONRAWHIGHINDEX];
                mDirectionRawLowStatus = data[CompassServiceConstants.COMPASSDIRECTIONRAWLOWINDEX];
                mCalibrationMode = data[CompassServiceConstants.COMPASSCALIBRATIONMODEINDEX];
                mVariableValue = data[CompassServiceConstants.COMPASSVARVALUEINDEX];
            } else {
                mLogerInstance.debug(CompassServiceLogIds.COMPASS_COMPASSRESPONSESTRUCTURE_DATALENGTH,
                        "AntiTheftResponseStructure length : " + data.length);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get the mDirectionStatus of the entered code.
     * @return int : Result of the entered code.
     */
    public int getDirectionStatus() {
        mLogerInstance.info(CompassServiceLogIds.COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONSTATUS,
                mDirectionStatus);
        return mDirectionStatus;
    }

    /**
     * @brief Method to get the mDirectionRawHighStatus of the entered code.
     * @return byte : Status of entered code.
     */
    public byte getDirectionRawHighStatus() {
        mLogerInstance.info(CompassServiceLogIds.COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONRAWSTATUS,
                mDirectionRawHighStatus);
        return mDirectionRawHighStatus;
    }

    /**
     * @brief Method to get the mDirectionRawLowStatus of the entered code.
     * @return byte : Status of entered code.
     */
    public byte getDirectionRawLowStatus() {
        mLogerInstance.info(CompassServiceLogIds.COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONRAWLOWSTATUS,
                mDirectionRawLowStatus);
        return mDirectionRawLowStatus;
    }

    /**
     * @brief Method to get compass calibration mode .
     * @return int : calibration mode 0 or 1.
     */
    public int getCalibrationMode() {
        mLogerInstance.info(CompassServiceLogIds.COMPASS_COMPASSRESPONSESTRUCTURE_GETCALIBRATIONMODE,
                mCalibrationMode);
        return mCalibrationMode;
    }


    /**
     * @brief Method to get variable value.
     * @return int : variable value 0 to 14, 15 for sna.
     */
    public int getVariableValue() {
        mLogerInstance.info(CompassServiceLogIds.COMPASS_COMPASSRESPONSESTRUCTURE_GETVARIABLEVALUE,
                mVariableValue);
        return mVariableValue;
    }
}
