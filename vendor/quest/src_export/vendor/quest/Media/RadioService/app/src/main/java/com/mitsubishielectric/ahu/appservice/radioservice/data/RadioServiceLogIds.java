/**
 * @file        RadioServiceLogIds.java
 * @brief       This class is for saving Log IDs for Radio Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rahul H
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

/**
 * @brief This class is for saving Log IDs for Radio Service
 */
public class RadioServiceLogIds {

    /**
     * Log Id's starting from 5001 to 7000 is reserved for Radio Service
     */
    private static final int RADIO_SRV_HEADER_ID_START = 5000;

    /**
     * Log Id's starting from 17001 to 20000 is reserved for Radio Service SR23
     */
    private static final int RADIO_SRV_SR23_HEADER_ID_START = 17000;

    /**
     * Variable to represent last stored band value in RadioServiceManager.
     */
    public static final int RADIO_SRV_INIT_LAST_BAND = RADIO_SRV_HEADER_ID_START + 1;

    /**
     * Variable to represent parameters of OnAudioFocusChange in RadioServiceManager.
     */
    public static final int RADIO_SRV_AUDIO_FOCUS = RADIO_SRV_HEADER_ID_START + 2;

    /**
     * Variable to represent OnAudioFocusChange event is not handled in RadioServiceManager.
     */
    public static final int RADIO_SRV_AUDIO_FOCUS_NOT_HANDLED = RADIO_SRV_HEADER_ID_START + 3;

    /**
     * Variable to represent the confirmation tone type in RadioServiceManager.
     */
    public static final int RADIO_SRV_CONFIRMATION_TONE_TYPE = RADIO_SRV_HEADER_ID_START + 4;

    /**
     * Variable to represent diagMode value of startDiagEngineeringMode in RadioServiceManager
     */
    public static final int RADIO_SRV_START_ENGINEERING_MODE = RADIO_SRV_HEADER_ID_START + 5;

    /**
     *Variable to represent empty
     */
    public static final int RADIO_SRV_PRESET_LIST_NOT_EMPTY = RADIO_SRV_HEADER_ID_START + 6;

    /**
     *Variable to represent invalid confirmation tone in RadioServiceManager.
     */
    public static final int RADIO_SRV_INVALID_CONFIRMATION_TONE = RADIO_SRV_HEADER_ID_START + 7;

    /**
     * Variable to represent radio historical data result RadioServiceManager.
     */
    public static final int RADIO_SRV_GET_RADIO_HISTORY = RADIO_SRV_HEADER_ID_START + 8;

    /**
     * Variable to represent  tune frequency status in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_TUNE_FREQUENCY = RADIO_SRV_HEADER_ID_START + 9;

    /**
     * Variable to represent request step status in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_STEP = RADIO_SRV_HEADER_ID_START + 10;

    /**
     * Variable to represent request seek status in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_SEEK = RADIO_SRV_HEADER_ID_START + 11;

    /**
     * Variable to represent request cancel seek status in RadioServiceManager.
     */
    public static final int RADIO_SRV_CANCEL_SEEK = RADIO_SRV_HEADER_ID_START + 12;

    /**
     * Variable to represent request stop seek status in RadioServiceManager.
     */
    public static final int RADIO_SRV_STOP_SEEK = RADIO_SRV_HEADER_ID_START + 13;

    /**
     * Variable to represent request change band result in RadioServiceManager.
     */
    public static final int RADIO_SRV_CHANGE_BAND = RADIO_SRV_HEADER_ID_START + 14;

    /**
     * Variable to represent request write device result in RadioServiceManager.
     */
    public static final int RADIO_SRV_WRITE_DEVICE = RADIO_SRV_HEADER_ID_START + 15;

    /**
     * Variable to represent request read device result in RadioServiceManager.
     */
    public static final int RADIO_SRV_READ_DEVICE = RADIO_SRV_HEADER_ID_START + 16;

    /**
     * Variable to represent configured region type in RadioServiceManager.
     */
    public static final int RADIO_SRV_CONFIGURED_REGION = RADIO_SRV_HEADER_ID_START + 17;

    /**
     * Variable to represent parameters of onAntennaStateChange in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_ANTENNA_CONNECTED = RADIO_SRV_HEADER_ID_START + 18;

    /**
     * Variable to represent parameters of onCurrentProgramInfoChanged in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_CURRENT_PROGRAM_INFO = RADIO_SRV_HEADER_ID_START + 19;

    /**
     * Variable to represent interfaceId of onCurrentProgramInfoChanged in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_INTERFACE_ID = RADIO_SRV_HEADER_ID_START + 20;

    /**
     * Variable to represent invalid interface id of onCurrentProgramInfoChanged in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_INVALID_INTERFACE_ID = RADIO_SRV_HEADER_ID_START + 21;

    /**
     * Variable to represent onFailedServiceChanged method entry in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_SERVICE_CHANGE_FAILED = RADIO_SRV_HEADER_ID_START + 22;

    /**
     * Variable to represent parameters of onMetaDataChanged in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_META_DATA_CHANGED_PROGRAM_INFO = RADIO_SRV_HEADER_ID_START + 23;

    /**
     * Variable to represent scan progress in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_SCAN_PROGRESS = RADIO_SRV_HEADER_ID_START + 24;

    /**
     * Variable to represent service change programInfo in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_SERVICE_CHANGE = RADIO_SRV_HEADER_ID_START + 25;

    /**
     * Variable to represent station list updated in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_STATION_LIST_UPDATED = RADIO_SRV_HEADER_ID_START + 26;

    /**
     * Variable to represent the size of the updated station list in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_STATION_LIST_UPDATED_ITEM = RADIO_SRV_HEADER_ID_START + 27;

    /**
     * Variable to represent tuner state change in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_TUNER_STATE_CHANGE = RADIO_SRV_HEADER_ID_START + 28;

    /**
     * Variable to represent invalid tuner state change in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_TUNER_STATE_INVALID = RADIO_SRV_HEADER_ID_START + 29;

    /**
     * Variable to represent invalid update tuner state in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_FW_INTERFACE_ID_INVALID = RADIO_SRV_HEADER_ID_START + 30;

    /**
     * Variable to represent the bind status of service connected in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SERVICE_CONNECTED = RADIO_SRV_HEADER_ID_START + 31;

    /**
     * Variable to represent on Service Disconnected method entry in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SERVICE_DISCONNECTED = RADIO_SRV_HEADER_ID_START + 32;

    /**
     * Variable to represent parameters of set band in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_BAND = RADIO_SRV_HEADER_ID_START + 33;

    /**
     * Variable to represent set band status in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_BAND_STATUS = RADIO_SRV_HEADER_ID_START + 34;

    /**
     * Variable to represent fmBandDescriptor of connectToTuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_VARIANT_CODING = RADIO_SRV_HEADER_ID_START + 35;

    /**
     * Variable to represent tune status in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_STATUS_BAND = RADIO_SRV_HEADER_ID_START + 36;

    /**
     * Variable to represent stationIdInfo of tune in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_STATION_ID = RADIO_SRV_HEADER_ID_START + 37;

    /**
     * Variable to represent tune mute type in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_MUTE_TYPE = RADIO_SRV_HEADER_ID_START + 38;

    /**
     * Variable to represent tune parameters in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_INFO = RADIO_SRV_HEADER_ID_START + 39;

    /**
     * Variable to represent tune band in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_PARAMS = RADIO_SRV_HEADER_ID_START + 40;

    /**
     * Variable to represent parameters of seek in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SEEK_PARAMS = RADIO_SRV_HEADER_ID_START + 41;

    /**
     * Variable to represent skipSubChannel of seek in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SEEK_SKIP_SUB_CHANNEL = RADIO_SRV_HEADER_ID_START + 42;

    /**
     * Variable to represent amBandDescripto of Connect To Tuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SAME_MARKET = RADIO_SRV_HEADER_ID_START + 43;

    /**
     * Variable to represent seek status in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SEEK_STATUS = RADIO_SRV_HEADER_ID_START + 44;

    /**
     * Variable to represent parameters of scan in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SCAN_PARAMS = RADIO_SRV_HEADER_ID_START + 45;

    /**
     * Variable to represent mConnectTuneStatus of Connect To Tuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_ANNOUNCEMENT_STATUS = RADIO_SRV_HEADER_ID_START + 46;

    /**
     * Variable to represent step status in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STEP_STATUS = RADIO_SRV_HEADER_ID_START + 47;

    /**
     * Variable to represent parameters of step in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STEP_PARAMS = RADIO_SRV_HEADER_ID_START + 48;

    /**
     * Variable to represent skipSubChannel parameter of step in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STEP_SKIP_SUB_CHANNEL = RADIO_SRV_HEADER_ID_START + 49;

    /**
     * Variable to represent diagHistoricalData of requestGetRadioHistoricalData in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_DIAG_HIST_DATA = RADIO_SRV_HEADER_ID_START + 50;

    /**
     * Variable to represent mConnectTuneStatus parameter of Connect To Tuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_META_DATA_FILTER_STATUS = RADIO_SRV_HEADER_ID_START + 51;

    /**
     * Variable to represent cancel scan status in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_CANCEL_SCAN = RADIO_SRV_HEADER_ID_START + 52;

    /**
     * Variable to represent the band of getStationList in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STATION_LIST_BAND = RADIO_SRV_HEADER_ID_START + 53;

    /**
     * Variable to represent fmSignalQuality in requestGetSignalQualityFm in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_DIAG_FM_SIG = RADIO_SRV_HEADER_ID_START + 54;

    /**
     * Variable to represent afSetting in requestGetSignalQualityFm in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_AF = RADIO_SRV_HEADER_ID_START + 55;

    /**
     * Variable to represent station list size in connectToTuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STATION_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 56;

    /**
     * Variable to represent cancel Scan type in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_CANCEL_SCAN_TYPE = RADIO_SRV_HEADER_ID_START + 57;

    /**
     * Variable to represent stationInfo of getStationList in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STATION_INFO = RADIO_SRV_HEADER_ID_START + 58;

    /**
     * Variable to represent stationInfoList size of getStationList in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STATION_INFO_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 59;

    /**
     * Variable to represent the status of Start Diag Engineering Mode in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_START_DIAG_STATUS = RADIO_SRV_HEADER_ID_START + 60;

    /**
     * Variable to represent the parameters of End Diag Engineering Mode in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_END_DIAG_MODE = RADIO_SRV_HEADER_ID_START + 61;

    /**
     * Variable to represent the status of End Diag Engineering Mode in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_END_DIAG_STATUS = RADIO_SRV_HEADER_ID_START + 62;

    /**
     * Variable to represent DiagAmSignalQuality of Request Get Signal Quality Am in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_DIAG_AM_SIG = RADIO_SRV_HEADER_ID_START + 63;

    /**
     * Variable to represent DiagAntennaStatus of requestGetAntennaStatus in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_DIAG_ANTENNA_STATUS = RADIO_SRV_HEADER_ID_START + 64;

    /**
     * Variable to represent the band of change wave band in RadioBandManager.
     */
    public static final int RADIO_MANAGER_CHANGE_WAVE_BAND = RADIO_SRV_HEADER_ID_START + 65;

    /**
     * Variable to represent the parameters of seek in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_SEEK = RADIO_SRV_HEADER_ID_START + 66;

    /**
     * Variable to represent the parameters of step in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_STEP = RADIO_SRV_HEADER_ID_START + 67;

    /**
     * Variable to represent the parameters of tune frequency in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_TUNE_FREQUENCY = RADIO_SRV_HEADER_ID_START + 68;

    /**
     * Variable to represent the stationIdInfo of tuneService in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_TUNE_SERVICE = RADIO_SRV_HEADER_ID_START + 69;

    /**
     * Variable to represent the stationIdInfo of tunePreset in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_TUNE_PRESET = RADIO_SRV_HEADER_ID_START + 70;

    /**
     * Variable to represent the tune scan result in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_TUNE_SCAN_RESULT = RADIO_SRV_HEADER_ID_START + 71;

    /**
     * Variable to represent the parameters of requestGetStationList in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_REQUEST_GET_STATION_LIST = RADIO_SRV_HEADER_ID_START + 72;

    /**
     * Variable to represent the parameters of Update tuned stationInfo in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_UPDATE_TUNED_STATION_INFO = RADIO_SRV_HEADER_ID_START + 73;

    /**
     * Variable to represent the diagMode of Start diag engineering mode in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_START_DIAG = RADIO_SRV_HEADER_ID_START + 74;

    /**
     * Variable to represent the parameters of requestGetCurrentStation in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQUEST_GET_CURRENT_STATION = RADIO_SRV_HEADER_ID_START + 75;

    /**
     * Variable to represent the parameters of requestGetSignalAm in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQUEST_GET_SIGNAL_AM = RADIO_SRV_HEADER_ID_START + 76;

    /**
     * Variable to represent the diagMode of End diag engineering mode in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_END_DIAG = RADIO_SRV_HEADER_ID_START + 77;

    /**
     * Variable to represent the parameters of requestGetAntennaStatus in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQUEST_GET_ANTENNA_STATUS = RADIO_SRV_HEADER_ID_START + 78;

    /**
     * Variable to represent the parameters of requestGetSignalQualtyFm in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQUEST_GET_SIGNAL_FM = RADIO_SRV_HEADER_ID_START + 79;

    /**
     * Variable to represent the parameters of requestRadioHistoricalData in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_GET_HISTORICAL_DATA = RADIO_SRV_HEADER_ID_START + 80;

    /**
     * Variable to represent the parameters of requestTuneFrequency in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_TUNE_FREQ = RADIO_SRV_HEADER_ID_START + 81;

    /**
     * Variable to represent the parameters of requestStep in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQ_STEP = RADIO_SRV_HEADER_ID_START + 82;

    /**
     * Variable to represent the parameters of requestSeek in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQ_SEEK = RADIO_SRV_HEADER_ID_START + 83;

    /**
     * Variable to represent the parameters of requestChangeBand in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQ_CHANGE_BAND = RADIO_SRV_HEADER_ID_START + 84;

    /**
     * Variable to represent the action of onAvailabilityChange in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_AVAILABILITY_CHANGE = RADIO_SRV_HEADER_ID_START + 85;

    /**
     * Variable to represent the parameters of onKeyCB in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_KEY_CB = RADIO_SRV_HEADER_ID_START + 86;

    /**
     * Variable to represent update status of Notify personal account change in profileManager
     */
    public static final int PROF_MNGR_PERSONAL_ACCT_CHANGE = RADIO_SRV_HEADER_ID_START + 87;

