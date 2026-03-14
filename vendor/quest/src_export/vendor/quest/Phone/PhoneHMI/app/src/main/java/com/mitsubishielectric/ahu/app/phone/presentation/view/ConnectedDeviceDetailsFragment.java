
/**
 * @file        ConnectedDeviceDetailsFragment.java
 * @brief       This fragment class which hold all connected device details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.notifications.INotificationCenterManager;
import com.mitsubishielectric.ahu.app.phone.notifications.NotificationCenterManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Class used to show connected device details fragments
 */

public class ConnectedDeviceDetailsFragment extends Fragment implements
        View.OnClickListener, ICallDetailsView {

    /**
     * Instance of device data
     */
    private DeviceData mPrimaryDeviceData;

    /**
     * Instance of device data
     */
    private DeviceData mSecondaryDeviceData;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    @Nullable
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Presenter instance of active call
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of IRecentsPresenter.
     */
    @Nullable
    private IRecentsPresenter mRecentsPresenter;

    /**
     * instance of MaxConnectedDeviceDetails Fragment
     */
    private PrimaryConnectedDeviceDetailsFragment mPrimaryConnectedDeviceDetailsFragment;

    /**
     * instance of MaxConnectedDeviceDetails Fragment
     */
    private SecondaryConnectedDeviceDetailsFragment mSecondaryConnectedDeviceDetailsFragment;

    /**
     * Variables used tpo keep the instance of Framelayout
     */
    private FrameLayout mFrameSingle;

    /**
     * Variable used to keep the device id of primary device.
     */
    private String mPrimaryDeviceId;

    /**
     * Variable used to keep the device id of secondary device.
     */
    private String mSecondaryDeviceId;

    /**
     * Variable used to keep ActivePhone.
     */
    private String mActivePhone;

    /**
     * Variable to store device id.
     */
    private String mDeviceId;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Notification manager
     */
    private INotificationCenterManager mNotificationCenterManager;

    /**
     * @brief Constructor for ConnectedDeviceDetailsFragment.
     */
    public ConnectedDeviceDetailsFragment() {
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                ConnectedDeviceDetailsFragment.class.getSimpleName());
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(null);
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mNotificationCenterManager = NotificationCenterManager.getInstance(getContext());
    }

    /**
     * @brief The system calls this when creating the fragment.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View: Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_connected_device_details, container, false);
        Context context = view.getContext();
        FrameLayout framePrimary = view.findViewById(R.id.frame_layout_primaryFrame);
        mFrameSingle = view.findViewById(R.id.frame_layout_singleFrame);
        FrameLayout frameSecondary = view.findViewById(R.id.frame_layout_secondaryFrame);

        framePrimary.setOnClickListener(this);
        frameSecondary.setOnClickListener(this);
        mCallDetailsPresenter.addView(this);

        if (mDeviceDetailsPresenter != null) {
            // Check the multiphone support availability status
            boolean isMultiPhoneSupportEnabled = mDeviceDetailsPresenter.getMultiPhoneSupport();
            mLogerInstance.info(PhoneHmiLogIds.M_IS_MULTI_PHONE_SUPPORT_ENABLED, isMultiPhoneSupportEnabled,
                    "mIsMultiphoneSupportEnabled :  ");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsMultiPhoneSupportEnabled :  "
                    + isMultiPhoneSupportEnabled);
            mActivePhone = mDeviceDetailsPresenter.getActivePhone();
            mDeviceId = mActivePhone;

            // get the sorted list of connected devices for setting the tab order
            List<String> deviceDataList = mDeviceDetailsPresenter
                    .getSortedConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (deviceDataList != null && !deviceDataList.isEmpty()) {
                mLogerInstance.info(PhoneHmiLogIds.DEVICE_DATA_LIST_SIZE, deviceDataList.size(),
                        "deviceDataList size :  ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDataList size :  "
                        + deviceDataList.size());
                mLogerInstance.info(PhoneHmiLogIds.SORTED_DEVICE_IDS, deviceDataList.toString(),
                        "Sorted device ids :  ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Sorted device ids :  "
                        + deviceDataList.toString());
                if (deviceDataList.size() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO) {
                    mPrimaryDeviceId = deviceDataList
                            .get(PhoneHmiConstants.DEFAULT_DEVICE_INDEX);
                    mPrimaryDeviceData = mDeviceDetailsPresenter
                            .getConnectedDeviceDetails(mPrimaryDeviceId);
                    if (isMultiPhoneSupportEnabled) {
                        if (deviceDataList.size() > PhoneHmiConstants.CONNECTED_DEVICE_ONE
                                && mPrimaryDeviceData != null) {
                            mSecondaryDeviceId = deviceDataList
                                    .get(PhoneHmiConstants.DEFAULT_INDEX_ONE);
                            mSecondaryDeviceData = mDeviceDetailsPresenter
                                    .getConnectedDeviceDetails(mSecondaryDeviceId);
                            frameSecondary.setEnabled(true);
                            //fix for CACDF-32263 : multiple instances of device name is created.
                            //if only multi phone is enabled, then only
                            loadPrimaryDeviceDetails();
                        } else {
                            //If multi-phone is enabled and there is only one connected phone,
                            // then we will show it as single connected device
                            loadSingleDeviceDetails(context);
                        }
                        if (mPrimaryDeviceData == null) {
                            mLogerInstance.info(PhoneHmiLogIds.PRIMARY_DEVICE_DATA_NULL, "mPrimaryDeviceData null ");
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPrimaryDeviceData null ");
                            mPrimaryDeviceId = mSecondaryDeviceId;
                            mPrimaryDeviceData = mSecondaryDeviceData;
                            mSecondaryDeviceData = null;
                            mSecondaryDeviceId = "";
                            mActivePhone = mPrimaryDeviceId;
                        } else {
                            mLogerInstance.info(PhoneHmiLogIds.BOTH_DEVICES_AVAILABLE, "Both devices Available");
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Both devices Available");
                        }

                        mLogerInstance.info(PhoneHmiLogIds.ACTIVE_PHONE, mActivePhone,
                                "mActivePhone");
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "mActivePhone " + mActivePhone);
                        // fix for CACDF-32263 : multiple instances of device name is created.
                        loadSecondaryDeviceDetails();

                        if (mActivePhone != null && !mActivePhone.isEmpty()) {

                            if (mActivePhone.equals(mPrimaryDeviceId)) {
                                setPrimaryDeviceDetails(null);
                            } else if (mActivePhone.equals(mSecondaryDeviceId)) {
                                setSecondaryDeviceDetails(null);
                            } else {
                                mLogerInstance.info(PhoneHmiLogIds.NO_ACTIVE_PHONE, "No ActivePhone ");
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "No ActivePhone ");
                            }
                        } else {
                            mLogerInstance.info(PhoneHmiLogIds.ACTIVE_PHONE_NULL, "mActivePhone is null");
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "mActivePhone is null");
                        }
                    } else {
                        loadSingleDeviceDetails(context);
                    }
                }
            } else {
                mLogerInstance.info(PhoneHmiLogIds.DEVICE_LIST_EMPTY, "devicelist empty");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "devicelist empty");
            }
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This method to load primary device details
     */
    private void loadPrimaryDeviceDetails() {
        TraceLog.entryLog();
        if (mPrimaryDeviceData != null && mPrimaryDeviceData.getDeviceId() != null
                && mActivePhone != null && !mActivePhone.isEmpty()) {
            Bundle primaryBundle = new Bundle();
            primaryBundle.putParcelable(PhoneHmiConstants.KEY_BUNDLE_DEVICE_DATA, mPrimaryDeviceData);
            primaryBundle.putString(PhoneHmiConstants.KEY_BUNDLE_ACTIVE_DATA, mActivePhone);
            primaryBundle.putInt(PhoneHmiConstants.KEY_MISSED_COUNT, getMissedCallCount(mPrimaryDeviceId));
            if (mPrimaryConnectedDeviceDetailsFragment == null) {
                mPrimaryConnectedDeviceDetailsFragment = new PrimaryConnectedDeviceDetailsFragment();
            }
            mLogerInstance.info(PhoneHmiLogIds.LOAD_PRIMARY_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS,
                    mPrimaryDeviceData.deviceDetailsToString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.LOAD_PRIMARY_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS,
                    "OwnPhoneNumber: " + mPrimaryDeviceData.deviceDataValues(), Log.INFO);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_primaryFrame,
                    mPrimaryConnectedDeviceDetailsFragment);
            mPrimaryConnectedDeviceDetailsFragment.setArguments(primaryBundle);
            // fix for CACDF-32263 : multiple instances of device name is created.
            fragmentTransaction.commitAllowingStateLoss();
        } else {
            mLogerInstance.info(PhoneHmiLogIds.PRIMARY_DEVICE_DATA_NULL,
                    "mPrimaryDeviceData is null or No Active phone");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mPrimaryDeviceData is null or No Active phone");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to load secondary device details
     */
    private void loadSecondaryDeviceDetails() {
        TraceLog.entryLog();
        if (mSecondaryDeviceData != null && mSecondaryDeviceData.getDeviceId() != null
                && mActivePhone != null && !mActivePhone.isEmpty()) {
            Bundle secondaryBundle = new Bundle();
            secondaryBundle.putParcelable(PhoneHmiConstants.KEY_BUNDLE_DEVICE_DATA, mSecondaryDeviceData);
            secondaryBundle.putString(PhoneHmiConstants.KEY_BUNDLE_ACTIVE_DATA, mActivePhone);
            secondaryBundle.putInt(PhoneHmiConstants.KEY_MISSED_COUNT,
                    getMissedCallCount(mSecondaryDeviceId));
            mLogerInstance.info(PhoneHmiLogIds.LOAD_SECONDARY_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS,
                    mSecondaryDeviceData.deviceDetailsToString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.LOAD_SECONDARY_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS,
                    "OwnPhoneNumber: " + mSecondaryDeviceData.deviceDataValues(), Log.INFO);
            mSecondaryConnectedDeviceDetailsFragment =
                    new SecondaryConnectedDeviceDetailsFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_secondaryFrame,
                    mSecondaryConnectedDeviceDetailsFragment);
            mSecondaryConnectedDeviceDetailsFragment.setArguments(secondaryBundle);
            fragmentTransaction.commit();
        } else {
            mLogerInstance.info(PhoneHmiLogIds.SECONDARY_DEVICE_DATA_NULL,
                    "mSecondaryDeviceData is null or No Active phone");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mSecondaryDeviceData is null or No Active phone");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method load single device details
     * @param context : Represents context
     */
    private void loadSingleDeviceDetails(Context context) {
        TraceLog.entryLog();
        if (mPrimaryDeviceData !=  null && mPrimaryDeviceData.getDeviceId() != null) {
            if (mPrimaryConnectedDeviceDetailsFragment == null) {
                mPrimaryConnectedDeviceDetailsFragment = new PrimaryConnectedDeviceDetailsFragment();
            }
            mLogerInstance.info(PhoneHmiLogIds.LOAD_SINGLE_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS,
                    mPrimaryDeviceData.deviceDetailsToString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.LOAD_SINGLE_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS,
                    "OwnPhoneNumber: " + mPrimaryDeviceData.deviceDataValues(), Log.INFO);
            Bundle newBundle = new Bundle();
            newBundle.putParcelable(PhoneHmiConstants.KEY_BUNDLE_DEVICE_DATA, mPrimaryDeviceData);
            newBundle.putString(PhoneHmiConstants.KEY_BUNDLE_ACTIVE_DATA, mActivePhone);
            newBundle.putInt(PhoneHmiConstants.KEY_MISSED_COUNT, getMissedCallCount(mPrimaryDeviceId));
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_singleFrame,
                    mPrimaryConnectedDeviceDetailsFragment);
            mPrimaryConnectedDeviceDetailsFragment.setArguments(newBundle);
            // fix for CACDF-32263 : multiple instances of device name is created.
            fragmentTransaction.commitAllowingStateLoss();
            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
                mFrameSingle.setBackground(PhoneUtilities.getDrawableResource(context,
                        PhoneDrawableConstants.BACKGROUND_SELECTED_DEVICE));
            }
        } else {
            mLogerInstance.info(PhoneHmiLogIds.PRIMARY_DEVICE_DATA_NULL, "mPrimaryDeviceData is Null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "primaryDeviceData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle connected device taps.
     * @param view : variable to hold view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.VIEW_GET_ID, view.getId(), "view.getId():");
        mLogerInstance.info(PhoneHmiLogIds.ID_PRIMARY_FRAME, R.id.frame_layout_primaryFrame,
                "R.id.primaryFrame:  ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "view.getId():" + view.getId() + "R.id.primaryFrame:  " + R.id
                        .frame_layout_primaryFrame);
        int id = view.getId();
        if (id == R.id.frame_layout_primaryFrame) {
            mActivePhone = mPrimaryDeviceId;
            setPrimaryDeviceDetails(null);

        } else if (id == R.id.frame_layout_secondaryFrame) {
            mActivePhone = mSecondaryDeviceId;
            setSecondaryDeviceDetails(null);
        } else {
            mLogerInstance.warn(PhoneHmiLogIds.INVALID_VALUE, view.getId(), "Invalid value:");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid value:" + view.getId());

        }
        if (mActivePhone.compareTo(mDeviceId) != PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device ids are not equal "
                    + mActivePhone + "_mDeviceId " + mDeviceId);
            mDeviceId = mActivePhone;
            mDeviceDetailsPresenter.setActivePhone(mActivePhone);
            if (mPhoneBookPresenter != null && mRecentsPresenter != null) {
                mPhoneBookPresenter.setActivePhoneOnCall(mActivePhone);
                mRecentsPresenter.setActivePhoneOnCall(mActivePhone);
            }
        } else {
            mLogerInstance.info(PhoneHmiLogIds.PRIMARY_DEVICE_DATA_NULL,
                    "mPrimaryDeviceData is null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device ids are equal!");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id: " + mActivePhone);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Primary device details.
     * @param deviceData : DeviceData object.
     */
    private void setPrimaryDeviceDetails(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mPrimaryConnectedDeviceDetailsFragment != null) {
            mLogerInstance.info(PhoneHmiLogIds.ACTIVE_PHONE, mActivePhone, "Active phone: ");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Active phone-: " + mActivePhone);
            mPrimaryConnectedDeviceDetailsFragment.setDeviceDetailsVisiblity(true);
            if (mSecondaryConnectedDeviceDetailsFragment != null) {
                mSecondaryConnectedDeviceDetailsFragment.setDeviceDetailsVisiblity(false);
            }
            if (deviceData != null) {
                mPrimaryDeviceData = deviceData;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PCDDF_SPDD_mPrimaryDeviceData" + mPrimaryDeviceData);
            mPrimaryConnectedDeviceDetailsFragment.displayDetails(mPrimaryDeviceData, true);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Secondary device details.
     * @param deviceData : DeviceData object.
     */
    private void setSecondaryDeviceDetails(DeviceData deviceData) {
        TraceLog.entryLog();
        if (mPrimaryConnectedDeviceDetailsFragment != null && mSecondaryConnectedDeviceDetailsFragment != null) {
            mLogerInstance.info(PhoneHmiLogIds.ACTIVE_PHONE, mActivePhone, "Active phone- ");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Active phone:- " + mActivePhone);
            mPrimaryConnectedDeviceDetailsFragment.setDeviceDetailsVisiblity(false);
            mSecondaryConnectedDeviceDetailsFragment.setDeviceDetailsVisiblity(true);
            if (deviceData != null) {
                mSecondaryDeviceData = deviceData;
            }
            mSecondaryConnectedDeviceDetailsFragment.displayDetails(mSecondaryDeviceData, true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (isAdded()) {
            setDeviceDetails(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAdded False");
            mLogerInstance.info(PhoneHmiLogIds.CONNECTED_DEVICE_DETAILS_ISADDED_FALSE,
                    "isAdded False");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set active phone details.
     * @param deviceData : DeviceData object.
     */
    public void setDeviceDetails(DeviceData deviceData) {
        TraceLog.entryLog();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        if (mDeviceDetailsPresenter != null) {
            mActivePhone = mDeviceDetailsPresenter.getActivePhone();
            mDeviceId = mActivePhone;
            mLogerInstance.info(PhoneHmiLogIds.ACTIVE_PHONE, mActivePhone, "Active Phone : ");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Active Phone-: " + mActivePhone);

            if (mActivePhone.equals(mPrimaryDeviceId)) {
                setPrimaryDeviceDetails(deviceData);
            } else if (mActivePhone.equals(mSecondaryDeviceId)) {
                setSecondaryDeviceDetails(deviceData);
            } else {
                mLogerInstance.info(PhoneHmiLogIds.ACTIVE_PHONE, "invalid device ");
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "invalid device ");
            }
        } else {
            mLogerInstance.info(PhoneHmiLogIds.ACTIVE_PHONE, "mDeviceDetailsPresenter is null");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when the fragment is no longer attached to its activity.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        TraceLog.entryLog();
        mFragmentLog.logOnDetach();
        mCallDetailsPresenter = null;
        mPhoneBookPresenter = null;
        mRecentsPresenter = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration.
     * @param callId : Contains the active call Id.
     * @param duration : Contains the call duration.
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address.
     * @param state : Contains the audio transfer status.
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        //Do nothing
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //do nothing.
    }

    /**
     * @brief Overridden function used to remove the multi call screen.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        //Do nothing
    }

    /**
     * @brief Overridden function used to close PU0047 Popup
     */
    @Override
    public void closePU0047Popup() {
        //Do nothing
    }

    /**
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Close End and Dial popup
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mCallDetailsPresenter.removeView(this);

    }

    /**
     * @brief Method to update dnd status.
     * @param status : represents the dnd status.
     * @param deviceId : represents the device id.
     */
    public void updateDndStatus(boolean status, String deviceId) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectedDeviceDetailsFragment updateDndStatus device id + "
                + deviceId + " status :: " + status);
        if (mActivePhone != null && deviceId != null) {
            if (deviceId.equals(mPrimaryDeviceId)) {
                if (mPrimaryConnectedDeviceDetailsFragment != null) {
                    mPrimaryConnectedDeviceDetailsFragment.updateDndStatus(status);
                }
            } else if (deviceId.equals(mSecondaryDeviceId) && mSecondaryConnectedDeviceDetailsFragment != null) {
                mSecondaryConnectedDeviceDetailsFragment.updateDndStatus(status);
            } else {
                // Do Nothing
            }
        }
    }

    /**
     * @brief Method to update the missed call count
     * @param count : represents the missed call count;
     * @param deviceId : represents the device id.
     */
    public void updateMissedCallCountOnDndMode(int count, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ConnectedDeviceDetailsFragment device id + "
                + deviceId + " count :: " + count);
        if (mActivePhone != null && deviceId != null) {
            if (deviceId.equals(mPrimaryDeviceId)) {
                if (mPrimaryConnectedDeviceDetailsFragment != null) {
                    //fix for CACDF-32263 : missed call update callback is not received.
                    mPrimaryConnectedDeviceDetailsFragment.updateMissedCallCountDeviceName(count, deviceId);
                }
            } else if (deviceId.equals(mSecondaryDeviceId)
                    && mSecondaryConnectedDeviceDetailsFragment != null) {
                mSecondaryConnectedDeviceDetailsFragment.updateMissedCallCountDeviceName(count, deviceId);
            } else {
                // Do Nothing
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get missed call count for a given device id.
     * @param deviceId : represents the  device id.
     */
    private int getMissedCallCount(String deviceId) {
        int missedCallCount = PhoneHmiConstants.CONST_MISSED_CALLS_COUNT_ZERO;
        if (mNotificationCenterManager != null) {
            missedCallCount = mNotificationCenterManager.getMissedCallCount(deviceId);
        }
        return missedCallCount;
    }

    /**
     * @brief Overridden function called when the fragment is resumed from pause.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null
                && mCallDetailsPresenter != null
                && PhoneUtilities.isEightPointFourOrTenPointOneVariant(getContext())) {
            mActivePhone = mDeviceDetailsPresenter.getActivePhone();
            List<CallData> list = mCallDetailsPresenter.getCurrentCalls();
            if (list != null && !list.isEmpty()) {
                boolean isMultiPhoneSupportEnabled = mDeviceDetailsPresenter.getMultiPhoneSupport();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onResume isMultiphoneSupportEnabled : " + isMultiPhoneSupportEnabled);
                mLogerInstance.info(PhoneHmiLogIds.CONN_DEV_DET_FRGMNT_ON_RES_MULTI_PH_SUPPORT,
                        isMultiPhoneSupportEnabled);
                // CACDF-46635 : To switch connected devices based on call available.
                if (isMultiPhoneSupportEnabled) {
                    if (mActivePhone != null && !mActivePhone.isEmpty()) {
                        if (mActivePhone.equals(mPrimaryDeviceId)) {
                            setPrimaryDeviceDetails(null);
                        } else if (mActivePhone.equals(mSecondaryDeviceId)) {
                            setSecondaryDeviceDetails(null);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "onResume No ActivePhone ");
                            mLogerInstance.info(PhoneHmiLogIds.CONN_DEV_DET_FRGMNT_ON_RES_NO_ACTIVE_PHONE);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "onResume mActivePhone is null");
                        mLogerInstance.info(PhoneHmiLogIds.CONN_DEV_DET_FRGMNT_ON_RES_ACTIVE_PHONE_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onResume no calls available");
                mLogerInstance.info(PhoneHmiLogIds.CONN_DEV_DET_FRGMNT_ON_RES_NO_CALLS);
            }
        }
        TraceLog.exitLog();
    }
}