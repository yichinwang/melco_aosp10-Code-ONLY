/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeFloat;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

public final class FcaUserDataServiceLog {

    public static final int FUNC_ID = 2000032;

    public static final String DELIMITER_TWO_COLONS = "::";

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_GET_PROJECTION_STATUS = 5;
    public static final int LOG_ID_GET_USB_POWER_LOAD_STATUS = 6;
    public static final int LOG_ID_GET_USB_PORT_USAGE = 7;
    public static final int LOG_ID_GET_CONNECTED_DEVICES = 8;
    public static final int LOG_ID_GET_DEVICE_PHONE_CALL_STATUS = 9;
    public static final int LOG_ID_REGISTER_USER_DATA_CALLBACK = 10;
    public static final int LOG_ID_UNREGISTER_USER_DATA_CALLBACK = 11;

    public static final int LOG_ID_ON_PROJECTION_STATUS_CHANGED = 12;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_DESTROY = 13;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_CREATE = 14;
    public static final int LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_BROADCAST = 15;
    public static final int LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_GET_STACK_INFO = 16;
    public static final int LOG_ID_FOCUSED_STACK_INFO_IS_NULL = 17;

    public static final int LOG_ID_ON_BT_DEVICE_PROFILE_STATUS_CHANGE = 18;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_BT_DEVICE_PROFILE_STATUS_CHANGE_BROADCAST = 19;
    public static final int LOG_ID_DMS_BINDER_IS_NULL = 20;
    public static final int LOG_ID_GET_CONNECTED_DEVICES_DMS_BINDER_IS_NULL = 21;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_GET_CONNECTED_DEVICE_LIST = 22;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_INIT_BT_DEVICES_FEATURE = 23;
    public static final int LOG_ID_DMS_BINDING_IS_FAILED = 24;
    public static final int LOG_ID_CONNECTED_DEVICE = 25;

    public static final int LOG_ID_ON_SAM_STATUS_RECEIVED = 26;
    public static final int LOG_ID_SAM_CURRENT_SAM_STATUS = 27;
    public static final int LOG_ID_SAM_STATUS_REQUEST_SENT = 28;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 29;

    public static final int LOG_ID_ACTIVITY_MANAGER_BINDER_IS_NULL = 30;
    public static final int LOG_ID_NOTIFIED_BT_PROFILE_INVALID = 31;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_DEVICE_MANAGER_ADAPTER_INIT = 32;
    public static final int LOG_ID_DEVICE_MANAGER_SERVICE_BINDER_IS_NULL = 33;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_DEVICE_MANAGER_ADAPTER_TERMINATE = 34;
    public static final int LOG_ID_OBTAINED_ESM_BINDER_IS_NULL = 35;
    public static final int LOG_ID_ESM_BINDING_FAILED = 36;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_USB_DEVICE_USAGE_STATUS_CHANGE_BROADCAST = 37;
    public static final int LOG_ID_ON_USB_DEVICE_USAGE_STATUS_CHANGE = 38;
    public static final int LOG_ID_ON_USB_DEVICE_POWER_LOAD_CHANGE = 39;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_USB_DEVICE_POWER_LOAD_CHANGE_BROADCAST = 40;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_CMS_MANAGER_ADAPTER_INIT = 41;
    public static final int LOG_ID_CMS_MANAGER_SERVICE_BINDER_IS_NULL = 42;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_CMS_MANAGER_ADAPTER_TERMINATE = 43;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_GET_USB_POWER_LOAD_STATUS = 44;
    public static final int LOG_ID_GET_USB_POWER_LOAD_STATUS_FAILED_BINDER_IS_NULL = 45;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_GET_USB_PORT_USAGE_STATUS = 46;
    public static final int LOG_ID_GET_USB_PORT_USAGE_STATUS_FAILED_BINDER_IS_NULL = 47;
    public static final int LOG_ID_USB_DEVICE_POWER_LOAD = 48;
    public static final int LOG_ID_USB_DEVICE_PORT_USAGE = 49;
    public static final int LOG_ID_PHONE_BINDER_IS_NULL = 50;
    public static final int LOG_ID_PHONE_BINDING_FAILED = 51;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_INIT = 52;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_TERMINATE = 53;
    public static final int LOG_ID_GET_PHONE_CALL_STATUS_FAILED_BINDER_IS_NULL = 54;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_GET_PHONE_CALL_STATUS = 55;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_PHONE_CALL_STATUS_BROADCAST = 56;
    public static final int LOG_ID_PHONE_CALL_STATUS_NOTIFIED = 57;
    public static final int LOG_ID_PHONE_CALL_STATUS_RETURNED = 58;
    public static final int LOG_ID_PHONE_CALL_NULL_MAP_NOTIFIED_FROM_SERVICE = 59;
    public static final int LOG_ID_PHONE_CALL_NULL_MAP_RETURNED_FROM_SERVICE = 60;
    public static final int LOG_ID_PHONE_SERVICE_DISCONNECTED = 61;
    public static final int LOG_ID_PHONE_SERVICE_BINDING_DIED = 62;

