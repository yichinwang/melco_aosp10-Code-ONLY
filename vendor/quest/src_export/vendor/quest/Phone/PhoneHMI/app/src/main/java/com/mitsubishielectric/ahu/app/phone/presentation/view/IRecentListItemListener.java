/**
 * @file        IRecentListItemListener.java
 * @brief       Interface class used to communicate recent list item details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;

/**
 * @brief This is an interface class used to communicate recent list item clicks to fragment.
 */
public interface IRecentListItemListener {

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index :  Index of the list item.
     * @param deviceId :  Represent device id .
     * @return RecentsData :  Instance of RecentsData.
     */
    RecentData getRecentsData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index :  Index of the list item.
     * @param deviceId : Represent device id.
     * @return RecentsData :  Instance of RecentsData.
     */
    RecentData getRecentsMissedCallData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index :  Index of the list item.
     * @param deviceId :  Represent device id.
     * @return RecentsData :  Instance of RecentsData.
     */
    RecentData getRecentsOutGoingCallData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index :  Index of the list item.
     * @param deviceId :  Represent device id.
     * @return RecentsData :  Instance of RecentsData.
     */
    RecentData getRecentsInComingCallData(int index, String deviceId);

    /**
     * @brief Method used for getting recents list count.
     * @return int :  Returns the recent list count.
     */
    int getRecentsListCount();

    /**
     * @brief Method used to load fragment on recent item click.
     * @param index : index in the list.
     * @param deviceId : device Id of RecentData.
     */
    void onRecentItemClicked(int index, String deviceId);

    /**
     * @brief onTouch listener
     * @param position : current position.
     */
    void onTouch(int position);
}
