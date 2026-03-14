/**
 * @file      IBrowseCategoryItemClickListener.java
 * @brief     Adapter class used to populate and show Browse list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarath
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

/**
 * @brief This interface is used to communicate browse category item clicks to fragment
 */
public interface IBrowseCategoryItemClickListener {
    /**
     * @brief Method to handle browse category item click
     * @param categoryType id of clicked view
     */
    void onBrowseCategoryItemClick(int categoryType);

}