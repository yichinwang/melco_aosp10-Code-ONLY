/**
 * @file        IFavoriteItemMoveListener.java
 * @brief       Interface class used to communicate FavoriteItemMoveCallBack and ContactListAdapterPortrait.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Saji S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapterPortrait;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

/**
 * @breif Interface class used to communicate FavoriteItemMoveCallBack and ContactListAdapterPortrait.
 */
public interface IFavoriteItemMoveListenerPortrait {

    /**
     * @breif Method used to update the favorite list when drop takes places
     * @param fromPosition : Position where drag is started.
     * @param toPosition : Position where drop is taken place.
     * @param contactListViewHolderPortrait : View holder which is dragged.
     * @param favoriteContactData :FavoriteContactData of drag object.
     */
    void onFavoriteItemMoved(int fromPosition, int toPosition,
                             ContactListAdapterPortrait.ContactListViewHolder
                                     contactListViewHolderPortrait,
                             FavoriteContactData favoriteContactData);

    /**
     * @breif Method used to update the positions when adjacent items are moved.
     * @param fromPosition : Previous drag position of the view.
     * @param toPosition : Current drag position of the view.
     */
    void onViewHolderMoved(int fromPosition, int toPosition);

    /**
     * @breif Method used to update the view when user clicks on it.
     * @param contactListViewHolderPortrait : view where user is clicked.
     */
    void onViewHolderSelected(ContactListAdapterPortrait.ContactListViewHolder
                                      contactListViewHolderPortrait);

    /**
     * @breif Method used to update the view selector after position change.
     * @param contactListViewHolderPortrait : view where user is clicked.
     */
    void onViewHolderUnSelected(ContactListAdapterPortrait.ContactListViewHolder
                                        contactListViewHolderPortrait);

}
