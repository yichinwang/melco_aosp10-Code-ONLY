/**
 * @file        OutSideRtcGetResStructure.java
 * @brief       This class represents the structure of Rtc Set Response.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

/**
 * @brief  This class represents the structure of Rtc Set Response.
 */
public class OutSideRtcSetResStructure {

    /**
     * Member variable to hold the value of result.
     */
    byte mResult;

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte.
     */
    public OutSideRtcSetResStructure(byte data) {

        entryLog();
        mResult = data;
        exitLog();
    }

    /**
     * @brief  Getter method to get the value of month.
     * @return byte : month value.
     */
    public byte getResult() {
        return mResult;
    }

    /**
     * @brief Setter method to set the value of result.
     * @param result : result value.
     */
    public void setResult(byte result) {
        this.mResult = result;
    }


}
