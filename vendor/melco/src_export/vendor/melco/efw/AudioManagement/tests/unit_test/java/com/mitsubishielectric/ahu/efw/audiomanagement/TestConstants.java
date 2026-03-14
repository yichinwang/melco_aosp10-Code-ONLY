/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

public class TestConstants {

    /**
     * Utility classes should not have public constructors
     */
    private TestConstants() {
        // nothing to do here
    }

    /**
     * Illegal values for tests
     * add if not enough
     */
    public final static int ILLEGAL_VALUE_1 = -10;
    public final static int ILLEGAL_VALUE_2 = -11;
    public final static int ILLEGAL_VALUE_3 = -12;
    public final static int ILLEGAL_VALUE_4 = -13;
    public final static int ILLEGAL_VALUE_5 = -14;
    public final static int ILLEGAL_VALUE_6 = -15;
    public final static int ILLEGAL_VALUE_7 = -16;
    public final static int ILLEGAL_VALUE_8 = -17;
    public final static int ILLEGAL_VALUE_9 = -18;
    public final static int ILLEGAL_VALUE_10 = -19;

    public final static String ILLEGAL_STRING_1 = "Illegal string";

    public final static String NULL_POINTER_EXCEPTION = "java.lang.NullPointerException";
    public final static String ARRAY_INDEX_OUT_EXCEPTION =
            "java.lang.ArrayIndexOutOfBoundsException: 0";

    /**
     * Standard seqNo values for testing requestObjects
     */
    public final static int STANDARD_SEQUENCE_NUMBER_1 = 1;
    public final static int STANDARD_SEQUENCE_NUMBER_2 = 2;
    public final static int STANDARD_SEQUENCE_NUMBER_3 = 3;
    public final static int STANDARD_SEQUENCE_NUMBER_4 = 4;
    public final static int STANDARD_SEQUENCE_NUMBER_5 = 5;
    public final static int STANDARD_SEQUENCE_NUMBER_6 = 6;
    public final static int STANDARD_SEQUENCE_NUMBER_7 = 7;
    public final static int STANDARD_SEQUENCE_NUMBER_8 = 8;

    /**
     * Standard audioSetting value for testing requestObject
     */
    public final static int STANDARD_AUDIO_SETTING_VALUE_0 = 0;
    public final static int STANDARD_AUDIO_SETTING_VALUE_1 = 1;
    public final static int STANDARD_AUDIO_SETTING_VALUE_2 = 2;

    public static final byte PROXI_AUDIO_SYSTEM_TYPE_BASE = 0x00;
    public static final byte PROXI_AUDIO_SYSTEM_TYPE_FIAT_BOOSTER = 0x01;
    public static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_RU = 0x33;
    public static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_STANDARD_CAB_BASE = 0x51;
    public static final byte PNET_PROXI_CABIN_EQUALIZATION_CURVE_CREW_CAB_PREMIUM_2 = 0x58;
    public static final byte INTERNAL_AMP = 0x00;
    public static final byte EXTERNAL_AMP = 0x01;

    /**
     * Test client id for request object
     */
    public final static String CLIENT_ID_1 = "clientId1";
    public final static String CLIENT_ID_2 = "clientId2";
    public final static String CLIENT_ID_3 = "clientId3";
    public final static String CLIENT_ID_4 = "clientId4";
    public final static String CLIENT_ID_5 = "clientId5";
    public final static String CLIENT_ID_6 = "clientId6";
    public final static String CLIENT_ID_7 = "clientId7";
    public final static String CLIENT_ID_8 = "clientId8";

    /**
     * Package names for testing
     */
    public final static String TEST_PACKAGE = "com.android.test";
    public final static String TEST_PACKAGE_ILLEGAL = "bad.package.test";
    public final static String PLAY_BEEP_PACKAGE
            = "com.mitsubishielectric.ahu.efw.audiomanagement.action.PLAY_BEEP";


    public final static String FAIL_MESSAGE = "THIS CALLBACK SHOULD NOT BE CALLED";
    public final static String ERROR_MESSAGE = "Error, we cant do it";

    public final static String PASSED = "passed";

    /**
     * Time to sleep
     */
    public final static int TIME_TO_SLEEP = 10;

    /**
     * Pattern constant. We are using only second pattern,now. That's why PATTERN_ONE = 2
     */
    public final static int PATTERN_ONE = 2;
    public final static int PATTERN_TWO = 2;

