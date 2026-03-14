/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.lib.efwutils;

import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayType;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

public class ServiceConnecterLog {

    // FunctionID values is needed to apply permission from MELCO.
    public static final int FUNCTION_ID = 3000000;

    public static final class LogID {
        public static final Integer ONRECEIVE_SETBINDER_ERROR               = 1000;
        public static final Integer ONRECEIVE_GETBINDER_ERROR               = 1001;
        public static final Integer CALL_ON_EXTENDED_FW_CONNECTED           = 1002;
        public static final Integer CALL_ON_ESM_CONNECTED                   = 1003;
        public static final Integer REG_ESM_BROADCASTRECEIVER_ENTER         = 1004;
        public static final Integer REG_ESM_BROADCASTRECEIVER_EXIT          = 1005;
        public static final Integer DISCONNECT_ENTER                        = 1006;
        public static final Integer DISCONNECT_EXIT                         = 1007;
        public static final Integer CONNECT_TO_ESM_ENTER                    = 1008;
        public static final Integer CONNECT_TO_ESM_EXIT                     = 1009;
        public static final Integer CONNECT_TO_EXTENDED_FW_ENTER            = 1010;
        public static final Integer CONNECT_TO_EXTENDED_FW_THREAD_EXIT      = 1011;
        public static final Integer CONNECT_THREAD_IBINDER_NULL             = 1012;
        public static final Integer BROADCAST_ONRECEIVE_INTENT_NULL         = 1013;
        public static final Integer BROADCAST_ONRECEIVE_IBINDER_NULL        = 1014;
        public static final Integer BROADCAST_ONRECEIVE                     = 1015;
        public static final Integer CONNECT_TO_EXTENDED_FW_SERVICE_EXIT     = 1016;
        public static final Integer CONNECT_TO_EXTENDED_FW_BINDER_EXIT      = 1017;
        public static final Integer THREAD_SLEEP_FATAL_ERROR                = 1018;
        public static final Integer BROADCAST_ONRECEIVE_EXIT                = 1019;
        public static final Integer ESM_REBOOT                              = 1020;
        public static final Integer EFW_REBOOT                              = 1021;

    }

    public static final List<LogFormat> logMessageFormats = asList(
            new LogFormat(LogID.ONRECEIVE_SETBINDER_ERROR,
                    "Caller pid: %d setBinder() error.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.ONRECEIVE_GETBINDER_ERROR,
                    "Caller pid: %d getBinder() error.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.CALL_ON_EXTENDED_FW_CONNECTED,
                    "Caller pid: %d call onExtendedFwConnected(). serviceName: %s\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Service Name"))),
            new LogFormat(LogID.CALL_ON_ESM_CONNECTED,
                    "Caller pid: %d call onEsmConnected().\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.REG_ESM_BROADCASTRECEIVER_ENTER,
                    "Caller pid: %d enter registerEsmBroadcastReceiver().\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.REG_ESM_BROADCASTRECEIVER_EXIT,
                    "Caller pid: %d exit registerEsmBroadcastReceiver().\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.DISCONNECT_ENTER,
                    "Caller pid: %d enter disconnect().\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.DISCONNECT_EXIT,
                    "Caller pid: %d exit disconnect().\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.CONNECT_TO_ESM_ENTER,
                    "Caller pid: %d enter connectToEsm().\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.CONNECT_TO_ESM_EXIT,
                    "Caller pid: %d exit connectToEsm().\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_ENTER,
                    "Caller pid: %d enter connectToExtendedFw(). serviceName: %s\n",
                    Arrays.<DisplayType>asList(
                            new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Service Name"))),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_THREAD_EXIT,
                    "Caller pid: %d exit connectToExtendedFw() from ConnectThread case.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_SERVICE_EXIT,
                    "Caller pid: %d exit connectToExtendedFw() service name null.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.CONNECT_TO_EXTENDED_FW_BINDER_EXIT,
                    "Caller pid: %d exit connectToExtendedFw() mIBinderMap contains service.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.CONNECT_THREAD_IBINDER_NULL,
                    "Caller pid: %d connectThread iBinder is null.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.BROADCAST_ONRECEIVE_INTENT_NULL,
                    "Caller pid: %d BroadcastReceiver onReceive received intent from ESM is null.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.BROADCAST_ONRECEIVE_IBINDER_NULL,
                    "Caller pid: %d BroadcastReceiver onReceive received iBinder from ESM is null.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.BROADCAST_ONRECEIVE,
                    "Caller pid: %d enter BroadcastReceiver onReceive.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.BROADCAST_ONRECEIVE_EXIT,
                    "Caller pid: %d exit BroadcastReceiver onReceive.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.THREAD_SLEEP_FATAL_ERROR,
                    "Caller pid: %d Thread.sleep() error.\n",
                    Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
                        new LogFormat(LogID.ESM_REBOOT,
                    "Caller pid: %d BroadcastReceiver ESM was Rebooted \n",
                                      Arrays.<DisplayType>asList(new DisplayTypeDecInt("Caller pid"))),
            new LogFormat(LogID.EFW_REBOOT,
                    "Caller pid: %d BroadcastReceiver EFW was Rebooted, service: %s \n",
                          Arrays.<DisplayType>asList(
                                  new DisplayTypeDecInt("Caller pid"),
                            new DisplayTypeString(20, "Service")))
            );
}