    /**
     * Variable to represent preset data of parseJsonData in profileManager
     */
    public static final int PROF_MNGR_PARSE_DATA = RADIO_SRV_HEADER_ID_START + 88;

    /**
     * Variable to represent interface id of onCurrentProgramInfoChanged in RadioFrameworkDiagEngListener.
     */
    public static final int RADIO_FW_DIAG_LISTENER_INTERFACE_ID = RADIO_SRV_HEADER_ID_START + 89;

    /**
     * Variable to represent the parameters of convertToAudioSourceId in RadioAudioManager.
     */
    public static final int RADIO_AUDIO_MNGR_SRC_TYPE = RADIO_SRV_HEADER_ID_START + 90;

    /**
     * Variable to represent the parameters of convertToSource in RadioAudioManager.
     */
    public static final int RADIO_AUDIO_MNGR_SRC_ID = RADIO_SRV_HEADER_ID_START + 91;

    /**
     * Variable to represent play confirmation tone type in RadioAudioManager.
     */
    public static final int RADIO_AUDIO_MNGR_CONFIRMATION_TONE = RADIO_SRV_HEADER_ID_START + 92;

    /**
     * Variable to represent play confirmation tone type in RadioAudioManager.
     */
    public static final int PRESET_MNGR_STORE_PRESET_STATION_INFO = RADIO_SRV_HEADER_ID_START + 93;

    /**
     * Variable to represent delete preset index in PresetManager.
     */
    public static final int PRESET_MNGR_DEL_PRESET = RADIO_SRV_HEADER_ID_START + 94;

    /**
     * Variable to represent diagMode of endDiagEngineeringMode in RadioServiceManager.
     */
    public static final int RADIO_SRV_END_ENGINEERING_MODE = RADIO_SRV_HEADER_ID_START + 95;

    /**
     * Variable to represent screen ON action in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_ACTION_SCREEN_ON = RADIO_SRV_HEADER_ID_START + 96;

    /**
     * Variable to represent screen OFF action in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_ACTION_SCREEN_OFF = RADIO_SRV_HEADER_ID_START + 97;

    /**
     * Variable to represent key browse enter in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_TUNE_BROWSE = RADIO_SRV_HEADER_ID_START + 98;

    /**
     * Variable to represent key preset press event in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_PRESET_PRESS_EVENT = RADIO_SRV_HEADER_ID_START + 99;

    /**
     * Variable to represent key seek down long press event in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_DOWN_LONG_PRESS_EVENT = RADIO_SRV_HEADER_ID_START + 100;

    /**
     * Variable to represent key seek down long release event in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_DOWN_LONG_RELEASE_EVENT = RADIO_SRV_HEADER_ID_START + 101;

    /**
     * Variable to represent key seek down press event in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_DOWN_PRESS_EVENT = RADIO_SRV_HEADER_ID_START + 102;

    /**
     * Variable to represent key seek up long release event in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_UP_LONG_RELEASE_EVENT = RADIO_SRV_HEADER_ID_START + 103;

    /**
     * Variable to represent key seek up press event in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_UP_PRESS_EVENT = RADIO_SRV_HEADER_ID_START + 104;

    /**
     * Variable to represent key seek up long press event in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_UP_LONG_PRESS_EVENT = RADIO_SRV_HEADER_ID_START + 105;

    /**
     * Variable to represent extended service connected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_CONNECTED = RADIO_SRV_HEADER_ID_START + 106;

    /**
     * Variable to represent extended service disconnected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_DISCONNECTED = RADIO_SRV_HEADER_ID_START + 107;

    /**
     * Variable to represent hmi external key service connected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_HMI_EXT_KEY_SERVICE_CONNECTED = RADIO_SRV_HEADER_ID_START + 108;

    /**
     * Variable to represent hmi external key service disconnected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_HMI_EXT_KEY_SERVICE_DISCONNECTED
            = RADIO_SRV_HEADER_ID_START + 109;

    /**
     * Variable to represent radio external key service connected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_RADIO_EXT_KEY_SERVICE_CONNECTED
            = RADIO_SRV_HEADER_ID_START + 110;

    /**
     * Variable to represent radio external key service disconnected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_RADIO_EXT_KEY_SERVICE_DISCONNECTED
            = RADIO_SRV_HEADER_ID_START + 111;

    /**
     * Variable to represent notify radio active changed in RadioServiceHandler.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_RADIO_ACTIVE_CHANGED = RADIO_SRV_HEADER_ID_START + 112;

    /**
     * Variable to represent notify cancel station scan in RadioServiceHandler.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_CANCEL_STATION_SCAN = RADIO_SRV_HEADER_ID_START + 113;

    /**
     * Variable to represent notify audio state changed in RadioServiceHandler.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_AUDIO_STATE_CHANGED = RADIO_SRV_HEADER_ID_START + 114;

    /**
     * Variable to represent notify station list size in RadioServiceHandler.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_STATION_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 115;

    /**
     * Variable to represent remote exception of notifyAudioStatus in IpcRadioServiceManager.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_EXCEPTION = RADIO_SRV_HEADER_ID_START + 116;

    /**
     * Variable to represent service binding success in IpcRadioServiceManager.
     */
    public static final int IPC_RADIO_SRV_MNGR_SERVICE_BINDING_SUCCESS = RADIO_SRV_HEADER_ID_START + 117;

    /**
     * Variable to represent service binding failed in IpcRadioServiceManager.
     */
    public static final int IPC_RADIO_SRV_MNGR_SERVICE_BINDING_FAILED = RADIO_SRV_HEADER_ID_START + 118;

    /**
     * Variable to represent band of change wave band in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_CHANGE_WAVE_BAND = RADIO_SRV_HEADER_ID_START + 119;

    /**
     * Variable to represent parameters of tuneFrequency in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_TUNE_FREQ_PARAMS = RADIO_SRV_HEADER_ID_START + 120;

    /**
     * Variable to represent tune preset index in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_TUNE_PRESET_INDEX = RADIO_SRV_HEADER_ID_START + 121;

    /**
     * Variable to represent tune service stationIdInfo in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_TUNE_SERVICE = RADIO_SRV_HEADER_ID_START + 122;

    /**
     * Variable to represent parameters of tune scan in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_TUNE_SCAN_PARAMS = RADIO_SRV_HEADER_ID_START + 123;

    /**
     * Variable to represent parameters of seek in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_SEEK = RADIO_SRV_HEADER_ID_START + 124;

    /**
     * Variable to represent parameters of step in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_STEP_PARAMS = RADIO_SRV_HEADER_ID_START + 125;

    /**
     * Variable to represent store preset index in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_STORE_PRESET_INDEX = RADIO_SRV_HEADER_ID_START + 126;

    /**
     * Variable to represent store preset stationIcon in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_STORE_PRESET_STATION_ICON = RADIO_SRV_HEADER_ID_START + 127;

    /**
     * Variable to represent delete preset index in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_DELETE_PRESET_INDEX = RADIO_SRV_HEADER_ID_START + 128;

    /**
     * Variable to represent mute status in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_MUTE_STATUS = RADIO_SRV_HEADER_ID_START + 129;

    /**
     * Variable to represent confirmation tone type in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_TONE_TYPE = RADIO_SRV_HEADER_ID_START + 130;

    /**
     * Variable to represent diagMode in startDiagEngineeringMode in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_START_DIAG_MODE = RADIO_SRV_HEADER_ID_START + 131;

    /**
     * Variable to represent diagMode in endDiagEngineeringMode in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_END_DIAG_MODE = RADIO_SRV_HEADER_ID_START + 132;

    /**
     * Variable to represent parameters of requestTuneFrequency in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_TUNE_FREQ_PARAMS = RADIO_SRV_HEADER_ID_START + 133;

    /**
     * Variable to represent parameters of requestStep in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_STEP_PARAMS = RADIO_SRV_HEADER_ID_START + 134;

    /**
     * Variable to represent parameters of requestSeek in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_SEEK_PARAMS = RADIO_SRV_HEADER_ID_START + 135;

    /**
     * Variable to represent parameters of requestChangeBand in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_CHANGE_BAND = RADIO_SRV_HEADER_ID_START + 136;

    /**
     * Variable to represent length of requestWriteDevice in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_WRITE_DEVICE = RADIO_SRV_HEADER_ID_START + 137;

    /**
     * Variable to represent data of requestWriteDevice in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_WRITE_DEVICE_DATA = RADIO_SRV_HEADER_ID_START + 138;

    /**
     * Variable to represent length of requestReadDevice in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_READ_DEVICE = RADIO_SRV_HEADER_ID_START + 139;

    /**
     * Variable to represent address of requestReadDevice in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_READ_DEVICE_ADDRESS = RADIO_SRV_HEADER_ID_START + 140;

    /**
     * Variable to represent parameters of setMixedPresetIndex in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_MIXED_PRESET_INDEX = RADIO_SRV_HEADER_ID_START + 141;

    /**
     * Variable to represent parameters of changeActiveRadio in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_CHANGE_ACTIVE_RADIO = RADIO_SRV_HEADER_ID_START + 142;

    /**
     * Variable to represent parameters of setAudioState in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_AUDIO_STATE = RADIO_SRV_HEADER_ID_START + 143;

    /**
     * Variable to represent parameters of getConvertedStepToFrequency in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_CONVERT_STEP_TO_FREQ = RADIO_SRV_HEADER_ID_START + 144;

    /**
     * Variable to represent parameters of getConvertedFrequencyToStep in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_CONVERT_FREQ_TO_STEP = RADIO_SRV_HEADER_ID_START + 145;

    /**
     * Variable to represent market return of getRegion in RadioServiceManager.
     */
    public static final int RADIO_SRV_MARKET_RETURN = RADIO_SRV_HEADER_ID_START + 146;

    /**
     * Variable to represent market type of getRegion in RadioServiceManager.
     */
    public static final int RADIO_SRV_MARKET_TYPE = RADIO_SRV_HEADER_ID_START + 147;

    /**
     * Variable to represent parameters of setAudioState in RadioServiceManager.
     */
    public static final int RADIO_SRV_SET_AUDIO_STATE = RADIO_SRV_HEADER_ID_START + 148;

    /**
     * Variable to represent the parameters of tune scan in RadioBandManager
     */
    public static final int RADIO_BAND_MANAGER_TUNE_SCAN = RADIO_SRV_HEADER_ID_START + 149;

    /**
     * Variable to represent the parameters of Update fast seek stationInfo in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_UPDATE_FAST_SEEK_STATION_INFO = RADIO_SRV_HEADER_ID_START + 150;

    /**
     * Variable to represent the status of Start diag engineering mode in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_START_DIAG_STATUS = RADIO_SRV_HEADER_ID_START + 151;

    /**
     * Variable to represent the status of End diag engineering mode in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_END_DIAG_STATUS = RADIO_SRV_HEADER_ID_START + 152;

    /**
     * Variable to represent the parameters of request write device in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQ_WRITE_DEVICE = RADIO_SRV_HEADER_ID_START + 153;

    /**
     * Variable to represent the parameters of request read device in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_REQ_READ_DEVICE = RADIO_SRV_HEADER_ID_START + 154;

    /**
     * Variable to represent the parameters of manageRadioTuneKnobScroll in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_RADIO_TUNE_KNOB_SCROLL = RADIO_SRV_HEADER_ID_START + 155;

    /**
     * Variable to represent the parameters of manageHmiTuneKnobScroll in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_HMI_TUNE_KNOB_SCROLL = RADIO_SRV_HEADER_ID_START + 156;

    /**
     * Variable to represent the parameters of manageSeekUpEvent in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_UP_EVENT = RADIO_SRV_HEADER_ID_START + 157;

    /**
     * Variable to represent the parameters of manageSeekDownEvent in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_DOWN_EVENT = RADIO_SRV_HEADER_ID_START + 158;

    /**
     * Variable to represent parameters of getPresetListVisibleItems  in PresetManager.
     */
    public static final int PRESET_MNGR_GET_PRESET_LIST_VISIBLE_ITEM = RADIO_SRV_HEADER_ID_START + 159;

    /**
     * Variable to represent   status  of bind service  in ProfileManager.
     */
    public static final int PROF_MNGR_PERSONAL_ACCT_SERVICE_BIND = RADIO_SRV_HEADER_ID_START + 160;
    /**
     * Variable to indicate personal account service is connected  in ProfileManager.
     */
    public static final int PROF_MNGR_PERSONAL_ACCT_SERVICE_CONNECTED = RADIO_SRV_HEADER_ID_START + 161;
    /**
     * Variable to indicate personal account service is disconnected  in ProfileManager.
     */
    public static final int PROF_MNGR_PERSONAL_ACCT_SERVICE_DISCONNECTED = RADIO_SRV_HEADER_ID_START + 162;

    /**
     * Variable to represent  parameters of savePresetData  in ProfileManager.
     */
    public static final int PROF_MNGR_SAVE_PRESET_DATA = RADIO_SRV_HEADER_ID_START + 163;

