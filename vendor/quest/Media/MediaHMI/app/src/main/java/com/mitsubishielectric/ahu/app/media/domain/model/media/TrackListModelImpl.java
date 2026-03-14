/**
 * @file        TrackListModelImpl.java
 * @brief       This file contains the implementation of track list model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.ITrackListPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for TrackListModelImpl class.
 *          TrackListModelImpl contains the implementations required Track list Model.
 */
public class TrackListModelImpl extends MediaBaseModelImpl implements ITrackListModel {

    /**
     * track list presenter
     */
    private ITrackListPresenter mTrackListPresenter;

    /**
     * @brief Constructor for TrackListModelImpl
     * @param trackListPresenter : track list presenter
     */
    public TrackListModelImpl(ITrackListPresenter trackListPresenter) {
        mTrackListPresenter = trackListPresenter;
        //Initialize media base model class
        initBaseModel(mTrackListPresenter);

        //Register the events to be observed
        TraceLog.log(Log.DEBUG, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS);
        TraceLog.log(Log.DEBUG, TAG, "Events add complete");
    }

    /**
     * @brief Method to get the current track list size
     * @return int : browse list size
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getCurrentTrackListSize();
    }

    /**
     * @brief Method to get the browse list items
     * @param startIndex : startIndex
     * @param count : item count
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().getCurrentTrackListItems(startIndex, count);
        TraceLog.exitLog();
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
     * @brief Method to informs service that browse has exited
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        getServiceInterfaceManager().getMediaHmiServiceInterface().exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * Method to informs service that browse has exited after track play
     */
    @Override
    public void exitBrowseOnPlayTrack() {
        TraceLog.entryLog();
        getServiceInterfaceManager().getMediaHmiServiceInterface()
                .exitBrowseOnPlayTrack();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TRACK_CHANGE");
                mTrackListPresenter.onNotifyTrackChange((TrackInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS");
                mTrackListPresenter.onNotifyCurrentTrackListItems((BrowseList) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE");
                mTrackListPresenter.onNotifyBtNowPlayingChange();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_INDEXING_STATUS");
                mTrackListPresenter.onNotifyIndexingStatus((MediaIndexingStatus) data);
                break;

            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }
}
