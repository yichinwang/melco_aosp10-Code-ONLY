/**
 * @file        ComfortShortcutListItem.java
 * @brief       This file is to hold comfort shortcut items.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut;

import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;

public class ComfortShortcutListItem {

    /**
     * Variable to hold Comfort ID.
     */
    private int mComfortId;

    /**
     * Variable to hold Comfort Title.
     */
    private String mTitleKey;

    /**
     * Variable to hold Shortcut Widget Size.
     */
    private String mShortcutWidgetSize;

    /**
     * Variable to hold Drawable.
     */
    private Drawable mDrawable;

    /**
     * Variable to hold indicator Drawable.
     */
    private Drawable mIndicatorDrawable;

    /**
     * Variable to hold Comfort working condition Status.
     */
    private boolean mEnabledStatus;

    /**
     * Variable to hold Selected status Status.
     */
    private boolean mIsSelected;

    /**
     * Variable to hold Comfort option status.
     */
    private int mStatus;

    /**
     * Variable to hold generated shortcut ID.
     */
    private int mComfortShortcutId = Constants.INVALID_DATA_VALUE;

    /**
     * Variable to hold max level.
     */
    private int mMaxLevel;


    /**
     * @brief Constructor of a Comfort list item
     * @param comfortId   Comfort item id
     * @param title       Comfort item label
     * @param enabledStatus working condition status
     * @param shortcutId    Comfort shortcut Id
     */
    public ComfortShortcutListItem(int comfortId, String title, int seatStatus,
                                   boolean enabledStatus, int shortcutId, int maxLevel, String shortcutWidgetSize) {
        mComfortId = comfortId;
        mTitleKey = title;
        mEnabledStatus = enabledStatus;
        mStatus = seatStatus;
        mComfortShortcutId = shortcutId;
        mMaxLevel = maxLevel;
        mShortcutWidgetSize = shortcutWidgetSize;

    }


    public int getComfortId() {
        return mComfortId;
    }

    public void setComfortId(int mComfortId) {
        this.mComfortId = mComfortId;
    }

    public String getTitleKey() {
        return mTitleKey;
    }

    public Drawable getDrawable() {
        return mDrawable;
    }

    public void setDrawable(Drawable drawable) {
        this.mDrawable = drawable;
    }

    public Drawable getIndicatorDrawable() {
        return mIndicatorDrawable;
    }

    public void setIndicatorDrawable(Drawable indicatorDrawable) {
        this.mIndicatorDrawable = indicatorDrawable;
    }

    public void setTitleKey(String mTitleKey) {
        this.mTitleKey = mTitleKey;
    }

    public boolean getEnabledStatus() {
        return mEnabledStatus;
    }

    public void setEnabledStatus(boolean mEnabledStatus) {
        this.mEnabledStatus = mEnabledStatus;
    }

    public boolean isIsSelected() {
        return mIsSelected;
    }

    public void setIsSelected(boolean mIsSelected) {
        this.mIsSelected = mIsSelected;
    }

    public int getStatus() {
        return mStatus;
    }

    public void setStatus(int mStatus) {
        this.mStatus = mStatus;
    }

    public int getComfortShortcutId() {
        return mComfortShortcutId;
    }

    public void setComfortShortcutId(int mComfortShortcutId) {
        this.mComfortShortcutId = mComfortShortcutId;
    }

    public int getMaxLevel() {
        return mMaxLevel;
    }

    public void setMaxLevel(int maxLevel) {
        this.mMaxLevel = maxLevel;
    }

    public String getShortcutWidgetSize() {
        return mShortcutWidgetSize;
    }

    public void setShortcutWidgetSize(String shortcutWidgetSize) {
        this.mShortcutWidgetSize = shortcutWidgetSize;
    }

    /**
     * @brief Method to convert to String
     * @return  String : comma separated Seat option converted string
     */
    public String toString() {
        return mComfortId + "," + mTitleKey + "," + mEnabledStatus + "," + mComfortShortcutId
                + "," + mStatus + "," + mMaxLevel + "," + mShortcutWidgetSize;
    }

}
