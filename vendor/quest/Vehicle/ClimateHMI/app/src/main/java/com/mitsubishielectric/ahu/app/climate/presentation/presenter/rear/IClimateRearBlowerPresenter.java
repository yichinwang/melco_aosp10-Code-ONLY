/**
 * @file      IClimateRearBlowerPresenter.java
 * @brief     IClimateRearBlowerPresenter structure class for the rear presenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

/**
 * @brief Interface class to represent the structure of the presenter class.
 */
public interface IClimateRearBlowerPresenter {

    /**
     * @brief Method to init the observer.
     */
    void start();

    /**
     * @brief Method to get all the properties.
     */
    void updateInitialState();

    /**
     * @brief Method to update the touch event.
     */
    void onTouchEvent(int viewId, boolean action);

    /**
     * @brief Method to update the sync state.
     */
    void setSyncState(int pressStatus);

    /**
     * @brief Method to update the Lock state.
     */
    void setLockState(int pressStatus);

    /**
     * @brief Method to update the off state.
     */
    void setOffState(int pressStatus);

    /**
     * @brief Method to update the sync state.
     */
    void setAutoState(int pressStatus);

    /**
     * @breif Method to update the blower speed.
     * @param speed Blower speed.
     * @param pressStatus Button Press status.
     */
    void onBlowerSpeedSelected(int speed, int pressStatus);

    /**
     * @brief Method to un subscribe the observer.
     */
    void stop();

    /**
     * @brief Method to update the Panel/FloorState state.
     * @param pressStatus Button press status.
     */
    void setPanelFloorState(int pressStatus);

    /**
     * @brief Method to update the panel state.
     */
    void setPanelState(int pressStatus);

    /**
     * @brief Method to update the floor state.
     */
    void setFloorState(int pressStatus);

    /**
     * Method to update Left Temperature select status change to service.
     */
    void onStatusTemperatureSelect(int viewId, int progress);
}
