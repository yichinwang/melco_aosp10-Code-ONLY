/**
 * @file        SiriusxmAudioManager.java
 * @brief       This class is for Siriusxm audio related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.Context;
import android.media.AudioManager;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  This class is for Siriusxm audio related tasks.
 */
public class SiriusxmAudioManager {

    /**
     * Member variable for keeping the instance of SiriusxmAudioManager.
     */
    private static SiriusxmAudioManager sSiriusxmAudioManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable for keeping audio mode manager instance.
     */
    private AudioModeManager mAudioModeManager;

    /**
     * Member variable to store Context.
     */
    private Context mContext;

    /**
     * Variable for keeping EntertainmentMuteStateListener instance.
     */
    private AudioModeManager.OnEntertainmentMuteStateListener mSiriusMuteStateListener = state -> {
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "Siriusxm AMM-App "
                + "onEntertainmentMuteStateChanged" + "AMM-App mute state: " + state);
        mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MNGR_CHANGE_MUTE_STATE,
                "OnEntertainmentMuteStateListener: " + state);
        SiriusxmCommonInfo.getInstance().setMuteState(state);
        if (state == AudioModeManager.MUTE_ON) {
            mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MNGR_CHANGE_MUTE_STATE,
                    "pause called");
            SiriusxmServiceManager.getInstance().handleMute(SiriusxmConstants
                    .AudioState.AUDIO_STATUS_PAUSE);
        } else if (state == AudioModeManager.MUTE_OFF) {
            mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MNGR_CHANGE_MUTE_STATE,
                    "play called");
            SiriusxmServiceManager.getInstance().handleMute(SiriusxmConstants
                    .AudioState.AUDIO_STATUS_PLAY);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Siriusxm AMM-App "
                    + "onEntertainmentMuteStateChanged" + " Invalid state " + state);
        }
    };

    /**
     * Variable for keeping ResultIgnoringVolumeChange callback listener.
     */
    private AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> mResultIgnoringVolumeChangeCallback
            = new AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>() {

                    /**
                     * @brief Response listener of ResultIgnoringVolumeChange.
                     * @param throwable :  throwable exception instance.
                     * @param resultIgnoringVolumeChange : volumeChange information.
                     */
                    @Override
                    public void onResponse(Throwable throwable, AudioModeManager
                            .ResultIgnoringVolumeChange resultIgnoringVolumeChange) {
                        TraceLog.entryLog();
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "resultIgnoringVolumeChange Status"
                                + resultIgnoringVolumeChange);
                        if (resultIgnoringVolumeChange != null) {
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Siriusxm onResponse Status:"
                                    + resultIgnoringVolumeChange.statusVolumeGroup + " "
                                    + "VolumeGroup:" + resultIgnoringVolumeChange.volumeGroup);
                        }
                        TraceLog.exitLog();
                    }
            };

    /**
     * @brief  Default constructor.
     */
    private SiriusxmAudioManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method is called for getting the SiriusxmAudioManager instance.
     * @return RadioAudioManager : Return the SiriusxmAudioManager instance.
     */
    public static synchronized SiriusxmAudioManager getSiriusxmAudioManagerInstance() {
        TraceLog.entryLog();
        if (sSiriusxmAudioManager == null) {
            synchronized (SiriusxmAudioManager.class) {
                if (sSiriusxmAudioManager == null) {
                    sSiriusxmAudioManager = new SiriusxmAudioManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SiriusxmAudioManager instance is not null");
        }
        TraceLog.exitLog();
        return sSiriusxmAudioManager;
    }

    /**
     * @brief Method to initialize Media Audio Manager.
     * @param context : Application context.
     * @param extSrvManager : Instance of ExtSrvManager.
     */
    public void init(Context context, ExtSrvManager extSrvManager) {
        mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_MANAGER_WAKEUP_SEQUENCE,
                "init called in SxmAudioManager");
        TraceLog.entryLog();
        mContext = context;
        ExtSrvManager initExtSrvManager = extSrvManager;
        IBinder audioModeManager = initExtSrvManager.getService(Const.AUDIO_MODE_SERVICE);
        bindExtService(audioModeManager);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called to bind ExtendedMediaService.
     * @param audioModeManager : variable to store IBinder object.
     */
    public void bindExtService(IBinder audioModeManager) {
        TraceLog.entryLog();
        AudioModeManager.setBinder(audioModeManager);
        mAudioModeManager = AudioModeManager.getInstance();
        if (mAudioModeManager != null) {
            mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_MANAGER_WAKEUP_SEQUENCE, "BindExtService");
            mAudioModeManager.registerOnEntertainmentMuteStateChangeListener(mSiriusMuteStateListener);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "bindExtService : AMM-App AudioModeManager object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister the mute state change
     */
    public void unregisterMuteStateChangeListener() {
        TraceLog.entryLog();
        if (mAudioModeManager != null && mSiriusMuteStateListener != null) {
            mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_MANAGER_WAKEUP_SEQUENCE,
                    "After unregisterMuteStateChangeListener()");
            mAudioModeManager.unregisterOnEntertainmentMuteStateChangeListener(mSiriusMuteStateListener);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "unregisterMuteStateChangeListener object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for playing confirmation tone.
     * @param type : Type of tone to be played.
     */
    public void playConfirmationTone(int type) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "playConfirmationTone " + type);
        mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MANAGER_PLAY_CONFIRMATION, type);
        if (mAudioModeManager != null) {
            mAudioModeManager.playConfirmationTone(type);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method is called for playing alert tone.
     * @param type : Type of tone to be played.
     */
    public void playAlert(int type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "playAlert " + type);
        mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MANAGER_PLAY_ALERT, type);
        if (mAudioModeManager != null) {
            mAudioModeManager.playAlert(type);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method is called for playing sound effect.
     * @param type : Type of tone to be played.
     */
    public void playSoundEffect(int type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "play sound effect : " + type);
        mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MANAGER_PLAY_SOUND_EFFECT, type);
        if (mContext != null) {
            AudioManager audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager != null) {
                audioManager.playSoundEffect(type);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Audiomanager is null");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method is called for disable volume change.
     */
    public void disableVolumeChange() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "current source sxm: "
                + SiriusxmCommonInfo.getInstance().getIsCurrentSource());
        if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
            mLogUtility.info(SiriusServiceLogIds.SXM_DISABLE_VOL_CHANGE_SUCCESS);
            if (mAudioModeManager != null) {
                mAudioModeManager.requestIgnoringVolumeChange(AudioModeManager.MUTE_ON,
                        AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
                SiriusxmCommonInfo.getInstance().setEnableVolumeChange(false);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method is called for enable volume change.
     */
    public void enableVolumeChange() {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.requestIgnoringVolumeChange(AudioModeManager.MUTE_OFF,
                    AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
            SiriusxmCommonInfo.getInstance().setEnableVolumeChange(true);
            mLogUtility.info(SiriusServiceLogIds.SXM_ENABLE_VOL_CHANGE_SUCCESS);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief  Method is called to request the state of audio ie,mute on or mute off.
     * @return int : Returns the mute state either mute on or mute off.
     */
    public int requestSiriusXmMuteState() {
        TraceLog.entryLog();
        int mute = SiriusxmCommonInfo.getInstance().getMuteStatus();
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "mute state request" + mute);
        mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MNGR_REQUEST_MUTE_STATE, mute);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Mute state request: " + mute);
        TraceLog.exitLog();
        return mute;
    }

    /**
     * @brief Method is called to changing the audio mute state.
     * @param muteState : Mute state either mute on or mute off.
     */
    public void changeSiriusXmMute(int muteState) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mLogUtility.info(SiriusServiceLogIds.SIRIUS_AUDIO_MNGR_CHANGE_MUTE_STATE, muteState);
            mAudioModeManager.requestChangeEntertainmentMute(muteState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SiriusxmAudioManager instance is null");
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SiriusxmAudioManager instance is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to call unmute the audio while tune frequency.
     */
    public void unMuteAudio() {
        TraceLog.entryLog();
        if (requestSiriusXmMuteState() == SiriusxmConstants.SiriusXmMuteState.MUTE_ON) {
            changeSiriusXmMute(SiriusxmConstants.SiriusXmMuteState.MUTE_OFF);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "unMuteAudio Successful");
        }
        TraceLog.exitLog();
    }
}