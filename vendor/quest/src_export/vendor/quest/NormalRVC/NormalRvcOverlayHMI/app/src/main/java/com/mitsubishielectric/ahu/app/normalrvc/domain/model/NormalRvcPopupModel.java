/**
 * @file        NormalRvcPopupModel.java
 * @brief       Implementation of INormalRvcPopupModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.domain.model;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.INVALID_RECEIPT;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_REBIND_FW_RESTART_INTENT_IS_NOT_NUL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_REBIND_FW_RESTART_INTENT_IS_NUL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_REBIND_FW_RESTART_POP_UP_BINDER_NOT_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_REBIND_REGISTER_FW_RESTART_CONTEXT_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_REBIND_UNREGISTER_FW_RESTART_CONTEXT_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_RECEIVER_ON_FW_RESTART_INTENT;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_MODEL_DISMISS_POPUP_INVALID_RECEIPT_NUMBER;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_MODEL_POPUP_DISPLAYED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_MODEL_POPUP_REMOVED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_MODEL_BIND_POPUP_FAILED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_MODEL_BIND_POPUP_SUCCESS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_MODEL_IBINDER_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_MODEL_POPUP_SERVICE_CONNECTED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_MODEL_POPUP_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_MODEL_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_MODEL_SHOW_RECEIPT_NUM;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of NormalRvcPopupModel.
 */

public class NormalRvcPopupModel implements INormalRvcPopupModel {

