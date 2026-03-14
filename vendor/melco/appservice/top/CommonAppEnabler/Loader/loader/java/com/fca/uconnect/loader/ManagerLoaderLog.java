/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.util.Log;
import java.util.Map;
import java.util.HashMap;

/**
 * Created by Oleksandr Nikitin on 27-AUG-2019
 *
 * Container for all log-related data for ManagerLoader.
 * Holds function ID, lod IDs and string formats when
 * tracing into Logcat (like the LogdogViewer.exe and
 * its CSV files).
 */
public final class ManagerLoaderLog {

    public static final int FUNC_ID = 1147;

    public static final int LOG_ID_MANAGERLOADER_CREATED = 1;
    public static final int LOG_ID_GET_MANAGER = 2;
    public static final int LOG_ID_NO_MANAGER = 3;
    public static final int LOG_ID_MANAGERLOADER_VERSION = 4;
    public static final int LOG_ID_ADD_NODE = 5;
    public static final int LOG_ID_BIND_SERVICE = 6;
    public static final int LOG_ID_BIND_SECURITY_EXCEPTION = 7;
    public static final int LOG_ID_TIMER_CREATED = 8;
    public static final int LOG_ID_TIMER_CANCEL = 9;
    public static final int LOG_ID_CALL_CONNECTED_CALLBACK = 10;
    public static final int LOG_ID_CALL_DISCONNECTED_CALLBACK = 11;

    public static final int LOG_ID_TBMCONTROLLER_LOADER_CREATED = 12;
    public static final int LOG_ID_TBMCONTROLLER_CREATED = 13;
    public static final int LOG_ID_FCATBMCONTROLCONNECTION_CONNECTED = 14;
    public static final int LOG_ID_FCATBMCONTROLCONNECTION_DISCONNECTED = 15;

    public static final int LOG_ID_FCACARSERVICE_LOADER_CREATED = 16;
    public static final int LOG_ID_FCACARSERVICE_MANAGER_CREATED = 17;
    public static final int LOG_ID_FCACARSERVICECONNECTION_CONNECTED = 18;
    public static final int LOG_ID_FCACARSERVICECONNECTION_DISCONNECTED = 19;

    public static final int LOG_ID_FCASECURETIME_LOADER_CREATED = 20;
    public static final int LOG_ID_FCASECURETIME_CREATED = 21;
    public static final int LOG_ID_FCASECURETIMECONNECTION_CONNECTED = 22;
    public static final int LOG_ID_FCASECURETIMECONNECTION_DISCONNECTED = 23;

    public static final int LOG_ID_POWERMODEMANAGER_LOADER_CREATED = 24;
    public static final int LOG_ID_POWERMODEMANAGER_CREATED = 25;
    public static final int LOG_ID_POWERMODEMANAGERCONNECTION_CONNECTED = 26;
    public static final int LOG_ID_POWERMODEMANAGERCONNECTION_DISCONNECTED = 27;

    public static final int LOG_ID_HARDKEY_LOADER_CREATED = 28;
    public static final int LOG_ID_HARDKEY_CREATED = 29;
    public static final int LOG_ID_HARDKEYCONNECTION_CONNECTED = 30;
    public static final int LOG_ID_HARDKEYCONNECTION_DISCONNECTED = 31;

    public static final int LOG_ID_STATUSBARMANAGER_LOADER_CREATED = 32;
    public static final int LOG_ID_STATUSBARMANAGER_CREATED = 33;
    public static final int LOG_ID_STATUSBARMANAGER_CONNECTION_CONNECTED = 34;
    public static final int LOG_ID_STATUSBARMANAGER_CONNECTION_DISCONNECTED = 35;

    public static final int LOG_ID_VARIANTINFO_LOADER_CREATED = 36;
    public static final int LOG_ID_VARIANTINFO_CREATED = 37;
    public static final int LOG_ID_VARIANTINFO_CONNECTION_CONNECTED = 38;
    public static final int LOG_ID_VARIANTINFO_CONNECTION_DISCONNECTED = 39;

    public static final int LOG_ID_PROFILES_LOADER_CREATED = 40;
    public static final int LOG_ID_PROFILES_CREATED = 41;
    public static final int LOG_ID_PROFILESCONNECTION_CONNECTED = 42;
    public static final int LOG_ID_PROFILESCONNECTION_DISCONNECTED = 43;

