/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.efwutils;

import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayType;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

public class ServiceConnecterLog {

    // FunctionID values is needed to apply permission from MELCO.
    public static final int FUNCTION_ID = 2000010;

    public static final class LogID {
        public static final Integer ONRECEIVE_SETBINDER_ERROR               = 1000;
        public static final Integer ONRECEIVE_GETBINDER_ERROR               = 1001;
        public static final Integer SET_ESM_BINDER_ERROR                    = 1002;
        public static final Integer SUBSCRIBE_ERROR                         = 1003;
        public static final Integer UNSUBSCRIBE_ERROR                       = 1004;
        public static final Integer CALL_ON_EXTENDED_FW_CONNECTED           = 1005;
        public static final Integer CALL_ON_ESM_CONNECTED                   = 1006;
        public static final Integer THREAD_SLEEP_FATAL_ERROR                = 1007;
        public static final Integer REG_ESM_BROADCASTRECEIVER_ENTER         = 1008;
        public static final Integer REG_ESM_BROADCASTRECEIVER_EXIT          = 1009;
        public static final Integer DISCONNECT_ENTER                        = 1010;
        public static final Integer DISCONNECT_EXIT                         = 1011;
        public static final Integer CONNECT_TO_ESM_ENTER                    = 1012;
        public static final Integer CONNECT_TO_ESM_EXIT                     = 1013;
        public static final Integer CONNECT_TO_EXTENDED_FW_ENTER            = 1014;
        public static final Integer CONNECT_TO_EXTENDED_FW_THREAD_EXIT      = 1015;
        public static final Integer CONNECT_THREAD_IBINDER_NULL             = 1016;
        public static final Integer BROADCAST_ONRECEIVE_INTENT_NULL         = 1017;
        public static final Integer BROADCAST_ONRECEIVE_IBINDER_NULL        = 1018;
        public static final Integer BROADCAST_ONRECEIVE                     = 1019;
        public static final Integer CONNECT_TO_EXTENDED_FW_SERVICE_EXIT     = 1020;
        public static final Integer CONNECT_TO_EXTENDED_FW_BINDER_EXIT      = 1021;
        public static final Integer SET_VPS_LISTENER                        = 1022;
        public static final Integer SET_ESMBINDER_CALL_EXT_FW               = 1023;
        public static final Integer CONNECT_TO_ESM_INTENT_NULL              = 1024;
        public static final Integer CONNECT_TO_ESM_SET_ESM_BIN              = 1025;
        public static final Integer BROADCAST_ONRECEIVE_EXIT                = 1026;
        public static final Integer VPS_LISTENER_NULL                       = 1027;
        public static final Integer VPS_SUBSCRIBED_APP                      = 1028;
        public static final Integer ESM_REBOOT                              = 1029;
        public static final Integer EFW_REBOOT                              = 1030;

    }

    public static final List<LogFormat> logMessageFormats = asList(
            new LogFormat(LogID.ONRECEIVE_SETBINDER_ERROR,
                    "Caller pid: %d, Caller name: %s setBinder() error.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.ONRECEIVE_GETBINDER_ERROR,
                    "Caller pid: %d, Caller name: %s getBinder() error.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.SET_ESM_BINDER_ERROR,
                    "Caller pid: %d, Caller name: %s setEsmBinder() error.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.SUBSCRIBE_ERROR,
                    "Caller pid: %d, Caller name: %s subscribeApp() error.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.UNSUBSCRIBE_ERROR,
                    "Caller pid: %d, Caller name: %s unsubscribe() error.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CALL_ON_EXTENDED_FW_CONNECTED,
                    "Caller pid: %d, Caller name: %s call onExtendedFwConnected(). serviceName: %s\n",
                        Arrays.<DisplayType>asList(
                                new DisplayTypeDecInt("Caller pid"),
                                new DisplayTypeString(20, "Caller Name"),
                                new DisplayTypeString(20, "Service Name"))),
            new LogFormat(LogID.CALL_ON_ESM_CONNECTED,
                    "Caller pid: %d, Caller name: %s call onEsmConnected().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.THREAD_SLEEP_FATAL_ERROR,
                    "Caller pid: %d, Caller name: %s Thread.sleep() error.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.REG_ESM_BROADCASTRECEIVER_ENTER,
                    "Caller pid: %d, Caller name: %s enter registerEsmBroadcastReceiver().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.REG_ESM_BROADCASTRECEIVER_EXIT,
                    "Caller pid: %d, Caller name: %s exit registerEsmBroadcastReceiver().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.DISCONNECT_ENTER,
                    "Caller pid: %d, Caller name: %s enter disconnect().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.DISCONNECT_EXIT,
                    "Caller pid: %d, Caller name: %s exit disconnect().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_TO_ESM_ENTER,
                    "Caller pid: %d, Caller name: %s enter connectToEsm().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_TO_ESM_EXIT,
                    "Caller pid: %d, Caller name: %s exit connectToEsm().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_ENTER,
                    "Caller pid: %d, Caller name: %s enter connectToExtendedFw(). serviceName: %s\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name"),
                            new DisplayTypeString(20, "Service Name"))),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_THREAD_EXIT,
                    "Caller pid: %d, Caller name: %s exit connectToExtendedFw() from ConnectThread case.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_SERVICE_EXIT,
                    "Caller pid: %d, Caller name: %s exit connectToExtendedFw() service name null.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_BINDER_EXIT,
                    "Caller pid: %d, Caller name: %s exit connectToExtendedFw() mIBinderMap contains service.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_THREAD_IBINDER_NULL,
                    "Caller pid: %d, Caller name: %s connectThread iBinder is null.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.BROADCAST_ONRECEIVE_INTENT_NULL,
                    "Caller pid: %d, Caller name: %s BroadcastReceiver onReceive received intent from ESM is null.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.BROADCAST_ONRECEIVE_IBINDER_NULL,
                    "Caller pid: %d, Caller name: %s BroadcastReceiver onReceive received iBinder from ESM is null.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.BROADCAST_ONRECEIVE,
                    "Caller pid: %d, Caller name: %s enter BroadcastReceiver onReceive.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.BROADCAST_ONRECEIVE_EXIT,
                    "Caller pid: %d, Caller name: %s exit BroadcastReceiver onReceive.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.SET_VPS_LISTENER,
                    "Caller pid: %d, Caller name: %s call setVpsListener().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.SET_ESMBINDER_CALL_EXT_FW,
                    "Caller pid: %d, Caller name: %s calling connectToExtendedFw() from setEsmBinder().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_TO_ESM_INTENT_NULL,
                    "Caller pid: %d, Caller name: %s Intent null on connectToEsm().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.CONNECT_TO_ESM_SET_ESM_BIN,
                    "Caller pid: %d, Caller name: %s calling setEsmBinder() from connectToEsm().\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.VPS_LISTENER_NULL,
                    "Caller pid: %d, Caller name: %s mVehiclePowerServiceListener is null.\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.VPS_SUBSCRIBED_APP,
                    "Caller pid: %d, Caller name: %s called VehiclePowerServiceManager.getInstance().subscribeApp() \n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.ESM_REBOOT,
                    "Caller pid: %d, Caller name: %s BroadcastReceiver ESM was Rebooted \n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name")
                    )),
            new LogFormat(LogID.EFW_REBOOT,
                    "Caller pid: %d, Caller name: %s BroadcastReceiver EFW was Rebooted, service: %s \n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Caller Name"),
                            new DisplayTypeString(20, "Service")))
    );
}
