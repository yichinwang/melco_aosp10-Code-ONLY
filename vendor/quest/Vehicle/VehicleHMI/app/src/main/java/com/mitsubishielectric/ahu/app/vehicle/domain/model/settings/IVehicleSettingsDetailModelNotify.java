/**
 * @file       IVehicleSettingsListModelNotify.java
 * @brief      IVehicleSettingsListModelNotify class provides notify interface definitions of
 *             VehicleSettingsListModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief IVehicleSettingsListModelNotify class provides notify interface definitions of
 *        VehicleSettingsListModel class.
 */
public interface IVehicleSettingsDetailModelNotify {

    /**
     * @brief Interface to notify when view is changed.
     * @param settingDetailListItems : Array List - setting detail List
     * @param propertyType : property Type
     */
    void onSettingsPropertyChanged(ArrayList<SettingsListItem> settingDetailListItems,
                                   int propertyType, int kind);

    /**
     * @brief Interface to notify distraction status to presenter.
     */
    void onDistractionStatusChanged();

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);

    /**
     * @brief Interface to call when functionality is implemented or not
     * @param status : Status of the function
     */
    void updateImplementationStatus(Boolean status);

    /**
     * @brief Interface to notify audio settings updated from service.
     * @param id : Property id.
     * @param value : Updated value.
     */
    void notifyAudioSettingsUpdate(int id, int value);

    /**
     * @brief Interface to notify tire pressure settings updated from service.
     * @param id : Property id.
     * @param value : Updated value.
     */
    void notifyTirePressurePairingUpdate(int id, int value);

    /**
     * @brief Interface to notify tire pressure settings updated from service.
     * @param id : Property id.
     * @param value : Updated value.
     */
    void notifyDeleteTirePressure(int id, int value);

    /**
     * @brief Interface to notify tire pressure settings updated from service.
     * @param id : Property id.
     * @param value : Updated value.
     */
    void notifyDeleteTyrePressureConfiguration(int id, int value);

    /**
     * @brief Interface to notify tire pressure settings updated from service.
     * @param id : Property id.
     * @param value : Updated value.
     */
    void notifyPowerModeChangeInTrailer(int id, int value);

    /**
     * @brief Interface to notify trailer type updated from service.
     * @param id : Property id.
     * @param value : Updated value.
     */
    void notifyTrailerType(int id, int value);

    /**
     * @brief Method to hide progressbar.
     */
    void hideProgressbar();

    /**
     * @brief Method to show keypad popup from hmi.
     */
    void showPinSetUpKeyPad(int kind);

    /**
     * @brief Method to start popup from service.
     */
    void startKeysenseSettingsList(int kind, int value);

    /**
     * @brief Method to close keypad.
     */
    void closeKeypad();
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
     * @brief Method to get key sense timer status
     */
    int getKeySenseTimerStatus();

    /**
     * @brief Method to update title in trailer.
     */
    void updateTitle();
    /**
     * @brief Method to dismiss  in trailer length popup.
     */

    void onNotifyPopupAutoClose();

    /**
     * @brief Method to notifyAudioSettingsListUpdate.
     */
    void notifyAudioSettingsListUpdate();

    /**
     * @brief Method to notifyAudioSettingsListUpdate.
     */
    void notifyAudioSettingsListUpdate(int kind);

    /**
     * @brief Interface to notify distraction status to presenter.
     */
    void onDistractionStatusChangedForReset();

    /**
     * @brief Method to update settings list.
     */
    void updateSettingsList();
}
