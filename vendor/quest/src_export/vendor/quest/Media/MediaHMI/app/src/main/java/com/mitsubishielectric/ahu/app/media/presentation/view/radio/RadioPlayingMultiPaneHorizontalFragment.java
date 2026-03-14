/**
 * @file        RadioPlayingMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of radio playing multi pane horizontal view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.media.R;

/**
 * @brief   Implementation for RadioPlayingMultiPaneHorizontalFragment class.
 *          This class contains the implementations for radio playing multi pane horizontal view
 */
public class RadioPlayingMultiPaneHorizontalFragment extends RadioPlayingFragment {

    /**
     * @brief Constructor of RadioPlayingMultiPaneHorizontalFragment
     */
    public RadioPlayingMultiPaneHorizontalFragment() {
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
        return inflater.inflate(R.layout.fragment_radio_playing_multi_pane_horizontal, container, false);
    }

}
