/**
 * @file        RecentsFragment.java
 * @brief       Fragment class used to show Recents call information ,SID:Recents_Contact_8.4
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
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
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Class used for showing recents fragment.
 */
public class RecentsFragment extends Fragment implements  IRecentsView,
        IDeviceDetailsView, IFavoriteDeviceDetailsView, IBasePager {

    /**
     * Repeating message used in tracelog
     */
    public static final String LOG_MSG_CONNECTIONSTATUS = "Connectionstatus->";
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
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Used for storing the connection status of  profile.
     */
    private int mConnectionStatus;

    /**
     * Instance of RecentsListFragment.
     */
    private RecentsListFragment mRecentsListFragment = new RecentsListFragment();

    /**
     * Instance of DownloadingFragment.
     */
    private DownloadingFragment mDownloadingFragment;

    /**
     * Instance of PbapNotSupportedFragment.
     */
    private PbapNotSupportedFragment mPbapNotSupportedFragment;
    /**
     * Instance of ConnectedDeviceDetailsFragment.
     */
    private ConnectedDeviceDetailsFragment mConnectedDeviceDetailsFragment;

    /**
     * Instance of RecentsListUnavailableFragment.
     */
    private RecentsListUnavailableFragment mRecentNotAvaialbleFragment;

    /**
     * To store active status of device.
     */
    private boolean mIsActive = false;

    /**
     * Instance of Timer.
     */
    private Timer mTimer;

    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler();

    /**
     * To store last position
     */
    private int mLastPosition = PhoneHmiConstants.START_POSITION;

    /**
     * Represents the active device id.
     */
    private String mActiveDeviceId;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable used for storing default value of recentlist type.
     */
    private int mDefaultRecentListType = 0;

    /**
     * @brief Constructor for RecentsFragment.
     */
    public RecentsFragment() {
        TraceLog.entryLog();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                RecentsFragment.class.getSimpleName());
        mOnResumeHandler = new OnResumeHandler(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when page selected if active.
     */
    public void loadRecentFragment() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();
            loadConnectedDeviceDetails();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
            sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_DEVICE_ID, deviceId,
                    "ActivePhone: " + deviceId);
            DeviceData activeDeviceData = mDeviceDetailsPresenter
                    .getDeviceConnectionStatus(deviceId);

            if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                        + activeDeviceData.toString());
                sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_DEVICE_DATA, activeDeviceData.toString(),
                        "activeDeviceData: " + activeDeviceData.toString());
                int connectionStatus = activeDeviceData.getProfileMap()
                        .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                updateRecentsList(connectionStatus);
            }
            mRecentsListFragment.scrollToStart(PhoneHmiConstants.START_POSITION);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RF_LRF_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CONNECTIONSTATUS + mConnectionStatus);
        TraceLog.exitLog();

    }

    /**
     * @brief This is an overridden method called when fragment is removed or replaced.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
        TraceLog.entryLog();
        stopTimer();
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden method called when page is created.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        TraceLog.entryLog();
        TraceLog.exitLog();

    }

    /**
     * @brief This Overridden method is called to have the fragment instantiate its user
     *        interface view.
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
        mRecentsPresenter.addView(this);
        mDeviceDetailsPresenter.addView(this);
        mConnectionStatus = getConnectionStatus();
        mActiveDeviceId = mDeviceDetailsPresenter.getActivePhone();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CONNECTIONSTATUS + mConnectionStatus);
        updateRecentsList(mConnectionStatus);
        loadConnectedDeviceDetails();
        mIsActive = true;
        View view = inflater.inflate(R.layout.fragment_recents, container, false);
        mContext = view.getContext();
        FrameLayout frameConnected = view.findViewById(R.id.frame_layout_fragment_container_recent);
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            frameConnected.setVisibility(View.GONE);
        } else {
            frameConnected.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This is an overridden method called when page is destroyed.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        mIsActive = false;
        mDeviceDetailsPresenter.removeView(this);
        mRecentsPresenter.removeView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        sLogUtility.info(PhoneHmiLogIds.PH_RECENT_FRAGEMENT_ON_PAGE_SELECTED);
        if (mRecentsListFragment != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " mRecentsFragment.getIsActive() : "
                            + mRecentsListFragment.getActiveStatus());
            sLogUtility.info(PhoneHmiLogIds.PH_RF_ON_PAGE_SELECTED_RLF_ACTIVE_STATUS,
                    mRecentsListFragment.getActiveStatus(),
                    "mRecentsListFragment.getActiveStatus(): "
                            + mRecentsListFragment.getActiveStatus());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRecentsListFragment null ");
            sLogUtility.warn(PhoneHmiLogIds.RF_OPS_MRCNTS_LIST_FRGMNT_NULL);
        }
        if (mRecentsListFragment != null && mRecentsListFragment.getActiveStatus()) {
            mRecentsListFragment.onPageSelected();
        }
        if (mPbapNotSupportedFragment != null && mPbapNotSupportedFragment
                .getIsActive()) {
            mPbapNotSupportedFragment.onPageSelected();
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
        sLogUtility.info(PhoneHmiLogIds.PH_RECENT_FRAGEMENT_ON_PAGE_UNSELECTED);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        if (mRecentsListFragment != null) {
            mRecentsListFragment.onPageUnSelected();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRecentsListFragment null ");
            sLogUtility.warn(PhoneHmiLogIds.RF_OPUS_MRCNTS_LIST_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notifyStatus screen change.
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
     * @brief Overridden method used for displaying new screen based on connection status.
     * @param deviceData : Instance of devicedata.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief Overridden method used for updating recents based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mIsActive) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();

            if (deviceId != null && deviceData != null
                    && deviceId.equals(deviceData.getDeviceId())) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActivePhone: " + deviceId);
                sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_PBAP_DEVICE_ID, deviceId,
                        "ActivePhone: " + deviceId);
                DeviceData activeDeviceData = mDeviceDetailsPresenter
                        .getDeviceConnectionStatus(deviceId);

                if (activeDeviceData != null && activeDeviceData.getProfileMap() != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData: "
                            + activeDeviceData.toString());
                    sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_PBAP_DEVICE_DATA, activeDeviceData.toString(),
                            "activeDeviceData: " + activeDeviceData.toString());
                    int connectionStatus = activeDeviceData.getProfileMap()
                            .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
                    updateRecentsList(connectionStatus);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeDeviceData null ");
                    sLogUtility.warn(PhoneHmiLogIds.RF_OPSC_ACTIVE_DVC_DATA_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "current deviceId is "
                        + "not equal to the deviceId got from deviceData ");
                sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_CURRENT_DEVICE_ID, true,
                        "current deviceId is " + "not equal to the deviceId got from deviceData ");
            }
            loadConnectedDeviceDetails();

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive: "
                    + mIsActive);
            sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_IS_ACTIVE, mIsActive,
                    "mIsActive: " + mIsActive);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a paired device details change is received
     *        from Phone service.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do nothing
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
            sLogUtility.info(PhoneHmiLogIds.RF_OAGSC_DEVICE_ID, deviceId);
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
                sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_GATEWAY_STATUS_ACTIVE, mIsActive,
                        "mIsActive: " + mIsActive);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "deviceData/mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.RF_OAGSC_DEVICE_DATA_NULL);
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

    }

    /**
     * @brief This method is used for handling the recents status change events.
     * @param deviceId : Represents the device id.
     * @param recentListSize : Size of the RecentsList.
     */
    @Override
    public void notifyRecentsListChanged(String deviceId, int recentListSize) {
        TraceLog.entryLog();
        mConnectionStatus = getConnectionStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CONNECTIONSTATUS + mConnectionStatus);
        updateRecentsList(mConnectionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked on resume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onResume:");
        /*Fix for CACDF-6634 Start*/
        mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
        /*Fix for CACDF-6634 End*/
        TraceLog.exitLog();
    }



    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
    public void onDownloadDataItemClick() {
        TraceLog.entryLog();
        displayFragment(PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onActivePhoneChanged Recentfragment");
        sLogUtility.info(PhoneHmiLogIds.RF_ON_ACTIVE_PHONE_CHANGED);
        checkAndLoadConnectedDeviceDetails();
        if (getActiveDeviceProfileStatus()
                && mRecentsPresenter != null
                && mRecentsPresenter.getActivePhoneConnectionStatus(deviceId) == BluetoothProfile.STATE_CONNECTED) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onActivePhoneChanged checkRecentsCount");
            checkRecentsCount();
        } else {
            displayFragment(PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED);
        }

        if (mRecentsListFragment != null) {
            mRecentsListFragment.scrollToStart(PhoneHmiConstants.START_POSITION);
            mRecentsListFragment.updateScrollPosition();
        }
        TraceLog.exitLog();
    }

    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do nothing.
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
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();
        mConnectionStatus = getConnectionStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CONNECTIONSTATUS
                + mConnectionStatus);
        updateRecentsList(mConnectionStatus);
        TraceLog.exitLog();
    }


    /**
     * @brief Method used for returning to Recents Screen.
     * @param position : index position.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void replaceContactInfoScreen(int position, String deviceId) {
        TraceLog.entryLog();
        if (mRecentsListFragment != null) {
            mRecentsListFragment.setActiveStatus(true);
            mRecentsListFragment.setIsShowing(true);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RF_RCIS_MRCNTS_LIST_FRGMNT_NULL);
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
        this.mLastPosition = position;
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
     * @brief Method to notify dnd status for
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        if (mConnectedDeviceDetailsFragment != null) {
            mConnectedDeviceDetailsFragment.updateDndStatus(status, deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentsFragment notifyDndStatusChanged");
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RF_NDSC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL);

        }
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        if (mConnectedDeviceDetailsFragment != null
                && !PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mConnectedDeviceDetailsFragment.updateMissedCallCountOnDndMode(count, deviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RF_NMCCC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL);
        }
    }

    /**
     * @brief Method used for updating the recent screen based on the connection status.
     *        This method used to check the connection status of the device.
     *        If it is connected,then need to check recents list count,else greyed out the
     *        recents tab.
     * @param connectionStatus : Represents the connection status of the device.
     */
    private void updateRecentsList(int connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectionStatus: " + connectionStatus);
        sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_RECENT_LIST_STATUS, connectionStatus,
                "ConnectionStatus: " + connectionStatus);
        switch (connectionStatus) {
            case BluetoothProfile.STATE_CONNECTED:
                //changing recentlist type to default value
                mRecentsPresenter.setRecentListType(mRecentsPresenter.getRecentListType());
                checkRecentsCount();
                break;

            case BluetoothProfile.STATE_DISCONNECTED:
                //changing recentlist type to default value.
                mRecentsPresenter.setRecentListType(mDefaultRecentListType);
                stopTimer();
                displayFragment(PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED);
                break;

            default:
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid connection status!"
                        + connectionStatus);
                sLogUtility.warn(PhoneHmiLogIds.RECENT_FRAGMENT_RECENT_LIST_STATUS_INVALID, connectionStatus,
                        "Invalid connection status!" + connectionStatus);
                break;
        }
    }

    /**
     * @brief Method used for getting the connection status of HFP profile.
     * @return int: Returns the HFP profile connection status.
     */
    private int getConnectionStatus() {
        TraceLog.entryLog();
        mConnectionStatus = PhoneHmiConstants.PROFILE_NOT_CONNECTED;
        if (mRecentsPresenter != null) {
            //Method invoked for checking the connection status of the device.
            mConnectionStatus = mRecentsPresenter.getConnectionStatus();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentsPresenter object is null!");
            sLogUtility.warn(PhoneHmiLogIds.RF_GCS_RCNTS_PRSNTR_OBJ_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device connectionStatus:"
                + mConnectionStatus);
        sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_CONNECTION_STATUS, mConnectionStatus,
                "Device connectionStatus:" + mConnectionStatus);
        TraceLog.exitLog();
        return mConnectionStatus;
    }

    /**
     * @brief Method used for checking the recents count and load the screen based on this.
     */
    private void checkRecentsCount() {
        TraceLog.entryLog();
        if (mRecentsPresenter != null) {
            String deviceId = mDeviceDetailsPresenter.getActivePhone();
            int recentListCount;
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                recentListCount = mRecentsPresenter.getRecentsListCountAfterPhoneChanged(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getRecentsListCountAfterPhoneChanged:"
                        + recentListCount);
                sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_EIGHT_POINT_RECENT_LIST_COUNT, recentListCount);
            } else {
                recentListCount = mRecentsPresenter.getRecentsListCount(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "7 inch recentlist count" + recentListCount);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentListCount:" + recentListCount
                    + " deviceId " + deviceId);
            sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_RECENTS_COUNT, recentListCount,
                    "RecentListCount:" + recentListCount + " deviceId " + deviceId);
            //Initially recents screen will be loaded with activity indicator,
            // then after fetching list, recent list screen will be loaded.
            /* Fix for CACDF-103413 */
            HashMap<String, Boolean> zeroRecentsMap = mRecentsPresenter.getZeroListMap();
            if (recentListCount == PhoneHmiConstants.NO_CONTACTS_COUNT) {
                if (!zeroRecentsMap.isEmpty()) {
                    if (zeroRecentsMap.get(deviceId) != null) {
                        if (zeroRecentsMap.get(deviceId)) { /* Fix for CACDF-103413 */
                            displayFragment(PhoneHmiConstants.SCREEN_ID_NO_RECENTS_LIST);
                        } else {
                            displayFragment(PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS);
                        }
                    } else {
                        displayFragment(PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS);
                    }
                } else {
                    displayFragment(PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS);
                }
            } else if (recentListCount > PhoneHmiConstants.NO_CONTACTS_COUNT) {
                displayFragment(PhoneHmiConstants.SCREEN_ID_RECENTS_LIST);
            } else {
                displayFragment(PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RecentsPresenter instance is null!");
            sLogUtility.warn(PhoneHmiLogIds.RF_CRC_RCNTS_PRSNTR_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get profile status of active phone
     */
    private boolean getActiveDeviceProfileStatus() {
        boolean isPbapSupported = true;
        String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " activeDeviceId"
                + activeDeviceId);
        Map<String, DeviceData> deviceListMap =
                mDeviceDetailsPresenter.getPairedDevicesListMap();
        if (deviceListMap != null && activeDeviceId != null) {
            DeviceData activeDeviceData = deviceListMap.get(activeDeviceId);
            if (activeDeviceData != null) {
                isPbapSupported = mDeviceDetailsPresenter.getProfileSupportingStatus(
                        activeDeviceData, PhoneHmiConstants.KEY_PBAP_PROFILE);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " isPbapSupported"
                + isPbapSupported);
        sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_PBAP_SUPPORT, isPbapSupported);
        return isPbapSupported;
    }

    /**
     * @brief Method used to display screen based on the screen id.
     * @param screenId : Integer value represents various screen id.
     */
    private void displayFragment(int screenId) {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentManager fragmentManager = getChildFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ScreenId:" + screenId);
            sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_SCREEN_ID, screenId, "ScreenId:"
                    + screenId);
            Fragment fragment = fragmentManager.findFragmentById(R.id.frame_layout_recents);
            switch (screenId) {
                case PhoneHmiConstants.SCREEN_ID_RECENTS_LIST:
                    if (fragment != null && fragment instanceof RecentsListFragment && fragment.isVisible()) {
                        mRecentsListFragment.updateRecentsList();
                    } else {
                        fragmentTransaction.replace(R.id.frame_layout_recents,
                                mRecentsListFragment).commitAllowingStateLoss();
                    }
                    break;

                case PhoneHmiConstants.SCREEN_ID_DOWNLOADING_PROGRESS:
                    //fix for Memory leak optimization
                    if (mDownloadingFragment == null) {
                        mDownloadingFragment = new DownloadingFragment();
                    }
                    if (fragment != null && fragment instanceof DownloadingFragment && fragment.isVisible()) {
                        mDownloadingFragment.onPageSelected();
                    } else {
                        fragmentTransaction.replace(R.id.frame_layout_recents,
                                mDownloadingFragment).commitAllowingStateLoss();
                    }
                    break;

                case PhoneHmiConstants.SCREEN_ID_PBAP_NOT_SUPPORTED:
                    if (fragment != null && fragment instanceof PbapNotSupportedFragment && fragment.isVisible()) {
                        sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_SCREEN_PBAP_ACTIVE);
                        mPbapNotSupportedFragment.onPageSelected();
                    } else {
                        Bundle bundle = new Bundle();
                        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE, PhoneHmiConstants
                                .BUNDLE_ENTRY_TYPE_RECENTS_ENTRY);
                        mPbapNotSupportedFragment = mPbapNotSupportedFragment == null
                                ? new PbapNotSupportedFragment() : mPbapNotSupportedFragment;
                        sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_SCREEN_PBAP_CREATING);
                        if (mPbapNotSupportedFragment.isStateSaved()) {
                            mPbapNotSupportedFragment.getArguments().putString(
                                    PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                                    PhoneHmiConstants.BUNDLE_ENTRY_TYPE_RECENTS_ENTRY);
                        } else {
                            mPbapNotSupportedFragment.setArguments(bundle);
                        }
                        fragmentTransaction.replace(R.id.frame_layout_recents,
                                mPbapNotSupportedFragment).commitAllowingStateLoss();
                    }
                    break;

                case PhoneHmiConstants.SCREEN_ID_NO_RECENTS_LIST:
                    //fix for Memory leak optimization
                    if (mRecentNotAvaialbleFragment == null) {
                        mRecentNotAvaialbleFragment = new RecentsListUnavailableFragment();
                    }
                    //CACDF-115727 : If RecentsListUnavailableFragment is already added and is visible.
                    // Avoiding recreating the fragment
                    if (fragment instanceof RecentsListUnavailableFragment && fragment.isVisible()) {
                        mRecentNotAvaialbleFragment = (RecentsListUnavailableFragment) fragment;
                        mRecentNotAvaialbleFragment.updateNoRecentsText();
                    } else {
                        fragmentTransaction.replace(R.id.frame_layout_recents,
                                mRecentNotAvaialbleFragment).commitAllowingStateLoss();
                    }
                    break;

                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid screen id!");
                    sLogUtility.warn(PhoneHmiLogIds.RECENT_FRAGMENT_SCREEN_ID_INVALID, screenId,
                            "Invalid" + " screen id!");
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "View not attached or null");
            sLogUtility.warn(PhoneHmiLogIds.RF_DF_VIEW_NOT_ATTACHED_OR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to load connected device details view
     */
    public void loadConnectedDeviceDetails() {
        TraceLog.entryLog();
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mConnectedDeviceDetailsFragment = new ConnectedDeviceDetailsFragment();
            fragmentTransaction.replace(R.id.frame_layout_fragment_container_recent,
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
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mConnectedDeviceDetailsFragment null: ");
            sLogUtility.warn(PhoneHmiLogIds.RF_RCDD_MCNNCTD_DVC_DTLS_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for starting timer.
     */
    private void startTimer() {
        TraceLog.entryLog();
        stopTimer();
        mTimer = new Timer();
        TimerTask mTimerTask = new TimerTask() {
            @Override
            public void run() {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        updateRecentsList(mConnectionStatus);
                    }
                });
            }
        };
        // Repeat the same runnable code block again within one minute for updating recent list.
        mTimer.schedule(mTimerTask, PhoneHmiConstants.ZERO_MILLI_SECONDS,
                PhoneHmiConstants.SIXTY_THOUSAND_MILLI_SECONDS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for stopping timer.
     */
    private void stopTimer() {
        TraceLog.entryLog();
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean getIsActive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_GET_IS_ACTIVE, mIsActive,
                "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief Method used to set screen visibility status.
     * @param screenStatus : screen visibility status.
     */
    public void setScreenShowingStatus(boolean screenStatus) {
        TraceLog.entryLog();
        if (mRecentsListFragment != null && mRecentsListFragment.getActiveStatus()) {
            mRecentsListFragment.setIsShowing(screenStatus);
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
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for mPhoneBookFragment instance
         */
        private final WeakReference<RecentsFragment> mRecentsFragment;

        /**
         * @brief Constructor
         * @param recentsFragment : RecentsFragment instance
         */
        public OnResumeHandler(RecentsFragment recentsFragment) {
            mRecentsFragment = new WeakReference<>(recentsFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            RecentsFragment recentsFragmentInstance = mRecentsFragment.get();
            if (recentsFragmentInstance == null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "recentsFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.RF_HM_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            if (type == ON_RESUME) {
                recentsFragmentInstance.handleOnResume();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.RF_HM_UNHANDLED_TYPE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unhandled type");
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
            mConnectionStatus = getConnectionStatus();
            mActiveDeviceId = mDeviceDetailsPresenter.getActivePhone();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CONNECTIONSTATUS + mConnectionStatus);
            startTimer();
            updateRecentsList(mConnectionStatus);
            if (mRecentsListFragment != null) {
                mRecentsListFragment.scrollToStart(mLastPosition);
            }
            setLastPosition(PhoneHmiConstants.START_POSITION);
            //CACDF-157767 : resetting camera value to default.
            mRecentsListFragment.setIsCameraOpened(false);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used for checking fragment's active status and then load ConnectedDeviceDetailsFragment.
     */
    private void checkAndLoadConnectedDeviceDetails() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "RF_mIsActive_" + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.RECENT_FRAGMENT_GET_IS_ACTIVE, mIsActive);
        if (mIsActive) {
            loadConnectedDeviceDetails();
        }
        TraceLog.exitLog();
    }
}