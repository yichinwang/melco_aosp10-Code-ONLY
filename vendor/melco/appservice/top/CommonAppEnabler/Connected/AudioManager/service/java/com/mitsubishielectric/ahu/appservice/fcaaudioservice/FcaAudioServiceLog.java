/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaAudioServiceLog {

    public static final int FUNC_ID = 1186;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_API_CALLED = 5;
    public static final int LOG_ID_ESM_CONNECTED_NULL = 6;
    public static final int LOG_ID_ESM_CONNECTED = 7;
    public static final int LOG_ID_AUDIO_CONNECTED_NULL = 8;
    public static final int LOG_ID_AUDIO_CALLBACK_RESPONSE = 9;
    public static final int LOG_ID_REQUEST_AUDIO_SETTINGS = 10;
    public static final int LOG_ID_INTERRUPTED_EXCEPTION = 11;
    public static final int LOG_ID_SET_AUDIO_SETTINGS = 12;
    public static final int LOG_ID_AUDIO_SETTINGS_NULL = 13;

    public static final int LOG_ID_SAM_ONRECEIVE = 14;
    public static final int LOG_ID_SAM_ENABLED = 15;
    public static final int LOG_ID_SAM_DISABLED = 16;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 17;
    public static final int LOG_ID_SAM_REQUEST_SENT = 18;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 19;

    public static final int LOG_ID_ESM_BIND_FAILED = 20;
    public static final int LOG_ID_AUDIO_SOURCE_NOT_ACTIVE_OR_NOT_ENTERTAINMENT = 21;
    public static final int LOG_ID_MAPPING_AUDIO_SOURCE = 22;
    public static final int LOG_ID_AUDIO_SOURCE_NOT_ON_LIST = 23;
    public static final int LOG_ID_CURRENT_AUDIO_SOURCE = 24;
    public static final int LOG_ID_REMOTE_EXCEPTION = 25;
    public static final int LOG_ID_NOTIFY_AUDIO_SOURCE_CHANGED = 26;
    public static final int LOG_ID_ON_AUDIO_SOURCE_STATE_CHANGED = 27;

    public static final int LOG_ID_MEDIA_SERVICE_BINDER_IS_NULL = 28;
    public static final int LOG_ID_SYNC_CONNECTION_TO_MEDIA_SERVICE_IS_NULL = 29;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_INIT_REMOTE_EXCEPTION = 30;
    public static final int LOG_ID_MEDIA_SERVICE_STORED_BINDER_IS_NULL = 31;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_TERMINATE_REMOTE_EXCEPTION = 32;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_INITIALIZED = 33;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_PLAYSTATUS_REMOTE_EXCEPTION = 34;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_REMOTE_EXCEPTION = 35;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_PLAYSTATUS_REMOTE_EXCEPTION = 36;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_DATA_IS_NULL = 37;
    public static final int LOG_ID_MEDIA_SERVICE_BIND_FAILED = 38;
    public static final int LOG_ID_AUDIO_CALLBACK_ERROR = 39;
    public static final int LOG_ID_AUDIO_TIMEOUT_EXCEEDED = 40;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_GET_CONNECTION_STATUS_REMOTE_EXCEPTION = 41;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_FULL_LIST = 42;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_AVAILABLE_LIST = 43;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_NULL_ON_GET_SOURCE_ITEMS = 44;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_CONVERTED_RES = 45;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_GET_CONNECTED_SOURCES_REMOTE_EXCEPTION = 46;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_NULL_ON_CONNECTION_STATUS_CHANGE = 47;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_DISCONNECTED_CONN_STAT_NOTIFIED = 48;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_DISCONN_STATUS_NOTIFIED = 49;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_DISCONN_STATUS_NOTIFIED_CONVERTED = 50;
    public static final int LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_DISCONNECTED_SOURCE_REMOTE_EXCEPTION = 51;
    public static final int LOG_ID_ON_AUDIO_SETTINGS_CHANGED = 52;
    public static final int LOG_ID_PROVIDED_LOCATION_FIX = 53;
    public static final int LOG_ID_AOSP_ADAPTER_IS_NOT_INITIALIZED = 54;
    public static final int LOG_ID_LOCATION_MANAGER_IS_DISABLED = 55;
    public static final int LOG_ID_NO_ACTIVE_LOCATION_PROVIDERS_AVAILABLE = 56;
    public static final int LOG_ID_LOCATION_REQUEST_IS_INTERRUPTED = 57;
    public static final int LOG_ID_LOCATION_FIX_IS_OBTAINED_FROM_SYSTEM_CACHE = 58;
    public static final int LOG_ID_LOCATION_REQUEST_SUBMITTED = 59;
    public static final int LOG_ID_LOCATION_REQUEST_RETURNED_NULL = 60;
    public static final int LOG_ID_LOCATION_REQUEST_TIMEOUT_ELAPSED = 61;
    public static final int LOG_ID_RDS_TIMEOUT_EXPIRED = 62;
    public static final int LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION = 63;
    public static final int LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION = 64;
    public static final int LOG_ID_GET_CURRENT_RDS_REMOTE_EXCEPTION = 65;
    public static final int LOG_ID_BROADCAST_RDS_UPDATE_REMOTE_EXCEPTION = 66;
    public static final int LOG_ID_NOTIFY_CURRENT_RDS_REMOTE_EXCEPTION = 67;
    public static final int LOG_ID_RADIO_SERVICE_ADAPTER_IS_NOT_INITIALIZED = 68;
    public static final int LOG_ID_FETCHED_STATION_INFO_IS_NULL = 69;
    public static final int LOG_ID_FETCHED_META_INFO_IS_NULL = 70;
    public static final int LOG_ID_RDS_IS_NOT_CONSISTENT_WITH_CURRENT_AUDIO_SOURCE = 71;
    public static final int LOG_ID_RDS_IS_NOT_AVAILABLE_BY_RECEPTION_STATUS = 72;
    public static final int LOG_ID_DAB_CMP_IS_NULL = 73;
    public static final int LOG_ID_DAB_SRV_IS_NULL = 74;
    public static final int LOG_ID_RDS_UPDATE_NOTIFIED_BY_RADIO_SRV = 75;
    public static final int LOG_ID_FETCHED_ON_NOTIFY_META_INFO_IS_NULL = 76;
    public static final int LOG_ID_FETCHED_ON_NOTIFY_CURRENT_AUDIO_SOURCE_IS_NULL = 77;
    public static final int LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT = 78;
    public static final int LOG_ID_NOTIFIED_STATION_INFO_IS_NULL = 79;
    public static final int LOG_ID_RADIO_SERVICE_BIND_FAILED = 80;
    public static final int LOG_ID_RADIO_SERVICE_IS_CONNECTED = 81;
    public static final int LOG_ID_RADIO_SERVICE_BINDER_IS_NULL = 82;
    public static final int LOG_ID_RADIO_SERVICE_IS_DISCONNECTED = 83;
    public static final int LOG_ID_RADIO_SERVICE_BINDER_DIED = 84;
    public static final int LOG_ID_FETCHED_ON_GET_CURRENT_AUDIO_SOURCE_IS_NULL = 85;
    public static final int LOG_ID_LOCATION_FIX_IS_NOT_DETERMINED_ON_RDS_REQUEST = 86;
    public static final int LOG_ID_RESULTING_RDS_OBJECT = 87;
    public static final int LOG_ID_RDS_REQUEST_CURRENT_AUDIO_SOURCE = 88;
    public static final int LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION_SXM = 89;
    public static final int LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION_SXM = 90;
    public static final int LOG_ID_FETCHED_CHANNEL_INFO_REMOTE_EXC_SXM = 91;
    public static final int LOG_ID_FETCHED_META_INFO_REMOTE_EXC_SXM = 92;
    public static final int LOG_ID_FETCHED_CHANNEL_INFO_IS_NULL_SXM = 93;
    public static final int LOG_ID_FETCHED_META_INFO_IS_NULL_SXM = 94;
    public static final int LOG_ID_SIRIUSXM_SERVICE_BINDER_IS_NULL = 95;
    public static final int LOG_ID_SIRIUSXM_SERVICE_IS_DISCONNECTED = 96;
    public static final int LOG_ID_SIRIUSXM_SERVICE_BINDER_DIED = 97;
    public static final int LOG_ID_GET_SIG_AVAILABILITY_REMOTE_EXC_SXM = 98;
    public static final int LOG_ID_GET_RDS_NOT_AVAILABLE_SXM = 99;
    public static final int LOG_ID_GET_AUDIO_SRC_INONSISTENT_SXM = 100;
    public static final int LOG_ID_SIRIUSXM_SERVICE_BINDING_FAILED = 101;
    public static final int LOG_ID_FETCH_AUDIO_METADATA_JSON_EXC = 102;

    public static final int LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME = 103;
    public static final int LOG_ID_INIT_MANAGER = 104;
    public static final int LOG_ID_UNINIT_MANAGER = 105;

    final static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_API_CALLED, "%s was called\n");
        logMessageFormats.put(LOG_ID_ESM_CONNECTED_NULL, "ESM connected binder=null\n");
        logMessageFormats.put(LOG_ID_ESM_CONNECTED, "ESM connected\n");
        logMessageFormats.put(LOG_ID_AUDIO_CONNECTED_NULL, "AUDIO connected binder=null\n");
        logMessageFormats.put(LOG_ID_AUDIO_CALLBACK_RESPONSE, "AUDIO callback response\n");
        logMessageFormats.put(LOG_ID_REQUEST_AUDIO_SETTINGS, "Makes request to get AUDIO settings\n");
        logMessageFormats.put(LOG_ID_INTERRUPTED_EXCEPTION, "InterruptedException occurred\n");
        logMessageFormats.put(LOG_ID_SET_AUDIO_SETTINGS,
                "Set current AUDIO settings: Equilization, Balance, Fader\n");
        logMessageFormats.put(LOG_ID_AUDIO_SETTINGS_NULL, "AUDIO srttings=null\n");

        logMessageFormats.put(LOG_ID_SAM_ONRECEIVE, "onReceive\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM is enabled\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM is disabled\n");
        logMessageFormats.put(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus\n");
        logMessageFormats.put(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission\n");
        logMessageFormats.put(LOG_ID_ESM_BIND_FAILED, "ESM Bind failed\n");
        logMessageFormats.put(LOG_ID_AUDIO_SOURCE_NOT_ACTIVE_OR_NOT_ENTERTAINMENT,
                "No currently active audio sources or the type is not \"Entertaiment\"\n");
        logMessageFormats.put(LOG_ID_MAPPING_AUDIO_SOURCE,
                "Audio source mapping: audioSourceId: %x\n");
        logMessageFormats.put(LOG_ID_AUDIO_SOURCE_NOT_ON_LIST,
                "The current audio source is not in the mapping list\n");
        logMessageFormats.put(LOG_ID_CURRENT_AUDIO_SOURCE,
                "Current audio source: source: %s\n");
        logMessageFormats.put(LOG_ID_REMOTE_EXCEPTION, "RemoteException occurred\n");
        logMessageFormats.put(LOG_ID_NOTIFY_AUDIO_SOURCE_CHANGED,
                "audio source was changed: audio source: %s\n");
        logMessageFormats.put(LOG_ID_ON_AUDIO_SOURCE_STATE_CHANGED,
                "notify onAudioSourceStateChanged()\n");

        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_BINDER_IS_NULL,
                "The obtained binder to MediaService is null\n");
        logMessageFormats.put(LOG_ID_SYNC_CONNECTION_TO_MEDIA_SERVICE_IS_NULL,
                "The obtained binder to sync connection to MediaService is null\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_INIT_REMOTE_EXCEPTION,
                "RemoteException has occured on initialization of MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_STORED_BINDER_IS_NULL,
                "The stored binder to MediaService is null\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_TERMINATE_REMOTE_EXCEPTION,
                "RemoteException has occured on termination of MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_INITIALIZED,
                "MediaServiceAdapter has not been initialized\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_PLAYSTATUS_REMOTE_EXCEPTION,
                "RemoteException has occured on fetchPlayStatus in MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_REMOTE_EXCEPTION,
                "RemoteException has occured on fetchAudioMetadata in MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_PLAYSTATUS_REMOTE_EXCEPTION,
                "RemoteException has occured on broadcasting of play status change in MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_FETCH_AUDIOMETADATA_DATA_IS_NULL,
                "The obtained TrackInfo or TrackInfo.getMediaMetaData is null\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_BIND_FAILED,
                "Binding to MediaService has failed\n");
        logMessageFormats.put(LOG_ID_AUDIO_CALLBACK_ERROR,
                "AudioCallback returns an error : %s\n");
        logMessageFormats.put(LOG_ID_AUDIO_TIMEOUT_EXCEEDED,
                "Timeout exceeded and no response from AudioModeManager was gained\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_GET_CONNECTION_STATUS_REMOTE_EXCEPTION,
                "RemoteException has occured on device's connection status in MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_FULL_LIST,
                "getConnectedAudioSources(): full list of audio sources = %s\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_AVAILABLE_LIST,
                "getConnectedAudioSources(): list of connected audio sources = %s\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_NULL_ON_GET_SOURCE_ITEMS,
                "getConnectedAudioSources(): null is returned on the getSourceItems() request\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_CONNECTED_AUDIO_SOURCES_CONVERTED_RES,
                "getConnectedAudioSources(): list of converted connected audio sources = %s\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_GET_CONNECTED_SOURCES_REMOTE_EXCEPTION,
                "RemoteException has occured on requesting the list of connected audio sources in MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_NULL_ON_CONNECTION_STATUS_CHANGE,
                "notifyConnectionStatusAsync(): null is notifed\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_NOT_DISCONNECTED_CONN_STAT_NOTIFIED,
                "notifyConnectionStatusAsync(): not disconnected connection status has been notified for audio source = %d, device type = %d. Skip broadcasting\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_DISCONN_STATUS_NOTIFIED,
                "notifyConnectionStatusAsync(): disconnection status has been notified for audio source = %d, device type = %d\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_DISCONN_STATUS_NOTIFIED_CONVERTED,
                "notifyConnectionStatusAsync(): disconnection status has been notified for converted audio source = %s\n");
        logMessageFormats.put(LOG_ID_MEDIA_SERVICE_ADAPTER_NOTIFY_DISCONNECTED_SOURCE_REMOTE_EXCEPTION,
                "RemoteException has occured on broadcasting of disconnected audio source in MediaServiceAdapter\n");
        logMessageFormats.put(LOG_ID_ON_AUDIO_SETTINGS_CHANGED,
                "onAudioSettingsChangedAsync(): updated AudioSettings has been notified\n");
        logMessageFormats.put(LOG_ID_PROVIDED_LOCATION_FIX,
                "The location fix has been provided by the Location Provider\n");
        logMessageFormats.put(LOG_ID_AOSP_ADAPTER_IS_NOT_INITIALIZED,
                "AospAdapter has not been initialized\n");
        logMessageFormats.put(LOG_ID_LOCATION_MANAGER_IS_DISABLED,
                "LocationManager is not available and cannot provide the current GPS location fix\n");
        logMessageFormats.put(LOG_ID_NO_ACTIVE_LOCATION_PROVIDERS_AVAILABLE,
                "There are no active location providers available\n");
        logMessageFormats.put(LOG_ID_LOCATION_REQUEST_IS_INTERRUPTED,
                "The location request has been interrupted\n");
        logMessageFormats.put(LOG_ID_LOCATION_FIX_IS_OBTAINED_FROM_SYSTEM_CACHE,
                "The location fix has been obtained from the system's cache\n");
        logMessageFormats.put(LOG_ID_LOCATION_REQUEST_SUBMITTED,
                "The location request has been submitted. Waiting for the results\n");
        logMessageFormats.put(LOG_ID_LOCATION_REQUEST_RETURNED_NULL,
                "The result of the location request is null\n");
        logMessageFormats.put(LOG_ID_LOCATION_REQUEST_TIMEOUT_ELAPSED,
                "The location request timeout has elapsed before receving the results\n");
        logMessageFormats.put(LOG_ID_RDS_TIMEOUT_EXPIRED,
                "RDS change timeout has expired\n");
        logMessageFormats.put(LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION,
                "RemoteException has occurred on adding tuner callback (RadioService)\n");
        logMessageFormats.put(LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION,
                "RemoteException has occurred on removing tuner callback (RadioService)\n");
        logMessageFormats.put(LOG_ID_GET_CURRENT_RDS_REMOTE_EXCEPTION,
                "RemoteException has occurred on fetching RDS data during GET request\n");
        logMessageFormats.put(LOG_ID_BROADCAST_RDS_UPDATE_REMOTE_EXCEPTION,
                "RemoteException has occurred on broadcasting of RDS update\n");
        logMessageFormats.put(LOG_ID_NOTIFY_CURRENT_RDS_REMOTE_EXCEPTION,
                "RemoteException has occurred on fetching RDS data during notification\n");
        logMessageFormats.put(LOG_ID_RADIO_SERVICE_ADAPTER_IS_NOT_INITIALIZED,
                "RadioServiceAdapter has not been initialized\n");
        logMessageFormats.put(LOG_ID_FETCHED_STATION_INFO_IS_NULL,
                "Fetched StationInfo on RDS GET request is null\n");
        logMessageFormats.put(LOG_ID_FETCHED_META_INFO_IS_NULL,
                "Fetched MetaInfo on RDS GET request is null\n");
        logMessageFormats.put(LOG_ID_RDS_IS_NOT_CONSISTENT_WITH_CURRENT_AUDIO_SOURCE,
                "RDS is not consistent with the current audio source\n");
        logMessageFormats.put(LOG_ID_RDS_IS_NOT_AVAILABLE_BY_RECEPTION_STATUS,
                "RDS is not available because the connection with a station is lost (according to the reception status)\n");
        logMessageFormats.put(LOG_ID_DAB_CMP_IS_NULL,
                "RadioID cannot be determined because DAB component is null\n");
        logMessageFormats.put(LOG_ID_DAB_SRV_IS_NULL,
                "RadioID cannot be determined because DAB service is null\n");
        logMessageFormats.put(LOG_ID_RDS_UPDATE_NOTIFIED_BY_RADIO_SRV,
                "RDS update has been notified by RadioService\n");
        logMessageFormats.put(LOG_ID_FETCHED_ON_NOTIFY_META_INFO_IS_NULL,
                "Fetched MetaInfo on RDS update notification is null\n");
        logMessageFormats.put(LOG_ID_FETCHED_ON_NOTIFY_CURRENT_AUDIO_SOURCE_IS_NULL,
                "Fetched current audio source on RDS update notification is null\n");
        logMessageFormats.put(LOG_ID_RDS_NOTIFICATION_IS_RESTRAINED_DUE_TO_TIMEOUT,
                "RDS notification has been restrained due to timeout\n");
        logMessageFormats.put(LOG_ID_NOTIFIED_STATION_INFO_IS_NULL,
                "Notified StationInfo on RDS notification is null\n");
        logMessageFormats.put(LOG_ID_RADIO_SERVICE_BIND_FAILED,
                "Binding to RadioService has failed\n");
        logMessageFormats.put(LOG_ID_RADIO_SERVICE_IS_CONNECTED,
                "RadioService binder has been successfully obtained\n");
        logMessageFormats.put(LOG_ID_RADIO_SERVICE_BINDER_IS_NULL,
                "RadioService binder is null\n");
        logMessageFormats.put(LOG_ID_RADIO_SERVICE_IS_DISCONNECTED,
                "RadioService has been disconnected\n");
        logMessageFormats.put(LOG_ID_RADIO_SERVICE_BINDER_DIED,
                "RadioService binder has died\n");
        logMessageFormats.put(LOG_ID_FETCHED_ON_GET_CURRENT_AUDIO_SOURCE_IS_NULL,
                "Fetched current audio source on RDS GET request is null\n");
        logMessageFormats.put(LOG_ID_LOCATION_FIX_IS_NOT_DETERMINED_ON_RDS_REQUEST,
                "Location fix has not been determined on the RDS request\n");
        logMessageFormats.put(LOG_ID_RESULTING_RDS_OBJECT,
                "The resulting RDS object: rdsInfo = %s\n");
        logMessageFormats.put(LOG_ID_RDS_REQUEST_CURRENT_AUDIO_SOURCE,
                "The determined current audio source on the RDS request = %s\n");
        logMessageFormats.put(LOG_ID_ADD_TUNER_CB_REMOTE_EXCEPTION_SXM,
                "RemoteException has occurred on adding tuner callback (SiriusXMService)\n");
        logMessageFormats.put(LOG_ID_REMOVE_TUNER_CB_REMOTE_EXCEPTION_SXM,
                "RemoteException has occured on removing tuner callback (SiriusXMService)\n");
        logMessageFormats.put(LOG_ID_FETCHED_CHANNEL_INFO_REMOTE_EXC_SXM,
                "RemoteException has occurred on fetching ChannelInfo (SiriusXMService)\n");
        logMessageFormats.put(LOG_ID_FETCHED_META_INFO_REMOTE_EXC_SXM,
                "RemoteException has occurred on fetching MetaInfo (SiriusXMService)\n");
        logMessageFormats.put(LOG_ID_FETCHED_CHANNEL_INFO_IS_NULL_SXM,
                "ChannelInfo is null (SiriusXMService)\n");
        logMessageFormats.put(LOG_ID_FETCHED_META_INFO_IS_NULL_SXM,
                "MetaInfo is null (SiriusXMService)\n");
        logMessageFormats.put(LOG_ID_SIRIUSXM_SERVICE_BINDER_IS_NULL,
                "SiriusXMService binder is null\n");
        logMessageFormats.put(LOG_ID_SIRIUSXM_SERVICE_IS_DISCONNECTED,
                "SiriusXMService is disconnected\n");
        logMessageFormats.put(LOG_ID_SIRIUSXM_SERVICE_BINDER_DIED,
                "SiriusXMService binder died\n");
        logMessageFormats.put(LOG_ID_GET_SIG_AVAILABILITY_REMOTE_EXC_SXM,
                "RemoteException has occurred on fetching signalAvailability (SiriusXMService)\n");
        logMessageFormats.put(LOG_ID_GET_RDS_NOT_AVAILABLE_SXM,
                "SiriusXMService signal is not available\n");
        logMessageFormats.put(LOG_ID_GET_AUDIO_SRC_INONSISTENT_SXM,
                "AudioSource is inconsistent with SXM\n");
        logMessageFormats.put(LOG_ID_SIRIUSXM_SERVICE_BINDING_FAILED,
                "Binding to SiriusXMService has failed\n");
        logMessageFormats.put(LOG_ID_FETCH_AUDIO_METADATA_JSON_EXC,
                "JSON exception has occured on fetching AudioMetaData\n");
        logMessageFormats.put(LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                "updateBinder: unknown class name %s\n");
        logMessageFormats.put(LOG_ID_INIT_MANAGER,
                "initManager: %s\n");
        logMessageFormats.put(LOG_ID_UNINIT_MANAGER,
                "uninitManager: %s\n");
    }

    public static class MLog {

        public static final void initialize(int functionID,
                                            Map<Integer, String> logMessageFormats) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(functionID, logMessageFormats);
        }

        public static final void i(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID);
        }
        public static final void i(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID, args);
        }

        public static final void e(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(functionID, logID);
        }

        public static final void w(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(functionID, logID);
        }

        public static final void w(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(functionID, logID, args);
        }

        public static final void d(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.d(functionID, logID);
        }

        public static final void d(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.d(functionID, logID, args);
        }

        public static void terminate(int funcId) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(funcId);
        }

    }
}
