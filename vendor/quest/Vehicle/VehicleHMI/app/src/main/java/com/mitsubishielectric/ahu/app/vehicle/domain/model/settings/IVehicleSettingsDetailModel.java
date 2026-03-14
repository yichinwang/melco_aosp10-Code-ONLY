/**
 * @file       IVehicleSettingsDetailModel.java
 * @brief      IVehicleSettingsDetailModel This class provides notify interface definitions of
 *             VehicleSettingsDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief IVehicleSettingsDetailModel class provides notify interface definitions of
 *        VehicleSettingsDetailModel class.
 */
public interface IVehicleSettingsDetailModel {

    /**
     * Interface to get Settings details list.
     * @return SettingDetailListItem: List of Settings detail.
     */
    ArrayList<SettingsListItem> getSettingsDetailList(int propertyType);


    /**
     * Interface to get Settings details list.
     * @return SettingDetailListItem: List of Settings detail.
     */
    ArrayList<SettingsListItem> getSettingsInfoDetailList(int propertyType);


    /**
     * @brief Interface to update Settings view.
     * @param viewId : View ID.
     */
    void updateSettingsView(int viewId);

    /**
     * @brief Interface to get Settings ID.
     * @return int : Settings ID.
     */
    int getActiveSettingsDetailId();

    /**
     * Interface to change radio button checked.
     */
    void setSettingsListItem(int settingId, int settingValue);

    /**
     * @brief Interface to get current setting value.
     * @param settingId : settingId.
     * @return return current Setting vlaue.
     */
    int getSettingValue(int settingId);

    /**
     * @brief Method to get Settings detail list.
     * @param propertyType : property id.
     */
    void addSettingIdToViewChangeList(int propertyType);

    /**
     * @brief Method to get Fade Status Value.
     */
    int getFadeStatusValue();

    /**
     * @brief Method to get trailer length value.
     * @return trailer length value
     */
    int getTrailerLengthValue();

    /**
     * @brief Method to check SystemSettingServiceInterface Availability.
     * @return returns true if SystemSettingServiceInterface object is available.
     */
    boolean isSystemSettingServiceInterfaceAvailable();

    /**
     * @brief Method to get trailer width value.
     * @return trailer width value
     */
    int getTrailerWidthValue();

    /**
     * @brief Method to get Camera height value.
     * @return camera height value
     */
    int getTrailerCameraHeightValue();

    /**
     * @brief Method to get trailer type value.
     * @return trailer type value
     */
    int getTrailerTypeValue();

    /**
     * Interface to show info popup.
     */
    void showInfoPopup(int settingId, int settingValue);

    /**
     * @brief Method to get Vehicle Model Value.
     */
    int getVehicleModel();

    /**
     * @brief Driver distraction popup
     */
    void showDriverDistractionPopup();

    /**
     * @brief Interface to get Keeysense status.
     * @return int : status.
     */
    int getKeySenseStatus();

    /**
     * @brief Interface to get Keeysense timer status.
     * @return int : status.
     */
    int getKeySenseTimerStatus();

    /**
     * @brief Interface to  show the popoup related to Keysense Pin setup
     * @param  kind : kind
     * @param value : value
     */
    void showKeysensePinSetUpPopup(int kind, int value);

    /**
     * method to show keysense pin entry is blocked popup
     *
     */
    void showKeysensePinEntryBlocked(int settingsId);

    /**
     * @brief Method for keysense lockout timer
     */
    void startTimer();

    /**
     * @brief Interface for Auto On Driver Comfort status.
     */
    int getAutoOnDriverComfort();

    /**
     * @brief Method to set the brand config.
     * @return  int : return the status of restriction
     */
    int getJudgmentState();

    /**
     * @brief Method to set the brand config.
     * @return  int  : return the status of judgement type
     */
    int getJudgmentType();

    /**
     * @brief Interface to update show the popoup related to DDC
     * @param  kind : kind
     * @param value : value
     */
    void showDdcPopup(int kind, int value);
}
