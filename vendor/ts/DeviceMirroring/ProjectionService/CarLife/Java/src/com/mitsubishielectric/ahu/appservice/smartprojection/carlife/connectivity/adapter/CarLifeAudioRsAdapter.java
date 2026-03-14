///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeAudioRsAdapter.java
/// @brief   CarLife audio focus adapter.
/// @details CarLife audio focus adapter.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-22
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-22                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceChangeNotify;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.ConnectivityManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import android.media.AudioManager;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * audio focus adapter.
 */
public class CarLifeAudioRsAdapter implements ResourceChangeNotify {

    private static final String TAG = "CarLifeAudioRsAdapter";
    private static CarLifeAudioRsAdapter mInstance;
    private static ResourceManager mResourceManager;

    private static final int AUDIO_TYPE_NONE = -1;
    private static final int AUDIO_TYPE_MEDIA = 0;
    private static final int AUDIO_TYPE_TTS = 1;
    private static final int AUDIO_TYPE_VR = 2;
    private static final int AUDIOFOCUS_LOSS = -1;
    private static final int AUDIOFOCUS_GAIN = 1;
    private static final int CARLIFE_VR_MODULE_ID = 4;
    private static final int VR_STATUS_RECORD_IDLE = 0;
    private static final int MUTE_STATE_OFF = 0;
    private static final int MUTE_STATE_ON  = 1;
    private static final int KEYCODE_MEDIA_START = 0x0000001F;
    private static final int KEYCODE_MEDIA_STOP = 0x00000020;

    private static boolean hasMediaFocus = false;
    private static boolean hasTTSFocus = false;
    private static boolean hasVRFocus = false;
    private boolean mIsMuteBySelf = false;
    private ProjectionMediaMetadata mMediaMetadata = null;
    private static Lock lock = new ReentrantLock();

    /**
     * get CarLifeAudioRsAdapter instance.
     */
    public static synchronized CarLifeAudioRsAdapter getInstance() {
        if (mInstance == null) {
            mInstance = new CarLifeAudioRsAdapter();
        }
        return mInstance;
    }

    /**
     * init adapter.
     * @param resourceManager   resourceManager instance
     */
    public void init(ResourceManager resourceManager) {
        LogUtil.info(TAG, "init resourceManager:" + resourceManager);
        mResourceManager = resourceManager;
        if (mResourceManager != null) {
            mResourceManager.registerResourceNotify(this);
        }
    }

    public void unInit() {
        LogUtil.info(TAG,"unInit");
        if (mResourceManager != null) {
            mResourceManager.unregisterResourceNotify(this);
        }
        releaseGrantedAudioFocus();
        mIsMuteBySelf = false;
    }

    private CarLifeAudioRsAdapter() {

    }

    /**
     * requestAudioFocus.
     * @param type focus type
     */
    public int requestAudioFocus(int type) {
        lock.lock();
        LogUtil.info(TAG, "<----Enter requestAudioFocus");
        LogUtil.info(TAG, "requestAudioFocus:type" + type);
        int ret = AudioManager.AUDIOFOCUS_REQUEST_FAILED;
        try {
            ResourceConst.AudioFocusRequest audioFocusType =
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_DEFAULT;
            if (type == AUDIO_TYPE_MEDIA) {
                if (hasMediaFocus) {
                    LogUtil.info(TAG, "<----Exit have AUDIO_TYPE_MEDIA focus return");
                    return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
                }
            } else if (type == AUDIO_TYPE_TTS) {
                if (hasTTSFocus) {
                    LogUtil.info(TAG, "<----Exit have AUDIO_TYPE_TTS focus return");
                    return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
                }
            } else if (type == AUDIO_TYPE_VR) {
                if (hasVRFocus) {
                    LogUtil.info(TAG, "<----Exit have AUDIO_TYPE_VR focus return");
                    return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
                }
                if (ConnectivityManager.getInstance().getPhoneStatus()
                     == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                    LogUtil.info(TAG, "<----Exit Phone status is active return");
                    ConnectivityManager.getInstance().sendModuleControl(
                            CARLIFE_VR_MODULE_ID, VR_STATUS_RECORD_IDLE);
                    return AudioManager.AUDIOFOCUS_REQUEST_FAILED;
                }
            } else {
                LogUtil.info(TAG, "<----Exit error focus type return");
                return AudioManager.AUDIOFOCUS_REQUEST_FAILED;
            }
            if (mResourceManager == null) {
                LogUtil.info(TAG, "mResourceManager is null");
                return AudioManager.AUDIOFOCUS_REQUEST_FAILED;
            }
            switch (type) {
                case AUDIO_TYPE_MEDIA:
                    audioFocusType = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_MEDIA_GAIN;
                    break;
                case AUDIO_TYPE_TTS:
                    audioFocusType = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_NAVI_GAIN;
                    break;
                case AUDIO_TYPE_VR:
                    audioFocusType = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_VR_GAIN;
                    break;
                default:
                    LogUtil.info(TAG, "audio focus type error type:" + type);
                    break;
            }
            int result = mResourceManager.requestAudioFocus(audioFocusType);
            LogUtil.info(TAG, "requestAudioFocus result:" + result);
            if (result != ResourceConst.AudioFocusReqResult
                    .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                LogUtil.info(TAG, "requestAudioFocus AUDIOFOCUS_REQUEST_FAILED");
                ret = AudioManager.AUDIOFOCUS_REQUEST_FAILED;
                if (type == AUDIO_TYPE_VR) {
                    ConnectivityManager.getInstance().sendModuleControl(
                            CARLIFE_VR_MODULE_ID, VR_STATUS_RECORD_IDLE);
                }
            } else {
                if (type == AUDIO_TYPE_TTS) {
                    mResourceManager.duckAudio(ResourceManager.DUCK_AUDIO_MODE_CL);
                    LogUtil.info(TAG, "duckAudio");
                }
                switch (type) {
                    case AUDIO_TYPE_MEDIA:
                        hasMediaFocus = true;
                        ConnectivityManager.getInstance().clearCarLifeLocalIpcMediaInfo();
                        updateCarlifeMediaMetaData();
                        break;
                    case AUDIO_TYPE_TTS:
                        hasTTSFocus = true;
                        break;
                    case AUDIO_TYPE_VR:
                        hasVRFocus = true;
                        break;
                    default:
                        break;
                }
                ret = AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            }
        } finally {
            lock.unlock();
            LogUtil.info(TAG, "<----Exit requestAudioFocus ret " + ret);
        }
        return ret;
    }

