/**
 * @file        DabBrowseFragment.java
 * @brief       This file contains the implementation of the dab browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.util.Log;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;

import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;

import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseView;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief Implementation for DabBrowseFragment class.
 *        DabBrowseFragment contains the implementations
 *        required to fulfill the fragments of DabBrowse.
 */
public abstract class DabBrowseFragment extends MediaBaseFragment implements IRadioBrowseView {

    /**
     * Constant String value to log string
     */
    private static final String LOG_CONSTANT_PARENT_NULL = "Parent fragment NULL";

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief DabBrowseFragment constructor
     */
    public DabBrowseFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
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
            }  else {
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_PARENT_NULL);
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_PARENT_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch tab.
     * @param position : Tab position to switch.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_BROWSE_FRAGMENT_SWITCH_TAB_POS, position);
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof BrowseFragment) {
                ((BrowseFragment) fragment).switchTab(position);
            } else {
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_PARENT_NULL);
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_PARENT_NULL);
            }
        }
        TraceLog.exitLog();
    }
}