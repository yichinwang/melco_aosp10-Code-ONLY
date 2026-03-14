/**
 * @file        MixedPresetCustomLayoutManager.java
 * @brief       This file is the layout manager for Mixed preset recycler view.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;

import android.util.AttributeSet;

import androidx.recyclerview.widget.LinearLayoutManager;



/**
 * @brief Implementation for MixedPresetCustomLayoutManager class.
 *        This custom layout manager is used for the scroll blocking functionality of Mixed preset.
 */
public class MixedPresetCustomLayoutManager extends LinearLayoutManager {
    private boolean mIsScrollEnabled = true;

    /**
     * @brief Constructor.
     * @param context : context.
     */
    public MixedPresetCustomLayoutManager(Context context) {
        super(context);
    }

    /**
     * @brief constructor.
     * @param context : current context.
     * @param orientation : layout orientation.
     * @param reverseLayout : reverse layout true/false.
     */
    public MixedPresetCustomLayoutManager(Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
    }

    /**
     * @brief constructor.
     * @param context : current context.
     * @param attrs : AttributeSet.
     * @param defStyleAttr : An attribute in the current theme that contains a reference to a style
     *        resource that supplies defaults values for the StyledAttributes.
     * @param defStyleRes : A resource identifier of a style resource that supplies default values
     *        for the StyledAttributes.
     */
    public MixedPresetCustomLayoutManager(Context context, AttributeSet attrs, int defStyleAttr,
                                          int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    /**
     * @brief Method to set scroll status enabled/disabled.
     * @param flag : enabled/disabled.
     */
    public void setScrollEnabled(boolean flag) {
        this.mIsScrollEnabled = flag;
    }

    /**
     * @brief  Set Horizontal scrolling enabled/disabled.
     * @return boolean : can scroll horizontally true/false.
     */
    @Override
    public boolean canScrollHorizontally() {
        return mIsScrollEnabled && super.canScrollHorizontally();
    }
}