    /**
     * Variable to represent parameters of updateTunerState in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_UPDATE_TUNER_STATE = RADIO_SRV_HEADER_ID_START + 164;

    /**
     * Variable to represent parameters of restoreLastMode in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_RESTORE_LAST_MODE = RADIO_SRV_HEADER_ID_START + 165;

    /**
     * Variable to represent visible item count for getting preset list  in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_GET_PRESET_LIST_VISIBLE_ITEM_COUNT = RADIO_SRV_HEADER_ID_START + 166;

    /**
     * Variable to represent parameters of requestGetStationList in RadioFrameworkListener.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_GET_STATION_LIST_PARAMS = RADIO_SRV_HEADER_ID_START + 167;

    /**
     * Variable to represent parameters of requestGetCurrentStation in RadioFrameworkListener.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_GET_CURRENT_STATION_PARAMS = RADIO_SRV_HEADER_ID_START + 168;

    /**
     * Variable to represent parameters of requestGetSignalQualityAm in RadioFrameworkListener.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_GET_SIGNAL_QUALITY_AM_PARAMS = RADIO_SRV_HEADER_ID_START + 169;

    /**
     * Variable to represent parameters of requestGetSignalQualityFm in RadioFrameworkListener.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_GET_SIGNAL_QUALITY_FM_PARAMS = RADIO_SRV_HEADER_ID_START + 170;

    /**
     * Variable to represent parameters of requestGetAntennaStatus in RadioFrameworkListener.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_GET_ANTENNA_STATUS_PARAMS = RADIO_SRV_HEADER_ID_START + 171;

    /**
     * Variable to represent band of change wave band in RadioServiceManager.
     */
    public static final int RADIO_SRV_CHANGE_WAVE_BAND = RADIO_SRV_HEADER_ID_START + 172;

    /**
     * Variable to represent parameters of seek in RadioServiceManager.
     */
    public static final int RADIO_SRV_SEEK_PARAMS = RADIO_SRV_HEADER_ID_START + 173;

    /**
     * Variable to represent parameters of step in RadioServiceManager.
     */
    public static final int RADIO_SRV_STEP_PARAMS = RADIO_SRV_HEADER_ID_START + 174;

    /**
     * Variable to represent parameters of tune frequency in RadioServiceManager.
     */
    public static final int RADIO_SRV_TUNE_FREQUENCY_PARAMS = RADIO_SRV_HEADER_ID_START + 175;

    /**
     * Variable to represent visible item count for getting preset list in RadioServiceManager.
     */
    public static final int RADIO_SRV_GET_PRESET_LIST_VISIBLE_ITEMS = RADIO_SRV_HEADER_ID_START + 176;

    /**
     * Variable to represent parameters of storePreset in RadioServiceManager.
     */
    public static final int RADIO_SRV_STORE_PRESET = RADIO_SRV_HEADER_ID_START + 177;

    /**
     * Variable to represent index for delete preset in RadioServiceManager.
     */
    public static final int RADIO_SRV_DELETE_PRESET = RADIO_SRV_HEADER_ID_START + 178;

    /**
     * Variable to represent index for  tune preset in RadioServiceManager.
     */
    public static final int RADIO_SRV_TUNE_PRESET = RADIO_SRV_HEADER_ID_START + 179;

    /**
     * Variable to represent parameters of tuneScan in RadioServiceManager.
     */
    public static final int RADIO_SRV_TUNE_SCAN_PARAMS = RADIO_SRV_HEADER_ID_START + 180;

    /**
     * Variable to represent parameters of requestGetStationList in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_GET_STATION_LIST_PARAMS = RADIO_SRV_HEADER_ID_START + 181;

    /**
     * Variable to represent parameters for changing the audio mute state in RadioServiceManager.
     */
    public static final int RADIO_SRV_CHANGE_RADIO_MUTE = RADIO_SRV_HEADER_ID_START + 182;

    /**
     * Variable to represent parameters to notify  when audio mute state changes in RadioServiceManager.
     */
    public static final int RADIO_SRV_AUDIO_MUTE_STATE_CHANGE = RADIO_SRV_HEADER_ID_START + 183;

    /**
     * Variable to represent parameters of requestGetCurrentStation in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_GET_CURRENT_STATION_PARAMS = RADIO_SRV_HEADER_ID_START + 184;

    /**
     * Variable to represent parameters of requestGetSignalQualityAm in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_GET_SIGNAL_QUALITY_AM_PARAMS = RADIO_SRV_HEADER_ID_START + 185;

    /**
     * Variable to represent parameters of requestGetAntennaStatus in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_GET_ANTENNA_STATUS_PARAMS = RADIO_SRV_HEADER_ID_START + 186;

    /**
     * Variable to represent parameters of requestGetSignalQualityFm in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_GET_SIGNAL_QUALITY_FM_PARAMS = RADIO_SRV_HEADER_ID_START + 187;

    /**
     * Variable to represent parameters of requestGetRadioHistoricalData in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_GET_RADIO_HISTORICAL_DATA = RADIO_SRV_HEADER_ID_START + 188;

    /**
     * Variable to represent parameters of requestTuneFrequency in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_TUNE_FREQUENCY_PARAMS = RADIO_SRV_HEADER_ID_START + 189;

    /**
     * Variable to represent parameters of requestStep in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_STEP_PARAMS = RADIO_SRV_HEADER_ID_START + 190;

    /**
     * Variable to represent parameters of requestSeek in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_SEEK_PARAMS = RADIO_SRV_HEADER_ID_START + 191;

    /**
     * Variable to represent band for requestChangeBand in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_CHANGE_BAND = RADIO_SRV_HEADER_ID_START + 192;

    /**
     * Variable to represent parameters of requestWriteDevice in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_WRITE_DEVICE = RADIO_SRV_HEADER_ID_START + 193;

    /**
     * Variable to represent parameters of requestReadDevice in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_READ_DEVICE = RADIO_SRV_HEADER_ID_START + 194;

    /**
     * Variable to represent parameters of setMixedPresetIndex in RadioServiceManager.
     */
    public static final int RADIO_SRV_SET_MIXED_PRESET_INDEX = RADIO_SRV_HEADER_ID_START + 195;

    /**
     * Variable to represent parameters of changeActiveRadio in RadioServiceManager.
     */
    public static final int RADIO_SRV_CHANGE_ACTIVE_RADIO = RADIO_SRV_HEADER_ID_START + 196;

    /**
     * Variable to represent ID of tune parameters in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_INFO_ID = RADIO_SRV_HEADER_ID_START + 197;

    /**
     * Variable to represent scan status in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SCAN_STATUS = RADIO_SRV_HEADER_ID_START + 198;

    /**
     * Variable to represent to cancel seek status  in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_CANCEL_SEEK = RADIO_SRV_HEADER_ID_START + 199;

    /**
     * Variable to represent to size of station list  in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_GET_STATION_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 200;

    /**
     * Variable to represent parameters of startDiagEngineeringMode  in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_START_ENGINEERING_MODE = RADIO_SRV_HEADER_ID_START + 201;

    /**
     * Variable to represent status of frequency tuning request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_REQUEST_TUNE_FREQUENCY = RADIO_SRV_HEADER_ID_START + 202;

    /**
     * Variable to represent status of cancel seek request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_REQUEST_CANCEL_SEEK = RADIO_SRV_HEADER_ID_START + 203;

    /**
     * Variable to represent status of step  request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_REQUEST_STEP = RADIO_SRV_HEADER_ID_START + 204;

    /**
     * Variable to represent status of seek  request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_REQUEST_SEEK = RADIO_SRV_HEADER_ID_START + 205;

    /**
     * Variable to represent status of stop  request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_STOP_SEEK = RADIO_SRV_HEADER_ID_START + 206;

    /**
     * Variable to represent status of change band  request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_REQUEST_CHANGE_BAND = RADIO_SRV_HEADER_ID_START + 207;

    /**
     * Variable to represent status of write device request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_REQUEST_WRITE_DEVICE = RADIO_SRV_HEADER_ID_START + 208;

    /**
     * Variable to represent status of read device  request in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_REQUEST_READ_DEVICE = RADIO_SRV_HEADER_ID_START + 209;

    /**
     * Variable to represent step size of onTuneKnobScrollRight in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_RIGHT = RADIO_SRV_HEADER_ID_START + 210;
    /**
     * Variable to represent step size of onTuneKnobScrollLeft in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_LEFT = RADIO_SRV_HEADER_ID_START + 211;

    /**
     * Variable to represent the starting of service  in RadioService.
     */
    public static final int RADIO_SERVICE_ONSTART_COMMAND =  RADIO_SRV_HEADER_ID_START + 212;

    /**
     * Variable to represent parameters of requestGetRadioHistoricalData in RadioServiceInterface.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_GET_RADIO_HISTORICAL_DATA = RADIO_SRV_HEADER_ID_START + 213;

    /**
     * Variable to represent parameters of last audio call back in RadioAudioManager.
     */
    public static final int RADIO_SRV_LAST_AUDIO_CALL_BACK = RADIO_SRV_HEADER_ID_START + 214;

    /**
     * Variable to represent parameters of onVcpuUpdateStateChanged in RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_VCPU_UPDATE_STATE_CHANGE_ON = RADIO_SRV_HEADER_ID_START + 215;

    /**
     * Variable to represent parameters of onVcpuUpdateStateChanged in RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_VCPU_UPDATE_STATE_CHANGE_OFF = RADIO_SRV_HEADER_ID_START + 216;

    /**
     * Variable to represent parameters of successful service connection in RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_INFO_ISM_SERVICE_CONNECTED = RADIO_SRV_HEADER_ID_START + 217;

    /**
     * Variable to represent parameters of vcpu state subscribe error RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_SUBSCRIBE_STATE_ERROR = RADIO_SRV_HEADER_ID_START + 218;

    /**
     * Variable to represent parameters of successful service disconnection in RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_INFO_ISM_SERVICE_DIS_CONNECTED = RADIO_SRV_HEADER_ID_START + 219;

    /**
     * Variable to represent parameters of vcpu subscribe availability error RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_INFO_SUBSCRIBE_AVAILABILITY_ERROR = RADIO_SRV_HEADER_ID_START + 220;

    /**
     * Variable to represent parameters of skip station in RadioServiceManager.
     */
    public static final int RADIO_SRV_SKIP_STATION_PARAMS = RADIO_SRV_HEADER_ID_START + 221;

    /**
     * Variable to represent parameters of SystemState in RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_INFO_SYSTEM_STATE = RADIO_SRV_HEADER_ID_START + 222;

    /**
     * Variable to represent invalid interface id of onCurrentProgramInfoChanged in RadioFrameworkListener.
     */
    public static final int RADIO_FW_LISTENER_RADIO_OFF = RADIO_SRV_HEADER_ID_START + 223;

    /**
     * Variable to represent notify the radio announcement.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_RADIO_ANNOUNCEMENT = RADIO_SRV_HEADER_ID_START + 224;

    /**
     * Variable to represent notify the radio announcement complete.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_RADIO_ANNOUNCEMENT_COMPLETE = RADIO_SRV_HEADER_ID_START + 225;

    /**
     * Variable to represent parameters of onAnnouncementUpdate in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_ANNOUNCEMENT_UPDATE = RADIO_SRV_HEADER_ID_START + 226;

    /**
     * Variable to represent parameters of requestTaStart in RadioFrameworkListener.
     */
    public static final int RADIO_AUDIO_MNGR_REQUEST_TA_START = RADIO_SRV_HEADER_ID_START + 227;

    /**
     * Variable to represent parameters of requestTaEnd in RadioFrameworkListener.
     */
    public static final int RADIO_AUDIO_MNGR_REQUEST_TA_END = RADIO_SRV_HEADER_ID_START + 228;

    /**
     * Variable to represent parameters of onRequestTAAction in RadioFrameworkListener.
     */
    public static final int RADIO_AUDIO_MNGR_REQUEST_TA_ACTION = RADIO_SRV_HEADER_ID_START + 229;

    /**
     * Variable to represent parameters of tuneInterruptAnnouncement in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_INTERUPT = RADIO_SRV_HEADER_ID_START + 230;

    /**
     * Variable to represent parameters of requestTaStartAction in RadioFrameworkListener.
     */
    public static final int RADIO_AUDIO_MNGR_TA_START_ACTION = RADIO_SRV_HEADER_ID_START + 231;

    /**
     * Variable to represent parameters of requestTaEndAction in RadioFrameworkListener.
     */
    public static final int RADIO_AUDIO_MNGR_TA_END_ACTION = RADIO_SRV_HEADER_ID_START + 232;

    /**
     * Variable to represent parameters of TA band off in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_TA_BAND_OFF = RADIO_SRV_HEADER_ID_START + 233;

    /**
     * Variable to represent parameters of end announcement in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_TA_END = RADIO_SRV_HEADER_ID_START + 234;

    /**
     * Variable to represent parameters of cancel announcement in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_TA_CANCEL = RADIO_SRV_HEADER_ID_START + 235;

    /**
     * Variable to represent parameters of cancel current announcement in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_TA_CANCEL_CURRENT = RADIO_SRV_HEADER_ID_START + 236;

    /**
     * Variable to represent parameters of disable announcement in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_TA_DISABLE = RADIO_SRV_HEADER_ID_START + 237;

    /**
     * Variable to represent parameters of announcement complete in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_TA_COMPLETE = RADIO_SRV_HEADER_ID_START + 238;

    /**
     * Variable to represent parameters of tune with service in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TUNE_WITH_SERVICE = RADIO_SRV_HEADER_ID_START + 239;

    /**
     * Variable to represent parameters for end of announcement in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_TA_ANNOUNCEMENT_END = RADIO_SRV_HEADER_ID_START + 240;

    /**
     * Variable to represent parameters of PhoneCallState in RadioInfotainmentStateManager.
     */
    public static final int RADIO_ISM_INFO_PHONE_CALL_STATE = RADIO_SRV_HEADER_ID_START + 241;

    /**
     * Variable to represent the parameters of skip station in RadioBandManager.
     */
    public static final int RADIO_BAND_MANAGER_SKIP_STATION = RADIO_SRV_HEADER_ID_START + 242;

    /**
     * Variable to represent parameters of successful service connection in RadioExtendedServiceManager.
     */
    public static final int RADIO_EXTENDED_MANAGER_SERVICE_CONNECTED = RADIO_SRV_HEADER_ID_START + 243;

    /**
     * Variable to represent on Service Disconnected method entry in RadioExtendedServiceManager.
     */
    public static final int RADIO_EXTENDED_MANAGER_SERVICE_DISCONNECTED = RADIO_SRV_HEADER_ID_START + 244;

