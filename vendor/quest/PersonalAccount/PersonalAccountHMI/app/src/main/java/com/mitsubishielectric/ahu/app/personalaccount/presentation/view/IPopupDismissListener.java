/**
 * @file        IPopupDismissListener.java
 * @brief       This Class provides Interface for PersonalAccountPopup dismiss status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Sandeep Ganesh
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface PersonalAccountLoadingPopup class.
 *        The below interface methods will be available for Base fragment to handle welcome popup.
 */
public interface IPopupDismissListener {

    /**
     * @brief Interface to update the loading popup status and show welcome popup.
     *
     */
    void onPopupDismissed();

    /**
     * @brief Interface to update the loading popup status and show welcome popup.
     *
     */
    void onValetModeDeactivateBlocked();

    /**
     * @brief Interface to update valet mode deactivated popup show status
     * @param status : true for visible; false for not visible
     */
    void onValetModeDeactivatedPopupShow(boolean status);
}
