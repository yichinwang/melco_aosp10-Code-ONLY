/**
 * @file      InteractionResponseStructure.java
 * @brief     This class represents the structure for interaction response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

public class InteractionResponseStructure {

    /**
     * Variable to store the value of Radio Off Delay
     */
    private byte[] mRadioOffDelay;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public InteractionResponseStructure() {

        entryLog();
        mRadioOffDelay = new byte[]{VsmServiceConstants.DEFAULT_RADIO_OFF_DELAY_VALUE_H, VsmServiceConstants
                .DEFAULT_RADIO_OFF_DELAY_VALUE_L};
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Radio off delay.
     * @return int : Radio off delay value.
     */
    public int getRadioOffDelay() {

        entryLog();
        int readioOffDelayValue = (mRadioOffDelay[1] & 0xFF) | ((mRadioOffDelay[0] & 0xFF) << 8);
        exitLog();
        return readioOffDelayValue;
    }

    /**
     * @brief Getter method to get the value of Radio off delay.
     * @return byte : Radio off delay value.
     */
    public byte[] getRadioOffDelayValue() {
        entryLog();
        byte[] radioOffDelay;
        if (mRadioOffDelay != null) {
            radioOffDelay =  mRadioOffDelay.clone();
        } else {
            radioOffDelay = null;
        }
        exitLog();
        return radioOffDelay;
    }

    /**
     * @brief Setter method to set the value of Radio off delay.
     * @param radioOffDelay : Radio off delay value.
     */
    public void setRadioOffDelay(byte[] radioOffDelay) {
        entryLog();
        if (radioOffDelay.length > 16) {
            mRadioOffDelay[0] = radioOffDelay[15];
            mRadioOffDelay[1] = radioOffDelay[16];
        }
        exitLog();
    }

}
