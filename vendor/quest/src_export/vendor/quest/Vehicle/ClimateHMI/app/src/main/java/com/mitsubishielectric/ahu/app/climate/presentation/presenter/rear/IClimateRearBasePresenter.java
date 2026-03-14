/**
 * @file        IClimateRearBasePresenter.java
 * @brief       IClimateRearBasePresenter structure  class for the  fragment for Climate Rear base
 *              presenter tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

/**
 * @breif Interface class for the data notification.
 */
public interface IClimateRearBasePresenter {

    /**
     * @breif Method to register the observer.
     */
    void start();

    /**
     * @breif Method to unRegister the observer.
     */
    void stop();

    /**
     * @breif Method to get the initial data details.
     */
    void loadInitialDetails();

    /**
     * @brief Interface to get the Climate Power status.
     */
    boolean isPowerStatusChanged();

    /**
     * @brief Interface to get the Climate Power status.
     */
    void updateNewPowerChange();

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    void setClimateVisibility(boolean visibilityStatus);

    /**
     * Method to set Rear Screen status
     */
    void setRearScreenVisibility(boolean visibilityStatus);
}
