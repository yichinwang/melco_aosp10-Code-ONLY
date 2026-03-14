/**
 * @file       IClimateWidgetDetailsModel.java
 * @brief      IClimateWidgetDetailsModel class to provide the structure for the model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

/**
 * @brief Method to provide the structure of the model class.
 */
public interface IClimateWidgetDetailsModel {

    /**
     * @brief Method to add the notifier listener.
     */
    void addNotifierListener(IClimateWidgetDetailsModelNotifier notifier);

    /**
     * @brief Method to check the availability.
     */
    void checkAvailability();

    /**
     * @brief Method to check the availability.
     */
    void reUpdateDetails();

    /**
     * @brief Method to register observer.
     */
    void registerObserver();

    /**
     * @brief Method to unregister observer.
     */
    void unRegisterObserver();

    /**
     * @brief Interface to notify toggle on Sync.
     */
    void toggleSync();

    /**
     * @brief Interface to notify toggle on Max Ac.
     */
    void toggleMaxAc();

    /**
     * @brief Interface to notify toggle on AutoButton.
     */
    void toggleAutoButton();

    /**
     * @brief Interface to notify toggle on Airflow windshield.
     */
    void toggleAirFlowWindshield();

    /**
     * @brief Interface to notify toggle on Airflow panel.
     */
    void toggleAirFlowPanel();

    /**
     * @brief Interface to notify toggle on airflow floor.
     */
    void toggleAirFlowFloor();

    /**
     * @brief Method to get the current auto mode status.
     * @return status.
     */
    boolean isPowerModeAutoActive();

    /**
     * @brief Interface to notify toggle on Airflow to panel/feet.
     */
    void toggleAirFlowPanelFloor();

    /**
     * @brief Interface to notify toggle on Airflow to windshield/feet.
     */
    void toggleAirFlowWindshieldFloor();

    /**
     * @brief Interface to notify increment in Left Temperature.
     */
    void incrementLeftTemperature(int pressStatus);

    /**
     * @brief Interface to notify decrement in Left Temperature.
     */
    void decrementLeftTemperature(int pressStatus);

    /**
     * @brief Interface to notify increment in Right Temperature.
     */
    void incrementRightTemperature(int pressStatus);

    /**
     * @brief Interface to notify decrement in Left Temperature.
     */
    void decrementRightTemperature(int pressStatus);

    /**
     * @brief Interface to notify select in Left Temperature.
     */
    void selectLeftTemperature(int progress);

    /**
     * @brief Interface to notify select in Right Temperature.
     */
    void selectRightTemperature(int progress);

    /**
     * @breif Instnace of the left temp zone.
     * @return status.
     */
    int getLeftTemperatureZone();

    /**
     * @breif Instnace of the left temp zone.
     * @return status.
     */
    int getRightTemperatureZone();

    /**
     * @brief Interface to notify select in status Temperature.
     */
    void selectLeftStatusTemperature(int progress);

    /**
     * @brief Interface to notify select in status Temperature.
     */
    void selectRightStatusTemperature(int progress);

    /**
     * @breif Method to enable airflow auto mode.
     */
    void updateAirFlowAutoMode();

    /**
     * @breif Method to enable airflow auto mode.
     */
    void updateAirFlowManualMode();

    /**
     * @brief Method to get the front power status.
     * @return Status value.
     */
    int getFrontHvacPowerStatus();

    /**
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    void updateWidgetVisibilityChanged(boolean isVisible);
}
