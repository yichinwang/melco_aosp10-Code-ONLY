package com.mitsubishielectric.ahu.app.fotahmi.common;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class FotaAudioModeManager {
    /**
     * Member variable for keeping the instance of FotaAudioModeManager.
     */
    private static FotaAudioModeManager sFotaAudioModeManager;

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
    private FotaAudioModeManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
    }

    /**
     * @brief This method is called for getting the FotaAudioModeManager instance.
     * @return FotaAudioModeManager : Return the SFotaAudioModeManager instance.
     */
    public static synchronized FotaAudioModeManager getInstance() {
        TraceLog.entryLog();
        if (sFotaAudioModeManager == null) {
            synchronized (FotaAudioModeManager.class) {
                if (sFotaAudioModeManager == null) {
                    TraceLog.log(Log.WARN, FotaHmiConstants.TAG, "FotaAudioModeManager instance is null");
                    sFotaAudioModeManager = new FotaAudioModeManager();
                }
            }
        } else {
            TraceLog.log(Log.WARN, FotaHmiConstants.TAG, "FotaAudioModeManager instance is not null");
        }
        TraceLog.exitLog();
        return sFotaAudioModeManager;
    }

    /**
     * @brief Method to initialize AudioModeManager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder audioModBinder = ExtSrvManager.getInstance().getService(Const.AUDIO_MODE_SERVICE);
            if (audioModBinder != null) {
                AudioModeManager.setBinder(audioModBinder);
                mAudioModeManager = AudioModeManager.getInstance();
                mLogUtility.warn(FotaHmiLogIds.FOTA_HLI_INIT,
                        FotaHmiConstants.TAG + " init AudioModeManager");
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "FotaAudioModeManager audioModBinder : null",
                        FotaHmiConstants.TAG + " FotaAudioModeManager audioModBinder : null");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "FotaAudioModeManager extSrvManager : null",
                    FotaHmiConstants.TAG + " FotaAudioModeManager extSrvManager : null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Play NotificationTone
     */
    public void playNotificationTone() {
        TraceLog.entryLog();
        initAudioModeManagerInstance();
        mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_5);
        mLogUtility.info(FotaHmiLogIds.FOTA_AUDIOMODE_PLAYNOTIFICATION_TONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Play Default Tone
     */
    public void playDefaultConfirmationTone() {
        TraceLog.entryLog();
        initAudioModeManagerInstance();
        mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_1);
        mLogUtility.info(FotaHmiLogIds.FOTA_AUDIOMODE_PLAYDEFAULT_TONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Play ErrorTone
     */
    public void playErrorTone() {
        TraceLog.entryLog();
        initAudioModeManagerInstance();
        mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        mLogUtility.info(FotaHmiLogIds.FOTA_AUDIOMODE_PLAYERROR_TONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize AudioModeManager
     */
    private void initAudioModeManagerInstance() {
        TraceLog.entryLog();
        if (mAudioModeManager == null) {
            mAudioModeManager = AudioModeManager.getInstance();
        }
        TraceLog.exitLog();
    }
}
