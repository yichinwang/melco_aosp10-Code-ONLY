/**
 * @file        IipodServiceNotification.java
 * @brief       Interface for passing notification to media Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;

/**
 * @brief Interface for passing notification to Media Service.
 */
public interface IipodServiceNotification {

    /**
     * @brief Method to notify the ipod device connection status.
     * @param ipodDevice : Ipod device
     */
    void notifyConnectionStatus(MediaIpodDevice ipodDevice);

    /**
     * @breif Method to notify ipod play status.
     * @param playStatus : device play status
     * @para port : port number
     */
    void notifyPlayStatus(int playStatus, int port);

    /**
     * @brief Method to notify ipod repeat status.
     * @param repeatStatus : device repeat status
     */
    void notifyRepeatStatus(int repeatStatus);

    /**
     * @brief Method to notify ipod track progress info status.
     * @param trackMSoffset : progress duration.
     * @param   trackDuration : current track duration.
     */
    void notifyOnTrackMsOffsetChanged(int trackMSoffset, int trackDuration);

    /**
     * @brief Method used to notify track change.
     * @param ipodTrackInfo : track info
     */
    void notifyTrackChange(TrackInfo ipodTrackInfo);

    /**
     * @brief Method to notify ipod shuffle status.
     * @param shuffleStatus : shuffle Status
     */
    void notifyShuffleStatus(int shuffleStatus);

    /**
     * @brief Method to notify ipod browse data.
     * @param browseList : browse list
     */
    void notifyonGettingListSuccess(BrowseList browseList);

    /**
     * @brief Method to notify song search result
     * @param searchList : search result
     */
    void notifyonGettingSearchListSuccess(BrowseList searchList);

    /**
     * @brief Notifies IAP init success
     */
    void notifyIpodInitSuccess();

    /**
     * @brief Method to notify ipod device error status
     * @param errorStatus : error status.
     */
    void notifyError(int errorStatus);

    /**
     * @brief Method to notify ipod indexing status
     * @param status : indexing status.
     */
    void notifyIndexingStatus(MediaIndexingStatus status);

    /**
     * @brief Method to notify ipod device artwork data
     * @param coverArtPath : Cover art path.
     */
    void notifyArtWorkChange(String coverArtPath);

    /**
     * @brief Method to notify ipod A2dp connection status
     * @param status : A2dp connection status.
     * @param usbPort : Usb port
     */
    void notifyA2dpConnectionStatus(int status, int usbPort);

    /**
     * @brief Method to notify the current track list items
     * @param browseList : Browse list
     */
    void notifyCurrentTrackListItems(BrowseList browseList);

    /**
     * @brief Notify that the current play list have changed
     */
    void notifyCurrentPlayListChanged();
}