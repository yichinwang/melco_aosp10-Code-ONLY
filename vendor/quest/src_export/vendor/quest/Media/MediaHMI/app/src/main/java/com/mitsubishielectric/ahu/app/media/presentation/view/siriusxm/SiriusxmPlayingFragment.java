/**
 * @file        SiriusxmPlayingFragment.java
 * @brief       This file contains the implementation of sxm playing fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.util.Log;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for SiriusxmPlayingFragment class.
 *          This class contains the implementations for sxm playing view
 */
public abstract class SiriusxmPlayingFragment extends MediaBaseFragment {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of SiriusxmPlayingFragment
     */
    public SiriusxmPlayingFragment() {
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
            if (fragment instanceof PlayingFragment) {
                ((PlayingFragment) fragment).setMediaTabVisibility(visibility);
            } else {
                TraceLog.log(Log.INFO, TAG, SiriusXmConstants.PARENT_FRAGMENT_NULL);
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SiriusXmConstants.PARENT_FRAGMENT_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch multi page tab.
     * @param position : Tab position.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof PlayingFragment) {
            ((PlayingFragment) fragment).switchTab(position);
        } else {
            TraceLog.log(Log.INFO, TAG, SiriusXmConstants.PARENT_FRAGMENT_NULL);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SiriusXmConstants.PARENT_FRAGMENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for switch mange notification tab.
     * @param clickFrom : It represent the current page artist/sports.
     */
    public void navigateToManageNotification(int clickFrom) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof PlayingFragment) {
            ((PlayingFragment) fragment).navigateToManageNotification(clickFrom);
        } else {
            TraceLog.log(Log.INFO, TAG, SiriusXmConstants.PARENT_FRAGMENT_NULL);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, SiriusXmConstants.PARENT_FRAGMENT_NULL);
        }
        TraceLog.exitLog();
    }
}
