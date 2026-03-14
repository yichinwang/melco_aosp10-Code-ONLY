/**
 * @file      IPhoneWidgetHeaderItemClickListener.java
 * @brief     Click listener interface for items in Phone Widget
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;


/**
 * Click listener interface for items in Phone Widget
 */
public interface IPhoneWidgetHeaderItemClickListener {

    /**
     * @brief Method invoked when the next arrow button from the header is clicked.
     */
    void onNextArrowClicked();

    /**
     * @brief Method invoked when the title from the header is clicked.
     */
    void onTitleClicked();
}
