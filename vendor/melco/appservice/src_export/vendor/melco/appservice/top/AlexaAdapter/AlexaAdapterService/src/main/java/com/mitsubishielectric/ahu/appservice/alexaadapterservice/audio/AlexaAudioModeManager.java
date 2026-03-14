/**
 * @file        AlexaAudioModeManager.java
 * Class used to communicate with AMM.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio;

import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AudioBufferManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import java.util.List;

/**
 * Class used to communicate with AMM.
 */

public class AlexaAudioModeManager {

    /**
     * Variable to store the single ton instance of audioModeManager.
     */
    private static AlexaAudioModeManager sAudioModeManager;

    /**
     * Variable for keeping audio mode manager init status
     */
    private boolean mIsInitialized = false;

    /**
     * Variable to store the object of {@link AudioModeManager}.
     */
    @Nullable
    private AudioModeManager mAudioModeManager;

    /**
     * Instance of Handler
     */
    private final Handler mHandler;

    /**
     * Variable to store the instance of LogDog
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of the audio focus change listener.
     */
    private IAlexaAudioListener mAlexaAudioListener;

    /**
     * Variable to store the value of audio source id.
     */
    private int mAudioSourceId = Constants.INVALID_VALUE;

    /**
     * Variable to store the value of alexa audio source action.
     */
    private boolean mIsAlexaSourceActive = false;

    /**
     * Variable to store the value of wuw enabled state.
     */
    private boolean mIsWuWEnabled = false;

    /**
     * Variable to identify source at startup(IGN ON).
     */
    private boolean mIsSwitchAtStartUp;

    /**
     * Variable to store the value of call active state.
     */
    private boolean mIsCallActive = Constants.CONST_FALSE;

