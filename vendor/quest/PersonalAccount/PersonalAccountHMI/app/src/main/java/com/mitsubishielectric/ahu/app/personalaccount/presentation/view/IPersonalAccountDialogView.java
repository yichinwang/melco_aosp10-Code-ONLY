/**
 * @file        IPersonalAccountDialogView.java
 * @brief       This Class provides Interface details of Profile Dilaog Fragment class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface details of Profile dialog Fragment Class.
 */
public interface IPersonalAccountDialogView {

    /**
     * @brief Interface to enable restriction mode.
     */
    void enableRestrictionMode();

    /**
     * @brief Interface to disable restriction mode.
     */
    void disableRestrictionMode();

    /**
     * @brief Interface to notify rvc state change
     */
    void onRvcStateChanged();
}
