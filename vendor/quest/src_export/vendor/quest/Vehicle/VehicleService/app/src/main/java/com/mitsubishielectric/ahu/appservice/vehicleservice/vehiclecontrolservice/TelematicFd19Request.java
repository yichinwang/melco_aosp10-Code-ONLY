/**
 * @file      TelematicFd19Request.java
 * @brief     This class represents the structure for telematic fd19 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class represents the structure for telematic fd19 request.
 */
public class TelematicFd19Request {


    /**
     * Variable to store the value of Bed Lowering mode
     */
    private byte mBedLoweringStatus;


    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public TelematicFd19Request() {
        entryLog();
        mBedLoweringStatus = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        exitLog();
    }

    /**
     * @brief Getter method to get the Bed Lowering status
     * @return byte : Value of Bed Lowering Status
     */
    public byte getBedLoweringStatus() {
        TraceLog.log(Log.WARN, "TEST", "getBedLoweringStatus" + mBedLoweringStatus);
        return mBedLoweringStatus;
    }

    /**
     * @brief Setter method to set the value of Bed Lowering Status
     * @param  bedLoweringStatus : Value of Bed Lowering Status.
     */
    public void setBedLoweringStatus(byte bedLoweringStatus) {
        this.mBedLoweringStatus = bedLoweringStatus;
        TraceLog.log(Log.WARN, "TEST", "setBedLoweringStatus" + mBedLoweringStatus);
    }
}