    /**
     * Variable for keeping Entertainment Action Listener instance
     */
    private final AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener
            = (audioSourceIdReceived, action, reasonInfo) -> {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_ON_ENTERTAINMENT_ACTION,
                        new Integer[] {audioSourceIdReceived, action, reasonInfo.activeEntertainment});
                if (audioSourceIdReceived == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC
                        || audioSourceIdReceived == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR) {
                    if (mAlexaAudioListener != null) {
                        mAlexaAudioListener.onAudioFocusChange(convertAppSourceId(audioSourceIdReceived), action,
                                 reasonInfo.activeEntertainment, reasonInfo.reason);
                    }
                } else {
                    AlexaAdapterLog.log(Constants.TAG + " AlexaAudioModeManager", "audioSourceIdReceived : "
                            + audioSourceIdReceived + " action :" + action);
                }
            };

    /**
     * Instance of audio state listener.
     */
    private final AudioModeManager.OnAudioSourceStateListener mSourceStateListener
            = this::handleAudioSourceStateChane;

    /**
     * Instance of information action listener.
     */
    private final AudioModeManager.OnInformationActionListener mOnInformationActionListener
            = (audioSourceId, action, reasonInfo) -> {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_ON_INFORMATION_ACTION_LISTENER,
                        new Integer[]{audioSourceId, action});
                mAlexaAudioListener.onRequestInformationAction(convertAppSourceId(audioSourceId),
                        action);
            };

    /**
     * Variable to store audio mode manager binder runnable.
     */
    private final Runnable mCheckAudioModeManagerBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder audioModeManager = extSrvManager.getService(Const.AUDIO_MODE_SERVICE);
            setBinder(audioModeManager);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager extSrvManager object is null");
        }
    };

    /**
     * Variable to store the object of audio state listener.
     */
    private final AudioModeManager.OnEntertainmentMuteStateListener mMuteStateListener = muteState -> {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_ENTERTAINMENT_MUTE_STATE_LISTENER,
                muteState);
        if (mAlexaAudioListener != null) {
            mAlexaAudioListener.onMuteStateChange(muteState);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager onEntertainmentMuteStateChanged mute state listener null");
        }
    };

    /**
     * Variable to store the value of audio mic manager.
     */
    private final AlexaAudioMicManager mAlexaAudioMicManager = AlexaAudioMicManager.getInstance();

    /**
     * Variable to store the value of audio mic manager.
     */
    private final AlexaAudioSignalProcessManager mSignalProcessManager = AlexaAudioSignalProcessManager.getInstance();

    /**
     * Constructor for alexa audio mode manager.
     */
    private AlexaAudioModeManager() {
        mHandler = new Handler(Looper.getMainLooper());
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method to get the singleton object of {@link AlexaAudioModeManager}
     * @return singleton instance of {@link AlexaAudioModeManager}.
     */
    public static synchronized AlexaAudioModeManager getInstance() {
        if (sAudioModeManager == null) {
            sAudioModeManager = new AlexaAudioModeManager();
        }
        return sAudioModeManager;
    }

    /**
     * @brief method to set source switch identifier
     * @param atStartUp : parameter to identify source switch is forced or not.
     */
    public void setAtStartUp(boolean atStartUp) {
        mIsSwitchAtStartUp = atStartUp;
    }

    /**
     * Method to request audio source change request.
     * @param audioSource : audio source.
     */
    public void requestAudioSource(@AlexaAdapterManager.AudioSourceId int audioSource) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_REQUEST_AUDIO_SOURCE,
                audioSource);
        if (mAudioModeManager != null) {
            int audioSourceId = convertAudioSourceId(audioSource);
            if (audioSource == AlexaAdapterManager.MEDIA) {
                if (!isAlexaSourceActive()) {
                    switchToMediaSource(audioSourceId);
                } else {
                    AlexaAdapterServiceManager.getInstance()
                            .sendMediaAction();
                }
            } else if ((audioSource == AlexaAdapterManager.VOICE
                    || audioSource == AlexaAdapterManager.CALL)
                    && audioSourceId != mAudioSourceId) {
                startInterrupt(audioSourceId);
                mAlexaAudioMicManager.requestMic(audioSourceId);
            } else if (audioSource == AlexaAdapterManager.WUW) {
                mIsWuWEnabled = true;
            } else if (audioSource == AlexaAdapterManager.CALL_OUTGOING
                    || audioSource == AlexaAdapterManager.CALL_INCOMING) {
                startInterrupt(audioSourceId);
            } else {
                AlexaAdapterLog.log(Constants.TAG,
                        "AlexaAudioModeManager requestAudioSource event not handled "
                                + audioSource);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager requestAudioSource null");
        }
    }

    /**
     * Method for handing source switch to media.
     * @param audioSourceId : audio source id.
     */
    private void switchToMediaSource(int audioSourceId) {
        if (mAudioModeManager != null) {
            if (mIsSwitchAtStartUp) {
                mAudioModeManager.requestForceSourceChangeStart(audioSourceId,
                        mOnEntertainmentActionListener);
                setAtStartUp(false);
            } else {
                mAudioModeManager.requestSourceChangeStart(audioSourceId,
                        mOnEntertainmentActionListener);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager switchToMediaSource null");
        }
    }

    /**
     * Method to register the instance of audio source state.
     */
    public void registerAudioSourceStateListener() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_REGISTER_AUDIO_SOURCE_STATE_LISTENER);
        if (mAudioModeManager != null) {
            mAudioModeManager.registerOnAudioSourceStateListener(mSourceStateListener);
            List<AudioModeManager.AudioSourceStateInfo> sourceStateInfo = mAudioModeManager.getAudioSourceStateInfo();
            handleAudioSourceStateChane(sourceStateInfo);
            if (mAudioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR) {
                mAudioModeManager.startInterrupt(mAudioSourceId, mOnInformationActionListener);
                mAlexaAudioMicManager.requestMic(mAudioSourceId);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager registerAudioSourceStateListener");
        }
    }

    /**
     * Method to abandon the audio source change action.
     * @param source : source.
     */
    public void abandonAudioSource(int source) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_ABANDON_AUDIO_SOURCE, source);
        if (mAudioModeManager != null) {
            int sourceId = convertAudioSourceId(source);
            AlexaAdapterServiceManager serviceManager = AlexaAdapterServiceManager.getInstance();
            int micSource = serviceManager.getMicSource();
            if (mIsWuWEnabled && source == AlexaAdapterManager.WUW) {
                serviceManager.resetPreviousSavedSource(source);
                AudioBufferManager.getInstance().stopRecording();
                mIsWuWEnabled = false;
            } else if (source == AlexaAdapterManager.VOICE
                    || source == AlexaAdapterManager.CALL) {
                abandonCallVrSource(source, sourceId, micSource);
            } else if ((source == AlexaAdapterManager.CALL_OUTGOING
                    || source == AlexaAdapterManager.CALL_INCOMING) && sourceId == mAudioSourceId) {
                mAudioModeManager.stopInterrupt(sourceId, mOnInformationActionListener);
                mAudioSourceId = Constants.INVALID_VALUE;
            } else {
                AlexaAdapterLog.log(Constants.TAG,
                        "AlexaAudioModeManager requestAudioSource event not handled");
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager abandonAudioSource");
        }
    }

    /**
     * Method to set the binder information.
     * @param binder : binder object.
     */
    public void setBinder(IBinder binder) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_SET_BINDER);
        if (binder == null) {
            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager audio mode manager binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckAudioModeManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckAudioModeManagerBinderAction);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_SET_BINDER,
                    "AlexaAudioModeManager audio mode manager service binder is not null");
            AudioModeManager.setBinder(binder);
            mAudioModeManager = AudioModeManager.getInstance();
            mIsInitialized = true;
        }
    }

    /**
     * Method for initializing the audio mode manager.
     */
    public void init(IAlexaAudioListener iAlexaAudioListener) {
        mAlexaAudioListener = iAlexaAudioListener;
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_INIT);
        if (!mIsInitialized) {
            ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
            if (extSrvManager != null) {
                IBinder audioModeManager = extSrvManager.getService(Const.AUDIO_MODE_SERVICE);
                setBinder(audioModeManager);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaAudioModeManager extSrvManager object is null");
            }
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_AMM_INIT,
                    "AlexaAudioModeManager AMM already initialized...");
        }
    }

    /**
     * Method to handle wuv processing.
     */
    public void startWuwProcessing() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_START_WUW_PROCESSING);
        int source = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD;
        mAlexaAudioMicManager.setTransientState(source);
        mAlexaAudioMicManager.requestMic(source);
    }

    /**
     * Method to handle mute state listener.
     */
    public void registerOnMuteStateListener() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_REGISTER_MUTE_STATE_LISTENER);
        if (mAudioModeManager != null) {
            mAudioModeManager.registerOnEntertainmentMuteStateChangeListener(mMuteStateListener);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager registerOnMuteStateListener object null");
        }
    }

    /**
     * Method to unregister audio mode callbacks.
     */
    public void unRegisterCallbacks() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_UN_REGISTER_CALLBACKS);
        if (mAudioModeManager != null) {
            mAudioModeManager.unregisterOnEntertainmentMuteStateChangeListener(mMuteStateListener);
            mAudioModeManager.unregisterOnAudioSourceStateListener(mSourceStateListener);
            mAudioSourceId = Constants.INVALID_VALUE;
            mIsAlexaSourceActive = false;
            mIsCallActive = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioModeManager registerOnMuteStateListener object null");
        }
    }

    /**
     * Method to check if alexa source is active or not.
     * @param action : source action.
     */
    public void updateAlexaSourceStatus(int action) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_UPDATE_ALEXA_SOURCE_STATUS, action);
        if (action == AlexaAdapterManager.ACTION_START) {
            mIsAlexaSourceActive = true;
        } else if (action == AlexaAdapterManager.ACTION_STOP) {
            mIsAlexaSourceActive = false;
        } else {
            AlexaAdapterLog.log(Constants.TAG,
                    "AlexaAudioModeManager : updateAlexaSourceStatus event not handled");
        }
    }

    /**
     * Method to check if alexa vr is active or not.
     * @return true if alexa vr is active.
     */
    public boolean isAlexaVrActive() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_IS_ALEXA_SSESSION_ACTIVE, mAudioSourceId);
        return mAudioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
    }

    /**
     * Method to check if tom tom vr is active or not.
     * @return true if alexa vr is active.
     */
    public boolean isTomTomVrActive() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_IS_TOM_TOM_VR_ACTIVE, mAudioSourceId);
        return mAudioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR;
    }

    /**
     * Method to check if  alexa media source is active or not.
     * @return alexa source status.
     */
    public boolean isAlexaSourceActive() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_IS_ALEXA_MUSIC_ACTIVE, mIsAlexaSourceActive);
        return mIsAlexaSourceActive;
    }

    /**
     * Method to get the value of the wuw state.
     * @return boolean status.
     */
    public boolean isIsWuWEnabled() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_IS_WUW_ACTIVE, mIsWuWEnabled);
        return mIsWuWEnabled;
    }

    /**
     * Method to get the value of the call state.
     * @return boolean status.
     */
    public boolean isCallActive() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_IS_CALL_ACTIVE, mIsCallActive);
        return mIsCallActive;
    }

    /**
     * Method to reset WUW state.
     */
    public void resetWuwState() {
        mIsWuWEnabled = false;
    }

    /**
     * Method to switch source on startup.
     */
    public void switchSourceOnStartup() {
        if (mAudioModeManager != null) {
            mAudioModeManager.requestLastAudio((throwable, integer) -> {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_LAST_MEDIA_SOURCE_ID, integer);
                if (integer == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC) {
                    AlexaAdapterServiceManager.getInstance()
                            .play();
                    requestAudioSource(AlexaAdapterManager.MEDIA);
                }
            });
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_AMM_INIT,
                    "AlexaAudioModeManager startInterrupt");
        }
    }

    /**
     * Method to convert alexa source id to amm source id.
     * @param audioSource : source id.
     */
    public int convertAudioSourceId(int audioSource) {
        int audioSourceId = AlexaAdapterManager.WUW;
        switch (audioSource) {
            case AlexaAdapterManager.MEDIA:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC;
                break;
            case AlexaAdapterManager.CALL:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL;
                break;
            case AlexaAdapterManager.CALL_OUTGOING:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;
                break;
            case AlexaAdapterManager.CALL_INCOMING:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE;
                break;
            case AlexaAdapterManager.WUW:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD;
                break;
            case AlexaAdapterManager.VOICE:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
                break;
            default:
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_CONVERT_AUDIO_SOURCE_ID,
                        "AMM Invalid id");
                break;
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_CONVERT_AUDIO_SOURCE_ID,
                "AMM source id" + audioSourceId);
        return audioSourceId;
    }

    /**
     * Method to convert amm source id to alexa source id.
     * @param audioSource : source id.
     */
    private int convertAppSourceId(int audioSource) {
        int audioSourceId = Constants.INVALID_VALUE;
        switch (audioSource) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC:
                audioSourceId = AlexaAdapterManager.MEDIA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
                audioSourceId = AlexaAdapterManager.CALL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                audioSourceId = AlexaAdapterManager.CALL_OUTGOING;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
                audioSourceId = AlexaAdapterManager.CALL_INCOMING;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD:
                audioSourceId = AlexaAdapterManager.WUW;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                audioSourceId = AlexaAdapterManager.VOICE;
                break;
            default:
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_CONVERT_AUDIO_SOURCE_ID,
                        "alexa Invalid id");
                break;
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_CONVERT_AUDIO_SOURCE_ID,
                "alexa source id" + audioSourceId);
        return audioSourceId;
    }

    /**
     * Method to start the amm processing.
     * @param audioSourceId : audio source id.
     */
    private void startInterrupt(int audioSourceId) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_START_INTERRUPT, audioSourceId);
        if (mAudioModeManager != null) {
            mAudioModeManager.startInterrupt(audioSourceId, mOnInformationActionListener);
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_AMM_INIT,
                    "AlexaAudioModeManager startInterrupt");
        }
    }

    /**
     * Method to handle the current source state list.
     * @param sourceStateInfoList : source state info.
     */
    private void handleAudioSourceStateChane(List<AudioModeManager.AudioSourceStateInfo> sourceStateInfoList) {
        for (AudioModeManager.AudioSourceStateInfo audioSourceStateInfo : sourceStateInfoList) {
            if (audioSourceStateInfo != null) {
                int audioSourceId = audioSourceStateInfo.audioSourceId;
                String message = "AudioSourceStateInfo{" + "audioSourceId="
                        + audioSourceId + ", audioSourceState="
                        + audioSourceStateInfo.audioSourceState + ", audioSourceType="
                        + audioSourceStateInfo.audioSourceType + ", reason=" + audioSourceStateInfo.reason
                        + ", priorityType=" + audioSourceStateInfo.priorityType + '}';
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR,
                        message);
                if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR
                        || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR
                        || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL
                        || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE
                        || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE) {
                    if (audioSourceStateInfo.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                        mAudioSourceId = audioSourceId;
                        break;
                    }
                } else {
                    mAudioSourceId = audioSourceId;
                }
            }
        }
        handleCallActiveState(sourceStateInfoList);
    }

    /**
     * Method to check if phone call is active or not.
     * @param sourceStateInfoList : audio source state info.
     */
    private void handleCallActiveState(List<AudioModeManager.AudioSourceStateInfo> sourceStateInfoList) {
        for (AudioModeManager.AudioSourceStateInfo audioSourceStateInfo : sourceStateInfoList) {
            if (audioSourceStateInfo != null) {
                int audioSourceState = audioSourceStateInfo.audioSourceState;
                if (audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                    int priorityType = audioSourceStateInfo.priorityType;
                    checkIfCallIsActive(priorityType);
                }
                if (audioSourceStateInfo.audioSourceType == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT
                        && audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                    break;
                }
            }
        }
    }

    /**
     * Method to check whether a call is active not.
     * @param priorityType : priority type.
     */
    private void checkIfCallIsActive(int priorityType) {
        if (priorityType == AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT
                && mIsCallActive) {
            mIsCallActive = Constants.CONST_FALSE;
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_AUD_SOURCE_STATE_CALL_STATE,
                    mIsCallActive);
        } else if (priorityType == AudioModeManager.PRIORITY_TYPE_HFP
                && !mIsCallActive) {
            mIsCallActive = Constants.CONST_TRUE;
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MGR_AUD_SOURCE_STATE_CALL_STATE,
                    mIsCallActive);
        } else {
            AlexaAdapterLog.log("AudioModeManager", "call active event not handled");
        }
    }

    /**
     * Method to abandon call and vr source.
     * @param source : source.
     * @param sourceId sourceId for amm
     * @param micSource : current mic source.
     */
    private void abandonCallVrSource(int source, int sourceId, int micSource) {
        if (mAudioModeManager != null) {
            try {
                mAudioModeManager.stopInterrupt(sourceId, mOnInformationActionListener);
            } catch (IllegalStateException e) {
                //exception
            }
            if (micSource == source) {
                AudioBufferManager.getInstance().stopRecording();
            }
            mSignalProcessManager.stopSignalProcessing();
            AlexaAdapterServiceManager serviceManager = AlexaAdapterServiceManager.getInstance();
            if (micSource == source) {
                serviceManager.resetMicSource();
                mAlexaAudioMicManager.releaseMic(sourceId);
            }
            serviceManager.resetPreviousSavedSource(source);
            mAudioSourceId = Constants.INVALID_VALUE;
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_RELEASE_AUDIO_OUTPUT, source);
        }
    }

    /**
     * releaseAudioOutput depends on alexa status value
     *
     * @param audioMicSource : audioMicSource
     */
    public void releaseAudioOutput(int audioMicSource) {
        AlexaAdapterServiceManager serviceManager = AlexaAdapterServiceManager.getInstance();
        serviceManager.resetMicSource();
        int source = convertAudioSourceId(audioMicSource);
        mAlexaAudioMicManager.releaseMic(source);
        if (mAudioModeManager != null) {
            try {
                mAudioModeManager.stopInterrupt(source, mOnInformationActionListener);
            } catch (IllegalStateException e) {
                // illegal state exception.
            }
        }
    }


    /**
     * Interface to handle audio focus change events.
     */
    public interface IAlexaAudioListener {
        /**
         * Call back event to handle audio focus change
         * @param audioSourceIdReceived : received audio source Id
         * @param action : action
         * @param activeEntertainment : active entertainment source
         * @param reason : active entertainment source
         */
        void onAudioFocusChange(int audioSourceIdReceived, int action,
                                int activeEntertainment, int reason);

        /**
         * Method to handle mute state change events.
         * @param muteState : mute state.
         */
        void onMuteStateChange(int muteState);

        /**
         * Method to handle audio source change action.
         * @param audioSourceId : audio source id.
         * @param action : action.
         */
        void onRequestInformationAction(int audioSourceId, int action);
    }
}
