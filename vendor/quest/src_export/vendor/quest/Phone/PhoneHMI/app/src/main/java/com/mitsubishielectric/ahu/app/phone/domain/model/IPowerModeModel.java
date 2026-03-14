/**
 * @file        IPowerModeModel.java
 * @brief       Model interface to communicate between PowerModePresenter and PowerModeModel
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Raneesh Ahmed
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 *  @brief Model interface used to communicate between PowerModePresenter and PowerModeModel.
 */
public interface IPowerModeModel {

    /**
     *  @brief Function used to notify Phone Service about the Yes button click event
     */
    void onPowerOffPopupYesPressed();

    /**
     * @brief Function used to notify Phone Service about the No button click event
     */
    void onPowerOffPopupNoPressed();
}