    /**
     * Variable to represent vehicle power service app start in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_START = RADIO_SRV_HEADER_ID_START + 245;

    /**
     * Variable to represent vehicle power service app re-start in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESTART = RADIO_SRV_HEADER_ID_START + 246;

    /**
     * Variable to represent vehicle power service app stop in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_STOP = RADIO_SRV_HEADER_ID_START + 247;

    /**
     * Variable to represent vehicle power service app resume in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESUME = RADIO_SRV_HEADER_ID_START + 248;

    /**
     * Variable to represent vehicle power service app start in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESTART_CONNECTION_STATUS =
            RADIO_SRV_HEADER_ID_START + 249;

    /**
     * Variable to represent radio audio manager initialised in RadioExtendedServiceManager.
     */
    public static final int RADIO_AUDIO_MANAGER_INITIALISED = RADIO_SRV_HEADER_ID_START + 250;

    /**
     * Variable to represent status callback to VehiclePowerService failure in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_NOTIFY_START_NOT_COMPLETE =
            RADIO_SRV_HEADER_ID_START + 251;

    /**
     * Variable to represent stop processing complete failure in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_STOP_PROCESSING_COMPLETE_NOT_SEND =
            RADIO_SRV_HEADER_ID_START + 252;

    /**
     * Variable to represent vehicle power service app resume connection status in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESUME_CONNECTION_STATUS =
            RADIO_SRV_HEADER_ID_START + 253;

    /**
     * Variable to represent extended service manager binding succcess status.
     */
    public static final int RADIO_EXTENDED_SERVICE_BINDING_SUCCESS = RADIO_SRV_HEADER_ID_START + 254;

    /**
     * Variable to represent extended service manager binding succcess failed.
     */
    public static final int RADIO_EXTENDED_SERVICE_BINDING_FAILED = RADIO_SRV_HEADER_ID_START + 255;

    /**
     * Variable to represent vehicle config manager connected.
     */
    public static final int VEHICLE_CONFIG_MANAGER_CONNECTED = RADIO_SRV_HEADER_ID_START + 256;

    /**
     * Variable to represent vehicle config manager connection failed.
     */
    public static final int VEHICLE_CONFIG_MANAGER_CONNECTION_FAILED = RADIO_SRV_HEADER_ID_START + 257;

    /**
     * Variable to represent vehicle power service subscription failed.
     */
    public static final int VEHICLE_POWER_SERVICE_SUBSCRIBE_FAILED = RADIO_SRV_HEADER_ID_START + 258;

    /**
     * Variable to represent vehicle power service connection failed.
     */
    public static final int VEHICLE_POWER_SERVICE_CONNECTION_FAILED = RADIO_SRV_HEADER_ID_START + 259;

    /**
     * Variable to represent radio media diag handler broadcast count.
     */
    public static final int RADIO_MEDIA_DIAG_BROADCAST_COUNT = RADIO_SRV_HEADER_ID_START + 260;

    /**
     * Variable to represent radio media diag handler broadcast message not recognised.
     */
    public static final int RADIO_MEDIA_DIAG_BROADCAST_MESSAGE_NOT_RECOGNISED = RADIO_SRV_HEADER_ID_START + 261;

    /**
     * Variable to represent radio framework diag listener tuner state changed status.
     */
    public static final int RADIO_FW_DIAG_LISTENER_TUNER_STATE_CHANGED = RADIO_SRV_HEADER_ID_START + 262;

    /**
     * Variable to represent radio framework diag listener tuner state changed invalid status.
     */
    public static final int RADIO_FW_DIAG_LISTENER_TUNER_STATE_CHANGED_INVALID = RADIO_SRV_HEADER_ID_START + 263;

    /**
     * Variable to represent external input key advanced preset pressed presets are not added.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_PRESET_ADVANCED_PRESSED_PRESETS_NOT_ADDED =
            RADIO_SRV_HEADER_ID_START + 264;

    /**
     * Variable to represent external input key advanced preset pressed presets list is empty.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_PRESET_ADVANCED_PRESSED_EMPTY_PRESETS =
            RADIO_SRV_HEADER_ID_START + 265;

    /**
     * Variable to represent IPC radio service manager ipc info code.
     */
    public static final int IPC_RADIO_SRV_MNGR_IPC_INFO_CODE = RADIO_SRV_HEADER_ID_START + 266;

    /**
     * Variable to represent IPC radio service manager ipc station name info.
     */
    public static final int IPC_RADIO_SRV_MNGR_IPC_INFO_STATION_NAME = RADIO_SRV_HEADER_ID_START + 267;

    /**
     * Variable to represent IPC radio service manager ipc frquency info.
     */
    public static final int IPC_RADIO_SRV_MNGR_IPC_INFO_FREQUENCY = RADIO_SRV_HEADER_ID_START + 268;

    /**
     * Variable to represent radio tuner.
     */
    public static final int RADIO_FW_RADIO_TUNER_DATA = RADIO_SRV_HEADER_ID_START + 269;

    /**
     * Variable to represent market type.
     */
    public static final int RADIO_FW_RADIO_MARKET_VALUES = RADIO_SRV_HEADER_ID_START + 270;

    /**
     * Variable to represent region config status.
     */
    public static final int RADIO_FW_RADIO_REGION_CONFIG_STATUS = RADIO_SRV_HEADER_ID_START + 271;

    /**
     * Variable to represent radio initialise status.
     */
    public static final int RADIO_FW_RADIO_INIT_STATUS = RADIO_SRV_HEADER_ID_START + 272;

    /**
     * Variable to represent feature set connection status.
     */
    public static final int FEATURE_SET_CONNECTED = RADIO_SRV_HEADER_ID_START + 273;

    /**
     * Variable to represent feature set disconnection status.
     */
    public static final int FEATURE_SET_DISCONNECTED = RADIO_SRV_HEADER_ID_START + 274;

    /**
     * Variable to represent feature id.
     */
    public static final int FEATURE_SET_FEATURE_ID = RADIO_SRV_HEADER_ID_START + 275;

    /**
     * Variable to represent available feature.
     */
    public static final int FEATURE_SET_FEATURE_AVAILABLE = RADIO_SRV_HEADER_ID_START + 276;

    /**
     * Variable to represent error in getting available feature .
     */
    public static final int FEATURE_SET_FEATURE_AVAILABLE_ERROR = RADIO_SRV_HEADER_ID_START + 277;

    /**
     * Variable to represent amBandDescriptor of Connect To Tuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SET_AM_BAND_DESCRIPTOR = RADIO_SRV_HEADER_ID_START + 278;

    /**
     * Variable to represent fmBandDescriptor of Connect To Tuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_SET_FM_BAND_DESCRIPTOR = RADIO_SRV_HEADER_ID_START + 279;

    /**
     * Variable to represent return values of proxi country code.
     */
    public static final int RADIO_EX_SVR_MGR_COUNTRY_CODE_RETURN = RADIO_SRV_HEADER_ID_START + 280;

    /**
     * Variable to represent value of proxy country code.
     */
    public static final int RADIO_EX_SVR_MGR_COUNTRY_CODE = RADIO_SRV_HEADER_ID_START + 281;

    /**
     * Variable to represent return value of proxi fm2 presence.
     */
    public static final int RADIO_EX_SVR_MGR_FM2_PRESENCE_RETURN = RADIO_SRV_HEADER_ID_START + 282;

    /**
     * Variable to represent value of proxi fm2 presence.
     */
    public static final int RADIO_FRW_INF_FM2_PRESENCE = RADIO_SRV_HEADER_ID_START + 283;

    /**
     * Variable to represent getLastMarket of Connect To Tuner in RadioFrameworkInterface.
     */
    public static final int RADIO_FW_INTERFACE_GET_LAST_MARKET = RADIO_SRV_HEADER_ID_START + 284;

    /**
     * Variable to represent array of preset list stored in personal account.
     */
    public static final int RADIO_PROF_MNGR_JSON_ARRAY = RADIO_SRV_HEADER_ID_START + 285;

    /**
     * Variable to represent read only data exception in DB.
     */
    public static final int RADIO_SQLITE_READ_ONLY_DB_EXCEPTION = RADIO_SRV_HEADER_ID_START + 286;

    /**
     * Variable to represent json exception while parsing preset list data.
     */
    public static final int RADIO_PRESET_PARSE_JSON_EXCEPTION = RADIO_SRV_HEADER_ID_START + 287;

    /**
     * Variable to represent scan progress status.
     */
    public static final int RADIO_SCAN_PROGRESS_STATUS = RADIO_SRV_HEADER_ID_START + 288;

    /*
     * Variable to represent call status.
     */
    public static final int RADIO_PHONE_CALL_STATE_STATUS = RADIO_SRV_HEADER_ID_START + 289;

    /**
     * Variable to represent return of FM2 presence in RadioServiceManager.
     */
    public static final int RADIO_SRV_FM2_RETURN = RADIO_SRV_HEADER_ID_START + 290;

    /**
     * Variable to represent presence of get FM2 proxy status in RadioServiceManager.
     */
    public static final int RADIO_SRV_FM2_PRESENCE = RADIO_SRV_HEADER_ID_START + 291;

    /**
     * Variable to represent parameter of requestAlbumArt in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_ALBUM_ART_PARAMS = RADIO_SRV_HEADER_ID_START + 292;

    /**
     * Variable to represent IPC radio service manager ipc station info status.
     */
    public static final int IPC_RADIO_SRV_MNGR_IPC_STATION_INFO_STATUS = RADIO_SRV_HEADER_ID_START + 293;

    /**
     * Variable to represent IPC radio service manager ipc metadata info status.
     */
    public static final int IPC_RADIO_SRV_MNGR_IPC_META_INFO_STATUS = RADIO_SRV_HEADER_ID_START + 294;

    /**
     * Variable to represent parameters of onCurrentProgramInfoChanged in RadioFrameworkDiagListener.
     */
    public static final int RADIO_FW_DIAG_LISTENER_CURRENT_PROGRAM_INFO = RADIO_SRV_HEADER_ID_START + 295;

    /**
     * Variable to represent handle message in RadioDiagEngModeHandler.
     */
    public static final int RADIO_DIAG_ENG_HANDLER_HANDLE_MSG = RADIO_SRV_HEADER_ID_START + 296;

    /**
     * Variable to represent handle message in RadioDeviceInfoDiagEngModeHandler.
     */
    public static final int RADIO_DEVICE_INFO_DIAG_ENG_HANDLER_HANDLE_MSG = RADIO_SRV_HEADER_ID_START + 297;

    /**
     * Variable to represent pty code.
     */
    public static final int RADIO_PTY_INFO_CODE = RADIO_SRV_HEADER_ID_START + 298;

    /**
     * Variable to represent service id tune status.
     */
    public static final int RADIO_FW_INTERFACE_SERVICE_ID_TUNE_STATUS = RADIO_SRV_HEADER_ID_START + 299;

    /**
     * Variable to represent last mode match.
     */
    public static final int RADIO_FW_LISTENER_LAST_MODE_MATCH = RADIO_SRV_HEADER_ID_START + 300;

    /**
     * Variable to represent last mode different band.
     */
    public static final int RADIO_FW_LISTENER_DIFFERENT_BAND = RADIO_SRV_HEADER_ID_START + 301;

    /**
     * Variable to represent last mode same station.
     */
    public static final int RADIO_FW_LISTENER_SAME_STATION = RADIO_SRV_HEADER_ID_START + 302;

    /**
     * Variable to represent parameters Phase diversity.
     */
    public static final int RADIO_FW_INTERFACE_PHASE_DIVERSITY_STATUS = RADIO_SRV_HEADER_ID_START + 303;

    /**
     * Variable to represent radio connected status.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_RADIO_CONNECTED = RADIO_SRV_HEADER_ID_START + 304;

    /**
     * Variable to represent radio disconnected status.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_RADIO_DISCONNECTED = RADIO_SRV_HEADER_ID_START + 305;

    /**
     * Variable to represent parameters of onMetaDataChanged in RadioFrameworkListener.
     */
    public static final int RADIO_FW_CONVERT_TO_RARDIO_META_INFO =
            RADIO_SRV_HEADER_ID_START + 306;

    /**
     * Log dog header for id for null reference
     */
    public static final int RADIO_OBJECT_REFERENCE_IS_NULL = RADIO_SRV_HEADER_ID_START + 307;

    /**
     * Log dog header for id for not null reference
     */
    public static final int RADIO_OBJECT_REFERENCE_NOT_NULL = RADIO_SRV_HEADER_ID_START + 308;

    /**
     * Variable to represent return values of proxi audio repetition.
     */
    public static final int RADIO_EX_SVR_MGR_AUDIO_REPETITION_RETURN = RADIO_SRV_HEADER_ID_START + 309;

    /**
     * Variable to represent value of proxy audio repetition.
     */
    public static final int RADIO_EX_SVR_MGR_AUDIO_REPETITION = RADIO_SRV_HEADER_ID_START + 310;

    /**
     * Variable to represent value of proxy audio repetition absent.
     */
    public static final int IPC_RADIO_SRV_MNGR_IPC_AUDIO_REPETITION_ABSENT = RADIO_SRV_HEADER_ID_START + 311;

    /**
     * Variable to represent the onBind  in RadioService.
     */
    public static final int RADIO_SERVICE_ON_BIND =  RADIO_SRV_HEADER_ID_START + 312;

    /**
     * Variable to represent the RADIO_SERVICE_SUBSCRIBE_AVAILABILITY  in RadioInfotainmentStateManager.
     */
    public static final int RADIO_SERVICE_SUBSCRIBE_AVAILABILITY =  RADIO_SRV_HEADER_ID_START + 313;

    /**
     * Variable to represent the RADIO_SERVICE_GET_INSTANCE  in ExternalInputKeyServiceManager.
     */
    public static final int RADIO_SERVICE_GET_INSTANCE =  RADIO_SRV_HEADER_ID_START + 314;

    /**
     * Variable to represent the RADIO_SERVICE_GET_INSTANCE_EXTD_SRV_MNG  in RadioExtendedServiceManager.
     */
    public static final int RADIO_SERVICE_GET_INSTANCE_EXTD_SRV_MNG =  RADIO_SRV_HEADER_ID_START + 315;

