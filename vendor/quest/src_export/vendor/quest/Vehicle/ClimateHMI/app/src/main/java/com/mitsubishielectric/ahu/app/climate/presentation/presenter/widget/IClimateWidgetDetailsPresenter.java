/**
 * @file       IClimateWidgetDetailsPresenter.java
 * @brief      IClimateWidgetDetailsPresenter interface class manage to provide the structure of
 *             the ClimateWidgetDetailsPresenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

/**
 * @brief Interface class for the structure of the ClimateWidgetDetailsPresenter class*/
public interface IClimateWidgetDetailsPresenter {

    /**
     * @brief Method to init the required observer.
     */
    void initObserver();

    /**
     * @brief Method to collect all the availability
     */
    void collectPropertyAvailability();

    /**
     * @brief Method to collect all the availability
     */
    void reUpdatePropertyDetails();

    /**
     * @brief Method for detecting the touch event.
     */
    void onViewTouchEvent(int viewId, boolean isPressed);

    /**
     * @brief Method to update Sync status change to service.
     */
    void setSyncViewChanged();

    /**
     * @brief Method to update Max Ac status change to service.
     */
    void setMaxAcViewChanged();

    /**
     * @brief Method to update Auto status change to service.
     */
    void setAutoViewChanged();

    /**
     * @brief Method to unregister observer.
     */
    void unRegisterObserver();

    /**
     * @brief Method to update Air Flow Defrost status change to service.
     */
    void setAirflowWindshieldChanged();

    /**
     * @brief Method to update Air Flow Face status change to service.
     */
    void setAirFlowPanelViewChanged();

    /**
     * @brief Method to update Air Flow Feet status change to service.
     */
    void setAirFlowFloorViewChanged();

    /**
     * @brief Method to update Air Flow Panel/Feet status change to service.
     */
    void onAirFlowPanelFloorViewChanged();

    /**
     * @brief Method to update Air Flow Windshield/Feet status change to service.
     */
    void onAirFlowWindshieldFloorViewChanged();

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
     * Method to update Left Temperature select status change to service.
     */
    void onStatusLeftTemperatureSelect(int progress);

    /**
     * Method to update Right Temperature select status change to service.
     */
    void onStatusRightTemperatureSelect(int progress);

    /**
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    void updateWidgetVisibilityChanged(boolean isVisible);
}
