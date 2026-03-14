/**
 * @file        SiriusxmBrowseFragment.java
 * @brief       This file contains the implementation of the sxm browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.util.Log;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusxmBrowseFragment class.
 *        SiriusxmBrowseFragment contains the implementations
 *        required to fulfill the fragments of SiriusxmBrowse.
 */
public abstract class SiriusxmBrowseFragment extends MediaBaseFragment implements ISiriusBrowseView {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioBrowseFragment constructor
     */
    public SiriusxmBrowseFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to switch tab.
     * @param position : Tab position to switch
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_BROWSE_FRAGMENT_SWITCH_TAB);
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof BrowseFragment) {
                ((BrowseFragment) fragment).switchTab(position);
            } else {
                TraceLog.log(Log.INFO, TAG, "Parent fragment NULL");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Parent fragment NULL");
            }
        }
        TraceLog.exitLog();
    }
}