/**
 * @file        RadioPresetLayoutManager.java
 * @brief       Custom Layout manager for RadioPresetManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.manager;

import android.content.Context;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

/**
 * @brief Implementation of RadioPresetLayoutManager
 *        It moves the current item in the preset manager to top .
 */

public class RadioPresetLinearLayoutManager extends LinearLayoutManager {


    /**
     * RadioPresetLayoutManager constructor.
     * @param context : Context.
     */
    public RadioPresetLinearLayoutManager(Context context) {
        super(context);
    }

    /**
     * @brief Overridden method,to go to smoothScrollToPosition.
     * @param recyclerView : RecyclerView, current instance of Recycler view to be hooked on.
     * @param state : RecyclerView.state. current state of recycler to be hooked on.
     * @param position : int, smooth scrolled position.
     */
    @Override
    public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state,
                                       int position) {


        RecyclerView.SmoothScroller smoothScroller =
                new LinearSmoothScroller(recyclerView.getContext()) {

                @Override
                protected int getVerticalSnapPreference() {
                    return LinearSmoothScroller.SNAP_TO_START;
                }
            };

        smoothScroller.setTargetPosition(position);
        startSmoothScroll(smoothScroller);

    }

}