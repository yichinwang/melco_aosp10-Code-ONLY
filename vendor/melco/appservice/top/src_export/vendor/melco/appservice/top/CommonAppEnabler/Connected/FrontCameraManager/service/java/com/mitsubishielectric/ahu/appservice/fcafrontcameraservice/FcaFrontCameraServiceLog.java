/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcafrontcameraservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaFrontCameraServiceLog {

    public static final int FUNC_ID = 1149;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_BIND_FAILED = 5;
    public static final int LOG_ID_SAM_DISABLED = 6;
    public static final int LOG_ID_SAM_ENABLED = 7;
    public static final int LOG_ID_ACTIVATE_CAMERA = 8;
    public static final int LOG_ID_REGISTER_CAMERA_CHANGE = 9;
    public static final int LOG_ID_UNREGISTER_CAMERA_CHANGE = 10;
    // NC stands for Normal Camera
    public static final int LOG_ID_NC_SERVICE_CONNECTED = 11;
    public static final int LOG_ID_NC_INTERFACE_NULL = 12;
    public static final int LOG_ID_NC_MANAGER_OBTAINED = 13;
    public static final int LOG_ID_NC_LISTENER_REGISTERED = 14;
    public static final int LOG_ID_NC_LISTENER_NOT_REGISTERED = 15;
    public static final int LOG_ID_NC_MANAGER_NOT_OBTAINED_REM_EXCEPTION = 16;
    public static final int LOG_ID_NC_SERVICE_DISCONNECTED = 17;
    public static final int LOG_ID_NC_MANAGER_IS_NULL = 18;
    public static final int LOG_ID_ACTIVATE_FRONT_CAMERA_SUCCEED = 19;
    public static final int LOG_ID_ACTIVATE_FRONT_CAMERA_FAILED = 20;
    public static final int LOG_ID_ACTIVATE_FRONT_CAMERA_REMOTE_EXCEPTION = 21;
    public static final int LOG_ID_FCA_CALLBACK_REGISTERED = 22;
    public static final int LOG_ID_FCA_CALLBACK_NOT_REGISTERED = 23;
    public static final int LOG_ID_FCA_CALLBACK_UNREGISTERED = 24;
    public static final int LOG_ID_FCA_CALLBACK_NOT_UNREGISTERED = 25;
    public static final int LOG_ID_NC_LISTENER_UNREGISTERED = 26;
    public static final int LOG_ID_NC_LISTENER_NOT_UNREGISTERED = 27;
    public static final int LOG_ID_NOTIFY_CAMERA_FAILED = 28;
    public static final int LOG_ID_NOTIFY_CAMERA_FAILED_REMOTE_EXCEPTION = 29;
    public static final int LOG_ID_NC_REGISTER_LISTENER_REMOTE_EXCEPTION = 30;
    public static final int LOG_ID_NC_UNREGISTER_LISTENER_REMOTE_EXCEPTION = 31;
    public static final int LOG_ID_NC_LISTENER_ALREADY_REGISTERED = 32;
    public static final int LOG_ID_NC_LISTENER_ALREADY_UNREGISTERED = 33;


    static final Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_BIND_FAILED, "Bind failed\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM status receied = false\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM status receied = true\n");
        logMessageFormats.put(LOG_ID_ACTIVATE_CAMERA, "activateCamera\n");
        logMessageFormats.put(LOG_ID_REGISTER_CAMERA_CHANGE, "registerCameraChange\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_CAMERA_CHANGE, "unregisterCameraChange\n");
        logMessageFormats.put(LOG_ID_NC_SERVICE_CONNECTED, "IServiceConnectionCallback::onServiceConnected()\n");
        logMessageFormats.put(LOG_ID_NC_INTERFACE_NULL, "IRvcAppServiceCameraInterface is null\n");
        logMessageFormats.put(LOG_ID_NC_MANAGER_OBTAINED, "IFrontCameraManagerAidl obtained\n");
        logMessageFormats.put(LOG_ID_NC_LISTENER_REGISTERED, "IFrontCameraListenerAidl registered\n");
        logMessageFormats.put(LOG_ID_NC_LISTENER_NOT_REGISTERED, "IFrontCameraListenerAidl not registered\n");
        logMessageFormats.put(LOG_ID_NC_MANAGER_NOT_OBTAINED_REM_EXCEPTION, "IFrontCameraManagerAidl not obtained (RemoteException)\n");
        logMessageFormats.put(LOG_ID_NC_SERVICE_DISCONNECTED, "IServiceConnectionCallback::onServiceDisconnected()\n");
        logMessageFormats.put(LOG_ID_NC_MANAGER_IS_NULL, "IFrontCameraManagerAidl is null\n");
        logMessageFormats.put(LOG_ID_ACTIVATE_FRONT_CAMERA_SUCCEED, "activateFrontCamera(): success\n");
        logMessageFormats.put(LOG_ID_ACTIVATE_FRONT_CAMERA_FAILED, "activateFrontCamera(): failure\n");
        logMessageFormats.put(LOG_ID_ACTIVATE_FRONT_CAMERA_REMOTE_EXCEPTION, "activateFrontCamera(): RemoteException\n");
        logMessageFormats.put(LOG_ID_FCA_CALLBACK_REGISTERED, "IFcaIFrontCameraFailCallback registered\n");
        logMessageFormats.put(LOG_ID_FCA_CALLBACK_NOT_REGISTERED, "IFcaIFrontCameraFailCallback not registered\n");
        logMessageFormats.put(LOG_ID_FCA_CALLBACK_UNREGISTERED, "IFcaIFrontCameraFailCallback unregistered\n");
        logMessageFormats.put(LOG_ID_FCA_CALLBACK_NOT_UNREGISTERED, "IFcaIFrontCameraFailCallback not unregistered\n");
        logMessageFormats.put(LOG_ID_NC_LISTENER_UNREGISTERED, "IFrontCameraListenerAidl unregistered\n");
        logMessageFormats.put(LOG_ID_NC_LISTENER_NOT_UNREGISTERED, "IFrontCameraListenerAidl not unregistered\n");
        logMessageFormats.put(LOG_ID_NOTIFY_CAMERA_FAILED, "notifyFrontCameraFailed(): %d\n");
        logMessageFormats.put(LOG_ID_NOTIFY_CAMERA_FAILED_REMOTE_EXCEPTION, "notifyFrontCameraFailed(): RemoteException\n");
        logMessageFormats.put(LOG_ID_NC_REGISTER_LISTENER_REMOTE_EXCEPTION, "registerCameraListener(): RemoteException\n");
        logMessageFormats.put(LOG_ID_NC_UNREGISTER_LISTENER_REMOTE_EXCEPTION, "unregisterCameraListener(): RemoteException\n");
        logMessageFormats.put(LOG_ID_NC_LISTENER_ALREADY_REGISTERED, "registerCameraListener(): already registered\n");
        logMessageFormats.put(LOG_ID_NC_LISTENER_ALREADY_UNREGISTERED, "unregisterCameraListener(): already unregistered\n");
    }

    public static class MLog {

        public static final void initialize(int functionID,
                                            Map<Integer, String> logMessageFormats) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(functionID, logMessageFormats);
        }

        public static final void i(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID);
        }
        public static final void i(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID, args);
        }

        public static final void w(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(functionID, logID);
        }
        public static final void w(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(functionID, logID, args);
        }

        public static final void e(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(functionID, logID);
        }
        public static final void e(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(functionID, logID, args);
        }

        public static void terminate(int funcId) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(funcId);
        }

    }
}
