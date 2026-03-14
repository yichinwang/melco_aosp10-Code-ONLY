/**
 * @file        NormalRvcPopupHandler.java
 * @brief       Class for handling popups.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import android.content.Context;

/**
 * @brief NormalRvcPopupHandler is used to handle popups.
 */
public abstract class NormalRvcPopupHandler {

    /**
     * @brief Constructor for NormalRvcPopupHandler.
     * @param context : Instance of Context.
     */
    public NormalRvcPopupHandler(Context context) {
    }

    /**
     * @brief Method used to show popup
     * @param popupType : popup type value
     */
    public abstract void showPopup(int popupType);

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    public abstract void dismissPopup();
}
