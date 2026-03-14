/**
 * @file      Climate1ResponseStructure.java
 * @brief     This class represents the structure for Climate1 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;

/**
 * @brief This class represents the structure for Climate1 response.
 */
public class Climate1ResponseStructure {
    /**
     * Variable to store the value of Max Defrost.
     */
    private byte mMaxDefrost;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Climate1ResponseStructure() {
        entryLog();
        mMaxDefrost = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Getter method to get the value of Max Defrost.
     * @return byte[] : Max Defrost value.
     */
    public byte getMaxDefrost() {
        entryLog();
        exitLog();
        return mMaxDefrost;
    }

    /**
     * @brief Setter method to set the value of Max Defrost.
     * @param maxDefrost : Max Defrost value.
     */
    public void setMaxDefrost(byte maxDefrost) {
        entryLog();
        this.mMaxDefrost = maxDefrost;
        exitLog();
    }
}
