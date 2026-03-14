/**
 * @file        IRecentsPresenter.java
 * @brief       Interface presenter class for Recents.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.os.Bundle;

import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactInfoFragment.IRecentListViewListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentWidgetStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentsView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;

import java.util.HashMap;
import java.util.List;

/**
 * @brief Interface used for the communication between RecentsPresenter and RecentsFragment.
 */
public interface IRecentsPresenter {

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Method used for getting the connection status of the device.
     * @return int : Returns the connection status of the device.
     */
    int getConnectionStatus();

    /**
     * @brief Method used for getting the recents list count.
     * @param deviceId : Device address.
     * @return int : Returns the recent list count.
     */
    int getRecentsListCount(String deviceId);

    /**
     * @brief Method used for getting the recents list count.
     * @param deviceId : Device address.
     * @return int : Returns the recent list count.
     */
    int getRecentsListCountAfterPhoneChanged(String deviceId);

    /**
     * @brief This method is to add the view.
     * @param recentsView : View class reference
     */
    void addView(IRecentsView recentsView);

    /**
     * @brief This method is to remove the view.
     * @param recentsView : View class object to be removed.
     */
    void removeView(IRecentsView recentsView);

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    int getMarketArea();

    /**
     * @brief This method is used for loading fragment based on download data item click.
     * @param deviceId : Device address.
     */
    void onDownloadDataItemClick(String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentMissedCallData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentIncomingCallData(int index, String deviceId);

    /**
     * @brief Method used for fetching the single recent entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return RecentData : Instance of RecentData.
     */
    RecentData getRecentOutGoingCallData(int index, String deviceId);

    /**
     * @brief Method used for update Recent contact data.
     * @param favoriteContactData : favorite contact data.
     * @param deviceId : Device address.
     * @param isFavorite : True if is favorite else false.
     */
    void updateRecentData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite);

    /**
     * @brief Method used for setting the single recent data detail based on index.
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
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite for
     *         the given device else False
     */
    boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId);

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
     * @brief Method used to get the lastviewed screen id.
     * @return int : return lastviewed screen id.
     */
    int getLastViewedScreen();

    /**
     * @brief Method used to set the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    void setLastViewedScreen(int lastViewedScreenId);

    /**
     * @breif Method used to load Contact info fragment.
     * @param screenId : id of the corresponding screen
     * @param bundle : bundle to store the contact details.
     */
    void changeScreen(int screenId, Bundle bundle);

    /**
     *@brief Method used for exit to Recents Screen.
     * @param position : index
     * @param deviceId : device Id of the device in the contact info screen.
     */
    void exitContactInfoScreen(int position, String deviceId);

    /**
     * @brief This method will be invoked when active phone change is changed
     *        during call.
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
     * @brief Overridden function used to add recent list listener.
     * @param listener : listener of IContactListViewListener
     */
    void addRecentListViewListener(IRecentListViewListener listener);

    /**
     * @brief Overridden function used to remove recent list listener.
     */
    void removeRecentListViewListener();

    /**
     * @brief Overridden function used to set the display status of recent list.
     * @param status : display status of device list.
     */
    void setRecentListFragmentDisplayStatus(boolean status);

    /**
     * @brief Overridden function used to set the display status of recent list.
     * @param type : display type of call list.
     */
    void setRecentListType(int type);

    /**
     * @brief Overridden function used to get Recent call list type.
     */
    int getRecentListType();

    /**
     * @brief Overriden function used to get active phone connection status
     * @param deviceId : Active device id
     * @return int : Connection status
     */
    int getActivePhoneConnectionStatus(String deviceId);

    /**
     * @brief Function used to add listener of RecentsView in widgets.
     * @param recentWidgetStatusListener : listener of IRecentWidgetStatusListener
     */
    void addWidgetRecentsViewListener(IRecentWidgetStatusListener recentWidgetStatusListener);

    /**
     * @brief Function used to remove listener of RecentsView in widgets.
     * @param recentWidgetStatusListener : listener of IRecentWidgetStatusListener
     */
    void removeWidgetRecentsListener(IRecentWidgetStatusListener recentWidgetStatusListener);

    /**
     * @brief Method used for checking whether the recents are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if recents are already downloaded
     */
    boolean getRecentsDataDownloadStatus(String deviceId);

    /**
     * @brief Overridden function used to get ZeroRecent list map
     * @return HashMap zero recent list
     */
    HashMap<String, Boolean> getZeroListMap();
}
