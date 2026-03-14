/**
 * @file IClimateFrontModelNotify.java
 * @brief IClimateFrontModelNotify class provides notify interface definitions
 * of ClimateFrontModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

/**
 * @brief IClimateFrontModelNotify class provides notify interface definitions
 *        of ClimateFrontModel class.
 */
public interface IClimateFrontModelNotify {

    /**
     * @brief Interface to notify change in Sync status.
     * @param status Changed sync status.
     */
    void onFeatureUpdatedCompleted(int status);

    /**
     * @brief Interface to notify change in Sync status.
     * @param syncStatus Changed sync status.
     */
    void onSyncChanged(int syncStatus);

    /**
     * @brief Interface to notify change in AC.
     * @param acStatus Changed AC status.
     */
    void onAcStatusChanged(int acStatus);

    /**
     * @brief Interface to notify change in Recirc.
     * @param recirculationStatus Changed Recirc.
     */
    void onRecirculationChanged(int recirculationStatus);

    /**
     * @brief Interface to notify change in Max AC.
     * @param maxAcStatus Changed Max AC status.
     */
    void onMaxAcChanged(int maxAcStatus);

    /**
     * @brief Interface to notify change in max defogger.
     * @param maxDefrostStatus Changed defogger status
     */
    void onMaxDefrostChanged(int maxDefrostStatus);

    /**
     * @brief Interface to notify change in front defrost.
     * @param frontDefrostStatus Changed defogger status
     */
    void onFrontDefrostChanged(int frontDefrostStatus);

    /**
     * @brief Interface to notify change in Rear defogger.
     * @param rearDefrostStatus Changed defogger status.
     */
    void onRearDefrostChanged(int rearDefrostStatus);

    /**
     * @brief Interface to notify change in Auto status.
     * @param autoStatus Changed Fan speed
     */
    void onAutoChanged(int autoStatus);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Driver temp
     * @param isValid temperature is valid or not
     */
    void onLeftTemperatureChanged(String temperature, int isValid);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Driver temp
     */
    void onLeftTemperatureChanged(int temperature);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Passenger temp.
     * @param isValid temperature is valid or no
     */
    void onRightTemperatureChanged(String temperature, int isValid);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param temperature Passenger temp.
     */
    void onRightTemperatureChanged(int temperature);

    /**
     * @brief Interface to notify change in Fan Speed.
     * @param fanSpeed Changed Fan speed
     */
    void onFanSpeedChanged(int fanSpeed);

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
     * @brief Interface to notify temp view status.
     */
    void hideLeftTemperatureView();

    /**
     * @brief Interface to notify temp view status.
     */
    void hideRightTemperatureView();

    /**
     * @breif Method to hide the tri mode view.
     */
    void triModeViewController(int status);

    /**
     * @breif Method to hide the airflow mode view.
     */
    void airflowModeViewController(int status);

    /**
     * @breif Method to hide the airflow mode view.
     */
    void onHvacControlAutoStatusChanged(int status);

    /**
     * @breif Method to get left & right temp availability.
     */
    void onAvailabilityReceived(boolean leftTemp, boolean rightTemp);
}
