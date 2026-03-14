/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashMap;
import java.util.Map;

public class PppConSrvLog {

    public static final int PPP_CON_SRV_FUNCTION_ID = 10002;

    public static final int PPP_INCORRECT_ID_FOR_TESTING = 99;

    public static final int PPP_ON_CREATE = 100;
    public static final int PPP_ON_START_COMMAND = 101;
    public static final int PPP_ON_DESTROY = 102;
    public static final int PPP_ON_DESTROY_EXCEPTION = 103;
    public static final int PPP_SETUP_ESM_CONNECTION = 104;
    public static final int PPP_ON_SERVICE_CONNECTED = 105;
    public static final int PPP_ON_SERVICE_DISCONNECTED = 106;
    public static final int PPP_ESM_BIND_FAILED_EXCEPTION = 107;
    public static final int PPP_SUBSCRIBE_TO_VPS = 108;
    public static final int PPP_SUBSCRIBE_TO_VPS_EXCEPTION = 109;
    public static final int PPP_REGISTER_PLUGIN = 110;

    public static final int PPP_TEST_CMS_CONNECTION_ERROR = 192;
    public static final int PPP_TEST_CMS_CONNECTION_GET_VERSION = 193;
    public static final int PPP_TEST_CMS_CONNECTION = 194;
    public static final int PPP_TEST_ENS_CONNECTION_ERROR = 195;
    public static final int PPP_TEST_ENS_CONNECTION_ALL_NETWORK_DEVICE_INFORMATION = 196;
    public static final int PPP_TEST_ENS_CONNECTION_NETWORK_INTERFACES = 197;
    public static final int PPP_TEST_ENS_CONNECTION = 198;
    public static final int PPP_TEST_PRINT = 199;

    public static final int VPS_LISTENER_ON_APP_START = 200;
    public static final int VPS_LISTENER_ON_APP_RESTART = 201;
    public static final int VPS_LISTENER_ON_APP_RESUME = 202;
    public static final int VPS_LISTENER_ON_APP_STOP = 203;
    public static final int VPS_LISTENER_START_COMPLETE_SUCCESS = 204;
    public static final int VPS_LISTENER_START_COMPLETE_EXCEPTION = 205;
    public static final int VPS_LISTENER_RESTART_COMPLETE_SUCCESS = 206;
    public static final int VPS_LISTENER_RESTART_COMPLETE_EXCEPTION = 207;
    public static final int VPS_LISTENER_RESUME_COMPLETE_SUCCESS = 208;
    public static final int VPS_LISTENER_RESUME_COMPLETE_EXCEPTION = 209;
    public static final int VPS_LISTENER_STOP_COMPLETE_SUCCESS = 210;
    public static final int VPS_LISTENER_STOP_COMPLETE_EXCEPTION = 211;

    public static final int PPP_PLUGIN_REGISTER_LISTENERS = 300;
    public static final int PPP_PLUGIN_GET_PLUGIN_CONFIG = 301;
    public static final int PPP_PLUGIN_GET_ENTITY_CONTROLLER = 302;
    public static final int PPP_PLUGIN_GET_REGISTER_CAPABILITY_RESOLVER = 303;
    public static final int PPP_PLUGIN_REGISTER_LISTENERS_NO_STARTUP_LINKS_DETECTED = 304;

    public static final int PPP_ENTITY_CONTROLLER_ON_CREATE = 400;
    public static final int PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE = 401;
    public static final int PPP_ENTITY_CONTROLLER_REQUEST_SET_EXTRA_DATA = 402;
    public static final int PPP_ENTITY_CONTROLLER_REQUEST_SET_FLAG = 403;
    public static final int PPP_ENTITY_CONTROLLER_REQUEST_REMOVE = 404;
    public static final int PPP_ENTITY_CONTROLLER_EXTRA_DATA_KEY_NULL = 405;
    public static final int PPP_ENTITY_CONTROLLER_EXTRA_DATA_RESULT = 406;
    public static final int PPP_ENTITY_CONTROLLER_CHANGE_MODEM_FLAG = 407;
    public static final int PPP_ENTITY_CONTROLLER_GET_MODEM_FLAG = 408;
    public static final int PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_TIMEOUT = 409;
    public static final int PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_EXCEPTION = 410;

