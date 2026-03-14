/**
 * @file      TelematicSetting3Req.java
 * @brief     This class represents the structure for telematic setting3 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;

/**
 * @brief This class represents the structure for telematic setting3 request.
 */
public class TelematicSetting4Req {

    /**
     * Variable to store the value of Sound horn lock unlock.
     */
    private byte mTrafficSignWarnReq;

    /**
     * Variable to store the value of heated seat front left.
     */
    private byte mSignCaptureModeReq;

    /**
     * Variable to store the value of Heated seat front right.
     */
    private byte mIntelligentSpeedReq;

    /**
     * Variable to store the value of vented seat front left.
     */
    private byte mNewSpdZoneIndReq;

    /**
     * Variable to store the value of target battery level.
     */
    private byte mTargetBatteryLevelReq;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public TelematicSetting4Req() {
        entryLog();
        mTrafficSignWarnReq = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mSignCaptureModeReq = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mIntelligentSpeedReq = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mNewSpdZoneIndReq = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mTargetBatteryLevelReq = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        exitLog();
    }

    /**
     * @brief Method to get Traffic Sign Warn value.
     * @return bye : sound horn lock value.
     */
    public byte getTrafficSignWarn() {
        return mTrafficSignWarnReq;
    }

    /**
     * @brief Method to set value to Traffic Sign Warn.
     * @param trafficSignWarnReq : soundHornLock value.
     */
    public void setTrafficSignWarn(byte trafficSignWarnReq) {
        this.mTrafficSignWarnReq = trafficSignWarnReq;
    }

    /**
     * @brief Method to get the Sign Capture Mode value.
     * @return byte : heated seat front left value.
     */
    public byte getSignCaptureModeReq() {
        return mSignCaptureModeReq;
    }

    /**
     * @brief Method to set the Sign Capture Mode value.
     * @param signCaptureModeReq : heated seat value.
     */
    public void setSignCaptureModeReq(byte signCaptureModeReq) {
        this.mSignCaptureModeReq = signCaptureModeReq;
    }

    /**
     * @brief Method to get Intelligent Speed Req value.
     * @return byte : heated seat value.
     */
    public byte getIntelligentSpeedReq() {
        return mIntelligentSpeedReq;
    }

    /**
     * @brief Method to set the Intelligent Speed Req value.
     * @param intelligentSpeedReq : front right value.
     */
    public void setIntelligentSpeedReq(byte intelligentSpeedReq) {
        this.mIntelligentSpeedReq = intelligentSpeedReq;
    }

    /**
     * @brief Method to get New Speed Zone Ind Req.
     * @return byte : front left value.
     */
    public byte getNewSpdZoneIndReq() {
        return mNewSpdZoneIndReq;
    }

    /**
     * @brief Method to set New Speed Zone Ind Req value.
     * @param newSpdZoneIndReq : front left value.
     */
    public void setNewSpdZoneIndReq(byte newSpdZoneIndReq) {
        this.mNewSpdZoneIndReq = newSpdZoneIndReq;
    }

    /**
     * @brief Method to get Target Battery level Req.
     * @return byte : target battery value.
     */
    public byte getTargetBatteryLevelReq() {
        return mTargetBatteryLevelReq;
    }

    /**
     * @brief Method to set Target Battery level Req value.
     * @param targetBatteryLevelReq : target battery value.
     */
    public void setTargetBatteryLevelReq(byte targetBatteryLevelReq) {
        this.mTargetBatteryLevelReq = targetBatteryLevelReq;
    }

}
