/**
 * @file      ListData.java
 * @brief     This file is used to store the device settings details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief This class is used to store the device settings details.
 */
public class ListData {

    /**
     * Variable used for storing the favorite index of the device on user clicked.
     */
    private int mTempFavoriteIndex;

    /**
     * Variable used to store Device setting name
     */
    private String mListName;

    /**
     * Variable used to store Device setting type
     */
    private int mListType;

    /**
     * Variable used to store Device setting index.
     */
    private int mListId;

    /**
     * Variable used to store Device data details.
     */
    private DeviceData mDeviceData;

    /**
     * Variable used to store projection profile type.
     */
    private int mProjectionProfileType;

    /**
     * Variable used to store Multi phone status.
     */
    private boolean mMultiPhoneStatus;

    /**
     * Variable used to store Global DND status.
     */
    private boolean mGlobalDndStatus;

    /**
     * Variable used to store favorite index of device.
     */
    private int mFavoriteIndex = PhoneHmiConstants.FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID;

    /**
     * Variable used to store favorite two enable status.
     */
    private boolean mFavoriteTwoEnableStatus = true;

    /**
     * Variable used to store connection status.
     */
    private boolean mIsDeviceConnected;

    /**
     * Variable used to check if an item is enabled or not.
     */
    private boolean mIsItemEnabled;

    /**
     * @brief Constructor of ListData class.
     * @param id : Represents the list item id.
     * @param listName : Represents the text in the list.
     * @param type : Represents the type of the list.
     * @param isEnabled : Represents whether list item is enabled or not.
     */
    public ListData(int id, String listName, int type, boolean isEnabled) {
        mListId = id;
        mListName = listName;
        mListType = type;
        mIsItemEnabled = isEnabled;
    }

    /**
     * @brief Method is used to get the device setting name.
     * @return String : Device setting name.
     */
    public String getListItemName() {
        return mListName;
    }

    /**
     * @brief Method for storing device setting name
     * @param settingName : Device setting name.
     */
    public void setListItemName(String settingName) {

        mListName = settingName;
    }

    /**
     * @brief Method is used to get the device setting type.
     * @return int : Device setting type.
     */
    public int getListItemType() {
        return mListType;
    }

    /**
     * @brief Method for storing device setting type
     * @param type : Device setting type.
     */
    public void setListItemType(int type) {
        mListType = type;
    }

    /**
     * @brief Method is used to get the device status.
     * @return int : Device setting status.
     */
    public int getListItemIndex() {
        return mListId;
    }

    /**
     * @brief Method for storing device setting status
     * @param index : Device setting status.
     */
    public void setListItemIndex(int index) {
        mListId = index;
    }

    /**
     * @brief Method is used to get the device data details.
     * @return DeviceData : Device data.
     */
    public DeviceData getDeviceData() {
        return mDeviceData;
    }

    /**
     * @brief Method for storing device data details
     * @param deviceData : Device data.
     */
    public void setDeviceData(DeviceData deviceData) {
        mDeviceData = deviceData;
    }

    /**
     * @brief Method is used to get the projection type of corresponding list item.
     * @return int : Returns the projection profile type.
     *              If Android Auto, then return 4
     *              If Apple CarPlay, then return 5
     *              If Baidu CarLife, then return 6
     */
    public int getProjectionProfileType() {
        return mProjectionProfileType;
    }

    /**
     * @brief Method is used to set the projection type of corresponding list item.
     * @param projectionProfileType : Contains the projection profile type.
     */
    public void setProjectionProfileType(int projectionProfileType) {
        mProjectionProfileType = projectionProfileType;
    }

    /**
     * @brief Method is used to get the multi phone status.
     * @return boolean : Multi phone status
     */
    public boolean getMultiPhoneStatus() {
        return mMultiPhoneStatus;
    }

    /**
     * @brief Method for storing multi phone status.
     * @param status : Multi phone status
     */
    public void setMultiPhoneStatus(boolean status) {
        mMultiPhoneStatus = status;
    }

    /**
     * @brief Method is used to get the Global DND status.
     * @return boolean : Global DND status
     */
    public boolean getGlobalDndStatus() {
        return mGlobalDndStatus;
    }

    /**
     * @brief Method for storing Global DND status.
     * @param status : Global DND status
     */
    public void setGlobalDndStatus(boolean status) {
        mGlobalDndStatus = status;
    }

    /**
     * @brief Method is used to get the favorite index of device.
     * @return int : Device Favorite index
     */
    public int getDeviceFavorite() {
        return mFavoriteIndex;
    }

    /**
     * @brief Method for storing favorite index of device.
     * @param favoriteIndex : Device Favorite index
     */
    public void setDeviceFavorite(int favoriteIndex) {
        mFavoriteIndex = favoriteIndex;
        mTempFavoriteIndex = favoriteIndex;
    }

    /**
     * @brief Method is used to get the enable status of favorite two item.
     * @return boolean : Device Favorite index
     */
    public boolean getFavoriteTwoEnableStatus() {
        return mFavoriteTwoEnableStatus;
    }

    /**
     * @brief Method for storing enable status of favorite two.
     * @param enable : Enable status of Favorite two
     */
    public void setFavoriteTwoEnableStatus(boolean enable) {
        mFavoriteTwoEnableStatus = enable;
    }

    /**
     * @brief Method to get connection status of device.
     * @return boolean : Device connection status, True: connected; false: disconnected.
     */
    public boolean isDeviceConnected() {
        return mIsDeviceConnected;
    }

    /**
     * @brief Method to set connection status of device.
     * @param isConnected : Device connection status, True: connected; false: disconnected.
     */
    public void setConnectionStatus(boolean isConnected) {
        mIsDeviceConnected = isConnected;
    }

    /**
     * @brief Method to get status of a list item.
     * @return boolean : List item enabled status, True:enabled; False:disabled.
     */
    public boolean isItemEnabled() {
        return mIsItemEnabled;
    }

    /**
     * @brief Method to set whether the list item is enabled or not.
     * @param isItemEnabled : List item enabled status.
     */
    public void setItemEnabled(boolean isItemEnabled) {
        this.mIsItemEnabled = isItemEnabled;
    }

    /**
     * @brief Method to get favorite index position.
     * @return int : List item enabled status, True:enabled; False:disabled.
     */
    public int getTempFavoriteIndex() {
        return mTempFavoriteIndex;
    }

    /**
     * @brief Method to set favorite index position.
     * @param tempFavoriteIndex : List item enabled status.
     */
    public void setTempFavoriteIndex(int tempFavoriteIndex) {
        this.mTempFavoriteIndex = tempFavoriteIndex;
    }

    /**
     * @brief Method to return ListData values in String format
     * @return String value of ListData,{mListId, mListName, mListType, mIsItemEnabled}
     */
    public String toString() {
        return "Id : " + mListId
                + " T : " + mListType
                + " E : " +  mIsItemEnabled
                + " N : " + mListName;
    }
}
