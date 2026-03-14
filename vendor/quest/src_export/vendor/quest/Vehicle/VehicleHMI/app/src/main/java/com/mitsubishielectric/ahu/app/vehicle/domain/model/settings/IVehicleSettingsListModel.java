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
 * @brief IVehicleSettingsDetailModel This class provides notify interface definitions of
 *        VehicleSettingsDetailModel class.
 */
public interface IVehicleSettingsListModel {

    /**
     * @brief Interface to get the Settings list.
     * @return SettingListItem : List of Settings item.
     */
    ArrayList<SettingsListItem> getSettingMainList();

    /**
     * @brief Interface to update Settings List.
     * @param settingId : Settings id.
     */
    void updateSettingsDetails(int settingId);

    /**
     * @brief Interface to update Audio Settings List.
     * @param settingId : Settings id.
     */
    void updateAudioSettings(int settingId);

    /**
     * @brief Interface to get Settings ID.
     * @return int : Settings ID.
     */
    int getActiveSettingsId();

    /**
     * @brief Interface to show popup related to Ign Off Status
     */
    void showIgnOffPopup();

    /**
     * @brief Interface to update Settings container
     */
    void updateSettingsContainerFragment(int settingId);

    /**
     * @brief Interface to update show the popoup related to DDC
     * @param  kind : kind
     * @param value : value
     */
    void showDdcPopup(int kind, int value);

    /**
     * @brief Interface to  show the popoup related to Keysense Pin setup
     * @param  kind : kind
     * @param value : value
     */
    void showKeysensePinSetUpPopup(int kind, int value);

    /**
     * @brief Interface to  show the popoup dd to Keysense Pin setup
     * @param  kind : kind
     * @param value : value
     */
    void showDDpopup(int kind, int value);

    /**
     * @brief Interface to get keysense pin.
     * @return int : keysense pin.
     */
    int getKeySensePinNumber();

    /**
     * @brief Interface to get Keeysense status.
     * @return int : status.
     */
    int getKeySenseStatus();

    /**
     * @brief Interface to get Keysense timer status.
     * @return int : status.
     */
    int getKeySenseTimerStatus();

    /**
     * method to show keysense pin entry is blocked popup
     *
     */
    void showKeysensePinEntryBlocked(int settingsId);

    /**
     * @brief Method for keysense lockout timer
     */
    void startTimer();

}
