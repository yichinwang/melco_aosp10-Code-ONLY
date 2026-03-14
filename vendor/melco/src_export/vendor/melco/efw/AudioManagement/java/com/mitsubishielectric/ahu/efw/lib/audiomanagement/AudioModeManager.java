/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.media.AudioAttributes;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import android.os.RemoteException;
import android.support.annotation.IntDef;
import android.support.annotation.IntRange;
import android.support.annotation.NonNull;
import android.support.annotation.StringDef;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceAudioSettingsCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceAudioSourceStateInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEntertainmentCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIgnoringVolumeChangeCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeNotificationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEndPointNotificationCallback;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Wrapper class for AudioModeService, exposes public API for Audio Management (Output)
 * <p>
 * Android PF Design 6.3.1 Output
 * <p>
 * AudioModeManager has following functions:
 * <ul>
 * <li>AudioModeManager receives request of the Entertainment source change and the request of the
 * Information source interrupt from 1stPartyApp/AppService and decides change of Audio
 * focus according to priorities of audio sources and arbitration table. AudioModeManager
 * performs the change of the audio path in V-CPU and a notice to each application after source
 * change decision.</li>
 * <li> AudioModeManager controls Audio change with 2ndPartyApp/3rdPartyApp/PrivilegedApp using
 * AudioFocus function of Android.</li>
 * <li>Generates Android AudioAttributes for each Audio Source</li>
 * <li> Audio Mode control</li>
 * <li> Getting and notification about a current source and the state of each source managing in
 * AudioModeManager</li>
 * <li> Getting of LastAudio information</li>
 * <li> System sound control</li>
 * <li> Audio settings control (sound quality adjustments)</li>
 * <li> AudioModeManager controls Volume level and Mute state to V-CPU.</li>
 * <li> Confirmation tones and Alerts playback</li>
 * <li> Arbitration condition change</li>
 * </ul>
 * <p>
 * AudioModeManager should be used as follows:
 * <ol>
 * <li> Bind to ExtSrvMngService with bindService() and obtain IBinder instance of
 * ExtSrvMngService (esm_ibinder).</li>
 * <li> Generate ExtSrvManager instance from the IBinder instance acquired in (1) using
 * <code>ExtSrvManager.setBinder(esm_ibinder)</code></li>
 * <li> Use ExtSrvManager instance created in (2) to acquire IBinder instance of
 * AudioModeManager:
 * <code>IBinder binder = ExtSrvManager.getInstance().getService(Const.AUDIO_MODE_MANAGER)
 * </code>
 * <li> Create IBinder Wrapper instance of F/W Services from IBinder instance acquired in (3).
 * (<code>AudioModeManager.setBinder(binder))</code></li>
 * <li> Use AudioModeManager generated in (4) to access F/W Services:
 * <code>AudioModeManager.getInstance().callSomeMethod()</code></li>
 * </ol>
 */
public final class AudioModeManager {

