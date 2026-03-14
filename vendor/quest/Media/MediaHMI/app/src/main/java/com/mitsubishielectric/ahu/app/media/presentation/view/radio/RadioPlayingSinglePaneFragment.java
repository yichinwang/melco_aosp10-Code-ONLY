/**
 * @file        RadioPlayingSinglePaneFragment.java
 * @brief       This file contains the implementation of radio playing single pane view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for RadioPlayingSinglePaneFragment class.
 *          This class contains the implementations for radio playing single pane view
 */
public class RadioPlayingSinglePaneFragment extends RadioPlayingFragment implements IBasePager,
        MultiPagerFragment.IPageChangeListener {

    /**
     * variable to store object of RadioNowPlayingFragment
     */
    private RadioNowPlayingFragment mRadioNowPlayingFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of RadioPlayingSinglePaneFragment
     */
    public RadioPlayingSinglePaneFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater : object of LayoutInflater
     * @param container : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View : view object
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_playing_single_pane, container, false);
        addRadioNowPlayingFragment();
        return view;
    }

    /**
     * @brief This method will be invoked when a page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded() && mRadioNowPlayingFragment != null
                && mRadioNowPlayingFragment.isAdded()) {
            mRadioNowPlayingFragment.onPageSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is selected.
     */
    @Override
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        if (isAdded() && mRadioNowPlayingFragment != null
                && mRadioNowPlayingFragment.isAdded()) {
            mRadioNowPlayingFragment.onPageSelected(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded() && mRadioNowPlayingFragment != null
                && mRadioNowPlayingFragment.isAdded()) {
            mRadioNowPlayingFragment.onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        if (isAdded() && mRadioNowPlayingFragment != null
                && mRadioNowPlayingFragment.isAdded()) {
            mRadioNowPlayingFragment.onPageSwipeInitiated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded() && mRadioNowPlayingFragment != null
                && mRadioNowPlayingFragment.isAdded()) {
            mRadioNowPlayingFragment.showHideFavoritesBar(showHideFavBar);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add radio playing view.
     */
    public void addRadioNowPlayingFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentManager fragmentManager = getChildFragmentManager();
            Fragment fragment = fragmentManager
                    .findFragmentById(R.id.linear_layout_radio_playing_single_pane_container);
            if (fragment instanceof RadioNowPlayingFragment) {
                mRadioNowPlayingFragment = (RadioNowPlayingFragment) fragment;
                mRadioNowPlayingFragment.updateView();
            } else {
                FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                mRadioNowPlayingFragment = new RadioNowPlayingFragment();
                fragmentTransaction.replace(R.id.linear_layout_radio_playing_single_pane_container,
                        mRadioNowPlayingFragment, RadioNowPlayingFragment.class
                                .getSimpleName()).commitAllowingStateLoss();
                fragmentTransaction.setTransition(FragmentTransaction.TRANSIT_NONE);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "addRadioNowPlayingFragment : Is added failed");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss direct tune fragment if added.
     */
    public void dismissDirectTune() {
        TraceLog.entryLog();
        if (mRadioNowPlayingFragment != null) {
            mRadioNowPlayingFragment.dismissDirectTune();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss PopupPreset if added.
     */
    public void dismissPopupPreset() {
        TraceLog.entryLog();
        if (mRadioNowPlayingFragment != null) {
            mRadioNowPlayingFragment.dismissPopupPreset();
        }
        TraceLog.exitLog();
    }
}