    /**
     * Methods, fields and classes names to use in
     *
     * Needed because string literals should not be duplicated
     */

    //Fields
    public final static String AUDIO_STATE_MACHINE = "mAudioStateMachine";
    public final static String AUDIO_MODE_CONNECTOR = "mAudioModeConnector";
    public final static String THREADPOOLEXECUTOR = "mThreadPoolExecutor";
    public final static String SINGETHREADPOOLEXECUTOR = "mSingleThreadPoolExecutor";
    public final static String INFO_SEQ_PROCESSOR = "mInformationSequenceProcessor";
    public final static String SOURCE_CHANGE_SEQ_PROCESSOR = "mSourceChangeSequenceProcessor";
    public final static String ON_SIGNAL_SOURCE_LISTENERS = "mOnSignalSourceListeners";
    public final static String ON_CONFORMATION_TONE_LISTENERS = "mOnConfirmationToneListeners";
    public final static String ON_ALERT_LISTENERS = "mOnAlertListeners";
    public final static String CPU_COM_MANAGER = "mCpuComManager";
    public final static String MIC_MUTE_CHANGED_CALLBACK = "mMicMuteChangedCallback";

    public final static String CURRENT_AUDIO_MODE_STATUS = "mCurrentAudioModeStatus";
    public final static String AUDIO_MIC_DISPATCHER = "mAudioMicDispatcher";
    public final static String MIC_REQUEST_GRANTED = "isMicRequestGranted";
    public final static String BINDER = "mBinder";
    public final static String EXECUTOR = "mExecutor";
    public final static String SEQUENTIAL_EXECUTOR = "mSequentialExecutor";
    public final static String AUDIO_SETTINGS = "mAudioSettings";
    public final static String SAVED_AFI = "mSavedAfi";

    public final static String RESULT_LIST = "mResultList";
    public final static String AUDIO_INFORMATION_CALLBACK_LIST = "mAudioInformationCallbackList";
    public final static String AUDIO_TA_CALLBACK_LIST = "mAudioTACallbackList";
    public final static String AUDIO_ENTERTAINMENT_CALLBACK_LIST
            = "mAudioEntertainmentCallbackList";
    public final static String MUTE_STATE_GETTING_STATUS = "mMuteStateGettingStatus";
    public final static String MUTE_STATE_GETTING_RESPONSE_QUEUE = "mMuteStateGettingResponseQueue";

    public final static String AUDIO_SETTING_NOTIFICATION_QUEUE = "mAudioSettingNotificationQueue";
    public final static String VOLUME_GETTING_RESPONSE_QUEUE = "mVolumeGettingResponseQueue";
    public final static String ALARM_GETTING_RESPONSE_QUEUE = "mAlarmGettingResponseQueue";
    public final static String CONF_TONE_STATE_RESPONSE_QUEUE =
            "mConfirmationToneStateGettingResponseQueue";
    public final static String SIGNAL_SOURCE_STATE_RESPONSE_QUEUE =
            "mSignalSourceStateGettingResponseQueue";
    public final static String VOLUME_CHANGE_IGNORING_RESPONSE_QUEUE
            = "mVolumeChangeIgnoringResponseQueue";
    public final static String AUDIO_MODE_MANAGER_CONTROL_RESPONSE_QUEUE
            = "mAudioModeManagerControlResponseQueue";
    public final static String AUDIO_MODE_STATE_NOTIFICATION_QUEUE
            = "mAudioModeStateNotificationQueue";
    public final static String INFORMATION_INTERRUPT_RESPONSES
            = "mInformationInterruptResponses";
    public final static String LAST_AUDIO_INFORMATION_NOTIFICATION_QUEUE =
            "mLastAudioInformationNotificationQueue";
    public final static String VR_BLOWER_SETTING_RESPONSE_QUEUE = "mVrBlowerSettingResponseQueue";
    public final static String IS_VR_BLOWER_SETTINGS_ENABLED = "mIsVrBlowerSettingEnabled";

    public final static String INTERFACE = "mInterface";

    public final static String LISTENER = "mListener";
    public final static String ESM_BROADCAST_RECEIVER = "mExtSrvMgnBroadcastReceiver";
    public final static String FW_SERVICE_BROADCAST_RECEIVER = "mFwServiceRebootBroadcastReceiver";
    public final static String SYSTEM_FOCUS_LISTENER = "mSystemFocusListener";
    public final static String CPU_COM_SERVICE_LISTENER = "mCpuComServiceListener";
    public final static String VEHICLE_POWER_SERVICE_LISTENER = "mVehiclePowerServiceListener";
    public final static String ON_AUDIO_SOURCE_STATE_LISTENERS = "mOnAudioSourceStateListeners";
    public final static String VEHICLE_CONFIG_MANAGER = "mVehicleConfigManager";

