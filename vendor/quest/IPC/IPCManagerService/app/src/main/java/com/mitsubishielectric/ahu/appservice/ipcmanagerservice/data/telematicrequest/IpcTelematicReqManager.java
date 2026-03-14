/**
 * @file      IpcTelematicReqManager.java
 * @brief     IpcTelematicReqManager contains functionality to communicate
 *            between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;

import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyValueConstant;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


/**
 * @brief This class format Telematic Request to V-CPU.
 */
public class IpcTelematicReqManager implements IIpcManager, IIpcFormatDataChangeNotify {

    /**
     * Instance of IpcTelematicReqManager
     */
    private static IpcTelematicReqManager sIpcManager;

    /**
     * sLockObj is an instance of Object.
     */
    private static Object sLockObj = new Object();

    /**
     * Variable contains reference of LogUtility.
     */
    private static LogUtility sLoggerInstance;

    /**
     * Member variable to Listener data.
     */
    private static HashMap<Integer, String> sListenerData;

    /**
     * Member variable to hold change request package name.
     */
    private static String sReqPackageName = null;

    /**
     * Member variable to hold the instance of IpcManagerFormatter.
     */
    private IpcManagerFormatter mIpcManagerFormatter;

    /**
     * mCallbacks is an instance of RemoteCallbackList
     */
    private final RemoteCallbackList<IipcMangerServiceListener> mCallbacks =
            new RemoteCallbackList<>();


    /**
     * mCallbackHashMap is an instance of RemoteCallbackList
     */
    private final HashMap<Integer, RemoteCallbackList> mCallbackHashMap = new HashMap<>();

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private Map<Integer, Integer> mPropertyValueMap;


    /**
     * Instance of IPCNotificationHandler.
     */
    private IpcNotificationHandler mHandler = new IpcNotificationHandler();

    /**
     * Instance of IPCNotificationHandlerAll.
     */
    private IpcNotificationHandlerAll mHandlerAll = new IpcNotificationHandlerAll();

    /**
     * Member variable to hold Context.
     */
    private Context mContext;


    /**
     * instance of Util
     */
    private Util mUtil = Util.getInstance();

    /**
     * store the value of last request result
     */
    private int mLastReqResult = -1;

    /**
     * Default constructor
     */
    private IpcTelematicReqManager() {
        entryLog();
        sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        PropertyValueConstant propertyValueConstant = PropertyValueConstant.getInstance();
        mPropertyValueMap = propertyValueConstant.getPropertyValue();
        mIpcManagerFormatter = new IpcManagerFormatter(propertyValueConstant);
        mIpcManagerFormatter.subscribeIpcFormatterListener(IpcTelematicReqManager.this);
        sListenerData = new HashMap<>();
        exitLog();
    }

    /**
     * @brief Get instance of IpcTelematicReqManager
     * @return instance of IpcTelematicReqManager
     */
    public static IpcTelematicReqManager getInstance() {
        if (sIpcManager == null) {
            sIpcManager = new IpcTelematicReqManager();
        }
        return sIpcManager;
    }


    @Override
    public void setContext(Context context) {
        entryLog();
        if (context != null) {
            mIpcManagerFormatter.setContext(context);
            mContext = context;
        } else {
            sLoggerInstance.debug(IpcServiceManagerConstants.IPC_MANAGER_NULL_CONTEXT);
        }
        exitLog();
    }

