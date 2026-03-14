/**
 * @file      RadioB3Request.java
 * @brief     This class is the structure for RadioB3Request request.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Elakiya R
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief This class is the structure for RadioB3 request.
 */
public class RadioB3Request {
    /**
     * Variable to store the value of ThirdHeadRest Req.
     */
    private byte mThirdHeadRestReq;

    /**
     * Default Constructor.
     */
    public RadioB3Request() {
        entryLog();
        mThirdHeadRestReq = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of  ThirdHeadRest Req.
     * @return byte : Value of ThirdHeadRest Req.
     */
    public byte getThirdHeadRestReq() {
        return mThirdHeadRestReq;
    }

    /**
     * @brief Setter method to set the value of Third Head Rest Req.
     * @param thirdHeadRestReq : Value of Third HeadRest Req.
     */
    public void setThirdHeadRestReq(byte thirdHeadRestReq) {
        this.mThirdHeadRestReq = thirdHeadRestReq;
    }
}
