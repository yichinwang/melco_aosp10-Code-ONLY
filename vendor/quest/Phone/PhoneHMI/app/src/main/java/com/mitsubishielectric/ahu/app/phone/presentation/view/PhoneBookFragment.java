/**
 * @file        PhoneBookFragment.java
 * @brief       Fragment class used to show Phone book information
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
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
 * @brief Class used for showing Phonebook fragment.
 *        This class used for switching to all other Phonebook
 *        fragment screens based upon specific conditions.
 */

public class PhoneBookFragment extends Fragment implements  IPhoneBookView,
        IDeviceDetailsView, IFavoriteDeviceDetailsView, IDriverDistractionView, IBasePager,
        IWidgetEntryActionListener, IMarketTypeChangeListener, ITopActivityChangeListener {
    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * instance of Cyclic Log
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
     * Instance of IPhoneBookFragmentListener
     */
    private IPhoneBookFragmentListener mPhoneBookFragmentListener;

    /**
     * Instance of ContactListFragment
     */
    private Fragment mContactListFragment;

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
     * Instance of ConstraintLayout.
     */
    private ConstraintLayout mConstraintLayoutDeviceDetails;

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
     * Variable for camera open status.
     */
    private boolean mIsCameraOpened = false;


    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * @brief Constructor used to set PhoneBookFragment values.
     */
    public PhoneBookFragment() {
        TraceLog.entryLog();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PhoneBookFragment.class.getSimpleName());
        mOnResumeHandler = new OnResumeHandler(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set IWidgetEntryActionListener.
     * @param widgetEntryActionListener : Instance of IWidgetEntryActionListener.
     */
    public void setWidgetEntryActionListener(IWidgetEntryActionListener widgetEntryActionListener) {
        this.mWidgetEntryActionListener = widgetEntryActionListener;
    }


    /**
     * @brief method to get current value of the user-visible hint on this fragment.
     * @param isVisibleToUser : visibility to user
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
                        .PBF_SUVH_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_AVLBL);
            }
        }
    }

    /**
     * @brief This is an overridden function called when page selected.
     */
    public void loadPhoneBook() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_LOAD_PHONE_BOOK_ON_PAGE_SELECTED);
        loadConnectedDeviceDetails();
        mPbapProfileConnectionStatus = getActivePhoneConnectionStatus();
        updateConnectionStatus(mPbapProfileConnectionStatus);
        if (mPhoneBookFragmentListener != null) {
            mPhoneBookFragmentListener.scrollToStart(mLastPosition);
        }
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
            sLogUtility.warn(PhoneHmiLogIds.PBF_LPB_MDVC_DTLS_PRSNTR_NULL);
        }
        if (mPhoneBookFragmentListener != null) {
            mPhoneBookFragmentListener.scrollToStart(mLastPosition);
        }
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
        Context context = getContext();
        mPhoneBookPresenter.addView(this);
        mPhoneBookPresenter.addMarketTypeChangeListener(this);
        if (PhoneUtilities.isTenPointOnePortraitVariant(context)) {
            mContactListFragment = new ContactListFragmentPortrait();
        } else {
            mContactListFragment = new ContactListFragment();
        }
        mPhoneBookFragmentListener = (IPhoneBookFragmentListener) mContactListFragment;
        mPhoneBookFragmentListener.setWidgetEntryActionListener(this);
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
        mConstraintLayoutDeviceDetails = view.findViewById(R.id.constraint_layout_fragment_container_contact_parent);
        loadConnectedDeviceDetails();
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
        //Do nothing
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
        //Do nothing
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (mContactListFragment != null) {
            mPhoneBookFragmentListener.updateEmergencyNumbers(emergencyNumbers);
        }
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
        //do nothing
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
                        sLogUtility.warn(PhoneHmiLogIds.PBF_OPSC_ACTIVE_DVC_DATA_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current deviceId is "
                            + "not equal to the deviceId got from deviceData ");
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBF_OPSC_DVCID_NULL);
            }

            loadConnectedDeviceDetails();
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
        checkAndLoadConnectedDeviceDetails();
        TraceLog.exitLog();
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null && mDeviceDetailsPresenter != null) {
            String deviceId = deviceData.getDeviceId();
            String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " deviceId : " + deviceId
                    + " mActiveDeviceId : " + activeDeviceId);
            sLogUtility.info(PhoneHmiLogIds.PBF_OAGSC_DEVICE_ID, deviceId);
            if (mIsActive) {
                // if no change in active phone, then connected tabs are not created.
                // only the device details are updated.
                if (deviceId != null && !deviceId.equals(activeDeviceId)) {
                    loadConnectedDeviceDetails();
                } else {
                    refreshConnectedDeviceDetails(deviceData);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive: "
                        + mIsActive);
                sLogUtility.warn(PhoneHmiLogIds.PBF_OAGSC_PHONE_BOOK_FRAGMENT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "deviceData/mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.PBF_OAGSC_DEVICE_DATA_NULL);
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
        checkAndLoadConnectedDeviceDetails();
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
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_CAMERA_OPENED_STATUS,
                mIsCameraOpened);

        /*Not a time consuming task. Hence moved here to remove any delays*/
        if (getUserVisibleHint() && isResumed()) {
            if (mStatusBarManager != null  && mPhoneBookPresenter != null && mIsActive) {
                mPhoneBookPresenter.setCurrentHmiScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT);
                mStatusBarManager.setStatusBarVisibility();
            } else {
                sLogUtility.warn(PhoneHmiLogIds
                        .PBF_OR_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_AVLBL);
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

        if (deviceId != null && deviceId.equals(activeDeviceId)) {
            //Method invoked for getting the connection status.
            mPbapProfileConnectionStatus = getPbapProfileConnectionStatus(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: "
                    + mPbapProfileConnectionStatus);
            sLogUtility.info(PhoneHmiLogIds
                            .PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_PBAP_PROFILE_CONNECTION_STATUS,
                    mPbapProfileConnectionStatus, "ConnectionStatus: " + mPbapProfileConnectionStatus);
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
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid connection status!"
                            + mPbapProfileConnectionStatus);
                    sLogUtility.warn(PhoneHmiLogIds
                                    .PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_INVALID_CONNECTION_STATUS,
                            mPbapProfileConnectionStatus,
                            "Invalid connection status!" + mPbapProfileConnectionStatus);
                    break;
            }
        }  else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId with contact list change is not equal"
                    + " to the current deviceId :");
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
        String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
        if (deviceId != null) {
            if (deviceId.equals(activeDeviceId)) {
                //Method invoked for getting the connection status.
                mPbapProfileConnectionStatus = getPbapProfileConnectionStatus(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: "
                        + mPbapProfileConnectionStatus);
                sLogUtility.info(PhoneHmiLogIds
                          .PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_DOWNLOAD_COMPLETE_PBAP_PROFILE_CONNECTION_STATUS,
                        mPbapProfileConnectionStatus, "ConnectionStatus: " + mPbapProfileConnectionStatus);
                if (mContactListFragment != null && mPbapProfileConnectionStatus == BluetoothProfile.STATE_CONNECTED
                        && contactListSize > PhoneHmiConstants.LIST_SIZE_ZERO
                        && mDownloadStateMap != null && mDownloadStateMap.containsKey(deviceId)
                        && mDownloadStateMap.get(deviceId) == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
                    mPhoneBookFragmentListener.scrollToStart(PhoneHmiConstants.DEFAULT_ZERO);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.PBF_NCLDC_MDWNLD_STATE_MAP_NULL);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBF_NCLDC_DVCID_NULL);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActivephone "
                + mDeviceDetailsPresenter.getActivePhone());
        checkAndLoadConnectedDeviceDetails();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id: " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_DEVICE_ID,
                deviceId, "Device id: " + deviceId);
        mFavoriteContactList.clear();
        DeviceData activeDeviceData = mDeviceDetailsPresenter
                .getDeviceConnectionStatus(deviceId);
        if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_ON_ACTIVE_PHONE_DEVICE_DATA,
                    "activeDeviceData", "activeDeviceData: "
                            + activeDeviceData.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                    + activeDeviceData.toString());
            mPbapProfileConnectionStatus = activeDeviceData.getProfileMap()
                    .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
            updateConnectionStatus(mPbapProfileConnectionStatus);
        }
        //Fix for CACDF-54981
        if (mContactListFragment != null && deviceId != mDeviceDetailsPresenter.getActivePhone()) {
            setLastPosition(PhoneHmiConstants.START_POSITION);
            mPhoneBookFragmentListener.scrollToStart(mLastPosition);
            mPhoneBookFragmentListener.updateScrollPosition();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: "
                    + mDeviceDetailsPresenter.getActivePhone());
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_CONTACT_LIST_FRAGMENT_NULL,
                    "mContactListFragment is null", "mContactListFragment:" + mContactListFragment);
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
            if (mContactListFragment != null) {
                mPhoneBookFragmentListener.onFavoriteContactsChanged(deviceId, mFavoriteContactList);
            }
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
            mPhoneBookFragmentListener.setActiveStatus(true);
            mPhoneBookFragmentListener.setIsShowing(true);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBF_ECIS_MCNTCT_LIST_FRGMNT_NULL);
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
        displayFragment(PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT);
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
        checkAndLoadConnectedDeviceDetails();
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
                        contactsCount, "contactsCount: " + contactsCount);
                /*
                 * To handle timing issues between downloadstatechanged event and notifycontactlistchanged event
                 * for zero contacts scenario. When there are no contacts, below code will invoke immediately, thus
                 * avoiding endless downloading due to timing issues.
                 */
                if (contactsCount == PhoneHmiConstants.DEFAULT_ZERO) {
                    displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBF_NDSC_MDVC_DTLS_PRSNTR_NULL);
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
            sLogUtility.warn(PhoneHmiLogIds.PBF_GPPCS_PHNBOOK_PRSNTR_OBJECT_NULL);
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
        if (mDownloadStateMap != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_DWNLD_STATE_MAP,
                    mDownloadStateMap.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDownloadStateMap:" + mDownloadStateMap.toString());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_DWNLD_STATE_MAP_NULL);
        }
        int downloadState = mPhoneBookPresenter.getDownloadState(deviceId);
        if (downloadState == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END) {
            displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
        } else {
            // Cache available
            if (contactsListCount > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                displayFragment(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
            } else {
                displayFragment(PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to display screen based on the screen id.
     * @param screenId : Integer value represents various screen id.
     */
    private void displayFragment(int screenId) {
        TraceLog.entryLog();
        // Fix for crash in CACDF-50072
        if (!isAdded()) {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Fragment is not added yet");
            return;
        }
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
                mPhoneBookFragmentListener.setScreenId(screenId);
                Fragment fragment = getChildFragmentManager().findFragmentById(R.id.frame_layout_phone_book_details);
                if ((fragment instanceof ContactListFragmentPortrait
                        || fragment instanceof ContactListFragment) && fragment.isVisible()) {
                    //Fix for CACDF-133128
                    // Scrolling to start to avoid list stuck in last scrolled position
                    mPhoneBookFragmentListener.scrollToStart(PhoneHmiConstants.CONSTANT_ZERO);
                    mPhoneBookFragmentListener.updateContactsList();
                } else {
                    //Fix for CACDF-50241
                    //Removing scroll to avoid function call before fragment initialization
                    fragmentTransaction.replace(R.id.frame_layout_phone_book_details,
                            mContactListFragment).commitNowAllowingStateLoss();
                }
                break;

            case PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED:
                Bundle bundle = new Bundle();
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                        PhoneHmiConstants.BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY);
                if (mPbapNotSupportedFragment != null && mPbapNotSupportedFragment.getIsActive()) {
                    sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_FRAGMENT_SCREEN_PBAP_ACTIVE);
                    mPbapNotSupportedFragment.onPageSelected();
                } else {
                    mPbapNotSupportedFragment = mPbapNotSupportedFragment == null
                            ? new PbapNotSupportedFragment() : mPbapNotSupportedFragment;
                    sLogUtility.info(PhoneHmiLogIds.PHONEBOOK_FRAGMENT_SCREEN_PBAP_CREATING);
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
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to load connected device details view
     */
    public void loadConnectedDeviceDetails() {
        TraceLog.entryLog();
        if (getArguments() != null && getArguments().containsKey(PhoneHmiConstants
                .KEY_BUNDLE_ENTRY_TYPE) && PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY
                .equals(getArguments().get(PhoneHmiConstants
                .KEY_BUNDLE_ENTRY_TYPE))) {
            if (mConnectedDeviceDetailsFragment != null) {
                FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                fragmentTransaction.remove(mConnectedDeviceDetailsFragment);
                fragmentTransaction.commitAllowingStateLoss();
            }
            mConstraintLayoutDeviceDetails.setVisibility(View.GONE);

        } else {
            mConstraintLayoutDeviceDetails.setVisibility(View.VISIBLE);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mConnectedDeviceDetailsFragment = new ConnectedDeviceDetailsFragment();
            fragmentTransaction.replace(R.id.frame_layout_fragment_container_contact,
                    mConnectedDeviceDetailsFragment);
            fragmentTransaction.commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to reload the connected device details view
     */
    public void refreshConnectedDeviceDetails(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mConnectedDeviceDetailsFragment != null) {
            mConnectedDeviceDetailsFragment.setDeviceDetails(deviceData);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBF_RCDD_MCNNCTD_DVC_DTLS_FRGMNT_NULL);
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
                sLogUtility.warn(PhoneHmiLogIds.PBF_GAPCS_ACTIVE_DVC_DATA_NULL);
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
        checkAndLoadConnectedDeviceDetails();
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
        getArguments().clear();
        checkAndLoadConnectedDeviceDetails();
        if (mContactListFragment != null) {
            mPhoneBookFragmentListener.resetEntryType();
        }
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        sLogUtility.info(PhoneHmiLogIds.PH_PHONE_BOOK_FRAGEMENT_ON_PAGE_SELECTED);
        if (mContactListFragment != null && mPhoneBookFragmentListener.getActiveStatus()) {
            mPhoneBookFragmentListener.onPageSelected();
        } else {
            if (mContactListFragment != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " mContactListFragment.getActiveStatus() : "
                                + mPhoneBookFragmentListener.getActiveStatus());
                sLogUtility.info(PhoneHmiLogIds.PH_PBF_ON_PAGE_SELECTED_CLF_ACTIVE_STATUS,
                        mPhoneBookFragmentListener.getActiveStatus(),
                        "mContactListFragment.getActiveStatus(): "
                                + mPhoneBookFragmentListener.getActiveStatus());
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBF_OPS_MCNTCT_LIST_FRGMNT_NULL);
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
            mPhoneBookFragmentListener.onPageUnSelected();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mContactListFragment is null : " + mContactListFragment);
            sLogUtility.warn(PhoneHmiLogIds.PBF_OPUS_MCNTCT_LIST_FRGMNT_NULL);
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
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBF_NDSC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL);

        }
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        if (mConnectedDeviceDetailsFragment != null) {
            mConnectedDeviceDetailsFragment.updateMissedCallCountOnDndMode(count, deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBF_NMCCC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL);
        }
    }

    /**
     * @brief Method used for notifying market type change.
     * @param marketType : market type.
     */
    @Override
    public void notifyMarketTypeStatusChanged(int marketType) {
        TraceLog.entryLog();
        if (mContactListFragment != null && mPhoneBookFragmentListener != null) {
            mPhoneBookFragmentListener.setChangedMarketType(marketType);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.MARKET_AREA_UPDATION_FAILED);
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
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone_Book_Fragment packageName:" + packageName);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_TAC_PACKAGE_NAME, packageName);
            if (packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)) {
                //To set mIsCameraOpened when user navigates to Camera module
                mIsCameraOpened = true;
            } else {
                // Do nothing
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBF_PACKAGE_NAME_NULL);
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
        private final WeakReference<PhoneBookFragment> mPhoneBookFragment;

        /**
         * @brief Constructor
         * @param phoneBookFragment : PhoneBookFragment instance
         */
        public OnResumeHandler(PhoneBookFragment phoneBookFragment) {
            mPhoneBookFragment = new WeakReference<>(phoneBookFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneBookFragment phoneBookFragmentInstance = mPhoneBookFragment.get();
            if (phoneBookFragmentInstance == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "phoneBookFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PBF_HM_PHNBOOK_FRGMNT_INSTANCE_NULL);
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
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled type");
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
                loadConnectedDeviceDetails();
                if (mContactListFragment != null) {
                    mContactListFragment.setArguments(getArguments());
                }
            }
            mPbapProfileConnectionStatus = getActivePhoneConnectionStatus();
            updateConnectionStatus(mPbapProfileConnectionStatus);
            if (mContactListFragment != null) {
                mPhoneBookFragmentListener.scrollToStart(mLastPosition);
            }
            setLastPosition(PhoneHmiConstants.START_POSITION);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used for checking fragment's active status and then load ConnectedDeviceDetailsFragment.
     */
    private void checkAndLoadConnectedDeviceDetails() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBF_mIsActive_" + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_FRAGMENT_GET_IS_ACTIVE, mIsActive);
        if (mIsActive) {
            loadConnectedDeviceDetails();
        }
        TraceLog.exitLog();
    }

}