/**
 * @file        TbmServiceManager.java
 * @brief       This file connects TBM service to Device Manager and vice versa.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This file connects TBM service to DeviceManager and vice versa.
 */
public class TbmServiceManager {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of FcaCallStateChangeListener
     */
    private FcaCallStateChangeListener mFcaCallStateChangeListener = null;

    /**
     * Instance of FcaCallStateChangeListener
     */
    private ITbmService mTbmService = null;

    /**
     * Instance of TbmServiceConnection
     */
    private TbmServiceConnection mTbmServiceConnection = null;

    /**
     * Instance of {@link ConnectionPolicyManager}
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * @brief Constructor of TbmServiceManager class.
     * @param context : Instance of context
     * @param listener : Instance of ITbmStateListener
     */
    public TbmServiceManager(Context context, ConnectionPolicyManager listener) {
        TraceLog.entryLog();
        if (context != null) {
            mContext = context;
            mConnectionPolicyManager = listener;
            mFcaCallStateChangeListener = new FcaCallStateChangeListener();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "TBMService context null");
            sLogerInstance.info(DeviceManagerServiceLogIds.TBM_CONTEXT_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Bind with Tbm service through intent.
     */
    public void bindTbmService() {
        TraceLog.entryLog();
        if (mContext != null) {
            mTbmServiceConnection = new TbmServiceConnection();
            Intent intent = new Intent(Const.TBM_PACKAGE);
            intent.setClassName(Const.TBM_PACKAGE, Const.TBM_SERVICE);
            if (mContext.bindService(intent, mTbmServiceConnection, Context.BIND_AUTO_CREATE)) {
                sLogerInstance.info(DeviceManagerServiceLogIds.DM_TBM_BINDING_SUCCESSFUL);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "TBM Service binding "
                        + "successful");
            } else {
                sLogerInstance.info(DeviceManagerServiceLogIds.DM_TBM_BINDING_UN_SUCCESSFUL);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "TBM Service binding failed");
            }
        } else  {
            sLogerInstance.info(DeviceManagerServiceLogIds.TBM_BIND_CONTEXT_IS_NULL);
        }
    }

    /**
     * @brief Method to get E Call status
     * @return ECallStatus : represents the E Call status.
     */
    public ECallStatus getECallStatus() {
        ECallStatus eCallStatus = ECallStatus.STATE_CALL_IDLE;
        if (mTbmService != null) {
            try {
                eCallStatus = mTbmService.getCallState();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(DeviceServiceConstants.REMOTE_EXCEPT, exception);
                sLogerInstance.warn(DeviceManagerServiceLogIds
                        .DM_TBM_SERVICE_EXCEPTION, exception.toString());
            }
        }
        sLogerInstance.info(DeviceManagerServiceLogIds.DM_TBM_GET_E_CALL_STATUS,
                eCallStatus.toString());
        return eCallStatus;
    }

    /**
     * @brief Method to get E Call type
     * @return ECallType : represents the E Call type.
     */
    public ECallType getECallType() {
        ECallType eCallType = ECallType.TYPE_CALL_NO_CALL;
        if (mTbmService != null) {
            try {
                eCallType = mTbmService.getCallType();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(DeviceServiceConstants.REMOTE_EXCEPT, exception);
                sLogerInstance.warn(DeviceManagerServiceLogIds
                        .DM_TBM_SERVICE_EXCEPTION, exception.toString());
            }
        }
        sLogerInstance.info(DeviceManagerServiceLogIds.DM_TBM_GET_E_CALL_TYPE,
                eCallType.toString());
        return eCallType;
    }

    /**
     * This class is used to get Callbacks for call state changes.
     */
    private class FcaCallStateChangeListener extends IFcaCallStateChange.Stub {

        /**
         * @brief Notification the call state changed.
         * @param callType : represents the call_type
         * @param callState : represents the call_state
         * @throws RemoteException : represent the remote exception.
         */
        @Override
        public void onCallStateChanged(ECallType callType, ECallStatus callState) throws
                RemoteException {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "TBM onCallStateChanged: Type -> "
                    + callType.toString() + "  Status -> " + callState.toString());
            sLogerInstance.info(DeviceManagerServiceLogIds.DM_TBM_FCA_CALL_STATE_CHANGED,
                    callType.toString() + " :: " + callState.toString());
            if (mConnectionPolicyManager != null) {
                switch (callType) {
                    case TYPE_CALL_NO_CALL:
                        if (callState.equals(ECallStatus.STATE_CALL_IDLE)) {
                            mConnectionPolicyManager.handleTbmCallStatusChanged(DeviceConstants.EPhoneCallType
                                    .NO_CALL, DeviceConstants.EPhoneCallStatus.TERMINATED);
                        }
                        break;

                    case TYPE_CALL_ECALL:
                    case TYPE_CALL_ACNCALL:
                        handleECallOrAcn(callState);
                        break;

                    case TYPE_CALL_IVA:
                    case TYPE_CALL_ASSIST:
                    case TYPE_CALL_ASSIST_1:
                    case TYPE_CALL_ASSIST_2:
                    case TYPE_CALL_ASSIST_3:
                    case TYPE_CALL_ASSIST_4:
                        handleAssistCall(callType, callState);
                        break;

                    default:
                        sLogerInstance.info(DeviceManagerServiceLogIds
                                .DM_TBM_FCA_CALL_STATE_CHANGED_UNHANDLED);
                        break;
                }
            }
        }

