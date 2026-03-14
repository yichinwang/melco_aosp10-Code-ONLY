/**
 * @file IClimateRearOffPresenter.java
 * @brief IClimateRearOffPresenter defines interfaces available in Climate rear Off Presenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

/**
 * @brief IClimateRearOffPresenter defines interfaces available in Climate rear Off Presenter.
 */
public interface IClimateRearOffPresenter {

    /**
     * @biref Method to init  the model.
     */
    void initRearModel();

    /**
     * @brief get all the initial property.
     */
    void updateInitialStatus();

    /**
     * @brief Method to load component values in Climate Front Off Fragment.
     */
    void start();

    /**
     * @brief Method to update Max Defrost status to the Service.
     * @param status : max defrost press status.
     */
    void setMaxDefrostViewChanged(int status);

    /**
     * @brief Method to update Rear Defrost status to the Service.
     * @param status : max defrost press status.
     */
    void setRearDefrostViewChanged(int status);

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
    void setClimateStatusViewChanged(int status);

    /**
     * @brief Method to update the fragment stop observer.
     */
    void collectWlDetails();

    /**
     * @brief Method to update the fragment stop observer.
     */
    void stop();

    /**
     * @brief Method to update the Lock state.
     */
    void setLockState(int pressStatus);

    /**
     * @brief Method to update initial state.
     */
    boolean getLeftTempState();

    /**
     * @brief Method to update initial state.
     */
    boolean getRightTempState();
}
