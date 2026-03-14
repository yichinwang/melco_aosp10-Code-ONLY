/**
 * @file EditMenuItem.java
 * @brief Edit menu item object class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Al Ameen M.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;



/**
 * The type Edit menu item.
 */
public class EditMenuItem {

    /**
     * The constant TYPE_LIST.
     */
    public static final int TYPE_LIST = 1;
    /**
     * The constant TYPE_RADIO.
     */
    public static final int TYPE_RADIO = 2;

    /**
     * The constant TYPE_RADIO.
     */
    public static final int TYPE_CLOUD = 3;

    /**
     * The constant RADIO_TYPE_TEXT.
     */
    public static final int RADIO_TYPE_TEXT = 3;

    /**
     * The constant RADIO_TYPE_IMAGE.
     */
    public static final int RADIO_TYPE_IMAGE = 4;

    /**
     * he constant RADIO_TYPE_TEXT_WITH_RADIO.
     */
    public static final int RADIO_TYPE_TEXT_WITH_RADIO = 5;
    /**
     * he constant RADIO_TYPE_TEXT_WITH_RADIO.
     */
    public static final int RADIO_TYPE_IMAGE_WITH_RADIO = 6;

    /**
     * The constant SETTING_INVALID.
     */
    public static final int SETTING_INVALID = -1;
    /**
     * The constant SETTING_1.
     */
    public static final int SETTING_1 = 0;
    /**
     * The constant SETTING_2.
     */
    public static final int SETTING_2 = 1;
    /**
     * The constant SETTING_3.
     */
    public static final int SETTING_3 = 2;
    /**
     * The menu name.
     */
    private int mMenuName;
    /**
     * The list item type.
     */
    private int mListItemType = TYPE_LIST;
    /**
     * The radio button 1 name.
     */
    private String mRadio1Name;
    /**
     * The radio button 2 name.
     */
    private String mRadio2Name;
    /**
     * The radio button 3 name.
     */
    private String mRadio3Name;
    /**
     * The radio button 1 name.
     */
    private int mRadio1Drawable;
    /**
     * The radio button 2 name.
     */
    private int mRadio2Drawable;
    /**
     * The radio button 3 name.
     */
    private int mRadio3Drawable;
    /**
     * Variable to check whether the menu item is affected by the driver distraction.
     */
    private boolean mIsAffectedByDd = true;
    /**
     * The radio button type.
     */
    private int mRadio1Type = RADIO_TYPE_TEXT;
    /**
     * The radio 2 type.
     */
    private int mRadio2Type = RADIO_TYPE_TEXT;
    /**
     * The radio 3 type.
     */
    private int mRadio3Type = RADIO_TYPE_TEXT;
    /**
     * The menu hint
     */
    private String mMenuHint = EditMenuManager.EMPTY;
    /**
     * Navigation icon drawable
     */
    private int mNavDrawable = hmi.common.resources.R.drawable.ic_arrow_right_40;

    /**
     * Instantiates a new Edit menu item.
     *
     * @param mMenuName      the m menu name
     * @param isAffectedByDd the is affected by dd
     */
    public EditMenuItem(int mMenuName, boolean isAffectedByDd) {
        this.mMenuName = mMenuName;
        this.mIsAffectedByDd = isAffectedByDd;
    }

    /**
     * Instantiates a new Edit menu item.
     *
     * @param mMenuName the m menu name
     */
    public EditMenuItem(int mMenuName) {
        this.mMenuName = mMenuName;
    }

    /**
     * Gets menu name.
     *
     * @return the menu name
     */
    public int getMenuName() {
        return mMenuName;
    }

    /**
     * Gets list item type.
     *
     * @return the list item type
     */
    public int getListItemType() {
        return mListItemType;
    }

    /**
     * Sets list item type.
     *
     * @param mListItemType the m list item type
     */
    public void setListItemType(int mListItemType) {
        this.mListItemType = mListItemType;
    }

    /**
     * Gets radio 1 name.
     *
     * @return the radio 1 name
     */
    public String getRadio1Name() {
        return mRadio1Name;
    }

    /**
     * Sets radio 1 name.
     *
     * @param mRadio1Name the m radio 1 name
     */
    public void setRadio1Name(String mRadio1Name) {
        this.mRadio1Name = mRadio1Name;
    }

    /**
     * Gets radio 2 name.
     *
     * @return the radio 2 name
     */
    public String getRadio2Name() {
        return mRadio2Name;
    }

    /**
     * Sets radio 2 name.
     *
     * @param mRadio2Name the m radio 2 name
     */
    public void setRadio2Name(String mRadio2Name) {
        this.mRadio2Name = mRadio2Name;
    }

