/**
 * @file IClimateRearModelNotifier.java
 * @brief IClimateRearModelNotifier class to provide the structure.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

/**
 * @brief Interface class to provide the structure for the notifier*/
public interface IClimateRearModelNotifier {

    /**
     * @brief Interface to notify change in Sync status.
     * @param status Changed sync status.
     */
    void onFeatureUpdatedCompleted(int status);

    /**
     * @brief Interface to notify change in Sync status.
     * @param status Changed sync status.
     */
    void onRearHvacControlAutoStatusChanged(int status);

    /**
     * @brief method to update the view of the Temperature view.
     * @param temperatureString Temp status.
     * @param isValid temperature is valid or not
     */
    void onUpdateLeftTemperatureStatus(String temperatureString, int isValid);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Driver temp
     */
    void onUpdateLeftTemperatureStatus(int temperature);

    /**
     * @brief method to update the view of the right Temperature view.
     * @param temperatureString Temp status.
     * @param isValid temperature is valid or not
     */
    void onUpdateRightTemperatureStatus(String temperatureString, int isValid);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Passenger temp.
     */
    void onUpdateRightTemperatureStatus(int temperature);

    /**
     * @brief Method to update the sync status.
     * @param state status value.*/
    void onSyncStateUpdate(int state);

    /**
     * @brief Method to update the sync status.
     * @param state status value.*/
    void onLockStateUpdate(int state);

    /**
     * @brief Method to update the Auto status.
     * @param state status value.*/
    void onAutoStateUpdate(int state);

    /**
     * @brief Method to update the BlowerSpeed status.
     * @param status status value.*/
    void onUpdateBlowerSpeed(int status);

    /**
     * @brief Method to update the RearModeView status.
     * @param status status value.*/
    void onUpdateRearModeViewStatus(int status);

    /**
     * @brief Interface to notify change in Airflow status to Face.
     * @param airFlowStatus Changed Airflow status.
     */
    void onAirFlowBilevelChanged(int airFlowStatus);

    /**
     * @brief Interface to notify change in Airflow status to Face.
     * @param airFlowStatus Changed Airflow status.
     */
    void onAirFlowPanelChanged(int airFlowStatus);

    /**
     * @brief Interface to notify change in Airflow status to Feet.
     * @param airFlowStatus Changed Airflow status.
     */
    void onAirFlowFloorChanged(int airFlowStatus);

    /**
     * @brief Method to update the Left temperature view.
     */
    void hideLeftTemperatureView();

    /**
     * @brief Method to update the Left temperature view.
     */
    void hideRightTemperatureView();

    /**
     * @breif Method to get left & right & rear zone temp availability.
     */
    void onAvailabilityReceived(boolean leftTemp, boolean rightTemp, boolean rearZoneTemp);

    /**
     * @brief Interface to notify rear blower increment button status.
     * @param status : status value.
     */
    void onRearBlowerIncrementReceived(int status);

    /**
     * @brief Interface to notify rear blower decrement button status.
     * @param status : status value.
     */
    void onRearBlowerDecrementReceived(int status);

    /**
     * @brief Interface to notify rear blower status
     * @param status : status value
     */
    void onRearBlowerStatus(int status);

    /**
     * @breif Method to notify air flow status.
     * @param status : status value
     */
    void onAirflowStatus(int status);

}
