/**
 * @file        DabBrowseMultiPaneVerticalFragment.java
 * @brief       This is the multipane vertical fragment of dab browse fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;


/**
 * @brief   Implementation for DabBrowseMultiPaneVerticalFragment class.
 *          This Fragment is to add multipane vertical dab browse view.
 */
public class DabBrowseMultiPaneVerticalFragment extends DabBrowseFragment {


    /**
     * @brief DabBrowseMultiPaneVerticalFragment constructor.
     */
    public DabBrowseMultiPaneVerticalFragment() {
        // Required empty public constructor
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : Object of LayoutInflater.
     * @param container : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return view : Object of the View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dab_browse_multipane_vertical_pane, container, false);
    }

}
