/**
 * @file      IRecentsModel.java
 * @brief     Interface class for Recents model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;

import java.util.List;

/**
 * @brief This Interface class is used for the communication between RecentsPresenter
 *        and RecentsModel class.
 */
public interface IRecentsModel {
    /**
     * @brief Method used to set connection status change listener object.
     * @param listener : Model interface reference to update connection status changes from model to
     *        presenter.
     */
    void setStatusChangeListener(IStatusChange listener);

    /**
     * @brief Method used to set active phone change listener object.
     * @param deviceId : Model interface reference to update status changes from model to
     *        presenter.
     */
    void onActivePhoneChangeInDisconnection(String deviceId);

    /**
     * @brief Method used to set personal account status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *        presenter.
     */
    void setPersonalActStatusChangeListener(IPersonalActStatusChange listener);

    /**
     * @brief Method used to set missed call alert and dnd status change listener object.
     * @param listener : Model interface reference to update status changes from model to presenter.
     */
    void setMissedCallAlertAndDndListener(IMissedCallAndDndAlertChange listener);


    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief This method is used for fetching the connection status from phone service.
     * @return int : Return the connection status of the device.
     */
    int getActiveDeviceConnectionStatus();

    /**
     * @brief This method is used for getting the recents list count.
     * @param deviceId : Device address.
     * @return int : Returns the recent list count.
     */
    int getRecentsListCount(String deviceId);

    /**
     * @brief This method is used for getting the recents list count.
     * @param deviceId : Device address.
     * @return int : Returns the recent list count.
     */
    int getRecentsListCountAfterPhoneChanged(String deviceId);

    /**
     * @brief Method used for fetching the single  missed recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentMissedCallData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent incoming entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentIncomingCallData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent outgoing  entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentOutgoingCallData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentData(int index, String deviceId);

    /**
     * @brief Method used for update single recent entry detail.
     * @param favoriteContactData : favorite contact data.
     * @param deviceId : Device address.
     * @param isFavorite : Represents the favorite status.
     */
    void updateRecentData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite);

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    int getMarketArea();

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    boolean addFavoriteContact(FavoriteContactData favoriteContactData);

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    void removeFavoriteContact(FavoriteContactData favoriteContactData);

    /**
     * @brief Method used for setting the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @param recentData : Instance of RecentData.
     * @param deviceId : Device address.
     */
    void setRecentData(int index, RecentData recentData, String deviceId);

    /**
     * @brief Method used for checking whether the contact is already marked
     *        favorite for the device.
     * @param groupPosition : Group position of data.
     * @param childPosition : Child position of the contact.
     * @return boolean : Return True if contact already marked Favorite for
     *         the given device else False
     */
    boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId);

    /**
     * @brief Method used to keep the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    void setLastViewedScreen(int lastViewedScreenId);

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int : return lastviewed screen id.
     */
    int getLastViewedScreen();

    /**
     * @brief This method will be invoked when active phone is changed
     *         during call.
     * @param deviceId : Device address.
     */
    void setActivePhoneOnCall(String deviceId);

    /**
     * @brief Method to set active phone when missed call notification is clicked
     * @param deviceId :  represents the device id.
     */
    void setActivePhoneOnMissedCall(String deviceId);

    /**
     * @brief Method to get emergency numbers.
     * @return  List&lt;String&gt; : emergency number list.
     */
    List<String> getEmergencyNumbers();

    /**
     * @brief Method to set current hmi screen for status display.
     * @param screenId : Current screen id.
     */
    void setCurrentHmiScreen(int screenId);

    /**
     * @brief Method to get current hmi screen for status display.
     * @return int : Current screen id.
     */
    int getCurrentHmiScreen();

    /**
     * @brief This method is used for handling the Recent device list.
     * @param type : Instance of type of call.
     */
    void setRecentListType(int type);

    /**
     * @brief Method to get recent list call type
     * @return int : Recent list call type.
     */
    int getRecentListType();

    /**
     * @brief Interface used for notifying the status change events to presenter.
     */
    interface IStatusChange {

        /**
         * @brief This method is used for handling the device status change event from service.
         * @param deviceData : Instance of DeviceData.
         */
        void onPbapStateChanged(DeviceData deviceData);

        /**
         * @brief This method is used for notifying the RecentsPresenter when recent list status
         *        change is happened.
         * @param deviceId : Represents the device id.
         */
        void notifyRecentsListChanged(String deviceId, int recentListSize);

        /**
         * @brief This method will be invoked when active phone change is received
         *        from Phone service.
         * @param deviceId : Device address.
         */
        void onActivePhoneChanged(String deviceId);

        /**
         * @brief This method will be invoked when active phone change is received
         *        during call is ongoing.
         * @param deviceId : Device address.
         */
        void notifyActivePhoneChangedOnCall(String deviceId);

        /**
         * @brief This callback is notified when recent list count is zero.
         * @param deviceId : Represents the device id.
         */
        void notifyZeroRecentList(String deviceId);

    }

    /**
     * @brief This interface is used to notify Missed call and dnd status change.
     */
    interface IMissedCallAndDndAlertChange {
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

    /**
     * @brief This interface is used for handling the profile status change events.
     */
    interface IPersonalActStatusChange {
        /**
         * @brief This method is used to trigger when user profile changes.
         * @param updateStatus : User profile changes status value.
         */
        void onPersonalAccountStatusChanged(int updateStatus);

    }

    /**
     * @bried Method to get the active phone connection status
     * @param deviceId : Active phpne device Id
     * @return int: Connection status
     */
    int getActivePhoneConnectionStatus(String deviceId);

    /**
     * @brief Method used for checking whether the recents are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if recents are already downloaded
     */
    boolean getRecentsDataDownloadStatus(String deviceId);
}