    /**
     * Variable to represent the RADIO_SERVICE_GET_INSTANCE_EXTD_SRV_MNG  in RadioExtendedServiceManager.
     */
    public static final int RADIO_SERVICE_INIT_EXTD_SRV_MNG =  RADIO_SRV_HEADER_ID_START + 316;

    /**
     * Variable to represent the RADIO_SERVICE_GET_INSTANCE_FEATURE_SET  in FeatureSetServiceManager.
     */
    public static final int RADIO_SERVICE_GET_INSTANCE_FEATURE_SET =  RADIO_SRV_HEADER_ID_START + 317;

    /**
     * Variable to represent the RADIO_SERVICE_INIT_SERVICE_FEATURE_SET  in FeatureSetServiceManager.
     */
    public static final int RADIO_SERVICE_INIT_SERVICE_FEATURE_SET =  RADIO_SRV_HEADER_ID_START + 318;

    /**
     * Variable to represent the RADIO_SERVICE_GET_INSTANCE_IPC_RADIO_SRV_MNG  in IpcRadioServiceManager.
     */
    public static final int RADIO_SERVICE_GET_INSTANCE_IPC_RADIO_SRV_MNG =  RADIO_SRV_HEADER_ID_START + 319;

    /**
     * Variable to represent the RADIO_SERVICE_ON_SERVICE_CONNECTED_IPC_RADIO_SRV_MNG  in IpcRadioServiceManager.
     */
    public static final int RADIO_SERVICE_ON_SERVICE_CONNECTED_IPC_RADIO_SRV_MNG =  RADIO_SRV_HEADER_ID_START + 320;

    /**
     * Variable to represent the RADIO_SERVICE_ON_SERVICE_DISCONNECTED_IPC_RADIO_SRV_MNG  in IpcRadioServiceManager.
     */
    public static final int RADIO_SERVICE_ON_SERVICE_DISCONNECTED_IPC_RADIO_SRV_MNG =  RADIO_SRV_HEADER_ID_START + 321;

    /**
     * Variable to represent the RADIO_SERVICE_GET_SRV_MNG_INSTANCE  in RadioServiceManager.
     */
    public static final int RADIO_SERVICE_GET_SRV_MNG_INSTANCE =  RADIO_SRV_HEADER_ID_START + 322;

    /**
     * Variable to represent value of not radio source.
     */
    public static final int RADIO_SRV_MNGR_SET_AUDIO_STATE_NOT_RADIO_SOURCE = RADIO_SRV_HEADER_ID_START + 323;

    /**
     * Variable to represent parameters of requestGetSignalQualityDab in RadioServiceManager.
     */
    public static final int RADIO_SRV_REQUEST_GET_SIGNAL_QUALITY_DAB_PARAMS =
            RADIO_SRV_HEADER_ID_START + 324;

    /**
     * Variable to represent parameters of requestGetSignalQualityDab in RadioFrameworkListener.
     */
    public static final int RADIO_SRV_INTERFACE_REQUEST_GET_SIGNAL_QUALITY_DAB_PARAMS =
            RADIO_SRV_HEADER_ID_START + 325;

    /**
     * Variable to represent tuner list list is empty.
     */
    public static final int TUNER_USE_STATE_LIST_EMPTY =
            RADIO_SRV_HEADER_ID_START + 326;

    /**
     * Variable to represent value of Vehicle model entry.
     */
    public static final int RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_ENTRY = RADIO_SRV_HEADER_ID_START + 327;

    /**
     * Variable to represent value of vcs string value before entry.
     */
    public static final int RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE
            = RADIO_SRV_HEADER_ID_START + 328;

    /**
     * Variable to represent value of vcs string value after entry.
     */
    public static final int RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER
            = RADIO_SRV_HEADER_ID_START + 329;

    /**
     * Variable to represent value of Vehicle model exit.
     */
    public static final int RADIO_SERVICE_MANAGER_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_EXIT
            = RADIO_SRV_HEADER_ID_START + 330;

    /**
     * Variable to represent value of system state standby.
     */
    public static final int IPC_RADIO_SRV_MNGR_SYSTEM_STATE_STANDBY = RADIO_SRV_HEADER_ID_START + 331;

    /**
     * Variable to represent value of extended service registration.
     */
    public static final int RADIO_SERVICE_REGISTER_TO_EXTENDED_SRV = RADIO_SRV_HEADER_ID_START + 332;

    /**
     * Variable to represent value of extended service binding.
     */
    public static final int RADIO_SERVICE_MANUAL_EXT_SRV_BIND = RADIO_SRV_HEADER_ID_START + 333;

    /**
     * Variable to represent value of extended service on registered.
     */
    public static final int RADIO_SERVICE_MANUAL_EXT_ON_REG = RADIO_SRV_HEADER_ID_START + 334;

    /**
     * Variable to represent value of extended service status.
     */
    public static final int RADIO_SERVICE_EXTERNAL_SERVICE_STATUS = RADIO_SRV_HEADER_ID_START + 335;

    /**
     * Variable to represent fast seek operation cancel status.
     */
    public static final int IPC_RADIO_SRV_AM_FMMNGR_FAST_SEEK_CANCEL = RADIO_SRV_HEADER_ID_START + 336;

    /**
     * Variable to represent last mode different band.
     */
    public static final int RADIO_FW_LISTENER_DIFFERENT_BAND_INTERFACE_SETBAND = RADIO_SRV_HEADER_ID_START + 337;

    /**
     * Variable to represent value of not radio source.
     */
    public static final int RADIO_ISM_INFO_SYSTEM_STATE_NOT_RADIO_SOURCE = RADIO_SRV_HEADER_ID_START + 338;

    /**
     * Variable to represent vehicle power service subscription success.
     */
    public static final int VEHICLE_POWER_SERVICE_SUBSCRIBE_SUCCESS = RADIO_SRV_HEADER_ID_START + 339;

    /**
     * Variable to represent vehicle power service notify start complete.
     */
    public static final int VEHICLE_POWER_SERVICE_NOTIFY_START_COMPLETE = RADIO_SRV_HEADER_ID_START + 340;

    /**
     * Variable to represent vehicle function service manager status.
     */
    public static final int VEHICLE_FUNC_SRV_MNGR_NOT_NULL = RADIO_SRV_HEADER_ID_START + 341;

    /**
     * Variable to represent vehicle function service manager status.
     */
    public static final int VEHICLE_FUNC_SRV_MNGR_NULL = RADIO_SRV_HEADER_ID_START + 342;

    /**
     * Variable to represent handle message in RadioDeviceInfoDiagEngModeHandler.
     */
    public static final int RADIO_HARDWARE_INSPECTION_MODE_HANDLER_HANDLE_MSG =
            RADIO_SRV_HEADER_ID_START + 343;

    /**
     * Variable to represent handle album art id.
     */
    public static final int ALBUM_ART_ID = RADIO_SRV_HEADER_ID_START + 344;

    /**
     * Variable to represent handle station logo art id.
     */
    public static final int STATION_LOGO_ID = RADIO_SRV_HEADER_ID_START + 345;


    /**
     * Variable to represent service connected notification
     */
    public static final int RADIO_EXTENDED_SER_MNG = RADIO_SRV_HEADER_ID_START + 346;

    /**
     * Variable to represent service destroy status
     */
    public static final int RADIO_SERVICE_DESTROY = RADIO_SRV_HEADER_ID_START + 347;

    /**
     * Variable to represent service startup sequence
     */
    public static final int RADIO_SERVICE_STARTUP_SEQUENCE = RADIO_SRV_HEADER_ID_START + 348;

    /**
     * Variable to represent service startup sequence
     */
    public static final int RADIO_SERVICE_ONCREATE = RADIO_SRV_HEADER_ID_START + 349;

    /**
     * Variable to represent esm service intent
     */
    public static final int RADIO_SERVICE_ESM_SERVICE_INTENT = RADIO_SRV_HEADER_ID_START + 350;

    /**
     * Variable to represent esm service binding status
     */
    public static final int RADIO_SERVICE_ESM_SERVICE_BINDING_STATUS = RADIO_SRV_HEADER_ID_START + 351;

    /**
     * Variable to represent vehicle config manager connection failed.
     */
    public static final int VEHICLE_CONFIG_MANAGER_CONNECTION_SUCCESS = RADIO_SRV_HEADER_ID_START + 352;

    /**
     * Variable to represent tuner connection status.
     */
    public static final int RADIO_TUNER_CONNECTION_STARTED = RADIO_SRV_HEADER_ID_START + 353;

    /**
     * Variable to represent am band descriptor status.
     */
    public static final int RADIO_TUNER_AM_BAND_DESCRIPTOR_STATUS = RADIO_SRV_HEADER_ID_START + 354;

    /**
     * Variable to represent fm band descriptor status.
     */
    public static final int RADIO_TUNER_FM_BAND_DESCRIPTOR_STATUS = RADIO_SRV_HEADER_ID_START + 356;

    /**
     * Variable to represent last mode status.
     */
    public static final int RADIO_TUNER_SAVE_LAST_MODE = RADIO_SRV_HEADER_ID_START + 357;

    /**
     * Variable to represent json to station id.
     */
    public static final int RADIO_TUNER_JSON_TO_STATIONID = RADIO_SRV_HEADER_ID_START + 358;

    /**
     * Variable to represent station id to json.
     */
    public static final int RADIO_TUNER_STATIONID_TO_JSON = RADIO_SRV_HEADER_ID_START + 359;

    /**
     * Variable to represent radio framework interface close operation.
     */
    public static final int RADIO_FW_INF_CLOSE = RADIO_SRV_HEADER_ID_START + 360;

    /**
     * Variable to represent radio metadata values.
     */
    public static final int RADIO_SERVICE_METADATA_VALUES = RADIO_SRV_HEADER_ID_START + 361;

    /**
     * Variable to represent radio metadata values.
     */
    public static final int RADIO_SERVICE_STATION_LIST_UPDATE = RADIO_SRV_HEADER_ID_START + 362;

    /**
     * Variable to represent AMM Mute state .
     */
    public static final int AMM_MUTE_STATE = RADIO_SRV_HEADER_ID_START + 363;

    /**
     * Variable to represent AMM Ignore volume change state .
     */
    public static final int AMM_IGNORE_VOLUME_CHANGE_STATE = RADIO_SRV_HEADER_ID_START + 364;

    /**
     * Variable to represent Radio Audio Manager init .
     */
    public static final int RADIO_AUDIO_MNGR_INIT = RADIO_SRV_HEADER_ID_START + 365;

    /**
     * Variable to represent Radio Audio bind status .
     */
    public static final int RADIO_AUDIO_MNGR_BIND_STATUS = RADIO_SRV_HEADER_ID_START + 366;

    /**
     * Variable to represent Radio Audio manager request mute state .
     */
    public static final int RADIO_AUDIO_MNGR_REQUEST_MUTE_STATE = RADIO_SRV_HEADER_ID_START + 367;

    /**
     * Variable to represent Radio Audio manager change mute state .
     */
    public static final int RADIO_AUDIO_MNGR_CHANGE_MUTE_STATE = RADIO_SRV_HEADER_ID_START + 368;

    /**
     * Variable to represent Radio Audio manager play alert .
     */
    public static final int RADIO_AUDIO_MNGR_PLAY_ALERT = RADIO_SRV_HEADER_ID_START + 369;

    /**
     * Variable to represent Radio Audio manager disable volume change.
     */
    public static final int RADIO_AUDIO_MNGR_DISABLE_VOLUME_CHANGE = RADIO_SRV_HEADER_ID_START + 370;

    /**
     * Variable to represent Radio Audio manager enable volume change.
     */
    public static final int RADIO_AUDIO_MNGR_ENABLE_VOLUME_CHANGE = RADIO_SRV_HEADER_ID_START + 371;

    /**
     * Variable to represent Radio Audio request ignoring volume change.
     */
    public static final int RADIO_AUDIO_MNGR_RQST_IGNR_VOLUME_CHANGE = RADIO_SRV_HEADER_ID_START + 372;

    /**
     * Variable to represent getLinkProgramList size.
     */
    public static final int GET_LINK_PROGRAM_INFORMATION = RADIO_SRV_HEADER_ID_START + 373;

    /**
     * Variable to represent reception status in radio framework listener.
     */
    public static final int RADIO_FW_LISTENER_RECEPTION_STATUS = RADIO_SRV_HEADER_ID_START + 374;

    /**
     * Variable to represent dab band descriptor status.
     */
    public static final int RADIO_TUNER_DAB_BAND_DESCRIPTOR_STATUS =
            RADIO_SRV_HEADER_ID_START + 375;

    /**
     * Variable to represent AMM cancel announcement.
     */
    public static final int RADIO_ANNOUNCEMENT_ENDED_BY_AMM = RADIO_SRV_HEADER_ID_START + 376;

    /**
     * Variable to represent announcement band change call
     */
    public static final int RADIO_ANNOUNCEMENT_BAND_CHANGE_CALLED = RADIO_SRV_HEADER_ID_START + 377;

    /**
     * Variable to represent radio FW disconnected.
     */
    public static final int RADIO_ERROR_HARDWARE_FAILURE = RADIO_SRV_HEADER_ID_START + 378;

    /**
     * Variable to represent radio FW disconnected.
     */
    public static final int RADIO_ERROR_HARDWARE_RESTART = RADIO_SRV_HEADER_ID_START + 379;

    /**
     * Variable to represent seek during announcement.
     */
    public static final int SEEK_DURING_ANNOUNCEMENT = RADIO_SRV_HEADER_ID_START + 380;

    /**
     * Variable to represent step during announcement.
     */
    public static final int STEP_DURING_ANNOUNCEMENT = RADIO_SRV_HEADER_ID_START + 381;

    /**
     * Variable to represent action during announcement.
     */
    public static final int ACTION_DURING_ANNOUNCEMENT = RADIO_SRV_HEADER_ID_START + 382;

    /**
     * Variable to represent scan during announcement.
     */
    public static final int SCAN_DURING_ANNOUNCEMENT = RADIO_SRV_HEADER_ID_START + 383;

    /**
     * Variable to represent tune scan during announcement.
     */
    public static final int TUNE_SCAN_DURING_ANNOUNCEMENT = RADIO_SRV_HEADER_ID_START + 384;

