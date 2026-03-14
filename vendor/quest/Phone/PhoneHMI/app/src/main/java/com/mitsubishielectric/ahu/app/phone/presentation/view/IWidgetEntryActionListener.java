/**
 * @file        IWidgetEntryActionListener.java
 * @brief       Listener class for widget entry actions.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Listener class for widget entry actions.
 */
public interface IWidgetEntryActionListener {

    /**
     * @brief Method initiated when favorite is added.
     */
    void onFavoriteAdded();

    /**
     * @brief Method initiated when header is clicked.
     */
    void onHeaderClicked();
}
