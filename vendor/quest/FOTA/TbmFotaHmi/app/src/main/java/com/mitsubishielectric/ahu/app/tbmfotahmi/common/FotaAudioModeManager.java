package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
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
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);
        mLogUtility.info(TbmFotaHmiLogIds.FOTA_AUDIO_MANAGER_CREATED);
    }

    /**
     * @brief This method is called for getting the FotaAudioModeManager instance.
     * @return FotaAudioModeManager : Return the SFotaAudioModeManager instance.
     */
    public static synchronized FotaAudioModeManager getInstance() {
        TraceLog.entryLog();
        if (sFotaAudioModeManager == null) {
            sFotaAudioModeManager = new FotaAudioModeManager();
        } else {
            TraceLog.log(Log.INFO, TbmFotaHmiConstants.TAG, "FotaAudioModeManager instance is not null");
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
            IBinder audioModBinder = ExtSrvManager.getInstance().getService(AUDIO_MODE_SERVICE);
            if (audioModBinder != null) {
                AudioModeManager.setBinder(audioModBinder);
                mAudioModeManager = AudioModeManager.getInstance();
                mLogUtility.info(TbmFotaHmiLogIds.FOTA_AUDIO_MODE_MANAGER_INIT_AUDIO_MOD_MANAGER_INITIALISED);
            } else {
                mLogUtility.warn(TbmFotaHmiLogIds.FOTA_AUDIO_MODE_MANAGER_INIT_AUDIO_MOD_BINDER_NULL);
            }
        } else {
            mLogUtility.info(TbmFotaHmiLogIds.FOTA_AUDIO_MODE_MANAGER_INIT_EXT_SRV_MANAGER_NULL);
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
        mLogUtility.info(TbmFotaHmiLogIds.FOTA_AUDIOMODE_PLAYNOTIFICATION_TONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize AudioModeManager
     */
    private void initAudioModeManagerInstance() {
        TraceLog.entryLog();
        if (mAudioModeManager == null) {
            mAudioModeManager = AudioModeManager.getInstance();
            mLogUtility.info(TbmFotaHmiLogIds.FOTA_AUDIO_MODE_MANAGER_INIT_AUDIO_MODE_MANAGER_INSTANCE);
        }
        TraceLog.exitLog();
    }
}