    public static final int PPP_ACTION_WRAPPER_DO_ACTION = 450;

    public static final int USB_SERIAL_RESOLVER_ON_REGISTER = 500;
    public static final int USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE = 501;
    public static final int USB_SERIAL_RESOLVER_REQUEST_CANCEL_CAPABILITY_STATE = 502;
    public static final int USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE = 503;
    public static final int USB_SERIAL_RESOLVER_SET_CHAIN_HOLDER = 504;
    public static final int USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_DEVICE_MATCH = 505;
    public static final int USB_SERIAL_RESOLVER_GET_LINK_VID_PID = 506;
    public static final int USB_SERIAL_RESOLVER_MATCH_DEVICE = 507;
    public static final int USB_SERIAL_RESOLVER_MATCH_DEVICE_NOT_FOUND = 508;
    public static final int USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_NO_MATCH = 509;
    public static final int USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_FAILED = 510;
    public static final int USB_SERIAL_RESOLVER_CAPABILITY_ALREADY_ACTIVE = 511;
    public static final int USB_SERIAL_RESOLVER_GET_LINK_BY_NAME = 512;
    public static final int USB_SERIAL_RESOLVER_GET_LINK_BY_NAME_EXCEPTION = 513;
    public static final int USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA = 514;
    public static final int USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_CALLBACK = 515;
    public static final int USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_TIMEOUT = 516;
    public static final int USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_PARAMETER_IS_NULL = 517;
    public static final int USB_SERIAL_RESOLVER_CAPABILITY_ACTIVATED = 518;
    public static final int USB_SERIAL_RESOLVER_UPDATE_EXTRA_UNSUPPORTED_CAPABILITY = 519;
    public static final int USR_REQ_CAP_STATE_UNSUPPORTED_STATE = 520;
    public static final int USR_GET_LINK_BY_NET_TYPE = 521;
    public static final int USR_GET_LINK_BY_NET_TYPE_SUCCESS = 522;
    public static final int USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATHNODE = 523;
    public static final int USR_GET_LINK_BY_NET_TYPE_PATHNODE_LIST_EMPTY = 524;
    public static final int USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATH = 525;
    public static final int USR_GET_LINK_BY_NET_TYPE_PATH_LIST_EMPTY = 526;
    public static final int USB_SERIAL_RESOLVER_MATCH_DEVICE_NAME_IS_NULL = 527;
    public static final int USR_TRY_REG_POSTPONED_NET = 528;
    public static final int USR_TRY_REG_POSTPONED_NET_SUCCESS = 529;
    public static final int USR_TRY_REG_POSTPONED_NET_REG_ERROR = 530;
    public static final int USR_TRY_REG_POSTPONED_NET_NO_CHAINS_FOUND = 531;
    public static final int USR_TRY_REG_POSTPONED_NET_NAME_IS_NULL = 532;
    public static final int USR_ACTIVATE_CAPABILITY = 533;
    public static final int USR_ACTIVATE_CAPABILITY_NET_REG_FAILED = 534;
    public static final int USR_DEACTIVATE_CAPABILITY = 535;
    public static final int USR_DEACTIVATE_CAPABILITY_REMOVE_ENTITY = 536;
    public static final int USR_DEACTIVATE_CAPABILITY_REMOVE_ENTITY_FINISHED = 537;
    public static final int USR_DEACTIVATE_CAPABILITY_CLEAR_EXTRA_DATA = 538;
    public static final int USR_DEACTIVATE_CAPABILITY_ENTITY_NOT_FOUND = 539;
    public static final int USR_RESOLVE_TTY_PATH_IF_NOT_FOUND = 540;
    public static final int USR_RESOLVE_TTY_PATH_ENTITY_NOT_FOUND = 541;
    public static final int USR_RESOLVE_TTY_PATH_WRONG_IF_NUM = 542;
    public static final int USR_UPDATE_TTY_DEV_PATH = 543;
    public static final int USR_UPDATE_TTY_CONTROL_PATH = 544;

