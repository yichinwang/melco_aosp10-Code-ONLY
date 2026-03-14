/**
 * @file        IHardControlsView.java
 * @brief       This class used to communicate from HardControlsPresenter and its fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface used for the communication from HardControlsPresenter and its Fragments.
 */
public interface IHardControlsView {

    /**
     * @brief Interface to notify scroll status to presenter.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onScrollLeft(int stepSize);

    /**
     * @brief Interface to notify scroll status to presenter.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onScrollRight(int stepSize);

    /**
     * @brief Interface to notify browse enter status to presenter.
     */
    void onBrowseEnter();
}
