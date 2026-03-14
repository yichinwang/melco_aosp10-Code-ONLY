/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.usbcomplianceservice;

import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

public final class UsbComplianceServiceLog {

    public static final class LogID {
        public static final Integer OnReceiveBroadcast = 1;
        public static final Integer ExceptionPostDelayed = 2;
        public static final Integer Created = 3;
        public static final Integer Destroyed = 4;
        public static final Integer ExceptionVpsStartCompleteNotification = 5;
        public static final Integer ExceptionVpsStopCompleteNotification = 6;
        public static final Integer ExceptionRegisterService = 7;
        public static final Integer ExceptionOnStartCommand = 8;
        public static final Integer ExceptionIllegalArgumentShowPopup = 9;
        public static final Integer ExceptionRemoteShowPopup = 10;
        public static final Integer ErrorEvent = 11;
        public static final Integer ExceptionUnsupportedEncoding = 12;
        public static final Integer OnAppStart = 13;
        public static final Integer OnAppRestart = 14;
        public static final Integer OnAppStop = 15;
        public static final Integer OnAppResume = 16;
        public static final Integer OnStartCommand = 17;
        public static final Integer OnShowMessageNoPopup = 18;
        public static final Integer ExceptionVpsRestartCompleteNotification = 19;
        public static final Integer ExceptionVpsResumeCompleteNotification = 20;
        public static final Integer OnBinderESMSet = 21;
        public static final Integer OnBinderESMDied = 22;
        public static final Integer OnBinderVPSSet = 23;
        public static final Integer OnBinderVPSDied = 24;
        public static final Integer OnBinderPopupSet = 25;
        public static final Integer OnBinderPopupDied = 26;
    }

    public static final List<LogFormat> logMessageFormats = asList(
            new LogFormat(LogID.OnReceiveBroadcast,
                    "ExtSrvMgnBroadcastReceiver::onReceive() \n"),
            new LogFormat(LogID.ExceptionPostDelayed,
                    "CheckPopupServiceBinder::run(): Exception on postDelayed()\n"),
            new LogFormat(LogID.Created,
                    "onCreate()\n"),
            new LogFormat(LogID.Destroyed,
                    "onDestroy()\n"),
            new LogFormat(LogID.ExceptionVpsStartCompleteNotification,
                    "VehiclePowerServiceManager.notifyStartComplete: Remote exception.\n"),
            new LogFormat(LogID.ExceptionVpsStopCompleteNotification,
                    "VehiclePowerServiceManager.stopProcessingComplete: Remote exception.\n"),
            new LogFormat(LogID.ExceptionRegisterService,
                    "registerService(): Remote exception.\n"),
            new LogFormat(LogID.ExceptionOnStartCommand,
                    "onStartCommand(): Runtime exception.\n"),
            new LogFormat(LogID.ExceptionIllegalArgumentShowPopup,
                    "showPopup(): Illegal argument exception on PopupManager::show()\n"),
            new LogFormat(LogID.ExceptionRemoteShowPopup,
                    "showPopup(): Remote exception on PopupManager::show()\n"),
            new LogFormat(LogID.ErrorEvent,
                    "onErrorEvent(): Received error event\n"),
            new LogFormat(LogID.ExceptionUnsupportedEncoding,
                    "onErrorEvent(): Unsupported encoding exception\n"),
            new LogFormat(LogID.OnAppStart,
                    "onAppStart\n"),
            new LogFormat(LogID.OnAppRestart,
                    "onAppRestart\n"),
            new LogFormat(LogID.OnAppStop,
                    "onAppStop\n"),
            new LogFormat(LogID.OnAppResume,
                    "onAppResume\n"),
            new LogFormat(LogID.OnStartCommand,
                    "onStartCommand\n"),
            new LogFormat(LogID.OnShowMessageNoPopup,
                    "showMessage(): mPopupBinder = null\n"),
            new LogFormat(LogID.ExceptionVpsRestartCompleteNotification,
                    "VehiclePowerServiceManager.restartCompleteEfw: Remote exception.\n"),
            new LogFormat(LogID.ExceptionVpsResumeCompleteNotification,
                    "VehiclePowerServiceManager.resumeCompleteEfw: Remote exception.\n"),
            new LogFormat(LogID.OnBinderESMSet,
                    "onBinderESMSet\n"),
            new LogFormat(LogID.OnBinderESMDied,
                    "onBinderESMDied\n"),
            new LogFormat(LogID.OnBinderVPSSet,
                    "onBinderVPSSet\n"),
            new LogFormat(LogID.OnBinderVPSDied,
                    "onBinderVPSDied\n"),
            new LogFormat(LogID.OnBinderPopupSet,
                    "onBinderPopupSet\n"),
            new LogFormat(LogID.OnBinderPopupDied,
                    "onBinderPopupDied\n")
    );
}