    /**
     * Gets radio 3 name.
     *
     * @return the radio 3 name
     */
    public String getRadio3Name() {
        return mRadio3Name;
    }

    /**
     * Sets radio 3 name.
     *
     * @param radio3Name the m radio 3 name
     */
    public void setRadio3Name(String radio3Name) {
        this.mRadio3Name = radio3Name;
    }

    /**
     * Is affected by driver distraction boolean.
     *
     * @return the boolean
     */
    public boolean isAffectedByDd() {
        return mIsAffectedByDd;
    }

    /**
     * Gets radio button 1 type.
     *
     * @return the radio button type
     */
    public boolean isRadio1TextType() {
        return mRadio1Type == RADIO_TYPE_TEXT;
    }

    /**
     * Gets radio button 2 type.
     *
     * @return the radio button type
     */
    public boolean isRadio2TextType() {
        return mRadio2Type == RADIO_TYPE_TEXT;
    }

    /**
     * Gets radio button 2 type.
     *
     * @return the radio button type
     */
    public boolean isRadio3TextType() {
        return mRadio3Type == RADIO_TYPE_TEXT;
    }

    /**
     * Gets radio 1 type.
     *
     * @return the radio 1 type
     */
    public int getRadio1Type() {
        return mRadio1Type;
    }

    /**
     * Sets radio button type.
     *
     * @param radioButtonType the m radio button type
     */
    public void setRadio1Type(@RadioType int radioButtonType) {
        this.mRadio1Type = radioButtonType;
    }

    /**
     * Gets radio 2 type.
     *
     * @return the radio 2 type
     */
    public int getRadio2Type() {
        return mRadio2Type;
    }

    /**
     * Sets radio 2 type.
     *
     * @param radio2Type the m radio 2 type
     */
    public void setRadio2Type(@RadioType int radio2Type) {
        this.mRadio2Type = radio2Type;
    }

    /**
     * Gets radio 3 type.
     *
     * @return the radio 3 type
     */
    public int getRadio3Type() {
        return mRadio3Type;
    }

    /**
     * Sets radio 3 type.
     *
     * @param radio3Type the m radio 3 type
     */
    public void setRadio3Type(@RadioType int radio3Type) {
        this.mRadio3Type = radio3Type;
    }

    /**
     * Getter for property 'mMenuHint'.
     *
     * @return Value for property 'mMenuHint'.
     */
    public String getMenuHint() {
        return mMenuHint;
    }

    /**
     * Setter for property 'mMenuHint'.
     *
     * @param mMenuHint Value to set for property 'mMenuHint'.
     */
    public void setMenuHint(String mMenuHint) {
        this.mMenuHint = mMenuHint;
    }

    /**
     * Method to get edit navigation icon.
     *
     * @return Value for property 'mNavDrawable'.
     */
    public int getNavDrawable() {
        return mNavDrawable;
    }

    /**
     * Method to set edit navigation icon.
     *
     * @param navDrawable Value to set for property 'mNavDrawable'.
     */
    public void setNavDrawable(int navDrawable) {
        this.mNavDrawable = navDrawable;
    }

    /**
     * Getter for property 'mRadio1Drawable'.
     *
     * @return Value for property 'mRadio1Drawable'.
     */
    public int getRadio1Drawable() {
        return mRadio1Drawable;
    }

    /**
     * Sets radio 1 Drawable.
     *
     * @param mRadio1Drawable the m radio 1 Drawable
     */
    public void setRadio1Drawable(int mRadio1Drawable) {
        this.mRadio1Drawable = mRadio1Drawable;
    }

    /**
     * Getter for property 'mRadio2Drawable'.
     *
     * @return Value for property 'mRadio2Drawable'.
     */
    public int getRadio2Drawable() {
        return mRadio2Drawable;
    }

    /**
     * Sets radio 2 Drawable.
     *
     * @param mRadio2Drawable the m radio 2 Drawable
     */
    public void setRadio2Drawable(int mRadio2Drawable) {
        this.mRadio2Drawable = mRadio2Drawable;
    }

    /**
     * Getter for property 'mRadio3Drawable'.
     *
     * @return Value for property 'mRadio3Drawable'.
     */
    public int getRadio3Drawable() {
        return mRadio3Drawable;
    }

    /**
     * Sets radio 3 Drawable.
     *
     * @param mRadio3Drawable the m radio 3 Drawable
     */
    public void setRadio3Drawable(int mRadio3Drawable) {
        this.mRadio3Drawable = mRadio3Drawable;
    }

    /**
     * The interface Radio type.
     */
    @IntDef({RADIO_TYPE_TEXT,
            RADIO_TYPE_IMAGE,
            RADIO_TYPE_TEXT_WITH_RADIO,
            RADIO_TYPE_IMAGE_WITH_RADIO})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioType {
    }

}
