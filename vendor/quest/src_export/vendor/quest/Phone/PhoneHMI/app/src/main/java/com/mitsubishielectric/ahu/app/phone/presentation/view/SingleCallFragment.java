/**
 * @file        SingleCallFragment.java
 * @brief       Fragment class used to show active call screen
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
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.annotation.NonNull;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;



/**
 * @brief This class is a fragment class used to handle the single call process.
 */
public class SingleCallFragment extends Fragment implements View.OnClickListener, IBasePager {

    /**
     * Tags for Fragments
     */
    private static final String TAG_CALL_KEYPAD_FRAGMENT = "TAG_CALL_KEYPAD_FRAGMENT";
    private static final String PARAM_VIEW_NULL = "SingleCallFragment View is null";
    private static final String PARAM_IS_ACTIVE = "SingleCallFragment isActive : ";
    private static final String PARAM_CALLBACK_NULL = "SingleCallFragment mCallback is null";

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Ui components
     */
    private ImageView mImageViewFavoriteIcon;

    /**
     * Instance of 10.1 Portrait KeypadCallPortraitFragment
     */
    private KeypadCallPortraitFragment mKeypadCallPortraitFragment;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList = null;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of class which handles view actions.
     */
    private CallViewHandler mCallViewHandler;

    /**
     * Instance of CallBackgroundActiveListener.
     */
    private CallBackgroundActiveListener mCallback;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /*
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Runnable instance to implement start handler
     */
    private Runnable mRunnable;

    /**
     * Instance of RelativeLayout.
     */
    private RelativeLayout mTgBtnCallMuteLayout;

    /**
     * Transfer button Ui component.
     */
    private ToggleButton mTgBtnCallTransfer;

