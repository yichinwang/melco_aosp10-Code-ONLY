/**
 * @file      CallDetailsModel.java
 * @brief     Model class for call details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.EndCallAndDialPopupHandler;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This is the model class used to handle call functionality related events, method and data.
 */
public class CallDetailsModel implements ICallDetailsModel, ICallStatusObserver {
    /**
     * Singleton instance for IncomingCallModel
     */
    private static ICallDetailsModel sCallDetailsModel = null;

    /**
     *  instance for ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     *  deviceId for PU0047 popup
     */
    private static String sDeviceIdPU0047;

    /**
     * Current call data for end call dial popup
     */
    private static CallData sEndCallDialCurrentCallData = null;

    /**
     * Call screen Visible status.
     */
    private boolean mIsCallScreenVisible = false;

    /**
     * Variable to store call end status.
     */
    private boolean mIsCallEndStatus = false;

    /**
     * Listener instance of ICallStatusChange
     */
    private ICallStatusChange mCallStatusChangeListener;

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * variable to store list of current calls
     */
    private List<CallData> mCallDataList = null;

    /**
     * variable to store list of incoming calls
     */
    private HashSet<Integer> mIncomingCallSet = new HashSet<Integer>();

    /**
     * variable to store mute status
     */
    private Boolean mMuteStatus = null;

    /**
     * variable to store call duration
     */
    private String mCallDuration = null;

    /**
     * Time handler for call termination
     */
    private ConcurrentHashMap<String, Handler> mEndCallDuration = new ConcurrentHashMap<>();

    /**
     * Time handler for call termination
     */
    private Handler mCallTerminateTimeHandler;

    /**
     * Runnable instance to implement the call termination time using handler
     */
    private Runnable mRunnable;

    /**
     * Runnable instance to implement the call audio status using handler
     */
    private ConcurrentHashMap<String, Runnable> mEndCallRunnable = new ConcurrentHashMap<>();

    /**
     *  Instance of Incoming call model
     */
    private IncomingCallModel mIncomingCallModel;

    /**
     * variable used to store the status of call end screen timer
     */
    private boolean mIsEndCallTimerRunning = false;

    /**
     * variable used to store the status of call end screen timer
     */
    private boolean mIsTimerRunning = false;

    /**
     * variable used to store CalData of currently visible call
     */
    private CallData mVisibleCallData = null;

    /**
     * Map to store audio state of the device.
     */
    private Map<String, Integer> mAudioStateMap = new HashMap<>();

    /**
     * Linked list to store callId
     */
    private LinkedList<CallData> mCallIdLinkedList = new LinkedList<>();

    /**
     * Variable to store the call id which needs to be terminated.
     */
    private List<Integer> mCallIdsToTerminate = new ArrayList<>();

    /**
     * Map to store the call id and call status.
     */
    private Map<Integer, Integer> mCallIdStatusMap = new ConcurrentHashMap<>();

    /**
     * Variable to store selected phone number
     */
    private String mSelectedPhoneNumber;

    /**
     * Variable to store selected device id
     */
    private String mSelectedDeviceId;

    /**
     * Variable to store popup visibility of EndCallandDial popup
     */
    private boolean mEndCallPopupVisible;

    /**
     * @brief Constructor used to set call details model object.
     */
    private CallDetailsModel() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mIncomingCallModel = IncomingCallModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        setListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add listeners.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of CallDetailsModel.
     * @return ICallDetailsModel : Instance of call details model
     */
    public static synchronized ICallDetailsModel getInstance() {
        TraceLog.entryLog();
        if (sCallDetailsModel == null) {
            sCallDetailsModel = new CallDetailsModel();
        }
        TraceLog.exitLog();
        return sCallDetailsModel;
    }

    /**
     * @brief Method used to set call status change listener.
     * @param listener : Interface reference to update call details from model to
     *        presenter.
     */
    public void setCallStatusChangeListener(ICallStatusChange listener) {
        TraceLog.entryLog();
        mCallStatusChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief sets call screen visibility status
     * @param isScreenVisible : screen visibility status
     */
    @Override
    public void setCallScreenVisibleStatus(boolean isScreenVisible) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isScreenVisible : " + isScreenVisible);
        this.mIsCallScreenVisible = isScreenVisible;
    }

    /**
     * @brief sets active status of call end notification
     * @param isActive : Active status
     */
    @Override
    public void setCallEndNotificationActiveStatus(boolean isActive) {
        this.mIsCallEndStatus = isActive;
    }

    /**
     * @brief gets active status of call end notification
     * @return boolean : screen visibility status
     */
    @Override
    public boolean getCallEndNotificationActiveStatus() {
        return mIsCallEndStatus;
    }

