/**
 * @file        SettingsListItem.java
 * @brief       This file contains the setting list item class implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

/**
 * @brief This class contains the setting list item properties
 */
public class SettingsListItem {

    /**
     * Variable to keep list item Id
     */
    private int mListItemId;

    /**
     * Variable to keep list item name
     */
    private String mListItemName;

    /**
     * Variable to keep list item state
     */
    private int mListItemState;

    /**
     * @brief Constructor for SettingsListItem
     * @param listItemId : list item Id
     * @param listItemState : list item state
     */
    public SettingsListItem(int listItemId, int listItemState) {
        mListItemId = listItemId;
        mListItemState = listItemState;
    }

    /**
     * @brief method to get list item id
     * @return int : list item id
     */
    public int getListItemId() {
        return mListItemId;
    }

    /**
     * @brief method to set list item id
     * @param listItemId : list item id
     */
    public void setListItemId(int listItemId) {
        mListItemId = listItemId;
    }

    /**
     * @brief method to get list item state
     * @return int : list item state
     */
    public int getListItemState() {
        return mListItemState;
    }

    /**
     * @brief method to set list item id
     * @param listItemState : list item state
     */
    public void setListItemState(int listItemState) {
        mListItemState = listItemState;
    }

    /**
     * @brief method to get list item name
     * @return String : list item name
     */
    public String getListItemName() {
        return mListItemName;
    }

    /**
     * @brief method to set list item name
     * @param listItemName : list item name
     */
    public void setListItemName(String listItemName) {
        mListItemName = listItemName;
    }
}
