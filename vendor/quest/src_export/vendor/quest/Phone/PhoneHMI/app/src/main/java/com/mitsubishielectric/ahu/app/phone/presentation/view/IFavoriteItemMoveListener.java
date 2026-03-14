/**
 * @file        IFavoriteItemMoveListener.java
 * @brief       Interface class used to communicate FavoriteItemMoveCallBack and ContactListAdapter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */


package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapter;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

/**
 * @breif Interface class used to communicate FavoriteItemMoveCallBack and ContactListAdapter.
 */
public interface IFavoriteItemMoveListener {

    /**
     * @breif Method used to update the favorite list when drop takes places
     * @param fromPosition : position where drag is started.
     * @param toPosition : position where drop is taken place.
     * @param viewHolder : view holder which is dragged.
     * @param favoriteContactData :FavoriteContactData of drag object.
     */
    void onFavoriteItemMoved(int fromPosition, int toPosition,
                             ContactListAdapter.ContactListViewHolder viewHolder,
                             FavoriteContactData favoriteContactData);

    /**
     * @breif Method used to update the positions when adjacent items are moved.
     * @param fromPosition : previous drag position of the view.
     * @param toPosition : current drag position of the view.
     */
    void onViewHolderMoved(int fromPosition, int toPosition);

    /**
     * @breif Method used to update the view when user clicks on it.
     * @param viewHolder : view where user is clicked.
     */
    void onViewHolderSelected(ContactListAdapter.ContactListViewHolder viewHolder);
}
