/**
 * @file        SourceState.java
 * @brief       SourceState defines entity and columns related to DB
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lincy Babu
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import java.util.Arrays;

/**
 * @brief SourceState defines columns related to DB
 */
public class SourceState {

    /**
     * Member constant for default last device id
     */
    private static final String DEFAULT_LAST_DEVICE_ID = "default_device_id";

    /**
     * Member constant for default last file name
     */
    private static final String DEFAULT_LAST_FILE_NAME = "default_file_name";

    /**
     * Constant to indicate default value
     */
    private static final String DEFAULT_ITEM_ID_VALUE = "-1";

    /**
     * Member constant for default last list item id
     */
    private static final byte[] DEFAULT_LIST_ITEM_ID = null;

    /**
     * Constant to indicate default value
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * Constant to indicate default value
     */
    private static final int DEFAULT_FILE_INDEX = -1;

    /**
     * Member variable for source
     */
    protected int mSource;

    /**
     * Member variable for RepeatStatus
     */
    protected int mRepeatStatus;

    /**
     * Member variable for ShuffleStatus
     */
    protected int mShuffleStatus;

    /**
     * Member variable for LastDeviceId
     */
    protected String mLastDeviceId;

    /**
     * Member variable for LastFileIndex
     */
    protected int mLastFileIndex;

    /**
     * Member variable for LastTimePosition
     */
    protected int mLastTimePosition;

    /**
     * Member variable for LastFileName
     */
    protected String mLastFileName;

    /**
     * Member variable for LastCategoryType
     */
    protected int mCategoryType;

    /**
     * Member variable for LastItemId
     */
    protected String mItemId;

    /**
     * Member variable for LastListType
     */
    protected int mListType;

    /**
     * Member variable for Last CategoryListItem.Id
     */
    protected byte[] mCategoryListItemId;

    /**
     * Member variable for Last FolderFileListItem.Id
     */
    protected byte[] mFolderFileListItemId;

    /**
     * Member variable for user last paused state
     */
    protected int mLastUserPauseState;

    /**
     * Member variable for Last Category Song id
     */
    protected byte[] mLastCategorySongId;

    /**
     * Member variable for Last Folder Song id
     */
    protected byte[] mLastFolderSongId;

    /**
     * @brief Public constructor for SourceState
     * @param source : source
     */
    public SourceState(int source) {
        mSource = source;
        resetData();
    }

    /**
     * @brief Method to get source
     * @return int: source
     */
    public int getSource() {
        return mSource;
    }

    /**
     * @brief Method to set source
     * @param source : source type to be set
     */
    public void setSource(int source) {
        mSource = source;
    }

    /**
     * @brief Method to get shuffleStatus
     * @return int: shuffleStatus
     */
    public int getShuffleStatus() {
        return mShuffleStatus;
    }

    /**
     * @brief Method to set shuffleStatus
     * @param shuffleStatus : shuffle status to be set
     */
    public void setShuffleStatus(int shuffleStatus) {
        mShuffleStatus = shuffleStatus;
    }

    /**
     * @brief Method to get repeatStatus
     * @return int: repeatStatus
     */
    public int getRepeatStatus() {
        return mRepeatStatus;
    }

    /**
     * @brief Method to set repeatStatus
     * @param repeatStatus : repeat status to be set
     */
    public void setRepeatStatus(int repeatStatus) {
        mRepeatStatus = repeatStatus;
    }

    /**
     * @brief Method to get last DeviceId
     * @return int: lastDeviceId
     */
    public String getLastDeviceId() {
        return mLastDeviceId;
    }

    /**
     * @brief Method to set last DeviceId
     * @param lastDeviceId : last played deviceId to be set
     */
    public void setLastDeviceId(String lastDeviceId) {
        mLastDeviceId = lastDeviceId;
    }

    /**
     * @brief Method to get last FileIndex
     * @return int: lastFileIndex
     */
    public int getLastFileIndex() {
        return mLastFileIndex;
    }

    /**
     * @brief Method to set last FileIndex
     * @param lastFileIndex : last played FileIndex to be set
     */
    public void setLastFileIndex(int lastFileIndex) {
        mLastFileIndex = lastFileIndex;
    }

    /**
     * @brief Method to get last TimePosition
     * @return int: lastTimePosition
     */
    public int getLastTimePosition() {
        return mLastTimePosition;
    }

    /**
     * @brief Method to set lastTimePosition
     * @param lastTimePosition : last played TimePosition to be set
     */
    public void setLastTimePosition(int lastTimePosition) {
        mLastTimePosition = lastTimePosition;
    }

    /**
     * @brief Method to get last FileName
     * @return int: lastFileName
     */
    public String getLastFileName() {
        return mLastFileName;
    }

    /**
     * @brief Method to set lastFileName
     * @param lastFileName : last played FileName to be set
     */
    public void setLastFileName(String lastFileName) {
        mLastFileName = lastFileName;
    }