    /**
     * abondomAudioFocus.
     * @param type focus type
     */
    public int abondomAudioFocus(int type) {
        lock.lock();
        int ret = AudioManager.AUDIOFOCUS_REQUEST_FAILED;
        try {
            LogUtil.info(TAG, "<----Enter abondomAudioFocus" + type);
            LogUtil.info(TAG, "abondomAudioFocus:type" + type);

            if (type == AUDIO_TYPE_MEDIA) {
                if (!hasMediaFocus) {
                    LogUtil.info(TAG, "<----Exit don't have AUDIO_TYPE_MEDIA focus return");
                    return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
                }
            } else if (type == AUDIO_TYPE_TTS) {
                if (!hasTTSFocus) {
                    LogUtil.info(TAG, "<----Exit don't have AUDIO_TYPE_TTS focus return");
                    return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
                }
            } else if (type == AUDIO_TYPE_VR) {
                if (!hasVRFocus) {
                    LogUtil.info(TAG, "<----Exit don't have AUDIO_TYPE_VR focus return");
                    return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
                }
            } else {
                LogUtil.info(TAG, "<----Exit error focus type return");
                return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            }

            if (mResourceManager == null) {
                LogUtil.info(TAG, "mResourceManager is null");
                return AudioManager.AUDIOFOCUS_REQUEST_FAILED;
            }

            ResourceConst.AudioFocusRequest audioFocusType =
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_DEFAULT;

            switch (type) {
                case AUDIO_TYPE_MEDIA:
                    audioFocusType = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_MEDIA_RELEASE;
                    break;
                case AUDIO_TYPE_TTS:
                    audioFocusType = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_NAVI_RELEASE;
                    break;
                case AUDIO_TYPE_VR:
                    audioFocusType = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_VR_RELEASE;
                    break;
                default:
                    LogUtil.info(TAG, "audio focus type error type:" + type);
                    break;
            }

            int result = mResourceManager.requestAudioFocus(audioFocusType);
            LogUtil.info(TAG, "abondomAudioFocus result:" + result);
            if (result != ResourceConst.AudioFocusReqResult
                    .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                LogUtil.info(TAG, "abondomAudioFocus AUDIOFOCUS_REQUEST_FAILED");
                ret = AudioManager.AUDIOFOCUS_REQUEST_FAILED;
            } else {
                if (type == AUDIO_TYPE_TTS) {
                    mResourceManager.unDuckAudio(ResourceManager.DUCK_AUDIO_MODE_CL);
                    LogUtil.info(TAG, "unDuckAudio");
                }

                switch (type) {
                    case AUDIO_TYPE_MEDIA:
                        hasMediaFocus = false;
                        break;
                    case AUDIO_TYPE_TTS:
                        hasTTSFocus = false;
                        break;
                    case AUDIO_TYPE_VR:
                        hasVRFocus = false;
                        break;
                    default:
                        break;
                }
                ret = AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            }
        } finally {
            lock.unlock();
            LogUtil.info(TAG, "<----Exit abondomAudioFocus ret " + ret);
        }
        return ret;
    }

