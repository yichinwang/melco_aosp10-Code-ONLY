/**
 * @file        MultiCallFragment.java
 * @brief       Fragment class used to show multi call screen
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.CallViewHandler;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief This class is a fragment class used to handle the multi call process.
 */
public class MultiCallFragment extends Fragment implements View.OnClickListener,
        IDeviceDetailsView, IBasePager {

    /**
     * Tags for Fragments
     */
    private static final String TAG_CALL_KEYPAD_FRAGMENT = "TAG_CALL_KEYPAD_FRAGMENT";
    private static final String PARAM_VIEW_NULL = "MultiCallFragment View Null";
    private static final String PARAM_IS_ACTIVE = "MultiCallFragment isActive : ";
    private static final String PARAM_CALLBACK_NULL = "MultiCallFragment mCallback Null";
    private static final String PARAM_CALL_VIEW_HANDLER_NULL = "MultiCallFragment mCallViewHandler Null";
    private static final String PARAM_CALLER_IMAGE_NULL = "MultiCallFragment getCallerImage mCallback Null";

    /**
     * Ui components
     */
    private ToggleButton mTgBtnCallJoin;
    private ToggleButton mTgBtnCallTransfer;
    private ImageView mImageViewFavoriteIcon;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList = new ArrayList<>();

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of class which handles view actions.
     */
    private CallViewHandler mCallViewHandler;

    /**
     * Instance of CallBackgroundActiveListener
     */
    private CallBackgroundActiveListener mCallback;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of 10.1 Portrait KeypadCallPortraitFragment
     */
    private KeypadCallPortraitFragment mKeypadCallPortraitFragment = null;

    /*
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Runnable instance to implement start handler
     */
    private Runnable mRunnable;

    /**
     * @brief Constructor used to set MultiCallFragment values.
     */
    public MultiCallFragment() {
        TraceLog.entryLog();
        mCallViewHandler = new CallViewHandler(getContext());
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                MultiCallFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked when fragment created.
     * @param savedInstanceState : Bundle instance
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
        mCallViewHandler = new CallViewHandler(getContext());
    }

    /**
     * @brief Overridden method invoked when fragment destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        mCallViewHandler = null;
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                            fragment.
     * @param container : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     * @return View Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        setActiveStatus(true);
        View view = inflater.inflate(R.layout.fragment_multi_call, container, false);
        initViews(view);
        updateCallScreen();
        mCallback = (CallBackgroundActiveListener) getContext();
        getCallerImage();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
            loadKeypadForPortraitVariants();
        }
        //CACDF-147665 fix for status bar color change
        if (mCallDetailsPresenter.checkActiveCallIsInProgress()) {
            getCallerImage();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        mFragmentLog.logOnStart();
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setChecked(false);
        }
        // CACDF-64112 : part of phoneHMI optimization
        // implement a runnable interface for onstart
        mRunnable = new TimerHandleMultiOnStart();
        mHandler.postDelayed(mRunnable,
                PhoneHmiConstants.PHONE_ON_START_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un mute mic if second call is initiated
     */
    public void multiCallMuteActiveCheck() {
        TraceLog.entryLog();
        if (mCallDataList != null
                && mCallDataList.size() > PhoneHmiConstants.CALL_COUNT_SINGLE) {
            for (CallData data : mCallDataList) {
                if (data.getCallStatus() == CallData.CALL_STATE_DIALING
                        && (mCallDetailsPresenter != null && mCallDetailsPresenter.getMuteStatus())) {
                    mCallDetailsPresenter.setMuteStatus(false);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click events.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        if (view != null) {
            int id = view.getId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Multi onClick GET_ID" + id);
            mLogUtility.info(PhoneHmiLogIds.MCF_ONCLICK_VIEW_ID, "View id " + id);
            if (id == R.id.relative_layout_multi_call_end) {
                mCallViewHandler.actionMultiCallEnd();

            } else if (id == R.id.toggle_button_multi_call_swap_resume) {
                mCallViewHandler.actionMultiCallSwapResume();

            } else if (id == R.id.toggle_button_multi_call_mute) {
                mCallViewHandler.actionMultiCallMute();

            } else if (id == R.id.toggle_button_multi_call_transfer_to_phone
                    || id == R.id.relative_layout_multi_call_transfer) {
                mCallViewHandler.actionMultiCallTransferPhone();

            } else if (id == R.id.linear_layout_hold_call_area) {
                mCallViewHandler.actionMultiCallHoldCallArea();

            } else if (id == R.id.toggle_button_multi_call_join_call) {
                mCallViewHandler.actionMultiCallJoinCallArea();

            } else if (id == R.id.favorite_icon_touch_area) {
                mCallViewHandler.actionFavoriteContact((View) mImageViewFavoriteIcon,
                        PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled button");
                mLogUtility.warn(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_ON_CLICK_UNHANDLED_BUTTON,
                        "MultiCallFragment onClick unhandled button",
                        "MultiCallFragment onClick unhandled button");

            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_VIEW_NULL);
            mLogUtility.warn(PhoneHmiLogIds.MCF_OC_VIEW_NULL);
        }
    }

    /**
     * @brief This is an overridden function called to update screen changes
     * @param screenId : screen ID
     */
    @Override
    public void onChangeScreen(int screenId) {
        // Do nothing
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
     * @brief Function is used to initialize UI Components.
     * @param view : View object for the fragment's UI.
     */
    private void initViews(View view) {
        TraceLog.entryLog();
        if (view != null) {

            ToggleButton mTgBtnCallMute = view.findViewById(R.id.toggle_button_multi_call_mute);
            mTgBtnCallMute.setOnClickListener(this);

            ToggleButton tgBtnCallResume = view.findViewById(R.id.toggle_button_multi_call_swap_resume);
            tgBtnCallResume.setOnClickListener(this);
            mTgBtnCallTransfer = view.findViewById(R.id.toggle_button_multi_call_transfer_to_phone);
            mTgBtnCallTransfer.setOnClickListener(this);
            mTgBtnCallJoin = view.findViewById(R.id.toggle_button_multi_call_join_call);
            mTgBtnCallJoin.setOnClickListener(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mTgBtnCallJoin.setChecked() " + mTgBtnCallJoin.isChecked());
            LinearLayout llHoldCallArea = view.findViewById(R.id.linear_layout_hold_call_area);
            llHoldCallArea.setOnClickListener(this);
            RelativeLayout rlFavoriteIconArea;
            rlFavoriteIconArea = view.findViewById(R.id.favorite_icon_touch_area);
            rlFavoriteIconArea.setOnClickListener(this);
            mImageViewFavoriteIcon = view.findViewById(R.id.image_view_multi_call_favorite_icon);
            mImageViewFavoriteIcon.setContentDescription(PhoneHmiConstants
                    .PHONE_MULTI_CALL_FAVORITE_ICON_DESCRIPTION);
            RelativeLayout rlContactName = view.findViewById(R.id.relative_layout_active_call_contact_name);
            RelativeLayout rlHoldContactName = view.findViewById(R.id.relative_layout_hold_call_contact_name);
            View callDurationView = view.findViewById(R.id.call_duration_view);
            FrameLayout multiCallOverLay = view.findViewById(R.id.incoming_multicall_overlay);


            TextView mTxtActiveCallPhoneInfo = view.findViewById(R.id.text_view_active_call_info);
            TextView mTxtActiveCallStatus = view.findViewById(R.id.text_view_connected_phone_status);
            TextView mTxtActiveCallContactName = view.findViewById(R.id.text_view_active_call_contact_name);
            TextView mTxtActiveCallContactNumber = view
                    .findViewById(R.id.text_view_active_call_contact_number);
            TextView mTxtActiveCallDuration = view.findViewById(R.id.text_view_active_call_call_duration);
            TextView mTextMultiViewTransferStatus = view.findViewById(R.id.text_view_transfer_phone_status);
            TextView mTextViewMultiAudioTransfer = view.findViewById(R.id.text_view_multi_audio_transfer);
            TextView mTxtHoldCallPhoneInfo = view.findViewById(R.id.text_view_hold_phone_info);
            TextView mTxtHoldCallContactName = view.findViewById(R.id.text_view_hold_call_contact_name);
            TextView mTxtHoldCallContactNumber = view.findViewById(R.id.text_view_hold_call_contact_number);
            RelativeLayout relativeLayoutBtnEndCall = view.findViewById(R.id.relative_layout_multi_call_end);
            relativeLayoutBtnEndCall.setOnClickListener(this);
            mCallViewHandler.setViewsForMultiCall(relativeLayoutBtnEndCall, mTgBtnCallTransfer,
                    mTgBtnCallMute, mTxtActiveCallPhoneInfo, mTxtActiveCallStatus,
                    mTxtActiveCallContactName, mTxtActiveCallContactNumber, mTxtActiveCallDuration,
                    mTxtHoldCallPhoneInfo, mTxtHoldCallContactName, mTxtHoldCallContactNumber,
                    mTgBtnCallJoin, tgBtnCallResume, llHoldCallArea, rlContactName,
                    rlHoldContactName, mImageViewFavoriteIcon, callDurationView, multiCallOverLay,
                    mTextMultiViewTransferStatus, mTextViewMultiAudioTransfer, rlFavoriteIconArea,
                    null, null, null);
            mCallViewHandler.setCallData(mCallDataList);
            mCallViewHandler.setMultiCallViews(PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, PARAM_VIEW_NULL);
            mLogUtility.warn(PhoneHmiLogIds.MCF_IV_VIEW_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to load keypad within the multi-call screen for 10.1 P variant.
     */
    private void loadKeypadForPortraitVariants() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Loading keypad for 10.1-Portrait");
        if (mKeypadCallPortraitFragment == null) {
            mKeypadCallPortraitFragment = new KeypadCallPortraitFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_keypad, mKeypadCallPortraitFragment,
                    TAG_CALL_KEYPAD_FRAGMENT)
                    .commitAllowingStateLoss();
            fragmentTransaction.addToBackStack(TAG_CALL_KEYPAD_FRAGMENT);
            setKeypadCallOptionCallKeypad();
        } else {
            //Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set visibility of call buttons in 10.1 P call screens corresponding to connected
     *        devices and active calls.
     */
    private void setKeypadCallOptionCallKeypad() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MultiCallFragment setKeypadCallOptionCallKeypad");
        if (mKeypadCallPortraitFragment != null && mKeypadCallPortraitFragment.getActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MultiCallFragment ActiveStatus: " + mIsActive);
            mKeypadCallPortraitFragment.setKeypadCallOption();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MultiCallFragment setKeypadCallOptionCallKeypad "
                    + "mKeypadCallPortraitFragment Null");
            mLogUtility.warn(PhoneHmiLogIds.MCF_SKCOCK_MKEYPAD_CALL_PORTRAIT_FRGMNT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_IS_ACTIVE + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE, mIsActive,
                PARAM_IS_ACTIVE + mIsActive);
        return mIsActive;
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_IS_ACTIVE + isActive);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_SET_ACTIVE_STATUS_IS_ACTIVE, isActive,
                PARAM_IS_ACTIVE + isActive);
        this.mIsActive = isActive;
        mCallViewHandler.setActiveStatus(isActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to store the active call list and update the call details.
     * @param callDataList : Contains the call detail list
     */
    public void setCallData(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            this.mCallDataList = new ArrayList<>(callDataList);
            if (mCallViewHandler != null) {
                mCallViewHandler.setCallData(callDataList);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " datalist : "
                        + callDataList);
                mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_CALL_DATALIST, true,
                        " datalist : " + callDataList);
                if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
                    if (mKeypadCallPortraitFragment != null && mKeypadCallPortraitFragment.getActiveStatus()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive: " + mIsActive);
                        mKeypadCallPortraitFragment.callStatusChangedForBase(callDataList);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadCallPortraitFragment Null ");
                        mLogUtility.warn(PhoneHmiLogIds.MCF_SCD_MKEYPAD_CALL_PORTRAIT_FRGMNT_NULL);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.MCF_SCD_MCALL_VIEW_HANDLER_NULL);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_CALL_DATALIST_NULL,
                    "MultiCallFragment setCallData callDataList null",
                    "MultiCallFragment setCallData callDataList null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to switch multi call information.
     */
    public void switchToUpdateMultiCallInformation() {
        TraceLog.entryLog();
        CallData callData;
        if (mCallDataList != null) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                if (callData != null) {
                    if (callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        mCallViewHandler.updateHoldCallInformation(callData);
                    } else if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        mCallViewHandler.updateMultiActiveCallInformation(callData,
                                PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
                    } else {
                        //Do Nothing
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to refresh the call details to the UI components.
     */
    public void refreshScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_REFRESH_SCREEN_IS_ACTIVE, mIsActive,
                "mIsActive : " + mIsActive);
        if (mIsActive) {
            if (mCallViewHandler != null) {
                mCallViewHandler.initialFavoriteStatusView(mImageViewFavoriteIcon,
                        PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.MCF_RS_MCALL_VIEW_HANDLER_NULL);
            }
            updateCallScreen();
            getCallerImage();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update the call details to the UI components.
     */
    private void updateCallScreen() {
        TraceLog.entryLog();
        CallData callData;
        boolean isHoldAreaUpdated = false;
        if (mCallDataList != null) {
            for (int i = 0; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                if (callData != null) {
                    mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_CALLDATA,
                            callData.toString());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.toString() " + callData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_PERSNL_DATA,
                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallId() and callData.getCallNumber()" + callData.callDataValues());
                    switch (callData.getCallStatus()) {
                        case CallData.CALL_STATE_DIALING:
                            mCallViewHandler.updateConnectingCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
                            break;

                        case CallData.CALL_STATE_ACTIVE:
                            mCallViewHandler.updateActiveCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
                            break;

                        case CallData.CALL_STATE_TERMINATED:
                            isHoldAreaUpdated = true; //Call Terminated information displayed in
                            // Hold area.
                            mCallViewHandler.updateTerminatedCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
                            break;

                        case CallData.CALL_STATE_HOLD:
                            isHoldAreaUpdated = true;
                            mCallViewHandler.updateHoldCallScreen(callData);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Default case : "
                                    + callData.getCallStatus());
                            mLogUtility.warn(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_DEFAULT_CASE,
                                    "Default case",
                                    "Default case :  " + callData.getCallStatus());
                            break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "updateCallScreen CallData is null");
                    mLogUtility.warn(PhoneHmiLogIds.MCF_UCS_CALL_DATA_NULL);
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Is hold call Available: "
                    + isHoldAreaUpdated);
            mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_IS_HOLD_CALL_AVILABLE,
                    isHoldAreaUpdated, "Is hold call Available: " + isHoldAreaUpdated);
            if (!isHoldAreaUpdated) {
                mCallViewHandler.updateHoldAreaWithActiveCallInfo(PhoneHmiConstants
                        .CALL_SCREEN_PHONE_MULTI_CALL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null");
            mLogUtility.warn(PhoneHmiLogIds.MCF_UCS_CALL_DATA_LIST_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to update call duration after formatting the duration.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     */
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "duration: " + duration + "/");
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_UPDATE_CALL_DURATION_CALL_ID, callId,
                "duration: " + duration + "/" + callId);
        mCallViewHandler.updateMultiCallDuration(callId, duration);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check and update the mute status of active call.
     */
    public void checkMuteStatus() {
        TraceLog.entryLog();
        mCallViewHandler.checkMuteStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id: " + deviceId + "Audio State: "
                + state);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_DEVICE_ID,
                deviceId, "Device Id: " + deviceId);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_AUDIO_STATE,
                state, "Audio State: " + state);
        mCallViewHandler.multiCallAudioTransferStatusChanged(deviceId, state);
        if (mTgBtnCallTransfer != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Final mTgBtnCallTransfer.isChecked() "
                    + mTgBtnCallTransfer.isChecked());
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mTgBtnCallTransfer is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do Nothing
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do nothing
    }

    /**
     * @brief Override method to notify the connected device AudioGateWay State change
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do nothing
    }

    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do nothing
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
     * @brief Function used to get caller image for Multi call
     */
    public void getCallerImage() {
        TraceLog.entryLog();
        Bitmap bitmapActive = null;
        Bitmap bitmapHold = null;
        boolean isScreenVisible = mCallDetailsPresenter.getCallScreenVisibleStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isScreenVisible : "
                + isScreenVisible);
        if (isScreenVisible) {
            if (mCallDataList != null && !mCallDataList.isEmpty()) {
                for (int i = 0; i < mCallDataList.size(); i++) {
                    CallData callData = mCallDataList.get(i);
                    if (callData != null && !callData.getIsConference()) {
                        if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                            switch (callData.getCallStatus()) {

                                case CallData.CALL_STATE_DIALING:
                                case CallData.CALL_STATE_ACTIVE:
                                    bitmapActive = mCallViewHandler.getCallerImageForCall(callData);
                                    mLogUtility.info(PhoneHmiLogIds.PH_MCF_BITMAP_ACTIVE);
                                    break;

                                case CallData.CALL_STATE_HOLD:
                                    bitmapHold = mCallViewHandler.getCallerImageForCall(callData);
                                    mLogUtility.info(PhoneHmiLogIds.PH_MCF_BITMAP_HOLD);
                                    break;

                                default:
                                    //do nothing
                                    break;
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData is null");
                        mLogUtility.warn(PhoneHmiLogIds.MCF_GCI_CALL_DATA_NULL);
                    }
                }
                if (mCallback != null) {
                    mCallback.displayBackgroundImageMultiCall(bitmapActive, bitmapHold);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_CALLBACK_NULL);
                    mLogUtility.warn(PhoneHmiLogIds.MCF_GCI_MCALL_BACK_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null");
                mLogUtility.warn(PhoneHmiLogIds.MCF_GCI_CALL_DATA_LIST_NULL);
            }
        } else {
            if (mCallback != null) {
                mCallback.removeBackgroundImage();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_CALLBACK_NULL);
                mLogUtility.warn(PhoneHmiLogIds.MCF_GCI_MCALLBACK_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the current tab is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        getCallerImage();
        if (mCallViewHandler != null) {
            mCallViewHandler.initialFavoriteStatusView(mImageViewFavoriteIcon,
                    PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.MCF_OPS_MCALL_VIEW_HANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the current tab is not selected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (mCallback != null) {
            mCallback.removeBackgroundImage();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_CALLBACK_NULL);
            mLogUtility.warn(PhoneHmiLogIds.MCF_OPUS_MCALL_BACK_NULL);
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
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    public void callMuteStatusChanged(int micMuteStatus) {
        TraceLog.entryLog();
        if (mCallViewHandler != null) {
            mCallViewHandler.updateCallMuteStatus(micMuteStatus
                    == PhoneHmiConstants.MIC_MUTE_ACTIVE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class implements the Runnable interface for start.
     */
    private class TimerHandleMultiOnStart implements Runnable {

        /**
         * @brief Over ride method to execute start handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            if (mTgBtnCallJoin != null) {
                mTgBtnCallJoin.setChecked(false);
            }
            if (mCallViewHandler != null) {
                mCallViewHandler.checkMuteStatus();
                mCallViewHandler.checkMultiCallAudioTransferStatus();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallViewHandler is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .MULTICALLFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL);
            }
            multiCallMuteActiveCheck();
            TraceLog.exitLog();
        }
    }
}