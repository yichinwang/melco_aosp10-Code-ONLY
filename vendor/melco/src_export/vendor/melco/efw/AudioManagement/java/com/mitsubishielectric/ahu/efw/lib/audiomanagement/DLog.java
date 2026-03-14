/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.support.annotation.IntDef;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @hide
 */
public final class DLog {

    private static final int EXCEPTION_LOG_LENGTH = 100;
    private static final String EXCEPTION_MSG_FORMAT = "%-" + EXCEPTION_LOG_LENGTH + "s";
    private static final String EXCEPTION_NULL_MSG = "Error. Exception is null";
    private static final String EXCEPTION_STACKTRACE_EMPTY_MSG =
            "Error. StackTrace is null or empty";

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({FUNC_ID_AUD_MODE_MGR, FUNC_ID_AUD_MIC_MGR, FUNC_ID_AUD_SIG_PROC_MGR,
            FUNC_ID_AUD_MODE_SRV, FUNC_ID_AUD_MIC_SRV, FUNC_ID_AUD_SIG_PROC_SRV})
    private @interface FuncId {
    }

    /**
     * FunctionID for manager part of AudioModeManager for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is using for binding Logdog output from
     * {@link AudioModeManager}
     * to AUD_SIG_PROC_MGR.LOG.
     */
    private static final int FUNC_ID_AUD_MODE_MGR = 1065;

    /**
     * FunctionID for manager part of AudioMicManager for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is using for binding Logdog output from
     * {@link AudioMicManager}
     * to AUD_MIC_MGR.LOG.
     */
    private static final int FUNC_ID_AUD_MIC_MGR = 1066;

    /**
     * FunctionID for manager part of AudioSignalProcessingService for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is using for binding Logdog output from
     * {@link AudioSignalProcessingService}
     * to AUD_SIG_PROC_MGR.LOG.
     */
    private static final int FUNC_ID_AUD_SIG_PROC_MGR = 1067;

    /**
     * FunctionID for service part of AudioModeService for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is using for binding Logdog output from
     * {@link AudioModeService},
     * {@link AudioModeConnector} and
     * {@link AudioStateMachine} to AUD_MODE_SRV.LOG.
     */
    private static final int FUNC_ID_AUD_MODE_SRV = 3000;

    /**
     * FunctionID for service part of AudioMicService for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is using for binding Logdog output from
     * {@link AudioMicService} to AUD_MIC_SRV.LOG.
     */
    private static final int FUNC_ID_AUD_MIC_SRV = 3001;

    /**
     * FunctionID for service part of AudioSignalProcessingService for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is using for binding Logdog output from
     * {@link AudioSignalProcessingServiceImpl}
     * to AUD_SIG_PROC_SRV.LOG.
     */
    private static final int FUNC_ID_AUD_SIG_PROC_SRV = 3002;

    /**
     * LogIDs for messaging from AudioMicService
     * {@link AudioMicService}.
     * Unique within FunctionID, used for binding data from AUD_MIC_SRV.LOG to LogViewer's output.
     * This numbers must be used in LogViewer's logformat AUD_MIC_SRV.csv.
     */

    //Log message: "resetCurrentMic()"
    public static final int LOG_ID_AUDIOMICSERVICE_1 = 0x1;
    //Log message: "isMicInUse()"
    public static final int LOG_ID_AUDIOMICSERVICE_3 = 0x3;
    //Log message: "mExtSrvMgnBroadcastReceiver.onReceive()"
    public static final int LOG_ID_AUDIOMICSERVICE_7 = 0x7;
    //Log message: "connectToVehiclePowerService()"
    public static final int LOG_ID_AUDIOMICSERVICE_14 = 0x14;
    //Log message: "Could not connect to VehiclePowerService"
    public static final int LOG_ID_AUDIOMICSERVICE_15 = 0x15;
    //Log message: "Couldnt subscripe to VehiclePowerService"
    public static final int LOG_ID_AUDIOMICSERVICE_16 = 0x16;
    //Log message: "onBind()"
    public static final int LOG_ID_AUDIOMICSERVICE_18 = 0x18;
    //Log message: "registerToExtendedServiceManager()"
    public static final int LOG_ID_AUDIOMICSERVICE_19 = 0x19;
    //Log message: "verifyAudioSourceId(): audioSourceId"
    public static final int LOG_ID_AUDIOMICSERVICE_20 = 0x20;
    //Log message: "verifyAudioSourceId(): isFound"
    public static final int LOG_ID_AUDIOMICSERVICE_21 = 0x21;
    //Log message: "requestMic(): ThreadId; curID; newID"
    public static final int LOG_ID_AUDIOMICSERVICE_22 = 0x22;
    //Log message: "EVENT_RELEASE_NOTIFICATION T="
    public static final int LOG_ID_AUDIOMICSERVICE_23 = 0x23;
    //Log message: "RemoteException in EVENT_RELEASE_NOTIFICATION"
    public static final int LOG_ID_AUDIOMICSERVICE_24 = 0x24;
    //Log message: "EVENT_GRANTED: threadId"
    public static final int LOG_ID_AUDIOMICSERVICE_25 = 0x25;
    //Log message: "RemoteException in EVENT_GRANTED"
    public static final int LOG_ID_AUDIOMICSERVICE_26 = 0x26;
    //Log message: "EVENT_NOT_GRANTED: threadId"
    public static final int LOG_ID_AUDIOMICSERVICE_27 = 0x27;
    //Log message: "RemoteException in EVENT_NOT_GRANTED"
    public static final int LOG_ID_AUDIOMICSERVICE_28 = 0x28;
    //Log message: "The same requester of Mic: threadId"
    public static final int LOG_ID_AUDIOMICSERVICE_29 = 0x29;
    //Log message: "EVENT_GRANTED: threadId"
    public static final int LOG_ID_AUDIOMICSERVICE_30 = 0x30;
    //Log message: "RemoteException in EVENT_GRANTED"
    public static final int LOG_ID_AUDIOMICSERVICE_31 = 0x31;
    //Log message: "EVENT_ERROR: threadId"
    public static final int LOG_ID_AUDIOMICSERVICE_32 = 0x32;
    //Log message: "Exception in EVENT_ERROR"
    public static final int LOG_ID_AUDIOMICSERVICE_33 = 0x33;
    //Log message: "rmBinder.releaseMic(): threadId; Id"
    public static final int LOG_ID_AUDIOMICSERVICE_34 = 0x34;
    //Log message: "releaseMic, from listener which not using mic: threadId"
    public static final int LOG_ID_AUDIOMICSERVICE_35 = 0x35;
    //Log message: "release unused mic: threadId"
    public static final int LOG_ID_AUDIOMICSERVICE_36 = 0x36;
    //Log message: "onAppStart()"
    public static final int LOG_ID_AUDIOMICSERVICE_37 = 0x37;
    //Log message: "onAppRestart()"
    public static final int LOG_ID_AUDIOMICSERVICE_38 = 0x38;
    //Log message: "onAppStop()"
    public static final int LOG_ID_AUDIOMICSERVICE_39 = 0x39;
    //Log message: "Couldn't send stopProcessingComplete to VPS"
    public static final int LOG_ID_AUDIOMICSERVICE_40 = 0x40;
    //Log message: "onAppResume()"
    public static final int LOG_ID_AUDIOMICSERVICE_41 = 0x41;
    //Log message: "AudioMicService not have IBinder instance of Extended Service Manager in intent"
    public static final int LOG_ID_AUDIOMICSERVICE_42 = 0x42;
    //Log message: "Invalid intent in ESM BroadcastReceiver"
    public static final int LOG_ID_AUDIOMICSERVICE_43 = 0x43;
    //Log message: "RemoteException in dispatchReleaseMic TRANSIENT"
    public static final int LOG_ID_AUDIOMICSERVICE_44 = 0x44;
    //Log message: "RemoteException in dispatchReleaseMic PERMANENT"
    public static final int LOG_ID_AUDIOMICSERVICE_45 = 0x45;
    //Log message: "SetTransient"
    public static final int LOG_ID_AUDIOMICSERVICE_46 = 0x46;
    //Log message: "Id is not allowed to be transient"
    public static final int LOG_ID_AUDIOMICSERVICE_47 = 0x47;
    //Log message: "Set hfp_start to"
    public static final int LOG_ID_AUDIOMICSERVICE_48 = 0x48;
    //Log message: "Mic is in use, wait for the mic to release"
    public static final int LOG_ID_AUDIOMICSERVICE_49 = 0x49;
    //Log message: "InterruptException during mic waiting"
    public static final int LOG_ID_AUDIOMICSERVICE_50 = 0x50;
    //Log message: "Timeout waiting for mic release"
    public static final int LOG_ID_AUDIOMICSERVICE_51 = 0x51;
    /**
     * LogIDs for messaging AudioModeConnector
     * {@link AudioModeConnector}.
     * Unique within FunctionID, used for binding data from AUD_MODE_SRV.LOG to LogViewer's output.
     * This number must be used in LogViewer's logformat AUD_MODE_SRV.csv.
     */

    //Log message: "startConnector()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1001 = 0x1001;
    //Log message: "addListener()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1002 = 0x1002;
    //Log message: "runCmd()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1003 = 0x1003;
    //Log message: "runCmd().msgObject = null"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1004 = 0x1004;
    //Log message: "Action is not required for SrcId"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1005 = 0x1005;
    //Log message: "sourceChangeStart()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1006 = 0x1006;
    //Log message: "sourceChangeEnd()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1007 = 0x1007;
    //Log message: "interruptStart()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1008 = 0x1008;
    //Log message: "interruptStop()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1009 = 0x1009;
    //Log message: "interruptCancel()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1010 = 0x1010;
    //Log message: "onAudioModeOn()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1011 = 0x1011;
    //Log message: "on3rdPartyFocusRequest()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1012 = 0x1012;
    //Log message: "on3rdPartyFocusAbandon()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1013 = 0x1013;
    //Log message: "getNextEntertainmentPriority()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1014 = 0x1014;
    //Log message: "Next entertainment:"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1015 = 0x1015;
    //Log message: "sourceChangeRequest():"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1016 = 0x1016;
    //Log message: "onSourceChangeStart()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1017 = 0x1017;
    //Log message: "onPathChangeFinish()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1018 = 0x1018;
    //Log message: "reasonForRequestType()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1019 = 0x1019;
    //Log message: "getCurrentReasonInfo()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1025 = 0x1025;
    //Log message: "doActions()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1027 = 0x1027;
    //Log message: "doActions()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1028 = 0x1028;
    //Log message: "=========== retAction Dump"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1030 = 0x1030;
    //Log message: "retAction: SourceId; Changed; newStatus"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1031 = 0x1031;
    //Log message: "getSequenceNumber(): mSequenceNumber"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1032 = 0x1032;
    //Log message: "onAudioModeOff()"
    public static final int LOG_ID_AUDIOMODECONNECTOR_1033 = 0x1033;
    // onAudioModeOff(): InformationSequenceProcessor complete
    public static final int LOG_ID_AUDIOMODECONNECTOR_1034 = 0x1034;
    //Log message: setLastAudioSourceId()
    public static final int LOG_ID_AUDIOMODECONNECTOR_1035 = 0x1035;
    //Log message: current audio mode is equal to the requested mode: off
    public static final int LOG_ID_AUDIOMODECONNECTOR_1036 = 0x1036;
    //Log message: current audio mode is equal to the requested mode: on
    public static final int LOG_ID_AUDIOMODECONNECTOR_1037 = 0x1037;
    //Log message: current audio mode is equal to the requested mode: on(Not start Entertainment)
    public static final int LOG_ID_AUDIOMODECONNECTOR_1038 = 0x1038;
    // updateAudioPath()
    public static final int LOG_ID_AUDIOMODECONNECTOR_1039 = 0x1039;
    // updateAudioPath(): InformationSequenceProcessor complete
    public static final int LOG_ID_AUDIOMODECONNECTOR_1040 = 0x1040;
    //Log message: updateConnectorAfterCpuComRestart()
    public static final int LOG_ID_AUDIOMODECONNECTOR_1041 = 0x1041;
    //Log message: onRequestEntertainmentMuteControl(): MuteState
    public static final int LOG_ID_AUDIOMODECONNECTOR_1042 = 0x1042;
    //Log message: Start interrupt during Reverse Mute
    public static final int LOG_ID_AUDIOMODECONNECTOR_1043 = 0x1043;
    //Log message: interruptStartInReverseMute Deny Vr request
    public static final int LOG_ID_AUDIOMODECONNECTOR_1044 = 0x1044;
    //Log message: interruptStartInReverseMute Siri Vr request
    public static final int LOG_ID_AUDIOMODECONNECTOR_1045 = 0x1045;
    //Log message: updateAudioPath(): SourceChangeSequenceProcessor complete
    public static final int LOG_ID_AUDIOMODECONNECTOR_1046 = 0x1046;

    /**
     * LogIDs for messaging AudioModeService
     * {@link AudioModeService}.
     * Unique within FunctionID, used for binding data from AUD_MODE_SRV.LOG to LogViewer's output.
     * This number must be used in LogViewer's logformat AUD_MODE_SRV.csv.
     */

