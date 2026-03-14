/**
 * @file        IPowerModePresenter.java
 * @brief       Interface used to communicate between PowerMode popup and Presenter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Raneesh Ahmed
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

/**
 * @brief Interface used to communicate between PowerMode popup and Presenter
 */
public interface IPowerModePresenter {

    /**
     *  @brief Function used to notify model about the Yes button click event
     */
    void onPowerOffPopupYesPressed();

    /**
     * @brief Function used to notify model about the No button click event
     */
    void onPowerOffPopupNoPressed();
}
