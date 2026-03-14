/**
 * @file        CallStateManager.java
 * @brief       This class is used to implement the call functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import static android.content.Context.TELECOM_SERVICE;

import android.Manifest;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.telecom.Call;
import android.telecom.DisconnectCause;
import android.telecom.GatewayInfo;
import android.telecom.PhoneAccount;
import android.telecom.PhoneAccountHandle;
import android.telecom.TelecomManager;
import android.telecom.VideoProfile;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import android.util.SparseArray;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.CallDbHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneHandlerData;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;



/**
 * @brief This class is used to to implement the call functionality.
 */
public class CallStateManager implements TelInCallService.TelInCallServiceCallback,
        BluetoothHeadsetManager.IVrStatusTransfer, PhoneAudioSignalProcessingManager.IMicMuteStateChangeInterface {

    /**
     * Static variable to keep the call id to distinguish calls in multi call scenarios
     */
    private static int sCallId = 0;

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_DEVICEDATA_NULL = "deviceData is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_READ_PHONE_STATE = "READ_PHONE_STATE permission ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_TERMINATE_CALL_NULL = "terminate call is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_HOLD_CALL_NULL = "hold call is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_UNHOLD_CALL = "unhold call is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_CONFERENCE_NULL = "conference call is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_PHONE_SERVICE_MANAGER_NULL = "mPhoneServiceManager is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_NO_RECEIVER = "No Receivers found";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_PM_NULL = "pm is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_NULL_CONTEXT = "mContext is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_CALL_DATA = "callData :";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_CALL_STATE = "Call state : ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_AUDIO_STATE = "audioState ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_AUDIO_DATAMAP = "mAudioDataMap ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_DEVICEID = "deviceId ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_AUDIO_MAP = "mAudioMap ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_AUDIO_UPDATED_DEVICES = "audioUpdatedDevices ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_SEND_BROADCAST = "sendBroadCastToCloseIncomingCallPopup";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_CALLDATA_NULL = "callData is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_INCOMING_DATA_NULL = "IncomingData is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_AUDIO_HEADUNIT = "isAudioInHeadUnit : ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_INCOMING_CALL_BROADCAST = "sendIncomingCallBroadcast mNotifiedCallList null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_TIMING_BEFORE = "isTimingsBefore : ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_TIMING_AFTER = "isTimingsAfter : ";

    /**
     * Constant value for Traacelog.
     */

    private static final String LOG_CALL_AVAILABLE_BOTHPHONES = "isCallAvailableOnBothPhones : ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_NULL_CALL = "call is null";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_CREATE_DATA_OBJECT = "createCallDataObjectFromCall was not success";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance of CallDbHandler
     */
    private CallDbHandler mCallDbHandler;

    /**
     * HashMap to store the CallData with Telecom Call id
     */
    private final Map<String, CallData> mCallDataMap = new HashMap<>();

    /**
     * Variable list to store Auto connected device ids
     */
    private final List<String> mAutoConnectedDeviceIdList = new ArrayList<>();

    /**
     * Call List notified to hmi for the last time
     */
    private Map<String, CallData> mNotifiedCallList = new HashMap<>();

    /**
     * Device Connection map with connected time
     */
    private HashMap<String, Long> mDeviceConnectionMap = new HashMap<>();

    /**
     * Map to store Incoming call popup status.
     */
    private HashMap<Integer, Boolean> mIncomingCallPopupCloseStatus = new HashMap<>();

    /**
     * Variable to store the start time
     */
    private long mStartTime;

    /**
     * Time handler for pairing progress
     */
    private Handler mEndlessProgressTimeHandler;

    /**
     * Runnable instance to implement the pairing progress handler
     */
    private Runnable mPairingRunnable;

    /**
     * Handler instance to run the timer
     */
    private Handler mHandler;

    /**
     * Runnable instance to implement the time using handler
     */
    private Runnable mRunnableCode;

    /**
     * Variable to store the call duration in milliseconds
     */
    private long mDuration;

    /**
     * Context instance to store the PhoneService class context
     */
    private Context mContext;

    /**
     * Variable to store pairing device id
     */
    private String mPairInProgressDeviceId = null;

    /**
     * SparseArray object to store the pair Call, CallData using call id
     */
    private SparseArray<Pair<CallData, Call>> mIdToCallMap = new SparseArray<>();

    /**
     * To store Audio state of devices
     */
    private final Map<String, Integer> mAudioDataMap = new ConcurrentHashMap<>();

    /**
     * To store Incoming Call Id and Device ID
     */
    private final Map<String, String> mDeviceMapOnIncoming = new ConcurrentHashMap<>();

    /**
     * Variable to store the recently audio updated device.
     */
    private String mLastNotifiedAudioDevice;

    /**
     * Variable to store  Last Broadcasted Auto connected Device
     */
    private String mLastBroadcastedAutoconnectDevice = "";

    /**
     * Instance of TelInCallService
     */
    private TelInCallService mInCallService;

    /**
     * TelecomManager instance to manage calls
     */
    private TelecomManager mTelecomManager;

    /**
     * Variable to store the currently active call id
     */
    private int mCurrentActiveCallId = PhoneServiceConstants.CURRENT_ACTIVE_CALL_ID_RESET;

    /**
     * Variable to store the Last broadcasted Incoming call id
     */
    private int mLastIncomingCallId = PhoneServiceConstants.CURRENT_ACTIVE_CALL_ID_RESET;

    /**
     * Variable to store the currently running call duration call id
     */
    private int mCallDurationRunningCallId = PhoneServiceConstants.CALL_DURATION_RUNNING_CALL_ID_RESET;

    /**
     * Variable to store last dialed callid
     */
    private int mLastDialedCallId = PhoneServiceConstants.CURRENT_ACTIVE_CALL_ID_RESET;

    /**
     * Variable to store sent callid to broadcast
     */
    private int mLastPU0047CallId = PhoneServiceConstants.INVALID_VALUE;


    /**
     * Instance of CallCallback to receive call update events
     */
    private CallCallback mCallCallback = new CallCallback();

    /**
     * To store the Call objects in conference
     */
    private Map<String, Map<String, CallData>> mConfCallsMap = new HashMap<>();

    /**
     * For PhoneServiceManager callbacks
     */
    private IDeviceManagerServiceStatus mDeviceServiceStatus;

    /**
     * Instance of PhoneAudioSignalProcessingManager.
     */
    private PhoneAudioSignalProcessingManager mPhoneAudioSignalProcessingManager;

    /**
     * Instance of BluetoothHeadsetManager
     */
    private BluetoothHeadsetManager mBluetoothHeadsetManager;

    /**
     * Instance of PhoneServiceManager
     */
    private IPhoneServiceManager mPhoneServiceManager;

    /**
     * Hashmap to store miss call data
     */
    private final Map<String, Integer> mMissedCallDataMap = new ConcurrentHashMap<>();

    /**
     * Instance of CallData to store accepted call state
     */
    private CallData mAcceptedCallData = null;

    /**
     * Instance of CallData to store pickup action
     */
    private CallData mPickUpActionCallData;


    /**
     * Instance of InbandSupportManager
     */
    private InbandSupportManager mInbandSupportManager;

    /**
     * Instance of default call duration
     */
    private long mDefaultCallDuration = PhoneServiceConstants.CALL_DURATION_RUNNING_CALL_ID_RESET;

    /**
     * Default call duration handler
     */
    private Handler mDefaultHandler;

    /**
     * handler for start ring timer
     */
    private Handler mStartTimerHandler = new Handler(Looper.getMainLooper());

    /**
     * Default call duration runnable;
     */
    private Runnable mDefaultRunnable;

    /**
     * Handler instance to handle call state manager sequence from callbacks.
     */
    private CallStateManagerEventHandler mCallStateManagerEventHandler;

    /**
     * Last broastcast calldata
     */
    private CallData mLastBroadcastCallData = null;

    /**
     * Instance of ring countDownTimer.
     */
    private CountDownTimer mCountDownTimer;


    /**
     * Instance of startInterrupt countdown timer.
     */
    private CountDownTimer mStartInterruptCountDownTimer;

    /**
     * Incoming call open status
     */
    private boolean mIsIncomingCallOpenStatus;

    /**
     * To store Audio status of device
     */
    private int mAudioState;

    /**
     * Screen transfer status.
     */
    private boolean mIsTransfer = false;

    /**
     * Variable to store the call data which needs to be transfer.
     */
    private CallData mTransferCallData = null;

    /**
     * Time handler for Incoming call transfer.
     */
    private Handler mIncomingTransferTimeHandler;

    /**
     * Runnable instance to implement the Incoming call transfer time using handler
     */
    private Runnable mRunnable;

    /**
     * instance of PhoneAudioManager
     */
    private PhoneAudioManager mPhoneAudioManager;

    /**
     * To store the Call notified list
     */
    private List<CallData> mCallDataList = new ArrayList<>();

    /**
     * To store variable for send broadcast for PU0047
     */
    private boolean mIsBroadcastSend = false;

    /**
     * variable to store list of incoming calls
     */
    private HashSet<Integer> mIncomingCallSet = new HashSet<Integer>();

    /**
     * @brief Constructor for the class.
     * @param context :   Context passed from HfpConnectionManager class
     * @param callBacks : Instance of RemoteCallbackList List&lt;INotifyHMI&gt; to
     *                   handle the INotifyHMI callbacks
     */
    public CallStateManager(Context context,
                            RemoteCallbackList<INotifyHMI> callBacks,
                            IDeviceManagerServiceStatus deviceServiceStatus, IPhoneServiceManager phoneServiceManager) {
        TraceLog.entryLog();
        if (context != null && callBacks != null) {
            mCallStateManagerEventHandler = new CallStateManagerEventHandler(this);
            mContext = context;
            Intent intent = new Intent(mContext, TelInCallService.class);
            intent.setAction(TelInCallService.ACTION_LOCAL_BIND);
            context.bindService(intent, new InCallServiceConnection(), Context.BIND_AUTO_CREATE);
            mTelecomManager = (TelecomManager) mContext.getSystemService(TELECOM_SERVICE);
            mPhoneServiceManager = phoneServiceManager;
            mDeviceServiceStatus = deviceServiceStatus;
            init();
            mBluetoothHeadsetManager = BluetoothHeadsetManager.getInstance(context, deviceServiceStatus);
            mBluetoothHeadsetManager.setPhoneMangerInstance(this);
            mLastBroadcastedAutoconnectDevice = PhoneConstants.EMPTY_STRING;
            mCallDbHandler = CallDbHandler.getInstance(mContext);
            mInbandSupportManager = InbandSupportManager.getInstance(mContext);

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_HFP_PROFILE_PROXY_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "context or hfpProfileProxy  is Null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set instance of mic mute state change listener.
     */
    public void setListenerForMicMuteStateChange() {
        mPhoneAudioSignalProcessingManager = PhoneAudioSignalProcessingManager.getInstance();
        if (mPhoneAudioSignalProcessingManager != null) {
            mPhoneAudioSignalProcessingManager.setListenerForMicMuteStateChange(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "mPhoneAudioSignalProcessingManager is null");
        }

    }

    /**
     * @brief pairingStatus of bluetooth device
     * @param status : status of bluetooth connectivity.
     * @param deviceData : paired device data.
     */
    public void setPairingStatus(int status, DeviceData deviceData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "CSM setPairingStatus status " + status);
        sLogerInstance.info(PhoneServiceLogIds.CSM_SETPAIRINGSTATUS_STATUS, status);
        if (deviceData != null && status == PhoneConstants.IN_PROGRESS) {
            mPairInProgressDeviceId = deviceData.getDeviceId();
            //The Bluetooth Pairing in Progress screen may continue to display in some time.
            // So in this case pairing is not success or failure, so forcefully we clear paired deviceid
            mEndlessProgressTimeHandler = new Handler(Looper.getMainLooper());
            mPairingRunnable = new EndLessPairingTimeOut();
            mEndlessProgressTimeHandler.postDelayed(mPairingRunnable,
                    PhoneServiceConstants.ENDLESS_PAIRING_TIMEOUT);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "CSM setPairingStatus mPairInprogressDeviceId " + mPairInProgressDeviceId);
            sLogerInstance.info(PhoneServiceLogIds.CSM_SETPAIRINGSTATUS_PAIRED_DEVICEID, mPairInProgressDeviceId);
        } else if (status == PhoneConstants.SUCCESS) {
            if (mPairInProgressDeviceId != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "CSM Success setPairedDeviceId " + mPairInProgressDeviceId);
                sLogerInstance.info(PhoneServiceLogIds.CSM_SUCCESS_SETPAIRED_DEVICEID, mPairInProgressDeviceId);
                mPhoneServiceManager.setPairedDeviceId(mPairInProgressDeviceId);
            }
            clearPairedDeviceId();
        } else {
            clearPairedDeviceId();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear paired device id
     */
    private void clearPairedDeviceId() {
        mPairInProgressDeviceId = null;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "Cleared mPairInprogressDeviceId");
        sLogerInstance.info(PhoneServiceLogIds.CSM_CLEARED_PAIRED_DEVICEID);
        if (mEndlessProgressTimeHandler != null) {
            mEndlessProgressTimeHandler.removeCallbacks(mPairingRunnable);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Cleared mPairInprogressDeviceId && ProgressTimeHandler");
        }
    }

    /**
     * @brief Method to populate device connection map.
     */
    public void populateConnectionMap() {
        populateHfpList();
        checkScoConnection();
    }

    /**
     * @brief Method to populate device hfp connection map.
     */
    private void populateHfpList() {
        List<DeviceData> deviceList
                = mDeviceServiceStatus
                .getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
        if (mDeviceConnectionMap != null) {
            mDeviceConnectionMap.clear();
            if (deviceList != null && !deviceList.isEmpty()) {
                for (DeviceData deviceData : deviceList) {
                    String deviceId = deviceData.getDeviceId();
                    mDeviceConnectionMap.put(deviceId, System.currentTimeMillis());
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MNGR_HFP_CONNECTION_SIZE,
                    mDeviceConnectionMap.size());
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mDeviceConnectionMap is null");
        }
    }

    /**
     * @brief Method to check the audio state of connected devices.
     */
    private void checkScoConnection() {
        List<DeviceData> deviceDataList = mDeviceServiceStatus
                .getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
        for (DeviceData deviceData : deviceDataList) {
            if (deviceData.getDeviceId() != null) {
                String deviceId = deviceData.getDeviceId();
                int audioState = mDeviceServiceStatus.getAudioState(deviceId);
                mAudioDataMap.put(deviceId, audioState);
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SCO_STATE_DEVICE, deviceId);
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SCO_STATE_AUDIO_STATE, audioState);
            }
        }
    }

    /**
     * @brief Invoked when a new Call is added
     * @param call : Call instance of newly added call
     */
    @Override
    public void onCallAdded(@Nullable Call call) {
        TraceLog.entryLog();

        HashMap<String, Call> hashMap = new HashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                .CALL_STATE_ON_CALL_ADDED, call);
        sendMessageViaCallHandler(PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_ADDED, hashMap);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to Send Message via Handler
     * @param notificationType : Notification Type
     * @param hashMap : Data to be send
     */
    private synchronized void sendMessageViaCallHandler(int notificationType, HashMap<String, Call> hashMap) {
        TraceLog.entryLog();
        mCallStateManagerEventHandler.sendMessage(mCallStateManagerEventHandler.obtainMessage(
                notificationType, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the device is inband supported ir not
     * @param callData : Call details
     * @return boolean : Inband supported or not
     */
    private boolean inBandSupported(CallData callData) {
        TraceLog.entryLog();
        boolean isInbandSupported;
        String deviceId = callData.getDeviceId();
        if (deviceId != null && mAudioDataMap.get(deviceId) != null) {
            if (mAudioDataMap.get(deviceId) == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                isInbandSupported = true;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "State audio connected");
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SCO_CONNECTED,
                        "State audio connected");
            } else {

                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "State audio dis connected");
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SCO_DISCONNECTED,
                        "State audio dis connected");
                isInbandSupported = false;
            }

        } else {
            isInbandSupported = false;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    LOG_DEVICEDATA_NULL);
            sLogerInstance.warn(PhoneServiceLogIds.CSM_IBS_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
        return isInbandSupported;
    }


    /**
     * @brief Method to check sco connection for ringtone timer
     * @param callData : call details.
     */
    private void checkScoConnectionForRing(CallData callData) {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (callData != null && callData.getDeviceId() != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CHECK_SCO_FOR_RING_DEVICEID,
                    callData.getDeviceId());
            int lastInterruptedSourceId = phoneAudioManager.getLastInterruptSourceId();
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CHECK_SCO_FOR_RING_LASTINTERRUPTED_SOURCEID,
                    lastInterruptedSourceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "LastInterrupt id :" + lastInterruptedSourceId);
            //CACDF-113905 Removed checking of last source id 72.It is handled in manageCallAudio
            if (!phoneAudioManager.isAppleDevice(callData.getDeviceId()) || inBandSupported(callData)) {
                ringtonePlay(callData);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Ring timer not started");
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CHECK_SCO_FOR_RING, callData.getCallId());
            } else {
                //Apple device and inband not supported.
                switchAudioFocus(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU);
                mStartTimerHandler.post(new StartRingTimerRunnable(callData));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Ring timer started");
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CHECK_SCO_FOR_RING_TIMER_STARTED, callData.getCallId());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CallData or DeviceId is null");
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CHECK_SCO_FOR_RING_CALLDATA_NULL,
                    "CallData or DeviceId is null");
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method to start ringtone timer
     * @param callData : call details.
     */
    private void startRingTimer(CallData callData) {
        TraceLog.entryLog();

        if (mCountDownTimer == null) {
            mCountDownTimer = new CountDownTimer(PhoneServiceConstants.TWO_SECONDS_TIME,
                    PhoneServiceConstants.ONE_SECOND_TIME) {
                @Override
                public void onTick(long millisUntilFinished) {
                    //do nothing
                }

                @Override
                public void onFinish() {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Timer finished");
                    mCountDownTimer = null;
                    String incomingCallAvailable = checkIncomingCallAvailable(getCallListForHmi());
                    if (!PhoneServiceConstants.EMPTY_STRING.equals(incomingCallAvailable)
                            && incomingCallAvailable.equals(callData.getDeviceId())) {
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_RING_TIMER_ONFINISH, callData.getCallId());
                        ringtonePlay(callData);
                    }

                }
            }.start();
        }


        TraceLog.exitLog();
    }


    /**
     * @brief Method to initiate ringtone Play
     * @param callData : call details.
     */
    private void ringtonePlay(CallData callData) {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (callData != null && phoneAudioManager != null) {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "ringtonePlay Before inBandSupported");
            if (inBandSupported(callData)) {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "ringtonePlay after inBandSupported");
                if (!isIncomingCallStatusChanged(callData)) {
                    switchAudioFocus(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL);
                }
                if (mInbandSupportManager != null
                        && mInbandSupportManager.isRingtonePlaying()) {
                    mInbandSupportManager.stopRingtonePlay();
                }
                if (mInbandSupportManager != null) {
                    mInbandSupportManager.setDefaultRingtonePlaying(false);
                }
                if (mCountDownTimer != null) {
                    mCountDownTimer.cancel();
                    mCountDownTimer = null;
                }
            } else {
                switchAudioFocus(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "phoneAudioManager or Call is null");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_RP_PHN_AUDIO_MNGR_OR_CALL_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to check incoming call status changed
     * @param incomingCallData : Incoming call detail
     * @return boolean : Incoming call status true or false
     */
    private boolean isIncomingCallStatusChanged(CallData incomingCallData) {
        TraceLog.entryLog();
        boolean isNonIncomingCall = false;
        List<CallData> callList = getNotifiedCallList();
        for (CallData callData : callList) {
            if (callData != null && incomingCallData != null
                    && callData.getTelecomCallId().equals(incomingCallData.getTelecomCallId())
                    && callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                isNonIncomingCall = true;
                break;
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.CSM_NON_INCOMING_CALL_STATUS,
                isNonIncomingCall);
        return isNonIncomingCall;
    }

    /**
     * @brief Function to switch audio focus to Telephone
     * @param sourceId : Source id for interrupt
     */
    public void switchAudioFocus(int sourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "switchAudioFocus" + sourceId);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SWITCH_AUDIO_FOCUS,
                sourceId);
        sLogerInstance.info(PhoneServiceLogIds.CSM_SAF_AUDIO_STATE_RECEIVED,
                mAudioState);
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        PhoneInfotainmentStateManager phoneInfotainmentStateManager
                = mPhoneServiceManager.getIsmManager();
        if (phoneInfotainmentStateManager != null && phoneAudioManager != null) {
            //CACDF-65857 send start interrupt when audio mode true
            //CACDF-89233 Pause Entertainment audio during incoming call
            if (phoneInfotainmentStateManager.getAudioMode()
                    && (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU
                    || sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL)
                    && isCheckIncomingCallAvailable(mCallDataList)) {
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MA_SWITCH_AUDIO_INCOMINGCALL_HU_TEL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "requestAudioSwitch for incoming call");
                phoneAudioManager.requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.START,
                        sourceId);
                phoneAudioManager.setLatestInterruptSourceId(PhoneServiceConstants.INVALID_VALUE);
            } else if (phoneInfotainmentStateManager.getAudioMode()
                    && mAudioState == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                //CACSS-1965 send start interrupt when audio is in connected state
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MA_SWITCH_AUDIO_NOT_INCOMINGCALL_HU_TEL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "requestAudioSwitch for other than incoming call");
                phoneAudioManager.requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.START,
                        sourceId);
                phoneAudioManager.setLatestInterruptSourceId(PhoneServiceConstants.INVALID_VALUE);
            } else {
                phoneAudioManager.setLatestInterruptSourceId(sourceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mLastestInterruptSourceId" + sourceId);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SWITCH_AUDIO_FOCUS_LATEST_SOURCE,
                        sourceId);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "phoneInfotainmentStateManager null");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_SAF_PHN_INFTNMNT_STATE_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when a call is removed
     * @param call : Call instance of removed call
     */
    @Override
    public void onCallRemoved(Call call) {
        TraceLog.entryLog();

        HashMap<String, Call> hashMap = new HashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                .CALL_STATE_ON_CALL_REMOVED, call);
        sendMessageViaCallHandler(PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_REMOVED, hashMap);

        TraceLog.exitLog();
    }

    /**
     * @brief This function will call the dial the number using TelecomManager
     * @param number :        Contact number
     * @param deviceAddress : BluetoothDevice Address from which the call to be made
     */
    public void dial(String number, String deviceAddress) {
        TraceLog.entryLog();
        if (number != null && !number.isEmpty()
                && deviceAddress != null && !deviceAddress.isEmpty() && mContext != null) {

            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.READ_PHONE_STATE)
                    == PackageManager.PERMISSION_GRANTED) {
                List<PhoneAccountHandle> phoneAccounts = mTelecomManager.getCallCapablePhoneAccounts();

                for (PhoneAccountHandle handle : phoneAccounts) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_ADDRESS, deviceAddress,
                            " deviceAddress " + deviceAddress);
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CSM_DIAL_NUMBER, " number " + number, Log.INFO);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "handle " + handle.getId()
                            + " deviceAddress " + deviceAddress + " number " + number);
                    if (handle.getId().equals(deviceAddress)) {
                        Uri phoneUri = Uri.fromParts(PhoneAccount.SCHEME_TEL, number, null);
                        Bundle extras = new Bundle();
                        extras.putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle);

                        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
                        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
                        phoneHandlerData.setDialHandleBundleExtras(phoneUri, extras);
                        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                                .CALL_STATE_DIAL, phoneHandlerData);
                        mCallStateManagerEventHandler.sendMessage(mCallStateManagerEventHandler.obtainMessage(
                                PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_DIAL, hashMap));
                        break;
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_READ_PHONE_STATE_PERMISSION,
                        LOG_READ_PHONE_STATE
                                + ActivityCompat.checkSelfPermission(mContext,
                                Manifest.permission.READ_PHONE_STATE));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_READ_PHONE_STATE
                        + ActivityCompat.checkSelfPermission(mContext,
                        Manifest.permission.READ_PHONE_STATE));
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATE_PERMISSION,
                        "CALL_PHONE permission "
                                + ActivityCompat.checkSelfPermission(mContext,
                                Manifest.permission.CALL_PHONE));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  LOG_READ_PHONE_STATE
                        + ActivityCompat.checkSelfPermission(mContext,
                        Manifest.permission.READ_PHONE_STATE)
                        + "CALL_PHONE permission "
                        + ActivityCompat.checkSelfPermission(mContext,
                        Manifest.permission.CALL_PHONE));
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_DIAL_DEVICE_ADDRESS);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "number or  deviceAddress or  mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Requests that the conference start playing the specified DTMF tone.
     * @param callData : CallData object instance
     * @param digit :    The digit for which to play a DTMF tone.
     */
    public void playDtmfTone(CallData callData, char digit) {
        TraceLog.entryLog();
        TraceLog.log(PhoneServiceConstants.TAG, "digit " + digit);
        if (callData != null) {
            Call call = getCallObjectFromCallData(callData);

            if (call != null) {
                call.playDtmfTone(digit);
            } else {
                TraceLog.log(PhoneServiceConstants.TAG, "Call object is null");
            }
        } else {
            TraceLog.log(PhoneServiceConstants.TAG, "CallData object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function calls the terminateCall() function of BluetoothHeadsetClient.
     * @param callData : CallData instance of the call to be terminated
     */
    public void terminateCall(CallData callData) {
        TraceLog.entryLog();

        if (callData != null) {
            Call call = getCallObjectFromCallData(callData);

            if (call != null) {
                HashMap<String, Call> hashMap = new HashMap<>();
                hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                        .CALL_STATE_TERMINATED, call);
                sendMessageViaCallHandler(PhoneServiceConstants.CallStateManagerHandlerCallback
                        .ON_CALL_TERMINATE, hashMap);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_TERMINATE_CALL_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_TERMINATE_CALL_NULL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_TERMINATE_CALL_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "terminate callData is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function which returns the list of calls to HMI and store the call list.
     * @return List&lt;CallData&gt;: call list
     */
    public List<CallData> getCallDataListToNotify() {
        TraceLog.entryLog();
        List<CallData> callDataList = getCallListForHmi();
        String deviceId = PhoneConstants.EMPTY_STRING;
        mNotifiedCallList.clear();
        for (CallData callData : callDataList) {
            mNotifiedCallList.put(callData.getTelecomCallId(), callData);
            if (callData.getCallStatus() == CallData.CALL_STATE_HOLD
                    ||  callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                    || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                if (PhoneConstants.EMPTY_STRING.equals(deviceId)) {
                    deviceId = callData.getDeviceId();
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_DATA_LIST_DEVICEID, deviceId);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_STATUS_NOT_AS_EXPECTED);
            }
        }
        mLastNotifiedAudioDevice = deviceId;

        if (!mPhoneServiceManager.isAndroidAutoProjectionActive()) {
            sendIncomingCallBroadcast();
            if (!mPhoneServiceManager.isCarPlayProjectionActive()) {
                // Clarification Pending #44892
                isCheckAutoConnectedDevice(callDataList);
                closePU0047Popup();
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CSM_PROJECTION_ACTIVE);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mNotifiedCallList " + callDataList);
        if (callDataList != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MNOTIFIEDCALLLIST, callDataList.toString());
        }
        if (callDataList == null || (callDataList != null && callDataList.isEmpty())) {
            mLastPU0047CallId = PhoneServiceConstants.INVALID_VALUE;
            mIsBroadcastSend = false;
        }
        TraceLog.exitLog();
        return callDataList;
    }

    /**
     * @brief Method for accept incoming call
     * @param callData : CallData instance of call for which the status is Incoming
     */
    public void acceptIncomingCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            Call call = getCallObjectFromCallData(callData);

            if (call != null) {
                HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
                PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
                phoneHandlerData.setAcceptIncomingCall(call, VideoProfile.STATE_AUDIO_ONLY);
                hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                        .CALL_STATE_ACCEPT_INCOMING, phoneHandlerData);
                mCallStateManagerEventHandler.sendMessage(mCallStateManagerEventHandler.obtainMessage(
                        PhoneServiceConstants.CallStateManagerHandlerCallback.ON_ACCEPT_INCOMING_CALL, hashMap));
                mAcceptedCallData = callData;
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_ACCEPT_CALL_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  "accept call is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_ACCEPT_CALL_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "accept callData is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for reject incoming call
     * @param callData : CallData instance of call for which the status is Incoming
     */
    public void rejectIncomingCall(CallData callData) {
        TraceLog.entryLog();

        if (callData != null) {
            Call call = getCallObjectFromCallData(callData);

            HashMap<String, Call> hashMap = new HashMap<>();
            hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                    .CALL_STATE_REJECT_INCOMING, call);
            sendMessageViaCallHandler(PhoneServiceConstants.CallStateManagerHandlerCallback
                    .ON_REJECT_INCOMING_CALL, hashMap);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_REJECT_CALL_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  "reject callData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To hold an active call
     * @param callData : object of CallData class for the call
     */
    public void holdCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            Call call = getCallObjectFromCallData(callData);

            if (call != null) {
                HashMap<String, Call> hashMap = new HashMap<>();
                hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                        .CALL_STATE_HOLD_CALL, call);
                sendMessageViaCallHandler(PhoneServiceConstants.CallStateManagerHandlerCallback.ON_HOLD_CALL, hashMap);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_HOLD_CALL_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  LOG_HOLD_CALL_NULL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_HOLD_CALL_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "hold callData is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief To unHold an active call
     * @param callData : object of CallData class for the call
     */
    public void unHoldCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {

            Call call = getCallObjectFromCallData(callData);

            if (call != null) {
                HashMap<String, Call> hashMap = new HashMap<>();
                hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                        .CALL_STATE_UNHOLD_CALL, call);
                sendMessageViaCallHandler(PhoneServiceConstants
                        .CallStateManagerHandlerCallback.ON_UNHOLD_CALL, hashMap);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_UNHOLD_CALL_NULL,
                        LOG_UNHOLD_CALL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_UNHOLD_CALL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_UNHOLD_CALL_DATA_NULL,
                    "unhold callData is null");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unhold callData is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief To merge two calls to make a conference
     * @param parentCall : object of CallData class of the parent call
     * @param childCall :  object of CallData class of the child call
     */
    public void makeConference(CallData parentCall, CallData childCall) {
        TraceLog.entryLog();

        if (parentCall != null && childCall != null) {
            Call call1 = getCallObjectFromCallData(parentCall);
            Call call2 = getCallObjectFromCallData(childCall);

            if (call1 != null && call2 != null) {

                HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
                PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
                phoneHandlerData.setConferenceCall(call1, call2);
                hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData
                        .CALL_STATE_CONFERENCE_CALL, phoneHandlerData);
                mCallStateManagerEventHandler.sendMessage(mCallStateManagerEventHandler.obtainMessage(
                        PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CONFERENCE_CALL, hashMap));
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CONFERENCE_CALL_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CONFERENCE_NULL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CONFERENCE_CALL_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "conference callData is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the Mute status
     * @return Mute status true or false
     */
    public boolean getMuteStatus() {
        TraceLog.entryLog();
        boolean status = false;
        if (mPhoneAudioSignalProcessingManager != null) {
            status = mPhoneAudioSignalProcessingManager.getMicMute();
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check incoming call popup is open
     * @param callDataList : Contains callData List
     */
    public void isCheckIncomingCallOpen(List<CallData> callDataList) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SET_IS_INCOMING_CALL_OPEN_STATUS, mIsIncomingCallOpenStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Is incoming call status " + mIsIncomingCallOpenStatus);
        if (mIsIncomingCallOpenStatus) {
            closeIncomingCallPopup(callDataList);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_ISINCOMING_CALL_OPEN_STATUS_FALSE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief sets incoming call open status
     * @param isIncomingOpen : incoming call open status
     */
    public void setIsIncomingCallOpen(boolean isIncomingOpen) {
        TraceLog.entryLog();
        mIsIncomingCallOpenStatus = isIncomingOpen;
        TraceLog.exitLog();
    }

    /**
     * @brief function to set the mic mute status
     * @param muteStatus : Mute status to set
     */
    public void setMuteStatus(boolean muteStatus) {
        TraceLog.entryLog();
        if (mPhoneAudioSignalProcessingManager != null) {
            sLogerInstance.info(PhoneServiceLogIds.CALLSTATEMANAGER_SETMUTESTATUS, muteStatus);
            mPhoneAudioSignalProcessingManager.setMicMute(muteStatus);
        }
        mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                .NOTIFY_MUTE_STATUS, new Bundle());
        TraceLog.exitLog();
    }

    /**
     * @brief function to inform the device connection status change
     * @param deviceId :        Device address
     * @param connectionState : HFP Profile connection State
     */
    public void connectionStateChanged(String deviceId, int connectionState) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTION_STATE, connectionState,
                "connectionState " + connectionState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "connectionState " + connectionState);

        if (connectionState == BluetoothProfile.STATE_DISCONNECTED) {
            mBluetoothHeadsetManager.handleVoiceRecognitionOnBtDisconnect(deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "HFP Disconnected");
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.setUserConnectedDevices(deviceId, false);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_MANAGER_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_PHONE_SERVICE_MANAGER_NULL);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mAudioDataMap remove id :"
                    + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTION_STATE_REMOVE_ID, deviceId,
                    "mAudioDataMap remove id " + deviceId);
            if (mDeviceConnectionMap != null) {
                mDeviceConnectionMap.remove(deviceId);
            }
            mAutoConnectedDeviceIdList.remove(deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "After removing mCallDeviceIdList :" + mAutoConnectedDeviceIdList);
            boolean status = removeCallDataOfDisconnectedDevice(deviceId);
            if (status) {
                broadcastCallStatusChanged();
            }
            clearLastBroadcastedDevice();
        } else if (connectionState == BluetoothProfile.STATE_CONNECTED) {
            if (mDeviceConnectionMap != null) {
                mDeviceConnectionMap.put(deviceId, System.currentTimeMillis());
            }
            if (!mAudioDataMap.containsKey(deviceId)) {
                mAudioDataMap.put(deviceId, PhoneServiceConstants.STATE_AUDIO_DISCONNECTED);
            }

            broadcastCallStatusChanged();

        } else {
            clearLastBroadcastedDevice();
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_HFP_STATUS, connectionState,
                    "HFP status " + connectionState);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "HFP status " + connectionState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for getting active call ID
     * @return int CurrentActiveCall Id will be returned
     */
    public int getCurrentActiveCallId() {
        return mCurrentActiveCallId;
    }

    /**
     * @brief Method getting Call duration
     * @return long : CallDuration will be returned
     */
    public long getCallDuration() {
        return mDuration;
    }

    /**
     * @brief Method for send broadcast for PU0047
     * @param implicitIntent : implicit intent for broad cast receiver
     * @param bundle : bundle for broad cast receiver
     */
    public void createExplicitFromImplicitIntentForPU0047(Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        if (mContext != null) {
            PackageManager pm = mContext.getPackageManager();
            if (pm != null) {
                List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                        PhoneConstants.PU0047Const.CONST_ZERO);

                if (resolveInfoList == null || resolveInfoList.size() != PhoneConstants.PU0047Const
                        .CONST_ONE) {
                    sLogerInstance.info(PhoneServiceLogIds
                                    .PS_CSM_CREATE_EXPLICIT_FROM_IMPLICIT_NO_RECEIVER_FOUND,
                            LOG_NO_RECEIVER);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_NO_RECEIVER);
                } else {
                    callBroadCast(resolveInfoList, bundle);

                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_PM_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_PM_NULL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CREATE_EXPLICIT_FROM_IMPLICIT_INTENT_CONTEXT_NULL,
                    LOG_NULL_CONTEXT);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_NULL_CONTEXT);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACTION_FOR_PU007_POPUP,
                "action_For PU0047 popup");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "action_For PU0047 popup");
        TraceLog.exitLog();
    }

    /**
     * @brief Method for send broadcast for close Incoming
     * @param implicitIntent : implicit intent for broad cast receiver
     * @param bundle : bundle for broad cast receiver
     */
    public void createExplicitFromImplicitIntentForCloseIncoming(Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        if (mContext != null) {
            PackageManager pm = mContext.getPackageManager();
            if (pm != null) {
                List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                        PhoneConstants.CloseIncoming.CONST_ZERO);

                if (resolveInfoList == null || resolveInfoList.size()
                        != PhoneConstants.CloseIncoming.CONST_ONE) {
                    sLogerInstance.info(PhoneServiceLogIds
                                    .PS_CSM_CREATE_EXPLICIT_FROM_IMPLICIT_NO_RECEIVER_FOUND,
                            LOG_NO_RECEIVER);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_NO_RECEIVER);
                } else {
                    callBroadCast(resolveInfoList, bundle);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.CLOSE_INCOMING_CALL_PH_SERV_PM_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_PM_NULL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CREATE_EXPLICIT_FROM_IMPLICIT_INTENT_CONTEXT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_NULL_CONTEXT);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,  "action_For close incoming call popup");
        TraceLog.exitLog();

    }

    /**
     * @brief Method for send broadcast.
     * @param resolveInfoList : list for broad cast receiver.
     * @param bundle : bundle for broad cast receiver
     */
    private void callBroadCast(List<ResolveInfo> resolveInfoList, Bundle bundle) {
        Intent explicitIntent;
        for (ResolveInfo resolveInfo : resolveInfoList) {
            explicitIntent = new Intent();
            ComponentName componentName = new
                    ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                    resolveInfo.activityInfo.name);
            explicitIntent.setComponent(componentName);
            explicitIntent.putExtras(bundle);
            explicitIntent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
            mContext.sendBroadcast(explicitIntent, PhoneServiceConstants
                    .BROADCAST_PERMISSION_PHONE_SERVICE);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "broadcast send");

        }
    }

    /**
     * @brief Method for send broadcast
     * @param implicitIntent : implicit intent for broad cast receiver
     * @param bundle : bundle for broad cast receiver
     */
    public void createExplicitFromImplicitIntent(Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                PhoneConstants.PopupFlags.FLAG_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != PhoneConstants.PopupFlags.FLAG_ONE) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NO_RECEIVER_FOUND, LOG_NO_RECEIVER);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtras(bundle);
                explicitIntent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                mContext.sendBroadcast(explicitIntent, PhoneServiceConstants
                        .BROADCAST_PERMISSION_PHONE_SERVICE);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACTION_INCOMING_CALL);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "action_IncomingCall");
        TraceLog.exitLog();

    }

    /**
     * @brief Method for check device DND status
     * @param call : Call instance of newly added call
     */
    private void checkDeviceDndStatus(@Nullable Call call) {

        TraceLog.entryLog();
        boolean notifyCallStatusToHmi = false;
        if (call != null) {
            DeviceData deviceData = getDeviceDataFromCall(call);
            if (deviceData != null) {
                boolean deviceDndStatus = deviceData.getDndStatus();
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_DND_STATUS, deviceDndStatus,
                        "Device DND status" + deviceDndStatus);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device DND status"
                        + deviceDndStatus);
                if (deviceDndStatus) {
                    notifyCallStatusToHmi = false;
                    notifyRejectCall(call);
                    checkDeviceAutoReplyStatus(deviceData, call);

                } else {
                    notifyCallStatusToHmi = true;
                }
            } else {
                notifyCallStatusToHmi = true;
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_DATA_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DeviceData is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CHECK_DEVICE_DND_STATUS_CALL_OBJ_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Call object is null");
        }

        if (notifyCallStatusToHmi) {
            ArrayList<Call> calls = new ArrayList<>();
            calls.add(call);
            updateCallList(calls);
            String deviceIdOnIncoming = getDeviceIdOnIncoming();
            if (!PhoneServiceConstants.STRING_EMPTY.equals(deviceIdOnIncoming)) {
                mDeviceMapOnIncoming.put(getTelecomCallId(call), deviceIdOnIncoming);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getTelecomCallId(call)"
                        + getTelecomCallId(call));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceIdOnIncoming"
                        + deviceIdOnIncoming);
                sLogerInstance.info(PhoneServiceLogIds.PS_ADD_TELECOM_ID_TO_MAP, getTelecomCallId(call));
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ADD_DEVICE_TO_MAP, deviceIdOnIncoming);
            }
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Function returns device id of call which is not incoming
     * @return callDeviceId: deviceId of incoming call
     */
    private String getDeviceIdOnIncoming() {
        TraceLog.entryLog();

        String callDeviceId = PhoneServiceConstants.STRING_EMPTY;
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        String incomingCallDeviceId = checkIncomingCallAvailable(callDataList);
        for (CallData callData : callDataList) {
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CSM_GET_DEVICE_ON_INCOMING_NAME_AND_NUM,
                    "callNum and callName: " + callData.callDataValues(), Log.INFO);
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_DEVICE_ON_INCOMING_CALL_DATA, callData.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALL_DATA + callData.toString());
            if (callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                if (!incomingCallDeviceId.equals(callData.getDeviceId())) {
                    callDeviceId = callData.getDeviceId();
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_DEVICE_ON_INCOMING,
                            callData.toString(), "callDeviceId :" + callDeviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                            + callData.callDataValues());
                    break;
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CSM_CALL_STATE,
                        callData.getCallStatus(), "Call "
                                + "state : " + callData.getCallStatus());
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_CALL_STATE
                        + callData.getCallStatus());
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceId of call in other phone" + callDeviceId);
        TraceLog.exitLog();
        return callDeviceId;
    }



    /**
     * @brief Function returns call id
     * @return int: Unique call id
     */
    private static int getCallId() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_ID, sCallId, "sCallId " + sCallId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sCallId " + sCallId);
        TraceLog.exitLog();
        return sCallId++;
    }

    /**
     * @brief  Method used to check auto reply status of device
     * @param deviceData : DeviceData object instance
     * @param call : Instance of call
     */
    private void checkDeviceAutoReplyStatus(@Nullable DeviceData deviceData,
                                               @Nullable Call call) {
        TraceLog.entryLog();

        if (deviceData != null && call != null) {
            if (deviceData.getAutoReplyStatus()) {
                int autoReplyOption = deviceData.getAutoReplyOption();
                switch (autoReplyOption) {
                    case DeviceData.AUTO_REPLY_OPTION_CALL:
                    case DeviceData.AUTO_REPLY_OPTION_BOTH:
                        sendAutoReplyMessage(deviceData, call);
                        break;

                    case DeviceData.AUTO_REPLY_OPTION_TEXT:
                        //Will be implemented later
                        break;

                    default:
                        sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_UNHANDLED_AUTO_REPLY_ACTION,
                                "Unhandled auto reply option");
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "Unhandled auto reply option");
                        break;
                }

            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AUTO_REPLY_FALSE);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "Auto reply option is false");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceData : "
                    + deviceData + "Call Object : " + call);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to inform the device audio status change.
     * @param deviceId : Device address.
     * @param audioState : Audio state of device if 0 Audio disconnected,
     *                   1 Audio connecting, 2 Audio connected.
     */
    public void audioStateChanged(String deviceId, int audioState) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_STATE, audioState,
                LOG_AUDIO_STATE + audioState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_AUDIO_STATE + audioState);
        updateAudioStatusMap(deviceId, audioState, true);
        updateMicMuteOnDisConnect(audioState);
        // CACSS-1965 Implementation - Start
        List<CallData> list = getCallListForHmi();
        String incomingCallAvailable = checkIncomingCallAvailable(list);
        Boolean isValidDevice = isAudioChangedForValidDevice(list, deviceId);
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        int latestInterruptId;
        int lastInterruptId;
        if (phoneAudioManager != null) {
            if (isValidDevice) {
                latestInterruptId = phoneAudioManager.getLatestInterruptSourceId();
                lastInterruptId = phoneAudioManager.getLastInterruptSourceId();
                sLogerInstance.info(PhoneServiceLogIds.CSM_LATEST_AND_LAST_INTERRUPTED_SOURCE_ID,
                        new Integer[]{latestInterruptId, lastInterruptId});
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "AudioStateChanged latestInterruptId : " + latestInterruptId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "AudioStateChanged lastInterruptId : " + lastInterruptId);
                mAudioState = audioState;
                // Audio is connected but latestInterruptId is valid, start audio interrupt
                if (audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                    if (latestInterruptId != PhoneServiceConstants.INVALID_VALUE) {
                        switchAudioFocus(latestInterruptId);
                    } else if (latestInterruptId == PhoneServiceConstants.INVALID_VALUE
                            && lastInterruptId == PhoneServiceConstants.INVALID_VALUE) {
                        sLogerInstance.info(PhoneServiceLogIds
                                .CSM_ASC_CONNECT_WHEN_LAST_AND_LATEST_ARE_INVALID);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "AudioStateChanged start interrupt");
                        // Audio is connected and both lsat and latest IDs are invalid.
                        // Start interrupt should be called from broadcastCallStatusChanged.
                    } else {
                        sLogerInstance.info(PhoneServiceLogIds.CSM_ASC_AUDIOCONNECTED_BUT_INVALID_CASE);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "AudioStateChanged connected but invalid case");
                    }
                } else if (audioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED
                        || audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTING) {
                    // If SCO is disconnected for incoming call, no need to stop interrupt call
                    if (PhoneServiceConstants.EMPTY_STRING.equals(incomingCallAvailable)) {
                        abandonAudioRequest(lastInterruptId, latestInterruptId);
                    } else {
                        sLogerInstance.info(PhoneServiceLogIds.CSM_ASC_CALL_INCOMING_CALL_AVILABLE);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "AudioStateChanged incomingcall available");
                    }
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.CSM_ASC_AUDIOMANAGEMENT_INVALID_CASE);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "AudioStateChanged PhoneAudioManagement invalid case");
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.CSM_ASC_AUDIO_REQUEST_IS_INVALID);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "AudioStateChanged not valid");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_ASC_PHONE_AUDIO_MANAGER_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "AudioStateChanged PhoneAudioManager is null");
        }
        // CACSS-1965 Implementation - End
        TraceLog.exitLog();
    }

    /**
     * @brief Method for update MicMuteOnConnect.
     * @param audioState : Audio state of device if 0 Audio disconnected,
     *                   1 Audio connecting, 2 Audio connected.
     */
    private void updateMicMuteOnDisConnect(int audioState) {
        boolean micMuteState = mPhoneAudioSignalProcessingManager.getMuteStatus();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "updateMicMuteOnDisConnect audioState :"
                + audioState);
        sLogerInstance.info(PhoneServiceLogIds.CSM_UPDATE_MIC_MUTE_ONCONNECT_AUDIO_STATE
                + audioState);
        //CACAQ-18430 - When audio disconnect then reset mute value in phone service side
        if (audioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED
                && micMuteState) {
            mPhoneAudioSignalProcessingManager.setMuteStatus();
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for update Audio status Map.
     * @param deviceId : Device Address.
     * @param audioState : Audio state of device if 0 Audio disconnected,
     *                   1 Audio connecting, 2 Audio connected.
     * @param isAudioChanged : Audio change status is true if  audio changed otherwise false.
     */
    private synchronized void updateAudioStatusMap(String deviceId, int audioState,
                                                   boolean isAudioChanged) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_AUDIO_STATUS_MAP_DEVICE_ID, deviceId,
                "deviceId :" + deviceId);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_AUDIO_STATUS_MAP_AUDIO_CHANGED, new Integer[]
            {audioState, isAudioChanged ? PhoneServiceConstants.TRUE : PhoneServiceConstants.FALSE});
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId :" + deviceId
                + "audioState :" + audioState + "isAudioChanged :" + isAudioChanged);
        if (isAudioChanged) {
            //Adding deviceId and corresponding audio state to map.
            mAudioDataMap.put(deviceId, audioState);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_DATA_MAP, mAudioDataMap.size(),
                    LOG_AUDIO_DATAMAP + mAudioDataMap);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_AUDIO_DATAMAP + mAudioDataMap);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get DeviceData from Call object
     * @param call : Call object instance
     * @return DeviceData : DeviceData instance will be returned
     */
    @Nullable
    private DeviceData getDeviceDataFromCall(@Nullable Call call) {
        DeviceData deviceData = null;
        if (call != null) {
            String deviceId = call.getDetails().getAccountHandle().getId();
            if (deviceId != null && !deviceId.isEmpty()) {
                try {
                    deviceData = mDeviceServiceStatus.getDeviceData(deviceId);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("Exception in getDeviceDataFromCall",
                            remoteException);
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_GET_DEVICE_DATA_FROM_CALL_REMOTE_EXCEPTION,
                            remoteException.getMessage(),
                            "Exception in getDeviceDataFromCall" + remoteException);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_GET_DEVICE_DATA_FROM_CALL_DEVICE_ID_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Device id is null or empty");
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_DEVICE_DATA_FROM_CALL_DEVICE_ID, deviceId,
                    "DeviceId : " + deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceId : " + deviceId);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_GET_DEVICE_DATA_FROM_CALL_OBJ_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call is null");
        }
        return deviceData;
    }

    /**
     * @brief Method for send auto reply message.
     * @param deviceData : Device details
     * @param call : Call instance of newly added call
     */
    private void sendAutoReplyMessage(@Nullable DeviceData deviceData,
                                      @Nullable Call call) {
        TraceLog.entryLog();
        if (deviceData != null && call != null) {
            String message = deviceData.getDefaultAutoReplyMessage();
            if (deviceData.getAutoReplyMsgOption() == DeviceData.AUTO_REPLY_CUSTOM_MESSAGE) {
                message = deviceData.getCustomAutoReplyMessage();
                if ((PhoneServiceConstants.CUSTOM_AUTO_DND_MSG).equals(message)) {
                    message = deviceData.getDefaultAutoReplyMessage();
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_AUTO_REPLY_MESSAGE, message,
                    "Auto reply message " + message);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Auto reply message " + message);
            broadcastMessageIntent(deviceData.getDeviceId(), call, message);

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATE_MGR_SEND_AUTO_REPLY_DEVICE_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceData :"
                    + deviceData + "Call object : " + call);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for broadcast send message event.
     * @param deviceId : Device address.
     * @param call : Call instance.
     * @param message : Message to be send.
     */
    private void broadcastMessageIntent(@Nullable String deviceId, @Nullable Call call,
                                        @Nullable String message) {
        TraceLog.entryLog();
        if (deviceId != null && call != null && message != null) {
            Intent messageIntent = new Intent();
            messageIntent.setAction(PhoneServiceConstants.ACTION_AUTO_REPLY_SEND_MESSAGE);
            messageIntent.putExtra(PhoneServiceConstants.EXTRA_TEL_NUMBER,
                    getNumberFromCallObject(call));
            messageIntent.putExtra(PhoneServiceConstants.EXTRA_MESSAGE, message);
            messageIntent.putExtra(PhoneServiceConstants.EXTRA_DEVICE_ADDRESS, deviceId);
            mContext.sendBroadcast(messageIntent, PhoneServiceConstants
                    .BROADCAST_PERMISSION_PHONE_SERVICE);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_BROADCAST_MSG_INTNET_DEVICE_ID);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "DeviceId :"
                    + deviceId + "Call object : " + call + "Message : " + message);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to remove the disconnected devices call data from call map
     * @param deviceId : Device address of the disconnected device
     */
    private boolean removeCallDataOfDisconnectedDevice(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_DEVICE_ID,
                deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        List<CallData> callList = new ArrayList<>(mCallDataMap.values());
        for (CallData callData : callList) {
            if (callData.getDeviceId() != null && callData.getDeviceId().equals(deviceId)) {
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_DEVICEDATA_DEVICE_ID,
                        callData.getDeviceId());
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_TELECOM_CALL_ID,
                        callData.getTelecomCallId());
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_CALL_ID,
                        callData.getCallId());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData.getDeviceId() "
                        + callData.getDeviceId() + "callData.getTelecomCallId() "
                        + callData.getTelecomCallId() + "callData.getCallId() "
                        + callData.getCallId());
                mCallDataMap.remove(callData.getTelecomCallId());
                mConfCallsMap.remove(deviceId);
                mIdToCallMap.remove(callData.getCallId());
                stopCallDurationTimer();
                mCurrentActiveCallId = PhoneServiceConstants.CURRENT_ACTIVE_CALL_ID_RESET;
                status = true;
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_REMOVE_CALLDATA_OF_DISCONNECTED_DEVICE_STATUS,
                status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "status " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function which returns call list to handle audio based on status
     * @return callData: callData list
     */
    private List<CallData> getCallListForAudio() {
        TraceLog.entryLog();
        // CACDF-30241 - mCallDataMap contains all the call details from telecom manager.
        // getCallListForHmi returns filtered call list.
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, callDataList.toString());
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_LIST_FOR_AUDIO, callDataList.toString());
        TraceLog.exitLog();
        return callDataList;
    }

    /**
     * @brief Function which returns call list to be displayed in HMI based on status
     * @return List&lt;CallData&gt; : callData list
     */
    public List<CallData> getCallListForHmi() {
        TraceLog.entryLog();
        List<CallData> callList = new ArrayList<>();
        updateAudioStatusMap(null, PhoneServiceConstants.DEFAULT_AUDIO_STATE, false);
        List<String> audioUpdatedDevices = new ArrayList<>(mAudioDataMap.keySet());
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_LIST_FOR_HMI_AUDIO_DATA_MAP, mAudioDataMap.size(),
                LOG_AUDIO_MAP + mAudioDataMap);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                LOG_AUDIO_MAP + mAudioDataMap);
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        updateCallStatusMap(callDataList);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "updatecallstatusmap");
        String incomingCallDeviceId = checkIncomingCallAvailable(callDataList);
        CallData incomingCallData = getIncomingCallData(callDataList);

        boolean isCallOnBothPhones = isCallAvailableOnBothPhones(callDataList, true);
        String incomingCallTelecomId = PhoneConstants.EMPTY_STRING;
        if (incomingCallData != null) {
            incomingCallTelecomId = incomingCallData.getTelecomCallId();
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "incomingCallTelecomId " + incomingCallTelecomId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isCallOnBothPhones " + isCallOnBothPhones);
        if (!isCallOnBothPhones && mDeviceMapOnIncoming.get(incomingCallTelecomId) != null) {
            mDeviceMapOnIncoming.remove(incomingCallTelecomId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Details removed from map when no call " + incomingCallTelecomId);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REMOVE_MAP_NO_CALL, incomingCallTelecomId);
        }
        for (CallData callData : callDataList) {
            if (callData != null) {
                boolean isConnected = isDeviceConnected(callData);
                boolean isDeviceEnabled = true;
                if (incomingCallDeviceId != null
                        && !incomingCallDeviceId.isEmpty() && incomingCallData != null
                        && skipCallDetails(callData, incomingCallDeviceId, incomingCallData)) {
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_LIST_FOR_HMI_CALL_DATA_SKIPPED,
                            callData.getCallId());
                    continue;
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_INCOMING_CALL_DATA_NULL);
                }
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_GET_CALL_LIST_FOR_HMI_CALL_DATA,
                        callData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                .PHONE_SERVICE_CSM_GET_CALL_LIST_FOR_HMI_CALL_DATA,
                        "callNum and callName: " + callData.callDataValues(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                        + callData.callDataValues());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData " + callData.toString());
                if (callData.getIsConference()
                        || !availableInConfMap(callData)) {

                    // To check call is available on both phones.
                    if (isCallAvailableOnBothPhones(callDataList, false)) {
                        int callStatus = callData.getCallStatus();
                        if (callStatus == CallData.CALL_STATE_INCOMING) {
                            if (isConnected && isDeviceEnabled) {
                                if (isValid(callData)) {
                                    callList.add(callData);
                                }
                            }
                        } else if (callStatus == CallData.CALL_STATE_TERMINATED) {
                            if (mNotifiedCallList != null
                                    && mNotifiedCallList.get(callData.getTelecomCallId()) != null) {
                                if (isConnected && isDeviceEnabled) {
                                    callList.add(callData);
                                }
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mNotifiedCallList "
                                        + mNotifiedCallList);
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFIED_CALLLIST,
                                        mNotifiedCallList.toString());
                                if (isAllNotifiedCallsEnded(callData)
                                        || isNotifiedIncomingEndedWithPrivateMode(callData)) {
                                    if (!mPhoneServiceManager.isAndroidAutoProjectionActive()
                                            && !mPhoneServiceManager.isCarPlayProjectionActive()) {
                                        showPopUpOnNewCallAdded(callData, callDataList);
                                    } else {
                                        sLogerInstance.warn(PhoneServiceLogIds
                                                .PHONE_SERVICE_CSM_PROJECTION_ACTIVE_CALL_END);
                                    }
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "Entered Show Popup ");
                                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ENTERED_SHOW_POPUP);
                                }
                            }
                        } else {
                            String deviceId = callData.getDeviceId();

                            // To check device Audio connected or disconnected.
                            if (mAudioDataMap != null && mAudioDataMap.get(deviceId) != null
                                    && mAudioDataMap.get(deviceId)
                                    != PhoneServiceConstants.STATE_AUDIO_CONNECTED) {

                                boolean isValidCallAndAudioConnectedInHeadUnit
                                        = isValidCallAndAudioConnectedInHeadUnit(audioUpdatedDevices);

                                // If no device audio is connected then call list is updated
                                // with recently audio updated device.
                                if (!isValidCallAndAudioConnectedInHeadUnit && deviceId != null
                                        && deviceId.equals(mLastNotifiedAudioDevice)) {
                                    if (isConnected && isDeviceEnabled) {
                                        callList.add(callData);
                                    }
                                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LAST_AUDIO_UPDATED_DEVICE,
                                            mLastNotifiedAudioDevice,
                                            "LastAudioUpdatedDevice : " + mLastNotifiedAudioDevice);
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "LastAudioUpdatedDevice : "
                                                    + mLastNotifiedAudioDevice);
                                }
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_AUDIO_IN_HU,
                                        isValidCallAndAudioConnectedInHeadUnit,
                                        "isAudioConnectedInHu : " + isValidCallAndAudioConnectedInHeadUnit);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "isAudioConnectedInHu : " + isValidCallAndAudioConnectedInHeadUnit);

                            } else {
                                if (mAudioDataMap != null && mAudioDataMap.get(deviceId) != null
                                        && mAudioDataMap.get(deviceId)
                                        == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "CallAddedtoLIst : " + callData.getCallId());
                                    if (isConnected && isDeviceEnabled) {
                                        callList.add(callData);
                                    }
                                } else {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mAudioDataMap is null");
                                    sLogerInstance.warn(PhoneServiceLogIds
                                                    .PS_CSM_GET_CALL_LIST_FROM_HMI_AUDIO_DATA_MAP_IS_NULL);
                                }
                            }
                        }
                    } else if (isIncomingCallOnBothPhones(callDataList, false)) {
                        // Call details will be added if incoming calls are available on both phones.
                        long activeCallCount = getActiveCallCount();
                        int callStatus = callData.getCallStatus();
                        if (isConnected && isDeviceEnabled) {
                            if (callStatus == CallData.CALL_STATE_INCOMING) {
                                if (isValid(callData)) {
                                    callList.add(callData);
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "CallAddedToList : " + callData.getCallId());
                                }
                            }
                            if (callStatus != CallData.CALL_STATE_INCOMING
                                    && callStatus != CallData.CALL_STATE_TERMINATED
                                    && activeCallCount == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "ActiveCallAddedToList : " + callData.getCallId());
                                callList.add(callData);
                            } else {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "activeCallCount : " + activeCallCount);
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Device not enabled");
                            sLogerInstance.warn(PhoneServiceLogIds
                                    .PS_CSM_GET_CALL_LIST_FROM_HMI_DEVICE_NOT_ENABLED);
                        }
                    } else {
                        sLogerInstance.info(PhoneServiceLogIds
                                .PHONE_CALL_STATE_MANAGER_GET_CALL_LIST_FOR_HMI_SINGLE_CALL);
                        if (isConnected && isDeviceEnabled) {
                            callList.add(callData);
                        }
                    }

                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds
                        .PHONE_CALL_STATE_MANAGER_GET_CALL_LIST_FOR_HMI_CALL_DATA_NULL);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_LIST_FOR_HMI_CALL_LIST_SIZE,
                callList.size());
        TraceLog.log(PhoneServiceConstants.TAG, "callList.size() "
                + callList.size());
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DATA_MAP, mCallDataMap.size());
        TraceLog.log(PhoneServiceConstants.TAG, "mCallDataMap.size() "
                + mCallDataMap.size());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList "
                + callList);
        if (callList == null || callList.isEmpty() || !isCheckIncomingCallAvailable(callList)) {
            isCheckIncomingCallOpen(callList);
        }
        if (isLastIncomingCallStatusChanged(callList)) {
            closeIncomingCallPopup(callList);
        }
        mCallDataList = callList;

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "added to hmi callList is " + callList);
        TraceLog.exitLog();
        return callList;
    }

    /**
     * @brief Function to set deviceId and call status to a map
     * @param callDataList : Current calls list.
     */
    private void updateCallStatusMap(List<CallData> callDataList) {
        TraceLog.entryLog();
        Map<String, String> callStatus = new ConcurrentHashMap<>();
        List<String> deviceIdList = getHfpConnectedDeviceIdList();
        //CACSS-12104 :Updating Map for API IUserDataManager
        if (!deviceIdList.isEmpty()) {
            if (callDataList != null && !callDataList.isEmpty()) {
                for (String deviceId : deviceIdList) {
                    String status = getCallDataStatusMap(deviceId, callDataList);
                    callStatus.put(deviceId, status);
                }
            } else {
                for (String deviceId : deviceIdList) {
                    callStatus.put(deviceId, PhoneServiceConstants.CALL_STATUS_IDLE);
                }
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "calldatalist not null" + callStatus.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "status_updateCallStatusMap_deviceIdList_null");
        }
        if (mPhoneServiceManager != null) {
            mPhoneServiceManager.setDevicePhoneCallStatusMap(callStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "status_updateCallStatusMap_mPhoneServiceManager_null");
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CALL_STATUS_MAP,
                callStatus.toString());
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CALL_STATUS_MAP_DEVICE_ID,
                deviceIdList.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get converted call status of each device according to state
     * @param deviceId : device id.
     * @param callDataList : Current calls list
     * @return String : call status
     */
    private String getCallDataStatusMap(String deviceId, List<CallData> callDataList) {
        TraceLog.entryLog();
        String status;
        List<Integer> callstatus = new ArrayList<>();
        //CACSS-12104 :Adding call status based on device id and call termination status
        if (deviceId != null) {
            for (CallData callData:callDataList) {
                if (deviceId.equals(callData.getDeviceId())
                        && !(callData.getCallStatus() == CallData.CALL_STATE_TERMINATED)) {
                    callstatus.add(callData.getCallStatus());
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CONVERTED_CALL_STATUS_LIST,
                    callstatus.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "getCallDataStatus_deviceId_null");
        }
        if (!callstatus.isEmpty()) {
            if (callstatus.contains(CallData.CALL_STATE_INCOMING)
                    && (callstatus.contains(CallData.CALL_STATE_ACTIVE)
                    || callstatus.contains(CallData.CALL_STATE_HOLD))) {
                status = PhoneServiceConstants.CALL_STATUS_WAITING;
            } else if (callstatus.contains(CallData.CALL_STATE_DIALING)
                    && (callstatus.contains(CallData.CALL_STATE_ACTIVE)
                    || callstatus.contains(CallData.CALL_STATE_HOLD))) {
                status = PhoneServiceConstants.CALL_STATUS_DIALING;
            } else if (callstatus.contains(CallData.CALL_STATE_ACTIVE)
                    && callstatus.contains(CallData.CALL_STATE_HOLD)) {
                status = PhoneServiceConstants.CALL_STATUS_ACTIVE;
            } else {
                status = convertCallStatusToString(callstatus.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO));
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "getCallDataStatus_callStatus_empty");
            status = PhoneServiceConstants.CALL_STATUS_IDLE;
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CONVERTED_CALL_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to get HFP connected device list.
     * @return List : connected device list.
     */
    private List<String> getHfpConnectedDeviceIdList() {
        TraceLog.entryLog();
        List<String> deviceIdList = new ArrayList<>();
        if (mPhoneServiceManager != null) {
            Map<String, Integer>  deviceProfileMap = mPhoneServiceManager.getDeviceProfileMap();
            if (deviceProfileMap != null
                    && deviceProfileMap.size() > PhoneServiceConstants.SIZE_ZERO) {
                for (String deviceId : deviceProfileMap.keySet()) {
                    if (deviceProfileMap.get(deviceId)
                            == PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE) {
                        deviceIdList.add(deviceId);
                    }
                }
            }
        }
        TraceLog.exitLog();
        return deviceIdList;
    }

    /**
     * @brief Function to get converted call status of each call
     * @return String : call status.
     */
    public String convertCallStatusToString(int callStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "convertCallStatusToString callStatus " + callStatus);
        String status;
        switch (callStatus) {
            case CallData.CALL_STATE_DIALING:
                status = PhoneServiceConstants.CALL_STATUS_DIALING;
                break;
            case CallData.CALL_STATE_ACTIVE:
                status = PhoneServiceConstants.CALL_STATUS_ACTIVE;
                break;
            case CallData.CALL_STATE_INCOMING:
                status = PhoneServiceConstants.CALL_STATUS_RINGING;
                break;
            case CallData.CALL_STATE_HOLD:
                status = PhoneServiceConstants.CALL_STATUS_HOLD;
                break;
            default:
                status = PhoneServiceConstants.CALL_STATUS_IDLE;
                break;
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_GET_CALL_STATUS, status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "convertCallStatusToString status " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check incoming call is available or not.
     * @param callData : Current call data.
     * @return boolean : return true if incoming call exist.
     */
    private boolean isValid(CallData callData) {
        TraceLog.entryLog();
        boolean isValidStatus = false;
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        int count = getIncomingCallCount(callDataList);
        if (!callDataList.isEmpty()) {
            if (count == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                isValidStatus = true;
            } else if (count == PhoneServiceConstants.COUNT_TWO) {
                if (mNotifiedCallList.containsKey(callData.getTelecomCallId())) {
                    isValidStatus = true;
                } else {
                    isValidStatus = false;
                }
            } else {
                TraceLog.log(PhoneServiceConstants.TAG, "callList size greater");
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_IS_VALID_CALLCOUNT_GREATER_THAN_TWO);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call list is null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_LIST_IS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isValidstatus"
                + isValidStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CALL_LIST_IS_VALID, isValidStatus);
        TraceLog.exitLog();
        return isValidStatus;
    }

    /**
     * @brief Method to get incoming call count.
     * @param callDataList : Current calls list.
     * @return count : return count of incoming call
     */
    private int getIncomingCallCount(List<CallData> callDataList) {
        TraceLog.entryLog();
        int count = PhoneServiceConstants.COUNT_ZERO;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null
                        && callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    count++;
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CallDataList is null");
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_CSM_CALLLIST_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "incoming call count"
                + count);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_INCOMING_CALL_COUNT, count);
        TraceLog.exitLog();
        return count;
    }

    /**
     * @brief Method to setCallDataDeviceName after pbap downloaded
     * @param pbapDeviceId : represent device ID
     * @return boolean : notifyStatus as true if pbap deviceid equal for Calldeviceid
     */
    public boolean setCallContactNameForPbapDevice(String pbapDeviceId) {
        TraceLog.entryLog();
        boolean notifyStatus = false;
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        if (!callDataList.isEmpty() && pbapDeviceId != null) {
            for (CallData callData : callDataList) {
                if (callData != null && pbapDeviceId.equals(callData.getDeviceId())) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_CSM_SET_CONTACTNAME_AND_ID);
                    notifyStatus = true;
                    setContactNameAndContactId(callData);
                    mCallDataMap.put(callData.getTelecomCallId(), callData);
                } else {
                    TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                            "pbapdeviceid not equal for Calldeviceid");
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CallDataList is null");
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_CSM_CALLLIST_NULL);
        }
        TraceLog.exitLog();
        return notifyStatus;
    }

    /**
     * @brief Method to get notified calllist
     * @return List&lt;CallData&gt; : callData list
     */
    @Nullable
    public List<CallData> getNotifiedCallList() {
        TraceLog.entryLog();
        if (mCallDataList != null) {
            sLogerInstance.info(PhoneServiceLogIds
                    .PHONE_SERVICE_CSM_GET_NOTIFIED_CALLLIST, mCallDataList.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PS CSM getNotifiedCallList mCallDataList :"
                    + mCallDataList.toString());
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CSM_GET_NOTIFIED_CALLLIST_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PS CSM getNotifiedCallList is null");
        }
        TraceLog.exitLog();
        return mCallDataList;
    }

    /**
     * @brief Method to get call id from incoming accept or reject
     * @param callData : call data
     */
    private boolean availableInConfMap(CallData callData) {
        TraceLog.entryLog();
        boolean isAvailable = false;
        if (callData != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_IS_AVAILABLE_CALLDATA, callData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_CSM_IS_AVAILABLE_CALLDATA,
                    "callNum and callName: " + callData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                    + callData.callDataValues());
            if (mConfCallsMap.containsKey(callData.getDeviceId())) {
                if (mConfCallsMap.get(callData.getDeviceId()) != null) {
                    isAvailable = mConfCallsMap.get(callData.getDeviceId()).get(callData.getTelecomCallId()) != null;
                } else {
                    isAvailable = false;
                    TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "avaiableInConfMap:calldata value null");
                }
            } else {
                isAvailable = false;
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "avaiableInConfMap:calldata not in map");
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_DATA_NOT_AVAILABLE_IN_MAP);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "avaiableInConfMap calldata is null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_DATA_NULL);
        }
        TraceLog.log(PhoneServiceConstants.TAG, "mConfCallsMap isAvailable "
                + isAvailable);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_IS_AVAILABLE, isAvailable);
        TraceLog.exitLog();
        return isAvailable;
    }


    /**
     * @brief Method to get call id from incoming accept or reject
     * @param callDataList : call data list.
     */
    private void closeIncomingCallPopup(List<CallData> callDataList) {
        TraceLog.entryLog();
        CallData incomingCallData = null;
        TraceLog.log(PhoneServiceConstants.TAG,
                LOG_SEND_BROADCAST);
        for (CallData callData : callDataList) {
            if (callData.getCallId() == mLastIncomingCallId && callData.getCallStatus()
                    != CallData.CALL_STATE_INCOMING) {
                incomingCallData = callData;
                sendBroadCastToCloseIncomingCallPopup(incomingCallData);
                //mLastIncomingCallId is reset as fix for CACDF:132136. Not to resend the id multiple times to HMI side
                mLastIncomingCallId = PhoneServiceConstants.CURRENT_ACTIVE_CALL_ID_RESET;
                TraceLog.log(PhoneServiceConstants.TAG, "mLastIncomingCallId is reset");
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LAST_INCOMING_CALL_D_IS_RESET);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CLOSE_INCOMING_CALL_POPUP_SEND_BROADCAST_TO_CLOSE);
        TraceLog.log(PhoneServiceConstants.TAG,
                LOG_SEND_BROADCAST);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the last incoming call status is changed.
     * @param callDataList : call data list.
     * @return boolean : status of last incoming call.
     */
    private boolean isLastIncomingCallStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        boolean notifyStatus = false;
        if (callDataList.isEmpty()) {
            mIncomingCallPopupCloseStatus.clear();
        } else {
            Optional<CallData> matchedCallDataOptional =  callDataList
                    .stream()
                    .filter(callData -> callData.getCallId() == mLastIncomingCallId)
                    .filter(callData -> callData.getCallStatus() != CallData.CALL_STATE_INCOMING)
                    .findFirst();

            CallData callData = matchedCallDataOptional.orElse(null);

            if (callData != null) {
                TraceLog.log(PhoneServiceConstants.TAG,
                        "isLastIncomingCallStatusChanged callData" + callData.getCallId());
                if (mIncomingCallPopupCloseStatus.get(callData.getCallId()) == null) {
                    mIncomingCallPopupCloseStatus.put(callData.getCallId(), false);

                } else {
                    mIncomingCallPopupCloseStatus.put(callData.getCallId(), true);
                }
                if (!mIncomingCallPopupCloseStatus.get(callData.getCallId())) {
                    notifyStatus = true;
                } else {
                    notifyStatus = false;
                }

            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALLDATA_NULL);
                sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CSM_LASTINCOMIMG_CALL_STATUS_CHANGED_CALLDATA_NULL);
            }
        }

        TraceLog.log(PhoneServiceConstants.TAG, "isLastIncomingCallStatusChanged" + notifyStatus);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LAST_INCOMING_CALL_STATUS_CHANGED,
                notifyStatus);
        TraceLog.exitLog();
        return notifyStatus;
    }

    /**
     * @brief Function used to check whether incoming call available
     * @param callList : call data list.
     * @return isIncomingCallStatus : incoming call availble status
     */
    private boolean isCheckIncomingCallAvailable(List<CallData> callList) {
        TraceLog.entryLog();
        boolean isIncomingCallStatus = false;
        for (CallData callData : callList) {
            if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                isIncomingCallStatus = true;
                break;
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_CALL_IS_INCOMING_CALL_AVAILABLE,
                isIncomingCallStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isIncomingCallStatus : "
                + isIncomingCallStatus);
        TraceLog.exitLog();
        return isIncomingCallStatus;
    }

    /**
     * @brief Function which returns all notified calllist ended
     */
    private boolean isAllNotifiedCallsEnded(CallData callData) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (!((mNotifiedCallList.get(callData.getTelecomCallId()) == null)
                || ((mNotifiedCallList.get(callData.getTelecomCallId()).getCallId()
                == callData.getCallId() && (mNotifiedCallList.get(callData.getTelecomCallId())
                .getCallStatus() == CallData.CALL_STATE_INCOMING))
                || (mNotifiedCallList.get(callData.getTelecomCallId())
                .getCallStatus() == CallData.CALL_STATE_TERMINATED))));
    }

    /**
     * @brief Function which returns true if incoming call ended when notified call contain incoming
     */
    private boolean isNotifiedIncomingEndedWithPrivateMode(CallData callData) {
        TraceLog.entryLog();
        boolean isNonIncomingCallPrivateStatus = isNonIncomingCallInPrivate();
        boolean isNotifiedCallDataCheck = notifiedCallDataContainsOnlyIncoming(callData);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isNonIncomingCallInPrivate() : "
                + isNonIncomingCallPrivateStatus + "notifiedCallDataContainsOnlyIncoming :"
                + isNotifiedCallDataCheck);
        sLogerInstance.info(PhoneServiceLogIds.PS_ISNOTIFIED_INCOMINGCALL_IN_PRIVATE,
                isNonIncomingCallPrivateStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFIED_CALL_CONTAIN_ONLY_INCOMING,
                isNotifiedCallDataCheck);
        TraceLog.exitLog();
        return (isNonIncomingCallPrivateStatus && isNotifiedCallDataCheck);
    }

    /**
     * @brief Function which returns notified incoming calldata.
     * @return CallData : incomingData
     */
    private CallData notifiedIncomingData() {
        TraceLog.entryLog();
        CallData incomingData = null;
        if (!mNotifiedCallList.isEmpty()) {
            List<CallData> callDataList = new ArrayList<>(mNotifiedCallList.values());
            for (CallData notifiedData : callDataList) {
                if (notifiedData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    incomingData = notifiedData;
                    break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "notifiedCallList is empty");
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_CSM_NOTIFIED_INCOMING_DATA_NOTIFIED_CALLLIST_NULL);
        }
        if (incomingData != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "incomingData.toString() : "
                    + incomingData.toString());
            sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFIED_INCOMING_CALLDATA,
                    incomingData.toString());
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_INCOMING_DATA_NULL);
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_NOTIFIED_INCOMING_DATA_NULL);
        }
        TraceLog.exitLog();
        return incomingData;
    }

    /**
     * @brief Function which returns notified incoming calldata.
     * @return boolean : status
     */
    private boolean notifiedCallDataContainsOnlyIncoming(CallData callData) {
        TraceLog.entryLog();
        boolean status = false;
        CallData incomingData = notifiedIncomingData();
        if (incomingData != null && incomingData.getCallId() == callData.getCallId()) {
            String incomingDeviceId = incomingData.getDeviceId();
            status = true;
            if (!mNotifiedCallList.isEmpty()) {
                List<CallData> callDataList = new ArrayList<>(mNotifiedCallList.values());
                for (CallData notifiedData : callDataList) {
                    if (incomingDeviceId.equals(notifiedData.getDeviceId())
                            && notifiedData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                        status = false;
                        break;
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_INCOMING_DATA_NULL);
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_CSM_NOTIFICATION_CONTAINS_ONLY_INCOMING_CALLDATA_IS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifiedCallDataContainsOnlyIncoming status: "
                + status);
        sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFIED_INCOMING_CALLDATA_CONTAIN_ONLY_INCOMING,
                status);
        TraceLog.exitLog();
        return (status);
    }

    /**
     * @brief Function checking notified non incoming calls in private mode
     * @return boolean : status
     */
    private boolean isNonIncomingCallInPrivate() {
        TraceLog.entryLog();
        boolean status = false;
        CallData incomingData = notifiedIncomingData();
        if (incomingData != null) {
            String incomingDeviceId = incomingData.getDeviceId();
            status = true;
            if (!mNotifiedCallList.isEmpty()) {
                List<CallData> callDataList = new ArrayList<>(mNotifiedCallList.values());
                for (CallData notifiedData : callDataList) {
                    if (!(incomingDeviceId.equals(notifiedData.getDeviceId()))
                            && notifiedData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                        status = false;
                        break;
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_INCOMING_DATA_NULL);
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_CSM_NON_INCOMING_IN_PRIVATE_CALLDATA_IS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isNonIncomingCallInPrivate status : "
                + status);
        sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFIED_NON_INCOMING_CALL_IN_PRIVATE,
                status);
        TraceLog.exitLog();
        return (status);
    }

    /**
     * @brief Method to check any device audio is connected to Head Unit and has a valid call.
     * @param audioMapValues : Connected devices audio states.
     * @return boolean: return true when any connected device audio in Head Unit otherwise false.
     */
    private boolean isValidCallAndAudioConnectedInHeadUnit(List<String> audioMapValues) {
        TraceLog.entryLog();
        boolean isCallInAudioConnectedDevice = false;
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());

        String audioConnectedDevice = PhoneServiceConstants.STRING_EMPTY;
        for (String deviceId : audioMapValues) {
            if (mAudioDataMap.get(deviceId) == PhoneServiceConstants.DEVICE_AUDIO_STATE) {
                audioConnectedDevice = deviceId;
                break;
            }
        }
        for (CallData callData : callDataList) {
            if (callData != null) {
                if (audioConnectedDevice.equals(callData.getDeviceId())
                        && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                        || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                        || callData.getCallStatus() == CallData.CALL_STATE_HOLD)) {
                    isCallInAudioConnectedDevice = true;
                    break;
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_CALLDATA_NULL);
                sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CSM_VALID_AND_AUDIO_CONNECTED_CALLDATA_IS_NULL);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_AUDIO_IN_HEAD_UNIT, isCallInAudioConnectedDevice,
                LOG_AUDIO_HEADUNIT + isCallInAudioConnectedDevice);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                LOG_AUDIO_HEADUNIT + isCallInAudioConnectedDevice);
        TraceLog.exitLog();
        return isCallInAudioConnectedDevice;
    }

    /**
     * @brief Method to get incomingcall available device
     * @param callDataList : call data list
     * @return String : Device id of incoming call available device.
     */
    private String checkIncomingCallAvailable(List<CallData> callDataList) {
        TraceLog.entryLog();
        String incomingCallDeviceId = PhoneServiceConstants.EMPTY_STRING;
        int count = getIncomingCallCount(callDataList);
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData data : callDataList) {
                if (data != null
                        && data.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    if (count == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                        incomingCallDeviceId = data.getDeviceId();
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "incomingCallDeviceId: "
                                + incomingCallDeviceId);
                    } else if (count == PhoneServiceConstants.COUNT_TWO && mNotifiedCallList != null
                            && mNotifiedCallList.containsKey(data.getTelecomCallId())) {
                        // In case of multiple incoming call, device id will update with respect to
                        // incoming call available device.
                        incomingCallDeviceId = mNotifiedCallList.get(data.getTelecomCallId()).getDeviceId();
                    } else {
                    //Do nothing.
                    }

                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_INCOMING_CALL_AVAILABLE, incomingCallDeviceId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Incoming call available"
                            + incomingCallDeviceId);
                    break;
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_STATE_IS_NOT_INCOMING);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CallList is empty");
            sLogerInstance.warn(PhoneServiceLogIds
                    .CSM_CICA_CALLLIST_NULL);
        }
        TraceLog.exitLog();
        return incomingCallDeviceId;

    }

    /**
     * @brief Method to check whether the audio request is doing for valid call
     * @param callDataList : call data list
     * @param deviceId : audio state changed device ID
     * @return Boolean : return true when audio requesting for valid call
     */
    private Boolean isAudioChangedForValidDevice(List<CallData> callDataList, String deviceId) {
        TraceLog.entryLog();
        Boolean isValid = false;
        if (callDataList != null) {
            for (CallData data : callDataList) {
                if (data != null && deviceId != null && deviceId.equals(data.getDeviceId())
                        && data.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                    // DeviceID is will be valid If audio state changed for a call available in HU
                    isValid = true;
                    sLogerInstance.info(PhoneServiceLogIds.CSM_IS_AUDIO_REQUEST_FOR_VALID_DEVICE, isValid);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "device id is valid "
                            + isValid);
                    break;
                } else {
                    isValid = false;
                    sLogerInstance.warn(PhoneServiceLogIds.CSM_IS_AUDIO_REQUEST_FOR_INVALID_DEVICE);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CallList is empty");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_IACFVD_CALLLIST_NULL);
        }
        TraceLog.exitLog();
        return isValid;
    }

    /**
     * @brief Method to send audio request based on InterruptId value
     * @param lastInterruptId : last interrupted ID
     * @param latestInterruptId : latest interrupted ID
     */
    private void abandonAudioRequest(int lastInterruptId, int latestInterruptId) {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (phoneAudioManager != null) {
            if (latestInterruptId != PhoneServiceConstants.INVALID_VALUE) {
                // If latestInterruptId is valid and Audio is disconnected,
                // reset latestInterruptId.
                phoneAudioManager.setLatestInterruptSourceId(PhoneServiceConstants
                        .INVALID_VALUE);
                sLogerInstance.info(PhoneServiceLogIds
                        .CSM_ASC_DISCONNECT_WITH_LATEST_SOURCE_ID);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "abandonAudioRequest disconnected");
            } else if (latestInterruptId == PhoneServiceConstants.INVALID_VALUE
                    && lastInterruptId != PhoneServiceConstants.INVALID_VALUE) {
                // If already audio interrupted, need to stop audio request
                phoneAudioManager.abandonAudioOnCallTransferred();
                sLogerInstance.info(PhoneServiceLogIds
                        .CSM_ASC_DISCONNECT_WITH_STOP_INTERRUPT_CALL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "abandonAudioRequest disconnected with stop interrupt call");
            } else {
                sLogerInstance.info(PhoneServiceLogIds
                        .CSM_ASC_AUDIO_DISCONNECTED_BUT_INVALID_CASE);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "abandonAudioRequest disconnected but invalid case");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                    .CSM_AAR_PHONE_AUDIO_MANAGER_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "phoneAudioManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get incomingcall data
     * @param callDataList : call data list
     * @return incomingCallData : CallData of incoming call.
     */
    private CallData getIncomingCallData(List<CallData> callDataList) {
        CallData incomingCallData = null;
        int count = 0;
        count = getIncomingCallCount(callDataList);
        for (CallData data : callDataList) {
            if (data != null && data.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                if (count == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                    incomingCallData = data;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "incomingCallData: "
                            + incomingCallData);
                } else if (count == PhoneServiceConstants.COUNT_TWO
                        && mNotifiedCallList != null && mNotifiedCallList.containsKey(data.getTelecomCallId())) {
                    incomingCallData = mNotifiedCallList.get(data.getTelecomCallId());
                } else {
                    //Do nothing.
                }

                break;
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_STATE_IS_NOT_INCOMING);
            }
        }
        return incomingCallData;

    }


    /**
     * @brief Function used to exclude call details to HMI
     * @param callData : Call details of the call
     * @return boolean : True for exclude.
     */
    private boolean skipCallDetails(CallData callData, String incomingCallDeviceId, CallData incomingCallData) {
        boolean skipCall = false;
        String disconnectedDeviceId = mDeviceMapOnIncoming.get(incomingCallData.getTelecomCallId());
        if (callData != null) {
            String deviceId = callData.getDeviceId();
            if (incomingCallDeviceId != null && !incomingCallDeviceId.equals(deviceId)) {
                if (disconnectedDeviceId == null) {
                    skipCall = true;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceIdOnIncoming null");
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SKIP_CALL_DATA_DEVICE_DATA_NULL);
                }
                //CACDF-123363 : If a call is available on same device in which incoming call is
                //accepted (active) then that calldata should be notified to HMI,not include in skipcall
                if (mAcceptedCallData != null && mAcceptedCallData.getDeviceId() != null
                        && mAcceptedCallData.getDeviceId().equals(deviceId)) {
                    skipCall = false;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "AcceptedCallData present");
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SKIP_CALL_DATA_ACCEPT_CALLDATA_PRESENT);
                }
                if (mAudioDataMap.get(deviceId)
                        == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                    skipCall = false;
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SKIP_CALL_DATA_DEVICE_ID_AUDIO_IN_MAP);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceIdOnIncoming in audiomap");
                } else {
                    if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                            && mNotifiedCallList.containsKey(callData.getTelecomCallId())) {
                        skipCall = false;
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOT_SKIP_CALL_TERMINATED);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " terminated call not skipped");
                    }
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SKIP_CALL_DATA, callData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CSM_SKIP_CALL_DATA,
                    "callNum and callName: " + callData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                    + callData.callDataValues());
        } else {
            TraceLog.log(PhoneServiceConstants.TAG,
                    "callDataList is null or callData is null");
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SKIP_CALL_DATA_CALLDATA_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "call" + callData);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "skipCall" + skipCall);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SKIP_CALL, skipCall);
        return skipCall;
    }


    /**
     * @brief Function used to show PU0047
     * @param callDataEnded : Contains the call data of terminated call
     * @param callDataList : Contains the call detail list
     */
    private void showPopUpOnNewCallAdded(CallData callDataEnded, List<CallData> callDataList) {
        TraceLog.entryLog();
        boolean isOtherCallAvailableOnPhoneOne = false;
        boolean isPrivateCallAvailableOnPhoneTwo = false;
        CallData secondPhoneActiveCallData = null;
        CallData secondPhoneHoldCallData = null;
        List<CallData> callList = createCallList(callDataList);
        for (CallData callData : callList) {
            if (callData != null && callDataEnded != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData in loop" + callData.toString());
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_CALL_DATA,  callData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                        .PS_CALL_DATA_NAME_AND_NUM, callData.callDataValues(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                        + callData.callDataValues());
                if (callData.getDeviceId() != null
                        && callDataEnded.getDeviceId() != null
                        && callData.getDeviceId().equals(callDataEnded.getDeviceId())) {
                    if (callData.getCallId() != (callDataEnded.getCallId())) {
                        isOtherCallAvailableOnPhoneOne = true;
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "isOtherCallAvailableOnPhoneOne "
                                        + isOtherCallAvailableOnPhoneOne);
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_IN_PHONE_ONE,
                                isOtherCallAvailableOnPhoneOne);
                    } else {
                        //do nothing
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            LOG_AUDIO_DATAMAP
                                    + mAudioDataMap);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "mAudioDataMap.get(callData.getDeviceId()) "
                                    + mAudioDataMap.get(callData.getDeviceId()));
                    if ((callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD)
                            && (mAudioDataMap == null || mAudioDataMap.get(callData.getDeviceId()) == null
                            || (mAudioDataMap.get(callData.getDeviceId())
                            != PhoneServiceConstants.STATE_AUDIO_CONNECTED))) {
                        isPrivateCallAvailableOnPhoneTwo = true;
                        if (mAcceptedCallData == null) {
                            isPrivateCallAvailableOnPhoneTwo = true;
                        } else if (mAcceptedCallData != null
                                && callData.getCallId() == mAcceptedCallData.getCallId()) {
                            isPrivateCallAvailableOnPhoneTwo = false;
                        } else {

                            //Do nothing.
                        }
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "isPrivateCallAvailableOnPhoneTwo "
                                        + isPrivateCallAvailableOnPhoneTwo);
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_IN_PHONE_TWO,
                                isOtherCallAvailableOnPhoneOne);
                        if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                            secondPhoneActiveCallData = callData;
                        } else {
                            secondPhoneHoldCallData = callData;
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALLDATA_NULL);
                sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CSM_SHOW_POPUP_ON_NEW_CALL_CALLDATA_IS_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isOtherCallAvailableOnPhone :"
                        + isOtherCallAvailableOnPhoneOne + "isPrivateCallAvailableOnPhoneTwo :"
                + isPrivateCallAvailableOnPhoneTwo);
        if (!isOtherCallAvailableOnPhoneOne && isPrivateCallAvailableOnPhoneTwo
                && callDataEnded != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "secondPhoneActiveCallData :"
                    + secondPhoneActiveCallData + "secondPhoneHoldCallData " + secondPhoneHoldCallData);
            boolean projectionActive;
            boolean projectionRequestOngoing;
            if (secondPhoneActiveCallData != null) {
                if (mLastBroadcastCallData == null || (mLastBroadcastCallData != null
                        && mLastBroadcastCallData.getCallId() != callDataEnded.getCallId())) {
                    String deviceId = secondPhoneActiveCallData.getDeviceId();
                    if (deviceId != null) {
                        projectionActive = mPhoneServiceManager
                                .isProjectionActive(deviceId);
                        projectionRequestOngoing = mPhoneServiceManager
                                .isProjectionRequestOngoing(deviceId);
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJECTION_ACTIVE_CALL,
                                projectionActive);
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJECTION_REQUEST_ONGOING_ACTIVE_CALL,
                                projectionRequestOngoing);
                        if (!projectionActive && !projectionRequestOngoing) {
                            mLastBroadcastCallData = callDataEnded;
                            checkAudioConnect(secondPhoneActiveCallData);
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PROJECTIVE ACTIVE call"
                                    + projectionActive + "projection request " + projectionRequestOngoing);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "secondPhoneActiveCallData and mLastBroadcastCallData equal"
                                    + secondPhoneActiveCallData);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "mLastBroadcastCallData"
                                    + mLastBroadcastCallData);
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_LAST_BROADCAST_CALLDATA,
                            mLastBroadcastCallData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PHONE_SERVICE_CALL_LAST_BROADCAST_PRSNL_DATA,
                            mLastBroadcastCallData.callDataValues(), Log.INFO);
                }

                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "secondPhoneActiveCallData: "
                                + secondPhoneActiveCallData);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_TWO_ACTIVE,
                        secondPhoneActiveCallData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_CALL_TWO_ACTIVE_PRSNL_DATA,
                        secondPhoneActiveCallData.callDataValues(), Log.INFO);
            } else if (secondPhoneHoldCallData != null) {
                if (mLastBroadcastCallData == null || (mLastBroadcastCallData != null
                        && mLastBroadcastCallData.getCallId() != callDataEnded.getCallId())) {
                    String deviceId = secondPhoneHoldCallData.getDeviceId();
                    if (deviceId != null) {
                        projectionActive = mPhoneServiceManager
                                .isProjectionActive(deviceId);
                        projectionRequestOngoing = mPhoneServiceManager
                                .isProjectionRequestOngoing(deviceId);
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJECTION_ACTIVE_HOLD_CALL,
                                projectionActive);
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJECTION_REQUEST_ONGOING_HOLD_CALL,
                                projectionRequestOngoing);
                        if (!projectionActive  && !projectionRequestOngoing) {
                            mLastBroadcastCallData = callDataEnded;
                            checkAudioConnect(secondPhoneHoldCallData);
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PROJECTIVE ACTIVE hold call"
                                    + projectionActive + "projection request " + projectionRequestOngoing);
                        }
                    }

                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "secondPhoneActiveCallData and mLastBroadcastCallData equal"
                                    + secondPhoneHoldCallData);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "mLastBroadcastCallData"
                                    + mLastBroadcastCallData);
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_LAST_BROADCAST_CALLDATA_HOLD,
                            mLastBroadcastCallData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                    .PHONE_SERVICE_CALL_LAST_BROADCAST_CALLDATA_HOLD_PRSNL_DATA,
                            mLastBroadcastCallData.callDataValues(), Log.INFO);
                }
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "secondPhoneHoldCallData: "
                                + secondPhoneHoldCallData);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_TWO_HOLD,
                        secondPhoneHoldCallData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_CALL_TWO_HOLD_PRSNL_DATA,
                        secondPhoneHoldCallData.callDataValues(), Log.INFO);
            } else {

                //Do nothing.
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Call not available in either devices ");
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NO_CALL_POPUP_SHOWN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle pickup actions
     * @param action : Actions of pickup hard key
     */
    public int handlePickUpActions(int action) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_HANDLE_PICK_ACTION_ENTERED);
        /*CallData is set to null on intial state*/
        setPickUpActionCallData(null);
        String vehicleModel = PhoneServiceManager.getInstance(mContext).notifyVehicleInfo();
        int actionToPerform = PhoneServiceConstants.NO_ACTION_DEFAULT;
        if ((action == EKeyAction.SHORT_PRESS) || (action == EKeyAction.LONG_PRESS)) {
            List<DeviceData> connectedDeviceList = PhoneServiceManager.getInstance(mContext)
                    .getHfpConnectedDeviceList();
            boolean isBtsaConnected = false;
            try {
                isBtsaConnected = PhoneServiceManager.getInstance(mContext)
                        .isBtsaProfileConnected();
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
            }
            /*If there is any device connected as HFP and incoming call available,
            on pressing answer key we have to accept incoming call.
            Else if there is no incoming call available and also if the vehicle model is WL or MX,
            on pressing answer key it will act as VR key. */
            if (connectedDeviceList != null) {
                if (!connectedDeviceList.isEmpty()) {
                    boolean vrStatus = mBluetoothHeadsetManager.getVrStatus();
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_VR_STATUS_PICK_UP, vrStatus);
                    List<CallData> callList = getActiveCallListWithoutTerminatedCall();
                    if (!callList.isEmpty()) {
                        if (callList.size() == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                            CallData callData = callList.get(PhoneServiceConstants.CALL_LIST_INDEX_ZERO);
                            if (callData != null) {
                                sLogerInstance.info(PhoneServiceLogIds
                                        .PS_CSM_PICK_UP_ENTERED_IN_SINGLE_CALL_LOGIC);
                                int callStatus = callData.getCallStatus();
                                if (callStatus == CallData.CALL_STATE_INCOMING) {
                                    setPickUpActionCallData(callData);
                                    actionToPerform = PhoneServiceConstants.ACTION_ACCEPT_INCOMING_CALL;
                                } else if (callStatus == CallData.CALL_STATE_DIALING) {
                                    /*No action*/
                                    actionToPerform = PhoneServiceConstants.NO_ACTION_DEFAULT;
                                } else if (callStatus == CallData.CALL_STATE_ACTIVE
                                        || callStatus == CallData.CALL_STATE_HOLD) {
                                    /*CACSS-10277:Hybrid button for HDCC & DT in Gen4*/
                                    if (!(PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                                            || PhoneServiceUtilities.isDt25Variant(mContext))) {
                                        int audioState = getActiveAudioState(callData.getDeviceId());
                                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                                "handlePickUpActions audioState:" + audioState);
                                        if ((audioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED)) {
                                            setPickUpActionCallData(callData);
                                            actionToPerform = PhoneServiceConstants
                                                    .ACTION_MOVE_TO_DEFUALT_PHN_SCREEN_AND_TRANSFER_CALL;
                                        } else {
                                            actionToPerform = PhoneServiceConstants
                                                    .ACTION_MOVE_TO_DEFUALT_PHN_SCREEN;
                                        }
                                    } else {
                                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                                "No action needed for pick up key");
                                        sLogerInstance.info(PhoneServiceLogIds
                                                .PS_CSM_PICK_UP_KEY_NO_ACTION);
                                    }
                                } else {
                                    sLogerInstance.info(PhoneServiceLogIds
                                            .PS_CSM_PICKUP_CALL_ACTIVE_HELD_CALL_ELSE);
                                }
                            }
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds
                                    .PS_CSM_PICK_UP_ENTERED_IN_MULTI_CALL_LOGIC);
                            //To handle scenarios with more than one call
                            CallData activeCallData = getActiveCallData(callList);
                            if (activeCallData.getDeviceId() != null) {
                                int audioState = getActiveAudioState(activeCallData.getDeviceId());
                                CallData incomingCallData = getCallDataStatus(callList,
                                        CallData.CALL_STATE_INCOMING);
                                CallData dialingCallData = getCallDataStatus(callList,
                                        CallData.CALL_STATE_DIALING);
                                if (incomingCallData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                                    boolean incomingCallOnSecondDevice = isIncomingCallOnSecondDevice(callList,
                                            activeCallData.getDeviceId());
                                    //Incoming call recieved  on second connected phone.
                                    if (incomingCallOnSecondDevice) {
                                        actionToPerform =
                                                PhoneServiceConstants.ACTION_SEND_BROADCAST_TO_ACCEPT_INCOMING_CALL;
                                    } else {
                                        setPickUpActionCallData(incomingCallData);
                                        actionToPerform = PhoneServiceConstants
                                                .ACTION_ACCEPT_INCOMING_CALL_AND_MOVE_TO_PHONE_SCREEN;
                                    }
                                } else if (dialingCallData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PICKUP_NO_ACTION_DIALING);
                                } else if (activeCallData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                        || activeCallData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                                    if (!(PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                                            || PhoneServiceUtilities.isDt25Variant(mContext))) {
                                        if ((audioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED)) {
                                            mPhoneServiceManager.connectAudio(activeCallData.getDeviceId());
                                        }
                                        actionToPerform = PhoneServiceConstants.ACTION_MOVE_TO_DEFUALT_PHN_SCREEN;
                                    } else {
                                        sLogerInstance.info(PhoneServiceLogIds
                                                .PS_CSM_DT_HDCC_VARIANT_NO_ACTION);
                                    }
                                } else {
                                    sLogerInstance.info(PhoneServiceLogIds
                                            .PS_CSM_PICKUP_MULTI_CALL_ACTIVE_HELD_CALL_ELSE);
                                }
                            } else {
                                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PICK_UP_DEVOCE_ID_NULL);
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "call list empty else");
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_HANDLE_PICKUP_NO_CALLS_AVAILABLE_CASES);
                        if (vehicleModel.equals(PhoneServiceConstants.VehicleModel.WL)
                                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.COMPASS)
                                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.DUV)
                                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                                || PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                                || PhoneServiceUtilities.isDt25Variant(mContext)) {
                            actionToPerform =
                                    PhoneServiceConstants.ACTION_ON_VOICE_RECOGNITION_STATUS_CHANGED;
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "action to perform value set to ACTION_ON_VOICE_RECOGNITION_STATUS_CHANGED");
                        } else {
                            /*VR is in active state and long press on pickup button,Navigate to default
                            phone screen*/
                            if (!vrStatus || (action == EKeyAction.LONG_PRESS)) {
                                actionToPerform = PhoneServiceConstants.ACTION_MOVE_TO_DEFUALT_PHN_SCREEN;
                            } else {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "No action needed for pick up key");
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PICK_UP_NO_ACTION_NEEDED);
                            }
                        }
                    }
                } else if (!isBtsaConnected) {
                    /*Handle actions when no phone is connected*/
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_HANDLE_PICKUP_NO_BTSA_CONNECTED);
                    actionToPerform = PhoneServiceConstants.ACTION_SHOW_NO_PHONE_CONNECTED_POPUP;
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_HANDLE_PICKUP_BTSA_CONNECTED);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "handlePickUpActions connectedDeviceList empty ");
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTED_LIST_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "actionToPerform:" + actionToPerform);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_ACTION_PERFORMED, actionToPerform);

        TraceLog.exitLog();
        return actionToPerform;
    }

    /**
     * @brief Function is used to get call data status.
     * @param callList : Call list.
     * @param callDataStatus : call data status.
     * @return CallData : Return the callData object for the corresponding call status.
     */
    private CallData getCallDataStatus(List<CallData> callList, int callDataStatus) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_CALLDATA_STATUS, callDataStatus);
        CallData newCallData = new CallData();
        for (CallData callData : callList) {
            if (callData.getCallStatus() == callDataStatus) {
                newCallData = callData;
                sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_CALLDATA_DETAILS, newCallData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_NAME_AND_NUM,
                        "callNum and callName: " + newCallData.callDataValues(), Log.INFO);
                break;
            }
        }
        TraceLog.exitLog();
        return newCallData;
    }

    /**
     * @brief Function is used to determine incoming call received on second phone
     * @param callDataList : Call list.
     * @param activeCallDeviceId : device id of active device
     * @return boolean : Return true if incomin call on second phone,else return false
     */
    private boolean isIncomingCallOnSecondDevice(List<CallData> callDataList, String activeCallDeviceId) {
        TraceLog.entryLog();
        boolean incomigcallOnSecondPhone = false;
        for (CallData callData : callDataList) {
            if ((callData.getCallStatus() == CallData.CALL_STATE_INCOMING)
                    && (callData.getDeviceId() != null)) {
                if (!activeCallDeviceId.equals(callData.getDeviceId())) {
                    incomigcallOnSecondPhone = true;
                    break;
                }
            }
        }
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "incomigcallOnSecondPhone: "
                + incomigcallOnSecondPhone);
        sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_INCOMING_CALL_ON_SECOND_PHN_STATUS);
        TraceLog.exitLog();
        return incomigcallOnSecondPhone;
    }

    /**
     * @brief Method to set CallData to perform various call operations like accept,reject call etc.
     * @param callData : callData of corresponding operation to set.
     */
    private void setPickUpActionCallData(CallData callData) {
        TraceLog.entryLog();
        mPickUpActionCallData = callData;
        if (mPickUpActionCallData != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPickUpActionCallData"
                    + " mPickUpActionCallData:" + mPickUpActionCallData.toString());
            sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_SET_PICK_ACTION_CALL_DATA,
                    mPickUpActionCallData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_NAME_AND_NUM,
                    "callNum and callName: " + mPickUpActionCallData.callDataValues(), Log.INFO);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get CallData to perform various call operations like accept,reject call etc.
     * @return CallData : Return the callData object for the corresponding operation.
     */
    public CallData getPickUpActionCallData() {
        TraceLog.entryLog();
        if (mPickUpActionCallData != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getPickUpActionCallData"
                    + " mPickUpActionCallData:" + mPickUpActionCallData.toString());
            sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_GET_PICK_ACTION_CALL_DATA,
                    mPickUpActionCallData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_NAME_AND_NUM,
                    "callNum and callName: " + mPickUpActionCallData.callDataValues(), Log.INFO);
        }
        TraceLog.exitLog();
        return mPickUpActionCallData;
    }

    /**
     * @brief Method to get audio state of device
     * @param deviceId : device of active device.
     * @return int : Return audio state status.
     */
    private int getActiveAudioState(String deviceId) {
        TraceLog.entryLog();
        int audioState = PhoneServiceConstants.DEFAULT_AUDIO_STATE;
        if (deviceId != null) {
            if (mAudioDataMap.get(deviceId) != null) {
                audioState = mAudioDataMap.get(deviceId);
            } else {
                audioState = mPhoneServiceManager.getAudioState(deviceId);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "getActiveAudioState audioState:" + audioState);
            sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_GET_AUDIO_STATE, audioState);
            sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_GET_AUDIO_STATE_DEVICE_ID, deviceId);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PSM_CSM_GET_AUDIO_STATE_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
        return audioState;
    }

    /**
     * @brief Method to get active CallData
     * @param callList : Total list of call data from which active CallData is taken
     * @return CallData : Return CallData object of active device.
     */
    private CallData getActiveCallData(List<CallData> callList) {
        CallData activeCallData = new CallData();
        for (CallData callData : callList) {
            if (callData.getCallStatus() == CallData.CALL_STATE_HOLD
                    || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                activeCallData = callData;
                break;
            }
        }
        return activeCallData;
    }

    /**
     * @brief Function used to get the call list avoiding the child callData
     * @param callDataList : Contains the call detail list
     * @return callList : Return the call list excluding the conference call child callData
     */
    private List<CallData> createCallList(List<CallData> callDataList) {
        List<CallData> callList = new ArrayList<>();
        for (CallData callData : callDataList) {
            if (callData != null) {
                if (callData.getIsConference()
                        || !availableInConfMap(callData)) {
                    callList.add(callData);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "callData not added to list" + callData);
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "callList for show popup" + callList);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CALL_LIST_VALID_SIZE,
                callList.size());
        return callList;
    }

    /**
     * @brief Method to check auto connected device
     */
    private void isCheckAutoConnectedDevice(List<CallData> callList) {
        TraceLog.entryLog();
        boolean isAutoConnectStatus = false;
        CallData callDataValue = null;
        List<CallData> callDataListAutoConnect = new ArrayList<>();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getUserConnectedDevices() :"
                + mPhoneServiceManager.getUserConnectedDevices().toString());

        String deviceId = PhoneConstants.EMPTY_STRING;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList :"
                + callList.toString());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isCheckAutoConnect mPairInprogressDeviceId :"
                + mPairInProgressDeviceId);
        sLogerInstance.info(PhoneServiceLogIds.CSM_ISCHECK_AUTOCONNECT_PAIRED_DEVICEID,
                mPairInProgressDeviceId);
        for (CallData callData : callList) {
            //CACDF-135379 : Blocking of PU0047 display in pairing sequence by checking mPairInProgressDeviceId
            if (!mPhoneServiceManager.getUserConnectedDevices().contains(callData.getDeviceId())
                    && !isAutoConnectStatus && mPairInProgressDeviceId == null) {

                isAutoConnectStatus = true;
                callDataValue = callData;
                deviceId = callData.getDeviceId();

            }
            if (deviceId.equals(callData.getDeviceId())) {
                callDataListAutoConnect.add(callData);
            }

        }
        sLogerInstance.info(PhoneServiceLogIds.IS_CHECK_AUTO_CONNECTED_STATUS, isAutoConnectStatus,
                "isCheckAutoConnectStatus : " + isAutoConnectStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isCheckAutoConnectStatus : " + isAutoConnectStatus);
        if (isAutoConnectStatus) {
            if (!callDataListAutoConnect.isEmpty()) {
                for (CallData callData : callDataListAutoConnect) {
                    if (callData.getCallStatus() != CallData.CALL_STATE_INCOMING
                            && callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {

                        Call call = getCallObjectFromCallData(callData);
                        if (call != null && call.getDetails() != null && mDeviceConnectionMap != null) {
                            sLogerInstance.info(PhoneServiceLogIds.IS_TIMING_BEFORE);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_TIMING_BEFORE);

                            long callTime = call.getDetails().getCreationTimeMillis();
                            sLogerInstance.info(PhoneServiceLogIds
                                            .PS_CSM_IS_CHECK_AUTO_CONNECTED_CALL_ADDED_CREATION_TIME,
                                    PhoneConstants.EMPTY_STRING + callTime,
                                    "Call getCreationTimeMillis() " + callTime);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call getCreationTimeMillis() "
                                    + callTime);
                            sLogerInstance.info(PhoneServiceLogIds
                                            .PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_CONNECTION_MAP,
                                    mDeviceConnectionMap.size(),
                                    "mDeviceConnectionMap : " + mDeviceConnectionMap);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mDeviceConnectionMap : "
                                    + mDeviceConnectionMap);
                            long connectionTime;
                            //CACDF-100794 : Fix for NPE in mDeviceConnectionMap
                            if (!mDeviceConnectionMap.isEmpty()
                                    && mDeviceConnectionMap.containsKey(callData.getDeviceId())) {
                                connectionTime = mDeviceConnectionMap.get(callData.getDeviceId())
                                        + PhoneServiceConstants.PHONE_AUTO_CONNECTION_BUFFER_TIME;
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_DEVICE_CONNECTED_TIME,
                                        PhoneConstants.EMPTY_STRING + connectionTime);
                            } else {
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_DEFAULT_TIME);
                                return;

                            }
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phone connectionTime "
                                    + connectionTime + "call.getDetails().getCreationTimeMillis() : "
                                    + callTime);
                            String callDataDeviceId = callDataValue.getDeviceId();
                            if (callDataValue != null && connectionTime > callTime
                                    && callDataDeviceId != null) {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callDataValuegetDeviceId() : "
                                        + callDataDeviceId);
                                sLogerInstance.info(PhoneServiceLogIds.IS_TIMING_AFTER);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_TIMING_AFTER);
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DATA_VALUE_DEVICE_ID,
                                        callDataDeviceId,
                                        "callDataValue.getDeviceId() " + callDataDeviceId);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callDataValue.getDeviceId() "
                                        + callDataDeviceId);
                                sLogerInstance.info(PhoneServiceLogIds
                                                .PHONE_SERVICELAST_BROADCASTED_AUTO_CONNECT_DEVICE,
                                        mLastBroadcastedAutoconnectDevice);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "mLastBroadcastedAutoconnectDevice "
                                                + mLastBroadcastedAutoconnectDevice);
                                if (!callDataDeviceId.equals(mLastBroadcastedAutoconnectDevice)) {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Auto connect loop");
                                    sLogerInstance.info(PhoneServiceLogIds.AUTO_CONNECT_LOOP,
                                            "Auto connect loop : ", "Auto connect loop : ");
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "callDataValue.getDeviceId()" + callDataDeviceId);
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "mAutoConnectedDeviceIdList :" + mAutoConnectedDeviceIdList
                                                    + "mCallData.getDeviceId()" + callDataDeviceId);
                                    sLogerInstance.info(PhoneServiceLogIds
                                                    .PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_MCALLDEVICELIST,
                                            mAutoConnectedDeviceIdList.size(),
                                            "mAutoConnectedDeviceIdList : " + mAutoConnectedDeviceIdList);
                                    sLogerInstance.info(PhoneServiceLogIds
                                                    .PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_CALLDATAVALUE_GETDEVICEID,
                                            "callDataValue.getDeviceId() : ",
                                            "callDataValue.getDeviceId() : " + callDataDeviceId);
                                    if (mAutoConnectedDeviceIdList.size() < PhoneServiceConstants.CALL_LIST_SIZE_TWO
                                            && (!mAutoConnectedDeviceIdList.contains(callDataDeviceId))) {
                                        if (mAcceptedCallData == null || (mAcceptedCallData != null
                                                && mAcceptedCallData.getCallId() != callData.getCallId())) {
                                            //CACDF-72533 - PU0047 will be shown if HFP enable status is true.
                                            if (getHfpEnableStatus(callDataDeviceId)) {
                                                checkAudioConnect(callDataValue);
                                                mLastBroadcastedAutoconnectDevice = callDataDeviceId;
                                                mAutoConnectedDeviceIdList.add(callDataDeviceId);
                                            }
                                        } else {
                                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                                    "mAcceptedCallData is null or mAcceptedCallData "
                                                            + "callid not equal calldataCallid");
                                        }
                                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                                "send Auto connect PU0047Popup");
                                        sLogerInstance.info(PhoneServiceLogIds.SEND_PU0047POPUP);
                                    }
                                }
                            } else {
                                sLogerInstance.warn(PhoneServiceLogIds
                                        .PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_CALL_DATA_NULL);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callDataValue is null");
                            }
                        } else {
                            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_VALUE);
                        }
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                        .PS_CSM_CHECK_AUTO_CONNECTED_CALL_STATUS, callData.getCallStatus(),
                                "callstatus : " + callData.getCallStatus());
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_IS_CHECK_CALL_DATA_LIST_AUTO_CONNECTED_IS_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "isCheckAutoConnectedDevice isAutoConnectStatus false");
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CHECK_AUTOCONNECTED_DEVICE_STATUS_FALSE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check audio connect
     * @param callData : Contains call data
     */
    private void checkAudioConnect(CallData callData) {
        TraceLog.entryLog();
        boolean audioConnectStatus;
        if (mAudioDataMap.get(callData.getDeviceId()) != null) {
            if (mAudioDataMap.get(callData.getDeviceId())
                    .equals(PhoneServiceConstants.STATE_AUDIO_CONNECTED)) {
                if (mPhoneServiceManager != null) {
                    mPhoneServiceManager.disconnectAudio(callData.getDeviceId());
                }
                audioConnectStatus = false;
            } else if (mAudioDataMap.get(callData.getDeviceId())
                    .equals(PhoneServiceConstants.STATE_AUDIO_DISCONNECTED)) {
                if (mPhoneServiceManager != null) {
                    mPhoneServiceManager.disconnectAudio(callData.getDeviceId());
                }
                audioConnectStatus = true;
            } else {
                audioConnectStatus = true;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "audioState" + mAudioDataMap.get(callData.getDeviceId()));
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Audio map " + mAudioDataMap.get(callData.getDeviceId()));
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CHECK_AUDIO_CONNECT_AUDIO_MAP_VALUE,
                    mAudioDataMap.get(callData.getDeviceId()));

        } else {
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.disconnectAudio(callData.getDeviceId());
            }
            audioConnectStatus = false;
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "mAudioDataMap is null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_AUDIO_DATA_MAP_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CHECK_AUDIO_CONNECT_AUDIO_CONNECT_STATUS,
                audioConnectStatus);
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                "audioConnectStatus" + audioConnectStatus);
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                "send PU0047 popup");
        sendBroadcastForPU0047Popup(callData, audioConnectStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get HFP enable status
     * @param deviceId : Contains deviceId
     * @return boolean : Returns true if HFP of corresponding device is enabled.
     */
    private boolean getHfpEnableStatus(String deviceId) {
        TraceLog.entryLog();
        boolean isHfpEnabed = false;
        if (deviceId != null && !deviceId.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Device Id" + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.CSM_GET_DEVICE_ID, deviceId);
            if (mPhoneServiceManager != null) {
                DeviceData deviceData = mPhoneServiceManager.getDeviceDataforHfpEnabled(deviceId);
                if (deviceData != null && deviceData.getProfileEnableStatus() != null) {
                    isHfpEnabed = deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_HFP);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Device data null");
                    sLogerInstance.warn(PhoneServiceLogIds.CSM_GET_DEVICE_DATA_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mPhoneServiceManager is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_GET_DEVICE_DATA_FROM_CALL_DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device id is null or empty");
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "HFP enable status " + isHfpEnabed);
        sLogerInstance.info(PhoneServiceLogIds.CSM_GET_HFP_STATUS, isHfpEnabed);
        TraceLog.exitLog();
        return isHfpEnabed;
    }

    /**
     * @brief Method to send broadcast for PU0047 Popup.
     */
    private void clearLastBroadcastedDevice() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CLEAR_LAST_BROADCASTED_DEVICE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "clearLastBroadcastedDevice");
        mLastBroadcastedAutoconnectDevice = PhoneConstants.EMPTY_STRING;
        TraceLog.exitLog();
        /*if (deviceId.equals(mLastBroadcastedAutoconnectDevice)) {
            mLastBroadcastedAutoconnectDevice = "";
        }*/
    }

    /**
     * @brief Method to send broadcast for PU0047 Popup.
     * @param callData : Contains the call data
     * @param audioConnectStatus : Contains audio connection status
     */
    private void sendBroadcastForPU0047Popup(CallData callData, boolean audioConnectStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PU0047Popup" + callData.toString());
            bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.PU0047);
            bundle.putBoolean(PhoneConstants.PU0047.AUDIO_CONNECT_STATUS, audioConnectStatus);
            bundle.putParcelable(PhoneConstants.PU0047.KEY_PU0047, callData);
            sLogerInstance.info(PhoneServiceLogIds.PS_CALL_DATA_IN_PU007_POPUP,
                    "callData in PU0047Popup" + callData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_IN_PU007_POPUP,
                             "callData in PU0047Popup" + callData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData in PU0047Popup" + callData.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                    + callData.callDataValues());
            Intent intent = new Intent();
            intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
            intent.putExtras(bundle);
            intent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
            createExplicitFromImplicitIntentForPU0047(intent, bundle);
            mIsBroadcastSend = true;
            mLastPU0047CallId = callData.getCallId();
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "sendBroadcastForPU0047Popup call data null");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_SBFPU0047P_CALLDATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Else case PU0047Popup");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method containing intent to close PU0047 Popup.
     * @param bundle : bundle for broad cast receiver
     */
    private void closePopup(Bundle bundle) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "close PU0047Popup");
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        intent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        createExplicitFromImplicitIntentForPU0047(intent, bundle);
        mIsBroadcastSend = false;
        mLastPU0047CallId = PhoneServiceConstants.INVALID_VALUE;
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PU0047_CLOSE_POPUP_BROADCAST_SENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close broadcast for PU0047 Popup.
     */
    private void closePU0047Popup() {
        TraceLog.entryLog();
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        Bundle bundle = new Bundle();
        boolean closePopUpVar = false;
        if (mIsBroadcastSend) {
            for (CallData callData: callDataList) {
                /*condition to check if the call id needed is there in callDataList and
                check whether call state is terminated*/
                if ((callData.getCallId() == mLastPU0047CallId) && (callData.getCallStatus() == CallData
                        .CALL_STATE_TERMINATED)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "close PU0047Popup"
                            + callData.toString());
                    bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.PU0047_CLOSE);
                    sLogerInstance.info(PhoneServiceLogIds.PS_CALL_DATA_IN_PU007_POPUP,
                            "closePU0047Popup callData",
                            "callData in PU0047Popup" + callData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_NAME_AND_NUM,
                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData in PU0047Popup"
                            + callData.toString());
                    closePopUpVar = true;
                    break;
                }
            }
            if (!closePopUpVar) {
                List<Integer> callIdList = new ArrayList<>();
                for (CallData callData : callDataList) {
                    callIdList.add(callData.getCallId());
                }
                if (!(callIdList.contains(mLastPU0047CallId))) {
                    closePopup(bundle);
                }
            } else {
                closePopup(bundle);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DATA_NOT_IN_PU0047_POPUP, closePopUpVar);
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
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "IncomingCall Added" + callData.getCallId());
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_INCOMING_CALL,
                            callData.getCallId());
                } else if (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                    // Remove if the call is taken by the user.
                    mIncomingCallSet.remove(callData.getCallId());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "IncomingCall list entry removed when accepted");
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_INCOMING_CALL_NOT_IN_LIST);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_UPDATE_INCOMING_CALL_NOT_IN_ANY_LIST);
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
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mIncomingCallSet: " + mIncomingCallSet.size());
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_INCOMING_CALL_SET_SIZE, mIncomingCallSet.size());
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "CallDataList is null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_UPDATE_INCOMING_CALL_CALLDATALIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     *
     * @brief Method to send incoming call broadcast.
     */
    private void sendIncomingCallBroadcast() {
        TraceLog.entryLog();
        if (!mNotifiedCallList.isEmpty()) {
            List<CallData> callDataList = new ArrayList<>(mNotifiedCallList.values());
            // Store incoming call ids.
            updateIncomingCallsInfo(callDataList);
            // Remove terminated incoming call from the callData list.
            callDataList.removeIf(callData -> mIncomingCallSet.contains(callData.getCallId())
                    && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED);
            boolean isCallAvailbleOnTwoPhones = isCallAvailableOnBothPhones(callDataList, true);
            for (CallData callData : callDataList) {
                sLogerInstance.info(PhoneServiceLogIds.PS_CALL_DATA_INCOMING_CHECK,
                        "callData incoming check " + callData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_NAME_AND_NUM,
                        "callData name and num " + callData.callDataValues(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                        + callData.callDataValues());
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_M_LAST_INCOMING_CALL_ID, mLastIncomingCallId,
                        "mLastIncomingCallId " + mLastIncomingCallId + "isCallAvailbleOnTwoPhones ");
                TraceLog.log(PhoneServiceConstants.TAG, "callData incoming check "
                        + callData.toString() + "mLastIncomingCallId " + mLastIncomingCallId
                        + "isCallAvailbleOnTwoPhones ");
                TraceLog.log(PhoneServiceConstants.TAG, "callData incoming check " + isCallAvailbleOnTwoPhones);
                if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING && mLastIncomingCallId
                        != callData.getCallId()) {
                    if (!isIncomingInSameDevice()) {
                        mLastIncomingCallId = callData.getCallId();
                        Bundle bundle = new Bundle();
                        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_DATA_INCOMING_CHECK,
                                "callID " + mLastIncomingCallId);
                        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.INCOMING_CALL);
                        bundle.putParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA, callData);
                        bundle.putBoolean(PhoneConstants.IncomingCall.IS_CALLAVAILABLE_ONTWOPHONES,
                                isCallAvailbleOnTwoPhones);
                        Intent intent = new Intent();
                        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                        intent.putExtras(bundle);
                        createExplicitFromImplicitIntent(intent, bundle);
                        sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CSM_SEND_INCOMING_BROADCAST);
                        break;
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                "isIncomingInSameDevice is true");
                        sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_SEND_INCOMINGCALL_BROADCAST_IN_SAME_DEVICE);
                    }
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CALL_STATE,
                            callData.getCallStatus(), "sendIncomingCallBroadcast "
                                    + "call state : " + callData.getCallStatus());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALL_STATE
                            + callData.getCallStatus());
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    LOG_INCOMING_CALL_BROADCAST);
            sLogerInstance.warn(PhoneServiceLogIds.CSM_SICB_MNOTFD_CALL_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     *
     * @brief Method to send broadcast for accept incoming call in HMI on pressing Phone button.
     */
    public void sendBroadCastOnPhoneKeyAcceptIncomingCall() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_ACCEPT_INCOMIN_CALL_BROADCAST);
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.ACCEPT_MULTLIPHONE_INCOMING_CALL);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        createExplicitFromImplicitIntent(intent, bundle);
        TraceLog.exitLog();
    }

    /**
     *
     * @brief Method to send broadcast for accept and transfer incoming call on pressing OK of
     *        steering Wheel control.
     */
    public void sendBroadcastOnOkPress() {
        TraceLog.entryLog();

        List<CallData> callDataList = getNotifiedCallList();
        long activeCallCount = getActiveCallCount();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call available, skip OK trigger"
                + activeCallCount);
        sLogerInstance.info(PhoneServiceLogIds.CSM_OK_TIGGER_CALL_COUNT, (int) activeCallCount);
        // CACDF-175587, Block steering wheel ok button click when incoming call is in different device
        if (callDataList != null
                && callDataList.size() > PhoneServiceConstants.CALL_LIST_COUNT_ZERO
                && !isIncomingCallInDifferentDevice(callDataList)) {
            for (CallData callData : callDataList) {
                if (callData != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PS_SBFAT_CALL_DATA_INCOMING_CHECK,
                            callData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                    .PS_SBFAT_CALL_DATA_INCOMING_CHECK,
                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                            + callData.callDataValues());
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_SBFAT_CALL_STATE,
                            callData.getCallStatus(), "sendIncomingCallBroadcast "
                                    + "call state : " + callData.getCallStatus());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALL_STATE
                            + callData.getCallStatus());
                    // CACAQ-10547, In case of incoming call, Accept and transfer the call on SWC OK press
                    if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                        if (activeCallCount > PhoneServiceConstants.DEFAULT_INT_VALUE) {
                            return;
                        }
                        if (mPhoneServiceManager != null && !isIncomingInSameDevice()) {
                            // Ifprojection is not active, send broadcast to HMI for accept and transfer call
                            // Otherwisse handle from service side
                            if (!mPhoneServiceManager.isAndroidAutoProjectionActive()) {
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SBFAT_BROADCAST_SENDING);
                                Bundle bundle = new Bundle();
                                bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType
                                        .ACCEPT_AND_TRANSFER_CALL);
                                bundle.putParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA, callData);
                                Intent intent = new Intent();
                                intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                                intent.putExtras(bundle);
                                createExplicitFromImplicitIntent(intent, bundle);
                                break;
                            } else {
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SBFAT_FOR_AA);
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                    "isIncomingInSameDevice is true");
                            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_SEND_INCOMINGCALL_BROADCAST_IN_SAME_DEVICE);
                        }
                    } else if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        sLogerInstance.info(PhoneServiceLogIds.CSM_SBFAT_CALL_SATAE_ACTIVE);
                        // for active call, switch between hands-free and handset
                        if (mPhoneServiceManager != null) {
                            int audioState = mPhoneServiceManager.getAudioState(callData.getDeviceId());
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "Audio state" + audioState);
                            sLogerInstance.info(PhoneServiceLogIds.CSM_SBFAT_CALL_AUDIO_STATE,
                                    "audioState " + audioState);
                            if (audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                                mPhoneServiceManager.disconnectAudio(callData.getDeviceId());
                            } else if (audioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED) {
                                mPhoneServiceManager.connectAudio(callData.getDeviceId());
                            } else if (audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTING) {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "Audio device ID" + callData.getDeviceId());
                                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_SBFAT_CALL_DATA_LIST_DEVICEID,
                                        callData.getDeviceId());
                            } else {
                                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                        "Audio State Invalid");
                                sLogerInstance.info(PhoneServiceLogIds.CSM_SBFAT_CALL_AUDIO_STATE_INVALID_CASE);
                            }
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                    " mPhoneServiceManager is null");
                            sLogerInstance.warn(PhoneServiceLogIds.CSM_SBFAT_PHONE_SERVICE_MANAGER_IS_NULL);
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                " CallStateIs Not expected");
                        sLogerInstance.info(PhoneServiceLogIds.CSM_SBFAT_CALL_SATAE_INVALID_CASE);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for checking whether the incoming call is from different device.
     * @param callDataList: List of CallData.
     * @return boolean : Returns true if incoming call is from different device
     */
    private boolean isIncomingCallInDifferentDevice(List<CallData> callDataList) {
        boolean isDifferentDevice = false;
        String activeCallDevice = PhoneServiceConstants.EMPTY_STRING;
        String incomingCallDevice = PhoneServiceConstants.EMPTY_STRING;
        for (CallData callData : callDataList) {
            if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                    || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                    || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                activeCallDevice = callData.getDeviceId();
            } else if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                incomingCallDevice = callData.getDeviceId();
            } else {
                sLogerInstance.info(PhoneServiceLogIds.CSM_CALL_NOT_ACTIVE_OR_INCOMING);
            }
        }
        if (!TextUtils.isEmpty(activeCallDevice) && !TextUtils.isEmpty(incomingCallDevice)
                && !incomingCallDevice.equals(activeCallDevice)) {
            isDifferentDevice = true;
        } else {
            sLogerInstance.info(PhoneServiceLogIds.CSM_CALL_NOT_IN_DIFFERENT_PHONE);
        }
        sLogerInstance.info(PhoneServiceLogIds.CSM_IS_INCOMING_CALL_IN_DIFFERENT_DEVICE, isDifferentDevice);
        return isDifferentDevice;
    }

    /**
     * @brief Method for checking any HFP device connected
     * @return boolean : Returns true if  any HFP device is connected
     */
    public boolean isAnyDeviceConnected() {
        boolean isConnected = PhoneConstants.FALSE;
        if (mDeviceConnectionMap != null
                && mDeviceConnectionMap.size() > PhoneServiceConstants.DEFAULT_VALUE_ZERO) {
            isConnected = PhoneConstants.TRUE;
        }
        return isConnected;
    }

    /**
     * @brief Method get connected device id
     * @return String : Returns device id of HFP connected device
     */
    @Nullable
    public String getConnectedDeviceId() {
        TraceLog.entryLog();
        String connectedDeviceId = null;
        if (mDeviceConnectionMap != null
                && mDeviceConnectionMap.size() > PhoneServiceConstants.DEFAULT_VALUE_ZERO) {
            if (mDeviceConnectionMap.entrySet().iterator().hasNext()) {
                connectedDeviceId = mDeviceConnectionMap.entrySet().iterator().next().getKey();
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CONNECTED_DEVICE_ID, connectedDeviceId);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                " connectedDeviceId : " + connectedDeviceId);
        TraceLog.exitLog();
        return connectedDeviceId;
    }


    /**
     * @brief Method for checking call availability
     * @return boolean Returns true if call available
     */
    public boolean isCallAvailable() {
        boolean isCallAvailable = PhoneConstants.FALSE;
        if (mCallDataMap.size() > PhoneServiceConstants.DEFAULT_VALUE_ZERO) {
            isCallAvailable = PhoneConstants.TRUE;
        }
        return isCallAvailable;
    }

    /**
     * @brief Method to send broadcast to close incoming call popup.
     * @param incomingCallData : Contains incoming call data
     */
    private void sendBroadCastToCloseIncomingCallPopup(CallData incomingCallData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_SEND_BROADCAST);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.CLOSE_INCOMING_CALL);
        //CACDF-39558-Sending broadcast to closeincoming with calldata to dissmiss all popup
        bundle.putParcelable(PhoneConstants.IncomingCall.CLOSE_INCOMINGCALL_DATA, incomingCallData);
        if (incomingCallData != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CALL_BROADCAST_TO_CLOSE_INCOMING_CALLDATA,
                    incomingCallData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                            .PS_CALL_BROADCAST_TO_CLOSE_INCOMING_CALLDATA,
                    "callNum and callName: " + incomingCallData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData close incoming popup"
                    + incomingCallData.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                    + incomingCallData.callDataValues());
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Incoming call data null");
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_BROADCAST_TO_CLOSE_INCOMING_CALLDATA_IS_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_BROADCAST_TO_CLOSE_INCOMING);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        createExplicitFromImplicitIntentForCloseIncoming(intent, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if incoming call is in device having three way call
     * @return boolean: return true if incoming call is in device having three way call otherwise false.
     */
    public boolean isIncomingInSameDevice() {
        TraceLog.entryLog();
        boolean isActive = PhoneConstants.FALSE;
        int callCount = PhoneServiceConstants.DEFAULT_INT_VALUE;
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        String incomingCallDeviceId = checkIncomingCallAvailable(callDataList);
        CallData incomingCallData = getIncomingCallData(callDataList);
        if (callDataList != null && incomingCallData != null) {
            for (CallData callData : callDataList) {
                if (callData != null && callData.getDeviceId() != null
                        && callData.getDeviceId().equals(incomingCallDeviceId)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "incomingCallDeviceId : " + incomingCallDeviceId);
                    int callStatus = callData.getCallStatus();
                    if (callStatus == CallData.CALL_STATE_ACTIVE
                            || callStatus == CallData.CALL_STATE_DIALING
                            || callStatus == CallData.CALL_STATE_HOLD) {
                        callCount++;
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "callCount : " + callCount);
                    }

                }
            }
        }
        if (callCount == PhoneServiceConstants.CALL_LIST_SIZE_TWO) {
            isActive = PhoneConstants.TRUE;
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MANAGER_CALL_COUNT, callCount,
                "callCount " + callCount);
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MANAGER_CALL_ACTIVE, isActive,
                "isActive " + isActive);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isActive : " + isActive);
        TraceLog.exitLog();
        return isActive;
    }





    /**
     * @brief Method to check any device audio is connected to Head Unit.
     * @param audioMapValues : Connected devices audio states.
     * @return boolean: return true when any connected device audio in Head Unit otherwise false.
     */
    private boolean isAudioConnectedInHeadUnit(List<String> audioMapValues) {
        TraceLog.entryLog();
        boolean isAudioInHeadUnit = false;
        for (String deviceId : audioMapValues) {
            if (mAudioDataMap.get(deviceId) == PhoneServiceConstants.DEVICE_AUDIO_STATE) {
                isAudioInHeadUnit = true;
                break;
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_AUDIO_IN_HEAD_UNIT, isAudioInHeadUnit,
                LOG_AUDIO_HEADUNIT + isAudioInHeadUnit);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                LOG_AUDIO_HEADUNIT + isAudioInHeadUnit);
        TraceLog.exitLog();
        return isAudioInHeadUnit;
    }

    /**
     * @brief Method to check any device audio is connected to Head Unit.
     * @return boolean: return true when any connected device audio in Head Unit otherwise false.
     */
    public boolean isAudioConnectedInHeadUnit() {
        TraceLog.entryLog();
        List<String> audioUpdatedDevices = new ArrayList<>(mAudioDataMap.keySet());
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_LIST_FOR_HMI_AUDIO_DATA_MAP, mAudioDataMap.size(),
                LOG_AUDIO_MAP + mAudioDataMap);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                LOG_AUDIO_MAP + mAudioDataMap);
        boolean audioConnectedInHeadUnit
                = isAudioConnectedInHeadUnit(audioUpdatedDevices);
        TraceLog.exitLog();
        return audioConnectedInHeadUnit;
    }

    /**
     * @brief Method to check call available on both phones.
     * @param callDataList : Current calls list.
     * @return boolean: Status of call available on both phones.
     *                 If status is true call available on both phones otherwise false.
     */
    public boolean isCallAvailableOnBothPhones(List<CallData> callDataList, boolean isIncomingIntent) {
        TraceLog.entryLog();
        String callDeviceId = PhoneServiceConstants.STRING_EMPTY;
        boolean callAvailableOnBothPhones = false;
        for (CallData callData : callDataList) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_IS_CALL_AVILABLE_IN_TWO_PHONE_CALL_DATA,
                    callData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_NAME_AND_NUM,
                    "callNum and callName :" + callData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName : "
                    + callData.callDataValues());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALL_DATA
                    + callData.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call state" + callData.getCallStatus());
            if (isIncomingIntent || callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                if (callDeviceId.equals(PhoneServiceConstants.STRING_EMPTY)) {
                    callDeviceId = callData.getDeviceId();
                }
                if (callData.getDeviceId() != null
                        && !callData.getDeviceId().equals(callDeviceId)) {
                    callAvailableOnBothPhones = true;
                    break;
                }
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_CALL_AVAILABLE_ON_BOTH_PHONES,
                callAvailableOnBothPhones, LOG_CALL_AVAILABLE_BOTHPHONES + callAvailableOnBothPhones);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALL_AVAILABLE_BOTHPHONES
                + callAvailableOnBothPhones);
        TraceLog.exitLog();
        return callAvailableOnBothPhones;
    }

    /**
     * @brief Method to check incoming call available on both phones.
     * @param callDataList : Current calls list.
     * @return boolean: Status of incoming call available on both phones.
     *                 If status is true incoming call available on both phones otherwise false.
     */
    public boolean isIncomingCallOnBothPhones(List<CallData> callDataList, boolean incomingCallIntent) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_IS_INCOMING_CALL_AVAILABLE_ENTRY);
        String callDeviceId = PhoneServiceConstants.STRING_EMPTY;
        boolean isIncomingCallOnBothPhone = false;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_IS_ICA_IN_TWO_PHONE_CALL_DATA,
                            callData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CSM_IS_ICA_IN_TWO_PHONE_CALL_DATA,
                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                            + callData.callDataValues());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALL_DATA
                            + callData.toString());
                    if (incomingCallIntent || callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                        if (callDeviceId.equals(PhoneServiceConstants.STRING_EMPTY)) {
                            callDeviceId = callData.getDeviceId();
                        }

                        if (callData.getDeviceId() != null
                                && !callData.getDeviceId().equals(callDeviceId)) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Incoming available true");
                            isIncomingCallOnBothPhone = true;
                            break;
                        }
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_IS_INCOMING_CALL_ON_BOTH_PHONES_CALL_DATA_NULL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "callData is null");
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CALL_LIST_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callLst is null or Empty");
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_IS_INCOMING_CALL_AVAILABLE_ON_BOTH_PHONES,
                isIncomingCallOnBothPhone);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Incoming available on phone"
                + isIncomingCallOnBothPhone);
        TraceLog.exitLog();
        return isIncomingCallOnBothPhone;
    }

    /**
     * @brief Function to update the call list when a new call event occurs
     * @param callList : List of Call object list
     */
    private void updateCallList(List<Call> callList) {
        TraceLog.entryLog();
        if (callList != null && !callList.isEmpty()) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_CALL_LIST_SIZE, callList.size(),
                    "callList.size() :" + callList.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "updateCallList:callList.size() :"
                    + callList.size() + "callDataList ::" + callList);

            //boolean value to determine if the update need to be send to HMI
            boolean isUpdated = false;

            for (Call call : callList) {
                if (call != null) {
                    String telecomId = getTelecomCallId(call);
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_CALL_LIST_CALL_ID, telecomId,
                            "telecomId :" + telecomId);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "telecomId :" + telecomId);
                    CallData prevCallData = mCallDataMap.get(telecomId);
                    boolean isChanged;

                    if (prevCallData != null) {
                        isChanged = updateExistingCallData(call, prevCallData);
                    } else {
                        isChanged = newCallData(call);
                    }

                    if (!isUpdated) {
                        isUpdated = isChanged;
                    }
                    createConferenceCallMap();
                    checkAndRemoveDisconnectedDevice(telecomId);

                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_UPDATE_CALL_LIST_CALL_OBJ_NULL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            LOG_NULL_CALL);
                }

            }

            if (isUpdated) {
                broadcastCallStatusChanged();
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_UPDATE_CALL_LIST_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callList is null or empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove private call details saved during incoming call
     * @param telecomId telecomId of incoming call
     */
    private void checkAndRemoveDisconnectedDevice(String telecomId) {
        TraceLog.entryLog();
        CallData currentCallData = mCallDataMap.get(telecomId);
        if (currentCallData != null && mDeviceMapOnIncoming.get(telecomId) != null
                && currentCallData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
            mDeviceMapOnIncoming.remove(telecomId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Details removed from map when no incoming call " + telecomId);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REMOVE_MAP_NO_INCOMING_CALL, telecomId);
        }
        ArrayList<CallData> callList = new ArrayList<>(mCallDataMap.values());

        boolean isCallOnBothPhones = isCallAvailableOnBothPhones(callList, true);
        CallData incomingCallData = getIncomingCallData(callList);
        String incomingCallTelecomId = PhoneConstants.EMPTY_STRING;
        if (incomingCallData != null) {
            incomingCallTelecomId = incomingCallData.getTelecomCallId();
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "incomingCallTelecomId " + incomingCallTelecomId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isCallOnBothPhones " + isCallOnBothPhones);
        if (!isCallOnBothPhones && mDeviceMapOnIncoming.get(incomingCallTelecomId) != null) {
            mDeviceMapOnIncoming.remove(incomingCallTelecomId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Details removed from map when no call " + incomingCallTelecomId);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REMOVE_MAP_NO_CALL, incomingCallTelecomId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check current call list with previous call list.
     * @return boolean: Status of current and previous call data changes.
     *                 If current and previous call list is different then true otherwise false.
     */
    public boolean checkNotifyCallStatus() {
        TraceLog.entryLog();
        boolean notifyHmi = false;

        List<CallData> callDataList = getCallListForHmi();
        if (callDataList.size() != mNotifiedCallList.size()) {
            notifyHmi = true;
        } else {
            for (CallData callData : callDataList) {
                if (!mNotifiedCallList.containsKey(callData.getTelecomCallId())) {
                    notifyHmi = true;
                    break;
                } else {
                    CallData prevCallData = mNotifiedCallList.get(callData.getTelecomCallId());
                    if (!callData.equals(prevCallData)) {
                        notifyHmi = true;
                        break;
                    }
                }
            }
        }
        TraceLog.exitLog();
        return notifyHmi;
    }

    /**
     * @brief Function to add the Calls which are part of the conference to a Hashmap
     */
    private void createConferenceCallMap() {
        TraceLog.entryLog();
        ArrayList<CallData> callList = new ArrayList<>(mCallDataMap.values());
        //haspmap with deviceid,map
        //map of map, <deviceID,<telecomID,callData>
        List<CallData> confCallDataList = getConfCallData();
        for (CallData callData : callList) {
            if (callData.getHasParent()) {
                sLogerInstance.info(PhoneServiceLogIds.PS_ADD_TELECOM_ID_TO_MAP,
                        callData.getTelecomCallId());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_NUMBER,
                        "put callData.getCallNumber() " + callData.getCallNumber(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "put callData.getCallNumber() " + callData.getCallNumber());
                Map<String, CallData> callDataMap = mConfCallsMap.get(callData.getDeviceId());
                if (callDataMap == null) {
                    callDataMap = new HashMap<>();
                }
                callDataMap.put(callData.getTelecomCallId(), callData);
                mConfCallsMap.put(callData.getDeviceId(), callDataMap);
            }
            if (confCallDataList != null && !confCallDataList.isEmpty()) {
                for (CallData confCallData : confCallDataList) {
                    if (confCallData != null && confCallData.getDeviceId() != null
                            && confCallData.getDeviceId().equals(callData.getDeviceId())
                            && (((confCallData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            && callData.getCallStatus() == CallData.CALL_STATE_HOLD)
                            || (confCallData.getCallStatus() == CallData.CALL_STATE_HOLD
                            && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE))
                            && !callData.getHasParent())) {
                        //Calldata removed if call states contradicts to each other
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "remove callData.getCallNumber() " + callData.getCallNumber());
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_REMOVE_FROM_CONF_MAP);
                        removeFromConferenceMap(callData.getDeviceId(), callData.getTelecomCallId());
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "confCallDataList is null");
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CCM_CONF_CALL_DATA_LIST_NULL);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add remove entry from queue
     * @param deviceId : Represents the deviceId
     * @param telecomId : Represents the telecomId
     */
    private void removeFromConferenceMap(String deviceId, String telecomId) {
        TraceLog.entryLog();
        boolean isPresent = mConfCallsMap.containsKey(deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "removeFromConferenceMap isPresent "
                + isPresent);
        if (isPresent) {
            if (mConfCallsMap.get(deviceId) != null) {
                mConfCallsMap.get(deviceId).remove(telecomId);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_REMOVED_FROM_CONF_MAP, telecomId);
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_REMOVE_FROM_CONF_MAP_NULL);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_NOT_PRESENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fucntion to return the CallData instance of the conference call
     * @return CallData: CallData of conference call if exists, otherwise null
     */
    @Nullable
    private List<CallData> getConfCallData() {
        TraceLog.entryLog();
        ArrayList<CallData> callList = new ArrayList<>(mCallDataMap.values());
        ArrayList<CallData> confCallData = new ArrayList<>();
        if (!callList.isEmpty()) {
            for (CallData callData : callList) {
                if (callData.getIsConference()) {
                    confCallData.add(callData);
                }
            }
        }
        TraceLog.exitLog();
        return confCallData;
    }

    /**
     * @brief Function is called when already available CallData is found
     * @param call :         Modified Call object
     * @param prevCallData : Previous CallData object
     * @return boolean: true if there is any change in the CallData, otherwise false
     */
    private boolean updateExistingCallData(Call call, CallData prevCallData) {
        TraceLog.entryLog();
        boolean isUpdated = false;
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PREV_CALL_DATA_IS_NOT_NULL,
                "prevCallData is not null");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "prevCallData is not null");
        CallData currCallData = new CallData();
        currCallData.setCallId(prevCallData.getCallId());

        if (createCallDataObjectFromCall(currCallData, call)) {

            if (!currCallData.equals(prevCallData)) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PREV_CALL_DATA_IS_FALSE,
                        "currCallData.equals(prevCallData) false");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "currCallData.equals(prevCallData) false");
                isUpdated = true;

                // CACDF-6503 - Call duration reference is kept in the CallData
                long callDuration = prevCallData.getCallDuration();
                if (callDuration == PhoneServiceConstants.CALL_DURATION_RUNNING_CALL_ID_RESET) {
                    callDuration = mDefaultCallDuration;
                }
                currCallData.setCallDuration(callDuration, currCallData.getCallStatus());

                CallData data = mCallDataMap.put(currCallData.getTelecomCallId(), currCallData);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PUT,
                        " CallStateManager updateExistingCallData data is not null",
                        "CallStateManager updateExistingCallData put "  + (null != data));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " put "
                        + (null != data));
                mIdToCallMap.put(currCallData.getCallId(), new Pair<>(currCallData, call));
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_PREV_CALL_DATA_IS_TRUE,
                        "currCallData.equals(prevCallData) true");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "currCallData.equals(prevCallData) true");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CREATE_CALL_DATA_FROM_CALL_WAS_NOT_SUCCESS);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    LOG_CREATE_DATA_OBJECT);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_UPDATED, isUpdated);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isUpdated " + isUpdated);
        TraceLog.exitLog();
        return isUpdated;
    }

    /**
     * @brief Function is called when there is a new Call object
     * @param call : New Call object
     * @return boolean: true if there is any change in the CallData, otherwise false
     */
    private boolean newCallData(Call call) {
        TraceLog.entryLog();
        boolean isUpdated = false;
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PREV_CALL_DATA_IS_NULL,
                "prevCallData is null");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "prevCallData is null");
        CallData currCallData = new CallData();
        currCallData.setCallId(getCallId());
        call.registerCallback(mCallCallback);

        if (createCallDataObjectFromCall(currCallData, call)) {
            // New call is not added if the call status is terminated
            if (currCallData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                isUpdated = true;
                // CACDF-6503 - Call duration reference is kept in the CallData
                currCallData.setCallDuration(mDefaultCallDuration, currCallData.getCallStatus());

                CallData callData = mCallDataMap.put(currCallData.getTelecomCallId(),
                        currCallData);
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NEW_CALL_DATA_PUT,
                        "CallStateManager newCallData callData is not null",
                        " CallStateManager newCallData callData put " + (null != callData));
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " put "
                        + (null != callData));
                mIdToCallMap.put(currCallData.getCallId(),
                        new Pair<>(currCallData, call));
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_NEW_CALL_IS_NOT_ADDED,
                        "new Call is not added since it is Terminated");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "new Call is not added since it is Terminated");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_CSM_NEW_CALL_DATA_CREATE_CALL_DATA_FROM_CALL_WAS_NOT_SUCCESS);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    LOG_CREATE_DATA_OBJECT);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NEW_CALL_DATA_CREATE_CALL_DATA_IS_UPDATED, isUpdated);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isUpdated " + isUpdated);
        TraceLog.exitLog();
        return isUpdated;
    }

    /**
     * @brief Function to get the call number from Call object
     * @param call : Call object
     * @return String: Call number
     */
    public String getNumberFromCallObject(Call call) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_DATA_GET_CALL_NUMBER,
                "call number from call object");
        String number = "";
        if (call != null) {
            Call.Details details = call.getDetails();

            if (details != null) {
                GatewayInfo gatewayInfo = details.getGatewayInfo();

                if (gatewayInfo != null) {
                    number = gatewayInfo.getOriginalAddress().getSchemeSpecificPart();
                } else if (details.getHandle() != null) {
                    number = details.getHandle().getSchemeSpecificPart();
                } else {

                    //Do nothing.
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DETAILS_IS_NULL,
                        "CSM getNumberFromCallObject details is null");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "details is null");
            }

        }
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                .PS_CSM_GET_NUMBER_FROM_CALL_OBJ_NUMBER, "number " + number, Log.INFO);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "number " + number);
        TraceLog.exitLog();
        return number;
    }

    /**
     * @brief Method to check and notify miss call
     * @param call :  Call object instance
     */
    private void checkAndNotifyMissCall(Call call) {
        TraceLog.entryLog();
        if (call != null) {
            String missedCallTelecomId = getTelecomCallId(call);
            int callState = call.getState();
            TraceLog.log(PhoneServiceConstants.TAG, "CSM_MissCall_TelecomId: "
                    + missedCallTelecomId + " CallState: " + callState);
            sLogerInstance.info(PhoneServiceLogIds.CSM_MISSEDCALL_TELECOM_ID_CALL_STATE,
                    "missedCallTelecomId: " + missedCallTelecomId + " CallState: " + callState);
            sLogerInstance.info(PhoneServiceLogIds.CSM_MISSEDCALL_DATA_MAP,
                    "mMissedCallMap: " + mMissedCallDataMap);
            /*If callstate of a particular TelecomId changes from RINGING to DISCONNECTED, DM need
            to identify it as a missed call and notify the misscall info. to PhoneHMI*/
            if (callState != Call.STATE_DISCONNECTED) {
                mMissedCallDataMap.put(missedCallTelecomId, callState);
            } else {
                if (mMissedCallDataMap.containsKey(missedCallTelecomId)
                        && mMissedCallDataMap.get(missedCallTelecomId).equals(Call.STATE_RINGING)) {
                    broadcastMissCall(call);
                } else {
                    //Do Nothing
                }
                if (mMissedCallDataMap.containsKey(missedCallTelecomId)) {
                    mMissedCallDataMap.remove(missedCallTelecomId);
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.CSM_MISSEDCALL_DATA_MAP,
                    "mMissedCallMap: " + mMissedCallDataMap);
            TraceLog.log(PhoneServiceConstants.TAG, "mMissedCallMap: " + mMissedCallDataMap);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_NULL_CALL);
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_CSM_CHECK_AND_NOTIFY_MISS_CALL_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the Call object corresponding to the CallData object
     * @param callData : CallData object
     * @return Call: Call object
     */
    private Call getCallObjectFromCallData(CallData callData) {
        TraceLog.entryLog();
        Call call = null;
        if (callData != null && mIdToCallMap.size() >= PhoneServiceConstants.DEFAULT_VALUE) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData.getCallId() "
                    + callData.getCallId()
                    + " callData.getCallNumber() " + callData.getCallNumber());
            Pair<CallData, Call> pair = mIdToCallMap.get(callData.getCallId());
            if (pair != null) {
                call = pair.second;
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PAIR_IS_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "pair is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_IS_GET_CALL_OBJ_FROM_CALL_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mIdToCallMap or callData is null");
        }
        TraceLog.exitLog();
        return call;
    }

    /**
     * @brief Function to get CallData object from Call object
     * @param callData : instance of CallData
     * @param call :     instance of Call
     * @return boolean: true if success, else false
     */
    private boolean createCallDataObjectFromCall(CallData callData, Call call) {
        boolean isSuccess;
        TraceLog.entryLog();

        if (callData != null && call != null && call.getDetails() != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL, call.toString(),
                    "call " + call.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call " + call.toString());
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DETAILS, call.getDetails().toString(),
                    "call.getDetails().toString() "
                    + call.getDetails().toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call.getDetails().toString() "
                    + call.getDetails().toString());
            callData.setCallStatus(getCallStatusForCallData(call.getState()));
            callData.setDeviceId(call.getDetails().getAccountHandle().getId());
            callData.setCallNumber(getNumberFromCallObject(call));
            callData.setCanConference(!call.getConferenceableCalls().isEmpty());
            callData.setIsConference(call.getDetails()
                    .hasProperty(Call.Details.PROPERTY_CONFERENCE));
            callData.setTelecomCallId(getTelecomCallId(call));
            callData.setHasParent(call.getParent() != null);
            callData.setHasChildren(!call.getChildren().isEmpty());

            //CACDF-59567 - Fix for switching from CL to native.
            if (call.getDetails().getDisconnectCause()
                    != null && call.getState() == CallData.CALL_STATE_TERMINATED) {
                DisconnectCause disconnectCause = call.getDetails().getDisconnectCause();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "disconnectCause:: "
                        + "code :: " + disconnectCause.getCode());
                sLogerInstance.info(PhoneServiceLogIds.PS_CALL_DSCN_REASON,
                        disconnectCause.getCode());
                callData.setCallDisconnectionCause(disconnectCause.getCode());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "currCallData :: "
                        + callData.toString());
                sLogerInstance.info(PhoneServiceLogIds.PS_CALL_DSCN_CALL_DATA, callData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DSCN_CALL_DATA,
                        "callNum and callName: " + callData.callDataValues(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                        + callData.callDataValues());
            }
            // CACDF-71162: Optimization of ContactName service call,
            // need to set name and ID within calldata.
            setContactNameAndContactId(callData);
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CALL_DATA_CALL_DATA_OBJECT,
                    " callData= " + callData.toString());
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATUS, callData.getCallStatus());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData = "
                    + callData.toString());
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATUS,
                    " call name and number = " + callData.callDataValues(), Log.INFO);

            isSuccess = true;
        } else {
            isSuccess = false;
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_DETAILS_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callData or call or call.getDetails() is null");
        }
        TraceLog.exitLog();
        return isSuccess;
    }

    /**
     * @brief Function used to set contact name and contact id
     * @param callData : represent current callData
     */
    private void setContactNameAndContactId(CallData callData) {
        TraceLog.entryLog();
        if (callData != null && mPhoneServiceManager != null) {
            //Set contact name and ID only if pbap connected as true.
            if (callData.getDeviceId() != null
                    && mPhoneServiceManager.getPbapConnectionStatus(callData.getDeviceId())) {
                ContactEntry contactEntry = mPhoneServiceManager
                        .getContactDataFromNumber(callData.getDeviceId(), callData.getCallNumber());
                if (contactEntry != null) {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_CSM_SET_CONTACTNAME_AND_ID_ENTRY);
                    // Set contact name and ID from contact entry. If contact name is not available in contact entry,
                    // set name as empty string and ID as invalid
                    if (contactEntry.getContactName() != null) {
                        callData.setContactName(contactEntry.getContactName().getDisplayName());
                    } else {
                        callData.setContactName(PhoneServiceConstants.EMPTY_STRING);
                    }
                    callData.setContactId(contactEntry.getContactId());
                } else {
                    callData.setContactName(PhoneServiceConstants.EMPTY_STRING);
                    callData.setContactId(PhoneServiceConstants.INVALID_VALUE);
                }
            } else {
                callData.setContactName(PhoneServiceConstants.EMPTY_STRING);
                callData.setContactId(PhoneServiceConstants.INVALID_VALUE);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "pbap not connected");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_CSM_SCAID_CALL_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to map the Call object status to CallData object
     * @param callStatus : Call status from Call object
     * @return int: Call status as per CallData
     */
    public int getCallStatusForCallData(int callStatus) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_STATUS_FOR_CALL_DATA_CALL_STATUS, callStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callStatus " + callStatus);
        int status = CallData.CALL_STATE_TERMINATED;
        switch (callStatus) {
            case Call.STATE_DIALING:
            case Call.STATE_CONNECTING:
                status = CallData.CALL_STATE_DIALING;
                break;
            case Call.STATE_ACTIVE:
            case Call.STATE_DISCONNECTING:
                status = CallData.CALL_STATE_ACTIVE;
                break;
            case Call.STATE_RINGING:
                status = CallData.CALL_STATE_INCOMING;
                break;
            case Call.STATE_HOLDING:
                status = CallData.CALL_STATE_HOLD;
                break;
            default:
                break;
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_STATUS_FOR_CALL_DATA_STATUS, status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "status " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Check and broadcast the event if the call state is valid
     */
    public void broadcastCallStatusChanged() {
        TraceLog.entryLog();
        manageCallAudio();
        notifyCallStateToDmm();
        checkDefaultRingtonePlay();
        mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                        .NOTIFY_CALL_STATUS, new Bundle());
        mDeviceServiceStatus.broadCastVehicleCallbacks(PhoneServiceConstants.NotificationType
                        .NOTIFY_THREE_CALL_AVAILABILITY_CHANGED, new Bundle());
        manageCallDuration();
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_BROADCAST_CALL_STATUS_CHANGED_CALL_DATA_MAP_SIZE,
                mCallDataMap.size());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallDataMap.size() "
                + mCallDataMap.size());
        manageMuteInDialState();
        TraceLog.exitLog();
    }

    /**
     * @brief Check and broadcast the event if the call state is valid
     */
    private void manageMuteInDialState() {
        TraceLog.entryLog();
        boolean micMute = false;
        List<CallData> callDataList = getNotifiedCallList();
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                //CACDF-76366 Fix for Mute updation during dialing
                if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_DIALING
                        && callData.getCallId() != mLastDialedCallId) {
                    if (mPhoneAudioSignalProcessingManager != null) {
                        micMute = mPhoneAudioSignalProcessingManager.getMicMuteFromAmm();
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "micMute : "
                                + micMute);
                        sLogerInstance.info(PhoneServiceLogIds
                                .CSM_MANAGE_MUTE_IN_DIAL_MIC_STATUS, micMute);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "mPhoneAudioSignalProcessingManager is null");
                        sLogerInstance.warn(PhoneServiceLogIds.CSM_MANAGE_MUTE_IN_DIAL_MPASPM_IS_NULL);
                    }
                    int micMuteStatus = (micMute == true) ? PhoneServiceConstants.MUTE_TRUE : PhoneServiceConstants
                            .MUTE_FALSE;
                    if (mDeviceServiceStatus != null) {
                        Bundle bundle = new Bundle();
                        bundle.putInt(PhoneServiceConstants.BUNDLE_INT_MICMUTE_STATUS, micMuteStatus);
                        mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                                .NOTIFY_MIC_MUTE_STATUS, bundle);
                        mLastDialedCallId = callData.getCallId();
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mDeviceServiceStatus is null");
                        sLogerInstance.warn(PhoneServiceLogIds
                                .CSM_MANAGE_MUTE_IN_DIAL_MDEVICESERVICE_STATUS_IS_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mLastDialedCallId is not equal");
                    sLogerInstance.warn(PhoneServiceLogIds.CSM_MANAGE_MUTE_IN_DIAL_MLASTDIALEDCALLID_NOT_EQUAL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "manageMuteInDial calldatalist null");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_MANAGE_MUTE_IN_DIAL_CALLDATALIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check if Dial is available
     * @return boolean : true if dial feature is available
     */
    public boolean isDialFeatureAvailable() {
        TraceLog.entryLog();
        boolean isDialFeatureAvailable = true;
        if (isCallAvailable()) {
            List<CallData> callDataList = getCallListForHmi();
            if (callDataList != null && !callDataList.isEmpty()) {
                if (callDataList.size() == PhoneServiceConstants.CALL_LIST_SIZE_TWO) {
                    TraceLog.log(PhoneServiceConstants.TAG, "MultiCall available");
                    isDialFeatureAvailable = false;
                }
                for (CallData callData : callDataList) {
                    // if active call is conference/incoming/dialling dial should not be started
                    if (callData.getIsConference()
                            || callData.getCallStatus() == CallData.CALL_STATE_INCOMING
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        isDialFeatureAvailable = false;
                        break;
                    }
                }
            } else {
                isDialFeatureAvailable = true;
                TraceLog.log(PhoneServiceConstants.TAG, "Call list Empty");
            }
        } else {
            isDialFeatureAvailable = true;
            TraceLog.log(PhoneServiceConstants.TAG, "No Call available");
        }
        TraceLog.exitLog();
        TraceLog.log(PhoneServiceConstants.TAG, "isDialFeatureAvailable - "
                + isDialFeatureAvailable);
        return isDialFeatureAvailable;
    }

    /**
     * @brief Method to stop default ringtone play when there is no incoming call is available.
     */
    private void checkDefaultRingtonePlay() {
        TraceLog.entryLog();
        String incomingCallAvailable = checkIncomingCallAvailable(getNotifiedCallList());
        if (PhoneServiceConstants.EMPTY_STRING.equals(incomingCallAvailable)
                && mInbandSupportManager != null) {
            //CACDF-162811 Fix for block start ringtone play after incoming call end
            mInbandSupportManager.setDefaultRingtonePlaying(false);
            if (mInbandSupportManager.isRingtonePlaying()) {
                mInbandSupportManager.stopRingtonePlay();
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Ringtone not playing");
                sLogerInstance.info(PhoneServiceLogIds.CSM_CDRP_RINGTONE_NOT_PLAYING);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "incomingCall Available ");
            sLogerInstance.info(PhoneServiceLogIds.CSM_CDRP_INCOMINGCALL_AVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Check and broadcast the event if the call state is valid
     */
    private void broadcastMissCall(Call call) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.CSM_BMC_CALL_ENTRY);
        if (call != null && call.getDetails() != null) {
            TraceLog.log(PhoneServiceConstants.TAG, "CallerName - "
                    + call.getDetails().getCallerDisplayName() + ",CallerId - "
                    + getNumberFromCallObject(call));
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PHONE_SERVICE_NUMBER, call.getDetails().getCallerDisplayName(), Log.INFO);
            Bundle bundle = new Bundle();
            TraceLog.log(PhoneServiceConstants.TAG, "Device Id - "
                    + call.getDetails().getAccountHandle().getId());
            bundle.putString(PhoneServiceConstants.CONST_CALLER_NUMBER, getNumberFromCallObject(call));
            bundle.putString(PhoneServiceConstants.CONST_DEVICE_ID, call.getDetails().getAccountHandle().getId());
            //fix for CACDF-32263 : blocking of missed call notification will be handled in hmi.
            mDeviceServiceStatus.notifyMissCallAlert(bundle);
            sLogerInstance.info(PhoneServiceLogIds.CSM_BMC_CALL_ID, getCallId());
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_BMC_CALL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to manage the call duration
     */
    private void manageCallDuration() {
        TraceLog.entryLog();
        List<CallData> list = getNotifiedCallList();
        if (list != null && !list.isEmpty()
                && list.size() == PhoneServiceConstants.COUNT_ONE) {
            CallData callData = list.get(PhoneServiceConstants.COUNT_ZERO);
            if (callData != null) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SINGLE_CALL_STATUS,
                        callData.getCallStatus(),
                        " Single call callData.getCallStatus() "
                        + callData.getCallStatus());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        " Single call callData.getCallStatus() "
                                + callData.getCallStatus());
                if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                        || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                    mCurrentActiveCallId = callData.getCallId();
                    startCallDurationTimer();
                } else if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                    stopCallDurationTimer();
                    mCurrentActiveCallId = PhoneServiceConstants.CURRENT_ACTIVE_CALL_ID_RESET;
                } else {
                    //Do nothing.
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_MANAGE_CALL_DURATION_CALL_DATA_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData is null ");
            }
        } else {
            //CACDF-9890 - Commented for the call duration of the hold call in multi-call scenario.
            for (CallData callData : list) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MULTI_CALL_STATUS, callData.getCallStatus(),
                        "Multi call " + callData.getCallStatus());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Multi call "
                        + "callData.getCallStatus() " + callData.getCallStatus());
                if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                    mCurrentActiveCallId = callData.getCallId();
                    startCallDurationTimer();
                    break;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify call State to DMM
     */
    private void notifyCallStateToDmm() {
        TraceLog.entryLog();
        boolean isCallActive;
        if (mCallDataList != null) {
            for (CallData callData : mCallDataList) {
                if (callData != null && callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                    isCallActive = PhoneServiceConstants.ACTIVE;
                    mPhoneServiceManager.notifyCallStateToDmm(isCallActive);
                    sLogerInstance.info(PhoneServiceLogIds.CSM_SEND_ACTIVE_TO_DMM);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CSM send Active to DMM");
                } else {
                    isCallActive = PhoneServiceConstants.NOT_ACTIVE;
                    mPhoneServiceManager.notifyCallStateToDmm(isCallActive);
                    sLogerInstance.info(PhoneServiceLogIds.CSM_SEND_NOT_ACTIVE_TO_DMM);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CSM send Not Active to DMM");
                }
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function to manage the audio service connection when call is initiated and terminated
     */
    private void manageCallAudio() {
        TraceLog.entryLog();
        List<CallData> list = getCallListForHmi();
        mPhoneAudioManager = PhoneAudioManager.getInstance();
        if (mPhoneAudioManager != null && list != null) {
            manageVrConnectionOnCall();
            if (list.size() == PhoneServiceConstants.COUNT_ONE) {
                CallData callData = list.get(0);
                if (callData != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MANAGE_CALL_AUDIO_CALL_STATUS,
                            callData.getCallStatus());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData.getCallStatus() "
                            + callData.getCallStatus());
                    if (mAudioDataMap.get(callData.getDeviceId()) != null) {
                        mAudioState = mAudioDataMap.get(callData.getDeviceId());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "ManageCallAudio mAudioState" + mAudioState);
                    } else if (mPhoneServiceManager != null) {
                        // In case of mAudioDataMap is getting as null,
                        // need to get audio state via service call
                        mAudioState = mPhoneServiceManager.getAudioState(callData.getDeviceId());
                    } else {
                        //Do nothing.
                    }
                    switch (callData.getCallStatus()) {
                        case CallData.CALL_STATE_ACTIVE:
                        case CallData.CALL_STATE_HOLD:
                        case CallData.CALL_STATE_DIALING:
                            manageScoForValidCallAndAudioInHu();
                            break;
                        case CallData.CALL_STATE_INCOMING:
                            // CACDF-13215 - Inaband support check.
                            checkScoConnectionForRing(callData);
                            break;
                        default:
                            break;
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_MANAGE_CALL_AUDIO_CALL_DATA_NULL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData is null ");
                }
            } else if (list.size() > PhoneServiceConstants.COUNT_ONE) {
                // CACDF-89233 - Pause Entertainment audio during incoming call
                if (!isCheckIncomingCallAvailable(list)) {
                    for (CallData callData : list) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                || callData.getCallStatus() == CallData.CALL_STATE_HOLD
                                || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_SWITCH_AUDIO_FOR_MULTICALL);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "Audio switch on multi call ");
                            switchAudioBasedOnAudioConnection(callData);
                            break;
                        }
                    }
                } else {
                    List<String> audioUpdatedDevices = new ArrayList<>(mAudioDataMap.keySet());
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_CSM_MANAGE_CALL_AUDIO_INCOMING_CALL_AVAILABLE_ELSE);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            LOG_AUDIO_UPDATED_DEVICES + audioUpdatedDevices);
                    //Handling If Two call with audio being connected to HU and Incoming call available case.
                    //If any device audio is connected to Head Unit and has a valid call
                    //then switch or abandon audio focus based on the audio connection
                    if (isValidCallAndAudioConnectedInHeadUnit(audioUpdatedDevices)) {
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CSM_MANAGE_CALL_AUDIO_VALID_CALL_AUDIO_CONNECTED_ENTRY);
                        for (CallData callData : list) {
                            if (callData != null) {
                                if ((callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                        || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                                        || callData.getCallStatus() == CallData.CALL_STATE_HOLD)) {
                                    switchAudioBasedOnAudioConnection(callData);
                                    sLogerInstance.warn(PhoneServiceLogIds
                                            .PS_CSM_MANAGE_CALL_AUDIO_SWITCH_AUDIO_ON_CONNECTION_ENTRY);
                                    break;
                                }
                            } else {
                                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_CALLDATA_NULL);
                                sLogerInstance.warn(PhoneServiceLogIds
                                        .PS_CSM_VALID_AND_AUDIO_CONNECTED_CALLDATA_IS_NULL);
                            }
                        }
                    } else {
                        for (CallData callData : list) {
                            // If any incoming call available, check sco connection for Ringtone play
                            // and USB playback will be paused if it is playing in background.
                            if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_SWITCH_AUDIO_FOR_INCOMINGCALL);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "Audio switch on incoming call ");
                                checkScoConnectionForRing(callData);
                            }
                        }
                    }
                }
            } else {
                //Do nothing.
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phoneAudioManager is NULL");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_MCA_PHN_AUDIO_MNGR_NULL);
        }
        // CACDF-30241 - Handled stop interrupt based on the raw call list.
        manageCallAudioStopInterrupt();
        TraceLog.exitLog();
    }

    /**
     * @brief Function for Start or stop interrupt request based on valid call and audio connection
     */
    private void manageScoForValidCallAndAudioInHu() {
        TraceLog.entryLog();
        List<String> audioUpdatedDevices = new ArrayList<>(mAudioDataMap.keySet());
        boolean isValid = isValidCallAndAudioConnectedInHeadUnit(audioUpdatedDevices);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "interruptBasedOnValidcallAndAudioInHU isValid " + isValid);
        sLogerInstance.info(PhoneServiceLogIds.CSM_MANAGE_SCO_VALIDCALL_AND_AUDIO_IN_HU, isValid);
        //If valid call and audio is available in HU , then request start interrupt.
        // Otherwise abandon the call.
        if (isValid) {
            switchAudioFocus(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "requested abandon");
            sLogerInstance.info(PhoneServiceLogIds.CSM_MANAGE_SCO_VALIDCALL_REQUEST_ABANDON);
            mPhoneAudioManager.abandonAudioOnCallTransferred();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to manage VR connection when call received
     */
    private void manageVrConnectionOnCall() {
        TraceLog.entryLog();
        float activeCallAvailableCount = activeCallAvailableCount();
        if (activeCallAvailableCount > PhoneServiceConstants.DEFAULT_INT_VALUE) {
            mPhoneAudioManager.checkAndStopActiveVr();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "activeCallAvailableCount " + activeCallAvailableCount);
            sLogerInstance.warn(PhoneServiceLogIds.CSM_MANAGE_VR_CONNECTION_CALL_AVAILABLE_COUNT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to delay stop Interrupt request.
     */
    private void startInterruptDelayTimer() {
        TraceLog.entryLog();
        if (mStartInterruptCountDownTimer == null) {
            mStartInterruptCountDownTimer = new CountDownTimer(PhoneServiceConstants
                    .THREE_HUNDRED_MS, PhoneServiceConstants.HUNDRED_MS) {
                @Override
                public void onTick(long millisUntilFinished) {
                    //do nothing.
                }

                @Override
                public void onFinish() {
                    if (isNoCallAvailable()) {
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SIDT_CALL_NOT_AVAILABLE);
                        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
                        PhoneInfotainmentStateManager phoneInfotainmentStateManager
                                = mPhoneServiceManager.getIsmManager();
                        if (phoneInfotainmentStateManager != null) {
                            phoneInfotainmentStateManager
                                    .setPhoneCallStateToIsm(EPhoneCallState.NOT_ACTIVE, false);
                        }
                        if (mInbandSupportManager != null
                                && mInbandSupportManager.isRingtonePlaying()) {
                            mInbandSupportManager.stopRingtonePlay();
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SIDTF_INBAND_SUPPORT_MANAGER_NULL);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "startInterruptDelayTimer inbandSupportManager null");
                        }
                        if (phoneAudioManager != null) {
                            phoneAudioManager.requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.STOP,
                                    PhoneServiceConstants.INVALID_VALUE);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "startInterruptDelayTimer onFinish: Call still available");
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SIDTF_CALL_STILL_AVAILABLE);
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PS_CSM_START_INTERRUPT_DELAY_TIMER_FINISH);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "startInterruptDelayTimer timer finished");
                    mStartInterruptCountDownTimer = null;
                }
            }.start();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether no call is available.
     * @return boolean: true if call is terminated or there is no call, otherwise false.
     */
    private boolean isNoCallAvailable() {
        boolean status = true;
        List<CallData> callList = new ArrayList<>(mCallDataMap.values());
        if (!callList.isEmpty()) {
            for (CallData callData : callList) {
                if (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                    status = false;
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isNoCallAvailable :" + status);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_CHECK_CALL_TERMINATED_STATUS, status);
        TraceLog.exitLog();
        return status;
    }


    /**
     * @brief Method to manage stop interrupt handling based on call status.
     */
    private void manageCallAudioStopInterrupt() {
        TraceLog.entryLog();
        List<CallData> callDataList = getCallListForAudio();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (phoneAudioManager != null) {
            if (callDataList.isEmpty()) {
                phoneAudioManager.setLatestInterruptSourceId(PhoneServiceConstants.INVALID_VALUE);
                //If calllist is empty then inform to phoneAudioManager,call audiomap is unavailable
                phoneAudioManager.setCallAudioMapValueAvailable(false);
            } else {
                phoneAudioManager.setCallAudioMapValueAvailable(true);
            }
            if (!callDataList.isEmpty() && callDataList.size() == PhoneServiceConstants.COUNT_ONE) {
                CallData callData = callDataList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO);
                // CACDF-30241 - Handled stop interrupt when the raw call list size is one
                // and status is terminated.
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_GET_CALL_LIST_FOR_AUDIO_CALL_DATA,
                        callData.toString());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_NAME_AND_NUM,
                        callData.callDataValues(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                        + callData.callDataValues());
                if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                    //CACDF-75247 - To avoid crash Called startInterruptDelayTimer from within the main
                    //thread using a handler.
                    new Handler(mContext.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            startInterruptDelayTimer();
                        }
                    });
                    phoneAudioManager.setCallAudioMapValueAvailable(false);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phoneAudioManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to switch or abandon audio focus based on the audio connection.
     * @param callData : Contains the current active call data
     */
    private void switchAudioBasedOnAudioConnection(@NonNull CallData callData) {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        int latestInterruptId;
        int lastInterruptId;
        if (phoneAudioManager != null) {
            if (mAudioDataMap.get(callData.getDeviceId()) != null) {
                mAudioState = mAudioDataMap.get(callData.getDeviceId());
            } else {
                // In case of mAudioDataMap is getting as null,
                // need to get audio state via service call
                mAudioState = mPhoneServiceManager.getAudioState(callData.getDeviceId());
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SWITCH_AUDIO_BASED_CONNECTION_AUDIO_STATE,
                    mAudioState, LOG_AUDIO_STATE + mAudioState);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_AUDIO_STATE + mAudioState);

            // CACDF-91498 - Resume audio playback after incoming call reject
            latestInterruptId = phoneAudioManager.getLatestInterruptSourceId();
            lastInterruptId = phoneAudioManager.getLastInterruptSourceId();
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_SABAC_LATEST_AND_LAST_INTERRUPTED_SOURCE_ID,
                    new Integer[]{latestInterruptId, lastInterruptId});
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "SABAC latestInterruptId : " + latestInterruptId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "SABAC lastInterruptId : " + lastInterruptId);

            if (lastInterruptId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU
                    || lastInterruptId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL) {
                if (mAudioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED
                        || mAudioState == PhoneServiceConstants.STATE_AUDIO_CONNECTING) {
                    phoneAudioManager.abandonAudioOnCallTransferred();
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_CSM_SABAC_AUDIO_STATE_IS_NOT_EXPECTED);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "SABAC audio state is not expected");
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_CSM_SABAC_LATEST_AND_LAST_INTERRUPTED_SOURCE_ID_NOT_EXPECTED);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "SABAC last and latest source ID's are not expected");
            }
            switchAudioFocus(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phoneAudioManager is NULL");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_SABOAC_PHN_AUDIO_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function starts the call duration timer
     */
    private void startCallDurationTimer() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DURATION_RUNNING_CALL_ID,
                mCallDurationRunningCallId,
                "mCallDurationRunningCallId "  + mCallDurationRunningCallId);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CURRENT_ACTIVE_CALL_ID, mCurrentActiveCallId,
                " mCurrentActiveCallId " + mCurrentActiveCallId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallDurationRunningCallId "
                + mCallDurationRunningCallId
                + " mCurrentActiveCallId " + mCurrentActiveCallId);
        if (mCallDurationRunningCallId != mCurrentActiveCallId) {
            if (mIdToCallMap.get(mCurrentActiveCallId) != null) {
                Call call = mIdToCallMap.get(mCurrentActiveCallId).second;
                CallData callData = mIdToCallMap.get(mCurrentActiveCallId).first;
                if (call != null && call.getDetails() != null) {
                    if (callData != null) {
                        mStartTime = callData.getCallDuration();
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_START_TIME, "mStartTime",
                            "mStartTime " + mStartTime);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mStartTime "
                            + mStartTime);
                    if (mHandler != null) {
                        mHandler.removeCallbacks(mRunnableCode);
                        mHandler = null;
                    }
                    mHandler = new Handler(Looper.getMainLooper());
                    mRunnableCode = new DurationRunnable();
                    mHandler.post(mRunnableCode);
                    mCallDurationRunningCallId = mCurrentActiveCallId;
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_START_CALL_DURATION_TIMER_CALL_DETAILS_IS_NULL,
                            "call or call.getDetails() is null");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "call or call.getDetails() is null");
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_START_CALL_DURATION_TIMER_MIDTOCALLMAP_GETID_IS_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mIdToCallMap.get(mCurrentActiveCallId) is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function stops the current call duration timer
     */
    private void stopCallDurationTimer() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_STOP_CALL_DURATION_TIMER, "stopCallDurationTimer");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "stopCallDurationTimer");

        if (mHandler != null) {
            mHandler.removeCallbacks(mRunnableCode);
            mHandler = null;
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_STOP_CALL_DURATION_TIMER_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "stopCallDurationTimer mHandler is NULL");
        }
        mCallDurationRunningCallId = PhoneServiceConstants.CALL_DURATION_RUNNING_CALL_ID_RESET;
        mDuration = PhoneServiceConstants.CALL_DURATION_ZERO;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the telecomCallId
     * @param call : Instance of Call object
     * @return String: TelecomCallId will be returned as string
     */
    private String getTelecomCallId(Call call) {
        TraceLog.entryLog();
        String currentCallId = "";
        if (call != null) {
            try {
                currentCallId = (String) call.getDetails().getClass()
                        .getMethod(PhoneServiceConstants.METHOD_GET_TELECOM_CALL_ID)
                        .invoke(call.getDetails());
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException exception) {
                TraceLog.exceptionLog("Exception in getTelecomCallId method", exception);
                sLogerInstance.error(PhoneServiceLogIds.PS_CSM_GET_GET_TELECOM_CALL_ID_REMOTE_EXCEPTION,
                        "IllegalAccessException in getTelecomCallId method",
                        "Exception in getTelecomCallId method" + exception);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_OBJECT_IS_NULL);
            TraceLog.log(PhoneServiceConstants.TAG, "call object is null");
        }
        TraceLog.exitLog();
        return currentCallId;
    }

    /**
     * @brief Function which returns the three way call status
     * @return boolean: true if three way call is available
     */
    public boolean threeWayCallAvailability() {
        TraceLog.entryLog();
        boolean threeWayCallStatus = PhoneConstants.FALSE;
        List<CallData> callDataList = getCallListForHmi();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList.size() " + callDataList.size());
        if (isCallAvailableOnBothPhones(callDataList, true)) {
            for (CallData callData : callDataList) {
                if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    threeWayCallStatus = PhoneConstants.TRUE;
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isCallAvailableOnBothPhones is false");
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_THREEWAY_CALL_STATUS,
                "threeWayCallStatus is" + threeWayCallStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "threeWayCallStatus is :" + threeWayCallStatus);
        return threeWayCallStatus;
    }


    /**
     * @brief Function to get the size of connected device list
     * @return int : size of connected device list
     */
    public int connectedDeviceListSize() {
        int deviceConnectionMapSize = PhoneServiceConstants.DEFAULT_DEVICE_INDEX;
        if (mDeviceConnectionMap != null) {
            sLogerInstance.info(PhoneServiceLogIds.HFP_CONNECTED_DEVICE_LIST_SIZE,
                    mDeviceConnectionMap.size());
            deviceConnectionMapSize = mDeviceConnectionMap.size();
        }
        return deviceConnectionMapSize;
    }


    /**
     * @brief Function to check the call object is from a connected device
     * @param callData : CallData object to check
     * @return true if from a connected device, otherwise false
     */
    private boolean isDeviceConnected(CallData callData) {
        TraceLog.entryLog();
        boolean isConnected = false;
        if (callData != null) {
            String deviceId = callData.getDeviceId();
            if (mDeviceConnectionMap != null && mDeviceConnectionMap.containsKey(deviceId)) {
                isConnected = true;
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_IS_DEVICE_CONNECTED_DEVICE_ID, deviceId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId
                    + "isConnected: " + isConnected);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_NULL_CALL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_CONNECTED, isConnected,
                "isConnected " + isConnected);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isConnected " + isConnected);
        TraceLog.exitLog();
        return isConnected;
    }

    /**
     * @brief Function to check the call from the own device number
     * @param call : CallData object to check
     * @return true if call from the same connected device number, otherwise false
     */
    private boolean isCallFromOwnNumber(Call call) {
        TraceLog.entryLog();
        boolean isCallFromOwnNumber = false;
        if (call != null && mPhoneServiceManager != null) {
            isCallFromOwnNumber =  mPhoneServiceManager.getOwnPhoneNumber(call);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_IS_CALL_FROM_OWN_NUMBER_CALLDATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_NULL_CALL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_CALL_FROM_OWN_NUMBER, isCallFromOwnNumber,
                "isCallFromOwnNumber " + isCallFromOwnNumber);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isCallFromOwnNumber " + isCallFromOwnNumber);
        TraceLog.exitLog();
        return isCallFromOwnNumber;
    }

    /**
     * @brief Function to check if call is in Apple Device.
     * @param call : The Call invoking this method.
     * @return true if call in Apple Device , otherwise false
     */
    private boolean isCallInAppleDevice(Call call) {
        TraceLog.entryLog();
        boolean isCallInAppleDevice = false;
        if (call != null && call.getDetails() != null && call.getDetails().getAccountHandle() != null) {
            String deviceId = call.getDetails().getAccountHandle().getId();
            Map<String, DeviceData> pairedDeviceListMap = mPhoneServiceManager.getPairedDeviceList();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device Id" + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.CSM_GET_DEVICE_ID, deviceId);
            if (pairedDeviceListMap != null && !pairedDeviceListMap.isEmpty()) {
                DeviceData deviceData = pairedDeviceListMap.get(deviceId);
                if (deviceData != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_DEVICE_DATA,
                            "DeviceData : " + deviceData.toString());
                    isCallInAppleDevice = deviceData.isAppleorNot();
                    if (isCallInAppleDevice) {
                        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_APPLE_DEVICE_DEVICEID, deviceId);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Its android device");
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Device data null");
                sLogerInstance.warn(PhoneServiceLogIds.CSM_GET_DEVICE_DATA_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " isCallInAppleDevice " + isCallInAppleDevice);
        sLogerInstance.info(PhoneServiceLogIds.PS_PAM_APPLE_DEVICE_STATUS, isCallInAppleDevice);
        TraceLog.exitLog();
        return isCallInAppleDevice;
    }

    /**
     * @brief Function to check the call from the own device number
     * @param call : CallData object to check
     * @param callAdded : call added or removed
     * @return true if call from the same connected device number, otherwise false
     */
    private void broadCastVrStatus(Call call, boolean callAdded) {
        TraceLog.entryLog();
        if (mPhoneServiceManager != null) {
            if (callAdded) {
                mPhoneServiceManager.broadCastVrStatus(call);
            } else {
                mPhoneServiceManager.clearFakeCallStatus(call);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method will be notified if max count reached device is
     *        deleted from the service.
     * @param deviceId : The deleted device id
     */
    public void notifyDeviceDeletion(String deviceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PA_CSM_DELETED_DEVICE, deviceId);
        mAudioDataMap.remove(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to transfer VR status.
     * @param vrState : VR state
     */
    @Override
    public void setVrState(int vrState) {
        TraceLog.entryLog();
        if (mPhoneServiceManager != null) {
            mPhoneServiceManager.setVrState(vrState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage call audio when siri deactivated.
     */
    public void manageFakeCallAudioInCallActive() {
        if (mCallDataList != null && !mCallDataList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "manageCallAudio in call active ");
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MANAGE_FAKE_CALL_STATUS_WHEN_CALL_DATA_LIST
                    , mCallDataList.size());
            manageCallAudio();
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call data list null");
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MANAGE_FAKE_CALL_STATUS_WHEN_CALL_ACTIVE);
    }

    /**
     * @brief Method to manage fake call status.
     * @param fakeCallState : state of fake call
     */
    @Override
    public void manageFakeCallAudio(int fakeCallState) {
        setVrState(fakeCallState);
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (phoneAudioManager != null) {
            // CACAQ-9197 - Audio source id 109 is used for Fake call audio.
            phoneAudioManager
                    .manageVrAudio(fakeCallState, AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "FakeCallStatus " + fakeCallState);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_MANAGE_FAKE_CALL_STATUS, fakeCallState);
    }

    /**
     * @brief Method to notify mic mute state change.
     * @param micMuteState : mic mute status.
     */
    @Override
    public void onMicMuteStateChanged(int micMuteState) {
        TraceLog.entryLog();
        if (mDeviceServiceStatus != null) {
            Bundle bundle = new Bundle();
            bundle.putInt(PhoneServiceConstants.BUNDLE_INT_MICMUTE_STATUS, micMuteState);
            mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                    .NOTIFY_MIC_MUTE_STATUS, bundle);
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mDeviceServiceStatus is null");
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onMicMuteStateChanged micMuteState : "
                + micMuteState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify siri available popup
     */
    public void notifySiriNotAvailablePopUp() {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, PhoneConstants.SIRI_NOTIFY);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        intent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        createExplicitFromImplicitIntentForPU0047(intent, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if any active call available.
     * @return long : count of call available.
     */
    public long activeCallAvailableCount() {
        return getNotifiedCallList()
                    .stream()
                    .filter(callData ->
                            callData.getCallStatus() == CallData.CALL_STATE_INCOMING
                                    || callData.getCallStatus() == CallData.CALL_STATE_HOLD
                                    || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                    || callData.getCallStatus() == CallData.CALL_STATE_DIALING)
                    .count();

    }

    /**
     * @brief Method to check if any active call exist.
     * @return long : count of call available.
     */
    private long getActiveCallCount() {
        return getNotifiedCallList()
                .stream()
                .filter(callData ->
                        callData.getCallStatus() == CallData.CALL_STATE_HOLD
                                || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                || callData.getCallStatus() == CallData.CALL_STATE_DIALING)
                .count();

    }

    /**
     * @brief Method used to initialize values.
     */
    private void init() {
        TraceLog.entryLog();
        populateConnectionMap();
        TraceLog.exitLog();
    }

    /**
     * Class to listen to the InCallService connection
     */
    private class InCallServiceConnection implements ServiceConnection {

        /**
         * @brief Called when a connection to the Service has been established
         * @param name :   component name of the service
         * @param binder : The IBinder of the Service's communication channel
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (binder != null) {
                mInCallService = ((TelInCallService.LocalBinder) binder).getService();
                mInCallService.registerCallback(CallStateManager.this);
            }
        }

        /**
         * @brief Called when a connection to the Service has been lost
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mInCallService.unregisterCallback();
            mInCallService = null;
        }
    }

    /**
     * @brief Class implements the Runnable interface to calculate call duration
     */
    private class DurationRunnable implements Runnable {

        /**
         * @brief Function executes every 1000ms to calculate the call duration
         */
        @Override
        public void run() {
            if (mDefaultCallDuration > PhoneServiceConstants.CALL_DURATION_RUNNING_CALL_ID_RESET) {
                mDuration = mDefaultCallDuration - mStartTime;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        " System.currentTimeMillis() " + System.currentTimeMillis()
                                + " mStartTime " + mStartTime
                                + " mDuration = " + mDuration);
                mDeviceServiceStatus.broadCastCallbacks(PhoneServiceConstants.NotificationType
                        .NOTIFY_CALL_DURATION, new Bundle());
                if (mHandler != null) {
                    mHandler.postDelayed(this, PhoneServiceConstants.CALL_DURATION_DELAY);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_HANDLER_IS_NULL);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mHandler is null");
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DEFAULT_DURATION_RESET,
                        "mDefaultCallDuration " + mDefaultCallDuration);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mDefaultCallDuration" + mDefaultCallDuration);
            }
        }
    }

    /**
     * @brief Class implements the Runnable for start ring timer
     */
    private class StartRingTimerRunnable implements Runnable {

        /**
         * @brief variable for calldata
         */
        private CallData mCallData;

        /**
         * @brief constructor for StartRingTimerRunnable
         */
        public StartRingTimerRunnable(CallData calldata) {
            this.mCallData = calldata;
        }

        /**
         * @brief Function to start ringtone timer
         */
        @Override
        public void run() {
            startRingTimer(mCallData);
        }
    }


    /**
     * @brief Class implements the Runnable for default call duration.
     */
    public class DefaultDurationRunnable implements Runnable {
        /**
         * @brief Function executes every 1000ms to calculate the call duration
         */
        @Override
        public void run() {
            //CACDF-6503 - call duration is calculated with reference kept in callData object.
            mDefaultCallDuration += PhoneServiceConstants.CALL_DURATION_DELAY;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mDefaultCallDuration " + mDefaultCallDuration);
            if (mDefaultHandler != null) {
                mDefaultHandler.postDelayed(mDefaultRunnable, PhoneServiceConstants.CALL_DURATION_DELAY);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mDefaultHandler is null");
                sLogerInstance.warn(PhoneServiceLogIds.CSM_RUN_MHANDLER_NULL);
            }
        }
    }


    /**
     * @brief Class to extend the Call.Callback to get the call updated callbacks
     */
    private class CallCallback extends Call.Callback {

        /**
         * @brief Invoked when the parent of this {@code Call} has changed.
         * @param call :   The {@code Call} invoking this method.
         * @param parent : The new parent of the {@code Call}.
         */
        @Override
        public void onParentChanged(Call call, Call parent) {
            super.onParentChanged(call, parent);
            TraceLog.entryLog();
            ArrayList<Call> calls = new ArrayList<>();
            calls.add(call);
            calls.add(parent);
            updateCallList(calls);
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when the children of this Call have changed.
         * @param call :     The Call invoking this method.
         * @param children : The new children of the Call.
         */
        @Override
        public void onChildrenChanged(Call call, List<Call> children) {
            super.onChildrenChanged(call, children);
            TraceLog.entryLog();
            ArrayList<Call> calls = new ArrayList<>();
            calls.add(call);
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CHILDREN_SIZE, children.size(),
                    "children.size() " + children.size());
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "children.size() " + children.size());
            calls.addAll(children);
            updateCallList(calls);
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when the state of this Call has changed.
         * @param call :  The {@code Call} invoking this method.
         * @param state : The new state of the Call.
         */
        @Override
        public void onStateChanged(Call call, int state) {
            super.onStateChanged(call, state);
            TraceLog.entryLog();
            checkAndNotifyMissCall(call);
            ArrayList<Call> calls = new ArrayList<>();
            calls.add(call);
            updateCallList(calls);
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when the details of this {@code Call} have changed.
         * @param call :    The Call invoking this method.
         * @param details : A Details object describing the Call.
         */
        @Override
        public void onDetailsChanged(Call call, Call.Details details) {
            super.onDetailsChanged(call, details);
            TraceLog.entryLog();
            ArrayList<Call> calls = new ArrayList<>();
            if (!(isCallFromOwnNumber(call) && isCallInAppleDevice(call))) {
                calls.add(call);
                updateCallList(calls);
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DETAILS_CHANGED_IN_SAME_NUMBER);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call in same number");
                broadCastVrStatus(call, true);
            }
            TraceLog.exitLog();
        }

    }

    /**
     * @brief Method used to notify outgoing call handler event
     * @param phoneUri phone uri
     * @param extras bundle extras
     */
    private void notifyDial(Uri phoneUri, Bundle extras) {
        TraceLog.entryLog();
        if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            mTelecomManager.placeCall(phoneUri, extras);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATE_PERMISSION,
                    " CALL_PHONE Permission ",
                    " CALL_PHONE Permission "
                            + ActivityCompat.checkSelfPermission(mContext,
                            Manifest.permission.CALL_PHONE));
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CALL_PHONE Permission "
                    + ActivityCompat.checkSelfPermission(mContext,
                    Manifest.permission.CALL_PHONE));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify termination of a call
     * @param call termination call data
     */
    private void notifyTerminateCall(Call call) {
        TraceLog.entryLog();
        if (call != null) {
            call.disconnect();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_NTC_CALL_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_TERMINATE_CALL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify accepting of incoming call
     * @param call incoming call data
     * @param videoState videostate for accepting call
     */
    private void notifyAcceptIncomingCall(Call call, int videoState) {
        TraceLog.entryLog();
        if (call != null) {
            call.answer(videoState);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_NAIC_CALL_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "incoming call is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for reject call.
     * @param call : Call object.
     */
    private void notifyRejectCall(Call call) {
        TraceLog.entryLog();
        if (call != null) {
            call.reject(false, "");
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_REJECT_CALL_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "reject call is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify call holding
     * @param call the call data to hold.
     */
    private void notifyCallHold(Call call) {
        TraceLog.entryLog();
        if (call != null) {
            call.hold();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_NCH_CALL_OBJECT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_HOLD_CALL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify call unholding
     * @param call call data to resume call
     */
    private void notifyCallUnHold(Call call) {
        TraceLog.entryLog();
        if (call != null) {
            call.unhold();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_NCUH_CALL_OBJECT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_UNHOLD_CALL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify conference call
     * @param parent parent call
     * @param child child call
     */
    private void notifyConferenceCall(Call parent, Call child) {
        TraceLog.entryLog();
        if (parent != null && child != null) {
            parent.conference(child);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CSM_NCC_PARENT_OBJECT_CHILD_OBJECT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_CONFERENCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call state manager handler.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyCallStateHandler(int type, HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {

            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_NOTIFY_CALL_STATE_HANDLER_NOTIFY_TYPE,
                    type);
            PhoneHandlerData phoneHandlerData;
            switch (type) {
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_DIAL:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_DIAL);
                    notifyDial(phoneHandlerData.getPhoneUri(), phoneHandlerData.getDialExtras());
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_ACCEPT_INCOMING_CALL:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_ACCEPT_INCOMING);
                    notifyAcceptIncomingCall(phoneHandlerData.getIncomingCall(),
                            phoneHandlerData.getAcceptVideoState());
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_REJECT_INCOMING_CALL:
                    Call rejectCall = (Call) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_REJECT_INCOMING);
                    notifyRejectCall(rejectCall);
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_TERMINATE:
                    Call terminateCall = (Call) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_TERMINATED);
                    notifyTerminateCall(terminateCall);
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_HOLD_CALL:
                    Call holdCall = (Call) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_HOLD_CALL);
                    notifyCallHold(holdCall);
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_UNHOLD_CALL:
                    Call unHoldCall = (Call) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_UNHOLD_CALL);
                    notifyCallUnHold(unHoldCall);
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CONFERENCE_CALL:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_CONFERENCE_CALL);
                    notifyConferenceCall(phoneHandlerData.getParentCall(), phoneHandlerData.getChildCall());
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_ADDED:
                    Call addedCall = (Call) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_ON_CALL_ADDED);
                    notifyOnCallAdded(addedCall);
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_REMOVED:
                    Call removedCall = (Call) hashMap.get(
                            PhoneServiceConstants.PhoneServiceHandlerKeyData.CALL_STATE_ON_CALL_REMOVED);
                    notifyOnCallRemoved(removedCall);
                    break;
                case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_COUNTER_UPDATED:
                    notifyOnCallCounterUpdate();
                    break;
                default:
                    TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "Invalid Type");
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "hashMap value is null");
            sLogerInstance.warn(PhoneServiceLogIds.CSM_NCSH_HASHMAP_VALUE_NULL);
        }
    }

    /**
     * @brief Class implements the Runnable interface for disconnect audio.
     */
    public class DisconnectAudioDuration implements Runnable {

        /**
         * instance for deviceid.
         */
        String mDeviceId = PhoneConstants.EMPTY_STRING;

        /**
         * @brief Class implements the Runnable interface for disconnect audio.
         */
        public DisconnectAudioDuration(String deviceId) {
            this.mDeviceId = deviceId;
        }

        /**
         * @brief Over ride method to execute call termination task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.disconnectAudio(mDeviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DISCONNECT_AUDIO_DURATION_OBJECT_REFERRENCE_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_PHONE_SERVICE_MANAGER_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to add and notify new incoming call
     * @param call new incoming call data
     */
    private void notifyOnCallAdded(@Nullable Call call) {
        // CACDF-6503 - Call duration reference runnable is started.
        if (mDefaultCallDuration == PhoneServiceConstants.CALL_DURATION_RUNNING_CALL_ID_RESET) {
            mDefaultCallDuration = PhoneServiceConstants.CALL_DURATION_ZERO;
            mDefaultHandler = new Handler();
            mDefaultRunnable = new DefaultDurationRunnable();
            mDefaultHandler.post(mDefaultRunnable);
        }
        if (call != null && call.getDetails() != null) {
            checkAndNotifyMissCall(call);
            int callState = call.getState();
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATE, callState, "Call "
                    + "state : " + callState);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALL_STATE + callState);
            if (callState == Call.STATE_RINGING) {
                //FRQA 4113 - Need to check multiple incoming call scenario.
                checkDeviceDndStatus(call);
            } else {
                ArrayList<Call> calls = new ArrayList<>();
                if (!(isCallFromOwnNumber(call) && isCallInAppleDevice(call))) {
                    calls.add(call);
                    updateCallList(calls);
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_ADDED_CALL_IN_SAME_NUMBER);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call in same number");
                    broadCastVrStatus(call, true);
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_ADDED_CREATION_TIME,
                    "Call added CreationTime" + call.getDetails().getCreationTimeMillis());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call added CreationTime"
                    + call.getDetails().getCreationTimeMillis());
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_ADDED_CONEECT_TIME,
                    "Call added ConnectTime " + call.getDetails().getConnectTimeMillis());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call added ConnectTime "
                    + call.getDetails().getConnectTimeMillis());
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_CONNECTION_MAP, mDeviceConnectionMap.size(),
                    "mDeviceConnectionMap :  "
                            + mDeviceConnectionMap);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mDeviceConnectionMap :  "
                    + mDeviceConnectionMap);

            mCallStateManagerEventHandler.sendMessage(mCallStateManagerEventHandler.obtainMessage(
                    PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_COUNTER_UPDATED,
                    new HashMap<>()));

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_ADDED_CALL_NULL,
                    "CallStateMananger onCallAdded Added call is null",
                    "CallStateMananger onCallAdded Added call is null");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Added call is null");
        }
    }

    /**
     * @brief : Method to reject second incoming call on second phone
     * @param inCall : second incoming call
     * @return boolean : call rejected status.
     */
    private boolean checkMultipleIncomingCall(Call inCall) {
        boolean callRejected = false;
        List<CallData> callDataList = getCallListForHmi();
        DeviceData deviceData = getDeviceDataFromCall(inCall);
        if (deviceData != null) {
            String incomingDeviceId = deviceData.getDeviceId();
            if (incomingDeviceId != null) {
                for (CallData call : callDataList) {
                    String deviceId = call.getDeviceId();
                    if (deviceId != null && call.getCallStatus() == CallData.CALL_STATE_INCOMING
                            && !deviceId.equals(incomingDeviceId)
                            && inCall != getCallObjectFromCallData(call)) {
                        notifyRejectCall(inCall);
                        callRejected = true;
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.CALL_STATE_MNGER_INCOMING_CALL_DEVICE_ID_NULL,
                        "incomingDeviceId is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.CALL_STATE_MNGER_INCOMING_CALL_DEVICE_DATA_NULL,
                    "CallStateManager checkMultipleIncomingCall deviceData is null");
        }

        return callRejected;

    }

    /**
     * @brief Method notifies to remove an active call
     * @param call call data to be removed
     */
    private void notifyOnCallRemoved(@Nullable Call call) {
        if (call != null) {
            checkAndNotifyMissCall(call);
            String telecomCallId = getTelecomCallId(call);
            if (isCallFromOwnNumber(call) && isCallInAppleDevice(call)) {
                broadCastVrStatus(call, false);
            }
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_TELECOM_CALL_ID, telecomCallId,
                    "telecomCallId: " + telecomCallId);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "telecomCallId: " + telecomCallId);
            CallData callData = mCallDataMap.remove(telecomCallId);
            if (callData != null) {
                //Fix for CACDF-145377: call screen of Phone B displayed during incoming call on Phone A
                if (mAcceptedCallData != null
                        && callData.getCallId() == mAcceptedCallData.getCallId()) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACCEPTED_CALL_DATA_NULL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "mAcceptedCallData set as null");
                    mAcceptedCallData = null;
                }
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DATA_GET_CALL_ID, callData.getCallId(),
                        "callData.getCallId(): " + callData.getCallId());
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CALL_DATA_GET_CALL_NUMBER,
                        "callData.getCallNumber(): " + callData.getCallNumber(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData.getCallId(): "
                        + callData.getCallId() + " callData.getCallNumber() " + callData.getCallNumber());
                if (callData.getIsConference()) {
                    mConfCallsMap.remove(callData.getDeviceId());
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALLDATA_REMOVED_CONF_MAP,
                            callData.toString());
                }

                if (mIdToCallMap.get(callData.getCallId()) != null) {
                    Call prevCall = mIdToCallMap.get(callData.getCallId()).second;
                    if (prevCall != null) {
                        prevCall.unregisterCallback(mCallCallback);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_PREV_CALL_NULL);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "previous call is null");
                    }
                    mIdToCallMap.delete(callData.getCallId());
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_ID_NOT_IN_MAP);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "callData.getCallId() not in mIdToCallMap");
                }

                // CACDF-6503 - Call duration reference runnable is ended.
                if (mIdToCallMap.size() == PhoneServiceConstants.ARRAY_INDEX_ZERO) {
                    mDefaultCallDuration = PhoneServiceConstants.CALL_DURATION_RUNNING_CALL_ID_RESET;
                    if (mDefaultHandler != null) {
                        mDefaultHandler.removeCallbacks(mDefaultRunnable);
                        mDefaultHandler = null;
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mDefaultHandler is null");
                        sLogerInstance.warn(PhoneServiceLogIds.CSM_NOCR_MDEFAULT_HANDLER_NULL);
                    }

                }
                broadcastCallStatusChanged();
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_DATA_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_CALLDATA_NULL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call is Null");
        }
        checkNoCallAvailable();
        createConferenceCallMap();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DATA_MAP_SIZE,  mIdToCallMap.size(),
                "mIdToCallMap.size() "  + mIdToCallMap.size());
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_DATA_LIST_SIZE, mCallDataMap.size(),
                " mCallDataList.size() "  + mCallDataMap.size());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIdToCallMap.size() "
                + mIdToCallMap.size() + " mCallDataList.size() "
                + mCallDataMap.size());

    }

    /**
     * @brief Method notifies to add call count to Database
     */
    private void notifyOnCallCounterUpdate() {
        TraceLog.entryLog();
        int totalCallCount = mCallDbHandler.getCallCount();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "totalCallCount = "
                + totalCallCount);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_ADD_CALL_COUNT_TO_DB_PREV_COUNT, totalCallCount,
                "totalCallCount : " + totalCallCount);
        totalCallCount++;
        mCallDbHandler.addCallCount(totalCallCount);

        int totalNumberOfCalls = mCallDbHandler.getCallCount();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "totalNumberOfCalls : "
                + totalNumberOfCalls);
        TraceLog.exitLog();
    }

    /**
     * @brief Method the release sco
     */
    private void checkNoCallAvailable() {
        List<CallData> list = getCallListForHmi();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (list.isEmpty() && phoneAudioManager != null) {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_CHECK_NO_CALL,
                    "checkNoCallAvailable");
            phoneAudioManager.requestAudioSwitch(PhoneServiceConstants.AudioInterruptRequest.STOP,
                    PhoneServiceConstants.INVALID_VALUE);
        }
    }

    /**
     * @brief Function to check if Active call is available
     */
    public void holdActiveCallIfAvailable() {
        TraceLog.entryLog();
        ArrayList<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        if (!callDataList.isEmpty() && isCallAvailable()) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList.size() " + callDataList.size());
            sLogerInstance.info(PhoneServiceLogIds.PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_SIZE,
                    callDataList.size());
            if (isCheckIncomingCallAvailable(callDataList)) {
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_INCOMING_CALL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Incoming Call Available");
                // nothing to do Ignore this case
            } else {
                if (isCallAvailableOnBothPhones(callDataList, true)) {
                    sLogerInstance.info(PhoneServiceLogIds
                            .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_TWO_PHONE_CALL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call Available in two phones");
                    Map<String, CallData> mCallDataMapFirst = new HashMap<>();
                    Map<String, CallData> mCallDataMapSecond = new HashMap<>();
                    String deviceId = PhoneConstants.EMPTY_STRING;
                    for (CallData callData : callDataList) {
                        if (deviceId.equals(PhoneServiceConstants.STRING_EMPTY)) {
                            deviceId = callData.getDeviceId();
                        }
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId: " + deviceId);
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_DEVICEID, deviceId);
                        if (callData.getDeviceId() != null && callData.getDeviceId().equals(deviceId)) {
                            mCallDataMapFirst.put(callData.getTelecomCallId(), callData);
                        } else {
                            mCallDataMapSecond.put(callData.getTelecomCallId(), callData);
                        }
                    }
                    if (!mCallDataMapFirst.isEmpty()) {
                        activeCallDataList(mCallDataMapFirst);
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_IN_FIRST_PHONE,
                                mCallDataMapFirst.size());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call Available in first phone");
                    }
                    if (!mCallDataMapSecond.isEmpty()) {
                        activeCallDataList(mCallDataMapSecond);
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_IN_SECOND_PHONE);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call Available in second phone");
                    }
                } else {
                    if (mNotifiedCallList != null && !mNotifiedCallList.isEmpty()) {
                        ArrayList<CallData> notifiedCallList = new ArrayList<>(mNotifiedCallList.values());
                        holdActiveCallInPhone(notifiedCallList);
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_TWO_CALL_IN_ONE_DEVICES);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Two Call Available in one phone");
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_NOTIFIEDLIST_EMPTY);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mNotifiedCallList empty");
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "No call Available");
            sLogerInstance.warn(PhoneServiceLogIds.PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_NO_CALL_AVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check active call list
     * @param callDataMap map of CallData
     */
    private void activeCallDataList(Map<String, CallData> callDataMap) {
        TraceLog.entryLog();
        if (callDataMap != null && !callDataMap.isEmpty()) {
            ArrayList<CallData> callDataListForPhones = new ArrayList<>(callDataMap.values());
            ArrayList<CallData> newCalldataList = new ArrayList<>();
            for (CallData callData : callDataListForPhones) {
                if (callData.getIsConference()
                        || null == mConfCallsMap.get(callData.getTelecomCallId())) {
                    newCalldataList.add(callData);
                }
            }
            holdActiveCallInPhone(newCalldataList);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callDataMap empty");
            sLogerInstance.warn(PhoneServiceLogIds.PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_DATALIST_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to hold active call in phone
     * @param callDataList list of CallData
     */
    private void holdActiveCallInPhone(ArrayList<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null && !callDataList.isEmpty()) {
            if (callDataList.size() == PhoneConstants.CALL_LIST_SIZE_ONE) {
                sLogerInstance.info(PhoneServiceLogIds.PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_SINGLE_CALL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "One Call Available");
                for (CallData callData : callDataList) {
                    holdActiveCall(callData);
                    break;
                }
            } else if (callDataList.size() == PhoneConstants.CALL_LIST_SIZE_TWO) {
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_TWO_CALL_IN_ONE_DEVICES);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Two Call Available in one phone");
                // nothing to do
            } else {
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_UNHANDLED);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Conference");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to hold active call
     * @param callData callData
     */
    private void holdActiveCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_HOLD);
            holdCall(callData);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Holding Active Call");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function to return current calls from map
     * @return List of CallData
     */
    public List<CallData> getCallDataListFromMap() {
        List<CallData> callDataList = null;
        callDataList = new ArrayList<>(mCallDataMap.values());
        return callDataList;
    }

    /**
     * @brief Method to get call list without terminated call.
     * @return List&lt;CallData&gt; : callData list
     */
    private List<CallData> getActiveCallListWithoutTerminatedCall() {
        TraceLog.entryLog();
        List<CallData> callList = getNotifiedCallList();
        List<CallData> activeCallList = new ArrayList<>();
        for (CallData callData : callList) {
            if (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED
                    || callData.getCallStatus() != CallData.CALL_STATE_INCOMING) {
                activeCallList.add(callData);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList size:"
                + callList.size());
        TraceLog.exitLog();
        return activeCallList;
    }

    /**
     * @brief Class implements the Runnable interface for endless pairing timeout
     */
    private class EndLessPairingTimeOut implements Runnable {
        /**
         * @brief Over ride method to execute endless pairing progress task on time delay
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Clear mPairingdeviceId is"
                    + mPairInProgressDeviceId);
            sLogerInstance.info(PhoneServiceLogIds.CSM_PAIRING_TIMEOUT_PAIRED_DEVICEID, mPairInProgressDeviceId);
            mPairInProgressDeviceId = null;
        }
    }

    /**
     * @brief Method to get dialing call list if call is available on both phones.
     * @return dialCallList : Return call list if call state is dialing
     */
    public List<CallData> checkAndGetDialCallList() {
        TraceLog.entryLog();
        List<CallData> dialCallList = new ArrayList<>();
        List<CallData> callDataList = new ArrayList<>(mCallDataMap.values());
        sLogerInstance.info(PhoneServiceLogIds.PS_GET_DIAL_CALL_LIST_ENTRY,
                " callDataList " + callDataList.toString());
        if (isCallAvailableOnBothPhones(callDataList, false)) {
            for (CallData callData : callDataList) {
                if (callData != null) {
                    boolean isConnected = isDeviceConnected(callData);
                    sLogerInstance.info(PhoneServiceLogIds.PS_GET_DIAL_CALL_LIST_CALL_DATA,
                            callData.toString());
                    // Check whether the call is conference or not.
                    if (!availableInConfMap(callData)) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                            if (isConnected) {
                                dialCallList.add(callData);
                            }
                        }
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_GET_DIAL_CALL_LIST_CALL_DATA_NULL);
                }
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_GET_DIAL_CALL_LIST, dialCallList.toString());
        TraceLog.exitLog();
        return dialCallList;
    }
}
