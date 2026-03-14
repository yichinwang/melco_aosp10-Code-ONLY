/**
 * @file      PhoneBookPresenter.java
 * @brief     Presenter class for phoneBook
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IFavoriteStatusChange;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DownloadDataPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.MaxFavoriteLimitPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactInfoFragment.IContactListViewListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IBackPressView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICpWidgetView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IMarketTypeChangeListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneBookView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DeviceSettingsListAdapter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Presenter class used for the communication between PhoneBookPresenter and PhoneBookView.
 *
 */
public class PhoneBookPresenter implements IPhoneBookPresenter,
        IPhoneBookModel.IStatusChange, IFavoriteStatusChange,
        IPhoneBookModel.IPersonalActStatusChange, ExtPopupNotificationListener,
        IPhoneBookModel.IMissedCallAndDndAlertChange,
        IPhoneBookModel.ICpWidgetDataChanged, IPhoneBookModel.IBackPressListener {

    /**
     * Static instance of PhoneBookPresenter.
     */
    private static IPhoneBookPresenter sInstance = null;

    /**
     * Constants for handling log message
     */
    private static final String LOG_MSG_DEVICE_ID = "deviceId:  ";

    /**
     * repeating text in tracelog.
     */
    private static final String LOG_MSG_PHONE_BOOK_VIEW_IS_NULL = "IPhoneBookView is null";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of PhoneBookModel.
     */
    private final IPhoneBookModel mPhoneBookModel;

    /**
     * List of IPhoneBookView.
     */
    private CopyOnWriteArrayList<IPhoneBookView> mPhoneBookViewList;

    /**
     * List of IMarketTypeChangeListeners.
     */
    private List<IMarketTypeChangeListener> mMarketTypeChangeListenerList;

    /**
     * List of IConnectionStatusListener.
     */
    private CopyOnWriteArrayList<IConnectionStatusListener> mConnectionStatusListener;

    /**
     * List of ICpWidgetView.
     */
    private CopyOnWriteArrayList<ICpWidgetView> mICpWidgetView;

    /**
     * List of IBackPressView.
     */
    private CopyOnWriteArrayList<IBackPressView> mBackPressView;

    /**
     * List of Favorite contacts
     */
    private ArrayList<FavoriteContactData> mFavoriteContactsList;

    /**
     * Instance of IDeviceListViewListener.
     */
    private IContactListViewListener mContactListViewListener = null;

    /**
     * Instance of DownloadStateChangeListener.
     */
    private DeviceSettingsListAdapter.DownloadStateChangeListener mDownloadStateListener;

    /**
     * DeviceDetailsModel instance
     */
    private final IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * Variable to store the updated emergency number.
     */
    private String mUpdatedEmergencyNumber;

    /**
     * Variable to store the updated towing number.
     */
    private String mUpdatedTowingNumber;

    /**
     * @brief Constructor used to set phone book model and phone book view objects.
     */
    private PhoneBookPresenter() {
        mPhoneBookViewList = new CopyOnWriteArrayList<>();
        mConnectionStatusListener = new CopyOnWriteArrayList<>();
        mICpWidgetView = new CopyOnWriteArrayList<>();
        mBackPressView = new CopyOnWriteArrayList<>();
        mDeviceDetailsModel = DeviceDetailsModel.getInstance();
        mPhoneBookModel = PhoneBookModel.getInstance();
        setListener();
        mFavoriteContactsList = new ArrayList<>();
        mMarketTypeChangeListenerList = new ArrayList<>();
    }

    /**
     * @brief Method used to set listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mPhoneBookModel.setStatusChangeListener(this);
        mPhoneBookModel.setPersonalActStatusChangeListener(this);
        mPhoneBookModel.setMissedCallAlertAndDndListener(this);
        mPhoneBookModel.setCpWidgetDataChangedListener(this);
        mPhoneBookModel.setBackPressListener(this);
        mFavoriteContactsList = new ArrayList<>();
        mMarketTypeChangeListenerList = new ArrayList<>();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for singleton class creation.
     */
    public static synchronized IPhoneBookPresenter getInstance() {
        TraceLog.entryLog();

        if (sInstance == null) {
            sInstance = new PhoneBookPresenter();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance already exist");
        }

        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneBookModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneBookModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for fetching the connection status of PBAP profile.
     * @return int : Returns the connection status of PBAP profile.
     * @param deviceId : Represents the device id.
     */
    @Override
    public int getPbapProfileConnectionStatus(String deviceId) {
        return mPhoneBookModel.getPbapProfileConnectionStatus(deviceId);
    }

    /**
     * @brief Method used for fetching favorite contacts.
     * @return List &lt;FavoriteContactData&gt; : List of favorite contacts.
     */
    @Override
    public List<FavoriteContactData> getFavoriteContactsList(String deviceId,
                                                             String profileId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getFavoriteContacts(deviceId, profileId);
    }

    /**
     * @brief Method used for getting the contact list count.
     * @param deviceId : Device address.
     */
    @Override
    public int getContactsListCount(String deviceId) {
        return mPhoneBookModel.getContactsListCount(deviceId);
    }

    /**
     * @brief Method used for getting the contact list count from hashMap.
     * @param deviceId : Device address.
     * @return Contact count
     */
    @Override
    public int getContactsListHashMapCount(String deviceId) {
        return mPhoneBookModel.getContactsListHashMapCount(deviceId);
    }

    /**
     * @brief This method is to add the connection listener.
     * @param connectionListener : View class reference
     */
    @Override
    public void addConnectionListener(IConnectionStatusListener connectionListener) {
        if (connectionListener != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_CONNECTION_LISTENER_ADDED);
            mConnectionStatusListener.add(connectionListener);
        }

    }

    /**
     * @brief This method is to remove the connection listener.
     * @param connectionListener : View class object to be removed
     */
    @Override
    public void removeConnectionListener(IConnectionStatusListener connectionListener) {
        if (connectionListener != null) {
            mConnectionStatusListener.remove(connectionListener);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_CONNECTION_LISTENER_REMOVED);
        }

    }

    /**
     * @brief Overridden function used to add device list listener.
     * @param listener : listener of IContactListViewListener
     */
    @Override
    public void addContactListViewListener(IContactListViewListener listener) {
        mContactListViewListener = listener;
    }

    /**
     * @brief Overridden function used to remove contact list view listener.
     */
    @Override
    public void removeContactListViewListener() {
        mContactListViewListener = null;
    }

    /**
     * @brief Overridden function used to set the display status of contact list.
     * @param status : display status of contact list.
     */
    @Override
    public void setContactListFragmentDisplayStatus(boolean status) {
        if (mContactListViewListener != null) {
            mContactListViewListener.onDisplayContactList(status);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_CONTACT_LIST_VIEW_LISTENER_NULL,
                    "PhoneBookPresenter setContactListFragmentDisplayStatus mContactListViewListener is null",
                    "PhoneBookPresenter setContactListFragmentDisplayStatus mContactListViewListener is null");
        }
    }

    /**
     * @brief Function used to check cached contact availability
     * @param accountName : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    @Override
    public boolean checkCachedContactAvailability(String accountName) {
        return mPhoneBookModel.checkCachedContactAvailability(accountName);
    }

    /**
     * @brief The method is to add the view.
     * @param phoneBookView : View class reference.
     */
    @Override
    public void addView(IPhoneBookView phoneBookView) {
        TraceLog.entryLog();
        /* Fix for 111986 */
        if (phoneBookView != null && !mPhoneBookViewList.contains(phoneBookView)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, phoneBookView.toString());
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_GADD_VIEW_PHONE_BOOL_LIST_ADDED,
                    phoneBookView.toString());
            /* Fix for 111986 */
            mPhoneBookViewList.add(phoneBookView);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PBP_AV_IPHNBOOK_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method is to remove the view.
     * @param phoneBookView : View class object to be removed.
     */
    @Override
    public void removeView(IPhoneBookView phoneBookView) {
        TraceLog.entryLog();
        if (phoneBookView != null) {
            mPhoneBookViewList.remove(phoneBookView);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PBP_RV_IPHNBOOK_VIEW_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     * @param context : Context of using class.
     * @param deviceId : Device address.
     */
    @Override
    public void onDownloadDataItemClick(Context context, String deviceId) {
        TraceLog.entryLog();
        if (mDeviceDetailsModel.getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA) {
            DownloadDataPopupHandler downloadDataPopupHandler = new DownloadDataPopupHandler(context, this, deviceId);
            int receiptId = downloadDataPopupHandler.showPopup(null);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Download data popup: Receipt No - " + receiptId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_ON_DOWNLOAD_DATA_ITEM_CLICK_RECEIPT_ID,
                    receiptId, "Download data popup: Receipt No - " + receiptId);
        } else {
            mPhoneBookModel.requestPbapConnectionChange(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for fetching the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getContactEntry(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getContactEntry(index, deviceId);
    }

    /**
     * @brief Method used for fetching the conatct position on ABC jump 123 key press
     * @param deviceId : Device address.
     * @param countryCode : country code.
     * @return int : first digit position in list.
     */
    @Override
    public int getItemPositionForAbcJump123Key(String deviceId, int countryCode) {
        return mPhoneBookModel.getItemPositionForAbcJump123Key(deviceId, countryCode);
    }

    /**
     * @brief Method used for setting the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @param contactEntry : Instance of ContactEntry.
     * @param deviceId : Device address.
     */
    @Override
    public void setContactEntry(int index, ContactEntry contactEntry, String deviceId) {
        mPhoneBookModel.setContactData(index, contactEntry, deviceId);
    }

    /**
     * @brief Method used for checking whether the contact is already
     *        marked favorite for the device.
     * @param groupPosition : Position of contact.
     * @param childPosition : Position of the contact Number.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite
     *         for the given device else False
     */
    @Override
    public boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId) {
        return mPhoneBookModel.checkIsFavoriteContact(groupPosition, childPosition, deviceId);
    }

    /**
     * @brief Method used for checking whether the contacts are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contacts are already downloaded
     */
    @Override
    public boolean getPhoneDataDownloadStatus(String deviceId) {
        return mPhoneBookModel.getPhoneDataDownloadStatus(deviceId);
    }

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    @Override
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        boolean status = mPhoneBookModel.addFavoriteContact(favoriteContactData);
        sLogUtility.info(PhoneHmiLogIds.CONTACT_INFO_FRAGMENT_ADD_FAV_CONTACT,
                status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    @Override
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {
        mPhoneBookModel.removeFavoriteContact(favoriteContactData);
    }

    /**
     * @breif Method used to update DB  when favorite list is changed.
     * @param newPosition : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    @Override
    public void changeFavoriteContactListPosition(int newPosition, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        mPhoneBookModel.changeFavoriteContactListPosition(newPosition, favoriteContactData);
        TraceLog.exitLog();
    }


    /**
     *@brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.exitContactInfoScreen(position, deviceId);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_ECIS_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to load Contact info fragment.
     * @param screenId : id of the corresponding screen
     * @param bundle : bundle to store the contact details.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.changeScreen(screenId, bundle);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_CS_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.entryLog();
    }


    /**
     * @brief This method is used for show popup For maximum favorite limit reached
     * @param context : Instance of Context.
     */
    @Override
    public void showPopupForFavoriteLimit(Context context) {
        TraceLog.entryLog();
        MaxFavoriteLimitPopupHandler maxFavoriteLimitPopupHandler = new MaxFavoriteLimitPopupHandler(context);
        int receiptId = maxFavoriteLimitPopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "MaxLimitFav popup: Receipt No - " + receiptId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_SHOW_POPUP_FOR_FAVOURITE_LIMIT_RECEIPT_ID,
                receiptId, "MaxLimitFav popup: Receipt No - " + receiptId);
        TraceLog.exitLog();

    }


    /**
     * @brief Method used to set the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    @Override
    public void setLastViewedScreen(int lastViewedScreenId) {
        mPhoneBookModel.setLastViewedScreen(lastViewedScreenId);
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void setActivePhoneOnCall(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id: " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_SET_ACTIVE_PHONE_ON_CALL_DEVICE_ID,
                deviceId, LOG_MSG_DEVICE_ID + deviceId);
        mPhoneBookModel.setActivePhoneOnCall(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set active phone when missed call notification is clicked
     * @param deviceId :  represents the device id.
     */
    @Override
    public void setActivePhoneOnMissedCall(String deviceId) {
        TraceLog.entryLog();
        if (mPhoneBookModel != null) {
            mPhoneBookModel.setActivePhoneOnMissedCall(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the search list count.
     */
    @Override
    public int getSearchResultCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getSearchResultCount();
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.loadSearchInProgress();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_LSIP_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method used for fetching the single search entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getSearchData(int index) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getSearchData(index);
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        TraceLog.entryLog();
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.onSearchResultItemClicked(listPosition);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_OSRIC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @Breif Method to get set bundle details  of contact info fragment.
     * @param bundle : data of contact details.
     */
    @Override
    public void setContactInfoBundle(Bundle bundle) {
        TraceLog.exitLog();
        mPhoneBookModel.setContactInfoBundle(bundle);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get contact info  details
     * @return Bundle : data of the contact.
     */
    @Override
    public Bundle getContactInfoBundle() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getContactInfoBundle();
    }

    /**
     * @brief Method used for setting keypad title text.
     * @param text : Represents the edit field text.
     */
    @Override
    public void setKeypadTitleText(String text) {
        TraceLog.entryLog();
        mPhoneBookModel.setKeypadTitleText(text);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting keypad title text.
     * @return String : Returns the keypad title text.
     */
    @Override
    public String getKeypadTitleText() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getKeypadTitleText();
    }

    /**
     * @brief Method used for setting keypad number.
     * @param text : Represents the keypad number.
     */
    @Override
    public void setKeypadNumber(String text) {
        TraceLog.entryLog();
        mPhoneBookModel.setKeypadNumber(text);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting keypad number.
     * @return String : Returns the keypad number.
     */
    @Override
    public String getKeypadNumber() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getKeypadNumber();
    }

    /**
     * @brief Method used for getting the contact list count from provider.
     * @param deviceId : Device address.
     */
    @Override
    public int getContactsCountFromProvider(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getContactsCountFromProvider(deviceId);
    }

    /**
     * @brief function is used reset emergency/tow number.
     * @param callType : emergency/tow.
     */
    @Override
    public void resetEmergencyNumber(int callType) {
        TraceLog.entryLog();
        mPhoneBookModel.resetEmergencyNumber(callType);
        TraceLog.exitLog();
    }

    /**
     * @brief function is used update emergency/tow number.
     * @param callType : callType emergency/tow.
     * @param number : emergency/tow number.
     */
    @Override
    public void updateEmergencyTowNumber(int callType, String number) {
        TraceLog.entryLog();
        mPhoneBookModel.updateEmergencyTowNumber(callType, number);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get emergency numbers.
     * @return  List&lt;String&gt; : emergency number list.
     */
    @Override
    public List<String> getEmergencyNumbers() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getEmergencyNumbers();
    }

    /**
     * This method is used to show popup for editing emergency and towing number.
     * @param context : instance of context.
     * @param callType : calltype is emergency/tow.
     * @param deviceId : represents the device id.
     */
    @Override
    public void showEditTowEmergencyPopup(Context context, int callType, String deviceId) {
        TraceLog.entryLog();
        mPhoneBookModel.showEditTowEmergencyPopup(context, callType, deviceId);
        TraceLog.exitLog();

    }

    /**
     * @brief This method is used to show reset to default popup for emergency/tow numbers.
     * @param context : instance of context.
     * @param callType : call type is emergency/tow.
     * @param deviceId : represents the device id.
     */
    @Override
    public void showResetToDefaultPopup(Context context, int callType, String deviceId) {
        TraceLog.entryLog();
        mPhoneBookModel.showResetToDefaultPopup(context, callType, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to show dialpad popup for emergency/tow numbers.
     * @param context : instance of context.
     * @param callType : call type is emergency/tow.
     * @param deviceId : represents the device id.
     */
    @Override
    public void showDialPadPopup(Context context, int callType, String deviceId) {
        TraceLog.entryLog();
        mPhoneBookModel.showDialPadPopup(context, callType, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current hmi screen for status display.
     * @param screenId : Current screen id.
     */
    @Override
    public void setCurrentHmiScreen(int screenId) {
        TraceLog.entryLog();
        mPhoneBookModel.setCurrentHmiScreen(screenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current hmi screen for status display.
     * @return int : Current screen id.
     */
    @Override
    public int getCurrentHmiScreen() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getCurrentHmiScreen();
    }

    /**
     * @brief Method used for requesting PBAP connection status change.
     * @param deviceId : Device address.
     */
    @Override
    public void requestPbapConnectionChange(String deviceId) {
        TraceLog.entryLog();
        mPhoneBookModel.requestPbapConnectionChange(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get shortcut data.
     * @param shortcutId : Id of shortcut.
     * @return FavoriteContactData : Shortcut data.
     */
    @Override
    public FavoriteContactData getShortcut(String shortcutId) {
        return mPhoneBookModel.getShortcut(shortcutId);
    }

    /**
     * @brief Method to remove shortcut.
     * @param shortcutId : Id of shortcut to be deleted.
     */
    @Override
    public void removeShortcut(String shortcutId) {
        mPhoneBookModel.removeShortcut(shortcutId);
    }

    /**
     * @brief Method used to show end call popup.
     * @param context : Instance of Context.
     * @param calldata : Instance of call data
     * @param phoneNumber : phone number.
     * @param deviceId : device id.
     */
    @Override
    public void showCallEndPopup(Context context, CallData calldata, String phoneNumber, String deviceId) {
        TraceLog.entryLog();
        mPhoneBookModel.showCallEndPopup(context, calldata, phoneNumber, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get next available characters of contact names based on the search text
     * @param deviceId : Device address of connected device
     * @param searchText : The search text
     * @return char[] : an array of characters
     */
    @Override
    public char[] requestNextAvailableKeys(String deviceId, String searchText) {
        TraceLog.entryLog();
        char[] keys = mPhoneBookModel.requestNextAvailableKeys(deviceId, searchText);
        TraceLog.exitLog();
        return keys;
    }

    /**
     * @brief Method to get contact position.
     * @param deviceId : Device id of the contact.
     * @param contactId : Contact id of the contact.
     * @return int : Index of the contact.
     */
    @Override
    public int getContactPosition(String deviceId, int contactId) {
        return mPhoneBookModel.getContactPosition(deviceId, contactId);
    }

    /**
     * @brief Method used to show favorite confirmation popup.
     * @param context :  Instance of context
     * @param isFavorite : True if is favorite else false
     * @param favoriteContactData : Instance of FavoriteContactData
     */
    @Override
    public void showFavoriteConfirmationPopup(Context context, boolean isFavorite,
                                              FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        mPhoneBookModel.showFavoriteConfirmationPopup(context, isFavorite, favoriteContactData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param deviceId : represents the device id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    @Override
    public List<AbcSectionIndex> getAbcSectionIndex(String deviceId) {
        TraceLog.entryLog();
        List<AbcSectionIndex> indexList = new ArrayList<>();
        if (mPhoneBookModel != null && deviceId != null) {
            indexList = mPhoneBookModel.getAbcSectionIndex(deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBP_GASI_MPHNBOOK_MODEL_OR_DVCID_NULL);
        }
        TraceLog.exitLog();
        return indexList;
    }

    /**
     * @brief Method to get available characters for abc jump keyboard
     * @param deviceId : Represents the device id
     * @return {@List 0f String} : List of characters
     */
    @Override
    public List<String> getAbcCharactersList(String deviceId) {
        TraceLog.entryLog();
        List<String> characterList = new ArrayList<>();
        if (mPhoneBookModel != null && deviceId != null) {
            characterList = mPhoneBookModel.getAbcKeyboardCharList(deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_DEVICE_OR_PRESENTER_INSTANCE_NULL);
        }
        TraceLog.exitLog();
        return characterList;
    }

    /**
     * @brief Method to set the search close button click status.
     * @param status : search close button click status.
     */
    @Override
    public void setIsAlreadyClicked(boolean status) {
        mPhoneBookModel.setIsAlreadyClicked(status);
    }

    /**
     * @brief Method to get the search close button click status.
     * @return boolean : search close button click status.
     */
    @Override
    public boolean isAlreadyClicked() {
        return mPhoneBookModel.isAlreadyClicked();
    }

    /**
     * @brief Method to set the abc jump click status.
     * @param status : abc button click status.
     */
    @Override
    public void setAbcJumpClickStatus(boolean status) {
        mPhoneBookModel.setAbcJumpClickStatus(status);
    }

    /**
     * @brief Method to get the abc jump click status.
     * @return boolean : abc button click status.
     */
    @Override
    public boolean isAbcJumpClicked() {
        return mPhoneBookModel.isAbcJumpClicked();
    }

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int: return lastviewed screen id.
     */
    @Override
    public int getLastViewedScreen() {
        return mPhoneBookModel.getLastViewedScreen();
    }

    /**
     * @brief Method used for searching the contacts from contacts list.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the search type. 0 for keypad and 1 for keyboard search.
     */
    @Override
    public void requestSearch(String deviceId, String searchText, int searchType) {
        TraceLog.entryLog();
        mPhoneBookModel.requestSearch(deviceId, searchText, searchType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting contact data using phone number
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getContactEntryFromNumber(String deviceId, String number) {
        return mPhoneBookModel.getContactEntryFromNumber(deviceId, number);
    }

    /**
     * @brief Method used for getting contact entry using phone number directly from database
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getContactEntryForShortcut(String deviceId, String number) {
        return mPhoneBookModel.getContactEntryForShortcut(deviceId, number);
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        for (IConnectionStatusListener connectionStatusListener : mConnectionStatusListener) {
            if (connectionStatusListener != null) {
                connectionStatusListener.onHfpConnectionStatusChanged(deviceId, hfpStatus);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_CONNECTION_LISTENER_NULL);
            }
        }
    }

    /**
     * @brief Method invokes when connection status of the device is changed.
     * @param deviceData : Instance of the DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.onPbapStateChanged(deviceData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_OPSC_IPHNBOOK_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when contacts status of the device is changed.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyContactsListChanged phoneBookView :"
                + mPhoneBookViewList.toString());
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NOTIFY_CONTACTS_CHANGED,
                " deviceId:" + deviceId + " contactListSize:" + contactListSize);
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.notifyContactsListChanged(deviceId, contactListSize);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NCLC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when contacts download complete event obtained from service
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.notifyContactsListDownloadComplete(deviceId, contactListSize);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NCLDC_IPHNBOOK_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.onActivePhoneChanged(deviceId);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_OAPC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the market type.
     * @return int : Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketType = mPhoneBookModel.getMarketArea();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType: "
                + marketType);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_GET_MARKET_AREA_MARKET_TYPE,
                marketType, "marketType:  " + marketType);
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @brief Method to fetch all shortcut contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @return  List&lt;FavoriteContactData&gt; : List of shortcut contacts.
     */
    @Override
    public List<FavoriteContactData> getShortcutContacts(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getShortcutContacts(deviceId);
    }


    /**
     * @brief Overridden Method to notify change in Favorite contacts.
     * @param favoritesList : List of Favorite contacts.
     * @param deviceId : Device id of the connected phone.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData>
            favoritesList) {
        if (favoritesList != null) {
            TraceLog.entryLog();
            this.mFavoriteContactsList.clear();
            this.mFavoriteContactsList.addAll(favoritesList);
            Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
            while (iterator.hasNext()) {
                IPhoneBookView phoneBookView = iterator.next();
                if (phoneBookView != null) {
                    phoneBookView.onFavoriteContactsChanged(deviceId, mFavoriteContactsList);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.PBP_OFCC_IPHNBOOK_VIEW_NULL);
                }
                TraceLog.exitLog();

            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Favorite contacts list empty");
            sLogUtility.warn(PhoneHmiLogIds.DSF_OFCC_FVRT_CNCT_LIST_NULL);

        }
    }

    @Override
    public void onFavoriteListChanged(List<String> favoriteDeviceList) {
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result text.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                         String searchText, int searchResultCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchResultText " + searchDisplayName
                + ", searchResultNumber " + searchResultNumber);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_DISPLAY_NAME,
                "searchResultText:  " + searchDisplayName, Log.INFO);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_DISPLAY_NUMBER,
                "searchResultNumber :" + searchResultNumber, Log.INFO);
        if (searchDisplayName != null && searchResultNumber != null && mPhoneBookViewList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneBookViewList size"
                    + mPhoneBookViewList.size());
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_PHONE_BOOK_VIEW_SIZE,
                    mPhoneBookViewList.size(), "mPhoneBookViewList size" + mPhoneBookViewList.size());
            Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
            while (iterator.hasNext()) {
                IPhoneBookView phoneBookView = iterator.next();
                if (phoneBookView != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyKeypadSearchResult"
                            + " triggered");
                    sLogUtility.info(PhoneHmiLogIds
                                    .PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_NOTIFY_KEYPAD_SEARCH_RESULT,
                            "notifyKeypadSearchResult triggered");
                    phoneBookView.notifyKeypadSearchResult(searchDisplayName, searchResultNumber,
                            searchText, searchResultCount);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.PBP_NKSR_IPHNBOOK_VIEW_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param deviceId : Device address.
     * @brief This method will be invoked when active phone change is received
     *        during call is ongoing.
     */
    @Override
    public void notifyActivePhoneChangedOnCall(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id: " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PRESENTER_NOTIFY_ACTIVE_PHONE_CHANGED_ON_CALL_DEVICE_ID,
                deviceId, "deviceId" + deviceId);
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.onActivePhoneChanged(deviceId);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NAPCOC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.notifyKeyboardSearchResult(searchResultCount, searchText);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NKBSR_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.notifyEmergencyNumberChanged(emergencyNumbers);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NENC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying market type change.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeChanged(int marketType) {
        TraceLog.entryLog();
        if (mMarketTypeChangeListenerList != null) {
            Iterator<IMarketTypeChangeListener> marketTypeChangeListenerIterator =
                    mMarketTypeChangeListenerList.iterator();
            while (marketTypeChangeListenerIterator.hasNext()) {
                IMarketTypeChangeListener marketTypeChangeListener = marketTypeChangeListenerIterator.next();
                if (marketTypeChangeListener != null) {
                    marketTypeChangeListener.notifyMarketTypeStatusChanged(marketType);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "marketTypeChangeListener is null");
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mMarketTypeChangeListenerList is null");
            sLogUtility.warn(PhoneHmiLogIds.PBP_NOTIFY_MARKET_TYPE_CHANGED_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.notifyDownloadStateChanged(deviceId, downloadState);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NDSC_IPHNBOOK_VIEW_NULL);
            }
        }
        //CACDF-39061 - Notifying Phonebook Download state change
        if (mDownloadStateListener != null) {
            mDownloadStateListener.notifyDownLoadStateChanged(deviceId, downloadState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for update Phonebook contact data.
     * @param favoriteContactData : hashcode of the contact.
     * @param deviceId : Device address.
     * @param isFavorite : True if is favorite else false.
     */
    @Override
    public void updatePhoneBookData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite) {
        TraceLog.entryLog();
        mPhoneBookModel.updatePhoneBookData(favoriteContactData, deviceId, isFavorite);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for update Phonebook contact data with shortcut flag.
     * @param favoriteContactData : favoriteContactData..
     * @param deviceId : Device address.
     * @param isShortcut : True if is favorite else false.
     */
    @Override
    public void updateShortcutFlag(FavoriteContactData favoriteContactData, String deviceId, boolean isShortcut) {
        mPhoneBookModel.updateShortcutFlag(favoriteContactData, deviceId, isShortcut);
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.onPersonalAccountStatusChanged(updateStatus);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_OPASC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked to collect data for list view in popups
     * @param position : List item position
     * @param receiptNumber : Receipt number
     * @param resourceId : recource id
     * @return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param i : represents position i
     * @param i1 : represents position i1
     * @param i2 : represents position i2
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup state changes
     * @param displayStatus : Display status of popup
     * @param extInfo : extInfo sent to popup
     * @param receiptNumber : receipt number of popup
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify dnd status change
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.notifyDndStatusChanged(status, deviceId);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "notifyDndStatusChanged");
                sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_PRESENTER_DND_STATUS_CHANGED,
                        "PhoneBookPresenter notifyDndStatusChanged",
                        "PhoneBookPresenter notifyDndStatusChanged");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NDNSC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.notifyMissedCallCounterChanged(count, deviceId);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_NMCCC_IPHNBOOK_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function to get search text.
     * @return String : Represents search text.
     */
    @Override
    public String getSearchText() {
        return mPhoneBookModel.getSearchText();
    }

    /**
     * @brief Overridden function used to set search text.
     * @param searchText : search text.
     */
    @Override
    public void setSearchText(String searchText) {
        mPhoneBookModel.setSearchText(searchText);
    }

    /**
     * @brief Method used for fetching the contact entry position in the main list based on contactId.
     * @param deviceId : Represent the device address.
     * @param contactId : Represent the id of contact.
     * @return int : Contact entry position.
     */
    @Override
    public int getContactEntryPositionFromContactId(String deviceId, int contactId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getContactEntryPositionFromContactId(deviceId, contactId);
    }

    /**
     * @brief Method used to get Phonebook download hashmap
     * @return String : Phonebook download state.
     */
    public HashMap<String, Integer> getDownloadStateMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getDownloadStateMap();
    }

    /**
     * @brief Overridden function used to check Phonebook download state.
     * @param deviceSettingsFragment : listener of DownloadStateChangeListener
     */
    @Override
    public void setDownloadStateListener(DeviceSettingsListAdapter.DownloadStateChangeListener deviceSettingsFragment) {
        mDownloadStateListener = deviceSettingsFragment;
    }

    /**
     * @brief Overridden function used to remove Phonebook download state.
     * @param listener : listener of DownloadStateChangeListener
     */
    @Override
    public void removeDownloadStateListener(DeviceSettingsListAdapter.DownloadStateChangeListener listener) {
        mDownloadStateListener = null;
    }

    /**
     * @brief This method is used to get TBM connection status.
     * @return int : returns integer value  0 : Absent | 1: Present.
     */
    @Override
    public int getTbmConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getTbmConnectionStatus();
    }

    /**
     * @brief Method to get country code
     * @return int : Country code will be returned.
     */
    @Override
    public int getCountryCode() {
        return mPhoneBookModel.getCountryCode();
    }

    /**
     * @brief Method used to get download status for the device
     * @param deviceId : deviceId
     * @return int : download state
     */
    @Override
    public int getDownloadState(String deviceId) {
        return mPhoneBookModel.getDownloadState(deviceId);
    }

    /**
     * @brief Method to get cp favorite list
     * @return List&lt;FavoriteContactData &gt : Carplay favorite list
     */
    @Override
    public List<FavoriteContactData> getCpFavoriteList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getCpFavoriteList();
    }

    /**
     * @brief Method to get cp recent list
     * @return List&lt;RecentData &gt : Carplay recent list
     */
    @Override
    public List<RecentData> getCpRecentList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getCpRecentList();
    }

    /**
     * @brief Method to start cp widget call
     * @param type :0/1 to represent call from favorite/recent
     * @param row : item position
     */
    @Override
    public void startCpPhoneCallFromWidget(int type, int row) {
        mPhoneBookModel.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * @brief Method to notify contact sharing denial
     * @param activeDeviceId : Active Device Id
     */
    @Override
    public void notifyContactAccessDenied(String activeDeviceId) {
        TraceLog.entryLog();
        mPhoneBookModel.notifyContactAccessDenied(activeDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when recent list change received from Phone service.
     */
    @Override
    public void notifyCpRecentListChanged() {
        TraceLog.entryLog();
        for (ICpWidgetView iCpWidgetView : mICpWidgetView) {
            if (iCpWidgetView != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PBP notifyCpRecentListChanged");
                iCpWidgetView.notifyCpRecentListChanged();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "PBP notifyCpRecentListChanged iCpWidgetView null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when favorite list change received from Phone service.
     */
    @Override
    public void notifyCpFavoriteListChanged() {
        for (ICpWidgetView iCpWidgetView : mICpWidgetView) {
            if (iCpWidgetView != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PBP notifyCpFavoriteListChanged");
                iCpWidgetView.notifyCpFavoriteListChanged();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "PBP notifyCpFavoriteListChanged iCpWidgetView null");
            }
        }
    }


    /**
     * @brief method to add cp widget listener
     * @param listener : listener
     */
    @Override
    public void addCpWidgetListener(ICpWidgetView listener) {
        if (listener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PBP addCpWidgetListener");
            mICpWidgetView.add(listener);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PBP addCpWidgetListener listener null");
        }

    }

    /**
     * @brief method to add BackPressListener
     * @param listener : listener
     */
    @Override
    public void addBackPressListener(IBackPressView listener) {
        TraceLog.entryLog();
        if (listener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PBP addBackPressListener");
            mBackPressView.add(listener);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PBP addBackPressListener listener null");
            sLogUtility.warn(PhoneHmiLogIds.BACK_BUTTON_ADD_LISTENER_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to remove BackPressListener
     * @param listener : listener
     */
    @Override
    public void removeBackPressListener(IBackPressView listener) {
        TraceLog.entryLog();
        if (listener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PBP removeBackPressListener");
            mBackPressView.remove(listener);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PBP removeBackPressListener listener null");
            sLogUtility.warn(PhoneHmiLogIds.BACK_BUTTON_REMOVE_LISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to remove cp widget listener
     * @param listener : listener
     */
    @Override
    public void removeCpWidgetListener(ICpWidgetView listener) {
        if (listener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PBP removeCpWidgetListener");
            mICpWidgetView.remove(listener);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PBP removeCpWidgetListener listener null");
        }
    }

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    @Override
    public boolean getDbDecryptionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookModel.getDbDecryptionStatus();
    }

    /**
     * @brief Method to clear favourite list when phonebook data is deleted in device settings.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void clearFavouriteList(String deviceId) {
        TraceLog.entryLog();
        Iterator<IPhoneBookView> iterator = mPhoneBookViewList.iterator();
        while (iterator.hasNext()) {
            IPhoneBookView phoneBookView = iterator.next();
            if (phoneBookView != null) {
                phoneBookView.clearFavouriteList(deviceId);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_BOOK_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PBP_CLEAR_FAV_LIST_PB_VIEW_NULL);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief method to set shortcust list
     * @param deviceId : active device id
     */
    @Override
    public void setShortcutContactList(String deviceId) {
        mPhoneBookModel.setShortcutContactList(deviceId);
    }

    /**
     * @brief Method to get shortcust list.
     * @return List FavoriteContactData : shortcut list
     */
    @Override
    public List<FavoriteContactData> getShortcutContactList() {
        return mPhoneBookModel.getShortcutContactList();
    }


    /**
     * @brief Method to set the changed emergency number.
     * @param  emergencyNumber : updated emergency number.
     */
    @Override
    public void setUpdatedEmergencyNumber(String emergencyNumber) {
        TraceLog.entryLog();
        mUpdatedEmergencyNumber = emergencyNumber;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "setUpdatedEmergencyNumber:" + mUpdatedEmergencyNumber);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PBP_SET_UPDATED_EMERGENCY_NUMBER,
                mUpdatedEmergencyNumber, Log.INFO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the changed emergency number
     * @return String : return the updated emergency number.
     */
    @Override
    public String getUpdatedEmergencyNumber() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getUpdatedEmergencyNumber:" + mUpdatedEmergencyNumber);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                .PBP_GET_UPDATED_EMERGENCY_NUMBER, mUpdatedEmergencyNumber, Log.INFO);
        TraceLog.exitLog();
        return mUpdatedEmergencyNumber;
    }

    /**
     * @brief Method to set the changed emergency number.
     * @param  towingNumber : updated emergency number.
     */
    @Override
    public void setUpdatedTowingNumber(String towingNumber) {
        TraceLog.entryLog();
        mUpdatedTowingNumber = towingNumber;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "setUpdatedTowingNumber:" + mUpdatedTowingNumber);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PBP_SET_UPDATED_TOWING_NUMBER, mUpdatedTowingNumber, Log.INFO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the changed towing number
     * @return String : return the updated towing number.
     */
    @Override
    public String getUpdatedTowingNumber() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getUpdatedTowingNumber:" + mUpdatedTowingNumber);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PBP_GET_UPDATED_TOWING_NUMBER, mUpdatedTowingNumber, Log.INFO);
        TraceLog.exitLog();
        return mUpdatedTowingNumber;
    }

    /**
     * @brief Method to get the default emergency number from service.
     * @return String : return the default emergency number.
     */
    @Override
    public String getDefaultEmergencyNumber() {
        TraceLog.entryLog();
        String defaultEmergencyNumber = mPhoneBookModel.getDefaultEmergencyNumber();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getDefaultEmergencyNumber:" + defaultEmergencyNumber);
        sLogUtility.info(PhoneHmiLogIds.PBP_GET_DEFAULT_EMERGENCY_NUMBER, defaultEmergencyNumber);
        TraceLog.exitLog();
        return defaultEmergencyNumber;
    }

    /**
     * @brief Method to get the default towing assistance number from service.
     * @return String : return the default towing assistance number.
     */
    @Override
    public String getDefaultTowingAssistanceNumber() {
        TraceLog.entryLog();
        String defaultTowingNumber = mPhoneBookModel.getDefaultTowingAssistanceNumber();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getDefaultTowingAssistanceNumber:" + defaultTowingNumber);
        sLogUtility.info(PhoneHmiLogIds.PBP_GET_DEFAULT_TOWING_NUMBER, defaultTowingNumber);
        TraceLog.exitLog();
        return defaultTowingNumber;
    }

    /**
     * @brief Method to add IMarketTypeChangeListener.
     * @param listener : listener
     */
    @Override
    public void addMarketTypeChangeListener(IMarketTypeChangeListener listener) {
        TraceLog.entryLog();
        if (listener != null && mMarketTypeChangeListenerList != null) {
            mMarketTypeChangeListenerList.add(listener);
        } else {
            //Do nothing
            sLogUtility.warn(PhoneHmiLogIds.PBP_MTC_LISTENER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to remove the IMarketTypeChangeListener.
     * @param listener : IMarketTypeChangeListener class object to be removed
     */
    @Override
    public void removeMarketTypeChangeListener(IMarketTypeChangeListener listener) {
        TraceLog.entryLog();
        if (listener != null && mMarketTypeChangeListenerList != null) {
            mMarketTypeChangeListenerList.remove(listener);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "IMarketTypeChangeListener no removed");
            sLogUtility.warn(PhoneHmiLogIds.PBP_MTC_LISTENER_NOT_REMOVED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to remove all shortcuts from db.
     */
    @Override
    public void removeAllShortcuts() {
        TraceLog.entryLog();
        mPhoneBookModel.removeAllShortcuts();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @return boolean : return true if specific contact is available
     */
    @Override
    public boolean isValidShortcut(String deviceId, int contactId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return  mPhoneBookModel.isValidShortcut(deviceId, contactId);
    }

    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutIdsForRecreation : represents shortcut ids from db insertion
     */
    @Override
    public void addShortcuts(ArrayList<FavoriteContactData> shortcutIdsForRecreation) {
        TraceLog.entryLog();
        mPhoneBookModel.addShortcuts(shortcutIdsForRecreation);
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when back hk pressed change received from Phone service.
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        for (IBackPressView backPressView : mBackPressView) {
            if (backPressView != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onBackPressed");
                backPressView.onBackPressed();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "IBackPressListener iBackPressView null");
                sLogUtility.warn(PhoneHmiLogIds.BACK_BUTTON_INTERFACE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe back hard key.
     */
    @Override
    public void subscribeBackButtonHk() {
        TraceLog.entryLog();
        mPhoneBookModel.subscribeBackButtonHk();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un-subscribe back hard key.
     */
    @Override
    public void unSubscribeBackButtonHk() {
        TraceLog.entryLog();
        mPhoneBookModel.unSubscribeBackButtonHk();
        TraceLog.exitLog();
    }

}
