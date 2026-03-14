/**
 * @file       IpcInterfaceManager.java
 * @brief      IpcInterfaceManager This class creates a connection with IpcManager service
 *             class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ipcmanager;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.vsm.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;


/**
 * @brief IpcInterfaceManager class creates a connection with IpcManager service class.
 */
public class IpcInterfaceManager implements ServiceConnection {

    /**
     * Constant to hold the message setStatus() Service interface not found.
     */
    private static final String SET_STATUS_SERVICE_INTERFACE_NOT_FOUND =
            "setStatus() Service interface not found";

    /**
     * Constant to hold the message Service interface not found.
     */
    private static final String SERVICE_INTERFACE_NOT_FOUND = "Service interface not found";

    /**
     * Constant to hold the message IPC service callBack not null.
     */
    private static final String IPC_SERVICE_CALLBACK_NOT_NULL = "IPC service callBack not null";

    /**
     * Instance variable for IpcInterfaceManager.
     */
    private static IpcInterfaceManager sInstance;

    /**
     * Instance variable for Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIpcServiceCallback = null;

    /**
     * Member variable to store instance of IIpcInterfaceManagerListener.
     */
    private ArrayList<IIpcInterfaceManagerListener> mIpcInterfaceManagerListeners = new ArrayList<>();

    /**
     * Member variable to store language change request.
     */
    private int mDefaultLanguage = VsmServiceInterfaceConstants.DEFAULT_INT_VALUE;

    /**
     * Member variable to store instance of SystemSettingManager.
     */
    private SystemSettingManager mSystemSettingManager;

    /**
     * Member variable to store instance of WorkingStatus.
     */
    private int mWorkingStatus;

