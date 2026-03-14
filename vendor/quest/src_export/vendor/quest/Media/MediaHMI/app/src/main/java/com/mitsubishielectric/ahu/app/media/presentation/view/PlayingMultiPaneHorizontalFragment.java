/**
 * @file        PlayingMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of playing multipane horizontal view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for PlayingMultiPaneHorizontalFragment class.
 *          This class contains the implementations for playing multipane horizontal view
 */
public class PlayingMultiPaneHorizontalFragment extends PlayingFragment {

    /**
     * @brief Constructor of PlayingMultiPaneHorizontalFragment
     */
    public PlayingMultiPaneHorizontalFragment() {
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
        return inflater.inflate(R.layout.fragment_playing_multi_pane_horizontal, container, false);
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    @Override
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide Tracks Popup.
     * @param visibility : visibility.
     */
    @Override
    public void showHideTracksPopup(int visibility) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the visibility of the tracks popup.
     * @return boolean : true or false.
     */
    public boolean isVisibleTracksPopup() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method to set the background of the tracks info.
     * @param isVisibleInfo : boolean true/false.
     * @param isVisibleTrack : boolean true/false.
     */
    public void showHideTracksInfo(boolean isVisibleInfo, boolean isVisibleTrack) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of the info layout.
     * @param isVisibleInfo : boolean true/false.
     */
    public void handleInfoPopupBackground(boolean isVisibleInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update playing multi pane horizontal view
     */
    @Override
    public void updateView() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }
}
