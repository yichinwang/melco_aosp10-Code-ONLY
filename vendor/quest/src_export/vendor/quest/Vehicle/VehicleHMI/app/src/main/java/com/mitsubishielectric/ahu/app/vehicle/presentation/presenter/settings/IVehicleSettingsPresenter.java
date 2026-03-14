/**
 * @file       IVehicleSettingsPresenter.java
 * @brief      IVehicleSettingsPresenter class contains the interface from
 *             VehicleSettingsPresenter to VehicleSettingsModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import android.content.Context;

/**
 * @brief IVehicleSettingsPresenter class contains the interface from
 *        VehicleSettingsPresenter to VehicleSettingsModel.
 */

public interface IVehicleSettingsPresenter {

    /**
     * @brief Interface to load settings list view.
     */
    void loadSettingsListView();

    /**
     * @brief Interface for initializing Settings functionality.
     */
    void initialize(Context context);

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Interface to reset to main list.
     */
    void resetToMainList();

    /**
     * @brief Interface to load date setting view.
     */
    void loadDateSettingsView();

    /**
     * @brief Method to load My Profile setting detail view.
     */
    void loadMyProfileSettingView();

    /**
     * @brief Method to update setting view display status
     * @param status : Display status.
     */
    void updateSettingDisplayStatus(int status);

    /**
     * @brief Method to load Notification setting detail view.
     */
    void loadNotificationSettingView();

    /**
     * @brief Method to load previous setting list view.
     */
    void updateToPreviousMode();

}
