/**
 * @file         PhoneServiceInterface.java
 * @brief        Binds and interacts with PhoneService
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * Binds and interacts with PhoneService
 */
public class PhoneServiceInterface implements ICallStatusObserver {

    /**
     * Constant for repeating literal 'RemoteException'.
     */
    private static final String PSI_REMOTE_EXCEPTION =  "RemoteException";

    /**
     * variable to store object of PhoneServiceEventListener
     */
    private final PhoneServiceEventListener mPhoneServiceEventListener;

    /**
     * variable to store object of PhoneServiceEventHandler
     */
    private final PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * variable to store object of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mCallbackManager;

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of {@link IPhoneService}
     */
    private IPhoneService mPhoneService;

    /**
     * Instance of {@link PhoneServiceConnection}
     */
    private PhoneServiceConnection mPhoneServiceConnection;

    /**
     * Instance of {@link Context}
     */
    private Context mContext;

    /**
     * Instance of {@link CallWaitListener}
     */
    private CallWaitListener mCallWaitListener;

    /**
     * Instance of {@link ConnectionPolicyManager}
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * variable to store list of current calls
     */
    private List<CallData> mCurrentCallList = null;


    /**
     * Constructor of {@link PhoneServiceInterface}
     * @param context : Instance of {@link Context}
     */
    public PhoneServiceInterface(Context context, ConnectionPolicyManager connectionPolicyManager) {
        TraceLog.entryLog();
        mConnectionPolicyManager = connectionPolicyManager;
        mContext = context;
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mCallbackManager = PhoneCallbackManagerModel.getInstance();
        mPhoneServiceEventHandler = new PhoneServiceEventHandler(mCallbackManager);
        mPhoneServiceEventListener = new PhoneServiceEventListener(mPhoneServiceEventHandler);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Registers call waiting client
     * @param callWaitListener : Instance of {@link CallWaitListener}
     */
    public void registerCallWaitListener(CallWaitListener callWaitListener) {
        TraceLog.entryLog();
        mCallWaitListener = callWaitListener;
        TraceLog.exitLog();
    }

    /**
     * @brief unRegister call waiting client
     */
    public void unRegisterCallWaitListener() {
        TraceLog.entryLog();
        if (mCallWaitListener != null) {
            mCallWaitListener = null;
            mLogUtility.info(DeviceManagerServiceLogIds.PSI_CALL_WAIT_LISTENER_REMOVED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind to phone service
     */
    public void bindService() {
        TraceLog.entryLog();
        try {
            mPhoneServiceConnection = new PhoneServiceConnection();
            ComponentName componentName = new ComponentName(DeviceServiceConstants.PHONE_SERVICE_PACKAGE,
                    DeviceServiceConstants.PHONE_SERVICE_CLASS);
            Intent intent = new Intent().setComponent(componentName);
            mContext.bindService(intent, mPhoneServiceConnection, Context.BIND_AUTO_CREATE);
        } catch (SecurityException exception) {
            TraceLog.exceptionLog("SecurityException", exception);
            mLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_BIND_SERVICE_EXCEPTION,
                    exception.toString(), "SecurityException");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Returns current active call list from Phone Service
     * @return List of {@link CallData}
     */
    public List<CallData> getCurrentCallList() {
        TraceLog.entryLog();
        List<CallData> currentCallList;
        if (mPhoneService != null) {
            try {
                if (mCurrentCallList == null) {
                    mCurrentCallList = mPhoneService.getCurrentCalls();
                    if (mCurrentCallList == null) {
                        mCurrentCallList = new ArrayList<>();
                    }
                } else {
                    // Do nothing
                }

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(PSI_REMOTE_EXCEPTION, exception);
                mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_GET_CURRENT_CALLS_REMOTE_EXCEPTION,
                        exception.toString(), PSI_REMOTE_EXCEPTION);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mPhoneService is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.PSI_GCCL_MPHONE_SERVICE_NULL);
        }
        currentCallList = mCurrentCallList;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mCurrentCallList" + mCurrentCallList);
        TraceLog.exitLog();
        return currentCallList;
    }

    /**
     * @brief  Function used to get ecall proxi from PhoneService
     * @return sosStatus : Proxi value of Ecall
     */
    public int getSosCallDetails() {
        TraceLog.entryLog();
        int sosStatus = DeviceServiceConstants.INDEX_MINUS_ONE;
        if (mPhoneService != null) {
            try {
                sosStatus = mPhoneService.getSosStatus();
                mLogUtility.info(DeviceManagerServiceLogIds.GSCD_SOS_STATUS, sosStatus);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("getsosCalldetails Remote Exception", remoteException);
                mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_SOS_TYPE_REMOTE_EXCEPTION,
                        remoteException.toString(), PSI_REMOTE_EXCEPTION);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getsosCalldetails mPhoneService is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.PSI_GSCD_MPHONE_SERVICE_NULL);
        }
        return sosStatus;
    }

    /**
     * Function used to get marketType from PhoneService
     * @return marketType
     */
    public int getMarketType() {
        TraceLog.entryLog();
        int marketType = DeviceServiceConstants.DEFAULT_MARKET_TYPE;
        if (mPhoneService != null) {
            try {
                marketType = mPhoneService.getMarketArea();
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Remote Exception", remoteException);
                mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_MARKET_TYPE_REMOTE_EXCEPTION,
                        remoteException.toString(), PSI_REMOTE_EXCEPTION);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mPhoneService is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.PSI_GMT_MPHONE_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(DeviceServiceConstants.TYPE_CALL_STATUS_OBSERVER,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(DeviceServiceConstants.TYPE_CALL_STATUS_OBSERVER,
                this);
        TraceLog.exitLog();
    }

    /**
     * Invoked when Device Manager Service is shutting down.
     */
    public void onDestroy() {
        TraceLog.entryLog();
        mContext.unbindService(mPhoneServiceConnection);
        removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger on call status changed.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        mCurrentCallList = new ArrayList<>(callDataList);
        notifyCallDetailsChanged(callDataList);
        mConnectionPolicyManager.onCallStatusChanged(callDataList);
        mConnectionPolicyManager.notifyActivePhoneChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief call status notification
     * @param callList : List of CallData instance
     */
    public void notifyCallDetailsChanged(List<CallData> callList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "callList.size = [" + callList.size() + "]");
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_CALL_LIST_SIZE, callList.size(),
                "callList.size = [" + callList.size() + "]");
        if (callList.size() == DeviceServiceConstants.ARRAY_INDEX_ZERO) {
            if (mCallWaitListener != null) {
                mCallWaitListener.onCallEnded();
                mCallWaitListener = null;
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifying call wait client");
            } else if (mConnectionPolicyManager != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "sending broadcast to hmi");
                mConnectionPolicyManager.notifyCallEnded();
            } else {
                //do nothing.
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check cached contact availability
     * @param deviceId : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    public boolean getCacheContactsAvailability(String deviceId)  {
        TraceLog.entryLog();
        boolean isCacheAvailable = false;
        try {
            if (mPhoneService != null) {
                isCacheAvailable = mPhoneService.getCacheContactsAvailability(deviceId);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mPhoneService null");
                mLogUtility.warn(DeviceManagerServiceLogIds.PS_INTERFACE_PHONE_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Remote Exception", remoteException);
            mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CACHED_CONTACT_REMOTE_EXCEPTION,
                    remoteException.toString(), PSI_REMOTE_EXCEPTION);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " cache status = " + isCacheAvailable);
        mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_PHONE_SERVICE_INTERFACE_CACHE_STATUS,
                isCacheAvailable);
        TraceLog.exitLog();
        return isCacheAvailable;
    }

    /**
     * @brief Method used to notify the user initiated pairing details to PS.
     * @param deviceData : Device data object.
     * @param status : pairing status.
     */
    public void notifyUserInitiatedConnectionStatus(DeviceData deviceData, int status) {
        TraceLog.entryLog();
        if (deviceData != null && deviceData.getDeviceId() != null && status == DeviceConstants.SUCCESS) {
            String logParam = DeviceServiceConstants.DEVICE_ID + deviceData.getDeviceId()
                    + DeviceServiceConstants.DEVICE_STATUS + status;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, " notifyUserInitiatedConnectionStatus devId = "
                    + logParam);
            mLogUtility.info(DeviceManagerServiceLogIds.PSI_CONN_STATUS_DEV_ID, logParam);
            try {
                if (mPhoneService != null) {
                    mPhoneService.userConnectedDevices(deviceData.getDeviceId(), true);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "mPhoneService null");
                    mLogUtility.warn(DeviceManagerServiceLogIds.PS_INTERFACE_PHONE_SERVICE_NULL);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Remote Exception", remoteException);
                mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_CACHED_CONTACT_REMOTE_EXCEPTION,
                        remoteException.toString(), PSI_REMOTE_EXCEPTION);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "deviceData null or status not success !!!");
            mLogUtility.warn(DeviceManagerServiceLogIds.PS_DEVICEDATA_NULL_OR_STATUS_NOT_SUCCESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Implementation for PhoneServiceConnection class.PhoneServiceConnection contains the
     *        implementations required for interfacing the communication with service.
     */
    private class PhoneServiceConnection implements ServiceConnection {

        /**
         * @brief Invoked when binding to service is complete.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mPhoneService = IPhoneService.Stub.asInterface(service);
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PS_CONNNECTED);
            try {
                mPhoneService.registerCallbacks(mPhoneServiceEventListener);
                addListener();
                getCurrentCallList();
            } catch (RemoteException remoteException) {
                mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_ON_SERVICE_REMOTE_EXCEPTION,
                        remoteException.toString(), "Register Exception" + remoteException);
                TraceLog.exceptionLog("Register Exception", remoteException);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when binding to service is stopped.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mPhoneService = null;
            mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_PS_DISCONNNECTED);
            TraceLog.exitLog();
        }
    }
}
