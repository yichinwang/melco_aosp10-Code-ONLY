/**
 * @file      Climate3ResponseStructure.java
 * @brief     This class represents the structure for Climate3 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;

/**
 * @brief This class represents the structure for Climate3 response.
 */
public class Climate3ResponseStructure {
    /**
     * Variable to store the value of Driver Temp.
     */
    private byte mDriverTemp;

    /**
     * Variable to store the value of Passenger Temp.
     */
    private byte mPassengerTemp;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Climate3ResponseStructure() {
        entryLog();
        mDriverTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPassengerTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Getter method to get the value of Driver temp.
     * @return byte[] : Driver Temp value.
     */
    public byte getDriverTemp() {
        entryLog();
        exitLog();
        return mDriverTemp;
    }

    /**
     * @brief Setter method to set the value of Driver temp.
     * @param driverTemp : Driver Temp value.
     */
    public void setDriverTemp(byte driverTemp) {
        entryLog();
        this.mDriverTemp = driverTemp;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Passenger temp.
     * @return byte[] : Passenger value.
     */
    public byte getPassTemp() {
        entryLog();
        exitLog();
        return mPassengerTemp;
    }

    /**
     * @brief Setter method to set the value of Passenger temp.
     * @param passTemp : Passenger value.
     */
    public void setPassTemp(byte passTemp) {
        entryLog();
        this.mPassengerTemp = passTemp;
        exitLog();
    }
}
