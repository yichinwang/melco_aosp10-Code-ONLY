/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapAudioManager.java
/// @brief    AapAudioManager.
/// @details  Manage aap audio.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.audio;

import com.google.android.projection.protocol.GalReceiver;
import com.google.android.projection.protocol.AudioSink;
import com.google.android.projection.proto.Protos.AudioStreamType;
import com.google.android.projection.proto.Protos.AudioStreamType;
import com.google.android.projection.proto.Protos.MediaCodecType;

import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.AapAudioFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.FocusReqType;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.StateManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.navigation.NavigationFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.navigation.NavigationFocusManager.NavigationFocusListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.video.AapVideoManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.SystemClock;
import android.os.Handler;
import android.os.Message;
import android.os.Looper;
import android.os.Process;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

public class AapAudioManager {
    private static final String TAG = AapAudioManager.class.getSimpleName();
    private static final int DATA_TYPE_DEFAULT = -1;
    private static final int DATA_TYPE_MEDIA = 0;
    private static final int DATA_TYPE_ASR = 1;
    private static final int DATA_TYPE_GUIDANCE = 2;

    private static final int WAIT_AAC_AUDIO_STOP_MAX_TIME_COUNT = 50;
    private static final int WAIT_AAC_AUDIO_STOP_MAX_TIME = 10;
    private Context mContext;
    private MicrophoneRecorder mMicrophoneRecorder;
    private AapAudioFocusManager mAudioFocusManager;
    private static AapAudioManager mAapAudioManager;
    private GalIntegration mGal;
    private NavigationFocusManager mNavigationFocusManager;
    private ResourceManager mResourceManager;

    //Media channel with media
    private AudioPlayer mAudioSinkMediaStreamPlayer = null;
    //Media channel with guidance
    private AudioPlayer mAudioSinkGuidanceStreamPlayer = null;
    //Media channel with Asr
    private AudioPlayer mAudioSinkMediaAsrPlayer = null;
    //Guidance channel with guidance
    private AudioPlayer mAudioSinkTtsStreamPlayer = null;
    //Guidance channel with ASR
    private AudioPlayer mAudioSinkAsrStreamPlayer = null;
    //AAC Media channel with media
    private AudioPlayer mMediaSinkMediaAacPlayer = null;
    //AAC Media channel with guidance
    private AudioPlayer mMeidaSinkGuidanceAacPlayer = null;
    //AAC Media channel with Asr
    private AudioPlayer mMediaSinkAsrAacPlayer = null;
    //AAC Guidance channel with guidance
    private AudioPlayer mGuidanceSinkGuidanceAacPlayer = null;
    //AAC Guidance channel with ASR
    private AudioPlayer mGuidanceSinkAsrAacPlayer = null;

    private int mGuidanceStreamDataType = DATA_TYPE_DEFAULT;
    private int mMediaStreamDataType = DATA_TYPE_DEFAULT;
    private int mMediaStreamAacDataType = DATA_TYPE_DEFAULT;
    private int mGuidanceStreamAacDataType = DATA_TYPE_DEFAULT;

    private int mMediaStreamMediaCodecType = 0;
    private int mGuidanceStreamMediaCodecType = 0;