    @Override
    public void setStatus(int kind, int propertyValue) {
        entryLog();
        sReqPackageName = mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_CHANGE_REQ_PACK_NAME,
                "Package : " + sReqPackageName + " kind :" + kind + " value : " + propertyValue);
        Integer[] kindValue = new Integer[]{kind, propertyValue};
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_SAME_AS_STORED_VALUE, kindValue);

        if (!mUtil.getIsIgnStatusOff()
                && !mUtil.getIsSendRequestAfterIgnOn()
                && !mUtil.getIsSendRequest2AfterIgnOn()
                && !mUtil.getIsSendRequest3AfterIgnOn()
                && !mUtil.getIsSendRequest4AfterIgnOn()
                && !mUtil.getIsCanFailed()) {
            if ((!mUtil.isSendOnlySignal(kind)) && (propertyValue == getStatus(kind))
                    && (kind != IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)
                    && (kind != IpcManagerConstants.Kind.NAVIGATION_REPETITION)) {
                if (kind == IpcManagerConstants.Kind.LANGUAGE) {
                    int value = mUtil.getLanguageConstantValue(propertyValue);
                    notifyStatus(kind, value, IpcManagerConstants.IpcRequestResult.SUCCESS);
                } else {
                    notifyStatus(kind, propertyValue, IpcManagerConstants.IpcRequestResult.SUCCESS);
                }
            } else if ((kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION)
                    && (getStatus(kind) != IpcManagerConstants.INVALID_VALUE)
                    && (propertyValue == mUtil.getNavRepetitionResponseValue(getStatus(kind)))) {
                notifyStatus(kind, mUtil.getNavRepetitionResponseValue(propertyValue),
                        IpcManagerConstants.IpcRequestResult.SUCCESS);
            } else {
                mIpcManagerFormatter.setStatus(kind, propertyValue);
            }
        } else {
            notifyStatus(kind, propertyValue,
                    IpcManagerConstants.IpcRequestResult.INVALID);
            sLoggerInstance.info(IpcServiceManagerConstants
                            .IPC_FORMATTER_SEND_REQUEST_AFTER_IGN_OFF,
                    "IGN_OFF - Not Processing data in setStatus, "
                            + mUtil.getIsSendRequestAfterIgnOn()
                            + mUtil.getIsSendRequest2AfterIgnOn()
                            + mUtil.getIsSendRequest3AfterIgnOn()
                            + mUtil.getIsSendRequest4AfterIgnOn()
                            + mUtil.getIsIgnStatusOff());
        }
        exitLog();
    }

    @Override
    public int getStatus(int kind) {
        entryLog();
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_GET_STATUS_KIND,
                kind);
        int value = IpcManagerConstants.INVALID_VALUE;

        if (mPropertyValueMap != null && mPropertyValueMap.containsKey(kind)) {
            value = mPropertyValueMap.get(kind);
        } else {
            sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_GET_STATUS_INVALID_SETTINGS_ID);
        }
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_GET_STATUS_KIND_AND_VALUE,
                new Integer[]{kind, value});
        exitLog();
        return value;
    }

    @Override
    public void subscribeServiceListener(IipcMangerServiceListener ipcMangerServiceListener) {
        entryLog();
        if (ipcMangerServiceListener != null) {
            int callerPid = Binder.getCallingPid();
            String classname = mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
            int hashCode = ipcMangerServiceListener.hashCode();
            sListenerData.put(hashCode, classname);
            sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_ALL_KIND_SUB_API_DETAILS,
                    " callerPid : " + callerPid + " class name : "
                            + classname + " Hashcode  : " + hashCode);
            mCallbacks.register(ipcMangerServiceListener, Binder.getCallingPid());
            notifyInitialIpcData();
        } else {
            sLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_SUBSCRIBE_IPC_SERVICE_LISTENER_NULL);
        }
        exitLog();
    }

    @Override
    public void unsubscribeServiceListener(IipcMangerServiceListener ipcMangerServiceListener) {
        entryLog();
        if (ipcMangerServiceListener != null) {
            int callerPid = Binder.getCallingPid();
            String classname = mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
            int hashCode = ipcMangerServiceListener.hashCode();
            sListenerData.put(hashCode, classname);
            sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_SINGLE_KIND_SUB_API_DETAILS,
                    " callerPid : " + callerPid + " class name : "
                            + classname + " Hashcode  : " + hashCode);
            mCallbacks.unregister(ipcMangerServiceListener);
        } else {
            sLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_UNSUBSCRIBE_IPC_SERVICE_LISTENER_NULL);
        }
        exitLog();
    }

    @Override
    public void subscribeIpcServiceListener(int propertyKind, IipcMangerServiceListener ipcMangerServiceListener) {
        entryLog();
        int kindValue;
        if (propertyKind > IpcManagerConstants.DEFAULT_SETTING_VALUE) {
            int hashMapKey = propertyKind;
            if (mCallbackHashMap.containsKey(hashMapKey)) {
                int callerPid = Binder.getCallingPid();
                String classname = mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
                int hashCode = ipcMangerServiceListener.hashCode();
                sListenerData.put(hashCode, classname);
                sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_SINGLE_KIND_SUB_API_DETAILS,
                        " callerPid : " + callerPid + " class name : "
                                + classname + " Hashcode  : " + hashCode + " Kind " + propertyKind);
                RemoteCallbackList remoteCallbackList = mCallbackHashMap.get(hashMapKey);
                remoteCallbackList.register(ipcMangerServiceListener, callerPid);
                mCallbackHashMap.put(hashMapKey, remoteCallbackList);

            } else {
                int callerPid = Binder.getCallingPid();
                String classname = mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
                int hashCode = ipcMangerServiceListener.hashCode();
                sListenerData.put(hashCode, classname);
                sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_SINGLE_KIND_SUB_API_DETAILS,
                        " callerPid : " + callerPid + " class name : "
                                + classname + " Hashcode  : " + hashCode + " Kind " + propertyKind);
                RemoteCallbackList<IipcMangerServiceListener> remoteCallbackList = new
                        RemoteCallbackList<>();
                remoteCallbackList.register(ipcMangerServiceListener, callerPid);
                mCallbackHashMap.put(hashMapKey, remoteCallbackList);

            }
            kindValue = getStatus(propertyKind);
            notifyStatus(propertyKind, kindValue, IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
        } else {
            sLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_INVALID_PROPERTY_SUBSCRIPTION);
        }
        exitLog();
    }

    @Override
    public void unsubscribeIpcServiceListener(int propertyKind, IipcMangerServiceListener ipcMangerServiceListener) {
        entryLog();
        if (propertyKind > IpcManagerConstants.DEFAULT_SETTING_VALUE) {

            int hashMapKey = propertyKind;

            if (mCallbackHashMap.containsKey(hashMapKey)) {
                int callerPid = Binder.getCallingPid();
                String classname = mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
                int hashCode = ipcMangerServiceListener.hashCode();
                sListenerData.put(hashCode, classname);

                sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_SINGLE_KIND_SUB_API_DETAILS,
                        " callerPid : " + callerPid + " class name : "
                                + classname + " Hashcode  : " + hashCode + " Kind " + propertyKind);
                RemoteCallbackList remoteCallbackList = mCallbackHashMap.get(hashMapKey);
                remoteCallbackList.unregister(ipcMangerServiceListener);

                int listenerNumber;
                synchronized (sLockObj) {
                    listenerNumber = remoteCallbackList.beginBroadcast();
                    remoteCallbackList.finishBroadcast();
                }

                if (listenerNumber != 0) {
                    mCallbackHashMap.put(hashMapKey, remoteCallbackList);
                } else {
                    mCallbackHashMap.remove(hashMapKey);
                }

            } else {
                sLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_VALUE_NOT_FOUND_IN_MAP);
            }
        } else {
            sLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_INVALID_PROPERTY_UNSUBSCRIPTION);
        }
        exitLog();
    }

    @Override
    public void setTelematicSettingStatusRequest(TelematicSettingRequest telematicsSettingRequest) {
        entryLog();
        sReqPackageName = mContext.getPackageManager().getNameForUid(Binder.getCallingUid());
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_CHANGE_REQ_PACK_NAME,
                "Package : " + sReqPackageName + " Request type :" + telematicsSettingRequest.getRequestType()
                        + " byte array value : " + Arrays.toString(telematicsSettingRequest.getTelematicData()));
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_LIST_DATA_VEHICLE_MODEL_NAME,
                mUtil.getVehicleModelName());
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_LIST_DATA_REQ_TYPE,
                telematicsSettingRequest.getRequestType());
        if (!mUtil.getIsIgnStatusOff()
                && !mUtil.getIsSendRequestAfterIgnOn()
                && !mUtil.getIsSendRequest2AfterIgnOn()
                && !mUtil.getIsSendRequest3AfterIgnOn()
                && !mUtil.getIsSendRequest4AfterIgnOn()
                && !mUtil.getIsCanFailed()) {
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicsSettingRequest);
        } else {
            sLoggerInstance.info(IpcServiceManagerConstants.IPC_RECEIVED_TEL_DATA_AFTER_IGN_OFF,
                    Arrays.toString(telematicsSettingRequest.getTelematicData()));
            sLoggerInstance.info(IpcServiceManagerConstants
                            .IPC_FORMATTER_SEND_REQUEST_AFTER_IGN_OFF,
                    "IGN_OFF - Not Processing data in setTelematicSettingStatusRequest"
                            + mUtil.getIsSendRequestAfterIgnOn() + " ,"
                            + mUtil.getIsSendRequest2AfterIgnOn() + " ,"
                            + mUtil.getIsSendRequest3AfterIgnOn() + " ,"
                            + mUtil.getIsSendRequest4AfterIgnOn() + " ,"
                            + mUtil.getIsIgnStatusOff() + " ,"
                            + mUtil.getIsCanFailed());
        }
        exitLog();
    }

    @Override
    public void setTelematicSettingStatusByteRequest(int signalType, TelematicSettingRequest telematicsSettingRequest) {
        entryLog();
        sLoggerInstance.info(IpcServiceManagerConstants.IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_REQ_TYPE,
                signalType);
        mIpcManagerFormatter.setTelematicSettingStatusByteRequest(signalType, telematicsSettingRequest);
        sLoggerInstance.info(IpcServiceManagerConstants
                        .IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_VEHICLE_MODEL_NAME,
                "IGN_OFF - Not Processing data in setTelematicSettingStatusByteRequest"
                        + mUtil.getIsSendRequestAfterIgnOn() + " ,"
                        + mUtil.getIsSendRequest2AfterIgnOn() + " ,"
                        + mUtil.getIsSendRequest3AfterIgnOn() + " ,"
                        + mUtil.getIsSendRequest4AfterIgnOn() + " ,"
                        + mUtil.getIsCanFailed());
        exitLog();
    }

    public void setLastReqResult(int reqResult) {
        this.mLastReqResult = reqResult;
    }


    @Override
    public void notifyStatus(int kind, int value, int requestResult) {
        entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("kind", kind);
        bundle.putInt("value", value);
        bundle.putInt("requestResult", requestResult);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            sLoggerInstance.warn(IpcServiceManagerConstants.IPC_TEL_REQ_MAN_NOTIFY_STATUS_HANDLE_NULL);
        }


        RemoteCallbackList<IipcMangerServiceListener> remoteCallbackList = mCallbackHashMap.get(kind);

        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                sLoggerInstance.debug(IpcServiceManagerConstants.IPC_TEL_REQ_MAN_NOTIFY_STATUS_REMOTE_CALLBACK_COUNT,
                        callbackNum);
                for (int iCount = 0; iCount < callbackNum; iCount++) {
                    try {
                        if (remoteCallbackList.getBroadcastItem(iCount) != null) {
                            if (mUtil.isGen2Model()) {
                                remoteCallbackList.getBroadcastItem(iCount).notifyStatus(kind, value);
                            } else if (mUtil.isVehiclePromaster() || mUtil.isVehicleDt25()) {
                                if (requestResult == IpcManagerConstants.IpcRequestResult.REJECTION) {
                                    if (sReqPackageName != null) {
                                        if (sListenerData.get(remoteCallbackList.getBroadcastItem(iCount).hashCode())
                                                .equals(sReqPackageName)) {
                                            remoteCallbackList.getBroadcastItem(iCount)
                                                    .notifyStatusWithRequestRes(kind, value, requestResult);
                                            sLoggerInstance.debug(IpcServiceManagerConstants
                                                            .IPC_TEL_REQ_MAN_NOTIFY_STATUS_REJECTION_CASE_DETAILS,
                                                    "package :" + sReqPackageName
                                                            + " kind : " + kind + " value :" + value);
                                        }
                                    } else {
                                        sLoggerInstance.debug(
                                                IpcServiceManagerConstants.IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NULL);
                                    }
                                } else {
                                    remoteCallbackList.getBroadcastItem(iCount)
                                            .notifyStatusWithRequestRes(kind, value, requestResult);
                                }
                            } else {
                                sLoggerInstance.debug(
                                        IpcServiceManagerConstants.IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NOT_SUPPORTED);
                            }
                        }
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog("notifyStatus() exception occured!", remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        exitLog();
    }

    @Override
    public void notifyAllStatus(int type, byte[] data, int requestResult) {
        entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("type", type);
        bundle.putByteArray("data", data);
        bundle.putInt("requestResult", requestResult);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandlerAll != null) {
            mHandlerAll.setCallbackListener(mCallbacks);
            mHandlerAll.sendMessage(msg);
        } else {
            sLoggerInstance.warn(IpcServiceManagerConstants.IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS_HANDLE_NULL);
        }
        exitLog();
    }


    /**
     * @brief Handler class for IPC Notification
     */
    private static class IpcNotificationHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<IipcMangerServiceListener>> mCallback;


        /**
         * @brief Method to set callback reference of list of IVsmServiceListener.
         * @param callback : IVsmServiceListener callback list.
         */
        public void setCallbackListener(RemoteCallbackList<IipcMangerServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @breif This method executes handler specified task
         * @param msg : Inastance of message bundle.
         */
        @Override
        public void handleMessage(Message msg) {
            RemoteCallbackList<IipcMangerServiceListener> callback = mCallback.get();

            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            int value = bundle.getInt("value");
            int requestResult = bundle.getInt("requestResult");

            sLoggerInstance.debug(IpcServiceManagerConstants.IPC_TEL_REQ_MAN_NOTIFY_STATUS,
                    "HandleMsg " + Arrays.toString(new Integer[]{kind, value, requestResult}));

            Util mUtil = Util.getInstance();
            if (callback != null) {
                int callbackNum = callback.beginBroadcast();
                for (int index = 0; index < callbackNum; index++) {
                    try {
                        if (callback.getBroadcastItem(index) != null) {
                            if (mUtil.isGen2Model()) {
                                callback.getBroadcastItem(index).notifyStatus(kind, value);
                            } else if (mUtil.isVehiclePromaster() || mUtil.isVehicleDt25()) {
                                if (requestResult == IpcManagerConstants.IpcRequestResult.REJECTION) {
                                    if (sReqPackageName != null) {
                                        if (sListenerData.get(callback.getBroadcastItem(index).hashCode())
                                                .equals(sReqPackageName)) {
                                            callback.getBroadcastItem(index).notifyStatusWithRequestRes(kind,
                                                    value, requestResult);
                                            sLoggerInstance.debug(IpcServiceManagerConstants
                                                            .IPC_TEL_REQ_MAN_NOTIFY_STATUS_REJECTION_CASE_DETAILS,
                                                    "package :" + sReqPackageName
                                                            + " kind : " + kind + " value :" + value);
                                        }
                                    } else {
                                        sLoggerInstance.debug(
                                                IpcServiceManagerConstants.IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NULL);
                                    }
                                } else {
                                    callback.getBroadcastItem(index).notifyStatusWithRequestRes(
                                            kind, value, requestResult);
                                }
                            } else {
                                sLoggerInstance.debug(
                                        IpcServiceManagerConstants.IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NOT_SUPPORTED);
                            }
                        }
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog("notifyAllStatus() exception occured!",
                                remoteException);
                        sLoggerInstance.debug(IpcServiceManagerConstants
                                .IPC_NOTIFY_STATUS_RM_EXCEPTION, remoteException.getMessage());
                    } catch (NullPointerException exception) {
                        sLoggerInstance.debug(IpcServiceManagerConstants
                                .IPC_NOTIFY_STATUS_NULL_EXCEPTION);
                    }
                }
                callback.finishBroadcast();
            }

        }

    }

    /**
     * @brief Handler class for IPC Notification
     */
    private static class IpcNotificationHandlerAll extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<IipcMangerServiceListener>> mCallback;


        /**
         * @brief Method to set callback reference of list of IVsmServiceListener.
         * @param callback : IVsmServiceListener callback list.
         */
        public void setCallbackListener(RemoteCallbackList<IipcMangerServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @breif This method executes handler specified task
         * @param msg : Inastance of message bundle.
         */
        @Override
        public void handleMessage(Message msg) {
            final RemoteCallbackList<IipcMangerServiceListener> callback = mCallback.get();

            Bundle bundle = msg.getData();
            int type = bundle.getInt("type");
            byte [] data = bundle.getByteArray("data");
            int requestResult = bundle.getInt("requestResult");

            sLoggerInstance.debug(IpcServiceManagerConstants.IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS,
                    "HandleMsg" + type + ", "
                            + requestResult + ", byte array length: " + data.length);
            sLoggerInstance.debug(IpcServiceManagerConstants.IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS,
                    "byte data: " + Arrays.toString(data));

            TelematicSettingRequest telematicSettingRequest = new TelematicSettingRequest();
            telematicSettingRequest.setRequestType(type);
            telematicSettingRequest.setTelematicData(data);
            telematicSettingRequest.setRequestResult(requestResult);

            if (callback != null) {
                int callbackNum = callback.beginBroadcast();
                for (int index = 0; index < callbackNum; index++) {
                    try {
                        if (callback.getBroadcastItem(index) != null) {
                            if (requestResult == IpcManagerConstants.IpcRequestResult.REJECTION) {
                                if (sReqPackageName != null) {
                                    if (sListenerData.get(callback.getBroadcastItem(index).hashCode())
                                            .equals(sReqPackageName)) {
                                        callback.getBroadcastItem(index).notifyAllStatus(telematicSettingRequest);
                                        sLoggerInstance.debug(IpcServiceManagerConstants
                                                        .IPC_TEL_REQ_MAN_NOTIFY_STATUS_REJECTION_CASE_DETAILS,
                                                "package :" + sReqPackageName + " data : "
                                                        + Arrays.toString(data) + " type :" + type);
                                    }
                                } else {
                                    sLoggerInstance.debug(
                                            IpcServiceManagerConstants.IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NULL);
                                }
                            } else {
                                callback.getBroadcastItem(index).notifyAllStatus(telematicSettingRequest);
                            }
                        }
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog("notifyAllStatus() exception occured!",
                                remoteException);
                        sLoggerInstance.debug(IpcServiceManagerConstants
                                .IPC_NOTIFY_ALL_STATUS_RM_EXCEPTION, remoteException.getMessage());
                    } catch (NullPointerException exception) {
                        sLoggerInstance.debug(IpcServiceManagerConstants
                                .IPC_NOTIFY_ALL_STATUS_NULL_EXCEPTION);
                    }
                }
                callback.finishBroadcast();
            }

        }

    }

    private void notifyInitialIpcData() {
        entryLog();
        Util util = Util.getInstance();
        switch (util.getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.BEV:
            case IpcServiceManagerConstants.VehicleModel.DUCATO:
            case IpcServiceManagerConstants.VehicleModel.TIPO:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_363:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_376:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                        Util.getInstance().getIpcVehicleSetupData(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
                        Util.getInstance().getIpcVehicleSetup2Data(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                break;
            case IpcServiceManagerConstants.VehicleModel.MX:
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                        Util.getInstance().getIpcVehicleSetupData(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
                        Util.getInstance().getIpcVehicleSetup2Data(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
                        Util.getInstance().getIpcVehicleSetup3Data(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS,
                        Util.getInstance().getIpcVehicleSetup4Data(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                break;
            case IpcServiceManagerConstants.VehicleModel.TORO_MCA:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE:
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                        Util.getInstance().getIpcVehicleSetupData(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                break;
            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                        Util.getInstance().getIpcVehicleSetupWlData(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                break;
            case IpcServiceManagerConstants.VehicleModel.PROMASTER:
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                        Util.getInstance().getIpcVehicleSetupData(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
                        Util.getInstance().getIpcVehicleSetup2Data(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
                        Util.getInstance().getIpcVehicleSetup3Data(),
                        IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE);
                break;
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                notifyStatus(IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE,
                        mLastReqResult);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                        Util.getInstance().getIpcVehicleSetupDT25Data(),
                        IpcManagerConstants.IpcRequestResult.INVALID);
                notifyAllStatus(IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
                        Util.getInstance().getIpcVehicleSetup2DT25Data(),
                        IpcManagerConstants.IpcRequestResult.INVALID);
                break;
            default:
                break;
        }
        exitLog();
    }



}
