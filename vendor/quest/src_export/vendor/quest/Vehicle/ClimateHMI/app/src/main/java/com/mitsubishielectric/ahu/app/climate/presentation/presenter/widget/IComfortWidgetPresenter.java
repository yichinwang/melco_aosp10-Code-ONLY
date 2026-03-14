/**
 * @file       IComfortWidgetPresenter.java
 * @brief      IComfortWidgetPresenter class is the structure class for the presenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

/**
 *@brief Class to provide the structure of the presenter class.
 */
public interface IComfortWidgetPresenter {

    /**
     * @brief Method to update the driver position.
     */
    void updateServiceConnection();

    /**
     * @brief Method to register the observer.
     */
    void registerObserver();

    /**
     * @breif Method to unregister observer.
     */
    void unRegisterObserver();

    /**
     * @brief Method to update the driver position.
     */
    void unBindServiceConnection();

    /**
     * @brief Method to update power status changed.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    void updateWidgetVisibilityChanged(boolean isVisible);

}
