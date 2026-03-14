/**
 * @file      IPhoneBookPresenter.java
 * @brief     Interface presenter class for phoneBook.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactInfoFragment.IContactListViewListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IBackPressView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICpWidgetView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IMarketTypeChangeListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneBookView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DeviceSettingsListAdapter;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * @brief Interface used for the communication between presenter and views
 *
 */
public interface IPhoneBookPresenter {

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Method used for getting the connection status.
     * @param deviceId Represents the device id.
     */
    int getPbapProfileConnectionStatus(String deviceId);

    /**
     * @brief Method used for getting the favorite contacts list.
     * @param deviceId : Device id of the connected phone.
     * @param profileId : User profile id on the connected phone.
     * @return List&lt;FavoriteContactData&gt; : List of favorite contacts.
     */
    List<FavoriteContactData> getFavoriteContactsList(String deviceId, String profileId);

    /**
     * @brief Method used for getting the contact list count.
     * @param deviceId : Device address.
     */
    int getContactsListCount(String deviceId);

    /**
     * @brief This method is used for getting the contact list count
     *        from contacts map.
     * @param deviceId : Device address.
     * @return int : Return contact list count.
     */
    int getContactsListHashMapCount(String deviceId);

    /**
     * @brief This method is to add the view.
     * @param phoneBookView : View class reference
     */
    void addView(IPhoneBookView phoneBookView);

    /**
     * @brief This method is to remove the view.
     * @param phoneBookView : View class object to be removed
     */
    void removeView(IPhoneBookView phoneBookView);

    /**
     * @brief This method is used for loading fragment based on download data item click.
     * @param context : Context of using class.
     * @param deviceId : Device address.
     */
    void onDownloadDataItemClick(Context context, String deviceId);

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    int getMarketArea();

    /**
     * @brief Method used for fetching the single contact entry detail based on index.
     * @param index : Index of the list item.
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
    void setContactEntry(int index, ContactEntry contactEntry, String deviceId);

    /**
     * @brief Method used for searching the contacts from contacts list.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the search type. 0 for keypad and 1 for keyboard search.
     */
    void requestSearch(String deviceId, String searchText, int searchType);