    //Log message: "onServiceConnected()"
    public static final int LOG_ID_AUDIOMODESERVICE_2001 = 0x2001;
    //Log message: "ESM binder = null"
    public static final int LOG_ID_AUDIOMODESERVICE_2002 = 0x2002;
    //Log message: "ESM connected"
    public static final int LOG_ID_AUDIOMODESERVICE_2003 = 0x2003;
    //Log message: "onServiceDisconnected()"
    public static final int LOG_ID_AUDIOMODESERVICE_2004 = 0x2004;
    //Log message: "onCreate()"
    public static final int LOG_ID_AUDIOMODESERVICE_2005 = 0x2005;
    //Log message: "onStartCommand()"
    public static final int LOG_ID_AUDIOMODESERVICE_2006 = 0x2006;
    /* Log message: "AudioModeService not have IBinder instance of Extended Service Manager in
        intent" */
    public static final int LOG_ID_AUDIOMODESERVICE_2007 = 0x2007;
    //Log message: "onRegisteredToExtendedServiceManager()"
    public static final int LOG_ID_AUDIOMODESERVICE_2008 = 0x2008;
    //Log message: "connectToCpuComService()"
    public static final int LOG_ID_AUDIOMODESERVICE_2009 = 0x2009;
    //Log message: "Couldn't connect to CpuComService"
    public static final int LOG_ID_AUDIOMODESERVICE_2010 = 0x2010;
    //Log message: "connectToVehiclePowerService()"
    public static final int LOG_ID_AUDIOMODESERVICE_2011 = 0x2011;
    //Log message: "Couldn't connect to VehiclePowerService"
    public static final int LOG_ID_AUDIOMODESERVICE_2012 = 0x2012;
    //Log message: "Couldn't subscripe to VehiclePowerService"
    public static final int LOG_ID_AUDIOMODESERVICE_2013 = 0x2013;
    //Log message: "Connecting to the VehicleConfigManager"
    public static final int LOG_ID_AUDIOMODESERVICE_2014 = 0x2014;
    //Log message: "Couldn't connect to VehicleConfigManager"
    public static final int LOG_ID_AUDIOMODESERVICE_2015 = 0x2015;
    //Log message: "coldboot()"
    public static final int LOG_ID_AUDIOMODESERVICE_2016 = 0x2016;
    //Log message: "shutdown()"
    public static final int LOG_ID_AUDIOMODESERVICE_2017 = 0x2017;
    //Log message: "Send cmd: AUDIO_MODE_MANAGER_STOP"
    public static final int LOG_ID_AUDIOMODESERVICE_2018 = 0x2018;
    //Log message: "restart()"
    public static final int LOG_ID_AUDIOMODESERVICE_2019 = 0x2019;
    //Log message: "resume()"
    public static final int LOG_ID_AUDIOMODESERVICE_2020 = 0x2020;
    //Log message: "lastAudioProcessing()"
    public static final int LOG_ID_AUDIOMODESERVICE_2021 = 0x2021;
    //Log message: "InterruptedException from lastAudioProcessing()"
    public static final int LOG_ID_AUDIOMODESERVICE_2022 = 0x2022;
    //Log message: "lastAudioProcessing(): audioMode; signalSourceStatus"
    public static final int LOG_ID_AUDIOMODESERVICE_2023 = 0x2023;
    //Log message: "Unknown audioMode: mode"
    public static final int LOG_ID_AUDIOMODESERVICE_2024 = 0x2024;
    //Log message: "response is null"
    public static final int LOG_ID_AUDIOMODESERVICE_2025 = 0x2025;
    //Log message: "onBind()"
    public static final int LOG_ID_AUDIOMODESERVICE_2027 = 0x2027;
    //Log message: "registerToExtendedServiceManager()"
    public static final int LOG_ID_AUDIOMODESERVICE_2028 = 0x2028;
    //Log message: "subscribeToVCpuResponses()"
    public static final int LOG_ID_AUDIOMODESERVICE_2029 = 0x2029;
    //Log message: "CpuComm onError callback error"
    public static final int LOG_ID_AUDIOMODESERVICE_2030 = 0x2030;
    //Log message: "doAction() from AudioModeConnector"
    public static final int LOG_ID_AUDIOMODESERVICE_2032 = 0x2032;
    //Log message: "notifyAudioSourceStateListeners() from AudioModeConnector."
    public static final int LOG_ID_AUDIOMODESERVICE_2034 = 0x2034;
    //Log message: "RemoteException on notifyAudioSourceStateListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2035 = 0x2035;
    //Log message: "onReceiveCmd() from CpuCom"
    public static final int LOG_ID_AUDIOMODESERVICE_2036 = 0x2036;
    //Log message: "requestLastAudio()"
    public static final int LOG_ID_AUDIOMODESERVICE_2037 = 0x2037;
    //Log message: "InterruptedException on requestLastAudio()"
    public static final int LOG_ID_AUDIOMODESERVICE_2038 = 0x2038;
    //Log message: "RemoteException in requestLastAudio()"
    public static final int LOG_ID_AUDIOMODESERVICE_2039 = 0x2039;
    //Log message: "requestChangeVolume()"
    public static final int LOG_ID_AUDIOMODESERVICE_2040 = 0x2040;
    //Log message: "mBinder.requestVolume()"
    public static final int LOG_ID_AUDIOMODESERVICE_2041 = 0x2041;
    //Log message: "InterruptedException on requestVolume()"
    public static final int LOG_ID_AUDIOMODESERVICE_2042 = 0x2042;
    //Log message: "RemoteException on requestVolume()"
    public static final int LOG_ID_AUDIOMODESERVICE_2043 = 0x2043;
    //Log message: "registerOnVolumeChangeListenerCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_2044 = 0x2044;
    //Log message: "requestAudioSetting()"
    public static final int LOG_ID_AUDIOMODESERVICE_2045 = 0x2045;
    //Log message: "InterruptedException in requestAudioSettingFromVCPU()"
    public static final int LOG_ID_AUDIOMODESERVICE_2046 = 0x2046;
    //Log message: "AudioSettingNotification received"
    public static final int LOG_ID_AUDIOMODESERVICE_2047 = 0x2047;
    //Log message: "RemoteException on requestAudioSetting()"
    public static final int LOG_ID_AUDIOMODESERVICE_2049 = 0x2049;
    //Log message: "requestConfirmationPlayTone()"
    public static final int LOG_ID_AUDIOMODESERVICE_2050 = 0x2050;
    //Log message: "requestChangeAudioSetting()"
    public static final int LOG_ID_AUDIOMODESERVICE_2052 = 0x2052;
    //Log message: "IllegalArgumentException on AudioSettingControlRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_2053 = 0x2053;
    //Log message: "RemoteException in calling callback"
    public static final int LOG_ID_AUDIOMODESERVICE_2054 = 0x2054;
    //Log message: "InterruptedException on requestChangeAudioSetting()"
    public static final int LOG_ID_AUDIOMODESERVICE_2055 = 0x2055;
    //Log message: "AudioSettingNotification received"
    public static final int LOG_ID_AUDIOMODESERVICE_2056 = 0x2056;
    //Log message: "Timeout for AudioSettingNotification"
    public static final int LOG_ID_AUDIOMODESERVICE_2057 = 0x2057;
    //Log message: "RemoteException on requestChangeAudioSetting()"
    public static final int LOG_ID_AUDIOMODESERVICE_2058 = 0x2058;
    //Log message: "requestAudioModeState()"
    public static final int LOG_ID_AUDIOMODESERVICE_2063 = 0x2063;
    //Log message: "InterruptedException from requestAudioModeState()"
    public static final int LOG_ID_AUDIOMODESERVICE_2064 = 0x2064;
    //Log message: "RemoteException from requestAudioModeState()"
    public static final int LOG_ID_AUDIOMODESERVICE_2065 = 0x2065;
    //Log message: "requestSourceChangeStart()"
    public static final int LOG_ID_AUDIOMODESERVICE_2066 = 0x2066;
    //Log message: "create new source change request"
    public static final int LOG_ID_AUDIOMODESERVICE_2067 = 0x2067;
    //Log message: "source change Done ID"
    public static final int LOG_ID_AUDIOMODESERVICE_2068 = 0x2068;
    //Log message: "Already allocated source Id"
    public static final int LOG_ID_AUDIOMODESERVICE_2069 = 0x2069;
    //Log message: "requestSourceChangeEnd()"
    public static final int LOG_ID_AUDIOMODESERVICE_2070 = 0x2070;
    //Log message: "Releasing not requested or already released Ent id"
    public static final int LOG_ID_AUDIOMODESERVICE_2071 = 0x2071;
    //Log message: "startInterrupt()"
    public static final int LOG_ID_AUDIOMODESERVICE_2072 = 0x2072;
    //Log message: "startInterrupt() finished for sourceId"
    public static final int LOG_ID_AUDIOMODESERVICE_2074 = 0x2074;
    //Log message: "Allocating of already allocated Information source"
    public static final int LOG_ID_AUDIOMODESERVICE_2075 = 0x2075;
    //Log message: "stopInterrupt()"
    public static final int LOG_ID_AUDIOMODESERVICE_2076 = 0x2076;
    //Log message: "STOP INTERRUPT ->: audioSourceId"
    public static final int LOG_ID_AUDIOMODESERVICE_2077 = 0x2077;
    //Log message: "STOP INTERRUPT <-: audioSourceId"
    public static final int LOG_ID_AUDIOMODESERVICE_2078 = 0x2078;
    //Log message: "Releasing of not requested or already released Information source:
    // audioSourceId"
    public static final int LOG_ID_AUDIOMODESERVICE_2079 = 0x2079;
    //Log message: "cancelInterrupt(): priorityType"
    public static final int LOG_ID_AUDIOMODESERVICE_2080 = 0x2080;
    //Log message: "requestChangeEntertainmentMute()"
    public static final int LOG_ID_AUDIOMODESERVICE_2082 = 0x2082;
    //Log message: "requestMuteState()"
    public static final int LOG_ID_AUDIOMODESERVICE_2083 = 0x2083;
    //Log message: "InterruptedException on requestMuteState()"
    public static final int LOG_ID_AUDIOMODESERVICE_2084 = 0x2084;
    //Log message: "RemoteException on requestMuteState()"
    public static final int LOG_ID_AUDIOMODESERVICE_2085 = 0x2085;
    //Log message: "registerOnEntertainmentMuteStateChangeCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_2086 = 0x2086;
    //Log message: "requestEntertainmentAndInformationAlertsPlay(): type"
    public static final int LOG_ID_AUDIOMODESERVICE_2090 = 0x2090;
    //Log message: "setArbitrationTableCondition(): Cur; New; Condition"
    public static final int LOG_ID_AUDIOMODESERVICE_2091 = 0x2091;
    //Log message: "getArbitrationTableCondition(): Cur; New"
    public static final int LOG_ID_AUDIOMODESERVICE_2092 = 0x2092;
    //Log message: "Arbitration condition: condition"
    public static final int LOG_ID_AUDIOMODESERVICE_2093 = 0x2093;
    //Log message: "registerOnAudioSourceStateListenerCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_2094 = 0x2094;
    //Log message: "getAudioSourceStateInfo()"
    public static final int LOG_ID_AUDIOMODESERVICE_2095 = 0x2095;
    //Log message: "onAppStart()"
    public static final int LOG_ID_AUDIOMODESERVICE_2096 = 0x2096;
    //Log message: "onAppRestart()"
    public static final int LOG_ID_AUDIOMODESERVICE_2097 = 0x2097;
    //Log message: "onAppStop()"
    public static final int LOG_ID_AUDIOMODESERVICE_2098 = 0x2098;
    //Log message: "RemoteException in onAppStop()"
    public static final int LOG_ID_AUDIOMODESERVICE_2099 = 0x2099;
    //Log message: "onAppResume()"
    public static final int LOG_ID_AUDIOMODESERVICE_2100 = 0x2100;
    //Log message: "runRequest()"
    public static final int LOG_ID_AUDIOMODESERVICE_2103 = 0x2103;
    //Log message: "requestSignalSourceActive()"
    public static final int LOG_ID_AUDIOMODESERVICE_2104 = 0x2104;
    //Log message: "requestSignalSourceInactive()"
    public static final int LOG_ID_AUDIOMODESERVICE_2105 = 0x2105;
    //Log message: "requestConfTonePlayStart():"
    public static final int LOG_ID_AUDIOMODESERVICE_2106 = 0x2106;
    //Log message: "requestConfTonePlayStop()"
    public static final int LOG_ID_AUDIOMODESERVICE_2107 = 0x2107;
    //Log message: "requestAlertPlayStart()"
    public static final int LOG_ID_AUDIOMODESERVICE_2108 = 0x2108;
    //Log message: "requestAlertPlayStop()"
    public static final int LOG_ID_AUDIOMODESERVICE_2109 = 0x2109;
    //Log message: "requestStopAll()"
    public static final int LOG_ID_AUDIOMODESERVICE_2110 = 0x2110;
    //Log message: "requestAudioModeOff()"
    public static final int LOG_ID_AUDIOMODESERVICE_2111 = 0x2111;
    //Log message: "requestAudioModeOn()"
    public static final int LOG_ID_AUDIOMODESERVICE_2112 = 0x2112;
    //Log message: "requestAudioModeOnNotStartEntertainment()"
    public static final int LOG_ID_AUDIOMODESERVICE_2113 = 0x2113;
    //Log message: "requestAudioFocus()"
    public static final int LOG_ID_AUDIOMODESERVICE_2114 = 0x2114;
    //Log message: "abandonAudioFocus()"
    public static final int LOG_ID_AUDIOMODESERVICE_2115 = 0x2115;
    //Log message: "Abandoning audioSource"
    public static final int LOG_ID_AUDIOMODESERVICE_2116 = 0x2116;
    //Log message: "Ignoring abandonAudioFocus from unknown client"
    public static final int LOG_ID_AUDIOMODESERVICE_2117 = 0x2117;
    //Log message: "notifyVolumeChangeListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2118 = 0x2118;
    //Log message: "RemoteException on notifyVolumeChangeListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2119 = 0x2119;
    //Log message: "notifyMuteStateListeners(): MuteState"
    public static final int LOG_ID_AUDIOMODESERVICE_2120 = 0x2120;
    //Log message: "RemoteException in notifyMuteStateListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2121 = 0x2121;
    //Log message: "getPattern()"
    public static final int LOG_ID_AUDIOMODESERVICE_2122 = 0x2122;
    //Log message: "getAddress(): address"
    public static final int LOG_ID_AUDIOMODESERVICE_2125 = 0x2125;
    //Log message: "getAddress()"
    public static final int LOG_ID_AUDIOMODESERVICE_2126 = 0x2126;
    //Log message: "settingPatternTwo()"
    public static final int LOG_ID_AUDIOMODESERVICE_2127 = 0x2127;
    //Log message: "setupRoutingSettings()"
    public static final int LOG_ID_AUDIOMODESERVICE_2128 = 0x2128;
    //Log message: "setupRoutingSettings(). Can't get audio manager"
    public static final int LOG_ID_AUDIOMODESERVICE_2129 = 0x2129;
    //Log message: "setupRoutingSettings(). No output device available"
    public static final int LOG_ID_AUDIOMODESERVICE_2130 = 0x2130;
    //Log message: "setupRoutingSettings() pattern 1"
    public static final int LOG_ID_AUDIOMODESERVICE_2131 = 0x2131;
    //Log message: "setupRoutingSettings() pattern 2"
    public static final int LOG_ID_AUDIOMODESERVICE_2132 = 0x2132;
    //Log message: "getSignalSourceState()"
    public static final int LOG_ID_AUDIOMODESERVICE_2133 = 0x2133;
    //Log message: "InterruptedException on getSignalSourceState"
    public static final int LOG_ID_AUDIOMODESERVICE_2134 = 0x2134;
    //Log message: "Timeout of SignalSourceStateGettingResponse"
    public static final int LOG_ID_AUDIOMODESERVICE_2135 = 0x2135;
    //Log message: "onSignalSourceStateChanged(): state"
    public static final int LOG_ID_AUDIOMODESERVICE_2136 = 0x2136;
    //Log message: "onReceive() broadcast intent"
    public static final int LOG_ID_AUDIOMODESERVICE_2137 = 0x2137;
    //Log message: "RemoteException in onReceive()"
    public static final int LOG_ID_AUDIOMODESERVICE_2138 = 0x2138;
    //Log message: "Confirmation tone type doesn't exist: type"
    public static final int LOG_ID_AUDIOMODESERVICE_2139 = 0x2139;
    //Log message: "unlockEntertainmentAndInformationAlerts()"
    public static final int LOG_ID_AUDIOMODESERVICE_2140 = 0x2140;
    //Log message: "playConfirmationTone(): type"
    public static final int LOG_ID_AUDIOMODESERVICE_2141 = 0x2141;
    //Log message: "playAlert(): type"
    public static final int LOG_ID_AUDIOMODESERVICE_2143 = 0x2143;
    //Log message: "getActiveSources()"
    public static final int LOG_ID_AUDIOMODESERVICE_2145 = 0x2145;
    //Log message: "onAudioFocusRequest()"
    public static final int LOG_ID_AUDIOMODESERVICE_2146 = 0x2146;
    //Log message: "onAudioFocusRequest(): AudioFocusInfo == null"
    public static final int LOG_ID_AUDIOMODESERVICE_2147 = 0x2147;
    //Log message: "onAudioFocusRequest(): AudioFocusInfo"
    public static final int LOG_ID_AUDIOMODESERVICE_2148 = 0x2148;
    //Log message: "Ignoring onAudioFocusRequest from system package"
    public static final int LOG_ID_AUDIOMODESERVICE_2149 = 0x2149;
    //Log message: "Ignoring onAudioFocusRequest with AUDIOFOCUS_NONE"
    public static final int LOG_ID_AUDIOMODESERVICE_2150 = 0x2150;
    //Log message: "onAudioFocusAbandon()"
    public static final int LOG_ID_AUDIOMODESERVICE_2151 = 0x2151;
    //Log message: "onAudioFocusAbandon(): AudioFocusInfo == null"
    public static final int LOG_ID_AUDIOMODESERVICE_2152 = 0x2152;
    //Log message: "onAudioFocusAbandon(): AudioFocusInfo"
    public static final int LOG_ID_AUDIOMODESERVICE_2153 = 0x2153;
    //Log message: "Ignoring onAudioFocusAbandon from system package"
    public static final int LOG_ID_AUDIOMODESERVICE_2154 = 0x2154;
    //Log message: "shouldIgnoreAudioFocusFromPackage(): packageName"
    public static final int LOG_ID_AUDIOMODESERVICE_2155 = 0x2155;
    //Log message: "routeForUsage()"
    public static final int LOG_ID_AUDIOMODESERVICE_2156 = 0x2156;
    //Log message: "Current pattern"
    public static final int LOG_ID_AUDIOMODESERVICE_2157 = 0x2157;
    //Log message: "audioSourceIdForFocusInfo()"
    public static final int LOG_ID_AUDIOMODESERVICE_2158 = 0x2158;
    //Log message: "Current route"
    public static final int LOG_ID_AUDIOMODESERVICE_2159 = 0x2159;
    //Log message: "notifyAudioFocusResult()"
    public static final int LOG_ID_AUDIOMODESERVICE_2160 = 0x2160;
    //Log message: "notifyAudioFocusChange()"
    public static final int LOG_ID_AUDIOMODESERVICE_2161 = 0x2161;
    //Log message: "do3rdPartyAppAction()"
    public static final int LOG_ID_AUDIOMODESERVICE_2162 = 0x2162;
    //Log message: "unregisterOnEntertainmentMuteStateChangeCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_2163 = 0x2163;
    //Log message: "requestChangeRingtoneMute()"
    public static final int LOG_ID_AUDIOMODESERVICE_2164 = 0x2164;
    //Log message: "notifyRingtoneMuteStateChangeListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2165 = 0x2165;
    //Log message: "RemoteException on notifyRingtoneMuteStateChangeListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2166 = 0x2166;
    //Log message: "VCPU cmd is not belong to audio"
    public static final int LOG_ID_AUDIOMODESERVICE_2167 = 0x2167;
    //Log message: "NumberFormatException on getAddress()"
    public static final int LOG_ID_AUDIOMODESERVICE_2168 = 0x2168;
    //Log message: "requestIgnoringVolumeChange()"
    public static final int LOG_ID_AUDIOMODESERVICE_2169 = 0x2169;
    //Log message: "InterruptedException on requestIgnoringVolumeChange()"
    public static final int LOG_ID_AUDIOMODESERVICE_2170 = 0x2170;
    //Log message: "SignalSourceStateGettingResponse received"
    public static final int LOG_ID_AUDIOMODESERVICE_2171 = 0x2171;
    //Log message: "Timeout waiting for SignalSourceStateGettingResponse"
    public static final int LOG_ID_AUDIOMODESERVICE_2172 = 0x2172;
    //Log message: "RemoteException on requestIgnoringVolumeChange()"
    public static final int LOG_ID_AUDIOMODESERVICE_2173 = 0x2173;
    //Log message: "unregisterOnAudioSourceStateListenerCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_2174 = 0x2174;
    //Log message: "registerOnRingtoneMuteStateListenerCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_2175 = 0x2175;
    //Log message: "unregisterOnRingtoneMuteStateListenerCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_2176 = 0x2176;
    //Log message: "RemoteException on requestRingtoneMuteStateChangeOff()"
    public static final int LOG_ID_AUDIOMODESERVICE_2177 = 0x2177;
    //Log message: "requestRingtoneMuteStateChangeOff()"
    public static final int LOG_ID_AUDIOMODESERVICE_2178 = 0x2178;
    //Log message: "registerAudioCallback() for Entertainment"
    public static final int LOG_ID_AUDIOMODESERVICE_2179 = 0x2179;
    //Log message: "registerAudioCallback() for Information"
    public static final int LOG_ID_AUDIOMODESERVICE_2180 = 0x2180;
    //Log message: "registerAudioCallback() for Ent(TA)"
    public static final int LOG_ID_AUDIOMODESERVICE_2181 = 0x2181;
    //Log message: "sendCallbackForEntertainmentSource()"
    public static final int LOG_ID_AUDIOMODESERVICE_2182 = 0x2182;
    //Log message: "sendCallbackForInformationSource()"
    public static final int LOG_ID_AUDIOMODESERVICE_2183 = 0x2183;
    //Log message: "sendCallbackForTASource()"
    public static final int LOG_ID_AUDIOMODESERVICE_2184 = 0x2184;
    //Log message: "Callbacks not registered"
    public static final int LOG_ID_AUDIOMODESERVICE_2185 = 0x2185;
    //Log message: "sendCallbackForEntertainmentSource(). Callback list in null"
    public static final int LOG_ID_AUDIOMODESERVICE_2186 = 0x2186;
    //Log message: "RemoteException in sendCallbackForEntertainmentSource()"
    public static final int LOG_ID_AUDIOMODESERVICE_2187 = 0x2187;
    //Log message: "sendCallbackForInformationSource(). Callback list in null"
    public static final int LOG_ID_AUDIOMODESERVICE_2188 = 0x2188;
    //Log message: "RemoteException in sendCallbackForEntertainmentSource()"
    public static final int LOG_ID_AUDIOMODESERVICE_2189 = 0x2189;
    //Log message: "sendCallbackForTASource(). Callback list in null"
    public static final int LOG_ID_AUDIOMODESERVICE_2190 = 0x2190;
    //Log message: "RemoteException in sendCallbackForTASource()"
    public static final int LOG_ID_AUDIOMODESERVICE_2191 = 0x2191;
    //Log message: "notifyAudioModeState change audio state to"
    public static final int LOG_ID_AUDIOMODESERVICE_2192 = 0x2192;
    //Log message: "illigal state for AudioMode"
    public static final int LOG_ID_AUDIOMODESERVICE_2193 = 0x2193;
    //Log message: "requestTACancel()"
    public static final int LOG_ID_AUDIOMODESERVICE_2194 = 0x2194;
    //Log message: "no active TA sources"
    public static final int LOG_ID_AUDIOMODESERVICE_2195 = 0x2195;
    //Log message: "requestAudioSettingFromVCPU()"
    public static final int LOG_ID_AUDIOMODESERVICE_2196 = 0x2196;
    //Log message: "TimeoutException in requestAudioSettingFromVCPU()"
    public static final int LOG_ID_AUDIOMODESERVICE_2197 = 0x2197;
    //Log message: "RemoteException on cancelEntertainmentRequest()"
    public static final int LOG_ID_AUDIOMODESERVICE_2198 = 0x2198;
    //Log message: "AMM is not started, request ignored!"
    public static final int LOG_ID_AUDIOMODESERVICE_2199 = 0x2199;
    //Log message: "RemoteException"
    public static final int LOG_ID_AUDIOMODESERVICE_219A = 0x219A;
    //Log message: "unblockResponseQueues()"
    public static final int LOG_ID_AUDIOMODESERVICE_219B = 0x219B;
    //Log message: "setAudioModeManagerStarted()"
    public static final int LOG_ID_AUDIOMODESERVICE_219C = 0x219C;
    //Log message: "doAction ignored - AMM not started"
    public static final int LOG_ID_AUDIOMODESERVICE_219D = 0x219D;
    //Log message: "Invalid mute action"
    public static final int LOG_ID_AUDIOMODESERVICE_219E = 0x219E;
    //Log message: "Invalid intent in ESM BroadcastReceiver"
    public static final int LOG_ID_AUDIOMODESERVICE_219F = 0x219F;
    //Log message: "registerOnSignalSourceNotification"
    public static final int LOG_ID_AUDIOMODESERVICE_21A0 = 0x21A0;
    //Log message: "registerOnConfirmationToneNotification"
    public static final int LOG_ID_AUDIOMODESERVICE_21A1 = 0x21A1;
    //Log message: "registerOnAlertNotification"
    public static final int LOG_ID_AUDIOMODESERVICE_21A2 = 0x21A2;
    //Log message: "RemoteException in notifySignalSourceStatusListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_21A3 = 0x21A3;
    //Log message: "RemoteException in notifyConfirmationToneStatusListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_21A4 = 0x21A4;
    //Log message: "RemoteException in notifyAlertStatusListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_21A5 = 0x21A5;
    //Log message: "Invalid intent in FW Services BroadcastReceiver"
    public static final int LOG_ID_AUDIOMODESERVICE_21A6 = 0x21A6;
    //Log message: "CpuComManager binder updated"
    public static final int LOG_ID_AUDIOMODESERVICE_21A7 = 0x21A7;
    //Log message: "registerAudioDeviceCallback(). Can't get audio manager"
    public static final int LOG_ID_AUDIOMODESERVICE_21A8 = 0x21A8;
    //Log message: "updateRoutingSettings(). Audio policy is not configured. Skip updating"
    public static final int LOG_ID_AUDIOMODESERVICE_21A9 = 0x21A9;
    //Log message: "updateRoutingSettings(). Can't get audio manager"
    public static final int LOG_ID_AUDIOMODESERVICE_21AA = 0x21AA;
    //Log message: "registerAudioDeviceCallback()"
    public static final int LOG_ID_AUDIOMODESERVICE_21AB = 0x21AB;
    //Log message: "updateRoutingSettings()"
    public static final int LOG_ID_AUDIOMODESERVICE_21AC = 0x21AC;
    //Log message: "AudioModeServiceDeviceCallback.onAudioDevicesAdded()"
    public static final int LOG_ID_AUDIOMODESERVICE_21AD = 0x21AD;
    //Log message: "AudioModeServiceDeviceCallback.onAudioDevicesRemoved()"
    public static final int LOG_ID_AUDIOMODESERVICE_21AE = 0x21AE;
    //Log message: "requestForceSourceChangeStart(): audioSourceId; clientId"
    public static final int LOG_ID_AUDIOMODESERVICE_21AF = 0x21AF;
    //Log message: "sendCallbackForEntertainmentSource(). Callback list is empty"
    public static final int LOG_ID_AUDIOMODESERVICE_21B0 = 0x21B0;
    //Log message: "sendCallbackForInformationSource(). Callback list is empty"
    public static final int LOG_ID_AUDIOMODESERVICE_21B1 = 0x21B1;
    //Log message: "sendCallbackForTASource(). Callback list is empty"
    public static final int LOG_ID_AUDIOMODESERVICE_21B2 = 0x21B2;
    //Log message: "IllegalArgumentException when unregisterReceiver from shutdown()
    public static final int LOG_ID_AUDIOMODESERVICE_21B3 = 0x21B3;
    //Log message: "IllegalArgumentException when unregisterReceiver from onDestroy()
    public static final int LOG_ID_AUDIOMODESERVICE_21B4 = 0x21B4;
    //Log message: "AudioFocusAbandonRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21BC = 0x21BC;
    //Log message: "AudioModeStateRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21BD = 0x21BD;
    //Log message: "AudioSettingChangeRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21BE = 0x21BE;
    //Log message: "AudioSettingRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21BF = 0x21BF;
    //Log message: "EntertainmentSourceChangeStartRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C0 = 0x21C0;
    //Log message: "IgnoringVolumeChangeRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C1 = 0x21C1;
    //Log message: "InterruptStartRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C2 = 0x21C2;
    //Log message: "InterruptStopRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C3 = 0x21C3;
    //Log message: "LastAudioRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C4 = 0x21C4;
    //Log message: "MuteStateRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C5 = 0x21C5;
    //Log message: "TACancelRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C6 = 0x21C6;
    //Log message: "TASourceChangeEndRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C7 = 0x21C7;
    //Log message: "TASourceChangeStartRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C8 = 0x21C8;
    //Log message: "VolumeRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21C9 = 0x21C9;
    //Log message: "RemoteException on AudioModeStateRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21CA = 0x21CA;
    //Log message: "RemoteException on AudioSettingChangeRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21CB = 0x21CB;
    //Log message: "RemoteException on AudioSettingRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21CC = 0x21CC;
    //Log message: "RemoteException on EntertainmentSourceChangeStartRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21CD = 0x21CD;
    //Log message: "RemoteException on IgnoringVolumeChangeRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21CE = 0x21CE;
    //Log message: "RemoteException on LastAudioRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21CF = 0x21CF;
    //Log message: "RemoteException on MuteStateRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21D0 = 0x21D0;
    //Log message: "RemoteException on VolumeRequest"
    public static final int LOG_ID_AUDIOMODESERVICE_21D1 = 0x21D1;
    //Log message: "GenericRequest interrupted: AMM was stopped"
    public static final int LOG_ID_AUDIOMODESERVICE_21D2 = 0x21D2;
    //Log message: "ConfToneOnCompletionListener onCompletion()"
    public static final int LOG_ID_AUDIOMODESERVICE_21D3 = 0x21D3;
    //Log message: "startConfirmationToneMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21D4 = 0x21D4;
    //Log message: "IOException in startConfirmationToneMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21D5 = 0x21D5;
    //Log message: "stopConfirmationToneMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21D6 = 0x21D6;
    //Log message: "AlertOnCompletionListener onCompletion()"
    public static final int LOG_ID_AUDIOMODESERVICE_21D7 = 0x21D7;
    //Log message: "startAlertMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21D8 = 0x21D8;
    //Log message: "IOException in startAlertMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21D9 = 0x21D9;
    //Log message: "stopAlertMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21DA = 0x21DA;
    //Log message: "onPlayConfirmationToneResponse()"
    public static final int LOG_ID_AUDIOMODESERVICE_21DB = 0x21DB;
    //Log message: "IllegalStateException in startConfirmationToneMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21DC = 0x21DC;
    //Log message: "IllegalStateException in startAlertMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21DD = 0x21DD;
    //Log message: "InterruptException during ConfirmationTonesPlayResponse"
    public static final int LOG_ID_AUDIOMODESERVICE_21DE = 0x21DE;
    //Log message: "InterruptException during EntertainmentAndInformationAlertsPlayResponse"
    public static final int LOG_ID_AUDIOMODESERVICE_21DF = 0x21DF;
    //Log message: "Timeout or Interrupt during ConfirmationTonesPlayResponse"
    public static final int LOG_ID_AUDIOMODESERVICE_21E0 = 0x21E0;
    //Log message: "Timeout or Interrupt during EntertainmentAndInformationAlertsPlayResponse"
    public static final int LOG_ID_AUDIOMODESERVICE_21E1 = 0x21E1;
    //Log message: "stopConfirmationToneMediaPlayer"
    public static final int LOG_ID_AUDIOMODESERVICE_21E2 = 0x21E2;
    //Log message: "stopAlertMediaPlayer"
    public static final int LOG_ID_AUDIOMODESERVICE_21E3 = 0x21E3;
    //Log message: "CanMuteChangeNotification"
    public static final int LOG_ID_AUDIOMODESERVICE_21E4 = 0x21E4;
    //Log message: "Queue offer failed"
    public static final int LOG_ID_AUDIOMODESERVICE_21E5 = 0x21E5;
    //Log message: "RemoteException on notifyEndPointService()"
    public static final int LOG_ID_AUDIOMODESERVICE_21E6 = 0x21E6;
    //Log message: "mEndPointServiceNotificationCallback is null"
    public static final int LOG_ID_AUDIOMODESERVICE_21E7 = 0x21E7;
    //Log message: "Try to unregister not registered IAudioModeServiceEndPointNotificationCallback"
    public static final int LOG_ID_AUDIOMODESERVICE_21E8 = 0x21E8;
    //Log message: "Unknown play alert result"
    public static final int LOG_ID_AUDIOMODESERVICE_21E9 = 0x21E9;
    //Log message: onAppRestart request during AMM stopping
    public static final int LOG_ID_AUDIOMODESERVICE_21EA = 0x21EA;
    //Log message: onAppResume request during AMM stopping
    public static final int LOG_ID_AUDIOMODESERVICE_21EB = 0x21EB;
    //Log message: Stop resume() due to onAppStop
    public static final int LOG_ID_AUDIOMODESERVICE_21EC = 0x21EC;
    //Log message: Stop coldboot() due to onAppStop
    public static final int LOG_ID_AUDIOMODESERVICE_21ED = 0x21ED;
    //Log message: RemoteException in onAppStart
    public static final int LOG_ID_AUDIOMODESERVICE_21EE = 0x21EE;
    //Log message: Response from VCPU is invalid
    public static final int LOG_ID_AUDIOMODESERVICE_21EF = 0x21EF;
    //Log message: Timeout during poll()
    public static final int LOG_ID_AUDIOMODESERVICE_21F0 = 0x21F0;
    //Log message: onReceiveCmd: Finished
    public static final int LOG_ID_AUDIOMODESERVICE_21F1 = 0x21F1;
    //Log message: onReceiveCmd: Invalid response
    public static final int LOG_ID_AUDIOMODESERVICE_21F2 = 0x21F2;
    //Log message: onAppStart request during AMM stopping
    public static final int LOG_ID_AUDIOMODESERVICE_21F3 = 0x21F3;
    //Log message: "clearBTASavedAfi: ClientUid are different"
    public static final int LOG_ID_AUDIOMODESERVICE_21F4 = 0x21F4;
    //Log message: "BT saved afi is already null"
    public static final int LOG_ID_AUDIOMODESERVICE_21F5 = 0x21F5;
    //Log message: "Notify BT AudioFocus according to BTA action"
    public static final int LOG_ID_AUDIOMODESERVICE_21F6 = 0x21F6;
    //Log message: "Can't notify BT AudioFocusResult: BT saved afi is null"
    public static final int LOG_ID_AUDIOMODESERVICE_21F7 = 0x21F7;
    //Log message: RemoteException in onAppRestart
    public static final int LOG_ID_AUDIOMODESERVICE_21F8 = 0x21F8;
    //Log message: RemoteException in onAppResume
    public static final int LOG_ID_AUDIOMODESERVICE_21F9 = 0x21F9;
    //Log message: "requestSurroundSoundAvailable()"
    public static final int LOG_ID_AUDIOMODESERVICE_21FA = 0x21FA;
    //Log message: "registerOnSurroundSoundAvailableListener()"
    public static final int LOG_ID_AUDIOMODESERVICE_21FB = 0x21FB;
    //Log message: "notifyAmpSurroundAvailableStateListeners(): state"
    public static final int LOG_ID_AUDIOMODESERVICE_21FC = 0x21FC;
    //Log message: "AmpSurroundAvailableRequest: InterruptedException"
    public static final int LOG_ID_AUDIOMODESERVICE_21FD = 0x21FD;
    //Log message: "AmpSurroundAvailableRequest: RemoteException"
    public static final int LOG_ID_AUDIOMODESERVICE_21FE = 0x21FE;
    //Log message: "RuntimeException in startConfirmationToneMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_21FF = 0x21FF;
    //Log message: "RuntimeException in startAlertMediaPlayer()"
    public static final int LOG_ID_AUDIOMODESERVICE_2200 = 0x2200;
    //Log message: "CallbackRateLimiter()"
    public static final int LOG_ID_AUDIOMODESERVICE_2201 = 0x2201;
    //Log message: "CallbackRateLimiter.call()"
    public static final int LOG_ID_AUDIOMODESERVICE_2202 = 0x2202;
    //Log message: "CallbackRateLimiter.doRun()"
    public static final int LOG_ID_AUDIOMODESERVICE_2203 = 0x2203;
    //Log message: "registerOnAudioSettingsChangedListener()"
    public static final int LOG_ID_AUDIOMODESERVICE_2204 = 0x2204;
    //Log message: "notifyAudioSettingsChangedListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2205 = 0x2205;
    //Log message: "themedSoundsEnabled(): Unable to get PROXI_THEMED_SOUNDS"
    public static final int LOG_ID_AUDIOMODESERVICE_2206 = 0x2206;
    //Log message: "themedSoundsEnabled(): VehicleConfigManager is null"
    public static final int LOG_ID_AUDIOMODESERVICE_2207 = 0x2207;
    //Log message: "themedSoundsEnabled(): status"
    public static final int LOG_ID_AUDIOMODESERVICE_2208 = 0x2208;
    //Log message: "Could not connect to VehicleConfigManager"
    public static final int LOG_ID_AUDIOMODESERVICE_2209 = 0x2209;
    //Log message: "sendVrBlowerSettingRequest(): status"
    public static final int LOG_ID_AUDIOMODESERVICE_220A = 0x220A;
    //Log message: "InterruptException on sendVrBlowerSettingRequest()"
    public static final int LOG_ID_AUDIOMODESERVICE_220B = 0x220B;
    //Log message: "shouldSendVrBlowerSettingRequest(): audioSourceId"
    public static final int LOG_ID_AUDIOMODESERVICE_220C = 0x220C;
    //Log message: "Timeout on sendVrBlowerSettingRequest()"
    public static final int LOG_ID_AUDIOMODESERVICE_220D = 0x220D;
    //Log message: "vrBlowerSettingEnabled()"
    public static final int LOG_ID_AUDIOMODESERVICE_220E = 0x220E;
    //Log message: "InterruptException during offer() cmd"
    public static final int LOG_ID_AUDIOMODESERVICE_220F = 0x220F;
    //Log message: "isGen5FeaturesActive(): Unable to get VEHICLE_MODEL"
    public static final int LOG_ID_AUDIOMODESERVICE_2210 = 0x2210;
    //Log message: "isGen5FeaturesActive(): Unable to get CAN_ARCHI"
    public static final int LOG_ID_AUDIOMODESERVICE_2211 = 0x2211;
    //Log message: "isGen5FeaturesActive(): VehicleConfigManager is null"
    public static final int LOG_ID_AUDIOMODESERVICE_2212 = 0x2212;
    //Log message: "Create new TA source change request"
    public static final int LOG_ID_AUDIOMODESERVICE_2213 = 0x2213;
    //Log message: "TA source change Done ID"
    public static final int LOG_ID_AUDIOMODESERVICE_2214 = 0x2214;
    //Log message: "requestTAEnd()"
    public static final int LOG_ID_AUDIOMODESERVICE_2215 = 0x2215;
    //Log message: "InterruptedException on notifyAmpSurroundAvailableStateListeners()"
    public static final int LOG_ID_AUDIOMODESERVICE_2216 = 0x2216;

