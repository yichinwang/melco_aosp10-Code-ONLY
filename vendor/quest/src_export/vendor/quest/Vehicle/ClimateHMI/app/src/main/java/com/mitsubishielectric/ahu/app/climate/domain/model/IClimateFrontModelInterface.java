/**
 * @file IClimateFrontModelInterface.java
 * @brief IClimateFrontModelInterface class provides interface definitions of ClimateFrontModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

/**
 * @brief IClimateFrontModelInterface class provides interface definitions
 *       of ClimateFrontModel class.
 */
public interface IClimateFrontModelInterface extends
        IClimateModelInterface<IClimateFrontModelNotify> {

    /**
     * @brief Interface to notify toggle on Sync.
     */
    void toggleSync(int pressStatus);

    /**
     * @brief Interface to notify toggle on AC.
     * @param pressStatus Button press status.
     */
    void toggleAc(int pressStatus);

    /**
     * @brief Interface to notify toggle on Recirc..
     */
    void toggleRecirculation(int pressStatus);

    /**
     * @brief Interface to notify toggle on Max AC..
     * @param pressStatus Button press status.
     */
    void toggleMaxAc(int pressStatus);

    /**
     * @brief Interface to notify toggle on Max Defrost.
     */
    void toggleMaxDefrost(int pressStatus);

    /**
     * @brief Interface to notify toggle on Max Defrost.
     */
    void toggleFrontDefrost(int pressStatus);

    /**
     * @brief Interface to notify toggle on Rear Defrost.
     */
    void toggleRearDefrost(int pressStatus);

    /**
     * @brief Interface to notify toggle on Auto..
     */
    void toggleFrontAuto(int pressStatus);

    /**
     * @brief Interface to notify toggle on Climate Status.
     */
    void toggleClimateStatus(int pressStatus);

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
     * @brief Interface to notify change in Fan Speed.
     * @param buttonType Button type to incease the
     * @param fanSpeed Changed Fan speed
     */
    void setBlowerSpeed(int buttonType, int fanSpeed, int pressStatus);

    /**
     * @brief Interface to notify toggle on Airflow to Airflow to windshield.
     */
    void toggleAirFlowWindshield(int pressStatus);

    /**
     * @brief Interface to notify toggle on Airflow to Airflow to face.
     */
    void toggleAirFlowPanel(int pressStatus);

    /**
     * @brief Interface to notify toggle on Airflow to Airflow to feet.
     */
    void toggleAirFlowFloor(int pressStatus);

    /**
     * @brief Interface to notify toggle on Airflow to panel/feet.
     */
    void toggleAirFlowPanelFloor(int pressStatus);

    /**
     * @brief Interface to notify toggle on Airflow to windshield/feet.
     */
    void toggleAirFlowWindshieldFloor(int pressStatus);

    /**
     * @brief Method to update initial state.
     */
    void updateInitialState();

    /**
     * @brief Method to get the front blower speed.
     * @return current front blower speed.
     */
    int getFrontBlowerSpeed();

    /**
     * @brief Method to get the front power status.
     * @return Status value.
     */
    int getFrontHvacPowerStatus();

    /**
     * @brief Method to get the last saved front power status.
     * @return Status value.
     */
    int getLastSavedPowerStatus();

    /**
     * @brief Method to get availability state.
     */
    void getAvailabilityForAnim();

    /**
     * @breif Method to enable airflow auto mode.
     */
    void updateAirFlowAutoMode();

    /**
     * @breif Method to disable airflow auto mode.
     */
    void disableAirFlowAutoMode();

    /**
     * @brief Method to disable listener
     */
    void disableListener();

    /**
     * @brief Interface to notify increment in Left Temperature.
     */
    void onLeftTempStatusChange(int progress);

    /**
     * @brief Interface to notify increment in Right Temperature.
     */
    void onRightTempStatusChange(int progress);

}

