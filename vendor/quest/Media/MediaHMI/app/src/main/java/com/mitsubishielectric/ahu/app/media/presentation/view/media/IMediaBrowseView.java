/**
 * @file        IMediaBrowseView.java
 * @brief       This file contains the media browse view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseCategoryInfo;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.view.media.IMediaBrowseView}
 */
public interface IMediaBrowseView extends IMediaBaseView {

    /**
     * @brief Method to set a browse category
     * @param browseCategoryInfo : selected category browse info
     * @param browseDirection : selected browse direction
     */
    void selectCategory(BrowseCategoryInfo browseCategoryInfo, int browseDirection);

    /**
     * @brief Method to get active browse context
     * @return BrowseContext : Active browse context
     */
    @Nullable
    BrowseCategoryInfo getActiveBrowseCategoryInfo();

    /**
     * @brief Method to get parent browse category type
     * @return int : Parent browse category type
     */
    int getParentBrowseCategoryType();

    /**
     * @brief Method to set last scroll position
     * @param position : last scroll position
     */
    void setLastBrowseScrollPosition(int position);

    /**
     * @brief Method to get last scroll position
     * @return int : last scroll position
     */
    int getLastBrowseScrollPosition();

    /**
     * @brief Method to switch tab to playing screen after song selection
     */
    void switchTabToPlaying();

    /**
     * @brief Function called when back button is clicked.
     */
    void backPressed();

    /**
     * @brief Function called to clear bta search when back button is clicked.
     */
    void clearBtaSearch();

    /**
     * @brief Function called when back button is clicked.
     * @param partition : partition count
     */
    void backPressedFromTopFolder(int partition);

    /**
     * @brief Function called when back button is clicked from partition list.
     */
    void backPressedFromPartitionList();

    /**
     * @brief Method to display partition folder list
     * @param partitionCount : partition count
     */
    void showPartitionFolderList(int partitionCount);

    /**
     * @brief Method to display browse category view.
     */
    void showBrowseCategoryView();

    /**
     * @brief Method to set BT browse list completion status.
     */
    void setBtBrowseListCompletionStatus(boolean status);

    /**
     * @brief Method to set search keyword.
     * @param searchKeyword : Searched keyword.
     */
    void setSearchKeyword(String searchKeyword);

    /**
     * @brief Method to get search keyword.
     * @return String : Searched keyword.
     */
    String getSearchKeyword();
}