        /**
         * @brief Method to handle TBM Assist Call.
         * @param callType : represents the call_type
         * @param callState : represents the call_state
         */
        private void handleAssistCall(ECallType callType, ECallStatus callState) {
            //for AssistCall started, Dialing/Call_Established/ Attempt Fail is targeted for
            // BT disconnection as well as for screen suppression
            sLogerInstance.info(DeviceManagerServiceLogIds
                    .DMS_TBS_CALL_STATE, callState.toString());
            if (callState.equals(ECallStatus.STATE_CALL_DIALING)
                    || callState.equals(ECallStatus.STATE_CALL_CALL_ESTABLISHED)
                    || callState.equals(ECallStatus.STATE_CALL_ATTEMPT_FAIL)) {
                mConnectionPolicyManager
                        .handleTbmCallStatusChanged(callType == ECallType.TYPE_CALL_IVA
                                        ? DeviceConstants.EPhoneCallType.IVA_CALL :
                                        DeviceConstants.EPhoneCallType.ASSIST_CALL,
                                DeviceConstants.EPhoneCallStatus.STARTED);
                // For Assist call, Loading/Incoming is targeted for screen suppression
            } else if (callState.equals(ECallStatus.STATE_CALL_LOADING)
                    || callState.equals(ECallStatus.STATE_CALL_INCOMING_CALL)) {
                mConnectionPolicyManager
                        .handleTbmCallStatusChanged(callType == ECallType.TYPE_CALL_IVA
                                        ? DeviceConstants.EPhoneCallType.IVA_CALL :
                                        DeviceConstants.EPhoneCallType.ASSIST_CALL,
                                DeviceConstants.EPhoneCallStatus.BLUETOOTH_SUPPRESSION);
            } else {
                sLogerInstance.info(DeviceManagerServiceLogIds
                        .DM_TBM_ASSIST_CALL_STATE_CHANGED_UNHANDLED);
            }
        }

        /**
         * @brief Method to handle TBM E Call or ACN call.
         * @param callState : represents the call_state
         */
        private void handleECallOrAcn(ECallStatus callState) {
            // As per CACAQ-12720 : disconnect BT/Projection devices the following parameters.
            // call_type = E_Call or ACN_Call
            // call_status = Dialing or Loading or Incoming or Call_Upgrade or Call_Established or Attempt Fail
            // for eCall via BT , attempt_fail is not needed.
            sLogerInstance.info(DeviceManagerServiceLogIds
                    .DMS_TBS_CALL_STATE, "isShowing " + callState);
            switch (callState) {

                case STATE_CALL_LOADING:
                case STATE_CALL_DIALING:
                case STATE_CALL_CALL_ESTABLISHED:
                case STATE_CALL_ATTEMPT_FAIL:
                case STATE_CALL_INCOMING_CALL:
                case STATE_CALL_CALL_UPGRADE:
                    mConnectionPolicyManager.handleTbmCallStatusChanged(DeviceConstants
                                    .EPhoneCallType.E_CALL, DeviceConstants.EPhoneCallStatus.STARTED);
                    break;

                case STATE_CALL_CALL_NOT_AVAILABLE:
                case STATE_CALL_CALL_FAIL:
                    mConnectionPolicyManager.handleTbmCallStatusChanged(DeviceConstants
                                    .EPhoneCallType.E_CALL, DeviceConstants.EPhoneCallStatus.FAILED);
                    break;

                default:
                    sLogerInstance.info(DeviceManagerServiceLogIds
                            .DM_TBM_E_CALL_STATE_CHANGED_UNHANDLED);
                    break;
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "CALL_STATE: " + callState);
        }
    }

    /**
     * @brief Class to handle service connection with TBM Service
     */
    private class TbmServiceConnection implements ServiceConnection {
        /**
         * @brief This method is called when the TBM service is connected.
         * @param componentName : represents the component name.
         * @param service : represents the binder instance.
         */
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            if (service != null) {
                mTbmService = ITbmService.Stub.asInterface(service);
                if (mTbmService != null && mFcaCallStateChangeListener != null) {
                    //As a part of TBM service initialization delay, this work around is done.
                    Handler handler = new Handler();
                    handler.postDelayed(() -> {
                        try {
                            if (mTbmService.registerCallChange(mFcaCallStateChangeListener)) {
                                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                        "mFcaCallStateChangeListener registered");
                                sLogerInstance.info(DeviceManagerServiceLogIds
                                        .DM_TBM_REGISTRATION_SUCCESSFUL);
                            } else {
                                sLogerInstance.info(DeviceManagerServiceLogIds
                                        .DM_TBM_REGISTRATION_UN_SUCCESSFUL);
                                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                                        "mFcaCallStateChangeListener not registered");
                            }

                        } catch (RemoteException exception) {
                            TraceLog.exceptionLog(DeviceServiceConstants.REMOTE_EXCEPT, exception);
                            sLogerInstance.warn(DeviceManagerServiceLogIds
                                    .DM_TBM_REGISTER_CALL_LISTENER_EXCEPTION, exception.toString());
                        }
                    }, DeviceServiceConstants.FOUR_SECOND_DELAY);
                }
            }
        }

        /**
         * @brief This method is called when the TBM service is disconnected.
         * @param componentName : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            if (mContext != null) {
                if (mFcaCallStateChangeListener != null && mTbmService != null) {
                    try {
                        mTbmService.unregisterCallChange(mFcaCallStateChangeListener);
                    } catch (RemoteException exception) {
                        TraceLog.exceptionLog(DeviceServiceConstants.REMOTE_EXCEPT, exception);
                        sLogerInstance.warn(DeviceManagerServiceLogIds
                                .DM_TBM_UN_REGISTER_CALL_LISTENER_EXCEPTION, exception.toString());
                    }
                }
            }
        }
    }
}