    /**
     * @brief get function for call screen visibility status
     * @return boolean : screen visibility status
     */
    @Override
    public boolean getCallScreenVisibleStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsCallScreenVisible : "
                + mIsCallScreenVisible);
        return mIsCallScreenVisible;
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
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call duration changes
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void callDurationChanged(int callId, long duration) {
        TraceLog.entryLog();
        if (mCallStatusChangeListener != null) {
            mCallStatusChangeListener.callDurationChanged(callId, duration);
        }
        mCallDuration = PhoneUtilities.formatCallDuration(duration);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for setting call duration
     * @param duration : Contains the call duration
     */
    @Override
    public void setCallDuration(String duration) {
        TraceLog.entryLog();
        mCallDuration = duration;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get call duration
     * @return String : Contains the call duration
     */
    public String getCallDuration() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallDuration: " + mCallDuration);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_DETAILS_MODEL_CALL_DURATION, mCallDuration);
        TraceLog.exitLog();
        return mCallDuration;
    }

    /**
     * @brief Overridden function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        if (mCallStatusChangeListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " state : " + state
                    + " deviceId : " + deviceId);
            endCallCheck(deviceId, state);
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
        if (mCallStatusChangeListener != null) {
            mCallStatusChangeListener.callMuteStatusChanged(micMuteStatus);
            mMuteStatus = (micMuteStatus == PhoneHmiConstants.CONSTANT_ONE) ? true : false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to dial the phone number.
     *
     * @param phoneNumber : Contains the number to be dialed
     * @param deviceId : Contains the bluetooth device address
     */
    @Override
    public void dial(String phoneNumber, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CallDetailsModel_dial()_phoneNumber: "
                        + phoneNumber + "  CallDetailsModel_dial()_deviceId:" + deviceId);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_NUMBER_TO_BE_DIALLED, phoneNumber, Log.INFO);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_DEVICE_ID, deviceId);
        mPhoneServiceInterface.dial(phoneNumber, deviceId);
        // Fix for JIRA Issue CACDF-3423 - Start
        boolean muteStatus = getMuteStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "muteStatus: " + muteStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_DETAILS_MODEL_DIAL_MUTE_STATUS, muteStatus);
        if (muteStatus) {
            setMuteStatus(false);
        } else {
            // Do nothing
        }
        // Fix for JIRA Issue CACDF-3423 - End
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details
     */
    @Override
    public List<CallData> getCurrentCalls() {
        TraceLog.entryLog();
        if (mCallDataList == null) {
            mCallDataList = mPhoneServiceInterface.getCurrentCalls();
        }
        if (mCallDataList != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_DATA_LIST_SIZE, mCallDataList.size());
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CDM_GCC_CALLDATA_VALUE_NULL);
        }
        List<CallData> callDataList = getFilteredCallList(mCallDataList);
        TraceLog.exitLog();
        return callDataList;
    }

    /**
     * @brief Overridden function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details
     */
    @Override
    public List<CallData> getAllCurrentCalls() {
        TraceLog.entryLog();
        if (mCallDataList == null) {
            mCallDataList = mPhoneServiceInterface.getCurrentCalls();
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "callDetailsModel_getAllCurrentCalls()_callData value is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_GACC_CALLDATA_VALUE_NULL);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDetailsModel_getAllCurrentCalls()_callDataList.size()" + mCallDataList.size());
            mLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_MODEL_GET_ALL_CURRENT_CALLS_CALL_LIST_SIZE,
                    mCallDataList.size());
        }
        List<CallData> allCurrentCalls;
        if (mCallDataList == null) {
            allCurrentCalls = new ArrayList<>();
        } else {
            allCurrentCalls = new ArrayList<>(mCallDataList);
        }
        TraceLog.exitLog();
        return allCurrentCalls;
    }

    /**
     * @brief Overridden function used to update the current call details.
     * @param callList : Return current call details
     */
    @Override
    public void updateCurrentCalls(List<CallData> callList) {
        TraceLog.entryLog();
        mCallDataList = new ArrayList<>(callList);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "callList.size() " + callList.size());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "callDetailsModel_updateCurrentCalls()_callDataList.size()" + mCallDataList.size());
        mLogUtility.info(PhoneHmiLogIds.PHONE_CURRENT_CALL_LIST_SIZE, mCallDataList.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to reset end call timer
     */
    @Override
    public void resetEndCallTimer() {
        TraceLog.entryLog();
        mIsEndCallTimerRunning = false;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIsEndCallTimerRunning value false");
        mLogUtility.info(PhoneHmiLogIds.PHONE_MIS_ENDCALL_TIMER_RUNNING_VALUE_FALSE);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to terminate the active call.
     * @param callData : object of CallData class for the call
     */
    @Override
    public void terminateCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDetailsModel_terminateCall()_callId: " + callData.getCallId());
            mLogUtility.info(PhoneHmiLogIds.PHONE_TERMINATE_CALL_ID, callData.getCallId());
            mPhoneServiceInterface.terminateCall(callData);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "callDetailsModel_terminateCall()_callData value is null ");
            mLogUtility.warn(PhoneHmiLogIds.CDM_TC_CALLDATA);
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
        mLogUtility.info(PhoneHmiLogIds.PHONE_TERMINATE_ALL_CALL);
        if (callData != null && selectedPhoneNumber != null && selectedDeviceId != null) {
            mSelectedPhoneNumber = selectedPhoneNumber;
            mSelectedDeviceId = selectedDeviceId;
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_TERMINATE_ALL_CALL_SELECTED_NUMBER,
                    mSelectedPhoneNumber, Log.INFO);
            mLogUtility.info(PhoneHmiLogIds.PHONE_TERMINATE_ALL_CALL_SELECTED_DEVICE, mSelectedDeviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CallDetailsModel_terminateAllCalls()_phoneNumber: "
                            + mSelectedPhoneNumber + "  CallDetailsModel_terminateAllCalls()_deviceId:"
                            + mSelectedDeviceId);
            String deviceId = callData.getDeviceId();
            mCallIdLinkedList.clear();

            List<CallData> allCallList = getCurrentCalls();
            List<CallData> callList = getCallsToTerminate(deviceId, allCallList);
            if (!callList.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList : " + callList);
                mCallIdsToTerminate.clear();
                for (CallData data : callList) {
                    if (data.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                        mCallIdLinkedList.addFirst(data);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Data First added to CallIdLinkedList : "
                                        + data.toString());
                        mLogUtility.info(PhoneHmiLogIds.PHONE_TERMINATE_ALL_CALLS_DATA_FIRST_ADDED_TO_CALLID_LINKEDLIST,
                                data.toString());
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                        .PHONE_TERMINATE_ALL_CALLS_DATA_FIRST_ADDED_TO_CALLID_LINKEDLIST,
                                data.callDataValues(), Log.INFO);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                                + data.callDataValues());
                    } else {
                        mCallIdLinkedList.add(data);
                    }
                }
                if (mCallIdLinkedList != null) {
                    mCallIdsToTerminate.add(mCallIdLinkedList.getFirst().getCallId());
                    terminateCall(mCallIdLinkedList.getFirst());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Terminate call data : "
                            + mCallIdLinkedList.getFirst());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_TERMINATE_ALL_CALLS_TERMINATE_CALL,
                            mCallIdLinkedList.getFirst().toString());
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PHONE_CALL_DETAILS_MODEL_TERMINATE_ALL_CALL_NULL);
            }
            if (mCallIdsToTerminate == null || mCallIdsToTerminate.isEmpty()) {
                startNewCall();
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "CallDetailsModel_terminateAllCalls()_callData is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_CALL_DETAILS_MODEL_TERMINATE_ALL_CALL_DATA_NULL);
        }


        TraceLog.exitLog();
    }

    /**
     * @brief Function used to start new call
     */
    private void startNewCall() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "CallDetailsModel_startNewCall()_phoneNumber: "
                        + mSelectedPhoneNumber + "  CallDetailsModel_startNewCall()_deviceId: "
                        + mSelectedDeviceId);
        if (mSelectedPhoneNumber != null && mSelectedDeviceId != null
                && !mSelectedPhoneNumber.isEmpty() && !mSelectedDeviceId.isEmpty()) {
            PhoneUtilities.logPrivateData(PhoneHmiLogIds
                    .PHONE_CALL_DETAILS_MODEL_START_NEW_CALL_NUMBER, mSelectedPhoneNumber, Log.INFO);
            mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_DETAILS_MODEL_START_NEW_CALL_DEVICE, mSelectedDeviceId);
            mPhoneServiceInterface.userConnectedDevices(mSelectedDeviceId, true);
            dial(mSelectedPhoneNumber, mSelectedDeviceId);
            mSelectedPhoneNumber = PhoneHmiConstants.STRING_EMPTY;
            mSelectedDeviceId = PhoneHmiConstants.STRING_EMPTY;
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mSelectedPhoneNumber or mSelectedDeviceId is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_CALL_DETAILS_MODEL_START_NEW_CALL_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to send the call terminate request to service.
     * @param allCallList : All call list
     * @param deviceId : Selected device id for end call
     * @return callList to terminate
     */
    private List<CallData> getCallsToTerminate(String deviceId, List<CallData> allCallList) {
        TraceLog.entryLog();
        List<CallData> callListToTerminate = new ArrayList<>();
        if (allCallList != null) {
            for (CallData callData : allCallList) {
                if (callData != null) {
                    if (callData.getDeviceId() != null) {
                        if (callData.getDeviceId().equals(deviceId)
                                && (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED)) {

                            callListToTerminate.add(callData);
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "Calldata deviceid is null");
                        mLogUtility.warn(PhoneHmiLogIds.CDM_GCTT_CALLDATA_GET_DVCID);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "CallDetailsModel_getCallsToTerminateAllCalls()_callData is null");
                    mLogUtility.warn(PhoneHmiLogIds.CDM_GCTT_CALLDATA_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CDM_GCTT_ALL_CALL_LIST_NULL);
        }
        TraceLog.exitLog();
        return callListToTerminate;
    }


    /**
     * @brief This method used for set receipt number and deviceid.
     * @param receiptNumber : receipt number
     * @param deviceId : device Id
     */
    @Override
    public void setPU0047PopupReceiptNumber(int receiptNumber, String deviceId) {
        sReceiptNumber = receiptNumber;
        sDeviceIdPU0047 = deviceId;
    }

    /**
     * @brief Sets the current call data of end call and dial popup
     * @param calldata : call data.
     */
    @Override
    public void setEndCallDialPopupCurrentCall(CallData calldata) {
        sEndCallDialCurrentCallData = calldata;
    }


    /**
     *  @brief Overridden function used to hold an active call
     *  @param callData : object of CallData class for the call
     */
    @Override
    public void holdCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDetailsModel_holdCall()_callId : " + callData.getCallId());
            mLogUtility.info(PhoneHmiLogIds.PHONE_HOLD_CALL_ID, callData.getCallId());
            mPhoneServiceInterface.holdCall(callData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDetailsModel_holdCall()_callData value is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_HC_CALLDATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to unHold an active call
     *  @param callData : object of CallData class for the call
     */
    @Override
    public void unHoldCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDetailsModel_unHoldCall()_callId : " + callData.getCallId());
            mLogUtility.info(PhoneHmiLogIds.PHONE_UNHOLD_CALL_ID, callData.getCallId());
            mPhoneServiceInterface.unHoldCall(callData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDetailsModel_unHoldCall()_callData value is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_UHC_CALLDATA_NULL);
        }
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
        if (parentCall != null && childCall != null) {
            mPhoneServiceInterface.makeConference(parentCall, childCall);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "parentCall or childCall value is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_MC_PARENT_OR_CHILD_CALL);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to set mute status an active call
     *  @param status : Status true or false
     */
    @Override
    public void setMuteStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Mute status : " + status);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SET_CALL_MUTE_STATUS, mMuteStatus,
                "Mute status : " + status);
        mPhoneServiceInterface.setMuteStatus(status);
        TraceLog.exitLog();
    }

    /**
     *  @brief Overridden function used to get the mute status of active call
     *  @return boolean : Status true or false
     */
    @Override
    public boolean getMuteStatus() {
        TraceLog.entryLog();
        if (mMuteStatus != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mMuteStatus " + mMuteStatus);
            mLogUtility.info(PhoneHmiLogIds.PHONE_GET_CALL_MUTE_STATUS, mMuteStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mMuteStatus is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_GMS_MMUTE_STATUS);
            mMuteStatus = mPhoneServiceInterface.getMuteStatus();

        }
        TraceLog.exitLog();
        return mMuteStatus;
    }

    /**
     *  @brief Overridden function used to get the audio state of active call
     *  @param deviceId : Contains the bluetooth device address
     *  @return int : Status TRANSFER_SPEAKER or TRANSFER_PHONE
     */
    @Override
    public int getAudioState(String deviceId) {
        TraceLog.entryLog();
        Integer mAudioState;
        if (mAudioStateMap.get(deviceId) == null) {
            mAudioState = mDeviceServiceInterface.getAudioState(deviceId);
        } else {
            mAudioState = mAudioStateMap.get(deviceId);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Audio state : " + mAudioState);
        mLogUtility.info(PhoneHmiLogIds.PHONE_GET_CALL_AUDIO_STATE, mAudioState);
        TraceLog.exitLog();
        return mAudioState;
    }

    /**
     *  @brief Overridden function used to update the audio state of active call
     *  @param deviceId : Contains the bluetooth device address
     *  @param state : Contains the audio state
     */
    @Override
    public void updateAudioState(String deviceId, int state) {
        TraceLog.entryLog();
        mAudioStateMap.put(deviceId, state);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Audio state : " + state);
        mLogUtility.info(PhoneHmiLogIds.PHONE_UPDATE_CALL_AUDIO_STATE, state);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to disconnect the speaker audio and transfer audio to phone.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    @Override
    public boolean disconnectAudio(String deviceId) {
        TraceLog.entryLog();
        boolean disconnectAudioStatus = mDeviceServiceInterface.disconnectAudio(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DisconnectAudio status : "
                + disconnectAudioStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_DISCONNECT_AUDIO_STATUS, disconnectAudioStatus);
        TraceLog.exitLog();
        return disconnectAudioStatus;
    }

    /**
     * @brief Overridden function used to disconnect the phone audio and transfer audio to device.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    @Override
    public boolean connectAudio(String deviceId) {
        TraceLog.entryLog();
        boolean connectAudioStatus = mDeviceServiceInterface.connectAudio(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectAudio status : "
                + connectAudioStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_CONNECT_AUDIO_STATUS, connectAudioStatus,
                "connectAudio status : " + connectAudioStatus);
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
        mPhoneServiceInterface.playDtmfTone(callData, digit);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    @Override
    public void rebindSuccessPhoneService() {
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "rebindSuccessPhoneService: ");
        reInitValues();
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    private synchronized void reInitValues() {
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "reInitValues: ");
        mLogUtility.warn(PhoneHmiLogIds.CDM_REINITVLAUE_ENTRY);
        sEndCallDialCurrentCallData = null;
        mIsCallScreenVisible = false;
        mIsCallEndStatus = false;
        mCallDataList = null;
        mMuteStatus = null;
        mCallDuration = null;
        mVisibleCallData = null;
        mIsEndCallTimerRunning = false;
        mAudioStateMap.clear();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to store the incoming call ids for future reference
     * @param callDataList : List of call data
     */
    private void updateIncomingCallsInfo(List<CallData> callDataList) {
        TraceLog.entryLog();
        // Add incoming call ids.
        if (callDataList != null) {
            for (CallData callData : callDataList) {
                if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    mIncomingCallSet.add(callData.getCallId());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "IncomingCall Added" + callData.getCallId());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_UPDATE_INCOMING_CALL,
                            callData.getCallId());

                } else if (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                    // Remove if the call is taken by the user.
                    mIncomingCallSet.remove(callData.getCallId());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "IncomingCall list entry removed when accepted");
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_UPDATE_INCOMING_CALL_NOT_IN_LIST);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_CDM_UPDATE_INCOMING_CALL_NOT_IN_ANY_LIST);
                }
            }

            // Remove non-existing ids.
            Iterator<Integer> iterator = mIncomingCallSet.iterator();
            while (iterator.hasNext()) {
                Integer id = iterator.next();
                boolean isExist = false;
                for (CallData callData : callDataList) {
                    if (callData.getCallId() == id) {
                        isExist = true;
                        break;
                    }
                }
                if (!isExist) {
                    iterator.remove();
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIncomingCallSet: " + mIncomingCallSet.size());
            mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_UPDATE_INCOMING_CALL_SET_SIZE, mIncomingCallSet.size());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CallDataList is null");
            mLogUtility.warn(PhoneHmiLogIds.PHONE_CDM_UPDATE_INCOMING_CALL_CALLDATALIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     * @param allCallsList : List of call data
     */
    @Override
    public void callStatusChanged(List<CallData> allCallsList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "allCallsList  : " + allCallsList);
        List<CallData> filteredCallList = getFilteredCallList(allCallsList);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "filteredCallList  : " + filteredCallList);

        // Store incoming call ids.
        updateIncomingCallsInfo(allCallsList);

        List<CallData> incomingCallFragmentCallList
                = getFilteredCallListForIncomingFragment(allCallsList);
        //to check the termination status and initiate new call for End call and dial popup
        if (mSelectedPhoneNumber != null && mSelectedDeviceId != null
                && !mSelectedPhoneNumber.isEmpty() && !mSelectedDeviceId.isEmpty()) {
            endCallandDial(allCallsList);
        } else {
            mCallIdsToTerminate.clear();
        }
        CallData incomingCallData;
        if (mPhoneServiceInterface != null) {
            if (incomingCallFragmentCallList != null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "callDetailsModel_callStatusChanged()_callDataList.size() : "
                                + incomingCallFragmentCallList.size());
                mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_CALL_LIST_SIZE,
                        incomingCallFragmentCallList.size());
            }
            incomingCallData = mIncomingCallModel
                    .incomingCallStatusCheck(incomingCallFragmentCallList);
            if ((incomingCallData != null) && !(mIncomingCallModel.getActiveStatus())) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "incomingCallData " + incomingCallData);
                mIncomingCallModel.setIncomingCallData(incomingCallData);
                incomingCallTransferInMultiphone(allCallsList);
            } else {
                if ((mIncomingCallModel.getActiveStatus())
                        && (incomingCallFragmentCallList != null)) {
                    if (incomingCallFragmentCallList.isEmpty()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "closeIncomingCallPopup when call size is empty!");
                        mLogUtility.info(PhoneHmiLogIds.PHONE_CLOSE_INCOMING_CALL_POPUP);
                        mIncomingCallModel.closeIncomingCallPopup();
                    }
                    for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < incomingCallFragmentCallList
                            .size(); i++) {
                        CallData callData = incomingCallFragmentCallList.get(i);
                        if (callData != null) {
                            mIncomingCallModel.incomingCallTransferCheck(callData);
                            CallData modelIncomingCallData = mIncomingCallModel.getIncomingCallData();
                            if (modelIncomingCallData != null
                                    && modelIncomingCallData.getCallId() == callData.getCallId()
                                    && callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "closeIncomingCall");
                                mLogUtility.info(PhoneHmiLogIds.PHONE_CLOSE_INCOMING_CALL);
                                mIncomingCallModel.closeIncomingCall(callData);
                                // Fix for JIRA Issue CACDF-3423 - Start
                                if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                                    boolean muteStatus = getMuteStatus();
                                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                            "muteStatus: " + muteStatus);
                                    mLogUtility.info(PhoneHmiLogIds.PHONE_INCOMING_STATUS_CHANGE_MUTE_STATUS,
                                            muteStatus);
                                    if (muteStatus) {
                                        setMuteStatus(false);
                                    } else {
                                        // Do nothing
                                    }
                                } else {
                                    // Do nothing
                                }
                                // Fix for JIRA Issue CACDF-3423 - End
                            }
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "incomingCallModel== " + mIncomingCallModel
                                    + " CallDataList== " + incomingCallFragmentCallList);
                    mLogUtility.warn(PhoneHmiLogIds
                            .CDM_CSC_MINCOMING_CALL_MDL_INCOMING_CALL_FRGMNT_CALL_LIST);
                    if (allCallsList != null
                            && mIncomingCallModel.getTransferStatus()) {
                        for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < allCallsList
                                .size(); i++) {
                            CallData callData = allCallsList.get(i);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "allCallsList index as i" + i
                                            + "value=" + allCallsList.get(i));
                            if (callData != null) {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "mIncomingCallModel.incomingCallTransferCheck(callData)");
                                mIncomingCallModel.incomingCallTransferCheck(callData);
                            }
                        }
                    }
                }

                switchToCallTab(filteredCallList);
            }
        }

        if (filteredCallList != null && mCallStatusChangeListener != null) {
            mCallStatusChangeListener.callStatusChanged(filteredCallList);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "filteredCallList or mCallStatusChangeListener value is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_CSC_FLTRD_CALL_LIST_OR_MCALL_STATUS_CHNG_LSTNR);
        }

        closeIncomingCallPopup(allCallsList);
        clearIncomingCallData(allCallsList);
        closeEndCallAndDialPopup(allCallsList);
        isEnableShortcutCall(allCallsList);
        //Inform the PhoneShortcutManager about call status change for toggle
        //all shortcuts and update to platform
        PhoneShortcutManager.getInstance().onCallStatusChanged(allCallsList);
        TraceLog.exitLog();
    }

    /**
     * @brief method used for checking call termination and starting new call
     * @param callDataList : contains list of call data
     */
    private void endCallandDial(List<CallData> callDataList) {
        if (callDataList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "EndCallAndDial callDataList : "
                    + callDataList.toString());
            mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLDATALIST,
                    callDataList.toString());
            mCallIdStatusMap.clear();
            for (CallData callData : callDataList) {
                mCallIdStatusMap.put(callData.getCallId(), callData.getCallStatus());
            }
            List<Integer> callIdList = mCallIdsToTerminate
                    .subList(PhoneHmiConstants.DEFAULT_DEVICE_INDEX, mCallIdsToTerminate.size());

            Iterator<Integer> callIdIterator = callIdList.iterator();
            while (callIdIterator.hasNext()) {
                Integer callId = callIdIterator.next();
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callId : " + callId);
                mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLID,
                        callId);
                if (mCallIdStatusMap.get(callId) != null) {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallIdStatusMap : "
                            + mCallIdStatusMap.get(callId));
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLIDSTATUSMAP_CALLID,
                            mCallIdStatusMap.get(callId));
                }

                if (mCallIdStatusMap.get(callId) == null
                        || mCallIdStatusMap.get(callId) == CallData.CALL_STATE_TERMINATED) {
                    callIdIterator.remove();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "mCallIdLinkedList values" + mCallIdLinkedList.toString());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLIDLINKED_LIST_VALUES,
                            mCallIdLinkedList.toString());
                    mCallIdLinkedList.removeFirst();
                }
            }
            if (mCallIdsToTerminate == null || mCallIdsToTerminate.isEmpty()) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "EndCallAndDial CallIdsToTerminate");
                mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLIDSTOTERMINATE);
                if (mCallIdLinkedList != null && !mCallIdLinkedList.isEmpty()) {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "mCallIdLinkedList is not empty");
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLIDLINKLISTNOTEMPTY);
                    Iterator<CallData> iterator = mCallIdLinkedList.iterator();
                    while (iterator.hasNext()) {
                        CallData callData = iterator.next();
                        if (callData != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "Calldata to terminate" + callData.toString());
                            mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLDATA_TO_TERMINATE,
                                    callData.toString());
                            PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                            .PHONE_CDM_END_CALL_AND_DIAL_CALLDATA_TO_TERMINATE,
                                    callData.callDataValues(), Log.INFO);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                                    + callData.callDataValues());
                            mCallIdsToTerminate.add(callData.getCallId());
                            terminateCall(callData);
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "CALLDATA null");
                            mLogUtility.warn(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLDAT_NULL);
                        }
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "mCallIdLinkedList :" + mCallIdLinkedList.toString());
                        mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_CALLID_LINKEDLIST,
                                mCallIdLinkedList.toString());
                        break;
                    }
                }
                if (mCallIdLinkedList == null || mCallIdLinkedList.isEmpty()) {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "StartNewCAll");
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_START_NEW_CALL);
                    startNewCall();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "mCallIdLinkedList is not null");
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_CDM_END_CALL_AND_DIAL_CALLIDLINKEDLIST_NOT_NULL);
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallIdsToTerminate is null");
                mLogUtility.warn(PhoneHmiLogIds.CDM_ECAD_MCALL_IDS_TO_TERMINATE_NULL);
            }


        } else {
            mLogUtility.warn(PhoneHmiLogIds.CDM_ECAD_CALLDATA_LIST_NULL);
        }
    }



    /**
     * @brief method used for close incoming call popup
     * @param allCallsList : contains list of call data
     */
    private void closeIncomingCallPopup(List<CallData> allCallsList) {
        TraceLog.entryLog();
        CallData incomingCallData = mIncomingCallModel.getIncomingCallData();
        List<Integer> callIdList = new ArrayList<>();
        boolean incomingPopupVisible = false;
        for (CallData callData : allCallsList) {
            if (callData != null) {
                callIdList.add(callData.getCallId());
                if (incomingCallData != null) {
                    if (incomingCallData.getCallId() == callData.getCallId()
                            && callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                        incomingPopupVisible = true;
                    }
                }
            }
        }
        if (incomingPopupVisible || (incomingCallData != null
                && !(callIdList.contains(incomingCallData.getCallId())))) {
            mIncomingCallModel.closeIncomingCallPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used for enabling shortcut
     * @param allCallsList : contains list all call list
     *
     */
    private void isEnableShortcutCall(List<CallData> allCallsList) {
        TraceLog.entryLog();
        String deviceId = PhoneHmiConstants.STRING_EMPTY;
        boolean isIncoming = false;
        if (allCallsList != null && !allCallsList.isEmpty()) {
            for (CallData callData : allCallsList) {
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callDetailsModel_isEnableShortcutcall_callData :" + callData.toString());
                    if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                        isIncoming = true;
                        break;
                    } else if (callData.getCallStatus() == CallData.CALL_STATE_DIALING
                            || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        //Device id to enable or disable short cut calls
                        deviceId = callData.getDeviceId();
                        break;
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Calldata status wrong");
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "CallDetailsModel_isEnableShortcutCall()_callData is null");
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "allCallsList is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_IESC_ALL_CALL_LIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId :"
                + deviceId + "isIncoming :" + isIncoming);
        PhoneBaseModel.getInstance().isShortcutEnable(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief method used to check call exist on pu0047
     * @param callDataList : contains list of call data
     * @return boolean: boolean to return if call exists or not
     */
    private boolean isCheckCallExistOnPU0047(List<CallData> callDataList) {
        TraceLog.entryLog();
        boolean isCheckCallExist = false;
        for (CallData callData : callDataList) {
            if (callData != null && callData.getDeviceId() != null
                    && callData.getDeviceId().equals(sDeviceIdPU0047)
                    && callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                isCheckCallExist = true;
                break;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCheckCallExist :" + isCheckCallExist);
        mLogUtility.info(PhoneHmiLogIds.PH_CALL_DETAILS_MODEL_IS_CALL_EXISTS_ON_PU0047, isCheckCallExist);
        TraceLog.exitLog();
        return isCheckCallExist;
    }

    /**
     * @brief method used for close End call and dial Popup
     * @param callDataList : contains list of call data
     */
    private void closeEndCallAndDialPopup(List<CallData> callDataList) {
        TraceLog.entryLog();
        int callCount = getCallCount(callDataList);
        if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE
                && sEndCallDialCurrentCallData != null) {
            if (callDataList != null && !callDataList.isEmpty()) {
                for (CallData callData : callDataList) {
                    if (callData != null && sEndCallDialCurrentCallData != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "callData :" + callData.toString());
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "sEndCallDialCurrentCallId :"
                                        + sEndCallDialCurrentCallData.toString());
                        if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                                && (callData.getCallId() == sEndCallDialCurrentCallData.getCallId()
                                || callData.getDeviceId().equals(sEndCallDialCurrentCallData.getDeviceId()))
                                && mCallStatusChangeListener != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "close endcall");
                            mCallStatusChangeListener.closeEndCallAndDialPopup();
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "sEndCallDialCurrentCallData call id not equals to callid");
                            mLogUtility.warn(PhoneHmiLogIds.ENDCALLDIAL_CURRENT_CALLID_NOT_EQUAL_TO_CALLID);
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CLOSE_ENDCALLDIAL_CALLDATA_IS_NULL);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CLOSE_ENDCALLDIAL_CALLDATALIST_IS_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sEndCallDialCurrentCallData is null");
            mLogUtility.warn(PhoneHmiLogIds.CLOSE_ENDCALLDIAL_ENDCALL_DIALCURRENTCALLDATA_CALLDATA_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets the visibility status of end call and dial popup
     * @param isShowing : Visibility status
     */
    @Override
    public void setEndCallPopupIsShowing(boolean isShowing) {
        mEndCallPopupVisible = isShowing;
    }

    /**
     * @brief Sets the visibility status of end call and dial popup
     * @return  boolean : Visibility status
     */
    @Override
    public boolean getEndCallPopupIsShowing() {
        return mEndCallPopupVisible;
    }

    /**
     * @brief Close End and Dial popup
     */
    @Override
    public void dismissEndAndDialPopup() {
        if (mCallStatusChangeListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "close endcall");
            mCallStatusChangeListener.dismissEndCallAndDialPopup();
        }
    }

    /**
     * @brief method for switch to call tab
     * @param callDataList : contains list of call data
     */
    @Override
    public void switchToCallTab(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            int callCount = getCallCount(callDataList);
            if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CALL_COUNT_SINGLE callCount : " + callCount);
                mLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_MODEL_CALL_COUNT_SINGLE, callCount);
                PhoneBaseModel.getInstance().switchToCallTab(callDataList);
                //Set boolean value to true when starting the timer of call end screen
                mIsEndCallTimerRunning = true;
                startCallTerminateTimer(callDataList);
            } else if (callCount >= PhoneHmiConstants.CALL_COUNT_MULTI) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CALL_COUNT_MULTI callCount : " + callCount);
                mLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_MODEL_CALL_COUNT_MULTI, callCount);
                PhoneBaseModel.getInstance().switchToCallTab(callDataList);
                startMultiCallTerminateTimer(callDataList);
            } else if (callCount == PhoneHmiConstants.CALL_COUNT_EMPTY && !mIsEndCallTimerRunning) {
                // Fix for CACDF-8017 - Endless call screen
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CALL_COUNT_EMPTY callCount : " + callCount);
                mLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_MODEL_CALL_COUNT_EMPTY, callCount);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resetPhoneTab called in switchtocalltab");
                PhoneBaseModel.getInstance().resetPhoneTab();
            } else {
                //Do nothing
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount : " + callCount);
                mLogUtility.info(PhoneHmiLogIds.CALL_DETAILS_MODEL_CALL_COUNT, callCount);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CDM_STCT_CALLDATA_LIST);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting callData of currently visible active call
     * @return mVisibleCallData : CallData of currently visible active call
     */
    @Override
    public CallData getVisibleCallData() {
        return mVisibleCallData;
    }

    /**
     * @brief Method used for setting callData of currently visible active call
     * @param callData : CallData of currently visible active call
     */
    @Override
    public void setVisibleCallData(CallData callData) {
        mVisibleCallData = callData;
    }

    /**
     * @brief Method used for getting the timer status of call end screen
     * @return boolean : Timer status of call end screen
     */
    @Override
    public boolean getTimerRunningStatus() {
        return mIsEndCallTimerRunning;
    }

    /**
     * @brief Method used for getting the timer status of call screen
     * @return boolean : Timer status of call screen
     */
    @Override
    public boolean getEndTimerRunningStatus() {
        return mIsTimerRunning;
    }

    /**
     * @brief Method used for Incoming Call Fragment for disconnecting calls in the other device
     * @param deviceIdOfIncomingCall : DeviceId Of the IncomingCall
     * @return List&lt;CallData&gt; : call list to terminate for disconnecting calls
     *         in the other device
     */
    @Override
    public List<CallData> getCallsToTerminateForIncomingFragment(String deviceIdOfIncomingCall) {
        TraceLog.entryLog();
        List<CallData> callListToTerminate = new ArrayList<>();
        List<CallData> allCallList = mCallDataList;
        if (allCallList != null) {
            for (CallData callData : allCallList) {
                if (callData != null) {
                    if (callData.getDeviceId() != null) {
                        if (!callData.getDeviceId().equals(deviceIdOfIncomingCall)
                                && (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED)) {

                            callListToTerminate.add(callData);
                        }
                    } else {

                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Calldata deviceid is null");
                        mLogUtility.warn(PhoneHmiLogIds.CDM_GCTTFIF_CALLDATA_GET_DVCID_NULL);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "CallDetailsModel_getCallsToTerminateForIncomimgFragment()_callData is null");
                    mLogUtility.warn(PhoneHmiLogIds.CDM_GCTTFIF_CALLDATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList value is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_GCTTFIF_ALL_CALL_LIST_NULL);
        }
        TraceLog.exitLog();
        return callListToTerminate;
    }

    /**
     * @brief Function used for checking call available on two phones.
     * @param callList : Contains the call detail list
     * @return boolean : Returns true if call available from two phones,
     *         otherwise false.
     */
    @Override
    public boolean isCallAvailableOnTwoPhones(List<CallData> callList) {
        TraceLog.entryLog();
        String callDeviceId = PhoneHmiConstants.STRING_EMPTY;
        boolean callAvailableOnTwoPhones = false;
        if (callList != null) {
            for (CallData callData : callList) {
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callDetailsModel_isCallAvailableOnTwoPhones()_callData :"
                                    + callData.toString());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_DETAILS, callData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_CALL_DETAILS,
                            callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                            + callData.callDataValues());
                    if (callDeviceId.equals(PhoneHmiConstants.STRING_EMPTY)) {
                        callDeviceId = callData.getDeviceId();
                    }
                    if (callData.getDeviceId() != null
                            && !callData.getDeviceId().equals(callDeviceId)) {
                        callAvailableOnTwoPhones = true;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "IisCallAvailableOnTwoPhones." + callAvailableOnTwoPhones);
                        break;
                    }
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallAvailableOnTwoPhones : "
                    + callAvailableOnTwoPhones);
            mLogUtility.info(PhoneHmiLogIds.PHONE_CALL_AVAILABLE_ON_TWO_PHONES, callAvailableOnTwoPhones);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "IisCallAvailableOnTwoPhones." + callAvailableOnTwoPhones);
        TraceLog.exitLog();
        return callAvailableOnTwoPhones;
    }


    /**
     * @brief Method used for checking whether the contact is already
     *        marked favorite for the device.
     * @param groupPosition : Position of contact.
     * @param childPosition : Position of the contact Number.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite
     *                   for the given device else False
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
        return mPhoneServiceInterface.addFavoriteContact(favoriteContactData);
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    @Override
    public void removeFavoriteContact(FavoriteContactData favoriteContactData) {
        mPhoneServiceInterface.removeFavoriteContact(favoriteContactData);

    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        if (deviceId != null && mAudioStateMap != null) {
            mAudioStateMap.remove(deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceId);
            mLogUtility.info(PhoneHmiLogIds.PH_CDM_DEVICE_DELETED, deviceId);
        }

    }

    /**
     * @brief Method for terminating car play call.
     * @param touchEvent : touch event.
     */
    @Override
    public void terminateCarPlayCall(int touchEvent) {
        mPhoneServiceInterface.terminateCarPlayCall(touchEvent);

    }

    /**
     * @brief Method for mic mute car play call.
     * @param touchEvent : touch event.
     */
    @Override
    public void muteCarPlayCall(int touchEvent) {
        mPhoneServiceInterface.muteCarPlayCall(touchEvent);
    }

    /**
     * @brief Method to unhold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    @Override
    public void unHoldCarPlayCall(CallData mCallData, int touchEvent) {
        mPhoneServiceInterface.unHoldCarPlayCall(mCallData, touchEvent);

    }

    /**
     * @brief Method to hold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    @Override
    public void holdCarPlayCall(CallData mCallData, int touchEvent) {
        mPhoneServiceInterface.holdCarPlayCall(mCallData, touchEvent);

    }

    /**
     * @brief Method used for checking whether the incoming call is available or not
     * @return boolean : TRUE if inComing call available, FALSE otherwise
     */
    @Override
    public boolean isIncomingCallAvailable() {
        boolean isIncomingCallAvailable = false;
        List<CallData> callDataList = getCurrentCalls();
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData : " + callData);
                if (callData != null) {
                    mLogUtility.info(PhoneHmiLogIds.CDM_IS_INCOMING_CALL_CALLDATA_LIST,
                            callData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.CDM_IS_INCOMING_CALL_CALLDATA_LIST,
                            callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                            + callData.callDataValues());
                    mLogUtility.info(PhoneHmiLogIds.CDM_IS_INCOMING_CALL_CALLDATA_LIST_CALL_STATUS,
                            callData.getCallStatus());
                    if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                        isIncomingCallAvailable = true;
                        break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is null ");
                    mLogUtility.warn(PhoneHmiLogIds.CDM_IICA_CALLDATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList is null or empty");
            mLogUtility.warn(PhoneHmiLogIds.CDM_IICA_CALLDATA_LIST_NULL_OR_EMPTY);
        }
        mLogUtility.info(PhoneHmiLogIds.CDM_IS_INCOMING_CALL_AVAILABLE, isIncomingCallAvailable);
        return isIncomingCallAvailable;
    }

    /**
     * @breif Method to notify call screen status to service
     * @param screenTransitionStatus : Call status for carlife
     */
    @Override
    public void checkAndNotifyCallScreenShowStatusToService(boolean
                                                                    screenTransitionStatus) {
        mDeviceServiceInterface.checkAndNotifyCallScreenShowStatusToService(screenTransitionStatus);
    }

    /**
     * @brief Function used for checking dialing call when call available on two phones.
     * @param callList : Contains the call detail list
     * @return String : Returns deviceId of dialing call
     */
    private String getDeviceIdOfDialingCall(List<CallData> callList) {
        TraceLog.entryLog();
        String callDeviceId = null;
        if (callList != null) {
            for (CallData callData : callList) {
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callDetailsModel_getDeviceIdOfDialingcall()_callData :" + callData.toString());
                    mLogUtility.info(PhoneHmiLogIds.PHONE_DIALLING_CALL_DETAILS, callData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_DIALLING_CALL_DETAILS,
                            callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                            + callData.callDataValues());
                    if (callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        callDeviceId = callData.getDeviceId();
                        break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "CallDetailsModel_getDeviceIdOfDialingCall()_callData is null");
                    mLogUtility.warn(PhoneHmiLogIds.CDM_GDIODC_CALLDATA_NULL);
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDeviceId : " + callDeviceId);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CDM_GDIODC_CALL_LIST);
        }
        TraceLog.exitLog();
        return callDeviceId;
    }


    /**
     * @brief Method used for get call list for single call and multicall fragment
     * @param callList : Contains active call list
     * @return callDataList : Contains filtered call list
     */
    private List<CallData> getFilteredCallList(List<CallData> callList) {
        TraceLog.entryLog();
        List<CallData> filteredCallDataList = new ArrayList<>();
        CallData incomingCallData = mIncomingCallModel.getIncomingCallData();
        if (callList != null) {
            boolean isCallOnTwoPhones = isCallAvailableOnTwoPhones(callList);
            if (isCallOnTwoPhones) {
                String dialingDeviceId = getDeviceIdOfDialingCall(callList);
                if (dialingDeviceId != null) {
                    for (CallData callData : callList) {
                        if (callData != null) {
                            if (callData.getDeviceId() != null) {
                                if (callData.getDeviceId().equals(dialingDeviceId)) {
                                    if (incomingCallData != null
                                            && incomingCallData.getCallId() == callData.getCallId()
                                            && callData.getCallStatus()
                                            == CallData.CALL_STATE_TERMINATED) {
                                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                                "callData not added to list - 1");
                                    } else {
                                        filteredCallDataList.add(callData);
                                    }
                                }
                            } else {
                                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                        "callData.getDeviceId() is null");
                                mLogUtility.warn(PhoneHmiLogIds.CDM_GFCL_CALLDATA_GET_DVCID_NULL);
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "CallDetailsModel_getFilteredCallList()_callData is null");
                            mLogUtility.warn(PhoneHmiLogIds.CDM_GFCL_CALLDATA_NULL);
                        }
                    }
                } else {
                    for (CallData callData : callList) {
                        if (callData != null) {
                            if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                    || callData.getCallStatus() == CallData.CALL_STATE_HOLD
                                    || callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                                if (incomingCallData != null
                                        && incomingCallData.getCallId() == callData.getCallId()
                                        && callData.getCallStatus()
                                        == CallData.CALL_STATE_TERMINATED) {
                                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                            "callData not added to list - 2");
                                } else {
                                    filteredCallDataList.add(callData);
                                }
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "CallDetailsModel_getFilteredCallList()_callData is null");
                            mLogUtility.warn(PhoneHmiLogIds.CDM_GFCL_CALL_DATA_NULL);
                        }
                    }
                }
            } else {
                for (CallData callData : callList) {
                    if (callData != null) {
                        if (incomingCallData != null
                                && incomingCallData.getCallId() == callData.getCallId()
                                && callData.getCallStatus()
                                == CallData.CALL_STATE_TERMINATED) {
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                    "callData not added to list - 3");
                        } else {
                            filteredCallDataList.add(callData);
                        }
                    }

                }
            }
            // Remove terminated incoming call from the filtered list.
            filteredCallDataList.removeIf(callData -> mIncomingCallSet.contains(callData.getCallId())
                    && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "filteredCallDataList: " + filteredCallDataList.toString());
        mLogUtility.info(PhoneHmiLogIds.PHONE_CDM_FILTERED_CALL_LIST,
                filteredCallDataList.toString());
        TraceLog.exitLog();
        return filteredCallDataList;
    }

    /**
     * @brief Method used for get call list for incoming call fragment
     * @param callList : Contains active call list
     * @return List&lt;CallData&gt; : Filtered call list for incoming call
     */
    private List<CallData> getFilteredCallListForIncomingFragment(List<CallData> callList) {
        TraceLog.entryLog();
        List<CallData> callListForIncomingCall = new ArrayList<>(callList);
        if (!callListForIncomingCall.isEmpty()) {
            boolean isCallOnTwoPhones = isCallAvailableOnTwoPhones(callListForIncomingCall);
            mIncomingCallModel.setIsCallOnTwoPhones(isCallOnTwoPhones);
        }
        TraceLog.exitLog();
        return callListForIncomingCall;
    }

    /**
     * @brief Method used for transfer incoming call when call available on both phones
     * @param callList : Contains active call list
     */
    private void incomingCallTransferInMultiphone(List<CallData> callList) {
        TraceLog.entryLog();
        if (!callList.isEmpty()) {
            boolean isCallOnTwoPhones = isCallAvailableOnTwoPhones(callList);
            if (isCallOnTwoPhones) {
                for (CallData callData : callList) {
                    if (callData != null) {
                        mIncomingCallModel.incomingCallTransferCheck(callData);
                    }
                }
            } else {
                mLogUtility.info(PhoneHmiLogIds.CDM_CALL_NOT_AVAILABLE_ON_TWO_PHONES);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "call not available on two device");
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used for validating the Incoming Call
     * @param allCallsList : Contains active call listl
     */
    private void clearIncomingCallData(List<CallData> allCallsList) {
        TraceLog.entryLog();
        CallData incomingCallData = mIncomingCallModel.getIncomingCallData();
        boolean incomingCallPresent = false;
        if (incomingCallData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "set incoming calldata" + incomingCallData.toString());
            for (CallData callData : allCallsList) {
                if (callData.getCallId() == incomingCallData.getCallId()) {
                    if (callData.getCallStatus() != CallData.CALL_STATE_INCOMING
                            && callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                        mIncomingCallModel.setIncomingCallData(null);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setIncomingCallData null");
                        mLogUtility.info(PhoneHmiLogIds.PHONE_SET_INCOMING_CALL_DATA_NULL);
                    } else {
                        incomingCallPresent = true;
                    }
                }
            }
            if (!incomingCallPresent) {
                mIncomingCallModel.setIncomingCallData(null);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setIncomingCallData null");
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "incoming call is present");
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start the timer for call terminate
     * @param callDataList : Contains active call list
     */
    private void startCallTerminateTimer(List<CallData> callDataList) {
        TraceLog.entryLog();
        CallData callData;

        if (callDataList != null) {
            int callListSize = callDataList.size();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callListSize :" + callListSize);
            for (int i = PhoneHmiConstants.DEFAULT_ZERO; i < callListSize; i++) {
                callData = callDataList.get(i);
                if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                        && getVisibleCallData() != null && getVisibleCallData().getCallId() == callData.getCallId()) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallStatus() :" + callData.getCallStatus());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Single call termination start");
                    mLogUtility.info(PhoneHmiLogIds.PHONE_SINGLE_CALL_TERMINATION_START);
                    startCallTimer();
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "callDetailsModel_startCallTerminateTimer()_callDataList is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start the timer for empty call
     */
    public void startEmptyCallTimer() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mIsTimerRunning = " + mIsTimerRunning + ", mIsEndCallTimerRunning = " + mIsEndCallTimerRunning);
        mLogUtility.info(PhoneHmiLogIds.CDM_SECT_TIMER, mIsTimerRunning);
        mLogUtility.info(PhoneHmiLogIds.CDM_SECT_ENDCALL_TIMER, mIsEndCallTimerRunning);
        if (!mIsTimerRunning && mIsEndCallTimerRunning) {
            startCallTimer();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "callDetailsModel_startEmptyCallTimer()_startCallTimer() not invoked");
            mLogUtility.info(PhoneHmiLogIds.CDM_SECT_SCT_NOT_INVOKED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start the timer for call
     */
    private void startCallTimer() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CDM_SCT_INVOKED);
        mIsTimerRunning = true;
        if (mCallTerminateTimeHandler != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mCallTerminateTimeHandler not null");
            mCallTerminateTimeHandler.removeCallbacks(mRunnable);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mCallTerminateTimeHandler instance");
            mCallTerminateTimeHandler = new Handler();
        }
        mRunnable = new SingleCallTerminateDuration();
        mCallTerminateTimeHandler.postDelayed(mRunnable, PhoneHmiConstants.CALL_TERMINATION_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start the timer for multi call terminate
     * @param callDataList : Contains active call list
     */
    private void startMultiCallTerminateTimer(List<CallData> callDataList) {
        TraceLog.entryLog();
        CallData callData;

        if (callDataList != null) {
            int callListSize = callDataList.size();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callListSize :" + callListSize);
            for (int i = 0; i < callListSize; i++) {
                callData = callDataList.get(i);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callData.getCallStatus() :" + callData.getCallStatus());
                if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Multi call termination start");
                    mLogUtility.info(PhoneHmiLogIds.PHONE_MULTI_CALL_TERMINATION_START);

                    if (mCallTerminateTimeHandler != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "mCallTerminateTimeHandler not null");
                        mCallTerminateTimeHandler.removeCallbacks(mRunnable);
                        mRunnable = new MultiCallTerminateDuration();
                        mCallTerminateTimeHandler.postDelayed(mRunnable,
                                PhoneHmiConstants.CALL_TERMINATION_TIMEOUT);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "mCallTerminateTimeHandler instance");
                        mCallTerminateTimeHandler = new Handler();
                        mRunnable = new MultiCallTerminateDuration();
                        mCallTerminateTimeHandler.postDelayed(mRunnable,
                                PhoneHmiConstants.CALL_TERMINATION_TIMEOUT);
                    }
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "callDetailsModel_startMultiCallTerminateTimer()_callDataList is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the call count based on the call data list.
     * @param callDataList : Contains the call detail list
     * @return int : Return the call count details
     */
    private int getCallCount(List<CallData> callDataList) {
        TraceLog.entryLog();
        CallData callData;
        int callCount = 0;

        if (callDataList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callDataList.size() :" + callDataList.size());
            for (int i = 0; i < callDataList.size(); i++) {
                callData = callDataList.get(i);
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallStatus() " + callData.getCallStatus());
                    if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                            || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        callCount++;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "CallDetailsModel_getCallCount()_callData is null");
                    mLogUtility.warn(PhoneHmiLogIds.CDM_GCCNT_CALLDATA_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null");
            mLogUtility.warn(PhoneHmiLogIds.CDM_GCCNT_CALLDATA_LIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount " + callCount);
        TraceLog.exitLog();
        return callCount;
    }

    /**
     * @brief Class implements the Runnable interface for single call termination
     */
    private class SingleCallTerminateDuration implements Runnable {
        /**
         * @brief Over ride method to execute call termination task on time delay
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after single call termination timeout");
            //Set boolean value to false when ending the timer of call end screen
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mIsTimerRunning = " + mIsTimerRunning + ", mIsEndCallTimerRunning = " + mIsEndCallTimerRunning);
            mIsEndCallTimerRunning = false;
            mIsTimerRunning = false;
            mLogUtility.info(PhoneHmiLogIds.PHONE_AFTER_SINGLE_CALL_TERMINATION_TIMEOUT);
            removeCallTab();
        }

        /**
         * @brief Function used to check the call count and reset the device tab.
         *
         */
        private void removeCallTab() {
            TraceLog.entryLog();
            List<CallData> callDataList = mPhoneServiceInterface.getCurrentCalls();
            int callCount = getCallCount(callDataList);
            if (callCount == PhoneHmiConstants.CALL_COUNT_EMPTY) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resetPhoneTab called in removeCallTab");
                mLogUtility.info(PhoneHmiLogIds.CDM_RCT_RESET_PHONE_TAB_INVOKED);
                PhoneBaseModel.getInstance().resetPhoneTab();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "removeCallTab call count: "
                        + callCount);
                mLogUtility.info(PhoneHmiLogIds.CDM_RCT_CALL_COUNT, callCount);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Class implements the Runnable interface for Multi call termination
     */
    private class MultiCallTerminateDuration implements Runnable {
        /**
         * @brief Over ride method to execute call termination task on time delay
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after multi call termination timeout");
            mLogUtility.info(PhoneHmiLogIds.PHONE_AFTER_MULTI_CALL_TERMINATION_TIMEOUT);
            removeMultiCallTab();
        }

        /**
         * @brief Function used to check the call count and switch to single call view.
         */
        private void removeMultiCallTab() {
            TraceLog.entryLog();
            List<CallData> callDataList = mPhoneServiceInterface.getCurrentCalls();
            int callCount = getCallCount(callDataList);
            if (callCount == PhoneHmiConstants.CALL_COUNT_EMPTY) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resetPhoneTab called in removeMultiCallTab");
                PhoneBaseModel.getInstance().resetPhoneTab();
            } else if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                mCallStatusChangeListener.removeMultiCallScreen(callDataList);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "call count: "
                        + callCount);
                mLogUtility.info(PhoneHmiLogIds.PHONE_REMOVE_MULTI_CALL_TAB_COUNT, callCount);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to check end call and remove its callbacks.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    private void endCallCheck(String deviceId, int state) {
        TraceLog.entryLog();
        if (mEndCallDuration != null) {
            if (mEndCallDuration.get(deviceId) != null && mEndCallRunnable != null
                    && mEndCallRunnable.get(deviceId) != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "EndCallDuration not null");
                mEndCallDuration.get(deviceId).removeCallbacks(mEndCallRunnable.get(deviceId));
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "EndCallDuration instance");
                mEndCallDuration.put(deviceId, new Handler());
            }
        }
        if (mEndCallRunnable != null && mEndCallDuration != null) {
            mEndCallRunnable.put(deviceId, new EndCallDuration(deviceId, state));
            mEndCallDuration.get(deviceId).postDelayed(mEndCallRunnable.get(deviceId),
                    PhoneHmiConstants.CALL_END_TRANSFER_TIMEOUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class implements the Runnable interface for incoming call transfer.
     */
    private class EndCallDuration implements Runnable {


        /**
         * Variable to device id.
         */
        private String mDeviceId;

        /**
         * Variable to audio transfer status.
         */
        private int mState;

        /**
         * @brief Constructor for the EndCallDuration.
         * @param deviceId :  represents device id.
         * @param state :  represents audio state.
         */
        public EndCallDuration(String deviceId, int state) {
            this.mDeviceId = deviceId;
            this.mState = state;
        }

        /**
         * @brief Over ride method to execute call audio task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            if (mCallStatusChangeListener != null) {
                mCallStatusChangeListener.callAudioTransferStatusChanged(mDeviceId, mState);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Overridden function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details
     */
    @Override
    public List<CallData> getCurrentCallsFromMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneServiceInterface.getCurrentCallsFromMap();
    }
}
