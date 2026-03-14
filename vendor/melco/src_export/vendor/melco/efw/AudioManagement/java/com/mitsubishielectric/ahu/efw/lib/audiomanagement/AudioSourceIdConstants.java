/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Class which define static constants for audio AudioSourceId
 * from CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
 * _Update20180719.xlsx
 */
public final class AudioSourceIdConstants {

    /**
     * Audio OFF
     * @deprecated Do not use!
     */
    public static final int AUDIO_SOURCE_OFF = -1;

    /**
     * signal source
     */
    public static final int AUDIO_SOURCE_SIGNAL = 1;

    /**
     * Confirmation Tones
     */
    public static final int AUDIO_SOURCE_CONFIRMATION = 2;

    /**
     * Entertainment and Information alerts
     */
    public static final int AUDIO_SOURCE_ALERT = 3;

    /**
     * USB-MP3
     */
    public static final int AUDIOSOURCE_ID_ENT_USB_MP3 = 4;

    /**
     * USB-MP3-2
     */
    public static final int AUDIOSOURCE_ID_ENT_USB_MP3_2 = 5;

    /**
     * Bluetooth Audio
     */
    public static final int AUDIOSOURCE_ID_ENT_BTA = 6;

    /**
     * AUX
     */
    public static final int AUDIOSOURCE_ID_ENT_AUX_AUDIO = 7;

    /**
     * Browser(IP-Radio)
     */
    public static final int AUDIOSOURCE_ID_ENT_IP_RADIO = 8;

    /**
     * IPOD_MP3
     */
    public static final int AUDIOSOURCE_ID_ENT_IPOD = 9;

    /**
     * IPOD_MP3_2
     */
    public static final int AUDIOSOURCE_ID_ENT_IPOD_2 = 10;

    /**
     * IPOD_OUT
     */
    public static final int AUDIOSOURCE_ID_ENT_IPOD_OUT = 11;

    /**
     * MTP_MP3
     */
    public static final int AUDIOSOURCE_ID_ENT_MTP = 12;

    /**
     * MTP_MP3_2
     */
    public static final int AUDIOSOURCE_ID_ENT_MTP_2 = 13;

    /**
     * OwnersManual
     */
    public static final int AUDIOSOURCE_ID_ENT_OWNERSMANUAL = 14;

    /**
     * Radio Tuner AM
     */
    public static final int AUDIOSOURCE_ID_ENT_RADIO_AM = 15;

    /**
     * Radio Tuner DAB
     */
    public static final int AUDIOSOURCE_ID_ENT_RADIO_DAB = 16;

    /**
     * Radio Tuner FM
     */
    public static final int AUDIOSOURCE_ID_ENT_RADIO_FM = 17;

    /**
     * Radio Tuner HD AM
     */
    public static final int AUDIOSOURCE_ID_ENT_RADIO_HD_AM = 18;

    /**
     * Radio Tuner HD FM
     */
    public static final int AUDIOSOURCE_ID_ENT_RADIO_HD_FM = 19;

    /**
     * Radio Sirius
     */
    public static final int AUDIOSOURCE_ID_ENT_RADIO_SIRIUS = 20;

    /**
     * Radio T1
     */
    public static final int AUDIOSOURCE_ID_ENT_RADIO_TI = 21;