    /**
     * LogIDs for messaging from AudioSignalProcessingServiceImpl
     * {@link AudioSignalProcessingServiceImpl}.
     * Unique within FunctionID, used for binding data from AUD_SIG_PROC_SRV.LOG to LogViewer's
     * output.
     * This number must be used in LogViewer's logformat AUD_SIG_PROC_SRV.csv.
     */

    //Log message: "onReceive()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3001 = 0x3001;
    //Log message: "connectToVehiclePowerService()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3011 = 0x3011;
    //Log message: "Could not connect to VehiclePowerService"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3012 = 0x3012;
    //Log message: "Could not subscripe service to VehiclePowerService"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3013 = 0x3013;
    //Log message: "onBind()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3014 = 0x3014;
    //Log message: "registerToExtendedServiceManager()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3015 = 0x3015;
    //Log message: "onAppStart()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3017 = 0x3017;
    //Log message: "onAppRestart()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3018 = 0x3018;
    //Log message: "onAppStop()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3019 = 0x3019;
    //Log message: "RemoteException on VehiclePowerService"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3020 = 0x3020;
    //Log message: "onAppResume()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3021 = 0x3021;
    //Log message: "start() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3022 = 0x3022;
    //Log message: "stop() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3023 = 0x3023;
    //Log message: "enable() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3024 = 0x3024;
    //Log message: "disable() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3025 = 0x3025;
    //Log message: "setConfigData() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3026 = 0x3026;
    //Log message: "startAudioSignalProcessingDebugService() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3027 = 0x3027;
    //Log message: "stopAudioSignalProcessingDebugService() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3028 = 0x3028;
    //Log message: "setMicMute() cmd: muteState"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3029 = 0x3029;
    //Log message: "getMicMute() cmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3030 = 0x3030;
    //Log message: "setMicGain() cmd: gainValue"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3031 = 0x3031;
    //Log message: "getMicGain() cmd: mCurrentMicGain"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3032 = 0x3032;
    //Log message: "setMode() cmd: useCase; samplingRate"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3033 = 0x3033;
    //Log message: "AudioSignalProcessingService not have IBinder instance of
    //Extended Service Manager in intent"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3034 = 0x3034;
    //Log message: "AudioManager is null"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3035 = 0x3035;
    //Log message: "Could not connect to VehicleConfigManager"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3036 = 0x3036;
    //Log message: "Could not get car model, switching to default"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3037 = 0x3037;
    //Log message: "Invalid intent in ESM BroadcastReceiver"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3038 = 0x3038;
    //Log message: "VehicleConfigManager binder updated"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3039 = 0x3039;
    //Log message: "Invalid intent in FW Service BroadcastReceiver"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3040 = 0x3040;
    //Log message: "Unable to connect to VehicleConfigService"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3041 = 0x3041;
    //Log message: "Remote exception on notifyMicMuteListeners"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3046 = 0x3046;
    //Log message: "Audio Signal Processing is disabled or error in sse library occurred"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3047 = 0x3047;
    //Log message: "Audio HAL returns"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3048 = 0x3048;
    //Log message: "onReceiveCmd"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3049 = 0x3049;
    //Log message: "connectToCpuComService"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304A = 0x304A;
    //Log message: "Could not connect to CpuComService"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304B = 0x304B;
    //Log message: "registerOnMicMuteStateListener()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304C = 0x304C;
    //Log message: "unregisterOnMicMuteStateListener()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304D = 0x304D;
    //Log message: "Audio HAL returns unknown value"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304E = 0x304E;
    //Log message: "Audio HAL returns unknown string"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_304F = 0x304F;
    //Log message: "PNet Cabin Equalization Curve Number"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3050 = 0x3050;
    //Log message: "Unknown Cabin Equalization Curve Number"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3051 = 0x3051;
    //Log message: "Could not get Cabin Equalization Curve Number"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3052 = 0x3052;
    //Log message: "Unsupported CAN architecture"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3053 = 0x3053;
    //Log message: "Set scd folder"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3054 = 0x3054;
    //Log message: "Ignore start due to Reverse Mute"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3055 = 0x3055;
    //Log message: "Reverse Mute status"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3056 = 0x3056;
    //Log message: "prepareAudioSignalProcessingForEcall"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3058 = 0x3058;
    //Log message: "AudioSignalProcessing wasn't stopped for eCall"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3059 = 0x3059;
    //Log message: "AudioHal return unknown useCase string"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305A = 0x305A;
    //Log message: "NumberFormatException during parse useCase string"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305B = 0x305B;
    //Log message: "For current usecase prepareAudioSignalProcessingForEcall isn't needed"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305C = 0x305C;
    //Log message: "InterruptException during prepareAudioSignalProcessingForEcall"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305D = 0x305D;
    //Log message: "Proxi Audio System Type"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305E = 0x305E;
    //Log message: "Unknown Audio System Type"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_305F = 0x305F;
    //Log message: "Could not get Audio System Type"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3060 = 0x3060;
    //Log message: "Could not get ME Vehicle Line Configuration"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICEIMPL_3061 = 0x3061;

