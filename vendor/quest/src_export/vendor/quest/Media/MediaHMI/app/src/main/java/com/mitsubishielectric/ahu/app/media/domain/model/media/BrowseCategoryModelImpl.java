/**
 * @file        BrowseCategoryModelImpl.java
 * @brief       This file contains the browse category model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowseCategoryPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief   Implementation for BrowseCategoryModelImpl class.
 *          BrowseCategoryModelImpl contains the implementations required BrowseCategory Model.
 */
public class BrowseCategoryModelImpl extends MediaBaseModelImpl implements IBrowseCategoryModel {
    /**
     * Variable to store object of IBrowseCategoryPresenter
     */
    private IBrowseCategoryPresenter mBrowseCategoryPresenter;

    /**
     * @brief BrowseCategoryModelImpl class Constructor
     * @param browseCategoryPresenter : object of IBrowseCategoryPresenter
     */
    public BrowseCategoryModelImpl(IBrowseCategoryPresenter browseCategoryPresenter) {
        mBrowseCategoryPresenter = browseCategoryPresenter;
        //Initialize media base model class
        initBaseModel(mBrowseCategoryPresenter);

        //Register the events to be observed
        TraceLog.log(Log.INFO, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS);
        TraceLog.log(Log.INFO, TAG, "Events add complete");
    }

    /**
     * @brief Method to get source state info
     * @return SourceStateInfo : source state info
     */
    @Override
    public SourceStateInfo getCurrentSourceState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getCurrentSourceStateData();
    }

    /**
     * @brief Method to get source indexing status
     * @return IndexingStatus : indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getIndexingStatus();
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
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().selectRootFolderItem(index);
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
        if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS) {
            TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_INDEXING_STATUS");
            mBrowseCategoryPresenter.onNotifyIndexingStatus((MediaIndexingStatus) data);

        } else {
            TraceLog.log(Log.ERROR, TAG, "Event not handled");
            super.notifyEvent(event, data);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change
     * @return List<Integer/> : browse category list
     */
    public List<Integer> getAvailableBrowsingCategory() {
        TraceLog.entryLog();
        List<Integer> browseCategoryList = new ArrayList<>();
        SourceStateInfo sourceState = getMediaHmiData().getCurrentSourceStateData();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "currentSource :" + currentSource);

            switch (currentSource) {
                case Constants.SourceType.CP_PROJECTION:
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_ARTIST);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_PLAYLIST);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_SONGS);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_ALBUM);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_GENRE);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_PODCAST);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_AUDIOBOOK);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_MUSICRADIO);
                    break;
                case Constants.SourceType.USB1:
                case Constants.SourceType.USB2:
                    if (getMediaHmiData().getConnectedDeviceType(currentSource)
                            != Constants.DeviceType.IPOD) {
                        browseCategoryList.add(Constants.BrowseCategory.BROWSE_FOLDER);
                    }
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_ARTIST);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_PLAYLIST);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_SONGS);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_ALBUM);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_GENRE);
                    if (getMediaHmiData().getConnectedDeviceType(currentSource)
                            == Constants.DeviceType.IPOD) {
                        browseCategoryList.add(Constants.BrowseCategory.BROWSE_PODCAST);
                        browseCategoryList.add(Constants.BrowseCategory.BROWSE_AUDIOBOOK);
                        browseCategoryList.add(Constants.BrowseCategory.BROWSE_MUSICRADIO);
                    }
                    break;
                case Constants.SourceType.BTA:
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_BTA_FOLDER);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_ARTIST);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_PLAYLIST);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_SONGS);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_ALBUM);
                    browseCategoryList.add(Constants.BrowseCategory.BROWSE_GENRE);
                    break;
                default:
                    TraceLog.log(Log.ERROR, TAG, "Browse not available");
                    break;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "currentSourceStatus is null ");
        }
        TraceLog.exitLog();
        return browseCategoryList;
    }
}