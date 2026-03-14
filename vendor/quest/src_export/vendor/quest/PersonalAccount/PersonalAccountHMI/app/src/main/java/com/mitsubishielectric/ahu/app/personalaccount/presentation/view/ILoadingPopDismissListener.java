/**
 * @file        ILoadingPopDismissListener.java
 * @brief       This Class provides Interface for PersonalAccountLoadingPopup dismiss status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Sandeep Ganesh
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface PersonalAccountLoadingPopup class.
 *        The below interface methods will be available for Base fragment to handle welcome popup.
 */
public interface ILoadingPopDismissListener {

    /**
     * @brief Interface to update the loading popup status and show welcome popup.
     *
     */
    void onLoadingPopupDismissed();
}