    /**
     * LogIDs for messaging from AudioStateMachine
     * {@link AudioStateMachine}.
     * Unique within FunctionID, used for binding data from AUD_MODE_SRV.LOG to LogViewer's output.
     * This number must be used in LogViewer's logformat AUD_MODE_SRV.csv.
     */

    //Log message: "requestAudioOutput()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4001 = 0x4001;
    //Log message: "Exception in requestAudioOutput"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4002 = 0x4002;
    //Log message: "checkDoubleObject()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4003 = 0x4003;
    //Log message: "notWasObj"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4004 = 0x4004;
    //Log message: "findBySourceId()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4005 = 0x4005;
    //Log message: "findByClientId()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4006 = 0x4006;
    //Log message: "changeStatusAdd()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4008 = 0x4008;
    //Log message: "checkDW() result false"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4010 = 0x4010;
    //Log message: "checkDW() result false"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4011 = 0x4011;
    //Log message: "checkDW() result true"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4012 = 0x4012;
    //Log message: "audioOutputAction(): active; requested"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4014 = 0x4014;
    //Log message: "audioOutputAction(): parameter is out of bounds"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4015 = 0x4015;
    //Log message: "audioOutputAction()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4016 = 0x4016;
    //Log message: "cancelInterruptPriority()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4017 = 0x4017;
    //Log message: "gettingRequest()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4018 = 0x4018;
    //Log message: "cancelAudioOutput()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4019 = 0x4019;
    //Log message: "getFinalList()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4020 = 0x4020;
    //Log message: "requestStopAll()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4021 = 0x4021;
    //Log message: "requestAudioModeOff()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4022 = 0x4022;
    //Log message: "requestAudioModeOn()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4023 = 0x4023;
    //Log message: "requestAudioModeOnNotStartEntertainment()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4024 = 0x4024;
    //Log message: "setArbitrationTableCondition(): Current; New; Condition"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4025 = 0x4025;
    //Log message: "getArbitrationTableCondition(): Current; New"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4026 = 0x4026;
    //Log message: "setStartOrResume(): CurStatus"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4027 = 0x4027;
    //Log message: "findBySourceId return"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4030 = 0x4030;
    //Log message: "changeStatusAdd(): Active; Requested"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4031 = 0x4031;
    //Log message: "checkDW(): Active; Requested"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4032 = 0x4032;
    //Log message: "findActiveTASource()"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4033 = 0x4033;
    //Log message: "findActiveTASource() return: retRequest"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4034 = 0x4034;
    //Log message: "rollbackStartedAudioSource(): audioSourceId; newAction"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4035 = 0x4035;
    //Log message: "requestForceAudioOutput(): audioSourceId"
    public static final int LOG_ID_AUDIOSTATEMACHINE_4036 = 0x4036;
    //Log message: Deny Vr request due to Reverse Mute On
    public static final int LOG_ID_AUDIOSTATEMACHINE_4037 = 0x4037;
    //Log message: Set status for Ent request due to Reverse Mute On
    public static final int LOG_ID_AUDIOSTATEMACHINE_4038 = 0x4038;
    //Log message: setReverseMuteState
    public static final int LOG_ID_AUDIOSTATEMACHINE_4039 = 0x4039;

