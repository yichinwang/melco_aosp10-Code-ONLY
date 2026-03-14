/**
 * @file        SourceFragment.java
 * @brief       This file contains the implementation of source fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.PAGE_POSITION;

import android.os.Bundle;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   This file contains the implementation of source fragment
 */
public abstract class SourceFragment  extends MediaBaseFragment implements ISourceView, IBasePager {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store page position.
     */
    private int mPagePosition;

    /**
     * Default constructor
     */
    public SourceFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Function used to add Source selection view.
     *
     */
    public abstract void addSourceSelectionFragment();

    /**
     * @brief Method to update source selection view.
     */
    public abstract void updateView();

    /**
     * @brief  onCreate Method
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mPagePosition = bundle.getInt(PAGE_POSITION);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_ON_CREATE,
                SourceFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch multi page tab
     * @param position : tab position
     */
    @Override
    public void switchTab(int position) {
        TraceLog.entryLog();
        Fragment fragment =  getParentFragment();
        if (fragment instanceof MediaFragment) {
            ((MediaFragment) fragment).switchTab(position);
        } else {
            TraceLog.log(Log.WARN, TAG, "Parent fragment NULL");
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
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            MediaFragment mediaFragment = (MediaFragment) fragment;
            int tabIndex = mediaFragment.getCurrentTabIndex();
            if (tabIndex == MediaConstants.TabIndex.SOURCE) {
                mediaFragment.showHideMediaTab(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To enable browse tab based on selected source.
     * @param enableBrowseTab : Variable used to identify enabled or disabled state of BROWSE TAB.
     */
    public void updateBrowseTab(boolean enableBrowseTab) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).updateBrowseTab(enableBrowseTab);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "MediaFragment not initialized");
                mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_UPDATE_BROWSE_TAB_MEDIA_FRAG_NOT_INITIALIZED);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_NOT_ATTACHED_UPDATE_BROWSE_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To enable or disable playing tab based on selected source.
     * @param enablePlayingTab : Variable used to identify enabled or disabled state of playing TAB.
     */
    public void updatePlayingTab(boolean enablePlayingTab) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).updatePlayingTab(enablePlayingTab);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "MediaFragment not initialized");
                mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_UPDATE_PLYING_TAB_MEDIA_FRAG_NOT_INITIALIZED);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_NOT_ATTACHED_UPDATE_PLYING_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set tab position to reload fragment in view pager
     */
    @Override
    public void setPagePosition(int pagePosition) {
        TraceLog.entryLog();
        mPagePosition = pagePosition;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_SET_PAGE_POS,
                SourceFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get Tab position
     * @return Integer tab position
     */
    @Override
    public int getPagePosition() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_GET_PAGE_POS,
                SourceFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
        return mPagePosition;
    }
}