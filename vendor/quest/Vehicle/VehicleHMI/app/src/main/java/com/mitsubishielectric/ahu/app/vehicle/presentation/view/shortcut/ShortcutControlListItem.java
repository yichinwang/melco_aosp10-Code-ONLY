/**
 * @file ShortcutControlListItem.java
 * @brief This file is to hold shortcut controls items.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut;

import java.util.Objects;

public class ShortcutControlListItem {

    /**
     * Variable to hold Control ID.
     */
    private int mControlId;

    /**
     * Variable to hold Control Type.
     */
    private int mType;

    /**
     * Variable to hold Control icon resource id.
     */
    private String mDrawableId;

    /**
     * Variable to hold Control Title.
     */
    private String mTitleKey;

    /**
     * Variable to hold Control working condition Status.
     */
    private boolean mEnabledStatus;

    /**
     * Variable to hold Selected status Status.
     */
    private boolean mIsSelected;

    /**
     * Variable to hold generated shortcut ID.
     */
    private int mControlShortcutId;

    /**
     * @brief Constructor of a Control list item
     * @param controlId   Control item id
     * @param type        Type of control item
     * @param drawableId  Resource id of icon
     * @param title       Control item label
     * @param enabledStatus working condition status
     * @param shortcutId    Control shortcut Id
     */
    public ShortcutControlListItem(int controlId, int type, String drawableId, String title,
                                   boolean enabledStatus, int shortcutId) {
        mControlId = controlId;
        mType = type;
        mDrawableId = drawableId;
        mTitleKey = title;
        mEnabledStatus = enabledStatus;
        mControlShortcutId = shortcutId;
    }

    /**
     * @brief Getter method for control option Id
     * @return mControlId control option ID
     */
    public int getControlId() {
        return mControlId;
    }

    /**
     * @brief Setter method for control option Id
     * @param  controlId control option ID
     */
    public void setControlId(int controlId) {
        this.mControlId = controlId;
    }

    /**
     * @brief Getter method for control option type
     * @return mType control option type
     */
    public int getType() {
        return mType;
    }

    /**
     * @brief Setter method for control option type
     * @param type control option type
     */
    public void setType(int type) {
        this.mType = type;
    }

    /**
     * @brief Getter method for control option drawable Id
     * @return mDrawableId control option drawable ID
     */
    public String getDrawableId() {
        return mDrawableId;
    }

    /**
     * @brief Setter method for control option drawable Id
     * @param drawableId control option drawable Id
     */
    public void setDrawableId(String drawableId) {
        this.mDrawableId = drawableId;
    }

    /**
     * @brief Getter method for control option title key
     * @return mTitleKey control option title key
     */
    public String getTitleKey() {
        return mTitleKey;
    }

    /**
     * @brief Setter method for control option title key
     * @param titleKey control option title key
     */
    public void setTitleKey(String titleKey) {
        this.mTitleKey = titleKey;
    }

    /**
     * @brief Getter method for control option Availability status
     * @return mEnabledStatus control option availability status
     */
    public boolean isEnabled() {
        return mEnabledStatus;
    }

    /**
     * @brief Setter method for control option availability status
     * @param isEnabled control option availability status
     */
    public void setEnabled(boolean isEnabled) {
        this.mEnabledStatus = isEnabled;
    }


    /**
     * @brief Getter method for control option selected status
     * @return mEnabledStatus control option selected status
     */
    public boolean isSelected() {
        return mIsSelected;
    }

    /**
     * @brief Setter method for control option selected status
     * @param isSelected control option selected status
     */
    public void setSelected(boolean isSelected) {
        this.mIsSelected = isSelected;
    }

    /**
     * @brief Getter method for control option shortcut Id
     * @return mControlShortcutId control option shortcut Id
     */
    public int getControlShortcutId() {
        return mControlShortcutId;
    }

    /**
     * @brief Setter method for control option shortcut Id
     * @param controlShortcutId control option shortcut Id
     */
    public void setControlShortcutId(int controlShortcutId) {
        this.mControlShortcutId = controlShortcutId;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        ShortcutControlListItem item = (ShortcutControlListItem) obj;
        int val;
        val = item.getControlId();
        return getControlId() == val;
    }

    /**
     * @brief Setter method for control option shortcut Id
     * @return String : comma separated control option converted string
     */
    public String toString() {
        return mControlId + "," + mType + "," + mDrawableId + "," + mTitleKey + "," + mEnabledStatus
                + "," + mControlShortcutId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mControlId);
    }
}