    /**
     * LogIDs for messaging from InformationSequenceProcessor
     * {@link InformationSequenceProcessor}.
     * Unique within FunctionID, used for binding data from AUD_MODE_SRV.LOG to LogViewer's output.
     * This number must be used in LogViewer's logformat AUD_MODE_SRV.csv.
     */

    //Log message: "InformationSequenceProcessor()"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5001 = 0x5001;
    //Log message: "process(): sequenceNumber"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5002 = 0x5002;
    //Log message: "informationInterruptRequest: toString"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5003 = 0x5003;
    //Log message: "InterruptedException on process()"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5004 = 0x5004;
    //Log message: "Timeout of InformationInterruptResponse"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5005 = 0x5005;
    //Log message: "interruptPriorityTypeForId()"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5006 = 0x5006;
    //Log message: "setOutputsForId()"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5007 = 0x5007;
    //Log message: "interrupt()"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5008 = 0x5008;
    //Log message: "interrupted !"
    public static final int LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5009 = 0x5009;

    /**
     * LogIDs for messaging from SourceChangeSequenceProcessor
     * {@link SourceChangeSequenceProcessor}.
     * Unique within FunctionID, used for binding data from AUD_MODE_SRV.LOG to LogViewer's output.
     * This number must be used in LogViewer's logformat AUD_MODE_SRV.csv.
     */

    //Log message: "onReceiveCmd()"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6001 = 0x6001;
    //Log message: "InterruptedException on onReceiveCmd()"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6002 = 0x6002;
    //Log message: "sourceChange()"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6003 = 0x6003;
    //Log message: "InterruptedException on source change start"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6004 = 0x6004;
    //Log message: "Timeout of NOTIFY_START_SOURCE_CHANGE"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6005 = 0x6005;
    //Log message: "Expected NOTIFY_START_SOURCE_CHANGE, got: type"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6006 = 0x6006;
    //Log message: "NOTIFY_START_SOURCE_CHANGE"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6007 = 0x6007;
    //Log message: "InterruptedException on responce for NOTIFY_END_PATH_CHANGE"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6008 = 0x6008;
    //Log message: "Timeout waiting for NOTIFY_END_PATH_CHANGE"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6009 = 0x6009;
    //Log message: "Expected NOTIFY_END_PATH_CHANGE.Got: type"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6010 = 0x6010;
    //Log message: "NOTIFY_END_PATH_CHANGE"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6011 = 0x6011;
    //Log message: "VOLUME_CHANGE_IGNORING_REQUEST_OFF"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6012 = 0x6012;
    //Log message: "CHECK_VOLUME_CHANGE_IGNORING_REQUEST_OFF"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6013 = 0x6013;
    //Log message: "InterruptedException on responce for CHECK_VOLUME_CHANGE_IGNORING_REQUEST_OFF"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6014 = 0x6014;
    //Log message: "Timeout waiting for CHECK_VOLUME_CHANGE_IGNORING_REQUEST_OFF"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6015 = 0x6015;
    //Log message: "setLastAudioSourceId()"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6017 = 0x6017;
    //Log message: "interrupt()"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6018 = 0x6018;
    //Log message: "interrupted !"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6019 = 0x6019;
    //Log message: "interrupted sleep"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6020 = 0x6020;
    //Log message: "sourceChange() with dummy callback"
    public static final int LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6021 = 0x6021;

    /**
     * LogIDs for messaging from AudioMicManager
     * {@link AudioMicManager}.
     * Unique within FunctionID, used for binding data from AUD_MIC_MGR.LOG to LogViewer's output.
     * This number must be used in LogViewer's logformat AUD_MIC_MGR.csv.
     */

