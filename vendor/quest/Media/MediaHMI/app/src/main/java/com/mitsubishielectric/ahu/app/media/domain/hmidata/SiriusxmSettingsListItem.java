/**
 * @file        SiriusxmSettingsListItem.java
 * @brief       This file contains the siriusxm setting list item class implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

/**
 * @brief This class contains the siriusxm setting list item properties.
 */
public class SiriusxmSettingsListItem {

    /**
     * Variable to keep list item Id.
     */
    private int mSxmSettingsListItemId;

    /**
     * Variable to keep list item name.
     */
    private String mSxmSettingsListItemName;

    /**
     * Variable to store the type of item.
     */
    private int mItemType;

    /**
     * Variable to keep list item state.
     */
    private int mSxmSettingsListItemState;

    /**
     * @brief Constructor for SiriusxmSettingsListItem.
     * @param sxmSettingsListItemId : List item id.
     * @param sxmSettingsListItemState : List item state.
     * @param itemType : List item type.
     */
    public SiriusxmSettingsListItem(int sxmSettingsListItemId, int sxmSettingsListItemState, int
            itemType) {
        mSxmSettingsListItemId = sxmSettingsListItemId;
        mSxmSettingsListItemState = sxmSettingsListItemState;
        mItemType = itemType;
    }

    /**
     * @brief Method to set the item type.
     * @param itemType : List item type.
     */
    public void setItemType(int itemType) {
        mItemType = itemType;
    }

    /**
     * @brief  Method to get the item type.
     * @return int : List item type.
     */
    public int getItemType() {
        return mItemType;
    }

    /**
     * @brief Method to set list item id.
     * @param sxmSettingsListItemId : List item id.
     */
    public void setSxmSettingsListItemId(int sxmSettingsListItemId) {
        mSxmSettingsListItemId = sxmSettingsListItemId;
    }

    /**
     * @brief  Method to get list item id.
     * @return int : List item id.
     */
    public int getSxmSettingsListItemId() {
        return mSxmSettingsListItemId;
    }

    /**
     * @brief  Method to get list item name.
     * @return String : List item name.
     */
    public String getSxmSettingsListItemName() {
        return mSxmSettingsListItemName;
    }

    /**
     * @brief Method to set list item name.
     * @param sxmSettingsListItemName : List item name.
     */
    public void setSxmSettingsListItemName(String sxmSettingsListItemName) {
        mSxmSettingsListItemName = sxmSettingsListItemName;
    }

    /**
     * @brief  Method to set list item state.
     * @return int : List item type.
     */
    public int getSxmSettingsListItemState() {
        return mSxmSettingsListItemState;
    }

    /**
     * @brief Method to get the list item state.
     * @param sxmSettingsListItemState : List item state.
     */
    public void setSxmSettingsListItemState(int sxmSettingsListItemState) {
        mSxmSettingsListItemState = sxmSettingsListItemState;
    }
}

