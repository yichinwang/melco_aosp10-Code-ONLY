/**
 * @file      RadioA4Request.java
 * @brief     This class is the structure for Radio A4 request.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief This class is the structure for Radio A2 request.
 */
public class RadioA2Request {

    /**
     * Variable to store the value of Power Side Step Req.
     */
    private byte mPowerSideStepReq;

    /**
     * Default Constructor.
     */
    public RadioA2Request() {
        entryLog();
        mPowerSideStepReq = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Power Side Step Req.
     * @return byte : Value of Power Side Step Req.
     */
    public byte getPowerSideStepReq() {
        return mPowerSideStepReq;
    }

    /**
     * @brief Setter method to set the value of Power Side Step Req.
     * @param powerSideStepReq : Value of Power Side Step Req.
     */
    public void setPowerSideStepReq(byte powerSideStepReq) {
        this.mPowerSideStepReq = powerSideStepReq;
    }
}