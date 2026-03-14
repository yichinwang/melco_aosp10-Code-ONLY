/**
 * @file       CommonRecyclerViewHolder.java
 * @brief      This file contains implementation for item list selector animation and it's click events.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.common;

import android.util.Log;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class contains implementation of for CommonRecyclerView class
 */
public abstract class CommonRecyclerViewHolder extends RecyclerView.ViewHolder {

    /**
    * Variable to store the object of root view.
    */
    private View mRootView;

    /**
     * @brief Constructor for the recycler view holder.
     * @param itemView  : root view of the view holder.
     */
    public CommonRecyclerViewHolder(View itemView) {
        super(itemView);
        mRootView = itemView;
    }

    /**
    *@brief Method to update  the root view for the item selection.
    **/
    public void setRootView(View rootView) {
        if (rootView != null) {
            mRootView = rootView;
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "rootView is null");
        }
    }

    /**
     * @brief Method to use selector for the list view.
     */
    public void setCommonSelector() {
        mRootView.setBackground(mRootView.getContext().getResources()
                .getDrawable(hmi.common.resources.R.drawable.list_item_bg));
    }

    /**
     * @brief Method to use selector for the list view.
     */
    public void setCommonTransparentSelector() {
        mRootView.setBackground(mRootView.getContext()
                .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg));
    }

    /**
     * @brief Method to remove selector with default list color.
     */
    public void removeSelector() {
        mRootView.setBackground(mRootView.getContext()
                .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg_disabled));
    }

    /**
     * @brief Method to remove common selector.
     */
    public void removeCommonSelector() {
        mRootView.setBackground(mRootView.getContext()
                .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg_disabled));
    }

    /**
     * @brief Method to update the tune-knob selection drawable items.
     * @param isTuneKnobEnabled : boolean for the tune knob item.
     */
    public void updateTuneKnob(boolean isTuneKnobEnabled) {
        updateTuneKnob(0, 0, isTuneKnobEnabled);
    }

    /**
     * @brief Method to update the tune-knob selection drawable items.
     * @param itemPosition : Integer position of the view holder item.
     * @param knobPosition : Integer tune knob selection item position.
     */
    public void updateTuneKnob(int itemPosition, int knobPosition) {
        updateTuneKnob(itemPosition, knobPosition, true);
    }

    /**
     * @brief Method to update the tune-knob selection drawable items.
     * @param itemPosition : Integer position of the view holder item.
     * @param knobPosition : Integer tune knob selection item position.
     * @param isTuneKnobEnabled : boolean for the tune knob item.
     */
    public void updateTuneKnob(int itemPosition, int knobPosition, boolean isTuneKnobEnabled) {
        if (itemPosition == knobPosition && isTuneKnobEnabled) {
            mRootView.setBackground(mRootView.getContext()
                    .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg_focused));
        } else {
            mRootView.setBackground(mRootView.getContext()
                    .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg));
        }
    }

    /**
     * @brief Method to update the tune-knob selection drawable items.
     * @param itemPosition : Integer position of the view holder item.
     * @param knobPosition : Integer tune knob selection item position.
     * @param isTuneKnobEnabled : boolean for the tune knob item.
     */
    public void updateTuneKnobForGridLayout(int itemPosition, int knobPosition, boolean isTuneKnobEnabled) {
        if (itemPosition == knobPosition && isTuneKnobEnabled) {
            mRootView.setBackground(mRootView.getContext()
                    .getResources().getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused));
        } else {
            mRootView.setBackground(mRootView.getContext()
                    .getResources().getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        }
    }

    /**
     * @brief Method to update the tune-knob selection drawable items.
     * @param itemPosition : Integer position of the view holder item.
     * @param knobPosition : Integer tune knob selection item position.
     * @param isTuneKnobEnabled : boolean for the tune knob item.
     */
    public void updateTuneKnobForAddFavorite(int itemPosition, int knobPosition, boolean isTuneKnobEnabled) {
        if (itemPosition == knobPosition && isTuneKnobEnabled) {
            mRootView.setBackground(mRootView.getContext()
                    .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg_focused));
        } else {
            mRootView.setBackground(mRootView.getContext()
                    .getResources().getDrawable(hmi.common.resources.R.drawable.phone_contact_add_favorite_bt_bg));
        }
    }

    /**
     * @brief Method to update the tune-knob selection drawable items.
     * @param itemPosition : Integer position of the view holder item.
     * @param knobPosition : Integer tune knob selection item position.
     * @param isTuneKnobEnabled : boolean for the tune knob item.
     */
    public void updateTuneKnobForFavoriteItems(int itemPosition, int knobPosition, boolean isTuneKnobEnabled) {
        if (itemPosition == knobPosition && isTuneKnobEnabled) {
            mRootView.setBackground(mRootView.getContext()
                    .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg_focused));
        } else {
            mRootView.setBackground(null);
        }
    }

    /**
     * @brief Method to select the root view.
     */
    public void selectRootView() {
        mRootView.setBackground(mRootView.getContext()
                .getResources().getDrawable(hmi.common.resources.R.drawable.list_item_bg_selected));
    }

    /**
     * @brief Method to select the audio view.
     */
    public void selectAudioView() {
        mRootView.setBackground(mRootView.getContext()
                .getResources().getDrawable(hmi.common.resources.R.drawable.audio_settings_item_bg_selected));
    }
}