    public static final int LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME = 63;
    public static final int LOG_ID_INIT_MANAGER = 64;
    public static final int LOG_ID_UNINIT_MANAGER = 65;

    public static final int LOG_ID_FOCUSED_STACK_INFO_TOP_ACTIVITY_IS_NULL = 66;
    public static final int LOG_ID_GET_DEVICE_PHONE_CALL_STATUS_BINDER_NULL = 67;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_PROJECTION_CALL_STATUS_BROADCAST = 68;
    public static final int LOG_ID_GET_CONNECTION_TYPE_BINDER_IS_NULL = 69;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_GET_CONNECTION_TYPE = 70;
    public static final int LOG_ID_RETURN_CONNECTION_TYPE = 71;
    public static final int LOG_ID_REMOTE_EXCEPTION_ON_GET_BD_ADRESS = 72;
    public static final int LOG_ID_THERE_ARE_NO_CONNECTED_DEVICES = 73;
    public static final int LOG_ID_UNKNOWN_PHONE_CALL_STATUS = 74;
    public static final int LOG_ID_PHONE_CALL_STATUS_NOT_YET_RECEIVED = 75;
    public static final int LOG_ID_DMPSL_ON_PHONE_STATUS_CHNAGED = 76;
    public static final int LOG_ID_SKIP_CALL_STATUS_NOTIF = 77;
    public static final int LOG_ID_CALL_STATUSES_MAP = 78;

    private static final int TAG_SIZE_STRING_128 = 128;
    private static final int TAG_SIZE_STRING_256 = 256;
    /** deviceId::BTProfile */
    private static final int TAG_SIZE_BT_STRING =
            TAG_SIZE_STRING_128 + DELIMITER_TWO_COLONS.length() + 8;
    /** usbId::USBPortUsage */
    private static final int TAG_SIZE_USB_USAGE_STRING =
            TAG_SIZE_STRING_128 + DELIMITER_TWO_COLONS.length() + 16;
    /** deviceID::PhoneCallStatus */
    private static final int TAG_SIZE_PHONE_CALL_STS_STRING =
            TAG_SIZE_STRING_128 + DELIMITER_TWO_COLONS.length() + 16;
    /**
     * The longest constant in DeviceMirrorConst.PhoneStatus is PHONE_DISCONNECTED - 18 bytes.
     * Adding some more just in case.
     */
    private static final int TAG_SIZE_DM_PHONE_STATUS_STRING = 24;

