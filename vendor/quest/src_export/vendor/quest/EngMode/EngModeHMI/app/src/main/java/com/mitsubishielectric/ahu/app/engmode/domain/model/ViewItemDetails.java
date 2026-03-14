
/**
 * @file        ViewItemDetails.java
 * @brief       This file contains the camera rvc presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.view.View;

public class ViewItemDetails {

    private View mView;
    private String mDrawableName;
    private int mTagIsImage;

    /**
     * @brief parameterized contructor for ViewItemDetails.
     * @param view : view
     */
    public ViewItemDetails(View view, String drawableName, int tag) {
        this.mView = view;
        this.mDrawableName = drawableName;
        this.mTagIsImage = tag;
    }

    public String getmDrawableName() {
        return mDrawableName;
    }

    public View getmView() {
        return mView;
    }

    public int getTag() {
        return mTagIsImage;
    }

}
