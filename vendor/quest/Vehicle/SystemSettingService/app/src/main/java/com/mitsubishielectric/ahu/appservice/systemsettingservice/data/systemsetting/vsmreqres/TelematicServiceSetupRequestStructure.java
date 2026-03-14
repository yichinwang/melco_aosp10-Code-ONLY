/**
 * @file        TelematicServiceSetupRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Geolocation Get Request.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Magesh Gopal
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;


/**
 * @brief This class represents the structure for Telematic Service Setup Request.
 */
public class TelematicServiceSetupRequestStructure {

    /**
     * Variable to store the value of clear personal data
     */
    private byte mClearPersonalDataReq;

    /**
     * Variable to store the value of privacy mode
     */
    private byte mPrivacyModeReq;

    /**
     * Variable to store the value of restore app
     */
    private byte mRestoreAppReq;

    /**
     * Variable to store the value of restore default setting
     */
    private byte mRestoreDefaultSettingReq;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public TelematicServiceSetupRequestStructure() {
        entryLog();
        mClearPersonalDataReq     = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
        mPrivacyModeReq           = SystemSettingServiceConstant.INITIAL_VALUE_ONE;
        mRestoreAppReq            = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
        mRestoreDefaultSettingReq = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of clear personal data.
     * @return byte : Value of clear personal data.
     */
    public byte getClearPersonalData() {
        return mClearPersonalDataReq;
    }

    /**
     * @brief Setter method to set the clear personal data.
     * @param clearPersonalDataReq : Value of clear personal data.
     */
    public void setClearPersonalData(byte clearPersonalDataReq) {
        this.mClearPersonalDataReq = clearPersonalDataReq;
    }

    /**
     * @brief Getter method to get the value of privacy mode.
     * @return byte : Value of privacy mode.
     */
    public byte getPrivacyMode() {
        return mPrivacyModeReq;
    }

    /**
     * @brief Setter method to set the value of privacy mode.
     * @param privacyModeReq : Value of privacy mode.
     */
    public void setPrivacyMode(byte privacyModeReq) {
        this.mPrivacyModeReq = privacyModeReq;
    }

    /**
     * @brief Getter method to get the value of restore app.
     * @return byte : Value of restore app.
     */
    public byte getRestoreApp() {
        return mRestoreAppReq;
    }

    /**
     * @brief Setter method to set the value of restore app.
     * @param restoreApp : Value of restore app.
     */
    public void setRestoreApp(byte restoreApp) {
        this.mRestoreAppReq = restoreApp;
    }

    /**
     * @brief Getter method to get the value of Restore Default Setting.
     * @return byte : Value of Restore Default Setting.

     */
    public byte getRestoreDefaultSetting() {
        return mRestoreDefaultSettingReq;
    }

    /**
     * @brief Setter method to set the value of Pam Alert Rear Volume.
     * @param restoreDefaultSettingReq : Value of Pam Alert Rear Volume.
     */
    public void setRestoreDefaultSetting(byte restoreDefaultSettingReq) {
        this.mRestoreDefaultSettingReq = restoreDefaultSettingReq;
    }
}
