/**
 * @file        SiriusxmPlayingMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of Siriusxm playing multi pane horizontal view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.media.R;

/**
 * @brief   Implementation for SiriusxmPlayingMultiPaneHorizontalFragment class.
 *          This class contains the implementations for siriusxm playing multi pane horizontal view
 */
public class SiriusxmPlayingMultiPaneHorizontalFragment extends SiriusxmPlayingFragment {

    /**
     * @brief Constructor of SiriusxmPlayingMultiPaneHorizontalFragment
     */
    public SiriusxmPlayingMultiPaneHorizontalFragment() {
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
        return inflater.inflate(R.layout.fragment_siriusxm_playing_multi_pane_horizontal, container, false);
    }

}
