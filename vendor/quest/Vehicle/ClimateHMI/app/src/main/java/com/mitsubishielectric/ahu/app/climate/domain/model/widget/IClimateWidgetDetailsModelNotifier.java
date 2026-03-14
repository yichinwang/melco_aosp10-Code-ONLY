/**
 * @file       IClimateWidgetDetailsModelNotifier.java
 * @brief      IClimateWidgetDetailsModelNotifier model class data notifier and data change listener.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

/**
 * @brief Class to provide the api for model data notifier.
 */
public interface IClimateWidgetDetailsModelNotifier {

    /**
     * @brief Method to update Sync status change to service.
     * @param status New status change.
     */
    void onSyncViewChanged(int status);

    /**
     * @brief Method to update Max Ac status change to service.
     * @param status New status change.
     */
    void onMaxAcViewChanged(int status);

    /**
     * @brief Method to update Auto status change to service.
     * @param status New status change.
     */
    void onAutoViewChanged(int status);

    /**
     * @brief Interface to notify change in Airflow status to Windshield.
     * @param airFlowStatus Changed Airflow status.
     */
    void onAirFlowWindShieldChanged(int airFlowStatus);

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
     * @brief Interface to notify change in Airflow status to panel/floor.
     * @param airFlowStatus Changed Airflow status.
     */
    void onAirFlowPanelFloorChanged(int airFlowStatus);

    /**
     * @brief Interface to notify change in Airflow status to windshield floor.
     * @param airFlowStatus Changed Airflow status.
     */
    void onAirFlowWindshieldFloorChanged(int airFlowStatus);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Driver temp
     */
    void onLeftTemperatureChanged(int temperature);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Driver temp
     */
    void onLeftTemperatureChanged(String temperature);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Passenger temp.
     */
    void onRightTemperatureChanged(int temperature);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Passenger temp.
     */
    void onRightTemperatureChanged(String temperature);

    /**
     * @brief Interface to notify temp view status.
     */
    void hideLeftTemperatureView();

    /**
     * @brief Interface to notify temp view status.
     */
    void showLeftTemperatureView();

    /**
     * @brief Interface to notify temp view status.
     */
    void hideRightTemperatureView();

    /**
     * @brief Interface to notify temp view status.
     */
    void showRightTemperatureView();

    /**
     * @brief Interface to notify change in Sync status.
     * @param status Changed sync status.
     */
    void onFeatureUpdatedCompleted(int status);

    /**
     * Method to update the power change.
     * @param status Current status.
     */
    void onPowerStatusChanged(int status);

}
