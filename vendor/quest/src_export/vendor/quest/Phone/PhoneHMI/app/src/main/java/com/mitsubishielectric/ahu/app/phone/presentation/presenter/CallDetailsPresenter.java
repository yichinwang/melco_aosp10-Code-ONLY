/**
 * @file      CallDetailsPresenter.java
 * @brief     Presenter class which passes current call details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.CallDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ICallDetailsModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This class is a presenter class used to handle call functionality related
 *        events and method.
 */
public class  CallDetailsPresenter implements ICallDetailsPresenter,
        ICallDetailsModel.ICallStatusChange {

    /**
     * Repeating message used in tracelog
     */
    private static final String LOG_MSG_DEVICE_ID = "deviceId: ";
    private static final String LOG_MSG_CALL_DETAILSVIEW_NULL = "callDetailsView is null";
    private static final String LOG_MSG_CALL_LIST_SIZE = "callList.size() ";

    /**
     * CallDetailsPresenter instance
     */
    private static ICallDetailsPresenter sInstance;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Model instance of Call
     */
    private final ICallDetailsModel mCallDetailsModel;

    /**
     * Model instance of IDeviceDetailsPresenter
     */
    private final IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * List of ICallDetailsView
     */
    private final List<ICallDetailsView> mCallDetailViews;

    /**
     * variable for transfer connect request
     */
    private boolean mTransferConnectRequestStatus = false;
    /**
     * variable for transfer disconnect request
     */
    private boolean mTransferDisconnectRequestStatus = false;

    /**
     * Variable used to set the incoming call show status.
     */
    private int mIncomingCallStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Theme change status.
     */
    private boolean mThemeChange = false;

    /**
     * Variable to store incoming call available details
     */
    private boolean mIsIncomingCallAvailable;

    /**
     * Incoming call id.
     */
    private int mIncomingCallId = PhoneHmiConstants.INVALID_TYPE;

    /**
     * @brief Constructor used to set call details presenter object.
     */
    private CallDetailsPresenter() {
        TraceLog.entryLog();
        mCallDetailViews = new CopyOnWriteArrayList<>();
        mCallDetailsModel = CallDetailsModel.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        setListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mCallDetailsModel.setCallStatusChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of CallDetailsPresenter.
     * @return ICallDetailsPresenter : CallDetailsPresenter instance.
     */
    public static synchronized ICallDetailsPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new CallDetailsPresenter();
        } else {
            //do nothing
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief sets call screen visibility status
     * @param isScreenVisible : screen visibility status
     */
    @Override
    public void setCallScreenVisibleStatus(boolean isScreenVisible) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_CALL_SCREEN_VISIBLE_STATUS, "isScreenVisible: "
                + isScreenVisible);
        mCallDetailsModel.setCallScreenVisibleStatus(isScreenVisible);
        TraceLog.exitLog();
    }

    /**
     * @brief sets active status of call end notification
     * @param isActive : Active status
     */
    @Override
    public void setCallEndNotificationActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_CALL_END_NOTIFICATION_STATUS, "isActive: "
                + isActive);
        mCallDetailsModel.setCallEndNotificationActiveStatus(isActive);
        TraceLog.exitLog();
    }

    /**
     * @brief gets active status of call end notification
     * @return boolean : screen visibility status
     */
    @Override
    public boolean getCallEndNotificationActiveStatus() {
        return mCallDetailsModel.getCallEndNotificationActiveStatus();
    }

    /**
     * @brief get function for call screen visibility status
     * @return boolean : screen visibility status
     */
    @Override
    public boolean getCallScreenVisibleStatus() {
        return mCallDetailsModel.getCallScreenVisibleStatus();
    }

    /**
     * @brief Sets the PU0047Popup receipt number and deviceid
     * @param receiptNumber : receipt number
     * @param deviceId : device id
     */
    @Override
    public void setPU0047PopupReceiptNumber(int receiptNumber, String deviceId) {
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_PU0047_RECEIPT, "receiptNumber: "
                + receiptNumber);
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_PU0047_DEVICE_ID, LOG_MSG_DEVICE_ID
                + deviceId);
        mCallDetailsModel.setPU0047PopupReceiptNumber(receiptNumber, deviceId);
    }

    /**
     * @brief Sets the visibility status of end call and dial popup
     * @param isShowing : Visibility status
     */
    @Override
    public void setEndCallPopupIsShowing(boolean isShowing) {
        if (mCallDetailsModel != null) {
            mCallDetailsModel.setEndCallPopupIsShowing(isShowing);
        }
    }

    /**
     * @brief Sets the visibility status of end call and dial popup
     * @return  boolean : Visibility status
     */
    @Override
    public boolean getEndCallPopupIsShowing() {
        return  mCallDetailsModel.getEndCallPopupIsShowing();
    }

    /**
     * @brief Close End and Dial popup
     */
    @Override
    public void dismissEndAndDialPopup() {
        mCallDetailsModel.dismissEndAndDialPopup();
    }


    /**
     * @brief Sets the current call data of end call and dial popup
     * @param callData : call data.
     */
    @Override
    public void setEndCallDialPopupCurrentCall(CallData callData) {
        if (mCallDetailsModel != null) {
            mCallDetailsModel.setEndCallDialPopupCurrentCall(callData);
        }
    }

    /**
     * @brief Overridden function used to notify the call duration changes
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void callDurationChanged(int callId, long duration) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_CALL_DURATION_CHANGED_CALL_ID, "callId: " + callId);
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_CALL_DURATION_CHANGED_DURATION, "duration: " + duration);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "PS callDurationChanged :: triggered " + mCallDetailViews.toString());
        for (ICallDetailsView callDetailsView : mCallDetailViews) {
            if (callDetailsView != null) {
                callDetailsView.updateCallDuration(callId, duration);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.CDP_CDC_CALL_DTLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to send the call terminate request to service.
     * @param callData : object of CallData class for the end call
     * @param selectedPhoneNumber : Selected phone number
     * @param selectedDeviceId : Selected device id for new call
     */
    @Override
    public void terminateAllCalls(CallData callData, String selectedPhoneNumber, String selectedDeviceId) {
        TraceLog.entryLog();
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_TERMINATE_ALL_CALL_TRIGGERED,
                selectedPhoneNumber, Log.INFO);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_TERMINATE_ALL_CALL_TRIGGERED_DEVICE, selectedDeviceId);
        mCallDetailsModel.terminateAllCalls(callData, selectedPhoneNumber, selectedDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Audio State: " + state);
        if (state == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
            mTransferConnectRequestStatus = false;
        } else if (state == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
            mTransferDisconnectRequestStatus = false;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Audio State not connect or disconnect");
        }
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_CALL_AUDIO_TRANSFER_STATUS_CHANGED_AUDIO_STATE,
                new Integer[]{state, mTransferConnectRequestStatus ? 1 : 0,
                        mTransferDisconnectRequestStatus ? 1 : 0});
        for (ICallDetailsView callDetailsView : mCallDetailViews) {
            if (callDetailsView != null) {
                callDetailsView.callAudioTransferStatusChanged(deviceId, state);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.CDP_CATSC_CALL_DTLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show end call popup.
     * @param context : Instance of Context.
     * @param calldata : Instance of call data for current ongoing call.
     * @param phoneNumber : phone number to be dialed.
     * @param deviceId : device id of selected phone.
     */
    @Override
    public void showCallEndPopup(Context context, CallData calldata, String phoneNumber, String deviceId) {
        TraceLog.entryLog();
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_CALL_END_POPUP,
                "phoneNumber: " + phoneNumber, Log.INFO);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_CALL_END_POPUP, LOG_MSG_DEVICE_ID + deviceId);
        mCallDetailsModel.showCallEndPopup(context, calldata, phoneNumber, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to dial a number.
     * @param context : Instance of context.
     * @param deviceId : device id.
     * @param dialNumber : dial number.
     */
    @Override
    public void processDial(Context context, String deviceId, String dialNumber) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_PROCESS_DIAL, LOG_MSG_DEVICE_ID + deviceId);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_PROCESS_DIAL_NUMBER,
                "dialNumber: " + dialNumber, Log.INFO);
        if (isCallExist()) {
            //the resultant call data is one which do not matches with given device id.
            CallData callData = getCallData(deviceId);
            if (callData == null) {
                mDeviceDetailsPresenter.userConnectedDevices(deviceId, true);
                dial(dialNumber, deviceId);
            } else {
                showCallEndPopup(context, callData, dialNumber, deviceId);
            }
        } else {
            mDeviceDetailsPresenter.userConnectedDevices(deviceId, true);
            dial(dialNumber, deviceId);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to get call duration
     * @return String : call duration
     */
    @Override
    public String getCallDuration() {
        TraceLog.entryLog();
        String callDuration = "";
        callDuration = mCallDetailsModel.getCallDuration();
        TraceLog.exitLog();
        return callDuration;
    }

    /**
     * @brief Method is used to set call duration
     * @pararm duration : call duration
     */
    @Override
    public void setCallDuration(String duration) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_SET_CALL_DURATION, "duration: "
                + duration);
        mCallDetailsModel.setCallDuration(duration);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get call data that not matches with given device id.
     * @param deviceId : phone's device id.
     * @return CallData : returns Calldata.
     */
    private CallData getCallData(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_CALL_DATA, LOG_MSG_DEVICE_ID
                + deviceId);
        CallData callDataDetails = null;
        if (deviceId != null && !deviceId.isEmpty()) {
            List<CallData> callDetails = getCurrentCalls();
            if (callDetails != null && !callDetails.isEmpty()) {
                for (CallData callData : callDetails) {
                    if (callData.getDeviceId() != null && !callData.getDeviceId().isEmpty()) {
                        if (!deviceId.equals(callData.getDeviceId())) {
                            callDataDetails = callData;
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "not a matching device Id");
                            sLogUtility.info(PhoneHmiLogIds
                                            .CALL_DETAILS_PRESENTER_GET_CALL_DATA_NOT_A_MATCHING_DEVICE_ID,
                                    "not a matching device Id");
                            break;
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device id is empty");
                        sLogUtility.warn(PhoneHmiLogIds.CDP_GCD_DVCID_EMPTY);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDetails is null");
                sLogUtility.warn(PhoneHmiLogIds.CDP_GCD_CALL_DTLS_NULL);

            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is null");
            sLogUtility.warn(PhoneHmiLogIds.CDP_GCD_DVCID_NULL);
        }

        if (callDataDetails != null) {
            sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_CALL_DATA, "callDataDetails: "
                    + callDataDetails.toString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_CALL_DATA,
                    callDataDetails.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callData.getCallNumber() and callData.getCallId() " + callDataDetails.callDataValues());
        }
        TraceLog.exitLog();
        return callDataDetails;
    }


    /**
     * @brief Function is used to check weather there is a call exist.
     * @return boolean : returns call exist status.
     */
    public boolean isCallExist() {
        TraceLog.entryLog();
        boolean isCallExist = false;
        List<CallData> callDetails = getCurrentCalls();
        if (callDetails != null && !callDetails.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDetails list is not empty");
            isCallExist = true;
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CDP_ICE_CALL_DTLS_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_IS_CALL_EXIST, "isCallExist: "
                + isCallExist);
        TraceLog.exitLog();
        return isCallExist;
    }

    /**
     * @brief The function is to add the view.
     * @param callDetailsView : View class reference
     */
    @Override
    public void addView(ICallDetailsView callDetailsView) {
        TraceLog.entryLog();
        /* Fix for CACDF-111986 */
        if (callDetailsView != null && !mCallDetailViews.contains(callDetailsView)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, callDetailsView.toString());
            sLogUtility.info(PhoneHmiLogIds.CDP_AV_CALL_DTLS_VIEW_ADDED, callDetailsView.toString());
            mCallDetailViews.add(callDetailsView); /* Fix for CACDF-111986 */
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
            sLogUtility.warn(PhoneHmiLogIds.CDP_AV_CALL_DTLS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        TraceLog.entryLog();
        for (ICallDetailsView callDetailsView : mCallDetailViews) {
            if (callDetailsView != null) {
                callDetailsView.callMuteStatusChanged(micMuteStatus);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.CDP_CMSC_CALL_DTLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param callDataList : View class object to be removed
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_REMOVE_MULTI_SCREEN, "callDataList: "
                    + callDataList);
            for (ICallDetailsView callDetailsView : mCallDetailViews) {
                if (callDetailsView != null) {
                    callDetailsView.removeMultiCallScreen(callDataList);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.CDP_RMCS_CALL_DTLS_VIEW_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData value is null");
            sLogUtility.warn(PhoneHmiLogIds.CDP_RMCS_CALL_DATA_VALUE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to close PU0047 popup
     */
    @Override
    public void closePU0047Popup() {
        TraceLog.entryLog();
        for (ICallDetailsView callDetailsView : mCallDetailViews) {
            if (callDetailsView != null) {
                callDetailsView.closePU0047Popup();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
                sLogUtility.warn(PhoneHmiLogIds.CDP_CPU0047P_CALL_DTLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to close PU0047 popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        TraceLog.entryLog();
        for (ICallDetailsView callDetailsView : mCallDetailViews) {
            if (callDetailsView != null) {
                callDetailsView.closeEndCallAndDialPopup();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callDetailsView is null");
                sLogUtility.warn(PhoneHmiLogIds.CLOSE_END_CALL_AND_DIAL_CALL_DETAILS_VIEW_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to close PU0047 popup
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        TraceLog.entryLog();
        for (ICallDetailsView callDetailsView : mCallDetailViews) {
            if (callDetailsView != null) {
                callDetailsView.dismissEndCallAndDialPopup();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callDetailsView is null");
                sLogUtility.warn(PhoneHmiLogIds.CLOSE_END_CALL_AND_DIAL_CALL_DETAILS_VIEW_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details
     */
    @Override
    public List<CallData> getCurrentCallsFromMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCallDetailsModel.getCurrentCallsFromMap();
    }

    /**
     * @brief The function is to remove the view.
     * @param callDetailsView : View class object to be removed
     */
    @Override
    public void removeView(ICallDetailsView callDetailsView) {
        TraceLog.entryLog();
        if (callDetailsView != null) {
            mCallDetailViews.remove(callDetailsView);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
            sLogUtility.warn(PhoneHmiLogIds.CDP_RV_CALL_DTLS_VIEW_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate an outgoing call.
     * @param phoneNumber : phone number to be dialled
     * @param deviceId : The ID of the device from which dialling is initiated.
     */
    @Override
    public void dial(String phoneNumber, String deviceId) {
        TraceLog.entryLog();
        mCallDetailsModel.dial(phoneNumber, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the call details of current call.
     * @param callDataList : Current call data list.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_CALL_STATUS_CHANGED, callDataList.toString());
            checkForMicMute(callDataList);
            for (ICallDetailsView callDetailsView : mCallDetailViews) {
                if (callDetailsView != null) {
                    callDetailsView.callStatusChanged(callDataList);
                    /**
                     *IDeviceDetailsPresenter mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
                     *mDeviceDetailsPresenter.closeCurrentPopup();
                     */
                    // fix for CACDF-44050
                    if (mDeviceDetailsPresenter != null) {
                        mDeviceDetailsPresenter.callStatusChanged(callDataList);
                    }

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_DETAILSVIEW_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.CDP_CSC_CALL_DTLS_VIEW_NULL);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CDP_CSC_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check mic mute status.
     * @param callDataList : list call details.
     */
    private void checkForMicMute(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList.isEmpty()) {
            mIncomingCallId = PhoneHmiConstants.INVALID_TYPE;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "checkForMicMute" + mIncomingCallId);
        sLogUtility.info(PhoneHmiLogIds.PH_CDP_MIC_MUTE_CHECK_CALL_ID, mIncomingCallId);
        if (mIncomingCallId != PhoneHmiConstants.INVALID_TYPE) {
            for (CallData callData : callDataList) {
                if (callData != null && callData.getCallId() == mIncomingCallId
                        && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                        || callData.getCallStatus() == CallData.CALL_STATE_HOLD)) {
                    //CACDF-133189 - Fix for reset incoming call id
                    mIncomingCallId = PhoneHmiConstants.INVALID_TYPE;
                    if (mCallDetailsModel != null && mCallDetailsModel.getMuteStatus()) {
                        mCallDetailsModel.setMuteStatus(false);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "checkForMicMute  setMuteStatus");
                        sLogUtility.info(PhoneHmiLogIds.PH_CDP_MIC_MUTE_DISABLED, mIncomingCallId);
                        break;
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the current call status.
     * @return List&lt;CallData&gt; : Return current call details
     */
    @Override
    public List<CallData> getCurrentCalls() {
        TraceLog.entryLog();
        List<CallData> callList = mCallDetailsModel.getCurrentCalls();
        if (callList != null) {
            sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_CURRENT_CALLS_CALL_LIST_SIZE,
                    callList.size());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CDP_GCC_CALL_LIST_VALUE_NULL);
        }
        TraceLog.exitLog();
        return callList;
    }

    /**
     * @brief Overridden function used to get the current call status.
     * @return List&lt;CallData&gt; : Return current call details
     */
    @Override
    public List<CallData> getAllCurrentCalls() {
        TraceLog.entryLog();
        List<CallData> callList = mCallDetailsModel.getAllCurrentCalls();
        if (callList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_LIST_SIZE + callList.size());
            sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_ALL_CURRENT_CALLS_CALL_LIST_SIZE,
                    callList.size(), "callList.size()" + callList.size());
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callList value is null");
            sLogUtility.warn(PhoneHmiLogIds.CDP_GACC_CALL_LIST_VALUE_NULL);
        }
        TraceLog.exitLog();
        return callList;
    }

    /**
     * @brief Overridden function used to get the dial feature status.
     * @return boolean : Return the dial feature status.
     *                   If dial feature enable then return true otherwise false.
     */
    @Override
    public boolean isDialFeatureEnable() {
        TraceLog.entryLog();
        CallData callData;
        boolean isDialFeatureStatus;
        int callCount = PhoneHmiConstants.CALL_COUNT_EMPTY;
        boolean isConferenceCallAvailable = false;
        List<CallData> callList = getCurrentCalls();

        if (callList != null && !callList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_CALL_LIST_SIZE
                    + callList.size());
            sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_CALL_LIST_SIZE,
                    callList.size(), "callList.size()" + callList.size());
            for (int i = 0; i < callList.size(); i++) {
                callData = callList.get(i);
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallStatus() " + callData.getCallStatus());
                    sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_GET_CALL_STATUS,
                            "callData.getCallStatus()" + callData.getCallStatus());
                    if (callData.getCallStatus() == CallData.CALL_STATE_DIALING
                            || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        callCount++;
                    }

                    if (callData.getIsConference()) {
                        isConferenceCallAvailable = true;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is null");
                    sLogUtility.warn(PhoneHmiLogIds.CDP_IDFE_CALL_DATA_NULL);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CALL_LIST_VALUE_IS_NULL_OR_EMPTY);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeCallCount : " + callCount
                + " isConferenceCallAvailable : " + isConferenceCallAvailable);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_ACTIVE_CALL_COUNT,
                callCount, "activeCallCount : " + callCount);
        sLogUtility.info(PhoneHmiLogIds
                        .CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_IS_CONFERENCE_CALL_AVAILABLE,
                isConferenceCallAvailable, "isConferenceCallAvailable : " + isConferenceCallAvailable);
        //CACDF-91353 - Checking incoming available then dialfeature set to false
        if ((isCallOnActivePhone() && (callCount >= PhoneHmiConstants.CALL_COUNT_MULTI || isConferenceCallAvailable))
                || isCheckIncomingCallAvailable()) {
            isDialFeatureStatus = false;
        } else {
            isDialFeatureStatus = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isDialFeatureStatus : "
                + isDialFeatureStatus);
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLED, "isDialFeatureStatus: "
                + isDialFeatureStatus);
        TraceLog.exitLog();

        return isDialFeatureStatus;
    }

    /**
     * @brief Function to find call initiated from active device
     * @return boolean : return true if call is available from active phone otherwise false
     */
    public boolean isCallOnActivePhone() {
        TraceLog.entryLog();
        boolean isCallAvailable = false;
        List<CallData> callList = getCurrentCalls();
        if (callList != null && !callList.isEmpty()) {
            for (CallData callData : callList) {
                if (callData != null) {
                    if (mDeviceDetailsPresenter != null) {
                        String activePhone = mDeviceDetailsPresenter.getActivePhone();
                        if (callData.getDeviceId() != null && activePhone != null
                                && callData.getDeviceId().equals(activePhone)) {
                            isCallAvailable = true;
                            break;
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter: null");
                        sLogUtility.warn(PhoneHmiLogIds.CDP_COAP_DEVICE_PRESENTER_NULL);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "active call data null");
                    sLogUtility.warn(PhoneHmiLogIds.CDP_COAP_ACTIVE_PHONE_NULL);
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "call list: null");
            sLogUtility.warn(PhoneHmiLogIds.CDP_COAP_CALL_LIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallAvailable : " + isCallAvailable);
        sLogUtility.info(PhoneHmiLogIds
                .CALL_DETAILS_PRESENTER_IS_CALL_AVAILABLE, "isCallAvailable : "
                + isCallAvailable);
        TraceLog.exitLog();
        return isCallAvailable;
    }

    /**
     * @brief Overridden function used to check incoming call is avalable.
     * @return boolean : Return true if incoming call available.
     */
    private boolean isCheckIncomingCallAvailable() {
        boolean isIncomingCallAvailable = false;
        List<CallData> callDataList = mCallDetailsModel.getAllCurrentCalls();
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData : " + callData);
                if (callData != null) {
                    sLogUtility.info(PhoneHmiLogIds.CDP_IS_INCOMING_CALL_CALLDATA_LIST,
                            callData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.CDP_IS_INCOMING_CALL_CALLDATA_LIST,
                            callData.callDataValues(), Log.INFO);
                    sLogUtility.info(PhoneHmiLogIds.CDP_IS_INCOMING_CALL_CALLDATA_LIST_CALL_STATUS,
                            callData.getCallStatus());
                    if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                        isIncomingCallAvailable = true;
                        break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is null ");
                    sLogUtility.warn(PhoneHmiLogIds.CDP_IICA_CALLDATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList is null or empty");
            sLogUtility.warn(PhoneHmiLogIds.CDP_IICA_CALLDATA_LIST_NULL_OR_EMPTY);
        }
        sLogUtility.info(PhoneHmiLogIds.CDP_IS_INCOMING_CALL_AVAILABLE, isIncomingCallAvailable);
        mIsIncomingCallAvailable = isIncomingCallAvailable;
        return isIncomingCallAvailable;
    }

    /**
     * @brief Overridden function used to get incoming call available details.
     * @return boolean : Return true if incoming call available otherwise false
     */
    @Override
    public boolean isIncomingCallAvailableOnAnyPhone() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsIncomingCallAvailable"
                + mIsIncomingCallAvailable);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_IS_INCOMINGCALL_AVAILABLE,
                mIsIncomingCallAvailable);
        TraceLog.exitLog();
        return mIsIncomingCallAvailable;
    }

    /**
     * @brief Overridden function used to terminate the active call.
     * @param callData : object of CallData class for the call
     */
    @Override
    public void terminateCall(CallData callData) {
        TraceLog.entryLog();
        mCallDetailsModel.terminateCall(callData);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_ADD_LISTENER_TRIGGERED);
        mCallDetailsModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_REMOVE_LISTENER_TRIGGERED);
        mCallDetailsModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to hold an active call
     *  @param callData : object of CallData class for the call
     */
    @Override
    public void holdCall(CallData callData) {
        TraceLog.entryLog();
        mCallDetailsModel.holdCall(callData);
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to unHold an active call
     *  @param callData : object of CallData class for the call
     */
    @Override
    public void unHoldCall(CallData callData) {
        TraceLog.entryLog();
        mCallDetailsModel.unHoldCall(callData);
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to merge two calls to make a conference
     *  @param parentCall : object of CallData class of the parent call
     *  @param childCall : object of CallData class of the child call
     */
    @Override
    public void makeConference(CallData parentCall, CallData childCall) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_MAKE_CONFERENCE_CALL_TRIGGERED);
        mCallDetailsModel.makeConference(parentCall, childCall);
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to set mute status of an active call
     *  @param status : Status true or false
     */
    @Override
    public void setMuteStatus(boolean status) {
        TraceLog.entryLog();
        mCallDetailsModel.setMuteStatus(status);
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to get the mute status of active call
     *  @return boolean : Status true or false
     */
    @Override
    public boolean getMuteStatus() {
        TraceLog.entryLog();
        boolean muteStatus = mCallDetailsModel.getMuteStatus();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_MUTE_STATUS, "mute status"
                + muteStatus);
        TraceLog.exitLog();
        return muteStatus;
    }

    /**
     *  @brief Overridden function used to get the audio state of active call
     *  @param deviceId : Contains the bluetooth device address
     *  @return int : Status TRANSFER_SPEAKER or TRANSFER_PHONE
     */
    @Override
    public int getAudioState(String deviceId) {
        TraceLog.entryLog();
        int audioStatus = mCallDetailsModel.getAudioState(deviceId);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_AUDIO_STATE, "deviceId"
                + deviceId);
        TraceLog.exitLog();
        return audioStatus;
    }

    /**
     * @brief Overridden function used to disconnect the speaker audio and transfer audio to phone.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    @Override
    public boolean disconnectAudio(@NonNull String deviceId) {
        TraceLog.entryLog();
        boolean disconnectAudioStatus = false;
        if (!mTransferDisconnectRequestStatus) {
            mTransferDisconnectRequestStatus = true;
            disconnectAudioStatus = mCallDetailsModel.disconnectAudio(deviceId);
        }
        TraceLog.exitLog();
        return disconnectAudioStatus;
    }

    /**
     * @brief Overridden function used to disconnect the phone audio and transfer audio to device.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    @Override
    public boolean connectAudio(@NonNull String deviceId) {
        TraceLog.entryLog();
        boolean connectAudioStatus = false;
        if (!mTransferConnectRequestStatus) {
            mTransferConnectRequestStatus = true;
            connectAudioStatus = mCallDetailsModel.connectAudio(deviceId);
        }
        TraceLog.exitLog();
        return connectAudioStatus;
    }

    /**
     * @brief Function used to play DTMF tone.
     * @param callData : Contains call information
     * @param digit : The digit corresponding to the tone.
     */
    @Override
    public void playDtmfTone(CallData callData, char digit) {
        TraceLog.entryLog();
        mCallDetailsModel.playDtmfTone(callData, digit);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used for checking call available on two phones.
     * @param callList : Contains the call detail list.
     * @return boolean : Returns true if call available from two phones,
     *                   otherwise false.
     */
    @Override
    public boolean isCallAvailableOnTwoPhones(List<CallData> callList) {
        boolean isCallAvailableOnTwoPhonesStatus = mCallDetailsModel
                .isCallAvailableOnTwoPhones(callList);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_CALL_WAITING_ON_TWO_DEVICE,
                "isCallAvailableOnTwoPhonesStatus" + isCallAvailableOnTwoPhonesStatus);
        return isCallAvailableOnTwoPhonesStatus;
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
        return false;
    }

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    @Override
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData) {
        return mCallDetailsModel.addFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    @Override
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {
        mCallDetailsModel.removeFavoriteContact(favoriteContactData);

    }

    /**
     * @brief Method for terminating car play call.
     * @param touchEvent : touch event.
     */
    @Override
    public void terminateCarPlayCall(int touchEvent) {
        mCallDetailsModel.terminateCarPlayCall(touchEvent);

    }

    /**
     * @brief Method for mic mute car play call.
     * @param touchEvent : touch event.
     */
    @Override
    public void muteCarPlayCall(int touchEvent) {
        mCallDetailsModel.muteCarPlayCall(touchEvent);

    }

    /**
     * @brief Method to unhold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    @Override
    public void unHoldCarPlayCall(CallData mCallData, int touchEvent) {
        mCallDetailsModel.unHoldCarPlayCall(mCallData, touchEvent);

    }

    /**
     * @brief Method to hold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    @Override
    public void holdCarPlayCall(CallData mCallData, int touchEvent) {
        mCallDetailsModel.holdCarPlayCall(mCallData, touchEvent);

    }

    /**
     * @brief Method used for checking whether the incoming call is available or not
     * @return boolean : TRUE if incoming call available, FALSE otherwise
     */
    @Override
    public boolean isIncomingCallAvailable() {
        return mCallDetailsModel.isIncomingCallAvailable();
    }

    /**
     * @brief Method used to set the incoming call display status
     * @param status : Display Status for the same.
     */
    @Override
    public void setIncomingCallDisplayStatus(int status) {
        TraceLog.entryLog();
        mIncomingCallStatus = status;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setIncomingCallDisplayStatus: "
                + mIncomingCallStatus);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_SET_INCOMING_CALL_STATUS,
                mIncomingCallStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the incoming call display status
     * @return int : represents the display status. 0-show/1-remain/2-dispose
     */
    @Override
    public int getIncomingCallDisplayStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getIncomingCallDisplayStatus: "
                + mIncomingCallStatus);
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_INCOMING_CALL_STATUS,
                mIncomingCallStatus);
        TraceLog.exitLog();
        return mIncomingCallStatus;
    }

    /**
     * @brief Method to get call fragment active status
     * @return : active  status.
     */
    @Override
    public boolean getActiveStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        sLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_PRESENTER_GET_ACTIVE_STATUS,
                mIsActive);
        return mIsActive;
    }

    /**
     * @brief Method to get call fragment active status
     * @param  mIsActive : active  status.
     */
    @Override
    public void setActiveStatus(boolean mIsActive) {
        TraceLog.entryLog();
        this.mIsActive = mIsActive;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set call id of incoming call.
     * @param callId : incoming call id.
     */
    @Override
    public void setIncomingCallId(int callId) {
        TraceLog.entryLog();
        mIncomingCallId = callId;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CallId-set " + mIncomingCallId);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to get call id of incoming call.
     * @return int : incoming call id.
     */
    @Override
    public int getIncomingCallId() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CallId-get " + mIncomingCallId);
        return mIncomingCallId;
    }

    /**
     * @breif Method to notify call screen status to service
     * @param screenTransitionStatus : Call status for carlife
     */
    @Override
    public void checkAndNotifyCallScreenShowStatusToService(boolean screenTransitionStatus) {
        mCallDetailsModel.checkAndNotifyCallScreenShowStatusToService(screenTransitionStatus);
    }

    /**
     * @brief Method used for setting callData of currently visible active call
     * @param callData : CallData of currently visible active call
     */
    @Override
    public void setVisibleCallData(CallData callData) {
        mCallDetailsModel.setVisibleCallData(callData);
    }

    /**
     * @brief Method used for getting callData of currently visible active call
     * @return CallData : CallData of currently visible active call
     */
    @Override
    public CallData getVisibleCallData() {
        return mCallDetailsModel.getVisibleCallData();
    }

    /**
     * @brief Method used for getting the timer status of call end screen
     * @return boolean : Timer status of call end screen
     */
    @Override
    public boolean getTimerRunningStatus() {
        return mCallDetailsModel.getTimerRunningStatus();
    }

    /**
     * @brief Method used for getting the timer status of call screen
     * @return boolean : Timer status of call screen
     */
    @Override
    public boolean getEndTimerRunningStatus() {
        return mCallDetailsModel.getEndTimerRunningStatus();
    }

    /**
     * @breif Method to check whether active call is in progress
     * @return Boolean : returns true, if active call is in progress.
     */
    @Override
    public boolean checkActiveCallIsInProgress() {
        TraceLog.entryLog();
        boolean isActiveCallIsInProgress = false;
        List<CallData> callDataList = getCurrentCalls();
        if (callDataList != null && callDataList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            //check incoming call size
            int incomingCallCount = incomingCallCount(callDataList);
            if (callDataList.size() == PhoneHmiConstants.DEFAULT_INDEX_ONE
                    && incomingCallCount > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                //do nothing
            } else {
                isActiveCallIsInProgress = true;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkActiveCallIsInProgress :: "
                + isActiveCallIsInProgress);
        sLogUtility.info(PhoneHmiLogIds.CDP_GET_ACTIVE_CALL_STATUS, isActiveCallIsInProgress);
        TraceLog.exitLog();
        return isActiveCallIsInProgress;
    }

    /**
     * @brief Method used to check incoming call count.
     * @param callDataList : Contains call list
     * @return Integer : incoming call count
     */
    private int incomingCallCount(List<CallData> callDataList) {
        TraceLog.entryLog();
        int count = PhoneHmiConstants.CONSTANT_ZERO;
        if (callDataList != null) {
            for (CallData callData : callDataList) {
                if ((callData != null) && (callData.getCallStatus() == CallData.CALL_STATE_INCOMING)) {
                    count++;
                }
            }
        }
        TraceLog.exitLog();
        return count;
    }

    /**
     * @breif Method to set theme change in incoming call
     * @param themeChange : Theme change status.
     */
    @Override
    public void setThemeChangeStatus(Boolean themeChange) {
        this.mThemeChange = themeChange;
    }

    /**
     * @breif Method to get theme change in incoming call
     * @return Boolean : Theme change status.
     */
    @Override
    public boolean getThemeChangeStatus() {
        return mThemeChange;
    }

    /**
     * @brief Method to check whether Replace popup need to show during pairing
     */
    @Override
    public void checkForReplacePopupDuringPairing() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.checkAndShowReplacePopupDuringCall();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.CDP_CHECK_FOR_REPLACE_POPUP_DDP_NULL);
        }
        TraceLog.exitLog();
    }
}