    /**
     * Member variable to store instance of RequestResult.
     */
    private int mRequestResult = IpcManagerConstants.IpcRequestResult.INVALID;

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener = new
            IipcMangerServiceListener.Stub() {

            /**
            * @brief Interface to notify data.
            * @param kind : Kind Constant
            * @param value : Telematic data.
            */
            @Override
            public void notifyStatus(int kind, int value) throws RemoteException {
                for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                    if (listener != null) {
                        if (mUtil.isDT25() && getWorkingStausForIpc()
                                == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
                            listener.notifyData(kind, value);
                        } else if (!mUtil.isDT25()) {
                            listener.notifyData(kind, value);
                        } else {
                            TraceLog.log(Log.INFO,  SystemSettingServiceConstant.TAG,
                                    "Invalid Workingcondition:kind "
                                            + kind + "value " + value);
                        }
                    } else {
                        mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                                "notifyStatus(int, int) null listener");

                    }
                }
            }

            /**
             * @brief Interface to notify data.
             * @param telematicSettingRequest : Telematic Settings Request
             */
            @Override
            public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {
                int type = telematicSettingRequest.getRequestType();
                byte[] value = telematicSettingRequest.getTelematicData();
                mLogUtility.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_SERVICE_IPC_MANAGER_NOTIFY_ALL_STATUS_KIND, type);
                mLogUtility.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_IPC_MANAGER_NOTIFY_ALL_STATUS_VALUE,
                        mUtil.byteArrayToHex(value));
                for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                    if (listener != null) {
                        if (mUtil.isDT25() && getWorkingStausForIpc()
                                == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
                            listener.notifyData(type, value);
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "notifyAllStatus for DT25 called");
                        } else if (!mUtil.isDT25()) {
                            listener.notifyData(type, value);
                        } else {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "Invalid Working condition:type:" + type
                                            + "value: " + value);
                        }
                    } else {
                        mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                                "notifyStatus(int, byte[]) null listener");
                    }
                }
            }

            /**
             * @param value         : setting value
             * @param kind          : setting type
             * @param requestResult : Request result .
             * @brief Notify status for requested property
             */
            @Override
            public void notifyStatusWithRequestRes(int kind, int value, int requestResult) throws RemoteException {
                mRequestResult = requestResult;
                for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                    mLogUtility.warn(SystemSettingServiceLogId
                                    .SSS_IPC_MANAGER_NOTIFY_ALL_STATUS_WITH_REQUEST_RESULT,
                            requestResult);
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "requestresult_SSS : " + requestResult + " Kind " + kind);
                    if (listener != null) {
                        switch (requestResult) {
                            case IpcManagerConstants.IpcRequestResult.SUCCESS:
                            case IpcManagerConstants.IpcRequestResult.FAILURE:
                            case IpcManagerConstants.IpcRequestResult.REJECTION:
                                if (mUtil.isDT25() && getWorkingStausForIpc()
                                        == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
                                    listener.notifyData(kind, value);
                                } else if (!mUtil.isDT25()) {
                                    listener.notifyData(kind, value);
                                } else {
                                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                            "Invalid workingStatus:Kind " + kind
                                            + "value: " + value
                                            + "WorkingStausValue:" + getWorkingStausForIpc());
                                }
                                break;
                            case IpcManagerConstants.IpcRequestResult.INVALID:
                                mLogUtility.info(SystemSettingServiceLogId
                                                .SYSTEM_SETTING_IPCMANAGER_REQUESTRESULT_INVALID,
                                        "SS notifyStatusWithRequestRes kind: " + kind
                                                + " value: " + VsmServiceInterfaceManager
                                                .getInstance().getStatus(kind));
                                listener.notifyData(kind, VsmServiceInterfaceManager
                                        .getInstance().getStatus(kind));
                                break;
                            default:
                                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                        "Request Result is other than success or failure");
                                break;

                        }
                    } else {
                        mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                                "notifyStatus(int, int, int) null listener");
                    }
                }
            }
    };

    /**
     * @brief IpcInterfaceManager default constructor
     */
    private IpcInterfaceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get the workingstatus.
     * @return Integer : mWorkingStatus.
     */
    private int getWorkingStausForIpc() {
        return mWorkingStatus;
    }

    /**
     * @brief Method to set the working status for Ipc
     * @param mWorkingStatusIpc : OperationModeStatus
     */
    public void setWorkingStatusForIpc(int mWorkingStatusIpc) {
        this.mWorkingStatus = mWorkingStatusIpc;
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "WorkingStatus " + mWorkingStatusIpc);
        mLogUtility.warn(SystemSettingServiceLogId
                        .SYSTEM_SETTING_SERVICE_IPC_MANAGER_WORKING_STATUS, mWorkingStatusIpc);
    }

    /**
     * @brief To get the instance of IpcInterfaceManager.
     * @return Instance of IpcInterfaceManager.
     */
    public static IpcInterfaceManager getInstance() {
        entryLog();
        if (sInstance == null) {
            sInstance = new IpcInterfaceManager();
        }
        exitLog();
        return sInstance;
    }

    /**
     * @brief Method to add notify listener
     * @param listener : IVsmFormatter object
     */
    public void subscribeIpcListener(IIpcInterfaceManagerListener listener) {
        TraceLog.entryLog();
        if (!mIpcInterfaceManagerListeners.contains(listener)) {
            mIpcInterfaceManagerListeners.add(listener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Bind with Ipc Service through intent.
     * @param context : Context.
     */
    public void bindIpcManagerService(Context context) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "IpcManagerService bindIpcManagerService called");
        this.mContext = context;
        if (mIpcServiceCallback == null) {
            Intent ipcServiceIntent = new Intent();
            ipcServiceIntent.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                    IpcManagerConstants.ServiceInfo.CLASS_NAME);
            if (mContext.bindService(ipcServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(SystemSettingServiceLogId.IPCINTERFACE_BINDIPCSRV_SUCCESS,
                        "Service binding successful");
            } else {
                mLogUtility.info(SystemSettingServiceLogId.IPCINTERFACE_BINDIPCSRV_FAIL,
                        "Service binding failed");
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set setting property.
     * @param kind : Setting Id.
     * @param propertyValue : Setting value.
     */
    public void setStatus(int kind, int propertyValue) {
        entryLog();
        if (mUtil.isDT25() && mRequestResult != IpcManagerConstants.IpcRequestResult.INVALID) {
            try {
                Integer[] kindValue = new Integer[]{kind, propertyValue};
                mLogUtility.info(SystemSettingServiceLogId.SSS_SERVICE_IPC_SET_STATUS, kindValue);
                if (mIpcServiceCallback != null) {
                    mIpcServiceCallback.setStatus(kind, propertyValue);
                } else {
                    mSystemSettingManager = SystemSettingManager.getInstance();
                    if (mSystemSettingManager != null) {
                        mSystemSettingManager.bindService();
                    }
                    mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                            "setStatus() null listener");
                }
            } catch (RemoteException e) {
                mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                        SET_STATUS_SERVICE_INTERFACE_NOT_FOUND);
            }

        } else if (!mUtil.isDT25()) {
            try {
                Integer[] kindValue = new Integer[]{kind, propertyValue};
                mLogUtility.info(SystemSettingServiceLogId.SSS_SERVICE_IPC_SET_STATUS, kindValue);
                if (mIpcServiceCallback != null) {
                    mIpcServiceCallback.setStatus(kind, propertyValue);
                } else {
                    mSystemSettingManager = SystemSettingManager.getInstance();
                    if (mSystemSettingManager != null) {
                        mSystemSettingManager.bindService();
                    }
                    mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                            "setStatus() null listener");
                }
            } catch (RemoteException e) {
                mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                        SET_STATUS_SERVICE_INTERFACE_NOT_FOUND);
            }

        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "Invalid requestresult:kind" + kind + "propertyValue" + propertyValue
                            + "RequestResult" + mRequestResult);
            for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                if (listener != null) {
                    mLogUtility.info(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_IPCMANAGER_REQUESTRESULT_INVALID,
                            "SS setStatus kind: " + kind + " value: " + VsmServiceInterfaceManager
                                    .getInstance().getStatus(kind));
                    listener.notifyData(kind, VsmServiceInterfaceManager
                            .getInstance().getStatus(kind));
                } else {
                    mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                            "SSS IpcManager setStatus() null listener");
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set setting property.
     * @param kind : Setting Id.
     * @return: propertyValue : Setting value.
     */
    public int getStatus(int kind) {
        entryLog();
        int propertyValue = SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE;
        try {
            if (mIpcServiceCallback != null) {
                propertyValue = mIpcServiceCallback.getStatus(kind);
            } else {
                mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                        "setStatus() null listener");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                    SET_STATUS_SERVICE_INTERFACE_NOT_FOUND);
        }
        exitLog();
        return propertyValue;
    }

    /**
     * @brief This interface uses to set status of setting
     * @param  telematicData : telematic data.
     */
    public void setTelematicSettingStatusRequest(int type, byte[] telematicData) {
        entryLog();
        if (mUtil.isDT25() && mRequestResult != IpcManagerConstants.IpcRequestResult.INVALID) {
            try {
                if (mIpcServiceCallback != null) {
                    TelematicSettingRequest telematicSettingRequestForIpc = new TelematicSettingRequest();
                    telematicSettingRequestForIpc.setRequestType(type);
                    telematicSettingRequestForIpc.setTelematicData(telematicData);
                    mIpcServiceCallback.setTelematicSettingStatusRequest(telematicSettingRequestForIpc);
                } else {
                    mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                            "setStatusSettingRequest() null listener");
                }

            } catch (RemoteException e) {
                mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                        "setStatusSettingRequest() Service interface not found");
            }
        } else if (!mUtil.isDT25()) {
            try {
                if (mIpcServiceCallback != null) {
                    TelematicSettingRequest telematicSettingRequestForIpc = new TelematicSettingRequest();
                    telematicSettingRequestForIpc.setRequestType(type);
                    telematicSettingRequestForIpc.setTelematicData(telematicData);
                    mIpcServiceCallback.setTelematicSettingStatusRequest(telematicSettingRequestForIpc);
                } else {
                    mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                            "setStatusSettingRequest() null listener");
                }

            } catch (RemoteException e) {
                mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                        "setStatusSettingRequest() Service interface not found");
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Invalid requestresult:type "
                    + type + "telematicData " + telematicData);
        }
        exitLog();
    }

    /**
     * @brief : Method to set status of telematic setting.
     * @param kind : Setting Id
     * @param requestType : Telematic setting request type
     * @param propertyValue : byte[] Setting value
     */
    public void setTelematicSettingStatusByteRequest(int kind, int requestType, byte[] propertyValue) {
        entryLog();
        try {
            if (null != mIpcServiceCallback) {
                mLogUtility.info(SystemSettingServiceLogId.SYSTEM_SETTING_IPC_STSS_BYTE_REQUEST,
                        IPC_SERVICE_CALLBACK_NOT_NULL);
                TelematicSettingRequest telematicSettingRequest = new TelematicSettingRequest();
                telematicSettingRequest.setRequestType(requestType);
                telematicSettingRequest.setTelematicData(propertyValue);
                mIpcServiceCallback.setTelematicSettingStatusByteRequest(kind, telematicSettingRequest);
            } else {
                mSystemSettingManager = SystemSettingManager.getInstance();
                if (mSystemSettingManager != null) {
                    mSystemSettingManager.bindService();
                }
                mLogUtility.info(SystemSettingServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                        "setStatus() null listener");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(SET_STATUS_SERVICE_INTERFACE_NOT_FOUND, e);
            mLogUtility.info(SystemSettingServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                    "setStatus() Service interface not found");
        }
        exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "IpcManagerService onServiceConnected called");
        if (service != null) {
            Iipcmanagerserviceinterface mIpcService = Iipcmanagerserviceinterface.Stub.asInterface(service);
            try {
                mIpcServiceCallback = mIpcService.getBinderForTelematicRequest();
                mIpcServiceCallback.subscribe(mIpcMangerServiceListener);
                getProximityWakeUpValue();
                switchlanguageAfterServiceConnection();
            } catch (RemoteException remoteException) {
                mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                        SERVICE_INTERFACE_NOT_FOUND);
            }
        }
        exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     */
    private void getProximityWakeUpValue() {
        int value = getStatus(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU);
        int phoneRepetition = getStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION);
        int navRepetition = getStatus(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION);
        for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
            if (listener != null) {
                listener.notifyData(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU, value);
                listener.notifyData(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, phoneRepetition);
                listener.notifyData(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION, navRepetition);
            } else {
                mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                        "notifyStatus(int, int) null listener");
            }
        }
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "IpcManagerService onServiceDisconnected called");
        mIpcServiceCallback = null;
        if (mContext != null) {
            bindIpcManagerService(mContext);
        }
        exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     */
    private void switchlanguageAfterServiceConnection() {
        if (mDefaultLanguage != VsmServiceInterfaceConstants.DEFAULT_INT_VALUE) {
            setStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, mDefaultLanguage);
            mDefaultLanguage = VsmServiceInterfaceConstants.DEFAULT_INT_VALUE;
        }

    }

    /**
     * @brief Method to switch default Language
     * @param mLanguage - Default langauage
     */
    public void switchtoDefalutLanguage(int mLanguage) {
        entryLog();
        mLogUtility.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_SWITCH_TO_DEFAULT_LANGUAGE_VALUE, mLanguage);
        if (mIpcServiceCallback != null) {
            if (mUtil.isDT25()) {
                if (mRequestResult != IpcManagerConstants.IpcRequestResult.INVALID) {
                    mLogUtility.warn(SystemSettingServiceLogId.IPCSETSTATUS_CALLED,
                            "mRequestResult not invalid");
                    setStatus(VsmServiceInterfaceConstants
                            .Kind.LANGUAGE, mLanguage);
                } else {
                    mLogUtility.warn(SystemSettingServiceLogId.IPCREQUESTRESULT_INVALID,
                            "mRequestResult invalid");
                    Handler handler = new Handler(Looper.getMainLooper());
                    handler.postDelayed(() -> switchtoDefalutLanguage(mLanguage), 1000);
                }
            } else {
                setStatus(VsmServiceInterfaceConstants
                        .Kind.LANGUAGE, mLanguage);
            }
        } else {
            mDefaultLanguage = mLanguage;
            mLogUtility.warn(SystemSettingServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                    "setStatus() null listener");
        }
    }

}