    /**
     * RADIO_TA_FM_SELF Internal Tuner:RDS PTY Interrupt(PTY = 31)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM = 22;

    /**
     * RADIO_TA_FM_SELF Internal Tuner:RDS PTY Interrupt(PTY = 1)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS = 23;

    /**
     * RADIO_TA_FM_SELF  Internal Tuner:RDS PTY Interrupt(PTY = 4)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_SPORTS = 24;

    /**
     * RADIO_TA_FM_SELF  Internal Tuner:RDS PTY Interrupt(PTY = 29)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_WEATHER = 25;

    /**
     * RADIO_TA_FM_SELF  Internal Tuner:RDS PTY Interrupt(PTY != 1/4/29/31)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_OTHER = 26;

    /**
     * RADIO_TA_FM_SELF  Internal Tuner:RDS Traffic Announcement(Group 0A)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_TRAFFIC = 27;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 0)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM = 28;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 1)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ROAD_TRAFFIC_FLASH = 29;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 2)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH = 30;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 3)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_WARNING_AND_SERVICE = 31;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 4)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_NEWS_FLASH = 32;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 5)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_AREA_WEATHER_FLASH = 33;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 6)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_EVENT_ANNOUNCEMENTS = 34;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 7)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPECIAL_EVENT = 35;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 8)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_PROGRAM_INFORMATION = 36;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 9)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT = 37;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 10)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_FINANCIAL_REPORT = 38;

    /**
     * RADIO_TA_DAB_SELF Internal Tuner:DAB Announcement(bit 11~15)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_OTHER = 39;

    /**
     * RADIO_TA_HDRADIO_SELF Internal Tuner:HD-Radio Transportation
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_HDRADIO_TRANSPORTATION = 40;

    /**
     * RADIO_TA_AM_SELF Internal Tuner:AM Traffic Infomation(1620/1629 KHz)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_AM_TRAFFIC_INFORMATION = 41;

    /**
     * RADIO_TA_SIRIUS_SELF Internal Tuner:Sirius Traffic Jump
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_SELF_SIRIUS_TRAFFIC_JUMP = 42;

    /**
     * RADIO_TA_FM_OTHER External Tuner:RDS PTY Interrupt(PTY = 31)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM = 43;

    /**
     * RADIO_TA_FM_OTHER External Tuner:RDS PTY Interrupt(PTY = 1)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_NEWS = 44;

    /**
     * RADIO_TA_FM_OTHER External Tuner:RDS PTY Interrupt(PTY = 4)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_SPORTS = 45;

    /**
     * RADIO_TA_FM_OTHER External Tuner:RDS PTY Interrupt(PTY = 29)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_WEATHER = 46;

    /**
     * RADIO_TA_FM_OTHER External Tuner:RDS PTY Interrupt(PTY != 1/4/29/31)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_OTHER = 47;

    /**
     * RADIO_TA_FM_OTHER External Tuner:RDS Traffic Announcement(Group 0A)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC = 48;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 0)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM = 49;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 1)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH = 50;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 2)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH = 51;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 3)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE = 52;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 4)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH = 53;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 5)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH = 54;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 6)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS = 55;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 7)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT = 89;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 8)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION = 90;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 9)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT = 91;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 10)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FINANCIAL_REPORT = 92;

    /**
     * RADIO_TA_DAB_OTHER External Tuner:DAB Announcement(bit 11~15)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_OTHER = 93;

    /**
     * External Tuner:HD-Radio Transportation
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_HDRADIO_TRANSPORTATION = 94;

    /**
     * External Tuner:AM Traffic Infomation(1620/1629 KHz)
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_AM_TRAFFIC_INFORMATION = 95;

    /**
     * External Tuner:Sirius Traffic Jump
     */
    public static final int AUDIOSOURCE_ID_ENT_TA_OTHER_SIRIUS_TRAFFIC_JUMP = 96;

    /**
     * ANDROID_AUTO
     */
    public static final int AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA = 56;

    /**
     * AA_GUIDANCE
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT = 57;

    /**
     * AA_GUIDANCE
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK = 85;

    /**
     * AA_UI
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT = 58;

    /**
     * AA_UI
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK = 86;

    /**
     * Voice
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT = 59;

    /**
     * Voice
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK = 87;

    /**
     * Mirophone
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE = 60;

    /**
     * Legacy In-call
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL = 61;

    /**
     * Main Audio - media
     */
    public static final int AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA = 62;

    /**
     * Main Audio - default
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT = 63;

    /**
     * Main Audio - Telephony
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY = 64;

    /**
     * Main Audio - FaceTime
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_FACETIME = 65;

    /**
     * Main Audio - SpeechRecognition
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION = 66;

    /**
     * Main Audio - alert
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_ALERT = 67;

    /**
     * Main Audio - Alternatte Audio (No duck)
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK = 68;

    /**
     * Alternatte Audio (Duck)
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK = 69;

    /**
     * CARLIFE_MEDIA
     */
    public static final int AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA = 98;

    /**
     * CARLIFE_NAVI_TTS(NODUCK)
     */
    public static final int AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK = 99;

