/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayCallStateManager.java
/// @brief    CarPlayCallStateManager.
/// @details  CarPlayCallStateManager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2019-10-14
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2019-10-14               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.content.Context;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionPhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGear;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGyroscopeData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleFuelData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAccessoryInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAppStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapListener;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;

import java.util.Timer;
import java.util.TimerTask;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;


/**
 * Iap2Manager module of CarPlay.
 */

public class CarPlayCallStateManager {

    private static final String TAG = "CarPlayCallStateManager";

    /*
     * The context used to delivered to VehicleDataProvider when it initialize.
     */
    private static Context mContext;

    /*
     * External module.
     */

    /*
     * Status bar and Cluster display module.
     * Metadata and TBT need be delivered the module.
     */
    private SubDisplayManager mSubDisplayManager = null;

    private CarPlayManager mCarPlayManager = null;

    /*
     * Internal module.
     */
    private HandlerThread mHandlerThread;
    private CallStateEventHandler mCallStateEventHandler;
    private static final int CALL_STATE_EVENT_ID_SESSION_END = 0;

    /*
     * call state.
     */
    private String mPhoneNumber = null;
    private String mPhoneName = null;
    private String mCallUuid = null;
    private String mCallLabel = null;

    /*
     * double call state.
     */
    private String mDoublePhoneName = null;

    /*
     * iap call state constants.
     */
    public static final int IAP_CALL_STATUS_DISCONNECTED = 0;
    public static final int IAP_CALL_STATUS_SENDING = 1;
    public static final int IAP_CALL_STATUS_RINGING = 2;
    public static final int IAP_CALL_STATUS_CONNECTING = 3;
    public static final int IAP_CALL_STATUS_ACTIVE = 4;
    public static final int IAP_CALL_STATUS_HELD = 5;
    public static final int IAP_CALL_STATUS_DISCONNECTING = 6;
    public static final int IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING = 7;
    public static final int IAP_CALL_STATUS_DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD = 8;
    public static final int IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD = 9;
    public static final int IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD = 10;
    public static final int IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED = 11;
    public static final int IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING = 12;
    public static final int IAP_CALL_STATUS_OTHER = 13;

    private static final int INT_BITS_CNT = 32;

    /** Subdisplay status: Currently in a call. */
    public static final int SUBDISPLAY_PHONE_IN_CALL = 0;

    /** Subdisplay status: No on going calls. */
    public static final int SUBDISPLAY_PHONE_INACTIVE = 2;

    private static final int CONSTANT_VALUE_ZERO = 0;
    private static final int CONSTANT_VALUE_ONE  = 1;
    private static final int CONSTANT_VALUE_TWO  = 2;

    public static final String DEFAULT_EMPTY_STRING = "";
    public static final String DOUBLECALL_SEPARATOR = "↔";

    private boolean mIsMxWlDuxModel = false;
    private boolean mIsLastFirstActiveSecondIncoming = false;

    private boolean mIsRenegadeToroArgoxBuvModel = false;
    /*
     * Record current local call status.
     * It is a integrated call state, for example one call is active, other is hold.
     * the state is active.
     */
    private int mLocalCallState = IAP_CALL_STATUS_DISCONNECTED;

    private String mDevName = DEFAULT_EMPTY_STRING;

    /*
     * Record current local double call status.
     */
    private int mLocalDoubleCallState = IAP_CALL_STATUS_DISCONNECTED;

    private long mDeviceTime = 0;
    private long mCallingTick = 0;

    private ArrayList<CarPlayCallState> mCallStateList;

    private static final String STRING_INCOMING_CALL = "Incoming Call";
    private static final String IPC_TEXT_CONFERENCE = "phone_textview_call_conference";
    private static final String IPC_TEXT_CALLING = "cluster_calling_text";
    private static final String IPC_TEXT_CALL_ACTIVE = "cluster_call_active_text";

    private PhoneData mPhoneData1;
    private PhoneData mPhoneData2;
    private PhoneData mPhoneData3;

    private PhoneData mLastPhoneData1;
    private PhoneData mLastPhoneData2;
    private PhoneData mLastPhoneData3;

    private static AtomicBoolean mIsNotifyPhoneReady = new AtomicBoolean(false);

    private int mCurrentPhoneStatus = 0;
    private int mPrivPhoneStatus = 0;

    /**
     * The construct of the class.
     */
    public CarPlayCallStateManager(Context context, CarPlayManager manager) {
        /*
         * Storage local parameters.
         */
        mContext = context;

        mDeviceTime = 0;

        mCarPlayManager = manager;

        mCallStateList = new ArrayList<CarPlayCallState>();

        mSubDisplayManager = SubDisplayManager.getInstance();

        createCallStateEventHandler();

        mPhoneData1 = new PhoneData();
        mPhoneData2 = new PhoneData();
        mPhoneData3 = new PhoneData();

        mLastPhoneData1 = new PhoneData();
        mLastPhoneData2 = new PhoneData();
        mLastPhoneData3 = new PhoneData();
    }

    /**
     * check Vehicle model.
     */
    public void checkVehicleModel() {
        VehicleDataProvider vehicleDataProvider = VehicleDataProvider.getInstance(mContext);
        if (vehicleDataProvider != null) {
            String vehicleMode = vehicleDataProvider.getVehicleMode();
            LogUtil.info(TAG, "checkVehicleModel vehicleMode:" + vehicleMode);

            if (vehicleMode != null) {
                if (vehicleMode.equals(VehicleConst.MX)
                    || vehicleMode.equals(VehicleConst.WL)
                    || vehicleMode.equals(VehicleConst.DUV_598)
                    || vehicleMode.equals(VehicleConst.DT)
                    || vehicleMode.equals(VehicleConst.DJ)
                    || vehicleMode.equals(VehicleConst.D2)
                    || vehicleMode.equals(VehicleConst.DD)
                    || vehicleMode.equals(VehicleConst.DP)
                    || vehicleMode.equals(VehicleConst.DF)
                    || vehicleMode.equals(VehicleConst.DS)
                    || vehicleMode.equals(VehicleConst.RU)
                    || vehicleMode.equals(VehicleConst.DT25)) {
                    mIsMxWlDuxModel = true;
                } else {
                    mIsMxWlDuxModel = false;
                }

                if (vehicleMode.equals(VehicleConst.RENEGADE_521)
                    || vehicleMode.equals(VehicleConst.TORO_226)
                    || vehicleMode.equals(VehicleConst.ARGOX_363)
                    || vehicleMode.equals(VehicleConst.BUV_376)) {
                    mIsRenegadeToroArgoxBuvModel = true;
                } else {
                    mIsRenegadeToroArgoxBuvModel = false;
                }
            }
        }
    }

