/**
 * @file        IPreferencePopupListener.java
 * @brief       This Class provides Interface for PersonalAccountPreferencePopup
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Ashil
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief IPreferencePopupListener interface is used to handle button events
 */
public interface IPreferencePopupListener {
    /**
     * @brief Interface to save profile preference
     * @param preference : preference for profile adding
     * @param isPopUpClosedByButtonClick : closeButton status
     */
    void saveProfilePreference(int preference, boolean isPopUpClosedByButtonClick);
}