    /**
     * Variable to represent onReceive in Broadcast receiver.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE = RADIO_SRV_HEADER_ID_START + 385;

    /**
     * Variable to represent onReceive esm service in Broadcast receiver.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_ESM_SERVICE
            = RADIO_SRV_HEADER_ID_START + 386;

    /**
     * Variable to represent onReceive vehicle config reader service in Broadcast receiver.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_VEHICLE_CONFIG_READER_SERVICE
            = RADIO_SRV_HEADER_ID_START + 387;

    /**
     * Variable to represent onReceive audio mode manager in Broadcast receiver.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_AUDIO_MODE_MANAGER
            = RADIO_SRV_HEADER_ID_START + 388;

    /**
     * Variable to represent onReceive external input key service in Broadcast receiver.
     */
    public static final int FW_REBOOT_BROADCAST_ON_RECEIVE_EXTERNAL_INPUT_KEY_SERVICE
            = RADIO_SRV_HEADER_ID_START + 389;

    /**
     * Variable to represent the current station band during the update of item in the station list.
     */
    public static final int RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_BAND
            = RADIO_SRV_HEADER_ID_START + 390;

    /**
     * Variable to represent the current station frequency during the update of item in the station list.
     */
    public static final int RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_FREQ
            = RADIO_SRV_HEADER_ID_START + 391;

    /**
     * Variable to represent the received updated station frequency during the update of item in the station list.
     */
    public static final int RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_RECEIVED_FREQ
            = RADIO_SRV_HEADER_ID_START + 392;

    /**
     * Variable to represent the received updated station frequency during the update of item in the station list.
     */
    public static final int RADIO_FW_INTERFACE_VENDER_INFO
            = RADIO_SRV_HEADER_ID_START + 393;

    /**
     * Variable to represent seek frequency
     */
    public static final int SEEK_FREQUENCY_DURING_ANNOUNCEMENT
            = RADIO_SRV_HEADER_ID_START + 394;

    /**
     * Variable to represent AMM alert state .
     */
    public static final int AMM_ALERT_STATE = RADIO_SRV_HEADER_ID_START + 395;

    /**
     * Variable to represent AMM signal source state .
     */
    public static final int AMM_SIGNAL_SOURCE_STATE = RADIO_SRV_HEADER_ID_START + 396;

    /**
     * Variable to represent AMM signal source state .
     */
    public static final int UNREGISTER_AMM_EVENTS = RADIO_SRV_HEADER_ID_START + 397;

    /**
     * Variable to represent AMM signal source state .
     */
    public static final int UNREGISTER_AMM_OBJECT_NULL = RADIO_SRV_HEADER_ID_START + 398;

    /**
     * Variable to represent handle message in RadioConnectionModeHandler.
     */
    public static final int RADIO_CONNECTION_HANDLER_HANDLE_MSG = RADIO_SRV_HEADER_ID_START + 399;

    /**
     * Variable to represent handle message in RadioServiceModeHandler.
     */
    public static final int RADIO_SERVICE_HANDLER_HANDLE_MSG = RADIO_SRV_HEADER_ID_START + 400;

    /**
     * Variable to represent registerConnectionCallBack.
     */
    public static final int REGISTER_CONNECTION_CALLBACK = RADIO_SRV_HEADER_ID_START + 401;

    /**
     * Variable to represent value after checking new and playing MetaInfo.
     */
    public static final int IPC_RADIO_SRV_MNGR_CHECK_META_INFO = RADIO_SRV_HEADER_ID_START + 402;

    /**
     * Variable to represent value after checking new and playing StationInfo.
     */
    public static final int IPC_RADIO_SRV_MNGR_CHECK_STATION_INFO = RADIO_SRV_HEADER_ID_START + 403;

    /**
     * Variable to represent IpcRadioServiceManager onServiceConnected exception status.
     */
    public static final int RADIO_SERVICE_ON_SERVICE_CONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION
            = RADIO_SRV_HEADER_ID_START + 404;

    /**
     * Variable to represent IpcRadioServiceManager onServiceDisconnected exception status.
     */
    public static final int RADIO_SERVICE_ON_SERVICE_DISCONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION
            = RADIO_SRV_HEADER_ID_START + 405;

    /**
     * Variable to represent IpcRadioServiceManager notifyStatus.
     */
    public static final int RADIO_SERVICE_NOTIFY_STATUS_IPC_RADIO_SRV_MNG
            = RADIO_SRV_HEADER_ID_START + 406;

    /**
     * Variable to represent IpcRadioServiceManager notifyStatus InValid AudioRepetition Value.
     */
    public static final int RADIO_SERVICE_NOTIFY_STATUS_INVALID_VALUE_IPC_RADIO_SRV_MNG
            = RADIO_SRV_HEADER_ID_START + 407;

    /**
     * Variable to represent IpcRadioServiceManager notifyStatus InValid AudioRepetition Kind.
     */
    public static final int RADIO_SERVICE_NOTIFY_STATUS_INVALID_KIND_IPC_RADIO_SRV_MNG
            = RADIO_SRV_HEADER_ID_START + 408;

    /**
     * Variable to represent active station info.
     */
    public static final int PRESET_MNGR_ACTIVE_STATION_INFO
            = RADIO_SRV_HEADER_ID_START + 409;

    /**
     * Variable to represent tuned preset station name.
     */
    public static final int RADIO_SRV_INTERFACE_TUNED_PREESET_STATION_NAME
            = RADIO_SRV_HEADER_ID_START + 410;

    /**
     * Variable to represent tuned preset station name in radio service manager.
     */
    public static final int RADIO_SRV_MNGR_TUNE_PRESET_STATION_NAME
            = RADIO_SRV_HEADER_ID_START + 411;

    /**
     * Variable to represent log constant for else.
     */
    public static final int RADIO_SERVICE_DEFAULT_ELSE_CASE_LOG
            = RADIO_SRV_HEADER_ID_START + 412;

    /**
     * Variable to represent the country code during onAppStart..
     */
    public static final int ON_APP_START_COUNTRY_CODE
            = RADIO_SRV_HEADER_ID_START + 413;

    /**
     * Variable to represent the service connection status in onAppStart..
     */
    public static final int ON_APP_START_SERVICE_CONNECTION_STATUS
            = RADIO_SRV_HEADER_ID_START + 414;

    /**
     * Variable to represent exception logger.
     */
    public static final int RADIO_SERVICE_LOG_EXCEPTION_MESSAGE
            = RADIO_SRV_HEADER_ID_START + 415;

    /**
     * Variable to represent update personal account change for StationInfo string in profileManager
     */
    public static final int PROF_MNGR_PERSONAL_ACCT_CHANGE_STATION_INFO_STRING
            = RADIO_SRV_HEADER_ID_START + 416;

    /**
     * Variable to represent update personal account change for Setting StationInfo in RadioCommonInfo
     */
    public static final int PROF_MNGR_PERSONAL_ACCT_CHANGE_SETTING_STATION_INFO
            = RADIO_SRV_HEADER_ID_START + 417;

    /**
     * Variable to represent get radio station info
     */
    public static final int PROF_MNGR_GET_RADIO_STATION_INFO
            =  RADIO_SRV_HEADER_ID_START + 418;

    /**
     * Variable to represent save radio station info data
     */
    public static final int PROF_MNGR_SAVE_RADIO_STATION_INFO_DATA
            =  RADIO_SRV_HEADER_ID_START + 419;

    /**
     * Variable to represent parameters of show announcement status bar in RadioFrameworkListener.
     */
    public static final int RADIO_FW_INTERFACE_SHOW_ANNOUNCEMENT_STATUS_BAR = RADIO_SRV_HEADER_ID_START + 420;

    /**
     * Variable to represent notify the radio announcement in status bar.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_RADIO_ANNOUNCEMENT_STATUS_BAR
            = RADIO_SRV_HEADER_ID_START + 421;


    /**
     * Variable to represent current preset index.
     */
    public static final int PRESET_CURRENT_INDEX =
            RADIO_SRV_HEADER_ID_START + 422;


    /**
     * Variable to represent value of Vehicle model string entry.
     */
    public static final int RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_STR_ENTRY
            = RADIO_SRV_HEADER_ID_START + 423;

    /**
     * Variable to represent value of Vehicle model string exit.
     */
    public static final int RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_STR_EXIT
            = RADIO_SRV_HEADER_ID_START + 424;

    /**
     * Variable to represent IPC radio service manager notifyAudioStatus IPC info code.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_INFO_CODE
            = RADIO_SRV_HEADER_ID_START + 425;

    /**
     * Variable to represent IPC radio service manager notifyAudioStatus IPC first row text.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_FIRST_ROW_TEXT
            = RADIO_SRV_HEADER_ID_START + 426;

    /**
     * Variable to represent IPC radio service manager notifyAudioStatus IPC second row text.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_SECOND_ROW_TEXT
            = RADIO_SRV_HEADER_ID_START + 427;

    /**
     * Variable to represent IPC radio service manager notifyAudioStatus IPC third row text.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_THIRD_ROW_TEXT
            = RADIO_SRV_HEADER_ID_START + 428;

    /**
     * Variable to represent notify audio state changed in RadioServiceHandler.
     */
    public static final int RADIO_SRV_HANDLER_NOTIFY_PERSONAL_ACCOUNT_READY
            = RADIO_SRV_HEADER_ID_START + 429;

    /**
     * Variable to represent notify audio state changed in RadioServiceHandler.
     */
    public static final int RADIO_SRV_NOTIFY_PERSONAL_ACCOUNT_LOADED
            = RADIO_SRV_HEADER_ID_START + 430;


    /**
     * Variable to represent notify audio state changed in RadioServiceHandler.
     */
    public static final int RADIO_SRV_NOTIFY_PERSONAL_ACCOUNT_DATA_LOADED
            = RADIO_SRV_HEADER_ID_START + 431;

    /**
     * Variable to represent status of tune result
     */
    public static final int RADIO_FW_INTERFACE_TUNE_RESULT
            = RADIO_SRV_HEADER_ID_START + 432;

    /**
     * Variable to represent status of tune complete
     */
    public static final int RADIO_FW_INTERFACE_TUNE_COMPLETE
            = RADIO_SRV_HEADER_ID_START + 433;

    /**
     * Variable to represent the last frequency and band in restore last mode.
     */
    public static final int RADIO_FW_LISTENER_RESTORE_LAST_MODE_LAST_FREQ_AND_BAND
            = RADIO_SRV_HEADER_ID_START + 434;

    /**
     * Variable to represent the initial band in restore last mode.
     */
    public static final int RADIO_FW_LISTENER_RESTORE_LAST_MODE_INITIAL_INVALID_BAND
            = RADIO_SRV_HEADER_ID_START + 435;

    /**
     * Variable to represent the initial station save in restore last mode.
     */
    public static final int RESTORE_LAST_MODE_INITIAL_DAB_STATION_SAVE
            = RADIO_SRV_HEADER_ID_START + 436;

    /**
     * Variable to represent short label of stored preset.
     */
    public static final int PRESET_MNGR_STORE_PRESET_SHORT_LABEL =
            RADIO_SRV_HEADER_ID_START + 437;

    /**
     * Variable to represent preset string null status from profile manager
     */
    public static final int PRF_MNGR_PRESET_SRNG_NULL_STATUS
            = RADIO_SRV_HEADER_ID_START + 438;

    /**
     * Variable to represent preset list from profile manager
     */
    public static final int PRESET_MNGR_PRESET_LIST
            = RADIO_SRV_HEADER_ID_START + 439;

    /**
     * Variable to represent preset region.
     */
    public static final int PRF_MNGR_PRESET_REGION
            = RADIO_SRV_HEADER_ID_START + 440;

    /**
     * Variable to represent preset data.
     */
    public static final int PRF_MNGR_JSONDATA
            = RADIO_SRV_HEADER_ID_START + 441;

    /**
     * Variable to represent the genre list size.
     */
    public static final int DAB_MANAGER_GENRE_LIST_SIZE
            = RADIO_SRV_HEADER_ID_START + 442;

    /**
     * Variable to represent the ensemble list size.
     */
    public static final int DAB_MANAGER_ENSEMBLE_LIST_SIZE
            = RADIO_SRV_HEADER_ID_START + 443;

    /**
     * Variable to represent the combine status.
     */
    public static final int RADIO_FW_INTERFACE_COMBINE_STATUS
            = RADIO_SRV_HEADER_ID_START + 444;

    /**
     * Variable to represent invalid band in isCombine method..
     */
    public static final int RADIO_FW_INTERFACE_IS_COMBINE_INVALID_BAND
            = RADIO_SRV_HEADER_ID_START + 445;

    /**
     * Variable to represent IPC radio service manager notifyMetaDataInformation IPC TA status.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_METADATA_INFO_IPC_TA_STATUS
            = RADIO_SRV_HEADER_ID_START + 446;

    /**
     * Variable to represent band descriptor status.
     */
    public static final int RADIO_FW_INTERFACE_BAND_DESCRIPTOR_CHANGED
            = RADIO_SRV_HEADER_ID_START + 447;

    /**
     * Variable to represent dab band descriptor status.
     */
    public static final int RADIO_FW_INTERFACE_DAB_BAND_DESCRIPTOR_CHANGED
            = RADIO_SRV_HEADER_ID_START + 448;

    /**
     * Variable to represent fm band descriptor status.
     */
    public static final int RADIO_FW_INTERFACE_FM_BAND_DESCRIPTOR_CHANGED
            = RADIO_SRV_HEADER_ID_START + 449;

    /**
     * Variable to represent am band descriptor status.
     */
    public static final int RADIO_FW_INTERFACE_AM_BAND_DESCRIPTOR_CHANGED
            = RADIO_SRV_HEADER_ID_START + 450;

    /**
     * Variable to represent invalid band in onCurrentProgramInfoChanged().
     */
    public static final int RADIO_FW_LISTENER_INVALID_SOURCE_TYPE
            = RADIO_SRV_HEADER_ID_START + 451;

    /**
     * Variable to represent the band off called when source is not radio.
     */
    public static final int RADIO_SRV_MNGR_NOT_RADIO_SOURCE_BAND_OFF
            = RADIO_SRV_HEADER_ID_START + 452;

