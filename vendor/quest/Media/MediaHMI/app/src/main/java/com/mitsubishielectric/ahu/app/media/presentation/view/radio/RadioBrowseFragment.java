/**
 * @file        RadioBrowseFragment.java
 * @brief       This file contains the implementation of the radio browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;

import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for RadioBrowseFragment class.
 *        RadioBrowseFragment contains the implementations
 *        required to fulfill the fragments of RadioBrowse.
 */
public abstract class RadioBrowseFragment extends MediaBaseFragment implements IRadioBrowseView {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioBrowseFragment constructor
     */
    public RadioBrowseFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to switch tab.
     * @param position : Tab position to switch
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_FRAGMENT_SWITCH_TAB_POS, position);
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof BrowseFragment) {
                ((BrowseFragment) fragment).switchTab(position);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "browseFragment");
            }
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
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "browseFragment");
            }
        }
        TraceLog.exitLog();
    }
}