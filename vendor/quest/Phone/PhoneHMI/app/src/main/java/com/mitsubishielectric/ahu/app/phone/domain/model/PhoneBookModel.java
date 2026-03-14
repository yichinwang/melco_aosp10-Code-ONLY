/**
 * @file        PhoneBookModel.java
 * @brief       Model class for PhoneBook
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.SearchType;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.EditEmergencyTowingPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.EndCallAndDialPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.FavoriteConfirmationPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ResetToDefaultEmergencyTowPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.EditNumberDialpadDialogFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader.ImageThreadLoader;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * @brief   This class is used for handling device connection and contacts status.
 *
 */
public class PhoneBookModel implements IPhoneBookModel, IDeviceDataStatusObserver,
        IContactsDataObserver, IPhoneModel.IInitializeFinished, IFavoritesChangeObserver,
        IPersonalAccountObserver, ICallStatusObserver, IMissedCallAlertObserver, ICpWidgetDataChangeObserver,
        IMarketTypeChangeObserver {

    /**
     * Repeating message used in tracelog
     */
    private static final String LOG_MSG_SERVICE_NULL = "mPhoneServiceInterface is null";

    /**
     * Dialog constant
     */
    private static final String DIALOG =  "Dialog";

    /**
     * Static instance of PhoneBookModel.
     */
    private static PhoneBookModel sInstance = null;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Singleton instance of CallDetailsModel.
     */
    private ICallDetailsModel mCallDetailsModel = null;

    /**
     * Last viewed screenID.
     */
    private int mLastViewedScreenId = PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT;

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * List to store shortcut list.
     */
    private List<FavoriteContactData> mShortcutList = new ArrayList<>();

    /**
     * Instance of IStatusChange interface.
     */
    private IStatusChange mIStatusChangeListener;

    /**
     * Instance of ICpWidgetDataChanged interface.
     */
    private ICpWidgetDataChanged mICpWidgetDataChangedListener;

    /**
     * Instance of IBackPressListener interface.
     */
    private IBackPressListener mBackPressListener;

    /**
     * Instance of IMissedCallAndDndAlertChange.
     */
    private IMissedCallAndDndAlertChange mMissedCallAndDndAlertListener;

    /**
     * Instance of IPersonalActStatusChange interface.
     */
    private IPersonalActStatusChange mPersonalActStatusChangeListener;

    /**
     * Instance of IDeviceDetailsModel class.
     */
    private IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Variable use to store search text.
     */
    private String mSearchKey;

    /**
     * HashMap to store the contacts
     */
    private ConcurrentHashMap<String, List<ContactEntry>> mContactsMap = new ConcurrentHashMap<>();

    /**
     * HashMap to store the contacts fetch status.
     */
    private ConcurrentHashMap<String, Boolean> mPbFetchStatusMap = new ConcurrentHashMap<>();

    /**
     * Stores the search field text.
     */
    private String mEditFieldSearchText = PhoneHmiConstants.STRING_EMPTY;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Instance of Changed Device Id.
     */
    private String mChangedDeviceId;

    /**
     * Bundle to store ContactInfoDetails.
     */
    private Bundle mContactInfoDetails = null;

    /**
     * HashMap to store the search result.
     */
    private ConcurrentHashMap<String, List<ContactEntry>> mSearchResultMap = new ConcurrentHashMap<>();

    /**
     * Represents the keypad edit field text.
     */
    private String mKeypadTitleText;

    /**
     * Represents the keypad edit field number.
     */
    private String mKeypadNumber;

    /**
     * variable to store FavoriteContactDataList for all Devices
     */
    private ConcurrentHashMap<String, List<FavoriteContactData>> mFavoriteContactDataMap = new ConcurrentHashMap<>();

    /**
     * Represents whether search close button is already clicked or not.
     */
    private boolean mIsAlreadyClicked;

    /**
     * Represents market Area.
     */
    private int mMarketArea = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Represents whether ABC button is already clicked or not.
     */
    private boolean mIsAbcJumpClicked;

    /**
     * Variable for FetchContactTask.
     */
    private ConcurrentHashMap<String, FetchContactTask> mFetchContactTask = new
            ConcurrentHashMap<>();

    /**
     * Variable for Fetch Contact name.
     */
    private ConcurrentHashMap<String, ContactEntry> mGetContactNameFromNumber = new
            ConcurrentHashMap<>();

    /*
     * List of empty contact details
     */
    private List<String> mEmptyContactDetails = new ArrayList<>();

    /*
     * List for showing emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * Variable to store popup receipt id
     */
    private int mReceiptId = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Map used to perform fetching search list task
     */
    private ConcurrentHashMap<String, FetchSearchList> mFetchSearchListTaskMap = new ConcurrentHashMap<>();

    /**
     * HashMap to store the cache result.
     */
    private ConcurrentHashMap<String, Boolean> mCacheStatusMap = new ConcurrentHashMap<>();

    /**
     * Represents the hashmap for download state.
     */
    private HashMap<String, Integer> mDownloadStateMap = new HashMap<>();

    /**
     * Hashmap instance to store PBAP connection status of devices
     */
    private HashMap<String, Integer> mPbapStatusMap = new HashMap<>();

    /**
     * Used for background processing for notifyActivePhoneChangedOnCall.
     */
    private Runnable mNotifyRunnable = new Runnable() {
        /**
         * @brief Method invoked on execution of thread.
         */
        @Override
        public void run() {
            mHandler.post(new Runnable() {
                /**
                 * @brief Method invoked on execution of thread.
                 */
                @Override
                public void run() {
                    if (mIStatusChangeListener != null) {
                        mIStatusChangeListener.notifyActivePhoneChangedOnCall(mChangedDeviceId);
                    }
                }
            });
        }
    };

    /**
     * @brief Constructor used to set PhoneBookModel model object.
     */
    private PhoneBookModel() {
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mDeviceDetailsModel = DeviceDetailsModel.getInstance();
        mCallDetailsModel = CallDetailsModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        setListener();
    }

    /**
     * @brief Method used to add Listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }


    /**
     * @brief Method used for singleton class creation.
     */
    public static synchronized PhoneBookModel getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PhoneBookModel();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance already exist");
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method used to set call status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *        presenter.
     */
    public void setStatusChangeListener(IStatusChange listener) {
        TraceLog.entryLog();
        mIStatusChangeListener = listener;
        updateContactsList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set active phone .
     * @param deviceId : Active phone device id
     */
    @Override
    public void onActivePhoneChangeInDisconnection(String deviceId) {
        onActivePhoneChanged(deviceId);
    }


    /**
     * @brief Function used to check cached contact availability
     * @param accountName : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    @Override
    public boolean checkCachedContactAvailability(String accountName) {
        boolean isCacheAvailable = false;
        if (mCacheStatusMap != null && mCacheStatusMap.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                && mCacheStatusMap.containsKey(accountName)) {
            isCacheAvailable = mCacheStatusMap.get(accountName);
        }
        return isCacheAvailable;
    }

    /**
     * @brief Method to get country code
     * @return int : Country code will be returned.
     */
    @Override
    public int getCountryCode() {
        return mPhoneServiceInterface.getVariantCountryCode();
    }

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    @Override
    public boolean getDbDecryptionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return  mPhoneServiceInterface.getDbDecryptionStatus();
    }

    /**
     * @brief Method used to remove all shortcuts from db.
     */
    @Override
    public void removeAllShortcuts() {
        TraceLog.entryLog();
        mPhoneServiceInterface.removeAllShortcuts();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @return boolean : return true if specific contact is available
     */
    @Override
    public boolean isValidShortcut(String deviceId, int contactId) {
        return mPhoneServiceInterface.isValidShortcut(deviceId, contactId);
    }

    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutIdsForRecreation : represents shortcut ids from db insertion
     */
    @Override
    public void addShortcuts(ArrayList<FavoriteContactData> shortcutIdsForRecreation) {
        mPhoneServiceInterface.addShortcuts(shortcutIdsForRecreation);
    }

    /**
     * @brief Method to set the search close button click status.
     * @param status : search close button click status.
     */
    @Override
    public void setIsAlreadyClicked(boolean status) {
        mIsAlreadyClicked = status;
    }

    /**
     * @brief Method to get the search close button click status.
     * @return boolean : search close button click status.
     */
    @Override
    public boolean isAlreadyClicked() {
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_SEARCH_CLOSE_BUTTON_CLICK_STATUS, mIsAlreadyClicked);
        return mIsAlreadyClicked;
    }

    /**
     * @brief Method to set the abc jump click status.
     * @param status : abc button click status.
     */
    @Override
    public void setAbcJumpClickStatus(boolean status) {
        mIsAbcJumpClicked = status;
    }

    /**
     * @brief Method to get the abc jump click status.
     * @return boolean : abc button click status.
     */
    @Override
    public boolean isAbcJumpClicked() {
        return mIsAbcJumpClicked;
    }

    /**
     * @brief Method used to set missed call alert and dnd status change listener object.
     * @param listener : Model interface reference to update status changes from model to presenter.
     */
    @Override
    public void setMissedCallAlertAndDndListener(IMissedCallAndDndAlertChange listener) {
        mMissedCallAndDndAlertListener = listener;
    }

    /**
     * @brief Method used to set personal account status change listener object.
     * @param listener : Model interface reference to update status changes from model to
     *        presenter.
     */
    @Override
    public void setPersonalActStatusChangeListener(IPersonalActStatusChange listener) {
        TraceLog.entryLog();
        mPersonalActStatusChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DOWNLOAD_STATE, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants
                .TYPE_MISSED_CALL_COUNT_CHANGED, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_CP_RECENTS_CHANGED, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_DOWNLOAD_STATE, this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants
                .TYPE_MISSED_CALL_COUNT_CHANGED, this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_CP_RECENTS_CHANGED, this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for requesting PBAP connection status change.
     * @param deviceId : Device Address.
     */
    @Override
    public void requestPbapConnectionChange(String deviceId) {
        TraceLog.entryLog();
        mDeviceServiceInterface.requestPbapConnectionChange(deviceId,
                PhoneHmiConstants.DEVICE_CONNECT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for checking whether the contact is already
     *        marked favorite for the device.
     * @param  groupPosition : Position of contact.
     * @param childPosition : Position of the contact Number.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite
     *         for the given device else False
     */
    @Override
    public boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId) {
        TraceLog.entryLog();
        boolean isFavorite = false;
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_POSITION,
                new Integer[]{groupPosition, childPosition});
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_ID, deviceId);
        if (deviceId != null) {
            ContactEntry contactEntry = getContactEntry(groupPosition, deviceId);
            if (contactEntry != null && childPosition != PhoneHmiConstants.LIST_DEFAULT_POS
                    && contactEntry.getContactNumbers() != null && contactEntry
                    .getContactNumbers().size() > childPosition && contactEntry.getContactNumbers()
                    .get(childPosition) != null) {
                isFavorite = contactEntry.getContactNumbers().get(childPosition).isFavorite();
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_CIFC_DVC_ID_NULL);
        }
        TraceLog.exitLog();
        return isFavorite;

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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId_" + deviceId
                + "_searchText_" + searchText + "_searchType_" + searchType);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_CONTACT_SEARCH_TEXT, searchText, Log.INFO);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_SEARCH_TYPE, searchType);
        if (searchText != null) {
            mEditFieldSearchText = searchText;
            mPhoneServiceInterface.requestSearch(deviceId, searchText, searchType);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Search text is null!");
            mLogUtility.warn(PhoneHmiLogIds.PBML_RS_SEARCH_TEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting contact data using phone number
     * @param deviceId : Represents the device id.
     * @param number : Represents the number.
     * @return ContactEntry : Returns the contact entry details.
     */
    @Override
    public ContactEntry getContactEntryFromNumber(@Nullable String deviceId, @Nullable String number) {
        TraceLog.entryLog();
        ContactEntry contactEntry = null;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId " + deviceId
                + " number" + number);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_SEARCH_TEXT_NUMBER,
                " number: " + number, Log.INFO);
        mLogUtility.info(PhoneHmiLogIds
                .PHONE_BOOK_SEARCH_DEVICE_ID, " deviceId : " + deviceId);
        if (number != null && deviceId != null && getPbapProfileConnectionStatus(deviceId)
                == BluetoothProfile.STATE_CONNECTED) {
            String deviceIdContactNumber = deviceId
                    + PhoneHmiConstants.CONCAT_DEVICE_ID_CONTACT_NUMBER + number;
            if (mGetContactNameFromNumber != null && !mGetContactNameFromNumber.isEmpty()
                    && mGetContactNameFromNumber.containsKey(deviceIdContactNumber)) {
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_PBM_GET_CONTACT_FROM_NUMBER_DEVICEID_NUMBER_STRING,
                        deviceIdContactNumber, Log.INFO);
                contactEntry = mGetContactNameFromNumber.get(deviceIdContactNumber);
            } else if (mEmptyContactDetails != null && !mEmptyContactDetails.isEmpty()
                    && mEmptyContactDetails.contains(deviceIdContactNumber)) {
                contactEntry = null;
            } else {
                contactEntry = mPhoneServiceInterface.getContactDataFromNumber(deviceId, number);

                if (contactEntry != null && mGetContactNameFromNumber != null) {
                    mGetContactNameFromNumber.put(deviceIdContactNumber, contactEntry);
                } else {
                    if (mEmptyContactDetails != null) {
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_PBM_GET_CONTACT_FROM_NUMBER_DEVICE_LIST,
                                mEmptyContactDetails.toString(), Log.INFO);
                        mEmptyContactDetails.add(deviceIdContactNumber);
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "number or deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_GCE_NMBR_OR_DVCID_NULL);
        }
        TraceLog.exitLog();
        return contactEntry;
    }

    /**
     * @brief Method used for getting contact entry using phone number directly from database
     * @param deviceId : Represents the device id.
     * @param number : Represents the number.
     * @return ContactEntry : Returns the contact entry details.
     */
    @Nullable
    @Override
    public ContactEntry getContactEntryForShortcut(@Nullable String deviceId, @Nullable String number) {
        TraceLog.entryLog();
        ContactEntry contactEntry = null;
        if (number != null && deviceId != null) {
            contactEntry = mPhoneServiceInterface.getContactEntryForShortcut(deviceId, number);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "number or deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.CONTACT_ENTRY_OBJECT_REFERENCE_NULL,
                    "PhoneBookModel.number or device id is null");
        }
        TraceLog.exitLog();
        return contactEntry;
    }

    /**
     * @brief Method used for fetching the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @param deviceId : Device address.
     * @return ContactEntry : Returns the details of a single contact.
     */
    @Override
    public ContactEntry getContactEntry(int index, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index: " + index);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_ITEM_INDEX, index);
        ContactEntry contactEntry;
        List<ContactEntry> list = mContactsMap.get(deviceId);
        if (list != null && !list.isEmpty() && getContactHashMapCount(deviceId) > index
                && index > PhoneHmiConstants.INVALID_POSITION) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneBookModel_getContactEntry()_list.size() "
                    + list.size());
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_LIST_SIZE, list.size());
            contactEntry = list.get(index);
        } else {
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_LIST_NULL, index);
            contactEntry = new ContactEntry();
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneBookModel_getContactEntry()_name"
                + contactEntry.getContactName());
        return contactEntry;
    }

    /**
     * @brief Method used for fetching the conatct position on ABC jump 123 key press
     * @param deviceId : Device address.
     * @param countryCode : country code.
     * @return int : first digit position in list.
     */
    @Override
    public int getItemPositionForAbcJump123Key(String deviceId, int countryCode) {
        int position = PhoneConstants.INVALID_TYPE;
        List<ContactEntry> list = mContactsMap.get(deviceId);
        if (list != null && !list.isEmpty()) {
            for (int i = 0; i < list.size(); i++) {
                String name = getDisplayName(list.get(i), countryCode);
                if (name != null) {
                    if (Character.isDigit(name.trim().charAt(0))) {
                        position = i;
                        break;
                    } else if (Character.isLetter(name.trim().charAt(0))) {
                        //Setting invalid type if first char found to avoid long running loop
                        position = PhoneConstants.INVALID_TYPE;
                        break;
                    } else {
                        //Do nothing, else block added for resolving Sonarqube issue
                    }
                }
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.GET_CONTACT_POSITION_ABC_123_LIST_NULL_OR_EMPTY);
        }
        mLogUtility.info(PhoneHmiLogIds.GET_CONTACT_POSITION_ABC_123_POSITION, position);
        return position;
    }

    /**
     * @brief Method used for fetching the conatct position on ABC jump 123 key press
     * @param contactEntry : Contact details
     * @param countryCode : country code.
     * @return String : Contact name displaying on HU
     */
    private String getDisplayName(ContactEntry contactEntry, int countryCode) {
        String displayName = null;
        if (contactEntry != null) {
            displayName = PhoneUtilities.getDisplayNameFromRegion(
                    getMarketArea(), contactEntry.getContactName().getGivenName(),
                    contactEntry.getContactName().getFamilyName());
            mLogUtility.info(PhoneHmiLogIds.PBM_GET_DISPLAY_NAME_DEFAULT, displayName);
            // checking whether display name is available if not getting number and formatting to use as display name
            if (displayName != null && displayName.trim().length() == PhoneHmiConstants.START_POSITION
                    && !contactEntry.getContactNumbers().isEmpty() && contactEntry.getContactNumbers()
                    .get(PhoneHmiConstants.START_POSITION) != null) {
                displayName = contactEntry.getContactNumbers().get(PhoneHmiConstants.START_POSITION).getNumber();
                displayName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(countryCode, displayName);
                mLogUtility.info(PhoneHmiLogIds.PBM_GET_DISPLAY_NAME_ONLY_NUMBER, displayName);
                // checking whether display name is a number and formatting it.
            } else if (displayName != null && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, displayName)) {
                displayName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(countryCode, displayName);
                mLogUtility.info(PhoneHmiLogIds.PBM_GET_DISPLAY_NAME_AS_NUMBER, displayName);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,  "Display name is " + displayName);
            }
        }
        return displayName;
    }

    /**
     * @brief Method used to get the lastviewed screen id.
     * @return int : return lastviewed screen id.
     */
    @Override
    public int getLastViewedScreen() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mLastViewedScreenId : "
                + mLastViewedScreenId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SET_LAST_VIEWED_SCREEN_ID, mLastViewedScreenId);
        return mLastViewedScreenId;
    }

    /**
     * @brief Method used to keep the lastviewed screen id.
     * @param lastViewedScreenId : Lastviewed screen id.
     */
    @Override
    public void setLastViewedScreen(int lastViewedScreenId) {
        mLastViewedScreenId = lastViewedScreenId;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mLastViewedScreenId : "
                + mLastViewedScreenId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_GET_LAST_VIEWED_SCREEN_ID, mLastViewedScreenId);
    }

    /**
     * @brief Method used for setting the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @param contactEntry : Instance of ContactEntry.
     * @param deviceId : Device address.
     */
    @Override
    public void setContactData(int index, ContactEntry contactEntry, String deviceId) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SET_CONTACT_DATA_ID, deviceId);
        if (deviceId != null) {
            List<ContactEntry> list = mContactsMap.get(deviceId);
            if (list != null && !list.isEmpty() && getContactHashMapCount(deviceId) > index
                    && contactEntry != null) {
                list.set(index, contactEntry);
                mContactsMap.put(deviceId, list);
            }
        }
    }

    /**
     * @breif Method to get contact position.
     * @param deviceId : Device id of the contact.
     * @param contactId : Contact id of the contact.
     * @return int : Index of the contact.
     */
    @Override
    public int getContactPosition(String deviceId, int contactId) {
        TraceLog.entryLog();
        int index = PhoneHmiConstants.LIST_DEFAULT_POS;
        if (deviceId != null) {
            List<ContactEntry> dataList = mContactsMap.get(deviceId);
            if (dataList != null && !dataList.isEmpty()) {
                for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < dataList.size(); i++) {
                    if (dataList.get(i).getContactId() == contactId) {
                        index = i;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, contactId
                                + " index is " + index);
                        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MATCH_CONTACT_INDEX,
                                index);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " data list is null");
                mLogUtility.warn(PhoneHmiLogIds.PBML_GCP_DATA_LIST_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device id is null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_GCP_DVC_ID_NULL);

        }
        TraceLog.exitLog();
        return index;
    }

    /**
     * @brief Method to fetch all favorite contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @param profileId : User profile id on the connected phone.
     * @return  List&lt;FavoriteContactData&gt; : List of favorite contacts.
     */
    @Override
    public List<FavoriteContactData> getFavoriteContacts(String deviceId, String profileId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        List<FavoriteContactData> favoriteContactDataList;
        String deviceIdProfileId = deviceId;
        int pbapProfileStatus = getPbapProfileConnectionStatus(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pbapProfileStatus: " + pbapProfileStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_GET_PBAP_PROFILE_STATUS, pbapProfileStatus);
        // favorites is listed in favorites tab only if pbap status is connected.
        if (pbapProfileStatus == BluetoothProfile.STATE_CONNECTED) {
            if (mFavoriteContactDataMap.containsKey(deviceIdProfileId)) {
                favoriteContactDataList = mFavoriteContactDataMap.get(deviceIdProfileId);
            } else {
                favoriteContactDataList = mPhoneServiceInterface.getFavoriteContacts(deviceId, profileId);
                if (favoriteContactDataList != null) {
                    mFavoriteContactDataMap.put(deviceIdProfileId, favoriteContactDataList);
                }
            }
        } else {
            favoriteContactDataList = new ArrayList<>();
        }
        return new ArrayList<>(favoriteContactDataList);
    }

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    @Override
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData) {
        boolean status;
        TraceLog.entryLog();
        String deviceId = favoriteContactData.getDeviceId();
        String deviceIdProfileId = deviceId;
        if (mFavoriteContactDataMap != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceIdProfileId: "
                    + deviceIdProfileId + " mFavoriteContactDataMap: " + mFavoriteContactDataMap.toString());
            if (mFavoriteContactDataMap.containsKey(deviceIdProfileId)) {
                mFavoriteContactDataMap.remove(deviceIdProfileId);
            }
        }
        status = mPhoneServiceInterface.addFavoriteContact(favoriteContactData);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_ADD_FAVORITE_CONTACT_STATUS, status);
        TraceLog.exitLog();
        return status;
    }


    /**
     * @breif Method used to update DB  when favorite list is changed.
     * @param newPosition : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    @Override
    public void changeFavoriteContactListPosition(int newPosition, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        String deviceId = favoriteContactData.getDeviceId();
        String deviceIdProfileId = deviceId;
        if (mFavoriteContactDataMap.containsKey(deviceIdProfileId)) {
            mFavoriteContactDataMap.remove(deviceIdProfileId);
        }
        mPhoneServiceInterface.changeFavoriteContactListPosition(newPosition, favoriteContactData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    @Override
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        String deviceId = favoriteContactData.getDeviceId();
        String deviceIdProfileId = deviceId;
        if (mFavoriteContactDataMap.containsKey(deviceIdProfileId)) {
            mFavoriteContactDataMap.remove(deviceIdProfileId);
        }
        mPhoneServiceInterface.removeFavoriteContact(favoriteContactData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting connection status of the active device.
     * @return int : Returns the connection status of the profile.
     * @param deviceId : Represents the device id.
     */
    @Override
    public int getPbapProfileConnectionStatus(String deviceId) {
        TraceLog.entryLog();
        int connectionStatus = BluetoothProfile.STATE_DISCONNECTED;

        DeviceData activeDeviceData = mDeviceDetailsModel.getDeviceConnectionStatus(deviceId);

        if (activeDeviceData != null) {
            if (activeDeviceData.getProfileMap() != null) {
                connectionStatus = activeDeviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                        + activeDeviceData.toString() + "connectionStatus: " + connectionStatus);
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_GET_PBAP_CONNECTION_STATUS, connectionStatus);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Profile Map null: ");
                mLogUtility.warn(PhoneHmiLogIds.PBML_GPPCS_PRFL_MAP_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActiveDevicedata null: ");
            mLogUtility.warn(PhoneHmiLogIds.PBML_GPPCS_ACTV_DVC_DATA_NULL);
        }

        return connectionStatus;
    }

    /**
     * @brief Method used for getting contact list count.
     * @return int : Returns the contact list count
     * @param deviceId : Device Address.
     */
    @Override
    public int getContactsListCount(String deviceId) {
        int contactsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
        if (deviceId != null) {
            int contactsCountFromHashMap = getContactHashMapCount(deviceId);
            if (contactsCountFromHashMap == PhoneHmiConstants.NO_CONTACTS_COUNT && mPhoneServiceInterface != null) {
                int contactsCountFromService = mPhoneServiceInterface.getContactsListCount(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsCountFromService:"
                        + contactsCountFromService + "_deviceId_" + deviceId);
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_CONTACT_LIST_COUNT_FROM_SERVICE,
                        contactsCountFromService);
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_CONTACT_LIST_COUNT_DEVICE_ID,
                        deviceId);

                if (contactsCountFromService == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                    contactsCount = PhoneHmiConstants.NO_CONTACTS_COUNT;
                } else {
                    contactsCount = contactsCountFromService;
                }
            } else {
                contactsCount = contactsCountFromHashMap;
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_GCLC_DVC_ID_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ContactsCount:" + contactsCount);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_LIST_COUNT, contactsCount);
        return contactsCount;
    }

    /**
     * @brief Method used for getting contact list count from Contacts map.
     * @param deviceId : Device Address.
     * @return int : Returns the contact list count
     */
    @Override
    public int getContactsListHashMapCount(String deviceId) {
        return getContactHashMapCount(deviceId);
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();

        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the supported profile list change event
     *        from service.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        // Do nothing.
    }

    /**
     * @brief Method used for notifying active phone changed.
     * @param deviceId : Device Address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        if (mIStatusChangeListener != null) {
            mIStatusChangeListener.onActivePhoneChanged(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        // Need to implement
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_HFP_CONNECTION_STATUS, hfpStatus);
        if (hfpStatus != BluetoothProfile.STATE_CONNECTED) {
            onPbapConnectionStatusChanged(deviceId, BluetoothProfile.STATE_DISCONNECTED);
        }
        if (mIStatusChangeListener != null) {
            mIStatusChangeListener.onHfpConnectionStatusChanged(deviceId, hfpStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneBookModel_onHfpConnectionStatusChanged()_mIStatusChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_MODEL_STATUS_LISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(@NonNull String deviceId, @NonNull int pbapStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_PBAP_CHANGE_DEVICE_ID, deviceId);

        if (pbapStatus == BluetoothProfile.STATE_CONNECTED
                || pbapStatus == BluetoothProfile.STATE_DISCONNECTED) {

            boolean changeStatus = isPbapConnectionChanged(pbapStatus, deviceId);
            if (changeStatus) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus:" + pbapStatus);
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_PBAP_CONNECTION_STATUS_CHANGE, pbapStatus);
                switch (pbapStatus) {
                    case BluetoothProfile.STATE_CONNECTED:
                        updateContactsList();
                        break;

                    case BluetoothProfile.STATE_DISCONNECTED:
                        if (mFetchContactTask != null) {
                            if (mFetchContactTask.containsKey(deviceId)
                                    && mFetchContactTask.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                                mFetchContactTask.get(deviceId).cancel(true);
                            }
                            mFetchContactTask.remove(deviceId);
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds.PB_MODEL_FETCH_CONTACTS_LIST_FETCH_TASK_NULL);
                        }
                        // cancel and remove fetch search list task from mFetchSearchListTaskMap
                        if (mFetchSearchListTaskMap != null && mFetchSearchListTaskMap.containsKey(deviceId)) {
                            if (mFetchSearchListTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                                mFetchSearchListTaskMap.get(deviceId).cancel(true);
                            }
                            mFetchSearchListTaskMap.remove(deviceId);
                        } else {
                            // do nothing
                        }
                        ImageThreadLoader.getInstance().clearTasks(true);
                        List<ContactEntry> list = mContactsMap.remove(deviceId);
                        if (list != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceId
                                    + " " + "removed from mContactsMap");
                            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_DEVICE_ID_REMOVED_FROM_CONTACTMAP, deviceId);
                        }
                        if (mDownloadStateMap.containsKey(deviceId)) {
                            mDownloadStateMap.remove(deviceId);
                        }
                        if (mPbFetchStatusMap != null
                                && mPbFetchStatusMap.containsKey(deviceId)) {
                            mPbFetchStatusMap.remove(deviceId);
                        }
                        //if pbap is disconnected, favorites of that device are removed from map.
                        if (mFavoriteContactDataMap.containsKey(deviceId)) {
                            mFavoriteContactDataMap.remove(deviceId);
                        }
                        break;

                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Default case handled");
                        break;
                }
            }
            DeviceData deviceData = mDeviceDetailsModel.getDeviceConnectionStatus(deviceId);
            if (deviceData != null && deviceData.getProfileMap() != null) {
                HashMap<Integer, Integer> profileStatusHashMap = deviceData.getProfileMap();
                profileStatusHashMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, pbapStatus);
                deviceData.setProfileMap(profileStatusHashMap);

                if (mIStatusChangeListener != null) {
                    mIStatusChangeListener.onPbapStateChanged(deviceData);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "PhoneBookModel_onPbapConnectionStatusChanged()_mIStatusChangeListener is null!");
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_MODEL_PBAP_CHANGE_STATUS_LISTENER_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceData is null!");
                mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_MODEL_PBAP_CHANGE_DEVICE_PROFILE_DATA_NULL);
            }

        } else {
            //do nothing
            //Only connected and disconnected status needed. All other intermediate states are by-passed
        }
        mPbapStatusMap.put(deviceId, pbapStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when A2dp connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    @Override
    public void onA2dpConnectionStatusChanged(String deviceId, int a2dpStatus) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : AVRCP status.
     */
    @Override
    public void onAvrcpConnectionStatusChanged(String deviceId, int avrcpStatus) {
        // Do nothing.
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        if (mCacheStatusMap.containsKey(deviceId)) {
            mCacheStatusMap.remove(deviceId);
        }
        ImageThreadLoader.getInstance().clearTasks(true);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onDeviceDeletion deviceId:" + deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_DEVICE_DELETION_DEV_ID, deviceId);
        if (mContactsMap != null && mContactsMap.contains(deviceId)) {
            mContactsMap.remove(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onDeviceDeletion, No device in mContactsMap");
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_DEVICE_DELETION_NO_DEVICE_IN_MAP);
        }

    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
            profileType) {
        // Do nothing.
    }

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        //Do nothing.
    }

    /**
     * Method used for notifying contacts list changes.
     * @param deviceId : Represents the device id.
     * @param contactsListSize : Represents the contacts list size.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactsListSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId"
                + deviceId + "contactsListSize" + contactsListSize);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_LIST_SIZE_CHANGE, contactsListSize);
        mContactsMap.put(deviceId, new ArrayList<>());
        mEmptyContactDetails.clear();
        Boolean status = getPhoneDataDownloadStatus(deviceId)
                && contactsListSize > PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        mCacheStatusMap.put(deviceId, status);
        if (mFetchContactTask != null && mFetchContactTask.containsKey(deviceId)
                && mFetchContactTask.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
            mFetchContactTask.get(deviceId).cancel(true);
            mFetchContactTask.remove(deviceId);
        } else {
            mLogUtility.info(PhoneHmiLogIds.PB_MODEL_NOTIFY_CONTACTS_LIST_CHANGED_FETCH_TASK_NULL);
        }
        fetchContactsList(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying search finished status.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     * @param searchType : Represents the search type.
     */
    @Override
    public void notifySearchFinished(String deviceId, String searchText, int searchResultCount,
                                     int searchType) {
        TraceLog.entryLog();
        int searchCount = searchResultCount;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchType " + searchType
                + "__searchText " + searchText + "__searchResultCount " + searchCount);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_SEARCH_FINISHED_TEXT, searchText, Log.INFO);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SEARCH_RESULT_COUNT,
                new Integer[]{searchResultCount, searchType});
        if (searchType == SearchType.SEARCH_BY_NUMBER) {
            List<ContactEntry> searchList;
            String displayName = PhoneHmiConstants.STRING_EMPTY;
            String phoneNumber = PhoneHmiConstants.STRING_EMPTY;
            if (searchText.equals(getKeypadNumber()) && searchCount
                    == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                searchList = mPhoneServiceInterface.getSearchList(deviceId,
                        searchText, SearchType.SEARCH_BY_NUMBER,
                        PhoneHmiConstants.DEFAULT_INDEX_ZERO, PhoneHmiConstants.DEFAULT_INDEX_ZERO);
                if (searchList != null && !searchList.isEmpty()) {
                    displayName = searchList
                            .get(PhoneHmiConstants.DEFAULT_INDEX_ZERO).getContactName().getDisplayName();
                    if ((displayName == null) || (displayName.equals(PhoneHmiConstants.STRING_EMPTY))) {
                        displayName = phoneNumber;
                    } else {
                        //do nothing
                    }
                    phoneNumber = searchList.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                            .getContactNumbers().get(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                            .getNumber();
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " searchList is empty or null ");
                }

            } else {
                searchCount = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayName " + displayName
                    + "__phoneNumber " + phoneNumber + "_searchResultCount " + searchCount);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_CONTACT_SEARCH_DISPLAY_NAME,
                    displayName, Log.INFO);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_CONTACT_SEARCH_DISPLAY_NUMBER,
                    phoneNumber, Log.INFO);
            if (mIStatusChangeListener != null) {
                mIStatusChangeListener.notifyKeypadSearchResult(displayName, phoneNumber,
                        searchText, searchCount);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneBookModel_notifySearchFinished  ()_mIStatusChangeListener is null");
                mLogUtility.warn(PhoneHmiLogIds.PBML_NSF_MIS_STATUS_CHNG_LSTNR_NULL);
            }
        } else if (searchType == SearchType.SEARCH_BY_NAME) {
            mSearchResultMap.remove(searchText);
            mSearchResultMap.put(searchText, new ArrayList<ContactEntry>());
            fetchSearchResult(searchText, deviceId);
        } else {
            //Do nothing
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId_" + deviceId
                + "_downloadState_" + downloadState);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_DOWNLOAD_STATE, downloadState);
        mDownloadStateMap.put(deviceId, downloadState);
        if (mIStatusChangeListener != null) {
            mIStatusChangeListener.notifyDownloadStateChanged(deviceId, downloadState);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneBookModel_notifyDownloadStateChanged()_mIStatusChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_NDSC_MIS_STATUS_CHNG_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
        if (mIStatusChangeListener != null) {
            mIStatusChangeListener.notifyEmergencyNumberChanged(emergencyNumbers);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneBookModel_notifyEmergencyNumberChanged()_mIStatusChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_NENC_MIS_STATUS_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief Method used for notifying market type change.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeChanged(int marketType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mMarketArea :" + mMarketArea + " " + "marketType : " + marketType);
        //validate market area updation is different from the existing value.
        if (mIStatusChangeListener != null && mMarketArea != marketType) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_NEW_MARKET_TYPE, marketType);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneBookModel updated with marketType :"
                    + marketType);
            mMarketArea = marketType;
            mIStatusChangeListener.notifyMarketTypeChanged(marketType);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Market Type is not Changed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a connection to the Service has been established.
     */
    @Override
    public void onBindSuccess() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onBindSuccess");
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_ON_BIND_SUCCESS);
        updateContactsList();
        //fetching contacts for the first time after any crash/ANR.
        fetchContactListOnBindSuccess();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set service reference.
     */
    @Override
    public void onRebindSuccess() {
        TraceLog.entryLog();
        //Do Nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactsList : List of updated favorites.
     */
    @Override
    public void onFavoritesContactsChanged(String deviceId, ArrayList<FavoriteContactData>
            favoriteContactsList) {
        TraceLog.entryLog();
        if (favoriteContactsList != null) {
            if (mIStatusChangeListener != null) {
                String deviceIdProfileId = deviceId;
                ArrayList<FavoriteContactData> favList = new ArrayList<>(favoriteContactsList);
                if (mFavoriteContactDataMap != null) {
                    mFavoriteContactDataMap.put(deviceIdProfileId, favList);
                }
                mIStatusChangeListener.onFavoriteContactsChanged(deviceId, favList);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneBookModel_onFavoritesContactsChanged()_mIStatusChangeListener is null");
                mLogUtility.warn(PhoneHmiLogIds.PBML_OFCC_MIS_STATUS_CHNG_LSTNR_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Favorite list empty ");
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FAVORITE_LIST_EMPTY);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method used for update PhoneBook contact data.
     * @param favoriteContactData : hashcode of the contact.
     * @param deviceId : Device address.
     * @param isFavorite : True if is favorite else false.
     */
    @Override
    public void updatePhoneBookData(FavoriteContactData favoriteContactData, String deviceId, boolean isFavorite) {
        if (deviceId != null && favoriteContactData != null) {
            List<ContactEntry> cachedContactsList = mContactsMap.get(deviceId);
            int contactPosition;
            contactPosition = mPhoneServiceInterface.getContactListPosition(favoriteContactData.getContactId());
            if (contactPosition != PhoneHmiConstants.INVALID_POSITION && cachedContactsList != null
                    && contactPosition < cachedContactsList.size()) {
                ContactEntry data = cachedContactsList.get(contactPosition);
                if (data != null && data.getContactNumbers() != null) {
                    if (data.getContactNumbers().isEmpty()) {
                        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_LIST_EMPTY);
                    } else {
                        for (ContactNumber number : data.getContactNumbers()) {
                            if (number.getNumber().equals(favoriteContactData.getContactNumber())
                                    && number.getType() == favoriteContactData.getContactType()
                                    && data.getContactId() == favoriteContactData.getContactId()) {
                                int numPosition = data.getContactNumbers().indexOf(number);
                                number.setFavorite(isFavorite);
                                data.getContactNumbers().set(numPosition, number);
                                cachedContactsList.set(contactPosition, data);
                                mContactsMap.put(deviceId, cachedContactsList);
                                break;
                            }
                        }

                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_UPDATE_PHONEBOOK_DATA_NULL,
                            "PhoneBookModel.updatePhoneBookData.data or data.getContactNumbers()"
                                    + " is null");
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Recent list is empty");
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_RECENT_LIST_EMPTY);

            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId or favoriteContactData is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_UPDATE_PHONEBOOK_DEVICE_ID_NULL,
                    "PhoneBookModel.updatePhoneBookData.deviceId or favoriteContactData is null");
        }
    }

    /**
     * @brief Method used for update Phonebook contact data with shortcut flag.
     *  @param favoriteContactData : favoriteContactData.
     * @param deviceId : Device address.
     * @param isShortcut : True if is favorite else false.
     */
    @Override
    public void updateShortcutFlag(FavoriteContactData favoriteContactData, String deviceId, boolean isShortcut) {
        if (deviceId != null && favoriteContactData != null) {
            List<ContactEntry> cachedContactsList = mContactsMap.get(deviceId);
            int contactPosition;
            contactPosition = mPhoneServiceInterface.getContactListPosition(favoriteContactData
                    .getContactId());
            if (cachedContactsList != null && !cachedContactsList.isEmpty()
                    && contactPosition != PhoneHmiConstants.INVALID_POSITION
                    && contactPosition <= cachedContactsList.size()) {
                ContactEntry data = cachedContactsList.get(contactPosition);
                if (data != null && data.getContactNumbers() != null) {
                    if (data.getContactNumbers().isEmpty()) {
                        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_LIST_EMPTY);
                    } else {
                        for (ContactNumber number : data.getContactNumbers()) {
                            if (number.getNumber().equals(favoriteContactData.getContactNumber())
                                    && number.getType() == favoriteContactData.getContactType()
                                    && data.getContactId() == favoriteContactData.getContactId()) {
                                int numPosition = data.getContactNumbers().indexOf(number);
                                number.setShortcut(isShortcut);
                                data.getContactNumbers().set(numPosition, number);
                                cachedContactsList.set(contactPosition, data);
                                mContactsMap.put(deviceId, cachedContactsList);
                                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_UPDATE_SHORTCUT_SUCCESSFUL_DEVICE_ID,
                                        deviceId);
                                PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                                .PHONE_BOOK_MODEL_UPDATE_SHORTCUT_SUCCESSFUL_CONTACT,
                                        number.getNumber(), Log.INFO);
                                break;
                            }
                        }
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_UPDATE_SHORTCUT_DATA_NULL,
                            "PhoneBookModel.updateShortcutFlag.data or data.getContactNumbers()"
                                    + " is null");
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PBML_USF_FVRT_CONTACT_DATA_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteContactData list is empty");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_RECENT_LIST_EMPTY);

        }
    }

    /**
     * @brief This method will be invoked when active phone change is changed
     *        during call.
     * @param deviceId : Device address.
     */
    @Override
    public void setActivePhoneOnCall(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id: " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_ACTIVE_DEVICE_ON_CALL_ID, deviceId);
        if (mCallDetailsModel != null) {
            List<CallData> callList = mCallDetailsModel.getCurrentCalls();
            if (callList != null && !callList.isEmpty()) {
                mChangedDeviceId = deviceId;
                new Thread(mNotifyRunnable).start();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set active phone when missed call notification is clicked
     * @param deviceId :  represents the device id.
     */
    @Override
    public void setActivePhoneOnMissedCall(String deviceId) {
        if (deviceId != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_ACTIVE_DEVICE_ON_MISSED_CALL, deviceId);
            mChangedDeviceId = deviceId;
            new Thread(mNotifyRunnable).start();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_SAPOMC_DVC_ID_NULL);
        }
    }

    /**
     * @brief Method used for getting the search result count.
     */
    @Override
    public int getSearchResultCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getSearchResultCount(mEditFieldSearchText);
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    @Override
    public List<AbcSectionIndex> getAbcSectionIndex(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getAbcSectionIndex(deviceId);
    }

    /**
     * @brief Method to get available characters for abc jump keyboard
     * @param deviceId : Represents the device id
     * @return {@List 0f String} : List of characters
     */
    @Override
    public List<String> getAbcKeyboardCharList(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getAbcKeyboardCharList(deviceId);
    }


    /**
     * @brief Method used for fetching the single search entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getSearchData(int index) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "index: " + index);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_ID, index);
        ContactEntry contactEntry;
        List<ContactEntry> list = mSearchResultMap.get(mEditFieldSearchText);
        if (list != null  && !list.isEmpty() && list.size() > index
                && index > PhoneHmiConstants.INVALID_POSITION) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneBookModel_getSearchData()_list.size() " + list.size());
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SEARCH_RESULT_LIST, list.size());
            contactEntry = list.get(index);
        } else {
            contactEntry = new ContactEntry();
        }

        TraceLog.exitLog();
        return contactEntry;
    }

    /**
     * @Breif Method to get set bundle details  of contact info fragment.
     * @param bundle : data of contact details.
     */
    @Override
    public void setContactInfoBundle(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null) {
            mContactInfoDetails = bundle;
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get Contact Info details.
     * @return Bundle : return contact details.
     */
    @Override
    public Bundle getContactInfoBundle() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mContactInfoDetails;
    }

    /**
     * @brief Method used for setting keypad title text.
     * @param text : Represents the keypad title text.
     */
    @Override
    public void setKeypadTitleText(String text) {
        TraceLog.entryLog();
        mKeypadTitleText = text;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadTitleText : "
                + mKeypadTitleText);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SET_KEYPAD_TITLE_TEXT, mKeypadTitleText);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting keypad title text.
     * @return String : Returns the keypad title text.
     */
    @Override
    public String getKeypadTitleText() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadTitleText : "
                + mKeypadTitleText);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_GET_KEYPAD_TITLE_TEXT, mKeypadTitleText);
        TraceLog.exitLog();
        return mKeypadTitleText;
    }

    /**
     * @brief Method used for setting keypad number.
     * @param number : Represents the keypad number.
     */
    @Override
    public void setKeypadNumber(String number) {
        TraceLog.entryLog();
        mKeypadNumber = number;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadNumber_"
                + mKeypadNumber);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_SET_KEYPAD_NUMBER, mKeypadNumber, Log.INFO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting keypad number.
     * @return String : Returns the keypad number.
     */
    @Override
    public String getKeypadNumber() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadNumber_"
                + mKeypadNumber);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_BOOK_GET_KEYPAD_NUMBER,
                mKeypadNumber, Log.INFO);
        TraceLog.exitLog();
        return mKeypadNumber;
    }

    /**
     * @brief Method used for getting the contact list count from provider.
     * @param deviceId : Device address.
     * @return int : contacts count.
     */
    @Override
    public int getContactsCountFromProvider(String deviceId) {
        int contactsCountFromProvider = mPhoneServiceInterface.getContactsCountFromProvider(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsCountFromProvider:"
                + contactsCountFromProvider);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACTS_COUNT_FROM_PROVIDER, contactsCountFromProvider);
        return contactsCountFromProvider;
    }

    /**
     * @brief Method to get emergency numbers.
     * @return  List&lt;String&gt; : emergency number list.
     */
    @Override
    public List<String> getEmergencyNumbers() {
        TraceLog.entryLog();
        if (mEmergencyNumbers == null || mEmergencyNumbers.isEmpty()) {
            if (mPhoneServiceInterface != null) {
                List<String> emergencyNumbers = mPhoneServiceInterface.getEmergencyNumbers();
                mEmergencyNumbers = emergencyNumbers;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneBookModel_getEmergencyNumbers()_PhoneServiceInterface is null");
                mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_MODEL_GET_EMERGENCY_NUMBERS_NON_EMPTY,
                        "PhoneBookModel.getEmergencyNumbers.mPhoneServiceInterface is null");
            }
        }
        TraceLog.exitLog();
        return new ArrayList<>(mEmergencyNumbers);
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
        EditEmergencyTowingPopupHandler editEmergencyTowingPopupHandler;
        editEmergencyTowingPopupHandler = new EditEmergencyTowingPopupHandler(context, callType,
                deviceId);
        mReceiptId =  editEmergencyTowingPopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "EditTowEmergencyPopup: Receipt No - " + mReceiptId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_EDIT_EMERGENCY_POPUP_RECEIPT_NUMBER, mReceiptId);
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
        ResetToDefaultEmergencyTowPopupHandler resetToDefaultFavoritePopupHandler;
        resetToDefaultFavoritePopupHandler =
                new ResetToDefaultEmergencyTowPopupHandler(context, callType, deviceId);
        mReceiptId =  resetToDefaultFavoritePopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ResetToDeafaultPopup: Receipt No - " + mReceiptId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_DEFAULT_POPUP_RECEIPT_NUMBER, mReceiptId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for checking whether the contacts are already
     *        downloaded.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contacts are already downloaded
     */
    @Override
    public boolean getPhoneDataDownloadStatus(String deviceId) {
        boolean downloadStatus = false;
        if (mPhoneServiceInterface != null) {
            downloadStatus =  mPhoneServiceInterface.getPhoneDataDownloadStatus(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneBookModel_getPhoneDataDownloadStatus ()_PhoneServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_MODEL_GET_PHONE_DOWNLOAD_STATUS_REFERENCE_NULL);
        }
        StringBuilder log = new StringBuilder();
        log.append(" downloadStatus").append(":").append(downloadStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_GET_PHONE_DOWNLOAD_STATUS, log.toString());
        return downloadStatus;
    }

    /**
     * @brief function is used reset emergency/tow number.
     * @param callType : emergency/tow.
     */
    @Override
    public void resetEmergencyNumber(int callType) {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.resetEmergencyNumber(callType);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneBookModel_resetEmergencyNumber()_PhoneServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_REN_MPHN_SRVC_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used update emergency/tow number.
     * @param callType : callType emergency/tow.
     * @param number : emergency/tow number.
     */
    @Override
    public void updateEmergencyTowNumber(int callType, String number) {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.updateEmergencyTowNumber(callType, number);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PhoneBookModel_updateEmergencyTowNumber()_PhoneServiceInterface is null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_UETN_MPHN_SRVC_INTERFACE_NULL);
        }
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
        EditNumberDialpadDialogFragment editNumberDialpadDialogFragment;
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
            String number = mEmergencyNumbers.get(callType);
            FragmentManager fm = ((FragmentActivity) context).getSupportFragmentManager();
            editNumberDialpadDialogFragment =
                    EditNumberDialpadDialogFragment.getInstance(number, callType, deviceId);
            editNumberDialpadDialogFragment.show(fm, DIALOG);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency number list is empty");
            mLogUtility.warn(PhoneHmiLogIds.PBML_SDPP_EMRGNCY_NMBR_LIST_EMPTY);
        }
        TraceLog.exitLog();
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
        EndCallAndDialPopupHandler endCallAndDialPopupHandler = new EndCallAndDialPopupHandler(context,
                calldata, phoneNumber, deviceId);
        int receiptId = endCallAndDialPopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CallEndPopup: Receipt No - " + receiptId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CALL_END_POPUP, receiptId);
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
        TraceLog.exitLog();
        return mPhoneServiceInterface.requestNextAvailableKeys(deviceId, searchText);
    }

    /*
     * @brief Method used to show favorite confirmation popup.
     * @param context :  Instance of context
     * @param isFavorite : True if is favorite else false
     * @param favoriteContactData : Instance of FavoriteContactData
     */
    @Override
    public void showFavoriteConfirmationPopup(Context context, boolean isFavorite,
                                              FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        FavoriteConfirmationPopupHandler favoriteConfirmationPopupHandler =
                new FavoriteConfirmationPopupHandler(context, isFavorite, favoriteContactData);
        mReceiptId = favoriteConfirmationPopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "FavoriteConfirmationPopupHandler: Receipt No - " + mReceiptId);
        mLogUtility.info(PhoneHmiLogIds.FAVORITE_CONFIRMATION_POPUP_RECEIPT_NUMBER, mReceiptId,
                "mReceiptId = " + mReceiptId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get shortcut data.
     * @param shortcutId : Id of shortcut.
     * @return FavoriteContactData : Shortcut data.
     */
    @Override
    public FavoriteContactData getShortcut(String shortcutId) {
        return mPhoneServiceInterface.getShortcut(shortcutId);
    }

    /**
     * @brief Method to remove shortcut.
     * @param shortcutId : Id of shortcut to be deleted.
     */
    @Override
    public void removeShortcut(String shortcutId) {
        mPhoneServiceInterface.removeShortcut(shortcutId);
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
        return mPhoneServiceInterface.getShortcutContacts(deviceId);
    }

    /**
     * @brief Method used for getting the market Type.
     * @return int : Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        if (mMarketArea == PhoneHmiConstants.INVALID_TYPE) {
            if (mPhoneServiceInterface != null) {
                mMarketArea = mPhoneServiceInterface.getMarketArea();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType: "
                        + mMarketArea);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            }
        } else  {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType" + mMarketArea);
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MARKET_TYPE, mMarketArea);
        TraceLog.exitLog();
        return mMarketArea;
    }

    /**
     * @brief Method used for fetching contacts hashmap count.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts hashmap count.
     */
    private int getContactHashMapCount(String deviceId) {
        int size = PhoneHmiConstants.LIST_SIZE_ZERO;
        if (deviceId != null) {
            List<ContactEntry> list = mContactsMap.get(deviceId);
            if (list != null && !list.isEmpty()) {
                size = list.size();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId null");
            mLogUtility.warn(PhoneHmiLogIds.PBML_GCHMC_DVC_ID_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contacts count: " + size);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_HASHMAP_COUNT, size);
        return size;
    }

    /**
     * @brief Function to check whether the connection status and download data
     */
    private void updateContactsList() {
        TraceLog.entryLog();
        String deviceId = mDeviceServiceInterface.getActivePhoneId();
        int state = getPbapProfileConnectionStatus(deviceId);
        TraceLog.log("state " + state);
        if (state == BluetoothProfile.STATE_CONNECTED) {
            List<DeviceData> list = mDeviceDetailsModel.getConnectedDevices(
                    PhoneHmiConstants.KEY_PBAP_PROFILE);
            if (list != null && !list.isEmpty()) {
                for (DeviceData deviceData : list) {
                    mPbFetchStatusMap.putIfAbsent(deviceData.getDeviceId(), false);
                    if (null == mContactsMap.get(deviceData.getDeviceId())) {
                        mContactsMap.put(deviceData.getDeviceId(), new ArrayList<ContactEntry>());
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceId()
                                + " is already available");
                        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_ALREADY_AVAILABLE_DEVICE_ID,
                                deviceData.getDeviceId());
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " list is" + list);
                mLogUtility.warn(PhoneHmiLogIds.PBML_UCL_LIST_NULL_OR_EMPTY);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid state " + state);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method to fetch contacts for first time.
     */
    private void fetchContactListOnBindSuccess() {
        TraceLog.entryLog();
        String deviceId = mDeviceServiceInterface.getActivePhoneId();
        if (deviceId != null) {
            boolean downloadStatus = getPhoneDataDownloadStatus(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "fetchContactListForFirstTime deviceId : "
                    + deviceId + " downloadStatus : " + downloadStatus);
            mLogUtility.info(PhoneHmiLogIds.PBM_FETCH_CONTACT_LIST_FOR_FIRST_TIME_DEVICE_ID, deviceId);
            mLogUtility.info(PhoneHmiLogIds.PBM_FETCH_CONTACT_LIST_FOR_FIRST_TIME_DOWNLOAD_STATUS,
                    downloadStatus);
            // Contact list is fetched when phone hmi is up after any crash/ANR.
            if (downloadStatus) {
                fetchContactsList(deviceId);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.PBM_FCL_ON_BIND_SUCCESS_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get contacts list from service.
     * @param deviceId : Represents the device id.
     */
    private void fetchContactsList(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_FETCH_CONTACT_DEVID, "deviceId "
                + deviceId);
        int fetchContactCountList;
        List<ContactEntry> list = mContactsMap.get(deviceId);
        if (list != null && list.size() < PhoneHmiConstants.MAX_FETCH_COUNT) {
            int contactsCount = mPhoneServiceInterface.getContactsListCount(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsCount:" + contactsCount);
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_COUNT_AFTER_FETCHING, contactsCount);
            if (contactsCount > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                if (contactsCount > PhoneHmiConstants.MAX_FETCH_COUNT) {
                    fetchContactCountList = PhoneHmiConstants.MAX_FETCH_COUNT;
                } else {
                    fetchContactCountList = contactsCount;
                }
                if (mFetchContactTask != null) {
                    if (mFetchContactTask.containsKey(deviceId)
                            && mFetchContactTask.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                        mFetchContactTask.get(deviceId).cancel(true);
                        mFetchContactTask.remove(deviceId);
                    }
                    mFetchContactTask.put(deviceId, new FetchContactTask());
                    mFetchContactTask.get(deviceId).execute(deviceId,
                            String.valueOf(PhoneHmiConstants.NO_CONTACTS_COUNT),
                            String.valueOf(fetchContactCountList),
                            String.valueOf(contactsCount));
                } else {
                    mLogUtility.info(PhoneHmiLogIds.PB_MODEL_FETCH_CONTACTS_LIST_FETCH_TASK_NULL);
                }
            } else {
                // remove favorites from favorite map if contacts are not downloaded.
                if (mFavoriteContactDataMap.containsKey(deviceId)) {
                    mFavoriteContactDataMap.remove(deviceId);
                }
                // notify views with zero contacts count
                if (mIStatusChangeListener != null) {
                    mIStatusChangeListener.notifyContactsListChanged(deviceId, PhoneHmiConstants.NO_CONTACTS_COUNT);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " contactsCount " + contactsCount);
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_NO_CONTACTS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for fetching search result.
     * @param searchText : Represents the search text.
     */
    private void fetchSearchResult(String searchText, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchText " + searchText);
        int searchResultCount;
        int fetchedSearchResultCount;
        searchResultCount = mPhoneServiceInterface.getSearchResultCount(searchText);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchResultCount:" + searchResultCount);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SEARCH_RESULT_COUNT_AFTER_FETCHING, searchResultCount);
        if ((searchResultCount > PhoneHmiConstants.NO_CONTACTS_COUNT)) {
            if (searchResultCount > PhoneHmiConstants.MAX_FETCH_COUNT) {
                fetchedSearchResultCount = PhoneHmiConstants.MAX_FETCH_COUNT;
            } else {
                fetchedSearchResultCount = searchResultCount;
            }

            // cancel fetch search list task if already running and start as new one
            if (mFetchSearchListTaskMap != null) {
                if (mFetchSearchListTaskMap.containsKey(deviceId)
                        && mFetchSearchListTaskMap.get(deviceId).getStatus() != AsyncTask.Status.FINISHED) {
                    mFetchSearchListTaskMap.get(deviceId).cancel(true);
                } else {
                    // Do nothing
                }
                mFetchSearchListTaskMap.put(deviceId, new FetchSearchList());
                mFetchSearchListTaskMap.get(deviceId).execute(searchText,
                        String.valueOf(PhoneHmiConstants.NO_CONTACTS_COUNT),
                        String.valueOf(fetchedSearchResultCount),
                        deviceId);
            }

        } else {
            if (mIStatusChangeListener != null) {
                mIStatusChangeListener.notifyKeyboardSearchResult(PhoneHmiConstants.NO_CONTACTS_COUNT, searchText);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PBML_FSR_MIS_STATUS_CHNG_LSTNR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " searchResultCount "
                    + searchResultCount);
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SEARCH_RESULT_COUNT_WHEN_NO_CONTACTS, searchResultCount);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        if (mPersonalActStatusChangeListener != null) {
            mPersonalActStatusChangeListener.onPersonalAccountStatusChanged(updateStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_OPASC_MPRSNL_ACT_STATUS_CHNG_LSTNR_INSTANCE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the rebind status
     */
    @Override
    public void rebindSuccessDeviceManager() {
        //DO nothing
    }

    /**
     * @brief Method used to notify the rebind status
     */
    @Override
    public void rebindSuccessPhoneService() {
        //Do nothing
    }

    /**
     * @brief Function used to notify the call status changes.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList == null || callDataList.isEmpty()) {
            mGetContactNameFromNumber.clear();
            mEmptyContactDetails.clear();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call duration changes.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void callDurationChanged(int callId, long duration) {
        //do nothing
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        //do nothing
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //do nothing.
    }


    /** @brief Method to notify the device dnd status.
     * @param status : represents the dnd status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        if (mMissedCallAndDndAlertListener != null) {
            mMissedCallAndDndAlertListener.notifyDndStatusChanged(status, deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneBookModel notifyDndStatusChanged");
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_NDSC_MMISSED_CALL_AND_DND_ALERT_LSTNR_NULL);
        }
    }

    /**
     * @brief Method to notify missed call count on dnd mode.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        if (mMissedCallAndDndAlertListener != null) {
            mMissedCallAndDndAlertListener.notifyMissedCallCounterChanged(count, deviceId);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_NMCCC_MMISSED_CALL_AND_DND_ALERT_LSTNR_NULL);
        }
    }

    /**
     * @brief AsyncTask class for fetch contacts.
     */
    private class FetchContactTask extends AsyncTask<String, Void, Void> {

        /**
         * Represents the device id.
         */
        String mDeviceId;

        /**
         * Variable for storing contact list count
         */
        int mContactsListCount;

        /**
         * @brief Method used to get contacts List.
         * @param strings : Array of strings which contains deviceId,
         *               startIndex,endCount respectively.
         */
        @Override
        protected Void doInBackground(String[] strings) {
            TraceLog.entryLog();
            mDeviceId = strings[PhoneHmiConstants.DEFAULT_INDEX_ZERO];
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCH_DOING_BACKGROUND_DEV_ID, mDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FetchContactTask doInBackground"
                    + " called " + " mDeviceId:" + mDeviceId);
            int startIndex = Integer.parseInt(strings[PhoneHmiConstants.DEFAULT_INDEX_ONE]);
            int endCount = Integer.parseInt(strings[PhoneHmiConstants.DEFAULT_INDEX_TWO]);
            mContactsListCount = Integer.parseInt(strings[PhoneHmiConstants.DEFAULT_INDEX_THREE]);
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCH_CONTACTS_DETAILS,
                    new Integer[]{startIndex, endCount, mContactsListCount});
            int fetchContactsCount;
            List<ContactEntry> contactEntries = new ArrayList<>();
            do {
                // do nothing if this task was cancelled before it completed normally
                if (!isCancelled()) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " deviceId: " + mDeviceId
                                    + " startIndex " + startIndex + " endCount " + endCount);
                    contactEntries.addAll(mPhoneServiceInterface.getContactsList(mDeviceId, startIndex,
                            endCount));
                    mContactsMap.put(mDeviceId, contactEntries);
                    fetchContactsCount = mContactsMap.get(mDeviceId).size();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " fetchContactsCount_" + fetchContactsCount
                            + "_contactsListCount_" + mContactsListCount);
                    startIndex = fetchContactsCount;
                    int remainingCount = mContactsListCount - fetchContactsCount;
                    // Hundred contacts are always fetched from service when remaining count
                    // is greater than hundred.

                    if (remainingCount > PhoneHmiConstants.MAX_FETCH_COUNT) {
                        remainingCount = PhoneHmiConstants.MAX_FETCH_COUNT;
                    }
                    endCount = remainingCount + fetchContactsCount;
                } else {
                    mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCH_CONTACTS_DETAILS_TASK_CANCELLED);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "FetchContactTask task cancelled while running");
                }
            } while (!mContactsMap.isEmpty() && mContactsMap.get(mDeviceId) != null
                    && mContactsMap.get(mDeviceId).size() < mContactsListCount
                    && getPbapProfileConnectionStatus(mDeviceId) == BluetoothProfile.STATE_CONNECTED
                    && !isCancelled());

            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief This method is called after doInBackground method completes processing.
         * @param param : Result from doInBackground method.
         */
        @Override
        protected void onPostExecute(Void param) {
            super.onPostExecute(param);
            TraceLog.entryLog();
            List<ContactEntry> contactEntryList = mContactsMap.get(mDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactEntryList_"
                    + contactEntryList.size());
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_CONTACT_LIST_SIZE_FETCHED,
                    contactEntryList.size());
            ImageThreadLoader.getInstance().clearTasks(true);
            if (contactEntryList.size()
                    == mContactsListCount && mIStatusChangeListener != null) {
                //clear mFavoriteContactDataMap, to fetch the latest favorite contact list
                // as the part of contacts changed event
                if (mFavoriteContactDataMap.containsKey(mDeviceId)) {
                    mFavoriteContactDataMap.remove(mDeviceId);
                }
                //mIStatusChangeListener.notifyContactsListDownloadComplete(mDeviceId, mContactsMap.size());
                StringBuilder log = new StringBuilder();
                log.append(mDeviceId).append(",").append(contactEntryList.size());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "FetchContactTask onPostExecute:" + log.toString());
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCH_POST_EXECUTE_NOTIFY_CONTACT_LIST, log.toString());
                mIStatusChangeListener.notifyContactsListChanged(mDeviceId, contactEntryList.size());
                //While contact list downloaded, inform the PhoneShortcutManager  for update the
                //shortcuts with enable or disabled state
                PhoneShortcutManager.getInstance().onContactListDownloadComplete(mDeviceId);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PBML_OPE_LIST_SIZE_NOT_EQLS_PRVDR_OR_MIS_STATUS_CHNG_LSTNR_NULL);
            }

            // remove fetch recents task from mFetchContactTask when the task is finished
            if (mFetchContactTask != null && mFetchContactTask.get(mDeviceId) != null) {
                mFetchContactTask.remove(mDeviceId);
            }
            mLogUtility.info(PhoneHmiLogIds.PBM_FETCH_CONTACT_TASK_ON_POST_EXECUTE_DEVICE_ID, mDeviceId);
            mPbFetchStatusMap.put(mDeviceId, true);
            //notifying the fetch complete of the connected device.
            notifyFetchComplete();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief AsyncTask class for fetch search result.
     */
    private class FetchSearchList extends AsyncTask<String, Void, Void> {

        /**
         * List of ContactEntry.
         */
        List<ContactEntry> mSearchList;

        /**
         * Represents the search text.
         */
        String mSearchText;

        /**
         * Represents the device id.
         */
        String mDeviceId;

        /**
         * @brief Method used to get search List.
         * @param strings : Array of strings which contains searchtext,
         *               startIndex,count respectively.
         */
        @Override
        protected Void doInBackground(String[] strings) {
            TraceLog.entryLog();
            mSearchText = strings[PhoneHmiConstants.DEFAULT_INDEX_ZERO];
            int fetchedSearchListCount = Integer.parseInt(strings[PhoneHmiConstants.DEFAULT_INDEX_ONE]);
            int endCount = Integer.parseInt(strings[PhoneHmiConstants.DEFAULT_INDEX_TWO]);
            mDeviceId = strings[PhoneHmiConstants.DEFAULT_INDEX_THREE];
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mSearchText_" + mSearchText
                    + " fetchedSearchListCount " + fetchedSearchListCount
                    + " endCount " + endCount);
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCH_SEARCH_DETAILS,
                    new Integer[]{fetchedSearchListCount, endCount});
            do {
                // do nothing if this task was cancelled before it completed normally
                if (!isCancelled()) {
                    mSearchList = mPhoneServiceInterface.getSearchList(mChangedDeviceId,
                            mSearchText, SearchType.SEARCH_BY_NAME, fetchedSearchListCount, endCount);

                    if (mSearchList != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mSearchList.size() "
                                + mSearchList.size());
                        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_SEARCH_LIST_SIZE_FETCHED, mSearchList.size());

                        List<ContactEntry> list = mSearchResultMap.get(mSearchText);
                        if (list != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "PhoneBookModel_doInBackground()_list.size() " + list.size());
                            //Check if the already available list has max contacts. If not replace the list.
                            // Otherwise append the full list
                            if (list.size() < PhoneHmiConstants.MAX_FETCH_COUNT) {
                                list = mSearchList;
                            } else {
                                list.addAll(mSearchList);
                            }
                            mSearchResultMap.put(mSearchText, list);

                            int searchResultCount = mPhoneServiceInterface.getSearchResultCount(mSearchText);
                            fetchedSearchListCount = mSearchResultMap.get(mSearchText).size();
                            int remainingCount = searchResultCount - fetchedSearchListCount;

                            // Hundred search result is always fetched from service when remaining count
                            // is greater than hundred.
                            if (remainingCount > PhoneHmiConstants.MAX_FETCH_COUNT) {
                                remainingCount = PhoneHmiConstants.MAX_FETCH_COUNT;
                            } else {
                                //do nothing.
                            }
                            //remainingCount is the difference between total search list count
                            //and fetched count of search list.
                            //fetchedSearchListCount is the current fetched count of search list.
                            //endCount is the end count used for next iteration.
                            endCount = remainingCount + fetchedSearchListCount;
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "remainingCount = " + remainingCount
                                    + ", fetchedSearchListCount = " + fetchedSearchListCount);
                            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCHED_CONTACT_DETAILS,
                                    new Integer[]{searchResultCount, fetchedSearchListCount, endCount});
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds.PBML_DIB_LIST_NULL);
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.PBML_DIB_MSEARCH_LIST_NULL);
                        break;
                    }
                } else {
                    mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCH_SEARCH_DETAILS_TASK_CANCELLED);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "FetchSearchList task cancelled while running");
                }

            } while (!mSearchResultMap.isEmpty() && mSearchResultMap.get(mSearchText) != null
                    && mSearchResultMap.get(mSearchText).size()
                    != mPhoneServiceInterface.getSearchResultCount(mSearchText) && !isCancelled());

            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief This method is called after doInBackground method completes processing.
         * @param param : Result from doInBackground method.
         */
        @Override
        protected void onPostExecute(Void param) {
            super.onPostExecute(param);
            TraceLog.entryLog();

            if (!mSearchResultMap.isEmpty() && mSearchResultMap.get(mSearchText) != null
                    && mSearchResultMap.get(mSearchText).size()
                    == mPhoneServiceInterface.getSearchResultCount(mSearchText)) {
                // fetching search result completed successfully
                if (mIStatusChangeListener != null) {
                    mIStatusChangeListener.notifyKeyboardSearchResult(mSearchResultMap.get(mSearchText).size(),
                            mSearchText);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PBML_OPE_MIS_STATUS_CHNG_LSTNR_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mSearchResultMap is invalid");
                mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FETCHED_SEARCH_RESULT_ON_POST_EXECUTE,
                        "mSearchResultMap is invalid");
            }
            // remove the fetch search list task from the mFetchSearchListTaskMap when the task is finished
            if (mFetchSearchListTaskMap != null && mFetchSearchListTaskMap.containsKey(mDeviceId)) {
                mFetchSearchListTaskMap.remove(mDeviceId);
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to set current hmi screen for status display.
     * @param screenId : Current screen id.
     */
    @Override
    public void setCurrentHmiScreen(int screenId) {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Received screen id " + screenId);
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_SET_CURRENT_HMI_SCREEN, screenId,
                    "Received Screen Id " + screenId);
            mPhoneServiceInterface.setCurrentHmiScreen(screenId);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_SCHS_PHN_SRVC_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current hmi screen for status display.
     * @return int : Current screen id.
     */
    @Override
    public int getCurrentHmiScreen() {
        TraceLog.entryLog();
        int screenId = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        if (mPhoneServiceInterface != null) {
            screenId = mPhoneServiceInterface.getCurrentHmiScreen();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Screen Id " + screenId);
            mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_CURRENT_HMI_SCREEN, screenId);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_GCHS_PHN_SRVC_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return screenId;
    }

    /**
     * @brief Overridden function to get search text.
     * @return string : search text.
     */
    @Override
    public String getSearchText() {
        return mSearchKey;
    }

    /**
     * @brief This method is used to get TBM connection status.
     * @return int : returns integer value  0 : Absent | 1: Present.
     */
    @Override
    public int getTbmConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getTbmConnectionStatus();
    }

    /**
     * @brief Method used to get download status for the device
     * @param deviceId : deviceId
     * @return int : download state
     */
    @Override
    public int getDownloadState(String deviceId) {
        return mDownloadStateMap.getOrDefault(deviceId, DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_INVALID);
    }

    /**
     * @brief Overridden function to get phonebook download state.
     * @return string : Download state.
     */
    @Override
    public HashMap<String, Integer> getDownloadStateMap() {
        return mDownloadStateMap;
    }

    /**
     * @brief Overridden function used to set search text.
     * @param searchText : search text.
     */
    @Override
    public void setSearchText(String searchText) {
        mSearchKey = searchText;

    }

    /** mRunnable;
     * @brief Method used for fetching the contact entry position in the main list based on contactId.
     * @param deviceId : Represent the device address.
     * @param contactId : Represent the id of contact.
     * @return int : Contact entry position.
     */
    @Override
    public int getContactEntryPositionFromContactId(String deviceId, int contactId) {
        TraceLog.entryLog();
        int position = PhoneHmiConstants.INVALID_POSITION;
        if (deviceId != null) {
            List<ContactEntry> dataList = mContactsMap.get(deviceId);
            if (dataList != null && !dataList.isEmpty()) {
                for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < dataList.size(); i++) {
                    if (dataList.get(i) != null) {
                        if (dataList.get(i).getContactId() == contactId) {
                            position = i;
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.PBML_GCEPFCI_CONTACT_ENTRY_NULL);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PBML_GCEPFCI_DATA_LIST_NULL);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBML_GCEPFCI_DVC_ID_NULL);
        }
        TraceLog.exitLog();
        return position;
    }

    /**

     * @brief Function used to notify the fetch complete.

     */

    private void notifyFetchComplete() {
        TraceLog.entryLog();
        String deviceId = null;
        if (mPbFetchStatusMap != null) {
            for (Map.Entry<String, Boolean> entry : mPbFetchStatusMap.entrySet()) {
                if (!entry.getValue()) {
                    deviceId = entry.getKey();
                    break;
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyFetchComplete deviceId :" + deviceId);
            mLogUtility.info(PhoneHmiLogIds.PBM_NOTIFY_FETCH_COMPLETE_DEVICE_ID, deviceId);
            if (deviceId != null) {
                boolean downloadStatus = getPhoneDataDownloadStatus(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "fetchContactListForFirstTime downloadStatus : " + downloadStatus);
                mLogUtility.info(PhoneHmiLogIds.PBM_NOTIFY_FETCH_COMPLETE_DOWNLOAD_STATUS,
                        downloadStatus);
                // Contact list is fetched for the other device which is not fetched yet.
                if (downloadStatus) {
                    fetchContactsList(deviceId);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PBM_NOTIFY_FETCH_COMPLETE_DEVICE_ID_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check the PBAP connection status change
     * @param currentStatus : Current status of PBAP profile
     * @param deviceId : Connected device information
     * @return boolean: If there is any change, then return TRUE otherwise FALSE
     */
    private boolean isPbapConnectionChanged(int currentStatus, @NonNull String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        int previousStatus = PhoneHmiConstants.INVALID_VALUE;
        //CACDF-134622 : Connection status check to ignore same status.
        if (mPbapStatusMap.containsKey(deviceId)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Device ID already available in the Map");
            previousStatus = mPbapStatusMap.get(deviceId);
        }
        if (currentStatus != previousStatus) {
            status = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ConnectionChange status = " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_MODEL_PBAP_CONN_CHANGED, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get cp favorite list
     * @return List&lt;FavoriteContactData &gt : Carplay favorite list
     */
    @Override
    public List<FavoriteContactData> getCpFavoriteList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getCpFavoriteList();
    }

    /**
     * @brief Method to get cp recent list
     * @return List&lt;RecentData &gt : Carplay recent list
     */
    @Override
    public List<RecentData> getCpRecentList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getCpRecentList();
    }

    /**
     * @brief Method to start cp widget call
     * @param type :0/1 to represent call from favorite/recent
     * @param row : item position
     */
    @Override
    public void startCpPhoneCallFromWidget(int type, int row) {
        TraceLog.entryLog();
        mPhoneServiceInterface.startCpPhoneCallFromWidget(type, row);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify contact sharing denial
     * @param activeDeviceId : Active Device Id
     */
    @Override
    public void notifyContactAccessDenied(String activeDeviceId) {
        TraceLog.entryLog();
        mPhoneServiceInterface.notifyContactAccessDenied(activeDeviceId);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set cp data change listener
     * @param listener : listener
     */
    @Override
    public void setCpWidgetDataChangedListener(ICpWidgetDataChanged listener) {
        TraceLog.entryLog();
        mICpWidgetDataChangedListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Back button press change listener
     * @param listener : listener
     */
    @Override
    public void setBackPressListener(IBackPressListener listener) {
        TraceLog.entryLog();
        mBackPressListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the default emergency number.
     * @return String : return the default emergency number.
     */
    @Override
    public String getDefaultEmergencyNumber() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getDefaultEmergencyNumber();
    }

    /**
     * @brief Method to subscribe back hard key.
     */
    @Override
    public void subscribeBackButtonHk() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBM subscribeBackButtonHk");
        mPhoneServiceInterface.subscribeForBackButtonHk();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un-subscribe back hard key.
     */
    @Override
    public void unSubscribeBackButtonHk() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBM unSubscribeBackButtonHk");
        mPhoneServiceInterface.unSubscribeFromBackButtonHk();
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when recent list change received from Phone service.
     */
    @Override
    public void notifyCpRecentListChanged() {
        TraceLog.entryLog();
        if (mICpWidgetDataChangedListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PBM notifyCpRecentListChanged");
            mICpWidgetDataChangedListener.notifyCpRecentListChanged();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PBM notifyCpRecentListChanged null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when favorite list change received from Phone service.
     */
    @Override
    public void notifyCpFavoriteListChanged() {
        TraceLog.entryLog();
        if (mICpWidgetDataChangedListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PBM notifyCpFavoriteListChanged");
            mICpWidgetDataChangedListener.notifyCpFavoriteListChanged();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "PBM notifyCpFavoriteListChanged null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when HK Back button press
     */
    public void onBackPressed() {
        TraceLog.entryLog();
        if (mBackPressListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PBM onBackPressed");
            mBackPressListener.onBackPressed();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.BACK_BUTTON_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear favourite list when phonebook data is deleted in device settings.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void clearFavouriteList(String deviceId) {
        TraceLog.entryLog();
        int pbapProfileStatus = getPbapProfileConnectionStatus(deviceId);
        if (pbapProfileStatus == BluetoothProfile.STATE_CONNECTED) {
            if (mFavoriteContactDataMap != null && !mFavoriteContactDataMap.isEmpty()) {
                if (mFavoriteContactDataMap.containsKey(deviceId)) {
                    /*Emptyfavourite list is added when phonebook data is deleted*/
                    mFavoriteContactDataMap.put(deviceId, new ArrayList<>());
                }
                if (mIStatusChangeListener != null) {
                    mIStatusChangeListener.clearFavouriteList(deviceId);
                }
                mLogUtility.info(PhoneHmiLogIds.PBM_CLEAR_FAV_LIST_MAP, mFavoriteContactDataMap.toString());
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBM_CLEAR_FAV_LIST_PBAP_NOT_CONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to set shortcut list
     * @param deviceId : active device id
     */
    @Override
    public void setShortcutContactList(String deviceId) {
        TraceLog.entryLog();
        Thread fetchShortcutThread = new Thread(() ->
                mShortcutList = mPhoneServiceInterface.getShortcutContacts(deviceId));
        fetchShortcutThread.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get shortcut list.
     * @return List FavoriteContactData :  shortcut list
     */
    @Override
    public List<FavoriteContactData> getShortcutContactList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mShortcutList;
    }

    /**
     * @brief Method to get the default towing assistance number from service.
     * @return String : return the default towing assistance number.
     */
    @Override
    public String getDefaultTowingAssistanceNumber() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getDefaultTowingAssistanceNumber();
    }
}