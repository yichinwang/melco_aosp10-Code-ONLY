/**
 * @file        IHardControlsModel.java
 * @brief       Model Interface for handling HardControlsModel class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief Model Interface for handling HardControlsModel class.
 */
public interface IHardControlsModel {

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();


    /**
     * @brief This method is used to set Hard Controls presenter listener
     * @param tuneKnobScrolledListener : Instance of ITuneKnobScroll
     */
    void setTuneKnobScrolledListener(ITuneKnobScroll tuneKnobScrolledListener);

    /**
     * @brief This interface is used for handling the tune knob scroll change events.
     */
    interface ITuneKnobScroll extends IPhoneBaseObserver {

        /**
         * @brief Function to get the listener of tune knob scrolling left.
         * @param stepSize : Rotated step size of tune knob.
         */
        void onScrollLeft(int stepSize);

        /**
         * @brief Function to get the listener of tune knob scrolling left.
         * @param stepSize : Rotated step size of tune knob.
         */
        void onScrollRight(int stepSize);

        /**
         * @brief Function to get the listener of tune knob browse enter press.
         */
        void onBrowseEnter();

    }
}