    /**
     * Instance of NormalRvcPopupModel
     */
    private static NormalRvcPopupModel sInstance;
    /**
     * Instance of Context
     */
    private static Context sContext;
    /**
     * Instance of Log utility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);
    /**
     * Boolean value to denote popup bind status.
     */
    private boolean mPopupBindStatus = false;
    /**
     * Instance of PopupServiceConnection.
     */
    private PopupServiceConnection mPopupServiceConnection = new PopupServiceConnection();
    /**
     * Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo mReqInfo;
    /**
     * Instance of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener mPopupNotificationListener;
    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);

    /**
     * Instance of BroadcastReceiver for Framework service restart event
     */
    public final BroadcastReceiver mFwServicesRestartBroadcastReceiver = new BroadcastReceiver() {

        /**
         * @brief Invoked when a broadcast is received.
         * @param   context : context of the calling application.
         * @param   intent : intent received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            mLogUtility.info(CAMERA_RVC_RECEIVER_ON_FW_RESTART_INTENT,
                    intent.getAction());
            TraceLog.log(Log.INFO, TAG, "mFwServicesRestartBroadcastReceiver "
                    + intent);
            rebindRestartedFwService(intent);
            TraceLog.exitLog();
        }
    };



    /**
     * @brief To get the instance of NormalRvcPopupModel
     * @return NormalRvcPopupModel : NormalRvcPopupModel instance
     */
    public static synchronized INormalRvcPopupModel getInstance(Context context) {
        TraceLog.entryLog();
        sContext = context;
        if (sInstance == null) {
            sInstance = new NormalRvcPopupModel();
        } else {
            TraceLog.log(Log.INFO, TAG, "sInstance is not null");
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief  Method to show popup
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Return receipt number of Popup.
     */
    @Override
    public int showPopup(ExtPopupReqInfo reqInfo, ExtPopupNotificationListener popupNotificationListener) {
        int popupReceiptNumber = INVALID_RECEIPT;
        TraceLog.log(Log.INFO, TAG, "Inside showPopup");
        mReqInfo = reqInfo;
        mPopupNotificationListener = popupNotificationListener;
        if (!mPopupBindStatus) {
            TraceLog.log(Log.INFO, TAG, "popup service not binded");
            bindPopupService();
        } else {
            popupReceiptNumber = show(reqInfo, popupNotificationListener);
        }
        return popupReceiptNumber;
    }

    /**
     * @brief Method used to register intents for receiver.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        TraceLog.entryLog();
        PopupManager.getInstance().registerIntent(intentList, popupReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show the popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener.
     * @return int : Status of the current popup.
     */
    public int show(ExtPopupReqInfo reqInfo, ExtPopupNotificationListener popupNotificationListener) {
        TraceLog.entryLog();
        sLogUtility.info(NORMAL_RVC_MODEL_POPUP_DISPLAYED);
        int popupReceiptNumber = INVALID_RECEIPT;
        try {
            popupReceiptNumber = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            TraceLog.log(Log.INFO, TAG, "Popup displayed: " + popupReceiptNumber);
            sLogUtility.info(NORMAL_RVC_POPUP_MODEL_SHOW_RECEIPT_NUM, popupReceiptNumber);
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("RemoteException : ", exception);
            sLogUtility.warn(NORMAL_RVC_POPUP_MODEL_REMOTE_EXCEPTION, exception.toString());
        }
        TraceLog.exitLog();
        return popupReceiptNumber;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popUpReceiptNumber : receipt number of current popup.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int popUpReceiptNumber) {
        TraceLog.entryLog();
        boolean status = false;
        if (popUpReceiptNumber != INVALID_RECEIPT) {
            try {
                status = PopupManager.getInstance().cancel(popUpReceiptNumber, true);
                TraceLog.log(Log.INFO, TAG, "dismiss popup status " + status);
                sLogUtility.info(NORMAL_RVC_MODEL_POPUP_REMOVED, status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("RemoteException : ", exception);
                sLogUtility.warn(NORMAL_RVC_POPUP_MODEL_REMOTE_EXCEPTION, exception.toString());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "popup not dismissed:Invalid receipt number");
            sLogUtility.info(NORMAL_RVC_MODEL_DISMISS_POPUP_INVALID_RECEIPT_NUMBER);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to bind popup service.
     */
    private void bindPopupService() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Inside Extended service binding");
        try {
            Intent intentExtService = new Intent(Const.ESM_PACKAGE);
            intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            if (sContext.bindService(intentExtService, mPopupServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, TAG, "Extended service binding success");
                sLogUtility.info(NORMAL_RVC_POPUP_MODEL_BIND_POPUP_SUCCESS);
            } else {
                sLogUtility.info(NORMAL_RVC_POPUP_MODEL_BIND_POPUP_FAILED);
            }
        } catch (SecurityException exception) {
            TraceLog.exceptionLog("bindExtendedService: exception", exception);
            sLogUtility.warn(NORMAL_RVC_POPUP_MODEL_REMOTE_EXCEPTION, exception.toString());
        }
        TraceLog.entryLog();
    }

    /**
     * @brief PopupServiceConnection class used to handle service connection events.
     */
    public class PopupServiceConnection implements ServiceConnection {

        /**
         * @brief Method used to handle when the service has been connected.
         * @param name : Instance of Component name.
         * @param service : Instance of IBinder.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            if (service != null) {
                ExtSrvManager.setBinder(service);
                IBinder popupManager = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
                if (popupManager != null) {
                    PopupManager.setBinder(popupManager);
                    registerFwServiceReceiver();
                    mPopupBindStatus = true;
                    TraceLog.log(Log.INFO, TAG, "PopupServiceConnection : onServiceConnected");
                    sLogUtility.info(NORMAL_RVC_POPUP_MODEL_POPUP_SERVICE_CONNECTED);
                    showPopup(mReqInfo, mPopupNotificationListener);
                } else {
                    TraceLog.log(Log.WARN, TAG, "PopupServiceConnection : null");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "IBinder instance is null");
                sLogUtility.info(NORMAL_RVC_POPUP_MODEL_IBINDER_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle when the service has been disconnected.
         * @param name : Instance of Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mPopupBindStatus = false;
            unRegisterFwServiceReceiver();
            sLogUtility.info(NORMAL_RVC_POPUP_MODEL_POPUP_SERVICE_DISCONNECTED);
            TraceLog.log(Log.INFO, TAG, "Extended service is disconnected");
            TraceLog.exitLog();
        }
    }

    /**
     *@brief Method to unregister receiver
     */
    private void unRegisterFwServiceReceiver() {
        TraceLog.entryLog();
        if (sContext != null) {
            sContext.unregisterReceiver(mFwServicesRestartBroadcastReceiver);
            TraceLog.log(Log.INFO, TAG, "unregisterReceiver called");
        } else {
            mLogUtility.info(CAMERA_RVC_REBIND_UNREGISTER_FW_RESTART_CONTEXT_NULL);
            TraceLog.log(Log.INFO, TAG, "mContext is null,unregisterReceiver not called");
        }
        TraceLog.exitLog();
    }

    /**
     *@brief Method to register receiver
     */
    public void registerFwServiceReceiver() {
        TraceLog.entryLog();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        if (sContext != null) {
            TraceLog.log(Log.INFO, TAG, "registerReceiver called");
            sContext.registerReceiver(mFwServicesRestartBroadcastReceiver, filter, Const.ACCESS_MELCO_SERVICES,
                    null);
        } else {
            mLogUtility.info(CAMERA_RVC_REBIND_REGISTER_FW_RESTART_CONTEXT_NULL);
            TraceLog.log(Log.INFO, TAG, "mContext is null,registerReceiver not called");
        }
        TraceLog.exitLog();
    }

    /**
     * Method for rebind restarted Fw Service
     * @param intent instance of intent
     */
    public void rebindRestartedFwService(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            mLogUtility.info(CAMERA_RVC_REBIND_FW_RESTART_INTENT_IS_NOT_NUL);
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                IBinder popupservice = bundle.getBinder(Const.POPUP_SERVICE);
                if (popupservice != null) {
                    mLogUtility.info(CAMERA_RVC_REBIND_FW_RESTART_POP_UP_BINDER_NOT_NULL);
                    PopupManager.setBinder(popupservice);
                    TraceLog.log(Log.INFO, TAG, "Connected to popupservice");
                }
            } else {
                mLogUtility.info(CAMERA_RVC_REBIND_FW_RESTART_INTENT_IS_NUL);
            }
        } else {
            mLogUtility.info(CAMERA_RVC_REBIND_FW_RESTART_INTENT_IS_NUL);
        }
        TraceLog.exitLog();
    }
}