/**
 * @file        TrackListPresenterImpl.java
 * @brief       This file contains the implementation of track list presenter methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.model.media.ITrackListModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.TrackListModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.ITrackListView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of Track list Presenter class.
 *          TrackListPresenterImpl class contain implementation for Track list presenter class.
 */
public class TrackListPresenterImpl extends MediaBasePresenterImpl implements ITrackListPresenter {
    /**
     * Variable to keep the object of track list view
     */
    ITrackListView mTrackListView;
    /**
     * Variable to keep the object of track list model
     */
    ITrackListModel mTrackListModel;

    /**
     * @brief Constructor for TrackListPresenterImpl
     * @param trackListView : track list view
     */
    public TrackListPresenterImpl(ITrackListView trackListView) {
        mTrackListView = trackListView;
        mTrackListModel = new TrackListModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mTrackListView, mTrackListModel);
    }

    /**
     * @brief method to get current metadata
     * @return TrackInfo : track information
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTrackListModel.getCurrentTrackInfo();
    }

    /**
     * @brief Method to get the current track list size
     * @return int : browse list size
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTrackListModel.getCurrentTrackListSize();
    }

    /**
     * @brief Method to get the browse list items
     * @param startIndex : startIndex
     * @param count : item count
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        mTrackListModel.getCurrentTrackListItems(startIndex, count);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play an item from the browse list
     * @param itemContext : BrowseContext
     */
    @Override
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        mTrackListModel.playUsingContext(itemContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify cover art path change
     * @param list : cover art path
     */
    @Override
    public void onNotifyCurrentTrackListItems(BrowseList list) {
        TraceLog.entryLog();
        mTrackListView.onNotifyCurrentTrackListItems(list);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify bt now playing change
     */
    @Override
    public void onNotifyBtNowPlayingChange() {
        TraceLog.entryLog();
        mTrackListView.onNotifyBtNowPlayingChange();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify indexing status
     * @param indexingStatus : indexing status
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mTrackListView.onNotifyIndexingStatus(indexingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify track change
     * @param trackInfo : track information
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mTrackListView.onNotifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to informs service that browse has exited
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mTrackListModel.exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * Method to informs service that browse has exited after track play
     */
    @Override
    public void exitBrowseOnPlayTrack() {
        TraceLog.entryLog();
        mTrackListModel.exitBrowseOnPlayTrack();
        TraceLog.exitLog();
    }
}
