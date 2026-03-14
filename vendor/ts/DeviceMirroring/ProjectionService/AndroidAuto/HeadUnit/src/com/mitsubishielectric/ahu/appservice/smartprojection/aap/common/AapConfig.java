// Copyright 2014 Google Inc. All Rights Reserved.

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.common;

import android.media.AudioFormat;
import android.media.AudioManager;

public final class AapConfig {

    public enum ValidAudioFocusType {
        VALID_AUDIO_FOCUS_MEDIA,
        VALID_AUDIO_FOCUS_NAVI,
        VALID_AUDIO_FOCUS_VR,
        VALID_AUDIO_FOCUS_INVALID,
    }

    public static final int WIFI_PORT_FIRST = 9998;

    public static final int SLEEP_1000 = 1000;
    public static final int SLEEP_100 = 100;
    public static final int SLEEP_500 = 500;
    public static final int CHECK_COUNT = 300;
    public static final int SEND_VEHICLE_COUNT = 10;
    public static final int SLEEP_10 = 10;
    public static final int SLEEP_50 = 50;
    public static final int WIFI_START_CHECK_COUNT = 500;

    public static final int AUDIO_CHANNEL_MEDIA = 100;
    public static final int AUDIO_CHANNEL_GUIDANCE = 101;
    public static final int AUDIO_TYPE_MEDIA = 200;
    public static final int AUDIO_TYPE_GUIDANCE = 201;
    public static final int AUDIO_TYPE_ASR = 202;
    //Media channel with media
    public static final int AUDIO_CHANNELS_MEDIA = 2;
    public static final int AUDIO_BITS_MEDIA = 16;
    public static final int SAMPLING_RATE_MEDIA = 48000;
    //Guidance channel with guidance
    public static final int AUDIO_CHANNELS_TTS = 1;
    public static final int AUDIO_BITS_TTS = 16;
    public static final int SAMPLING_RATE_TTS_16K = 16000;
    public static final int SAMPLING_RATE_TTS_48K = 48000;
    // Stream type
    public static final int STREAM_TYPE_MUSIC = AudioManager.STREAM_MUSIC;
    public static final int STREAM_TYPE_NOTIFICATION = AudioManager.STREAM_NOTIFICATION;
    public static final int AUDIO_CHANNEL_MONO = AudioFormat.CHANNEL_OUT_MONO;
    public static final int AUDIO_CHANNEL_STEREO = AudioFormat.CHANNEL_OUT_STEREO;
    public static final int AUDIO_FORMAT_PCM_16BIT = AudioFormat.ENCODING_PCM_16BIT;
    // vr play state
    public static final int VR_PLAY_START = 1;
    public static final int VR_PLAY_STOP = 2;
    // VR focus delay
    public static final int VR_FOCUS_RELEASE_DELAY = 0;
    // Navi focus delay
    public static final int NAVI_FOCUS_RELEASE_DELAY = 1;
    //delay handle in poweroff
    public static final int POWER_OFF_RELEASE_DELAY = 2;
    //  delay time
    public static final int FOCUS_RELEASE_DELAY_TIME = 600;
    //  delay time
    public static final int POWER_OFF_DELAY_TIME = 1000;
    // wait MD send byebye response time
    public static final int WAIT_TIME_BYE_RESPONSE_TIMEOUT = 2000;

    // video solution config
    public static final String DEBUG_HU_CONFIGURATION = "debug.hu.configurarion";
    public static final int VIDEO_SIZE_480P = 480;
    public static final int VIDEO_SIZE_720P = 720;

    public static final int MUTE_STATE_OFF = 0;
    public static final int MUTE_STATE_ON  = 1;

    // MP
    public static final int MP_SCREEN_WIDTH_1024 = 1024;
    public static final int MP_SCREEN_HEIGHT_768 = 768;
    public static final int MP_RESOLUTION_1024 = 1024;
    public static final int MP_RESOLUTION_567 = 567;
    public static final int MP_RESOLUTION_800 = 800;
    public static final int MP_RESOLUTION_443 = 443;
    public static final int MP_REAL_DPI_480P = 119;
    public static final int MP_REAL_DPI_720P = 152;
    public static final int MP_REPORT_DPI_480P = 157;
    public static final int MP_REPORT_DPI_720P = 201;
    public static final float MP_PIXEL_ASPECT_RATIO_480P = 1.0f;
    public static final float MP_PIXEL_ASPECT_RATIO_720P = 1.0f;
    public static final int MP_SURFACE_WIDTH = 1024;
    public static final int MP_SURFACE_HEIGHT_480P = 614;
    public static final int MP_SURFACE_HEIGHT_720P = 720;

