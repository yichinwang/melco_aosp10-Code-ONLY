/**
 * @file        RadioPlayingMultiPaneVerticalFragment.java
 * @brief       This file contains the implementation of radio playing multi pane vertical view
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
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingMultiPaneVerticalFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for RadioPlayingMultiPaneVerticalFragment class.
 *          This class contains the implementations for radio playing multi pane vertical view
 */
public class RadioPlayingMultiPaneVerticalFragment extends RadioPlayingFragment implements IBasePager,
        MultiPagerFragment.IPageChangeListener {

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * variable to store object of RadioNowPlayingFragment
     */
    private RadioNowPlayingFragment mRadioNowPlayingFragment;

    /**
     * variable to hold mixed preset fragment
     */
    private MixedPresetFragment mMixedPresetFragment;

    /**
     * @brief Constructor of RadioPlayingMultiPaneVerticalFragment
     */
    public RadioPlayingMultiPaneVerticalFragment() {
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingMultiPaneVerticalFragment.class.getSimpleName());
    }

    /**
     * @param inflater           : object of LayoutInflater
     * @param container          : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View : view object
     * @brief Fragment life cycle method onCreateView
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view;
        view = inflater.inflate(R.layout.fragment_radio_playing_multi_pane_vertical, container, false);
        addRadioNowPlayingFragment();
        addMixedPresetFragment();
        TraceLog.exitLog();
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
     * @param showHideFavBar : Flag to show/hide favorites bar
     * @brief Method to show/hide favorites bar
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
    private void addRadioNowPlayingFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id
                .linear_layout_radio_playing_multi_pane_vertical_container_top);
        if (fragment instanceof MixedPresetFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mRadioNowPlayingFragment = new RadioNowPlayingFragment();
            fragmentTransaction.replace(R.id.linear_layout_radio_playing_multi_pane_vertical_container_top,
                    mRadioNowPlayingFragment,
                    RadioNowPlayingFragment.class.getSimpleName()).commitAllowingStateLoss();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to add mixed preset fragment.
     */
    private void addMixedPresetFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id
                .linear_layout_radio_playing_multi_pane_vertical_container_bottom);
        if (fragment instanceof MixedPresetFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mMixedPresetFragment = new MixedPresetFragment();
            fragmentTransaction.replace(R.id.linear_layout_radio_playing_multi_pane_vertical_container_bottom,
                    mMixedPresetFragment, MixedPresetFragment.class.getSimpleName()).commitAllowingStateLoss();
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
        if (mMixedPresetFragment != null) {
            mMixedPresetFragment.dismissPopupPreset();
        }
        TraceLog.exitLog();
    }
}

