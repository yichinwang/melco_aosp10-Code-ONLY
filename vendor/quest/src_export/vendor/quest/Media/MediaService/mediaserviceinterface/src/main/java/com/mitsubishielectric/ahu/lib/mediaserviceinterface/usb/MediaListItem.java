/**
 * @file        MediaListItem.java
 * @brief       This class is for holding  media list details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu V Nair
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface.usb;

/**
 * @brief This class is for holding  medialist details
 */
public class MediaListItem {

    /**
     * Member variable to store Id.
     */
    private int mId;

    /**
     * Member variable to store file path.
     */
    private String mFilePath;

    /**
     * @brief constructor for this class
     * @param id : song id
     * @param filePath : file path
     */
    public MediaListItem(int id, String filePath) {
        mId = id;
        mFilePath = filePath;
    }

    /**
     * @brief Method to get song id
     * @return int: song id
     */
    public int getId() {
        return mId;
    }

    /**
     * @brief Method to set song id
     * @param id : song id
     */
    public void setId(int id) {
        mId = id;
    }

    /**
     * @brief Method to get file path
     * @return String: file path
     */
    public String getFilePath() {
        return mFilePath;
    }

    /**
     * @brief Method to set file path
     * @param filePath : file path
     */
    public void setFilePath(String filePath) {
        mFilePath = filePath;
    }
}
