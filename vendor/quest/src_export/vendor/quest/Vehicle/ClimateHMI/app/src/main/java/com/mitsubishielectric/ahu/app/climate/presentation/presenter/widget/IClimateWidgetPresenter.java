/**
 * @file       IClimateWidgetPresenter.java
 * @brief      IClimateWidgetPresenter class to provide the structure presenter class for the Climate widget.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

/**
 * @breif Structure class for the  ClimateWidgetPresenter class.
 */
public interface IClimateWidgetPresenter {

    /**
     * @brief Method to bind the climate service collect the details from the model class
     *        and initiate the loading of the details page.
     */
    void bindClimateService();

    /**
     * @brief Method to register the observer.
     */
    void registerObserver();

    /**
     * @brief Method to un-register the observer.
     */
    void unRegisterObserver();

    /**
     * @brief Method to un-register the observer.
     */
    boolean isClimatePowerChanged();

    /**
     * @brief Method to check climate is on or not
     */
    boolean isClimateOn();

    /**
     * @brief Method to update power status changed.
     */
    void updateClimatePowerChanged();

    /**
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    void updateWidgetVisibilityChanged(boolean isVisible);

    /**
     * @brief Method to disconnect service connection.
     */
    void unBindService();
}
