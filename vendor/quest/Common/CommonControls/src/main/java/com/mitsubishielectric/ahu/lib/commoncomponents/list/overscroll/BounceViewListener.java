/**
 * @file       BounceViewListener.java
 * @brief      This file contains implementation class for custom bounce behaviour.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll;

import android.view.MotionEvent;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * @brief interface class for custom bounce behaviour.
 */
public interface BounceViewListener {

    /**
     * @brief Method to call when a touch event is dispatched to a view.
     * @param view : view.
     * @param motionEvent : motion event.
     * @return true if touch event is consumed by the {@link BounceEffect}
     */
    boolean onTouchView(View view, MotionEvent motionEvent);

    /**
     * @brief Method to notify {@link BounceEffect} when the ViewHolder swiped or dragged by the ItemTouchHelper.
     * @param viewHolder  : The new ViewHolder that is being swiped or dragged.
     * @param actionState : RecyclerView Item touch listener action state.
     */
    void onRecyclerSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState);
}