    // video touch solution
    public static final int MP_VIDEO_MARGIN_X_480P = 0;
    public static final int MP_VIDEO_MARGIN_Y_480P = 47;
    public static final int MP_VIDEO_MARGIN_X_720P = 256;
    public static final int MP_VIDEO_MARGIN_Y_720P = 153;
    public static final int MP_VIDEO_RESOLUTION_WIDTH_480P = 800;
    public static final int MP_VIDEO_RESOLUTION_HIGHT_480P = 443;
    public static final int MP_VIDEO_RESOLUTION_WIDTH_720P = 1024;
    public static final int MP_VIDEO_RESOLUTION_HIGHT_720P = 567;
    public static final int MP_VIDEO_REAL_WIDTH_480P = 1024;
    public static final int MP_VIDEO_REAL_HIGHT_480P = 614;
    public static final int MP_VIDEO_REAL_WIDTH_720P = 1280;
    public static final int MP_VIDEO_REAL_HIGHT_720P = 720;

    // Toro and 500BEV
    public static final int TORO_SCREEN_WIDTH_1280 = 1280;
    public static final int TORO_SCREEN_HEIGHT_768 = 768;
    public static final int TORO_RESOLUTION_1280 = 1280;
    public static final int TORO_RESOLUTION_688 = 688;
    public static final int TORO_RESOLUTION_800 = 800;
    public static final int TORO_RESOLUTION_430 = 430;
    public static final int TORO_REAL_DPI_480P = 133;
    public static final int TORO_REAL_DPI_720P = 213;
    public static final int TORO_REPORT_DPI_480P = 150;
    public static final int TORO_REPORT_DPI_720P = 240;
    public static final float TORO_PIXEL_ASPECT_RATIO_480P = 1.0f;
    public static final float TORO_PIXEL_ASPECT_RATIO_720P = 1.0f;
    public static final int TORO_SURFACE_WIDTH = 1280;
    public static final int TORO_SURFACE_HEIGHT_480P = 768;
    public static final int TORO_SURFACE_HEIGHT_720P = 720;

    public static final int TORO_VIDEO_MARGIN_X_480P = 0;
    public static final int TORO_VIDEO_MARGIN_Y_480P = 80;
    public static final int TORO_VIDEO_MARGIN_X_720P = 0;
    public static final int TORO_VIDEO_MARGIN_Y_720P = 32;
    public static final int TORO_VIDEO_RESOLUTION_WIDTH_480P = 800;
    public static final int TORO_VIDEO_RESOLUTION_HIGHT_480P = 430;
    public static final int TORO_VIDEO_RESOLUTION_WIDTH_720P = 1280;
    public static final int TORO_VIDEO_RESOLUTION_HIGHT_720P = 688;
    public static final int TORO_VIDEO_REAL_WIDTH_480P = 1280;
    public static final int TORO_VIDEO_REAL_HIGHT_480P = 768;
    public static final int TORO_VIDEO_REAL_WIDTH_720P = 1280;
    public static final int TORO_VIDEO_REAL_HIGHT_720P = 720;

    // 500BEV 10.25inch
    public static final int BEV_SCREEN_WIDTH_1920 = 1920;
    public static final int BEV_SCREEN_HEIGHT_720 = 720;
    public static final int BEV_RESOLUTION_1280 = 1280;
    public static final int BEV_RESOLUTION_468 = 468;
    public static final int BEV_RESOLUTION_800 = 800;
    public static final int BEV_RESOLUTION_293 = 293;
    public static final int BEV_RESOLUTION_1724 = 1724;
    public static final int BEV_RESOLUTION_630 = 630;
    public static final int BEV_REAL_DPI_480P = 93;
    public static final int BEV_REAL_DPI_720P = 149;
    public static final int BEV_REAL_DPI_1080P = 200;
    public static final int BEV_REPORT_DPI_480P = 104;
    public static final int BEV_REPORT_DPI_720P = 165;
    public static final int BEV_REPORT_DPI_1080P = 222;
    public static final float BEV_PIXEL_ASPECT_RATIO_480P = 1.0f;
    public static final float BEV_PIXEL_ASPECT_RATIO_720P = 1.0f;
    public static final float BEV_PIXEL_ASPECT_RATIO_1080P = 1.0f;
    public static final int BEV_SURFACE_WIDTH = 1724;
    public static final int BEV_SURFACE_HEIGHT_480P = 1034;
    public static final int BEV_SURFACE_HEIGHT_720P = 970;
    public static final int BEV_SURFACE_HEIGHT_1080P = 1080;