    public final static String AUDIO_MODE_SERVICE_BROADCAST_RECEIVER
            = "mAudioModeServiceBroadcastReceiver";

    public final static String AUDIO_MODE_CONNECTOR_CALLBACK = "mAudioModeConnectorCallback";
    public final static String SHOULD_NOTIFY_END_POINT = "shouldNotifyEndPointService";
    public final static String AUDIO_MODE_SERVICE_INFO_CALLBACK =
            "mAudioModeServiceInformationCallback";
    public final static String AUDIO_MODE_SERVICE_TA_CALLBACK =
            "mAudioModeServiceTACallback";
    public final static String AUDIO_MODE_SERVICE_ENT_CALLBACK =
            "mAudioModeServiceEntertainmentCallback";
    public final static String AMP_SURROUND_NOTIFICATION_QUEUE =
            "mAmpSurroundAvailableNotificationQueue";
    public final static String AMP_SURROUND_NOTIFICATION_LISTENERS =
            "mAmpSurroundAvailableNotificationListeners";

    public final static String SOURCE_CHANGE_START_NOTIFICATIONS
            = "mSourceChangeStartNotifications";
    public final static String VOLUME_CHANGE_IGNORING_RESPONSES
            = "mVolumeChangeIgnoringResponses";
    public final static int GEN5_FEATURES_ON = 1;
    public final static int GEN5_FEATURES_OFF = 0;
    public final static int GEN5_FEATURES_NOT_REQUESTED = -1;
    public final static String IS_GEN5_FEATURES_ACTIVE = "mIsGen5FeaturesActive";
    public final static String GEN5_FEATURES_ACTIVE = "isGen5FeaturesActive";

    public final static String MODEL = "MODEL";
    public final static String IS_DEEP_BUFFER_MUTED = "mIsDeepBufferMuted";
    public final static String SET_PARAMETERS_HANDLER = "mSetParametersHandler";
    public final static String PROCESSING_START =
            "AUDIO_SIGNAL_PROCESSING_START";
    public final static String PROCESSING_ENABLE =
            "AUDIO_SIGNAL_PROCESSING_ENABLE";
    public final static String PROCESSING_CONF =
            "AUDIO_SIGNAL_PROCESSING_CONF";
    public final static String PROCESSING_RATE =
            "AUDIO_SIGNAL_PROCESSING_RATE";
    public final static String PROCESSING_USE_CASE =
            "AUDIO_SIGNAL_PROCESSING_USE_CASE";
    public final static String CREATE_SCD_CACHE =
            "AUDIO_SIGNAL_PROCESSING_CREATE_SCD_CACHE";
    public final static String PROCESSING_MIC_MUTE =
            "AUDIO_SIGNAL_PROCESSING_MIC_MUTE";
    public final static String PROCESSING_MIC_GAIN =
            "AUDIO_SIGNAL_PROCESSING_MIC_GAIN";
    public final static String PROCESSING_TOGGLE_MUTE_STATE =
            "AUDIO_SIGNAL_PROCESSING_TOGGLE_MUTE_STATE";
    public final static String VEHICLE_LINE_CONFIGURATION = "VEHICLE_LINE_CONFIGURATION";
    public final static String MODEL_TORO = "MODEL_TORO";
    public final static String STRING_TORO = "STRING_TORO";
    public final static String MODEL_STRADA = "MODEL_STRADA";
    public final static String STRING_STRADA = "STRING_STRADA";
    public final static String SWAP_MIC_IN_CHANNELS =
            "AUDIO_SIGNAL_PROCESSING_SWAP_MIC_IN_CHANNELS";
    public final static String VEHICLE_MODEL = "VEHICLE_MODEL";
    public final static String PROXI_DRIVER_SIDE = "PROXI_DRIVER_SIDE";
    public final static String RU = "RU";
    public final static String HDCC = "HDCC";
    public final static String DJD2 = "DJ/D2";
    public final static String DT = "DT";
    public static final String AUDIO_SYSTEM_TYPE_CONFIG_KEY = "PROXI_AUDIO_SYSTEM_TYPE";
    public static final String END_POINT_RESPONSE_RECEIVED = "mEndPointServiceResponseReceived";
    public static final String END_POINT_START_FIRST_ATTEMPT = "mIsEndPointStartFirstAttempt";
    public static final String END_POINT_STREAM_CHANGE_RESULT = "mEndPointStreamChangeResult";
    public static final String PNET_PROXI_CABIN_EQUALIZATION_CURVE_NUMBER =
            "PNET_PROXI_CABIN_EQUALIZATION_CURVE_NUMBER";
    public static final String CAN_ARCHI_CONFIG_KEY = "CAN_ARCHI";
    public static final byte CAN_ARCHI_ATLHI = (byte) 0x02;
    public static final byte CAN_ARCHI_PNET = (byte) 0x03;
    public static final String ME_VEHICLE_LINE_CONFIG_KEY = "ME_VEHICLE_LINE_CONFIGURATION";
    public static final byte HDCC25_ME_VEHICLE_LINE_CONFIG = (byte) 0x82;
    public final static String AUDIO_SIGNAL_PROCESSING_AUDIO_MANAGER = "mAudioManager";
    public final static String SCD_PARAMETERS_DEFAULT_PATH = "DT/0";
    public final static String M_DLOG = "mDLog";
    public final static String S_INSTANCE = "sInstance";
    public final static String S_BINDER = "sBinder";
    public final static String AUDIO_ROUTING_POLICY = "mAudioRoutingPolicy";
    public final static String EQ_TOOL_CONNECTOR = "mEqToolConnector";
    public final static String EQ_PARAMETER_RESPONSE_QUEUE = "mEqParameterResponseQueue";
    //Methods
    public final static String ABANDON_AUDIO_FOCUS = "abandonAudioFocus";
    public final static String AUDIO_OUTPUT_ACTION = "audioOutputAction";
    public final static String AUDIO_SOURCE_ID_FOR_FOCUS_INFO = "audioSourceIdForFocusInfo";
    public final static String THEMED_SOUNDS_ENABLED =
            "themedSoundsEnabled";

