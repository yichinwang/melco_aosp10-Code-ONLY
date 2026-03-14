/**
 * @file        ICategoryRecyclerRowView.java
 * @brief       This file contains the category presenter interface methods for recycler adapter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmCategoryPresenterImpl;

/**
 * @brief This interface is for
 *        {@link SiriusxmCategoryPresenterImpl}.
 */
public interface ICategoryRecyclerRowView {

    /**
     * @brief Method for setting the title name in Category list.
     * @param name : Name of the category item.
     * @param shortName : Short name of the category item.
     * @param position : Position of the list.
     */
    void setTitle(String name, String shortName, int position);

    /**
     * @brief Method for setting the icon in Category list.
     * @param uri : Uri of the category icon.
     */
    void setIcon(String uri);

    /**
     * @bried Method for setting the visibility for icon.
     * @param visibility : Int value for visibility.
     */
    void setIconVisibility(int visibility);

    /**
     * @brief Method for setting the live sports icon in Category list.
     */
    void setLiveSportsIcon();

    /**
     * @brief Method for setting the live sports tile to Inactive state.
     */
    void setLiveTileInactive();

    /**
     * @brief Method for setting the live sports tile to Active state.
     */
    void setLiveTileActive();

    /**
     * @brief Method for Showing live sports page.
     */
    void loadLiveSportsFragment();

    /**
     * @brief Method for Showing channel list page..
     * @param categoryName : Category name.
     * @param superCategoryName : Super category name.
     */
    void loadChannelFragment(String categoryName, String superCategoryName);

    /**
     * @brief Method for invalid click..
     */
    void playErrorTone();

}
