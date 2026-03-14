/**
 * @file        IMediaBrowseListPresenter.java
 * @brief       This file contains the browse category list presenter interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;

import java.util.List;

/**
 * @brief   This interface is for
 *       {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MediaBrowseListPresenterImpl}
 */
public interface IMediaBrowseListPresenter extends IMediaBasePresenter {

    /**
     * Method to get browse category list size
     */
    int getCategoryListSize(BrowseContext browseContext);

    /**
     * Method to get folder category list size
     */
    int getFolderListSize(BrowseContext browseContext);

    /**
     * Method to play the selected list item
     */
    void playUsingContext(BrowseContext itemContext);

    /**
     * Method to start Or Stop Search
     */
    void startOrStopSearch(int categoryType, int searchStatus, String searchData);

    /**
     * Method to get browse category list items
     */
    void getCategoryListItems(BrowseFilter browseFilter);

    /**
     * Method to get browse folder list items
     */
    void getFolderItems(BrowseFilter browseFilter);

    /**
     * Method to get search result list size
     */
    int getSearchItemSize(String searchString, int categoryType);

    /**
     * Method to get available abc jump chars
     */
    List<AbcSectionIndex> getAvailableAbcChars();

    /**
     * Method to get available search chars
     */
    String getSearchCharacterCandidates();

    /**
     * Method to get current track information.
     */
    TrackInfo getCurrentTrackInfo();

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    int getRootFolderListSize();

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    boolean isCurrentPlayingList(BrowseContext browseContext);

    /**
     * Method to informs service that exited from browse list
     */
    void exitList();

    /**
     * Method to informs service that exited from browse
     */
    void exitBrowse();

    /**
     * Method to get BT Browse list completion status.
     */
    boolean getBtBrowseListCompletionStatus();

    /**
     * Method to request skip
     */
    void skip(int direction, int skipCount);
}