    /**
     * Variable to represent the service link status in restore last mode.
     */
    public static final int RADIO_FW_LISTENER_RESTORE_LAST_MODE_LINKING_STATUS
            = RADIO_SRV_HEADER_ID_START + 453;

    /**
     * Variable to represent the metadata information of alternate linking station.
     */
    public static final int RADIO_SRV_MNGR_GET_LINK_META_INFO
            = RADIO_SRV_HEADER_ID_START + 454;

    /**
     * Variable to represent the link status during tuner initialization.
     */
    public static final int RADIO_FW_INTERFACE_LINK_STATUS
            = RADIO_SRV_HEADER_ID_START + 455;

    /**
     * Variable to represent PC radio service manager notifyMetaDataInformation DLS status.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_METADATA_INFO_IPC_DLS_STATUS
            = RADIO_SRV_HEADER_ID_START + 456;

    /**
     * Variable to represent set AF status
     */
    public static final int SET_AF_STATUS = RADIO_SRV_HEADER_ID_START + 457;

    /**
     * Variable to represent vehicle power service app start exit in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_START_EXIT
            = RADIO_SRV_HEADER_ID_START + 458;

    /**
     * Variable to represent vehicle power service app restart method complete in
     * RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESTART_EXIT
            = RADIO_SRV_HEADER_ID_START + 459;

    /**
     * Variable to represent vehicle power service app stop exit in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_STOP_EXIT
            = RADIO_SRV_HEADER_ID_START + 460;

    /**
     * Variable to represent vehicle power service stop processing in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_STOP_PROCESSING
            = RADIO_SRV_HEADER_ID_START + 461;

    /**
     * Variable to represent vehicle power service app resume method
     * exit in RadioExtendedServiceManager.
     */
    public static final int VEHICLE_POWER_SERVICE_APP_RESUME_EXIT
            = RADIO_SRV_HEADER_ID_START + 462;

    /**
     * Variable to represent tuner connection status complete.
     */
    public static final int RADIO_TUNER_CONNECTION_COMPLETE
            = RADIO_SRV_HEADER_ID_START + 463;

    public static final int RADIO_FWL_LAST_SAVED_STATION_ID
            = RADIO_SRV_HEADER_ID_START + 464;

    /**
     * Variable to represent PC radio service manager notifyMetaDataInformation DLS status.
     */
    public static final int RSM_PROFILE_SWITCH_STATUS_TRUE
            = RADIO_SRV_HEADER_ID_START + 465;

    /**
     * Variable to represent Dab presence status.
     */
    public static final int RADIO_MEDIA_DAB_PRESENCE_BROADCAST_COUNT
            = RADIO_SRV_HEADER_ID_START + 466;

    /**
     * Variable to represent Dab presence status.
     */
    public static final int RADIO_MEDIA_DAB_PRESENCE
            = RADIO_SRV_HEADER_ID_START + 467;

    /**
     * Variable to represent onDabPresenceChange Method
     *  entry in RadioMediaDabPresenceNotification.
     */
    public static final int RADIO_MEDIA_DAB_ON_DAB_PRESENCE
            = RADIO_SRV_HEADER_ID_START + 468;

    /**
     * Variable to represent vehicle model string during external key registration.
     */
    public static final int EXT_INPUT_KEY_VEHICLE_MODEL
            = RADIO_SRV_HEADER_ID_START + 469;

    /**
     * Variable to identify that the left/right SWC key is not supported.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_LEFT_RIGHT_NOT_SUPPORTED
            = RADIO_SRV_HEADER_ID_START + 470;

    /**
     * Variable to represent the current playing index.
     */
    public static final int PRESET_MNGR_CURRENT_STATION_INDEX
            = RADIO_SRV_HEADER_ID_START + 471;

    /**
     * Variable to represent the exception on saving preset.
     */
    public static final int CREATE_PRESET_EXCEPTION
            = RADIO_SRV_HEADER_ID_START + 472;

    /**
     * Variable to identify that the isOnAppStop value
     */
    public static final int RADIO_SRV_CHANGE_WAVE_BAND_ON_APP_STOP
            = RADIO_SRV_HEADER_ID_START + 473;

    /**
     * Variable to identify that the isLinkStatus value
     */
    public static final int RADIO_SRV_CHANGE_WAVE_BAND_IS_LINKSTATUS
            = RADIO_SRV_HEADER_ID_START + 474;

    /**
     * Variable to identify that the Seek progress before notifying to IPCManager.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_SEEK_PROGRESS
            = RADIO_SRV_HEADER_ID_START + 475;

    /**
     * Variable to identify that the Fast Seek progress before notifying to IPCManager.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_FAST_SEEK_PROGRESS
            = RADIO_SRV_HEADER_ID_START + 476;

    /**
     * Variable to identify that the scan progress before notifying to IPCManager.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_SCAN_PROGRESS
            = RADIO_SRV_HEADER_ID_START + 477;

    /**
     * Variable to represent IPC radio service manager notifyMetaDataInformation IPC TA status.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_TA_METADATA_INFO_IPC_TA_STATUS
            = RADIO_SRV_HEADER_ID_START + 478;

    /**
     * Variable to identify that the vehicle configuration in IPCManager.
     */
    public static final int IPC_RADIO_SRV_MNGR_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_500BEV_DUCATO
            = RADIO_SRV_HEADER_ID_START + 479;

    /**
     * Variable to identify the personal account status.
     */
    public static final int RADIO_SRV_MNGR_PERSONAL_ACCOUNT_STATUS
            = RADIO_SRV_HEADER_ID_START + 480;

    /**
     * Variable to identify the personal account not ready.
     */
    public static final int RADIO_SRV_MNGR_PERSONAL_ACCOUNT_NOT_READY
            = RADIO_SRV_HEADER_ID_START + 481;

    /**
     * Variable to represent the start timer.
     */
    public static final int RADIO_BAND_MANAGER_START_TIMER
            = RADIO_SRV_HEADER_ID_START + 482;

    /**
     * Variable to represent the kill timer.
     */
    public static final int RADIO_BAND_MANAGER_KILL_TIMER
            = RADIO_SRV_HEADER_ID_START + 483;

    /**
     * Variable to represent the cancel tune scan.
     */
    public static final int RADIO_BAND_MANAGER_CANCEL_TUNE_SCAN
            = RADIO_SRV_HEADER_ID_START + 484;

    /**
     * Variable to represent the stop tune scan.
     */
    public static final int RADIO_BAND_MANAGER_STOP_TUNE_SCAN
            = RADIO_SRV_HEADER_ID_START + 485;

    /**
     * Variable to represent radio framework end diag eng mode.
     */
    public static final int RADIO_FW_END_DIAG_ENG_MODE = RADIO_SRV_HEADER_ID_START + 486;

    /**
     * Variable to represent radio framework set phase diversity auto.
     */
    public static final int RADIO_FW_PHASE_DIVERSITY_AUTO = RADIO_SRV_HEADER_ID_START + 487;

    /**
     * Variable to represent ipc mngr radio ta enable status.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_TA = RADIO_SRV_HEADER_ID_START + 488;

    /**
     * Variable to represent the PROXI string.
     */
    public static final int RADIO_COUNTRY_PROXI_STRING
            = RADIO_SRV_HEADER_ID_START + 489;

    /**
     * Variable to represent the CAN Architecture value.
     */
    public static final int RADIO_CAN_ARCHITECTURE
            = RADIO_SRV_HEADER_ID_START + 490;

    /**
     * Variable to represent region get from FSS.
     */
    public static final int RADIO_SRV_FS_SRV_GET_FSS_REGION = RADIO_SRV_HEADER_ID_START + 491;

    /**
     * Variable to represent region get from FSS.
     */
    public static final int RADIO_SRV_FS_SRV_GET_MAPPED_FSS_REGION = RADIO_SRV_HEADER_ID_START + 492;

    /**
     * Variable to represent current region.
     */
    public static final int RADIO_SRV_FS_SRV_GET_REGION = RADIO_SRV_HEADER_ID_START + 493;

    /**
     * Variable to represent gen3 vehicle model status.
     */
    public static final int IPC_RADIO_SRV_MNGR_IS_GEN3_MODEL = RADIO_SRV_HEADER_ID_START + 494;

    /**
     * Variable to represent the current vehicle model value.
     */
    public static final int IPC_RADIO_SRV_MNGR_CURRENT_VEHICLE_MODEL = RADIO_SRV_HEADER_ID_START + 495;

    /**
     * Variable to represent the current vehicle model is not gen3.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOT_GEN3_BASE_MODEL = RADIO_SRV_HEADER_ID_START + 496;

    /**
     * Variable to represent the ensemble sub list size.
     */
    public static final int DAB_MANAGER_ENSEMBLE_SUB_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 497;

    /**
     * Variable to represent the genre sub list size.
     */
    public static final int DAB_MANAGER_GENRE_SUB_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 498;

    /**
     * Variable to represent the filtered service list size.
     */
    public static final int RADIO_FW_INTERFACE_FILTERED_SERVICE_LIST = RADIO_SRV_HEADER_ID_START + 499;

    /**
     * Variable to represent the filtered signal strength list size.
     */
    public static final int RADIO_FW_INTERFACE_FILTERED_SIGNAL_STRENGTH_LIST = RADIO_SRV_HEADER_ID_START + 500;

    /**
     * Variable to represent the list size after sort secondary after primary operation.
     */
    public static final int RADIO_FW_INTERFACE_SORT_SECONDARY_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 501;

    /**
     * Variable to represent the new list size after filtering.
     */
    public static final int RADIO_SORT_COMMON_CREATE_FILTERED_NEW_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 502;

    /**
     * Variable to represent the entry log of filtered service list method.
     */
    public static final int RADIO_SORT_COMMON_CREATE_FILTERED_ENTRY = RADIO_SRV_HEADER_ID_START + 503;

    /**
     * Variable to represent the signal strength sort list size.
     */
    public static final int RADIO_SORT_COMMON_SIGNAL_STRENGTH_SORT_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 504;

    /**
     * Variable to represent the result list size after signal strength sort.
     */
    public static final int RADIO_SORT_COMMON_SIGNAL_STRENGTH_SORT_RESULT_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 505;

    /**
     * Variable to represent the final list size after sort operation.
     */
    public static final int RADIO_FW_INTERFACE_SORT_FINAL_LIST = RADIO_SRV_HEADER_ID_START + 506;

    /**
     * Variable to represent the primary list size is empty.
     */
    public static final int RADIO_SORT_COMMON_PRIMARY_EMPTY = RADIO_SRV_HEADER_ID_START + 507;

    /**
     * Variable to represent the list size of primary and secondary stations.
     */
    public static final int RADIO_FW_INTERFACE_PRIMARY_SECONDARY_LIST_SIZE = RADIO_SRV_HEADER_ID_START + 508;

    /**
     * Variable to represent the primary and secondary list after sort.
     */
    public static final int RADIO_SORT_COMMON_PRIMARY_SEC_AFTER_SORT = RADIO_SRV_HEADER_ID_START + 509;

    /**
     * Variable to represent the interface id in update tuner state.
     */
    public static final int RADIO_FW_DIAG_LISTENER_UPDATE_TUNER_INTERFACE_ID = RADIO_SRV_HEADER_ID_START + 510;

    /**
     * Variable to save radio preset count
     */
    public static final int  PROF_MNGR_SAVE_RADIO_PRESET_COUNT = RADIO_SRV_HEADER_ID_START + 511;

    /**
     * Variable to represent the current band and previous band in tune preset API.
     */
    public static final int RADIO_FW_INTERFACE_CURRENT_BAND_PREVIOUS_BAND = RADIO_SRV_HEADER_ID_START + 512;

    /**
     * Variable to represent that the interface id is not set in tune preset API.
     */
    public static final int RADIO_FW_INTERFACE_INTERFACE_ID_NOT_SET = RADIO_SRV_HEADER_ID_START + 513;

    /**
     * Variable to represent the previous band in tune preset API.
     */
    public static final int RADIO_FW_INTERFACE_PREVIOUS_BAND = RADIO_SRV_HEADER_ID_START + 514;
    /**
     * Variable to represent for module property null.
     */
    public static final int RADIO_FRW_INF_MODULE_PROPERTY_NULL = RADIO_SRV_HEADER_ID_START + 515;


    /**
     * Variable to represent ipc mngr radio pty code value.
     */
    public static final int PTY_CODE_IPC = RADIO_SRV_HEADER_ID_START + 516;

    /**
     * Variable to represent the pty code in radio object converter class.
     */
    public static final int RADIO_OBJECT_CONVERTER_PTY_CODE = RADIO_SRV_HEADER_ID_START + 517;

    /**
     * Variable to represent the pty code in radio object converter class for diag.
     */
    public static final int RADIO_OBJECT_CONVERTER_DIAG_PTY_CODE = RADIO_SRV_HEADER_ID_START + 518;

    /**
     * Variable to represent the dls info in ipc manager.
     */
    public static final int IPC_RADIO_SRV_MNGR_ADD_DLS_INFO = RADIO_SRV_HEADER_ID_START + 519;

    /**
     * Variable to represent kind constant.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_STATUS_WITH_REQUEST_RES_KIND
            = RADIO_SRV_HEADER_ID_START + 520;


    /**
     * Variable to represent no seek or fast seek in action pause from AMM.
     */
    public static final int RADIO_SRV_MNGR_NO_SEEK_OR_FASTSEEK = RADIO_SRV_HEADER_ID_START + 521;

    /**
     * Variable to represent the seek progress status.
     */
    public static final int RADIO_COMMON_INFO_SEEK_PROGRESS = RADIO_SRV_HEADER_ID_START + 522;

    /**
     * Variable to represent the fast seek progress status.
     */
    public static final int RADIO_COMMON_INFO_FAST_SEEK_PROGRESS = RADIO_SRV_HEADER_ID_START + 523;

    /**
     * Variable to represent the cluster type return value.
     */
    public static final int RADIO_EX_SVR_MGR_CLUSTER_TYPE_RETURN = RADIO_SRV_HEADER_ID_START + 524;

