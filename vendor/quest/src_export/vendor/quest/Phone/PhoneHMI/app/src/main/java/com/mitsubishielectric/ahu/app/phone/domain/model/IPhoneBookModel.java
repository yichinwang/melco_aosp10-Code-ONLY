/**
 * @file        IPhoneBookModel.java
 * @brief       Interface class for PhoneBook model.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.os.Bundle;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief   This Interface class is used for the communication between PhoneBookPresenter
 *          and PhoneBookModel class.
 */
public interface IPhoneBookModel {

    /**
     * @brief Method used to set status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *        presenter.
     */
    void setStatusChangeListener(IStatusChange listener);

    /**
     * @param deviceId : Model interface reference to update status changes from model to
     *                 presenter.
     * @brief Method used to set active phone change listener object.
     */
    void onActivePhoneChangeInDisconnection(String deviceId);

    /**
     * @brief Method used to set personal account status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *        presenter.
     */
    void setPersonalActStatusChangeListener(IPersonalActStatusChange listener);

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief This method is used for fetching the connection status of active device.
     * @param deviceId : Represents the device id.
     * @return int : Return the connection status of requested profile.
     */
    int getPbapProfileConnectionStatus(String deviceId);

    /**
     * @brief This method is used for getting the contact list count.
     * @param deviceId : Device address.
     * @return int : Return contact list count.
     */
    int getContactsListCount(String deviceId);

    /**
     * @brief This method is used for getting the contact list count from contacts map.
     * @param deviceId : Device address.
     * @return int : Return contact list count.
     */
    int getContactsListHashMapCount(String deviceId);

    /**
     * @brief Method used for fetching the contact entry position in the main list based on contactId.
     * @param deviceId : Represent the device address.
     * @param contactId : Represent the id of the contact.
     * @return int : Contact entry position.
     */
    int getContactEntryPositionFromContactId(String deviceId, int contactId);

    /**
     * @brief Method used for fetching the single contact entry detail based on index.
     * @param index : Index of the contact list item.
     * @param deviceId : Device address.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getContactEntry(int index, String deviceId);

    /**
     * @brief Method used for fetching the conatct position on ABC jump 123 key press
     * @param deviceId : Device address.
     * @param countryCode : country code.
     * @return int : first digit position in list.
     */
    int getItemPositionForAbcJump123Key(String deviceId, int countryCode);

    /**
     * @brief Method used for setting the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @param contactEntry : Instance of ContactEntry.
     * @param deviceId : Device address.
     */
    void setContactData(int index, ContactEntry contactEntry, String deviceId);

    /**
     * @brief method to set shortcust list
     * @param deviceId : active device id
     */
    void setShortcutContactList(String deviceId);

    /**
     * @brief Method to get shortcust list.
     * @return List < FavoriteContactData > : shortcut contact list
     */
    List<FavoriteContactData> getShortcutContactList();

    /**
     * @brief Method used for requesting PBAP connection status change.
     * @param deviceId : Device address.
     */
    void requestPbapConnectionChange(String deviceId);

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    int getMarketArea();

