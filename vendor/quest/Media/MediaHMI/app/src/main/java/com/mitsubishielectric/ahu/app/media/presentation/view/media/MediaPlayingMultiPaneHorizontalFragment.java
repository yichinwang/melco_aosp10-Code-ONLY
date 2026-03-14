/**
 * @file        MediaPlayingMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of Media playing multi pane horizontal view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.media.R;

/**
 * @brief   Implementation for MediaPlayingMultiPaneHorizontalFragment class.
 *          This class contains the implementations for media playing multi pane horizontal view
 */
public class MediaPlayingMultiPaneHorizontalFragment extends MediaPlayingFragment {

    public MediaPlayingMultiPaneHorizontalFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_media_playing_multi_pane_horizontal, container, false);
    }


}
