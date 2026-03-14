package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions;

import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.speech.tts.TextToSpeech;
import android.support.annotation.NonNull;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.R;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.ICommandSetup;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.IHandleCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.AudioSourceUtil;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.ServiceConnector;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.io.Closeable;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AudioModeActions implements ICommandSetup, Closeable {
    // All differences between R1L(gen2) and HAC are above this comment
    // The corresponding sources should be identical below

    private static final String MUSIC_RES_PATH =
            "android.resource://com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest/";

    public interface Callback<V> {
        void onResponse(Throwable e, V value);
    }

    private static final String LOG_TAG = AudioModeActions.class.getSimpleName();
    private static final String MEASURE_TAG = "AudioModeManagerTimeMeasure";

    private String mCrash = "None";

    private Map<Integer, MediaPlayerInfo> mMediaPlayers = new HashMap<>();

    private final ServiceConnector mServiceConnector;
    private AudioManager mAudioManager;

    private AudioFocusRequest[][] mAudioFocusRequestArr;

    private int mInfoSampleRateId;
    private int mVolumeGroup;
    private int mVolumeLevel;
    private int mFocusUsage;
    private int mFocusRequestType;

    private long mStartTime;

    public AudioModeActions(ServiceConnector serviceConnector) {
        mServiceConnector = serviceConnector;
        mServiceConnector.registerDelayConstructor(this::onServicesConnected);
    }

    private void onServicesConnected() {
        mAudioManager = mServiceConnector.getAudioManager();
        onAudioModeManagerConnected();
    }

    public void releaseMediaPlayers() {
        Log.d(LOG_TAG, "Releasing media players");
        for (Map.Entry<Integer, MediaPlayerInfo> playerEntry : mMediaPlayers.entrySet()) {
            playerEntry.getValue().unregister();
        }
    }

    private void fail(String listener) {
        if (mCrash.equals(listener) || mCrash.equals("All listeners")) {
            Log.e(LOG_TAG, listener + " crash!");
            throw new RuntimeException("Listener " + listener + " is crashed");
        }
    }

    private AudioModeManager.OnTAActionListener mOnTAActionListener =
            new AudioModeManager.OnTAActionListener() {

                @Override
                public void onRequestTAAction(int audioSourceId, int action,
                        @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                    Log.d(LOG_TAG,
                            "onRequestTAAction pid - " + Thread.currentThread().getId()
                                    + "  audioSourceId:  " + audioSourceId + "  Action: " + action
                                    + ": " + getActionString(action) + " Reason Info: "
                                    + getReasonInfoString(reasonInfo));
                    fail("OnTAActionListener");
                }
            };

    private AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener =
            new AudioModeManager.OnEntertainmentActionListener() {

                @Override
                public void onRequestEntertainmentAction(int audioSourceId, int action,
                        @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                    Log.d(LOG_TAG,
                            "onRequestEntertainmentAction pid - " + Thread.currentThread().getId()
                                    + "  audioSourceId:  " + audioSourceId + "  Action: " + action
                                    + " (" + getActionString(action) + ")" + " Reason Info: "
                                    + getReasonInfoString(reasonInfo));

                    MediaPlayerInfo player = mMediaPlayers.get(audioSourceId);
                    if (player == null) {
                        if (action == AudioModeManager.ACTION_START) {
                            player = new MediaPlayerInfo(audioSourceId);
                            mMediaPlayers.put(audioSourceId, player);
                        }
                        else {
                            Log.e(LOG_TAG, "Broken entertainment player sequence."
                                    + " MediaPlayer didn't prepare");
                            fail("OnEntertainmentActionListener");
                            return;
                        }
                    }
                    switch (action) {
                        case AudioModeManager.ACTION_START:
                            Log.d(LOG_TAG, "Entertainment start");
                            player.register();
                            break;
                        case AudioModeManager.ACTION_PAUSE:
                            Log.d(LOG_TAG, "Entertainment pause");
                            player.pause();
                            break;
                        case AudioModeManager.ACTION_STOP:
                            Log.d(LOG_TAG, "Entertainment stop");
                            player.stop();
                            break;
                        case AudioModeManager.ACTION_WAIT:
                            Log.d(LOG_TAG, "Entertainment wait");
                            break;
                        case AudioModeManager.ACTION_RESUME:
                            Log.d(LOG_TAG, "Entertainment resume");
                            player.start();
                            break;
                        case AudioModeManager.ACTION_DENY:
                            Log.d(LOG_TAG, "Entertainment deny");
                            player.stop();
                            break;
                        default:
                            Log.e(LOG_TAG, "Unable to recognize entertainment comand");
                    }
                    fail("OnEntertainmentActionListener");
                }
            };

    private AudioModeManager.OnInformationActionListener mOnInformationActionListener =
            new AudioModeManager.OnInformationActionListener() {

                @Override
                public void onRequestInformationAction(int audioSourceId, int action,
                        @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                    if (action == AudioModeManager.ACTION_START) {
                        long now = System.currentTimeMillis();
                        Log.d(MEASURE_TAG,
                                String.format("Start interrupt took %d ms", now - mStartTime));
                    }

                    Log.d(LOG_TAG,
                            "onRequestInformationAction pid - " + Thread.currentThread().getId()
                                    + "  audioSourceId:  " + audioSourceId + "  Action: " + action
                                    + " (" + getActionString(action) + ")" + " Reason Info: "
                                    + getReasonInfoString(reasonInfo));

                    MediaPlayerInfo player = mMediaPlayers.get(audioSourceId);
                    if (player == null) {
                        if (action == AudioModeManager.ACTION_START) {
                            player = new MediaPlayerInfo(audioSourceId);
                            mMediaPlayers.put(audioSourceId, player);
                        }
                        else {
                            Log.e(LOG_TAG, "Broken info player sequence"
                                    + " MediaPlayer didn't prepare");
                            fail("OnInformationActionListener");
                            return;
                        }
                    }
                    switch (action) {
                        case AudioModeManager.ACTION_START:
                            player.register();
                            break;
                        case AudioModeManager.ACTION_PAUSE:
                            Log.d(LOG_TAG, "Info pause");
                            player.pause();
                            break;
                        case AudioModeManager.ACTION_STOP:
                            Log.d(LOG_TAG, "Info stop");
                            player.stop();
                            break;
                        case AudioModeManager.ACTION_WAIT:
                            Log.d(LOG_TAG, "Info wait");
                            break;
                        case AudioModeManager.ACTION_RESUME:
                            Log.d(LOG_TAG, "Info resume");
                            player.start();
                            break;
                        case AudioModeManager.ACTION_DENY:
                            Log.d(LOG_TAG, "Info deny");
                            player.stop();
                            break;
                        default:
                            Log.e(LOG_TAG, "Unable to recognize entertainment comand");
                    }
                    fail("OnInformationActionListener");
                }
            };
    private AudioModeManager.OnEntertainmentMuteStateListener mOnEntertainmentMuteStateListener =
            new AudioModeManager.OnEntertainmentMuteStateListener() {
                @Override
                public void onEntertainmentMuteStateChanged(int muteState) {
                    Log.d(LOG_TAG, "onEntertainmentMuteStateChanged : " + muteState);
                    if (muteState == 1) {
                        mMediaPlayers.forEach((k,v) -> v.muteEntertainment());
                        Log.d(LOG_TAG, "Entertainment muted");
                    } else {
                        mMediaPlayers.forEach((k,v) -> v.unmuteEntertainment());
                        Log.d(LOG_TAG, "Entertainment unmuted");
                    }
                    fail("OnEntertainmentMuteStateListener");
                }
            };

    private AudioModeManager.OnVolumeStateListener mOnVolumeStateListener =
            new AudioModeManager.OnVolumeStateListener() {
                @Override
                public void onVolumeStateChanged(@AudioModeManager.VolumeGroup int volumeGroup,
                        int volumeLevel,
                        boolean changedByUser) {
                    Log.d(LOG_TAG,
                            "onVolumeStateChanged : volumeGroup:" + volumeGroup + " volumeLevel:"
                                    + volumeLevel + " changedByUser:" + changedByUser);
//                    editTextVolumeSeek.setProgress(volumeLevel); //TODO call fragment
                    fail("OnVolumeStateListener");
                }
            };

    private AudioModeManager.OnVolumeExtendedStateListener mOnVolumeExtendedStateListener =
            new AudioModeManager.OnVolumeExtendedStateListener() {
                @Override
                public void onVolumeStateChanged(@AudioModeManager.VolumeGroup int volumeGroup,
                                                 int volumeLevel, int reason, int volumeLimitStatus) {
                    Log.d(LOG_TAG, "onVolumeExtendedStateChanged : volumeGroup:" + volumeGroup
                            + " volumeLevel:" + volumeLevel + " reason:" + reason
                            + " KeySenseVolumeLimitStatus:" + volumeLimitStatus);
//                    editTextVolumeSeek.setProgress(volumeLevel);
                    fail("OnVolumeExtendedStateListener");
                }
            };

    private AudioModeManager.OnAudioSourceStateListener mOnAudioSourceStateListener =
            new AudioModeManager.OnAudioSourceStateListener() {
                @Override
                public void onAudioSourceStateChanged(
                        @NonNull List<AudioModeManager.AudioSourceStateInfo> list) {
                    Log.d(LOG_TAG, "onAudioSourceStateChanged callback.");
                    for (AudioModeManager.AudioSourceStateInfo info : list) {
                        Log.d(LOG_TAG, "Source info: " + getAudioSourceStateString(info));
                    }

                    fail("OnAudioSourceStateListener");
                }
            };

    private AudioModeManager.OnRingtoneMuteStateListener mOnRingtoneMuteStateListener =
            new AudioModeManager.OnRingtoneMuteStateListener() {
                @Override
                public void onMuteStateRingtoneChanged(int muteState) {
                    Log.d(LOG_TAG, "onMuteStateRingtoneChanged : " + muteState);
                    fail("OnRingtoneMuteStateListener");
                }
            };

    private AudioModeManager.OnSignalSourceStateListener mOnSignalSourceStateListener =
            new AudioModeManager.OnSignalSourceStateListener() {
                @Override
                public void onSignalSourceChanged(int signalSourceStatus) {
                    Log.d(LOG_TAG, "onSignalSourceChanged : " + signalSourceStatus);
                    fail("OnSignalSourceStateListener");
                }
            };

    private AudioModeManager.Callback<Void> mOnChangeSettingsListener =
            new AudioModeManager.Callback<Void>() {
                @Override
                public void onResponse(Throwable throwable, Void aVoid) {
                    if (throwable == null) {
                        Log.d(LOG_TAG, "Audio setting changed");
                    } else {
                        Log.e(LOG_TAG, "Error on changing audio setting");
                    }
                    fail("mOnChangeSettingsListener");
                }
            };

    private AudioModeManager.Callback<AudioModeManager.AudioSettings> mOnRequestSettingsListener =
            new AudioModeManager.Callback<AudioModeManager.AudioSettings>() {
                @Override
                public void onResponse(Throwable throwable,
                                       AudioModeManager.AudioSettings audioSettings) {
                    if (throwable == null) {
                        printAudioSettings("Requested", audioSettings);
                    } else {
                        Log.e(LOG_TAG, "Error on getting audio settings");
                    }
                    fail("mOnRequestSettingsListener");
                }
            };

    private AudioModeManager.OnAudioSettingsChangedListener mOnAudioSettingsChangedListener =
            new AudioModeManager.OnAudioSettingsChangedListener() {
                @Override
                public void onAudioSettingsChanged(AudioModeManager.AudioSettings audioSettings) {
                    printAudioSettings("Changed", audioSettings);
                    fail("mOnRequestSettingsListener");
                }
            };

    private void printAudioSettings(String title, AudioModeManager.AudioSettings audioSettings) {
        Log.d(LOG_TAG, title + " Audio settings. Fade: " + audioSettings.fade +
                ", Balance: " + audioSettings.balance +
                ", Bass: " + audioSettings.equalizerBass +
                ", Mid: " + audioSettings.equalizerMid +
                ", Treble: " + audioSettings.equalizerTreble +
                ", Speed adjusted volume: " + audioSettings.speedAdjustedVolumeLevel
                +
                ", Surround sound: " + audioSettings.surroundSoundEnabled +
                ", Loudness: " + audioSettings.loudnessEnabled +
                ", Aux volume offset: " + audioSettings.auxVolumeOffset);

    }

    private AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>
            mResultIgnoringVolumeChangeListener =
            new AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>() {

                @Override
                public void onResponse(Throwable throwable,
                        AudioModeManager.ResultIgnoringVolumeChange resultIgnoringVolumeChange) {
                    if (throwable == null) {
                        Log.d(LOG_TAG, "Result Ignoring Volume Change. Volume group: "
                                + resultIgnoringVolumeChange.volumeGroup +
                                ", Ignore state: " + resultIgnoringVolumeChange.statusVolumeGroup);
                    } else {
                        Log.e(LOG_TAG, "Error on getting result ignoring volume change");
                    }
                    fail("mResultIgnoringVolumeChangeListener");
                }
            };

    private AudioManager.OnAudioFocusChangeListener mOnAudioFocusChangeListener =
            new AudioManager.OnAudioFocusChangeListener() {
                public void onAudioFocusChange(int focusChange) {
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
                        Log.d(LOG_TAG, "onAudioFocusChange. Reason: LOSS");
                    } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        Log.d(LOG_TAG, "onAudioFocusChange. Reason: LOSS_TRANSIENT");
                    } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
                        Log.d(LOG_TAG, "onAudioFocusChange. Reason: LOSS_TRANSIENT_CAN_DUCK");
                    } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {
                        Log.d(LOG_TAG, "onAudioFocusChange. Reason: GAIN");
                    }
                    fail("mOnAudioFocusChangeListener");
                }
            };

    private AudioModeManager.OnAlertStateListener mOnAlertStateListener =
            new AudioModeManager.OnAlertStateListener() {
                @Override
                public void onAlertChanged(int i) {
                    String res;
                    switch (i) {
                        case AudioModeManager.SYSSOUND_ACTIVE:
                            res = "Active";
                            break;
                        case AudioModeManager.SYSSOUND_DEACTIVE:
                            res = "Deactive";
                            break;
                        default:
                            Log.e(LOG_TAG, "AlertStateListener: error unknown result");
                            return;
                    }
                    Log.d(LOG_TAG, "AlertStateListener : " + res);
                }
            };

    private AudioModeManager.OnConfirmationToneStateListener mOnConfirmationToneStateListener =
            new AudioModeManager.OnConfirmationToneStateListener() {
                @Override
                public void onConfirmationToneChanged(int i) {
                    String res;
                    switch (i) {
                        case AudioModeManager.SYSSOUND_ACTIVE:
                            res = "Active";
                            break;
                        case AudioModeManager.SYSSOUND_DEACTIVE:
                            res = "Deactive";
                            break;
                        default:
                            Log.e(LOG_TAG, "ConfirmationToneStateListener: error unknown result");
                            return;
                    }
                    Log.d(LOG_TAG, "ConfirmationToneStateListener : " + res);
                }
            };

    private void onAudioModeManagerConnected() {
        Log.d(LOG_TAG, "on AudioModeManager connected callback.");

        AudioModeManager audioModeManager = AudioModeManager.getInstance();

        audioModeManager.registerOnVolumeChangeListener(mOnVolumeStateListener);
        audioModeManager.registerOnVolumeChangeListener(mOnVolumeExtendedStateListener);
        audioModeManager.registerOnEntertainmentMuteStateChangeListener(
                mOnEntertainmentMuteStateListener);
        audioModeManager.registerOnAudioSourceStateListener(mOnAudioSourceStateListener);
        audioModeManager.registerOnRingtoneMuteStateListener(mOnRingtoneMuteStateListener);
        audioModeManager.registerSignalSourceEventCallback(mOnSignalSourceStateListener);
        audioModeManager.registerAlertEventCallback(mOnAlertStateListener);
        audioModeManager.registerConfirmationToneEventCallback(mOnConfirmationToneStateListener);
        audioModeManager.registerOnAudioSettingsChangedListener(mOnAudioSettingsChangedListener);
    }

    private class MediaPlayerInfo implements MediaPlayer.OnCompletionListener {
        private MediaPlayer mMediaPlayer;
        private final int mAudioSourceId;
        private boolean mPrepared;
        private boolean mMuted;
        private boolean mIsEntertainment;

        public MediaPlayerInfo(int audioSourceId) {
            mAudioSourceId = audioSourceId;
            mMediaPlayer = new MediaPlayer();
            mMediaPlayer.setOnCompletionListener(this);
            mIsEntertainment = AudioSourceUtil.getPriorityTypeForId(audioSourceId)
                    == AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
        }

        public void register() {
            unregister();

            try {
                mMediaPlayer.setAudioAttributes(
                        AudioModeManager.getInstance().getAudioAttributes(mAudioSourceId));
            } catch (IllegalArgumentException e) {
                Log.e(LOG_TAG, "Fail to set audio attributes with exception: " + e.getMessage());
                return;
            }

            try {
                mMediaPlayer.setDataSource(mServiceConnector.getApplicationContext(),
                        getMediaUri());
            } catch (Exception e) {
                Log.e(LOG_TAG, "There is some problem with data sources in MediaPlayer: "
                        + e.getMessage());
                return;
            }
            try {
                mMediaPlayer.prepare();
                mPrepared = true;
            } catch (IOException e) {
                Log.e(LOG_TAG, "Cant prepare media player");
            }

            Log.d(LOG_TAG, getTypeName() + " player prepared. Starting...");

            mMediaPlayer.start();
        }

        public void unregister() {
            if (mPrepared) {
                if (mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
                mMediaPlayer.reset();
            }
        }

        public void start() {
            if (mPrepared && !mMediaPlayer.isPlaying()) {
                mMediaPlayer.start();
            }
        }

        public void pause() {
            if (mPrepared && mMediaPlayer.isPlaying()) {
                mMediaPlayer.pause();
            }
        }

        public void stop() {
            if (mPrepared && mMediaPlayer.isPlaying()) {
                mMediaPlayer.stop();
            }
        }

        private void muteEntertainment() {
            if (!mMuted) {
                if (mIsEntertainment) {
                    mMediaPlayer.pause();
                }
                mMuted = true;
            }
        }

        private void unmuteEntertainment() {
            if (mMuted) {
                if (mIsEntertainment) {
                    mMediaPlayer.start();
                }
                mMuted = false;
            }
        }

        @Override
        public void onCompletion(MediaPlayer mediaPlayer) {
            if (mIsEntertainment) mMediaPlayer.start();
        }

        private String getTypeName() {
            return mIsEntertainment ? "Entertainment" : "Information";
        }

        private Uri getMediaUri() {
            Uri uri = null;

            if (mIsEntertainment) {
                uri = Uri.parse(MUSIC_RES_PATH + R.raw.acdc);
            }
            else {
                switch (mInfoSampleRateId) {
                    case 0:
                        uri = Uri.parse(MUSIC_RES_PATH + R.raw.pda16k);
                        break;
                    case 1:
                        uri = Uri.parse(MUSIC_RES_PATH + R.raw.pda24k);
                        break;
                    case 2:
                    default:
                        uri = Uri.parse(MUSIC_RES_PATH + R.raw.pda48k);
                        break;
                }
            }
            return uri;
        }
    }

    private String getActionString(int action) {
        String returnAction = "Unknown";
        switch (action) {
            case AudioModeManager.ACTION_START:
                returnAction = "Start";
                break;
            case AudioModeManager.ACTION_PAUSE:
                returnAction = "Pause";
                break;
            case AudioModeManager.ACTION_STOP:
                returnAction = "Stop";
                break;
            case AudioModeManager.ACTION_WAIT:
                returnAction = "Wait";
                break;
            case AudioModeManager.ACTION_RESUME:
                returnAction = "Resume";
                break;
            case AudioModeManager.ACTION_DENY:
                returnAction = "Deny";
                break;
            default:
                Log.e(LOG_TAG, "ERROR ACTION!");
        }
        return returnAction;
    }

    private String getSourceStateString(int sourceState) {
        String returnState = "Unknown";
        switch (sourceState) {
            case AudioModeManager.AUDIOSOURCE_STATE_PLAY:
                returnState = "Play";
                break;
            case AudioModeManager.AUDIOSOURCE_STATE_PAUSE:
                returnState = "Pause";
                break;
            case AudioModeManager.AUDIOSOURCE_STATE_WAIT:
                returnState = "Wait";
                break;
            default:
                Log.e(LOG_TAG, "ERROR STATE!");
        }
        return returnState;
    }

    private String getSourceTypeString(int sourceType) {
        String returnType = "Unknown";
        switch (sourceType) {
            case AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT:
                returnType = "Entertainment";
                break;
            case AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION:
                returnType = "Information";
                break;
            case AudioModeManager.AUDIOSOURCE_TYPE_SIGNAL_SOURCE:
                returnType = "Signal Source";
                break;
            case AudioModeManager.AUDIOSOURCE_TYPE_ALERT:
                returnType = "Entertainment and Information Alert";
                break;
            case AudioModeManager.AUDIOSOURCE_TYPE_CONFIRMATION_TONE:
                returnType = "Confirmation Tone";
                break;
            default:
                Log.e(LOG_TAG, "ERROR TYPE!");
        }
        return returnType;
    }

    private String getPriorityTypeString(int priorityType) {
        String returnType = "Unknown";
        switch (priorityType) {
            case AudioModeManager.PRIORITY_TYPE_ECALL:
                returnType = "Ecall";
                break;
            case AudioModeManager.PRIORITY_TYPE_VR:
                returnType = "VR";
                break;
            case AudioModeManager.PRIORITY_TYPE_HFP:
                returnType = "HFP";
                break;
            case AudioModeManager.PRIORITY_TYPE_NAV:
                returnType = "Navi";
                break;
            case AudioModeManager.PRIORITY_TYPE_APP_TTS:
                returnType = "TTS";
                break;
            case AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT:
                returnType = "Entertainment";
                break;
            default:
                Log.e(LOG_TAG, "ERROR PRIORITY TYPE!");
        }
        return returnType;
    }

    private String getReasonString(int reason) {
        String returnReason = "Unknown";
        switch (reason) {
            case AudioModeManager.REASON_SOURCE_CHANGE:
                returnReason = "Source Change";
                break;
            case AudioModeManager.REASON_INTERRUPT:
                returnReason = "Interrupt";
                break;
            case AudioModeManager.REASON_SHUTDOWN:
                returnReason = "Shutdown";
                break;
            case AudioModeManager.REASON_AUDIOMODE:
                returnReason = "AudioMode";
                break;
            default:
                Log.e(LOG_TAG, "ERROR REASON!");
        }
        return returnReason;
    }

    private String getAudioSourceStateString(AudioModeManager.AudioSourceStateInfo info) {
        return "id: " + info.audioSourceId +
                " state: " + info.audioSourceState +
                " (" + getSourceStateString(info.audioSourceState) + ")," +
                " type: " + info.audioSourceType +
                " (" + getSourceTypeString(info.audioSourceType) + ")," +
                " priority type: " + info.priorityType +
                " (" + getPriorityTypeString(info.priorityType) + ")," +
                " reason: " + info.reason +
                " (" + getReasonString(info.reason) + ")," +
                " isTA: <N/A>";// + info.isTA; // TODO add isTA when the change is merged to HAC
    }

    private String getReasonInfoString(AudioModeManager.ReasonInfo reasonInfo) {

        return "Reason: " + getReasonString(reasonInfo.reason) +
                " Active Entertainment source: " + reasonInfo.activeEntertainment +
                " Active Information sources: " + Arrays.toString(reasonInfo.activeInformations);
    }

    private String getAudioModeStateString(int mode) {
        switch (mode) {
            case AudioModeManager.AUDIO_MODE_OFF:
                return "OFF";
            case AudioModeManager.AUDIO_MODE_ON:
                return "ON";
            case AudioModeManager.AUDIO_MODE_ON_NOT_START_ENTERTAINMENT:
                return "ON (Not Ent)";
            default:
                return null;
        }
    }

    private String getMuteSettingString(int mute) {
        switch (mute) {
            case AudioModeManager.MUTE_OFF:
                return "OFF";
            case AudioModeManager.MUTE_ON:
                return "ON";
            case AudioModeManager.MUTE_TOGGLE:
                return "TOGGLE";
            default:
                return null;
        }
    }

    private String getAudioSettingIdString(int audioSettingId) {
        switch (audioSettingId) {
            case AudioModeManager.AUDIO_SETTING_FADE:
                return "Fade";
            case AudioModeManager.AUDIO_SETTING_BALANCE:
                return "Balance";
            case AudioModeManager.AUDIO_SETTING_EQ_BASS:
                return "Bass";
            case AudioModeManager.AUDIO_SETTING_EQ_MID:
                return "Mid";
            case AudioModeManager.AUDIO_SETTING_EQ_TREBLE:
                return "Treble";
            case AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME:
                return "Speed Adjusted Volume";
            case AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED:
                return "Surround sound";
            case AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED:
                return "Loudness";
            case AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET:
                return "Aux Volume offset";
            default:
                return null;
        }
    }

    public void volumeRequest() {
        Log.d(LOG_TAG, "VOLUME request");
        AudioModeManager.getInstance().requestVolume(
                new AudioModeManager.Callback<AudioModeManager.VolumeInfo>() {
                    @Override
                    public void onResponse(Throwable throwable,
                            AudioModeManager.VolumeInfo volumeInfo) {
                        if (throwable != null) {
                            Log.e(LOG_TAG, "VOLUME request: exception" + throwable);
                        } else if (volumeInfo == null) {
                            Log.e(LOG_TAG, "VOLUME request: volumeInfo == null");
                        } else {
                            Log.d(LOG_TAG, "VOLUME request: currentVolumeGroup:"
                                    + volumeInfo.currentVolumeGroup);
                            for (int i = 0; i < volumeInfo.volume.length; i++) {
                                Log.d(LOG_TAG,
                                        "VOLUME request: volume group:" + i + " volume level:"
                                                + volumeInfo.volume[i]);
                            }
                        }
                        fail("onVolumeRequestCallback");
                    }
                });
    }

    public void volumeChange() {
        Log.d(LOG_TAG, "VOLUME change: volumeGroup:" + mVolumeGroup + " volumeLevel:" +
                mVolumeLevel);
        AudioModeManager.getInstance().requestChangeVolume(mVolumeGroup, mVolumeLevel);
    }

    public void requestSettings() {
        Log.d(LOG_TAG, "Get audio settings");
        AudioModeManager.getInstance().requestAudioSetting(mOnRequestSettingsListener);
    }

    public void muteGetState() {
        Log.d(LOG_TAG, "MUTE get");
        AudioModeManager.getInstance().requestEntertainmentMuteState(
                new AudioModeManager.Callback<Integer>() {
                    @Override
                    public void onResponse(Throwable e, Integer value) {
                        if (e != null) {
                            Log.e(LOG_TAG, "MUTE get: exception" + e);
                        } else if (value == null) {
                            Log.e(LOG_TAG, "MUTE get: value == null");
                        } else {
                            Log.d(LOG_TAG, "MUTE get: " + value);
                        }
                        fail("onMuteGetStateCallback");
                    }
                });
    }

    public void mute(@AudioModeManager.MuteState int mute) {
        Log.d(LOG_TAG, "Request MUTE " + getMuteSettingString(mute));
        AudioModeManager.getInstance().requestChangeEntertainmentMute(mute);
    }

    private void mute(boolean isMute) {
        mute(isMute ? AudioModeManager.MUTE_ON : AudioModeManager.MUTE_OFF);
    }

    public void alertPlay(int alertType) {
        Log.d(LOG_TAG, "Alert PLAY " + alertType);
        AudioModeManager.getInstance().playAlert(alertType);
    }

    public void confTonePlay(int tone) {
        Log.d(LOG_TAG, "Confirmation tone PLAY " + tone);
        AudioModeManager.getInstance().playConfirmationTone(tone);
    }

    public void requestSourceInfo() {
        Log.d(LOG_TAG, "On request source info");
        List<AudioModeManager.AudioSourceStateInfo> sourceInfo
                = AudioModeManager.getInstance().getAudioSourceStateInfo();

        for(AudioModeManager.AudioSourceStateInfo info : sourceInfo) {
            Log.d(LOG_TAG, "Source info: " + getAudioSourceStateString(info));
        }
    }

    public void requestAudioFocus() {
        AudioAttributes mPlaybackAttributes;

        mPlaybackAttributes = new AudioAttributes.Builder()
                .setUsage(mFocusUsage)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
        // + 1 because request types starts from 1
        AudioFocusRequest focusRequest = new AudioFocusRequest.Builder(mFocusRequestType + 1)
                .setAudioAttributes(mPlaybackAttributes)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener(mOnAudioFocusChangeListener)
                .build();

        int res = mAudioManager.requestAudioFocus(focusRequest);
        Log.d(LOG_TAG, "Audio focus request for usage: " +
                focusRequest.getAudioAttributes().getUsage() +
                ", req. type: " + focusRequest.getFocusGain());

        if (res == AudioManager.AUDIOFOCUS_REQUEST_FAILED) {
            Log.d(LOG_TAG, "Request failed");
        } else if (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            Log.d(LOG_TAG, "Request granted");
        } else if (res == AudioManager.AUDIOFOCUS_REQUEST_DELAYED) {
            Log.d(LOG_TAG, "Request delayed");
        }
        mAudioFocusRequestArr[mFocusUsage][mFocusRequestType] = focusRequest;
    }

    public void abandonAudioFocus() {
        AudioFocusRequest focusRequest = mAudioFocusRequestArr[mFocusUsage][mFocusRequestType];
        if (focusRequest == null) {
            Log.e(LOG_TAG, "Make request before abandoned from it");
            return;
        }
        mAudioFocusRequestArr[mFocusUsage][mFocusRequestType] = null;

        int res = mAudioManager.abandonAudioFocusRequest(focusRequest);

        Log.d(LOG_TAG, "Audio focus abandon for usage: " +
                focusRequest.getAudioAttributes().getUsage() +
                ", req. type: " + focusRequest.getFocusGain());

        if (res == AudioManager.AUDIOFOCUS_REQUEST_FAILED) {
            Log.d(LOG_TAG, "Audio focus abandon failed");
        } else if (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            Log.d(LOG_TAG, "Audio focus abandon granted");
        }
    }

    public void startInterrupt(int audioSourceId) {
        Log.d(LOG_TAG, "interrupt start id = " + audioSourceId);
        Log.d(MEASURE_TAG, "interrupt start id = " + audioSourceId);
        mStartTime = System.currentTimeMillis();
        AudioModeManager.getInstance().startInterrupt(audioSourceId, mOnInformationActionListener);
    }

    public void stopInterrupt(int audioSourceId) {
        Log.d(LOG_TAG, "interrupt stop id = " + audioSourceId);
        try {
            AudioModeManager.getInstance().stopInterrupt(audioSourceId,
                    mOnInformationActionListener);
        } catch (IllegalStateException e) {
            Log.e(LOG_TAG, "interrupt stop id = " + audioSourceId
                    + "  Trying to release not requested or already released audioSourceId");
        }
    }

    public void cancelInterrupt(int priorityType) {
        Log.d(LOG_TAG, "interrupt cancel priorityType = " + priorityType);
        AudioModeManager.getInstance().cancelInterrupt(priorityType);
    }

    public void taStart(int audioSourceId) {
        Log.d(LOG_TAG, "TA start id = " + audioSourceId);
        AudioModeManager.getInstance().requestTAStart(audioSourceId,
                mOnTAActionListener);
    }

    public void taEnd(int audioSourceId) {
        Log.d(LOG_TAG, "TA end id = " + audioSourceId);
        try {
            AudioModeManager.getInstance().requestTAEnd(audioSourceId,
                    mOnTAActionListener);
        } catch (Exception e) {
            Log.e(LOG_TAG, "TA end id = " + audioSourceId
                    + "  Trying to release not requested or already released audioSourceId");
        }
    }

    public void taCancel() {
        Log.d(LOG_TAG, "TA cancel");
        try {
            AudioModeManager.getInstance().requestTACancel();
        } catch (Exception e) {
            Log.e(LOG_TAG, "TA cancel: No active TA sources");
        }
    }

    public void sourceChangeStart(int audioSourceId) {
        Log.d(LOG_TAG, "source change start id = " + audioSourceId);
        AudioModeManager.getInstance().requestSourceChangeStart(audioSourceId,
                mOnEntertainmentActionListener);
    }

    public void requestAudioMode(Callback<String> callback) {
        Log.d(LOG_TAG, "Audio Mode Request");
        AudioModeManager.getInstance().requestAudioModeState( (e,v) -> {
            String msg;
            if (e != null) {
                msg = "Audio Mode State request error: " + e.getMessage();
            }
            else {
                msg = "Audio Mode State = " + getAudioModeStateString(v);
            }
            Log.d(LOG_TAG, msg);

            if (callback != null) {
                callback.onResponse(e, msg);
            }
            fail("onAudioModeRequestCallback");
        });
    }

    public void changeAudioSetting(int settingId, int value) {
        Log.d(LOG_TAG, "AudioSetting: " + getAudioSettingIdString(settingId)
                + " with value: " + value + " changing...");

        AudioModeManager.getInstance().requestChangeAudioSetting(settingId, value,
                mOnChangeSettingsListener);
    }

    public void ringtoneMuteChange(int muteState) {
        Log.d(LOG_TAG, "Ringtone mute change. muteState:" + muteState);
        AudioModeManager.getInstance().requestChangeRingtoneMute(muteState);
    }

    private void ringtoneMuteChange(boolean mute) {
        if(mute) {
            ringtoneMuteChange(AudioModeManager.RINGTONE_MUTE_ON);
        } else {
            ringtoneMuteChange(AudioModeManager.RINGTONE_MUTE_OFF);
        }
    }

    private void requestIgnoringVolumeChange(int ignoreState, int volumeGroup) {
        Log.d(LOG_TAG, "onRequestIgnoringVolumeChange() Ignore state: "
                + ignoreState + ", Volume group: " + volumeGroup);
        AudioModeManager.getInstance().requestIgnoringVolumeChange(ignoreState, volumeGroup,
                mResultIgnoringVolumeChangeListener);
    }

    public void requestIgnoringVolumeChange(boolean ignore) {
        int ignoreState = ignore ?
                AudioModeManager.IGNORE_STATE_ON : AudioModeManager.IGNORE_STATE_OFF;
        requestIgnoringVolumeChange(ignoreState, AudioModeManager.VOLUME_GROUP_ENTERTAINMENT);
    }

    public void forceSourceChange(int audioSourceId) {
        Log.d(LOG_TAG, "force source change start id = " + audioSourceId);
        AudioModeManager.getInstance().requestForceSourceChangeStart(audioSourceId,
                mOnEntertainmentActionListener);
    }

    public void duckAudio() {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = 0x95;
        cpuCommand.subCmd = 0x1E;
        cpuCommand.data = new byte[]{(byte) 100, (byte) -10};
        mServiceConnector.getCpuManager().sendCmd(cpuCommand);
    }

    public void unDuckAudio() {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = 0x95;
        cpuCommand.subCmd = 0x1F;
        cpuCommand.data = new byte[]{(byte) 100};
        mServiceConnector.getCpuManager().sendCmd(cpuCommand);
    }

    @Override
    public void close() {
        Log.d(LOG_TAG, "onExit()");
        AudioModeManager audioModeManager = AudioModeManager.getInstance();

        audioModeManager.unregisterOnVolumeChangeListener(mOnVolumeStateListener);
        audioModeManager.unregisterOnVolumeChangeListener(mOnVolumeExtendedStateListener);
        audioModeManager.unregisterOnEntertainmentMuteStateChangeListener(
                mOnEntertainmentMuteStateListener);
        audioModeManager.unregisterOnAudioSourceStateListener(mOnAudioSourceStateListener);
        audioModeManager.unregisterOnRingtoneMuteStateListener(mOnRingtoneMuteStateListener);
        audioModeManager.unregisterSignalSourceEventCallback(mOnSignalSourceStateListener);
        audioModeManager.unregisterAlertEventCallback(mOnAlertStateListener);
        audioModeManager.unregisterConfirmationToneEventCallback(mOnConfirmationToneStateListener);
        audioModeManager.unregisterOnAudioSettingsChangedListener(mOnAudioSettingsChangedListener);
    }

    @Override
    public void setupCommandCallbacks(Map<String, IHandleCommand> callbacks) {
        Log.d(LOG_TAG, "Init callbacks.");

        callbacks.put("AM_sourceChangeStart", (n, v) -> sourceChangeStart((int) v));

        callbacks.put("AM_sourceTAStart", (n, v) -> taStart((int) v));
        callbacks.put("AM_sourceTAEnd", (n, v) -> taEnd((int) v));
        callbacks.put("AM_sourceTACancel", (n, v) -> taCancel());


        callbacks.put("AM_interruptStart", (n, v) -> startInterrupt((int) v));
        callbacks.put("AM_interruptStop", (n, v) -> stopInterrupt((int) v));
        callbacks.put("AM_interruptCancel", (n, v) -> cancelInterrupt((int) v));

        callbacks.put("AM_sampleRate", (n, v) -> setInfoSampleRateId((int) v));

        callbacks.put("AM_requestAudioModeState", (n, v) -> requestAudioMode(null));

        callbacks.put("AM_playAlert", (n, v) -> alertPlay((int) v));
        callbacks.put("AM_playConf", (n, v) -> confTonePlay((int) v));

        callbacks.put("AM_ringMute", (n, v) -> ringtoneMuteChange((boolean) v));

        callbacks.put("AM_ignoreVolumeChange", (n, v) ->
                requestIgnoringVolumeChange((boolean) v)
        );

        callbacks.put("AM_muteVolume", (n, v) -> mute((boolean) v));

        callbacks.put("AM_toggleMute", (n, v) -> mute(AudioModeManager.MUTE_TOGGLE));

        callbacks.put("AM_requestMute", (n, v) -> muteGetState());

        callbacks.put("AM_volumeRequest", (n, v) -> volumeRequest());

        callbacks.put("AM_volumeChange", (n, v) -> volumeChange());

        callbacks.put("AM_volumeLevel", (n, v) -> setVolumeLevel((int) v));

        callbacks.put("AM_volumeGroup", (n, v) -> setVolumeGroup((int) v));

        callbacks.put("AM_fade", (n, v) ->
                changeAudioSetting(AudioModeManager.AUDIO_SETTING_FADE, (int) v)
        );

        callbacks.put("AM_balance", (n, v) ->
                changeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE, (int) v)
        );

        callbacks.put("AM_bass", (n, v) ->
                changeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_BASS, (int) v)
        );

        callbacks.put("AM_mid", (n, v) ->
                changeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_MID, (int) v)
        );

        callbacks.put("AM_treble", (n, v) ->
                changeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_TREBLE, (int) v)
        );

        callbacks.put("AM_spdAdjustVolume", (n, v) ->
                changeAudioSetting(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME, (int) v)
        );

        callbacks.put("AM_surrondSoundSettingEnable", (n, v) ->
                changeAudioSetting(AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED, (int) v)
        );

        callbacks.put("AM_loudnessState", (n, v) -> {
            int enabled = (boolean) v ? AudioModeManager.AUDIO_SETTING_VALUE_ENABLED :
                    AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            changeAudioSetting(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED, enabled);
        });

        callbacks.put("AM_auxVolumeOffset", (n, v) -> {
            int enabled = (boolean) v ? AudioModeManager.AUDIO_SETTING_VALUE_ENABLED :
                    AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            changeAudioSetting(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET, enabled);
        });

        callbacks.put("AM_settingRequest",  (n, v) -> requestSettings());
        callbacks.put("AM_requestSourceInfo",  (n, v) -> requestSourceInfo());

        callbacks.put("AM_afUsageType",  (n, v) -> setFocusUsage((int)v));
        callbacks.put("AM_gainType",  (n, v) -> setFocusRequestType((int)v));
        callbacks.put("AM_requestAudioFocus",  (n, v) -> requestAudioFocus());
        callbacks.put("AM_abandonAudioFocus",  (n, v) -> requestAudioFocus());

        callbacks.put("AM_duckAudio",  (n, v) -> duckAudio());
        callbacks.put("AM_unduckAudio",  (n, v) -> unDuckAudio());
    }

    public void setFocusRequestCounts(int usagesCount, int requestTypesCount) {
        mAudioFocusRequestArr = new AudioFocusRequest[usagesCount][requestTypesCount];
    }

    public ServiceConnector getServiceConnector() {
        return mServiceConnector;
    }

    private void setInfoSampleRateId(int infoSampleRateId) {
        mInfoSampleRateId = infoSampleRateId;
    }

    public void setCrash(String crash) {
        mCrash = crash;
        Log.e(LOG_TAG, mCrash + " will be crashed after invoke!");
    }

    public void setVolumeLevel(int level) {
        mVolumeLevel = level;
    }

    public void setVolumeGroup(int group) {
        mVolumeGroup = group;
    }

    public void setFocusUsage(int usage) {
        mFocusUsage = usage;
    }

    public void setFocusRequestType(int requestType) {
        mFocusRequestType = requestType;
    }
}