    /**
     * @brief Constructor used to set SingleCallFragment values.
     */
    public SingleCallFragment() {
        TraceLog.entryLog();
        mCallViewHandler = new CallViewHandler(getContext());
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, SingleCallFragment.class
                .getSimpleName());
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
     *                  fragment.
     * @param container : Contains the view to be attached.
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     * @return View Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mScreenSize = PhoneUtilities.getScreenSize(getContext());
        setActiveStatus(true);
        View view = inflater.inflate(R.layout.fragment_single_call, container, false);
        initViews(view);
        mCallback = (CallBackgroundActiveListener) getContext();
        mCallViewHandler.updateScreen(PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
        getCallerImage();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        mFragmentLog.logOnStart();
        // CACDF-64112 : part of phoneHMI optimization
        // implement a runnable interface for onstart
        mRunnable = new TimerHandleOnStart();
        mHandler.postDelayed(mRunnable,
                PhoneHmiConstants.PHONE_ON_START_TIMEOUT);
        TraceLog.exitLog();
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
     * @brief Method to handle click events.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            int id = view.getId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onClick GET_ID" + id);
            mLogUtility.info(PhoneHmiLogIds.SCF_ONCLICK_VIEW_ID, "View id " + id);
            if (id == R.id.relative_layout_end_call) {
                mCallViewHandler.actionEndCall();

            } else if (id == R.id.toggle_button_mute || id == R.id.relative_layout_toggle_button_mute) {
                mCallViewHandler.actionMute();

            } else if (id == R.id.toggle_button_transfer_to_phone || id == R.id.relative_layout_transfer_to_phone) {
                if (id == R.id.relative_layout_transfer_to_phone && mTgBtnCallTransfer != null) {
                    mTgBtnCallTransfer.setChecked(!mTgBtnCallTransfer.isChecked());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mTgBtnCallTransferRelative onclick "
                            + mTgBtnCallTransfer.isChecked());
                }
                mCallViewHandler.actionTransferToPhone();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Action transfer to phone clicked" + id);
                mLogUtility.info(PhoneHmiLogIds.SCF_TRANSFER_BUTTON_CLICKED, "View id " + id);

            } else if (id == R.id.button_hold) {
                mCallViewHandler.actionHold();

            } else if (id == R.id.linear_layout_caller_information) {
                mCallViewHandler.unHoldOnCallerInfoClick();

            } else if (id == R.id.relative_layout_favorite) {
                mCallViewHandler.actionFavoriteContact((View) mImageViewFavoriteIcon,
                        PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled button");
                mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_INVALID_VIEW, view.getId(),
                        "unhandled button");

            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_VIEW_NULL);
            mLogUtility.warn(PhoneHmiLogIds.SCF_OC_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration after formatting the duration.
     * @param callId   : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     */
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        mCallViewHandler.updateCallDuration(callId, duration);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        mCallViewHandler.callAudioTransferStatusChanged(deviceId, state);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check and update the mute status of active call.
     *
     */
    public void checkMuteStatus() {
        TraceLog.entryLog();
        mCallViewHandler.checkMuteStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to initialize UI Components.
     * @param view : View object for the fragment's UI.
     */
    private void initViews(View view) {
        TraceLog.entryLog();
        if (view != null) {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "view is not null");
            mLogUtility.warn(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_VIEW, "view is not null");

            TextView mTextViewConnectedPhoneInfo = view.findViewById(R.id.text_view_connected_phone_info);
            TextView mTextViewConnectedPhoneStatus = view.findViewById(R.id
                    .text_view_connected_phone_status);
            TextView mTextViewContactName = view.findViewById(R.id.text_view_contact_name);
            TextView mTextViewContactNumber = view.findViewById(R.id.text_view_contact_number);
            TextView mTextViewConnectedCallDuration = view.findViewById(R.id
                    .text_view_connected_call_duration);
            RelativeLayout mRelativeLayoutBtnEndCall = view.findViewById(R.id.relative_layout_end_call);
            mRelativeLayoutBtnEndCall.setOnClickListener(this);
            mTgBtnCallTransfer = view.findViewById(R.id.toggle_button_transfer_to_phone);
            mTgBtnCallTransfer.setOnClickListener(this);
            Button mButtonCallHold = view.findViewById(R.id.button_hold);
            mButtonCallHold.setOnClickListener(this);
            RelativeLayout mTransferToPhoneLayout = view.findViewById(R.id.relative_layout_transfer_to_phone);
            mTransferToPhoneLayout.setOnClickListener(this);
            ToggleButton mTgBtnCallMute = view.findViewById(R.id.toggle_button_mute);
            mTgBtnCallMute.setOnClickListener(this);
            mTgBtnCallMuteLayout = view.findViewById(R.id.relative_layout_toggle_button_mute);
            mTgBtnCallMuteLayout.setOnClickListener(this);
            mImageViewFavoriteIcon = view.findViewById(R.id.image_view_single_call_favorite_icon);
            RelativeLayout rlFavoriteIconArea;
            rlFavoriteIconArea = view.findViewById(R.id.relative_layout_favorite);
            rlFavoriteIconArea.setOnClickListener(this);
            LinearLayout mLinearLytCallerInfo = view.findViewById(R.id.linear_layout_caller_information);
            mLinearLytCallerInfo.setOnClickListener(this);
            RelativeLayout mRlContactName = view.findViewById(R.id.relative_layout_contact_name);
            RelativeLayout mRlContactNumber = view.findViewById(R.id.relative_layout_contact_number);
            View mCallDurationView = view.findViewById(R.id.call_duration_view);
            FrameLayout mSingleCallOverLay = view.findViewById(R.id.incoming_single_call_overlay);
            TextView mTextViewTransferStatus = view.findViewById(R.id.text_view_transfer_phone_status);
            TextView mTextViewAudioTransfer = view.findViewById(R.id.text_view_audio_transfer);
            RelativeLayout mRLayoutSingleAudioTransferred = view.findViewById(R.id.relative_layout__audio_transfer);

            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mCallViewHandler.setViewsForSingleCall(null,
                        mTextViewConnectedPhoneStatus,
                        mTextViewContactName,
                        null,
                        mTextViewConnectedCallDuration,
                        mRelativeLayoutBtnEndCall, mTgBtnCallTransfer,
                        mTgBtnCallMute, mButtonCallHold,
                        mLinearLytCallerInfo,
                        mImageViewFavoriteIcon,
                        mRlContactName, null,
                        mCallDurationView,
                        mSingleCallOverLay,
                        mTextViewTransferStatus,
                        mTextViewAudioTransfer,
                        mRLayoutSingleAudioTransferred,
                        mTgBtnCallMuteLayout,
                        rlFavoriteIconArea, null);
                mCallViewHandler.setCallData(mCallDataList);
                mCallViewHandler.setSingleCallViewDetails(PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
            } else {
                mCallViewHandler.setViewsForSingleCall(mTextViewConnectedPhoneInfo,
                        mTextViewConnectedPhoneStatus,
                        mTextViewContactName, mTextViewContactNumber,
                        mTextViewConnectedCallDuration,
                        mRelativeLayoutBtnEndCall, mTgBtnCallTransfer,
                        mTgBtnCallMute, mButtonCallHold,
                        mLinearLytCallerInfo,
                        mImageViewFavoriteIcon,
                        mRlContactName, mRlContactNumber,
                        mCallDurationView, mSingleCallOverLay,
                        mTextViewTransferStatus,
                        mTextViewAudioTransfer,
                        mRLayoutSingleAudioTransferred, mTgBtnCallMuteLayout,
                        rlFavoriteIconArea, null);
                mCallViewHandler.setCallData(mCallDataList);
                mCallViewHandler.setSingleCallViewDetails(PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_VIEW_NULL);
            mLogUtility.warn(PhoneHmiLogIds.SCF_IV_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to load keypad within the call screen for 10.1 P variant.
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
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set visibility of call buttons in 10.1 P call screens corresponding to connected
     *        devices and active calls.
     */
    private void setKeypadCallOptionCallKeypad() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SingleCallFragment setKeypadCallOptionCallKeypad");
        if (mKeypadCallPortraitFragment != null && mKeypadCallPortraitFragment.getActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SingleCallFragment ActiveStatus: " + mIsActive);
            mKeypadCallPortraitFragment.setKeypadCallOption();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SingleCallFragment setKeypadCallOptionCallKeypad "
                    + "mKeypadFragmentPortrait Null");
            mLogUtility.warn(PhoneHmiLogIds.SCF_SKCOCK_MKEYPAD_FRGMNT_PORTRAIT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_IS_ACTIVE + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_GET_STATUS, mIsActive,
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
        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_SET_STATUS, mIsActive,
                PARAM_IS_ACTIVE + mIsActive);
        this.mIsActive = isActive;
        mCallViewHandler.setActiveStatus(isActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call details to the UI components.
     * @param callData : Contains the call detail list
     */
    public void setCallData(List<CallData> callData) {
        TraceLog.entryLog();
        if (callData != null) {
            this.mCallDataList = new ArrayList<>(callData);
            mCallViewHandler.setCallData(callData);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " datalist : "
                    + callData);
            mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_CALL_DATALIST, true,
                    " datalist : " + callData);
            if (PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
                if (mKeypadCallPortraitFragment != null && mKeypadCallPortraitFragment.getActiveStatus()) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KeypadCallPortraitFragment mIsActive: " + mIsActive);
                    mKeypadCallPortraitFragment.callStatusChangedForBase(callData);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mKeypadCallPortraitFragment Null ");
                    mLogUtility.warn(PhoneHmiLogIds.SCF_SCD_MKEYPAD_CALL_PORTRAIT_FRGMNT_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_CALL_DATALIST_NULL,
                    "SingleCallFragment setCallData callData null",
                    " SingleCallFragment setCallData callData null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to reset call details to the UI components.
     */
    public void resetCallView() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.SCF_RESET_CALL_VIEW_ACTIVE_STATUS, mIsActive);
        if (mIsActive) {
            if (mCallViewHandler != null) {
                mCallViewHandler.resetCallScreenView();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.SCF_RS_MCALL_VIEW_HNDLR_NULL);
            }
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to refresh the call details to the UI components.
     */
    public void refreshScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_STATUS, mIsActive,
                "mIsActive : " + mIsActive);
        if (mIsActive) {
            if (mCallViewHandler != null) {
                mCallViewHandler.updateScreen(PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
                mCallViewHandler.initialFavoriteStatusView(mImageViewFavoriteIcon,
                        PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.SCF_RS_MCALL_VIEW_HNDLR_NULL);
            }
            getCallerImage();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to switch active call information.
     */
    public void switchToUpdateActiveCallInformation() {
        TraceLog.entryLog();
        CallData callData;
        if (mCallDataList != null) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Update Active call information : ");
                mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_SWITCH_TO_UPDATE_ACTIVE_CALL_INFORMATION);
                mCallViewHandler.updateActiveCallInformation(callData,
                        PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set emergency numbers when list is changed.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty() && mCallViewHandler != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SCF_notifyEmergencyNumberChanged ");
            mCallViewHandler.notifyEmergencyNumberChanged(emergencyNumbers);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "emergencyNumbers or mCallViewHandler null");
            mLogUtility.warn(PhoneHmiLogIds.SCF_EMERGENCY_NMBR_OR_MCVH_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get caller image for setting background
     */
    public void getCallerImage() {
        TraceLog.entryLog();
        boolean isScreenVisible = mCallDetailsPresenter.getCallScreenVisibleStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isScreenVisible : "
                + isScreenVisible);
        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_SCREEN_VISIBLE, isScreenVisible,
                "isScreenVisible : " + isScreenVisible);
        Bitmap bitmap = null;
        if (isScreenVisible) {
            if (mCallDataList != null && !mCallDataList.isEmpty()) {
                for (int i = 0; i < mCallDataList.size(); i++) {
                    CallData callData = mCallDataList.get(i);
                    if (callData != null && !callData.getIsConference()) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                                || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                                || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                            if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                                bitmap = mCallViewHandler.getCallerImageForCall(callData);
                                mLogUtility.info(PhoneHmiLogIds.PH_SCF_BITMAP);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call number is empty");
                                mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_NUMBER, "Call number is empty");
                            }
                            break;
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData is null");
                        mLogUtility.warn(PhoneHmiLogIds.SCF_GCI_MCALL_DATA_NULL);
                    }
                }
                if (mCallback != null) {
                    mCallback.displayBackgroundImageSingleCall(bitmap);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_CALLBACK_NULL);
                    mLogUtility.warn(PhoneHmiLogIds.SCF_GCI_MCALL_BACK_NULL);
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null");
                mLogUtility.warn(PhoneHmiLogIds.SCF_GCI_CALL_DATA_LIST_VALUE_NULL);
            }
        } else {
            if (mCallback != null) {
                mCallback.removeBackgroundImage();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_CALLBACK_NULL);
                mLogUtility.warn(PhoneHmiLogIds.SCF_GCI_MCALLBACK_NULL);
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
                    PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SCF_OPS_MCALL_VIEW_HNDLR_NULL);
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
            mLogUtility.warn(PhoneHmiLogIds.SCF_OPUS_MCALL_BACK_NULL);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onTabClicked(boolean status) {
        // Do Nothing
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
    private class TimerHandleOnStart implements Runnable {

        /**
         * @brief Over ride method to execute start handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            //Transfer button's state is not updated due to delay in creation.
            // So it is updated in onStart life cycle.
            if (mCallViewHandler != null) {
                mCallViewHandler.checkAudioTransferStatus();
                checkMuteStatus();
                mCallViewHandler.checkHoldStatus();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallViewHandler is null");
                mLogUtility.warn(PhoneHmiLogIds
                        .SINGLECALLFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL);
            }
            TraceLog.exitLog();
        }
    }
}