/**
 * @file        IBrowseListItemClickListener.java
 * @brief       Interface class used to communicate Browse list item clicks to fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Prasant Pradhan
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This is an interface class used to communicate browse list item clicks to fragment.
 */
public interface IBrowseListItemClickListener {

    /**
     * @brief Method to handle browse list function item clicks. On clicking the Browse item,
     *        it will be informed to the BrowseList fragment to update the screen.
     * @param browseListItemPosition : position of the browse list item
     * @param browseListItem : browse list item
     */
    default void onClickBrowseList(int browseListItemPosition, BrowseListItem browseListItem) {
        TraceLog.log(MediaConstants.TAG, "Default method invoked");
    }

    /**
     * @brief Method to handle browse list function get the scroll position.
     *        it will be informed to the BrowseList fragment to update the positon.
     * @param browseListItemScrollPosition : Name of the browse list item
     */
    default void getScrollPosition(int browseListItemScrollPosition) {
        TraceLog.log(MediaConstants.TAG, "Default method invoked");
    }

    /**
     * @brief Method to get the status of current playing list
     * @return boolean : current playing list status
     */
    default boolean isCurrentPlayingList() {
        TraceLog.log(MediaConstants.TAG, "Default method invoked");
        return MediaConstants.CONST_FALSE;
    }

    /**
     * @brief Method to handle clear search result action from the
     * {@link com.mitsubishielectric.ahu.app.media.presentation.view.adapters.BrowseListAdapter}.
     */
    default void clearSearch() {
        TraceLog.log(MediaConstants.TAG, "Default method invoked");
    }

}
