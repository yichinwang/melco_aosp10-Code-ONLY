/**
 * @file       IClimateFrontPresenter.java
 * @brief      IClimateFrontPresenter class contains the interface from front presenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

/**
 * @brief IClimateFrontPresenter class contains the interface from front presenter to front model
 */
public interface IClimateFrontPresenter {

    /**
     * @brief Method to init observer.
     */
    void start();

    /**
     * @brief Method for loading front view.
     */
    void updateCurrentStatus();

    /**
     * @brief Method for detecting the touch event.
     */
    void onViewTouchEvent(int id, boolean isActionDown);

    /**
     * @brief Method to update Sync status change to service.
     */
    void onSyncViewChanged(int pressStatus);

    /**
     * @brief Method to update AC status change to service.
     * @param pressStatus Button press status.
     */
    void onAcViewChanged(int pressStatus);

    /**
     * @brief Method to update Max AC status change to service.
     * @param pressStatus Button press status.
     */
    void onMaxAcViewChanged(int pressStatus);

    /**
     * @brief Method to update Max Defrost status change to service.
     * @param pressStatus Button press status.
     */
    void onMaxDefrostViewChanged(int pressStatus);

    /**
     * @brief Method to update Rear Defrost status change to service.
     */
    void onRearDefrostViewChanged(int pressStatus);

    /**
     * @brief Method to update Front Defrost status change to service.
     */
    void onFrontDefrostViewChanged(int pressStatus);

    /**
     * @brief Method to update Auto status change to service.
     */
    void onAutoStatusViewChanged(int pressStatus);

    /**
     * @brief Method to update Climate status change to service.
     */
    void onClimateStatusViewChanged(int pressStatus);

    /**
     * @brief Method to update Air Flow Defrost status change to service.
     */
    void onAirflowWindshieldChanged(int pressStatus);

    /**
     * @brief Method to update Air Flow Face status change to service.
     */
    void onAirFlowPanelViewChanged(int pressStatus);

    /**
     * @brief Method to update Air Flow Feet status change to service.
     */
    void onAirFlowFloortViewChanged(int pressStatus);

    /**
     * @brief Method to update Air Flow Panel/Feet status change to service.
     */
    void onAirFlowPanelFloorViewChanged(int pressStatus);

    /**
     * @brief Method to update Air Flow Windshield/Feet status change to service.
     */
    void onAirFlowWindshieldFloorViewChanged(int pressStatus);

    /**
     * @brief Method to update Recirculation status change to service.
     */
    void onRecirculationViewChanged(int pressStatus);

    /**
     * @brief Method to update Fan Speed value to service.
     */
    void onBlowerSpeedSelected(int speed, int pressStatus);

    /**
     * @brief Method to update Left Temperature Up status change to service.
     */
    void onLeftTemperatureUp(int pressStatus);

    /**
     * Method to update Left Temperature Down status change to service.
     */
    void onLeftTemperatureDown(int pressStatus);

    /**
     * @brief Method to update Right Temperature Up status change to service.
     */
    void onRightTemperatureUp(int pressStatus);

    /**
     * @brief Method to update Right Temperature Down status change to service.
     */
    void onRightTemperatureDown(int pressStatus);

    /**
     * Method to update Left Temperature select status change to service.
     */
    void onLeftTemperatureSelect(int progress);

    /**
     * Method to update Right Temperature select status change to service.
     */
    void onRightTemperatureSelect(int progress);

    /**
     * @brief Method to update the fragment stop observer.
     */
    void stop();

    /**
     * @breif Method to disable airflow airflow
     */
    void enableListener(boolean isEnabled);

    /**
     * @breif Method to disable airflow airflow
     */
    void disableAirflow();

    /**
     * @breif Method to reset power Press status on state change
     */
    void resetPowerStatus();

    /**
     * Method to update Left Temperature select status change to service.
     */
    void onStatusTemperatureSelect(int viewId, int progress);

    /**
     * Method to get the current power status.
     */
    int getPowerStatus();

}
