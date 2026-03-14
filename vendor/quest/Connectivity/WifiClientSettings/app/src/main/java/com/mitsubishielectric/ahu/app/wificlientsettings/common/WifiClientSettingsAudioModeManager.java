package com.mitsubishielectric.ahu.app.wificlientsettings.common;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_MANAGER;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class WifiClientSettingsAudioModeManager {

    /**
     * Member variable for keeping the instance of WifiClientSettingsAudioModeManager.
     */
    private static WifiClientSettingsAudioModeManager sWifiClientSettingsAudioModeManager;
    /**
     * Instance of AudioModeManager
     */
    AudioModeManager mAudioModeManager;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor
     */
    private WifiClientSettingsAudioModeManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
    }

    /**
     * @return WifiClientSettingsAudioModeManager : Return the sWifiClientSettingsAudioModeManager instance.
     * @brief This method is called for getting the WifiClientSettingsAudioModeManager instance.
     */
    public static synchronized WifiClientSettingsAudioModeManager getInstance() {
        TraceLog.entryLog();
        if (sWifiClientSettingsAudioModeManager == null) {
            synchronized (WifiClientSettingsAudioModeManager.class) {
                if (sWifiClientSettingsAudioModeManager == null) {
                    TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG_WIFICLIENTSETTINGS,
                            "WifiClientSettingsAudioModeManager instance is null");
                    sWifiClientSettingsAudioModeManager = new WifiClientSettingsAudioModeManager();
                }
            }
        } else {
            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG_WIFICLIENTSETTINGS,
                    "WifiClientSettingsAudioModeManager instance is not null");
        }
        TraceLog.exitLog();
        return sWifiClientSettingsAudioModeManager;
    }

    /**
     * @brief Method to initialize AudioModeManager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder audioModBinder = ExtSrvManager.getInstance().getService(AUDIO_MODE_MANAGER);
            if (audioModBinder != null) {
                AudioModeManager.setBinder(audioModBinder);
                mAudioModeManager = AudioModeManager.getInstance();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "WifiClientSettingsAudioModeManager audioModBinder : null",
                        WifiClientSettingsHmiConstants.TAG_WIFICLIENTSETTINGS
                                + " WifiClientSettingsAudioModeManager audioModBinder : null");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiClientSettingsAudioModeManager extSrvManager : null",
                    WifiClientSettingsHmiConstants.TAG_WIFICLIENTSETTINGS
                            + " WifiClientSettingsAudioModeManager extSrvManager : null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Play ErrorTone
     */
    public void playErrorTone() {
        TraceLog.entryLog();
        initAudioModeManagerInstance();
        mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_AUDIOMODE_PLAYERROR_TONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize AudioModeManager
     */
    private void initAudioModeManagerInstance() {
        TraceLog.entryLog();
        if (mAudioModeManager == null) {
            init();
        }
        TraceLog.exitLog();
    }
}
