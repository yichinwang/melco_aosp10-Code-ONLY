/**
 * @file        PartitionListItem.java
 * @brief       This file contains the partition list item class implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

/**
 * @brief This class contains the partition list item properties
 */
public class PartitionListItem {

    /**
     * Variable to keep list item Id
     */
    private int mListItemId;

    /**
     * Variable to keep list item name
     */
    private String mListItemName;


    /**
     * @brief Constructor for PartitionListItem
     * @param listItemId : list item Id
     */
    public PartitionListItem(int listItemId) {
        mListItemId = listItemId;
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
