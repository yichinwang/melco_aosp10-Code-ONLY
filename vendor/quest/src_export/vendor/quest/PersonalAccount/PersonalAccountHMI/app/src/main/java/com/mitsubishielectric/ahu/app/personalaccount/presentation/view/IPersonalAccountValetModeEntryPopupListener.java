/**
 * @file        IPersonalAccountValetModeEntryPopupListener.java
 * @brief       This interface is available for Base fragment to handle valet mode entry popup.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

/**
 * @brief This interface is available for Base fragment to handle valet mode entry popup.
 */
public interface IPersonalAccountValetModeEntryPopupListener {

    /**
     * @brief Interface to notify valet mode confirm entry
     */
    void onValetModeConfirmEntry();

    /**
     * @brief Interface to notify restriction cancel
     */
    void onRestrictionCancel();
}