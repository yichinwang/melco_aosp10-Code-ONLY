/**
 * @file        MediaBrowseFragment.java
 * @brief       This file contains the implementation of the media browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseFragment;

import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for MediaBrowseFragment class.
 *        MediaBrowseFragment contains the implementations
 *        required to fulfill the fragments of MediaBrowse.
 */
public abstract class MediaBrowseFragment extends MediaBaseFragment implements IMediaBrowseView {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief MediaBrowseFragment constructor
     */
    public MediaBrowseFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to switch multi page tab.
     * @param position : Tab position.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof BrowseFragment) {
            ((BrowseFragment) fragment).switchTab(position);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Parent fragment NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof BrowseFragment) {
                ((BrowseFragment) fragment).setMediaTabVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }
}