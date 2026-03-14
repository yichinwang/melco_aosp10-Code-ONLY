/**
 * @file        AudioControlManager.java
 * @brief       This class interacts with AudioManager Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.audio;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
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
     * Method to get Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Default constructor
     */
    private AudioControlManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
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
        AudioModeManager.getInstance().playConfirmationTone(type);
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
        } else {
            mLogUtility.warn(SystemSettingServiceLogId.AUDIO_SERVICE_BINDER_NULL);
        }
        TraceLog.exitLog();
    }
}