    //Log message: "AudioMicManager()"
    public static final int LOG_ID_AUDIOMICMANAGER_17001 = 0x17001;
    //Log message: "dispatchAudioMicChange()"
    public static final int LOG_ID_AUDIOMICMANAGER_17002 = 0x17002;
    //Log message: "onMicEvent() is done"
    public static final int LOG_ID_AUDIOMICMANAGER_17003 = 0x17003;
    //Log message: "dispatcher micRequest not found!"
    public static final int LOG_ID_AUDIOMICMANAGER_17004 = 0x17004;
    //Log message: "registerAudioMicRequest()"
    public static final int LOG_ID_AUDIOMICMANAGER_17005 = 0x17005;
    //Log message: "unregisterAudioMicRequest()"
    public static final int LOG_ID_AUDIOMICMANAGER_17006 = 0x17006;
    //Log message: "getIdForAudioMicListener"
    public static final int LOG_ID_AUDIOMICMANAGER_17009 = 0x17009;
    //Log message: "requestMic()"
    public static final int LOG_ID_AUDIOMICMANAGER_17010 = 0x17010;
    //Log message: "RemoteException on mInterface.requestMic()"
    public static final int LOG_ID_AUDIOMICMANAGER_17012 = 0x17012;
    //Log message: "releaseMic()"
    public static final int LOG_ID_AUDIOMICMANAGER_17013 = 0x17013;
    //Log message: "RemoteException on mInterface.releaseMic()"
    public static final int LOG_ID_AUDIOMICMANAGER_17014 = 0x17014;
    //Log message: "getInstance()"
    public static final int LOG_ID_AUDIOMICMANAGER_17018 = 0x17018;
    //Log message: "setBinder()"
    public static final int LOG_ID_AUDIOMICMANAGER_17019 = 0x17019;
    //Log message: Exception on dispatchAudioMicChange()
    public static final int LOG_ID_AUDIOMICMANAGER_17020 = 0x17020;
    //Log message: inputStreamCheck()
    public static final int LOG_ID_AUDIOMICMANAGER_17021 = 0x17021;
    //Log message: inputStreamCheck() result
    public static final int LOG_ID_AUDIOMICMANAGER_17022 = 0x17022;
    //Log message: "RemoteException on mInterface.setTransient()"
    public static final int LOG_ID_AUDIOMICMANAGER_17023 = 0x17023;
    //Log message: "setTransient()"
    public static final int LOG_ID_AUDIOMICMANAGER_17024 = 0x17024;
    //Log message: "dispatchReleaseMic()"
    public static final int LOG_ID_AUDIOMICMANAGER_17025 = 0x17025;
    /**
     * LogIDs for messaging from AudioModeManager
     * {@link AudioModeManager}.
     * Unique within FunctionID, used for binding data from AUD_MODE_MGR.LOG to LogViewer's output.
     * This number must be used in LogViewer's logformat AUD_MODE_MGR.csv.
     */