    public final static String CHECK_VOLUME_CHANGE_IGNORING_REQUEST_OFF
            = "checkVolumeChangeIgnoringRequestOff";
    public final static String REGISTER_TO_EXTENDED_SERVICE_MANAGER =
            "registerToExtendedServiceManager";
    public final static String CONNECT_TO_VEHICLE_POWER_SERVICE = "connectToVehiclePowerService";
    public final static String CURRENT_STATUS = "mCurrentStatus";

    public final static String DO_3RD_RARTY_ACTION = "do3rdPartyAppAction";

    public final static String M_CURRENT_MIC_INFO = "mCurrentMicInfo";
    public final static String GET_AUDIO_FOCUS_LOSS = "getAudioFocusLoss";
    public final static String GET_CURRENT_REASON_INFO = "getCurrentReasonInfo";
    public final static String GET_ID_FOR_AUDIO_MIC_LISTENER = "getIdForAudioMicListener";
    public final static String GET_NEXT_ENTERTAINMENT_PRIORITY = "getNextEntertainmentPriority";
    public final static String GET_PATTERN = "getPattern";
    public final static String GET_READABLE_RESULT = "getReadableResult";
    public final static String GEN_KEY = "genKey";

    public final static String INTERRUPT_CANCEL = "interruptCancel";
    public final static String INTERRUPT_PRIORITY_TYPE_FOR_ID = "interruptPriorityTypeForId";
    public final static String INTERRUPT_START = "interruptStart";
    public final static String INTERRUPT_STOP = "interruptStop";
    public final static String GET_PAUSED_ENTERTAINMENT = "getPausedEntertainment";

    public final static String LAST_AUDIO_PROCESSING = "lastAudioProcessing";

    public final static String MAKE_LISTENER_STRING = "makeListenerString";

    public final static String NOTIFY_AUDIO_MODE_STATE = "notifyAudioModeState";

    public final static String ON_AUDIO_FOCUS_ABANDON = "onAudioFocusAbandon";
    public final static String ON_AUDIO_FOCUS_REQUEST = "onAudioFocusRequest";
    public final static String ON_AUDIO_MODE_OFF = "onAudioModeOff";
    public final static String ON_AUDIO_MODE_ON = "onAudioModeOn";
    public final static String ON_PLAY_ALERT_RESPONSE = "onPlayAlertResponse";
    public final static String START_ALERT_MEDIA_PLAYER = "startAlertMediaPlayer";
    public final static String ON_SIGNAL_SOURCE_STATE_CHANGED = "onSignalSourceStateChanged";
    public final static String ON_3RD_PARTY_FOCUS_ABANDON = "on3rdPartyFocusAbandon";
    public final static String ON_3RD_PARTY_FOCUS_REQUEST = "on3rdPartyFocusRequest";

