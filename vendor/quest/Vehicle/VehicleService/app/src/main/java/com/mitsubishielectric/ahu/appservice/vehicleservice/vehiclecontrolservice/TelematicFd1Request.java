/**
 * @file      TelematicFd1Request.java
 * @brief     This class is the structure for Telematic FD1 request.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

public class TelematicFd1Request {

    /**
     * Variable to store the value of front axle tire pressure.
     */
    private byte mStfaFtAlertPress;

    /**
     * Variable to store the value of rear axle tire pressure.
     */
    private byte mStfaRrAlertPress;

    /**
     * Default Constructor.
     */
    public TelematicFd1Request() {

        entryLog();
        mStfaFtAlertPress = 0x00;
        mStfaRrAlertPress = 0x00;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of front axle pressure.
     * @return byte : Value of front axle pressure.
     */
    public byte getStfaFtAlertPress() {
        return mStfaFtAlertPress;
    }

    /**
     * @brief Setter method to set the value of front axle pressure.
     * @param stfaFtAlertPress : Value of front axle pressure.
     */
    public void setStfaFtAlertPress(byte stfaFtAlertPress) {
        this.mStfaFtAlertPress = stfaFtAlertPress;
    }

    /**
     * @brief Getter method to get the value of rear axle pressure.
     * @return byte : Value of rear axle pressure.
     */
    public byte getStfaRrAlertPress() {
        return mStfaRrAlertPress;
    }

    /**
     * @brief Setter method to set the value of rear axle pressure.
     * @param stfaRrAlertPress : Value of rear axle pressure.
     */
    public void setStfaRrAlertPress(byte stfaRrAlertPress) {
        this.mStfaRrAlertPress = stfaRrAlertPress;
    }
}