    public static final int TCU_LUF_CAPABILITY_LISTENER_REQ_ACTIVATE = 600;
    public static final int TCU_LUF_CAPABILITY_LISTENER_REQ_STATE_ON_FINISH = 601;

    public static final int PPP_LINK_LISTENER_EVENT = 650;

    public static final int PPP_CONF_HELPER_GET_FS_PATH = 700;
    public static final int PPP_CONF_HELPER_USING_RESOURCES = 701;
    public static final int PPP_CONF_HELPER_READ_CONFIG_EXCEPTION = 702;

    static final Map<Integer, String> MESSAGES = new HashMap<>();

    static {
        // PppConnection Service
        MESSAGES.put(PPP_ON_CREATE, "PCS. onCreate.");
        MESSAGES.put(PPP_ON_START_COMMAND, "PCS. onStartCommand.");
        MESSAGES.put(PPP_ON_DESTROY, "PCS. onDestroy.");
        MESSAGES.put(PPP_ON_DESTROY_EXCEPTION, "PCS. onDestroy. " + "Remote exception: %s");
        MESSAGES.put(PPP_SETUP_ESM_CONNECTION, "PCS. setupEsmConnection.");
        MESSAGES.put(PPP_ON_SERVICE_CONNECTED, "PCS. onServiceConnected.");
        MESSAGES.put(PPP_ON_SERVICE_DISCONNECTED, "PCS. onServiceDisconnected.");
        MESSAGES.put(
                PPP_TEST_PRINT,
                "PCS. testPrint. " + "intval: %d, " + "hexval: %x, " + "string: %s");
        MESSAGES.put(PPP_ESM_BIND_FAILED_EXCEPTION, "PCS. setupEsmConnection. " + "Exception: %s");
        MESSAGES.put(PPP_SUBSCRIBE_TO_VPS, "PCS. subscribeToVehiclePowerService.");
        MESSAGES.put(
                PPP_SUBSCRIBE_TO_VPS_EXCEPTION,
                "PCS. subscribeToVehiclePowerService. " + "Exception: %s");
        MESSAGES.put(PPP_REGISTER_PLUGIN, "PCS. registerPlugin.");

        MESSAGES.put(PPP_TEST_ENS_CONNECTION, "PCS. testEnsConnection.");
        MESSAGES.put(
                PPP_TEST_ENS_CONNECTION_NETWORK_INTERFACES,
                "PCS. testEnsConnection. " + "getNetworkInterfaces output: %s");
        MESSAGES.put(
                PPP_TEST_ENS_CONNECTION_ALL_NETWORK_DEVICE_INFORMATION,
                "PCS. testEnsConnection." + "getAllNetworksDeviceInformation output: %s");
        MESSAGES.put(
                PPP_TEST_ENS_CONNECTION_ERROR,
                "PCS. testEnsConnection." + "ExtNetworkManager is not available");
        MESSAGES.put(PPP_TEST_CMS_CONNECTION, "PCS. testCMSConnection.");
        MESSAGES.put(
                PPP_TEST_CMS_CONNECTION_GET_VERSION,
                "PCS. testCMSConnection." + "getVersion output: %s");
        MESSAGES.put(
                PPP_TEST_CMS_CONNECTION_ERROR,
                "PCS. testCMSConnection." + "CmsManager is not available");

        // VPSListener
        MESSAGES.put(VPS_LISTENER_ON_APP_START, "VPSListener. onAppStart.");
        MESSAGES.put(VPS_LISTENER_ON_APP_RESTART, "VPSListener. onAppRestart.");
        MESSAGES.put(VPS_LISTENER_ON_APP_RESUME, "VPSListener. onAppResume.");
        MESSAGES.put(VPS_LISTENER_ON_APP_STOP, "VPSListener. onAppStop.");
        MESSAGES.put(
                VPS_LISTENER_START_COMPLETE_SUCCESS,
                "VPSListener. onAppStart." + "startComplete success");
        MESSAGES.put(
                VPS_LISTENER_START_COMPLETE_EXCEPTION,
                "VPSListener. onAppStart." + "startComplete RemoteException + %s");
        MESSAGES.put(
                VPS_LISTENER_RESTART_COMPLETE_SUCCESS,
                "VPSListener. onAppRestart." + "restartCompleteEfw success");
        MESSAGES.put(
                VPS_LISTENER_RESTART_COMPLETE_EXCEPTION,
                "VPSListener. onAppRestart." + "restartCompleteEfw RemoteException + %s");

        MESSAGES.put(
                VPS_LISTENER_RESUME_COMPLETE_SUCCESS,
                "VPSListener. onAppResume." + "resumeCompleteEfw success");
        MESSAGES.put(
                VPS_LISTENER_RESUME_COMPLETE_EXCEPTION,
                "VPSListener. onAppResume." + "resumeCompleteEfw RemoteException + %s");
        MESSAGES.put(
                VPS_LISTENER_STOP_COMPLETE_SUCCESS,
                "VPSListener. onAppStop." + "stopCompleteEfw success");
        MESSAGES.put(
                VPS_LISTENER_STOP_COMPLETE_EXCEPTION,
                "VPSListener. onAppStop." + "stopCompleteEfw RemoteException + %s");

        // PppPlugin
        MESSAGES.put(PPP_PLUGIN_REGISTER_LISTENERS, "PppPlugin. registerListeners.");
        MESSAGES.put(PPP_PLUGIN_GET_PLUGIN_CONFIG, "PppPlugin. getPluginConfig.");
        MESSAGES.put(PPP_PLUGIN_GET_ENTITY_CONTROLLER, "PppPlugin. getEntityController.");
        MESSAGES.put(
                PPP_PLUGIN_GET_REGISTER_CAPABILITY_RESOLVER,
                "PppPlugin. registerCapabilityResolver.");
        MESSAGES.put(
                PPP_PLUGIN_REGISTER_LISTENERS_NO_STARTUP_LINKS_DETECTED,
                "PppPlugin. registerListeners: no startup links detected."
                        + " Skipping register listeners");

        // PppEntityController
        MESSAGES.put(PPP_ENTITY_CONTROLLER_ON_CREATE, "PppEntityController. onCreate.");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_REQUEST_SET_AVAILABLE,
                "PppEntityController. requestSetAvailable." + "input params: %s");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_REQUEST_SET_EXTRA_DATA,
                "PppEntityController. requestSetExtraData." + "input params: %s");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_REQUEST_SET_FLAG,
                "PppEntityController. requestSetFlag." + "input params: %s");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_REQUEST_REMOVE,
                "PppEntityController. requestRemove." + "uuid: %s");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_EXTRA_DATA_KEY_NULL,
                "PppEntityController. requestSetExtraData." + "key is null");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_EXTRA_DATA_RESULT,
                "PppEntityController. requestSetExtraData." + "result: %s");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_CHANGE_MODEM_FLAG,
                "PppEntityController. "
                        + "performModemControlFlagOperation. SET/CLEAR operation result: %s");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_GET_MODEM_FLAG,
                "PppEntityController. "
                        + "performModemControlFlagOperation. GET operation result: %s");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_TIMEOUT,
                "PppEntityController. performModemControlFlagOperation. Timeout occurred!");
        MESSAGES.put(
                PPP_ENTITY_CONTROLLER_MODEM_FLAG_OPERATION_EXCEPTION,
                "PppEntityController. performModemControlFlagOperation. Exception occurred: %s");

        MESSAGES.put(PPP_ACTION_WRAPPER_DO_ACTION, "PppActionWrapper. doAction." + "result: %s");

        // UsbSerialResolver
        MESSAGES.put(
                USB_SERIAL_RESOLVER_ON_REGISTER,
                "UsbSerialResolver. onRegister." + "input params: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_STATE,
                "UsbSerialResolver. requestCapabilityState. input params: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_REQUEST_CANCEL_CAPABILITY_STATE,
                "UsbSerialResolver. requestCancelCapabilityState. input params: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE,
                "UsbSerialResolver. requestCapabilityUpdate. input params: %s");
        MESSAGES.put(USB_SERIAL_RESOLVER_SET_CHAIN_HOLDER, "UsbSerialResolver. setChainHolder.");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_DEVICE_MATCH,
                "UsbSerialResolver. requestCapabilityUpdate. device match."
                        + "needed capability is being set for device with name: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_GET_LINK_VID_PID,
                "UsbSerialResolver. getLinkVidPid. link name: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_MATCH_DEVICE,
                "UsbSerialResolver. matchDevice. input params: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_MATCH_DEVICE_NOT_FOUND,
                "UsbSerialResolver. matchDevice. can't find link entity with name: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_REQUEST_CAPABILITY_UPDATE_NO_MATCH,
                "UsbSerialResolver. requestCapabilityUpdate. no match."
                        + "no link found for device with next vid and pid: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_FAILED,
                "UsbSerialResolver. requestCapabilityState. updateExtraData failed");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_CAPABILITY_ALREADY_ACTIVE,
                "UsbSerialResolver. requestCapabilityState. Capability is already activated. "
                        + "name: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_GET_LINK_BY_NAME, "UsbSerialResolver. getLinkByName. name: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_GET_LINK_BY_NAME_EXCEPTION,
                "UsbSerialResolver. getLinkByName. RemoteException: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA,
                "UsbSerialResolver. updateExtraDataOnActivation");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_CALLBACK,
                "UsbSerialResolver. updateExtraDataOnActivation. Result: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_TIMEOUT,
                "UsbSerialResolver. updateExtraDataOnActivation. Callback timeout");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_UPDATE_EXTRA_DATA_PARAMETER_IS_NULL,
                "UsbSerialResolver. updateExtraDataOnActivation. Parameter is null: %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_CAPABILITY_ACTIVATED,
                "UsbSerialResolver. requestCapabilityState. Capability is activated. %s");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_UPDATE_EXTRA_UNSUPPORTED_CAPABILITY,
                "UsbSerialResolver. updateExtraDataOnActivation. Unsupported capability: %s");
        MESSAGES.put(
                USR_REQ_CAP_STATE_UNSUPPORTED_STATE,
                "UsbSerialResolver. requestCapabilityState. Unsupported capability state: %s");
        MESSAGES.put(
                USR_GET_LINK_BY_NET_TYPE,
                "UsbSerialResolver. getLinkNameByNetworkType: net type: %s");
        MESSAGES.put(
                USR_GET_LINK_BY_NET_TYPE_SUCCESS,
                "UsbSerialResolver. getLinkNameByNetworkType:"
                        + " found link name by network type: %s");
        MESSAGES.put(
                USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATHNODE,
                "UsbSerialResolver. getLinkNameByNetworkType: no lowers in pathnode entity");
        MESSAGES.put(
                USR_GET_LINK_BY_NET_TYPE_PATHNODE_LIST_EMPTY,
                "UsbSerialResolver. getLinkNameByNetworkType: pathnode list is empty");
        MESSAGES.put(
                USR_GET_LINK_BY_NET_TYPE_NO_LOWERS_IN_PATH,
                "UsbSerialResolver. getLinkNameByNetworkType: no lowers in path entity");
        MESSAGES.put(
                USR_GET_LINK_BY_NET_TYPE_PATH_LIST_EMPTY,
                "UsbSerialResolver. getLinkNameByNetworkType: path list is empty");
        MESSAGES.put(
                USB_SERIAL_RESOLVER_MATCH_DEVICE_NAME_IS_NULL,
                "UsbSerialResolver. matchDevice: device name is null");
        MESSAGES.put(
                USR_TRY_REG_POSTPONED_NET, "UsbSerialResolver. tryRegisterPostponedNetwork: %s");
        MESSAGES.put(
                USR_TRY_REG_POSTPONED_NET_SUCCESS,
                "UsbSerialResolver. tryRegisterPostponedNetwork. Postponed network registered");
        MESSAGES.put(
                USR_TRY_REG_POSTPONED_NET_REG_ERROR,
                "UsbSerialResolver. tryRegisterPostponedNetwork."
                        + "Postponed network registration error. RC: %s");
        MESSAGES.put(
                USR_TRY_REG_POSTPONED_NET_NO_CHAINS_FOUND,
                "UsbSerialResolver. tryRegisterPostponedNetwork. No postponed chains found");
        MESSAGES.put(
                USR_TRY_REG_POSTPONED_NET_NAME_IS_NULL,
                "UsbSerialResolver. tryRegisterPostponedNetwork. Name is null");
        MESSAGES.put(USR_ACTIVATE_CAPABILITY, "UsbSerialResolver. activateCapability: %s");
        MESSAGES.put(
                USR_ACTIVATE_CAPABILITY_NET_REG_FAILED,
                "UsbSerialResolver. activateCapability: "
                        + "Network registration on activation failed. %s");
        MESSAGES.put(
                USR_DEACTIVATE_CAPABILITY,
                "UsbSerialResolver. deactivateCapability. "
                        + "Disconnected device with capability: %s");
        MESSAGES.put(
                USR_DEACTIVATE_CAPABILITY_REMOVE_ENTITY,
                "UsbSerialResolver. deactivateCapability. "
                        + "Requesting to remove Entities on detach: %s");
        MESSAGES.put(
                USR_DEACTIVATE_CAPABILITY_REMOVE_ENTITY_FINISHED,
                "UsbSerialResolver. deactivateCapability. Remove Entity result: %s");
        MESSAGES.put(
                USR_DEACTIVATE_CAPABILITY_CLEAR_EXTRA_DATA,
                "UsbSerialResolver. deactivateCapability. "
                        + "Removing SYSFS_REAL_DEVICE extra data for: %s");
        MESSAGES.put(
                USR_DEACTIVATE_CAPABILITY_ENTITY_NOT_FOUND,
                "UsbSerialResolver. deactivateCapability. "
                        + "Not found Entity for capability: %s");
        MESSAGES.put(
                USR_RESOLVE_TTY_PATH_IF_NOT_FOUND,
                "UsbSerialResolver. resolveTtyDevicePaths. "
                        + "Not found TTY interface path in CMS extra data");
        MESSAGES.put(
                USR_RESOLVE_TTY_PATH_ENTITY_NOT_FOUND,
                "UsbSerialResolver. resolveTtyDevicePaths. "
                        + "Not found link entity related to TTY device");
        MESSAGES.put(
                USR_RESOLVE_TTY_PATH_WRONG_IF_NUM,
                "UsbSerialResolver. updateTtyDevicePathsExtraData. "
                        + "Not expected number of CDC-ACM interfaces");
        MESSAGES.put(
                USR_UPDATE_TTY_DEV_PATH,
                "UsbSerialResolver. updateTtyDevicePathsExtraData. "
                        + "Updating PPPD_TTY_DEVICE_PATH: %s");
        MESSAGES.put(
                USR_UPDATE_TTY_CONTROL_PATH,
                "UsbSerialResolver. updateTtyDevicePathsExtraData. "
                        + "Updating PPPD_TTY_CONTROL_DEVICE_PATH: %s");

        MESSAGES.put(
                TCU_LUF_CAPABILITY_LISTENER_REQ_ACTIVATE,
                "TcuLufCapabilityEventListener. Sending REQ_CAP_ACTIVATE to CMS for: %s");
        MESSAGES.put(
                TCU_LUF_CAPABILITY_LISTENER_REQ_STATE_ON_FINISH,
                "TcuLufCapabilityEventListener. REQ_CAP_ACTIVATE finished. %s");

        MESSAGES.put(PPP_LINK_LISTENER_EVENT, "PppLinkListener. %s");

        MESSAGES.put(
                PPP_CONF_HELPER_GET_FS_PATH, "PppConfigurationHelper. Checking config path: %s");
        MESSAGES.put(
                PPP_CONF_HELPER_USING_RESOURCES,
                "PppConfigurationHelper. Can not use config from filesystem. Using resources");
        MESSAGES.put(
                PPP_CONF_HELPER_READ_CONFIG_EXCEPTION,
                "PppConfigurationHelper. Exception occurred during config reading: %s");
    }

    public static void logException(int logId, Exception e) {
        MLog.w(
                PPP_CON_SRV_FUNCTION_ID,
                logId,
                e.getMessage() != null ? e.getMessage() : e.toString());
    }
}
