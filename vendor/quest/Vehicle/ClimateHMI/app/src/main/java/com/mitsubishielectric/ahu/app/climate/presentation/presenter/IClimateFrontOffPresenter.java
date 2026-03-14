/**
 * @file IClimateFrontOffPresenter.java
 * @brief IClimateFrontOffPresenter defines interfaces available in Climate Front Off Presenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

/**
 * @brief IClimateFrontOffPresenter defines interfaces available in Climate Front Off Presenter.
 */
public interface IClimateFrontOffPresenter {

    /**
     * @brief get all the initial property.
     */
    void getAllProperty();

    /**
     * @brief Method to load component values in Climate Front Off Fragment.
     */
    void start();

    /**
     * @brief Method to update Max Defrost status to the Service.
     * @param status : max defrost press status.
     */
    void onMaxDefrostViewChanged(int status);

    /**
     * @brief Method to update front Defrost status to the Service.
     * @param status : front defrost press status.
     */
    void onFrontDefrostViewChanged(int status);

    /**
     * @brief Method to update Rear Defrost status to the Service.
     * @param status : max defrost press status.
     */
    void onRearDefrostViewChanged(int status);

    /**
     * @brief Method to handle the action of the touch event.
     * @param id Current view id.
     * @param action Current user action the view.
     */
    void onViewTouchEvent(int id, boolean action);

    /**
     * @brief Method to update Climate power status to the Service.
     * @param status : power status.
     */
    void onClimateStatusViewChanged(int status);

    /**
     * @breif collecting the remaining the wl details.
     */
    void collectWlDetails();

    /**
     * @brief Method to update initial state.
     */
    boolean getLeftTempAvailability();

    /**
     * @brief Method to update initial state.
     */
    boolean getRightTempAvailability();

    /**
     * @brief Method to update the fragment stop observer.
     */
    void stop();
}
