/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

public final class Log {
    private Log() {} //  Hide implicit

    public static final int DDC_SRV_FUNCTION_ID = 1069;
    private static final int STR_MAX_LEN = 128;

    public static final int REGISTER_IN_ESM_MESSAGE = 1;
    public static final int SERVICE_NOT_BINDABLE = 2;
    public static final int GOT_CONFIG_READER_BINDER = 3;
    public static final int INVALID_SPEED_CMD_DATA_LENGTH = 4;
    public static final int JUDGMENT_TYPE_2_CONFIG_READ_FAILED = 5;
    public static final int JUDGMENT_TYPE_4_CONFIG_READ_FAILED = 6;
    public static final int JUDGMENT_TYPE_5_CONFIG_READ_FAILED = 7;
    public static final int JUDGMENT_TYPE_6_CONFIG_READ_FAILED = 8;
    public static final int GET_JUDGMENT_STATE_CALLED_FROM = 9;
    public static final int GET_JUDGMENT_STATE_RESPONDED_WITH = 10;
    public static final int SUBSCRIBE_CALLED_FROM = 11;
    public static final int SUBSCRIBED_LISTENER = 12;
    public static final int UNSUBSCRIBE_CALLED_FROM = 13;
    public static final int UNSUBSCRIBE_LISTENER = 14;
    public static final int DISABLE_CALLED_FROM = 15;
    public static final int ENABLE_CALLED_FROM = 16;
    public static final int REMOTE_LISTENER_NOTIFIED = 17;
    public static final int ERROR_CALLING_REMOTE_LISTENER = 18;
    public static final int FAILED_TO_SUBSCRIBE_DDC_TO_VPM = 19;
    public static final int ERROR_CALLING_VPM_STOP_COMPLETE = 20;
    public static final int FAILED_TO_SEND_START_COMPLETE = 21;
    public static final int JUDGMENT_CHANGED_FOR = 22;
    public static final int DIAGNOSTIC_DISABLE_CALLED_FROM = 23;
    public static final int DIAGNOSTIC_ENABLE_CALLED_FROM = 24;
    public static final int ESM_BINDER_NULL = 25;
    public static final int ESM_DISCONNECT = 26;
    public static final int CONN_TO_ESM = 27;
    public static final int DDC_REST_SUCCESS = 28;
    public static final int DDC_TRY_REST = 29;
    public static final int DDC_REST_FAIL = 30;
    public static final int DDC_JUDG_REG = 31;
    public static final int DDC_JUDG_REG_DIAG = 32;
    public static final int DDC_NO_UPD_FROM_CPUCOM = 33;
    public static final int DDC_ENABLE_PERM_DENIED = 34;
    public static final int DDC_DISABLE_PERM_DENIED = 35;
    public static final int DDC_CCSEL_ON_ERROR = 36;
    public static final int DDC_CCS_REGISTER_ERROR_CALLBACK = 37;
    public static final int DDC_CCS_UNREGISTER_ERROR_CALLBACK = 38;
    public static final int DDC_FSRBR_ON_RECEIVE = 39;
    public static final int DDC_FSRBR_ON_RECEIVE_NOTIFY_LISTENERS = 40;
    public static final int DDC_FSRBR_ON_RECEIVE_NULL_INTENT_BUNDLE = 41;
    public static final int DDC_ESMA_ON_FW_RESTARTED = 42;
    public static final int DDC_ESMA_ON_FW_RESTARTED_UNKNOWN_SERVICE = 43;
    public static final int DDC_CCS_ON_FW_RESTARTED = 44;
    public static final int DDC_ESMA_REGISTER_SELF = 45;
    public static final int DDC_RECEIVE_ESM_RESTART = 46;
    public static final int DDC_RECEIVE_ESM_RESTART_NULL = 47;
    public static final int DDC_VCMA_GET_DATA = 48;
    public static final int JUDGMENT_TYPE_7_CONFIG_READ_FAILED = 49;
    public static final int JUDGMENT_TYPE_3_CONFIG_READ_FAILED = 50;
    public static final int ERROR_CALLING_VPM_RESUME_COMPLETE = 51;
    public static final int ERROR_CALLING_VPM_RESTART_COMPLETE = 52;
    public static final int DDC_START_NO_UPD_FROM_CPUCOM = 53;
    public static final int DDC_FINISH_NO_UPD_FROM_CPUCOM = 54;
    public static final int DDCSA_SUBSCRIBE_JUDGMENTLISTENER_NULL = 55;
    public static final int DDCSA_SUBSCRIBE_JUDGMENTTYPE_NULL = 56;
    public static final int INVALID_SHIFT_LEVER_CMD_DATA_LENGTH = 57;
    public static final int GEAR_BOX_CONFIG_READ_FAILED = 58;
    public static final int CAN_ARCHITECTURE_CONFIG_READ_FAILED = 59;
    public static final int CAN_ARCHITECTURE_FACTORY_RECEIVER_INITIALIZE = 60;
    public static final int CAN_ARCHITECTURE_JC_PROVIDER_FACTORY_INITIALIZE = 61;
    public static final int RE_REGISTER_IN_ESM_MESSAGE = 62;
    public static final int DDC_EXCEPTION_CAUGHT = 63;