    public static final int LOG_ID_LOCKOUTMANAGER_LOADER_CREATED = 44;
    public static final int LOG_ID_LOCKOUTMANAGER_CREATED = 45;
    public static final int LOG_ID_LOCKOUTMANAGER_CONNECTION_CONNECTED = 46;
    public static final int LOG_ID_LOCKOUTMANAGER_CONNECTION_DISCONNECTED = 47;

    public static final int LOG_ID_SECUREKEYMANAGER_LOADER_CREATED = 48;
    public static final int LOG_ID_SECUREKEYMANAGER_CREATED = 49;
    public static final int LOG_ID_SECUREKEYMANAGER_CONNECTION_CONNECTED = 50;
    public static final int LOG_ID_SECUREKEYMANAGER_CONNECTION_DISCONNECTED = 51;

    public static final int LOG_ID_PERSISTFILEMANAGER_LOADER_CREATED = 52;
    public static final int LOG_ID_PERSISTFILEMANAGER_CREATED = 53;
    public static final int LOG_ID_PERSISTFILEMANAGER_CONNECTION_CONNECTED = 54;
    public static final int LOG_ID_PERSISTFILEMANAGER_CONNECTION_DISCONNECTED = 55;

    public static final int LOG_ID_EVENT_NOTIFICATION_MANAGER_LOADER_CREATED = 56;
    public static final int LOG_ID_EVENT_NOTIFICATION_MANAGER_CREATED = 57;
    public static final int LOG_ID_EVENT_NOTIFICATION_MANAGER_CONNECTED = 58;
    public static final int LOG_ID_EVENT_NOTIFICATION_MANAGER_DISCONNECTED = 59;

    public static final int LOG_ID_APP_EVENT_MANAGER_LOADER_CREATED = 60;
    public static final int LOG_ID_APP_EVENT_MANAGER_CREATED = 61;
    public static final int LOG_ID_APP_EVENT_MANAGER_CONNECTED = 62;
    public static final int LOG_ID_APP_EVENT_MANAGER_DISCONNECTED = 63;

    public static final int LOG_ID_FRONTCAMERAMANAGER_LOADER_CREATED = 64;
    public static final int LOG_ID_FRONTCAMERAMANAGER_CREATED = 65;
    public static final int LOG_ID_FRONTCAMERAMANAGER_CONNECTION_CONNECTED = 66;
    public static final int LOG_ID_FRONTCAMERAMANAGER_CONNECTION_DISCONNECTED = 67;

    public static final int LOG_ID_SETTINGS_MANAGER_LOADER_CREATED = 68;
    public static final int LOG_ID_SETTINGS_MANAGER_CREATED = 69;
    public static final int LOG_ID_SETTINGS_MANAGER_CONNECTED = 70;
    public static final int LOG_ID_SETTINGS_MANAGER_DISCONNECTED = 71;

    public static final int LOG_ID_AUDIO_MANAGER_LOADER_CREATED = 72;
    public static final int LOG_ID_AUDIO_MANAGER_CREATED = 73;
    public static final int LOG_ID_AUDIO_MANAGER_CONNECTED = 74;
    public static final int LOG_ID_AUDIO_MANAGER_DISCONNECTED = 75;

    public static final int LOG_ID_RSE_MANAGER_LOADER_CREATED = 76;
    public static final int LOG_ID_RSE_MANAGER_CREATED = 77;
    public static final int LOG_ID_RSE_MANAGER_CONNECTED = 78;
    public static final int LOG_ID_RSE_MANAGER_DISCONNECTED = 79;

    public static final int LOG_ID_USER_COMFORT_MANAGER_LOADER_CREATED = 80;
    public static final int LOG_ID_USER_COMFORT_MANAGER_CREATED = 81;
    public static final int LOG_ID_USER_COMFORT_MANAGER_CONNECTED = 82;
    public static final int LOG_ID_USER_COMFORT_MANAGER_DISCONNECTED = 83;

    public static final int LOG_ID_USER_DATA_MANAGER_LOADER_CREATED = 84;
    public static final int LOG_ID_USER_DATA_MANAGER_CREATED = 85;
    public static final int LOG_ID_USER_DATA_MANAGER_CONNECTED = 86;
    public static final int LOG_ID_USER_DATA_MANAGER_DISCONNECTED = 87;

