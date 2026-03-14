/**
 * @file        IBtServiceNotification.java
 * @brief       Interface for passing notification to BtServiceNotification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;

import java.util.List;

/**
 * @brief Interface for passing notification to BT Service Manager class.
 */
public interface IBtServiceNotification {

    /**
     * @brief Notify the seek change to client application.
     */
    void notifySeekChange(int elapsedTime, int totalDuration);

    /**
     * @brief Notify the play status is changed
     */
    void notifyPlayStatus(int playStatus);

    /**
     * @brief Notify the file error
     */
    void notifyError(int errorType);

    /**
     * @brief Notify Database error
     */
    void notifyDbError();

    /**
     * @brief Notify the shuffle status
     */
    void notifyShuffleStatus(int shuffleStatus);

    /**
     * @brief Notify the repeat status
     */
    void notifyRepeatStatus(int repeatStatus);

    /**
     * @brief Notify the indexing status
     */
    void notifyIndexingStatus(MediaIndexingStatus status);

    /**
     * @brief Notify the current track is changed
     */
    void notifyTrackChange(TrackInfo mtpTrackInfo);

    /**
     * @brief Notify the category list items
     */
    void notifyCategoryListItems(BrowseList browseList);

    /**
     * @brief Notify the current track list items
     */
    void notifyCurrentTrackListItems(BrowseList browseList);

    /**
     * @brief Notify the folder list items.
     */
    void notifyFolderListItems(List<BrowseItem> browseItems);

    /**
     * @brief Notify the BT connection status.
     */
    void notifyBtDeviceConnection(DeviceConnectionInfo deviceConnectionInfo);

    /**
     * @brief Notify Bluetooth service ready.
     */
    void notifyBtServiceReady();

    /**
     * @brief Notify the now playing is changed
     */
    void notifyBtNowPlayingChange();

    /**
     * @brief Notify the emergency call status
     */
    void notifyEmergencyCallStatus(int emergencyCallStatus);

    /**
     * @brief Notify load initial browse screen
     */
    void notifyLoadInitialBrowseScreen();

    /**
     * @brief Function to notify active device change
     * @param activeDeviceId : active Device Id
     */
    void notifyActiveDeviceChange(String activeDeviceId);
}