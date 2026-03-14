/**
 * @file       CompassWidgetFragment.java
 * @brief      This is the fragment class for compass widget.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;

/**
 * @brief This is the fragment class for compass widget.
 */
public class CompassWidgetFragment extends MeaaFragment {
    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup) {
        entryLog();

        View compassWidgetFragmentView = layoutInflater.inflate(R.layout.fragment_compass_widget,
                viewGroup, false);

        exitLog();
        return compassWidgetFragmentView;
    }
}
