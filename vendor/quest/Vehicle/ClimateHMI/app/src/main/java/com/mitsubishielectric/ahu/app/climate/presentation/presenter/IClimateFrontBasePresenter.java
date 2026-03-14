/**
 * @file IClimateFrontBasePresenter.java
 * @brief IClimateFrontBasePresenter defines interfaces available in Climate Front Base Presenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

/**
 * @brief IClimateFrontBasePresenter defines interfaces available in Climate Front Base Presenter.
 */
public interface IClimateFrontBasePresenter {

    /**
     * Method to start observing.
     */
    void start();

    /**
     * @brief Interface to notify observing power status.
     */
    void stopClimateStatusObserving();

    /**
     * @brief Method to load the current fragment.
     */
    void loadView();


    /**
     * @brief Interface to get the Climate Power status.
     */
    boolean isPowerStatusChanged();

    /**
     * @brief Interface to get the Climate Power status.
     */
    void updateNewPowerChange();

    /**
     * @brief Interface to get the Climate Power status.
     */
    int getPowerStatus();

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    void setClimateVisibility(boolean visibilityStatus);
}
