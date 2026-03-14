/**
 * @file        ITrackListPresenter.java
 * @brief       This file contains the track list presenter methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;


/**
 * @brief   This interface is for
 *          {@link
 *          com.mitsubishielectric.ahu.app.media.presentation.presenter.media.TrackListPresenterImpl}
 */
public interface ITrackListPresenter extends IMediaBasePresenter {

    /**
     * Method to get current track information.
     */
    TrackInfo getCurrentTrackInfo();

    /**
     * * Method to get current track list size
     */
    int getCurrentTrackListSize();

    /**
     * Method to get current track list items
     */
    void getCurrentTrackListItems(int startIndex, int count);

    /**
     * Method to play the selected list item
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
