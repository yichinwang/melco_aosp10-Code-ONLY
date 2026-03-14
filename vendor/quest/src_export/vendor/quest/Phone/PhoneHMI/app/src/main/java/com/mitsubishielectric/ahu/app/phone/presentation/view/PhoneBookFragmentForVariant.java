/**
 * @file        PhoneBookFragmentForVariant.java
 * @brief       Fragment class used to show Phone book information for screen variants of 8.4'
 *              and 10.1', SID : Phonebook_Data_8.4
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.bluetooth.BluetoothProfile;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Class used for showing Phonebook fragment for screen variants of 8.4' and 10.1.
 *        This class used for switching to all other Phonebook
 *        fragment screens based upon specific conditions.
 */

public class PhoneBookFragmentForVariant extends Fragment implements  IPhoneBookView,
        IDeviceDetailsView, IFavoriteDeviceDetailsView, IDriverDistractionView, IBasePager,
        IWidgetEntryActionListener, IMarketTypeChangeListener, ITopActivityChangeListener {
    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;
    /**
     * Used for storing the favorites contact list.
     */
    private final ArrayList<FavoriteContactData> mFavoriteContactList = new ArrayList<>();
    /**
     * Instance of ContactListFragment
     */
    private ContactListFragmentWithConstantSearch mContactListFragment;

    /**
     * Instance of ConnectedDeviceDetailsFragment.
     */
    private ConnectedDeviceDetailsFragment mConnectedDeviceDetailsFragment;

    /**
     * Used for storing the contact list.
     */
    private final ArrayList<ContactEntry> mContactList = new ArrayList<>();

    /**
     * Used for storing the connection status of PBAP profile.
     */
    private int mPbapProfileConnectionStatus;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of DownloadingFragment.
     */
    private DownloadingFragment mDownloadingFragment;

    /**
     * Instance of PbapNotSupportedFragment.
     */
    private PbapNotSupportedFragment mPbapNotSupportedFragment;

    /**
     * Variable to store device active status.
     */
    private boolean mIsActive = false;

    /**
     * To store last position
     */
    private int mLastPosition = PhoneHmiConstants.START_POSITION;

    /**
     * Instance of SearchInProgressFragment.
     */
    private SearchInProgressFragment mSearchInProgressFragment;

    /**
     * Instance of IWidgetEntryActionListener.
     */
    private IWidgetEntryActionListener mWidgetEntryActionListener;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * Represents the hashmap for download state.
     */
    private HashMap<String, Integer> mDownloadStateMap = new HashMap<>();

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable for camera open status.
     */
    private boolean mIsCameraOpened = false;

    /**
     * @brief Constructor used to set PhoneBookFragment values.
     */
    public PhoneBookFragmentForVariant() {
        TraceLog.entryLog();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PhoneBookFragmentForVariant.class.getSimpleName());
        mOnResumeHandler = new OnResumeHandler(this);
        TraceLog.exitLog();
    }

    /**
     * @param widgetEntryActionListener : Instance of IWidgetEntryActionListener.
     * @brief Method to set IWidgetEntryActionListener.
     */
    public void setWidgetEntryActionListener(IWidgetEntryActionListener widgetEntryActionListener) {
        this.mWidgetEntryActionListener = widgetEntryActionListener;
    }

    /**
     * @param isVisibleToUser : visibility to user
     * @brief method to get current value of the user-visible hint on this fragment.
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isResumed()) {
            if (mPhoneBookPresenter != null && mStatusBarManager != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds
                        .PBFFV_SUVH_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_ACTIVE);
            }
        }
    }

    /**
     * @brief This is an overridden function called when page selected.
     */
    public void loadPhoneBook() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_LOAD_PHONE_BOOK_ON_PAGE_SELECTED);
        mPbapProfileConnectionStatus = getActivePhoneConnectionStatus();
        updateConnectionStatus(mPbapProfileConnectionStatus);
        mContactListFragment.scrollToStart(mLastPosition);
        if (mDeviceDetailsPresenter != null) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_LOAD_PHONE_BOOK_DEVICE_ID,
                    deviceId, "ActivePhone: " + deviceId);
            DeviceData activeDeviceData = mDeviceDetailsPresenter
                    .getDeviceConnectionStatus(deviceId);

            if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                        + activeDeviceData.toString());
                mPbapProfileConnectionStatus = activeDeviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_LOAD_PHONE_BOOK_PBAP_PROFILE_CONNECTION_STATUS,
                        mPbapProfileConnectionStatus,
                        "mPbapProfileConnectionStatus: " + mPbapProfileConnectionStatus);
                updateConnectionStatus(mPbapProfileConnectionStatus);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_LPB_MDVC_DTLS_PRSNTR_NULL);
        }
        mContactListFragment.scrollToStart(mLastPosition);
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
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mStatusBarManager = StatusBarManager.getInstance(getActivity());
        mPhoneBookPresenter.addView(this);
        mPhoneBookPresenter.addMarketTypeChangeListener(this);
        mContactListFragment = new ContactListFragmentWithConstantSearch();
        mContactListFragment.setWidgetEntryActionListener(this);
        if (getArguments() != null) {
            mContactListFragment.setArguments(getArguments());
        }
        mDeviceDetailsPresenter.addTopActivityChangeListener(this);
        mDeviceDetailsPresenter.addView(this);
        //Method invoked for getting the connection status of PBAP profile.
        int connectionStatus = getActivePhoneConnectionStatus();
        updateConnectionStatus(connectionStatus);
        mIsActive = true;
        View view = inflater.inflate(R.layout.fragment_phone_book, container, false);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This is an overridden function called on destroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        mIsActive = false;
        mDeviceDetailsPresenter.removeTopActivityChangeListener(this);
        mDeviceDetailsPresenter.removeView(this);
        mPhoneBookPresenter.removeView(this);
        mPhoneBookPresenter.removeMarketTypeChangeListener(this);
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
     * @brief Function used to notify the screen change status.
     * @param screenId : Fragment screen Id
     */
    @Override
    public void onChangeScreen(int screenId) {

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
     * @brief Method invoked when status of the device is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {

    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (mPbapNotSupportedFragment != null) {
            mPbapNotSupportedFragment.updateEmergencyNumbers(emergencyNumbers);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do Nothing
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
       // do nothing.
    }

    /**
     * @brief Overridden method used for updating phonebook based on connection status.
     * @param deviceData  : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mIsActive) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();
            if (deviceId != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_ON_PBAP_STATE_CHANGED_DEVICE_ID,
                        deviceId, "ActivePhone: " + deviceId);
                if (deviceData != null && deviceId.equals(deviceData.getDeviceId())) {
                    DeviceData activeDeviceData = mDeviceDetailsPresenter
                            .getDeviceConnectionStatus(deviceId);

                    if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                                + activeDeviceData.toString());
                        int pbapConnectionStatus = activeDeviceData.getProfileMap()
                                .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                        int hfpConnectionStatus = activeDeviceData.getProfileMap()
                                .get(PhoneHmiConstants.KEY_HFP_PROFILE);
                        sLogUtility.info(PhoneHmiLogIds.PBAP_HFP_CONNECTION_STATUS,
                                new Integer[]{pbapConnectionStatus, hfpConnectionStatus});
                        boolean invalidConnectionState = false;
                        if (pbapConnectionStatus == BluetoothProfile.STATE_CONNECTED
                                && hfpConnectionStatus == BluetoothProfile.STATE_DISCONNECTED) {
                            invalidConnectionState = true;
                        }
                        if (!invalidConnectionState) {
                            updateConnectionStatus(pbapConnectionStatus);
                        } else {
                            sLogUtility.warn(PhoneHmiLogIds.PB_FRAGMENT_PBAP_STATE_CHANGED_INVALID_CONNECTION_STATE,
                                    "PhoneBookFragmemnt onPbapStateChanged invalid connection state!");
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData null ");
                        sLogUtility.warn(PhoneHmiLogIds.PBFFV_OPSC_ACTIVE_DVC_DATA_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current deviceId is "
                            + "not equal to the deviceId got from deviceData ");
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBFFV_OPSC_DVC_ID_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive : "
                    + mIsActive);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     *@param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {

    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mIsActive) {
            //Do nothing
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive: "
                    + mIsActive);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        TraceLog.entryLog();
        if (mIsActive) {
            //Do nothing
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive: "
                    + mIsActive);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_MULTI_PHONE_STATUS_CHANGED_IS_ACTIVE,
                    mIsActive, "mIsActive: " + mIsActive);
        }
        TraceLog.exitLog();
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
     * @brief Overridden method invoked on resume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_FOR_VARIENT_CAMERA_OPENED_STATUS,
                mIsCameraOpened);

        /*Not a time consuming task. Hence moved here to remove any delays*/
        if (getUserVisibleHint() && isResumed()) {
            if (mStatusBarManager != null  && mPhoneBookPresenter != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBFFV_OR_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_ACTIVE);
            }
        }

        if (!mIsCameraOpened) {
            /*Fix for CACDF-6634 Start*/
            mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
            /*Fix for CACDF-6634 End*/
        } else {
            //Do nothing
        }
        mIsCameraOpened = false;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts status change events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
        StringBuilder log = new StringBuilder();
        log.append("mPbapProfileConnectionStatus").append(":").append(mPbapProfileConnectionStatus);
        sLogUtility.info(
                PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_PBAP_PROFILE_CONNECTION_STATUS,
                log.toString());
        StringBuilder log2 = new StringBuilder();
        log2.append("deviceId:").append(deviceId).append(",activeDeviceId:").append(activeDeviceId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_VARIANT_DEV_IDS, log2.toString());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyContactsListChanged: PhoneBoookForVariant>>"
                + "deviceId: " + deviceId + " activeDeviceId:" + activeDeviceId);
        if (deviceId != null && deviceId.equals(activeDeviceId)) {
            //Method invoked for getting the connection status.
            mPbapProfileConnectionStatus = getPbapProfileConnectionStatus(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: "
                    + mPbapProfileConnectionStatus);
            sLogUtility.info(PhoneHmiLogIds
                            .PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_PBAP_PROFILE_CONNECTION_STATUS,
                    "same device id");
            List<DeviceData> deviceDataList = mDeviceDetailsPresenter
                    .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (deviceDataList != null && !deviceDataList.isEmpty()) {
                DeviceData deviceData = deviceDataList.get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX);
                if (deviceData != null) {
                    activeDeviceId = deviceData.getDeviceId();
                } else {
                    // Do Nothing
                }
            }
            switch (mPbapProfileConnectionStatus) {
                case BluetoothProfile.STATE_CONNECTED:
                    updatePhoneBookScreen(deviceId, contactListSize);
                    break;

                case BluetoothProfile.STATE_DISCONNECTED:
                    if (activeDeviceId != null && activeDeviceId.equals(deviceId)) {
                        displayFragment(PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED);
                    }
                    break;

                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid connection status!"
                            + mPbapProfileConnectionStatus);
                    sLogUtility.warn(PhoneHmiLogIds
                                    .PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_INVALID_CONNECTION_STATUS,
                            mPbapProfileConnectionStatus,
                            "Invalid connection status!" + mPbapProfileConnectionStatus);
                    break;
            }
        }  else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_VARIANT_DEV_NULL_DIFF_DEVICE_ID,
                    "deviceId is null or device different");

        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
            if (deviceId != null) {
                if (deviceId.equals(activeDeviceId)) {
                    //Method invoked for getting the connection status.
                    mPbapProfileConnectionStatus = getPbapProfileConnectionStatus(deviceId);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: "
                            + mPbapProfileConnectionStatus);
                    sLogUtility.info(PhoneHmiLogIds
                                    .PHONE_BOOK_FRAGMENT_VARIENT_LIST_DOWNLOAD_COMPLETE_PROFILE_CONNECTION_STATUS,
                            mPbapProfileConnectionStatus, "ConnectionStatus: "
                                    + mPbapProfileConnectionStatus);
                    if (mContactListFragment != null && mPbapProfileConnectionStatus == BluetoothProfile.STATE_CONNECTED
                            && contactListSize > PhoneHmiConstants.LIST_SIZE_ZERO
                            && mDownloadStateMap != null && mDownloadStateMap.containsKey(deviceId)
                            && mDownloadStateMap.get(deviceId)
                            == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                        mContactListFragment.scrollToStart(PhoneHmiConstants.DEFAULT_ZERO);
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.PBFFV_NCLDC_MDWNLD_STATE_MAP_NULL);
                    }
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBFFV_NCLDC_DVC_ID_NULL);
            }

        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_NCLDC_MDVC_DTLS_PRSNTR_NULL);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id: " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_DEVICE_ID,
                deviceId, "Device id: " + deviceId);
        mFavoriteContactList.clear();
        //CACDF-78604:connectedDevicesList was doesn't contain information of Pbab not authorized devices.
        //So changed fetching of connectedDevicesList Pbap to hfp.
        /*CACDF-70101:To get pbap profile connected device list */
        List<DeviceData> connectedDevicesList = mDeviceDetailsPresenter
                .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        DeviceData activeDeviceData = null;
        if (connectedDevicesList != null && !connectedDevicesList.isEmpty()) {
            for (DeviceData data : connectedDevicesList) {
                if (data != null && (data.getDeviceId() != null)
                        && (data.getDeviceId().equals(deviceId))) {
                    activeDeviceData = data;
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_FOR_VARIANT_CONNECTED_DEVICES_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDevicesList null or empty");
        }
        if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_ON_ACTIVE_PHONE_DEVICE_DATA,
                    activeDeviceData.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                    + activeDeviceData.toString());
            mPbapProfileConnectionStatus = activeDeviceData.getProfileMap()
                    .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
            updateConnectionStatus(mPbapProfileConnectionStatus);
            setLastPosition(PhoneHmiConstants.START_POSITION);
        }
        if (mContactListFragment != null) {
            mContactListFragment.scrollToStart(mLastPosition);
            mContactListFragment.updateScrollPosition();
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get the last position of the recents list.
     * @return int : list position.
     */
    public int getLastPosition() {
        return mLastPosition;
    }

    /**
     * @breif Method to set the last position of the recents list.
     * @param position : index of the list.
     */
    public void setLastPosition(int position) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position_" + position);
        this.mLastPosition = position;
    }

    /**
     * @brief Method used to set screen visibility status.
     * @param screenStatus : screen visibility status.
     */
    public void setScreenShowingStatus(boolean screenStatus) {
        TraceLog.entryLog();
        if (mContactListFragment != null && mContactListFragment.getActiveStatus()) {
            mContactListFragment.setIsShowing(screenStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating the contacts screen based on the connection status.
     *        This method used to check the connection status of PBAP profile.
     *        If it is connected,then need to check contact list count,else greyed
     *        out the Phonbook tab.
     * @param connectionStatus : Represents the connection status of the device.
     */
    private void updateConnectionStatus(int connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: " + connectionStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_UPDATE_CONNECTION_STATUS_CONNECTION_STATUS,
                connectionStatus, "ConnectionStatus: " + connectionStatus);
        String deviceId = mDeviceDetailsPresenter.getActivePhone();
        switch (connectionStatus) {
            case BluetoothProfile.STATE_CONNECTED:
                int contactListCount = mPhoneBookPresenter.getContactsListHashMapCount(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ContactListCount:"
                        + contactListCount);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_UPDATE_CONNECTION_STATUS_CONTACT_LIST_COUNT,
                        contactListCount, "ContactListCount:" + contactListCount);
                updatePhoneBookScreen(deviceId, contactListCount);
                break;

            case BluetoothProfile.STATE_DISCONNECTED:
                mContactList.clear();
                mDownloadStateMap.remove(deviceId);
                displayFragment(PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED);
                break;

            case BluetoothProfile.STATE_CONNECTING:
                actionStateConnecting();
                break;

            case BluetoothProfile.STATE_DISCONNECTING:
                actionStateDisconnecting();
                break;

            default:
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_UPDATE_CONNECTION_STATUS_INVALID_CONNECTION_STATUS);
                break;
        }
    }

    /**
     * @brief This method is triggered from updateConnectionStatus()
     *        switch case for disconnecting state
     */
    private void actionStateDisconnecting() {
        //This will be implemented when 'STATE_DISCONNECTING' handles.
    }

    /**
     * @brief This method is triggered from updateConnectionStatus()
     *        switch case for the connecting state
     */
    private void actionStateConnecting() {
        //This will be implemented when 'STATE_CONNECTING' handles.
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData>
            favoriteContactDataList) {
        TraceLog.entryLog();
        if (favoriteContactDataList != null && deviceId != null && deviceId
                .equals(mDeviceDetailsPresenter.getActivePhone())) {
            mFavoriteContactList.clear();
            mFavoriteContactList.addAll(favoriteContactDataList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result text.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                         String searchText, int searchResultCount) {
        //Do nothing
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do Nothing.
    }

    /**
     *@brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String  deviceId) {
        TraceLog.entryLog();
        if (mContactListFragment != null) {
            mContactListFragment.setActiveStatus(true);
            mContactListFragment.setIsShowing(true);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_ECIS_MCNTCT_LIST_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for loading search result screen.
     */
    @Override
    public void loadSearchInProgress() {
        TraceLog.entryLog();
        displayFragment(PhoneHmiConstants.SCREEN_ID_SEARCH_IN_PROGRESS);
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
        boolean activityStatus = PhoneFragmentPresenter.getInstance().getShortcutActivityStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activityStatus " + activityStatus);
        if (!activityStatus) {
            displayFragment(PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        mDownloadStateMap.put(deviceId, downloadState);
        if (mDeviceDetailsPresenter != null) {
            String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceId_" + activeDeviceId + "_deviceId_"
                    + deviceId + "_downloadState_" + downloadState);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_ACTIVE_DEVICE_ID,
                    activeDeviceId, "activeDeviceId_" + activeDeviceId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_DEVICE_ID,
                    deviceId, "_deviceId_" + deviceId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_DOWNLOAD_STATE,
                    downloadState, "_downloadState_" + downloadState);
            //Method invoked for getting the connection status.
            mPbapProfileConnectionStatus = getPbapProfileConnectionStatus(deviceId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_PBAP_CONNECTION_STATUS,
                    mPbapProfileConnectionStatus, "ConnectionStatus: " + mPbapProfileConnectionStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: " + mPbapProfileConnectionStatus);
            if (deviceId.equals(activeDeviceId) && mPbapProfileConnectionStatus == BluetoothProfile.STATE_CONNECTED
                    && downloadState == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                int contactsCount = mPhoneBookPresenter.getContactsCountFromProvider(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsCount: " + contactsCount);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_CONTACT_COUNT,
                        contactsCount);
                /*
                 * CACDF-77469
                 * To handle timing issues between downloadstatechanged event and notifycontactlistchanged event
                 * for zero contacts scenario. When there are no contacts, below code will invoke immediately, thus
                 * avoiding endless downloading due to timing issues.
                 */
                if (contactsCount == PhoneHmiConstants.DEFAULT_ZERO) {
                    displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_NDSC_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to change the driver distraction status.
     * @param judgementType : judgementType Type of Driver Distraction
     * @param state : State of Driver Distraction
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        //Do Nothing.
    }

    /**
     * @brief Method used for getting the connection status
     * @param deviceId : Represents the device id.
     * @return int : Returns the PBAP profile connection status.
     */
    private int getPbapProfileConnectionStatus(String deviceId) {
        TraceLog.entryLog();
        mPbapProfileConnectionStatus = PhoneHmiConstants.PROFILE_NOT_CONNECTED;
        if (mPhoneBookPresenter != null) {
            //Method invoked for checking the connection status of PBAP profile.
            mPbapProfileConnectionStatus = mPhoneBookPresenter
                    .getPbapProfileConnectionStatus(deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_GPPCS_PHNBOOK_PRSNTR_OBJ_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBAP profile connectionStatus:"
                + mPbapProfileConnectionStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_GET_PBAP_PROFILE_CONN_STATUS_PBAP_CONNECTION_STATUS,
                mPbapProfileConnectionStatus,
                "PBAP profile connectionStatus:" + mPbapProfileConnectionStatus);
        TraceLog.exitLog();
        return mPbapProfileConnectionStatus;
    }

    /**
     * @brief Method used for updating phonebook screen based on contacts count.
     * @param deviceId : Represents the device id.
     * @param contactsListCount : Represents the contacts list count.
     */
    private void updatePhoneBookScreen(String deviceId, int contactsListCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactsListCount_" + contactsListCount);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_CONTACT_LIST_COUNT,
                contactsListCount, "contactsListCount_" + contactsListCount);
        int downloadState = mPhoneBookPresenter.getDownloadState(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBFFV updatePhoneBookScreen downloadState"
                + downloadState + "contactsListCount " + contactsListCount);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_DOWNLOAD_STATUS,
                "downloadState:" + downloadState + " deviceId:" + deviceId + " contactsListCount:"
                        + contactsListCount);
        if (downloadState == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
            displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
        } else {
            if (contactsListCount > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
            } else {
                displayFragment(PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS);
            }
        }


        /*if (contactsListCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
            if (mDownloadStateMap.get(deviceId) != null && mDownloadStateMap.get(deviceId) == DeviceConstants
                    .PbapDownloadState.PH_BOOK_DOWNLOAD_END && mPhoneBookPresenter
                    .getContactsCountFromProvider(deviceId) == PhoneHmiConstants.LIST_SIZE_ZERO) {
                displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
            } else {
                displayFragment(PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS);
            }
        } else if (contactsListCount > PhoneHmiConstants.NO_CONTACTS_COUNT) {
            displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
        } else {
            displayFragment(PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED);
        }*/
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to display screen based on the screen id.
     * @param screenId : Integer value represents various screen id.
     */
    private void displayFragment(int screenId) {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ScreenId :" + screenId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_SCREEN_ID,
                    screenId, "ScreenId :" + screenId);
            switch (screenId) {
                case PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS:
                    //fix for Memory leak optimization
                    if (mDownloadingFragment == null) {
                        mDownloadingFragment = new DownloadingFragment();
                    }
                    if (mDownloadingFragment.getIsActive()) {
                        mDownloadingFragment.onPageSelected();
                    } else {
                        fragmentTransaction.replace(R.id.frame_layout_phone_book_details,
                                mDownloadingFragment).commitNowAllowingStateLoss();
                    }
                    break;

                case PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST:
                case PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT:
                    mContactListFragment.setScreenId(screenId);
                    // CACDF-82818 : Updating list only if the visible fragment
                    // is ContactListFragmentWithConstantSearch
                    Fragment fragment = getChildFragmentManager().findFragmentById(
                            R.id.frame_layout_phone_book_details);
                    if (fragment instanceof ContactListFragmentWithConstantSearch
                            && fragment.isVisible()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "PBFFV displayFragment SCREEN_ID_CONTACTS_LIST" + screenId);
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_SCREEN,
                                "updateContactsList");
                        mContactListFragment.updateContactsList();
                    } else {
                        //Fix for CACDF-50241
                        //Removing scroll to avoid function call before fragment initialization
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_SCREEN_ELSE,
                                "replace fragment");
                        fragmentTransaction.replace(R.id.frame_layout_phone_book_details,
                                mContactListFragment).commitNowAllowingStateLoss();
                    }
                    break;

                case PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED:
                    Bundle bundle = new Bundle();
                    bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                            PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY);
                    if (mPbapNotSupportedFragment != null && mPbapNotSupportedFragment.getIsActive()) {
                        sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_FRAGMENT_VARIANT_SCREEN_PBAP_ACTIVE);
                        mPbapNotSupportedFragment.onPageSelected();
                    } else {
                        mPbapNotSupportedFragment = mPbapNotSupportedFragment == null
                                ? new PbapNotSupportedFragment() : mPbapNotSupportedFragment;
                        sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_FRAGMENT_VARIANT_SCREEN_PBAP_CREATING);
                        if (mPbapNotSupportedFragment.isStateSaved()) {
                            mPbapNotSupportedFragment.getArguments().putString(
                                    PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                                    PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY);
                        } else {
                            mPbapNotSupportedFragment.setArguments(bundle);
                        }
                        fragmentTransaction.replace(R.id.frame_layout_phone_book_details,
                                mPbapNotSupportedFragment).commitNowAllowingStateLoss();
                    }
                    break;

                case PhoneHmiConstants.SCREEN_ID_SEARCH_IN_PROGRESS:
                    //fix for Memory leak optimization
                    if (mSearchInProgressFragment == null) {
                        mSearchInProgressFragment = new SearchInProgressFragment();
                    }
                    if (mSearchInProgressFragment.getIsActive()) {
                        mSearchInProgressFragment.onPageSelected();
                    } else {
                        fragmentTransaction.replace(R.id.frame_layout_phone_book_details,
                                mSearchInProgressFragment).commitNowAllowingStateLoss();
                    }
                    break;

                default:
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_INVALID_SCREEN_ID);
                    break;
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_DF_FRGMNT_NOT_ATTACHED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method used to get the active device's connection status
     * @return int : connection status of active device
     */
    private int getActivePhoneConnectionStatus() {
        int connectionStatus = PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO;
        if (mDeviceDetailsPresenter != null) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_GET_ACTIVE_PHONE_CONN_STATUS_DEVICE_ID,
                    deviceId, "ActivePhone: " + deviceId);
            DeviceData activeDeviceData = mDeviceDetailsPresenter
                    .getDeviceConnectionStatus(deviceId);

            if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                        + activeDeviceData.toString());
                connectionStatus = activeDeviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_GET_ACTIVE_PHONE_CONN_PBAP_CONN_STATUS,
                        connectionStatus, "connectionStatus: " + connectionStatus);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionStatus: "
                        + connectionStatus);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBFFV_GAPCS_ACTIVE_DVC_DATA_NULL);
            }
        }
        return connectionStatus;
    }

    /**
     * @brief Function used to notify the favorite device list changes.
     * @param favoriteDeviceList : Hold the favorite device list.
     */
    @Override
    public void onFavoriteDeviceListChanged(List<String> favoriteDeviceList) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean getIsActive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_GET_IS_ACTIVE, mIsActive,
                "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Method to reset the entryType when tabs are switched
     */
    public void resetEntryType() {
        TraceLog.entryLog();
        getArguments().clear();
        if (mContactListFragment != null) {
            mContactListFragment.resetEntryType();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        sLogUtility.info(PhoneHmiLogIds.PH_PHONE_BOOK_FRAGEMENT_ON_PAGE_SELECTED);
        if (mContactListFragment != null && mContactListFragment.getActiveStatus()) {
            mContactListFragment.onPageSelected();
        } else {
            if (mContactListFragment != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mContactListFragment.getActiveStatus() : "
                                + mContactListFragment.getActiveStatus());
                sLogUtility.info(PhoneHmiLogIds.PH_PBF_ON_PAGE_SELECTED_CLF_ACTIVE_STATUS,
                        mContactListFragment.getActiveStatus(),
                        "mContactListFragment.getActiveStatus(): "
                                + mContactListFragment.getActiveStatus());
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBFFV_OPS_MCNTCT_LIST_FRGMNT_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page is unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        sLogUtility.info(PhoneHmiLogIds.PH_PHONE_BOOK_FRAGEMENT_ON_PAGE_UNSELECTED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_ON_PAGE_UNSELECTED, "onPageUnSelected",
                "onPageUnSelected");
        if (mContactListFragment != null) {
            mContactListFragment.onPageUnSelected();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mContactListFragment is null : " + mContactListFragment);
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_OPUS_MCNTCT_LIST_FRGMNT_NULL);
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
        }
        if (mWidgetEntryActionListener != null) {
            mWidgetEntryActionListener.onFavoriteAdded();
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
     * @brief Method to notify dnd status change
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        if (mConnectedDeviceDetailsFragment != null) {
            mConnectedDeviceDetailsFragment.updateDndStatus(status, deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyDndStatusChanged");
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_NDNSC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL);

        }
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //do nothing
        //logic shifted to BottomBarFragment
    }

    /**
     * @brief Method used for notifying market type change.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeStatusChanged(int marketType) {
        TraceLog.entryLog();
        if (mContactListFragment != null) {
            mContactListFragment.setChangedMarketType(marketType);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFFV_NMTSC_MCNTCT_LIST_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        Runnable runnable = new TimerHandleOnResume();
        Handler handler = new Handler();
        handler.postDelayed(runnable, PhoneHmiConstants.RESUME_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void notifyTopActivityChanged(String packageName) {
        TraceLog.entryLog();
        if (packageName != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone_Book_Fragment_For_Varient packageName:" + packageName);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_FOR_VARIENT_TAC_PACKAGE_NAME, packageName);
            if (packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)) {
                //To set mIsCameraOpened when user navigates to Camera module
                mIsCameraOpened = true;
            } else {
                // Do nothing
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBFV_PACKAGE_NAME_NULL);
        }

        sLogUtility.info(PhoneHmiLogIds.PB_CAMERA_OPENED_STATUS, "Camera open status " + mIsCameraOpened);

        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for mPhoneBookFragment instance
         */
        private final WeakReference<PhoneBookFragmentForVariant> mPhoneBookFragment;

        /**
         * @brief Constructor
         * @param phoneBookFragment : PhoneBookFragment instance
         */
        public OnResumeHandler(PhoneBookFragmentForVariant phoneBookFragment) {
            mPhoneBookFragment = new WeakReference<>(phoneBookFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneBookFragmentForVariant phoneBookFragmentInstance = mPhoneBookFragment.get();
            if (phoneBookFragmentInstance == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "phoneBookFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PBFFV_HM_PHNBOOK_FRGMNT_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            switch (type) {
                case ON_RESUME: {
                    phoneBookFragmentInstance.handleOnResume();
                }
                break;
                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unhandled type");
                    break;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Class implements the Runnable interface for resume handler.
     */
    private class TimerHandleOnResume implements Runnable {

        /**
         * @brief Over ride method to execute resume handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after resume handler timeout");

            if (getArguments() != null) {
                if (mContactListFragment != null) {
                    mContactListFragment.setArguments(getArguments());
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " mContactListFragment is null");
                    sLogUtility.warn(PhoneHmiLogIds
                            .PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_HANDLER_LIST_FRAG_IS_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " Arguments is null");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_FOR_VARIENT_HANDLER_ARGUMENTS_IS_NULL);
            }
            mPbapProfileConnectionStatus = getActivePhoneConnectionStatus();
            updateConnectionStatus(mPbapProfileConnectionStatus);
            if (mContactListFragment != null) {
                mContactListFragment.scrollToStart(mLastPosition);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "ContactListFragment onPageSelected mContactAdapter is null");
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_FOR_VARIENT_HANDLER_ARGUMENTS_IS_NULL);
            }
            setLastPosition(PhoneHmiConstants.START_POSITION);
            TraceLog.exitLog();
        }
    }
}