    //Log message: "AudioModeManager()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18001 = 0x18001;
    //Log message: "registerOnVolumeChangeListenerCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18002 = 0x18002;
    //Log message: "registerOnVolumeChangeListenerCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18003 = 0x18003;
    //Log message: "RemoteException on registerOnVolumeChangeListenerCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18004 = 0x18004;
    //Log message: "registerOnEntertainmentMuteStateChangeCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18005 = 0x18005;
    //Log message: "mServiceIntegerCallback.onSuccess(): result"
    public static final int LOG_ID_AUDIOMODEMANAGER_18006 = 0x18006;
    //Log message: "mServiceIntegerCallback.onFailure(): message"
    public static final int LOG_ID_AUDIOMODEMANAGER_18007 = 0x18007;
    //Log message: "RemoteException on registerOnEntertainmentMuteStateChangeCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18008 = 0x18008;
    //Log message: "registerOnAudioSourceStateListenerCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18009 = 0x18009;
    //Log message: "mServiceAudioSourceStateInfoCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18010 = 0x18010;
    //Log message: "mServiceAudioSourceStateInfoCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18011 = 0x18011;
    //Log message: "RemoteException on registerOnAudioSourceStateListenerCallback"
    public static final int LOG_ID_AUDIOMODEMANAGER_18012 = 0x18012;
    //Log message: "findIdRequest()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18014 = 0x18014;
    //Log message: "findIdRequest()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18015 = 0x18015;
    //Log message: "genKey()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18016 = 0x18016;
    //Log message: "findByKey()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18017 = 0x18017;
    //Log message: "registerAudioIdRequest()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18018 = 0x18018;
    //Log message: "unregisterAudioModeRequest()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18019 = 0x18019;
    //Log message: "requestSourceChangeStart()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18022 = 0x18022;
    //Log message: "RemoteException in requestSourceChangeStart()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18023 = 0x18023;
    //Log message: "requestTAStart()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18024 = 0x18024;
    //Log message: "RemoteException in requestTAStart()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18025 = 0x18025;
    //Log message: "requestTAEnd()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18026 = 0x18026;
    //Log message: "RemoteException in requestTAEnd()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18027 = 0x18027;
    //Log message: "requestAudioModeState()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18032 = 0x18032;
    //Log message: "IAudioModeServiceIntegerCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18033 = 0x18033;
    //Log message: "IAudioModeServiceIntegerCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18034 = 0x18034;
    //Log message: "RemoteException in requestAudioModeState()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18035 = 0x18035;
    //Log message: "startInterrupt()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18036 = 0x18036;
    //Log message: "RemoteException in startInterrupt()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18037 = 0x18037;
    //Log message: "stopInterrupt()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18038 = 0x18038;
    //Log message: "RemoteException in stopInterrupt()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18039 = 0x18039;
    //Log message: "cancelInterrupt()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18040 = 0x18040;
    //Log message: "RemoteException in cancelInterrupt()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18041 = 0x18041;
    //Log message: "classifyType()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18042 = 0x18042;
    //Log message: "classifyType return type ENTERTAINMENT"
    public static final int LOG_ID_AUDIOMODEMANAGER_18043 = 0x18043;
    //Log message: "classifyType return type NAVI"
    public static final int LOG_ID_AUDIOMODEMANAGER_18044 = 0x18044;
    //Log message: "classifyType return type TEL_16"
    public static final int LOG_ID_AUDIOMODEMANAGER_18045 = 0x18045;
    //Log message: "classifyType return type TEL_24"
    public static final int LOG_ID_AUDIOMODEMANAGER_18046 = 0x18046;
    //Log message: "classifyType return type ALTERNATE"
    public static final int LOG_ID_AUDIOMODEMANAGER_18047 = 0x18047;
    //Log message: "classifyType return -1 for audioSourceId"
    public static final int LOG_ID_AUDIOMODEMANAGER_18048 = 0x18048;
    //Log message: "getAudioAttributes()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18049 = 0x18049;
    //Log message: "requestChangeVolume()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18050 = 0x18050;
    //Log message: "RemoteException on requestChangeVolume()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18051 = 0x18051;
    //Log message: "requestVolume()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18052 = 0x18052;
    //Log message: "IAudioModeServiceVolumeInfoCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18053 = 0x18053;
    //Log message: "IAudioModeServiceVolumeInfoCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18054 = 0x18054;
    //Log message: "RemoteException on requestVolume()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18055 = 0x18055;
    //Log message: "registerOnVolumeChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18056 = 0x18056;
    //Log message: "unregisterOnVolumeChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18057 = 0x18057;
    //Log message: "RemoteException on unregisterOnVolumeChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18058 = 0x18058;
    //Log message: "requestLastAudio()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18059 = 0x18059;
    //Log message: "IAudioModeServiceIntegerCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18060 = 0x18060;
    //Log message: "IAudioModeServiceIntegerCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18061 = 0x18061;
    //Log message: "RemoteException on requestLastAudio()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18062 = 0x18062;
    //Log message: "requestChangeEntertainmentMute()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18063 = 0x18063;
    //Log message: "Cannot request change entertainment mute"
    public static final int LOG_ID_AUDIOMODEMANAGER_18064 = 0x18064;
    //Log message: "requestEntertainmentMuteState()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18065 = 0x18065;
    //Log message: "IAudioModeServiceIntegerCallback.requestMuteState()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18066 = 0x18066;
    //Log message: "IAudioModeServiceIntegerCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18067 = 0x18067;
    //Log message: "RemoteException on requestEntertainmentMuteState()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18068 = 0x18068;
    //Log message: "registerOnEntertainmentMuteStateChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18069 = 0x18069;
    //Log message: "It is impossible to know the current Mute status."
    public static final int LOG_ID_AUDIOMODEMANAGER_18070 = 0x18070;
    //Log message: "unregisterOnEntertainmentMuteStateChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18071 = 0x18071;
    //Log message: "RemoteException on unregisterOnEntertainmentMuteStateChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18072 = 0x18072;
    //Log message: "playAlert(): type"
    public static final int LOG_ID_AUDIOMODEMANAGER_18079 = 0x18079;
    //Log message: "RemoteException on playAlert"
    public static final int LOG_ID_AUDIOMODEMANAGER_18080 = 0x18080;
    //Log message: "playConfirmationTone()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18081 = 0x18081;
    //Log message: "RemoteException on playConfirmationTone()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18082 = 0x18082;
    //Log message: "requestChangeAudioSetting()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18083 = 0x18083;
    //Log message: "IAudioModeServiceCallback.requestChangeAudioSetting()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18084 = 0x18084;
    //Log message: "IAudioModeServiceCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18085 = 0x18085;
    //Log message: "RemoteException on requestChangeAudioSetting()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18086 = 0x18086;
    //Log message: "requestAudioSetting()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18087 = 0x18087;
    //Log message: "IAudioModeServiceAudioSettingsCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18088 = 0x18088;
    //Log message: "IAudioModeServiceAudioSettingsCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18089 = 0x18089;
    //Log message: "RemoteException on requestAudioSetting()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18090 = 0x18090;
    //Log message: "registerOnAudioSourceStateListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18091 = 0x18091;
    //Log message: "unregisterOnAudioSourceStateListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18092 = 0x18092;
    //Log message: "RemoteException on unregisterOnAudioSourceStateListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18093 = 0x18093;
    //Log message: "getAudioSourceStateInfo()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18094 = 0x18094;
    //Log message: "RemoteException on getAudioSourceStateInfo()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18095 = 0x18095;
    //Log message: "setArbitrationTableCondition(): Current; New; Condition"
    public static final int LOG_ID_AUDIOMODEMANAGER_18096 = 0x18096;
    //Log message: "RemoteException on setArbitrationTableCondition()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18097 = 0x18097;
    //Log message: "getArbitrationTableCondition()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18098 = 0x18098;
    //Log message: "RemoteException on getArbitrationTableCondition()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18099 = 0x18099;
    //Log message: "getArbitrationTableCondition() return"
    public static final int LOG_ID_AUDIOMODEMANAGER_18100 = 0x18100;
    //Log message: "setBinder()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18101 = 0x18101;
    //Log message: "VolumeInfo()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18107 = 0x18107;
    //Log message: "VolumeInfo()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18108 = 0x18108;
    //Log message: "VolumeInfo.createFromParcel()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18109 = 0x18109;
    //Log message: "VolumeInfo.newArray()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18110 = 0x18110;
    //Log message: "VolumeInfo.describeContents()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18111 = 0x18111;
    //Log message: "VolumeInfo.writeToParcel()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18112 = 0x18112;
    //Log message: "AudioSettings.AudioSettings()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18119 = 0x18119;
    //Log message: "AudioSettings.AudioSettings()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18120 = 0x18120;
    //Log message: "AudioSettings.createFromParcel()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18121 = 0x18121;
    //Log message: "AudioSettings.newArray()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18122 = 0x18122;
    //Log message: "AudioSettings.describeContents()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18123 = 0x18123;
    //Log message: "AudioSettings.writeToParcel()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18124 = 0x18124;
    //Log message: "AudioModeRequest(): Information"
    public static final int LOG_ID_AUDIOMODEMANAGER_18125 = 0x18125;
    //Log message: "AudioModeRequest(): Entertainment"
    public static final int LOG_ID_AUDIOMODEMANAGER_18126 = 0x18126;
    //Log message: "AudioModeRequest(): TA"
    public static final int LOG_ID_AUDIOMODEMANAGER_18127 = 0x18127;
    //Log message: "getAudioSourceId()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18128 = 0x18128;
    //Log message: "getKeyId()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18129 = 0x18129;
    //Log message: "getEntListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18130 = 0x18130;
    //Log message: "getInfoListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18131 = 0x18131;
    //Log message: "getTAListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18132 = 0x18132;
    //Log message: "getInstance()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18133 = 0x18133;
    //Log message: "registerOnRingtoneMuteStateListenerCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18134 = 0x18134;
    //Log message: "mServiceRingtoneMuteStateCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18135 = 0x18135;
    //Log message: "mServiceRingtoneMuteStateCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18136 = 0x18136;
    //Log message: "RemoteException on registerOnRingtoneMuteStateListenerCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18137 = 0x18137;
    //Log message: "registerOnRingtoneMuteStateListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18138 = 0x18138;
    //Log message: "unregisterOnRingtoneMuteStateListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18139 = 0x18139;
    //Log message: "RemoteException on unregisterOnRingtoneMuteStateListener"
    public static final int LOG_ID_AUDIOMODEMANAGER_18140 = 0x18140;
    //Log message: "requestChangeRingtoneMute()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18141 = 0x18141;
    //Log message: "RemoteException on requestChangeRingtoneMute()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18142 = 0x18142;
    //Log message: "registerOnVolumeChangeListenerCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18143 = 0x18143;
    //Log message: "requestIgnoringVolumeChange()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18147 = 0x18147;
    //Log message: "IAudioModeServiceIgnoringVolumeChangeCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18148 = 0x18148;
    //Log message: "IAudioModeServiceIgnoringVolumeChangeCallback.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18149 = 0x18149;
    //Log message: "RemoteException on requestIgnoringVolumeChange()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18150 = 0x18150;
    //Log message: "dispatchAction() for Entertainment source: audioSourceId; action; reasonInfo"
    public static final int LOG_ID_AUDIOMODEMANAGER_18151 = 0x18151;
    //Log message: "dispatchAction() for Entertainment source.
    //Send onRequestEntertainmentAction callback: audioSourceId"
    public static final int LOG_ID_AUDIOMODEMANAGER_18152 = 0x18152;
    //Log message: "dispatchAction() for Entertainment source. No any listeners: audioSourceId"
    public static final int LOG_ID_AUDIOMODEMANAGER_18153 = 0x18153;
    //Log message: "dispatchAction() for Information source: audioSourceId; action; reasonInfo"
    public static final int LOG_ID_AUDIOMODEMANAGER_18154 = 0x18154;
    //Log message: "dispatchAction() for Information source.
    //Send onRequestInformationAction callback: audioSourceId"
    public static final int LOG_ID_AUDIOMODEMANAGER_18155 = 0x18155;
    //Log message: "dispatchAction() for Information source. No any listeners: audioSourceId"
    public static final int LOG_ID_AUDIOMODEMANAGER_18156 = 0x18156;
    //Log message: "dispatchAction() for Ent(TA) source: audioSourceId; action; reasonInfo"
    public static final int LOG_ID_AUDIOMODEMANAGER_18157 = 0x18157;
    //Log message: "dispatchAction() for TA source.
    //Send onRequestTAAction callback: audioSourceId"
    public static final int LOG_ID_AUDIOMODEMANAGER_18158 = 0x18158;
    //Log message: "dispatchAction() for TA source. No any listeners: audioSourceId"
    public static final int LOG_ID_AUDIOMODEMANAGER_18159 = 0x18159;
    //Log message: "requestTACancel()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18160 = 0x18160;
    //Log message: "RemoteException in requestTACancel()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18161 = 0x18161;
    //Log message: "IllegalStateException on stopInterrupt()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18162 = 0x18162;
    //Log message: "IllegalStateException on requestTAEnd()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18163 = 0x18163;
    //Log message: "IllegalStateException on getAudioAttributes()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18164 = 0x18164;
    //Log message: "IllegalStateException on requestChangeVolume()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18165 = 0x18165;
    //Log message: "AudioSettings.updateSetting(): setting; value"
    public static final int LOG_ID_AUDIOMODEMANAGER_18166 = 0x18166;
    //Log message: "AudioSettings.copySettings()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18167 = 0x18167;
    //Log message: "AudioSettings.isAbsent()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18168 = 0x18168;
    //Log message: Exception on IAudioModeServiceEntertainmentCallback: dispatchAction()
    public static final int LOG_ID_AUDIOMODEMANAGER_18169 = 0x18169;
    //Log message: Exception on IAudioModeServiceInformationCallback: dispatchAction()
    public static final int LOG_ID_AUDIOMODEMANAGER_18170 = 0x18170;
    //Log message: Exception on IAudioModeServiceTACallback: dispatchAction()
    public static final int LOG_ID_AUDIOMODEMANAGER_18171 = 0x18171;
    //Log message: Exception on registerOnVolumeChangeListenerCallback: onSuccess()
    public static final int LOG_ID_AUDIOMODEMANAGER_18172 = 0x18172;
    //Log message: Exception on registerOnEntertainmentMuteStateChangeCallback: onSuccess()
    public static final int LOG_ID_AUDIOMODEMANAGER_18173 = 0x18173;
    //Log message: Exception on registerOnAudioSourceStateListenerCallback: onSuccess()
    public static final int LOG_ID_AUDIOMODEMANAGER_18174 = 0x18174;
    //Log message: Exception on registerOnRingtoneMuteStateListenerCallback: onSuccess()
    public static final int LOG_ID_AUDIOMODEMANAGER_18175 = 0x18175;
    //Log message: Exception on registerOnEntertainmentMuteStateChangeListener:
    //requestEntertainmentMuteState((e,res)->{})
    public static final int LOG_ID_AUDIOMODEMANAGER_18176 = 0x18176;
    //Log message: dispatchAction() Entertainment; onRequestEntAction finished
    public static final int LOG_ID_AUDIOMODEMANAGER_18177 = 0x18177;
    //Log message: dispatchAction() Information; onRequestInfoAction finished
    public static final int LOG_ID_AUDIOMODEMANAGER_18178 = 0x18178;
    //Log message: dispatchAction() TA; onRequestTAAction finished
    public static final int LOG_ID_AUDIOMODEMANAGER_18179 = 0x18179;
    //Log message: VolumeNotificationCallback.onSuccess() l.onVolumeStateChanged() finished
    public static final int LOG_ID_AUDIOMODEMANAGER_18180 = 0x18180;
    //Log message: IntegerCallback.onSuccess() l.onEntertainmentMuteStateChanged() finished
    public static final int LOG_ID_AUDIOMODEMANAGER_18181 = 0x18181;
    //Log message: AudioSourceStateInfoCallback.onSuccess() l.onAudioSourceStateChanged() finished
    public static final int LOG_ID_AUDIOMODEMANAGER_18182 = 0x18182;
    //Log message: RingtoneMuteStateCallback.onSuccess() l.onMuteStateRingtoneChanged() finished
    public static final int LOG_ID_AUDIOMODEMANAGER_18183 = 0x18183;
    //Log message: "registerSignalSourceEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18184 = 0x18184;
    //Log message: "unregisterSignalSourceEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18185 = 0x18185;
    //Log message: "RemoteException on unregisterSignalSourceEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18186 = 0x18186;
    //Log message: "createSignalSourceEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18187 = 0x18187;
    //Log message: "createSignalSourceEventCallback().onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18188 = 0x18188;
    //Log message: "createSignalSourceEventCallback().onSuccess() l.onResponse finished."
    public static final int LOG_ID_AUDIOMODEMANAGER_18189 = 0x18189;
    //Log message: "Exception on createSignalSourceEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18190 = 0x18190;
    //Log message: "createSignalSourceEventCallback().onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18191 = 0x18191;
    //Log message: "RemoteException on createSignalSourceEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18192 = 0x18192;
    //Log message: "registerConfirmationToneEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18193 = 0x18193;
    //Log message: "unregisterConfirmationToneEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18194 = 0x18194;
    //Log message: "RemoteException on unregisterConfirmationToneEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18195 = 0x18195;
    //Log message: "createConfirmationToneEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18196 = 0x18196;
    //Log message: "createConfirmationToneEventCallback().onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18197 = 0x18197;
    //Log message: "createConfirmationToneEventCallback().onSuccess() l.onResponse finished."
    public static final int LOG_ID_AUDIOMODEMANAGER_18198 = 0x18198;
    //Log message: "Exception on createConfirmationToneEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18199 = 0x18199;
    //Log message: "createConfirmationToneEventCallback().onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18200 = 0x18200;
    //Log message: "RemoteException on createConfirmationToneEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18201 = 0x18201;
    //Log message: "registerAlertEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18202 = 0x18202;
    //Log message: "unregisterAlertEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18203 = 0x18203;
    //Log message: "RemoteException on unregisterAlertEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18204 = 0x18204;
    //Log message: "createAlertEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18205 = 0x18205;
    //Log message: "createAlertEventCallback().onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18206 = 0x18206;
    //Log message: "createAlertEventCallback().onSuccess() l.onResponse finished."
    public static final int LOG_ID_AUDIOMODEMANAGER_18207 = 0x18207;
    //Log message: "Exception on createAlertEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18208 = 0x18208;
    //Log message: "createAlertEventCallback().onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18209 = 0x18209;
    //Log message: "RemoteException on createAlertEventCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18210 = 0x18210;
    //Log message: "requestForceSourceChangeStart(): Pid; audioSourceId; Listener"
    public static final int LOG_ID_AUDIOMODEMANAGER_18211 = 0x18211;
    //Log message: "RemoteException in requestForceSourceChangeStart()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18212 = 0x18212;
    //Log message: "registerOnVolumeChangeListenerCallback.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18213 = 0x18213;
    //Log message: "VolumeNotificationCallback.onSuccess() l.onVolumeExtendedStateChanged()
    // finished"
    public static final int LOG_ID_AUDIOMODEMANAGER_18214 = 0x18214;
    //Log message: "Exception on registerOnVolumeChangeListenerCallback.onSuccess() - extended"
    public static final int LOG_ID_AUDIOMODEMANAGER_18215 = 0x18215;
    //Log message: "registerOnVolumeChangeListener(OnVolumeExtendedStateListener)"
    public static final int LOG_ID_AUDIOMODEMANAGER_18216 = 0x18216;
    //Log message: "unregisterOnVolumeChangeListener(OnVolumeExtendedStateListener)"
    public static final int LOG_ID_AUDIOMODEMANAGER_18217 = 0x18217;
    //Log message: "RemoteException on unregisterOnVolumeChangeListener
    // (OnVolumeExtendedStateListener)"
    public static final int LOG_ID_AUDIOMODEMANAGER_18218 = 0x18218;
    //Log message: "requestSourceChangeStart(): audioSourceId is invalid"
    public static final int LOG_ID_AUDIOMODEMANAGER_18219 = 0x18219;
    //Log message: "requestTAStart(): audioSourceId is invalid"
    public static final int LOG_ID_AUDIOMODEMANAGER_18220 = 0x18220;
    //Log message: "requestTAEnd(): audioSourceId is invalid"
    public static final int LOG_ID_AUDIOMODEMANAGER_18221 = 0x18221;
    //Log message: "startInterrupt(): audioSourceId is invalid"
    public static final int LOG_ID_AUDIOMODEMANAGER_18222 = 0x18222;
    //Log message: "stopInterrupt(): audioSourceId is invalid"
    public static final int LOG_ID_AUDIOMODEMANAGER_18223 = 0x18223;
    //Log message: "requestForceSourceChangeStart(): audioSourceId is invalid"
    public static final int LOG_ID_AUDIOMODEMANAGER_18224 = 0x18224;
    //Log message: "createEndPointNotificationCallback().dispatchNotification()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18225 = 0x18225;
    //Log message: "InterruptedException in wait for EndPoint response"
    public static final int LOG_ID_AUDIOMODEMANAGER_18226 = 0x18226;
    //Log message: "createEndPointNotificationCallback().dispatchNotification() onEndPointStreamChangeAction finished"
    public static final int LOG_ID_AUDIOMODEMANAGER_18227 = 0x18227;
    //Log message: Exception on IAudioModeServiceEndPointNotificationCallback: dispatchAction()
    public static final int LOG_ID_AUDIOMODEMANAGER_18228 = 0x18228;
    //Log message: "RemoteException on createEndPointNotificationCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18229 = 0x18229;
    //Log message: "RemoteException on unregisterOnEndPointStreamChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18230 = 0x18230;
    //Log message: "unregisterOnEndPointStreamChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18231 = 0x18231;
    //Log message: "setEndPointStreamChangeResult()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18232 = 0x18232;
    //Log message: "unregisterOnEndPointStreamChangeListener(): Try to unregister not registered listener"
    public static final int LOG_ID_AUDIOMODEMANAGER_18233 = 0x18233;
    //Log message: "setEndPointStreamChangeResult(): listener is not registered"
    public static final int LOG_ID_AUDIOMODEMANAGER_18234 = 0x18234;
    //Log message: "requestSurroundSoundAvailable()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18235 = 0x18235;
    //Log message: "requestSurroundSoundAvailable(): onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18236 = 0x18236;
    //Log message: "requestSurroundSoundAvailable(): onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18237 = 0x18237;
    //Log message: "requestSurroundSoundAvailable(): RemoteException"
    public static final int LOG_ID_AUDIOMODEMANAGER_18238 = 0x18238;
    //Log message: "registerOnSurroundSoundAvailableListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18239 = 0x18239;
    //Log message: "registerOnSurroundSoundAvailableListener(): RemoteException"
    public static final int LOG_ID_AUDIOMODEMANAGER_1823A = 0x1823A;
    //Log message: "unregisterOnSurroundSoundAvailableListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_1823B = 0x1823B;
    //Log message: "unregisterOnSurroundSoundAvailableListener(): RemoteException"
    public static final int LOG_ID_AUDIOMODEMANAGER_1823C = 0x1823C;
    //Log message: "mOnSurroundSoundAvailableListener.onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_1823D = 0x1823D;
    //Log message: "mOnSurroundSoundAvailableListener.onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_1823E = 0x1823E;
    //Log message: "registerOnAudioSettingsChangedListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_1823F = 0x1823F;
    //Log message: "ungisterOnAudioSettingsChangedListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18240 = 0x18240;
    //Log message: "RemoteException on ungisterOnAudioSettingsChangedListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18241 = 0x18241;
    //Log message: "createAudioSettingsCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18242 = 0x18242;
    //Log message: "createAudioSettingsCallback().onSuccess()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18243 = 0x18243;
    //Log message: "createAudioSettingsCallback().onSuccess() l.onResponse finished."
    public static final int LOG_ID_AUDIOMODEMANAGER_18244 = 0x18244;
    //Log message: "Exception on createAudioSettingsCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18245 = 0x18245;
    //Log message: "createAudioSettingsCallback().onFailure()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18246 = 0x18246;
    //Log message: "RemoteException on createAudioSettingsCallback()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18247 = 0x18247;
    //Log message: "RemoteException on isGen5FeaturesActive()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18248 = 0x18248;
    //Log message: "RemoteException on setEndPointStreamChangeResult()"
    public static final int LOG_ID_AUDIOMODEMANAGER_18249 = 0x18249;
    //Log message: "registerOnEndPointStreamChangeListener()"
    public static final int LOG_ID_AUDIOMODEMANAGER_1824A = 0x1824A;

