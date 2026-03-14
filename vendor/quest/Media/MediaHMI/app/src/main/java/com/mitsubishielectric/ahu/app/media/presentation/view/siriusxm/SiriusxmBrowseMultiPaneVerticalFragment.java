/**
 * @file        SiriusxmBrowseMultiPaneVerticalFragment.java
 * @brief       This is the multipane vertical fragment of Siriusxm browse fragments.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for SiriusxmBrowseMultiPaneVerticalFragment class.
 *          This Fragment is to add multipane vertical SXM browse view.
 */
public class SiriusxmBrowseMultiPaneVerticalFragment extends SiriusxmBrowseFragment {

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
        return inflater.inflate(R.layout.fragment_sxm_browse_multipane_vertical_pane, container, false);
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }
}
