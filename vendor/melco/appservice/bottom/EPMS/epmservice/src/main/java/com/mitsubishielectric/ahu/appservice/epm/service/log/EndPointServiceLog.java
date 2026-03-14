/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.log;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

public class EndPointServiceLog {
    public static final int EPMS_FUNCTION_ID = 2000020;

    private static final int STR_MAX = 128;

    public static void initialize() {
        MLog.initialize(EPMS_FUNCTION_ID, logMessageFormats);
    }

    public static void terminate() {
        MLog.terminate(EPMS_FUNCTION_ID);
    }

    public static void logException(int logId, Throwable e) {
        MLog.w(EPMS_FUNCTION_ID, logId, e.getMessage() != null ? e.getMessage() : e.toString());
    }

    public static final class LogID {
        public static final int EPMS_STARTCOMPLETE_ERROR = 1;
        public static final int EPMS_STOPCOMPLETE_ERROR = 2;
        public static final int EPMS_RESTARTCOMPLETE_ERROR = 3;
        public static final int EPMS_RESUMECOMPLETE_ERROR = 4;

        public static final int EPMS_STE_EXCEPTION = 8;
        public static final int EPMS_DEBUG = 9;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.fota.UpdateRequestHandler}
         */
        public static final String TAG_UPDATEREQUESTHANDLER = "EPMS. UpdateRequestHandler. ";

        public static final int URH_CHECK_UPDATE_REQUEST_STATUS = 20;
        public static final int URH_REGISTER_CALLBACK = 21;

        /**
         * Log ids for {@link com.mitsubishielectric.ahu.appservice.epm.service.fota.FotaCallback}
         */
        public static final String TAG_FOTACALLBACK = "EPMS. FotaCallback. ";

        public static final int FOTA_CALLBACK_NOTIFY_STATUS = 30;
        public static final int FOTA_CALLBACK_REMOTE_EXCEPTION = 31;

        /**
         * Log ids for {@link com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback}
         */
        public static final String TAG_EPMDCALLBACK = "EPMS. EpmdCallback. ";

        public static final int EPMD_CALLBACK_CHECK_STARTUP_RESULT = 50;
        public static final int EPMD_CALLBACK_ILLEGAL_STARTUP_RESULT = 51;

        /** Log ids for {@link com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsAdapter} */
        public static final String TAG_VPSADAPTER = "EPMS. VpsAdapter. ";

