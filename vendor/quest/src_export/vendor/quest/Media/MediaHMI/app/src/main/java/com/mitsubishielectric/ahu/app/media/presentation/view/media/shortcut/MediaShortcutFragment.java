/**
 * @file       MediaShortcutFragment.java
 * @brief      This file contains implementation media shortcut and its actions
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.shortcut;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for MediaShortcutFragment class.
 *          MediaShortcutFragment contains the base implementations required for
 *          ShortcutSelectionActionFragment class.
 */
public class MediaShortcutFragment extends MeaaFragment implements IMediaView {

    /**
     * Variable to check whether Media is initialized or not.
     */
    private static boolean sIsMediaInitialized = false;

    /**
     * variable to store object of IMediaPresenter
     */
    private IMediaPresenter mMediaPresenter;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief MediaShortcutFragment constructor
     */
    public MediaShortcutFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMediaPresenter = new MediaPresenterImpl(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onCreate
     * @param savedInstanceState : data of bundle
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mMediaPresenter.start();
    }

    /**
     * @brief Fragment lifecycle method onCreateView
     * @param inflater  : layoutInflater
     * @param container : viewGroup
     * @return view object
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        View inflaterView = LayoutInflater.from(getActivity())
                .inflate(R.layout.fragment_media_shortcut, container, false);
        mContext = inflaterView.getContext().getApplicationContext();
        if (!sIsMediaInitialized) {
            mMediaPresenter.initialize(getContext(), MediaConstants.ApplicationType.MEDIA_HMI);
        } else {
            onMediaInitialize(true);
        }
        return inflaterView;
    }

    /**
     * @brief Method to switch tab view
     */
    @Override
    public void switchTab(int position) {
        //switchTab API is not implemented.
    }

    /**
     * @brief Method to update view pager
     */
    @Override
    public void updateViewPager() {
        //updateViewPager API is not implemented.
    }

    /**
     * @brief Fragment lifecycle method onDestroy
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mMediaPresenter.stop();
    }

    /**
     * @brief Method to notify media initialize
     * @param status : status for identifying media initialized or not
     */
    @Override
    public void onMediaInitialize(boolean status) {
        TraceLog.entryLog();
        if (isAdded()) {
            sIsMediaInitialized = status;
            if (!sIsMediaInitialized) {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_FRAG_MEDIA_NOT_INITIALIZED);
            } else {
                addShortcutSelectionFragment();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onMediaInitialize: Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_FRAG_ADDED_FAILED_ON_MEDIA_INITIALIZE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ui mode change
     */
    @Override
    public void onNotifyConfigurationChanged() {
        TraceLog.entryLog();
        if (isAdded() && getActivity() != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_FRAG_ON_CONFIG_CHANGE);
            getActivity().setResult(Activity.RESULT_CANCELED);
            getActivity().finish();
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyConfigurationChanged: Fragment not attached or activity is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        //onWaveBandChanged API is not implemented.
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        //sxmScreenNavigationEvent API is not implemented.
    }

    /**
     * @brief Method to add ShortcutSelectionActionFragment
     */
    private void addShortcutSelectionFragment() {
        TraceLog.entryLog();
        Fragment fragment;
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            fragment = new ShortcutSelectionActionFragment();
            FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
            transaction.replace(R.id.linear_layout_media_shortcut, fragment, null);
            transaction.commitAllowingStateLoss();
        } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            fragment = new ShortcutSourceSelectionActionFragment();
            FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
            transaction.replace(R.id.linear_layout_media_shortcut, fragment, null);
            transaction.commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid screen size");
        }
        TraceLog.exitLog();
    }
}
