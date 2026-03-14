/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
 package com.mitsubishielectric.ahu.appservice.ota.rb;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.*;
import java.util.List;

import static java.util.Arrays.asList;

public final class OtaWifiRBUpdateLog {
    public static final class LogID {
        // WifiUpdateService
        public static final Integer OnStartCommandEnter          = 101;
        public static final Integer OnStartCommandExit           = 102;
        public static final Integer DPDownloadProgress           = 105;
        public static final Integer SelfReboot                   = 106;
        public static final Integer ISMException                 = 107;
        public static final Integer WhatsNewAvailable            = 111;
        public static final Integer WhatsNewTextIsNull           = 112;
        public static final Integer FeatureSetNotAvailable       = 113;
        public static final Integer FeatureSetInternalError      = 114;
        public static final Integer InitServiceEnter             = 115;
        public static final Integer InitServiceExit              = 116;
        public static final Integer ConnectToEsm                 = 117;
        public static final Integer InitializationComplete       = 118;
        public static final Integer WIFI_GENERAL                 = 119;


        // Unpacker
        public static final Integer UnpackerIOException          = 250;

        // State machine
        public static final Integer SmLog                        = 300;
        public static final Integer SmError                      = 301;
        public static final Integer NoFreeSpaceAvailable         = 303;
        public static final Integer WaitingForRVCStateChange     = 304;
        public static final Integer RVCNotDisplayed              = 305;

        // UpdateScheduler
        public static final Integer US_CPU_COM_EXCEPTION         = 350;
        public static final Integer US_SCHEDULE_UPDATE           = 351;
        public static final Integer US_SCHEDULE_UPDATE_RESULT    = 352;
        public static final Integer US_CONFIRM_SCHEDULE_UPDATE   = 353;
        public static final Integer US_EXECUTE_SCHEDULE_UPDATE   = 354;
        public static final Integer US_SCHEDULE_UPDATE_STR       = 355;

        // UpdateScheduler
        public static final Integer PERSISTENT_SCHEDULER         = 360;

        //Smm Adapter
        public static final Integer GotEvent                     = 500;
        public static final Integer DMA_VAR_ERROR                = 501;
        public static final Integer DMA_VAR_DL_PROGRESS          = 502;
        public static final Integer D2B_S_INIT_USER_SCOMO_SENT   = 503;
        public static final Integer D2B_S_INIT_USER_SCOMO_SENT_E = 504;

        //Smm EngModeSmmAdapter
        public static final Integer ENG_MODE_ADAPTER_GOT_EVENT   = 515;
        public static final Integer ENG_MODE_DMA_VAR_ERROR       = 516;

        //RBClient
        public static final Integer RBClient                     = 525;

        //TBMFreeUpdateTrigger
        public static final Integer TBM_FREE_TRIGGER_REASON      = 530;

        //FOTAClassFactory
        public static final Integer FOTA_STATE_MACHINE           = 535;

        //IEngModeServiceImpl
        public static final Integer EngModeMessage                = 574;
        public static final Integer ConditionCheck                = 576;
        public static final Integer PkgFormatVerCheck             = 577;
        public static final Integer AutoLogAfterUpdateSuccess     = 578;
        public static final Integer VcpuUpdateCommunicationMethod = 579;
        public static final Integer NetworkPath                   = 580;
        public static final Integer UseDevServer                  = 581;

        // ServerURLResolver
        public static final Integer ServerUrlResolver             = 585;

        // NetworkSelectionManager
        public static final Integer NSM_TBMAvailTimeout           = 588;
        public static final Integer NSM_WiFiAvailTimeout          = 589;
        public static final Integer NetworkSelectionManager       = 590;

        //WiFiClientHelper
        public static final Integer WiFiClientHelper              = 595;

        //Misc
        public static final Integer WIFI_MODE_SWITCHER           = 600;
        public static final Integer CMS_IS_NULL                  = 601;
        public static final Integer CANT_CONNECT_TO_CMS          = 602;
        public static final Integer WIFI_MODE_SWITCHER_MSG       = 603;

        //ConditionChecker
        public static final Integer CC_SKIP_BATTERY_CHECK        = 610;
        public static final Integer CC_BATTERY_CONDITION_MET     = 611;
        public static final Integer CC_CHECK_IGNITION_DURATION   = 612;
        public static final Integer CC_CHECK_IGNITION_COUNTER    = 613;
        public static final Integer CC_CHECK_DAYS_COUNTER        = 614;
        public static final Integer CCH_IGNITION_START           = 615;
        public static final Integer CCH_IGNITION_STOP            = 616;
        public static final Integer CC_GENERAL_MESSAGE           = 617;

        // FOTAStateMachine
        public static final Integer FOTA_SM_MESSAGE              = 620;
        public static final Integer COMP_ID                      = 621;

        //TCClientManager
        public static final Integer TCClientManager              = 630;
    }

