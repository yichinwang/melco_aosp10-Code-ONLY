/**
 * @file        IValetDeactivateConfirmListener.java
 * @brief       This Class provides Interface for Valet mode deactivate entry confirm popup.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This Class provides Interface for Custom Account Large welcome popup.
 */
public interface IWelcomePopupListListener {
    /**
     * @brief Interface to update active account
     *
     */
    void setActiveAccount(String accountName);
}