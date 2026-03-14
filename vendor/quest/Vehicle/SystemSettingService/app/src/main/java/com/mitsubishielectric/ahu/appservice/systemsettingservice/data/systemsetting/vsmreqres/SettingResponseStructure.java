/**
 * @file      SettingResponseStructure.java
 * @brief     This class represents the structure for setting response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;


/**
 * @brief This class represents the structure for setting response.
 */
public class SettingResponseStructure {

    /**
     * Variable to store the value of Language
     */
    private byte mLanguage;

    /**
     * Variable to store the value of Sound Horn Remote Start
     */
    private byte mHourMode;

    /**
     * Variable to store the value of Speed Lock Door Enable
     */
    private byte mPamAlertMode;

    /**
     * Variable to store the value of Temperature Unit
     */
    private byte mPamAlertFrontVolume;

    /**
     * Variable to store the value of Language
     */
    private byte mPamAlertRearVolume;

    /**
     * Variable to store the value of Phone Repetition
     */
    private byte mPhoneRepetition;

    /**
     * Variable to store the value of Phone Repetition
     */
    private byte mFuelSaver;

    /**
     * Variable to store the value of Phone Repetition
     */
    private byte mNavRepetition;

    /**
     * Variable to store the value of Active ParkSense Mode
     */
    private byte mActiveParKMode;

    /**
     * Variable to store the value of Phone Repetition
     */
    private byte mActiveParkModeChime;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public SettingResponseStructure() {

        entryLog();
        mLanguage = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mHourMode = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mPamAlertMode = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mPamAlertFrontVolume = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mPamAlertRearVolume = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mPhoneRepetition = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mFuelSaver = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mNavRepetition = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mActiveParKMode = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mActiveParkModeChime = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Language.
     * @return byte : Value of Language.
     */
    public byte getLanguage() {
        return mLanguage;
    }

    /**
     * @brief Setter method to set the value of Language.
     * @param language : Value of Language.
     */
    public void setLanguage(byte language) {
        this.mLanguage = language;
    }

    /**
     * @brief Getter method to get the value of Pam Alert Mode.
     * @return byte : Value of Pam Alert Mode.
     */
    public byte getPamAlertMode() {
        return mPamAlertMode;
    }

    /**
     * @brief Setter method to set the Pam Alert Mode.
     * @param pamAlertMode : Value of Pam Alert Mode.
     */
    public void setPamAlertMode(byte pamAlertMode) {
        this.mPamAlertMode = pamAlertMode;
    }

    /**
     * @brief Getter method to get the value of Hour Mode.
     * @return byte : Value of Hour Mode.
     */
    public byte getHourMode() {
        return mHourMode;
    }

    /**
     * @brief Setter method to set the value of Hour Mode.
     * @param hourMode : Value of Hour Mode.
     */
    public void setHourMode(byte hourMode) {
        this.mHourMode = hourMode;
    }

    /**
     * @brief Getter method to get the value of Pam Alert Front Volume.
     * @return byte : Value of Pam Alert Front Volume.
     */
    public byte getPamAlertFrontVolume() {
        return mPamAlertFrontVolume;
    }

    /**
     * @brief Setter method to set the value of Pam Alert Front Volume.
     * @param pamAlertFrontVolume : Value of Pam Alert Front Volume.
     */
    public void setPamAlertFrontVolume(byte pamAlertFrontVolume) {
        this.mPamAlertFrontVolume = pamAlertFrontVolume;
    }

    /**
     * @brief Getter method to get the value of Pam Alert Rear Volume.
     * @return byte : Value of Pam Alert Rear Volume.
     */
    public byte getPamAlertRearVolume() {
        return mPamAlertRearVolume;
    }

    /**
     * @brief Setter method to set the value of Pam Alert Rear Volume.
     * @param pamAlertRearVolume : Value of Pam Alert Rear Volume.
     */
    public void setPamAlertRearVolume(byte pamAlertRearVolume) {
        this.mPamAlertRearVolume = pamAlertRearVolume;
    }

    /**
     * @brief Getter method to get the value of Phone Repetition.
     * @return byte : Value of Phone Repetition.
     */
    public byte getPhoneRepetition() {
        return mPhoneRepetition;
    }

    /**
     * @brief Setter method to set the value of Phone Repetition.
     * @param phoneRepetition : Value of Phone repetition.
     */
    public void setPhoneRepetition(byte phoneRepetition) {
        this.mPhoneRepetition = phoneRepetition;
    }

    /**
     * @brief Getter method to get the value of Nav Repetition.
     * @return byte : Value of Nav Repetition.
     */
    public byte getNavRepetition() {
        return mNavRepetition;
    }

    /**
     * @brief Setter method to set the value of Nav Repetition.
     * @param navRepetition : Value of Nav repetition.
     */
    public void setNavRepetition(byte navRepetition) {
        this.mNavRepetition = navRepetition;
    }


    /**
     * @brief Getter method to get the value of Phone Repetition.
     * @return byte : Value of Fuel saver.
     */
    public byte getFuelSaver() {
        return mFuelSaver;
    }

    /**
     * @brief Setter method to set the value of Phone Repetition.
     * @param fuelSaver : Value of Fuel saver.
     */
    public void setFuelSaver(byte fuelSaver) {
        this.mFuelSaver = fuelSaver;
    }

    /**
     * @return byte : Value of Active ParkSense Mode.
     * @brief Getter method to get the value of Active ParkSense Mode.
     */
    public byte getActiveParkMode() {
        return mActiveParKMode;
    }

    /**
     * @param activeParKMode : Value of Active ParkSense Mode.
     * @brief Setter method to set the value of Active ParkSense Mode.
     */
    public void setActiveParKMode(byte activeParKMode) {
        this.mActiveParKMode = activeParKMode;
    }

    /**
     * @brief Getter method to get the value of ActiveParkModeChime.
     * @return byte : Value of ActiveParkModeChime.
     */
    public byte getActiveParkModeChime() {
        return mActiveParkModeChime;
    }

    /**
     * @brief Setter method to set the value of ActiveParkModeChime.
     * @param activeParkModeChime : Value of ActiveParkModeChime.
     */
    public void setActiveParkModeChime(byte activeParkModeChime) {
        this.mActiveParkModeChime = activeParkModeChime;
    }
}