    //Media channel
    private final AudioSink.AudioListener mAudioMediaStreamListener
        = new AudioSink.AudioListener() {

            @Override
            public void onSetUp(int mediaCodecType) {
                LogUtil.debug(TAG, "mAudioMediaStreamListener onSetUp mediaCodecType:" + mediaCodecType);
                mMediaStreamDataType = DATA_TYPE_DEFAULT;
                mMediaStreamMediaCodecType = mediaCodecType;
                if (mResourceManager != null && mContext != null) {
                    if (mAudioSinkGuidanceStreamPlayer != null) {
                        mAudioSinkGuidanceStreamPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                            ResourceConst.AudioId.PROJECTION_AAP_NAVI), mContext);
                    }
                    if (mAudioSinkMediaStreamPlayer != null) {
                        mAudioSinkMediaStreamPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                            ResourceConst.AudioId.PROJECTION_AAP_MEDIA), mContext);
                    }
                    if (mAudioSinkMediaAsrPlayer != null) {
                        mAudioSinkMediaAsrPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                            ResourceConst.AudioId.PROJECTION_AAP_VR_48k), mContext);
                    }
                }
                LogUtil.debug(TAG, "mAudioMediaStreamListener onSetUp end:" + mediaCodecType);
            }

            @Override
            public void onStart(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                int voiceState = getVoiceSessionState();
                LogUtil.debug(TAG, "mAudioMediaStreamListener onStart start curMdReq:" + curMdReq);
                if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK) {
                    mMediaStreamDataType = DATA_TYPE_GUIDANCE;
                    setMdTtsState(true);
                    if (mAudioSinkGuidanceStreamPlayer != null) {
                        mAudioSinkGuidanceStreamPlayer.onStart(sessionId);
                    }
                } else if (curMdReq
                        == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT) {
                    LogUtil.info(TAG, "mAudioMediaStreamListener vr focus onstart");
                    mMediaStreamDataType = DATA_TYPE_ASR;
                    if (mAudioSinkMediaAsrPlayer != null) {
                        mAudioSinkMediaAsrPlayer.onStart(sessionId);
                    }
                } else {
                    if (mResourceManager != null) {
                        int state = mResourceManager.getCurrentMuteState();
                        LogUtil.info(TAG, "mAudioMediaStreamListener onStart: mute state:" + state);
                        if (state == AapConfig.MUTE_STATE_ON) {
                            LogUtil.debug(TAG, "PCM music start play, request to unmute");
                            mResourceManager.resetInternalMuteState();
                            mResourceManager.requestChangeEntertainmentMute(AapConfig.MUTE_STATE_OFF);
                        }
                    }
                    mMediaStreamDataType = DATA_TYPE_MEDIA;
                    StateManager.getInstance().setMediaStart(true);
                    if (mAudioSinkMediaStreamPlayer != null) {
                        mAudioSinkMediaStreamPlayer.onStart(sessionId);
                    }
                }
                LogUtil.debug(TAG, "mAudioMediaStreamListener onStart end curMdReq:" + curMdReq);
            }

            @Override
            public void onStop(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                LogUtil.debug(TAG, "mAudioMediaStreamListener onStop start mMediaStreamDataType:"
                    + mMediaStreamDataType);
                LogUtil.debug(TAG, "mAudioMediaStreamListener onStop start curMdReq:"
                    + curMdReq);
                if (mMediaStreamDataType == DATA_TYPE_GUIDANCE) {
                    if (mAudioSinkGuidanceStreamPlayer != null) {
                        // mAudioSinkGuidanceStreamPlayer.continueAudioData();
                        mAudioSinkGuidanceStreamPlayer.onStop(sessionId);
                    }
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        LogUtil.info(TAG, "PCM media channel navi onStop in GAIN focus!");
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.STOP_NAVI_REQ);
                        }
                    }
                } else if (mMediaStreamDataType == DATA_TYPE_ASR) {
                    if (mAudioSinkMediaAsrPlayer != null) {
                        // mAudioSinkMediaAsrPlayer.continueAudioData();
                        mAudioSinkMediaAsrPlayer.onStop(sessionId);
                    }
                } else {
                    StateManager.getInstance().setMediaStart(false);
                    if (mAudioSinkMediaStreamPlayer != null) {
                        // mAudioSinkMediaStreamPlayer.continueAudioData();
                        mAudioSinkMediaStreamPlayer.onStop(sessionId);
                    }
                }
                mMediaStreamDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioMediaStreamListener onStop end mMediaStreamDataType:"
                    + mMediaStreamDataType);
            }

            @Override
            public void onShutdown() {
                LogUtil.debug(TAG, "mAudioMediaStreamListener onShutdown start");
                if (mAudioSinkGuidanceStreamPlayer != null) {
                    mAudioSinkGuidanceStreamPlayer.onShutdown();
                }
                if (mAudioSinkMediaStreamPlayer != null) {
                    mAudioSinkMediaStreamPlayer.onShutdown();
                }
                if (mAudioSinkMediaAsrPlayer != null) {
                    mAudioSinkMediaAsrPlayer.onShutdown();
                }
                mMediaStreamDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioMediaStreamListener onShutdown end");
            }

            @Override
            public void onAudioData(int sessionId, long timestamp, byte[] data) {
                //for test start
                if (mMediaStreamSwitcher) {
                    saveDataToFile(MEDIA_PATH, data);
                }
                //for test end

                // LogUtil.info(TAG, "mAudioMediaStreamListener onAudioData sessionId:"
                //     + sessionId + " data.length:" + data.length
                //     + " mMediaStreamDataType:" + mMediaStreamDataType);
                if (mMediaStreamDataType == DATA_TYPE_GUIDANCE) {
                    if (mAudioSinkGuidanceStreamPlayer != null) {
                        mAudioSinkGuidanceStreamPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                } else if (mMediaStreamDataType == DATA_TYPE_ASR) {
                    if (mAudioSinkMediaAsrPlayer != null) {
                        mAudioSinkMediaAsrPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                } else {
                    if (mAudioSinkMediaStreamPlayer != null) {
                        mAudioSinkMediaStreamPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                }
            }

            @Override
            public void onCodecConfig(byte[] data) {
                LogUtil.debug(TAG, "mAudioMediaStreamListener onCodecConfig start"
                    + " mMediaStreamDataType:" + mMediaStreamDataType);
                if (mMediaStreamSwitcher) {
                    saveDataToFile(MEDIA_PATH, data);
                }
                if (mMediaStreamDataType == DATA_TYPE_GUIDANCE) {
                    if (mAudioSinkGuidanceStreamPlayer != null) {
                        mAudioSinkGuidanceStreamPlayer.onCodecConfig(data);
                    }
                } else if (mMediaStreamDataType == DATA_TYPE_ASR) {
                    if (mAudioSinkMediaAsrPlayer != null) {
                        mAudioSinkMediaAsrPlayer.onCodecConfig(data);
                    }
                } else {
                    if (mAudioSinkMediaStreamPlayer != null) {
                        mAudioSinkMediaStreamPlayer.onCodecConfig(data);
                    }
                }
                LogUtil.debug(TAG, "mAudioMediaStreamListener onCodecConfig end"
                    + " mMediaStreamDataType:" + mMediaStreamDataType);
            }
        };

    //Guidance channel
    private final AudioSink.AudioListener mAudioTtsStreamListener
        = new AudioSink.AudioListener() {

            @Override
            public void onSetUp(int mediaCodecType) {
                LogUtil.debug(TAG, "mAudioTtsStreamListener onSetUp start mediaCodecType:" + mediaCodecType);
                mGuidanceStreamDataType = DATA_TYPE_DEFAULT;
                mGuidanceStreamMediaCodecType = mediaCodecType;
                if (mResourceManager != null && mContext != null) {
                    if (mAudioSinkTtsStreamPlayer != null) {
                        mAudioSinkTtsStreamPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                            ResourceConst.AudioId.PROJECTION_AAP_NAVI), mContext);
                    }
                    if (mAudioSinkAsrStreamPlayer != null) {
                        mAudioSinkAsrStreamPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                                ResourceConst.AudioId.PROJECTION_AAP_VR_48k), mContext);
                    }
                }
                LogUtil.debug(TAG, "mAudioTtsStreamListener onSetUp end");
            }

            @Override
            public void onStart(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                int voiceState = getVoiceSessionState();
                boolean isReqNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
                LogUtil.debug(TAG, "mAudioTtsStreamListener onStart start curMdReq:"
                    + curMdReq + " getVoiceSessionState:" + voiceState
                    + " isReqNaviInGainTransient:" + isReqNaviInGainTransient);
                mGuidanceStreamDataType = DATA_TYPE_DEFAULT;
                if ((voiceState == GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                        && !isReqNaviInGainTransient)
                        || curMdReq == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT) {
                    mGuidanceStreamDataType = DATA_TYPE_ASR;
                    setVrPlayState(AapConfig.VR_PLAY_START);
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.PLAY_VR_REQ);
                        }
                    }
                    if (mAudioSinkAsrStreamPlayer != null) {
                        mAudioSinkAsrStreamPlayer.onStart(sessionId);
                    }
                } else {
                    mGuidanceStreamDataType = DATA_TYPE_GUIDANCE;
                    setMdTtsState(true);
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        LogUtil.info(TAG, "guidance channel onstart GAIN request Navi focus!");
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.PLAY_NAVI_REQ);
                        }
                    }
                    if (mAudioSinkTtsStreamPlayer != null) {
                        mAudioSinkTtsStreamPlayer.onStart(sessionId);
                    }
                }
                LogUtil.debug(TAG, "mAudioTtsStreamListener onStart end");
            }

            @Override
            public void onStop(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                int voiceState = getVoiceSessionState();
                boolean isRealNavi = StateManager.getInstance().isRealNavi();
                LogUtil.debug(TAG, "mAudioTtsStreamListener onStop start curMdReq:" + curMdReq
                    + " voiceState:" + voiceState
                    + " mGuidanceStreamDataType:" + mGuidanceStreamDataType
                    + " isRealNavi:" + isRealNavi);
                if (mGuidanceStreamDataType == DATA_TYPE_ASR) {
                    if (mAudioSinkAsrStreamPlayer != null) {
                        // mAudioSinkAsrStreamPlayer.continueAudioData();
                        mAudioSinkAsrStreamPlayer.onStop(sessionId);
                    }
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        if (mAudioFocusManager != null) {
                            LogUtil.info(TAG, "mAudioTtsStreamListener onStop"
                                + " release VR focus");
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.STOP_VR_REQ);
                        }
                    }
                    setVrPlayState(AapConfig.VR_PLAY_STOP);
                } else if (mGuidanceStreamDataType == DATA_TYPE_GUIDANCE) {
                    if (mAudioSinkTtsStreamPlayer != null) {
                        // mAudioSinkTtsStreamPlayer.continueAudioData();
                        mAudioSinkTtsStreamPlayer.onStop(sessionId);
                    }
                    setMdTtsState(false);
                    if (mAudioFocusManager != null) {
                        if (voiceState == GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                            && curMdReq == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK
                            && isRealNavi) {
                            releaseNaviAndReqVrFocus(mAudioSinkTtsStreamPlayer, false);
                        }
                    }
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        LogUtil.info(TAG, "guidance channel onStop GAIN request Navi focus!");
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.STOP_NAVI_REQ);
                        }
                    }
                }
                mGuidanceStreamDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioTtsStreamListener onStop end");
            }

            @Override
            public void onShutdown() {
                LogUtil.debug(TAG, "mAudioTtsStreamListener onShutdown start");
                if (mAudioSinkAsrStreamPlayer != null) {
                    mAudioSinkAsrStreamPlayer.onShutdown();
                }
                if (mAudioSinkTtsStreamPlayer != null) {
                    mAudioSinkTtsStreamPlayer.onShutdown();
                }
                mGuidanceStreamDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioTtsStreamListener onShutdown end");
            }

            @Override
            public void onAudioData(int sessionId, long timestamp, byte[] data) {
                // LogUtil.info(TAG, "mAudioSinkAsrStreamPlayer onAudioData"
                //     + " mGuidanceStreamDataType:" + mGuidanceStreamDataType
                //     + " data:" + data.length);
                //for test start
                if (mTtsStreamSwitcher) {
                    saveDataToFile(TTS_PATH,data);
                }
                //for test end

                if (mGuidanceStreamDataType == DATA_TYPE_ASR) {
                    if (mAudioSinkAsrStreamPlayer != null) {
                        mAudioSinkAsrStreamPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                } else if (mGuidanceStreamDataType == DATA_TYPE_GUIDANCE) {
                    if (mAudioSinkTtsStreamPlayer != null) {
                        mAudioSinkTtsStreamPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                }
            }

            @Override
            public void onCodecConfig(byte[] data) {
                LogUtil.debug(TAG, "mAudioSinkTtsStreamPlayer onCodecConfig start"
                    + " mGuidanceStreamDataType:" + mGuidanceStreamDataType);
                if (mGuidanceStreamDataType == DATA_TYPE_ASR) {
                    if (mAudioSinkAsrStreamPlayer != null) {
                        mAudioSinkAsrStreamPlayer.onCodecConfig(data);
                    }
                } else if (mGuidanceStreamDataType == DATA_TYPE_GUIDANCE) {
                    if (mAudioSinkTtsStreamPlayer != null) {
                        mAudioSinkTtsStreamPlayer.onCodecConfig(data);
                    }
                }
                LogUtil.debug(TAG, "mAudioSinkTtsStreamPlayer onCodecConfig end");
            }
        };

    //Media channel for aac
    private final AudioSink.AudioListener mAudioAacMediaStreamListener
        = new AudioSink.AudioListener() {

            @Override
            public void onSetUp(int mediaCodecType) {
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onSetUp start:" + mediaCodecType);
                mMediaStreamAacDataType = DATA_TYPE_DEFAULT;
                if (mResourceManager != null && mContext != null) {
                    if (mMeidaSinkGuidanceAacPlayer != null) {
                        mMeidaSinkGuidanceAacPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                            ResourceConst.AudioId.PROJECTION_AAP_NAVI), mContext);
                    }
                    if (mMediaSinkMediaAacPlayer != null) {
                        mMediaSinkMediaAacPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                            ResourceConst.AudioId.PROJECTION_AAP_MEDIA), mContext);
                    }
                    if (mMediaSinkAsrAacPlayer != null) {
                        mMediaSinkAsrAacPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                            ResourceConst.AudioId.PROJECTION_AAP_VR_48k), mContext);
                    }
                }
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onSetUp end");
            }

            @Override
            public void onStart(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                int voiceState = getVoiceSessionState();
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onStart start curMdReq:" + curMdReq);
                setAacWriteLastData(false);
                if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK) {
                    mMediaStreamAacDataType = DATA_TYPE_GUIDANCE;
                    setMdTtsState(true);
                    if (mMeidaSinkGuidanceAacPlayer != null) {
                        mMeidaSinkGuidanceAacPlayer.onStart(sessionId);
                    }
                } else if (curMdReq
                        == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT) {
                    LogUtil.info(TAG, "mAudioAacMediaStreamListener vr focus onstart");
                    mMediaStreamAacDataType = DATA_TYPE_ASR;
                    if (mMediaSinkAsrAacPlayer != null) {
                        mMediaSinkAsrAacPlayer.onStart(sessionId);
                    }
                } else {
                    if (mResourceManager != null) {
                        int state = mResourceManager.getCurrentMuteState();
                        LogUtil.info(TAG, "mAudioAacMediaStreamListener onStart: media focus "
                            + " state:" + state);
                        if (state == AapConfig.MUTE_STATE_ON) {
                                LogUtil.debug(TAG, "AAC start play, request to unmute");
                                mResourceManager.resetInternalMuteState();
                                mResourceManager.requestChangeEntertainmentMute(AapConfig.MUTE_STATE_OFF);
                        }
                    }
                    mMediaStreamAacDataType = DATA_TYPE_MEDIA;
                    StateManager.getInstance().setMediaStart(true);
                    if (mMediaSinkMediaAacPlayer != null) {
                        mMediaSinkMediaAacPlayer.onStart(sessionId);
                    }
                }
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onStart end");
            }

            @Override
            public void onStop(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onStop start mMediaStreamDataType:"
                    + mMediaStreamAacDataType);
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onStop start curMdReq:"
                    + curMdReq);
                if (mMediaStreamAacDataType == DATA_TYPE_GUIDANCE) {
                    if (mMeidaSinkGuidanceAacPlayer != null) {
                        // mMeidaSinkGuidanceAacPlayer.continueAudioData();
                        mMeidaSinkGuidanceAacPlayer.onStop(sessionId);
                    }
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        LogUtil.info(TAG, "Aac media channel navi onStop in GAIN focus!");
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.STOP_NAVI_REQ);
                        }
                    }
                } else if (mMediaStreamAacDataType == DATA_TYPE_ASR) {
                    if (mMediaSinkAsrAacPlayer != null) {
                        // mMediaSinkAsrAacPlayer.continueAudioData();
                        mMediaSinkAsrAacPlayer.onStop(sessionId);
                    }
                } else {
                    StateManager.getInstance().setMediaStart(false);
                    if (mMediaSinkMediaAacPlayer != null) {
                        // mMediaSinkMediaAacPlayer.continueAudioData();
                        mMediaSinkMediaAacPlayer.onStop(sessionId);
                    }
                }
                mMediaStreamAacDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onStop end");
            }

            @Override
            public void onShutdown() {
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onShutdown start");
                if (mMeidaSinkGuidanceAacPlayer != null) {
                    mMeidaSinkGuidanceAacPlayer.onShutdown();
                }
                if (mMediaSinkAsrAacPlayer != null) {
                    mMediaSinkAsrAacPlayer.onShutdown();
                }
                if (mMediaSinkMediaAacPlayer != null) {
                    mMediaSinkMediaAacPlayer.onShutdown();
                }
                mMediaStreamAacDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onShutdown end");
            }

            @Override
            public void onAudioData(int sessionId, long timestamp, byte[] data) {
                // for test start
                if (mMediaStreamSwitcher) {
                    saveDataToFile(MEDIA_PATH, data);
                }
                // for test end

                // LogUtil.info(TAG, "mAudioAacMediaStreamListener onAudioData sessionId:"
                //     + sessionId + " data.length:" + data.length
                //     + " mMediaStreamDataType:" + mMediaStreamAacDataType);
                if (mMediaStreamAacDataType == DATA_TYPE_GUIDANCE) {
                    if (mMeidaSinkGuidanceAacPlayer != null) {
                        mMeidaSinkGuidanceAacPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                } else if (mMediaStreamAacDataType == DATA_TYPE_ASR) {
                    if (mMediaSinkAsrAacPlayer != null) {
                        mMediaSinkAsrAacPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                } else {
                    if (mMediaSinkMediaAacPlayer != null) {
                        mMediaSinkMediaAacPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                }
            }

            @Override
            public void onCodecConfig(byte[] data) {
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onCodecConfig start"
                    + " mMediaStreamDataType:" + mMediaStreamAacDataType);
                if (mMediaStreamSwitcher) {
                    saveDataToFile(MEDIA_PATH, data);
                }
                if (mMediaStreamAacDataType == DATA_TYPE_GUIDANCE) {
                    if (mMeidaSinkGuidanceAacPlayer != null) {
                        mMeidaSinkGuidanceAacPlayer.onCodecConfig(data);
                    }
                } else if (mMediaStreamAacDataType == DATA_TYPE_ASR) {
                    if (mMediaSinkAsrAacPlayer != null) {
                        mMediaSinkAsrAacPlayer.onCodecConfig(data);
                    }
                } else {
                    if (mMediaSinkMediaAacPlayer != null) {
                        mMediaSinkMediaAacPlayer.onCodecConfig(data);
                    }
                }
                LogUtil.debug(TAG, "mAudioAacMediaStreamListener onCodecConfig end");
            }
        };

    //Guidance channel for aac
    private final AudioSink.AudioListener mAudioAacTtsStreamListener
        = new AudioSink.AudioListener() {

            @Override
            public void onSetUp(int mediaCodecType) {
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onSetUp start:" + mediaCodecType);
                mGuidanceStreamAacDataType = DATA_TYPE_DEFAULT;
                if (mResourceManager != null && mContext != null) {
                    if (mGuidanceSinkGuidanceAacPlayer != null) {
                        mGuidanceSinkGuidanceAacPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                                ResourceConst.AudioId.PROJECTION_AAP_NAVI), mContext);
                    }
                    if (mGuidanceSinkAsrAacPlayer != null) {
                        mGuidanceSinkAsrAacPlayer.setUp(mediaCodecType,
                            mResourceManager.getAudioAttributes(
                                ResourceConst.AudioId.PROJECTION_AAP_VR_48k), mContext);
                    }
                }
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onSetUp end");
            }

            @Override
            public void onStart(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                int voiceState = getVoiceSessionState();
                boolean isReqNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onStart start curMdReq:"
                    + curMdReq + " getVoiceSessionState:" + voiceState);
                LogUtil.info(TAG, "mAudioAacTtsStreamListener mGuidanceStreamAacDataType: "
                    + mGuidanceStreamAacDataType + " isReqNaviInGainTransient:"
                    + isReqNaviInGainTransient);
                setAacWriteLastData(false);
                mGuidanceStreamAacDataType = DATA_TYPE_DEFAULT;
                if ((voiceState == GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                        && !isReqNaviInGainTransient)
                        || curMdReq == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT) {
                    mGuidanceStreamAacDataType = DATA_TYPE_ASR;
                    setVrPlayState(AapConfig.VR_PLAY_START);
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.PLAY_VR_REQ);
                        }
                    }
                    if (mGuidanceSinkAsrAacPlayer != null) {
                        mGuidanceSinkAsrAacPlayer.onStart(sessionId);
                    }
                } else {
                    mGuidanceStreamAacDataType = DATA_TYPE_GUIDANCE;
                    setMdTtsState(true);
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.PLAY_NAVI_REQ);
                        }
                    }
                    if (mGuidanceSinkGuidanceAacPlayer != null) {
                        mGuidanceSinkGuidanceAacPlayer.onStart(sessionId);
                    }
                }
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onStart end");
            }

            @Override
            public void onStop(int sessionId) {
                int curMdReq = getCurrentMdFocusReq();
                int voiceState = getVoiceSessionState();
                boolean isRealNavi = StateManager.getInstance().isRealNavi();
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onStop start curMdReq:" + curMdReq
                    + " voiceState:" + voiceState
                    + " mGuidanceStreamAacDataType:" + mGuidanceStreamAacDataType
                    + " isRealNavi:" + isRealNavi);
                if (mGuidanceStreamAacDataType == DATA_TYPE_ASR) {
                    if (mGuidanceSinkAsrAacPlayer != null) {
                        // mGuidanceSinkAsrAacPlayer.continueAudioData();
                        mGuidanceSinkAsrAacPlayer.onStop(sessionId);
                    }
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        if (mAudioFocusManager != null) {
                            LogUtil.info(TAG, "mAudioAacTtsStreamListener onStop"
                                + " release VR focus");
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.STOP_VR_REQ);
                        }
                    }
                    setVrPlayState(AapConfig.VR_PLAY_STOP);
                } else if (mGuidanceStreamAacDataType == DATA_TYPE_GUIDANCE) {
                    if (mGuidanceSinkGuidanceAacPlayer != null) {
                        // mGuidanceSinkGuidanceAacPlayer.continueAudioData();
                        mGuidanceSinkGuidanceAacPlayer.onStop(sessionId);
                    }
                    setMdTtsState(false);
                    if (mAudioFocusManager != null) {
                        if (voiceState == GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                                && curMdReq == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK
                                && isRealNavi) {
                            releaseNaviAndReqVrFocus(mGuidanceSinkGuidanceAacPlayer, true);
                        }
                    }
                    if (curMdReq == GalReceiver.AUDIO_FOCUS_GAIN) {
                        if (mAudioFocusManager != null) {
                            mAudioFocusManager.mdAudioFocusReq(FocusReqType.STOP_NAVI_REQ);
                        }
                    }
                }
                mGuidanceStreamAacDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onStop end");
            }

            @Override
            public void onShutdown() {
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onShutdown start");
                if (mGuidanceSinkAsrAacPlayer != null) {
                    mGuidanceSinkAsrAacPlayer.onShutdown();
                }
                if (mGuidanceSinkGuidanceAacPlayer != null) {
                    mGuidanceSinkGuidanceAacPlayer.onShutdown();
                }
                mGuidanceStreamAacDataType = DATA_TYPE_DEFAULT;
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onShutdown end");
            }

            @Override
            public void onAudioData(int sessionId, long timestamp, byte[] data) {
                // LogUtil.info(TAG, "mAudioAacTtsStreamListener onAudioData"
                //     + " sessionId:" + sessionId
                //     + " mGuidanceStreamAacDataType:" + mGuidanceStreamAacDataType
                //     + " data:" + data.length);
                //for test start
                if (mTtsStreamSwitcher) {
                    saveDataToFile(TTS_PATH,data);
                }
                //for test end

                if (mGuidanceStreamAacDataType == DATA_TYPE_ASR) {
                    if (mGuidanceSinkAsrAacPlayer != null) {
                        mGuidanceSinkAsrAacPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                } else if (mGuidanceStreamAacDataType == DATA_TYPE_GUIDANCE) {
                    if (mGuidanceSinkGuidanceAacPlayer != null) {
                        mGuidanceSinkGuidanceAacPlayer.feedAudioData(sessionId, timestamp, data);
                    }
                }
            }

            @Override
            public void onCodecConfig(byte[] data) {
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onCodecConfig start"
                    + " mGuidanceStreamDataType:" + mGuidanceStreamAacDataType);
                if (mGuidanceStreamAacDataType == DATA_TYPE_ASR) {
                    if (mGuidanceSinkAsrAacPlayer != null) {
                        mGuidanceSinkAsrAacPlayer.onCodecConfig(data);
                    }
                } else if (mGuidanceStreamAacDataType == DATA_TYPE_GUIDANCE) {
                    if (mGuidanceSinkGuidanceAacPlayer != null) {
                        mGuidanceSinkGuidanceAacPlayer.onCodecConfig(data);
                    }
                }
                LogUtil.debug(TAG, "mAudioAacTtsStreamListener onCodecConfig end");
            }
        };

    private AudioSink.AudioListener[] audioListeners
        = {mAudioMediaStreamListener,
            mAudioTtsStreamListener,
            mAudioAacMediaStreamListener,
            mAudioAacTtsStreamListener};

    private NavigationFocusListener mNavigationFocusListener = new NavigationFocusListener() {
        @Override
        public void onNavigationFocusChanged(boolean state) {
            LogUtil.info(TAG, "Navigation focus change to " + state);
        }
    };

    private GalReceiver.AudioFocusListener mAudioFocusListener =
            new GalReceiver.AudioFocusListener() {
        @Override
        public void onAudioFocusRequest(int request) {
            LogUtil.debug(TAG, "onAudioFocusRequest request start:" + request);
            LogUtil.debug(TAG, "onAudioFocusRequest mMediaStreamDataType:" + mMediaStreamDataType
                + " mGuidanceStreamDataType:" + mGuidanceStreamDataType);
            LogUtil.debug(TAG, "onAudioFocusRequest mMediaStreamAacDataType:" + mMediaStreamAacDataType
                + " mGuidanceStreamAacDataType:" + mGuidanceStreamAacDataType);
            LogUtil.debug(TAG, "onAudioFocusRequest mMediaStreamAacDataType:" + mMediaStreamAacDataType
                + " mGuidanceStreamAacDataType:" + mGuidanceStreamAacDataType);
            LogUtil.debug(TAG, "onAudioFocusRequest getCurrentMdFocusReq():" + getCurrentMdFocusReq());
            if ((mGuidanceStreamDataType != DATA_TYPE_GUIDANCE
                && mMediaStreamDataType != DATA_TYPE_GUIDANCE
                && mMediaStreamAacDataType != DATA_TYPE_GUIDANCE
                && mGuidanceStreamAacDataType != DATA_TYPE_GUIDANCE)
                && getCurrentMdFocusReq() == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK
                && request == GalReceiver.AUDIO_FOCUS_GAIN) {
                LogUtil.debug(TAG, "onAudioFocusRequest request media, release navi first");
                if (mAudioFocusManager != null) {
                    mAudioFocusManager.mdAudioFocusReq(FocusReqType.STOP_NAVI_REQ);
                }
            }
            if (mAudioFocusManager != null) {
                mAudioFocusManager.audioFocusRequestCallback(request);
            }
            LogUtil.debug(TAG, "onAudioFocusRequest request end:" + request);
        }
    };

    /**
     * Get instance of audio manager.
     */
    public static synchronized AapAudioManager getInstance() {
        if (mAapAudioManager == null) {
            mAapAudioManager = new AapAudioManager();
        }
        return mAapAudioManager;
    }

    /**
     * Constructor of AapAudioManager.
     */
    private AapAudioManager() {
        mAudioSinkMediaStreamPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_MEDIA, AapConfig.AUDIO_TYPE_MEDIA);
        mAudioSinkGuidanceStreamPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_MEDIA, AapConfig.AUDIO_TYPE_GUIDANCE);
        mAudioSinkMediaAsrPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_MEDIA, AapConfig.AUDIO_TYPE_ASR);
        mAudioSinkTtsStreamPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_GUIDANCE, AapConfig.AUDIO_TYPE_GUIDANCE);
        mAudioSinkAsrStreamPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_GUIDANCE, AapConfig.AUDIO_TYPE_ASR);
        mMediaSinkMediaAacPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_MEDIA, AapConfig.AUDIO_TYPE_MEDIA);
        mMeidaSinkGuidanceAacPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_MEDIA, AapConfig.AUDIO_TYPE_GUIDANCE);
        mMediaSinkAsrAacPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_MEDIA, AapConfig.AUDIO_TYPE_ASR);
        mGuidanceSinkGuidanceAacPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_GUIDANCE, AapConfig.AUDIO_TYPE_GUIDANCE);
        mGuidanceSinkAsrAacPlayer = new AudioPlayer(
            AapConfig.AUDIO_CHANNEL_GUIDANCE, AapConfig.AUDIO_TYPE_ASR);

        mMicrophoneRecorder = MicrophoneRecorder.getInstance();
        mAudioFocusManager = AapAudioFocusManager.getInstance();
    }

    /**
     * Init audio manager.
     */
    public void initAudioManager(Context context, GalIntegration gal,
        ResourceManager rm, boolean isWireConnect) {
        mGal = gal;
        mResourceManager = rm;
        LogUtil.info(TAG, "Init audio manager isWireConnect:" + isWireConnect);
        mContext = context;
        mAudioFocusManager.init(mGal, rm);
        mMicrophoneRecorder.init(mGal, rm, isWireConnect);
        mNavigationFocusManager = NavigationFocusManager.getInstance(mGal, mContext);
        mNavigationFocusManager.registerListener(mNavigationFocusListener);

        //Media channel
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_PCM]
                .addSupportedConfiguration(AapConfig.SAMPLING_RATE_MEDIA,
                AapConfig.AUDIO_BITS_MEDIA, AapConfig.AUDIO_CHANNELS_MEDIA);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_PCM]
                .setAudioType(AudioStreamType.AUDIO_STREAM_MEDIA);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_PCM]
                .setCodecType(MediaCodecType.MEDIA_CODEC_AUDIO_PCM);

        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_AAC]
                .addSupportedConfiguration(AapConfig.SAMPLING_RATE_MEDIA,
                AapConfig.AUDIO_BITS_MEDIA, AapConfig.AUDIO_CHANNELS_MEDIA);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_AAC]
                .setAudioType(AudioStreamType.AUDIO_STREAM_MEDIA);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_AAC]
                .setCodecType(MediaCodecType.MEDIA_CODEC_AUDIO_AAC_LC);

        //Guidance channel
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_PCM]
                .addSupportedConfiguration(AapConfig.SAMPLING_RATE_TTS_48K,
                AapConfig.AUDIO_BITS_TTS, AapConfig.AUDIO_CHANNELS_TTS);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_PCM]
                .setAudioType(AudioStreamType.AUDIO_STREAM_GUIDANCE);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_PCM]
                .setCodecType(MediaCodecType.MEDIA_CODEC_AUDIO_PCM);

        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_AAC]
                .addSupportedConfiguration(AapConfig.SAMPLING_RATE_TTS_48K,
                AapConfig.AUDIO_BITS_TTS, AapConfig.AUDIO_CHANNELS_TTS);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_AAC]
                .setAudioType(AudioStreamType.AUDIO_STREAM_GUIDANCE);
        mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_AAC]
                .setCodecType(MediaCodecType.MEDIA_CODEC_AUDIO_AAC_LC);

        mMicrophoneRecorder.setGalAudioSource(mGal.audioSource);
        mGal.audioSource.setConfig(
                mMicrophoneRecorder.getSamplingRate(),
                mMicrophoneRecorder.getNumberOfBits(),
                mMicrophoneRecorder.getNumberOfChannels());
        mAudioSinkMediaStreamPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_PCM]);

        mAudioSinkGuidanceStreamPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_PCM]);

        mAudioSinkMediaAsrPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_PCM]);

        mAudioSinkTtsStreamPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_PCM]);

        mAudioSinkAsrStreamPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_PCM]);
        mMediaSinkMediaAacPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_AAC]);

        mMeidaSinkGuidanceAacPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_AAC]);

        mMediaSinkAsrAacPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_MEDIA_AAC]);

        mGuidanceSinkGuidanceAacPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_AAC]);

        mGuidanceSinkAsrAacPlayer.registerAudioSink(
                mGal.audioSinks[GalIntegration.AUDIO_SINK_INDEX_TTS_AAC]);
    }

    /**
     * Check is AAC player is start playing.
     */
    public boolean isAacStartPlaying() {
        boolean isStart = false;
        if (mMediaSinkMediaAacPlayer != null) {
            isStart = mMediaSinkMediaAacPlayer.isAacStartPlaying();
            if (isStart) {
                return isStart;
            }
        }
        if (mMeidaSinkGuidanceAacPlayer != null) {
            isStart = mMeidaSinkGuidanceAacPlayer.isAacStartPlaying();
            if (isStart) {
                return isStart;
            }
        }
        if (mMediaSinkAsrAacPlayer != null) {
            isStart = mMediaSinkAsrAacPlayer.isAacStartPlaying();
            if (isStart) {
                return isStart;
            }
        }
        if (mGuidanceSinkGuidanceAacPlayer != null) {
            isStart = mGuidanceSinkGuidanceAacPlayer.isAacStartPlaying();
            if (isStart) {
                return isStart;
            }
        }
        if (mGuidanceSinkAsrAacPlayer != null) {
            isStart = mGuidanceSinkAsrAacPlayer.isAacStartPlaying();
            if (isStart) {
                return isStart;
            }
        }
        return isStart;
    }

    /**
     * Check is AAC write the last data.
     */
    public boolean isAacWriteLastData() {
        boolean isWriteLastData = false;
        if (mMediaSinkMediaAacPlayer != null) {
            isWriteLastData = mMediaSinkMediaAacPlayer.isAacWriteLastData();
            if (isWriteLastData) {
                return isWriteLastData;
            }
        }
        if (mMeidaSinkGuidanceAacPlayer != null) {
            isWriteLastData = mMeidaSinkGuidanceAacPlayer.isAacWriteLastData();
            if (isWriteLastData) {
                return isWriteLastData;
            }
        }
        if (mMediaSinkAsrAacPlayer != null) {
            isWriteLastData = mMediaSinkAsrAacPlayer.isAacWriteLastData();
            if (isWriteLastData) {
                return isWriteLastData;
            }
        }
        if (mGuidanceSinkGuidanceAacPlayer != null) {
            isWriteLastData = mGuidanceSinkGuidanceAacPlayer.isAacWriteLastData();
            if (isWriteLastData) {
                return isWriteLastData;
            }
        }
        if (mGuidanceSinkAsrAacPlayer != null) {
            isWriteLastData = mGuidanceSinkAsrAacPlayer.isAacWriteLastData();
            if (isWriteLastData) {
                return isWriteLastData;
            }
        }
        return isWriteLastData;
    }

    /**
     * Check is AAC write the last data.
     */
    public void setAacWriteLastData(boolean isWriteLast) {
        LogUtil.info(TAG, "setAacWriteLastData isWriteLast:" + isWriteLast);
        if (mMediaSinkMediaAacPlayer != null) {
            mMediaSinkMediaAacPlayer.setAacWriteLastData(isWriteLast);
        }
        if (mMeidaSinkGuidanceAacPlayer != null) {
            mMeidaSinkGuidanceAacPlayer.setAacWriteLastData(isWriteLast);
        }
        if (mMediaSinkAsrAacPlayer != null) {
            mMediaSinkAsrAacPlayer.setAacWriteLastData(isWriteLast);
        }
        if (mGuidanceSinkGuidanceAacPlayer != null) {
            mGuidanceSinkGuidanceAacPlayer.setAacWriteLastData(isWriteLast);
        }
        if (mGuidanceSinkAsrAacPlayer != null) {
            mGuidanceSinkAsrAacPlayer.setAacWriteLastData(isWriteLast);
        }
    }


    /**
     * Release audio.
     */
    public void releaseAudio() {
        mGuidanceStreamDataType = DATA_TYPE_DEFAULT;
        mMediaStreamDataType = DATA_TYPE_DEFAULT;
        boolean vrFocusState = StateManager.getInstance().getVrFocusState();
        boolean naviFocusState = StateManager.getInstance().getNaviFocusState();
        if (mAudioFocusManager != null) {
            if (vrFocusState) {
                LogUtil.info(TAG, "shutdown release vr focus");
                mAudioFocusManager.reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
            }
            if (naviFocusState) {
                LogUtil.info(TAG, "shutdown release navi focus");
                mAudioFocusManager.reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
            }
        }
        if (mMicrophoneRecorder != null) {
            LogUtil.info(TAG, "shutdown recorder audio");
            mMicrophoneRecorder.stop();
        }
        if (mAudioSinkMediaStreamPlayer != null) {
            LogUtil.info(TAG, "shutdown media audio");
            mAudioSinkMediaStreamPlayer.tearDown();
        }
        if (mAudioSinkMediaAsrPlayer != null) {
            LogUtil.info(TAG, "shutdown media with asr audio");
            mAudioSinkMediaAsrPlayer.tearDown();
        }
        if (mAudioSinkGuidanceStreamPlayer != null) {
            LogUtil.info(TAG, "shutdown media with guidance audio");
            mAudioSinkGuidanceStreamPlayer.tearDown();
        }
        if (mAudioSinkTtsStreamPlayer != null) {
            LogUtil.info(TAG, "shutdown tts audio");
            mAudioSinkTtsStreamPlayer.tearDown();
        }
        if (mAudioSinkAsrStreamPlayer != null) {
            LogUtil.info(TAG, "shutdown tts with ASR audio");
            mAudioSinkAsrStreamPlayer.tearDown();
        }
        if (mMediaSinkMediaAacPlayer != null) {
            LogUtil.info(TAG, "shutdown aac media audio");
            mMediaSinkMediaAacPlayer.tearDown();
        }
        if (mMeidaSinkGuidanceAacPlayer != null) {
            LogUtil.info(TAG, "shutdown aac media with guidance audio");
            mMeidaSinkGuidanceAacPlayer.tearDown();
        }
        if (mMediaSinkAsrAacPlayer != null) {
            LogUtil.info(TAG, "shutdown aac media with asr audio");
            mMediaSinkAsrAacPlayer.tearDown();
        }
        if (mGuidanceSinkGuidanceAacPlayer != null) {
            LogUtil.info(TAG, "shutdown aac tts audio");
            mGuidanceSinkGuidanceAacPlayer.tearDown();
        }
        if (mGuidanceSinkAsrAacPlayer != null) {
            LogUtil.info(TAG, "shutdown aac tts with ASR audio");
            mGuidanceSinkAsrAacPlayer.tearDown();
        }
        //for test start
        setMediaStreamSwitcher(false);
        setTtsStreamSwitcher(false);
        setRecorderStreamSwitcher(false);
        closeDataFile();
        closeAudioFile();
        //for test end
        if (mAudioFocusManager != null) {
            mAudioFocusManager.releaseResource();
        }
    }

    /**
     * Get audio focus listener.
     */
    public GalReceiver.AudioFocusListener getAudioFocusListener() {
        return mAudioFocusListener;
    }

    /**
     * Get audio source listener.
     */
    public MicrophoneRecorder getAudioSourceListener() {
        return mMicrophoneRecorder;
    }

    /**
     * Get audio listeners.
     */
    public AudioSink.AudioListener[] getAudioListener() {
        return audioListeners;
    }

    /**
     * Get audio listeners.
     */
    public AapAudioFocusManager getAapAudioFocusManager() {
        return mAudioFocusManager;
    }

    public void setCurrentMdFocusReq(int request) {
        StateManager.getInstance().setCurrentMdFocusReq(request);
    }

    public int  getCurrentMdFocusReq() {
        return StateManager.getInstance().getCurrentMdFocusReq();
    }

    public  void setVoiceSessionState(int state) {
        StateManager.getInstance().setVoiceSessionState(state);
    }

    public int getVoiceSessionState() {
        return StateManager.getInstance().getVoiceSessionState();
    }

    public void setMdTtsState(boolean state) {
        StateManager.getInstance().setMdTtsState(state);
    }

    public boolean getMdTtsState() {
        return StateManager.getInstance().getMdTtsState();
    }

    public void setVrPlayState(int state) {
        StateManager.getInstance().setVrPlayState(state);
    }

    public int getVrPlayState() {
        return StateManager.getInstance().getVrPlayState();
    }

    // for test start
    private boolean mMediaStreamSwitcher = false;
    private boolean mTtsStreamSwitcher = false;
    public static final String MEDIA_PATH = "/sdcard/media_stream.aac";
    public static final String TTS_PATH = "/sdcard/tts_stream.pcm";
    public static final String RECORDER_PATH = "/sdcard/recorder_stream.pcm";
    private RandomAccessFile mMediaRandomFile = null;
    private RandomAccessFile mTtsRandomFile = null;
    private RandomAccessFile mRecorderRandomFile = null;

    public void setMediaStreamSwitcher(boolean switcher) {
        mMediaStreamSwitcher = switcher;
    }

    public boolean getMediaStreamSwitcher() {
        return mMediaStreamSwitcher;
    }

    public void setTtsStreamSwitcher(boolean switcher) {
        mTtsStreamSwitcher = switcher;
    }

    public boolean getTtsStreamSwitcher() {
        return mTtsStreamSwitcher;
    }

    /**
     * Set the recorder switcher.
     */
    public void setRecorderStreamSwitcher(boolean switcher) {
        if (mMicrophoneRecorder != null) {
            mMicrophoneRecorder.setRecorderStreamSwitcher(switcher);
        }
    }

    /**
     * Save data file.
     */
    public void saveDataToFile(String path, byte[] dataToWrite) {
        // LogUtil.info(TAG, "Test: saveDataToFile  path:" + path);
        if (path.equals(MEDIA_PATH)) {
            try {
                if (mMediaRandomFile == null) {
                    mMediaRandomFile = new RandomAccessFile(path, "rw");
                }
                mMediaRandomFile.write(dataToWrite);
            } catch (FileNotFoundException exception) {
                LogUtil.warning(TAG, "Test: Save meida File FileNotFoundException:"
                        + exception.getMessage());
            } catch (IOException exception) {
                LogUtil.warning(TAG, "Test: Save meida File IOException:" + exception.getMessage());
            } catch (Exception exception) {
                LogUtil.warning(TAG, "Test: Save meida File Exception:" + exception.getMessage());
            }
        }

        if (path.equals(TTS_PATH)) {
            try {
                if (mTtsRandomFile == null) {
                    mTtsRandomFile = new RandomAccessFile(path, "rw");
                }
                mTtsRandomFile.write(dataToWrite);
            } catch (FileNotFoundException exception) {
                LogUtil.warning(TAG, "Test: Save Tts File FileNotFoundException:"
                        + exception.getMessage());
            } catch (IOException exception) {
                LogUtil.warning(TAG, "Test: Save Tts File IOException:" + exception.getMessage());
            } catch (Exception exception) {
                LogUtil.warning(TAG, "Test: Save Tts File Exception:" + exception.getMessage());
            }
        }

        if (path.equals(RECORDER_PATH)) {
            try {
                if (mRecorderRandomFile == null) {
                    mRecorderRandomFile = new RandomAccessFile(path, "rw");
                }
                mRecorderRandomFile.write(dataToWrite);
            } catch (FileNotFoundException exception) {
                LogUtil.warning(TAG, "Test: Save Recorder File FileNotFoundException:"
                        + exception.getMessage());
            } catch (IOException exception) {
                LogUtil.warning(TAG, "Test: Save Recorder File IOException:"
                        + exception.getMessage());
            } catch (Exception exception) {
                LogUtil.warning(TAG, "Test: Save Recorder File Exception:"
                        + exception.getMessage());
            }
        }
    }

    /**
     * Close data file.
     */
    public void closeDataFile() {
        LogUtil.info(TAG, "Test:closeDataFile");
        try {
            if (mMediaRandomFile != null) {
                mMediaRandomFile.close();
                mMediaRandomFile = null;
            }

            if (mTtsRandomFile != null) {
                mTtsRandomFile.close();
                mTtsRandomFile = null;
            }

            if (mRecorderRandomFile != null) {
                mRecorderRandomFile.close();
                mRecorderRandomFile = null;
            }
        } catch (IOException exception) {
            LogUtil.warning(TAG, "Test: close File IOException:"
                + exception.getMessage());
            exception.printStackTrace();
        } catch (Exception exception) {
            LogUtil.warning(TAG, "Test: close File Exception:"
                + exception.getMessage());
            exception.printStackTrace();
        }
    }

    /**
     * Close audio save data file.
     */
    public void closeAudioFile() {
        LogUtil.info(TAG,"closeAuidoFile is invoke.");
        if (mAudioSinkGuidanceStreamPlayer != null) {
            mAudioSinkGuidanceStreamPlayer.closeAudioFile();
        }
        if (mAudioSinkMediaAsrPlayer != null) {
            mAudioSinkMediaAsrPlayer.closeAudioFile();
        }
        if (mAudioSinkMediaStreamPlayer != null) {
            mAudioSinkMediaStreamPlayer.closeAudioFile();
        }
        if (mAudioSinkAsrStreamPlayer != null) {
            mAudioSinkAsrStreamPlayer.closeAudioFile();
        }
        if (mAudioSinkTtsStreamPlayer != null) {
            mAudioSinkTtsStreamPlayer.closeAudioFile();
        }
        if (mMeidaSinkGuidanceAacPlayer != null) {
            mMeidaSinkGuidanceAacPlayer.closeAudioFile();
        }
        if (mMediaSinkAsrAacPlayer != null) {
            mMediaSinkAsrAacPlayer.closeAudioFile();
        }
        if (mMediaSinkMediaAacPlayer != null) {
            mMediaSinkMediaAacPlayer.closeAudioFile();
        }
        if (mGuidanceSinkAsrAacPlayer != null) {
            mGuidanceSinkAsrAacPlayer.closeAudioFile();
        }
        if (mGuidanceSinkGuidanceAacPlayer != null) {
            mGuidanceSinkGuidanceAacPlayer.closeAudioFile();
        }
    }

    /**
     * continue Audio Data.
     */
    /*public void continueAudioData() {
        LogUtil.info(TAG,"continueAudioData is invoke.");
        if (mMediaStreamDataType == DATA_TYPE_GUIDANCE) {
            if (mAudioSinkGuidanceStreamPlayer != null) {
                mAudioSinkGuidanceStreamPlayer.continueAudioData();
            }
        } else if (mMediaStreamDataType == DATA_TYPE_ASR) {
            if (mAudioSinkMediaAsrPlayer != null) {
                mAudioSinkMediaAsrPlayer.continueAudioData();
            }
        } else if (mMediaStreamDataType == DATA_TYPE_MEDIA) {
            if (mAudioSinkMediaStreamPlayer != null) {
                mAudioSinkMediaStreamPlayer.continueAudioData();
            }
        }
        if (mGuidanceStreamDataType == DATA_TYPE_ASR) {
            if (mAudioSinkAsrStreamPlayer != null) {
                mAudioSinkAsrStreamPlayer.continueAudioData();
            }
        } else if (mGuidanceStreamDataType == DATA_TYPE_GUIDANCE) {
            if (mAudioSinkTtsStreamPlayer != null) {
                mAudioSinkTtsStreamPlayer.continueAudioData();
            }
        }

        if (mMediaStreamAacDataType == DATA_TYPE_GUIDANCE) {
            if (mMeidaSinkGuidanceAacPlayer != null) {
                mMeidaSinkGuidanceAacPlayer.continueAudioData();
            }
        } else if (mMediaStreamAacDataType == DATA_TYPE_ASR) {
            if (mMediaSinkAsrAacPlayer != null) {
                mMediaSinkAsrAacPlayer.continueAudioData();
            }
        } else if (mMediaStreamAacDataType == DATA_TYPE_MEDIA) {
            if (mMediaSinkMediaAacPlayer != null) {
                mMediaSinkMediaAacPlayer.continueAudioData();
            }
        }
        if (mGuidanceStreamAacDataType == DATA_TYPE_ASR) {
            if (mGuidanceSinkAsrAacPlayer != null) {
                mGuidanceSinkAsrAacPlayer.continueAudioData();
            }
        } else if (mGuidanceStreamAacDataType == DATA_TYPE_GUIDANCE) {
            if (mGuidanceSinkGuidanceAacPlayer != null) {
                mGuidanceSinkGuidanceAacPlayer.continueAudioData();
            }
        }
    }*/

    /**
     * Flush and stop media play audio track.
     */
    public void stopAudioTrack() {
        LogUtil.info(TAG,"stopAudioTrack 1 is invoke.");
        if (mMediaSinkMediaAacPlayer != null) {
            mMediaSinkMediaAacPlayer.stopAudioTrack();
        }
        LogUtil.info(TAG,"stopAudioTrack 2 is invoke.");
        if (mAudioSinkMediaStreamPlayer != null) {
            mAudioSinkMediaStreamPlayer.stopAudioTrack();
        }
    }

    /**
     * Pause audio recorder when receive AMM EVENT_RELEASE_NOTIFICATION.
     */
    public void pauseAudioRecorder() {
        LogUtil.info(TAG,"pauseAudioRecorder is invoke.");
        if (mMicrophoneRecorder != null) {
            mMicrophoneRecorder.pauseRecord(false);
        }
    }

    /**
     * Release Navi focus and request VR focus during MAY_DUCK.
     */
    public void releaseNaviAndReqVrFocus(AudioPlayer audioPlayer, boolean isAac) {
        LogUtil.info(TAG, "releaseNaviAndReqVrFocus start");
        new Thread() {
            public void run() {
                if (isAac) {
                    for (int index = 0; index < WAIT_AAC_AUDIO_STOP_MAX_TIME_COUNT; index++) {
                        if (audioPlayer.isAacWriteLastData()) {
                            // Audio play stop
                            LogUtil.verbose(TAG, "releaseNaviAndReqVrFocus break");
                            break;
                        } else {
                            try {
                                Thread.sleep(WAIT_AAC_AUDIO_STOP_MAX_TIME);  //  sleep 500ms
                            } catch (InterruptedException ex) {
                                ex.printStackTrace();
                                LogUtil.info(TAG, "releaseNaviAndReqVrFocus InterruptedException");
                                Thread.currentThread().interrupt();
                            }
                        }
                    }
                }
                mAudioFocusManager.releaseNaviFocusImmediately();
                mAudioFocusManager.mdAudioFocusReq(FocusReqType.PLAY_VR_REQ);
            }
        }.start();
    }
}
