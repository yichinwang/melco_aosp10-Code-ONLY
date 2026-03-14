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
 * @brief This class is the structure for Radio A4 request.
 */
public class RadioA4Request {

    /**
     * Variable to store the value of Clear Trailer TPM Settings.
     */
    private byte mClearTrlrTpmSettings;

    /**
     * Variable to store the value of Number of Trailer Axles.
     */
    private byte mNumOfTrlAxles;

    /**
     * Variable to store the value of Number of Trailer Tires.
     */
    private byte mNumOfTrlTires;

    /**
     * Variable to store the value of Program Single TPM.
     */
    private byte mProgramSingleTpm;

    /**
     * Variable to store the value of front axle tire pressure.
     */
    private byte mStfaFtAlertPress;

    /**
     * Variable to store the value of rear axle tire pressure.
     */
    private byte mStfaRrAlertPress;

    /**
     * Variable to store the value of Selected TPM Trailer Number.
     */
    private byte mSelectedTpmTrlrNum;

    /**
     * Variable to store the value of Start TPM Programming.
     */
    private byte mStartTpmProgramming;

    /**
     * Variable to store the value of Stop TPM Programming.
     */
    private byte mStopTpmProgramming;

    /**
     * Variable to store the value of Trailer TPM Set Press BSM.
     */
    private byte mTrlTpmSetPressBsm;

    /**
     * Variable to store the value of Trailer TPM Set Press LSM.
     */
    private byte mTrlTpmSetPressLsm;

    /**
     * Default Constructor.
     */
    public RadioA4Request() {
        entryLog();
        mClearTrlrTpmSettings = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mNumOfTrlAxles = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mNumOfTrlTires = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mProgramSingleTpm = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mStfaFtAlertPress = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mStfaRrAlertPress = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mSelectedTpmTrlrNum = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mStartTpmProgramming = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mStopTpmProgramming = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mTrlTpmSetPressBsm = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mTrlTpmSetPressLsm = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Clear Trailer TPM Settings.
     * @return byte : Value of Clear Trailer TPM Settings.
     */
    public byte getClearTrlrTpmSettings() {
        return mClearTrlrTpmSettings;
    }

    /**
     * @brief Setter method to set the value of Clear Trailer TPM Settings.
     * @param clearTrlrTpmSettings : Value of Clear Trailer TPM Settings.
     */
    public void setClearTrlrTpmSettings(byte clearTrlrTpmSettings) {
        this.mClearTrlrTpmSettings = clearTrlrTpmSettings;
    }

    /**
     * @brief Getter method to get the value of Number of Trailer Axles.
     * @return byte : Value of Number of Trailer Axles.
     */
    public byte getNumOfTrlAxles() {
        return mNumOfTrlAxles;
    }

    /**
     * @brief Setter method to set the value of Number of Trailer Axles.
     * @param numOfTrlAxles : Value of Number of Trailer Axles.
     */
    public void setNumOfTrlAxles(byte numOfTrlAxles) {
        this.mNumOfTrlAxles = numOfTrlAxles;
    }

    /**
     * @brief Getter method to get the value of Number of Trailer Tires.
     * @return byte : Value of Number of Trailer Tires.
     */
    public byte getNumOfTrlTires() {
        return mNumOfTrlTires;
    }

    /**
     * @brief Setter method to set the value of Number of Trailer Tires.
     * @param numOfTrlTires : Value of Number of Trailer Tires.
     */
    public void setNumOfTrlTires(byte numOfTrlTires) {
        this.mNumOfTrlTires = numOfTrlTires;
    }

    /**
     * @brief Getter method to get the value of Program Single TPM.
     * @return byte : Value of Program Single TPM.
     */
    public byte getProgramSingleTpm() {
        return mProgramSingleTpm;
    }

    /**
     * @brief Setter method to set the value of Program Single TPM.
     * @param programSingleTpm : Value of Program Single TPM.
     */
    public void setProgramSingleTpm(byte programSingleTpm) {
        this.mProgramSingleTpm = programSingleTpm;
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

    /**
     * @brief Getter method to get the value of Selected TPM Trailer Number.
     * @return byte : Value of Selected TPM Trailer Number.
     */
    public byte getSelectedTpmTrlrNum() {
        return mSelectedTpmTrlrNum;
    }

    /**
     * @brief Setter method to set the value of Selected TPM Trailer Number.
     * @param selectedTpmTrlrNum : Value of rear axle pressure.
     */
    public void setSelectedTpmTrlrNum(byte selectedTpmTrlrNum) {
        this.mSelectedTpmTrlrNum = selectedTpmTrlrNum;
    }

    /**
     * @brief Getter method to get the value of Start TPM Programming.
     * @return byte : Value of Start TPM Programming.
     */
    public byte getStartTpmProgramming() {
        return mStartTpmProgramming;
    }

    /**
     * @brief Setter method to set the value of Start TPM Programming.
     * @param startTpmProgramming : Value of Start TPM Programming.
     */
    public void setStartTpmProgramming(byte startTpmProgramming) {
        this.mStartTpmProgramming = startTpmProgramming;
    }

    /**
     * @brief Getter method to get the value of Stop TPM Programming.
     * @return byte : Value of Start TPM Programming.
     */
    public byte getStopTpmProgramming() {
        return mStopTpmProgramming;
    }

    /**
     * @brief Setter method to set the value of Stop TPM Programming.
     * @param stopTpmProgramming : Value of Start TPM Programming.
     */
    public void setStopTpmProgramming(byte stopTpmProgramming) {
        this.mStopTpmProgramming = stopTpmProgramming;
    }

    /**
     * @brief Getter method to get the value of Trailer TPM Set Press BSM.
     * @return byte : Value of Trailer TPM Set Press BSM.
     */
    public byte getTrlTpmSetPressBsm() {
        return mTrlTpmSetPressBsm;
    }

    /**
     * @brief Setter method to set the value of Trailer TPM Set Press BSM.
     * @param trlTpmSetPressBsm : Value of Trailer TPM Set Press BSM.
     */
    public void setTrlTpmSetPressBsm(byte trlTpmSetPressBsm) {
        this.mTrlTpmSetPressBsm = trlTpmSetPressBsm;
    }

    /**
     * @brief Getter method to get the value of Trailer TPM Set Press LSM.
     * @return byte : Value of Trailer TPM Set Press LSM.
     */
    public byte getTrlTpmSetPressLsm() {
        return mTrlTpmSetPressLsm;
    }

    /**
     * @brief Setter method to set the value of Trailer TPM Set Press LSM.
     * @param trlTpmSetPressLsm : Value of Trailer TPM Set Press LSM.
     */
    public void setTrlTpmSetPressLsm(byte trlTpmSetPressLsm) {
        this.mTrlTpmSetPressLsm = trlTpmSetPressLsm;
    }
}