    /**
     * @brief Method used for checking whether the contact is already
     *        marked favorite for the device.
     * @param  groupPosition : Position of contact.
     * @param childPosition : Position of the contact Number.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite
     *         for the given device else False
     */
    boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId);

    /**
     * @brief Method to fetch all favorite contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @param profileId : User profile id on the connected phone.
     * @return  List&lt;FavoriteContactData&gt; : List of favorite contacts.
     */
    List<FavoriteContactData> getFavoriteContacts(String deviceId, String profileId);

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
     * @breif Method used to update DB  when favorite list is changed.
     * @param newPosition : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    void changeFavoriteContactListPosition(int  newPosition, FavoriteContactData favoriteContactData);

    /**
     * @brief Method used for searching the contacts from contacts list.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the search type. 0 for keypad and 1 for keyboard search.
     */
    void requestSearch(String deviceId, String searchText, int searchType);

    /**
     * @brief Method used for getting contact data using phone number
     * @param deviceId : Represents the device id.
     * @param number : Represents the search text.
     * @return ContactEntry : Returns the contact entry details.
     */
    ContactEntry getContactEntryFromNumber(String deviceId, String number);

    /**
     * @brief Method used for getting contact entry using phone number directly from database
     * @param deviceId : Represents the device id.
     * @param number : Represents the search text.
     * @return ContactEntry : Returns the contact entry details.
     */
    ContactEntry getContactEntryForShortcut(String deviceId, String number);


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
     * @brief Method used for update single contact entry detail.
     * @param favoriteContactData : hashcode of the contact.
     * @param deviceId : Device address.
     * @param isFavorite : Represents the favorite status.
     */
    void updatePhoneBookData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite);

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
     * @brief Method used for getting the search result count.
     */
    int getSearchResultCount();

    /**
     * @brief Method used for fetching the single search entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getSearchData(int index);

    /**
     * @Breif Method to get set bundle details  of contact info fragment.
     * @param bundle : data of contact details.
     */
    void setContactInfoBundle(Bundle bundle);

    /**
     * @breif Method to get Contact Info details.
     * @return Bundle : return contact details.
     */
    Bundle getContactInfoBundle();

    /**
     * @brief Method used for setting keypad title text.
     * @param text : Represents the keypad title text.
     */
    void setKeypadTitleText(String text);

    /**
     * @brief Method used for getting keypad title text.
     * @return String : Returns the keypad title text.
     */
    String getKeypadTitleText();

    /**
     * @brief Method used for setting keypad number.
     * @param number : Represents the keypad number.
     */
    void setKeypadNumber(String number);

    /**
     * @brief Method used for getting keypad number.
     * @return String : Returns the keypad number.
     */
    String getKeypadNumber();

    /**
     * @brief Method used for getting the contact list count from provider.
     * @param deviceId : Device address.
     */
    int getContactsCountFromProvider(String deviceId);

    /**
     * @brief Method to get emergency numbers.
     * @return  List&lt;String&gt; : emergency number list.
     */
    List<String> getEmergencyNumbers();

    /**
     * This method is used to show popup for editing emergency and towing number.
     * @param context : instance of context.
     * @param callType : calltype is emergency/tow.
     * @param deviceId : represents the device id.
     */
    void showEditTowEmergencyPopup(Context context, int callType, String deviceId);

    /**
     * @brief This method is used to show reset to default popup for emergency/tow numbers.
     * @param context : instance of context.
     * @param callType : call type is emergency/tow.
     * @param deviceId : represents the device id.
     */
    void showResetToDefaultPopup(Context context, int callType, String deviceId);

    /**
     * @brief This method is used to show dialpad popup for emergency/tow numbers.
     * @param context : instance of context.
     * @param callType : call type is emergency/tow.
     * @param deviceId : represents the device id.
     */
    void showDialPadPopup(Context context, int callType, String deviceId);

    /**
     * @brief function is used reset emergency/tow number.
     * @param callType : emergency/tow.
     */
    void resetEmergencyNumber(int callType);

    /**
     * @brief function is used update emergency/tow number.
     * @param callType : callType emergency/tow.
     * @param number : emergency/tow number.
     */
    void updateEmergencyTowNumber(int callType, String number);

    /**
     * @brief Method to get shortcut data.
     * @param shortcutId : Id of shortcut.
     * @return FavoriteContactData : Shortcut data.
     */
    FavoriteContactData getShortcut(String shortcutId);

    /**
     * @brief Method to remove shortcut.
     * @param shortcutId : Id of shortcut to be deleted.
     */
    void removeShortcut(String shortcutId);

    /**
     * @brief Method used to show end call popup.
     * @param context : Instance of Context.
     * @param calldata : Instance of call data
     * @param phoneNumber : phone number.
     * @param deviceId : device id.
     */
    void showCallEndPopup(Context context, CallData calldata, String phoneNumber, String deviceId);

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
     * @brief Method used for checking whether the contacts are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contacts are already downloaded
     */
    boolean getPhoneDataDownloadStatus(String deviceId);

    /**
     * @brief Method to get next available characters of contact names based on the search text
     * @param deviceId : Device address of connected device
     * @param searchText : The search text
     * @return char[] : an array of characters
     */
    char[] requestNextAvailableKeys(String deviceId, String searchText);

    /**
     * @breif Method to get contact position.
     * @param deviceId : Device id of the contact.
     * @param contactId : Contact id of the contact.
     * @return int : Index of the contact.
     */
    int getContactPosition(String deviceId, int contactId);

    /**
     * @brief Method to fetch all shortcut contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @return  List&lt;FavoriteContactData&gt; : List of shortcut contacts.
     */
    List<FavoriteContactData> getShortcutContacts(String deviceId);


    /**
     * @brief Method used for update Phonebook contact data with shortcut flag.
     * @param favoriteContactData : favoriteContactData.
     * @param deviceId : Device address.
     * @param isShortcut : True if is favorite else false.
     */
    void updateShortcutFlag(FavoriteContactData favoriteContactData, String deviceId, boolean isShortcut);

    /**
     * @brief Method used to show favorite confirmation popup.
     * @param context :  Instance of context
     * @param isFavorite : True if is favorite else false
     * @param favoriteContactData : Instance of FavoriteContactData
     */
    void showFavoriteConfirmationPopup(Context context, boolean isFavorite, FavoriteContactData favoriteContactData);

    /**
     * @brief Method used to set missed call alert and dnd status change listener object.
     * @param listener : Model interface reference to update status changes from model to presenter.
     */
    void setMissedCallAlertAndDndListener(IMissedCallAndDndAlertChange listener);

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    List<AbcSectionIndex> getAbcSectionIndex(String deviceId);

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f String}: List of characters
     */
    List<String> getAbcKeyboardCharList(String deviceId);

    /**
     * @brief Function used to check cached contact availability
     * @param accountName : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    boolean checkCachedContactAvailability(String accountName);

    /**
     * @brief Method to get country code
     * @return int : Country code will be returned.
     */
    int getCountryCode();

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    boolean getDbDecryptionStatus();

    /**
     * @brief Method used to remove all shortcuts from db.
     */
    void removeAllShortcuts();

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @param deviceId : Represents device id of corresponding shortcut
     * @param contactId : Represents contact id of corresponding shortcut
     * @return boolean : return true if specific contact is available
     */
    boolean isValidShortcut(String deviceId, int contactId);

    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutIdsForRecreation : represents shortcut ids from db insertion
     */
    void addShortcuts(ArrayList<FavoriteContactData> shortcutIdsForRecreation);

    /**
     * @brief This interface is used for handling the status change events.
     */
    interface IStatusChange {

        /**
         * @brief This method will be invoked when HFP connection status change is received
         *        from Device manager service.
         * @param deviceId : Device address.
         * @param hfpStatus : HFP status.
         */
        void onHfpConnectionStatusChanged(String deviceId, int hfpStatus);

        /**
         * @brief This method is used for handling the device data status change event from service.
         * @param deviceData : Instance of DeviceData.
         */
        void onPbapStateChanged(DeviceData deviceData);

        /**
         * @brief This method is used for handling the contacts status change events.
         * @param deviceId : Represents the device id.
         * @param contactListSize : Size of the ContactsList.
         */
        void notifyContactsListChanged(String deviceId, int contactListSize);

        /**
         * @brief This method is used for handling the contacts download complete event.
         * @param deviceId : Represents the device id.
         * @param contactListSize : Size of the ContactsList.
         */
        void notifyContactsListDownloadComplete(String deviceId, int contactListSize);

        /**
         * @brief This method will be invoked when active phone change is received from service.
         * @param deviceId : Device address.
         */
        void onActivePhoneChanged(String deviceId);

        /**
         * @brief This method is used for handling the change in favorite contacts from service.
         * @param favoritesList : List of Favorite contacts.
         * @param deviceId : Device id of the connected phone.
         */
        void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData> favoritesList);

        /**
         * @brief Method used for notifying the keypad search result.
         * @param searchDisplayName : Represents the search result text.
         * @param searchResultNumber : Represents the search result number.
         * @param searchText : Represents the search text.
         * @param searchResultCount : Represents the search result count.
         */
        void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                      String searchText, int searchResultCount);

        /**
         * @brief This method will be invoked when active phone change is received
         *        during call is ongoing.
         * @param deviceId : Device address.
         */
        void notifyActivePhoneChangedOnCall(String deviceId);

        /**
         * @brief Method used for notifying the keyboard search result.
         * @param searchResultCount : Represents the search result count.
         * @param searchText : Represents the search text.
         */
        void notifyKeyboardSearchResult(int searchResultCount, String searchText);

        /**
         * @brief Method used for notifying download state change.
         * @param deviceId : Represents the device id.
         * @param downloadState : Represents the download state.
         */
        void notifyDownloadStateChanged(String deviceId, int downloadState);

        /**
         * @brief Method used for notifying emergency number change.
         * @param emergencyNumbers : List of emergency/tow numbers.
         */
        void notifyEmergencyNumberChanged(List<String> emergencyNumbers);

        /**
         * @brief Method used for notifying market type changed.
         * @param marketType : market type.
         */
        void notifyMarketTypeChanged(int marketType);


        /**
         * @brief Method to clear favourite list when phonebook data is deleted in device settings.
         * @param deviceId : Represents the device id.
         */
        void clearFavouriteList(String deviceId);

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
     * @brief Method to set the search close button click status.
     * @param status : search close button click status.
     */
    void setIsAlreadyClicked(boolean status);

    /**
     * @brief Method to get the search close button click status.
     * @return boolean : search close button click status.
     */
    boolean isAlreadyClicked();

    /**
     * @brief Method to set the abc jump click status.
     * @param status : abc button click status.
     */
    void setAbcJumpClickStatus(boolean status);

    /**
     * @brief Method to get the abc jump click status.
     * @return boolean : abc button click status.
     */
    boolean isAbcJumpClicked();

    /**
     * @brief This function is used to set search text.
     * @param searchText : search text.
     */
    void setSearchText(String searchText);

    /**
     * @brief This method is used to get search text.
     * @return string : search text.
     */
    String getSearchText();

    /**
     * @brief Represents the hashmap for download state..
     */
    HashMap<String, Integer> getDownloadStateMap();

    /**
     * @brief This method is used to get TBM connection status.
     * @return int : returns integer value  0 : Absent | 1: Present.
     */
    int getTbmConnectionStatus();

    /**
     * @brief Method used to get download status for the device
     * @param deviceId : deviceId
     * @return int : download state
     */
    int getDownloadState(String deviceId);

    /**
     * @brief Method to get cp favorite list
     * @return List&lt;FavoriteContactData &gt : Carplay favorite list
     */
    List<FavoriteContactData> getCpFavoriteList();

    /**
     * @brief Method to get cp recent list
     * @return List&lt;RecentData &gt : Carplay recent list
     */
    List<RecentData> getCpRecentList();

    /**
     * @brief Method to start cp widget call
     * @param type :0/1 to represent call from favorite/recent
     * @param row : item position
     */
    void startCpPhoneCallFromWidget(int type, int row);

    /**
     * @brief Method to notify contact sharing denial
     * @param activeDeviceId : Active Device Id
     */
    void notifyContactAccessDenied(String activeDeviceId);

    /**
     * @brief Method to set cp data change listener
     * @param listener : listener
     */
    void setCpWidgetDataChangedListener(ICpWidgetDataChanged listener);

    /**
     * @brief Method to set HK back listener
     * @param listener : listener
     */
    void setBackPressListener(IBackPressListener listener);

    /**
     * @brief This interface is used for handling cp widget data changes.
     */
    interface ICpWidgetDataChanged {

        /**
         * @brief This method invoked when recent list change received from Phone service.
         */
        void notifyCpRecentListChanged();

        /**
         * @brief This method invoked when favorite list change received from Phone service.
         */
        void notifyCpFavoriteListChanged();
    }

    /**
     * @brief This interface is used for handling Hard key back press.
     */
    interface IBackPressListener {

        /**
         * @brief This method invoked when Back key press change received from Phone service.
         */
        void onBackPressed();

    }

    /**
     * @brief Method to clear favourite list when phonebook data is deleted in device settings.
     * @param deviceId : Represents the device id.
     */
    void clearFavouriteList(String deviceId);

    /**
     * @brief Method to get the default emergency number.
     * @return String : return the default emergency number.
     */
    String getDefaultEmergencyNumber();

    /**
     * @brief Method to subscribe back hard key.
     */
    void subscribeBackButtonHk();

    /**
     * @brief Method to un-subscribe back hard key.
     */
    void unSubscribeBackButtonHk();

    /**
     * @brief Method to get the default towing assistance number from service.
     * @return String : return the default towing assistance number.
     */
    String getDefaultTowingAssistanceNumber();
}
