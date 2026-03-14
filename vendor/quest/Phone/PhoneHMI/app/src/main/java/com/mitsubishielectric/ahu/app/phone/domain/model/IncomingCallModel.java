/**
 * @file      IncomingCallModel.java
 * @brief     Model class for updating Incoming call details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.PhoneHmiApplication;
import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.IncomingCallHandler;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This is the model class used to handle the IncomingCall details.
 */
public class IncomingCallModel implements IIncomingCallModel, ICallStatusObserver, IDeviceDataStatusObserver,
        IProjectionScreenShowingObserver {

    /**
     * Singleton instance for IncomingCallModel
     */
    private static IncomingCallModel sIncomingCallModel = null;

    /**
     *  instance for ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Variable to set carlife status
     */
    private boolean mIsCarLifeActive = false;

    /**
     * Screen transfer status.
     */
    private boolean mIsTransfer = false;

    /**
     * Variable to store the call data which needs to be transfer.
     */
    private CallData mTransferCallData = null;

    /**
     * Variable to store the call data which needs to be transfer.
     */
    private CallData mCallDataWaitingAudio = null;

    /**
     * Variable to store the accept call data in multi-phone call scenario.
     */
    private CallData mAcceptCalldata = null;

    /**
     * Variable to store the call id which needs to be terminated.
     */
    private List<Integer> mCallIdsToTerminate = new ArrayList<>();

    /**
     * Map to store the call id and call status.
     */
    private Map<Integer, Integer> mCallIdStatusMap = new ConcurrentHashMap<>();

    /**
     * Variable to store call on two phone status.
     */
    private boolean mIsCallOnTwoPhones = false;

    /**
     * Variable to store call on two phone status.
     */
    private boolean mIsCheckingCallOnTwoPhones = true;

    /**
     * Time handler for Incoming call transfer.
     */
    private Handler mIncomingTransferTimeHandler;

    /**
     * Runnable instance to implement the Incoming call transfer time using handler
     */
    private Runnable mRunnable;

    /**
     * Incoming callData instance
     */
    private CallData mIncomingCallData;

    /**
     * Instance of IIncomingStatusChange interface
     */
    private IIncomingStatusChange mIncomingStatusChangeListener;

    /**
     * Linked list to store callId
     */
    private LinkedList<CallData> mCallIdLinkedList = new LinkedList<>();

    /**
     * Variable to store other call availability.
     */
    private boolean mOtherCallAvailableStatus = false;

    /**
     * @brief Constructor used to initialize service instance.
     */
    private IncomingCallModel() {
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        // code smell fix to make the use of "this" doesn't expose partially-constructed instances.
        setRegisterObserver();
    }

    /**
     * @brief Method to set Register Observer
     */
    private void setRegisterObserver() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING, this);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of IncomingCallModel.
     * @return IncomingCallModel : Instane of incoming call model
     */
    public static synchronized IncomingCallModel getInstance() {
        if (sIncomingCallModel == null) {
            sIncomingCallModel = new IncomingCallModel();
        }
        return sIncomingCallModel;
    }

    /**
     * @brief Method used to set incoming call status change listener object.
     * @param  listener : Instance of IIncomingStatusChange
     */
    @Override
    public void setIIncomingStatusChangeListener(IIncomingStatusChange listener) {
        TraceLog.entryLog();
        mIncomingStatusChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to send call details to service when call is accepted.
     * @param callData : Contains the call details
     * @exception RemoteException : Throws remote exception
     */
    @Override
    public void incomingCallAccept(CallData callData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_ACCEPT_DETAILS, callData.toString());
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_INCOMING_CALL_ACCEPT_DETAILS,
                callData.callDataValues(), Log.INFO);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                + callData.callDataValues());
        mPhoneServiceInterface.acceptIncomingCall(callData);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to send call details to service when multi call is accepted.
     * @param callData : Contains the call details
     */
    @Override
    public void acceptMultiPhoneIncomingCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            mAcceptCalldata = callData;
            List<CallData> callList;
            String deviceId = callData.getDeviceId();
            ICallDetailsModel callDetailsModelInstance = CallDetailsModel.getInstance();
            callList = callDetailsModelInstance.getCallsToTerminateForIncomingFragment(deviceId);
            if (callList != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList : " + callList);
                mLogUtility.info(PhoneHmiLogIds.PHONE_MULTI_INCOMING_CALL_LIST_SIZE, callList.size());
                mCallIdsToTerminate.clear();
                //Call list cleared to avoid looping
                mCallIdLinkedList.clear();

                for (CallData data : callList) {
                    if (data.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        mCallIdLinkedList.addFirst(data);
                    } else {
                        mCallIdLinkedList.add(data);
                    }
                }
                for (CallData callDataItem : mCallIdLinkedList) {
                    mCallIdsToTerminate.add(callDataItem.getCallId());
                    mPhoneServiceInterface.terminateCall(callDataItem);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList is null");
                mLogUtility.warn(PhoneHmiLogIds.ICM_AMPIC_CALL_LIST_NULL);
            }


            if (mCallIdsToTerminate == null || mCallIdsToTerminate.isEmpty()) {
                mPhoneServiceInterface.acceptIncomingCall(callData);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is null");
            mLogUtility.warn(PhoneHmiLogIds.ICM_AMPIC_CALLDATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the rebind status
     */
    @Override
    public void rebindSuccessDeviceManager() {
        // Do Nothing
    }

    /**
     * @brief Method used to notify the rebind status
     */
    @Override
    public void rebindSuccessPhoneService() {
        // Do Nothing
    }

    /**
     * @brief Function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        if (callDataList != null) {
            mCallIdStatusMap.clear();
            setOtherCallAvailableStatus(callDataList);
            CallData transferCallData = getCallDataForAudioTransfer();
            for (CallData callData : callDataList) {
                if (callData != null) {
                    mCallIdStatusMap.put(callData.getCallId(), callData.getCallStatus());

                    if (transferCallData != null && callData != null
                            && callData.getCallId() == transferCallData.getCallId()
                            && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                        setCallDataWaitingForAudio(null);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callData for transfer cleared");
                        mLogUtility.warn(PhoneHmiLogIds
                                .INCOMING_CALL_MDL_CALLSTATUS_CHNGD_CALL_DATA_FOR_TRNFRD_CLEARED);

                    }
                }

            }

            if (callDataList == null || callDataList.isEmpty()) {
                setCallDataWaitingForAudio(null);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callData for transfer cleared");
                mLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_MODEL_CALL_STATUS_CHANGED_CALL_DATA_FOR_TRNFRD_CLEARED);

            }


            List<Integer> callIdList = mCallIdsToTerminate
                    .subList(PhoneHmiConstants.DEFAULT_DEVICE_INDEX, mCallIdsToTerminate.size());

            Iterator<Integer> callIdIterator = callIdList.iterator();
            while (callIdIterator.hasNext()) {
                Integer callId = callIdIterator.next();
                if (mCallIdStatusMap.get(callId) == null
                        || mCallIdStatusMap.get(callId) == CallData.CALL_STATE_TERMINATED) {
                    callIdIterator.remove();
                }
            }

            if (mCallIdsToTerminate == null || mCallIdsToTerminate.isEmpty()) {
                if (mAcceptCalldata != null) {
                    mPhoneServiceInterface.acceptIncomingCall(mAcceptCalldata);
                    mAcceptCalldata = null;
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallIdsToTerminate is null");
                mLogUtility.warn(PhoneHmiLogIds.ICM_CSC_MCALL_IDS_TO_TERMINATE_NULL);
            }


        } else {
            mLogUtility.warn(PhoneHmiLogIds.ICM_CSC_CALLDATA_LIST_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " callDataList is null");
        }
    }

    @Override
    public void callDurationChanged(int callId, long duration) {
        //do nothing
    }

    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        CallData transferCallData = getCallDataForAudioTransfer();
        if (transferCallData != null && transferCallData.getDeviceId() != null
                && transferCallData.getDeviceId().equals(deviceId)
                && state == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
            transfer(transferCallData);
            setCallDataWaitingForAudio(null);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "setCallDataWaitingForAudio as null");
        }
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
     * @brief Function used to get ReceiptNumber
     * @return int : Receipt number
     */
    @Override
    public int getReceiptNumber() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Function used to send call details to service when call rejected.
     * @param callData : Contains the call details
     * @exception RemoteException : Throws remote exception
     */
    @Override
    public void incomingCallReject(CallData callData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_REJECT_DETAILS, callData.toString());
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_INCOMING_CALL_REJECT_DETAILS,
                callData.callDataValues(), Log.INFO);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                + callData.callDataValues());
        mPhoneServiceInterface.rejectIncomingCall(callData);
        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    @Override
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActiveStatus");
        return mIsActive;
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    @Override
    public void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                         "setActiveStatus" + mIsActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "setActiveStatus" + mIsActive);
    }

    /**
     * @brief sets incoming call open status
     * @param isIncomingOpen : incoming call open status
     */
    @Override
    public void setIsIncomingCallOpen(boolean isIncomingOpen) {
        TraceLog.entryLog();
        mPhoneServiceInterface.setIsIncomingCallOpen(isIncomingOpen);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set the incoming calldata instance to Model
     * @param callData : Represents the call details.
     */
    @Override
    public void setIncomingCallData(CallData callData) {
        mIncomingCallData = callData;
    }

    /**
     * @brief This method returns the instance of incoming calldata.
     * @param receiptNumber : receipt number
     */
    @Override
    public void setIncomingCallReceiptNumber(int receiptNumber) {
        sReceiptNumber = receiptNumber;
    }

    /**
     * @brief This method returns the instance of incoming calldata.
     * @return CallData : Returns the callData.
     */
    @Override
    public CallData getIncomingCallData() {
        return mIncomingCallData;
    }

    /**
     * @brief Method to get incomingcall data
     * @param callDataList : call data list
     * @return incomingCallData : CallData of incoming call.
     */
    private CallData getIncomingCallData(List<CallData> callDataList) {
        TraceLog.entryLog();
        CallData incomingCallData = null;
        if (callDataList != null) {
            for (CallData callData : callDataList) {
                if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    incomingCallData = callData;
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList is null");
            mLogUtility.warn(PhoneHmiLogIds.ICM_GET_INCOMING_CALL_DATA_NULL_CALL_DATA_LIST);
        }
        TraceLog.exitLog();
        return incomingCallData;
    }

    /**
     * @brief Function used to send call details to service when call transferred
     * @param callData : Contains the call details     * @return void
     * @exception RemoteException : Throws remote exception
     */
    @Override
    public void incomingCallTransfer(CallData callData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_TRANSFER_DETAILS, callData.toString());
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_INCOMING_CALL_TRANSFER_DETAILS,
                callData.callDataValues(), Log.INFO);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                + callData.callDataValues());
        mPhoneServiceInterface.acceptIncomingCall(callData);
        setTransferStatus(true);
        setCallWaitingForAudioTransfer(callData);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used for transfer incoming call
     * @param callData : Contains the call details
     */
    public void transfer(CallData callData) {
        TraceLog.entryLog();
        mDeviceServiceInterface.disconnectAudio(callData.getDeviceId());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "callData for transfer called" + callData.getDeviceId());
        mLogUtility.info(PhoneHmiLogIds.ICM_TRANSFER_CALL_DATA, callData.getDeviceId());
        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen transfer status
     * @return boolean : screen transfer status
     */
    public boolean getTransferStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "isTransfer : " + mIsTransfer);
        return mIsTransfer;
    }

    /**
     * @brief sets screen transfer status
     * @param isTransfer : screen transfer status
     */
    public void setTransferStatus(boolean isTransfer) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "isTransfer : " + isTransfer);
        this.mIsTransfer = isTransfer;
    }

    /**
     * @brief Get call data which needs to be transfer
     * @return CallData : Returns the CallData
     */
    @Nullable
    public CallData getCallWaitingForAudioTransfer() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mTransferCallData : " + mTransferCallData);
        return mTransferCallData;
    }

    /**
     * @brief Sets call data which needs to be transfer.
     * @param callData : Contains the Call data
     */
    public void setCallWaitingForAudioTransfer(@Nullable CallData callData) {
        this.mTransferCallData = callData;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mTransferCallData : " + mTransferCallData);
    }

    /**
     * @brief Sets call data which needs to be transfer.
     * @return  mCallDataWaitingAudio : Contains the Call data
     */
    public CallData getCallDataForAudioTransfer() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mCallDataWaitingAudio : " + mCallDataWaitingAudio);
        return mCallDataWaitingAudio;
    }

    /**
     * @brief Sets call data which needs to be transfer.
     * @param callData : Contains the Call data
     */
    public void setCallDataWaitingForAudio(@Nullable CallData callData) {
        this.mCallDataWaitingAudio = callData;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mCallDataWaitingAudio : " + mCallDataWaitingAudio);
    }

    /**
     * @brief Method to set incoming call display status
     * @param status : Display status true or false
     */
    @Override
    public void setIncomingCallDisplayStatus(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_MODEL_DISPLAY_STATUS, status);
        if (status) {
            mPhoneServiceInterface.setPhoneDisplayState(PhoneConstants.PhoneDisplayState.SHOW);
        } else {
            mPhoneServiceInterface.setPhoneDisplayState(PhoneConstants.PhoneDisplayState.HIDE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief sets function for call on two phones
     * @param isCallOnTwoPhones : store call on two phone status.
     */
    public void setIsCallOnTwoPhones(boolean isCallOnTwoPhones) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_ON_TWO_DEVICE_STATUS, isCallOnTwoPhones);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Incoming call model call model isCallOnTwoPhones..." + isCallOnTwoPhones);
        this.mIsCallOnTwoPhones = isCallOnTwoPhones;
        notifyCallOnTwoPhones();
    }

    /**
     * @brief get function for call on two phones
     * @return boolean : Returns true if call from two phones are available,otherwise false
     */
    public boolean getIsCallOnTwoPhones() {
        return mIsCallOnTwoPhones;
    }

    /**
     * @brief Method for close incoming call notification
     * @param callData : Contains incoming call details
     */
    @Override
    public void closeIncomingCall(CallData callData) {
        TraceLog.entryLog();
        // When ringtone is muted, speaker will be muted completely. So need to un mute ringtone.
        unMuteRingtone();

        if ((callData != null) && (callData.getCallStatus() != CallData.CALL_STATE_INCOMING)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "notifyCallStatus..." + callData.getCallStatus());
            mLogUtility.info(PhoneHmiLogIds.PHONE_NOTIFY_INCOMING_CALL_STATUS, callData.getCallStatus());
            CallData callDataInstance = getIncomingCallData();
            if (callDataInstance != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "CallDataCallID..." + callData.getCallId()
                                + "callDataInstanceCallId..." + callDataInstance.getCallId());
                mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_ID, callData.getCallId());
                if (callData.getCallId() == callDataInstance.getCallId()) {
                    try {
                        PopupManager.getInstance().cancel(getReceiptNumber(), true);
                        setActiveStatus(false);
                        setIsIncomingCallOpen(false);
                        TraceLog.log(PhoneHmiConstants.TAG, "getReceiptNumber" + getReceiptNumber());
                        mLogUtility.info(PhoneHmiLogIds.PHONE_CLOSE_INCOMING_CALL_POPUP_RECEIPT_NUMBER,
                                getReceiptNumber());
                    } catch (RemoteException execption) {
                        TraceLog.exceptionLog("closeIncomingCall:RemoteException", execption);
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "notifyCallStatus..." + callData.getCallStatus());
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "current call id== " + callData.getCallId()
                                    + " Previous call id" + callDataInstance.getCallId());
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callDataInstance is null");
                mLogUtility.warn(PhoneHmiLogIds.ICM_CLOSE_INCOMING_CALL_DATA_INSTANCE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData== " + callData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for close incoming call notification when broadcast received.
     * @param bundle : Contains incoming call details
     */
    @Override
    public void closeIncomingCallPopupBroadcast(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null) {
            CallData calldata = bundle.getParcelable(PhoneConstants.IncomingCall.CLOSE_INCOMINGCALL_DATA);
            incomingcallAcceptCheck(calldata);
        }
        closeIncomingCallPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for close accept incoming call when phone button is pressed.
     */
    @Override
    public void acceptIncomingCallOnPhoneButton() {
        TraceLog.entryLog();
        if (mIncomingStatusChangeListener != null) {
            mIncomingStatusChangeListener.notifyAcceptIncomingCallOnPhone();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method for close incoming call notification
     */
    @Override
    public void closeIncomingCallPopup() {
        TraceLog.entryLog();
        setActiveStatus(false);
        setIsIncomingCallOpen(false);
        // When ringtone is muted, speaker will be muted completely. So need to un mute ringtone.
        unMuteRingtone();
        try {
            PopupManager.getInstance().cancel(getReceiptNumber(), true);
        } catch (RemoteException execption) {
            TraceLog.exceptionLog("closeIncomingCallPopup:RemoteException", execption);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for transfer incoming call notification
     * @param callData : Contains incoming call details
     */
    @Override
    public void incomingCallTransferCheck(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            CallData waitingCallData = getCallWaitingForAudioTransfer();
            if (waitingCallData != null && waitingCallData.getCallId() == callData.getCallId()
                    && (getTransferStatus())
                    && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                    || callData.getCallStatus() == CallData.CALL_STATE_HOLD)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " incomingCallTransferCheck entry");
                mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_TRANSFER_CHECK_ENTRY);
                if (mIncomingTransferTimeHandler != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mIncomingTransferTimeHandler not null");
                    mIncomingTransferTimeHandler.removeCallbacks(mRunnable);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mIncomingTransferTimeHandler instance");
                    mIncomingTransferTimeHandler = new Handler();
                }
                mRunnable = new IncomingCallTransferDuration();
                mIncomingTransferTimeHandler.postDelayed(mRunnable,
                        PhoneHmiConstants.INCOMING_CALL_TRANSFER_TIMEOUT);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " callData CallStatus =" + callData.getCallStatus());
                mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_TRANSFER_STATUS, callData.getCallStatus());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " callData null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check incoming call accept.
     * @param callData : Contains call data
     */
    private void incomingcallAcceptCheck(CallData callData) {
        TraceLog.entryLog();
        if (mIncomingCallData != null && getActiveStatus() && (callData != null)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData :" + callData.toString());
            mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_INCOMING_CALL_ACCEPT_CHECK,
                    callData.toString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_INCOMING_CALL_INCOMING_CALL_ACCEPT_CHECK,
                    callData.callDataValues(), Log.INFO);
            if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                    && callData.getCallId() == mIncomingCallData.getCallId()
                    && mIncomingStatusChangeListener != null) {
                mIncomingStatusChangeListener.notifyIncomingCallAccept();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData :" + callData.toString());
                mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_INCOMING_CALL_ACCEPT_CHECK,
                        callData.toString());
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_INCMING_CALL_ACCEPT_CHECK_NAME_AND_NUM,
                        callData.callDataValues(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                        + callData.callDataValues());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check incoming call status.
     * @param callDataList : Contains active call list
     * @return callData : return call details
     */
    @Override
    public CallData incomingCallStatusCheck(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDataList.size() : " + callDataList.size());
        }
        CallData callData = null;
        if (callDataList != null) {
            for (int i = 0; i < callDataList.size(); i++) {
                callData = callDataList.get(i);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callDataStatus == " + callData.getCallStatus());
                mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_STATUS, callData.getCallStatus());
                if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    if (mIncomingStatusChangeListener != null) {
                        mIncomingStatusChangeListener
                                .notifyMoreThanOneCallAvailable(getValidCallListSize(callDataList));
                    }
                    break;
                } else {
                    callData = null;
                }
            }
        }

        TraceLog.exitLog();
        return callData;
    }


    /**
     * @brief Method to get call list size except terminated calls.
     * @param callDataList : List of call data.
     * @return int : number of valid calls.
     */
    public int getValidCallListSize(List<CallData> callDataList) {
        int callListSize = PhoneHmiConstants.LIST_SIZE_ZERO;
        for (CallData callData : callDataList) {
            if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Terminated call" + callData.getCallNumber());
                mLogUtility.info(PhoneHmiLogIds.PH_ICM_TERMINATED_CALL_STATUS, callData.getCallStatus());
                continue;
            }
            callListSize++;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Valid call size" + callListSize);
        mLogUtility.info(PhoneHmiLogIds.PH_ICM_VALID_CALL_LIST_SIZE,
                callListSize);
        return callListSize;
    }

    /**
     * @brief Method to update ringtone mute status to popup.
     * @param muteStatus : True id muted.
     */
    @Override
    public void updateRingtoneMuteStatus(boolean muteStatus) {
        TraceLog.entryLog();
        if (mIncomingStatusChangeListener != null) {
            mIncomingStatusChangeListener.updateRingtoneMuteStatus(muteStatus);
            mLogUtility.info(PhoneHmiLogIds.PH_ICM_UPDATE_RINGTONE_MUTE, muteStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mute status" + muteStatus);
        } else {
            mLogUtility.info(PhoneHmiLogIds.PH_ICM_UPDATE_RINGTONE_MUTE_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIncomingStatusChangeListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to perform incoming call ringtone mute operations.
     */
    @Override
    public void changeRingtoneMuteStatus() {
        TraceLog.entryLog();
        boolean muteStatus = mPhoneServiceInterface.getRingtoneMuteStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ringtone mute status "
                + muteStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_RINGTONE_MUTE_STATUS,
                muteStatus);
        mPhoneServiceInterface.setRingtoneMuteStatus(!muteStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the ringtone mute status of incoming call
     * @return boolean : Status true or false
     */
    @Override
    public boolean getRingtoneMuteStatus() {
        boolean muteStatus = mPhoneServiceInterface.getRingtoneMuteStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ringtone mute status "
                + muteStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_GET_RINGTONE_MUTE_STATUS,
                muteStatus);
        return muteStatus;
    }

    /**
     * @brief Function used to notify presenter call available on two phones.
     */
    private void notifyCallOnTwoPhones() {
        TraceLog.entryLog();
        if (mIsCallOnTwoPhones != mIsCheckingCallOnTwoPhones && getActiveStatus()) {
            if (mIncomingStatusChangeListener != null) {
                mIncomingStatusChangeListener.notifyCallOnTwoPhonesStatus();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsCallOnTwoPhones = "
                    + mIsCallOnTwoPhones + "mIsCheckingCallOnTwoPhones :"
                    + mIsCheckingCallOnTwoPhones + "getActiveStatus() : " + getActiveStatus());
            mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_ON_TWO_PHONE_STATUS,
                    "mIsCallOnTwoPhones = " + mIsCallOnTwoPhones + "mIsCheckingCallOnTwoPhones :"
                            + mIsCheckingCallOnTwoPhones + "getActiveStatus() : " + getActiveStatus());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyCallOnTwoPhones Warn");
        }
        mIsCheckingCallOnTwoPhones = mIsCallOnTwoPhones;
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update ringtone mute status to the view.
     */
    @Override
    public void unMuteRingtone() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface.getRingtoneMuteStatus()) {
            mPhoneServiceInterface.setRingtoneMuteStatus(false);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Ringtone mute status is false");
            mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_RINGTONE_MUTE_STATUS_FALSE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a device data status change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when a device details status change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when a supported profile list change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(String deviceId, int hfpStatus) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(String deviceId, int pbapStatus) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    @Override
    public void onA2dpConnectionStatusChanged(String deviceId, int a2dpStatus) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : Avrcp status.
     */
    @Override
    public void onAvrcpConnectionStatusChanged(String deviceId, int avrcpStatus) {
        //Do Nothing
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int profileType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onProjectionConnectionStatusChanged deviceId ="
                + deviceId + "projectionStatus =" + projectionStatus + "ProfileType = " + profileType);
        mLogUtility.info(PhoneHmiLogIds.ICM_ON_PROJECTION_CONNECTION_STATUS_CHANGED_DEVICE_ID, deviceId);
        mLogUtility.info(PhoneHmiLogIds.ICM_ON_PROJECTION_CONNECTION_STATUS_CHANGED,
                new Integer[]{projectionStatus, profileType});
        // CACAQ-8255: Show/Hide incoming call based on projection foreground/background
        // CACDF-62957: Set carlife active status based on profile and connection status
        if (profileType == DeviceConstants.PROFILE_CAR_LIFE
                && projectionStatus == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            mIsCarLifeActive = true;
        } else if (profileType == DeviceConstants.PROFILE_CAR_LIFE
                && projectionStatus == PhoneHmiConstants.ProjectionProfile.STATE_DISCONNECT) {
            mIsCarLifeActive = false;
        } else {
            //Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        //Do Nothing
    }

    /**
     * @brief Method used to trigger when ever projection screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    @Override
    public void onProjectionScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.ICM_ON_PROJECTION_SCREEN_SHOWING, isShowing);
        mLogUtility.info(PhoneHmiLogIds.ICM_IS_CARLIFE_ACTIVE, mIsCarLifeActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "onProjectionScreenShowing isShowing = [" + isShowing + "]");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIsCarLifeActive = [" + mIsCarLifeActive + "]");
        //CACDF-62957:Incoming call popup not need to dismiss
        //If carlife projection screen come on top
        if (isShowing && !mIsCarLifeActive) {
            //CACDF-52925 - Fix for unwanted popup cancel.
            if (sReceiptNumber != PhoneHmiConstants.INVALID_POSITION) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "onProjectionScreenShowing :: VALID RECEIPT NUMBER");
                // Hide incoming call popup
                try {
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CLOSE_INCMNG_CALL_POPUP_RECEIPT_NUMBER,
                            sReceiptNumber);
                    PopupManager.getInstance().cancel(sReceiptNumber, true);
                    setActiveStatus(false);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("onProjectionScreenShowing:RemoteException", remoteException);
                    mLogUtility.warn(PhoneHmiLogIds.ICM_ON_PROJECTION_SHOWING_EXCEPTION,
                            remoteException.getMessage());
                }
                setActiveStatus(false);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "onProjectionScreenShowing :: INVALID RECEIPT NUMBER");
                mLogUtility.info(PhoneHmiLogIds.PHONE_CLOSE_INCMNG_CALL_POPUP_INVALID_RECEIPT);
            }
        } else {

            // Show incoming call popup
            if (!IncomingCallHandler.isShowing()) {
                checkIncomingCallAndShowPopup();
            } else {
                // Incoming call popup already showing
                mLogUtility.info(PhoneHmiLogIds.ICM_ON_PROJECTION_SCREEN_SHOWING_POPUP_ALREADY_SHOWN);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify package name while top activity changed.
     * @param packageName : package name.
     */
    @Override
    public void packageNameOnTopActivityChanged(String packageName) {
        //Do nothing
    }

    /**
     * @brief Method used to check incoming call status.
     */
    private void checkIncomingCallAndShowPopup() {
        TraceLog.entryLog();
        boolean isIncoming = false;
        List<CallData> callDataList = CallDetailsModel.getInstance().getAllCurrentCalls();
        CallData incomingCallData = getIncomingCallData();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isIncoming = " + isIncoming);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_CHECK_INCOMING_CALL_IS_AVAILABLE, isIncoming);
        if (incomingCallData != null && !incomingCallData.getIsCarPlayCall() && !isIncomingInSameDevice(callDataList)) {
            boolean isCallAvailableOnTwoPhones = CallDetailsModel.getInstance()
                    .isCallAvailableOnTwoPhones(callDataList);
            Bundle bundle = new Bundle();
            bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.INCOMING_CALL);
            bundle.putParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA, incomingCallData);
            bundle.putBoolean(PhoneConstants.IncomingCall.IS_CALLAVAILABLE_ONTWOPHONES, isCallAvailableOnTwoPhones);

            IncomingCallHandler incomingPopupHandler;
            if (PhoneMainActivity.getAppContext() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneMainActivity.getAppContext() : " + PhoneMainActivity.getAppContext());
                incomingPopupHandler = new IncomingCallHandler(PhoneMainActivity.getAppContext());
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "PhoneHmiApplication.getInstance() : " + PhoneHmiApplication.getInstance());
                incomingPopupHandler = new IncomingCallHandler(PhoneHmiApplication.getInstance());
            }
            incomingPopupHandler.setCallback(PhoneMainActivity.getInstance());
            incomingPopupHandler.showPopup(bundle);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if incoming call is in device having three way call
     * @param callDataList : Contains active call list
     * @return boolean: return true if incoming call is in device having three way call otherwise false.
     */
    private boolean isIncomingInSameDevice(List<CallData> callDataList) {
        TraceLog.entryLog();
        int callCount = PhoneHmiConstants.CALL_COUNT_EMPTY;
        if (callDataList != null) {
            CallData incomingCallData = getIncomingCallData(callDataList);
            if (incomingCallData != null) {
                String incomingCallDeviceId = incomingCallData.getDeviceId();
                for (CallData callData : callDataList) {
                    if (callData != null && callData.getDeviceId() != null
                            && callData.getDeviceId().equals(incomingCallDeviceId)) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "incomingCallDevice " + incomingCallDeviceId);
                        int callStatus = callData.getCallStatus();
                        if (callStatus == CallData.CALL_STATE_ACTIVE || callStatus == CallData.CALL_STATE_DIALING
                                || callStatus == CallData.CALL_STATE_HOLD) {
                            callCount++;
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount : " + callCount);
                        }
                    }
                }
            }
        }
        boolean isActive = callCount == PhoneHmiConstants.CALL_COUNT_MULTI;
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_CALL_STATE_MANAGER_CALL_COUNT, callCount);
        mLogUtility.info(PhoneHmiLogIds.PH_DDM_CALL_STATE_MANAGER_CALL_ACTIVE, isActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + isActive);
        TraceLog.exitLog();
        return isActive;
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
     * @brief Class implements the Runnable interface for incoming call transfer.
     */
    private class IncomingCallTransferDuration implements Runnable {

        /**
         * @brief Over ride method to execute call termination task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after incoming call transfer timeout");
            CallData callData = getTransferCallData();
            ICallDetailsModel callDetailsModel = CallDetailsModel.getInstance();
            if (callData != null) {
                int audioState = callDetailsModel.getAudioState(callData.getDeviceId());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Audio State: " + audioState);
                mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_TRANSFER_AUDIO_STATE, audioState);
                if (audioState == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                    transfer(callData);
                    setCallDataWaitingForAudio(null);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "audioState during transfer " + audioState);
                    setCallDataWaitingForAudio(callData);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " IncomingCallModel_run()_callData is null");
                mLogUtility.warn(PhoneHmiLogIds.ICM_RUN_CALLDATA_NULL);
            }
            setTransferStatus(false);
            setCallWaitingForAudioTransfer(null);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to get the transfer needed call data.
         * @return CallData : Return transfer needed call data.
         */
        @Nullable
        private CallData getTransferCallData() {
            TraceLog.entryLog();
            CallData transferCallData = null;
            CallData waitingCallData = getCallWaitingForAudioTransfer();
            if (waitingCallData != null) {
                List<CallData> callDataList = mPhoneServiceInterface.getCurrentCalls();
                if (callDataList != null && !callDataList.isEmpty()) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList : "
                            + callDataList);
                    for (CallData callData : callDataList) {
                        if (callData != null) {
                            if (callData.getCallId() == waitingCallData.getCallId()) {
                                transferCallData = callData;
                                break;
                            } else {
                                // Do Nothing
                            }
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "IncomingCallModel_getTransferCallData()_callData is null");
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList is null or empty");
                    mLogUtility.warn(PhoneHmiLogIds.ICM_GET_TRANSFER_CALL_DATA_CALL_LIST_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " waitingCallData is null");
                mLogUtility.warn(PhoneHmiLogIds.ICM_ICTD_WAITING_CALLDATA_NULL);
            }
            TraceLog.exitLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "transferCallData : "
                    + transferCallData);
            return transferCallData;
        }
    }

    /**
     * @brief Function used to identify any other calls available in the HU.
     */
    @Override
    public boolean isAnyOtherCallAvailable() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " mOtherCallAvailableStatus " + mOtherCallAvailableStatus);
        mLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_MODEL_OTHER_CALL_AVAILABLE_STATUS, mOtherCallAvailableStatus);
        TraceLog.exitLog();
        return mOtherCallAvailableStatus;
    }

    /**
     * @brief Function used to set the other calls available status.
     * @param callDataList : List of call data.
     */
    private void setOtherCallAvailableStatus(List<CallData> callDataList) {
        TraceLog.entryLog();
        mOtherCallAvailableStatus = false;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                CallData incomingCallData = getIncomingCallData();
                if (callData != null && incomingCallData != null) {
                    //Check whether there is a call available other than incoming call.
                    if (callData.getCallId() != incomingCallData.getCallId()
                            && callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                        mOtherCallAvailableStatus = true;
                        break;
                    } else {
                        mOtherCallAvailableStatus = false;
                    }
                }
            }
        }
        TraceLog.exitLog();
    }
}