    public final static String PLAY_ALERT = "playAlert";
    public final static String PROCESS = "process";
    public final static String PROCESS_ARBITRATION_RESULT = "processArbitrationResult";

    public final static String REGISTER_AUDIO_CALLBACK = "registerAudioCallback";
    public final static String REQUEST_ALERT_PLAY_STOP = "requestAlertPlayStop";
    public final static String REQUEST_AUDIO_OUTPUT = "requestAudioOutput";
    public final static String REQUEST_CHANGE_AUDIO_SETTINGS = "requestChangeAudioSetting";
    public final static String REQUEST_SOURCE_CHANGE_START = "requestSourceChangeStart";
    public final static String ROUTE_FOR_USAGE = "routeForUsage";

    public final static String SEND_CALLBACK_FOR_ENTERTAINMENT_SOURCE
            = "sendCallbackForEntertainmentSource";
    public final static String SEND_CALLBACK_FOR_INFORMATION_SOURCE
            = "sendCallbackForInformationSource";
    public final static String SEND_CALLBACK_FOR_TA_SOURCE
            = "sendCallbackForTASource";
    public final static String SETUP_ROUTING_SETTINGS = "setupRoutingSettings";
    public final static String GET_USER_ID = "getUserId";
    public final static String START_INTERRUPT = "startInterrupt";
    public final static String SOURCE_CHANGE_END = "sourceChangeEnd";
    public final static String SOURCE_CHANGE_REQUEST = "sourceChangeRequest";
    public final static String SOURCE_CHANGE_START = "sourceChangeStart";
    public final static String SUBSCRIBE_TO_VCPU_RESPONSES = "subscribeToVCpuResponses";
    public final static String SELECT_SCD_PARAMETERS_ACCORDING_TO_CAR_MODEL =
            "selectScdParametersAccordingToCarModel";
    public final static String REQUEST_AUDIO_SETTINGS_FROM_VCPU = "requestAudioSettingFromVCPU";
    public final static String ON_REGISTER_TO_EXTENDED_SERVICE_MANAGER =
            "onRegisteredToExtendedServiceManager";
    public final static String UPDATE_CONNECTOR_AFTER_CPU_COM_RESTART =
            "updateConnectorAfterCpuComRestart";
    public final static String NOTIFY_SIGNAL_SOURCE_STATUS_LISTENERS =
            "notifySignalSourceStatusListeners";
    public final static String NOTIFY_CONFIRMATION_TONE_STATUS_LISTENERS =
            "notifyConfirmationToneStatusListeners";
    public final static String NOTIFY_ALERT_STATUS_LISTENERS =
            "notifyAlertStatusListeners";
    public final static String NOTIFY_MIC_MUTE_LISTENERS = "notifyMicMuteListeners";
    public final static String NOTIFY_AMP_SURROUND_LISTENERS =
            "notifyAmpSurroundAvailableStateListeners";
    public final static String NOTIFY_AUDIO_SETTINGS_LISTENERS =
            "notifyAudioSettingsChangedListeners";
    public final static String CLASSIFY_TYPE = "classifyType";

    public final static String REGISTER_AUDIO_DEVICE_CALLBACK = "registerAudioDeviceCallback";

    public final static String UPDATE_ROUTING_SETTINGS = "updateRoutingSettings";

    public final static String DO_ACTION = "doActions";

    public final static String GET_ACTIVE_SOURCE = "getActiveSources";

    public final static String SHUTDOWN = "shutdown";

    public final static String REQUEST_CONF_TONE_STOP = "requestConfTonePlayStop";

    public final static String ON_PLAY_CONFIRMATION_TONE_RESPONSE =
            "onPlayConfirmationToneResponse";
    public final static String PLAY_CONFIRMATION_TONE_METHOD = "playConfirmationTone";
    public final static String PLAY_ALERT_METHOD = "playAlert";

    public final static String UNBLOCK_RESPONCE_QUEUE = "unblockResponseQueues";

    public final static String START_CONFIRMATION_TONE_MEDIA_PLAYER =
            "startConfirmationToneMediaPlayer";