    public static List<LogFormat> logMessageFormats = asList(
        // WifiUpdateService
        new LogFormat(LogID.OnStartCommandEnter,
            "WifiUpdateService: +OnStartCommand"),
        new LogFormat(LogID.OnStartCommandExit,
            "WifiUpdateService: -OnStartCommand"),
        new LogFormat(LogID.DPDownloadProgress,
            "WifiUpdateService: Package download progress: %d",
                asList(new DisplayTypeDecInt("Progress"))),
        new LogFormat(LogID.SelfReboot,
            "WifiUpdateService: Self reboot will occur in %d msec",
                asList(new DisplayTypeDecInt("Time, ms"))),
        new LogFormat(LogID.ISMException,
            "WifiUpdateService: ISM exception: %s",
                asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.WhatsNewAvailable,
            "WifiUpdateService: WhatsNewText is available"),
        new LogFormat(LogID.WhatsNewTextIsNull,
            "WifiUpdateService: WhatsNewText is not available"),
        new LogFormat(LogID.FeatureSetNotAvailable,
            "WifiUpdateService: FeatureSet is not available"),
        new LogFormat(LogID.InitServiceEnter,
            "WifiUpdateService: +InitService"),
        new LogFormat(LogID.InitServiceExit,
            "WifiUpdateService: -InitService"),
        new LogFormat(LogID.ConnectToEsm,
            "WifiUpdateService: onStartCommand intent is null, connecting to ESM"),
        new LogFormat(LogID.InitializationComplete,
            "WifiUpdateService: onInitializationComplete"),
        new LogFormat(LogID.FeatureSetInternalError,
            "WifiUpdateService: FeatureSet internal error"),
        new LogFormat(LogID.WIFI_GENERAL,
            "WiFiUpdateService: %s",
                asList(new DisplayTypeString(128, "Message"))),

        // Unpacker
        new LogFormat(LogID.UnpackerIOException,
            "Unpacker: Unpacker IO exception. %s",
                asList(new DisplayTypeString(128, "Exception"))),

        // State machine
        new LogFormat(LogID.SmLog,
            "StateMachine: log: %s",
                asList(new DisplayTypeString(256, "LogMsg"))),
        new LogFormat(LogID.SmError,
            "StateMachine: error: %s",
                asList(new DisplayTypeString(256, "LogError"))),
        new LogFormat(LogID.NoFreeSpaceAvailable,
            "StateMachine: There is no free space to download update package"),
        new LogFormat(LogID.WaitingForRVCStateChange,
            "StateMachine: Reboot can't be performed while rear camera surface is displayed"),
        new LogFormat(LogID.RVCNotDisplayed,
            "StateMachine: Rebooting, rear camera surface state changed to not displayed"),

        // UpdateScheduler
        new LogFormat(LogID.US_CPU_COM_EXCEPTION,
            "UpdateScheduler: CpuComException: %s",
            asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.US_SCHEDULE_UPDATE,
            "UpdateScheduler: Schedule update: %s",
            asList(new DisplayTypeString(128, "Data"))),
        new LogFormat(LogID.US_SCHEDULE_UPDATE_RESULT,
            "UpdateScheduler: Schedule update result: %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.US_CONFIRM_SCHEDULE_UPDATE,
            "UpdateScheduler: Confirm schedule update: %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.US_EXECUTE_SCHEDULE_UPDATE,
            "UpdateScheduler: Execute schedule update"),
        new LogFormat(LogID.US_SCHEDULE_UPDATE_STR,
            "UpdateScheduler: %s",
            asList(new DisplayTypeString(128, "Message"))),

        //PersistUpdateScheduler
        new LogFormat(LogID.PERSISTENT_SCHEDULER,
                "PersistUpdateScheduler: %s",
                asList(new DisplayTypeString(128, "Message"))),

        //Smm Adapter
        new LogFormat(LogID.GotEvent,
            "SMMAdapter: Got event from Smm - %s",
                asList(new DisplayTypeString(128, "Event"))),
        new LogFormat(LogID.DMA_VAR_ERROR,
            "SMMAdapter: DMA_VAR_ERROR -  %d",
                asList(new DisplayTypeDecInt("DMA_VAR_ERROR"))),
        new LogFormat(LogID.DMA_VAR_DL_PROGRESS,
            "SMMAdapter: DMA_VAR_DL_PROGRESS - %d",
                asList(new DisplayTypeDecInt("DMA_VAR_DL_PROGRESS"))),
        new LogFormat(LogID.D2B_S_INIT_USER_SCOMO_SENT,
            "SMMAdapter: D2B_SESS_INITIATOR_USER_SCOMO event has sent to Smm"),
        new LogFormat(LogID.D2B_S_INIT_USER_SCOMO_SENT_E,
            "SMMAdapter: Cant send D2B_SESS_INITIATOR_USER_SCOMO event to the Smm - %s",
                asList(new DisplayTypeString(128, "Exception"))),

        //EngMode Smm Adapter
        new LogFormat(LogID.ENG_MODE_ADAPTER_GOT_EVENT,
            "EngModeSmmAdapter: Got event from Smm - %s",
                asList(new DisplayTypeString(128, "Event"))),
        new LogFormat(LogID.ENG_MODE_DMA_VAR_ERROR,
            "EngModeSmmAdapter: ENG_MODE_DMA_VAR_ERROR -  %d",
                asList(new DisplayTypeDecInt("ENG_MODE_DMA_VAR_ERROR"))),

        //RBClient
        new LogFormat(LogID.RBClient,
            "RBClient: %s",
                asList(new DisplayTypeString(128, "Message"))),

        //TBMFreeUpdateTrigger
        new LogFormat(LogID.TBM_FREE_TRIGGER_REASON,
                "TBMFreeUpdateTrigger: Trigger update, reason: %s",
                asList(new DisplayTypeString(128, "Reason"))),

        //FOTAClassFactory
        new LogFormat(LogID.FOTA_STATE_MACHINE,
                "FOTAClassFactory: %s",
                asList(new DisplayTypeString(128, "StateMachine"))),

        //IEngModeServiceImpl
        new LogFormat(LogID.EngModeMessage,
            "IEngModeServiceImpl: %s",
                asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.ConditionCheck,
            "IEngModeServiceImpl: Condition check %s",
                asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PkgFormatVerCheck,
            "IEngModeServiceImpl: Package format version check %s",
                asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.AutoLogAfterUpdateSuccess,
            "IEngModeServiceImpl: AutoLog after success update %s",
                asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.VcpuUpdateCommunicationMethod,
                "IEngModeServiceImpl: V-CPU update communication method %s",
                asList(new DisplayTypeString(128, "Method"))),
        new LogFormat(LogID.NetworkPath,
            "IEngModeServiceImpl: Network path %s",
                asList(new DisplayTypeString(128, "Path"))),
        new LogFormat(LogID.UseDevServer,
            "IEngModeServiceImpl: Use development server %s",
                asList(new DisplayTypeString(128, "Value"))),

        // ServerUrlResolver
        new LogFormat(LogID.ServerUrlResolver,
            "ServerURLResolver: Region: %s",
                asList(new DisplayTypeString(128, "Value"))),

        //NetworkSelectionManagerMsg
        new LogFormat(LogID.NSM_WiFiAvailTimeout,
            "NetworkSelectionManager: %s timeout has expired. Sending DMA_VAR_STS_IS_WIFI_CONNECTED event to RB SMM",
                asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.NSM_TBMAvailTimeout,
                "NetworkSelectionManager: %s timeout has expired. Sending DMA_VAR_STS_IS_MOBILE_DATA_CONNECTED event to RB SMM",
                asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.NetworkSelectionManager,
            "NetworkSelectionManager: %s",
                asList(new DisplayTypeString(128, "Message"))),

        // WiFiClientHelper
        new LogFormat(LogID.WiFiClientHelper,
            "WiFiClientHelper: %s",
                asList(new DisplayTypeString(128, "Message"))),

        //Misc
        new LogFormat(LogID. WIFI_MODE_SWITCHER,
            "WifiModeSwitcher: Switching WiFi mode to %d",
                asList(new DisplayTypeDecInt("Mode"))),
        new LogFormat(LogID. CMS_IS_NULL,
            "WifiModeSwitcher: CMS is null"),
        new LogFormat(LogID. CANT_CONNECT_TO_CMS,
            "WifiModeSwitcher: Failed to initialize CMS, binder is null"),
        new LogFormat(LogID. WIFI_MODE_SWITCHER_MSG,
            "WifiModeSwitcher: %s"),

        //ConditionChecker
        new LogFormat(LogID.CCH_IGNITION_START,
            "ConditionChecker: IGNITION_ON_ENG_ON START %s",
                asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.CCH_IGNITION_STOP,
            "ConditionChecker: IGNITION_ON_ENG_ON STOP. Motor was running %s",
                asList(new DisplayTypeString(8, "Time"))),
        new LogFormat(LogID.CC_SKIP_BATTERY_CHECK,
            "ConditionChecker: Skip battery check result: true"),
        new LogFormat(LogID.CC_BATTERY_CONDITION_MET,
            "ConditionChecker: Battery condition is met: %s",
                asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.CC_CHECK_IGNITION_DURATION,
            "ConditionChecker: Check ignition duration result: %s",
                asList(new DisplayTypeString(128, "Result"))),

        new LogFormat(LogID.CC_CHECK_IGNITION_COUNTER,
            "ConditionChecker: IGN ON counter value is requested %d, %s",
                asList(new DisplayTypeDecInt("Counter"),
                        new DisplayTypeString(128, "Message"))),

        new LogFormat(LogID.CC_CHECK_DAYS_COUNTER,
            "ConditionChecker: %s",
                asList(new DisplayTypeString(128,"Message"))),

        new LogFormat(LogID.CC_GENERAL_MESSAGE,
            "ConditionChecker: %s",
                asList(new DisplayTypeString(128, "Message"))),

        // FOTAStateMachine
        new LogFormat(LogID.FOTA_SM_MESSAGE,
            "FOTAStateMachine: %s",
                asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.COMP_ID,
            "FOTAStateMachine: COMP_ID: %s",
                asList(new DisplayTypeString(128, "Value"))),

        // TCClientManager
        new LogFormat(LogID.TCClientManager,
        "TCClientManager: %s",
                      asList(new DisplayTypeString(128, "Message")))
    );
}
