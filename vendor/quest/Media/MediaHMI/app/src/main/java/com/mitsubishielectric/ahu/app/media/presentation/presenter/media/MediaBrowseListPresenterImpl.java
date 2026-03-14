/**
 * @file        MediaBrowseListPresenterImpl.java
 * @brief       This file contains the browse category list presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.domain.model.media.IMediaBrowseListModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.MediaBrowseListModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMediaBrowseListView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief   Implementation of MediaBrowseList Presenter class.
 *          MediaBrowseListPresenterImpl class contain implementation for
 *          MediaBrowseList presenter class.
 */
public class MediaBrowseListPresenterImpl extends MediaBasePresenterImpl
        implements IMediaBrowseListPresenter {

    /**
     * Variable to store object of IMediaBrowseListView
     */
    private IMediaBrowseListView mMediaBrowseListView;
    /**
     * Variable to store object of IMediaBrowseListModel
     */
    private IMediaBrowseListModel mMediaBrowseListModel;

    /**
     * @brief MediaBrowseListPresenterImpl constructor
     * @param browseListView : object of IMediaBrowseListView
     */
    public MediaBrowseListPresenterImpl(IMediaBrowseListView browseListView) {
        mMediaBrowseListView = browseListView;
        mMediaBrowseListModel = new MediaBrowseListModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mMediaBrowseListView, mMediaBrowseListModel);
    }

    /**
     * @brief Method to create browse list and get the size
     * @param browseContext : BrowseContext
     * @return int: browse list size
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getCategoryListSize(browseContext);
    }

    /**
     * @brief Method to create folder list and get the size
     * @param browseContext : BrowseContext
     * @return int: folder list size
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getFolderListSize(browseContext);
    }

    /**
     * @brief Method to play an item from the browse list
     * @param itemContext : BrowseContext
     */
    @Override
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        mMediaBrowseListModel.playUsingContext(itemContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Or Stop Search
     * @param categoryType : category type
     * @param searchStatus : search Status
     * @param searchData : search Data
     */
    @Override
    public void startOrStopSearch(int categoryType,  int searchStatus, String searchData) {
        TraceLog.entryLog();
        mMediaBrowseListModel.startOrStopSearch(categoryType, searchStatus, searchData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the browse list items
     * @param browseFilter : BrowseFilter
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMediaBrowseListModel.getCategoryListItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the folder list items
     * @param browseFilter : BrowseFilter
     */
    @Override
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMediaBrowseListModel.getFolderItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to search a keyword in browse list and return result list size
     * @param searchString : String
     * @param categoryType : int
     * @return int: result list size
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    @Override
    public List<AbcSectionIndex> getAvailableAbcChars() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getAvailableAbcChars();
    }

    /**
     * @brief Method to get the characters which can be applied for search
     * @return String : string of search characters available
     */
    @Override
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getSearchCharacterCandidates();
    }

    /**
     * @brief Method handles the browse list items notification
     * @param browseItems : Browse items list.
     */
    @Override
    public void onNotifyCategoryListItems(BrowseList browseItems) {
        TraceLog.entryLog();
        mMediaBrowseListView.onNotifyCategoryListItems(browseItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the track change notification
     * @param trackInfo : Track Info.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mMediaBrowseListView.onNotifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connection status.
     * @param deviceConnectionInfo : Device connection info.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mMediaBrowseListView.onNotifyDeviceConnection(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief method to get current metadata
     * @return TrackInfo : track information
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getCurrentTrackInfo();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mMediaBrowseListModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to getMTP browse list size
     * @param  listSize : MTP browse list size
     */
    @Override
    public void onNotifyMtpBrowseListSize(int listSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mtpBrowseListSize : " + listSize);
        mMediaBrowseListView.onNotifyMtpBrowseListSize(listSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    @Override
    public int getRootFolderListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getRootFolderListSize();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.isCurrentPlayingList(browseContext);
    }

    /**
     * @brief Function to notify the available character candidates.
     * @param characterCandidates : Available character Candidate String.
     */
    @Override
    public void onNotifyMtpAvailableCharacterCandidates(String characterCandidates) {
        TraceLog.entryLog();
        mMediaBrowseListView.onNotifyMtpAvailableCharacterCandidates(characterCandidates);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to informs service that exited from browse list
     */
    @Override
    public void exitList() {
        TraceLog.entryLog();
        mMediaBrowseListModel.exitList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to informs service that exited from browse
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mMediaBrowseListModel.exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get BT browse list completion status.
     * @return boolean  : BT browse list completion status.
     */
    @Override
    public boolean getBtBrowseListCompletionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBrowseListModel.getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to skip the song.
     * @param direction Integer direction.
     * @param skipCount Integer skip count.
     */
    @Override
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "skip direction :" + direction + "skip count :" + skipCount);
        mMediaBrowseListModel.skip(direction, skipCount);
        TraceLog.exitLog();
    }
}