    /**
     * Notify session established.
     */
    public void onSessionEstablished() {
        LogUtil.info(TAG, "onSessionEstablished");

        // CACDF-81550 notify PHONE_READY and PHONE_DISCONNECT
        // phone status to ipc for 521/226MCA/363/376 model.
        if (mIsRenegadeToroArgoxBuvModel) {
            mCarPlayManager.notifyPhoneStatus(
                IpcManagerConstants.PhoneInfoCode.PHONE_READY, null, null, null);
        }

        if (mIsNotifyPhoneReady.compareAndSet(false, true)) {
            mCarPlayManager.notifyPhoneStatus(CONSTANT_VALUE_ZERO,
                DeviceMirrorConst.PhoneStatus.PHONE_READY);
        }

        // phone call may actived before cp connected.
        reSendCallStateToIpc();
        reSendCallStateToSubDisplay();
    }


    /**
     * Notify session destoryed.
     */
    public void onSessionDestoryed() {
        LogUtil.info(TAG, "onSessionDestoryed");

        if (mIsRenegadeToroArgoxBuvModel) {
            mCarPlayManager.notifyPhoneStatus(
                IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED, null, null, null);
        }

        mCarPlayManager.notifyPhoneStatus(CONSTANT_VALUE_ZERO,
            DeviceMirrorConst.PhoneStatus.PHONE_DISCONNECTED);
        if (mIsMxWlDuxModel) {
            if (mCallStateList != null && !mCallStateList.isEmpty()) {
                mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .NO_TEXT);
                mPhoneData1.setTextData(null);
                sendCallInfomationToIpc(mPhoneData1, null, null);
            }
        }
        mIsNotifyPhoneReady.set(false);

        mIsLastFirstActiveSecondIncoming = false;
        mCurrentPhoneStatus = IAP_CALL_STATUS_DISCONNECTED;
        mDevName = DEFAULT_EMPTY_STRING;

        if ((mLocalCallState == IAP_CALL_STATUS_ACTIVE) || (mLocalCallState == IAP_CALL_STATUS_HELD)) {
            notifySubDisplay(CONSTANT_VALUE_ZERO, SUBDISPLAY_PHONE_INACTIVE);
        }
        mLocalCallState = IAP_CALL_STATUS_DISCONNECTED;
        mLocalDoubleCallState = IAP_CALL_STATUS_DISCONNECTED;
        mCallingTick = 0;

