/**
 * @file        IFavoritesChangeObserver.java
 * @brief       This interface is used for handling the favorites status change events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import java.util.ArrayList;

/**
 * @brief This interface is used for handling the favorite contacts status change events.
 */
interface IFavoritesChangeObserver extends IPhoneBaseObserver {
    /**
     * @brief  Method to update changes in favorite contacts.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactsList : List of Favorite contacts.
     */
    void onFavoritesContactsChanged(String deviceId, ArrayList<FavoriteContactData>
            favoriteContactsList);
}
