/**
 * @file        PositionOnScreen.java
 * @brief       This file contains the camera rvc presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

public class PositionOnScreen {

    private int mPositionTop;
    private int mPositionLeft;
    private int mPositionRight;
    private int mPositionBottom;
    private String mDrawableName;
    private int mIsImageTag;
    private int mValue;

    public void setmPositionLeft(int mPositionLeft) {
        this.mPositionLeft = mPositionLeft;
    }

    public void setmPositionRight(int mPositionRight) {
        this.mPositionRight = mPositionRight;
    }

    public void setmPositionTop(int mPositionTop) {
        this.mPositionTop = mPositionTop;
    }

    public void setmPositionBottom(int mPositionBottom) {
        this.mPositionBottom = mPositionBottom;
    }

    public int getmPositionBottom() {
        return mPositionBottom;
    }

    public int getmPositionLeft() {
        return mPositionLeft;
    }

    public int getmPositionRight() {
        return mPositionRight;
    }

    public int getmPositionTop() {
        return mPositionTop;
    }

    public String getmDrawableName() {
        return mDrawableName;
    }

    public void setmDrawableName(String mDrawableName) {
        this.mDrawableName = mDrawableName;
    }

    public int getmIsImageTag() {
        return mIsImageTag;
    }

    public void setmIsImageTag(int mIsImageTag) {
        this.mIsImageTag = mIsImageTag;
    }

    public void setValue(int value) {
        this.mValue = value;
    }

    public int getValue() {
        return mValue;
    }
}
