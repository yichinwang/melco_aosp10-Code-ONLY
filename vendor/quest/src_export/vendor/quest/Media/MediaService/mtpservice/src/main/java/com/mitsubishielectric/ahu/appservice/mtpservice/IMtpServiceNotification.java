/**
 * @file        IMtpServiceNotification.java
 * @brief       Interface for passing notification Media service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;

/**
 * @brief Interface for passing notification to Mtp Service Manager class.
 */
public interface IMtpServiceNotification {

    /**
     * Notify the seek change to client application
     * and return seek update to client
     */
    void notifySeekChange(int elapsedTime, int totalDuration);

    /**
     * Notify the play status is changed
     */
    void notifyPlayStatus(int playStatus);

    /**
     * Notify the file error
     */
    void notifyError(int errorType);

    /**
     * Notify Database error
     */
    void notifyDbError();

    /**
     * Notify the shuffle status
     */
    void notifyShuffleStatus(int shuffleStatus);

    /**
     * Notify the repeat status
     */
    void notifyRepeatStatus(int repeatStatus);

    /**
     * Notify the indexing status
     */
    void notifyIndexingStatus(MediaIndexingStatus status);

    /**
     * Notify the current track is changed
     */
    void notifyTrackChange(TrackInfo mtpTrackInfo);

    /**
     * Notify the category list items
     */
    void notifyCategoryListItems(BrowseList browseItems);

    /**
     * Notify the folder list items.
     */
    void notifyFolderListItems(BrowseList browseItems);

    /**
     * Notify the mtp connection status.
     */
    void notifyMtpDeviceConnection(DeviceConnectionInfo deviceConnectionInfo);

    /**
     * Notify the mtp browse list size.
     */
    void notifyBrowseCategoryListSize(int listSize);

    /**
     * Notify available Character candidates got SearchKeyBoard.
     */
    void notifyCharacterCandicates(String searchCandidates);

    /**
     * Notify the category list items
     */
    void notifyCurrentTrackListItems(BrowseList browseList);

    /**
     * @brief Notify that the current play list have changed
     */
    void notifyCurrentPlayListChanged();
}
