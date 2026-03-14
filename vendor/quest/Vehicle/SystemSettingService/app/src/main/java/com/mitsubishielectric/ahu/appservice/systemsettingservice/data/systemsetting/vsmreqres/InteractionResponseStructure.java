/**
 * @file      InteractionResponseStructure.java
 * @brief     This class represents the structure for interaction response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;



public class InteractionResponseStructure {
    /**
     * Variable to store the value of Audio Auto On Radio
     */
    private byte mAudioAutoOnRadio;
    /**
     * Variable to store the value of Radio Off With Door
     */
    private byte mRadioOffWithDoor;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public InteractionResponseStructure() {

        entryLog();
        mAudioAutoOnRadio = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRadioOffWithDoor = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;

        exitLog();

    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public InteractionResponseStructure(byte[] data) {

        entryLog();
        if (data.length == VsmServiceConstants.INTERACTION_SIZE) {
            mAudioAutoOnRadio = data[18];
            mRadioOffWithDoor = data[17];
            exitLog();
        }
    }

    /**
     * @brief Getter method to get the value of Audio Auto On Radio.
     * @return byte[] : Audio Auto On Radio value.
     */
    public byte getAudioAutoOnRadio() {
        return mAudioAutoOnRadio;
    }

    /**
     * @brief Setter method to set the value of Audio Auto On Radio.
     * @param audioAutoOnRadio : Audio Auto On Radio value.
     */
    public void setAudioAutoOnRadio(byte audioAutoOnRadio) {
        this.mAudioAutoOnRadio = audioAutoOnRadio;
    }

    /**
     * @brief Getter method to get the value of Radio Off With Door.
     * @return byte[] : Radio Off With Door value.
     */
    public byte getRadioOffWithDoor() {
        return mRadioOffWithDoor;
    }

    /**
     * @brief Setter method to set the value of Radio Off With Door.
     * @param radioOffWithDoor : Radio Off With Door value.
     */
    public void setRadioOffWithDoor(byte radioOffWithDoor) {
        this.mRadioOffWithDoor = radioOffWithDoor;
    }
}
