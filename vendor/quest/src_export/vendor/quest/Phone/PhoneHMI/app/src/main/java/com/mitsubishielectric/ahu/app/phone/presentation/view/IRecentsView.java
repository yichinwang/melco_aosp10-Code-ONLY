/**
 * @file        IRecentsView.java
 * @brief       Interface class between RecentsFragment and RecentsPresenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief Interface used for the communication from RecentsPresenter and RecentsFragment
 */
public interface IRecentsView {

    /**
     * @brief Method used for notifying pbap status change from RecentsPresenter to
     *        RecentsFragment.
     * @param deviceData : Instance of DeviceData.
     */
    void onPbapStateChanged(DeviceData deviceData);

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    void notifyRecentsListChanged(String deviceId, int recentListSize);

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    void onDownloadDataItemClick();

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    void onActivePhoneChanged(String deviceId);

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    void changeScreen(int screenId, Bundle bundle);

    /**
     * @brief Method used for returning to Recents Screen.
     * @param position : index position.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    void replaceContactInfoScreen(int position, String deviceId);

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    void onPersonalAccountStatusChanged(int updateStatus);

    /**
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    void notifyZeroRecentList(String deviceId);

    /**
     * @brief Method to notify dnd status change
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    void notifyDndStatusChanged(boolean status, String  deviceId);

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    void notifyMissedCallCounterChanged(int count, String  deviceId);
}
