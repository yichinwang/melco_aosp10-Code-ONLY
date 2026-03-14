/**
 * @file       LoadSubCategory.java.
 * @brief      This file contains Siriusxm LoadSubCategory CallBack
 *             interface methods.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Richu Alexander.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener;

/**
 * @brief This interface is for all the Siriusxm category Fragment class.
 */
public interface LoadSubCategory {

    /**
     * @breif Method to load SubCategory list
     * @param categoryName : Subcategory name values
     * @param superCategoryName : Category Name Value
     */
    void onLoadSubCategory(String categoryName, String superCategoryName);
}