        mCallStateEventHandler.obtainMessage(CALL_STATE_EVENT_ID_SESSION_END).sendToTarget();
    }

    public void onDeviceTimeUpdate(long time) {
        LogUtil.info(TAG, "onDeviceTimeUpdate = " + time);
        mDeviceTime = time;
    }

    private void notifySubDisplay(long callingtime, int subDisplayState) {
        LogUtil.info(TAG, " notifySubDisplay: " + callingtime);

        ProjectionPhoneStatus cpPhoneStatus = new ProjectionPhoneStatus();
        cpPhoneStatus.setCallerNumber("");
        cpPhoneStatus.setCallerId("");
        cpPhoneStatus.setCallerNumberType("");
        cpPhoneStatus.setPhoneState(subDisplayState);
        cpPhoneStatus.setCallerDurationSeconds(
            (int)(callingtime));

        ArrayList<ProjectionPhoneStatus> phoneStatusList
            = new ArrayList<ProjectionPhoneStatus>();

        phoneStatusList.add(cpPhoneStatus);

        if (mSubDisplayManager != null) {
            mSubDisplayManager.updatePhoneStatus(phoneStatusList);
        }
    }

    private int getValidCallId() {
        int callListLen = mCallStateList.size();
        LogUtil.info(TAG, " getValidCallId callListLen = " + callListLen);

        if (callListLen == CONSTANT_VALUE_ZERO) {
            return CONSTANT_VALUE_ONE;
        } else {
            int callIdMask = (CONSTANT_VALUE_ONE << callListLen) - CONSTANT_VALUE_ONE;
            for (int i = 0; i < callListLen; i++) {
                int callid = mCallStateList.get(i).getCallId();
                if (callid != CONSTANT_VALUE_ZERO) {
                    callIdMask = callIdMask
                        & (~(CONSTANT_VALUE_ONE << (callid - CONSTANT_VALUE_ONE)));
                }
                LogUtil.info(TAG, " getValidCallId callIdMask = " + callIdMask);
            }

            int vaildCallId = CONSTANT_VALUE_ONE;
            do {
                if ((callIdMask & CONSTANT_VALUE_ONE) != CONSTANT_VALUE_ZERO) {
                    break;
                }
                vaildCallId ++;
                callIdMask = callIdMask >> CONSTANT_VALUE_ONE;
            } while ((-- callListLen) > CONSTANT_VALUE_ZERO);
            return vaildCallId;
        }
    }

    private void sendCallStateToSubDisplay(String callUuid, int callStatus, String displayName) {
        LogUtil.info(TAG, " sendCallStateToSubDisplay callUuid = " + callUuid
            + " callState = " + callStatus + " displayName = " + displayName);

        mPhoneName = displayName;
        int callId = 0;

        // CACDF-86080
        // PHONE_READY is triggered by session established,
        // CALL_ACTIVED is triggered by iap event from iPhone.
        // Plugin iPhone device after the phone call actived. we will receive the CALL_ACTIVED
        // before PHONE_READY, The HMI will clear the Phone call information from Phone widget
        // when receive the PHONE_READY. So we should adjust the timing to PHONE_READY before
        // CALL_ACTIVED.
        if (mIsNotifyPhoneReady.compareAndSet(false, true)) {
            mCarPlayManager.notifyPhoneStatus(CONSTANT_VALUE_ZERO, DeviceMirrorConst.PhoneStatus.PHONE_READY);
        }

        // CACDF-26236.
        if ((mLocalCallState == callStatus)
            && (mLocalCallState == IAP_CALL_STATUS_DISCONNECTED)) {
            return;
        }

        if (mCallStateList != null && !mCallStateList.isEmpty()) {
            for (CarPlayCallState callState : mCallStateList) {
                if (callState != null && callState.isSameCall(callUuid)) {
                    callId = callState.getCallId();
                }
            }
        }

        switch (callStatus) {
            case IAP_CALL_STATUS_DISCONNECTED:
                mCarPlayManager.notifyPhoneStatus(callId, DeviceMirrorConst.PhoneStatus.CALL_ENDED);
                // CACDF-32129, notify phone name to widget.
                mCarPlayManager.notifyPhoneName(callId, displayName);
                break;
            case IAP_CALL_STATUS_SENDING:
                mCarPlayManager.notifyPhoneStatus(callId, DeviceMirrorConst.PhoneStatus.OUTGOING_CALL);
                mCarPlayManager.notifyPhoneName(callId, displayName);
                break;
            case IAP_CALL_STATUS_RINGING:
                mCarPlayManager.notifyPhoneStatus(callId, DeviceMirrorConst.PhoneStatus.INCOMING_CALL);
                mCarPlayManager.notifyPhoneName(callId, displayName);
                break;
            case IAP_CALL_STATUS_CONNECTING:
                break;
            case IAP_CALL_STATUS_ACTIVE:
                mCarPlayManager.notifyPhoneStatus(callId, DeviceMirrorConst.PhoneStatus.CALL_ACTIVED);
                mCarPlayManager.notifyPhoneName(callId, displayName);
                break;
            case IAP_CALL_STATUS_HELD:
                // CACDF-29695, add display name for hold.
                mCarPlayManager.notifyPhoneStatus(callId, DeviceMirrorConst.PhoneStatus.CALL_HELD);
                mCarPlayManager.notifyPhoneName(callId, displayName);
                break;
            case IAP_CALL_STATUS_DISCONNECTING:
                break;
            default:
                break;
        }

    }

    private void reSendCallStateToSubDisplay() {
        LogUtil.info(TAG, " reSendCallStateToSubDisplay mLocalCallState = " + mLocalCallState);

        switch (mLocalCallState) {
            case IAP_CALL_STATUS_ACTIVE:
                // need to update calling time in status bar.
                notifySubDisplay(mCallingTick, SUBDISPLAY_PHONE_INACTIVE);
                notifySubDisplay(mCallingTick, SUBDISPLAY_PHONE_IN_CALL);
                break;
            case IAP_CALL_STATUS_HELD:
                // need to update calling time in status bar.
                notifySubDisplay(mCallingTick, SUBDISPLAY_PHONE_INACTIVE);
                notifySubDisplay(mCallingTick, SUBDISPLAY_PHONE_IN_CALL);
                break;
            default:
                break;
        }
    }

    private void sendCallStateToIpc(int callStatus, String displayName) {
        mDoublePhoneName = displayName;

        // CACDF-26236.
        if ((mLocalDoubleCallState == callStatus)
            && (mLocalDoubleCallState == IAP_CALL_STATUS_DISCONNECTED)) {
            return;
        }

        mLocalDoubleCallState = callStatus;

        switch (callStatus) {
            case IAP_CALL_STATUS_DISCONNECTED:
                // CACDF-29695, add display name for call ended..
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.CALL_ENDED, displayName, null, null);
                break;
            case IAP_CALL_STATUS_SENDING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL, displayName, null, null);
                break;
            case IAP_CALL_STATUS_RINGING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.INCOMING_CALL, displayName, null, null);
                break;
            case IAP_CALL_STATUS_CONNECTING:
                // do nothing.
                break;
            case IAP_CALL_STATUS_ACTIVE:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL, displayName, null, null);
                break;
            case IAP_CALL_STATUS_HELD:
                // CACDF-29695, add display name for hold.
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.CALL_HELD, displayName, null, null);
                break;
            case IAP_CALL_STATUS_DISCONNECTING:
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING,
                    displayName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD,
                    displayName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD,
                    displayName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD,
                    displayName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED,
                    displayName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING,
                    displayName, null, null);
                break;
            case IAP_CALL_STATUS_OTHER:
                // do nothing.
                break;
            default:
                break;
        }

    }

    private void reSendCallStateToIpc() {
        LogUtil.info(TAG, " reSendCallStateToIpc mLocalDoubleCallState = " + mLocalDoubleCallState);

        switch (mLocalDoubleCallState) {
            case IAP_CALL_STATUS_SENDING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL, mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_RINGING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.INCOMING_CALL, mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_ACTIVE:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL, mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_HELD:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.CALL_HELD, mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_DISCONNECTING:
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING,
                    mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD,
                    mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD,
                    mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD,
                    mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED,
                    mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING:
                mCarPlayManager.notifyPhoneStatus(
                    IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING,
                    mDoublePhoneName, null, null);
                break;
            case IAP_CALL_STATUS_OTHER:
                break;
            default:
                break;
        }
    }

    private void sessionEnd() {
        LogUtil.info(TAG, "sessionEnd");
        if (mCallStateList != null && !mCallStateList.isEmpty()) {
            for (CarPlayCallState callState : mCallStateList) {
                if (callState != null) {
                    callState.setIsUpdateTime(false);
                    callState.setIsCallTicking(false);
                }
            }
            mCallStateList.clear();
        }
        LogUtil.info(TAG, "sessionEnd end");
    }

    private void updateCallStateInfo(CarPlayCallInfo info, CarPlayCallState callState) {
        if (info == null || callState == null) {
            LogUtil.info(TAG, "updateCallStateInfo info or callstate is null");
            return;
        }
        callState.setCallStatus(info.getCallStatus());
        callState.setDisplayName(info.getDisplayName());
        callState.setCallUuid(info.getCallUuid());
        callState.setIsConference(info.getIsConference());

        long startTimestamp = info.getStartTimestamp();
        if ((callState.getStartTimestamp() == 0)
            && (startTimestamp > 0)) {
            long calledTime = 0;
            if (startTimestamp >= mDeviceTime) {
                calledTime = 0;
            } else {
                calledTime = mDeviceTime - startTimestamp;
            }
            callState.setStartTimeOffset(calledTime);
        }
        callState.setStartTimestamp(startTimestamp);
    }

    /**
     * call state inner update notify.
     * @param callInfo callInfo.
     */
    public void callStateInnerUpdated(CarPlayCallInfo callInfo) {
        LogUtil.info(TAG, "callStateInnerUpdated CarPlayCallInfo:" + callInfo);
        if (callInfo == null) {
            return;
        }
        int lastCallStateForEnd = -1;
        int lastCallStateForActive = -1;
        mCurrentPhoneStatus = callInfo.getCallStatus();

        String callUuid = callInfo.getCallUuid();
        LogUtil.info(TAG, " current local call state = " + mLocalCallState);
        int callStatus = callInfo.getCallStatus();
        // DMM should not display or allow all other incoming calls when a user is participating in a conference call.
        if (callStatus == IAP_CALL_STATUS_RINGING) {
            if (mCallStateList != null && !mCallStateList.isEmpty()) {
                boolean isFind = false;
                boolean isInconference = false;
                for (CarPlayCallState callState : mCallStateList) {
                    if (callState != null && callState.isSameCall(callUuid)) {
                        isFind = true;
                    }
                    if (callState.getIsConference() == true) {
                        isInconference = true;
                    }
                }
                if (isFind == false) {
                    if (isInconference == true) {
                        LogUtil.info(TAG, " User is participating in a conference call");
                        mPrivPhoneStatus = mCurrentPhoneStatus;
                        return;
                    }
                }
            }
        }

        // case: first active second incoming---> first hold and second active.
        // first active second incoming
        // first active second connecting
        // first hold second connecting
        // first hold second active
        // we judge the last state is incoming by lastCallStateForActive flag.
        // but the connecting state is middle state, so we think that incoming
        // is same with connecting to judge the last state is incoming.
        if (callStatus == IAP_CALL_STATUS_ACTIVE) {
            if (mCallStateList != null && !mCallStateList.isEmpty()) {
                for (CarPlayCallState callState : mCallStateList) {
                    if (callState != null && callState.isSameCall(callUuid)) {
                        lastCallStateForActive = callState.getCallStatus();
                        LogUtil.info(TAG, " lastCallStateForActive "
                            + lastCallStateForActive);
                    }
                }
            }
        }

        String firstCallUuid = null;
        // in order to distiguish
        // case 1: first active second incoming --> first active and second end.
        // case 2: first active second hold  --> first active and second end.
        // we judge the last state is incoming by lastCallStateForEnd flag.
        // remove disconnected call state from list.
        if (callStatus == IAP_CALL_STATUS_DISCONNECTED) {
            if (mCallStateList != null && !mCallStateList.isEmpty()) {
                for (CarPlayCallState callState : mCallStateList) {
                    if (callState != null && callState.isSameCall(callUuid)) {
                        if ((callInfo.getIsConference() == true) || (callState.getIsConference() == true)) {
                            sendCallStateToIpc(IAP_CALL_STATUS_DISCONNECTED, callInfo.getDisplayName());
                            LogUtil.info(TAG, "send CallEnd to IPC for conference Call");
                        }
                        lastCallStateForEnd = callState.getCallStatus();
                        // remove from list.
                        LogUtil.info(TAG, "callStateUpdated remove from list lastCallStateForEnd "
                            + lastCallStateForEnd);
                        //stop update talk time
                        callState.setIsUpdateTime(false);
                        callState.setIsCallTicking(false);

                        sendCallStateToSubDisplay(callUuid, IAP_CALL_STATUS_DISCONNECTED, callInfo.getDisplayName());

                        mCallStateList.remove(callState);
                        break;
                    }
                }
            }
        } else {
            // update call state in list.
            if (mCallStateList != null && !mCallStateList.isEmpty()) {
                boolean isFind = false;

                for (CarPlayCallState callState : mCallStateList) {
                    if (callState != null && callState.isSameCall(callUuid)) {
                        // print current state.
                        LogUtil.info(TAG, "callStateUpdated update list, curr status "
                            + callState.getCallStatus());
                        updateCallStateInfo(callInfo, callState);
                        isFind = true;
                        break;
                    }
                }

                if (!isFind) {
                    // print current state.
                    LogUtil.info(TAG, "callStateUpdated add into list");

                    // not in call state list.
                    CarPlayCallState callState = new CarPlayCallState(mCarPlayManager);
                    updateCallStateInfo(callInfo, callState);
                    mCallStateList.add(callState);
                    callState.setCallId(getValidCallId());
                }
            } else {
                // print current state.
                LogUtil.info(TAG, "callStateUpdated add into empty list");

                // not in call state list.
                CarPlayCallState callState = new CarPlayCallState(mCarPlayManager);
                updateCallStateInfo(callInfo, callState);

                if (mCallStateList != null) {
                    mCallStateList.add(callState);
                    callState.setCallId(getValidCallId());
                }
            }

            if (mCallStateList != null && mCallStateList.size() != CONSTANT_VALUE_ZERO) {
                firstCallUuid = mCallStateList.get(CONSTANT_VALUE_ZERO).getCallUuid();
                LogUtil.info(TAG, "firstCallUuid : " + firstCallUuid);
            }

            if (((callStatus == IAP_CALL_STATUS_ACTIVE) || (callStatus == IAP_CALL_STATUS_HELD))) {

                sendCallStateToSubDisplay(callUuid, callStatus, callInfo.getDisplayName());

                mLocalCallState = callStatus;

                // for first active call, start calling time tick.
                if (mCallStateList != null && !mCallStateList.isEmpty()) {
                    for (CarPlayCallState callState : mCallStateList) {
                        if (callState != null && callState.isSameCall(callUuid)) {
                            //start update talk time
                            if (callStatus == IAP_CALL_STATUS_ACTIVE) {
                                if (callInfo.getIsConference()) {
                                    if (callState.isSameCall(firstCallUuid)) {
                                        callState.setIsUpdateTime(true);
                                    } else {
                                        LogUtil.info(TAG, "This is not the first call!");
                                        callState.setIsUpdateTime(false);
                                    }
                                } else {
                                    LogUtil.info(TAG, "This call is not conference!");
                                    callState.setIsUpdateTime(true);
                                }
                            } else if (callStatus == IAP_CALL_STATUS_HELD) {
                                callState.setIsUpdateTime(false);
                            }
                            if (!callState.getIsCallTicking()) {
                                LogUtil.info(TAG, "callStateUpdated first active event, call id:"
                                    + callState.getCallId());
                                callState.setIsCallTicking(true);
                            }
                            // only active call need notify.
                            // hold call be notified in all hold case.
                            if (callStatus == IAP_CALL_STATUS_ACTIVE) {
                                if (callInfo.getIsConference()) {
                                    if (callState.isSameCall(firstCallUuid)) {
                                        LogUtil.info(TAG, "notifySubDisplay, This is the first call!");
                                        notifySubDisplay(callState.getCallingTick(), SUBDISPLAY_PHONE_INACTIVE);
                                        notifySubDisplay(callState.getCallingTick(), SUBDISPLAY_PHONE_IN_CALL);
                                        mCallingTick = callState.getCallingTick();
                                    }
                                } else {
                                    LogUtil.info(TAG, "notifySubDisplay This call is not conference!");
                                    notifySubDisplay(callState.getCallingTick(), SUBDISPLAY_PHONE_INACTIVE);
                                    notifySubDisplay(callState.getCallingTick(), SUBDISPLAY_PHONE_IN_CALL);
                                    mCallingTick = callState.getCallingTick();
                                }

                            }
                        }
                    }
                }
            } else {
                // incoming/outgoing.
                // When no active calling, other call state need notify.
                mLocalCallState = callStatus;

                sendCallStateToSubDisplay(callUuid, callStatus, callInfo.getDisplayName());
            }

        }

        if (mCallStateList != null && mCallStateList.isEmpty()) {
            // all calling ended, send disconnected.

            LogUtil.info(TAG, "callStateUpdated list is empty");

            mLocalCallState = IAP_CALL_STATUS_DISCONNECTED;

            notifySubDisplay(CONSTANT_VALUE_ZERO, SUBDISPLAY_PHONE_INACTIVE);
        } else if (mCallStateList != null) {
            // check if all calls are hold.
            boolean allCallsHold = true;

            // may current call state is hold, record current call callInfo.getDisplayName().
            String holdCallName = callInfo.getDisplayName();
            String callid = callInfo.getCallUuid();
            for (CarPlayCallState callState : mCallStateList) {
                if (callState == null) {
                    continue;
                }
                if (((callStatus == IAP_CALL_STATUS_DISCONNECTED)
                    || (callStatus == IAP_CALL_STATUS_HELD))
                    && (IAP_CALL_STATUS_HELD == callState.getCallStatus())) {
                    // get other hold call callid and displayName if current call disconnected.
                    callid = callState.getCallUuid();
                    holdCallName = callState.getDisplayName();
                    LogUtil.info(TAG, "leaving is hold call:" + holdCallName
                        + ", mCallingTick:" + mCallingTick
                        + ", IsConference:" + callInfo.getIsConference()
                        + ", firstcall:" + callState.isSameCall(firstCallUuid));
                    if (callInfo.getIsConference()) {
                        if (callState.isSameCall(firstCallUuid)) {
                            mCallingTick = callState.getCallingTick();
                        }
                    } else {
                        mCallingTick = callState.getCallingTick();
                    }
                }

                if (IAP_CALL_STATUS_HELD != callState.getCallStatus()) {
                    allCallsHold = false;
                    break;
                }
            }
            if (allCallsHold) {
                LogUtil.info(TAG, "callStateUpdated all calls are hold");

                mLocalCallState = IAP_CALL_STATUS_HELD;
                //CACDF-171741 when the disconnect is updated, 
                //if the list is full of hold status, update the last device in the list
                if (callStatus == IAP_CALL_STATUS_DISCONNECTED) {
                    sendCallStateToSubDisplay(callid, IAP_CALL_STATUS_HELD, holdCallName);
                }
                // special case: other hold, other active -> disconnected.
                // the one keep hold, time need updated.
                notifySubDisplay(mCallingTick, SUBDISPLAY_PHONE_INACTIVE);
                notifySubDisplay(mCallingTick, SUBDISPLAY_PHONE_IN_CALL);
            }
        }

        if (!mIsMxWlDuxModel) {
            // notify signal call and double call to IPC according to call list.
            if (mCallStateList != null && mCallStateList.isEmpty()) {
                LogUtil.info(TAG, "single call status: CALL_ENDED");
                sendCallStateToIpc(IAP_CALL_STATUS_DISCONNECTED, callInfo.getDisplayName());
                if (mPrivPhoneStatus == IAP_CALL_STATUS_RINGING
                    && mCurrentPhoneStatus == IAP_CALL_STATUS_DISCONNECTED) {
                    LogUtil.info(TAG, " call notification of missed call displayName:" + callInfo.getDisplayName());
                    mCarPlayManager.notifyMissedCall(callInfo.getDisplayName());
                }
                mPrivPhoneStatus = mCurrentPhoneStatus;
                return;
            }

            if (mCallStateList != null && mCallStateList.size() == CONSTANT_VALUE_ONE) {
                if (callStatus == IAP_CALL_STATUS_DISCONNECTED) {
                    // the last call state is disconnect, leaving call state active.
                    // need notify DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED
                    CarPlayCallState callState = mCallStateList.get(CONSTANT_VALUE_ZERO);
                    if (callState != null && callState.getCallStatus() == IAP_CALL_STATUS_ACTIVE) {
                        String callName = getCallNameForDoubleCall(
                            callState.getDisplayName(), callInfo.getDisplayName());
                        LogUtil.info(TAG, "double call status: FIRST_ACTIVE_SECOND_ENDED"
                            + " callName:" + callName);
                        LogUtil.info(TAG, "mPrivPhoneStatus: " + mPrivPhoneStatus
                            + " mCurrentPhoneStatus: " + mCurrentPhoneStatus);
                        sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED, callName);
                        if (mPrivPhoneStatus == IAP_CALL_STATUS_RINGING
                            && mCurrentPhoneStatus == IAP_CALL_STATUS_DISCONNECTED) {
                            LogUtil.info(TAG, " call notification of missed call displayName:"
                                + callInfo.getDisplayName());
                            mCarPlayManager.notifyMissedCall(callInfo.getDisplayName());
                        }
                    }
                } else {
                    // the last call state not disconnect.
                    LogUtil.info(TAG, "single call status: " + callStatus
                        + " callName:" + callInfo.getDisplayName());
                    sendCallStateToIpc(callStatus, callInfo.getDisplayName());
                }
                mPrivPhoneStatus = mCurrentPhoneStatus;
                return;
            }

            if (mCallStateList != null && mCallStateList.size() == CONSTANT_VALUE_TWO) {
                int firstCallStatus = -1;
                String firstCallName = null;
                CarPlayCallState firstCallState = mCallStateList.get(CONSTANT_VALUE_ZERO);
                if (firstCallState != null) {
                    firstCallStatus = firstCallState.getCallStatus();
                    firstCallName = firstCallState.getDisplayName();
                }

                int secondCallStatus = -1;
                String secondCallName = null;
                CarPlayCallState secondCallState = mCallStateList.get(CONSTANT_VALUE_ONE);
                if (secondCallState != null) {
                    secondCallStatus = secondCallState.getCallStatus();
                    secondCallName = secondCallState.getDisplayName();
                }

                if ((firstCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (secondCallStatus == IAP_CALL_STATUS_RINGING)) {
                    String callName = getCallNameForDoubleCall(firstCallName, secondCallName);
                    LogUtil.info(TAG, "double call status: FIRST_ACTIVE_SECOND_INCOMING"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING, callName);
                } else if ((secondCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (firstCallStatus == IAP_CALL_STATUS_RINGING)) {
                    String callName = getCallNameForDoubleCall(secondCallName, firstCallName);
                    LogUtil.info(TAG, "double call status: FIRST_ACTIVE_SECOND_INCOMING"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING, callName);
                } else if ((firstCallStatus == IAP_CALL_STATUS_SENDING)
                    && (secondCallStatus == IAP_CALL_STATUS_HELD)) {
                    String callName = getCallNameForDoubleCall(firstCallName, secondCallName);
                    LogUtil.info(TAG, "double call status: FIRST_OUTGOING_SECOND_HELD"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD, callName);
                } else if ((secondCallStatus == IAP_CALL_STATUS_SENDING)
                    && (firstCallStatus == IAP_CALL_STATUS_HELD)) {
                    String callName = getCallNameForDoubleCall(secondCallName, firstCallName);
                    LogUtil.info(TAG, "double call status: FIRST_OUTGOING_SECOND_HELD"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD, callName);
                } else if ((firstCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (secondCallStatus == IAP_CALL_STATUS_HELD)) {
                    String callName = getCallNameForDoubleCall(firstCallName, secondCallName);
                    LogUtil.info(TAG, "double call status: FIRST_ACTIVE_SECOND_HELD"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD, callName);
                } else if ((secondCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (firstCallStatus == IAP_CALL_STATUS_HELD)) {
                    String callName = getCallNameForDoubleCall(secondCallName, firstCallName);
                    LogUtil.info(TAG, "double call status: FIRST_ACTIVE_SECOND_HELD"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD, callName);
                } else if ((firstCallStatus == IAP_CALL_STATUS_RINGING)
                    && (secondCallStatus == IAP_CALL_STATUS_HELD)) {
                    String callName = getCallNameForDoubleCall(firstCallName, secondCallName);
                    LogUtil.info(TAG, "double call status: FIRST_INCOMING_SECOND_HELD"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD, callName);
                } else if ((secondCallStatus == IAP_CALL_STATUS_RINGING)
                    && (firstCallStatus == IAP_CALL_STATUS_HELD)) {
                    String callName = getCallNameForDoubleCall(secondCallName, firstCallName);
                    LogUtil.info(TAG, "double call status: FIRST_INCOMING_SECOND_HELD"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD, callName);
                } else if ((firstCallStatus == IAP_CALL_STATUS_RINGING)
                    && (secondCallStatus == IAP_CALL_STATUS_SENDING)) {
                    String callName = getCallNameForDoubleCall(firstCallName, secondCallName);
                    LogUtil.info(TAG, "double call status: FIRST_INCOMING_SECOND_OUTGOING"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING, callName);
                } else if ((secondCallStatus == IAP_CALL_STATUS_RINGING)
                    && (firstCallStatus == IAP_CALL_STATUS_SENDING)) {
                    String callName = getCallNameForDoubleCall(secondCallName, firstCallName);
                    LogUtil.info(TAG, "double call status: FIRST_INCOMING_SECOND_OUTGOING"
                        + " callName:" + callName);
                    sendCallStateToIpc(IAP_CALL_STATUS_DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING, callName);
                } else if ((firstCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (secondCallStatus == IAP_CALL_STATUS_ACTIVE)) {
                    if (callInfo.getIsConference() == true) {
                        LogUtil.info(TAG, "send active for conference call ");
                        sendCallStateToIpc(IAP_CALL_STATUS_ACTIVE, callInfo.getDisplayName());
                    }
                } else {
                    LogUtil.info(TAG, "double call status: OTHER, notify nothing");
                }
            }
        } else {
            String callingTranslated = "";
            if (mContext != null) {
                callingTranslated = mContext.getString(hmi.common.resources.R.string.cluster_calling_text);
            }
            String callActiveTranslated = "";
            if (mContext != null) {
                callActiveTranslated = mContext.getString(hmi.common.resources.R.string.cluster_call_active_text);
            }
            String conferrnceTranslated = "";
            if (mContext != null) {
                conferrnceTranslated = mContext.getString(hmi.common.resources.R.string.phone_textview_call_conference);
            }
            // for end call , because of clear from callstatelist before,
            // so if the callstatelist is empty, we need to notify disconnected to ipc.
            if (mCallStateList != null && mCallStateList.isEmpty()) {
                LogUtil.info(TAG, "single call status disconnected");
                mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                    .NO_TEXT);
                mPhoneData1.setTextData(null);
                sendCallInfomationToIpc(mPhoneData1, null, null);
                mIsLastFirstActiveSecondIncoming = false;
                if (mPrivPhoneStatus == IAP_CALL_STATUS_RINGING
                    && mCurrentPhoneStatus == IAP_CALL_STATUS_DISCONNECTED) {
                    LogUtil.info(TAG, " call notification of missed call displayName:" + callInfo.getDisplayName());
                    mCarPlayManager.notifyMissedCall(callInfo.getDisplayName());
                }
                mPrivPhoneStatus = mCurrentPhoneStatus;
                return;
            }

            if ((mCallStateList != null) && (mCallStateList.size() == CONSTANT_VALUE_ONE)) {
                String firstDisplayName = null;
                int firstCallStatus = -1;

                CarPlayCallState callState = mCallStateList.get(CONSTANT_VALUE_ZERO);
                if (callState != null) {
                    firstCallStatus = callState.getCallStatus();
                    firstDisplayName = callState.getDisplayName();
                    LogUtil.info(TAG, "firstCallStatus " + firstCallStatus
                        + " firstDisplayName " + firstDisplayName);
                }
                mIsLastFirstActiveSecondIncoming = false;

                if ((firstCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (lastCallStateForEnd == IAP_CALL_STATUS_RINGING)) {
                    LogUtil.info(TAG, "double call , one active, another ringing, then another end call");
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .NO_TEXT);
                    mPhoneData1.setTextData(null);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
                    mPhoneData2.setTextData(callActiveTranslated);
                    mPhoneData3.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData3.setTextData(firstDisplayName);

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, mPhoneData3);
                    LogUtil.info(TAG, " call notification of missed call displayName:" + callInfo.getDisplayName());
                    mCarPlayManager.notifyMissedCall(callInfo.getDisplayName());
                    mPrivPhoneStatus = mCurrentPhoneStatus;
                    return;
                }

                if (firstCallStatus == IAP_CALL_STATUS_SENDING) {
                    LogUtil.info(TAG, "single call status sending");
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
                    mPhoneData1.setTextData(callingTranslated);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData2.setTextData(firstDisplayName);

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, null);
                } else if (firstCallStatus == IAP_CALL_STATUS_RINGING) {
                    LogUtil.info(TAG, "single call status ringing");
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .INCOMING_CALL_ON_CARPLAY);
                    mPhoneData1.setTextData(STRING_INCOMING_CALL);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData2.setTextData(firstDisplayName);
                    mPhoneData3.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .PHONE_NAME);
                    // CACDF-85168 Data3 is myself phone name when single call coming.
                    mPhoneData3.setTextData(mDevName);

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, mPhoneData3);
                } else if ((firstCallStatus == IAP_CALL_STATUS_ACTIVE)
                    || (firstCallStatus == IAP_CALL_STATUS_HELD)) {
                    LogUtil.info(TAG, "single call status active firstDisPlayName " + firstDisplayName);
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
                    mPhoneData1.setTextData(callActiveTranslated);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData2.setTextData(firstDisplayName);

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, null);
                }
                mPrivPhoneStatus = mCurrentPhoneStatus;
                return;
            }

            if ((mCallStateList != null) && (mCallStateList.size() == CONSTANT_VALUE_TWO)) {
                String firstDisplayName = null;
                int firstCallStatus = -1;
                CarPlayCallState firstCallState = mCallStateList.get(CONSTANT_VALUE_ZERO);
                if (firstCallState != null) {
                    firstCallStatus = firstCallState.getCallStatus();
                    firstDisplayName = firstCallState.getDisplayName();
                    LogUtil.info(TAG, "firstCallStatus " + firstCallStatus
                        + " firstDisplayName " + firstDisplayName);
                }

                String secondDisplayName = null;
                int secondCallStatus = -1;
                CarPlayCallState secondCallState = mCallStateList.get(CONSTANT_VALUE_ONE);
                if (secondCallState != null) {
                    secondCallStatus = secondCallState.getCallStatus();
                    secondDisplayName = secondCallState.getDisplayName();
                    LogUtil.info(TAG, "secondCallStatus " + secondCallStatus
                        + " secondDisplayName " + secondDisplayName);
                }

                // if one of call status is incomming, notify the call status to ipc.
                if (((firstCallStatus == IAP_CALL_STATUS_ACTIVE))
                    && (secondCallStatus == IAP_CALL_STATUS_RINGING)) {
                    LogUtil.info(TAG, "double call, the call status ringing");
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .INCOMING_CALL_ON_CARPLAY);
                    mPhoneData1.setTextData(STRING_INCOMING_CALL);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData2.setTextData(callInfo.getDisplayName());
                    mPhoneData3.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .PHONE_NAME);
                    // CACDF-85168 Data3 is myself phone name when one call is active, another call is coming.
                    mPhoneData3.setTextData(mDevName);
                    mIsLastFirstActiveSecondIncoming = true;

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, mPhoneData3);
                    mPrivPhoneStatus = mCurrentPhoneStatus;
                    return;
                }

                // In order to distinguish
                // case 1: first active second incoming, then first hold and second active.
                // case 2: first hold second incoming, then first hold and second active.
                // we judge the last state whether is first active second incoming
                // by mIsLastFirstActiveSecondIncoming flag.
                // if the first call hold or hang up, the second call active.
                // notify the second call status to ipc.
                if ((firstCallStatus == IAP_CALL_STATUS_HELD)
                    && (secondCallStatus == IAP_CALL_STATUS_ACTIVE)) {
                    if ((lastCallStateForActive == IAP_CALL_STATUS_CONNECTING)
                        && mIsLastFirstActiveSecondIncoming) {
                        LogUtil.info(TAG, "double call , one active, another ringing, then one hold, another active");
                        mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                            .NO_TEXT);
                        mPhoneData1.setTextData(null);
                        mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                            .CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
                        mPhoneData2.setTextData(callActiveTranslated);
                        mPhoneData3.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                            .CONTACT_NAME_OR_PHONE_NUMBER);
                        mPhoneData3.setTextData(secondDisplayName);
                        mIsLastFirstActiveSecondIncoming = false;

                        sendCallInfomationToIpc(mPhoneData1, mPhoneData2, mPhoneData3);
                        mPrivPhoneStatus = mCurrentPhoneStatus;
                        return;
                    }
                    LogUtil.info(TAG, "double call, the call status active secondDisplayName " + secondDisplayName);
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
                    mPhoneData1.setTextData(callActiveTranslated);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData2.setTextData(secondDisplayName);
                    mIsLastFirstActiveSecondIncoming = false;

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, null);
                    mPrivPhoneStatus = mCurrentPhoneStatus;
                    return;
                }

                // if one of call status is active, notify the corresponde call status to ipc.
                if ((firstCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (secondCallStatus == IAP_CALL_STATUS_HELD)) {
                    LogUtil.info(TAG, "double call, the call status active firstDisplayName " + firstDisplayName);
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
                    mPhoneData1.setTextData(callActiveTranslated);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData2.setTextData(firstDisplayName);
                    mIsLastFirstActiveSecondIncoming = false;

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, null);
                    mPrivPhoneStatus = mCurrentPhoneStatus;
                    return;
                }

                // both of them is active, notify the merge status to ipc.
                if ((firstCallStatus == IAP_CALL_STATUS_ACTIVE)
                    && (secondCallStatus == IAP_CALL_STATUS_ACTIVE)) {
                    LogUtil.info(TAG, "merge the phone call, phoneNum " + callInfo.getDisplayName());
                    mPhoneData1.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CALL_ACTIVE_OR_CALLING_ON_CARPLAY);
                    mPhoneData1.setTextData(callActiveTranslated);
                    mPhoneData2.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee
                        .CONTACT_NAME_OR_PHONE_NUMBER);
                    mPhoneData2.setTextData(conferrnceTranslated);
                    mIsLastFirstActiveSecondIncoming = false;

                    sendCallInfomationToIpc(mPhoneData1, mPhoneData2, null);
                    mPrivPhoneStatus = mCurrentPhoneStatus;
                    return;
                }
            }
        }
        mPrivPhoneStatus = mCurrentPhoneStatus;
    }

    /**
     * update phone data to external module.
     * CACDF-164372.
     * send phone info to ipc .
     */
    public void updatePhoneDataInFull() {
        LogUtil.verbose(TAG, "updatePhoneDataInFull");
        if (!mIsMxWlDuxModel) {
            reSendCallStateToIpc();
        } else {
            mCarPlayManager.notifyPhoneInformation(mLastPhoneData1,
                    mLastPhoneData2,mLastPhoneData3);
        }

    }

    /**
     * sendCallInfomationToIpc.
     */
    public void sendCallInfomationToIpc(PhoneData data1, PhoneData data2, PhoneData data3) {
        mCarPlayManager.notifyPhoneInformation(data1,data2,data3);
        mLastPhoneData1 = data1;
        mLastPhoneData2 = data2;
        mLastPhoneData3 = data3;
    }

    /**
     * mergePhoneNameForDoubleCall.
     */
    public String getCallNameForDoubleCall(String firstCallName, String secondCallName) {
        String callName = DEFAULT_EMPTY_STRING;
        if (firstCallName != null && !firstCallName.isEmpty() && secondCallName != null && !secondCallName.isEmpty()) {
            callName = firstCallName + DOUBLECALL_SEPARATOR + secondCallName;
        } else if (firstCallName != null && !firstCallName.isEmpty()) {
            callName = firstCallName;
        } else if (secondCallName != null && !secondCallName.isEmpty()) {
            callName = secondCallName;
        } else {
            //Do nothing
        }
        return callName;
    }

    /**
     * get isRingingCallState.
     *
     */
    public boolean isRingingCallState() {
        return (mLocalCallState == IAP_CALL_STATUS_RINGING) ? true : false;
    }

    /**
     * get isActiveCallState.
     *
     */
    public boolean isActiveCallState() {
        return (mLocalCallState == IAP_CALL_STATUS_ACTIVE) ? true : false;
    }

    /**
     * get isCallStateActived.
     *
     */
    public boolean isCallStateActived() {
        boolean isActived = false;
        if (mLocalCallState != IAP_CALL_STATUS_DISCONNECTED) {
            isActived = true;
        }
        return isActived;
    }

    /**
     * set phone device name.
     *
     */
    public void setPhoneDeviceName(String devName) {
        LogUtil.info(TAG, "setPhoneDeviceName " + devName);
        mDevName = devName;
    }

    /**
     * Get Current PhoneStatus.
     */
    public int getCurrentPhoneStatus() {
        return mCurrentPhoneStatus;
    }

    private void createCallStateEventHandler() {
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mCallStateEventHandler = new CallStateEventHandler(this, mHandlerThread.getLooper());
    }

    /**
     * Helper class to handle the forwarding of stack events to the appropriate.
     * listeners
     */
    public class CallStateEventHandler extends Handler {
        private CarPlayCallStateManager mCarPlayCallStateManager;

        public CallStateEventHandler(CarPlayCallStateManager cn, Looper looper) {
            super(looper);
            mCarPlayCallStateManager = cn;
        }

        @Override
        public void handleMessage(Message msg) {
            if (mCarPlayCallStateManager == null) {
                return;
            }

            switch (msg.what) {
                case CALL_STATE_EVENT_ID_SESSION_END: {
                    mCarPlayCallStateManager.sessionEnd();
                    break;
                }
                default:
                    LogUtil.error(TAG, "handleMessage() Unknown event type: " + msg.what);
                    break;
            }
        }
    }
}