    public final static List<LogFormat> logMessageFormats = Arrays.asList(
        new LogFormat(LOG_ID_ON_CREATE, "onCreate()"),
        new LogFormat(LOG_ID_ON_DESTROY, "onDestroy()"),
        new LogFormat(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x",
                Arrays.asList(new DisplayTypeHexInt("flags"))),
        new LogFormat(LOG_ID_ON_BIND, "onBind()"),
        new LogFormat(LOG_ID_GET_PROJECTION_STATUS, "getProjectionStatus(): status = %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_GET_USB_POWER_LOAD_STATUS, "getUSBPowerLoadStatus()"),
        new LogFormat(LOG_ID_GET_USB_PORT_USAGE, "getUSBPortUsage()"),
        new LogFormat(LOG_ID_GET_CONNECTED_DEVICES, "getConnectedDevices()"),
        new LogFormat(LOG_ID_GET_DEVICE_PHONE_CALL_STATUS, "getDevicePhoneCallStatus()"),
        new LogFormat(LOG_ID_REGISTER_USER_DATA_CALLBACK, "registerUserDataCallback()"),
        new LogFormat(LOG_ID_UNREGISTER_USER_DATA_CALLBACK, "unregisterUserDataCallback()"),

        new LogFormat(LOG_ID_ON_PROJECTION_STATUS_CHANGED,
                "onProjectionStatusChange(): isProjectionActive = %d",
                Arrays.asList(new DisplayTypeDecInt("isProjectionActive"))),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_DESTROY,
                "RemoteException has been thrown: onDestroy()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_CREATE,
                "RemoteException has been thrown: onCreate()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_BROADCAST,
                "RemoteException has been thrown: onTaskStackChanged():broadcastEvent()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_GET_STACK_INFO,
                "RemoteException has been thrown: onTaskStackChanged():getFocusedStackInfo()"),
        new LogFormat(LOG_ID_FOCUSED_STACK_INFO_IS_NULL,
                "Focused stack info is null. Operation has been aborted"),
        new LogFormat(LOG_ID_ON_BT_DEVICE_PROFILE_STATUS_CHANGE,
                "onBTDeviceProfileStatusChanged(): isConnected = %d, deviceId::BTProfile = %s",
                Arrays.asList(
                        new DisplayTypeDecInt("isConnected"),
                        new DisplayTypeString(TAG_SIZE_BT_STRING, "deviceId::BTProfile"))),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_BT_DEVICE_PROFILE_STATUS_CHANGE_BROADCAST,
                "RemoteException has been thrown: onBTDeviceProfileStatusChanged()"),
        new LogFormat(LOG_ID_DMS_BINDER_IS_NULL,
                "DMS binder on serviceConnected() call is null"),
        new LogFormat(LOG_ID_GET_CONNECTED_DEVICES_DMS_BINDER_IS_NULL,
                "getConnectedDevices(): DMS binder is null"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_GET_CONNECTED_DEVICE_LIST,
                "RemoteException has been thrown: getConnectedDevices()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_INIT_BT_DEVICES_FEATURE,
                "RemoteException has been thrown: initializeBluetoothDevicesFeature()"),
        new LogFormat(LOG_ID_DMS_BINDING_IS_FAILED,
                "connectToDeviceManagerService(): DMS binding has been failed"),
        new LogFormat(LOG_ID_CONNECTED_DEVICE,
                "getConnectedDevices(): fetched device: deviceId::BTProfile = %s",
                Arrays.asList(
                    new DisplayTypeString(TAG_SIZE_BT_STRING, "deviceId::BTProfile = %s"))),

