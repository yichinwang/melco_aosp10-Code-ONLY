/**
 * @file        SiriusxmPlayingMultiPaneVerticalFragment.java
 * @brief       This file contains the implementation of Siriusxm playing multi pane vertical view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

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
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for SiriusxmPlayingMultiPaneVerticalFragment class.
 *          This class contains the implementations for siriusxm playing multi pane vertical view
 */
public class SiriusxmPlayingMultiPaneVerticalFragment extends SiriusxmPlayingFragment implements IBasePager {

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * variable to store object of SiriusxmNowPlayingFragment
     */
    private SiriusxmNowPlayingFragment mSiriusxmNowPlayingFragment;

    /**
     * @brief Constructor of SiriusxmPlayingMultiPaneVerticalFragment
     */
    public SiriusxmPlayingMultiPaneVerticalFragment() {
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingMultiPaneVerticalFragment.class.getSimpleName());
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
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_siriusxm_playing_multi_pane_vertical, container, false);
        addSxmNowPlayingFragment();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This method will be invoked when a page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded() && mSiriusxmNowPlayingFragment != null
                && mSiriusxmNowPlayingFragment.isAdded()) {
            mSiriusxmNowPlayingFragment.onPageSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded() && mSiriusxmNowPlayingFragment != null
                && mSiriusxmNowPlayingFragment.isAdded()) {
            mSiriusxmNowPlayingFragment.onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded() && mSiriusxmNowPlayingFragment != null
                && mSiriusxmNowPlayingFragment.isAdded()) {
            mSiriusxmNowPlayingFragment.showHideFavoritesBar(showHideFavBar);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add sxm playing view.
     */
    private void addSxmNowPlayingFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_sxm_playing_single_pane_container);
        if (fragment instanceof SiriusxmNowPlayingFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mSiriusxmNowPlayingFragment = new SiriusxmNowPlayingFragment();
            fragmentTransaction.replace(R.id.linear_layout_sxm_playing_single_pane_container,
                    mSiriusxmNowPlayingFragment,
                    SiriusxmNowPlayingFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }
}
