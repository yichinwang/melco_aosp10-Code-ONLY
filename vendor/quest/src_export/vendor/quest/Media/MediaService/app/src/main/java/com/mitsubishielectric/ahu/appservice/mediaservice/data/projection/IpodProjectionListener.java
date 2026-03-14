/**
 * @file        IpodProjectionListener.java
 * @brief       This file contains the ipod-projection service event listener implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu V Naitr
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.projection;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This Class contains the ipod service event listener implementation.
 */
public class IpodProjectionListener extends IipodProjectionServiceListener.Stub {

    /**
     * Member variable for keeping the instance of ProjectionManager.
     */
    private ProjectionManager mProjectionManager;

    /**
     * @brief Constructor for IpodProjectionListener.
     * @param projectionManager : IpodManager object
     */
    public IpodProjectionListener(ProjectionManager projectionManager) {
        TraceLog.entryLog();
        mProjectionManager = projectionManager;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the current track list items
     * @param browseList : Browse list
     */
    @Override
    public void notifyCurrentTrackListItems(BrowseList browseList) throws RemoteException {
        TraceLog.entryLog();
        if (mProjectionManager != null) {
            mProjectionManager.notifyCurrentTrackListItems(browseList);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyCTLItems mProjectionManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the playlist changed
     */
    @Override
    public void notifyCurrentPlayListChanged() throws RemoteException {
        TraceLog.entryLog();
        if (mProjectionManager != null) {
            mProjectionManager.notifyCurrentPlayListChanged();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyCPLChanged mProjectionManager is null");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify the current browse list items
     * @param browseList : Browse list
     */
    @Override
    public void notifyonGettingListSuccess(BrowseList browseList) throws RemoteException {
        TraceLog.entryLog();
        if (mProjectionManager != null) {
            mProjectionManager.notifyonGettingListSuccess(browseList);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyCTLItems mProjectionManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ipod indexing status
     * @param status : indexing status.
     */
    @Override
    public void notifyIndexingStatus(MediaIndexingStatus status) throws RemoteException {
        TraceLog.entryLog();
        if (mProjectionManager != null) {
            mProjectionManager.notifyIndexingStatus(status);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyCTLItems mProjectionManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify MediaMetaData status
     * @param metadata : MediaMetaData status.
     */
    @Override
    public void notifyMetadataChange(MediaMetaData metadata) throws RemoteException {
        TraceLog.entryLog();
        if (mProjectionManager != null) {
            mProjectionManager.notifyMetadataChange(metadata);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyCTLItems mProjectionManager is null");
        }
        TraceLog.exitLog();
    }

}
