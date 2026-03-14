/**
 * @file        MediaBrowseMultiPaneVerticalFragment.java
 * @brief       This is the multipane vertical media browse fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseCategoryInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for MediaBrowseMultiPaneVerticalFragment class.
 *          This Fragment is to add multipane vertical media browse view.
 */
public class MediaBrowseMultiPaneVerticalFragment extends MediaBrowseFragment {


    /**
     * @brief MediaBrowseMultiPaneVerticalFragment constructor.
     */
    public MediaBrowseMultiPaneVerticalFragment() {
        // Required empty public constructor
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : Object of LayoutInflater.
     * @param container : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return view : Object of the View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_media_browse_multipane_vertical_pane,
                container, false);
    }

    /**
     * @brief Method to set a browse category
     * @param browseCategoryInfo : selected category browse info
     * @param browseDirection : selected browse direction
     */
    @Override
    public void selectCategory(BrowseCategoryInfo browseCategoryInfo, int browseDirection) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get active browse context
     * @return BrowseContext : Active browse context
     */
    @Nullable
    @Override
    public BrowseCategoryInfo getActiveBrowseCategoryInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Method to get parent browse category type
     * @return int : Parent browse category type
     */
    @Override
    public int getParentBrowseCategoryType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief Method to set last scroll position
     * @param position : last scroll position
     */
    @Override
    public void setLastBrowseScrollPosition(int position) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last scroll position
     * @return int : last scroll position
     */
    @Override
    public int getLastBrowseScrollPosition() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MBMPVF getLastBrowseScrollPosition not implemented");
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief Method to switch tab to playing screen after song selection
     */
    @Override
    public void switchTabToPlaying() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when back button is clicked.
     */
    @Override
    public void backPressed() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MBMPVF backPressed not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Function called to clear bta search when back button is clicked.
     */
    @Override
    public void clearBtaSearch() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MBMPVF clearBtaSearch not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when back button is clicked.
     * @param partition : partition count
     */
    @Override
    public void backPressedFromTopFolder(int partition) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when back button is clicked from partition list.
     */
    @Override
    public void backPressedFromPartitionList() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MBMPVF backPressedFromPartitionList not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display partition folder list
     * @param partitionCount : partition count
     */
    @Override
    public void showPartitionFolderList(int partitionCount) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display browse category view.
     */
    @Override
    public void showBrowseCategoryView() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MBMPVF showBrowseCategoryView not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set BT browse list completion status.
     */
    @Override
    public void setBtBrowseListCompletionStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update search keyword.
     * @param searchKeyword : searched keyword.
     */
    @Override
    public void setSearchKeyword(String searchKeyword) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MBMPVF setSearchKeyword not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update search keyword.
     * @return searchKeyword : searched keyword.
     */
    @Override
    public String getSearchKeyword() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MBMPVF getSearchKeyword not implemented");
        TraceLog.exitLog();
        return null;
    }
}
