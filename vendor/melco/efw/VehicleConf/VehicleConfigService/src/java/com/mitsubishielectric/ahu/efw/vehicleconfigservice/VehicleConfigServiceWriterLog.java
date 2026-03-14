/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import java.util.List;

public final class VehicleConfigServiceWriterLog {

    public static final class LogID {
        public static final Integer ExceptionOnReceive = 1;
        public static final Integer Created = 2;
        public static final Integer Destroyed = 3;
        public static final Integer NotBindableService = 4;
        public static final Integer OnStartCommand = 5;
        public static final Integer ExceptionOnStartCommand = 6;
        public static final Integer RemoteExceptionStartComplete = 7;
        public static final Integer RemoteExceptionStopComplete = 8;
        public static final Integer RemoteExceptionRegisterService = 9;
        public static final Integer CallingProcess = 10;
        public static final Integer PermissionDenied = 11;
        public static final Integer OnAppStart = 12;
        public static final Integer OnAppRestart = 13;
        public static final Integer OnAppStop = 14;
        public static final Integer OnAppResume = 15;
        public static final Integer RemoteExceptionRestartComplete = 16;
        public static final Integer RemoteExceptionResumeComplete = 17;
        public static final Integer OnStartCommandWithParameters = 18;
        public static final Integer BcrOnReceive = 19;
        public static final Integer ServiceConnection = 20;
    }

    private static final int STR_MAX = 128;

    public static final List<LogFormat> logMessageFormats =
            asList(
                    new LogFormat(LogID.ExceptionOnReceive, "onReceive: Remote exception.\n"),
                    new LogFormat(LogID.Created, "onCreate()\n"),
                    new LogFormat(LogID.Destroyed, "onDestroy()\n"),
                    new LogFormat(LogID.NotBindableService, "Service not bindable\n"),
                    new LogFormat(LogID.OnStartCommand, "onStartCommand()\n"),
                    new LogFormat(
                            LogID.ExceptionOnStartCommand, "onStartCommand: Remote exception.\n"),
                    new LogFormat(
                            LogID.RemoteExceptionStartComplete,
                            "VehiclePowerServiceManager.notifyStartComplete: Remote exception.\n"),
                    new LogFormat(
                            LogID.RemoteExceptionStopComplete,
                            "VehiclePowerServiceManager.stopProcessingComplete: Remote exception.\n"),
                    new LogFormat(
                            LogID.RemoteExceptionRestartComplete,
                            "VehiclePowerServiceManager.restartComplete: Remote exception.\n"),
                    new LogFormat(
                            LogID.RemoteExceptionResumeComplete,
                            "VehiclePowerServiceManager.resumeComplete: Remote exception.\n"),
                    new LogFormat(
                            LogID.RemoteExceptionRegisterService,
                            "registerService: Remote exception.\n"),
                    new LogFormat(
                            LogID.CallingProcess,
                            "called by pid: %d, service: Writer.\n",
                            asList(new MLog.DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID.PermissionDenied,
                            "permission denied to call service: Writer. Caller pid: %d.\n",
                            asList(new MLog.DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(LogID.OnAppStart, "onAppStart\n"),
                    new LogFormat(LogID.OnAppRestart, "onAppRestart\n"),
                    new LogFormat(LogID.OnAppStop, "onAppStop\n"),
                    new LogFormat(LogID.OnAppResume, "onAppResume\n"),
                    new LogFormat(
                            LogID.OnStartCommandWithParameters,
                            "OnStartCommand: %s.\n",
                            asList(new MLog.DisplayTypeString(STR_MAX, "message"))),
                    new LogFormat(
                            LogID.BcrOnReceive,
                            "onReceive: %s.\n",
                            asList(new MLog.DisplayTypeString(STR_MAX, "message"))),
                    new LogFormat(
                            LogID.ServiceConnection,
                            "ServiceConnection: %s.\n",
                            asList(new MLog.DisplayTypeString(STR_MAX, "message"))));
}
