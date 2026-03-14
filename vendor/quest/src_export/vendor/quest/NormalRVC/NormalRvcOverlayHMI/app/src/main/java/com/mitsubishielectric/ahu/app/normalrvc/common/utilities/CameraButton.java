/**
 * @file        CameraButton.java
 * @brief       This file contains the CameraButton used for normal rvc overlay hmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen John
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import android.graphics.drawable.Drawable;

/**
 * @brief CameraButton object.
 */
public class CameraButton {

    /**
     * variable to store object of id.
     */
    private int mId;
    /**
     * variable to store object of mFavouriteIcon.
     */
    private Drawable mFavouriteIcon;
    /**
     * variable to store object of mCameraName.
     */
    private String mCameraName;
    /**
     * variable to store object of mCameraName colour.
     */
    private boolean mCameraNameTextStatus;
    /**
     * variable to store object of mDrawable.
     */
    private Drawable mDrawable;

    /**
     * @brief Method to get id
     * @return int : id
     */
    public int getId() {
        return mId;
    }

    /**
     * @brief Method to set id
     * @param id : button id
     */
    public void setId(int id) {
        mId = id;
    }

    /**
     * @brief Method to get camera name
     * @return String :camera name
     */
    public String getCameraName() {
        return mCameraName;
    }

    /**
     * @brief Method to set camera name
     * @param cameraName : Camera name
     */
    public void setCameraName(String cameraName) {
        mCameraName = cameraName;
    }

    /**
     * @brief Method to get drawable
     * @return drawable
     */
    public Drawable getDrawable() {
        return mDrawable;
    }


    /**
     * @brief Method to set drawable
     * @param drawable : drawable
     */
    public void setDrawable(Drawable drawable) {
        mDrawable = drawable;
    }

    /**
     * @brief Method to get favorite icon drawable
     * @return drawable
     */
    public Drawable getFavouriteDrawable() {
        return mFavouriteIcon;
    }

    /**
     * @brief Method to set favorite icon drawable
     * @param favourite : favorite icon drawable.
     */
    public void setFavouriteDrawable(Drawable favourite) {
        mFavouriteIcon = favourite;
    }

    /**
     * @brief Method to set favorite icon drawable
     * @return mCameraNameTextcolour : text colour
     */
    public boolean isTextcolourActive() {
        return mCameraNameTextStatus;
    }

    /**
     * @brief Method to set text colour icon drawable
     * @param cameraNameTextColour : text colour.
     */
    public void setIsTextColoutActive(boolean cameraNameTextColour) {
        mCameraNameTextStatus = cameraNameTextColour;
    }
}
