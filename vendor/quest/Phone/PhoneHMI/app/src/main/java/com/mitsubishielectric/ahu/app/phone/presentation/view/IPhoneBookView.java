/**
 * @file        IPhoneBookView.java
 * @brief       Interface class between PhoneBookFragment and PhonebookPresenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import java.util.List;

/**
 * @brief Interface used for the communication from PhonebookPresenter and PhoneBookFragment.
 */
public interface IPhoneBookView {
    /**
     * @brief Method used for notifying device data status change from PhoneBookPresenter to
     *        PhoneBookView.
     * @param deviceData : Instance of DeviceData.
     */
    void onPbapStateChanged(DeviceData deviceData);

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    void notifyContactsListChanged(String deviceId, int contactListSize);

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    void notifyContactsListDownloadComplete(String deviceId, int contactListSize);

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    void onActivePhoneChanged(String deviceId);

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData>
            favoriteContactDataList);

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                  String searchText, int searchResultCount);

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    void changeScreen(int screenId, Bundle bundle);


    /**
     *@brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    void exitContactInfoScreen(int position, String deviceId);

    /**
     * @brief Method used for loading search in progress screen.
     */
    void loadSearchInProgress();

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    void notifyKeyboardSearchResult(int searchResultCount, String searchText);

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    void onSearchResultItemClicked(int listPosition);

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    void notifyDownloadStateChanged(String deviceId, int downloadState);

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    void onPersonalAccountStatusChanged(int updateStatus);

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    void notifyEmergencyNumberChanged(List<String> emergencyNumbers);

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

    /**
     * @brief Method to clear favourite list when phonebook data is deleted in device settings.
     * @param deviceId : Represents the device id.
     */
    default void clearFavouriteList(String deviceId) { }

}