    public static final int BEV_VIDEO_MARGIN_X_480P = 0;
    public static final int BEV_VIDEO_MARGIN_Y_480P = 403;
    public static final int BEV_VIDEO_MARGIN_X_720P = 0;
    public static final int BEV_VIDEO_MARGIN_Y_720P = 339;
    public static final int BEV_VIDEO_MARGIN_X_1080P = 196;
    public static final int BEV_VIDEO_MARGIN_Y_1080P = 450;
    public static final int BEV_VIDEO_RESOLUTION_WIDTH_480P = 800;
    public static final int BEV_VIDEO_RESOLUTION_HIGHT_480P = 293;
    public static final int BEV_VIDEO_RESOLUTION_WIDTH_720P = 1280;
    public static final int BEV_VIDEO_RESOLUTION_HIGHT_720P = 468;
    public static final int BEV_VIDEO_RESOLUTION_WIDTH_1080P = 1724;
    public static final int BEV_VIDEO_RESOLUTION_HIGHT_1080P = 630;
    public static final int BEV_VIDEO_REAL_WIDTH_480P = 1724;
    public static final int BEV_VIDEO_REAL_HIGHT_480P = 1034;
    public static final int BEV_VIDEO_REAL_WIDTH_720P = 1724;
    public static final int BEV_VIDEO_REAL_HIGHT_720P = 970;
    public static final int BEV_VIDEO_REAL_WIDTH_1080P = 1920;
    public static final int BEV_VIDEO_REAL_HIGHT_1080P = 1080;

    // Toro 1200P
    public static final int TORO_1200P_SCREEN_WIDTH_1200 = 1200;
    public static final int TORO_1200P_SCREEN_HEIGHT_1920 = 1920;
    public static final int TORO_1200P_RESOLUTION_1200 = 1200;
    public static final int TORO_1200P_RESOLUTION_720 = 720;
    public static final int TORO_1200P_RESOLUTION_800 = 800;
    public static final int TORO_1200P_RESOLUTION_480 = 480;
    public static final int TORO_1200P_RESOLUTION_789 = 789;
    public static final int TORO_1200P_RESOLUTION_1080 = 1080;
    public static final int TORO_1200P_REAL_DPI_480P = 150;
    public static final int TORO_1200P_REAL_DPI_720P = 224;
    public static final int TORO_1200P_REAL_DPI_1080P = 147;
    public static final int TORO_1200P_REPORT_DPI_480P = 171;
    public static final int TORO_1200P_REPORT_DPI_720P = 256;
    public static final int TORO_1200P_REPORT_DPI_1080P = 168;
    public static final float TORO_1200P_PIXEL_ASPECT_RATIO_480P = 1.0f;
    public static final float TORO_1200P_PIXEL_ASPECT_RATIO_720P = 1.0f;
    public static final float TORO_1200P_PIXEL_ASPECT_RATIO_1080P = 1.0f;
    public static final int TORO_1200P_SURFACE_WIDTH = 1280;
    public static final int TORO_1200P_SURFACE_HEIGHT_480P = 720;
    public static final int TORO_1200P_SURFACE_HEIGHT_720P = 720;
    public static final int TORO_1200P_SURFACE_HEIGHT_1080P = 1644;