    /**
     * Is used to register and get IBinder instance of AudioModeManager from Extended Service
     * Manager
     *
     * @deprecated Use Const.AUDIO_MODE_MANAGER instead
     */
    @Deprecated
    public static final String SERVICE_NAME = AudioModeManager.class.getName();

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_SETTING_FADE, AUDIO_SETTING_BALANCE, AUDIO_SETTING_EQ_BASS, AUDIO_SETTING_EQ_MID,
            AUDIO_SETTING_EQ_TREBLE, AUDIO_SETTING_SPEED_ADJ_VOLUME,
            AUDIO_SETTING_SURROUND_SOUND_ENABLED, AUDIO_SETTING_LOUDNESS_ENABLED,
            AUDIO_SETTING_AUX_VOL_OFFSET})
    public @interface AudioSetting {
    }

    /**
     * Fade level (-9..9)
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_FADE = 0;

    /**
     * Balance level (-9..9)
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_BALANCE = 1;

    /**
     * Equalizer bass level (-9..9)
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_EQ_BASS = 2;

    /**
     * Equalizer mid level (-9..9)
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_EQ_MID = 3;

    /**
     * Equalizer treble level (-9..9)
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_EQ_TREBLE = 4;

    /**
     * Speed adjusted volume
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_SPEED_ADJ_VOLUME = 5;

    /**
     * Surround sound on/off
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_SURROUND_SOUND_ENABLED = 6;

    /**
     * Loudness on/off
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_LOUDNESS_ENABLED = 7;

    /**
     * AUX volume offset (-3..3) 0 is center
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_AUX_VOL_OFFSET = 8;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_SETTING_SPEED_ADJ_VOLUME_OFF, AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL1,
            AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL2, AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL3})
    public @interface AudioSettingSpeedAdjVolume {
    }

    /**
     * Speed adjusted volume Off
     * Value for {@link #AUDIO_SETTING_SPEED_ADJ_VOLUME}
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_SPEED_ADJ_VOLUME_OFF = 0;

    /**
     * Speed adjusted volume Level 1
     * Value for {@link #AUDIO_SETTING_SPEED_ADJ_VOLUME}
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL1 = 1;

    /**
     * Speed adjusted volume Level 2
     * Value for {@link #AUDIO_SETTING_SPEED_ADJ_VOLUME}
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL2 = 2;

    /**
     * Speed adjusted volume Level 3
     * Value for {@link #AUDIO_SETTING_SPEED_ADJ_VOLUME}
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL3 = 3;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_SETTING_VALUE_DISABLED, AUDIO_SETTING_VALUE_ENABLED})
    public @interface AudioSettingValue {
    }

    /**
     * Value for {@link #AUDIO_SETTING_SURROUND_SOUND_ENABLED} and
     * {@link #AUDIO_SETTING_LOUDNESS_ENABLED}
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_VALUE_DISABLED = 0;

    /**
     * Value for {@link #AUDIO_SETTING_SURROUND_SOUND_ENABLED} and
     * {@link #AUDIO_SETTING_LOUDNESS_ENABLED}
     *
     * @see #requestChangeAudioSetting(int, int, Callback)
     */
    public static final int AUDIO_SETTING_VALUE_ENABLED = 1;

    @Retention(RetentionPolicy.SOURCE)
    @IntRange(from = -9, to = 9)
    public @interface AudioSettingRange {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntRange(from = -3, to = 3)
    public @interface AudioSettingAuxVolumeOffset {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ACTION_START, ACTION_STOP, ACTION_PAUSE, ACTION_RESUME, ACTION_WAIT, ACTION_DENY})
    public @interface Action {
    }

    /**
     * Action for application to start audio playback (requesting app when arbitration is
     * {@link #ARBITRATION_CONDITION_GRANT_CANCEL})
     *
     * @see OnEntertainmentActionListener
     * @see OnInformationActionListener
     */
    public static final int ACTION_START = 0;

    /**
     * Action for application to stop audio playback (current playing app when arbitration is
     * {@link #ARBITRATION_CONDITION_GRANT_CANCEL})
     *
     * @see OnEntertainmentActionListener
     * @see OnInformationActionListener
     */
    public static final int ACTION_STOP = 1;

    /**
     * Action for application to pause audio playback (current playing app when arbitration is
     * {@link #ARBITRATION_CONDITION_GRANT_SUSPEND})
     *
     * @see OnEntertainmentActionListener
     * @see OnInformationActionListener
     */
    public static final int ACTION_PAUSE = 2;

    /**
     * Action for application to resume audio playback (after current playing application stopped
     * playback)
     *
     * @see OnEntertainmentActionListener
     * @see OnInformationActionListener
     */
    public static final int ACTION_RESUME = 3;

    /**
     * Action for application to wait audio playback ({@link #ARBITRATION_CONDITION_WAIT})
     *
     * @see OnEntertainmentActionListener
     * @see OnInformationActionListener
     */
    public static final int ACTION_WAIT = 4;

    /**
     * Application's request has been denied ({@link #ARBITRATION_CONDITION_DENY})
     *
     * @see OnEntertainmentActionListener
     * @see OnInformationActionListener
     */
    public static final int ACTION_DENY = 5;

    /**
     * Initial state of request which means that application made request.
     */
    private static final int ACTION_REQUEST = -1;

    @Retention(RetentionPolicy.SOURCE)
    @IntRange(from = VOLUME_LEVEL_BOTTOM_RANGE, to = VOLUME_LEVEL_TOP_RANGE)
    public @interface VolumeLevel {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_GROUP_ENTERTAINMENT, VOLUME_GROUP_NAVIGATION, VOLUME_GROUP_PHONE,
            VOLUME_GROUP_VR, VOLUME_GROUP_RINGTONE})
    public @interface VolumeGroup {
    }

    /**
     * Entertainment volume group
     *
     * @see #requestChangeVolume(int, int)
     */
    public static final int VOLUME_GROUP_ENTERTAINMENT = 0;

    /**
     * Navigation volume group
     *
     * @see #requestChangeVolume(int, int)
     */
    public static final int VOLUME_GROUP_NAVIGATION = 1;

    /**
     * Phone (TEL) volume group
     *
     * @see #requestChangeVolume(int, int)
     */
    public static final int VOLUME_GROUP_PHONE = 2;

    /**
     * VR volume group
     *
     * @see #requestChangeVolume(int, int)
     */
    public static final int VOLUME_GROUP_VR = 3;

    /**
     * Ringtone volume group
     *
     * @see #requestChangeVolume(int, int)
     */
    public static final int VOLUME_GROUP_RINGTONE = 4;

    /**
     * Volume change Reason value
     *
     * @see OnVolumeExtendedStateListener
     */

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST, VOLUME_CHANGE_REASON_BY_HW_KEY,
            VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION})
    public @interface VolumeChangeReason {
    }


    /**
     * Volume is changed by software request (initiated by user)
     *
     * @see OnVolumeExtendedStateListener
     */

    public static final int VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST = 0x00;

    /**
     * Volume is changed by hardware key (initiated by user)
     *
     * @see OnVolumeExtendedStateListener
     */

    public static final int VOLUME_CHANGE_REASON_BY_HW_KEY = 0x01;

    /**
     * Volume is changed by automatic correction (not by user)
     *
     * @see OnVolumeExtendedStateListener
     */

    public static final int VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION = 0x02;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({KEYSENSE_VOLUME_NO_LIMIT,KEYSENSE_VOLUME_LIMIT})
    public @interface KeySenseVolumeLimitStatus {
    }

    /**
     * Status of KeySense Volume Limit - volume is unlimited
     */
    public static final int KEYSENSE_VOLUME_NO_LIMIT = 0x00;

    /**
     * Status of KeySense Volume Limit - volume is limited
     */
    public static final int KEYSENSE_VOLUME_LIMIT = 0x01;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({PRIORITY_TYPE_ECALL, PRIORITY_TYPE_VR, PRIORITY_TYPE_HFP, PRIORITY_TYPE_NAV,
            PRIORITY_TYPE_APP_TTS, PRIORITY_TYPE_ENTERTAINMENT, PRIORITY_TYPE_WAKEUPWORD_ALEXA})
    public @interface PriorityType {
    }

    /**
     * E-Call priority type
     *
     * @see #cancelInterrupt(int)
     */
    public static final int PRIORITY_TYPE_ECALL = 0;

    /**
     * VR priority type
     *
     * @see #cancelInterrupt(int)
     */
    public static final int PRIORITY_TYPE_VR = 1;

    /**
     * HFP priority type
     *
     * @see #cancelInterrupt(int)
     */
    public static final int PRIORITY_TYPE_HFP = 2;

    /**
     * Navigation priority type
     *
     * @see #cancelInterrupt(int)
     */
    public static final int PRIORITY_TYPE_NAV = 3;

    /**
     * TTS priority type
     *
     * @see #cancelInterrupt(int)
     */
    public static final int PRIORITY_TYPE_APP_TTS = 4;

    /**
     * Entertainment priority type
     * <p>
     * It is used only for {@link AudioSourceStateInfo}
     */
    public static final int PRIORITY_TYPE_ENTERTAINMENT = 5;

    /**
     * Alexa Wakeup Word priority type
     *
     * @see #cancelInterrupt(int)
     */
    public static final int PRIORITY_TYPE_WAKEUPWORD_ALEXA = 6;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({REASON_SOURCE_CHANGE, REASON_INTERRUPT, REASON_SHUTDOWN, REASON_AUDIOMODE})
    public @interface Reason {
    }

    /**
     * Reason for entertainment and information action: source change
     *
     * @see AudioSourceStateInfo
     * @see ReasonInfo
     */
    public static final int REASON_SOURCE_CHANGE = 0;

    /**
     * Reason for entertainment and information action: interrupt
     *
     * @see AudioSourceStateInfo
     * @see ReasonInfo
     */
    public static final int REASON_INTERRUPT = 1;

    /**
     * Reason for entertainment and information action: shutdown
     *
     * @see AudioSourceStateInfo
     * @see ReasonInfo
     */
    public static final int REASON_SHUTDOWN = 2;

    /**
     * Reason for entertainment and information action: audio mode change
     *
     * @see AudioSourceStateInfo
     * @see ReasonInfo
     */
    public static final int REASON_AUDIOMODE = 3;

    /**
     * Flag determines if a sound source is TA or not
     *
     * @see AudioSourceStateInfo
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioSourceIsTA {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_OFF, MUTE_ON, MUTE_TOGGLE})
    public @interface MuteState {
    }

    /**
     * Mute OFF
     *
     * @see #requestChangeEntertainmentMute(int)
     * @see #requestEntertainmentMuteState(Callback)
     * @see OnEntertainmentMuteStateListener
     */
    public static final int MUTE_OFF = 0;

    /**
     * Mute ON
     *
     * @see #requestChangeEntertainmentMute(int)
     * @see #requestEntertainmentMuteState(Callback)
     * @see OnEntertainmentMuteStateListener
     */
    public static final int MUTE_ON = 1;

    /**
     * Toggle Mute state
     *
     * @see #requestChangeEntertainmentMute(int)
     */
    public static final int MUTE_TOGGLE = 2;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({RINGTONE_MUTE_ON, RINGTONE_MUTE_OFF})
    public @interface RingtoneMuteState {

    }

    /**
     * Ringtone mute OFF
     *
     * @see
     * @see
     * @see OnRingtoneMuteStateListener
     */
    public static final int RINGTONE_MUTE_OFF = 0;

    /**
     * Ringtone mute ON
     *
     * @see
     * @see
     * @see OnRingtoneMuteStateListener
     */
    public static final int RINGTONE_MUTE_ON = 1;

    /**
     * Devices address.<p>
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-N (value - AudioAttributes(addr) for Andr. Routing)
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({ENTERTAINMENT, NAVI, TEL_8, TEL_16, TEL_24, ALTERNATE})
    public @interface DeviceAddress {
    }

    /**
     * Device address for Entertainment source.
     */
    public static final String ENTERTAINMENT = "BUS00_ENT";

    /**
     * Device address for Navigation source.
     */
    public static final String NAVI = "BUS01_INFO_NAVI";

    /**
     * Device address for Telephone source with 16k sampling rate.
     */
    public static final String TEL_16 = "BUS02_INFO_TEL_16";

    /**
     * Device address for Telephone source with 24k sampling rate.
     */
    public static final String TEL_24 = "BUS03_INFO_TEL_24";

    /**
     * Device address for Telephone source with 32k sampling rate.
     */
    public static final String TEL_32 = "BUS07_INFO_TEL_32";

    /**
     * Device address for Telephone source with 32k sampling rate.
     */
    public static final String TEL_48 = "BUS08_INFO_TEL_48";

    /**
     * Device address for Telephone source VR.
     */
    public static final String TEL_VR = "BUS09_INFO_TEL_VR";

    /**
     * Device address for alternative sources.
     */
    public static final String ALTERNATE = "BUS04_INFO_VR";

    /**
     * Device address for Telephone source with 8k sampling rate.
     */
    public static final String TEL_8 = "BUS05_INFO_TEL_8";

    /**
     * Device address for Notification and alert source.
     */
    public static final String NOTIFICATION_AND_ALERT = "BUS06_CONF_ALERT";

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_MODE_OFF, AUDIO_MODE_ON, AUDIO_MODE_ON_NOT_START_ENTERTAINMENT})
    public @interface AudioMode {
    }

    /**
     * Audio mode that will be silent and will not sound.
     * (This overrides the sound setting)
     *
     * @see #requestAudioModeState(Callback)
     */
    public static final int AUDIO_MODE_OFF = 0;

    /**
     * Audio mode that will sound.
     * (This will cause the audio mode to always sound)
     *
     * @see #requestAudioModeState(Callback)
     */
    public static final int AUDIO_MODE_ON = 1;

    /**
     * Audio mode that will sound. (This will cause the audio mode to always sound,
     * but the notification sound to only sound if set other than Entertainment)
     *
     * @see #requestAudioModeState(Callback)
     */
    public static final int AUDIO_MODE_ON_NOT_START_ENTERTAINMENT = 2;


    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIOSOURCE_STATE_PLAY, AUDIOSOURCE_STATE_PAUSE, AUDIOSOURCE_STATE_WAIT,
            AUDIOSOURCE_STATE_STOP})
    public @interface AudioSourceState {
    }

    /**
     * Audio source is playing audio
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_STATE_PLAY = 0;

    /**
     * Audio source is paused
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_STATE_PAUSE = 1;

    /**
     * Audio source is waiting for higher priority source to stop playing
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_STATE_WAIT = 2;

    /**
     * Audio source is stopped
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_STATE_STOP = 3;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIOSOURCE_TYPE_ENTERTAINMENT, AUDIOSOURCE_TYPE_INFORMATION,
            AUDIOSOURCE_TYPE_SIGNAL_SOURCE, AUDIOSOURCE_TYPE_ALERT,
            AUDIOSOURCE_TYPE_CONFIRMATION_TONE})
    public @interface AudioSourceType {
    }

    /**
     * Entertainment audio source type
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_TYPE_ENTERTAINMENT = 0;

    /**
     * Information audio source type
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_TYPE_INFORMATION = 1;

    /**
     * Signal Source audio source type
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_TYPE_SIGNAL_SOURCE = 2;

    /**
     * Entertainment and Information Alert audio source type
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_TYPE_ALERT = 3;

    /**
     * Confirmation tone audio source type
     *
     * @see AudioSourceStateInfo
     */
    public static final int AUDIOSOURCE_TYPE_CONFIRMATION_TONE = 4;


    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ARBITRATION_CONDITION_DENY, ARBITRATION_CONDITION_WAIT,
            ARBITRATION_CONDITION_GRANT_MIX, ARBITRATION_CONDITION_GRANT_CANCEL,
            ARBITRATION_CONDITION_GRANT_SUSPEND})
    public @interface ArbitrationCondition {
    }

    /**
     * Deny the request.
     *
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_CONDITION_DENY = 0;

    /**
     * The new request is delayed until the source of the high priority does
     * deactivate.
     *
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_CONDITION_WAIT = 1;

    /**
     * Grant the new request to activate. And the new request is mixed with the
     * current.
     *
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_CONDITION_GRANT_MIX = 2;

    /**
     * Grant the new request to activate. And the current is canceled.
     *
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_CONDITION_GRANT_CANCEL = 3;

    /**
     * Grant the new request to activate. And the current suspend until the source of
     * the high priority does deactivate.
     *
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_CONDITION_GRANT_SUSPEND = 4;


    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ARBITRATION_TYPE_SIGNALSOURCE, ARBITRATION_TYPE_ECALL,
            ARBITRATION_TYPE_VR_CARPLAY, ARBITRATION_TYPE_VR_ANDROIDAUTO,
            ARBITRATION_TYPE_VR_CARLIFE, ARBITRATION_TYPE_VR_TOMTOM, ARBITRATION_TYPE_BT_VR,
            ARBITRATION_TYPE_VR_ALEXA, ARBITRATION_TYPE_SIRI_EFM, ARBITRATION_TYPE_HFP,
            ARBITRATION_TYPE_HFP_MULTI_INCOMING, ARBITRATION_TYPE_HFP_RCALL,
            ARBITRATION_TYPE_HFP_CARPLAY, ARBITRATION_TYPE_HFP_ANDROIDAUTO,
            ARBITRATION_TYPE_HFP_CARLIFE, ARBITRATION_TYPE_HFP_ALEXA,
            ARBITRATION_TYPE_NAV_CARPLAY, ARBITRATION_TYPE_NAV_ANDROIDAUTO,
            ARBITRATION_TYPE_NAV_CARLIFE, ARBITRATION_TYPE_NAV_TOMTOM, ARBITRATION_TYPE_APPTTS,
            ARBITRATION_TYPE_APPTTS_CARPLAY,
            ARBITRATION_TYPE_CONFIRMATIONTONES,
            ARBITRATION_TYPE_ENTERTAINEMNT_AND_INFORMATION_ALERTS,
            ARBITRATION_TYPE_ENTERTAINMENT_TA, ARBITRATION_TYPE_ENTERTAINMENT,
            ARBITRATION_TYPE_3RDPARTY_TEL_MAYDUCK, ARBITRATION_TYPE_3RDPARTY_TEL_TRANSIENT,
            ARBITRATION_TYPE_3RDPARTY_TEL_GAIN, ARBITRATION_TYPE_3RDPARTY_NAVI_MAYDUCK,
            ARBITRATION_TYPE_3RDPARTY_NAVI_TRANSIENT, ARBITRATION_TYPE_3RDPARTY_NAVI_GAIN,
            ARBITRATION_TYPE_3RDPARTY_ENT_MAYDUCK, ARBITRATION_TYPE_3RDPARTY_ENT_TRANSIENT,
            ARBITRATION_TYPE_3RDPARTY_ENT_GAIN})
    public @interface ArbitrationType {
    }

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_SIGNALSOURCE = 0;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_ECALL = 1;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_VR_CARPLAY = 2;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_VR_ANDROIDAUTO = 3;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_VR_CARLIFE = 4;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_VR_TOMTOM = 5;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_BT_VR = 6;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_VR_ALEXA = 7;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_SIRI_EFM = 8;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_HFP = 9;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_HFP_MULTI_INCOMING = 10;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_HFP_RCALL = 11;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_HFP_CARPLAY = 12;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_HFP_ANDROIDAUTO = 13;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_HFP_CARLIFE = 14;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_HFP_ALEXA = 15;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_NAV_CARPLAY = 16;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_NAV_ANDROIDAUTO = 17;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_NAV_CARLIFE = 18;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_NAV_TOMTOM = 19;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_APPTTS = 20;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_APPTTS_CARPLAY = 21;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_CONFIRMATIONTONES = 22;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_ENTERTAINEMNT_AND_INFORMATION_ALERTS = 23;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_ENTERTAINMENT_TA = 24;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_ENTERTAINMENT = 25;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_TEL_MAYDUCK = 26;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_TEL_TRANSIENT = 27;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_TEL_GAIN = 28;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_NAVI_MAYDUCK = 28;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_NAVI_TRANSIENT = 29;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_NAVI_GAIN = 30;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_ENT_MAYDUCK = 31;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_ENT_TRANSIENT = 32;

    /**
     * @see #getArbitrationTableCondition(int, int)
     * @see #setArbitrationTableCondition(int, int, int)
     */
    public static final int ARBITRATION_TYPE_3RDPARTY_ENT_GAIN = 33;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CONFIRMATION_TONE_1, CONFIRMATION_TONE_2, CONFIRMATION_TONE_3, CONFIRMATION_TONE_4,
            CONFIRMATION_TONE_5})
    public @interface ConfirmationTones {
    }

    /**
     * Conf1 - Key Press Normal Tone
     *
     * @see #playConfirmationTone(int)
     */
    public static final int CONFIRMATION_TONE_1 = 0;

    /**
     * Conf2 - Key Press Rejection Tone
     *
     * @see #playConfirmationTone(int)
     */
    public static final int CONFIRMATION_TONE_2 = 1;

    /**
     * Conf3 - Key Press Set Tone
     *
     * @see #playConfirmationTone(int)
     */
    public static final int CONFIRMATION_TONE_3 = 2;

    /**
     * Conf4 - Swipe Tone
     *
     * @see #playConfirmationTone(int)
     */
    public static final int CONFIRMATION_TONE_4 = 3;

    /**
     * Conf5 - Notification Tone
     *
     * @see #playConfirmationTone(int)
     */
    public static final int CONFIRMATION_TONE_5 = 4;


    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ALERT_TYPE_1, ALERT_TYPE_2, ALERT_TYPE_3, ALERT_TYPE_4, ALERT_TYPE_5, ALERT_TYPE_6,
            ALERT_TYPE_7, ALERT_TYPE_8, ALERT_TYPE_9})
    public @interface AlertType {
    }

    /**
     * Alert1 - Sport/Game
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_1 = 0;

    /**
     * Alert2 - Favorite
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_2 = 1;

    /**
     * Alert3 - Traffic
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_3 = 2;

    /**
     * Alert4 - Weather
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_4 = 3;

    /**
     * Alert5 - App
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_5 = 4;

    /**
     * Alert6 - Reserved (MIM1)
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_6 = 5;

    /**
     * Alert7 - Reserved (MIM2)
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_7 = 6;

    /**
     * Alert8 - Reserved (MIM3)
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_8 = 7;

    /**
     * Alert9 - Reserved
     *
     * @see #playAlert(int)
     */
    public static final int ALERT_TYPE_9 = 8;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({IGNORE_STATE_OFF, IGNORE_STATE_ON})
    public @interface IgnoreState {
    }

    /**
     * Ignore state OFF
     *
     * @see #requestIgnoringVolumeChange(int, int, Callback)
     */
    public static final int IGNORE_STATE_OFF = 0x00;

    /**
     * Ignore state ON
     *
     * @see #requestIgnoringVolumeChange(int, int, Callback)
     */
    public static final int IGNORE_STATE_ON = 0x01;

    /**
     * Notify APP about System Sound Status
     */
    public static final int SYSSOUND_DEACTIVE = 0x00;
    public static final int SYSSOUND_ACTIVE = 0x01;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({SYSSOUND_DEACTIVE, SYSSOUND_ACTIVE})
    public @interface SystemSoundStatus {
    }

    private static final int VOLUME_LEVEL_TOP_RANGE = 0x26;
    private static final int VOLUME_LEVEL_BOTTOM_RANGE = 0x00;

    /**
     * Socket name for ECALL_TBM_EAVB source. Uses for generating tag in AudioAttributes
     */
    private static final String ECALL_TBM_SKT_NAME = "skt_name=eavb_out_1";

    /**
     * Socket name for ECALL_TBM_USB source. Uses for generating tag in AudioAttributes
     */
    private static final String ECALL_TBM_USB_NAME = "card=31;device=0;";

    /**
     * EndPointManager possible responses
     */
    public static final int END_POINT_NO_ERROR = 0;
    private static final int END_POINT_USB_ETHERNET_DISCONNECTED = 1;
    private static final int END_POINT_START_STOP_FAILED = 2;
    private static final int END_POINT_ETHERNET_SEND_RESPONSE = 3;
    public static final int END_POINT_OTHER_ERROR = 4;

    /**
     * EndPointManager commands
     */
    public static final int END_POINT_START = 0;
    public static final int END_POINT_STOP = 1;

    private boolean mIsEndPointStartFirstAttempt = true;
    private int mEndPointStreamCurrentAction = 0;

    private final int GEN5_FEATURES_ACTIVE = 1;
    private final int GEN5_FEATURES_DISABLED = 0;
    private final int GEN5_FEATURES_NOT_REQUESTED = -1;
    private int mGen5FeaturesStatus = GEN5_FEATURES_NOT_REQUESTED;

    /**
     * AMP surround available states
     */
    public static final int SURROUND_AVAILABLE_FALSE = 0x00;
    public static final int SURROUND_AVAILABLE_TRUE = 0x01;

    private DLog mDLog;

    private IAudioModeService mInterface;
    private static IBinder sBinder;
    private static AudioModeManager sInstance;
    private final List<OnVolumeStateListener> mVolumeStateListeners = new ArrayList<>();
    private final List<OnVolumeExtendedStateListener> mVolumeExtendedStateListeners =
            new ArrayList<>();
    private final List<OnEntertainmentMuteStateListener> mMuteStateListeners = new ArrayList<>();
    private final List<OnAudioSourceStateListener> mAudioSourceStateListeners = new ArrayList<>();
    private final List<OnRingtoneMuteStateListener> mRingtoneMuteStateListeners = new ArrayList<>();
    private final List<OnSignalSourceStateListener> mSignalSourceListeners = new ArrayList<>();
    private final List<OnConfirmationToneStateListener> mConfirmationToneListeners =
            new ArrayList<>();
    private final List<OnAlertStateListener> mAlertListeners = new ArrayList<>();
    private final List<OnAudioSettingsChangedListener> mAudioSettingsListeners = new ArrayList<>();
    private IAudioModeServiceVolumeNotificationCallback mServiceVolumeNotificationCallback;
    private IAudioModeServiceIntegerCallback mServiceIntegerCallback;
    private IAudioModeServiceAudioSourceStateInfoCallback mServiceAudioSourceStateInfoCallback;
    private IAudioModeServiceIntegerCallback mServiceRingtoneMuteStateCallback;
    private IAudioModeServiceIntegerCallback mSignalSourceEventCallback;
    private IAudioModeServiceIntegerCallback mConfirmationToneEventCallback;
    private IAudioModeServiceIntegerCallback mAlertEventCallback;
    private IAudioModeServiceEndPointNotificationCallback mEndPointNotificationCallback;
    private IAudioModeServiceAudioSettingsCallback mAudioSettingsChangedCallback;
    private final Object mServiceVolumeNotificationLock = new Object();
    private final Object mServiceIntegerLock = new Object();
    private final Object mServiceAudioSourceStateInfoLock = new Object();
    private final Object mServiceRingtoneMuteStateLock = new Object();
    private final Object mServiceSignalSourceLock = new Object();
    private final Object mServiceConfirmationToneLock = new Object();
    private final Object mServiceAlertLock = new Object();
    private final Object mServiceAudioSettingsLock = new Object();
    private final Object mEndPointServiceResponseLock = new Object();

    private OnEndPointStreamChangeListener mOnEndPointStreamChangeListener = null;


    private final ConcurrentLinkedDeque<Callback<Integer>> mSurroundSoundAvailableCallbacks
            = new ConcurrentLinkedDeque<>();

    private final Object mSurroundSoundLock = new Object();

    private final IAudioModeServiceIntegerCallback mOnSurroundSoundAvailableListener
            = new IAudioModeServiceIntegerCallback.Stub() {
        @Override
        public void onSuccess(int result) {
            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_1823D, Process.myPid(), result);
            for (Callback<Integer> callback : mSurroundSoundAvailableCallbacks) {
                callback.onResponse(null, result);
            }
        }

        @Override
        public void onFailure(String msg) {
            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_1823E, Process.myPid(), msg);
        }
    };

    private AudioModeManager(IBinder iBinder) {
        if (iBinder == null) {
            throw new IllegalStateException("Call setBinder() before getInstance()");
        }
        mDLog = DLog.getInstanceForAudModeMgr();
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18001, Process.myPid());
        mInterface = IAudioModeService.Stub.asInterface(iBinder);
    }

    /**
     * Is used to get instance of AudioModeManager.
     * Can be called only after IBinder instance is set with {@link #setBinder(IBinder)}
     *
     * @return singleton instance of AudioModeManager
     */
    public static synchronized AudioModeManager getInstance() {
        if (sInstance == null) {
            sInstance = new AudioModeManager(sBinder);
        }
        DLog.getInstanceForAudModeMgr().i(DLog.LOG_ID_AUDIOMODEMANAGER_18133, Process.myPid());
        return sInstance;
    }

    private void registerOnVolumeChangeListenerCallback() {
        /* register volume change listener callback*/
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18143, Process.myPid());
        try {
            mServiceVolumeNotificationCallback =
                    new IAudioModeServiceVolumeNotificationCallback.Stub() {
                        @Override
                        public void onSuccess(int volumeGroup, int volumeLevel,
                                int reason, int volumeLimitStatus) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18213, Process.myPid(),
                                    volumeGroup, volumeLevel, reason, volumeLimitStatus);
                            synchronized (mVolumeStateListeners) {
                                for (OnVolumeStateListener l : mVolumeStateListeners) {
                                    try {
                                        l.onVolumeStateChanged(volumeGroup, volumeLevel,
                                                reason != VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION);
                                        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18180,
                                                Process.myPid(), l.toString());
                                    } catch (RuntimeException e) {
                                        mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18172, Process.myPid(),
                                                DLog.getErrorTypeFromException(e),
                                                DLog.getErrorLineFromException(e),
                                                DLog.getErrorClassFromException(e),
                                                DLog.getErrorPackageFromException(e));
                                    }
                                }
                            }
                            synchronized (mVolumeExtendedStateListeners) {
                                for (OnVolumeExtendedStateListener l :
                                        mVolumeExtendedStateListeners) {
                                    try {
                                        l.onVolumeStateChanged(volumeGroup, volumeLevel, reason,
                                                volumeLimitStatus);
                                        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18214,
                                                Process.myPid(), l.toString());
                                    } catch (RuntimeException e) {
                                        mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18215, Process.myPid(),
                                                DLog.getErrorTypeFromException(e),
                                                DLog.getErrorLineFromException(e),
                                                DLog.getErrorClassFromException(e),
                                                DLog.getErrorPackageFromException(e));
                                    }
                                }
                            }
                        }

                        @Override
                        public void onFailure(String msg) {
                            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18003, Process.myPid(), msg);
                        }
                    };
            mInterface.registerOnVolumeChangeListenerCallback(mServiceVolumeNotificationCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18004, Process.myPid(), e);
        }
    }

    private void registerOnEntertainmentMuteStateChangeCallback() {
        /* register on entertainment mute state change listener callback*/
        mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18005, Process.myPid());
        try {
            mServiceIntegerCallback = new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18006, Process.myPid(), result);
                    synchronized (mMuteStateListeners) {
                        for (OnEntertainmentMuteStateListener l : mMuteStateListeners) {
                            try {
                                l.onEntertainmentMuteStateChanged(result);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18181,
                                        Process.myPid(), l.toString());
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18173, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18007, Process.myPid(), msg);
                }
            };
            mInterface.registerOnEntertainmentMuteStateChangeCallback(mServiceIntegerCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18008, Process.myPid(), e);
        }
    }

    private void registerOnAudioSourceStateListenerCallback() {
        /* register audio source state change listener callback*/
        mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18009, Process.myPid());
        try {
            mServiceAudioSourceStateInfoCallback =
                    new IAudioModeServiceAudioSourceStateInfoCallback.Stub() {
                        @Override
                        public void onSuccess(
                                List<AudioSourceStateInfo> stateInfo) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18010, Process.myPid());
                            synchronized (mAudioSourceStateListeners) {
                                for (OnAudioSourceStateListener l : mAudioSourceStateListeners) {
                                    try {
                                        l.onAudioSourceStateChanged(stateInfo);
                                        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18182,
                                                Process.myPid(), l.toString());
                                    } catch (RuntimeException e) {
                                        mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18174, Process.myPid(),
                                                DLog.getErrorTypeFromException(e),
                                                DLog.getErrorLineFromException(e),
                                                DLog.getErrorClassFromException(e),
                                                DLog.getErrorPackageFromException(e));
                                    }
                                }
                            }
                        }

                        @Override
                        public void onFailure(String msg) {
                            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18011, Process.myPid(), msg);
                        }
                    };
            mInterface.registerOnAudioSourceStateListenerCallback(
                    mServiceAudioSourceStateInfoCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18012, Process.myPid(), e);
        }
    }

    private void registerOnRingtoneMuteStateListenerCallback() {
        /* register on ringtone mute state listener callback*/
        mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18134, Process.myPid());
        try {
            mServiceRingtoneMuteStateCallback = new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18135, Process.myPid(), result);
                    synchronized (mRingtoneMuteStateListeners) {
                        for (OnRingtoneMuteStateListener l : mRingtoneMuteStateListeners) {
                            try {
                                l.onMuteStateRingtoneChanged(result);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18183,
                                        Process.myPid(), l.toString());
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18175, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18136, Process.myPid(), msg);
                }
            };
            mInterface.registerOnRingtoneMuteStateListenerCallback(
                    mServiceRingtoneMuteStateCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18137, Process.myPid(), e);
        }
    }

    /**
     * Set IBinder instance to AudioModeManager prior using of any other methods
     *
     * @param iBinder IBinder instance of AudioModeService acquired from Extended Service Manager
     */
    public static synchronized void setBinder(@NonNull IBinder iBinder) {
        DLog.getInstanceForAudModeMgr().i(DLog.LOG_ID_AUDIOMODEMANAGER_18101, Process.myPid());
        sBinder = iBinder;
        sInstance = null;
    }

    /**
     * Interface for a callback that receives actions regarding audio source changes.
     * <p>
     * Used by Entertainment applications.
     *
     * @see #requestSourceChangeStart(int, OnEntertainmentActionListener)
     */
    public interface OnEntertainmentActionListener {

        /**
         * @param audioSourceId AudioSourceID
         * @param action        one of {@link #ACTION_START}, {@link #ACTION_STOP},
         *                      {@link #ACTION_PAUSE}
         *                      {@link #ACTION_RESUME}, {@link #ACTION_WAIT} {@link #ACTION_DENY}
         * @param reasonInfo    information about reason of this action and current entertainment
         *                      and information sources
         */
        void onRequestEntertainmentAction(int audioSourceId, @Action int action,
                @NonNull ReasonInfo reasonInfo);
    }

    /**
     * Interface for a callback that receives actions regarding audio source changes.
     * <p>
     * Used by Entertainment applications.
     *
     * @see #requestTAStart(int, OnTAActionListener)
     * @see #requestTAEnd(int, OnTAActionListener)
     */
    public interface OnTAActionListener {

        /**
         * @param audioSourceId AudioSourceID
         * @param action        one of {@link #ACTION_START}, {@link #ACTION_STOP},
         *                      {@link #ACTION_PAUSE}
         *                      {@link #ACTION_RESUME}, {@link #ACTION_WAIT} {@link #ACTION_DENY}
         * @param reasonInfo    information about reason of this action and current entertainment
         *                      and information sources
         */
        void onRequestTAAction(int audioSourceId, @Action int action,
                @NonNull ReasonInfo reasonInfo);
    }

    /**
     * Interface for a callback that receives actions regarding audio source changes.
     * <p>
     * Used by Information applications.
     *
     * @see #startInterrupt(int, OnInformationActionListener)
     * @see #stopInterrupt(int, OnInformationActionListener)
     */
    public interface OnInformationActionListener {

        /**
         * @param audioSourceId AudioSourceID
         * @param action        one of {@link #ACTION_START}, {@link #ACTION_STOP},
         *                      {@link #ACTION_PAUSE}
         *                      {@link #ACTION_RESUME}, {@link #ACTION_WAIT} {@link #ACTION_DENY}
         * @param reasonInfo    information about reason of this action and current entertainment
         *                      and information sources
         */
        void onRequestInformationAction(int audioSourceId, @Action int action,
                @NonNull ReasonInfo reasonInfo);
    }

    /**
     * Interface for a callback that receives notifications about volume state changes
     *
     * @see #registerOnVolumeChangeListener(OnVolumeStateListener)
     * @see #unregisterOnVolumeChangeListener(OnVolumeStateListener)
     */
    public interface OnVolumeStateListener {

        /**
         * @param volumeGroup   volume group with volume state changed
         * @param volumeLevel   current volume level of this group
         * @param changedByUser true if volume has been changed by user request, false - if it
         *                      has been changed by V-CPU
         */
        void onVolumeStateChanged(@VolumeGroup int volumeGroup, @VolumeLevel int volumeLevel,
                boolean changedByUser);
    }

    /**
     * Interface for a callback that receives notifications about volume state changes with
     * detailed volume changed reason info
     *
     * @see #registerOnVolumeChangeListener(OnVolumeExtendedStateListener)
     * @see #unregisterOnVolumeChangeListener(OnVolumeExtendedStateListener)
     */
    public interface OnVolumeExtendedStateListener {

        /**
         * @param volumeGroup       volume group with volume state changed
         * @param volumeLevel       current volume level of this group
         * @param reason            reason of this volume change (by request, by HW key or
         *                          autocorrection) see @VolumeChangeReason
         * @param volumeLimitStatus Status of KeySense Volume Limit see @KeySenseVolumeLimitStatus
         */
        void onVolumeStateChanged(@VolumeGroup int volumeGroup, @VolumeLevel int volumeLevel,
                @VolumeChangeReason int reason, @KeySenseVolumeLimitStatus int volumeLimitStatus);
    }

    /**
     * Interface for a callback that receives notifications about mute state changes
     *
     * @see #registerOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     * @see #unregisterOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     */
    public interface OnEntertainmentMuteStateListener {

        /**
         * @param muteState muteState {@link #MUTE_OFF} or {@link #MUTE_ON}
         *                  {@link #MUTE_TOGGLE} is not used here
         */
        void onEntertainmentMuteStateChanged(@MuteState int muteState);
    }

    /**
     * Interface for a callback that receives notifications about state changes of all audio sources
     * <p>
     * Android PF Design 6.3.1.3.8.1 Audio state change notification
     *
     * @see #registerOnAudioSourceStateListener(OnAudioSourceStateListener)
     * @see #unregisterOnAudioSourceStateListener(OnAudioSourceStateListener)
     */
    public interface OnAudioSourceStateListener {

        /**
         * @param stateInfo current state of every active audio source in system
         * @see AudioSourceStateInfo
         */
        void onAudioSourceStateChanged(@NonNull List<AudioSourceStateInfo> stateInfo);
    }

    /**
     * Interface for a callback that receives notification about state changes of ringtone mute
     *
     * @see #registerOnRingtoneMuteStateListener(OnRingtoneMuteStateListener)
     * @see #unregisterOnRingtoneMuteStateListener(OnRingtoneMuteStateListener)
     */
    public interface OnRingtoneMuteStateListener {
        /**
         * @param ringtoneMuteState ringtone mute state, one of {@link #RINGTONE_MUTE_ON}, {@link
         *                          #RINGTONE_MUTE_OFF}
         */
        void onMuteStateRingtoneChanged(@RingtoneMuteState int ringtoneMuteState);
    }

    /**
     * Interface for a callback that receives notification about signal source status
     *
     * @see #registerSignalSourceEventCallback(OnSignalSourceStateListener)
     * @see #unregisterSignalSourceEventCallback(OnSignalSourceStateListener)
     */
    public interface OnSignalSourceStateListener {
        /**
         * @param signalSourceStatus notify about Signal Source status
         * @see #SYSSOUND_ACTIVE
         * @see #SYSSOUND_DEACTIVE
         */
        void onSignalSourceChanged(@SystemSoundStatus int signalSourceStatus);
    }

    /**
     * Interface for a callback that receives notification about confirmation tone status
     *
     * @see #registerConfirmationToneEventCallback(OnConfirmationToneStateListener)
     * @see #unregisterConfirmationToneEventCallback(OnConfirmationToneStateListener)
     */
    public interface OnConfirmationToneStateListener {
        /**
         * @param confirmationToneStatus notify about Confirmation Tone status
         * @see #SYSSOUND_ACTIVE
         * @see #SYSSOUND_DEACTIVE
         */
        void onConfirmationToneChanged(@SystemSoundStatus int confirmationToneStatus);
    }

    /**
     * Interface for a callback that receives notification about Alert status
     *
     * @see #registerAlertEventCallback(OnAlertStateListener)
     * @see #unregisterAlertEventCallback(OnAlertStateListener)
     */
    public interface OnAlertStateListener {
        /**
         * @param alertStatus notify about Alert status
         * @see #SYSSOUND_ACTIVE
         * @see #SYSSOUND_DEACTIVE
         */
        void onAlertChanged(@SystemSoundStatus int alertStatus);
    }

    /**
     * Interface for a callback that receives notification about Alert status
     *
     * @see #registerAlertEventCallback(OnAlertStateListener)
     * @see #unregisterAlertEventCallback(OnAlertStateListener)
     */
    public interface OnAudioSettingsChangedListener {
        /**
         * @param audioSettings notify about Alert status
         * @see #SYSSOUND_ACTIVE
         * @see #SYSSOUND_DEACTIVE
         */
        void onAudioSettingsChanged(AudioSettings audioSettings);
    }

    /**
     * Current state of one audio source
     *
     * @see OnAudioSourceStateListener
     * @see #getAudioSourceStateInfo()
     */
    public static final class AudioSourceStateInfo implements Parcelable {

        @AudioSourceIdConstants.AudioSourceId
        public int audioSourceId;
        @AudioSourceState
        public int audioSourceState;
        @AudioSourceType
        public int audioSourceType;
        @Reason
        public int reason;
        @PriorityType
        public int priorityType;
        @AudioSourceIsTA
        public boolean isTA;

        public static final Creator<AudioSourceStateInfo> CREATOR =
                new Creator<AudioSourceStateInfo>() {
                    @Override
                    public AudioSourceStateInfo createFromParcel(Parcel in) {
                        return new AudioSourceStateInfo(in);
                    }

                    @Override
                    public AudioSourceStateInfo[] newArray(int size) {
                        return new AudioSourceStateInfo[size];
                    }
                };

        public AudioSourceStateInfo() {
        }

        protected AudioSourceStateInfo(Parcel in) {
            audioSourceId = in.readInt();
            audioSourceState = in.readInt();
            audioSourceType = in.readInt();
            reason = in.readInt();
            priorityType = in.readInt();
            isTA = in.readInt() != 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(audioSourceId);
            dest.writeInt(audioSourceState);
            dest.writeInt(audioSourceType);
            dest.writeInt(reason);
            dest.writeInt(priorityType);
            dest.writeInt(isTA ? 1 : 0);
        }

        @Override
        public int describeContents() {
            return 0;
        }
    }

    /**
     * ServiceIgnoringVolumeChange request volume groups
     */
    public static final class ResultIgnoringVolumeChange implements Parcelable {

        @IgnoreState
        public int statusVolumeGroup;

        @VolumeGroup
        public int volumeGroup;

        public static final Creator<ResultIgnoringVolumeChange> CREATOR =
                new Creator<ResultIgnoringVolumeChange>() {
                    @Override
                    public ResultIgnoringVolumeChange createFromParcel(Parcel in) {
                        return new ResultIgnoringVolumeChange(in);
                    }

                    @Override
                    public ResultIgnoringVolumeChange[] newArray(int size) {
                        return new ResultIgnoringVolumeChange[size];
                    }
                };

        public ResultIgnoringVolumeChange() {

        }

        protected ResultIgnoringVolumeChange(Parcel in) {
            statusVolumeGroup = in.readInt();
            volumeGroup = in.readInt();
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(statusVolumeGroup);
            dest.writeInt(volumeGroup);
        }
    }

    /**
     * Volume information for all volume groups
     *
     * @see #requestVolume(Callback)
     */
    public static final class VolumeInfo implements Parcelable {

        /**
         * Volumes of every volume group (0-38)
         *
         * @see #VOLUME_GROUP_ENTERTAINMENT
         * @see #VOLUME_GROUP_NAVIGATION
         * @see #VOLUME_GROUP_PHONE
         * @see #VOLUME_GROUP_VR
         * @see #VOLUME_GROUP_RINGTONE
         */
        @VolumeLevel
        public int[] volume;

        /**
         * Current volume group
         *
         * @see #VOLUME_GROUP_ENTERTAINMENT
         * @see #VOLUME_GROUP_NAVIGATION
         * @see #VOLUME_GROUP_PHONE
         * @see #VOLUME_GROUP_VR
         * @see #VOLUME_GROUP_RINGTONE
         */
        @VolumeGroup
        public int currentVolumeGroup;

        public static final Creator<VolumeInfo> CREATOR = new Creator<VolumeInfo>() {
            @Override
            public VolumeInfo createFromParcel(Parcel in) {
                DLog.getInstanceForAudModeMgr().d(
                        DLog.LOG_ID_AUDIOMODEMANAGER_18109, Process.myPid());
                return new VolumeInfo(in);
            }

            @Override
            public VolumeInfo[] newArray(int size) {
                DLog.getInstanceForAudModeMgr().d(
                        DLog.LOG_ID_AUDIOMODEMANAGER_18110, Process.myPid());
                return new VolumeInfo[size];
            }
        };

        public VolumeInfo() {
            DLog.getInstanceForAudModeMgr().i(DLog.LOG_ID_AUDIOMODEMANAGER_18107, Process.myPid());
        }

        protected VolumeInfo(Parcel in) {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18108, Process.myPid());
            volume = in.createIntArray();
            currentVolumeGroup = in.readInt();
        }

        @Override
        public int describeContents() {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18111, Process.myPid());
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18112, Process.myPid());
            dest.writeIntArray(volume);
            dest.writeInt(currentVolumeGroup);
        }
    }

    /**
     * Information about reason of source change
     *
     * @see OnEntertainmentActionListener
     * @see OnInformationActionListener
     */
    public static final class ReasonInfo implements Parcelable {

        /**
         * Reason of source change
         *
         * @see #REASON_SOURCE_CHANGE
         * @see #REASON_INTERRUPT
         * @see #REASON_SHUTDOWN
         * @see #REASON_AUDIOMODE
         */
        @Reason
        public int reason;

        /**
         * AudioSourceId of active Entertainment source
         */
        @AudioSourceIdConstants.AudioSourceId
        public int activeEntertainment;

        /**
         * AudioSourceId of all active Information sources
         */
        @AudioSourceIdConstants.AudioSourceId
        public int[] activeInformations;

        public static final Creator<ReasonInfo> CREATOR = new Creator<ReasonInfo>() {
            @Override
            public ReasonInfo createFromParcel(Parcel in) {
                return new ReasonInfo(in);
            }

            @Override
            public ReasonInfo[] newArray(int size) {
                return new ReasonInfo[size];
            }
        };

        public ReasonInfo() {
        }

        protected ReasonInfo(Parcel in) {
            reason = in.readInt();
            activeEntertainment = in.readInt();
            activeInformations = in.createIntArray();
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(reason);
            dest.writeInt(activeEntertainment);
            dest.writeIntArray(activeInformations);
        }
    }

    /**
     * Completion callback for all async operations.
     * Delivers operation's result or exception is case of error (invalid parameters,
     * timeout waiting for a response from V-CPU, etc)
     * Can be used as <code>Callback<Void></code> for operations returning no value
     */
    public interface Callback<V> {

        /**
         * @param e     exception or null if no error
         * @param value value or null in case of error
         */
        void onResponse(Throwable e, V value);
    }

    /**
     * Audio settings to read from V-CPU
     *
     * @see #requestAudioSetting(Callback)
     */
    public static final class AudioSettings implements Parcelable {

        /**
         * Fade level present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int fadePresent;

        /**
         * Fade level (-9..9)
         */
        @AudioSettingRange
        public int fade;

        /**
         * Balance level present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int balancePresent;

        /**
         * Balance level (-9..9)
         */
        @AudioSettingRange
        public int balance;

        /**
         * Equalizer bass present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int equalizerBassPresent;

        /**
         * Equalizer bass level (-9..9)
         */
        @AudioSettingRange
        public int equalizerBass;

        /**
         * Equalizer mid present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int equalizerMidPresent;

        /**
         * Equalizer mid level (-9..9)
         */
        @AudioSettingRange
        public int equalizerMid;

        /**
         * Equalizer treble present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int equalizerTreblePresent;

        /**
         * Equalizer treble level (-9..9)
         */
        @AudioSettingRange
        public int equalizerTreble;

        /**
         * Speed adjusted volume level present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int speedAdjustedVolumeLevelPresent;

        /**
         * Speed adjusted volume level
         *
         * @see #AUDIO_SETTING_SPEED_ADJ_VOLUME_OFF
         * @see #AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL1
         * @see #AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL2
         * @see #AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL3
         */
        @AudioSettingSpeedAdjVolume
        public int speedAdjustedVolumeLevel;

        /**
         * Surround sound present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int surroundSoundPresent;

        /**
         * Surround sound on/off
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int surroundSoundEnabled;

        /**
         * Loudness present
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int loudnessPresent;

        /**
         * Loudness on/off
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int loudnessEnabled;

        /**
         * AUX presence variable
         * {@link #AUDIO_SETTING_VALUE_ENABLED} if present
         *
         * @see #AUDIO_SETTING_VALUE_DISABLED
         * @see #AUDIO_SETTING_VALUE_ENABLED
         */
        @AudioSettingValue
        public int auxVolumePresent;

        /**
         * AUX volume offset (-3..3) 0 is center
         */
        @AudioSettingAuxVolumeOffset
        public int auxVolumeOffset;

        public static final Creator<AudioSettings> CREATOR = new Creator<AudioSettings>() {
            @Override
            public AudioSettings createFromParcel(Parcel in) {
                DLog.getInstanceForAudModeMgr().d(
                        DLog.LOG_ID_AUDIOMODEMANAGER_18121, Process.myPid());
                return new AudioSettings(in);
            }

            @Override
            public AudioSettings[] newArray(int size) {
                DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18122,
                        Process.myPid(), size);
                return new AudioSettings[size];
            }
        };

        public AudioSettings() {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18119, Process.myPid());
        }

        protected AudioSettings(Parcel in) {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18120, Process.myPid());
            fadePresent = in.readInt();
            fade = in.readInt();
            balancePresent = in.readInt();
            balance = in.readInt();
            equalizerBassPresent = in.readInt();
            equalizerBass = in.readInt();
            equalizerMidPresent = in.readInt();
            equalizerMid = in.readInt();
            equalizerTreblePresent = in.readInt();
            equalizerTreble = in.readInt();
            speedAdjustedVolumeLevelPresent = in.readInt();
            speedAdjustedVolumeLevel = in.readInt();
            surroundSoundPresent = in.readInt();
            surroundSoundEnabled = in.readInt();
            loudnessPresent = in.readInt();
            loudnessEnabled = in.readInt();
            auxVolumePresent = in.readInt();
            auxVolumeOffset = in.readInt();
        }

        @Override
        public int describeContents() {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18123, Process.myPid());
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18124, Process.myPid());
            dest.writeInt(fadePresent);
            dest.writeInt(fade);
            dest.writeInt(balancePresent);
            dest.writeInt(balance);
            dest.writeInt(equalizerBassPresent);
            dest.writeInt(equalizerBass);
            dest.writeInt(equalizerMidPresent);
            dest.writeInt(equalizerMid);
            dest.writeInt(equalizerTreblePresent);
            dest.writeInt(equalizerTreble);
            dest.writeInt(speedAdjustedVolumeLevelPresent);
            dest.writeInt(speedAdjustedVolumeLevel);
            dest.writeInt(surroundSoundPresent);
            dest.writeInt(surroundSoundEnabled);
            dest.writeInt(loudnessPresent);
            dest.writeInt(loudnessEnabled);
            dest.writeInt(auxVolumePresent);
            dest.writeInt(auxVolumeOffset);
        }

        /**
         * Checks if the setting is absent
         *
         * @param setting - setting to be checked
         * @return true - absent
         * false - otherwise
         * @throws IllegalArgumentException if given setting does not exist
         */
        public boolean isSettingAbsent(@AudioSetting int setting) {
            boolean isAbsent;
            switch (setting) {
                case AUDIO_SETTING_FADE:
                    isAbsent = (fadePresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_BALANCE:
                    isAbsent = (balancePresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_EQ_BASS:
                    isAbsent = (equalizerBassPresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_EQ_MID:
                    isAbsent = (equalizerMidPresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_EQ_TREBLE:
                    isAbsent = (equalizerTreblePresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_SPEED_ADJ_VOLUME:
                    isAbsent = (speedAdjustedVolumeLevelPresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_SURROUND_SOUND_ENABLED:
                    isAbsent = (surroundSoundPresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_LOUDNESS_ENABLED:
                    isAbsent = (loudnessPresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                case AUDIO_SETTING_AUX_VOL_OFFSET:
                    isAbsent = (auxVolumePresent == AUDIO_SETTING_VALUE_DISABLED);
                    break;
                default:
                    throw new IllegalArgumentException(String.format(
                            "Invalid setting: [%d]", setting));
            }
            DLog.getInstanceForAudModeMgr().d(
                    DLog.LOG_ID_AUDIOMODEMANAGER_18168, Process.myPid(), setting, isAbsent);
            return isAbsent;
        }

        /**
         * Updates cached settings
         *
         * @param setting - setting to be updated
         * @param value   - new value for the setting
         * @throws IllegalArgumentException if setting does not exist or value is inappropriate
         */
        public void updateSetting(@AudioSetting int setting, int value) {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18166,
                    Process.myPid(), setting, value);
            switch (setting) {
                case AUDIO_SETTING_FADE:
                    fade = value;
                    break;
                case AUDIO_SETTING_BALANCE:
                    balance = value;
                    break;
                case AUDIO_SETTING_EQ_BASS:
                    equalizerBass = value;
                    break;
                case AUDIO_SETTING_EQ_MID:
                    equalizerMid = value;
                    break;
                case AUDIO_SETTING_EQ_TREBLE:
                    equalizerTreble = value;
                    break;
                case AUDIO_SETTING_SPEED_ADJ_VOLUME:
                    speedAdjustedVolumeLevel = value;
                    break;
                case AUDIO_SETTING_SURROUND_SOUND_ENABLED:
                    surroundSoundEnabled = value;
                    break;
                case AUDIO_SETTING_LOUDNESS_ENABLED:
                    loudnessEnabled = value;
                    break;
                case AUDIO_SETTING_AUX_VOL_OFFSET:
                    auxVolumeOffset = value;
                    break;
                default:
                    throw new IllegalArgumentException(
                            String.format("Invalid setting: [%d]", setting));
            }
        }

        /**
         * Replaces settings with new ones
         *
         * @param audioSettings - new settings
         */
        void copySettings(AudioSettings audioSettings) {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18167, Process.myPid());
            fade = audioSettings.fade;
            fadePresent = audioSettings.fadePresent;
            balance = audioSettings.balance;
            balancePresent = audioSettings.balancePresent;
            equalizerBass = audioSettings.equalizerBass;
            equalizerBassPresent = audioSettings.equalizerBassPresent;
            equalizerMid = audioSettings.equalizerMid;
            equalizerMidPresent = audioSettings.equalizerMidPresent;
            equalizerTreble = audioSettings.equalizerTreble;
            equalizerTreblePresent = audioSettings.equalizerTreblePresent;
            speedAdjustedVolumeLevel = audioSettings.speedAdjustedVolumeLevel;
            speedAdjustedVolumeLevelPresent = audioSettings.speedAdjustedVolumeLevelPresent;
            surroundSoundEnabled = audioSettings.surroundSoundEnabled;
            surroundSoundPresent = audioSettings.surroundSoundPresent;
            loudnessEnabled = audioSettings.loudnessEnabled;
            loudnessPresent = audioSettings.loudnessPresent;
            auxVolumeOffset = audioSettings.auxVolumeOffset;
            auxVolumePresent = audioSettings.auxVolumePresent;
        }
    }

    /**
     * Is used for storing requests for Entertainment and Infotainment request
     */
    private final ConcurrentHashMap<String, AudioModeRequest> mAudioModeRequestMap =
            new ConcurrentHashMap<>();

    /**
     * Storing information about requested AudioSourceId
     */
    private static class AudioModeRequest {

        private OnInformationActionListener mInfoListener;
        private OnEntertainmentActionListener mEntListener;
        private OnTAActionListener mTAListener;

        private final int mAudioSourceId;
        private String mKeyId;
        private int mRequestsCount = 1;
        private final AtomicInteger mCurrentAction = new AtomicInteger(ACTION_REQUEST);

        AudioModeRequest(int audioSourceId, OnInformationActionListener listener, String keyId) {
            mAudioSourceId = audioSourceId;
            mInfoListener = listener;
            mKeyId = keyId;
        }

        AudioModeRequest(int audioSourceId, OnEntertainmentActionListener listener, String keyId) {
            mAudioSourceId = audioSourceId;
            mEntListener = listener;
            mKeyId = keyId;
        }

        AudioModeRequest(int audioSourceId, OnTAActionListener listener, String keyId) {
            mAudioSourceId = audioSourceId;
            mTAListener = listener;
            mKeyId = keyId;
        }

        public int getAudioSourceId() {
            DLog.getInstanceForAudModeMgr().d(DLog.LOG_ID_AUDIOMODEMANAGER_18128,
                    Process.myPid(), mAudioSourceId);
            return mAudioSourceId;
        }

        public String getKeyId() {
            return mKeyId;
        }

        public OnEntertainmentActionListener getEntListener() {
            return mEntListener;
        }

        public OnInformationActionListener getInfoListener() {
            return mInfoListener;
        }

        public OnTAActionListener getTAListener() {
            return mTAListener;
        }

        public void increaseCounter() {
            ++mRequestsCount;
        }

        public void decreaseCounter() {
            --mRequestsCount;
        }

        public int getCounter() {
            return mRequestsCount;
        }

        public int getCurrentAction() {
            return mCurrentAction.get();
        }

        public void setCurrentAction(int currentAction) {
            mCurrentAction.set(currentAction);
        }
    }

    private AudioModeRequest findIdRequest(int audioSourceId,
            OnInformationActionListener listener) {
        mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18014, Process.myPid(), audioSourceId);
        String id = genKey(listener, audioSourceId);
        return mAudioModeRequestMap.get(id);
    }

    private AudioModeRequest findIdRequest(int audioSourceId,
            OnTAActionListener listener) {
        mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18015, Process.myPid(), audioSourceId);
        String id = genKey(listener, audioSourceId);
        return mAudioModeRequestMap.get(id);
    }

    private String genKey(Object object, int audioSourceId) {
        if (object == null) {
            return this.toString() + "_" + audioSourceId + "_" + Process.myPid();
        } else {
            return this.toString() + object.toString() + "_" + audioSourceId + "_"
                    + Process.myPid();
        }
    }

    private AudioModeRequest findByKey(String key) {
        return mAudioModeRequestMap.get(key);
    }

    private void registerAudioIdRequest(AudioModeRequest amRequest) {
        String key = amRequest.getKeyId();
        mAudioModeRequestMap.put(key, amRequest);
    }

    private void unregisterAudioModeRequest(AudioModeRequest amRequest) {
        amRequest.decreaseCounter();

        if (amRequest.getCounter() <= 0) {
            String key = amRequest.getKeyId();
            mAudioModeRequestMap.remove(key);
        }
    }

    private final IAudioModeServiceEntertainmentCallback mAudioModeServiceEntertainmentCallback =
            new IAudioModeServiceEntertainmentCallback.Stub() {
                @Override
                public void dispatchAction(int audioSourceId, String clientId, int action,
                        ReasonInfo reasonInfo) throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18151, Process.myPid(),
                            audioSourceId, action, reasonInfo + "");
                    final AudioModeRequest audioModeRequest = findByKey(clientId);
                    if (audioModeRequest != null) {
                        audioModeRequest.setCurrentAction(action);

                        final OnEntertainmentActionListener listenerEnt =
                                audioModeRequest.getEntListener();
                        if (listenerEnt != null) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18152,
                                    Process.myPid(), audioSourceId);
                            try {
                                listenerEnt.onRequestEntertainmentAction(audioSourceId, action,
                                        reasonInfo);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18177,
                                        Process.myPid(), audioSourceId);
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18169, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                            if (action == ACTION_STOP) {
                                unregisterAudioModeRequest(audioModeRequest);
                            }
                        } else {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18153,
                                    Process.myPid(), audioSourceId);
                        }
                    }
                }

                @Override
                public void unregisterEntertainmentRequest(String clientId) throws RemoteException {
                    final AudioModeRequest audioModeRequest = findByKey(clientId);
                    if (audioModeRequest != null) {
                        unregisterAudioModeRequest(audioModeRequest);
                    }
                }
            };

    private final IAudioModeServiceInformationCallback mAudioModeServiceInformationCallback =
            new IAudioModeServiceInformationCallback.Stub() {
                @Override
                public void dispatchAction(int audioSourceId, String clientId, int action,
                        ReasonInfo reasonInfo) throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18154, Process.myPid(),
                            audioSourceId, action, reasonInfo + "");
                    final AudioModeRequest audioModeRequest = findByKey(clientId);
                    if (audioModeRequest != null) {
                        final OnInformationActionListener listenerInfo =
                                audioModeRequest.getInfoListener();
                        if (listenerInfo != null) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18155,
                                    Process.myPid(), audioSourceId);
                            try {
                                listenerInfo.onRequestInformationAction(audioSourceId, action,
                                        reasonInfo);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18178,
                                        Process.myPid(), audioSourceId);
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18170, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        } else {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18156,
                                    Process.myPid(), audioSourceId);
                        }
                    }
                }
            };

    private final IAudioModeServiceTACallback mAudioModeServiceTACallback =
            new IAudioModeServiceTACallback.Stub() {
                @Override
                public void dispatchAction(int audioSourceId, String clientId, int action,
                        ReasonInfo reasonInfo) throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18157, Process.myPid(),
                            audioSourceId, action, reasonInfo + "");
                    final AudioModeRequest audioModeRequest = findByKey(clientId);
                    if (audioModeRequest != null) {
                        final OnTAActionListener listenerTA = audioModeRequest.getTAListener();
                        if (listenerTA != null) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18158,
                                    Process.myPid(), audioSourceId);
                            try {
                                listenerTA.onRequestTAAction(audioSourceId, action, reasonInfo);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18179,
                                        Process.myPid(), audioSourceId);
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18171, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        } else {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18159,
                                    Process.myPid(), audioSourceId);
                        }
                    }
                }
            };

    /**
     * Checks if this audioSourceId exists
     *
     * @param audioSourceId Audio Source Id
     * @return true when ID valid or false when invalid
     */
    private boolean isValidAudioSourceId(int audioSourceId) {
        return (audioSourceId > 0
                && audioSourceId <= AudioSourceIdConstants.AUDIOSOURCE_ID_MAX_VALUE);
    }

    /**
     * Creates ReasonInfo for invalid audioSourceID, which is required to notify the listener
     *
     * @param reason reason for action
     * @return generated ReasonInfo
     */
    private ReasonInfo getReasonInfoForInvalidId(@Reason int reason) {
        ReasonInfo reasonInfo = new ReasonInfo();

        ArrayList<Integer> activeInformationsList = new ArrayList<>();
        List<AudioSourceStateInfo> audioStateInfoList = getAudioSourceStateInfo();

        for (AudioSourceStateInfo info : audioStateInfoList) {
            if (info.audioSourceType == AUDIOSOURCE_TYPE_ENTERTAINMENT) {
                reasonInfo.activeEntertainment = info.audioSourceId;
            } else if (info.audioSourceType == AUDIOSOURCE_TYPE_INFORMATION) {
                activeInformationsList.add(info.audioSourceId);
            } else {
                // No need to add other types of sources to ReasonInfo
            }
        }
        reasonInfo.activeInformations = activeInformationsList.stream().mapToInt(i -> i).toArray();
        reasonInfo.reason = reason;
        return reasonInfo;
    }

    /**
     * The 1stPartyApp/AppService asks for the switch of the Entertainment source to
     * AudioModeManager by specifying the AudioSourceID. AudioModeManager requests a stop request
     * to the current source app and to V-CPU to change audio path and notifies the app of the
     * source change completion. 1stPartyApp/AppService receives this notice and starts playing.
     * <p>
     * Android PF Design 6.3.1.3.2.1 Basic sequence(Source change of the entertainment source)
     *
     * @param audioSourceId audioSourceId
     * @param listener      OnEntertainmentActionListener instance
     */
    public void requestSourceChangeStart(int audioSourceId,
            @NonNull final OnEntertainmentActionListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18022, Process.myPid(),
                audioSourceId, listener.toString());

        if (!isValidAudioSourceId(audioSourceId)) {
            listener.onRequestEntertainmentAction(audioSourceId, ACTION_DENY,
                    getReasonInfoForInvalidId(REASON_SOURCE_CHANGE));
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18219, Process.myPid(),
                    audioSourceId, listener.toString());
            return;
        }
        try {
            String key = genKey(listener, audioSourceId);

            if (shouldSendSourceChangeRequest(audioSourceId, key, listener)) {
                mInterface.requestEntertainmentSourceChangeStart(audioSourceId,
                        mAudioModeServiceEntertainmentCallback, key);
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18023, Process.myPid(), e);
        }
    }

    /**
     * The 1stPartyApp/AppService asks for the switch of the Entertainment TA source to
     * AudioModeManager by specifying the AudioSourceID. AudioModeManager requests a stop request
     * to the current source app and to V-CPU to change audio path and notifies the app of the
     * source change completion. 1stPartyApp/AppService receives this notice and starts playing.
     * <p>
     * Android PF Design 6.3.1.3.2.1 Basic sequence(Source change of the entertainment source)
     *
     * @param audioSourceId audioSourceId
     * @param listener      OnTAActionListener instance
     * @see #requestTAEnd(int, OnTAActionListener)
     */
    public void requestTAStart(int audioSourceId,
            @NonNull final OnTAActionListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18024,
                Process.myPid(), audioSourceId, listener.toString());

        if (!isValidAudioSourceId(audioSourceId)) {
            listener.onRequestTAAction(audioSourceId, ACTION_DENY,
                    getReasonInfoForInvalidId(REASON_SOURCE_CHANGE));
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18220, Process.myPid(),
                    audioSourceId, listener.toString());
            return;
        }
        try {
            AudioModeRequest modeReq = new AudioModeRequest(audioSourceId, listener,
                    genKey(listener, audioSourceId));
            registerAudioIdRequest(modeReq);
            mInterface.requestTASourceChangeStart(audioSourceId, mAudioModeServiceTACallback,
                    modeReq.getKeyId());
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18025, Process.myPid(), e);
        }
    }

    /**
     * The 1stPartyApp/AppService notifies AudioModeManager that it has stopped audio playback.
     * <p>
     * Android PF Design 6.3.1.3.2.1 Basic sequence(Source change of the entertainment source)
     *
     * @param audioSourceId audioSourceId
     * @param listener      OnTAActionListener (the same listener instance from
     *                      {@link #requestTAStart(int, OnTAActionListener)}
     */
    public void requestTAEnd(int audioSourceId, @NonNull OnTAActionListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18026, Process.myPid(),
                audioSourceId, listener.toString());

        if (!isValidAudioSourceId(audioSourceId)) {
            listener.onRequestTAAction(audioSourceId, ACTION_DENY,
                    getReasonInfoForInvalidId(REASON_SOURCE_CHANGE));
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18221, Process.myPid(),
                    audioSourceId, listener.toString());
            return;
        }
        AudioModeRequest audioModeRequest = findIdRequest(audioSourceId, listener);
        if (audioModeRequest != null) {
            try {
                mInterface.requestTASourceChangeEnd(audioSourceId, mAudioModeServiceTACallback,
                        audioModeRequest.getKeyId());
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18027, Process.myPid(), e);
            }
            unregisterAudioModeRequest(audioModeRequest);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18163, Process.myPid());
            throw (new IllegalStateException(
                    "Trying to release not requested or already released audioSourceId"));
        }
    }

    /**
     * The 1stPartyApp/AppService requests TA cancel during TA is playing.
     * AudioModeManager switches the Audio Path and motifies App/AppService of resuming of current
     * source.
     * <p>
     * Android PF Design 6.3.1.3.3.4 Basic sequence (TA cancel)
     *
     * @see #requestTAStart(int, OnTAActionListener)
     * @see #requestTAEnd(int, OnTAActionListener)
     */
    public void requestTACancel() {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18160, Process.myPid());
        try {
            mInterface.requestTACancel();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18161, Process.myPid(), e);
        }
    }

    /**
     * Send a request to obtain current audio mode state.
     * <p>
     * Android PF Design 6.3.1.3.9 Audio mode
     *
     * @param callback Notifies current status of audio mode.
     * @see #AUDIO_MODE_OFF
     * @see #AUDIO_MODE_ON
     * @see #AUDIO_MODE_ON_NOT_START_ENTERTAINMENT
     */
    public void requestAudioModeState(@NonNull final Callback<Integer> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18032, Process.myPid(), callback.toString());
        try {
            mInterface.requestAudioModeState(new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18033, Process.myPid());
                    callback.onResponse(null, result);
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18034, Process.myPid(), msg);
                    callback.onResponse(new RuntimeException(msg), null);
                }
            });
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18035, Process.myPid());
            callback.onResponse(e, null);
        }
    }

    /**
     * 1stPartyApp/AppService uses AudioSourceID and requests the interrupt of the Information
     * source to AudioModeManager. AudioModeManager judges the interrupt by an interrupt priority.
     * When an interrupt is possible, AudioModeManager demands pause ({@link #ACTION_PAUSE})
     * from the current source (Entertainment, Information) and changes Audio Path. And
     * AudioModeManager notifies the origin of requisition of an interrupt request judgement result.
     * The 1stPartyApp/AppService will start playing if the notification allows to play.
     * <p>
     * Android PF Design 6.3.1.3.3 Interrupt control of the information source
     *
     * @param audioSourceId AudioSourceID of Information source
     * @param listener      OnInformationActionListener instance
     * @see #stopInterrupt(int, OnInformationActionListener)
     * @see #cancelInterrupt(int)
     */
    public void startInterrupt(int audioSourceId, @NonNull OnInformationActionListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18036,
                Process.myPid(), audioSourceId, listener.toString());

        if (!isValidAudioSourceId(audioSourceId)) {
            listener.onRequestInformationAction(audioSourceId, ACTION_DENY,
                    getReasonInfoForInvalidId(REASON_INTERRUPT));
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18222, Process.myPid(),
                    audioSourceId, listener.toString());
            return;
        }
        try {
            AudioModeRequest modeReq = new AudioModeRequest(audioSourceId, listener,
                    genKey(listener, audioSourceId));
            registerAudioIdRequest(modeReq);
            mInterface.startInterrupt(audioSourceId, mAudioModeServiceInformationCallback,
                    modeReq.getKeyId());
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18037, Process.myPid(), e);
        }
    }

    /**
     * When the interrupt of the Information source is finished, 1stPartyApp/AppService notifies
     * AudioModeManager about interrupt end of the Information source. AudioModeManager switches
     * Audio Path and notifies current source App to resume ({@link #ACTION_RESUME}).
     * <p>
     * Android PF Design 6.3.1.3.3 Interrupt control of the information source
     *
     * @param audioSourceId AudioSourceID of Information source
     * @param listener      OnInformationActionListener (the same listener instance from
     *                      {@link #startInterrupt(int, OnInformationActionListener)})
     * @see #startInterrupt(int, OnInformationActionListener)
     * @see #cancelInterrupt(int)
     */
    public void stopInterrupt(int audioSourceId, @NonNull OnInformationActionListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18038, Process.myPid(),
                audioSourceId, listener.toString());

        if (!isValidAudioSourceId(audioSourceId)) {
            listener.onRequestInformationAction(audioSourceId, ACTION_DENY,
                    getReasonInfoForInvalidId(REASON_INTERRUPT));
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18223, Process.myPid(),
                    audioSourceId, listener.toString());
            return;
        }
        AudioModeRequest audioModeRequest = findIdRequest(audioSourceId, listener);
        if (audioModeRequest != null) {
            try {
                mInterface.stopInterrupt(audioSourceId, mAudioModeServiceInformationCallback,
                        audioModeRequest.getKeyId());
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18039, Process.myPid(), e);
            }
            unregisterAudioModeRequest(audioModeRequest);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18162, Process.myPid());
            throw (new IllegalStateException(
                    "Trying to release not requested or already released audioSourceId"));
        }
    }

    /**
     * AudioModeManager requests stop of the current information source when 1stPartyApp/AppService
     * requests interrupt cancel of the information source during interrupt of Information source.
     * <p>
     * Android PF Design 6.3.1.3.3 Interrupt control of the information source
     *
     * @param priorityType priority type
     * @see #PRIORITY_TYPE_ECALL
     * @see #PRIORITY_TYPE_VR
     * @see #PRIORITY_TYPE_HFP
     * @see #PRIORITY_TYPE_NAV
     * @see #PRIORITY_TYPE_APP_TTS
     * @see #startInterrupt(int, OnInformationActionListener)
     * @see #stopInterrupt(int, OnInformationActionListener)
     */
    public void cancelInterrupt(@PriorityType int priorityType) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18040, Process.myPid(), priorityType);
        try {
            mInterface.cancelInterrupt(priorityType);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18041, Process.myPid(), e);
        }
    }

    /**
     * Classify the case of audioSourceId to generate {@link AudioAttributes}
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-M (type - AudioAttributes(Addr) for Andr. Routing)
     *
     * @param audioSourceId 1stPartyApp/AppService id
     * @return case of audioSourceId according of which to generate {@link AudioAttributes}
     * @author Ihor Pylypenko
     */
    private String classifyType(int audioSourceId) {
        mDLog.d(DLog.LOG_ID_AUDIOMODEMANAGER_18042, Process.myPid(), audioSourceId);
        final String INVALID_TYPE = "";
        String type;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IP_RADIO:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_OUT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_OWNERSMANUAL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_STARTUP_SOUND:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC:
                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18043, Process.myPid(), audioSourceId);
                type = ENTERTAINMENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18044, Process.myPid(), audioSourceId);
                type = NAVI;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18045, Process.myPid(), audioSourceId);
                type = TEL_16;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18046, Process.myPid(), audioSourceId);
                type = TEL_24;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18047, Process.myPid(), audioSourceId);
                type = ALTERNATE;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
                type = TEL_8;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
                type = TEL_32;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
                type = TEL_48;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
                type = TEL_VR;
                break;
            default:
                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18048, Process.myPid(), audioSourceId);
                type = INVALID_TYPE;
                break;
        }
        return type;
    }

    /**
     * Generate AudioAttributes for given AudioSourceID.
     * <p>
     * Android PF Design 6.3.1.4.3 The method that application appoints a route
     *
     * @param audioSourceId identity of requesting audio source
     * @return generated AudioAttributes for AudioSourceID
     */
    @NonNull
    public AudioAttributes getAudioAttributes(int audioSourceId) {
        String tag = "addr=";
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18049, Process.myPid(), audioSourceId);

        AudioAttributes.Builder aBuilder = new AudioAttributes.Builder();

        // add socket name into tag for eavb case or constant device address for usb case,
        // else add source type.
        // Skipping adding usage and type criterias to attributes for ECALL EAVB and USB devices.
        if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL_TBM_EAVB) {
            tag += ECALL_TBM_SKT_NAME;
        } else if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL_TBM_USB) {
            tag += ECALL_TBM_USB_NAME;
        } else {
            int contentType;
            int usage;
            String sourceType = classifyType(audioSourceId);

            tag += sourceType;

            switch (sourceType) {
                case ENTERTAINMENT:
                    contentType = AudioAttributes.CONTENT_TYPE_MUSIC;
                    usage = AudioAttributes.USAGE_MEDIA;
                    break;
                case TEL_8:
                case TEL_16:
                case TEL_24:
                case TEL_32:
                case TEL_48:
                case TEL_VR:
                    contentType = AudioAttributes.CONTENT_TYPE_MUSIC;
                    usage = AudioAttributes.USAGE_VOICE_COMMUNICATION;
                    break;
                case NAVI:
                    contentType = AudioAttributes.CONTENT_TYPE_SPEECH;
                    usage = AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE;
                    break;
                case ALTERNATE:
                    contentType = AudioAttributes.CONTENT_TYPE_SPEECH;
                    usage = AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY;
                    break;
                default:
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18164, Process.myPid());
                    throw new IllegalArgumentException("Unknown AudioSourceId");
            }

            aBuilder.setContentType(contentType);
            aBuilder.setUsage(usage);
        }

        aBuilder.addTag(tag);

        return aBuilder.build();
    }

    /**
     * Sends request to V-CPU to set volume level of particular volume group.
     * <p>
     * Android PF Design 6.3.1.5 Volume control
     *
     * @param volumeGroup volume group for which sets volume level
     * @param volumeLevel volume level, range 0..38
     * @throws IllegalArgumentException in case of wrong value of volumeLevel parameter
     * @see #VOLUME_GROUP_ENTERTAINMENT
     * @see #VOLUME_GROUP_NAVIGATION
     * @see #VOLUME_GROUP_PHONE
     * @see #VOLUME_GROUP_VR
     * @see #VOLUME_GROUP_RINGTONE
     * @see #requestVolume(Callback)
     */
    public void requestChangeVolume(@VolumeGroup int volumeGroup, @VolumeLevel int volumeLevel) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18050, Process.myPid());
        if ((volumeLevel < VOLUME_LEVEL_BOTTOM_RANGE) || (volumeLevel > VOLUME_LEVEL_TOP_RANGE)) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18165, Process.myPid());
            throw new IllegalArgumentException(
                    String.format("Volume level value can not be equal to [%d]",
                            volumeLevel));
        }
        try {
            mInterface.requestChangeVolume(volumeGroup, volumeLevel);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18051, Process.myPid(), e);
        }
    }

    /**
     * Sends request to V-CPU to get a current volume information.
     * <p>
     * Android PF Design 6.3.1.5 Volume control
     *
     * @param callback callback that receives VolumeInfo in response from V-CPU
     * @see #requestChangeVolume(int, int)
     */
    public void requestVolume(@NonNull Callback<VolumeInfo> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18052, Process.myPid(), callback.toString());
        try {
            mInterface.requestVolume(new IAudioModeServiceVolumeInfoCallback.Stub() {
                @Override
                public void onSuccess(VolumeInfo volumeInfo) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18053, Process.myPid());
                    callback.onResponse(null, volumeInfo);
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18054, Process.myPid(), msg);
                    callback.onResponse(new RuntimeException(msg), null);
                }
            });
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18055, Process.myPid());
            callback.onResponse(e, null);
        }
    }

    /**
     * Register listener of volume change notification.
     * <p>
     * Android PF Design 6.3.1.5 Volume control
     *
     * @param listener volume state listener
     * @see #unregisterOnVolumeChangeListener(OnVolumeStateListener)
     * @see #requestVolume(Callback)
     * @see #requestChangeVolume(int, int)
     */
    public void registerOnVolumeChangeListener(@NonNull OnVolumeStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18056, Process.myPid(), listener.toString());
        synchronized (mServiceVolumeNotificationLock) {
            if (allVolumeStateListenersEmpty()) {
                registerOnVolumeChangeListenerCallback();
            }
            synchronized (mVolumeStateListeners) {
                mVolumeStateListeners.add(listener);
            }
        }
    }

    /**
     * Un-Register listener of volume change notification.
     * <p>
     * Android PF Design 6.3.1.5 Volume control
     *
     * @param listener volume state listener
     * @see #registerOnVolumeChangeListener(OnVolumeStateListener)
     * @see #requestVolume(Callback)
     * @see #requestChangeVolume(int, int)
     */
    public void unregisterOnVolumeChangeListener(@NonNull OnVolumeStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18057, Process.myPid(), listener.toString());
        synchronized (mServiceVolumeNotificationLock) {
            synchronized (mVolumeStateListeners) {
                mVolumeStateListeners.remove(listener);
            }
            if (allVolumeStateListenersEmpty()) {
                try {
                    mInterface.unregisterOnVolumeChangeListenerCallback(
                            mServiceVolumeNotificationCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18058, Process.myPid(), e);
                }
            }
        }
    }

    /**
     * Register listener of volume change notification.
     * <p>
     * Android PF Design 6.3.1.5 Volume control
     *
     * @param listener volume state listener
     * @see #unregisterOnVolumeChangeListener(OnVolumeStateListener)
     * @see #requestVolume(Callback)
     * @see #requestChangeVolume(int, int)
     */
    public void registerOnVolumeChangeListener(@NonNull OnVolumeExtendedStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18216, Process.myPid(), listener.toString());
        synchronized (mServiceVolumeNotificationLock) {
            if (allVolumeStateListenersEmpty()) {
                registerOnVolumeChangeListenerCallback();
            }
            synchronized (mVolumeExtendedStateListeners) {
                mVolumeExtendedStateListeners.add(listener);
            }
        }
    }

    /**
     * Un-Register listener of volume change notification.
     * <p>
     * Android PF Design 6.3.1.5 Volume control
     *
     * @param listener volume state listener
     * @see #registerOnVolumeChangeListener(OnVolumeStateListener)
     * @see #requestVolume(Callback)
     * @see #requestChangeVolume(int, int)
     */
    public void unregisterOnVolumeChangeListener(@NonNull OnVolumeExtendedStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18217, Process.myPid(), listener.toString());
        synchronized (mServiceVolumeNotificationLock) {
            synchronized (mVolumeExtendedStateListeners) {
                mVolumeExtendedStateListeners.remove(listener);
            }
            if (allVolumeStateListenersEmpty()) {
                try {
                    mInterface.unregisterOnVolumeChangeListenerCallback(
                            mServiceVolumeNotificationCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18218, Process.myPid(), e);
                }
            }
        }
    }

    private boolean allVolumeStateListenersEmpty() {
        return mVolumeStateListeners.isEmpty() && mVolumeExtendedStateListeners.isEmpty();
    }

    /**
     * 1stPartyApp/AppService acquires AudioSourceID of LastAudio.
     * <p>
     * Android PF Design 6.3.1.8.4.2 LastAudio sequence(1stPartyApp/AppService)
     *
     * @param callback returns LastAudio info (AudioSourceId)
     */
    public void requestLastAudio(@NonNull final Callback<Integer> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18059, Process.myPid(), callback.toString());
        try {
            mInterface.requestLastAudio(new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18060, Process.myPid(), result);
                    callback.onResponse(null, result);
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18061, Process.myPid(), msg);
                    callback.onResponse(new RuntimeException(msg), null);
                }
            });
        } catch (RemoteException e) {
            /* thrown when the connection has been broken */
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18062, Process.myPid());
            callback.onResponse(e, null);
        }
    }

    /**
     * Request to change Entertainment mute state (On/Off/Toggle). After V-CPU changes mute state
     * AudioModeManager notifies 1stPartyApp/AppService.
     * <p>
     * Android PF Design 6.3.1.5.5.2 Mute control from 1stPartyApp/AppService
     *
     * @param mute new mute state
     * @see #MUTE_OFF
     * @see #MUTE_ON
     * @see #MUTE_TOGGLE
     * @see #requestEntertainmentMuteState(Callback)
     * @see #registerOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     * @see #unregisterOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     */
    public void requestChangeEntertainmentMute(@MuteState int mute) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18063, Process.myPid(), mute);
        try {
            mInterface.requestChangeEntertainmentMute(mute);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18064, Process.myPid(), e);
        }
    }

    /**
     * Acquire the current Mute state to 1stPartyApp/AppService.
     * <p>
     * Android PF Design 6.3.1.5.5.2 Mute control from 1stPartyApp/AppService
     *
     * @param callback callback notifies current mute state
     * @see #requestChangeEntertainmentMute(int)
     * @see #registerOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     * @see #unregisterOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     */
    public void requestEntertainmentMuteState(@NonNull Callback<Integer> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18065, Process.myPid(), callback.toString());
        try {
            mInterface.requestMuteState(new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18066, Process.myPid());
                    callback.onResponse(null, result);
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18067, Process.myPid(), msg);
                    callback.onResponse(new RuntimeException(msg), null);
                }
            });
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18068, Process.myPid());
            callback.onResponse(e, null);
        }
    }

    /**
     * Register callback that receives notifications about mute state changes.
     * <p>
     * Android PF Design 6.3.1.5.5.2 Mute control from 1stPartyApp/AppService
     *
     * @param listener listener receives notifications about mute state changes
     * @see #unregisterOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     * @see #requestEntertainmentMuteState(Callback)
     * @see #requestChangeEntertainmentMute(int)
     */
    public void registerOnEntertainmentMuteStateChangeListener(
            @NonNull OnEntertainmentMuteStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18069, Process.myPid(), listener.toString());
        synchronized (mServiceIntegerLock) {
            if (mMuteStateListeners.isEmpty()) {
                registerOnEntertainmentMuteStateChangeCallback();
            }
            synchronized (mMuteStateListeners) {
                if (mMuteStateListeners.isEmpty()) {
                    requestEntertainmentMuteState((Throwable e, Integer value) -> {
                        if (e == null) {
                            try {
                                listener.onEntertainmentMuteStateChanged(value);
                            } catch (RuntimeException runtimeException) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18176, Process.myPid(),
                                        DLog.getErrorTypeFromException(runtimeException),
                                        DLog.getErrorLineFromException(runtimeException),
                                        DLog.getErrorClassFromException(runtimeException),
                                        DLog.getErrorPackageFromException(runtimeException));
                            }
                        } else {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18070, Process.myPid());
                        }
                    });
                }
                mMuteStateListeners.add(listener);
            }
        }
    }

    /**
     * Un-Register callback that receives notifications about mute state changes.
     * <p>
     * Android PF Design 6.3.1.5.5.2 Mute control from 1stPartyApp/AppService
     *
     * @param listener listener receives notifications about mute state changes
     * @see #registerOnEntertainmentMuteStateChangeListener(OnEntertainmentMuteStateListener)
     * @see #requestEntertainmentMuteState(Callback)
     * @see #requestChangeEntertainmentMute(int)
     */
    public void unregisterOnEntertainmentMuteStateChangeListener(
            @NonNull OnEntertainmentMuteStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18071, Process.myPid(), listener.toString());
        synchronized (mServiceIntegerLock) {
            synchronized (mMuteStateListeners) {
                mMuteStateListeners.remove(listener);
            }
            if (mMuteStateListeners.isEmpty()) {
                try {
                    mInterface.unregisterOnEntertainmentMuteStateChangeCallback(
                            mServiceIntegerCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18072, Process.myPid(), e);
                }
            }
        }
    }

    /**
     * Requests V-CPU to play the Entertainment And Information Alerts.
     * <p>
     * CFTS019 7.1.6.2.3  Entertainment and Information Alerts (R1L Add)
     *
     * @param type type of Entertainment and Information Alerts
     * @see #ALERT_TYPE_1
     * @see #ALERT_TYPE_2
     * @see #ALERT_TYPE_3
     * @see #ALERT_TYPE_4
     * @see #ALERT_TYPE_5
     * @see #ALERT_TYPE_6
     * @see #ALERT_TYPE_7
     * @see #ALERT_TYPE_8
     * @see #ALERT_TYPE_9
     */
    public void playAlert(@AlertType int type) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18079, Process.myPid(), type);
        try {
            mInterface.requestEntertainmentAndInformationAlertsPlay(type);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18080, Process.myPid(), e);
        }
    }

    /**
     * Play Confirmation Tone.
     * <p>
     * CFTS019 7.1.6.2.2  Confirmation Tones (R1L Add)
     *
     * @param type confirmation tone type
     * @see #CONFIRMATION_TONE_1
     * @see #CONFIRMATION_TONE_2
     * @see #CONFIRMATION_TONE_3
     * @see #CONFIRMATION_TONE_4
     * @see #CONFIRMATION_TONE_5
     */
    public void playConfirmationTone(@ConfirmationTones int type) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18081, Process.myPid(), type);
        try {
            mInterface.requestConfirmationPlayTone(type);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18082, Process.myPid(), e);
        }
    }

    /**
     * Sends change AudioSetting request to V-CPU.
     * Uses for setting AudioSetting information such as the sound quality for
     * 1stPartyApp/AppService.
     * Setting app (1stPartyApp/AppService) uses this API to set AudioSetting information to
     * V-CPU. V-CPU sets AudioSetting information to AUDIODSP and backs it up.
     * <p>
     * Android PF Design 6.3.1.7  Audio settings
     *
     * @param setting  AudioSetting of sound quality for 1stPartyApp/AppService
     * @param value    value of AudioSetting
     * @param callback completion callback that indicates changing of AudioSetting
     */
    public void requestChangeAudioSetting(@AudioSetting int setting, int value,
            @NonNull Callback<Void> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18083, Process.myPid(), callback.toString());
        try {
            mInterface.requestChangeAudioSetting(setting, value,
                    new IAudioModeServiceCallback.Stub() {
                        @Override
                        public void onSuccess() {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18084, Process.myPid());
                            callback.onResponse(null, null);
                        }

                        @Override
                        public void onFailure(String msg) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18085, Process.myPid(), msg);
                            callback.onResponse(new RuntimeException(msg), null);
                        }
                    });
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18086, Process.myPid(), e);
        }
    }

    /**
     * Sends request to V-CPU for getting current AudioSetting.
     * Uses for getting AudioSetting information such as the sound quality for
     * 1stPartyApp/AppService.
     * In addition, the Setting app (1stPartyApp/AppService) uses this API to retrieve and
     * displays AudioSetting information from V-CPU.
     * <p>
     * Android PF Design 6.3.1.7  Audio settings
     *
     * @param callback callback that receives AudioSettings in response from V-CPU
     */
    public void requestAudioSetting(@NonNull Callback<AudioSettings> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18087, Process.myPid(), callback.toString());
        try {
            mInterface.requestAudioSetting(new IAudioModeServiceAudioSettingsCallback.Stub() {
                @Override
                public void onSuccess(AudioSettings audioSettings) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18088, Process.myPid());
                    callback.onResponse(null, audioSettings);
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18089, Process.myPid(), msg);
                    callback.onResponse(new RuntimeException(msg), null);
                }
            });
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18090, Process.myPid(), e);
        }
    }

    /**
     * Register callback that will be notified on all audio state changes.
     * <p>
     * Android PF Design 6.3.1.3.8.1 Audio state change notification
     *
     * @param listener audio source state notification callback
     * @see #unregisterOnAudioSourceStateListener(OnAudioSourceStateListener)
     */
    public void registerOnAudioSourceStateListener(@NonNull OnAudioSourceStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18091, Process.myPid(), listener.toString());
        synchronized (mServiceAudioSourceStateInfoLock) {
            if (mAudioSourceStateListeners.isEmpty()) {
                registerOnAudioSourceStateListenerCallback();
            }
            synchronized (mAudioSourceStateListeners) {
                mAudioSourceStateListeners.add(listener);
            }
        }
    }

    /**
     * Unregister callback that will be notified on all audio state changes.
     * <p>
     * Android PF Design 6.3.1.3.8.1 Audio state change notification
     *
     * @param listener audio source state notification callback
     * @see #registerOnAudioSourceStateListener(OnAudioSourceStateListener)
     */
    public void unregisterOnAudioSourceStateListener(@NonNull OnAudioSourceStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18092, Process.myPid(), listener.toString());
        synchronized (mServiceAudioSourceStateInfoLock) {
            synchronized (mAudioSourceStateListeners) {
                mAudioSourceStateListeners.remove(listener);
            }
            if (mAudioSourceStateListeners.isEmpty()) {
                try {
                    mInterface.unregisterOnAudioSourceStateListenerCallback(
                            mServiceAudioSourceStateInfoCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18093, Process.myPid(), e);
                }
            }
        }
    }

    /**
     * Getting function gets the same information when information of state change is notified.
     * <p>
     * Android PF Design 6.3.1.3.8.2 Audio state change information getting
     *
     * @return current state of all audio sources
     * @see #registerOnAudioSourceStateListener(OnAudioSourceStateListener)
     * @see #unregisterOnAudioSourceStateListener(OnAudioSourceStateListener)
     */
    @NonNull
    public List<AudioSourceStateInfo> getAudioSourceStateInfo() {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18094, Process.myPid());
        List<AudioSourceStateInfo> stateInfo = new ArrayList<>();
        try {
            stateInfo = mInterface.getAudioSourceStateInfo();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18095, Process.myPid(), e);
        }
        return stateInfo;
    }

    /**
     * Change arbitration table condition for the given current and new type.
     * <p>
     * Android PF Design 6.3.1.3.7.1 Arbitration table dynamic condition change
     *
     * @param currentType          current audio source type in Arbitration table
     * @param newType              new audio source type in Arbitration table
     * @param arbitrationCondition new condition for the given current and new type
     */
    public void setArbitrationTableCondition(@ArbitrationType int currentType,
            @ArbitrationType int newType,
            @ArbitrationCondition int arbitrationCondition) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18096, Process.myPid(),
                currentType, newType, arbitrationCondition);
        try {
            mInterface.setArbitrationTableCondition(currentType, newType, arbitrationCondition);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18097, Process.myPid(), e);
        }
    }

    /**
     * Get current ArbitrationCondition for the given current and new type.
     * <p>
     * Android PF Design 6.3.1.3.7.1 Arbitration table dynamic condition change
     *
     * @param currentType current audio source type in Arbitration table
     * @param newType     new audio source type in Arbitration table
     * @return ArbitrationCondition for the given current and new type
     */
    @ArbitrationCondition
    public int getArbitrationTableCondition(@ArbitrationType int currentType,
            @ArbitrationType int newType) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18098, Process.myPid());
        int arbitrationCondition = ARBITRATION_CONDITION_DENY;
        try {
            arbitrationCondition = mInterface.getArbitrationTableCondition(currentType, newType);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18099, Process.myPid(), e);
        }
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18100, Process.myPid(), arbitrationCondition);
        return arbitrationCondition;
    }

    /**
     * Register callback that will be notified about all ringtone mute state changes
     * <p>
     * Android PF Design 6.3.1.5.5.2.1 Ringtone mute control from 1stPartyApp/AppService
     *
     * @param listener ringtone mute state notification callback
     * @see #unregisterOnRingtoneMuteStateListener(OnRingtoneMuteStateListener)
     */
    public void registerOnRingtoneMuteStateListener(@NonNull OnRingtoneMuteStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18138, Process.myPid(), listener.toString());
        synchronized (mServiceRingtoneMuteStateLock) {
            if (mRingtoneMuteStateListeners.isEmpty()) {
                registerOnRingtoneMuteStateListenerCallback();
            }
            synchronized (mRingtoneMuteStateListeners) {
                mRingtoneMuteStateListeners.add(listener);
            }
        }
    }

    /**
     * Unregister callback that will be notified about all ringtone mute state changes
     * <p>
     * Android PF Design 6.3.1.5.5.2.1 Ringtone mute control from 1stPartyApp/AppService
     *
     * @param listener ringtone mute state notification callback
     * @see #registerOnRingtoneMuteStateListener(OnRingtoneMuteStateListener)
     */
    public void unregisterOnRingtoneMuteStateListener(
            @NonNull OnRingtoneMuteStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18139, Process.myPid(), listener.toString());
        synchronized (mServiceRingtoneMuteStateLock) {
            synchronized (mRingtoneMuteStateListeners) {
                mRingtoneMuteStateListeners.remove(listener);
            }
            if (mRingtoneMuteStateListeners.isEmpty()) {
                try {
                    mInterface.unregisterOnRingtoneMuteStateListenerCallback(
                            mServiceRingtoneMuteStateCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18140, Process.myPid(), e);
                }
            }
        }
    }

    /**
     * Request ringtone mute state change
     * <p>
     * Android PF Design 6.3.1.5.5.2.1 Ringtone mute control from 1stPartyApp/AppService
     *
     * @param ringtoneMuteState ringtone mute state {@link #RINGTONE_MUTE_OFF}, {@link
     *                          #RINGTONE_MUTE_ON}
     */
    public void requestChangeRingtoneMute(@RingtoneMuteState int ringtoneMuteState) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18141, Process.myPid(), ringtoneMuteState);
        try {
            mInterface.requestChangeRingtoneMute(ringtoneMuteState);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18142, Process.myPid(), e);
        }
    }

    /**
     * Sends request for ignoring volume change control during Mute
     * <p>
     * Android PF Design 6.3.1.5.5.1.5 Ignoring volume change control
     *
     * @param volumeGroup volume group for ignoring volume change control
     * @param callback    audio source state notification callback
     */

    public void requestIgnoringVolumeChange(@IgnoreState int mute, @VolumeGroup int volumeGroup,
            @NonNull Callback<ResultIgnoringVolumeChange> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18147,
                Process.myPid(), mute, volumeGroup, callback.toString());
        try {
            mInterface.requestIgnoringVolumeChange(mute, volumeGroup,
                    new IAudioModeServiceIgnoringVolumeChangeCallback.Stub() {
                        @Override
                        public void onSuccess(ResultIgnoringVolumeChange ignoringVolumeChange) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18148, Process.myPid());
                            callback.onResponse(null, ignoringVolumeChange);
                        }

                        @Override
                        public void onFailure(String msg) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18149, Process.myPid(), msg);
                            callback.onResponse(new RuntimeException(msg), null);
                        }
                    });
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18150, Process.myPid(), e);
        }
    }


    /**
     * Register callback that will be notified about Signal Source state changes
     * <p>
     * Add interface to notify SignalSource event to client application
     *
     * @param listener that notify state of Signal Source
     */
    public void registerSignalSourceEventCallback(@NonNull OnSignalSourceStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18184, Process.myPid(), listener.toString());
        synchronized (mServiceSignalSourceLock) {
            if (mSignalSourceListeners.isEmpty()) {
                createSignalSourceEventCallback();
            }
            synchronized (mSignalSourceListeners) {
                mSignalSourceListeners.add(listener);
            }
        }
    }

    /**
     * Unregister callback that will be notified about Signal Source state changes
     * <p>
     * cleanup interface to notify SignalSource event to client application
     *
     * @param listener that notify state of Signal Source
     */
    public void unregisterSignalSourceEventCallback(
            @NonNull final OnSignalSourceStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18185, Process.myPid(), listener.toString());
        synchronized (mServiceSignalSourceLock) {
            synchronized (mSignalSourceListeners) {
                mSignalSourceListeners.remove(listener);
            }
            if (mSignalSourceListeners.isEmpty()) {
                try {
                    mInterface.unregisterOnSignalSourceNotification(
                            mSignalSourceEventCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18186, Process.myPid(), e);
                }
            }
        }
    }

    private void createSignalSourceEventCallback() {
        /* create signal source change listener callback*/
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18187, Process.myPid());
        try {
            mSignalSourceEventCallback = new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18188, Process.myPid(), result);
                    synchronized (mSignalSourceListeners) {
                        for (OnSignalSourceStateListener l : mSignalSourceListeners) {
                            try {
                                l.onSignalSourceChanged(result);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18189,
                                        Process.myPid(), l.toString());
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18190, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18191, Process.myPid(), msg);
                }
            };
            mInterface.registerOnSignalSourceNotification(mSignalSourceEventCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18192, Process.myPid(), e);
        }
    }

    /**
     * Register callback that will be notified about Confirmation Tone state changes
     * <p>
     * Add interface to notify SignalSource event to client application
     *
     * @param listener that notify state of Signal Source
     */
    public void registerConfirmationToneEventCallback(
            @NonNull OnConfirmationToneStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18193, Process.myPid(), listener.toString());
        synchronized (mServiceConfirmationToneLock) {
            if (mConfirmationToneListeners.isEmpty()) {
                createConfirmationToneEventCallback();
            }
            synchronized (mConfirmationToneListeners) {
                mConfirmationToneListeners.add(listener);
            }
        }
    }

    /**
     * Unegister callback that will be notified about Confirmation Tone state changes
     * <p>
     * Cleanup interface to notify Confirmation Tone event to client application
     *
     * @param listener that notify state of Signal Source
     */
    public void unregisterConfirmationToneEventCallback(
            @NonNull OnConfirmationToneStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18194, Process.myPid(), listener.toString());
        synchronized (mServiceConfirmationToneLock) {
            synchronized (mConfirmationToneListeners) {
                mConfirmationToneListeners.remove(listener);
            }
            if (mConfirmationToneListeners.isEmpty()) {
                try {
                    mInterface.unregisterOnConfirmationToneNotification(
                            mConfirmationToneEventCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18195, Process.myPid(), e);
                }
            }
        }
    }

    private void createConfirmationToneEventCallback() {
        /* create confirmation tone listener callback*/
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18196, Process.myPid());
        try {
            mConfirmationToneEventCallback = new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18197, Process.myPid(), result);
                    synchronized (mConfirmationToneListeners) {
                        for (OnConfirmationToneStateListener l : mConfirmationToneListeners) {
                            try {
                                l.onConfirmationToneChanged(result);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18198,
                                        Process.myPid(), l.toString());
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18199, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18200, Process.myPid(), msg);
                }
            };
            mInterface.registerOnConfirmationToneNotification(mConfirmationToneEventCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18201, Process.myPid(), e);
        }
    }

    /**
     * Register callback that will be notified about Entertainment/Information alert state changes
     * <p>
     * Add interface to notify Entertainment/Information event to client application
     *
     * @param listener that notify state of Entertainment/Information alert
     */
    public void registerAlertEventCallback(@NonNull OnAlertStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18202, Process.myPid(), listener.toString());
        synchronized (mServiceAlertLock) {
            if (mAlertListeners.isEmpty()) {
                createAlertEventCallback();
            }
            synchronized (mAlertListeners) {
                mAlertListeners.add(listener);
            }
        }
    }

    /**
     * Unregister callback that will be notified about Entertainment/Information alert state changes
     * <p>
     * Cleanup interface to notify Entertainment/Information event to client application
     *
     * @param listener that notify state of Entertainment/Information alert
     */
    public void unregisterAlertEventCallback(@NonNull OnAlertStateListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18203, Process.myPid(), listener.toString());
        synchronized (mServiceAlertLock) {
            synchronized (mAlertListeners) {
                mAlertListeners.remove(listener);
            }
            if (mAlertListeners.isEmpty()) {
                try {
                    mInterface.unregisterOnAlertNotification(
                            mAlertEventCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18204, Process.myPid(), e);
                }
            }
        }
    }

    private void createAlertEventCallback() {
        /* create alert listener callback*/
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18205, Process.myPid());
        try {
            mAlertEventCallback = new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18206, Process.myPid(), result);
                    synchronized (mAlertListeners) {
                        for (OnAlertStateListener l : mAlertListeners) {
                            try {
                                l.onAlertChanged(result);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18207,
                                        Process.myPid(), l.toString());
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18208, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18209, Process.myPid(), msg);
                }
            };
            mInterface.registerOnAlertNotification(mAlertEventCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18210, Process.myPid(), e);
        }
    }

    /**
     * Request to change Entertainment source forcibly
     * <p>
     * Android PF 6.3.1.3.10 Entertainment source change at Profile Change
     *
     * @param audioSourceId audioSourceId
     * @param listener      OnEntertainmentActionListener instance
     */
    public void requestForceSourceChangeStart(int audioSourceId,
            final OnEntertainmentActionListener listener) {

        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18211, Process.myPid(),
                audioSourceId, listener.toString());

        if (!isValidAudioSourceId(audioSourceId)) {
            listener.onRequestEntertainmentAction(audioSourceId, ACTION_DENY,
                    getReasonInfoForInvalidId(REASON_SOURCE_CHANGE));
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18224, Process.myPid(),
                    audioSourceId, listener.toString());
            return;
        }
        try {
            String key = genKey(listener, audioSourceId);

            if (shouldSendSourceChangeRequest(audioSourceId, key, listener)) {
                mInterface.requestForceSourceChangeStart(audioSourceId,
                        mAudioModeServiceEntertainmentCallback, key);
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18212, Process.myPid(), e);
        }
    }

    /**
     * Check whether forced source change or source change should be sent:
     * check if request already exists and  its current action is {@link #ACTION_START}
     *
     * @param audioSourceId audioSourceId
     * @param key           key for requests map
     * @param listener      OnEntertainmentActionListener instance
     * @return true if request should be sent, false if shouldn't
     * @see #requestSourceChangeStart(int, OnEntertainmentActionListener)
     * @see #requestForceSourceChangeStart(int, OnEntertainmentActionListener)
     */
    private boolean shouldSendSourceChangeRequest(int audioSourceId, String key,
            OnEntertainmentActionListener listener) {
        boolean shouldSendRequest = true;

        AudioModeRequest modeReq = findByKey(key);
        if (modeReq != null) {
            if (modeReq.getCurrentAction() == ACTION_START) {
                // no request is required, source id is started
                shouldSendRequest = false;
            }
            modeReq.increaseCounter();
        } else {
            modeReq = new AudioModeRequest(audioSourceId, listener, key);
            registerAudioIdRequest(modeReq);
        }
        return shouldSendRequest;
    }

    /**
     * Change EndPointStream for R1L-R eAVB(WL)
     */
    public interface OnEndPointStreamChangeListener {
        void onEndPointStreamChangeAction(int action);
    }


    public void registerOnEndPointStreamChangeListener(
            @NonNull OnEndPointStreamChangeListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_1824A, Process.myPid(), listener.toString());
        synchronized (mEndPointServiceResponseLock) {
            mOnEndPointStreamChangeListener = listener;
            if (mEndPointNotificationCallback == null) {
                createEndPointNotificationCallback();
            }
        }
    }

    private void createEndPointNotificationCallback() {
        try {
            mEndPointNotificationCallback =
                    new IAudioModeServiceEndPointNotificationCallback.Stub() {
                        @Override
                        public void dispatchNotification(int action) {
                            mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18225, Process.myPid(), action);
                            mEndPointStreamCurrentAction = action;
                            try {
                                mOnEndPointStreamChangeListener.onEndPointStreamChangeAction(
                                        action);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18227,
                                        Process.myPid(),
                                        mOnEndPointStreamChangeListener.toString());
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18228, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    };
            mInterface.registerOnAudioModeServiceEndPointNotificationCallback(
                    mEndPointNotificationCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18229, Process.myPid(), e);
        }
    }

    public void unregisterOnEndPointStreamChangeListener(
            @NonNull OnEndPointStreamChangeListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18231, Process.myPid(), listener.toString());
        synchronized (mEndPointServiceResponseLock) {
            if (listener == mOnEndPointStreamChangeListener) {
                try {
                    mInterface.unregisterOnAudioModeServiceEndPointNotificationCallback(
                            mEndPointNotificationCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18230, Process.myPid(), e);
                }
                mOnEndPointStreamChangeListener = null;
                mEndPointNotificationCallback = null;
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18233);
            }
        }
    }

    public int setEndPointStreamChangeResult(int result) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18232, Process.myPid(), result);
        if (mOnEndPointStreamChangeListener != null) {
            if (mGen5FeaturesStatus == GEN5_FEATURES_NOT_REQUESTED) {
                try {
                    mGen5FeaturesStatus = mInterface.isGen5FeaturesActive() ? GEN5_FEATURES_ACTIVE
                            : GEN5_FEATURES_DISABLED;
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18248, Process.myPid(), e);
                    mGen5FeaturesStatus = GEN5_FEATURES_DISABLED;
                }
            }
            synchronized (mEndPointServiceResponseLock) {
                try {
                    if (mGen5FeaturesStatus == GEN5_FEATURES_ACTIVE) {
                        switch (result) {
                            case END_POINT_NO_ERROR:
                                mIsEndPointStartFirstAttempt = true;
                                mInterface.setEndPointStreamChangeResult(result);
                                break;
                            default:
                                if (mIsEndPointStartFirstAttempt) {
                                    mIsEndPointStartFirstAttempt = false;
                                    mOnEndPointStreamChangeListener.onEndPointStreamChangeAction(
                                            mEndPointStreamCurrentAction);
                                } else {
                                    mIsEndPointStartFirstAttempt = true;
                                    mInterface.setEndPointStreamChangeResult(result);
                                }
                                break;
                        }
                    } else {
                        mInterface.setEndPointStreamChangeResult(result);
                        switch (result) {
                            case END_POINT_NO_ERROR:
                                //TODO: what to do in all cases
                                break;
                            default:
                                //TODO: log error
                                break;
                        }
                    }
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18249, Process.myPid(), e);
                }
            }
            return 0;
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18234);
            return 1;
        }
    }

    /**
     * Request to check the availability of surround sound
     * The integer parameter to a callback can be one of the following:
     * {@link #SURROUND_AVAILABLE_FALSE} or {@link #SURROUND_AVAILABLE_TRUE}
     *
     * @param callback Callback to notify the surround sound availability
     */
    public void requestSurroundSoundAvailable(@NonNull Callback<Integer> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18235, Process.myPid(), callback);
        try {
            mInterface.requestSurroundSoundAvailable(new IAudioModeServiceIntegerCallback.Stub() {
                @Override
                public void onSuccess(int result) throws RemoteException {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18236, Process.myPid(), result);
                    callback.onResponse(null, result);
                }

                @Override
                public void onFailure(String msg) throws RemoteException {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18237, Process.myPid(), msg);
                    callback.onResponse(new RuntimeException(msg), null);
                }
            });
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18238, Process.myPid(), e);
            callback.onResponse(e, null);
        }
    }

    /**
     * Register a callback to receive a notification when surround sound availability is changed
     * The integer parameter to a callback can be one of the following:
     * {@link #SURROUND_AVAILABLE_FALSE} or {@link #SURROUND_AVAILABLE_TRUE}
     *
     * @param callback Registered callback
     */
    public void registerOnSurroundSoundAvailableListener(@NonNull Callback<Integer> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18239, Process.myPid(), callback);
        synchronized (mSurroundSoundLock) {
            if (mSurroundSoundAvailableCallbacks.isEmpty()) {
                try {
                    mInterface.registerOnSurroundSoundAvailableListener(
                            mOnSurroundSoundAvailableListener);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_1823A, Process.myPid(), e);
                    callback.onResponse(e, null);
                    return;
                }
            }
            mSurroundSoundAvailableCallbacks.add(callback);
        }
    }

    /**
     * Unregister a callback registered with
     * {@link #registerOnSurroundSoundAvailableListener(Callback)}
     *
     * @param callback Unregistered callback
     */
    public void unregisterOnSurroundSoundAvailableListener(@NonNull Callback<Integer> callback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_1823B, Process.myPid(), callback);
        synchronized (mSurroundSoundLock) {
            mSurroundSoundAvailableCallbacks.remove(callback);
            if (mSurroundSoundAvailableCallbacks.isEmpty()) {
                try {
                    mInterface.unregisterOnSurroundSoundAvailableListener(
                            mOnSurroundSoundAvailableListener);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_1823C, Process.myPid(), e);
                    callback.onResponse(e, null);
                }
            }
        }
    }

    /**
     * Register callback that will be notified about Entertainment/Information alert state changes
     * <p>
     * Add interface to notify Entertainment/Information event to client application
     *
     * @param listener that notify state of Entertainment/Information alert
     */
    public void registerOnAudioSettingsChangedListener(@NonNull OnAudioSettingsChangedListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_1823F, Process.myPid(), listener.toString());
        synchronized (mServiceAudioSettingsLock) {
            if (mAudioSettingsListeners.isEmpty()) {
                createAudioSettingsCallback();
            }
            synchronized (mAudioSettingsListeners) {
                mAudioSettingsListeners.add(listener);
            }
        }
    }

    /**
     * Unregister callback that will be notified about Entertainment/Information alert state changes
     * <p>
     * Cleanup interface to notify Entertainment/Information event to client application
     *
     * @param listener that notify state of Entertainment/Information alert
     */
    public void unregisterOnAudioSettingsChangedListener(@NonNull OnAudioSettingsChangedListener listener) {
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18240, Process.myPid(), listener.toString());
        synchronized (mServiceAudioSettingsLock) {
            synchronized (mAlertListeners) {
                mAudioSettingsListeners.remove(listener);
            }
            if (mAudioSettingsListeners.isEmpty()) {
                try {
                    mInterface.unregisterOnAudioSettingsChangedListener(
                            mAudioSettingsChangedCallback);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18241, Process.myPid(), e);
                }
            }
        }
    }

    private void createAudioSettingsCallback() {
        /* create alert listener callback*/
        mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18242, Process.myPid());
        try {
            mAudioSettingsChangedCallback = new IAudioModeServiceAudioSettingsCallback.Stub() {
                @Override
                public void onSuccess(AudioSettings result) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18243, Process.myPid(), result);
                    synchronized (mAudioSettingsListeners) {
                        for (OnAudioSettingsChangedListener l : mAudioSettingsListeners) {
                            try {
                                l.onAudioSettingsChanged(result);
                                mDLog.i(DLog.LOG_ID_AUDIOMODEMANAGER_18244,
                                        Process.myPid(), l.toString());
                            } catch (RuntimeException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18245, Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String msg) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18246, Process.myPid(), msg);
                }
            };
            mInterface.registerOnAudioSettingsChangedListener(mAudioSettingsChangedCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODEMANAGER_18247, Process.myPid(), e);
        }
    }
}
