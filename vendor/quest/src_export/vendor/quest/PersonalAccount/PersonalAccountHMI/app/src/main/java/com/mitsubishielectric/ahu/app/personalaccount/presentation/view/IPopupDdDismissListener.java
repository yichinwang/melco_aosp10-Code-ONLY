/**
 * @file        IPopupDdDismissListener.java
 * @brief       This Class provides Interface for PersonalAccount Driver distraction Popup dismiss status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief Interface used as listener for PersonalAccountDriverDistractionPopup status
 */
public interface IPopupDdDismissListener {

    /**
     * @brief Interface to update driver distraction show status
     * @param status : true for visible; false for not visible
     */
    void onDdPopupShowStatus(boolean status);
}