    private void releaseGrantedAudioFocus() {
        LogUtil.info(TAG, "releaseGrantedAudioFocus");
        abondomAudioFocus(AUDIO_TYPE_MEDIA);
        abondomAudioFocus(AUDIO_TYPE_TTS);
        abondomAudioFocus(AUDIO_TYPE_VR);
    }

    /**
     * Set media info.
     *
     * @param mediaInfo  Media info.
     */
    public void setMediaInfo(MediaInfo mediaInfo) {
        LogUtil.info(TAG, "setMediaInfo");
        if (mediaInfo != null) {
            mMediaMetadata = new ProjectionMediaMetadata();
            mMediaMetadata.setSong(mediaInfo.getSong());
            mMediaMetadata.setArtist(mediaInfo.getArtist());
            mMediaMetadata.setAlbum(mediaInfo.getAlbum());
            mMediaMetadata.setAlbumArt(mediaInfo.getAlbumArt());
            mMediaMetadata.setDurationSeconds(mediaInfo.getDuration());
            mMediaMetadata.setTotalTracks(mediaInfo.getPlaylistNum());
        } else {
            LogUtil.info(TAG, "setMediaInfo mediaInfo is null");
        }
    }

    /**
     * Clear media info.
     *
     */
    public void clearMediaInfo() {
        LogUtil.info(TAG, "clearMediaInfo");
        mMediaMetadata = null;
    }

    /**
     * The method of update media meta data.
     *
     */
    public void updateCarlifeMediaMetaData() {
        LogUtil.verbose(TAG, "updateCarlifeMediaMetaData mMediaMetadata:"
            + (mMediaMetadata == null));
        ProjectionMediaMetadata metaData;
        if (mMediaMetadata != null) {
            metaData = mMediaMetadata;
        } else {
            metaData = new ProjectionMediaMetadata();
            metaData.setSong("");
            metaData.setAlbum("");
            metaData.setArtist("");
            metaData.setAlbumArt(null);
            metaData.setArtworkPath(null);
            metaData.setPlaylist("");
            metaData.setDurationSeconds(0);
            metaData.setRatings(0);
            metaData.setProgress(0);
        }
        SubDisplayManager.getInstance().notifyMediaMetadataChange(metaData);
    }

    /**
     * Has Carlife media focus.
     * @return the hasMediaFocus
     */
    public static boolean hasMediaFocus() {
        lock.lock();
        boolean retHasMediaFocus = hasMediaFocus;
        lock.unlock();
        return retHasMediaFocus;
    }