    public static final List<LogFormat> logMessageFormats =
            asList(
                    new LogFormat(
                            Log.RE_REGISTER_IN_ESM_MESSAGE,
                            "DDC.ExtSrvMgnBroadcastReceiver: Re-Registered in ESM as: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Re-Registered"))),
                    new LogFormat(
                            Log.REGISTER_IN_ESM_MESSAGE,
                            "DDC.DdControlService: Registered in ESM as: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Registered"))),
                    new LogFormat(
                            Log.SERVICE_NOT_BINDABLE,
                            "DDC.DdControlService: Service is not bindable."),
                    new LogFormat(
                            Log.GOT_CONFIG_READER_BINDER,
                            "DDC.DdControlService: Got ConfigReader binder: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Parameter"))),
                    new LogFormat(
                            Log.JUDGMENT_TYPE_2_CONFIG_READ_FAILED,
                            "DDC.JudgmentConfig: Judgment Type2 configuration read failed: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Error"))),
                    new LogFormat(
                            Log.JUDGMENT_TYPE_4_CONFIG_READ_FAILED,
                            "DDC.JudgmentConfig: Judgment Type4 configuration read failed: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Error"))),
                    new LogFormat(
                            Log.JUDGMENT_TYPE_5_CONFIG_READ_FAILED,
                            "DDC.JudgmentConfig: Judgment Type5 configuration read failed: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Error"))),
                    new LogFormat(
                            Log.JUDGMENT_TYPE_6_CONFIG_READ_FAILED,
                            "DDC.JudgmentConfig: Judgment Type6 configuration read failed: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Error"))),
                    new LogFormat(
                            Log.GET_JUDGMENT_STATE_CALLED_FROM,
                            "DDC.Adapter: getJudgmentState called from: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "getJudgmentState"))),
                    new LogFormat(
                            Log.GET_JUDGMENT_STATE_RESPONDED_WITH,
                            "DDC.Adapter: getJudgmentState responded with: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "getJudgmentState"))),
                    new LogFormat(
                            Log.SUBSCRIBE_CALLED_FROM,
                            "DDC.Adapter: subscribe called from: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Called"))),
                    new LogFormat(
                            Log.SUBSCRIBED_LISTENER,
                            "DDC.Adapter: subscribed listener: %x",
                            asList(new MLog.DisplayTypeHexInt("hashCode"))),
                    new LogFormat(
                            Log.UNSUBSCRIBE_CALLED_FROM,
                            "DDC.Adapter: unsubscribe called from: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Called"))),
                    new LogFormat(
                            Log.UNSUBSCRIBE_LISTENER,
                            "DDC.Adapter: unsubscribed listener: %x",
                            asList(new MLog.DisplayTypeHexInt("hashCode"))),
                    new LogFormat(
                            Log.DISABLE_CALLED_FROM,
                            "DDC.Adapter: disable called from: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Called"))),
                    new LogFormat(
                            Log.ENABLE_CALLED_FROM,
                            "DDC.Adapter: enable called from: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Called"))),
                    new LogFormat(
                            Log.REMOTE_LISTENER_NOTIFIED,
                            "DDC.JudgmentSubscription: Remote listener notified: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Listener"))),
                    new LogFormat(
                            Log.ERROR_CALLING_REMOTE_LISTENER,
                            "DDC.JudgmentSubscription: error calling remote listener %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "ErrorListener"))),
                    new LogFormat(
                            Log.FAILED_TO_SUBSCRIBE_DDC_TO_VPM,
                            "DDC.VPMListener: Failed to subscribe DDC on VPM updates: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Failed"))),
                    new LogFormat(
                            Log.ERROR_CALLING_VPM_STOP_COMPLETE,
                            "DDC.VPMListener: Error on calling VPM's stopProcessingComplete: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Error"))),
                    new LogFormat(
                            Log.ERROR_CALLING_VPM_RESUME_COMPLETE,
                            "DDC.VPMListener: Error on calling VPM's resumeComplete: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Error"))),
                    new LogFormat(
                            Log.ERROR_CALLING_VPM_RESTART_COMPLETE,
                            "DDC.VPMListener: Error on calling VPM's restartComplete: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Error"))),
                    new LogFormat(
                            Log.FAILED_TO_SEND_START_COMPLETE,
                            "DDC.VPMListener: Failed to send start complete notification: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Failed"))),
                    new LogFormat(
                            Log.JUDGMENT_CHANGED_FOR,
                            "DDC.Judgment: Judgment changed for: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "JudgmentChanged"))),
                    new LogFormat(
                            Log.DIAGNOSTIC_DISABLE_CALLED_FROM,
                            "DDC.DdControlDiagnosticAdapter: disable called from: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Called"))),
                    new LogFormat(
                            Log.DIAGNOSTIC_ENABLE_CALLED_FROM,
                            "DDC.DdControlDiagnosticAdapter: enable called from: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Called"))),
                    new LogFormat(Log.ESM_BINDER_NULL, "DDC.DdControlService: ESM Binder is null."),
                    new LogFormat(
                            Log.ESM_DISCONNECT, "DDC.EsmServiceConnection: Disconnected from ESM."),
                    new LogFormat(Log.CONN_TO_ESM, "DDC.EsmServiceConnection: Connected to ESM."),
                    new LogFormat(
                            Log.DDC_REST_SUCCESS,
                            "DDC.EsmServiceConnection: Service restart success."),
                    new LogFormat(
                            Log.DDC_TRY_REST, "DDC.DdControlService: Try to restart service."),
                    new LogFormat(
                            Log.DDC_REST_FAIL,
                            "DDC.EsmServiceConnection: Failed to restart service"
                                    + "(ESM Binder is null)."),
                    new LogFormat(
                            Log.DDC_JUDG_REG,
                            "DDC.JudgmentDecisionLogger: Judgment restriction for %s ",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "JudgmentRestriction"))),
                    new LogFormat(
                            Log.DDC_JUDG_REG_DIAG,
                            "DDC.JudgmentDecisionLogger: Judgment restriction for %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "JudgmentRestriction"))),
                    new LogFormat(
                            Log.DDC_NO_UPD_FROM_CPUCOM,
                            "DDC.JudgmentDecisionLogger: DDControl hasn't got "
                                    + "any updates from CpuCom for more than %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "DDControl"))),
                    new LogFormat(
                            Log.DDC_ENABLE_PERM_DENIED,
                            "DDC.Adapter: enable permission denied for process " + "%s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "PermissionDenied"))),
                    new LogFormat(
                            Log.DDC_DISABLE_PERM_DENIED,
                            "DDC.Adapter: disable permission denied for process" + " %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "PermissionDenied"))),
                    new LogFormat(
                            Log.DDC_CCSEL_ON_ERROR,
                            "DDC.CpuComServiceErrorListener.onError: "
                                    + "Errors: %d, CpuCommand: %x %x",
                            asList(
                                    new DisplayTypeDecInt("Parameter"),
                                    new DisplayTypeDecInt("Parameter"),
                                    new DisplayTypeDecInt("Parameter"))),
                    new LogFormat(
                            Log.DDC_CCS_REGISTER_ERROR_CALLBACK,
                            "DDC.CpuCommSubscription: " + "Register CpuCom Error callback"),
                    new LogFormat(
                            Log.DDC_CCS_UNREGISTER_ERROR_CALLBACK,
                            "DDC.CpuCommSubscription: " + "Unregister CpuCom Error callback"),
                    new LogFormat(
                            Log.DDC_FSRBR_ON_RECEIVE,
                            "DDC.FwServiceRestartBroadcastReceiver_onReceive"),
                    new LogFormat(
                            Log.DDC_FSRBR_ON_RECEIVE_NOTIFY_LISTENERS,
                            "DDC."
                                    + "FwServiceRestartBroadcastReceiver_onReceive: Notify listeners: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Listener"))),
                    new LogFormat(
                            Log.DDC_FSRBR_ON_RECEIVE_NULL_INTENT_BUNDLE,
                            "DDC.FwServiceRestartBroadcastReceiver_onReceive: Intent bundle is null"),
                    new LogFormat(
                            Log.DDC_ESMA_ON_FW_RESTARTED,
                            "DDC.ExtendedServiceManagerAdapter_onFwServiceRestarted: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "ServiceRestarted"))),
                    new LogFormat(
                            Log.DDC_ESMA_ON_FW_RESTARTED_UNKNOWN_SERVICE,
                            "DDC.ExtendedServiceManagerAdapter_onFwServiceRestarted: unknown service: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "UnknownService"))),
                    new LogFormat(
                            Log.DDC_CCS_ON_FW_RESTARTED,
                            "DDC.CpuCommSubscription_onFwServiceRestarted"),
                    new LogFormat(
                            Log.DDC_ESMA_REGISTER_SELF,
                            "DDC.ExtendedServiceManagerAdapter_registerSelf: "
                                    + "Register DDC in ESM"),
                    new LogFormat(
                            Log.DDC_RECEIVE_ESM_RESTART,
                            "DDC.ExtendedServiceManagerAdapter: "
                                    + "DdControlService: Receive ESM restart"),
                    new LogFormat(
                            Log.DDC_RECEIVE_ESM_RESTART_NULL,
                            "DDC.ExtSrvMgnBroadcastReceiver: "
                                    + "Receive ESM restart with null iBinder to ESM"),
                    new LogFormat(
                            Log.DDC_VCMA_GET_DATA,
                            "DDC.VehicleConfigManagerAdapter: %s",
                            asList(
                                    new MLog.DisplayTypeString(
                                            STR_MAX_LEN, "VehicleConfigManagerAdapter"))),
                    new LogFormat(
                            Log.JUDGMENT_TYPE_7_CONFIG_READ_FAILED,
                            "DDC.JudgmentConfig: Judgment Type7 configuration read failed: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Failed"))),
                    new LogFormat(
                            Log.JUDGMENT_TYPE_3_CONFIG_READ_FAILED,
                            "DDC.JudgmentConfig: Judgment Type3 configuration read failed: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Failed"))),
                    new LogFormat(
                            Log.INVALID_SPEED_CMD_DATA_LENGTH,
                            "DDC.SpeedChangeNotificationReceiver: Receive from V-CPU incorrect speed data "
                                    + "length: %d. (Valid: %d)",
                            asList(
                                    new DisplayTypeDecInt("length"),
                                    new DisplayTypeDecInt("Valid"))),
                    new LogFormat(
                            Log.DDC_START_NO_UPD_FROM_CPUCOM,
                            "DDC.JudgmentDecisionLogger: CpuComm messages "
                                    + "timeout reached. No any updates from CpuCom for more than %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "CpuCommMessages"))),
                    new LogFormat(
                            Log.DDC_FINISH_NO_UPD_FROM_CPUCOM,
                            "DDC.JudgmentDecisionLogger: DDControl get "
                                    + "update from CpuCom after %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "DDControlGet"))),
                    new LogFormat(
                            Log.DDCSA_SUBSCRIBE_JUDGMENTLISTENER_NULL,
                            "DDC.DdControlServiceAdapter: "
                                    + "subscribe(): IJudgmentListener is NULL."),
                    new LogFormat(
                            Log.DDCSA_SUBSCRIBE_JUDGMENTTYPE_NULL,
                            "DDC.JudgmentDecisionLogger: DDControl "
                                    + "subscribe(): EJudgmentType is NULL."),
                    new LogFormat(
                            Log.INVALID_SHIFT_LEVER_CMD_DATA_LENGTH,
                            "DDC.SpeedChangeNotificationReceiver: Receive from V-CPU incorrect shift lever "
                                    + "data length: %d. (Valid: %d)",
                            asList(
                                    new DisplayTypeDecInt("length"),
                                    new DisplayTypeDecInt("Valid"))),
                    new LogFormat(
                            Log.GEAR_BOX_CONFIG_READ_FAILED,
                            "DDC.JudgmentConfig: Judgment GEAR_BOX_TYPE configuration read "
                                    + "failed: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Failed"))),
                    new LogFormat(
                            CAN_ARCHITECTURE_CONFIG_READ_FAILED,
                            "DDC.FactoryVCProvider: CAN architecture configuration read failed. "
                                    + "Process default CAN architecture: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Failed"))),
                    new LogFormat(
                            CAN_ARCHITECTURE_FACTORY_RECEIVER_INITIALIZE,
                            "DDC.FactoryReceiver: Setup the CpuNotificationReceiver Factory on CAN"
                                    + " architecture: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Can Arch"))),
                    new LogFormat(
                            CAN_ARCHITECTURE_JC_PROVIDER_FACTORY_INITIALIZE,
                            "DDC.JudgmentConfigProviderFactory: Setup the factory on CAN "
                                    + "architecture: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Can Arch"))),
                    new LogFormat(
                            DDC_EXCEPTION_CAUGHT,
                            "DDC.DdControlServiceAdapter: exception caught: %s",
                            asList(new MLog.DisplayTypeString(STR_MAX_LEN, "Exeption message"))));
}
