/**
 * @file      CloudSettingItemData.java
 * @brief     CloudSettingItemData class holds the Cloud setting item details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

/**
 * @brief CloudSettingItemData class holds the Cloud Setting details.
 */
public class CloudSettingItemData {

    /**
     * Variable to hold Setting ID.
     */
    int mSettingId;

    /**
     * Variable to hold Setting value.
     */
    int mSettingValue;

    /**
     * Variable to hold response kind.
     */
    int mResponseKind;

    /**
     * Variable to hold response command.
     */
    int mResponseCommand;

    /**
     * Variable to hold response settings data position.
     */
    int mSettingsDataPosition;

    /**
     * Variable to request feature Id.
     */
    int mRequestFeatureId;

    /**
     * Variable to hold response status.
     */
    boolean mResponseStatus;

    /**
     * @brief Parameterized constructor
     * @param settingId : kind value of the settings
     * @param settingValue : value of settings
     * @param responseKind : response kind value of settings
     * @param responseCommand : settings reponse command
     * @param settingsDataPosition : data position of the settings in response.
     * @param requestFeatureId : feature id of the settings
     * @param reponseStatus : response status of the settings
     */
    public CloudSettingItemData(int settingId, int settingValue,
                                int responseKind, int responseCommand,
                                int settingsDataPosition, int requestFeatureId,
                                Boolean reponseStatus) {
        entryLog();
        this.mSettingId = settingId;
        this.mSettingValue = settingValue;
        this.mResponseKind = responseKind;
        this.mResponseCommand = responseCommand;
        this.mSettingsDataPosition = settingsDataPosition;
        this.mRequestFeatureId = requestFeatureId;
        this.mResponseStatus = reponseStatus;
        exitLog();
    }

    /**
     * @brief Getter method for SettingId variable.
     * @return Setting ID : int type.
     */
    public int getKind() {
        entryLog();
        exitLog();
        return mSettingId;
    }

    /**
     * @brief Setter method for SettingId variable.
     * @param settingId : int type.
     */
    public void setKind(int settingId) {
        entryLog();
        this.mSettingId = settingId;
        exitLog();
    }

    /**
     * @brief Getter method for getting setting value.
     * @return Setting ID : int type.
     */
    public int getSettingValue() {
        entryLog();
        exitLog();
        return mSettingValue;
    }

    /**
     * @brief Setter method for Setting value variable.
     * @param settingId : int type.
     */
    public void setSettingValue(int settingId) {
        entryLog();
        this.mSettingValue = settingId;
        exitLog();
    }

    /**
     * @brief Getter method for response kind.
     * @return response kind : int type.
     */
    public int getResponseKind() {
        entryLog();
        exitLog();
        return mResponseKind;
    }

    /**
     * @brief Setter  method for response kind.
     * @param responseKind : int type.
     */
    public void setResponseKind(int responseKind) {
        entryLog();
        this.mResponseKind = responseKind;
        exitLog();
    }

    /**
     * @brief Getter method for response command.
     * @return Response command : int type.
     */
    public int getResponseCommand() {
        entryLog();
        exitLog();
        return mResponseCommand;
    }

    /**
     * @brief Setter method for response command.
     * @param responseCommand : int type.
     */
    public void setResponseCommand(int responseCommand) {
        entryLog();
        this.mResponseCommand = responseCommand;
        exitLog();
    }

    /**
     * @brief Getter method for Response Status variable.
     * @return Response status : boolean type.
     */
    public boolean getResponseStatus() {
        entryLog();
        exitLog();
        return mResponseStatus;
    }

    /**
     * @brief Setter method for Response Status variable.
     * @param responseStatus : int type.
     */
    public void setReponseStatus(boolean responseStatus) {
        entryLog();
        this.mResponseStatus = responseStatus;
        exitLog();
    }

    /**
     * @brief Getter method for settings data position.
     * @return Settings data position : boolean type.
     */
    public int getSettingsDataPosition() {
        entryLog();
        exitLog();
        return mSettingsDataPosition;
    }

    /**
     * @brief Setter method for settings data position.
     * @param mSettingsDataPosition : int type.
     */
    public void setSettingsDataPosition(int mSettingsDataPosition) {
        entryLog();
        this.mSettingsDataPosition = mSettingsDataPosition;
        exitLog();
    }

    /**
     * @brief Getter method for Feature Id.
     * @return Settings status : boolean tyoe.
     */
    public int getRequestFeatureId() {
        entryLog();
        exitLog();
        return mRequestFeatureId;
    }

    /**
     * @brief Setter method for Feature Id.
     * @param mRequestFeatureId : int type.
     */
    public void setRequestFeatureId(int mRequestFeatureId) {
        entryLog();
        this.mRequestFeatureId = mRequestFeatureId;
        exitLog();
    }
}