    public final static String PROCESS_TA_MUTE_CONTROL = "processTAMuteControl";
    public final static String NOTIFY_BT_AUDIO_FOCUS_WITH_BTA_ACTION =
            "notifyBTAudioFocusWithBTAAction";
    public final static String CLEAR_BTA_SAVED_AFI = "clearBTASavedAfi";
    public final static String SET_SAVED_AFI_FOR_BTA = "setSavedAfiForBTA";
    public final static String NOTIFY_RESULT_FOR_BTA_AUDIO_FOCUS = "notifyResultForBTAAudioFocus";

    public final static byte THEMED_SOUND_FIAT_LATAM = 0x05;
    public final static String SETTING_PATTERN_TWO = "settingPatternTwo";

    /* AudioSignalProcessingServiceImpl constants */
    public final static String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_STARTED_MODE =
            "AUDIO_SIGNAL_PROCESSING_STARTED_MODE";
    public final static String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START =
            "AUDIO_SIGNAL_PROCESSING_START";
    public final static String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START_TRUE =
            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START + "=true";
    public final static String AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START_FALSE =
            AUDIO_PARAMETER_AUDIO_SIGNAL_PROCESSING_START + "=false";
    public final static String REVERSE_MUTE_ON = "mReverseMuteOn";

    /* AudioSignalProcessingServiceImpl methods */
    public final static String GET_CURRENT_USECASE_FROM_HAL = "getCurrentUseCaseFromHal";
    public final static String PREPARE_ASP_FOR_ECALL =
            "prepareAudioSignalProcessingForEcall";
    public final static String SHOULD_IGNORE_REQUEST_IN_REVERSE_MUTE =
            "shouldIgnoreRequestInReverseMute";
    public final static String SHOULD_PREPARE_ASP_FOR_ECALL =
            "shouldPrepareAudioSignalProcessingForEcall";

    public final static String SHOULD_SEND_VR_BLOWER_REQUEST = "shouldSendVrBlowerSettingRequest";
    public final static String SEND_VR_BLOWER_REQUEST = "sendVrBlowerSettingRequest";
    public final static String CONNECT_TO_VEHICLE_CONFIG_SERVICE = "connectToVehicleConfigService";
    public final static String VR_BLOWER_SETTING_ENABLED = "vrBlowerSettingEnabled";

    /* EQToolConnector constants */

    public final static String EQ_TOOL_CLIENT_SOCKET_LOCK = "mEqToolClientSocketLock";
    public final static String EQ_TOOL_CLIENT_SOCKET = "mEqToolClientSocket";
    public final static String EQ_TOOL_SERVER_SOCKET = "mEqToolServerSocket";
    public final static String EQ_TOOL_DATA_IN = "mEqToolDataIn";
    public final static String EQ_TOOL_DATA_OUT = "mEqToolDataOut";
    public final static String EQ_TOOL_THREAD = "mEqToolThread";
    public final static String EQ_TOOL_IS_RUNNING = "mEqToolIsRunning";

    public final static String CLEANUP_CONNECTION = "cleanupConnection";
    public final static String READ_FROM_EQ_TOOL = "readFromEqTool";
    public final static String WRITE_TO_EQ_TOOL = "writeToEqTool";
    public final static String CONNECT_TO_EQ_TOOL = "connectToEqTool";
    public final static String STOP_EQ_TOOL_THREAD = "stopEqToolThread";
    public final static String SEND_EQ_DATA_TO_VCPU = "sendEqDataToVcpu";
    public final static String TRY_CONNECT_TO_EQ_TOOL = "tryConnectToEqTool";
    public final static String RUN_EQ_TOOL_THREAD = "runEqToolThread";
    public final static String START_EQ_TOOL_THREAD = "startEqToolThread";
    public final static String CAN_RUN = "canRun";

    public static final String EQTOOL_ENABLED_PROPERTY =
            "persist.audio.amm.eqtool.enabled";
    public static final String BUILD_TYPE_PROPERTY = "ro.build.type";
    public static final String PRE_RECORDED_ENABLED_PROPERTY =
            "persist.vendor.amm.pre_recorded_tones";

    /* InformationSequenceProcessor */

    public final static String FIELD_IS_INTERRUPTED = "mIsInterrupted";

    public final static String UPDATE_AUDIO_PATH = "updateAudioPath";

    public final static String ENT_SPEAKER_MUTED = "MMMM";

    public final static String LIST_CONTAINS_CHANGED_INF = "listContainsChangedInformationSource";

}
