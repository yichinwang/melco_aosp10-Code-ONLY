/**
 * @file        MediaMetaData.java
 * @brief       This class is responsible for holding media list items
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

/**
 * @brief Class for holding media list items
 */
public class MediaListItem {
    /**
     * ID of the item
     */
    private String mId;

    /**
     * Name of the item
     */
    private String mName;

    /**
     * @brief Constructor for this class
     */
    public MediaListItem(String id, String name) {
        mId = id;
        mName = name;
    }

    /**
     * @brief  method to get item ID
     */
    public String getId() {
        return mId;
    }

    /**
     * @brief  method to set item ID
     */
    public void setId(String id) {
        mId = id;
    }

    /**
     * @brief  method to get item name
     */
    public String getName() {
        return mName;
    }

    /**
     * @brief  method to set item name
     */
    public void setName(String name) {
        mName = name;
    }
}