    /**
     * Notify Projection Application screen focus has been changed.
     *
     * @param selfAudioId  current audio.
     * @param causeAudioId causeAudioId audio.
     * @param focusChange  lose audio focus type.
     * @param isHfpCall    isHfpCall.
     */
    @Override
    public void audioFocusChangedTo(ResourceConst.AudioId selfAudioId,
            ResourceConst.AudioId causeAudioId,
            ResourceConst.AudioFocusNotify focusChange,
            boolean isHfpCall) {
        LogUtil.info(TAG, "audioFocusChangedTo HU audio focus change"
            + " selfAudioId is "  + selfAudioId
            + " causeAudioId is " + causeAudioId
            + " focusChange is " + focusChange);

        int focusChangeType = 0;
        int audioChangeType = AUDIO_TYPE_NONE;
        switch (focusChange) {
            case AUDIOFOCUS_GAIN:
                if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA) {
                    audioChangeType = AUDIO_TYPE_MEDIA;
                    updateCarlifeMediaMetaData();
                } else {
                    audioChangeType = AUDIO_TYPE_NONE;
                }
                focusChangeType = AUDIOFOCUS_GAIN;
                break;
            case AUDIOFOCUS_VR_GAIN:
                audioChangeType = AUDIO_TYPE_VR;
                focusChangeType = AUDIOFOCUS_GAIN;
                break;
            case AUDIOFOCUS_NAVI_GAIN:
                audioChangeType = AUDIO_TYPE_TTS;
                focusChangeType = AUDIOFOCUS_GAIN;
                break;
            case AUDIOFOCUS_LOSS:
                if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA) {
                    audioChangeType = AUDIO_TYPE_MEDIA;
                } else if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_NAVI) {
                    audioChangeType = AUDIO_TYPE_TTS;
                } else if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_VR) {
                    audioChangeType = AUDIO_TYPE_VR;
                } else {
                    LogUtil.info(TAG, "audioFocusChangedTo error selfAudioId " + selfAudioId);
                }
                LogUtil.info(TAG, "audioFocusChangedTo AUDIOFOCUS_LOSS ");
                focusChangeType = AUDIOFOCUS_LOSS;
                if (audioChangeType != AUDIO_TYPE_NONE) {
                    abondomAudioFocus(audioChangeType);
                }
                break;
            case AUDIOFOCUS_LOSS_TRANSIENT:
            case AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA) {
                    audioChangeType = AUDIO_TYPE_MEDIA;
                } else if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_NAVI) {
                    audioChangeType = AUDIO_TYPE_TTS;
                } else if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_VR) {
                    audioChangeType = AUDIO_TYPE_VR;
                } else {
                    LogUtil.info(TAG, "audioFocusChangedTo error selfAudioId " + selfAudioId);
                }
                focusChangeType = AUDIOFOCUS_LOSS;
                break;
            default:
                LogUtil.info(TAG, "audioFocusChangedTo error fochsChange type" + focusChange);
                return;
        }
        if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA
            && causeAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_VR) {
            LogUtil.info(TAG, "audioFocusChangedTo CL media and VR return!");
            return;
        }
        if (audioChangeType != AUDIO_TYPE_NONE) {
            ConnectivityManager.getInstance().audioFocusChange(audioChangeType, focusChangeType);
        } else {
            LogUtil.info(TAG, "audioFocusChangedTo error audioChangeType type" + audioChangeType);
        }
    }

    /**
     * request media again.
     *
     */
    @Override
    public void onDenyStateChange() {
    }

    @Override
    public void audioSourceStateChanged(
        ResourceConst.AudioId sourceId, int audioSourceState, boolean isTaAudio) {
        if (sourceId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA) {
            LogUtil.info(TAG, "Update media info when getting media focus");
            updateCarlifeMediaMetaData();
        }
    }

    @Override
    public void appStateChangedTo(ResourceConst.AppType appType,
                ResourceConst.AppState appState, int appValue) {
    }

    @Override
    public void micFocusChangedTo(ResourceConst.MicChangeEvent event) {
        LogUtil.info(TAG, "micFocusChangedTo is " + event);
    }

    @Override
    public void cpMicFocusChangedTo(ResourceConst.MicChangeEvent event,
        ResourceConst.MicFocusRequest micId) {
    }

    @Override
    public void screenFocusChangedTo(ResourceConst.ScreenPriorityId
            screenPriorityId, boolean isUserInitiated) {
        // LogUtil.info(TAG, "screenFocusChangedTo is " + screenPriorityId);
    }

    @Override
    public void screenStatusChangedTo(
            ResourceConst.ScreenStatus screenStatus) {
        // LogUtil.info(TAG, "screenStatusChangedTo"
        //     + " screenStatus = " + screenStatus);
    }

    @Override
    public void uiScreenChanged(boolean isChanged) {
    }

    @Override
    public void powerStatusChangedTo(
            ResourceConst.PowerStatus powerStatus) {
        // LogUtil.info(TAG, "powerStatusChangedTo"
        //     + " powerStatus = " + powerStatus);
    }

    @Override
    public void powerOffConfirmChangedTo(
        ResourceConst.PowerOffConfirmStatus status) {
        LogUtil.info(TAG, "powerOffConfirmChangedTo"
            + " status = " + status);
    }

    @Override
    public void alexaDisplayCardStatusChangedTo(boolean displayCardStatus) {
        // do nothing.
    }

    @Override
    public void vehiclePowerModeChangedTo(boolean powerMode) {
        LogUtil.info(TAG, "vehiclePowerModeChangedTo"
        + " powerMode = " + powerMode);
    }

    @Override
    public void initLocalLastAudioSource(ResourceConst.AudioId audioId, boolean isForConnect) {
        // do nothing.
    }

    @Override
    public void cpAudioFocusGained(ResourceConst.AudioId causeAudioId) {
        // do nothing.
    }

    @Override
    public void entertainmentMuteStateChangedTo(int state) {
        LogUtil.info(TAG, "entertainmentMuteStateChangedTo"
            + " state = " + state);
        boolean isMute = (state == MUTE_STATE_ON) ? true : false;
        ConnectivityManager.getInstance().setMuteState(isMute);
        int playState = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        boolean hasFocus = false;
        if (mResourceManager != null) {
            playState = MediaInfoAdapter.getInstance().getMediaPlayStatus();
            hasFocus = mResourceManager.getClLastAudioFocusState();
            LogUtil.info(TAG, "entertainmentMuteStateChangedTo"
                + " playState: " + playState
                + " hasFocus: " + hasFocus
                + " mIsMuteBySelf: " + mIsMuteBySelf);
            if (playState == DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING.ordinal()
                && state == MUTE_STATE_ON
                && hasFocus) {
                mIsMuteBySelf = true;
                ConnectivityManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_STOP);
            } else if (playState == DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PAUSED.ordinal()
                && state == MUTE_STATE_OFF
                && hasFocus
                && mIsMuteBySelf) {
                mIsMuteBySelf = false;
                ConnectivityManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_START);
            }
        }
    }

    @Override
    public void lastAudioBta() {
        // For AA.
    }
}
