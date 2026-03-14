/**
 * @file        TelematicServiceSetupRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Geolocation TBM reset notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Magesh Gopal
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;

/**
 * @brief This class represents the structure for TBM Reset Notification.
 */
public class TbmResetNotificationStructure {
    /**
     * Variable to store the value of telematic setup acknowledgement
     */
    private byte mTelematicSetupAckTbm;

    /**
     * Variable to store the value of clear personal data
     */
    private byte mClearPersonalData;

    /**
     * Variable to store the value of privacy mode
     */
    private byte mPrivacyMode;

    /**
     * Variable to store the value of restore app
     */
    private byte mRestoreApp;

    /**
     * Variable to store the value of restore default setting
     */
    private byte mRestoreDefaultSetting;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public TbmResetNotificationStructure() {
        entryLog();
        mTelematicSetupAckTbm   = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mClearPersonalData      = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mPrivacyMode            = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mRestoreApp             = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        mRestoreDefaultSetting  = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of telematic setup acknowledgementTBM.
     * @return byte : Value of telematic setup acknowledgementTBM.
     */
    public byte getTelematicSetupAckTbm() {
        return mTelematicSetupAckTbm;
    }

    /**
     * @brief Setter method to set the value of telematic setup acknowledgementTBM.
     * @param telematicSetupAckTbm : Value of telematic setup acknowledgementTBM.
     */
    public void setTelematicSetupAckTbm(byte telematicSetupAckTbm) {
        this.mTelematicSetupAckTbm = telematicSetupAckTbm;
    }

    /**
     * @brief Getter method to get the value of clear personal data.
     * @return byte : Value of clear personal data.
     */
    public byte getClearPersonalData() {
        return mClearPersonalData;
    }

    /**
     * @brief Setter method to set the clear personal data.
     * @param clearPersonalData : Value of clear personal data.
     */
    public void setClearPersonalData(byte clearPersonalData) {
        this.mClearPersonalData = clearPersonalData;
    }

    /**
     * @brief Getter method to get the value of privacy mode.
     * @return byte : Value of privacy mode.
     */
    public byte getPrivacyMode() {
        return  mPrivacyMode;
    }

    /**
     * @brief Setter method to set the value of privacy mode.
     * @param privacyMode : Value of privacy mode.
     */
    public void setPrivacyMode(byte privacyMode) {
        this.mPrivacyMode = privacyMode;
    }

    /**
     * @brief Getter method to get the value of restore app.
     * @return byte : Value of restore app.
     */
    public byte getRestoreApp() {
        return mRestoreApp;
    }

    /**
     * @brief Setter method to set the value of restore app.
     * @param restoreApp : Value of restore app.
     */
    public void setRestoreApp(byte restoreApp) {
        this.mRestoreApp = restoreApp;
    }

    /**
     * @brief Getter method to get the value of Restore Default Setting.
     * @return byte : Value of Restore Default Setting.
     */
    public byte getRestoreDefaultSetting() {
        return mRestoreDefaultSetting;
    }

    /**
     * @brief Setter method to set the value of restore default Setting.
     * @param restoreDefaultSetting : Value of restore default Setting.
     */
    public void setRestoreDefaultSetting(byte restoreDefaultSetting) {
        this.mRestoreDefaultSetting = restoreDefaultSetting;
    }
}