    public static final int LOG_ID_VOICE_RECOGNITION_MANAGER_LOADER_CREATED = 88;
    public static final int LOG_ID_VOICE_RECOGNITION_MANAGER_CREATED = 89;
    public static final int LOG_ID_VOICE_RECOGNITION_MANAGER_CONNECTED = 90;
    public static final int LOG_ID_VOICE_RECOGNITION_MANAGER_DISCONNECTED = 91;

    final static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_MANAGERLOADER_CREATED, "ManagerLoader created\n");
        logMessageFormats.put(LOG_ID_GET_MANAGER, "getManager() %s\n");
        logMessageFormats.put(LOG_ID_NO_MANAGER, "No %s manager\n");
        logMessageFormats.put(LOG_ID_MANAGERLOADER_VERSION, "ManagerLoader version %s\n");
        logMessageFormats.put(LOG_ID_ADD_NODE, "Add node %s\n");
        logMessageFormats.put(LOG_ID_BIND_SERVICE, "Bind with %s\n");
        logMessageFormats.put(LOG_ID_BIND_SECURITY_EXCEPTION, "SecurityException\n");
        logMessageFormats.put(LOG_ID_TIMER_CREATED, "Timer started\n");
        logMessageFormats.put(LOG_ID_TIMER_CANCEL, "Timer canncel\n");
        logMessageFormats.put(LOG_ID_CALL_CONNECTED_CALLBACK, "Call connected callback for %s\n");
        logMessageFormats.put(LOG_ID_CALL_DISCONNECTED_CALLBACK, "Call disconnected callback for %s\n");

        logMessageFormats.put(LOG_ID_TBMCONTROLLER_LOADER_CREATED, "TBMcontrollerLoader created\n");
        logMessageFormats.put(LOG_ID_TBMCONTROLLER_CREATED, "TBMcontroller created\n");
        logMessageFormats.put(LOG_ID_FCATBMCONTROLCONNECTION_CONNECTED, "fcaTbmControlConnection connected\n");
        logMessageFormats.put(LOG_ID_FCATBMCONTROLCONNECTION_DISCONNECTED, "fcaTbmControlConnection disconnected\n");

        logMessageFormats.put(LOG_ID_FCACARSERVICE_LOADER_CREATED, "FcaCarServiceLoader created\n");
        logMessageFormats.put(LOG_ID_FCACARSERVICE_MANAGER_CREATED, "FcaCarServiceManager %s created\n");
        logMessageFormats.put(LOG_ID_FCACARSERVICECONNECTION_CONNECTED, "FcaCarServiceConnection connected\n");
        logMessageFormats.put(LOG_ID_FCACARSERVICECONNECTION_DISCONNECTED, "FcaCarServiceConnection disconnected\n");

        logMessageFormats.put(LOG_ID_FCASECURETIME_LOADER_CREATED, "FcaSecureTimeManagerLoader created\n");
        logMessageFormats.put(LOG_ID_FCASECURETIME_CREATED, "FcaSecureTimeManager created\n");
        logMessageFormats.put(LOG_ID_FCASECURETIMECONNECTION_CONNECTED, "FcaSecureTimeManagerConnection connected\n");
        logMessageFormats.put(LOG_ID_FCASECURETIMECONNECTION_DISCONNECTED, "FcaSecureTimeManagerConnection disconnected\n");

        logMessageFormats.put(LOG_ID_POWERMODEMANAGER_LOADER_CREATED, "PowerModeManagerLoader created\n");
        logMessageFormats.put(LOG_ID_POWERMODEMANAGER_CREATED, "PowerModeManager created\n");
        logMessageFormats.put(LOG_ID_POWERMODEMANAGERCONNECTION_CONNECTED, "PowerModeManagerConnection connected\n");
        logMessageFormats.put(LOG_ID_POWERMODEMANAGERCONNECTION_DISCONNECTED, "PowerModeManagerConnection disconnected\n");

        logMessageFormats.put(LOG_ID_HARDKEY_LOADER_CREATED, "HardKeyManagerLoader created\n");
        logMessageFormats.put(LOG_ID_HARDKEY_CREATED, "HardKeyManager created\n");
        logMessageFormats.put(LOG_ID_HARDKEYCONNECTION_CONNECTED, "HardKeyManagerConnection connected\n");
        logMessageFormats.put(LOG_ID_HARDKEYCONNECTION_DISCONNECTED, "HardKeyManagerConnection disconnected\n");

        logMessageFormats.put(LOG_ID_STATUSBARMANAGER_LOADER_CREATED, "StatusbarManagerLoader created\n");
        logMessageFormats.put(LOG_ID_STATUSBARMANAGER_CREATED, "StatusbarManager created\n");
        logMessageFormats.put(LOG_ID_STATUSBARMANAGER_CONNECTION_CONNECTED, "StatusbarManagerConnection connected\n");
        logMessageFormats.put(LOG_ID_STATUSBARMANAGER_CONNECTION_DISCONNECTED, "StatusbarManagerConnection disconnected\n");

        logMessageFormats.put(LOG_ID_VARIANTINFO_LOADER_CREATED, "VariantInfoLoader created\n");
        logMessageFormats.put(LOG_ID_VARIANTINFO_CREATED, "VariantInfoManager created\n");
        logMessageFormats.put(LOG_ID_VARIANTINFO_CONNECTION_CONNECTED, "VariantInfoConnection connected\n");
        logMessageFormats.put(LOG_ID_VARIANTINFO_CONNECTION_DISCONNECTED, "VariantInfoConnection disconnected\n");

        logMessageFormats.put(LOG_ID_PROFILES_LOADER_CREATED, "ProfilesManagerLoader created\n");
        logMessageFormats.put(LOG_ID_PROFILES_CREATED, "ProfilesManager created\n");
        logMessageFormats.put(LOG_ID_PROFILESCONNECTION_CONNECTED, "ProfilesManagerConnection connected\n");
        logMessageFormats.put(LOG_ID_PROFILESCONNECTION_DISCONNECTED, "ProfilesManagerConnection disconnected\n");

        logMessageFormats.put(LOG_ID_LOCKOUTMANAGER_LOADER_CREATED, "LockoutManagerLoader created\n");
        logMessageFormats.put(LOG_ID_LOCKOUTMANAGER_CREATED, "LockoutManager created\n");
        logMessageFormats.put(LOG_ID_LOCKOUTMANAGER_CONNECTION_CONNECTED, "LockoutManagerConnection connected\n");
        logMessageFormats.put(LOG_ID_LOCKOUTMANAGER_CONNECTION_DISCONNECTED, "LockoutManagerConnection disconnected\n");

        logMessageFormats.put(LOG_ID_SECUREKEYMANAGER_LOADER_CREATED, "SecureKeyManagerLoader created\n");
        logMessageFormats.put(LOG_ID_SECUREKEYMANAGER_CREATED, "SecureKeyManagerLoader created\n");
        logMessageFormats.put(LOG_ID_SECUREKEYMANAGER_CONNECTION_CONNECTED, "SecureKeyManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_SECUREKEYMANAGER_CONNECTION_DISCONNECTED, "SecureKeyManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_PERSISTFILEMANAGER_LOADER_CREATED, "PersistFileManagerLoader created\n");
        logMessageFormats.put(LOG_ID_PERSISTFILEMANAGER_CREATED, "PersistFileManagerLoader created\n");
        logMessageFormats.put(LOG_ID_PERSISTFILEMANAGER_CONNECTION_CONNECTED, "PersistFileManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_PERSISTFILEMANAGER_CONNECTION_DISCONNECTED, "PersistFileManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_EVENT_NOTIFICATION_MANAGER_LOADER_CREATED, "EventNotificationManagerLoader created\n");
        logMessageFormats.put(LOG_ID_EVENT_NOTIFICATION_MANAGER_CREATED, "EventNotificationManager created\n");
        logMessageFormats.put(LOG_ID_EVENT_NOTIFICATION_MANAGER_CONNECTED, "EventNotificationManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_EVENT_NOTIFICATION_MANAGER_DISCONNECTED, "EventNotificationManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_APP_EVENT_MANAGER_LOADER_CREATED, "AppEventManagerLoader created\n");
        logMessageFormats.put(LOG_ID_APP_EVENT_MANAGER_CREATED, "AppEventManager created\n");
        logMessageFormats.put(LOG_ID_APP_EVENT_MANAGER_CONNECTED, "AppEventManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_APP_EVENT_MANAGER_DISCONNECTED, "AppEventManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_FRONTCAMERAMANAGER_LOADER_CREATED, "FrontCameraManagerLoader created\n");
        logMessageFormats.put(LOG_ID_FRONTCAMERAMANAGER_CREATED, "FrontCameraManager created\n");
        logMessageFormats.put(LOG_ID_FRONTCAMERAMANAGER_CONNECTION_CONNECTED, "FrontCameraManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_FRONTCAMERAMANAGER_CONNECTION_DISCONNECTED, "FrontCameraManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_SETTINGS_MANAGER_LOADER_CREATED, "SettingsManagerLoader created\n");
        logMessageFormats.put(LOG_ID_SETTINGS_MANAGER_CREATED, "SettingsManager created\n");
        logMessageFormats.put(LOG_ID_SETTINGS_MANAGER_CONNECTED, "SettingsManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_SETTINGS_MANAGER_DISCONNECTED, "SettingsManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_AUDIO_MANAGER_LOADER_CREATED, "AudioManagerLoader created\n");
        logMessageFormats.put(LOG_ID_AUDIO_MANAGER_CREATED, "AudioManager created\n");
        logMessageFormats.put(LOG_ID_AUDIO_MANAGER_CONNECTED, "AudioManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_AUDIO_MANAGER_DISCONNECTED, "AudioManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_RSE_MANAGER_LOADER_CREATED, "RseManagerLoader created\n");
        logMessageFormats.put(LOG_ID_RSE_MANAGER_CREATED, "RSEManager created\n");
        logMessageFormats.put(LOG_ID_RSE_MANAGER_CONNECTED, "RseManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_RSE_MANAGER_DISCONNECTED, "RseManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_USER_COMFORT_MANAGER_LOADER_CREATED, "UserComfortManagerLoader created\n");
        logMessageFormats.put(LOG_ID_USER_COMFORT_MANAGER_CREATED, "UserComfortManager created\n");
        logMessageFormats.put(LOG_ID_USER_COMFORT_MANAGER_CONNECTED, "UserComfortManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_USER_COMFORT_MANAGER_DISCONNECTED, "UserComfortManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_USER_DATA_MANAGER_LOADER_CREATED, "UserDataManagerLoader created\n");
        logMessageFormats.put(LOG_ID_USER_DATA_MANAGER_CREATED, "UserDataManager created\n");
        logMessageFormats.put(LOG_ID_USER_DATA_MANAGER_CONNECTED, "UserDataManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_USER_DATA_MANAGER_DISCONNECTED, "UserDataManagerLoader disconnected\n");

        logMessageFormats.put(LOG_ID_VOICE_RECOGNITION_MANAGER_LOADER_CREATED, "VoiceRecognitionManagerLoader created\n");
        logMessageFormats.put(LOG_ID_VOICE_RECOGNITION_MANAGER_CREATED, "VoiceRecognitionManager created\n");
        logMessageFormats.put(LOG_ID_VOICE_RECOGNITION_MANAGER_CONNECTED, "VoiceRecognitionManagerLoader connected\n");
        logMessageFormats.put(LOG_ID_VOICE_RECOGNITION_MANAGER_DISCONNECTED, "VoiceRecognitionManagerLoader disconnected\n");
    }

    public static class MLog {

        private static final String TAG = "MELCO: ManagerLoader";

        public static final void initialize(int functionID,
                                            Map<Integer, String> logMessageFormats) {
        }

        public static final void i(int functionID, int logID) {
            String msg = logMessageFormats.get(logID);
            if (msg == null) {
                Log.i(TAG, String.format("LogID=%d (missing format string)", logID));
            }
            else {
                Log.i(TAG, msg);
            }
        }

        public static final void i(int functionID, int logID, Object... args) {
            String msg = logMessageFormats.get(logID);
            if (msg == null) {
                Log.i(TAG, String.format("LogID=%d (missing format string)", logID));
            }
            else {
                Log.i(TAG, String.format(msg, args));
            }
        }
    }
}
