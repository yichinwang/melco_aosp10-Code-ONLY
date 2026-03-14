/**
 * @file        IRecentWidgetStatusListener.java
 * @brief       Interface class used to communicate from RecentsPresenter
 *              and PhoneRecentsWidgetFragment
 * @copyright   COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Fathimath Adila
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface used for the communication from RecentsPresenter and PhoneRecentsWidgetFragment
 */
public interface IRecentWidgetStatusListener {

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    void notifyRecentsListChanged(String deviceId, int recentListSize);

    /**
     * @brief This method is used for handling the recents status change events when zero recents is found.
     * @param deviceId : Represents the device id
     */
    void notifyZeroRecentList(String deviceId);

}