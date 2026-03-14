/**
 * @file        DabPlayingMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of Dab playing multi pane horizontal view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.media.R;

/**
 * @brief   Implementation for DabPlayingMultiPaneHorizontalFragment class.
 *          This class contains the implementations for dab playing multi pane horizontalDabNowPlayingFragment view
 */
public class DabPlayingMultiPaneHorizontalFragment extends DabPlayingFragment {

    /**
     * @brief Constructor of DabPlayingMultiPaneHorizontalFragment
     */
    public DabPlayingMultiPaneHorizontalFragment() {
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
        return inflater.inflate(R.layout.fragment_dab_playing_multi_pane_horizontal, container, false);
    }

}
