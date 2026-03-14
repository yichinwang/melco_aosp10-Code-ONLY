/**
 * @file        IPersonalAccountValetDeactivatedListener.java
 * @brief       This Class provides Interface for Valet mode deactivated popup dismiss status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface PersonalAccountValetDeactivated popup class.
 *        The below interface methods will be available for Base fragment to handle valet deactivated popup.
 */
public interface IPersonalAccountValetDeactivatedListener {

    /**
     * @brief Interface to update valet mode deactivated popup dismiss status
     */
    void onValetModeDeactivatedPopupDismiss();
}