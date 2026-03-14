/**
 * @file        MediaBrowseListModelImpl.java
 * @brief       This file contains the browse category list model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMediaBrowseListPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief   Implementation for MediaBrowseListModelImpl class.
 *          MediaBrowseListModelImpl contains the implementations required MediaBrowseList Model.
 */
public class MediaBrowseListModelImpl extends MediaBaseModelImpl implements IMediaBrowseListModel {

    /**
     * Variable to store object of IMediaBrowseListPresenter
     */
    private IMediaBrowseListPresenter mMediaBrowseListPresenter;

    /**
     * @brief MediaBrowseListModelImpl class Constructor
     * @param mediaBrowseListPresenter : object of IMediaBrowseListPresenter
     */
    public MediaBrowseListModelImpl(IMediaBrowseListPresenter mediaBrowseListPresenter) {
        mMediaBrowseListPresenter = mediaBrowseListPresenter;
        //Initialize media base model class
        initBaseModel(mMediaBrowseListPresenter);
        //Register the events to be observed
        TraceLog.log(Log.DEBUG, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST_ITEMS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES);
        TraceLog.log(Log.DEBUG, TAG, "Events add complete");
    }

    /**
     * @brief Method to create browse list and get the size
     * @param browseContext : BrowseContext
     * @return int : browse list size
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getCategoryListSize(browseContext);
    }

    /**
     * @brief Method to create folder list and get the size
     * @param browseContext : BrowseContext
     * @return int : folder list size
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getFolderListSize(browseContext);
    }

    /**
     * @brief Method to get BT Browse list completion status.
     * @return boolean  : BT Browse list completion status.
     */
    @Override
    public boolean getBtBrowseListCompletionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to play an item from the browse list
     * @param itemContext : BrowseContext
     */
    @Override
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().playUsingContext(itemContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Or Stop Search
     * @param categoryType : category type
     * @param searchStatus : search Status
     * @param searchData : search Data
     */
    @Override
    public void startOrStopSearch(int categoryType, int searchStatus, String searchData) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().startOrStopSearch(categoryType, searchStatus, searchData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the browse list items
     * @param browseFilter : BrowseFilter
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().getCategoryListItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the folder list items
     * @param browseFilter : BrowseFilter
     */
    @Override
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().getFolderItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to search a keyword in browse list and return result list size
     * @param searchString : String
     * @param categoryType : int
     * @return int : result list size
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @return List<SectionIndex/> : List of SectionIndex
     */
    @Override
    public List<AbcSectionIndex> getAvailableAbcChars() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getAvailableAbcChars();
    }

    /**
     * @brief Method to get the characters which can be applied for search
     * @return String : string of search characters available
     */
    @Override
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getSearchCharacterCandidates();
    }

    /**
     * @brief Method to informs service that exited from browse list
     */
    @Override
    public void exitList() {
        TraceLog.entryLog();
        getServiceInterfaceManager().getMediaHmiServiceInterface().exitList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to informs service that exited from browse
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        getServiceInterfaceManager().getMediaHmiServiceInterface().exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get current metadata Information
     * @return TrackInfo : current metadata info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        return getMediaHmiData().getCurrentTrackData();
    }

    /**
     * @brief Method to handle notification from service
     * @param event : service event id
     * @param data :  service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST_ITEMS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CATEGORY_LIST_ITEMS");
                mMediaBrowseListPresenter.onNotifyCategoryListItems((BrowseList) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TRACK_CHANGE");
                mMediaBrowseListPresenter.onNotifyTrackChange((TrackInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mMediaBrowseListPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE");
                mMediaBrowseListPresenter.onNotifyMtpBrowseListSize((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES");
                mMediaBrowseListPresenter.onNotifyMtpAvailableCharacterCandidates((String) data);
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().playConfirmationTone(toneType);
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
        return getMediaHmiServiceInterface().getRootFolderListSize();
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
        return getMediaHmiServiceInterface().isCurrentPlayingList(browseContext);
    }
}