    /**
     * CARLIFE_NAVI_TTS(DUCK)
     */
    public static final int AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK = 100;

    /**
     * CARLIFE_VR
     */
    public static final int AUDIOSOURCE_ID_INF_CARLIFE_VR = 101;

    /**
     * CARLIFE_HFP
     */
    public static final int AUDIOSOURCE_ID_INF_CARLIFE_INCALL = 102;

    /**
     * TomTom Navi
     */
    public static final int AUDIOSOURCE_ID_INF_TOMTOM_NAVI = 104;

    /**
     * TomTom Navi
     */
    public static final int AUDIOSOURCE_ID_INF_TOMTOM_VR = 105;

    /**
     * Incoming(HU sound)
     */
    public static final int AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU = 70;

    /**
     * Incoming(HU sound : multiple)
     */
    public static final int AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI = 88;

    /**
     * Incoming(TEL sound)
     */
    public static final int AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL = 71;

    /**
     * in Call
     */
    public static final int AUDIOSOURCE_ID_INF_HFT_CALL = 72;

    /**
     * R-AUDIO_SOURCE_CALL
     */
    public static final int AUDIOSOURCE_ID_INF_RCALL = 73;

    /**
     * E-AUDIO_SOURCE_CALL
     */
    public static final int AUDIOSOURCE_ID_INF_ECALL = 74;

    /**
     * ECALL TBM route for eAVB case
     */
    public static final int AUDIOSOURCE_ID_INF_ECALL_TBM_EAVB = 106;

    /**
     * ECALL TBM route for USB case
     */
    public static final int AUDIOSOURCE_ID_INF_ECALL_TBM_USB = 107;

    /**
     * App TTS
     */
    public static final int AUDIOSOURCE_ID_INF_APP_TTS = 75;

    /**
     * Entertainment route
     */
    public static final int AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN = 76;

    /**
     * Entertainment route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT = 77;

    /**
     * Entertainment route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK = 78;

    /**
     * Navi route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN = 79;

    /**
     * Navi route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT = 80;

    /**
     * Navi route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK = 81;

    /**
     * Tel route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_TEL_GAIN = 82;

    /**
     * Tel route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT = 83;

    /**
     * Tel route
     */
    public static final int AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK = 84;

    /**
     * Tel route
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB = 97;

    /**
     * MediaVR
     */
    public static final int AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR = 103;

    /**
     * Bluetooth VR
     */
    public static final int AUDIOSOURCE_ID_INF_BLUETOOTH_VR = 108;

    /**
     * Siri EFM
     */
    public static final int AUDIOSOURCE_ID_INF_SIRI_EFM_VR = 109;

    /**
     * Startup sound
     */
    public static final int AUDIOSOURCE_ID_ENT_STARTUP_SOUND = 110;

    /**
     * CP Tel route(32k)
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB = 111;

    /**
     * CP Tel route(48k)
     */
    public static final int AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB = 112;

    /**
     * Alexa VR
     */
    public static final int AUDIOSOURCE_ID_INF_ALEXA_VR = 113;

    /**
     * Alexa wakeup word
     */
    public static final int AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD = 114;

    /**
     * Alexa music
     */
    public static final int AUDIOSOURCE_ID_ENT_ALEXA_MUSIC = 115;

    /**
     * Alexa incoming ringtone
     */
    public static final int AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE = 116;

    /**
     * Alexa call
     */
    public static final int AUDIOSOURCE_ID_INF_ALEXA_CALL = 117;

    /**
     * Alexa alerts
     */
    public static final int AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE = 118;

    /**
     * The largest value of audio source Id
     */
    static final int AUDIOSOURCE_ID_MAX_VALUE = AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE;

