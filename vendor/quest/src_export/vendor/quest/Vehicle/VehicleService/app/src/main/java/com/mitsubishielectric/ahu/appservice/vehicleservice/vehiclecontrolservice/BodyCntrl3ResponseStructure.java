/**
 * @file      BodyCntrl3ResponseStructure.java
 * @brief     This class represents the structure for Body Control3 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;

/**
 * @brief This class represents the structure for Body Control3 response.
 */
public class BodyCntrl3ResponseStructure {

    /**
     * Variable to store the value of EC Mirror Status.
     */
    private byte mEcMirrorStatus;

    /**
     * @brief Constructor method
     */
    public BodyCntrl3ResponseStructure() {
        entryLog();
        mEcMirrorStatus = VehicleControlServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of EC Mirror status.
     * @return byte[] : EC Mirror value.
     */

    public byte getEcMirrorStatus() {
        return mEcMirrorStatus;
    }

    /**
     * @brief Setter method to set the value of EC Mirror.
     * @param ecMirrorStatus : EC Mirror value.
     */
    public void setEcMirrorStatus(byte ecMirrorStatus) {
        this.mEcMirrorStatus = ecMirrorStatus;
    }
}