        public static final int VPSA_NOTIFY_START_COMP_SUCCESS = 100;
        public static final int VPSA_NOTIFY_START_COMP_REMOTE_EXCEPTION = 101;
        public static final int VPSA_NOTIFY_RESUME_COMP_SUCCESS = 102;
        public static final int VPSA_NOTIFY_RESUME_COMP_REMOTE_EXCEPTION = 103;
        public static final int VPSA_NOTIFY_RESTART_COMP_SUCCESS = 104;
        public static final int VPSA_NOTIFY_RESTART_COMP_REMOTE_EXCEPTION = 105;
        public static final int VPSA_NOTIFY_STOP_COMP_SUCCESS = 106;
        public static final int VPSA_NOTIFY_STOP_COMP_REMOTE_EXCEPTION = 107;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsSubscriptionControl }
         */
        public static final String TAG_VPSSUBSCRIPTIONCONTROL = "EPMS. VpsSubscriptionControl. ";

        public static final int VPSSC_SUBSCRIBED = 200;
        public static final int VPSSC_SUBSCRIBE_REMOTE_EXCEPTION = 201;
        public static final int VPSSC_UNSUBSCRIBED = 202;
        public static final int VPSSC_UNSUBSCRIBE_REMOTE_EXCEPTION = 203;

        /**
         * Log ids for {@link com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsEventHandler
         * }
         */
        public static final String TAG_VPSEVENTPROCESSOR = "EPMS. VpsEventProcessor: ";

        public static final int VPSEP_EVENT_APP_START = 300;
        public static final int VPSEP_EVENT_APP_RESTART = 301;
        public static final int VPSEP_EVENT_APP_STOP = 302;
        public static final int VPSEP_EVENT_APP_RESUME = 303;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateMachine }
         */
        public static final String TAG_EPMSSTATEMACHINE = "EPMS. EpmsStateMachine: ";

        public static final int FSM_TRANSITION_TO = 400;
        public static final int FSM_ON_START_STREAM = 401;
        public static final int FSM_ON_STOP_STREAM = 402;
        public static final int FSM_ON_CHECK_STARTUP_RESULT = 403;
        public static final int FSM_ON_HEALTH_CHECK_FAILURE = 404;
        public static final int FSM_ON_START_STREAM_RESULT = 405;
        public static final int FSM_ON_STOP_STREAM_RESULT = 406;
        public static final int FSM_ON_UPDATE_RESULT = 407;
        public static final int FSM_ON_ESM_CONNECTED = 408;
        public static final int FSM_ON_FOTA_UPDATE = 409;
        public static final int FSM_ON_USB_CONNECTED = 410;
        public static final int FSM_ON_USB_DISCONNECTED = 411;
        public static final int FSM_ON_USB_CONNECTION_TIMEOUT = 412;
        public static final int FSM_ON_APP_START = 413;
        public static final int FSM_ON_APP_STOP = 414;
        public static final int FSM_ON_APP_RESUME = 415;
        public static final int FSM_ON_APP_RESTART = 416;
        public static final int FSM_ON_VERSION_REQUEST_RESULT = 417;
        public static final int FSM_CONTEXT_SET_UPDATING = 418;
        public static final int FSM_CONTEXT_SET_HW_RESET_REQUESTED = 419;
        public static final int FSM_CONTEXT_SET_GET_STATUS_SUPPORTED = 420;
        public static final int FSM_CONTEXT_SET_STARTUP_RESULT = 421;
        public static final int FSM_CONTEXT_SET_SUBSCRIBED_TO_ENS = 422;
        public static final int FSM_ON_HW_RESET_REQUESTED = 423;

        /** Log ids for {@link com.mitsubishielectric.ahu.appservice.epm.service.vc } */
        public static final String TAG_EPMS_VC = "EPMS. VehicleDataProvider: ";

        public static final int VC_READ = 500;
        public static final int VC_READ_ERROR = 501;
        public static final int VC_READ_YEAR = 502;
        public static final int VC_READ_YEAR_ERROR = 503;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler}
         */
        public static final String TAG_EPMS_LINKEVENTHANDLER = "EPMS. LinkEventHandler: ";

        public static final int LEH_ON_ADD_MONITORING_TARGET = 600;
        public static final int LEH_ON_ADD_UNKNOWN_INTERFACE = 601;
        public static final int LEH_ON_CHANGE_LINK_STATE_UNKNOWN_INTERFACE = 602;
        public static final int LEH_ON_IP_ADDR_ATTACH_UNKNOWN_INTERFACE = 603;
        public static final int LEH_ON_IP_ADDR_DETACH_UNKNOWN_INTERFACE = 604;
        public static final int LEH_ON_CHANGE_LINK_STATE = 605;
        public static final int LEH_ON_IP_ADDR_ATTACH = 606;
        public static final int LEH_ON_IP_ADDR_DETACH = 607;
        public static final int LEH_ON_REMOVE_LINK_MONITORING_TARGET = 608;
        public static final int LEH_ON_REMOVE_UNKNOWN_INTERFACE = 609;
        public static final int LEH_ON_CHANGE_AVB_DEVICE_LINK_STATE = 610;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.ens.AvbInterfaceEntityProvider}
         */
        public static final String TAG_EPMS_AVBINTERFACEENTITYPROVIDER =
                "EPMS. " + "AvbInterfaceEntityProvider: ";

        public static final int AIEP_ENS_RETURN_NO_AVB_ENTITY = 700;
        public static final int AIEP_EXTNETWORKMANAGER_EXCEPTION = 701;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.ens.EnsSubscriptionControl}
         */
        public static final String TAG_EPMS_ENSSUBSCRIPTIONCONTROL =
                "EPMS. " + "EnsSubscriptionControl: ";

        public static final int ESC_ENS_REGISTER_LISTENER = 800;
        public static final int ESC_ENS_REGISTER_LISTENER_REMOTE_EXCEPTION = 801;
        public static final int ESC_ENS_UNREGISTER_LISTENER = 802;
        public static final int ESC_ENS_UNREGISTER_LISTENER_REMOTE_EXCEPTION = 803;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.amm.StartStopResultNotifier}
         */
        public static final String TAG_STARTSTOPRESULTNOTIFIER = "EPMS. StartStopResultNotifier. ";

        public static final int SSRN_NOTIFY_START_STATUS = 930;
        public static final int SSRN_NOTIFY_STOP_STATUS = 931;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmSubscriptionControl}
         */
        public static final String TAG_AMMSUBSCRIPTIONCONTROL = "EPMS. AmmSubscriptionControl. ";

        public static final int ASC_UNSUBSCRUBE_AMM_LISTENER_ENDS = 914;
        public static final int ASC_SUBSCRUBE_AMM_LISTENER = 915;
        public static final int ASC_SUBSCRUBE_AMM_LISTENER_SUCCESS = 916;
        public static final int ASC_SUBSCRUBE_AMM_LISTENER_REMOTE_EXCEPTION = 917;
        public static final int ASC_UNSUBSCRUBE_AMM_LISTENER = 918;
        public static final int ASC_UNSUBSCRUBE_AMM_LISTENER_SUCCESS = 919;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmRequestHandler}
         */
        public static final String TAG_AMMREQUESTHANDLER = "EPMS. AmmRequestHandler. ";

        public static final int ARH_END_POINT_STREAM_CHANGE_ACTION = 920;
        public static final int ARH_NOTIFY_START_RESULT = 921;
        public static final int ARH_NOTIFY_STOP_RESULT = 922;
        public static final int ARH_END_POINT_STREAM_CHANGE_ACTION_SUCCESS = 923;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.ens.AvbInterfaceInfoProvider}
         */
        public static final String TAG_EPMS_AVBINTERFACEINFOPROVIDER =
                "EPMS. " + "AvbInterfaceInfoProvider: ";

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerServiceImpl}
         */
        public static final String TAG_EPMS_IMPL = "EPMS. EndPointManagerServiceImpl: ";

        public static final int EPM_GET_END_POINT_STATUS = 900;
        public static final int EPM_GET_END_POINT_STATUS_HOLDER_NULL = 901;
        public static final int EPM_RETURN_END_POINT_STATUS = 902;
        public static final int EPM_START_UPDATE = 905;
        public static final int EPM_START_UPDATE_HANDLER_NULL = 906;
        public static final int EPM_RETURN_UPDATE_REQUEST_RESULT = 907;
        public static final int EPM_GET_FW_VERSION = 908;
        public static final int EPM_FW_VERSION_GETTER_NULL = 909;
        public static final int EPM_GET_FW_VERSION_RESULT = 910;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService}
         */
        public static final String TAG_EPMS = "EPMS. EndPointManagerService: ";

        public static final int EPM_INTENT_NULL = 950;
        public static final int EPM_ESM_ADAPTER_NULL = 951;
        public static final int EPM_BUNDLE_NULL = 952;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.GetCurrentVersion}
         */
        public static final String TAG_FSM_STATE_GCV = "EPMS. GetCurrentVersion: ";

        public static final int FSM_STATE_GCV_LAN9360_FW_VER = 1000;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmDaemonAdapter}
         */
        public static final String TAG_EPMDADAPTER = "EPMS. EpmdDaemonAdapter: ";

        public static final int EPMDADAPTER_CONNECT_TO_EPMD_REMOTE_EXCEPTION = 1100;
        public static final int EPMDADAPTER_CONNECT_TO_EPMD_NULL = 1101;
        public static final int EPMDADAPTER_CONNECT_TO_EPMD_SUCCESS = 1102;
        public static final int EPMDADAPTER_ENABLE_ENDPOINT_REMOTE_EXCEPTION = 1103;
        public static final int EPMDADAPTER_DISABLE_ENDPOINT_REMOTE_EXCEPTION = 1104;
        public static final int EPMDADAPTER_HW_RESET_REMOTE_EXCEPTION = 1105;
        public static final int EPMDADAPTER_CONNECT_REMOTE_EXCEPTION = 1106;
        public static final int EPMDADAPTER_DISCONNECT_REMOTE_EXCEPTION = 1107;
        public static final int EPMDADAPTER_CHECK_STARTUP_REMOTE_EXCEPTION = 1108;
        public static final int EPMDADAPTER_START_HEALTH_CHECK_REMOTE_EXCEPTION = 1109;
        public static final int EPMDADAPTER_STOP_HEALTH_CHECK_REMOTE_EXCEPTION = 1110;
        public static final int EPMDADAPTER_START_DIAG_READ_REMOTE_EXCEPTION = 1111;
        public static final int EPMDADAPTER_STOP_DIAG_READ_REMOTE_EXCEPTION = 1112;
        public static final int EPMDADAPTER_START_AUDIO_STREAM_REMOTE_EXCEPTION = 1113;
        public static final int EPMDADAPTER_STOP_AUDIO_STREAM_REMOTE_EXCEPTION = 1114;
        public static final int EPMDADAPTER_START_UPDATE_REMOTE_EXCEPTION = 1115;
        public static final int EPMDADAPTER_STOP_UPDATE_REMOTE_EXCEPTION = 1116;
        public static final int EPMDADAPTER_REQUEST_VERSION_REMOTE_EXCEPTION = 1117;
        public static final int EPMDADAPTER_CONTINUE_UPDATE_REMOTE_EXCEPTION = 1118;
        public static final int EPMDADAPTER_CONNECTION_TIMEOUT_REMOTE_EXCEPTION = 1119;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkStatusNotificator}
         */
        public static final String TAG_EPMS_LINKSTATUSNOTIFICATOR =
                "EPMS. " + "LinkStatusNotificator: ";

        public static final int LSN_REMOTE_EXCEPTION = 1200;
        public static final int LSN_NOTIFY_LINK_STATUS = 1201;
        public static final int LSN_ENS_CONTROL_BINDER_NOT_AVAILABLE = 1202;
        public static final int LSN_REGISTER_PLUGIN = 1203;
        public static final int LSN_REGISTER_PLUGIN_FAILED = 1204;
        public static final int LSN_ON_REGISTER_PLUGIN = 1205;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService}
         */
        public static final String TAG_EPMSERVICE = "EPMS. EndPointManagerService: ";

        public static final int EPMSERVICE_ON_CREATE = 1300;
        public static final int EPMSERVICE_ON_DESTROY = 1301;
        public static final int EPMSERVICE_ON_START_COMMAND = 1302;
        public static final int EPMSERVICE_ON_BIND = 1303;
        public static final int EPMSERVICE_INTENT_NOT_NULL = 1304;
        public static final int EPMSERVICE_INTENT_IS_NULL = 1305;
        public static final int EPMSERVICE_ESM_SERVICE_NOT_NULL = 1306;
        public static final int EPMSERVICE_ESM_SERVICE_IS_NULL = 1307;
        public static final int EPMSERVICE_ESM_BROADCAST_RECEIVED_SUCCESS = 1308;
        public static final int EPMSERVICE_ESM_BROADCAST_RECEIVED_FAILED = 1309;

        /** Log ids for {@link com.mitsubishielectric.ahu.appservice.epm.service.esm.EsmAdapter} */
        public static final String TAG_EPMS_ESM_ADAPTER = "EPMS. EsmAdapter: ";

        public static final int ESM_ADAPTER_SET_BINDER = 1400;
        public static final int FW_SERV_RESTART_SRV_NAME = 1401;
        public static final int FW_SERV_RESTART_BUND_NULL = 1402;

        /**
         * Log ids for {@link
         * com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder}
         */
        public static final String TAG_EPMS_STATUS_HOLDER = "EPMS. EndPointStatusHolder: ";

        public static final int EPMS_STATUS_HOLDER_SET_STATUS = 1500;
    }

    private static final List<LogFormat> logMessageFormats =
            asList(
                    new LogFormat(LogID.EPMS_STARTCOMPLETE_ERROR, "EPMS: startComplete() error."),
                    new LogFormat(LogID.EPMS_STOPCOMPLETE_ERROR, "EPMS: stopCompleteApp() error."),
                    new LogFormat(
                            LogID.EPMS_RESTARTCOMPLETE_ERROR, "EPMS: restartCompleteApp() error."),
                    new LogFormat(
                            LogID.EPMS_RESUMECOMPLETE_ERROR, "EPMS: resumeCompleteApp() error."),
                    new LogFormat(
                            LogID.EPMS_STE_EXCEPTION,
                            "EPMS. SingleThreadExecutor."
                                    + "Got an exception while executing task: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMS_DEBUG,
                            "EPMS Debug: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "message"))),

                    /** Log messages for {@link UpdateRequestHandler} */
                    new LogFormat(
                            LogID.URH_CHECK_UPDATE_REQUEST_STATUS,
                            LogID.TAG_UPDATEREQUESTHANDLER
                                    + "Call method checkUpdateRequest() - Status: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "status"))),
                    new LogFormat(
                            LogID.URH_REGISTER_CALLBACK,
                            LogID.TAG_UPDATEREQUESTHANDLER + "Call method registerCallback()"),

                    /** Log messages for {@link FotaCallback} */
                    new LogFormat(
                            LogID.FOTA_CALLBACK_NOTIFY_STATUS,
                            LogID.TAG_FOTACALLBACK + "Call method onUpdateFinished() -> Status: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "status"))),
                    new LogFormat(
                            LogID.FOTA_CALLBACK_REMOTE_EXCEPTION,
                            LogID.TAG_FOTACALLBACK
                                    + "Call method onUpdateFinished() -> RemoteException: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "msg"))),

                    /** Log messages for {@link EpmdCallback} */
                    new LogFormat(
                            LogID.EPMD_CALLBACK_CHECK_STARTUP_RESULT,
                            LogID.TAG_EPMDCALLBACK + "onCheckStartupResult() -> Status: %d",
                            asList(new MLog.DisplayTypeDecInt("status"))),
                    new LogFormat(
                            LogID.EPMD_CALLBACK_ILLEGAL_STARTUP_RESULT,
                            LogID.TAG_EPMDCALLBACK
                                    + "onCheckStartupResult() -> Illegal argument exception: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "msg"))),

                    /** Log messages for {@link VehiclePowerServiceAdapter} */
                    new LogFormat(
                            LogID.VPSA_NOTIFY_START_COMP_SUCCESS,
                            LogID.TAG_VPSADAPTER + "Call method notifyStartComplete() -> Success"),
                    new LogFormat(
                            LogID.VPSA_NOTIFY_START_COMP_REMOTE_EXCEPTION,
                            LogID.TAG_VPSADAPTER
                                    + "Call method notifyStartComplete() -> RemoteException %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.VPSA_NOTIFY_RESUME_COMP_SUCCESS,
                            LogID.TAG_VPSADAPTER + "Call method resumeCompleteApp() -> Success"),
                    new LogFormat(
                            LogID.VPSA_NOTIFY_RESUME_COMP_REMOTE_EXCEPTION,
                            LogID.TAG_VPSADAPTER
                                    + "Call method resumeCompleteApp() -> RemoteException %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.VPSA_NOTIFY_RESTART_COMP_SUCCESS,
                            LogID.TAG_VPSADAPTER + "Call method restartCompleteApp() -> Success"),
                    new LogFormat(
                            LogID.VPSA_NOTIFY_RESTART_COMP_REMOTE_EXCEPTION,
                            LogID.TAG_VPSADAPTER
                                    + "Call method restartCompleteApp() -> RemoteException %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.VPSA_NOTIFY_STOP_COMP_SUCCESS,
                            LogID.TAG_VPSADAPTER + "Call method stopCompleteApp() -> Success"),
                    new LogFormat(
                            LogID.VPSA_NOTIFY_STOP_COMP_REMOTE_EXCEPTION,
                            LogID.TAG_VPSADAPTER
                                    + "Call method stopCompleteApp() -> RemoteException %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "exception"))),

                    /** Log ids for {@link VpsSubscriptionControl} */
                    new LogFormat(
                            LogID.VPSSC_SUBSCRIBED,
                            LogID.TAG_VPSSUBSCRIPTIONCONTROL
                                    + "Call method subscribeVpsListener() -> Subscribed"),
                    new LogFormat(
                            LogID.VPSSC_SUBSCRIBE_REMOTE_EXCEPTION,
                            LogID.TAG_VPSSUBSCRIPTIONCONTROL
                                    + "Call method subscribeVpsListener() -> RemoteException: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "msg"))),
                    new LogFormat(
                            LogID.VPSSC_UNSUBSCRIBED,
                            LogID.TAG_VPSSUBSCRIPTIONCONTROL
                                    + "Call method unsubscribeVpsListener() -> Subscribed"),
                    new LogFormat(
                            LogID.VPSSC_UNSUBSCRIBE_REMOTE_EXCEPTION,
                            LogID.TAG_VPSSUBSCRIPTIONCONTROL
                                    + "Call method unsubscribeVpsListener() -> RemoteException: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "msg"))),

                    /** Log messages for {@link VpsEventProcessor} */
                    new LogFormat(
                            LogID.VPSEP_EVENT_APP_START,
                            LogID.TAG_VPSEVENTPROCESSOR + "onAppStart()"),
                    new LogFormat(
                            LogID.VPSEP_EVENT_APP_RESTART,
                            LogID.TAG_VPSEVENTPROCESSOR + "onAppRestart()"),
                    new LogFormat(
                            LogID.VPSEP_EVENT_APP_STOP,
                            LogID.TAG_VPSEVENTPROCESSOR + "onAppStop()"),
                    new LogFormat(
                            LogID.VPSEP_EVENT_APP_RESUME,
                            LogID.TAG_VPSEVENTPROCESSOR + "onAppResume()"),

                    /** Log messages for {@Link EpmsStateMachine } */
                    new LogFormat(
                            LogID.FSM_TRANSITION_TO,
                            LogID.TAG_EPMSSTATEMACHINE + "Transition from %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "fromState"))),
                    new LogFormat(
                            LogID.FSM_ON_START_STREAM,
                            LogID.TAG_EPMSSTATEMACHINE + "onStartStream call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_STOP_STREAM,
                            LogID.TAG_EPMSSTATEMACHINE + "onStopStream call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_CHECK_STARTUP_RESULT,
                            LogID.TAG_EPMSSTATEMACHINE + "onCheckStartupResult call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_HEALTH_CHECK_FAILURE,
                            LogID.TAG_EPMSSTATEMACHINE + "onHealthCheckFailure call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_START_STREAM_RESULT,
                            LogID.TAG_EPMSSTATEMACHINE + "onStartStreamResult call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_STOP_STREAM_RESULT,
                            LogID.TAG_EPMSSTATEMACHINE + "onStopStreamResult call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_UPDATE_RESULT,
                            LogID.TAG_EPMSSTATEMACHINE + "onUpdateResult call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_ESM_CONNECTED,
                            LogID.TAG_EPMSSTATEMACHINE + "onEsmConnected call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_FOTA_UPDATE,
                            LogID.TAG_EPMSSTATEMACHINE + "onFotaUpdate call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_USB_CONNECTED,
                            LogID.TAG_EPMSSTATEMACHINE + "onUsbConnected call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_USB_DISCONNECTED,
                            LogID.TAG_EPMSSTATEMACHINE + "onUsbDisconnected call in state %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_USB_CONNECTION_TIMEOUT,
                            LogID.TAG_EPMSSTATEMACHINE + "onUsbConnectionTimeout call in state %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_APP_START,
                            LogID.TAG_EPMSSTATEMACHINE + "onAppStart call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_APP_STOP,
                            LogID.TAG_EPMSSTATEMACHINE + "onAppStop call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_APP_RESUME,
                            LogID.TAG_EPMSSTATEMACHINE + "onAppResume call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_APP_RESTART,
                            LogID.TAG_EPMSSTATEMACHINE + "onAppRestart call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_ON_VERSION_REQUEST_RESULT,
                            LogID.TAG_EPMSSTATEMACHINE + "onVersionRequestResult call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),
                    new LogFormat(
                            LogID.FSM_CONTEXT_SET_UPDATING,
                            LogID.TAG_EPMSSTATEMACHINE + "'Updating' flag is set to: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "update_flag"))),
                    new LogFormat(
                            LogID.FSM_CONTEXT_SET_HW_RESET_REQUESTED,
                            LogID.TAG_EPMSSTATEMACHINE + "'HW reset requested' flag is set to: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "hw_reset_flag"))),
                    new LogFormat(
                            LogID.FSM_CONTEXT_SET_GET_STATUS_SUPPORTED,
                            LogID.TAG_EPMSSTATEMACHINE + "'GetStatus supported' flag is set to: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "get_status_supported"))),
                    new LogFormat(
                            LogID.FSM_CONTEXT_SET_STARTUP_RESULT,
                            LogID.TAG_EPMSSTATEMACHINE + "'Startup Result' value is set to: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "startup_result"))),
                    new LogFormat(
                            LogID.FSM_CONTEXT_SET_SUBSCRIBED_TO_ENS,
                            LogID.TAG_EPMSSTATEMACHINE + "'Subscribed to ENS' value is set to: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "subscribed_to_ens"))),
                    new LogFormat(
                            LogID.FSM_ON_HW_RESET_REQUESTED,
                            LogID.TAG_EPMSSTATEMACHINE + "onHwResetRequested call in state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "StateName"))),

                    /** Log messages for {@Link VehcleModelProvider } */
                    new LogFormat(
                            LogID.VC_READ,
                            LogID.TAG_EPMS_VC + "VEHICLE_MODEL : %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "vehicle_model"))),
                    new LogFormat(
                            LogID.VC_READ_ERROR,
                            LogID.TAG_EPMS_VC
                                    + "Failed to read VEHICLE_MODEL value from VehicleConfig"),
                    new LogFormat(
                            LogID.VC_READ_YEAR,
                            LogID.TAG_EPMS_VC + "VEHICLE_YEAR : %d",
                            asList(new MLog.DisplayTypeDecInt("vehicle_year"))),
                    new LogFormat(
                            LogID.VC_READ_YEAR_ERROR,
                            LogID.TAG_EPMS_VC
                                    + "Failed to read VEHICLE_YEAR value from VehicleConfig"),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler}
                     */
                    new LogFormat(
                            LogID.LEH_ON_ADD_MONITORING_TARGET,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onAddMonitoringTarget() with ParcelUuid: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "ParcelUuid"))),
                    new LogFormat(
                            LogID.LEH_ON_ADD_UNKNOWN_INTERFACE,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onAddUnknownInterface() with InterfaceName: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "InterfaceName"))),
                    new LogFormat(
                            LogID.LEH_ON_CHANGE_LINK_STATE_UNKNOWN_INTERFACE,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onChangeLinkStateUnknownInterface() with "
                                    + "LinkState:ParcelUuid: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "LinkState:ParcelUuid"))),
                    new LogFormat(
                            LogID.LEH_ON_IP_ADDR_ATTACH_UNKNOWN_INTERFACE,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onIpAddrAttachUnknownInterface() with "
                                    + "InterfaceName:IP: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "InterfaceName:IP"))),
                    new LogFormat(
                            LogID.LEH_ON_IP_ADDR_DETACH_UNKNOWN_INTERFACE,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onIpAddrDetachUnknownInterface() with "
                                    + "InterfaceName:IP: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "InterfaceName:IP"))),
                    new LogFormat(
                            LogID.LEH_ON_CHANGE_LINK_STATE,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onChangeLinkState() with LinkState:ParcelUuid: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "LinkState:ParcelUuid"))),
                    new LogFormat(
                            LogID.LEH_ON_IP_ADDR_ATTACH,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onIpAddrAttach() with ParcelUuid:LinkAddress: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "InterfaceNameAndIP"))),
                    new LogFormat(
                            LogID.LEH_ON_IP_ADDR_DETACH,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onIpAddrDetach() with ParcelUuid:LinkAddress: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "ParcelUuid:LinkAddress"))),
                    new LogFormat(
                            LogID.LEH_ON_REMOVE_LINK_MONITORING_TARGET,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onRemoveLinkMonitoringTarget() with ParcelUuid: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "ParcelUuid"))),
                    new LogFormat(
                            LogID.LEH_ON_REMOVE_UNKNOWN_INTERFACE,
                            LogID.TAG_EPMS_LINKEVENTHANDLER
                                    + "ENS call method onRemoveUnknownInterface() with InterfaceName: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "InterfaceName"))),
                    new LogFormat(
                            LogID.LEH_ON_CHANGE_AVB_DEVICE_LINK_STATE,
                            LogID.TAG_EPMS_LINKEVENTHANDLER + "AVB LAN9360 device link state: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "LinkState"))),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.ens.AvbInterfaceInfoProvider}
                     */
                    new LogFormat(
                            LogID.AIEP_ENS_RETURN_NO_AVB_ENTITY,
                            LogID.TAG_EPMS_AVBINTERFACEENTITYPROVIDER
                                    + "No AVB device registered in"
                                    + "ExtNetworkManager. Setup empty AVB device entity"),
                    new LogFormat(
                            LogID.AIEP_EXTNETWORKMANAGER_EXCEPTION,
                            LogID.TAG_EPMS_AVBINTERFACEENTITYPROVIDER
                                    + "Call ExtNetworkManager.getEntitiesByQuery"
                                    + "() -> RemoteException (Setup empty AVB device entity): %s",
                            asList(new DisplayTypeString(STR_MAX, "Exception"))),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.ens.EnsSubscriptionControl}
                     */
                    new LogFormat(
                            LogID.ESC_ENS_REGISTER_LISTENER,
                            LogID.TAG_EPMS_ENSSUBSCRIPTIONCONTROL
                                    + "Call ExtNetworkManager.registerLinkEventListener() -> Error Code: %s",
                            asList(new DisplayTypeString(STR_MAX, "ErrorCode"))),
                    new LogFormat(
                            LogID.ESC_ENS_REGISTER_LISTENER_REMOTE_EXCEPTION,
                            LogID.TAG_EPMS_ENSSUBSCRIPTIONCONTROL
                                    + "Call ExtNetworkManager.registerLinkEventListener() -> "
                                    + "RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "RemoteException"))),
                    new LogFormat(
                            LogID.ESC_ENS_UNREGISTER_LISTENER,
                            LogID.TAG_EPMS_ENSSUBSCRIPTIONCONTROL
                                    + "Call ExtNetworkManager.unregisterLinkEventListener() -> Error Code: %s",
                            asList(new DisplayTypeString(STR_MAX, "ErrorCode"))),
                    new LogFormat(
                            LogID.ESC_ENS_UNREGISTER_LISTENER_REMOTE_EXCEPTION,
                            LogID.TAG_EPMS_ENSSUBSCRIPTIONCONTROL
                                    + "Call ExtNetworkManager.unregisterLinkEventListener() -> "
                                    + "RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "RemoteException"))),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerServiceImpl}
                     */
                    new LogFormat(
                            LogID.EPM_GET_END_POINT_STATUS,
                            LogID.TAG_EPMS_IMPL + "Get End Point status called from: %s",
                            asList(new DisplayTypeString(STR_MAX, "CallingProcess"))),
                    new LogFormat(
                            LogID.EPM_GET_END_POINT_STATUS_HOLDER_NULL,
                            LogID.TAG_EPMS_IMPL
                                    + "Failed to get End Point status. StatusHolder not initialized"),
                    new LogFormat(
                            LogID.EPM_RETURN_END_POINT_STATUS,
                            LogID.TAG_EPMS_IMPL + "Return End Point status: %s",
                            asList(new DisplayTypeString(STR_MAX, "EndPointStatus"))),
                    new LogFormat(
                            LogID.EPM_START_UPDATE,
                            LogID.TAG_EPMS_IMPL + "Start update called from: %s",
                            asList(new DisplayTypeString(STR_MAX, "CallingProcess"))),
                    new LogFormat(
                            LogID.EPM_START_UPDATE_HANDLER_NULL,
                            LogID.TAG_EPMS_IMPL
                                    + "Failed to start update. UpdateRequestHandler not initialized"),
                    new LogFormat(
                            LogID.EPM_RETURN_UPDATE_REQUEST_RESULT,
                            LogID.TAG_EPMS_IMPL + "Return Update Request result: %s",
                            asList(new DisplayTypeString(STR_MAX, "UpdateRequestResult"))),
                    new LogFormat(
                            LogID.EPM_GET_FW_VERSION,
                            LogID.TAG_EPMS_IMPL + "Get Firmware Version called from: %s",
                            asList(new DisplayTypeString(STR_MAX, "CallingProcess"))),
                    new LogFormat(
                            LogID.EPM_FW_VERSION_GETTER_NULL,
                            LogID.TAG_EPMS_IMPL
                                    + "Failed to get Firmware Version. SavedFwVersionGetter not initialized"),
                    new LogFormat(
                            LogID.EPM_GET_FW_VERSION_RESULT,
                            LogID.TAG_EPMS_IMPL + "Get Firmware Version result: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "Result"))),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService}
                     */
                    new LogFormat(
                            LogID.EPM_INTENT_NULL,
                            LogID.TAG_EPMS + "Broadcast receiver, intent null"),
                    new LogFormat(
                            LogID.EPM_BUNDLE_NULL,
                            LogID.TAG_EPMS + "Broadcast receiver, bundle null"),
                    new LogFormat(
                            LogID.EPM_ESM_ADAPTER_NULL,
                            LogID.TAG_EPMS + "Broadcast receiver, EsmAdapter null"),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.GetCurrentVersion}
                     */
                    new LogFormat(
                            LogID.FSM_STATE_GCV_LAN9360_FW_VER,
                            LogID.TAG_FSM_STATE_GCV + "LAN9360 FW VER: %s",
                            asList(new DisplayTypeString(STR_MAX, "LAN9360 FW VER"))),

                    /**
                     * Log messages {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmDaemonAdapter}
                     */
                    new LogFormat(
                            LogID.EPMDADAPTER_CONNECT_TO_EPMD_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "connectToEpmd: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_CONNECT_TO_EPMD_NULL,
                            LogID.TAG_EPMDADAPTER + "connectToEpmd: obtained instance is null."),
                    new LogFormat(
                            LogID.EPMDADAPTER_CONNECT_TO_EPMD_SUCCESS,
                            LogID.TAG_EPMDADAPTER + "connectToEpmd: instance obtained."),
                    new LogFormat(
                            LogID.EPMDADAPTER_ENABLE_ENDPOINT_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "enableEndpoint: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_DISABLE_ENDPOINT_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "disableEndpoint: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_HW_RESET_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "hwReset: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_CONNECT_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "connect: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_DISCONNECT_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "disconnect: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_CHECK_STARTUP_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "checkStartup: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_START_HEALTH_CHECK_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "startHealthCheck: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_STOP_HEALTH_CHECK_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "stopHealthCheck: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_START_DIAG_READ_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "startDiagRead: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_STOP_DIAG_READ_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "stopDiagRead: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_START_AUDIO_STREAM_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "startAudioStream: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_STOP_AUDIO_STREAM_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "stopAudioStream: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_START_UPDATE_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "startUpdate: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_STOP_UPDATE_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "stopUpdate: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_REQUEST_VERSION_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "requestVersion: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_CONTINUE_UPDATE_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "continueUpdate: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.EPMDADAPTER_CONNECTION_TIMEOUT_REMOTE_EXCEPTION,
                            LogID.TAG_EPMDADAPTER + "usbConnectionTimeout: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.amm.StartStopResultNotifier}
                     */
                    new LogFormat(
                            LogID.SSRN_NOTIFY_START_STATUS,
                            LogID.TAG_STARTSTOPRESULTNOTIFIER
                                    + "AMM call method setEndPointStreamChangeResult() -> Status %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "Status"))),
                    new LogFormat(
                            LogID.SSRN_NOTIFY_STOP_STATUS,
                            LogID.TAG_STARTSTOPRESULTNOTIFIER
                                    + "AMM call method setEndPointStreamChangeResult() -> Status %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "Status"))),

                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmSubscriptionControl}
                     */
                    new LogFormat(
                            LogID.ASC_UNSUBSCRUBE_AMM_LISTENER_ENDS,
                            LogID.TAG_AMMSUBSCRIPTIONCONTROL + "unsubscribeAmmListener ends"),
                    new LogFormat(
                            LogID.ASC_SUBSCRUBE_AMM_LISTENER,
                            LogID.TAG_AMMSUBSCRIPTIONCONTROL
                                    + "AMM call method registerOnEndPointStreamChangeListener()"),
                    new LogFormat(
                            LogID.ASC_SUBSCRUBE_AMM_LISTENER_SUCCESS,
                            LogID.TAG_AMMSUBSCRIPTIONCONTROL
                                    + "AMM successfully registered listener"),
                    new LogFormat(
                            LogID.ASC_SUBSCRUBE_AMM_LISTENER_REMOTE_EXCEPTION,
                            LogID.TAG_AMMSUBSCRIPTIONCONTROL
                                    + "AMM call method registerOnEndPointStreamChangeListener()-> RemoteException: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "msg"))),
                    new LogFormat(
                            LogID.ASC_UNSUBSCRUBE_AMM_LISTENER,
                            LogID.TAG_AMMSUBSCRIPTIONCONTROL + "unsubscribeAmmListener called"),
                    new LogFormat(
                            LogID.ASC_UNSUBSCRUBE_AMM_LISTENER_SUCCESS,
                            LogID.TAG_AMMSUBSCRIPTIONCONTROL
                                    + "AMM method unregisterOnEndPointStreamChangeListener() called and ends with success"),
                    /**
                     * Log messages for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmRequestHandler}
                     */
                    new LogFormat(
                            LogID.ARH_END_POINT_STREAM_CHANGE_ACTION,
                            LogID.TAG_AMMREQUESTHANDLER
                                    + "Call method onEndPointStreamChangeAction -> Action: %d",
                            asList(new MLog.DisplayTypeDecInt("Action"))),
                    new LogFormat(
                            LogID.ARH_NOTIFY_START_RESULT,
                            LogID.TAG_AMMREQUESTHANDLER + "AMM call method notifyStartResult()"),
                    new LogFormat(
                            LogID.ARH_NOTIFY_STOP_RESULT,
                            LogID.TAG_AMMREQUESTHANDLER + "AMM call method notifyStopResult()"),
                    new LogFormat(
                            LogID.ARH_END_POINT_STREAM_CHANGE_ACTION_SUCCESS,
                            LogID.TAG_AMMREQUESTHANDLER
                                    + "Method onEndPointStreamChangeAction ends with success-> Action: %d",
                            asList(new MLog.DisplayTypeDecInt("Action"))),
                    /**
                     * Log messages {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkStatusNotificator}
                     */
                    new LogFormat(
                            LogID.LSN_REMOTE_EXCEPTION,
                            LogID.TAG_EPMS_LINKSTATUSNOTIFICATOR
                                    + "notifyLinkStatus: RemoteException: %s",
                            asList(new DisplayTypeString(STR_MAX, "exception"))),
                    new LogFormat(
                            LogID.LSN_NOTIFY_LINK_STATUS,
                            LogID.TAG_EPMS_LINKSTATUSNOTIFICATOR
                                    + "notifyLinkStatus: new status: %s",
                            asList(new DisplayTypeString(STR_MAX, "status"))),
                    new LogFormat(
                            LogID.LSN_ENS_CONTROL_BINDER_NOT_AVAILABLE,
                            LogID.TAG_EPMS_LINKSTATUSNOTIFICATOR
                                    + "Link status notification failed: ENS control binder is not available"),
                    new LogFormat(
                            LogID.LSN_REGISTER_PLUGIN,
                            LogID.TAG_EPMS_LINKSTATUSNOTIFICATOR + "Try to register plugin in ENS"),
                    new LogFormat(
                            LogID.LSN_REGISTER_PLUGIN_FAILED,
                            LogID.TAG_EPMS_LINKSTATUSNOTIFICATOR
                                    + "Failed to register plugin in ENS"),
                    new LogFormat(
                            LogID.LSN_ON_REGISTER_PLUGIN,
                            LogID.TAG_EPMS_LINKSTATUSNOTIFICATOR + "onRegister is called"),

                    /**
                     * Log ids for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService}
                     */
                    new LogFormat(LogID.EPMSERVICE_ON_CREATE, LogID.TAG_EPMSERVICE + "OnCreate()"),
                    new LogFormat(
                            LogID.EPMSERVICE_ON_DESTROY, LogID.TAG_EPMSERVICE + "onDestroy()"),
                    new LogFormat(
                            LogID.EPMSERVICE_ON_START_COMMAND,
                            LogID.TAG_EPMSERVICE + "onStartCommand()"),
                    new LogFormat(LogID.EPMSERVICE_ON_BIND, LogID.TAG_EPMSERVICE + "onBind()"),
                    new LogFormat(
                            LogID.EPMSERVICE_INTENT_IS_NULL,
                            LogID.TAG_EPMSERVICE + "onReceive: intent is null"),
                    new LogFormat(
                            LogID.EPMSERVICE_INTENT_NOT_NULL,
                            LogID.TAG_EPMSERVICE + "onReceive: intent not null"),
                    new LogFormat(
                            LogID.EPMSERVICE_ESM_SERVICE_NOT_NULL,
                            LogID.TAG_EPMSERVICE + "onReceive: ESM SERVICE is not empty"),
                    new LogFormat(
                            LogID.EPMSERVICE_ESM_SERVICE_IS_NULL,
                            LogID.TAG_EPMSERVICE + "onReceive: Esm SERVICE is empty"),
                    new LogFormat(
                            LogID.EPMSERVICE_ESM_BROADCAST_RECEIVED_SUCCESS,
                            LogID.TAG_EPMSERVICE
                                    + "ESM broadcast received success. ESM IBinder : %s",
                            asList(new DisplayTypeString(STR_MAX, "binder"))),
                    new LogFormat(
                            LogID.EPMSERVICE_ESM_BROADCAST_RECEIVED_FAILED,
                            LogID.TAG_EPMSERVICE
                                    + "ESM broadcast received failed. ESM IBinder : %s",
                            asList(new DisplayTypeString(STR_MAX, "binder"))),

                    /**
                     * Log ids for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.esm.EsmAdapter}
                     */
                    new LogFormat(
                            LogID.ESM_ADAPTER_SET_BINDER,
                            LogID.TAG_EPMS_ESM_ADAPTER + "new binder: %s",
                            asList(new DisplayTypeString(STR_MAX, "title"))),
                    new LogFormat(
                            LogID.FW_SERV_RESTART_SRV_NAME,
                            LogID.TAG_EPMS_ESM_ADAPTER + "onReceive: EFW service '%s' is restarted",
                            asList(new DisplayTypeString(STR_MAX, "title"))),
                    new LogFormat(
                            LogID.FW_SERV_RESTART_BUND_NULL,
                            LogID.TAG_EPMS_ESM_ADAPTER + "onReceive: Bundle is null"),

                    /**
                     * Log ids for {@link
                     * com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder}
                     */
                    new LogFormat(
                            LogID.EPMS_STATUS_HOLDER_SET_STATUS,
                            LogID.TAG_EPMS_STATUS_HOLDER + "END point status is set to %s",
                            asList(new DisplayTypeString(STR_MAX, "END_point_status"))));
}
