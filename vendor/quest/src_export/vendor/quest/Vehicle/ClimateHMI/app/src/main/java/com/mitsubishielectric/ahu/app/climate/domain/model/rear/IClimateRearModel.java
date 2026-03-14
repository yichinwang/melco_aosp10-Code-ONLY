/**
 * @file        IClimateRearModel.java
 * @brief       IClimateRearModel structure class to provide the model class structure.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

/**
 * @brief  Interface class for the model class.
 */
public interface IClimateRearModel {

    /**
     * @breif Method to add the data update listener.
     * @param listener Instance listener.
     */
    void addModelNotifier(IClimateRearModelNotifier listener);

    /**
     * @brief Method to update start observer.
     */
    void startObserver();

    /**
     * @brief Method to get the all initial property vlaue.
     */
    void getAllInitialProperty();

    /**
     * @brief Method to update the new sync status.
     * @param pressStatus Button press status.
     */
    void setNewSyncState(int pressStatus);

    /**
     * @brief Method to update the new sync status.
     * @param pressStatus Button press status.
     */
    void setNewAutoState(int pressStatus);

    /**
     * @brief Method to update the new sync status.
     * @param featureKind Current Feature Kind.
     * @param pressStatus Button press status.
     */
    void setRearOffState(int featureKind, int pressStatus);

    /**
     * @brief Method to update the new lock status.
     * @param pressStatus Button press status.
     */
    void setNewLockStatus(int pressStatus);

    /**
     * @brief Method to update the new Temperature dec status.
     * @param pressStatus Button press status.
     */
    void onDecreaseLeftTemperature(int pressStatus);

    /**
     * @brief Method to update the new Temperature inc status.
     * @param pressStatus Button press status.
     */
    void onIncreaseLeftTemperature(int pressStatus);

    /**
     * @brief Method to update the new Temperature dec status.
     * @param pressStatus Button press status.
     */
    void onDecreaseRightTemperature(int pressStatus);

    /**
     * @brief Method to update the new Temperature inc status.
     * @param pressStatus Button press status.
     */
    void onIncreaseRightTemperature(int pressStatus);

    /**
     * @brief Method on update the stop observing the observer.
     */
    void stopObserver();

    /**
     * @brief Method to update the new blower status.
     * @param pressStatus Button press status.
     */
    void setBlowerSpeed(int buttonType, int speed, int pressStatus);

    /**
     * @brief Interface to notify select in Left Temperature.
     */
    void selectLeftTemperature(int progress);

    /**
     * @brief Interface to notify select in Right Temperature.
     */
    void selectRightTemperature(int progress);

    /**
     * @brief Method to update the Panel/FloorState state.
     * @param pressStatus Button press status.
     */
    void setPanelFloorState(int pressStatus);

    /**
     * @brief Method to update the panel state.
     * @param pressStatus Button press status.
     */
    void setPanelState(int pressStatus);

    /**
     * @brief Method to update the floor state.
     * @param pressStatus Button press status.
     */
    void setFloorState(int pressStatus);

    /**
     * @brief Method to get availability state.
     */
    void getAvailabilityForAnim();

    /**
     * @breif Method to check the rear auto mode is active or not.
     */
    int getRearHvacPowerStatus();

    /**
     * @biref Method to get the current blower speed.
     * @return Current status.
     */
    int getRearBlowerSpeed();

    /**
     * @breif Method to enable airflow auto mode.
     */
    void updateRearAirFlowAutoMode();

    /**
     * @breif Method to disable airflow auto mode.
     */
    void disableRearAirFlowAutoMode();

    /**
     * @brief Interface to notify increment in Left Temperature.
     */
    void onLeftTempStatusChange(int progress);

    /**
     * @brief Interface to notify increment in Right Temperature.
     */
    void onRightTempStatusChange(int progress);
}