    /**
     * @brief Method used for getting contact entry using phone number
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getContactEntryFromNumber(String deviceId, String number);

    /**
     * @brief Method used for getting contact entry using phone number directly from database
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getContactEntryForShortcut(String deviceId, String number);

    /**
     * @brief Method used for checking whether the contact is already
     *        marked favorite for the device.
     * @param groupPosition : Position of contact.
     * @param childPosition : Position of the contact Number.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite
     *                   for the given device else False
     */
    boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId);

    /**
     * @brief Method used for checking whether the contacts are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contacts are already downloaded
     */
    boolean getPhoneDataDownloadStatus(String deviceId);

    /**
     * @brief Method used for update Phonebook contact data.
     * @param favoriteContactData : hashcode of the contact.
     * @param deviceId : Device address.
     * @param isFavorite : True if is favorite else false.
     */
    void updatePhoneBookData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite);

    /**
     * @brief Method used for update Phonebook contact data with shortcut flag.
     * @param favoriteContactData : favoriteContactData.
     * @param deviceId : Device address.
     * @param isShortcut : True if is favorite else false.
     */
    void updateShortcutFlag(FavoriteContactData favoriteContactData, String deviceId, boolean isShortcut);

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
     * @breif Method used to load Contact info fragment.
     * @param screenId : id of the corresponding screen
     * @param bundle : bundle to store the contact details.
     */
    void changeScreen(int screenId, Bundle bundle);

    /**
     *@brief Method used for exit to PhoneBook Screen.
     * @param position : position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    void exitContactInfoScreen(int position, String deviceId);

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
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    void setActivePhoneOnCall(String deviceId);

    /**
     * @brief Method to change active phone when missed call notification is clicked
     * @param deviceId :  represents the device id.
     */
    void setActivePhoneOnMissedCall(String deviceId);

    /**
     * @brief Method used for getting the search result count.
     */
    int getSearchResultCount();

    /**
     * @brief Method used for loading search result screen.
     */
    void loadSearchInProgress();

    /**
     * @brief Method used for fetching the single search entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getSearchData(int index);

    /**
     * @brief Method used to handle the search result item click.
     * @param listPosition : Represents the list position.
     */
    void onSearchResultItemClicked(int listPosition);

    /**
     * @brief Method to get set bundle details  of contact info fragment.
     * @param bundle : data of contact details.
     */
    void setContactInfoBundle(Bundle bundle);

    /**
     * @brief Method to get contact info  details
     * @return Bundle : data of the contact.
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
     * @brief method is used to show edit tow/emergency numbers
     * @param context : instance of context.
     * @param callType : calltype is emergency/tow.
     * @param deviceId : represents the device id.
     */
    void showEditTowEmergencyPopup(Context context, int callType, String deviceId);

    /***
     * @brief This function is used to reset to default popup for emergency/tow number.
     * @param context : instance of context.
     * @param mCallType : calltype is emergency/tow.
     * @param deviceId : represents the device id.
     */
    void showResetToDefaultPopup(Context context, int mCallType, String deviceId);

    /**
     * @brief This method is used to show dialpad for editing emergency/tow numbers
     * @param context : instance of context.
     * @param mCallType : calltype is emergency/tow.
     * @param deviceId : represents the device id.
     */
    void showDialPadPopup(Context context, int mCallType, String deviceId);

    /**
     * @brief Function is used to reset emergency/tow number.
     * @param callType : calltype emergency/tow.
     */
    void resetEmergencyNumber(int callType);

    /**
     * @brief :Function is used to update emergency/tow number.
     * @param callType : calltype emergency/tow.
     * @param number : emergency/tow number.
     */
    void updateEmergencyTowNumber(int callType, String number);

    /**
     * @brief This method is used for show popup For maximum favorite limit reached.
     * @param context : Instance of Contact info.
     */
    void showPopupForFavoriteLimit(Context context);

    /**
     * @brief Method used for requesting PBAP connection status change.
     * @param deviceId : Device address.
     */
    void requestPbapConnectionChange(String deviceId);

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
     * @breif Method to get contact position.
     * @param deviceId : Device id of the contact.
     * @param contactId : Contact id of the contact.
     * @return int : Index of the contact.
     */
    int getContactPosition(String deviceId, int contactId);


    /**
     * @brief Method to get next available characters of contact names based on the search text
     * @param deviceId : Device address of connected device
     * @param searchText : The search text
     * @return char[] : an array of characters
     */
    char[] requestNextAvailableKeys(String deviceId, String searchText);

    /**
     * @brief Method to fetch all shortcut contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @return  List&lt;FavoriteContactData&gt; : List of shortcut contacts.
     */
    List<FavoriteContactData> getShortcutContacts(String deviceId);

    /*
     * @brief Method used to show favorite confirmation popup.
     * @param context :  Instance of context
     * @param isFavorite : True if is favorite else false
     * @param favoriteContactData : Instance of FavoriteContactData
     */
    void showFavoriteConfirmationPopup(Context context, boolean isFavorite, FavoriteContactData favoriteContactData);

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
    List<String> getAbcCharactersList(String deviceId);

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
     * @brief This method is to add the connection listener.
     * @param connectionListener : View class reference
     */
    void addConnectionListener(IConnectionStatusListener connectionListener);

    /**
     * @brief This method is to remove the connection listener.
     * @param connectionListener : View class object to be removed
     */
    void removeConnectionListener(IConnectionStatusListener connectionListener);

    /**
     * @brief Overridden function used to add contact list listener.
     * @param listener : listener of IContactListViewListener
     */
    void addContactListViewListener(IContactListViewListener listener);

    /**
     * @brief Overridden function used to remove contact list view listener.
     */
    void removeContactListViewListener();

    /**
     * @brief Overridden function used to set the display status of contact list.
     * @param status : display status of device list.
     */
    void setContactListFragmentDisplayStatus(boolean status);

    /**
     * @brief Function used to check cached contact availability
     * @param accountName : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    boolean checkCachedContactAvailability(String accountName);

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
     * @brief Method used for fetching the contact entry position in the main list based on contactId.
     * @param deviceId : Represent the Device address.
     * @param contactId : Represent the id of contact.
     * @return int : Contact entry position.
     */
    int getContactEntryPositionFromContactId(String deviceId, int contactId);

    /**
     * @brief Overridden function to get phonebook download state.
     */
    HashMap<String, Integer> getDownloadStateMap();

    /**
     * @brief Overridden function used to check Phonebook download state.
     * @param listener : listener of DownloadStateChangeListener
     */
    void setDownloadStateListener(DeviceSettingsListAdapter.DownloadStateChangeListener listener);

    /**
     * @brief Overridden function used to remove Phonebook download state.
     * @param listener : listener of DownloadStateChangeListener
     */
    void removeDownloadStateListener(DeviceSettingsListAdapter.DownloadStateChangeListener listener);

    /**
     * @brief This method is used to get TBM connection status.
     * @return int : returns integer value  0 : Absent | 1: Present.
     */
    int getTbmConnectionStatus();

    /**
     * @brief Method to get country code
     * @return int : Country code will be returned.
     */
    int getCountryCode();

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
     * @brief Method to add cp widget listener
     * @param listener : listener
     */
    void addCpWidgetListener(ICpWidgetView listener);

    /**
     * @brief Method to add Back button listener
     * @param listener : listener
     */
    void addBackPressListener(IBackPressView listener);

    /**
     * @brief Method to remove Back button listener
     * @param listener : listener
     */
    void removeBackPressListener(IBackPressView listener);

    /**
     * @brief Method to remove cp widget listener
     * @param listener : listener
     */
    void removeCpWidgetListener(ICpWidgetView listener);

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    boolean getDbDecryptionStatus();

    /**
     * @brief Method to clear favourite list in favourite list fragment
     * @param deviceId : device id of the device
     */
    void clearFavouriteList(String deviceId);

    /**
     * @brief method to set shortcust list
     * @param deviceId : active device id
     */
    void setShortcutContactList(String deviceId);

    /**
     * @brief Method to get shortcust list.
     * @return List : FavoriteContactData> shortcut list
     */
    List<FavoriteContactData> getShortcutContactList();

    /**
     * @brief Method to set the changed emergency number.
     * @param  emergencyNumber : updated emergency number.
     */
    void setUpdatedEmergencyNumber(String emergencyNumber);

    /**
     * @brief Method to get the changed emergency number
     * @return String : return the updated emergency number.
     */
    String getUpdatedEmergencyNumber();

    /**
     * @brief Method to get the default emergency number from service.
     * @return String : return the default emergency number.
     */
    String getDefaultEmergencyNumber();

    /**
     * @brief Method to add IMarketTypeChangeListener.
     * @param listener : IMarketTypeChangeListener class object reference for sending updation.
     */
    void addMarketTypeChangeListener(IMarketTypeChangeListener listener);

    /**
     * @brief This method is to remove the IMarketTypeChangeListener.
     * @param listener : IMarketTypeChangeListener class object to be removed
     */
    void removeMarketTypeChangeListener(IMarketTypeChangeListener listener);

    /**
     * @brief Method used to remove all shortcuts from db.
     */
    void removeAllShortcuts();

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @return boolean : return true if specific contact is available
     */
    boolean isValidShortcut(String deviceId, int contactId);

    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutIdsForRecreation : represents shortcut ids from db insertion
     */
    void addShortcuts(ArrayList<FavoriteContactData> shortcutIdsForRecreation);

    /**
     * @brief Method to subscribe back hard key.
     */
    void subscribeBackButtonHk();

    /**
     * @brief Method to un-subscribe back hard key.
     */
    void unSubscribeBackButtonHk();

    /**
     * @brief Method to get the changed towing number
     * @return String : return the updated towing number.
     */
    String getUpdatedTowingNumber();

    /**
     * @brief Method to set the changed towing number.
     * @param  towingNumber : updated towing number.
     */
    void setUpdatedTowingNumber(String towingNumber);

    /**
     * @brief Method to get the default towing assistance number from service.
     * @return String : return the default towing assistance number.
     */
    String getDefaultTowingAssistanceNumber();
}
