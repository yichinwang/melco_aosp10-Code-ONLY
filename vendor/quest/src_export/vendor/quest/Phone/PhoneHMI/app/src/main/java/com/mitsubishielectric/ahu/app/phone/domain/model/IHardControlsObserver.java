/**
 * @file        IHardControlsObserver.java
 * @brief       Observer Interface class for handling tune knob scroll status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief   This Interface is used for notifying tune knob state change status to
 *          HardControlsModel class.
 */
public interface IHardControlsObserver extends IPhoneBaseObserver {

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onScrollLeft(int stepSize);

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onScrollRight(int stepSize);

    /**
     * @brief Function to get the listener of tune knob browse enter press.
     */
    void onBrowseEnter();
}
