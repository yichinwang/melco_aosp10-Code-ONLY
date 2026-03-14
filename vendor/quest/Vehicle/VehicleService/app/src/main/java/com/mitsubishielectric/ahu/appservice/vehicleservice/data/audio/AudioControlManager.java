/**
 * @file        AudioControlManager.java
 * @brief       This class interacts with AudioManager Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.audio;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class interacts with AudioControlManager.
 */
public class AudioControlManager implements IAudioControlManager {

    /**
     * Member variable to store static instance of AudioControlManager.
     */
    private static final AudioControlManager AUDIO_CONTROL_MANAGER = new AudioControlManager();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable for keeping audio mode manager instance.
     */
    private AudioModeManager mAudioModeManager;

    /**
     * Default constructor
     */
    private AudioControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get instance of AudioControlManager class.
     * @return AudioControlManager: Instance of AudioControlManager class.
     */
    public static AudioControlManager getInstance() {
        return AUDIO_CONTROL_MANAGER;
    }

    /**
     * @brief Method is called for playing confirmation tone.
     * @param type : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int type) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, "AMM", "play confirmation tone");
        mLoggerInstance.info(VehicleServiceLogId.AUDIO_MODE_MANAGER_SHOW_CONFIRMATION_TONE,
                type, "playConfirmationTone");
        if (mAudioModeManager != null) {
            mAudioModeManager.playConfirmationTone(type);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set binder of AudioService.
     * @param service : Binder instance of AudioService.
     */
    @Override
    public void setAudioBinder(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            AudioModeManager.setBinder(service);
            mAudioModeManager = AudioModeManager.getInstance();
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.AUDIO_SERVICE_BINDER_NULL);
        }
        TraceLog.exitLog();
    }
}