    private AudioSourceIdConstants() {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
            AUDIO_SOURCE_OFF,
            AUDIO_SOURCE_SIGNAL,
            AUDIO_SOURCE_CONFIRMATION,
            AUDIO_SOURCE_ALERT,
            AUDIOSOURCE_ID_ENT_USB_MP3,
            AUDIOSOURCE_ID_ENT_USB_MP3_2,
            AUDIOSOURCE_ID_ENT_BTA,
            AUDIOSOURCE_ID_ENT_AUX_AUDIO,
            AUDIOSOURCE_ID_ENT_IP_RADIO,
            AUDIOSOURCE_ID_ENT_IPOD,
            AUDIOSOURCE_ID_ENT_IPOD_2,
            AUDIOSOURCE_ID_ENT_IPOD_OUT,
            AUDIOSOURCE_ID_ENT_MTP,
            AUDIOSOURCE_ID_ENT_MTP_2,
            AUDIOSOURCE_ID_ENT_OWNERSMANUAL,
            AUDIOSOURCE_ID_ENT_RADIO_AM,
            AUDIOSOURCE_ID_ENT_RADIO_DAB,
            AUDIOSOURCE_ID_ENT_RADIO_FM,
            AUDIOSOURCE_ID_ENT_RADIO_HD_AM,
            AUDIOSOURCE_ID_ENT_RADIO_HD_FM,
            AUDIOSOURCE_ID_ENT_RADIO_SIRIUS,
            AUDIOSOURCE_ID_ENT_RADIO_TI,
            AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM,
            AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS,
            AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_SPORTS,
            AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_WEATHER,
            AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_OTHER,
            AUDIOSOURCE_ID_ENT_TA_SELF_RDS_TRAFFIC,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ROAD_TRAFFIC_FLASH,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_WARNING_AND_SERVICE,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_NEWS_FLASH,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_AREA_WEATHER_FLASH,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_EVENT_ANNOUNCEMENTS,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPECIAL_EVENT,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_PROGRAM_INFORMATION,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_FINANCIAL_REPORT,
            AUDIOSOURCE_ID_ENT_TA_SELF_DAB_OTHER,
            AUDIOSOURCE_ID_ENT_TA_SELF_HDRADIO_TRANSPORTATION,
            AUDIOSOURCE_ID_ENT_TA_SELF_AM_TRAFFIC_INFORMATION,
            AUDIOSOURCE_ID_ENT_TA_SELF_SIRIUS_TRAFFIC_JUMP,
            AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM,
            AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_NEWS,
            AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_SPORTS,
            AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_WEATHER,
            AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_OTHER,
            AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FINANCIAL_REPORT,
            AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_OTHER,
            AUDIOSOURCE_ID_ENT_TA_OTHER_HDRADIO_TRANSPORTATION,
            AUDIOSOURCE_ID_ENT_TA_OTHER_AM_TRAFFIC_INFORMATION,
            AUDIOSOURCE_ID_ENT_TA_OTHER_SIRIUS_TRAFFIC_JUMP,
            AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL,
            AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA,
            AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT,
            AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
            AUDIOSOURCE_ID_INF_CARPLAY_FACETIME,
            AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
            AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
            AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK,
            AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
            AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA,
            AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK,
            AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK,
            AUDIOSOURCE_ID_INF_CARLIFE_VR,
            AUDIOSOURCE_ID_INF_CARLIFE_INCALL,
            AUDIOSOURCE_ID_INF_TOMTOM_NAVI,
            AUDIOSOURCE_ID_INF_TOMTOM_VR,
            AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
            AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI,
            AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL,
            AUDIOSOURCE_ID_INF_HFT_CALL,
            AUDIOSOURCE_ID_INF_RCALL,
            AUDIOSOURCE_ID_INF_ECALL,
            AUDIOSOURCE_ID_INF_ECALL_TBM_EAVB,
            AUDIOSOURCE_ID_INF_ECALL_TBM_USB,
            AUDIOSOURCE_ID_INF_APP_TTS,
            AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN,
            AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT,
            AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK,
            AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN,
            AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT,
            AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK,
            AUDIOSOURCE_ID_INF_3RD_TEL_GAIN,
            AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT,
            AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK,
            AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB,
            AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR,
            AUDIOSOURCE_ID_INF_BLUETOOTH_VR,
            AUDIOSOURCE_ID_INF_SIRI_EFM_VR,
            AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB,
            AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB,
            AUDIOSOURCE_ID_INF_ALEXA_VR,
            AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD,
            AUDIOSOURCE_ID_ENT_ALEXA_MUSIC,
            AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE,
            AUDIOSOURCE_ID_INF_ALEXA_CALL,
            AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE
    })
    public @interface AudioSourceId {
    }
}
