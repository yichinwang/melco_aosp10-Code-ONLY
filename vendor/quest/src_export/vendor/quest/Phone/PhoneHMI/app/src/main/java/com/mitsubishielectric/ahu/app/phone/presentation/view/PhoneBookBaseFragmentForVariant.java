/**
 * @file        PhoneBookBaseFragmentForVariant.java
 * @brief       Class used to display base fragment of phonebook for screen variants of 8.4'
 *              and 10.1', SID : Phonebook_Data_8.4
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief Class used to display base phonebook fragment for screen variants of 8.4' and 10.1'.
 */
public class PhoneBookBaseFragmentForVariant extends Fragment implements IPhoneBookView, IDeviceDetailsView,
          IBasePager, IWidgetEntryActionListener {
    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Fragment page position in the view pager
     */
    private int mFragmentPagePosition = PagerAdapter.POSITION_NONE;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of PhoneBookFragment.
     */
    private PhoneBookFragmentForVariant mPhoneBookFragment = new PhoneBookFragmentForVariant();

    /**
     * Instance to store screen Id.
     */
    private int mScreenId;

    /**
     * Variable to store device active status.
     */
    private boolean mIsActive = false;

    /**
     * Variable to store device active status.
     */
    private boolean mSearchActive = false;

    /**
     * Instance of IWidgetEntryActionListener.
     */
    private IWidgetEntryActionListener mWidgetEntryActionListener;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * Presenter instance of IPersonalAccountPresenter
     */
    private IPersonalAccountPresenter mPersonalAccountPresenter;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * ContactInfoFragment instance
     */
    private ContactInfoFragment mContactInfoFragment;


    /**
     * @brief Constructor used to set PhoneBookBaseFragment objects.
     */
    public PhoneBookBaseFragmentForVariant() {
        TraceLog.entryLog();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPersonalAccountPresenter = PersonalAccountPresenter.getInstance(getContext());
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PhoneBookBaseFragmentForVariant.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        mPhoneBookPresenter.addView(this);
        mDeviceDetailsPresenter.addView(this);
        mIsActive = true;
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_phone_book_connected_device, container,
                false);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view
     * @param view : The View for the fragment's UI.
     * @param savedInstanceState : Contains the data that most recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        //CACDF-94669 : Fix for long delay in opening Phone application
        Handler fragmentDelayHandler = new Handler();
        fragmentDelayHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBFV_onView_displayFragment");
                sLogUtility.info(PhoneHmiLogIds.PB_BASE_FRAGMENT_ON_CREATE_LAST_VIEWED_SCREEN, mScreenId);
                mScreenId = mPhoneBookPresenter.getLastViewedScreen();
                displayFragment(mScreenId);
            }
        }, PhoneHmiConstants.FRAGMENT_DELAY_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the fragment is resumed from pause.
     */
    @Override
    public void onResume() {
        super.onResume();
        handleOnResume();
    }

    /**
     * @brief Method to set IWidgetEntryActionListener.
     * @param widgetEntryActionListener : Instance of IWidgetEntryActionListener.
     */
    public void setWidgetEntryActionListener(IWidgetEntryActionListener widgetEntryActionListener) {
        this.mWidgetEntryActionListener = widgetEntryActionListener;
    }

    /**
     * @brief Method to remove IWidgetEntryActionListener.
     * @param widgetEntryActionListener : Instance of IWidgetEntryActionListener.
     */
    public void removeWidgetEntryActionListener(IWidgetEntryActionListener widgetEntryActionListener) {
        this.mWidgetEntryActionListener = null;
    }

    /**
     * @brief Method used to display screen based on the screen id.
     * @param screenId : Integer value represents various screen id.
     */
    private void displayFragment(int screenId) {
        TraceLog.entryLog();
        // Fix for crash in CACDF-101198
        if (!isAdded()) {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PhoneBookBaseFragmentForVariant is not added yet");
            return;
        }
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ScreenId:" + screenId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_DISPLAY_FRAGMENT_SCREEN_ID, screenId,
                "Screen Id: " + screenId);
        mScreenId = screenId;
        mPhoneBookPresenter.setLastViewedScreen(screenId);
        switch (screenId) {
            case PhoneHmiConstants.SCREEN_ID_CONTACT_INFO:
                if (mContactInfoFragment == null) {
                    sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_CONTACT_INFO_FRAGMENT_NULL);
                    mContactInfoFragment = new ContactInfoFragment();
                }

                mContactInfoFragment.setWidgetEntryActionListener(this);
                Bundle bundle = mPhoneBookPresenter.getContactInfoBundle();
                String entryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY;
                if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants
                        .KEY_BUNDLE_ENTRY_TYPE)) {
                    entryType = getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
                } else {
                    if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
                        entryType = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                " displayFragment bundle is null");
                        sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_BUNDLE_IS_NULL);
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getArguments: NULL");
                    sLogUtility.warn(PhoneHmiLogIds.PBBFFV_DF_GET_ARGUMENTS_NULL);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "entryType:" + entryType);
                sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_BASE_FRAGMENT_DISPLAY_FRAGMENT_ENTRY_TYPE,
                        entryType, "EntryType: " + entryType);

                FragmentManager fragmentManager = getChildFragmentManager();

                if (mContactInfoFragment.getIsActive()) {
                    mContactInfoFragment.loadContactInfoScreen();
                } else {
                    mContactInfoFragment.setArguments(bundle);
                    if (fragmentManager != null && !fragmentManager.isStateSaved()
                            && !mDeviceDetailsPresenter.getContactInfoPopupStatus()) {
                        mDeviceDetailsPresenter.setContactInfoPopupStatus(true);
                        mContactInfoFragment.setStyle(DialogFragment.STYLE_NO_TITLE, R.style.dialogFragment);
                        mContactInfoFragment.show(getChildFragmentManager(),
                                PhoneHmiConstants.CONTACT_INFO_FRAGMENT);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                " fragment manager is null or not saved");
                        sLogUtility.warn(PhoneHmiLogIds
                                .PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_FRAGMENT_MANAGER_IS_NULL);
                    }
                    if (mSearchActive) {
                        mSearchActive = false;
                        mPhoneBookPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT,
                                null);
                    }
                }
                break;

            case PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT:
                mPhoneBookFragment.setWidgetEntryActionListener(this);
                if (mPhoneBookFragment.getIsActive()) {
                    mPhoneBookFragment.loadPhoneBook();
                } else {
                    if (getArguments() != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "" + getArguments()
                                .get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE));
                        mPhoneBookFragment.setArguments(getArguments());
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                " displayFragment bundle is null");
                        sLogUtility.warn(PhoneHmiLogIds
                                .PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_ARGUMENTS_IS_NULL);
                    }
                    fragmentTransaction.replace(R.id.frame_layout_fragment_phone_book_container,
                            mPhoneBookFragment);
                    fragmentTransaction.commitAllowingStateLoss();
                }
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss contact info if open.
     */
    public void dismissContactInfo() {
        //CACDF-156144: To dismiss contact info screen in 8.4 variants on call
        if (mContactInfoFragment != null && mContactInfoFragment.getIsActive()) {
            mContactInfoFragment.exitPhoneBookInfoForce();
            mDeviceDetailsPresenter.setContactInfoPopupStatus(false);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactinfo null or inactive");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_BASE_DISMISS_INFO_NULL);
        }
    }

    /**
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        TraceLog.entryLog();
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_DEVICE_SETTINGS_LIST);
                mStatusBarManager.setStatusBarVisibility();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  an overridden function for fragment lifecycle OnStop .
     */
    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)) {
            getArguments().clear();
        }
        mFragmentLog.logOnStop();
        TraceLog.exitLog();

    }

    /**
     * @brief This is an overridden function called on destroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mIsActive = false;
        mDeviceDetailsPresenter.removeView(this);
        mPhoneBookPresenter.removeView(this);
        mFragmentLog.logOnDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called on destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
    }

    /**
     * @brief This is an overridden function when page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_ON_PAGE_SELECTED);
        if (mPhoneBookFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " mPhoneBookFragment.getIsActive() : " + mPhoneBookFragment.getIsActive());
            sLogUtility.info(PhoneHmiLogIds.PH_PBBF_ON_PAGE_SELECTED_ACTIVE_STATUS,
                    mPhoneBookFragment.getIsActive(),
                    "mPhoneBookFragment.getIsActive(): "
                            + mPhoneBookFragment.getIsActive());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBBFFV_OPS_MPHN_BOOK_FRGMNT_NULL);
        }

        if (mPhoneBookFragment != null && mPhoneBookFragment.getIsActive()) {
            mPhoneBookFragment.setLastPosition(PhoneHmiConstants.START_POSITION);
            mPhoneBookFragment.loadPhoneBook();
            mPhoneBookFragment.onPageSelected();
        } else {
            // CACDF-71310 : if parent fragment is added and instance of ContactInfoFragment is available,
            // reload ContactInfo.
            if (isAdded()) {
                Fragment dialogFragment = getChildFragmentManager()
                        .findFragmentByTag(PhoneHmiConstants.CONTACT_INFO_FRAGMENT);
                ContactInfoFragment contactInfoFragment = null;
                if (dialogFragment instanceof ContactInfoFragment) {
                    contactInfoFragment = (ContactInfoFragment) dialogFragment;
                    if (contactInfoFragment.getIsActive()) {
                        contactInfoFragment.loadContactInfoScreen();
                    }
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBBFFV_OPS_FRAGMENT_NOT_ADDED);
            }
        }
        mPhoneBookPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page Unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_ON_PAGE_UNSELECTED,
                "PhoneBookBaseFragment onPageUnSelected",
                "PhoneBookBaseFragment onPageUnSelected");
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)) {
            mPhoneBookFragment.resetEntryType();
        }
        // CACDF-46635:Resetting user selected active device to null, when page is unselected for 7,10.25 & 10.1P
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
            mDeviceDetailsPresenter.setUserSelectedId(null);
        }
        if (mPhoneBookFragment != null) {
            mPhoneBookFragment.onPageUnSelected();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPhoneBookFragment is null");
            sLogUtility.warn(PhoneHmiLogIds.PBBFFV_OPUS_MPHN_BOOK_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the current page/tab position.
     * @return int : Return the page position
     */
    @Override
    public int getPagePosition() {
        return mFragmentPagePosition;
    }

    /**
     * @brief method to set current page/tab position.
     * @param pagePosition : Contains the page/tab position.
     */
    @Override
    public void setPagePosition(int pagePosition) {
        mFragmentPagePosition = pagePosition;
    }

    /**
     * @brief Overridden method used for updating phonebook based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (getParentFragment() instanceof PhoneFragment) {
            ((PhoneFragment) getParentFragment()).changeTabEnableStatus();
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId,
                                          int contactListSize) {
        //Do Nothing.
    }

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId,
                                                   int contactListSize) {
        //Do Nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId,
                                          List<FavoriteContactData> favoriteContactDataList) {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName,
                                         String searchResultNumber,
                                         String searchText, int searchResultCount) {
        //Do Nothing.
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of contact.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        if (screenId == PhoneHmiConstants.SCREEN_ID_CONTACT_INFO) {
            if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
                String entryType = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBF for variant changeScreen() entryType:" + entryType);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_CHNG_SCRN_ENTRYTYPE,
                        entryType == null ? "null" : entryType);
                /*
                 * CACDF-59922 : Show contact info only if the entry type is not among the following
                 * BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY, BUNDLE_ENTRY_TYPE_WIDGET_ENTRY, BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY
                 * If entry is any of those, we expect the foreground screen is CreateShortcutActivity
                 * and contact info should be shown there.
                 * */
                if (!(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(entryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(entryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(entryType))) {
                    mPhoneBookPresenter.setContactInfoBundle(bundle);
                    displayFragment(screenId);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid entry type to show contactInfo");
                    sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_CHNG_SCRN_INVALID_ENTRYTYPE);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_CHNG_SCRN_BUNDLE_NULL);
            }
        } else {
            int lastPosition = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            if (mSearchActive) {
                lastPosition = mPhoneBookFragment.getLastPosition();
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "changeScreen Last pos :" + lastPosition);
            mPhoneBookFragment.setLastPosition(lastPosition);
            displayFragment(screenId);
        }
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
        mScreenId = PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT;
        if (deviceId != null && deviceId.equals(mDeviceDetailsPresenter.getActivePhone())) {
            mPhoneBookFragment.setLastPosition(position);
        }
        displayFragment(mScreenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        // do nothing.
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        TraceLog.entryLog();
        mPhoneBookFragment.setLastPosition(PhoneHmiConstants.CONST_NUMBER_ZERO);
        mScreenId = PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT;
        displayFragment(mScreenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to transit to contacts list on search result item press.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        TraceLog.entryLog();
        mSearchActive = true;
        mPhoneBookFragment.setLastPosition(listPosition);
        mScreenId = PhoneHmiConstants.SCREEN_ID_CONTACT_INFO;
        displayFragment(mScreenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify the screen change status.
     * @param screenId : Id of the screen.
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method invoked when device data status is changed.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do Nothing.
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do Nothing.
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        // do nothing
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getIsActive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Method used to set screen visibility status.
     * @param screenStatus : screen visibility status.
     */
    public void setScreenShowingStatus(boolean screenStatus) {
        TraceLog.entryLog();
        if (mPhoneBookFragment != null && mPhoneBookFragment.getIsActive()) {
            mPhoneBookFragment.setScreenShowingStatus(screenStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method initiated when favorite is added.
     */
    @Override
    public void onFavoriteAdded() {
        TraceLog.entryLog();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)) {
            getArguments().clear();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "onFavoriteAdded getArguments is null");
            sLogUtility.warn(PhoneHmiLogIds
                    .PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_ON_FAV_ARGUMENTS_IS_NULL);
        }
        if (mWidgetEntryActionListener != null) {
            mWidgetEntryActionListener.onFavoriteAdded();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "onFavoriteAdded mWidgetEntryActionListener is null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_WIDGET_LIST_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method initiated when header is clicked.
     */
    @Override
    public void onHeaderClicked() {
        TraceLog.entryLog();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                && getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)) {
            getArguments().clear();
        }
        if (mWidgetEntryActionListener != null) {
            mWidgetEntryActionListener.onHeaderClicked();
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
        displayFragment(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //do nothing.
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        //DONothing.
    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        if (getArguments() != null) {
            if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                    && (getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                    .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY)
                    || (getArguments().get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)
                    .equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)))) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "" + getArguments()
                        .get(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE));
                exitContactInfoScreen(mPhoneBookFragment.getLastPosition(),
                        getArguments().getString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID));
            }
        }
        if (mPhoneBookFragment.isAdded() && getArguments() != null) {
            mPhoneBookFragment.getArguments().putAll(getArguments());
        } else {
            mPhoneBookFragment.setArguments(getArguments());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for PhoneBookBaseFragment instance
         */
        private final WeakReference<PhoneBookBaseFragmentForVariant> mPhoneBookBaseFragment;

        /**
         * @brief Constructor
         * @param phoneBookBaseFragment : PhoneBookBaseFragment instance
         */
        public OnResumeHandler(PhoneBookBaseFragmentForVariant phoneBookBaseFragment) {
            mPhoneBookBaseFragment = new WeakReference<>(phoneBookBaseFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneBookBaseFragmentForVariant phoneBookBaseFragmentInstance = mPhoneBookBaseFragment.get();
            if (phoneBookBaseFragmentInstance == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "phoneBookBaseFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PBBFFV_HM_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            switch (type) {
                case ON_RESUME: {
                    phoneBookBaseFragmentInstance.handleOnResume();
                }
                break;
                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
                    break;
            }
            TraceLog.exitLog();
        }
    }
}
