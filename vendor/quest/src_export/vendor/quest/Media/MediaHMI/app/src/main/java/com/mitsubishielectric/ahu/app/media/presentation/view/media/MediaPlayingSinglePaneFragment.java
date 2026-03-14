/**
 * @file        MediaPlayingSinglePaneFragment.java
 * @brief       This file contains the implementation of media playing single pane view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for MediaPlayingSinglePaneFragment class.
 *          This class contains the implementations for media playing single pane view
 */
public class MediaPlayingSinglePaneFragment extends MediaPlayingFragment implements IBasePager {

    /**
     * variable to store object of MediaNowPlayingFragment
     */
    private  MediaNowPlayingFragment mMediaNowPlayingFragment;

    /**
     * @brief Constructor of MediaPlayingSinglePaneFragment
     */
    public MediaPlayingSinglePaneFragment() {
        // Required empty public constructor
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
        View view = inflater.inflate(R.layout.fragment_media_playing_single_pane, container, false);
        addMediaNowPlayingFragment();
        return view;
    }

    /**
     * @brief This method will be invoked when a page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.onPageSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.showHideFavoritesBar(showHideFavBar);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide Tracks Popup.
     * @param visibility : visibility.
     */
    public void showHideTracksPopup(int visibility) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.showHideTracksPopup(visibility);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the visibility of the tracks popup.
     * @return boolean : true or false.
     */
    public boolean isVisibleTracksPopup() {
        boolean visibility = false;
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            visibility = mMediaNowPlayingFragment.isVisibleTracksPopup();
        }
        TraceLog.exitLog();
        return visibility;
    }

    /**
     * @brief Method to set the background of the tracks info.
     * @param isVisibleInfo : boolean true/false.
     * @param isVisibleTrack : boolean true/false.
     */
    public void showHideTracksInfo(boolean isVisibleInfo, boolean isVisibleTrack) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.showHideTracksInfo(isVisibleInfo, isVisibleTrack);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add media playing view.
     */
    public void addMediaNowPlayingFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentManager fragmentManager = getChildFragmentManager();
            Fragment fragment = fragmentManager
                    .findFragmentById(R.id.linear_layout_media_playing_single_pane_container);
            if (fragment instanceof MediaNowPlayingFragment) {
                mMediaNowPlayingFragment = (MediaNowPlayingFragment) fragment;
                mMediaNowPlayingFragment.updateView();
            } else {
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                mMediaNowPlayingFragment = new MediaNowPlayingFragment();
                fragmentTransaction.replace(R.id.linear_layout_media_playing_single_pane_container,
                        mMediaNowPlayingFragment,
                        MediaNowPlayingFragment.class.getSimpleName()).commitAllowingStateLoss();
                fragmentTransaction.setTransition(FragmentTransaction.TRANSIT_NONE);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "addMediaNowPlayingFragment : Is added failed");
        }
    }

    /**
     * @brief Method to find whether touch area within info popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleInfoPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.handleInfoPopupTouchArea(event);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within tracks popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleTracksPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.handleTracksPopupTouchArea(event);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of info layout.
     * @param isVisibleInfo : boolean true/false.
     */
    public void handleInfoPopupBackground(boolean isVisibleInfo) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.handleInfoPopupBackground(isVisibleInfo);
        }
        TraceLog.exitLog();
    }
}
