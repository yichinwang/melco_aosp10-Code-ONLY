/**
 * @file        MediaAudioManager.java
 * @brief       Media Audio manager is common interface for all
 *              media sources to do audio related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vivek M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.Context;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Media Audio manager is common interface for all
 *        media sources to do audio related tasks.
 */
public class RadioAudioManager {

    /**
     * Member constant for radio AM source Id.
     */
    private static final String LOG_OBJECT_AUDIO_MANAGER = "mAudioModeManager";

    /**
     * Member variable for keeping the instance of RadioAudioManager.
     */
    private static RadioAudioManager sRadioAudioManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable for keeping audio manager register callback.
     */
    private IAudioManagerRegisterCallback mAudioManagerRegisterCallback;

    /**
     * Variable for keeping extended service manager instance.
     */
    private ExtSrvManager mExtSrvManager =  null;

    /**
     * Variable for keeping audio mode manager instance.
     */
    private AudioModeManager mAudioModeManager;

    /**
     * Variable for keeping ta start status.
     */
    private boolean mTaStart = false;

    /**
     * Variable for keeping OnAlertStateListener callback listener.
     */
    private AudioModeManager.OnAlertStateListener mOnAlertStateListener
            = new AudioModeManager.OnAlertStateListener() {

                    /**
                     * @brief Response listener of onAlertChanged.
                     * @param status : status for the alert state.
                     */
                    @Override
                    public void onAlertChanged(int status) {
                        mLogUtility.info(RadioServiceLogIds.AMM_ALERT_STATE,
                                "AMM-App onAlertChanged" + status);
                        if (status == AudioModeManager.SYSSOUND_ACTIVE) {
                            if (RadioCommonInfo.getInstance().getSeekProgress()) {
                                RadioBandManager.getInstance().cancelSeek();
                            }
                            if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
                                RadioBandManager.getInstance().cancelTuneScan();
                            }
                        }
                    }
            };

    /**
     * Variable for keeping OnSignalSourceStateListener callback listener.
     */
    private AudioModeManager.OnSignalSourceStateListener mOnSignalSourceStateListener
            = new AudioModeManager.OnSignalSourceStateListener() {

                    /**
                     * @param status : status for the signal source state.
                     * @brief Response listener of onSignalSourceChanged.
                     */
                    @Override
                    public void onSignalSourceChanged(int status) {
                        mLogUtility.info(RadioServiceLogIds.AMM_SIGNAL_SOURCE_STATE,
                                "AMM-App onSignalSourceChanged" + status);
                        if (status == AudioModeManager.SYSSOUND_ACTIVE) {
                            if (RadioCommonInfo.getInstance().getSeekProgress()) {
                                RadioBandManager.getInstance().cancelSeek();
                            }
                            if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
                                RadioBandManager.getInstance().cancelTuneScan();
                            }
                        }
                    }
            };

    /**
     * Variable for keeping EntertainmentMuteStateListener instance.
     */
    private AudioModeManager.OnEntertainmentMuteStateListener mRadioMuteStateListener
            = new AudioModeManager.OnEntertainmentMuteStateListener() {
                    @Override
                    public void onEntertainmentMuteStateChanged(int state) {
                        TraceLog.log(Log.INFO, RadioConstants.TAG,
                                "AMM-App onEntertainmentMuteStateChanged"
                                        + "AMM-App mute state: " + state);
                        if (mLogUtility != null) {
                            mLogUtility.info(RadioServiceLogIds.AMM_MUTE_STATE,
                                    "AMM-App onEntertainmentMuteStateChanged"
                                    + "AMM-App mute state: " + state);
                        }
                        RadioCommonInfo.getInstance().setMuteState(state);
                        if (state == Constants.MuteState.ON) {
                            if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                                RadioServiceManager.getRadioServiceManagerInstance().cancelCurrentAnnouncement();
                            }
                        }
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
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "resultIgnoringVolumeChange Status"
                                + resultIgnoringVolumeChange);
                        if (mLogUtility != null) {
                            mLogUtility.info(RadioServiceLogIds.AMM_IGNORE_VOLUME_CHANGE_STATE,
                                    "resultIgnoringVolumeChange Status"
                                    + resultIgnoringVolumeChange);
                        }
                        if (resultIgnoringVolumeChange != null) {
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onResponse Status:"
                                    + resultIgnoringVolumeChange.statusVolumeGroup + " "
                                    + "VolumeGroup:" + resultIgnoringVolumeChange.volumeGroup);
                            RadioCommonInfo.getInstance()
                                    .setScanProgressOnGoing(resultIgnoringVolumeChange.statusVolumeGroup);
                        }
                        TraceLog.exitLog();
                    }
            };

    /**
     * Variable for keeping OnTAActionListener callback listener.
     */
    private AudioModeManager.OnTAActionListener mTaActionListener = new AudioModeManager.OnTAActionListener() {

        /**
         * @brief Response listener of onRequestTAAction.
         * @param audioSourceId : active audio source id.
         * @param action : audio action happened.
         * @param reasonInfo : reason information for the action.
         */
        @Override
        public void onRequestTAAction(int audioSourceId, int action, @NonNull AudioModeManager.ReasonInfo reasonInfo) {
            TraceLog.entryLog();
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_REQUEST_TA_ACTION,
                    new Integer[] {audioSourceId, action}, "mTaActionListener");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onRequestTAAction audioSourceId:" + audioSourceId
                    + " action:" + action + " reasonInfo:" + reasonInfo);
            RadioCommonInfo.getInstance().setAnnouncementPlayStatus(action);
            if (action == AudioModeManager.ACTION_START && mTaStart) {
                mTaStart = false;
                // Start the announcement and show the popup
                RadioFrameworkInterface.getInstance().tuneInterruptAnnouncement();
            } else if (action == AudioModeManager.ACTION_STOP) {
                mTaStart = false;
                // Close the announcement and add to ignore list
                RadioFrameworkInterface.getInstance().stopAnnouncement();
            } else if (action == AudioModeManager.ACTION_WAIT
                    && RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                mLogUtility.info(RadioServiceDabLogIds.ACTION_WAIT_PLAY_ANNOUNCEMENT, "onRequestTAAction ACTION_WAIT");
                TraceLog.log(Log.INFO, RadioConstants.TAG, "onRequestTAAction ACTION_WAIT");
                RadioFrameworkInterface.getInstance().showAnnouncementStatusBar();
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_DEFAULT_ELSE_CASE_LOG, "In else case,invalid action");
            }
            TraceLog.exitLog();
        }
    };

    /**
     *  Variable for keeping AudioModeManager.Callback instance.
     */
    private AudioModeManager.Callback<Integer> mLastAudioCallback = new AudioModeManager.Callback<Integer>() {
        /**
         * @brief AudioModeManager last audio callback response.
         * @param throwable : Instance of Throwable.
         * @param integer : Integer representing mode.
         */
        @Override
        public void onResponse(Throwable throwable, Integer integer) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioAudioManager mLastAudioCallback");
            mLogUtility.info(RadioServiceLogIds.RADIO_SRV_LAST_AUDIO_CALL_BACK, "RadioAudioManager mLastAudioCallback");
            RadioCommonInfo.getInstance().setBandAmm(integer);
        }
    };

    /**
     *@brief Default constructor.
     */
    private RadioAudioManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called for getting the RadioAudioManager instance.
     * @return RadioAudioManager : Return the RadioAudioManager instance.
     */
    public static synchronized RadioAudioManager getRadioAudioManagerInstance() {
        TraceLog.entryLog();
        if (sRadioAudioManager == null) {
            synchronized (RadioAudioManager.class) {
                if (sRadioAudioManager == null) {
                    sRadioAudioManager = new RadioAudioManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioAudioManager instance is not null");
        }
        TraceLog.exitLog();
        return sRadioAudioManager;
    }

    /**
     * @brief Method to initialize Media Audio Manager.
     * @param context : Application context.
     * @param audioManagerCallback : Callback for extended service connection.
     */
    public void init(Context context,
                     IAudioManagerRegisterCallback audioManagerCallback, ExtSrvManager extSrvManager) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_INIT);
        mAudioManagerRegisterCallback = audioManagerCallback;
        mExtSrvManager = extSrvManager;
        IBinder audioModeManager = mExtSrvManager.getService(Const.AUDIO_MODE_SERVICE);
        bindExtService(audioModeManager);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called to bind ExtendedMediaService.
     */
    public void bindExtService(IBinder audioModeManager) {
        TraceLog.entryLog();
        AudioModeManager.setBinder(audioModeManager);
        mAudioModeManager = AudioModeManager.getInstance();
        if (mAudioModeManager != null) {
            mAudioModeManager.registerOnEntertainmentMuteStateChangeListener(mRadioMuteStateListener);
            mAudioModeManager.requestLastAudio(mLastAudioCallback);
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_BIND_STATUS, "Connected");
            mAudioManagerRegisterCallback.connected();
            mAudioModeManager.registerAlertEventCallback(mOnAlertStateListener);
            mAudioModeManager.registerSignalSourceEventCallback(mOnSignalSourceStateListener);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_AUDIO_MANAGER);
            mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG,
                    "AMM-App AudioModeManager object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called to unregister events.
     */
    public void unregisterEvents() {
        mLogUtility.info(RadioServiceLogIds.UNREGISTER_AMM_EVENTS,
                "AMM-App unregisterEvents");
        if (mAudioModeManager != null) {
            if (mOnAlertStateListener != null) {
                mAudioModeManager.unregisterAlertEventCallback(mOnAlertStateListener);
            }
            if (mOnSignalSourceStateListener != null) {
                mAudioModeManager.unregisterSignalSourceEventCallback(mOnSignalSourceStateListener);
            }
        } else {
            mLogUtility.info(RadioServiceLogIds.UNREGISTER_AMM_OBJECT_NULL,
                    "AMM-App mAudioModeManager null");
        }
    }

    /**
     * @brief  Method is called to request the state of audio ie,mute on or mute off.
     * @return int : Returns the mute state either mute on or mute off.
     */
    public int requestRadioMuteState() {
        TraceLog.entryLog();
        int mute = RadioCommonInfo.getInstance().getMuteState();
        if (mute == Constants.MuteState.ON) {
            // Call to unmute the audio if it is muted.
            changeRadioMute(RadioConstants.RadioMuteState.MUTE_OFF);
        }
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "mute state request" + mute);
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_REQUEST_MUTE_STATE,
                "mute state request" + mute);
        TraceLog.exitLog();
        return mute;
    }

    /**
     * @brief Method is called to changing the audio mute state.
     * @param muteState : Mute state either mute on or mute off.
     */
    public void changeRadioMute(int muteState) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mLogUtility.warn(RadioServiceLogIds.RADIO_AUDIO_MNGR_CHANGE_MUTE_STATE, "State: " + muteState);
            mAudioModeManager.requestChangeEntertainmentMute(muteState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_AUDIO_MANAGER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for playing confirmation tone.
     * @param type : Type of tone to be played.
     */
    public void playConfirmationTone(int type) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_CONFIRMATION_TONE, type);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "playConfirmationTone " + type);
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
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "playAlert " + type);
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_PLAY_ALERT, "playAlert " + type);
        if (mAudioModeManager != null) {
            mAudioModeManager.playAlert(type);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method is called for disable volume change.
     */
    public void disableVolumeChange() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_DISABLE_VOLUME_CHANGE);
        if (mAudioModeManager != null) {
            mAudioModeManager.requestIgnoringVolumeChange(AudioModeManager.MUTE_ON,
                    AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method is called for enable volume change.
     */
    public void enableVolumeChange() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_ENABLE_VOLUME_CHANGE);
        if (mAudioModeManager != null) {
            mAudioModeManager.requestIgnoringVolumeChange(AudioModeManager.MUTE_OFF,
                    AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method is called to enable or disable volume change.
     * @param muteState : Mute state either mute on or mute off.
     * @param callback : Instance of AudioModeManager.ResultIgnoringVolumeChange.
     */
    public void requestIgnoringVolumeChange(int muteState,
                                            AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>
                                                    callback) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_RQST_IGNR_VOLUME_CHANGE, "Mute State: " + muteState);
        if (mAudioModeManager != null) {
            mAudioModeManager.requestIgnoringVolumeChange(muteState,
                    AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, callback);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for requesting TA start.
     * @param announcementId : Announcement Id.
     */
    public void requestTaStart(int announcementId) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_REQUEST_TA_START, announcementId);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement requestTAStart audioSourceId:" + announcementId);
            mTaStart = true;
            mAudioModeManager.requestTAStart(announcementId, mTaActionListener);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "requestTaStart AudioModeManager is null");
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_REQUEST_TA_START_IS_NULL,
                    "AudioModeManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for requesting TA end.
     * @param announcementId : Announcement Id.
     */
    public void requestTaEnd(int announcementId) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_REQUEST_TA_END, announcementId);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement requestTAEnd audioSourceId:" + announcementId);
            mAudioModeManager.requestTAEnd(announcementId, mTaActionListener);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "requestTaEnd AudioModeManager is null");
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_REQUEST_TA_END_IS_NULL,
                    "AudioModeManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for TA start actions.
     */
    public void taStartAction() {
        TraceLog.entryLog();
        RadioManager.ServiceId mServiceId = RadioFrameworkInterface.getInstance().getServiceId();
        if (mAudioModeManager != null && !RadioCommonInfo.getInstance()
                .isSameStation(mServiceId, RadioCommonInfo.getInstance().getActiveServiceId())) {
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_TA_START_ACTION, "taStartAction");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement StartAction");
            RadioFrameworkInterface.getInstance().announcementBandOff();
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_TA_START_ACTION_AUD_MNGR_NULL,
                    "AudioModeManager is null");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "TA start AudioModeManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for TA end actions.
     */
    public void taEndAction() {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_TA_END_ACTION, "taEndAction");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement EndAction");
            RadioFrameworkInterface.getInstance().tunePsStation();
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_TA_END_ACTION_AUD_MNGR_NULL,
                    "AudioModeManager is null");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "AudioModeManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check the announcement status.
     * @return boolean : Returns the announcement status.
     */
    public boolean isAnnouncementOngoing() {
        TraceLog.entryLog();
        boolean isAnnouncementOngoing = false;
        if ((mTaStart || RadioCommonInfo.getInstance().getAnnouncementPlayStatus()
                == AudioModeManager.ACTION_START) && RadioCommonInfo.getInstance().getAnnouncementStatus()) {
            isAnnouncementOngoing = true;
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MNGR_ANNOUNCEMENT_ONGOINING_STATUS,
                isAnnouncementOngoing);
        TraceLog.exitLog();
        return isAnnouncementOngoing;
    }

    /**
     * @brief Interface for audio manager init callback methods.
     */
    public interface IAudioManagerRegisterCallback {
        /**
         * @brief Service connected callback.
         */
        void connected();
    }
}