    /**
     * @brief Method to get last category type
     * @return int: categoryType
     */
    public int getCategoryType() {
        return mCategoryType;
    }

    /**
     * @brief Method to get last item id
     * @return int: itemId
     */
    public String getItemId() {
        return mItemId;
    }

    /**
     * @brief Method to get last list type
     * @return int: listType
     */
    public int getListType() {
        return mListType;
    }

    /**
     * @brief Method to set lastCategoryType
     * @param categoryType : last category type to be set
     */
    public void setCategoryType(int categoryType) {
        mCategoryType = categoryType;
    }

    /**
     * @brief Method to set lastItemId
     * @param itemId : last item id to be set
     */
    public void setItemId(String itemId) {
        mItemId = itemId;
    }

    /**
     * @brief Method to set lastListType
     * @param listType : last list type to be set
     */
    public void setListType(int listType) {
        mListType = listType;
    }


    /**
     * @brief Method to get last category list item id
     * @return byte: categoryListItemId
     */
    public byte[] getCategoryListItemId() {
        return mCategoryListItemId;
    }

    /**
     * @brief Method to get last folder file list item id
     * @return byte: folderFileListItemId
     */
    public byte[] getFolderFileListItemId() {
        return mFolderFileListItemId;
    }

    /**
     * @brief Method to set CategoryListItemId
     * @param categoryListItemId : last Category List Item Id to be set
     */
    public void setCategoryListItemId(byte[] categoryListItemId) {
        mCategoryListItemId = categoryListItemId;
    }

    /**
     * @brief Method to set FolderFileListItemId
     * @param folderFileListItemId : last Folder File List Item Id to be set
     */
    public void setFolderFileListItemId(byte[] folderFileListItemId) {
        mFolderFileListItemId = folderFileListItemId;
    }

    /**
     * @brief Method to set last user pause state
     * @param lastUserPauseState : last user paused state
     */
    public void setLastUserPauseState(int lastUserPauseState) {
        mLastUserPauseState = lastUserPauseState;
    }

    /**
     * @brief Method to get last category song id
     * @return byte: lastCategorySongId
     */
    public byte[] getlastCategorySongId() {
        return mLastCategorySongId;
    }

    /**
     * @brief Method to set last category song Id
     * @param lastCategorySongId : last Category song Id
     */
    public void setLastCategorySongId(byte[] lastCategorySongId) {
        mLastCategorySongId = lastCategorySongId;
    }

    /**
     * @brief Method to get last folder song id
     * @return byte: lastFolderSongId
     */
    public byte[] getLastFolderSongId() {
        return mLastFolderSongId;
    }

    /**
     * @brief Method to set last folder song Id
     * @param lastFolderSongId : last folder song Id
     */
    public void setLastFolderSongId(byte[] lastFolderSongId) {
        mLastFolderSongId = lastFolderSongId;
    }

    /**
     * @brief Method to clear the source state data
     */
    public void clear() {
        resetData();
    }

    /**
     * @brief Method to reset the source state data
     */
    private void resetData() {
        mRepeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        mLastDeviceId = DEFAULT_LAST_DEVICE_ID;
        mLastFileIndex = DEFAULT_FILE_INDEX;
        mLastTimePosition = DEFAULT_VALUE;
        mLastFileName = DEFAULT_LAST_FILE_NAME;
        mCategoryType = Constants.BrowseCategory.BROWSE_FOLDER_SONG;
        mItemId = DEFAULT_ITEM_ID_VALUE;
        mListType = Constants.BrowseListType.BROWSE_ORDER_SORTED;
        mCategoryListItemId = DEFAULT_LIST_ITEM_ID;
        mFolderFileListItemId = DEFAULT_LIST_ITEM_ID;
        mLastCategorySongId = DEFAULT_LIST_ITEM_ID;
        mLastFolderSongId = DEFAULT_LIST_ITEM_ID;
        mLastUserPauseState = Constants.UserPauseState.OFF;

    }

    /**
     * @brief Method to return the source state data
     */
    @Override
    public String toString() {
        return "SourceState{"
                + "mSource=" + mSource
                + ", mRepeatStatus=" + mRepeatStatus
                + ", mShuffleStatus=" + mShuffleStatus
                + ", mLastDeviceId='" + mLastDeviceId + '\''
                + ", mLastFileIndex=" + mLastFileIndex
                + ", mLastTimePosition=" + mLastTimePosition
                + ", mLastFileName='" + mLastFileName + '\''
                + ", mCategoryType=" + mCategoryType
                + ", mItemId='" + mItemId + '\''
                + ", mListType=" + mListType
                + ", mCategoryListItemId=" + Arrays.toString(mCategoryListItemId)
                + ", mFolderFileListItemId=" + Arrays.toString(mFolderFileListItemId)
                + ", mLastUserPauseState=" + mLastUserPauseState
                + ", mLastCategorySongId=" + Arrays.toString(mLastCategorySongId)
                + ", mLastFolderSongId=" + Arrays.toString(mLastFolderSongId)
                + '}';
    }
}