    public static final int TORO_1200P_VIDEO_MARGIN_X_480P = 0;
    public static final int TORO_1200P_VIDEO_MARGIN_Y_480P = 0;
    public static final int TORO_1200P_VIDEO_MARGIN_X_720P = 80;
    public static final int TORO_1200P_VIDEO_MARGIN_Y_720P = 0;
    public static final int TORO_1200P_VIDEO_MARGIN_X_1080P = 1722;
    public static final int TORO_1200P_VIDEO_MARGIN_Y_1080P = 0;
    public static final int TORO_1200P_VIDEO_RESOLUTION_WIDTH_480P = 800;
    public static final int TORO_1200P_VIDEO_RESOLUTION_HIGHT_480P = 480;
    public static final int TORO_1200P_VIDEO_RESOLUTION_WIDTH_720P = 1200;
    public static final int TORO_1200P_VIDEO_RESOLUTION_HIGHT_720P = 720;
    public static final int TORO_1200P_VIDEO_RESOLUTION_WIDTH_1080P = 789;
    public static final int TORO_1200P_VIDEO_RESOLUTION_HIGHT_1080P = 1080;
    public static final int TORO_1200P_VIDEO_REAL_WIDTH_480P = 1200;
    public static final int TORO_1200P_VIDEO_REAL_HIGHT_480P = 720;
    public static final int TORO_1200P_VIDEO_REAL_WIDTH_720P = 1280;
    public static final int TORO_1200P_VIDEO_REAL_HIGHT_720P = 720;
    public static final int TORO_1200P_VIDEO_REAL_WIDTH_1080P = 2922;
    public static final int TORO_1200P_VIDEO_REAL_HIGHT_1080P = 1644;

    // MP 10.1inch 1920x1200
    public static final int MP_1920P_SCREEN_WIDTH_1920 = 1920;
    public static final int MP_1920P_SCREEN_HEIGHT_1200 = 1200;
    public static final int MP_1920P_RESOLUTION_1280 = 1280;
    public static final int MP_1920P_RESOLUTION_596 = 596;
    public static final int MP_1920P_RESOLUTION_800 = 800;
    public static final int MP_1920P_RESOLUTION_373 = 373;
    public static final int MP_1920P_RESOLUTION_1920 = 1920;
    public static final int MP_1920P_RESOLUTION_894 = 894;
    public static final int MP_1920P_REAL_DPI_480P = 93;
    public static final int MP_1920P_REAL_DPI_720P = 149;
    public static final int MP_1920P_REAL_DPI_1080P = 224;
    public static final int MP_1920P_REPORT_DPI_480P = 128;
    public static final int MP_1920P_REPORT_DPI_720P = 205;
    public static final int MP_1920P_REPORT_DPI_1080P = 308;
    public static final float MP_1920P_PIXEL_ASPECT_RATIO_480P = 1.0f;
    public static final float MP_1920P_PIXEL_ASPECT_RATIO_720P = 1.0f;
    public static final float MP_1920P_PIXEL_ASPECT_RATIO_1080P = 1.0f;
    public static final int MP_1920P_SURFACE_WIDTH = 1920;
    public static final int MP_1920P_SURFACE_HEIGHT_480P = 1152;
    public static final int MP_1920P_SURFACE_HEIGHT_720P = 1080;
    public static final int MP_1920P_SURFACE_HEIGHT_1080P = 1080;

    public static final int MP_1920P_VIDEO_MARGIN_X_480P = 0;
    public static final int MP_1920P_VIDEO_MARGIN_Y_480P = 257;
    public static final int MP_1920P_VIDEO_MARGIN_X_720P = 0;
    public static final int MP_1920P_VIDEO_MARGIN_Y_720P = 186;
    public static final int MP_1920P_VIDEO_MARGIN_X_1080P = 0;
    public static final int MP_1920P_VIDEO_MARGIN_Y_1080P = 186;
    public static final int MP_1920P_VIDEO_RESOLUTION_WIDTH_480P = 800;
    public static final int MP_1920P_VIDEO_RESOLUTION_HIGHT_480P = 373;
    public static final int MP_1920P_VIDEO_RESOLUTION_WIDTH_720P = 1280;
    public static final int MP_1920P_VIDEO_RESOLUTION_HIGHT_720P = 596;
    public static final int MP_1920P_VIDEO_RESOLUTION_WIDTH_1080P = 1920;
    public static final int MP_1920P_VIDEO_RESOLUTION_HIGHT_1080P = 894;
    public static final int MP_1920P_VIDEO_REAL_WIDTH_480P = 1920;
    public static final int MP_1920P_VIDEO_REAL_HIGHT_480P = 1152;
    public static final int MP_1920P_VIDEO_REAL_WIDTH_720P = 1920;
    public static final int MP_1920P_VIDEO_REAL_HIGHT_720P = 1080;
    public static final int MP_1920P_VIDEO_REAL_WIDTH_1080P = 1920;
    public static final int MP_1920P_VIDEO_REAL_HIGHT_1080P = 1080;

}
