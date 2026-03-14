/**
 * @file       LoadCategory.java.
 * @brief      This file contains Siriusxm LoadCategory CallBack
 *             interface methods.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Rinson Chacko.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener;

/**
 * @brief This interface is for all the Siriusxm category Fragment class.
 */
public interface LoadCategory {

    /**
     *  @breif Method to load SubCategory list.
     * @param superCategoryName : Category Name Value.
     */
    void onLoadCategory(String superCategoryName);
}
