/**
 * @file        IHiddenAbcJumpListener.java
 * @brief       Interface class used to communicate between HiddenAbcJumpManager and Contact List Fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface class used to communicate between HiddenAbcJumpManager and Contact List Fragment.
 */
public interface IHiddenAbcJumpListener {

    /**
     * @brief Method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    void changeListItemPositionUp(int stepSize);

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    void changeListItemPositionDown(int stepSize);

    /**
     * @brief Method used to intimate about the fastscroll status.
     */
    void notifyFastScrollFinished();

}
