/**
 * @file ControlListItem.java
 * @brief ControlListItem to hold controls list items.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls;

public class ControlListItem implements Comparable<ControlListItem> {

    /**
     * Variable to hold Control ID.
     */
    private int mControlId;

    /**
     * Variable to hold Favorite Status.
     */
    private boolean mFavoriteStatus;

    /**
     * Variable to hold Control Type.
     */
    private int mType;

    /**
     * Variable to hold Control Type.
     */
    private int mRejectionStatus;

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
     * Variable to hold Control option status.
     */
    private int mStatus;

    /**
     * Variable to hold Control option status.
     */
    private int mCurrentValue;

    /**
     * @brief Constructor of a Control list item
     * @param controlId   Control item id
     * @param type        Type of control item
     * @param drawableId  Resource id of icon
     * @param title       Control item label
     * @param enabledStatus working condition status
     * @param status      Control status
     * @param favoriteStatus      favoriteStatus
     */
    public ControlListItem(int controlId, int type, String drawableId, String title,
                           boolean enabledStatus, int status, boolean favoriteStatus) {
        mControlId = controlId;
        mType = type;
        mDrawableId = drawableId;
        mTitleKey = title;
        mEnabledStatus = enabledStatus;
        mStatus = status;
        mFavoriteStatus = favoriteStatus;
    }

    /**
     * @brief Constructor of a Control list item
     * @param controlId   Control item id
     * @param type        Type of control item
     * @param drawableId  Resource id of icon
     * @param title       Control item label
     * @param enabledStatus working condition status
     * @param status      Control status
     * @param currentValue CurrentValue of the item
     * @param favoriteStatus favoriteStatus
     */
    public ControlListItem(int controlId, int type, String drawableId, String title,
                           boolean enabledStatus, int status, int currentValue, boolean favoriteStatus) {
        mControlId = controlId;
        mType = type;
        mDrawableId = drawableId;
        mTitleKey = title;
        mEnabledStatus = enabledStatus;
        mStatus = status;
        mCurrentValue = currentValue;
        mFavoriteStatus = favoriteStatus;
    }

    /**
     * @brief Constructor of a Control list item
     * @param controlId   Control item id
     * @param type        Type of control item
     * @param drawableId  Resource id of icon
     * @param title       Control item label
     * @param enabledStatus working condition status
     * @param status      Control status
     * @param favoriteStatus      favoriteStatus
     * @param rejectionStatus rejection tune status
     */
    public ControlListItem(int controlId, int type, String drawableId, String title,
                           boolean enabledStatus, int status, boolean favoriteStatus, int rejectionStatus) {
        mControlId = controlId;
        mType = type;
        mDrawableId = drawableId;
        mTitleKey = title;
        mEnabledStatus = enabledStatus;
        mStatus = status;
        mFavoriteStatus = favoriteStatus;
        mRejectionStatus = rejectionStatus;
    }

    /**
     * @brief Method to check whether the objects are equal
     * @param obj Object of ControlListItem
     * @return boolean
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (this.mControlId == ((ControlListItem) obj).getControlId()) {
            return true;
        }
        return false;
    }

    /**
     * @brief Method to return hashcode.
     * @return int
     */
    @Override
    public int hashCode() {
        return this.mControlId;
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
     * @brief Getter method for get favorite status
     * @return mFavoriteStatus FavoriteStatus
     */
    public boolean getFavoriteStatus() {
        return mFavoriteStatus;
    }

    /**
     * @brief Setter method for favorite status
     * @param  favoriteStatus favoriteStatus
     */
    public void setFavoriteStatus(boolean favoriteStatus) {
        this.mFavoriteStatus = favoriteStatus;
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
     * @brief Getter method for control option status
     * @return mStatus control option status
     */
    public int getStatus() {
        return mStatus;
    }

    /**
     * @brief Setter method for control option status
     * @param status control option status
     */
    public void setStatus(int status) {
        this.mStatus = status;
    }

    /**
     * @brief Getter method for control current value
     * @return mStatus control current Value
     */
    public int getCurrentValue() {
        return mCurrentValue;
    }

    /**
     * @brief Setter method for control current value
     * @param currentValue control current value
     */
    public void setCurrentValue(int currentValue) {
        this.mCurrentValue = currentValue;
    }

    /**
     * @brief Setter method for control current value
     * @param controlListItem controlListItem
     */
    @Override
    public int compareTo(ControlListItem controlListItem) {
        return controlListItem.getControlId() - this.mControlId;
    }

    public int getRejectionStatus() {
        return mRejectionStatus;
    }

    public void setRejectionStatus(int mRejectionStatus) {
        this.mRejectionStatus = mRejectionStatus;
    }

}
