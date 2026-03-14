/**
 * @file IpcInterfaceManager.java
 * @brief IpcInterfaceManager This class creates a connection with IpcManager service
 *     class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * @brief IpcInterfaceManager class creates a connection with IpcManager service class.
 */
public class IpcInterfaceManager implements ServiceConnection {

    /**
     * Constant for Message Service interface not found
     */
    private static final String SERVICE_INTERFACE_NOT_FOUND = "Service interface not found";

    /**
     * Instance variable for IpcInterfaceManager.
     */
    private static IpcInterfaceManager sInstance;

    /**
     * Instance variable for  RetryFuelSaverValue.
     */
    private int mRetryFuelSaverValue = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Instance variable for Context.
     */
    private Context mContext;

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIpcServiceCallback = null;

    /**
     * Member variable to store instance of IIpcInterfaceManagerListener.
     */
    private ArrayList<IIpcInterfaceManagerListener> mIpcInterfaceManagerListeners = new ArrayList<>();

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
        .getProprtyValue();
    /**
     * member variable for reqRes from IPC.
     */
    private int mReqResult = VsmServiceConstants.INVALID_INDEX;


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
                        listener.notifyData(kind, value);
                    } else {
                        mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                            "notifyStatus(int, int) null listener");
                    }
                }
            }

            /**
             * @brief Interface to notify data.
             * @param telematicSettingRequest : Telematic data
             */
            @Override
            public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {
                int type = telematicSettingRequest.getRequestType();
                byte[] value = telematicSettingRequest.getTelematicData();
                mLogUtility.info(VehicleServiceLogId.VEHICLE_SRV_IPC_NOTIFYALL_STATUS_GET_TELEMATIC_DATA,
                    Arrays.toString(value));
                for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                    if (listener != null) {
                        listener.notifyData(type, value);
                    } else {
                        mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                            "notifyStatus(int, byte[]) null listener");
                    }
                }
            }

            /**
             * @param kind : Kind Constant
             * @param value : Telematic data.
             * @param requestResult : Request result .
             * @brief Interface to notify data.
             */
            @Override
            public void notifyStatusWithRequestRes(int kind, int value, int requestResult) throws RemoteException {
                for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                    mLogUtility.info(VehicleServiceLogId.VEHICLE_SRV_IPC_NOTIFY_STAT_REQ_RESULT, requestResult);
                mLogUtility.info(VehicleServiceLogId.VEHICLE_SRV_IPC_NOTIFY_STAT_REQ_RESULT_KIND_VAL,
                        new Integer[]{kind, value});
                    if (listener != null) {
                        if (mUtil.isDT25()) {
                            mReqResult = requestResult;
                        }
                        switch (requestResult) {
                            case IpcManagerConstants.IpcRequestResult.SUCCESS:
                            case IpcManagerConstants.IpcRequestResult.FAILURE:
                                listener.notifyData(kind, value);
                                break;
                            case IpcManagerConstants.IpcRequestResult.REJECTION :
                                if (kind == VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                                        && mRetryFuelSaverValue != VsmServiceInterfaceConstants.INVALID_VALUE) {
                                    mLogUtility.info(VehicleServiceLogId
                                            .VEHICLE_SERVICE_FUELSAVER_RETRY_REQUEST,
                                            "notifyStatusWithRequestRes_RetryFuelSaverValue" + mRetryFuelSaverValue);
                                    TraceLog.log(Log.INFO, "notifyStatusWithRequestRes",
                                            "RetryFuelSaverValue = " + mRetryFuelSaverValue);
                                    setStatus(kind, mRetryFuelSaverValue);
                                    mRetryFuelSaverValue = VsmServiceInterfaceConstants.INVALID_VALUE;
                                }
                                listener.notifyData(kind, value);
                                break;
                            case IpcManagerConstants.IpcRequestResult.INVALID:
                                mLogUtility.info(VehicleServiceLogId
                                                .VEHICLE_SERVICE_IPCMANAGER_REQUESTRESULT_INVALID,
                                        "notifyStatusWithRequestRes kind: " + kind + " value: "
                                                + VsmServiceManager.getInstance().getStatus(kind));
                                listener.notifyData(kind, VsmServiceManager
                                        .getInstance().getStatus(kind));
                                break;
                            default:
                                mLogUtility.info(VehicleServiceLogId
                                        .VEHICLE_SRV_IPC_NOTIFY_STAT_REQ_RESULT, requestResult);
                                break;
                        }
                    } else {
                        mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                            "notifyStatus(int, int) null listener");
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
        mIpcInterfaceManagerListeners.add(listener);
        TraceLog.exitLog();
    }

    /**
     * @param context : Context.
     * @brief Method to Bind with Ipc Service through intent.
     */
    public void bindIpcManagerService(Context context) {
        entryLog();
        this.mContext = context;

        if (mIpcServiceCallback == null) {
            Intent ipcServiceIntent = new Intent();
            ipcServiceIntent.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                IpcManagerConstants.ServiceInfo.CLASS_NAME);
            if (mContext.bindService(ipcServiceIntent, this, Context
                .BIND_AUTO_CREATE)) {
                log(Log.INFO, VehicleServiceConstants.TAG, "Service binding successful");
                mLogUtility.info(VehicleServiceLogId.IPCINTERFACE_BINDIPCSRV_SUCCESS,
                    "Service binding successful");
            } else {
                log(Log.INFO, VehicleServiceConstants.TAG, "Service binding failed");
                mLogUtility.info(VehicleServiceLogId.IPCINTERFACE_BINDIPCSRV_FAIL,
                    "Service binding failed");
            }
        }
        exitLog();
    }

    /**
     * @param kind          : Setting Id.
     * @param propertyValue : Setting value.
     * @brief Method to set setting property.
     */
    public void setStatus(int kind, int propertyValue) {
        entryLog();
        try {
            Integer[] kindValue = new Integer[]{kind, propertyValue};
            mLogUtility.info(VehicleServiceLogId.VEHICLE_SERVICE_IPC_SET_STATUS, kindValue);
            TraceLog.log(Log.WARN, "IPCInterfaceMngr-setStatus-IPC(setStatus)", "kind : "
                + kind + " propertyValue : " + propertyValue);
            if (mIpcServiceCallback != null) {
                TraceLog.log(Log.INFO, "IPCInterfaceMngr-mIpcServiceCallback(setStatus)", "kind : "
                    + kind + " propertyValue : " + propertyValue);
                if (mUtil.isDT25()) {
                    if (mReqResult !=  VsmServiceConstants.INVALID_INDEX) {
                        mIpcServiceCallback.setStatus(kind, propertyValue);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ReqRes: " + mReqResult);
                        for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                            if (listener != null) {
                                mLogUtility.info(VehicleServiceLogId
                                                .VEHICLE_SERVICE_IPCMANAGER_REQUESTRESULT_INVALID,
                                        "setStatus kind: " + kind + " value: "
                                                + VsmServiceManager.getInstance().getStatus(kind));
                                listener.notifyData(kind, VsmServiceManager
                                        .getInstance().getStatus(kind));
                            } else {
                                mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_VSMFORMATTER_NULL,
                                        "VS IpcManager setStatus() null listener");
                            }
                        }
                    }
                } else {
                    mIpcServiceCallback.setStatus(kind, propertyValue);
                }

            } else {
                mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                    "setStatus() null listener");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setStatus() Service interface not found", e);
            mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                "setStatus() Service interface not found");
        }
        exitLog();
    }

    /**
     * @brief Method to set setting property.
     * @param kind : Setting Id.
     * @param propertyValue : byte[] Setting value.
     */
    public void setTelematicSettingStatusByteRequest(int kind, int requestType, byte[] propertyValue) {
        entryLog();
        try {
            mLogUtility.info(VehicleServiceLogId.VEHICLE_SERVICE_IPC_SET_STATUS, kind);
            TraceLog.log(Log.INFO, "IPCInterfaceMngr-setStatus-IPC(setTelematicSettingStatusByteRequest)",
                    "kind : " + kind + " propertyValue :: " + Arrays.toString(propertyValue));
            TelematicSettingRequest telematicSettingRequest = new TelematicSettingRequest();
            if (null != mIpcServiceCallback) {
                TraceLog.log(Log.INFO, "IPCInterfaceMngr-mIpcServiceCallback(setTelematicSettingStatusByteRequest)",
                        "kind : " + kind);
                telematicSettingRequest.setRequestType(requestType);
                telematicSettingRequest.setTelematicData(propertyValue);
                mIpcServiceCallback.setTelematicSettingStatusByteRequest(kind, telematicSettingRequest);
            } else {
                mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                        "setTelematicSettingStatusByteRequest() null listener");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setTelematicSettingStatusByteRequest() Service interface not found", e);
            mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                    "setTelematicSettingStatusByteRequest() Service interface not found");
        }
        exitLog();
    }

    /**
     * @param telematicData : telematic data.
     * @brief This interface uses to set status of setting
     */
    public void setTelematicSettingStatusRequest(int type, byte[] telematicData) {
        entryLog();
        // convert byte[] to string
        TraceLog.log(Log.WARN, "Vehicle_Service", "setTelematicSettingStatusRequest type : " + type
            + "telematicData :" + Arrays.toString(telematicData));
        mLogUtility.info(VehicleServiceLogId.VEHICLE_SERVICE_TELEMATIC_SETTING_REQ_TYPE, type);
        mLogUtility.info(VehicleServiceLogId.VEHICLE_SERVICE_TELEMATIC_SETTING_ARRAY_VALUES,
            Arrays.toString(telematicData));
        try {
            if (mIpcServiceCallback != null) {
                if (mUtil.isDT25()) {
                    if (mReqResult !=  VsmServiceConstants.INVALID_INDEX) {
                        TelematicSettingRequest telematicSettingRequestForIpc = new TelematicSettingRequest();
                        telematicSettingRequestForIpc.setRequestType(type);
                        telematicSettingRequestForIpc.setTelematicData(telematicData);
                        mIpcServiceCallback.setTelematicSettingStatusRequest(telematicSettingRequestForIpc);
                        mLogUtility.info(VehicleServiceLogId.VEHICLE_SRV_IPC_TELEMATIC_DATA_SENT,
                                Arrays.toString(telematicData));
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ReqRes: " + mReqResult);
                    }
                } else {
                    TelematicSettingRequest telematicSettingRequestForIpc = new TelematicSettingRequest();
                    telematicSettingRequestForIpc.setRequestType(type);
                    telematicSettingRequestForIpc.setTelematicData(telematicData);
                    mIpcServiceCallback.setTelematicSettingStatusRequest(telematicSettingRequestForIpc);
                    mLogUtility.info(VehicleServiceLogId.VEHICLE_SRV_IPC_TELEMATIC_DATA_SENT,
                            Arrays.toString(telematicData));
                }

            } else {
                mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCCALLBACK_NULL,
                    "setStatusSettingRequest() null listener");
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog("setStatusSettingRequest() Service interface not found", e);
            mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                "setStatusSettingRequest() Service interface not found");
        }
        exitLog();
    }

    /**
     * @param name    : Component name.
     * @param service : Service object.
     * @brief Method invokes when service is connected.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        if (service != null) {
            Iipcmanagerserviceinterface mIpcService = Iipcmanagerserviceinterface.Stub.asInterface(service);

            try {
                mIpcServiceCallback = mIpcService.getBinderForTelematicRequest();
                mIpcServiceCallback.subscribe(mIpcMangerServiceListener);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(SERVICE_INTERFACE_NOT_FOUND, remoteException);
                mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCSRV_CONNECTED_EXCEPTION,
                    SERVICE_INTERFACE_NOT_FOUND);
            }
        }
        exitLog();
    }

    /**
     * @param name : Component Name.
     * @brief Method invokes when service is disconnected.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();
        try {
            if (mIpcServiceCallback != null) {
                mIpcServiceCallback.unsubscribe(mIpcMangerServiceListener);
                mIpcServiceCallback = null;
            }
            if (mContext != null) {
                bindIpcManagerService(mContext);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("onServiceDisconnected() Service interface not found", e);
            mLogUtility.warn(VehicleServiceLogId.IPCINTERFACE_IPCSRV_DISCONNECTED_EXCEPTION,
                SERVICE_INTERFACE_NOT_FOUND);
        }
        exitLog();
    }

    /**
     * @brief Method to identify the current selected country is matched in list.
     * @param countryCode : Current Selected Country code.
     * @return boolean : status of country matched.
     */
    public boolean checkCountryCode(int countryCode) {
        boolean isMatched;
        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.GRENADA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.BURMA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.MEXICO:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.CANADA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.PUERTO_RICO:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.LIBERIA:
                isMatched = true;
                break;
            default:
                isMatched = false;
                break;
        }
        return isMatched;
    }

    /**
     * @brief Method for setting Fuelsaver retry value.
     * @param retryFuelSaverValue : Fuel Saver Value
     */
    public void setRetryFuelSaverValue(int retryFuelSaverValue) {
        this.mRetryFuelSaverValue = retryFuelSaverValue;
    }


}
