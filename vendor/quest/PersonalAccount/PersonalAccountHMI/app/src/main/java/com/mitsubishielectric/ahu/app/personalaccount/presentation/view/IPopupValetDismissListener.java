/**
 * @file        IPopupDismissListener.java
 * @brief       This Class provides Interface for PersonalAccountPopup dismiss status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Sandeep Ganesh
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface PersonalAccountValetModeDeactivateEntryPopup class
 *        and PersonalAccountValetModeEntryPopup class
 *        The below interface methods will be available for Base fragment to
 *        handle valet deactivate popup.
 */
public interface IPopupValetDismissListener {

    /**
     * @brief Interface to update valet mode deactivated popup show status
     * @param status : true for visible; false for not visible
     */
    void onValetModeDeactivateEntryPopupShow(boolean status);

    /**
     * @brief Interface to update valet mode entry popup show status
     * @param status : true for visible; false for not visible
     */
    void onValetModeEntryPopupShow(boolean status);
}
