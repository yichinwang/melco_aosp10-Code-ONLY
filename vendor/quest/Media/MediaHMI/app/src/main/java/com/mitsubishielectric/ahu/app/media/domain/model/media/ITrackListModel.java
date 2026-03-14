/**
 * @file        ITrackListModel.java
 * @brief       This file contains the track list model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.media.TrackListModelImpl}
 */
public interface ITrackListModel extends IMediaBaseModel {
    /**
     * Method to get current track list size
     */
    int getCurrentTrackListSize();

    /**
     * Method to get current track list items
     */
    void getCurrentTrackListItems(int startIndex, int count);

    /**
     * Method to play the selected browse list item
     */
    void playUsingContext(BrowseContext itemContext);

    /**
     * Method to informs service that browse has exited
     */
    void exitBrowse();

    /**
     * Method to informs service that browse has exited after track play
     */
    void exitBrowseOnPlayTrack();
}