    /**
     * LogIDs for messaging from AudioSignalProcessingService
     * {@link AudioSignalProcessingService}.
     * Unique within FunctionID, used for binding data from AUD_SIG_PROC_MGR.LOG to LogViewer's
     * output.
     * This number must be used in LogViewer's logformat AUD_SIG_PROC_MGR.csv.
     */

    //Log message: "AudioSignalProcessingService()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19001 = 0x19001;
    //Log message: "start()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19002 = 0x19002;
    //Log message: "RemoteException on start()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19003 = 0x19003;
    //Log message: "stop()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19004 = 0x19004;
    //Log message: "RemoteException on stop()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19005 = 0x19005;
    //Log message: "enable()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19006 = 0x19006;
    //Log message: "RemoteException in enable()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19007 = 0x19007;
    //Log message: "disable()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19008 = 0x19008;
    //Log message: "RemoteException in disable()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19009 = 0x19009;
    //Log message: "setConfigData()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19010 = 0x19010;
    //Log message: "RemoteException on setConfigData()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19011 = 0x19011;
    //Log message: "startAudioSignalProcessingDebugService()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19012 = 0x19012;
    //Log message: "RemoteException on startAudioSignalProcessingDebugService()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19013 = 0x19013;
    //Log message: "stopAudioSignalProcessingDebugService()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19014 = 0x19014;
    //Log message: "RemoteException on stopAudioSignalProcessingDebugService()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19015 = 0x19015;
    //Log message: "setMicMute()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19016 = 0x19016;
    //Log message: "RemoteException on setMicMute()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19017 = 0x19017;
    //Log message: "getMicMute()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19018 = 0x19018;
    //Log message: "RemoteException on getMicMute()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19019 = 0x19019;
    //Log message: "setMicGain(): gainValue"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19020 = 0x19020;
    //Log message: "RemoteException on setMicGain()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19021 = 0x19021;
    //Log message: "getMicGain()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19022 = 0x19022;
    //Log message: "RemoteException on getMicGain()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19023 = 0x19023;
    //Log message: "setMode()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19024 = 0x19024;
    //Log message: "RemoteException on setMode()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19025 = 0x19025;
    //Log message: "getInstance()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19026 = 0x19026;
    //Log message: "setBinder()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19027 = 0x19027;
    //Log message: "Exception on mOnMicMuteStateListeners"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19028 = 0x19028;
    //Log message: "onMicMuteStateChanged()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19029 = 0x19029;
    //Log message: "registerOnMicMuteStateListenerCallback()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902A = 0x1902A;
    //Log message: "RemoteException on registerOnMicMuteStateListener()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902B = 0x1902B;
    //Log message: "unRegisterOnMicMuteStateListenerCallback()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902C = 0x1902C;
    //Log message: "RemoteException on unregisterOnMicMuteStateListener()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902D = 0x1902D;
    //Log message: "registerOnMicMuteStateListener()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902E = 0x1902E;
    //Log message: "unregisterOnMicMuteStateListener()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902F = 0x1902F;
    //Log message: "onMicMuteStateChanged()"
    public static final int LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19030 = 0x19030;

    /**
     * LogIDs for messaging from EQToolConnector.
     * {@link EQToolConnector}.
     * Unique within FunctionID, used for binding data from AUD_MODE_SRV.LOG to LogViewer's
     * output.
     * This number must be used in LogViewer's logformat AUD_MODE_SRV.csv.
     */

    //Log message: "EQToolConnector()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20001 = 0x20001;
    //Log message: "tryConnectToEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20002 = 0x20002;
    //Log message: "cleanupConnection()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20003 = 0x20003;
    //Log message: "IOException on cleanupConnection()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20004 = 0x20004;
    //Log message: "writeToEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20005 = 0x20005;
    //Log message: "SocketException on writeToEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20006 = 0x20006;
    //Log message: "IOException on writeToEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20007 = 0x20007;
    //Log message: "sendEqDataToVcpu()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20008 = 0x20008;
    //Log message: "readFromEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20009 = 0x20009;
    //Log message: "SocketException on readFromEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_2000A = 0x2000A;
    //Log message: "IOException on readFromEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_2000B = 0x2000B;
    //Log message: "connectToEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_2000C = 0x2000C;
    //Log message: "SocketException on connectToEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_2000D = 0x2000D;
    //Log message: "IOException on connectToEqTool()"
    public static final int LOG_ID_EQTOOLCONNECTOR_2000E = 0x2000E;
    //Log message: "startEqToolThread()"
    public static final int LOG_ID_EQTOOLCONNECTOR_2000F = 0x2000F;
    //Log message: "stopEqToolThread()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20010 = 0x20010;
    //Log message: "IOException on stopEqToolThread()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20011 = 0x20011;
    //Log message: "InterruptException on sendEqDataToVcpu()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20012 = 0x20012;
    //Log message: "IOException on EQToolConnector()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20013 = 0x20013;
    //Log message "runEqToolThread()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20014 = 0x20014;
    //Log message "SocketException on runEqToolThread()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20015 = 0x20015;
    //Log message "Timeout for EqParameterResponse on sendEqDataToVcpu()"
    public static final int LOG_ID_EQTOOLCONNECTOR_20016 = 0x20016;

    private static DLog sInstanceAudModeSrv = new DLog(FUNC_ID_AUD_MODE_SRV);
    private static DLog sInstanceAudMicSrv = new DLog(FUNC_ID_AUD_MIC_SRV);
    private static DLog sInstanceAudSigProcSrv = new DLog(FUNC_ID_AUD_SIG_PROC_SRV);
    private static DLog sInstanceAudModeMgr = new DLog(FUNC_ID_AUD_MODE_MGR);
    private static DLog sInstanceAudMicMgr = new DLog(FUNC_ID_AUD_MIC_MGR);
    private static DLog sInstanceAudSigProcMgr = new DLog(FUNC_ID_AUD_SIG_PROC_MGR);

    private final int mFuctionId;

    private static final int MAX_STRING_LENGTH = 100;

    private DLog(@FuncId int functId) {
        mFuctionId = functId;

        FixedLogdogCyclic.getInstance(mFuctionId).initialize();
    }

    public static DLog getInstanceForAudModeSrv() {
        return sInstanceAudModeSrv;
    }

    public static DLog getInstanceForAudMicSrv() {
        return sInstanceAudMicSrv;
    }

    public static DLog getInstanceForSigProcSrv() {
        return sInstanceAudSigProcSrv;
    }

    public static DLog getInstanceForAudModeMgr() {
        return sInstanceAudModeMgr;
    }

    public static DLog getInstanceForAudMicMgr() {
        return sInstanceAudMicMgr;
    }

    public static DLog getInstanceForSigProcMgr() {
        return sInstanceAudSigProcMgr;
    }

    public void terminate() {
        FixedLogdogCyclic.getInstance(mFuctionId).terminate();
    }

    public void e(int logId, Object... params) {

        logdogMsg(logId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    public void d(int logId, Object... params) {

        logdogMsg(logId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    public void i(int logId, Object... params) {

        logdogMsg(logId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    public void w(int logId, Object... params) {

        logdogMsg(logId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    private void logdogMsg(int logId, int logLvl, Object... params) {
        LogdogCyclicData logData = new LogdogCyclicData(logId);
        if (params == null) {
            logData.make();
            FixedLogdogCyclic.getInstance(mFuctionId).write(logData, logLvl);
            return;
        }
        for (Object param : params) {
            if (param == null) {
                String str = "null";
                logData.put(str.length(), str);
            } else if (param instanceof String) {
                String str = param.toString();
                // If string is too long take only last 100 characters
                str = trimToLength(str, MAX_STRING_LENGTH);
                logData.put(str.length(), str);
            } else if (param instanceof Integer) {
                int n = (int) param;
                logData.put(n);
            } else if (param instanceof Boolean) {
                boolean b = (boolean) param;
                logData.put(b);
            } else if (param instanceof Long) {
                long l = (long) param;
                logData.put(l);
            } else if (param instanceof Throwable) {
                String str = ((Throwable) param).getMessage();
                if (str == null) {
                    str = param.getClass().getName();
                }
                str = trimToLength(str, MAX_STRING_LENGTH);
                logData.put(str.length(), str);
            } else {
                // nothing to do here
            }
        }
        logData.make();
        FixedLogdogCyclic.getInstance(mFuctionId).write(logData, logLvl);
    }

    public void logOnCreate(String className) {
        ServiceLog serviceLog = new ServiceLog(mFuctionId, className);
        serviceLog.logOnCreate();
    }

    public void logOnStartCommand(String className) {
        ServiceLog serviceLog = new ServiceLog(mFuctionId, className);
        serviceLog.logOnStartCommand();
    }

    public void logOnDestroy(String className) {
        ServiceLog serviceLog = new ServiceLog(mFuctionId, className);
        serviceLog.logOnDestroy();
    }

    public static String getErrorLineFromException(Exception e) {
        if (e == null) {
            return String.format(EXCEPTION_MSG_FORMAT, EXCEPTION_NULL_MSG);
        }
        if (e.getStackTrace() == null || e.getStackTrace().length < 1) {
            return String.format(EXCEPTION_MSG_FORMAT, EXCEPTION_STACKTRACE_EMPTY_MSG);
        }
        return String.format(EXCEPTION_MSG_FORMAT, e.getStackTrace()[0].getFileName() + ":"
                + e.getStackTrace()[0].getLineNumber()).substring(0, EXCEPTION_LOG_LENGTH);
    }

    public static String getErrorClassFromException(Exception e) {
        if (e == null) {
            return String.format(EXCEPTION_MSG_FORMAT, EXCEPTION_NULL_MSG);
        }
        if (e.getStackTrace() == null || e.getStackTrace().length < 1) {
            return String.format(EXCEPTION_MSG_FORMAT, EXCEPTION_STACKTRACE_EMPTY_MSG);
        }
        String messageFromException = e.getStackTrace()[0].toString();
        int dotIndex = e.getStackTrace()[0].getClassName().lastIndexOf('.');
        if (dotIndex > 0) {
            messageFromException = e.getStackTrace()[0].getClassName().substring(dotIndex + 1) + "."
                    + e.getStackTrace()[0].getMethodName();
        }
        return String.format(EXCEPTION_MSG_FORMAT, messageFromException).substring(0,
                EXCEPTION_LOG_LENGTH);
    }

    public static String getErrorPackageFromException(Exception e) {
        if (e == null) {
            return String.format(EXCEPTION_MSG_FORMAT, EXCEPTION_NULL_MSG);
        }
        if (e.getStackTrace() == null || e.getStackTrace().length < 1) {
            return String.format(EXCEPTION_MSG_FORMAT, EXCEPTION_STACKTRACE_EMPTY_MSG);
        }
        String messageFromException = e.getStackTrace()[0].toString();
        int dotIndex = e.getStackTrace()[0].getClassName().lastIndexOf('.');
        if (dotIndex > 0) {
            messageFromException = e.getStackTrace()[0].getClassName().substring(0, dotIndex);
        }
        return String.format(EXCEPTION_MSG_FORMAT, messageFromException).substring(0,
                EXCEPTION_LOG_LENGTH);
    }

    public static String getErrorTypeFromException(Exception e) {
        if (e == null) {
            return String.format(EXCEPTION_MSG_FORMAT, EXCEPTION_NULL_MSG);
        }
        return String.format(EXCEPTION_MSG_FORMAT, e.toString()).substring(
                0, EXCEPTION_LOG_LENGTH);
    }

    /**
     * Returns last maxLength characters from str
     *
     * @param str       input string
     * @param maxLength maximum allowed string length
     * @return last maxLength characters from str
     */
    private static String trimToLength(@NonNull String str, int maxLength) {
        // If string is too long take only last 100 characters
        if (str.length() > maxLength) {
            str = str.substring(str.length() - maxLength);
        }

        return str;
    }
}