    /**
     * Variable to represent the cluster type value.
     */
    public static final int RADIO_EX_SVR_MGR_CLUSTER_TYPE = RADIO_SRV_HEADER_ID_START + 525;

    /**
     * Variable to represent the model year return value.
     */
    public static final int RADIO_EX_SVR_MGR_MODEL_YEAR_RETURN = RADIO_SRV_HEADER_ID_START + 526;

    /**
     * Variable to represent the model year value.
     */
    public static final int RADIO_EX_SVR_MGR_MODEL_YEAR = RADIO_SRV_HEADER_ID_START + 527;

    /**
     * Variable to represent the fail case of the cluster type return value.
     */
    public static final int RADIO_EX_SVR_MGR_CLUSTER_TYPE_RETURN_FAIL = RADIO_SRV_HEADER_ID_START + 528;

    /**
     * Variable to represent the fail case of the model year return value.
     */
    public static final int RADIO_EX_SVR_MGR_MODEL_YEAR_RETURN_FAIL = RADIO_SRV_HEADER_ID_START + 529;

    /**
     * Variable to represent the model year of renegade vehicle.
     */
    public static final int RADIO_RENEGADE_MODEL_YEAR = RADIO_SRV_HEADER_ID_START + 530;

    /**
     * Variable to represent the vehicle model string value.
     */
    public static final int RADIO_VEHICLE_MODEL_STRING = RADIO_SRV_HEADER_ID_START + 531;

    /**
     * Variable to represent that metaInfo not updated for IPC..
     */
    public static final int IPC_RADIO_SRV_MNGR_METAINFO_NOT_UPDATED = RADIO_SRV_HEADER_ID_START + 532;

    /**
     * Variable to represent the status of linking to a different source.
     */
    public static final int IPC_RADIO_SRV_MNGR_LINK_TO_DIFF_SOURCE =  RADIO_SRV_HEADER_ID_START + 533;

    /**
     * Variable to represent that the cluster type of 363 or 376 vehicle is not tft.
     */
    public static final int RADIO_NOT_TFT_DISPLAY_VEHICLE_TYPE = RADIO_SRV_HEADER_ID_START + 534;

    /**
     * Variable to represent the cluster type of 363 or 376 vehicle is tft.
     */
    public static final int RADIO_TFT_DISPLAY_VEHICLE_TYPE = RADIO_SRV_HEADER_ID_START + 535;

    /**
     * Variable to represent the notify station info to ipc during seek progress.
     */
    public static final int IPC_RADIO_SRV_MNGR_NOTIFY_STATION_INFO_SEEK_PROGRESS = RADIO_SRV_HEADER_ID_START + 536;

    /**
     * Variable to represent the cluster type of 363 or 376 vehicle model.
     */
    public static final int IPC_RADIO_SRV_MNGR_CLUSTER_TYPE = RADIO_SRV_HEADER_ID_START + 537;

    /**
     * Variable to represent the fast seek progress status.
     */
    public static final int IPC_RADIO_SRV_MNGR_RENEGADE_MCA_CLUSTER_TYPE_NOT_TFT = RADIO_SRV_HEADER_ID_START + 538;

    /**
     * Variable to represent current market area in pnet arc.
     */
    public static final int RADIO_SRV_FS_SRV_GET_MARKET_AREA = RADIO_SRV_HEADER_ID_START + 539;

    /**
     * Variable to represent current market area vehicle config.
     */
    public static final int RADIO_SRV_VEH_CONF_GET_MARKET_AREA = RADIO_SRV_HEADER_ID_START + 540;

    /**
     * Variable to represent the sort mode.
     */
    public static final int RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_SORT_MODE = RADIO_SRV_HEADER_ID_START + 541;

    /**
     * Variable to represent clear station info for IPC.
     */
    public static final int IPC_RADIO_SRV_MNGR_CLEAR_STATION_INFO = RADIO_SRV_HEADER_ID_START + 542;

    /**
     * Variable to represent clear meta info for IPC.
     */
    public static final int IPC_RADIO_SRV_MNGR_CLEAR_META_INFO = RADIO_SRV_HEADER_ID_START + 543;

    /**
     * Variable to represent check station info method entry for IPC.
     */
    public static final int IPC_RADIO_SRV_MNGR_CHECK_STATION_INFO_ENTRY = RADIO_SRV_HEADER_ID_START + 544;

    /**
     * Variable to represent the tune knob scroll left service link
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_LEFT_IS_SERVICE_LINK
            = RADIO_SRV_HEADER_ID_START + 545;

    /**
     * Variable to represent the tune knob scroll right service link
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_TUNE_KNOB_SCROLL_RIGHT_IS_SERVICE_LINK
            = RADIO_SRV_HEADER_ID_START + 546;

    /**
     * Variable to check metainfo and station info has same value
     */
    public static final int IPC_RADIO_SRV_MNGR_CHECK_SAME_STATION = RADIO_SRV_HEADER_ID_START + 547;

    /**
     * Variable to check metainfo and station info has same value
     */
    public static final int IPC_RADIO_SRV_MNGR_CHECK_META_STATION_INFO = RADIO_SRV_HEADER_ID_START + 548;


    /**
     * Variable to represent the radio manager is null or not.
     */
    public static final int RADIO_FW_INTERFACE_TA_BAND_OFF_RADIO_MANAGER_NULL = RADIO_SRV_HEADER_ID_START + 549;

    /**
     * Variable to represent the Audio manager is null or not.
     */
    public static final int RADIO_AUDIO_MNGR_REQUEST_TA_END_IS_NULL = RADIO_SRV_HEADER_ID_START + 550;

    /**
     * Variable to represent the Announcement Id.
     */
    public static final int RADIO_FW_INTERFACE_ANNOUNCEMENT_END_TA_ID = RADIO_SRV_HEADER_ID_START + 551;

    /**
     * Variable to represent the Audio manager null.
     */
    public static final int RADIO_AUDIO_MNGR_TA_END_ACTION_AUD_MNGR_NULL = RADIO_SRV_HEADER_ID_START + 552;

    /**
     * Variable to represent the Audio manager null in start action.
     */
    public static final int RADIO_AUDIO_MNGR_TA_START_ACTION_AUD_MNGR_NULL = RADIO_SRV_HEADER_ID_START + 553;

    /**
     * Variable to represent the Audio manager is null in TA Start
     */
    public static final int RADIO_AUDIO_MNGR_REQUEST_TA_START_IS_NULL = RADIO_SRV_HEADER_ID_START + 554;

    /**
     * Variable to represent the is Announcement pending
     */
    public static final int RADIO_FW_INTERFACE_ANNOUNCEMENT_IS_PENDING = RADIO_SRV_HEADER_ID_START + 555;

    /**
     * Variable to represent the is Announcement Playing
     */
    public static final int RADIO_FW_INTERFACE_ANNOUNCEMENT_IS_PLAYING = RADIO_SRV_HEADER_ID_START + 556;


    /**
     * Variable to represent tune knob hardkey not handled.
     */
    public static final int EXT_INPUT_LISTENER_TUNE_SCROLL_NOT_HANDLED = RADIO_SRV_HEADER_ID_START + 557;

    /**
     * Variable to represent swc seek up button not handled.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_UP_NOT_HANDLED = RADIO_SRV_HEADER_ID_START + 558;

    /**
     * Variable to represent swc seek down button not handled.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_DOWN_NOT_HANDLED = RADIO_SRV_HEADER_ID_START + 559;

    /**
     * Variable to represent invalid source during swc seek up operation.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_SEEK_UP_INVALID_SOURCE = RADIO_SRV_HEADER_ID_START + 560;

    /**
     * Variable to represent invalid source during swc seek down operation.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_SEEK_DOWN_INVALID_SOURCE = RADIO_SRV_HEADER_ID_START + 561;

    /**
     * Variable to represent the get value of current active button action.
     */
    public static final int RADIO_COMMON_INFO_GET_ACTIVE_BTN_ACTION = RADIO_SRV_HEADER_ID_START + 562;

    /**
     * Variable to represent the set value of current active button action .
     */
    public static final int RADIO_COMMON_INFO_SET_ACTIVE_BTN_ACTION = RADIO_SRV_HEADER_ID_START + 563;

    /**
     * Variable to represent the announcement ongoing status.
     */
    public static final int RADIO_AUDIO_MNGR_ANNOUNCEMENT_ONGOINING_STATUS = RADIO_SRV_HEADER_ID_START + 564;

    /**
     * Variable to represent that announcement is ongoing during band change.
     */
    public static final int ANNOUNCEMENT_ONGOING_BAND_CHANGE = RADIO_SRV_HEADER_ID_START + 565;

    /**
     * Variable to check metainfo and station info has same value for FM.
     */
    public static final int IPC_RADIO_SRV_MNGR_CHECK_SAME_STATION_FM = RADIO_SRV_HEADER_ID_START + 566;

    /**
     * Variable for radio service warning log.
     */
    public static final int RADIO_SRV_WARN_LOG = RADIO_SRV_HEADER_ID_START + 567;

    /**
     * Variable for radio service ERROR log.
     */
    public static final int RADIO_SRV_ERROR_LOG = RADIO_SRV_HEADER_ID_START + 568;

    /**
     * Variable to represent the status of radio device broadcast connection.
     */
    public static final int RADIO_DEVICE_INFO_BROADCAST_CONNECTION = RADIO_SRV_HEADER_ID_START + 569;

    /**
     * Variable to represent the finish of diag broadcast.
     */
    public static final int FINISH_DIAG_ENG_DEVICEINFO_BROADCAST = RADIO_SRV_HEADER_ID_START + 570;

    /**
     * Variable to represent the finish of hardware inspection broadcast.
     */
    public static final int FINISH_HARDWARE_INSPECTION_BROADCAST = RADIO_SRV_HEADER_ID_START + 571;

    /**
     * Variable to represent the diagMode of Start diag engineering mode in DiagEngModeManager.
     */
    public static final int DIAG_ENG_MODE_MNGR_START_HARDWARE_INSPECTION = RADIO_SRV_HEADER_ID_START + 572;

    /**
     * Variable to represent currentProgramInfoChanged() call back in RadioFrameworkListener.
     */
    public static final int RADIO_FW_CURRENT_STATION_CHANGED = RADIO_SRV_HEADER_ID_START + 573;

    /**
     * Variable to represent currentProgramInfoChanged() call back in RadioFrameworkListener.
     */
    public static final int RADIO_DIAG_FW_CURRENT_STATION_CHANGED = RADIO_SRV_HEADER_ID_START + 574;
    /**
     * Variable to represent tune api parameters.
     */
    public static final int TUNE_API_PARAMETERS = RADIO_SRV_HEADER_ID_START + 575;

    /**
     * Variable to represent delay and band before fast seek.
     */
    public static final int RADIO_BAND_MANAGER_START_TIMER_BEFORE_SHEDULE = RADIO_SRV_HEADER_ID_START + 576;

    /**
     * Variable to Exception during fastseek start timer method.
     */
    public static final int TUNER_START_TIMER_EXCEPTION = RADIO_SRV_HEADER_ID_START + 577;

    /**
     * Variable to represent link status
     */
    public static final int  RADIO_FW_LISTENER_LINK_STATUS = RADIO_SRV_HEADER_ID_START + 578;

    /**
     * Variable to represent retry count.
     */
    public static final int RADIO_TUNER_RETRY_COUNT = RADIO_SRV_HEADER_ID_START + 582;

    /**
     * Variable to represent store restorelast mode
     */
    public static final int RADIO_TUNER_RESTORE_LAST_MODE = RADIO_SRV_HEADER_ID_START + 583;

    /**
     * Variable to represent preset saved to cache
     */
    public static final int PRESET_DATA_SAVED_TO_CACHE = RADIO_SRV_HEADER_ID_START + 584;

    /**
     * Variable to represent preset key presence
     */
    public static final int CONNECTED_PROFILE_PRESET_KEY_PRESENCE = RADIO_SRV_HEADER_ID_START + 585;

    /**
     * Variable to represent preset saved to cache
     */
    public static final int IS_UPDATED_FROM_CLOUD = RADIO_SRV_HEADER_ID_START + 586;

    /**
     * Variable to represent preset key presence
     */
    public static final int CONNECTED_PROFILE_PRESET_JSON_EX = RADIO_SRV_HEADER_ID_START + 587;

    /**
     * Variable to represent preset key presence
     */
    public static final int CONNECTED_NOTIFY_PROFILE_PROPERTY_CHANGES = RADIO_SRV_HEADER_ID_START + 588;

    /**
     * Variable to represent invalid current preset.
     */
    public static final int CURNT_PROFILE_PRESET_LIST_INVALID = RADIO_SRV_HEADER_ID_START + 589;

    /**
     * Variable to represent CLOUD_PRESET_CONTENT_TYPE_NOT_PRESENT.
     */
    public static final int CLOUD_PRESET_CONTENT_TYPE_NOT_PRESENT = RADIO_SRV_HEADER_ID_START + 590;

    /**
     * Variable representing CLOUD_PRESET_INVALID.
     */
    public static final int CLOUD_PRESET_INVALID = RADIO_SRV_HEADER_ID_START + 591;

    /**
     * SXM presence log indicator.
     */
    public static final int RADIO_SRV_FS_SRV_GET_SXM_PRESENCE = RADIO_SRV_HEADER_ID_START + 592;

    /**
     * SXM presence log indicator.
     */
    public static final int NO_SXM_PRESENCE_INVALID = RADIO_SRV_HEADER_ID_START + 593;

    /**
     * Variable to get radio mixed preset count
     */
    public static final int  PROF_MNGR_GET_MIXED_PRESET_COUNT = RADIO_SRV_HEADER_ID_START + 594;

    /**
     * Variable to get the vehicle model is DT25 or NOT
     */
    public static final int  IPC_RADIO_SRV_MNGR_VEHICLE_ISDT25 = RADIO_SRV_HEADER_ID_START + 595;

    /**
     * @brief This is the default constructor for RadioServiceLogIds.
     */
    private RadioServiceLogIds() {
        // Nothing to do
    }
}