/**
 * @file        SourceFragment.java
 * @brief       This file contains the implementation of source fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   This file contains the implementation of source for single pane large size view.
 */
public class SourceSinglePaneLargeSizeFragment extends SourceFragment implements IBasePager {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable for holding the SourceSelectionSinglePaneSmallSizeFragment object.
     */
    private SourceSelectionSinglePaneLargeSizeFragment mSourceSelectionSinglePaneLargeSizeFragment;

    /**
     * @brief SourceSinglePaneSmallSizeFragment constructor
     */
    public SourceSinglePaneLargeSizeFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                SourceSinglePaneSmallSizeFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater : object of LayoutInflater
     * @param container : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_source_single_pane_large_size_container, container, false);
        addSourceSelectionFragment();
        return view;
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Source page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.log(TAG, "onPageSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_ON_PAGE_SELECTED);
        if (getUserVisibleHint()) {
            setMediaTabVisibility(MediaConstants.CONST_TRUE);
        }
        if (isAdded()) {
            if (mSourceSelectionSinglePaneLargeSizeFragment != null) {
                // Assigning current selected fragment as source fragment
                mSourceSelectionSinglePaneLargeSizeFragment.getSourceSelectionPresenter()
                        .setCurrentFragment(MediaConstants.FragmentsTag.SOURCE_FRAGMENT);
                mSourceSelectionSinglePaneLargeSizeFragment.onPageSelected();
            } else {
                TraceLog.log(Log.WARN, TAG, "SourceSelectionFragment instance is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SourceSelectionFragment onPageSelected");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "SourceSelectionFragment is not attached");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SourceSelectionFragment onPageSelected mScreenResolution");
        }
    }

    /**
     * @brief Source page unselected callback
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "onPageUnSelected");
        if (isAdded()) {
            if (mSourceSelectionSinglePaneLargeSizeFragment != null) {
                mSourceSelectionSinglePaneLargeSizeFragment.cancelDragAndDrop();
            } else {
                TraceLog.log(Log.WARN, TAG, "SourceSelectionFragment instance is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SourceSelectionFragment onPageUnSelected");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Metadata Fragment to the playing USB/BT view.
     *
     */
    @Override
    public void addSourceSelectionFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            // Initializing the SourceSelectionSinglePaneSmallSizeFragment
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mSourceSelectionSinglePaneLargeSizeFragment = new SourceSelectionSinglePaneLargeSizeFragment();
            fragmentTransaction.replace(R.id.linear_layout_source_single_pane_large_size_container,
                    mSourceSelectionSinglePaneLargeSizeFragment).commitAllowingStateLoss();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SourceSinglePaneLargeSizeFragment addSourceSelectionFragment notAdded");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update the source view
     */
    @Override
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mSourceSelectionSinglePaneLargeSizeFragment != null
                    && mSourceSelectionSinglePaneLargeSizeFragment.isAdded()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_ADDED_UPDATE_VIEW);
                new Handler().post(() -> {
                    if (mSourceSelectionSinglePaneLargeSizeFragment.isAdded()) {
                        mSourceSelectionSinglePaneLargeSizeFragment.updateView();
                    } else {
                        addSourceSelectionFragment();
                    }
                });
            } else {
                addSourceSelectionFragment();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "SourceSelectionSinglePaneSmallSizeFragment is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }
}