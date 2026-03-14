/**
 * @file        DabPlayingMultiPaneVerticalFragment.java
 * @brief       This file contains the implementation of Dab playing multi pane vertical view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingMultiPaneVerticalFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for DabPlayingMultiPaneVerticalFragment class.
 *          This class contains the implementations for dab playing multi pane vertical view
 */
public class DabPlayingMultiPaneVerticalFragment extends DabPlayingFragment  implements IBasePager {




    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * variable to store object of DabNowPlayingFragment
     */
    private DabNowPlayingFragment mDabNowPlayingFragment;

    /**
     * @brief Constructor of DabPlayingMultiPaneVerticalFragment
     */
    public DabPlayingMultiPaneVerticalFragment() {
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
        View view = inflater.inflate(R.layout.fragment_dab_playing_multi_pane_vertical, container, false);
        addDabNowPlayingFragment();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This method will be invoked when a page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded() && mDabNowPlayingFragment != null
                && mDabNowPlayingFragment.isAdded()) {
            mDabNowPlayingFragment.onPageSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded() && mDabNowPlayingFragment != null
                && mDabNowPlayingFragment.isAdded()) {
            mDabNowPlayingFragment.onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded() && mDabNowPlayingFragment != null
                && mDabNowPlayingFragment.isAdded()) {
            mDabNowPlayingFragment.showHideFavoritesBar(showHideFavBar);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add dab playing view.
     */
    private void addDabNowPlayingFragment() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mDabNowPlayingFragment = new DabNowPlayingFragment();
        fragmentTransaction.replace(R.id.linear_layout_dab_playing_single_pane_container, mDabNowPlayingFragment,
                DabNowPlayingFragment.class.getSimpleName()).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

}