        new LogFormat(LOG_ID_ON_SAM_STATUS_RECEIVED, "SAM status has been received"),
        new LogFormat(LOG_ID_SAM_CURRENT_SAM_STATUS, "Current SAM status = %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_SAM_STATUS_REQUEST_SENT, "Request to get SAM status has been sent"),
        new LogFormat(LOG_ID_SAM_DISABLED_CHECK_PERMISSION,
                "SAM status is false, enforce calling permission"),

        new LogFormat(LOG_ID_ACTIVITY_MANAGER_BINDER_IS_NULL, "ActivityManager binder is null"),
        new LogFormat(LOG_ID_NOTIFIED_BT_PROFILE_INVALID, "Notified BTProfile value is invalid"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_DEVICE_MANAGER_ADAPTER_INIT,
                "RemoteException has been thrown: DeviceManagerAdapter:initalize()"),
        new LogFormat(LOG_ID_DEVICE_MANAGER_SERVICE_BINDER_IS_NULL,
                "DeviceManagerAdapter:initalize() has failed. Binder is null"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_DEVICE_MANAGER_ADAPTER_TERMINATE,
                "RemoteException has been thrown: DeviceManagerAdapter:terminate()"),
        new LogFormat(LOG_ID_OBTAINED_ESM_BINDER_IS_NULL, "Obtained ESM binder is null"),
        new LogFormat(LOG_ID_ESM_BINDING_FAILED, "Binding to ESM has failed"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_USB_DEVICE_USAGE_STATUS_CHANGE_BROADCAST,
                "RemoteException has been thrown: onUSBPortUsageChange() broadcasting"),
        new LogFormat(LOG_ID_ON_USB_DEVICE_USAGE_STATUS_CHANGE,
                "onUSBPortUsageChange(): usage_status_in = %d, usbId::usage_status_converted = %s",
                Arrays.asList(
                        new DisplayTypeDecInt("usage_status_in"),
                        new DisplayTypeString(TAG_SIZE_USB_USAGE_STRING,
                                "usbId::usage_status_converted"))),
        new LogFormat(LOG_ID_ON_USB_DEVICE_POWER_LOAD_CHANGE,
                "onPowerPlugLoadChange(): power_load = %f, usbId = %s",
                Arrays.asList(
                        new DisplayTypeFloat("power_load"),
                        new DisplayTypeString(TAG_SIZE_STRING_128, "usbId"))),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_USB_DEVICE_POWER_LOAD_CHANGE_BROADCAST,
                "RemoteException has been thrown: onPowerPlugLoadChange() broadcasting"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_CMS_MANAGER_ADAPTER_INIT,
                "RemoteException has been thrown: CmsManagerAdapter:initalize()"),
        new LogFormat(LOG_ID_CMS_MANAGER_SERVICE_BINDER_IS_NULL,
                "CmsManagerAdapter:initalize() has failed. Binder is null"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_CMS_MANAGER_ADAPTER_TERMINATE,
                "RemoteException has been thrown: CmsManagerAdapter:terminate()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_GET_USB_POWER_LOAD_STATUS,
                "RemoteException has been thrown: getUsbPowerLoadStatus()"),
        new LogFormat(LOG_ID_GET_USB_POWER_LOAD_STATUS_FAILED_BINDER_IS_NULL,
                "CmsManagerAdapter:getUSBPowerLoadStatus() has failed. Binder is null"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_GET_USB_PORT_USAGE_STATUS,
                "RemoteException has been thrown: getUSBPortUsage()"),
        new LogFormat(LOG_ID_GET_USB_PORT_USAGE_STATUS_FAILED_BINDER_IS_NULL,
                "CmsManagerAdapter:getUSBPortUsage() has failed. Binder is null"),
        new LogFormat(LOG_ID_USB_DEVICE_POWER_LOAD,
                "getUSBPowerLoadStatus(): fetched usb device (power load): power_load = %f, usbId = %s",
                Arrays.asList(
                        new DisplayTypeFloat("power_load"),
                        new DisplayTypeString(TAG_SIZE_STRING_128, "usbId"))),
        new LogFormat(LOG_ID_USB_DEVICE_PORT_USAGE,
                "getUSBPortUsage(): fetched usb device (usage status): usage_status_in = %d, usbId = %s",
                Arrays.asList(
                        new DisplayTypeDecInt("usage_status_in"),
                        new DisplayTypeString(TAG_SIZE_STRING_128, "usbId"))),
        new LogFormat(LOG_ID_PHONE_BINDER_IS_NULL, "PhoneService binder is null"),
        new LogFormat(LOG_ID_PHONE_BINDING_FAILED, "PhoneService binding failed"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_INIT,
                "RemoteException has been thrown: PhoneManagerAdapter:initialize()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_PHONE_MANAGER_ADAPTER_TERMINATE,
                "RemoteException has been thrown: PhoneManagerAdapter:terminate()"),
        new LogFormat(LOG_ID_GET_PHONE_CALL_STATUS_FAILED_BINDER_IS_NULL,
                "PhoneService binder is null in PhoneManagerAdapter:getDevicePhoneCallStatus()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_GET_PHONE_CALL_STATUS,
                "RemoteException has been thrown: PhoneManagerAdapter:getDevicePhoneCallStatus()"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_PHONE_CALL_STATUS_BROADCAST,
                "RemoteException has been thrown: PhoneManagerAdapter:onPhoneCallStatusChange()"),
        new LogFormat(LOG_ID_PHONE_CALL_STATUS_NOTIFIED,
                "Phone call status notified to 2ndPartyApp: deviceID::status = %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_PHONE_CALL_STS_STRING,
                        "deviceID::status"))),
        new LogFormat(LOG_ID_PHONE_CALL_STATUS_RETURNED,
                "Phone call status returned to 2ndPartyApp: deviceID::status = %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_PHONE_CALL_STS_STRING,
                        "deviceID::status"))),
        new LogFormat(LOG_ID_PHONE_CALL_NULL_MAP_NOTIFIED_FROM_SERVICE,
                "Null map received from PhoneService (by notification)"),
        new LogFormat(LOG_ID_PHONE_CALL_NULL_MAP_RETURNED_FROM_SERVICE,
                "Null map received from PhoneService (by synchronous call)"),
        new LogFormat(LOG_ID_PHONE_SERVICE_DISCONNECTED, "PhoneService disconnected"),
        new LogFormat(LOG_ID_PHONE_SERVICE_BINDING_DIED, "PhoneService binding died"),
        new LogFormat(LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                "updateBinder: unknown class name: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_256, "class name"))),
        new LogFormat(LOG_ID_INIT_MANAGER, "initManager: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_256, "class name"))),
        new LogFormat(LOG_ID_UNINIT_MANAGER, "uninitManager: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_256, "class name"))),
        new LogFormat(LOG_ID_FOCUSED_STACK_INFO_TOP_ACTIVITY_IS_NULL,
                "FocusedStackInfo.topActivity is null. Operation has been aborted"),
        new LogFormat(LOG_ID_GET_DEVICE_PHONE_CALL_STATUS_BINDER_NULL,
                "getDevicePhoneCallStatus of projection: binder is null"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_PROJECTION_CALL_STATUS_BROADCAST,
                "RemoteException has been thrown: ProjectionManagerAdapter:onPhoneCallStatusChange()"),
        new LogFormat(LOG_ID_GET_CONNECTION_TYPE_BINDER_IS_NULL,
                "getTypeOfCurrentConnectedDevice(): DMS binder is null"),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_GET_CONNECTION_TYPE,
                "RemoteException has been thrown: DeviceManagerAdapter:getTypeOfCurrentConnectedDevice()"),
        new LogFormat(LOG_ID_RETURN_CONNECTION_TYPE,
                "getTypeOfCurrentConnectedDevice(): connection type is %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_256, "connection type"))),
        new LogFormat(LOG_ID_REMOTE_EXCEPTION_ON_GET_BD_ADRESS,
                "RemoteException has been thrown: CmsManagerAdapter:getBDAddressOfDeviceMirroring()"),
        new LogFormat(LOG_ID_THERE_ARE_NO_CONNECTED_DEVICES,
                "getDevicePhoneCallStatus(): there are no connected devices"),
        new LogFormat(LOG_ID_UNKNOWN_PHONE_CALL_STATUS,
                "SmartProjectionAdapter: unknown phone call status %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_PHONE_CALL_STATUS_NOT_YET_RECEIVED,
                "the actual status of projection call has not received yet"),
        new LogFormat(LOG_ID_DMPSL_ON_PHONE_STATUS_CHNAGED,
                "SmartProjectionAdapter: onPhoneStatusChanged: callId = %d, status = %s",
                Arrays.asList(
                        new DisplayTypeDecInt("callId"),
                        new DisplayTypeString(TAG_SIZE_DM_PHONE_STATUS_STRING, "status"))),
        new LogFormat(LOG_ID_SKIP_CALL_STATUS_NOTIF,
                "SmartProjectionAdapter: notifyCallStatusAsync: skip notification"),
        new LogFormat(LOG_ID_CALL_STATUSES_MAP,
                "SmartProjectionAdapter: convertedCallStatus: mCallStatuses.entry: %d::%s",
                Arrays.asList(
                        new DisplayTypeDecInt("callId"),
                        new DisplayTypeString(TAG_SIZE_DM_PHONE_STATUS_STRING, "status")))
    );

    public static class MLog {

        public static final void initialize(int functionID,
                                            List<LogFormat> logMessageFormats) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(
                    functionID, logMessageFormats);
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
