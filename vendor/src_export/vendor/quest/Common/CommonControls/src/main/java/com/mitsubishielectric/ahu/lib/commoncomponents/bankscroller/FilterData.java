/**
 * @file FilterData.java
 * @brief This class handle the data filtering for bank scroller
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandhya V K
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller;

/**
 * This class handle the data filtering for bank scroller
 */
public class FilterData {

    /**
     * String instance to hold button text
     */
    private String mTextViewHead;

    /**
     * Instance to hold image id
     */
    private String mIconId;

    /**
     * Instance to hold Button Index
     */
    private int mIndex;

    /**
     * Boolean Instance Enable/Disable button
     * true by default
     */
    private boolean mEnableButton = true;

    /**
     * @param head  : button text
     * @param iconId    : button image id
     * @param index : Button index
     * @brief Constructor to set default value
     */
    public FilterData(String head, String iconId, int index) {
        mTextViewHead = head;
        mIconId = iconId;
        mIndex = index;
        mEnableButton = true;
    }

    /**
     * @param textViewHead  : button text
     * @param iconId    : button image id
     * @param index : Button index
     * @param enableButton : Enable/disable button
     * @brief Constructor to set default value
     */
    public FilterData(String textViewHead, String iconId, int index, boolean enableButton) {
        this.mTextViewHead = textViewHead;
        this.mIconId = iconId;
        this.mIndex = index;
        this.mEnableButton = enableButton;
    }

    /**
     * @return : return the button text
     * @brief Method to get button text
     */
    public String getTextViewHead() {
        return mTextViewHead;
    }

    /**
     * @param mTextViewHead : button text to set
     * @brief Method to set button text
     */
    public void setTextViewHead(String mTextViewHead) {
        this.mTextViewHead = mTextViewHead;
    }

    /**
     * @return Image id
     * @brief Method to get button image id
     */
    public String getIconId() {
        return mIconId;
    }

    /**
     * @param mIconId : Image id
     * @brief Method to set image id
     */
    public void setIconId(String mIconId) {
        this.mIconId = mIconId;
    }

    /**
     * @return button index
     * @brief Method to get button index
     */
    public int getIndex() {
        return mIndex;
    }

    /**
     * @param mIndex : button index
     * @brief Method to set button index
     */
    public void setIndex(int mIndex) {
        this.mIndex = mIndex;
    }

    /**
     * @return button index
     * @brief Method to get button enable/disable status
     */
    public boolean getEnableButton() {
        return mEnableButton;
    }

    /**
     * @param mEnableButton : enable/disable button
     * @brief Method to set button enable/disable
     */
    public void setEnableButton(boolean mEnableButton) {
        this.mEnableButton = mEnableButton;
    }
}
