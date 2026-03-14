/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import android.media.AudioManager;
import android.support.annotation.IntDef;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InfoControl;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeRequest;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Class which define static constants for Audio Type - Stream
 * from CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
 * _Update20180719.xlsx
 */
final class AudioSourceIdUtil {
    /**
     * Audio Stream Initial Value
     */
    public static final int AUDIO_STREAM_ERROR = -1;

    /**
     * Signal Source
     */
    public static final int AUDIO_REQ_SIGNAL_SOURCE = 0;

    /**
     * Ecall
     */
    public static final int AUDIO_REQ_ECALL = 1;

    /**
     * VR(CarPlay)
     */
    public static final int AUDIO_REQ_VR_CARPLAY = 2;

    /**
     * VR(AndroidAuto)
     */
    public static final int AUDIO_REQ_VR_ANDROIDAUTO = 3;

    /**
     * VR(CarLife)
     */
    public static final int AUDIO_REQ_VR_CARLIFE = 4;

    /**
     * VR(TomTom)
     */
    public static final int AUDIO_REQ_VR_TOMTOM = 5;

    /**
     * BT_VR
     */
    public static final int AUDIO_REQ_BT_VR = 6;

    /**
     * Siri EFM
     */
    public static final int AUDIO_REQ_SIRI_EFM = 7;

    /**
     * VR(Alexa)
     */
    public static final int AUDIO_REQ_VR_ALEXA = 8;

    /**
     * HFP
     */
    public static final int AUDIO_REQ_HFP = 9;

    /**
     * HFP(Multiple incomingl)
     */
    public static final int AUDIO_REQ_HFP_MULTIPLE_INCOMINGL = 10;

    /**
     * HFP(Rcall)
     */
    public static final int AUDIO_REQ_HFP_RCALL = 11;

    /**
     * HFP(CarPlay)
     */
    public static final int AUDIO_REQ_HFP_CARPLAY = 12;

    /**
     * HFP(AndroidAuto)
     */
    public static final int AUDIO_REQ_HFP_ANDROIDAUTO = 13;

    /**
     * HFP(CarLife)
     */
    public static final int AUDIO_REQ_HFP_CARLIFE = 14;

    /**
     * HFP(Alexa)
     */
    public static final int AUDIO_REQ_HFP_ALEXA = 15;

    /**
     * NAV(CarPlay)
     */
    public static final int AUDIO_REQ_NAV_CARPLAY = 16;

    /**
     * NAV(AndroidAuto)
     */
    public static final int AUDIO_REQ_NAV_ANDROIDAUTO = 17;

    /**
     * NAV(CarLife)
     */
    public static final int AUDIO_REQ_NAV_CARLIFE = 18;

    /**
     * NAV(TomTom)
     */
    public static final int AUDIO_REQ_NAV_TOMTOM = 19;

    /**
     * App TTS
     */
    public static final int AUDIO_REQ_APP_TTS = 20;

    /**
     * App TTS(CarPlay)
     */
    public static final int AUDIO_REQ_APP_TTS_CARPLAY = 21;

    /**
     * Confirmation Tones
     */
    public static final int AUDIO_REQ_CONFIRMATION_TONES = 22;

    /**
     * Entertainment and Information Alert
     */
    public static final int AUDIO_REQ_ENTERTAINMENT_AND_INFORMATION_ALERT = 23;

    /**
     * Entertainment(TA)
     */
    public static final int AUDIO_REQ_ENTERTAINMENT_TA = 24;

    /**
     * Entertainment
     */
    public static final int AUDIO_REQ_ENTERTAINMENT = 25;

    /**
     * Entertainment
     */
    public static final int AUDIO_REQ_ENTERTAINMENT_STARTUP_SOUND = 26;

    /**
     * 3rdPartyApp Tel Route (MAYDUCK)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_MAYDUCK = 27;

    /**
     * 3rdPartyApp Tel Route (TRANSIENT)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_TRANSIENT = 28;

    /**
     * 3rdPartyApp Tel Route (GAIN)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_GAIN = 29;

    /**
     * 3rdPartyApp Navi Route (MEYDUCK)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_MEYDUCK = 30;

    /**
     * 3rdPartyApp Navi Route (TRANSIENT)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_TRANSIENT = 31;

    /**
     * 3rdPartyApp Navi Route (GAIN)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_GAIN = 32;

    /**
     * 3rdPartyApp ENT Route (MEYDUCK)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_MEYDUCK = 33;

    /**
     * 3rdPartyApp ENT Route (TRANSIENT)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_TRANSIENT = 34;

    /**
     * 3rdPartyApp ENT Route (GAIN)
     */
    public static final int AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_GAIN = 35;

    /**
     * Alexa Wakeup Word
     */
    public static final int AUDIO_REQ_WAKEUPWORD_ALEXA = 36;

    /**
     * Priority levels for different audio source ID
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({PRIORITY_SIGNAL_SOURCE, PRIORITY_ECALL, PRIORITY_VR, PRIORITY_HFP, PRIORITY_NAVI,
            PRIORITY_APP_TTS, PRIORITY_CONFIRMATION_TONES, PRIORITY_ALERT, PRIORITY_ENTERTAINMENT,
            PRIORITY_WAKEUPWORD})
    public @interface PriorityLevel {
    }

    /**
     * Signal Source Priority
     */
    public static final int PRIORITY_SIGNAL_SOURCE = 1;

    /**
     * Emergency call Priority
     */
    public static final int PRIORITY_ECALL = 2;

    /**
     * VR Priority
     */
    public static final int PRIORITY_VR = 3;

    /**
     * HFP Priority
     */
    public static final int PRIORITY_HFP = 4;

    /**
     * Navi Priority
     */
    public static final int PRIORITY_NAVI = 5;

    /**
     * Text to Speech App Priority
     */
    public static final int PRIORITY_APP_TTS = 6;

    /**
     * Confirmation tones Priority
     */
    public static final int PRIORITY_CONFIRMATION_TONES = 7;

    /**
     * Alert Priority
     */
    public static final int PRIORITY_ALERT = 8;

    /**
     * Entertainment Priority
     */
    public static final int PRIORITY_ENTERTAINMENT = 11;

    /**
     * Alexa Wakeup Word Priority
     */
    public static final int PRIORITY_WAKEUPWORD = 100;

    /**
     * M-CPU Output Audio HAL
     *
     * No output
     */
    public static final int OUTPUT_NO_OUTPUT = -1;

    /**
     * Output Entertainment
     */
    public static final int OUTPUT_ENT = 0;

    /**
     * Output Alternate
     */
    public static final int OUTPUT_ALTERNATE = 1;

    /**
     * Output INFO1(Navi)
     */
    public static final int OUTPUT_INFO1 = 2;

    /**
     * Output Info2(Tel)
     */
    public static final int OUTPUT_INFO2 = 3;

    /**
     * Constant to check is AudioSourceId is Vr and Vr type.
     * Needed for Reverse Mute sequence
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.CanMuteStateGettingResponse
     */
    public static final int NOT_VR = 0;
    public static final int SIRI_VR = 1;
    public static final int OTHER_VR = 2;

    private AudioSourceIdUtil() {
    }

    /**
     * AudioArbitrationTableType - Priority(CFTS019)
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-K (AudioArbitrationTableType)
     *
     * @param audioSourceId audio source ID
     * @return audio stream value(AUDIO_REQ_SIGNAL_SOURCE...AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_GAIN) or
     * AUDIO_STREAM_ERROR if audioSourceId is wrong)
     */
    public static int getTypeById(int audioSourceId) {
        int type;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL:
                type = AUDIO_REQ_SIGNAL_SOURCE;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
                type = AUDIO_REQ_ECALL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
                type = AUDIO_REQ_VR_CARPLAY;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
                type = AUDIO_REQ_VR_ANDROIDAUTO;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
                type = AUDIO_REQ_HFP;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
                type = AUDIO_REQ_HFP_MULTIPLE_INCOMINGL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
                type = AUDIO_REQ_HFP_RCALL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
                type = AUDIO_REQ_HFP_CARPLAY;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
                type = AUDIO_REQ_HFP_ANDROIDAUTO;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
                type = AUDIO_REQ_NAV_CARPLAY;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
                type = AUDIO_REQ_NAV_ANDROIDAUTO;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
                type = AUDIO_REQ_APP_TTS;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
                type = AUDIO_REQ_APP_TTS_CARPLAY;
                break;
            case AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION:
                type = AUDIO_REQ_CONFIRMATION_TONES;
                break;
            case AudioSourceIdConstants.AUDIO_SOURCE_ALERT:
                type = AUDIO_REQ_ENTERTAINMENT_AND_INFORMATION_ALERT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_SPORTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_WEATHER:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_OTHER:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_TRAFFIC:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ROAD_TRAFFIC_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_WARNING_AND_SERVICE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_NEWS_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_AREA_WEATHER_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_EVENT_ANNOUNCEMENTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPECIAL_EVENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_PROGRAM_INFORMATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_FINANCIAL_REPORT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_OTHER:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_HDRADIO_TRANSPORTATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_AM_TRAFFIC_INFORMATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_SIRIUS_TRAFFIC_JUMP:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_NEWS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_SPORTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_WEATHER:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_OTHER:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FINANCIAL_REPORT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_OTHER:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_HDRADIO_TRANSPORTATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_AM_TRAFFIC_INFORMATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_SIRIUS_TRAFFIC_JUMP:
                type = AUDIO_REQ_ENTERTAINMENT_TA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IP_RADIO:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_OUT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_OWNERSMANUAL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_HD_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_HD_FM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_TI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC:
                type = AUDIO_REQ_ENTERTAINMENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_STARTUP_SOUND:
                type = AUDIO_REQ_ENTERTAINMENT_STARTUP_SOUND;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
                type = AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_MAYDUCK;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
                type = AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_TRANSIENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
                type = AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_GAIN;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
                type = AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_MEYDUCK;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
                type = AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_TRANSIENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
                type = AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_GAIN;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK:
                type = AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_MEYDUCK;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT:
                type = AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_TRANSIENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN:
                type = AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_GAIN;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
                type = AUDIO_REQ_NAV_CARLIFE;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
                type = AUDIO_REQ_VR_CARLIFE;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
                type = AUDIO_REQ_HFP_CARLIFE;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
                type = AUDIO_REQ_NAV_TOMTOM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
                type = AUDIO_REQ_VR_TOMTOM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
                type = AUDIO_REQ_BT_VR;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
                type = AUDIO_REQ_SIRI_EFM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                type = AUDIO_REQ_HFP_ALEXA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                type = AUDIO_REQ_VR_ALEXA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD:
                type = AUDIO_REQ_WAKEUPWORD_ALEXA;
                break;
            default:
                type = AUDIO_STREAM_ERROR;
                break;
        }
        return type;
    }

    /**
     * type - Priority(CFTS019)
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-J (type)
     *
     * @param audioSourceId audio source ID
     * @return priority type(PRIORITY_TYPE_ECALL...PRIORITY_TYPE_ENTERTAINMENT)
     */
    @AudioModeManager.PriorityType
    static int getPriorityTypeForId(int audioSourceId) {
        int priorityType;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
                priorityType = AudioModeManager.PRIORITY_TYPE_ECALL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
                priorityType = AudioModeManager.PRIORITY_TYPE_NAV;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                priorityType = AudioModeManager.PRIORITY_TYPE_VR;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
                priorityType = AudioModeManager.PRIORITY_TYPE_APP_TTS;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD:
                priorityType = AudioModeManager.PRIORITY_TYPE_WAKEUPWORD_ALEXA;
                break;
            default:
                priorityType = AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
                break;
        }
        return priorityType;
    }

    /**
     * value(1:highest,11:lowest) - Priority(CFTS019)
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-L (value)
     *
     * @param audioSourceId audio source ID
     * @return t apriority(1...11)
     */
    @PriorityLevel
    public static int getPriority(int audioSourceId) {
        int priority;
        switch (getTypeById(audioSourceId)) {
            case AUDIO_REQ_SIGNAL_SOURCE:
                priority = PRIORITY_SIGNAL_SOURCE;
                break;
            case AUDIO_REQ_ECALL:
                priority = PRIORITY_ECALL;
                break;
            case AUDIO_REQ_VR_CARPLAY:
            case AUDIO_REQ_VR_ANDROIDAUTO:
            case AUDIO_REQ_VR_CARLIFE:
            case AUDIO_REQ_VR_TOMTOM:
            case AUDIO_REQ_BT_VR:
            case AUDIO_REQ_SIRI_EFM:
            case AUDIO_REQ_VR_ALEXA:
                priority = PRIORITY_VR;
                break;
            case AUDIO_REQ_HFP:
            case AUDIO_REQ_HFP_MULTIPLE_INCOMINGL:
            case AUDIO_REQ_HFP_RCALL:
            case AUDIO_REQ_HFP_CARPLAY:
            case AUDIO_REQ_HFP_ANDROIDAUTO:
            case AUDIO_REQ_HFP_CARLIFE:
            case AUDIO_REQ_HFP_ALEXA:
                priority = PRIORITY_HFP;
                break;
            case AUDIO_REQ_NAV_CARPLAY:
            case AUDIO_REQ_NAV_ANDROIDAUTO:
            case AUDIO_REQ_NAV_CARLIFE:
            case AUDIO_REQ_NAV_TOMTOM:
                priority = PRIORITY_NAVI;
                break;
            case AUDIO_REQ_APP_TTS:
            case AUDIO_REQ_APP_TTS_CARPLAY:
                priority = PRIORITY_APP_TTS;
                break;
            case AUDIO_REQ_CONFIRMATION_TONES:
                priority = PRIORITY_CONFIRMATION_TONES;
                break;
            case AUDIO_REQ_ENTERTAINMENT_AND_INFORMATION_ALERT:
                priority = PRIORITY_ALERT;
                break;
            case AUDIO_REQ_ENTERTAINMENT_TA:
            case AUDIO_REQ_ENTERTAINMENT:
            case AUDIO_REQ_ENTERTAINMENT_STARTUP_SOUND:
            case AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_MAYDUCK:
            case AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_TRANSIENT:
            case AUDIO_REQ_3RDPARTYAPP_TEL_ROUTE_GAIN:
            case AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_MEYDUCK:
            case AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_TRANSIENT:
            case AUDIO_REQ_3RDPARTYAPP_NAVI_ROUTE_GAIN:
            case AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_MEYDUCK:
            case AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_TRANSIENT:
            case AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_GAIN:
                priority = PRIORITY_ENTERTAINMENT;
                break;
            case AUDIO_REQ_WAKEUPWORD_ALEXA:
                priority = PRIORITY_WAKEUPWORD;
                break;
            default:
                throw new IllegalArgumentException(
                        "Invalid audio source id type: " + audioSourceId);
        }
        return priority;
    }

    /**
     * Driver Front - Information Speaker output
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-S (Driver Front)
     *
     * @param audioSourceId audio source ID
     * @return int INTERRUPT_SOUND_IS_OUTPUT or INTERRUPT_SOUND_IS_NOT_OUTPUT
     */
    public static int audioInfoDriverFrontById(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL:
            case AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION:
            case AudioSourceIdConstants.AUDIO_SOURCE_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                return InfoControl.INTERRUPT_SOUND_IS_OUTPUT;
            default:
                return InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
        }
    }

    /**
     * Passenger Front - Information Speaker output
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-T (Passenger Front)
     *
     * @param audioSourceId audio source ID
     * @return int INTERRUPT_SOUND_IS_OUTPUT or INTERRUPT_SOUND_IS_NOT_OUTPUT
     */
    public static int audioInfoPassFrontById(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL:
            case AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION:
            case AudioSourceIdConstants.AUDIO_SOURCE_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                return InfoControl.INTERRUPT_SOUND_IS_OUTPUT;
            default:
                return InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
        }
    }

    /**
     * Driver Rear - Information Speaker output
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-U (Driver Rear)
     *
     * @param audioSourceId audio source ID
     * @return int INTERRUPT_SOUND_IS_OUTPUT or INTERRUPT_SOUND_IS_NOT_OUTPUT
     */
    public static int audioInfoDriverRearById(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
                return InfoControl.INTERRUPT_SOUND_IS_OUTPUT;
            default:
                return InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
        }
    }

    /**
     * Passenger Rear - Information Speaker output
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-V (Passenger Rear)
     *
     * @param audioSourceId audio source ID
     * @return int INTERRUPT_SOUND_IS_OUTPUT or INTERRUPT_SOUND_IS_NOT_OUTPUT
     */
    public static int audioInfoPassRearById(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
                return InfoControl.INTERRUPT_SOUND_IS_OUTPUT;
            default:
                return InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
        }
    }

    /**
     * Entertainment Speaker output
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-W...Z (Entertainment Speaker output)
     *
     * @param audioSourceId audio source ID
     * @return int array with mute state for driver/passenger front/rear side
     */
    static int[] getEntertainmentSpeakerOutput(int audioSourceId) {
        int[] speakeArray;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                speakeArray = new int[]{
                        InformationInterruptRequest.MUTE,
                        InformationInterruptRequest.MUTE,
                        InformationInterruptRequest.MUTE,
                        InformationInterruptRequest.MUTE
                };
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
                speakeArray = new int[]{
                        InformationInterruptRequest.MUTE,
                        InformationInterruptRequest.ATTENUATE,
                        InformationInterruptRequest.ATTENUATE,
                        InformationInterruptRequest.ATTENUATE
                };
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
                speakeArray = new int[]{
                        InformationInterruptRequest.MUTE,
                        InformationInterruptRequest.MUTE,
                        InformationInterruptRequest.ATTENUATE,
                        InformationInterruptRequest.ATTENUATE
                };
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
                speakeArray = new int[]{
                        InformationInterruptRequest.ATTENUATE,
                        InformationInterruptRequest.ATTENUATE,
                        InformationInterruptRequest.ATTENUATE,
                        InformationInterruptRequest.ATTENUATE
                };
                break;
            default:
                speakeArray = new int[]{
                        InformationInterruptRequest.UNMUTE,
                        InformationInterruptRequest.UNMUTE,
                        InformationInterruptRequest.UNMUTE,
                        InformationInterruptRequest.UNMUTE
                };
                break;
        }
        return speakeArray;
    }

    /**
     * Source type
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-I (Source type)
     *
     * @param audioSourceId audio source ID
     * @return audio source type (AUDIO_SOURCE_TYPE_SIGNAL_SOURCE .. AUDIO_SOURCE_TYPE_INFORMATION)
     */
    static int audioSourceTypeById(int audioSourceId) {
        int type;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL:
                type = AudioModeManager.AUDIOSOURCE_TYPE_SIGNAL_SOURCE;
                break;
            case AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION:
                type = AudioModeManager.AUDIOSOURCE_TYPE_CONFIRMATION_TONE;
                break;
            case AudioSourceIdConstants.AUDIO_SOURCE_ALERT:
                type = AudioModeManager.AUDIOSOURCE_TYPE_ALERT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                type = AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION;
                break;
            default:
                type = AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT;
                break;
        }
        return type;
    }

    /**
     * Get backup type for entertainment sources
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx   "AudioSourceID" Sheet Column-P (Back up LastSource)
     *
     * @param audioSourceId audio source ID
     * @return if column-P is empty return BACKUP_DISABLE, else return BACKUP_ENABLE
     */
    @SourceChangeRequest.Backup
    static int getBackupByAudioSourceId(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IP_RADIO:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_OUT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_OWNERSMANUAL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_HD_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_HD_FM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_TI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC:
                return SourceChangeRequest.BACKUP_ENABLE;
            default:
                return SourceChangeRequest.BACKUP_DISABLE;
        }
    }

    /**
     * Get fadeout time type for entertainment sources
     * Refer AndroidPF_SystemDesign_v1.4.pdf page 116 under Fig. 6.3.1-2.
     *
     * @param audioSourceId audio source ID
     * @return FADEOUT_MINIMUM_TIME only at CarPlay source, FADEOUT_DEFAULT_TIME except for CarPlay
     * source
     */
    static int getFadeoutTimeByAudioSourceId(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN:
                return SourceChangeRequest.FADEOUT_MINIMUM_TIME;
            default:
                return SourceChangeRequest.FADEOUT_DEFAULT_TIME;
        }
    }

    /**
     * M-CPU Output Audio HAL
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx   "AudioSourceID" Sheet Column-O (M-CPU Output Audio HAL)
     *
     * @param audioSourceId audio source id
     * @return OUTPUT_NO_OUTPUT or OUTPUT_ENT, OUTPUT_ALTERNATE, OUTPUT_INFO1, OUTPUT_INFO2
     */
    static int getMcpuOutputForAudioSourceId(int audioSourceId) {
        int output;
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
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_STARTUP_SOUND:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC:
                output = OUTPUT_ENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
                output = OUTPUT_ALTERNATE;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                output = OUTPUT_INFO1;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
                output = OUTPUT_INFO2;
                break;
            default:
                output = OUTPUT_NO_OUTPUT;
                break;
        }
        return output;
    }


    /**
     * AudioSourceId Detail info
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx   "AudioSourceID" Sheet Column-E...G (Detail)
     *
     * @param audioSourceId Audio Source Id
     * @return true if audioSourceId is for 3rd Party App
     */
    static boolean is3rdPartySourceId(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
                return true;
            default:
                return false;
        }
    }

    /**
     * Is needed for Reverse mute sequence
     * @param audioSourceId
     * @return Vr type, is not vr return {@link AudioSourceIdUtil#NOT_VR}
     */
    static int getVrSourceType(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
                return SIRI_VR;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                return OTHER_VR;
            default:
                return NOT_VR;
        }
    }

    /**
     * HU Output (CAN_AMP_Output)
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-R (HU Output (CAN_AMP_Output))
     *
     * @param audioSourceId audio source id
     * @return CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT or CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT,
     * CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1, CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2
     */
    static int getCANAMPOutputForAudioSourceId(int audioSourceId) {
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                return InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1;

            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
                return InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2;
            default:
                return InfoControl.CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT;
        }
    }

    /**
     * Get Volume Group
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-Q (Volume Group)
     *
     * @return VOLUME_GROUP_NAVIGATION, VOLUME_GROUP_TEL, VOLUME_GROUP_VR, VOLUME_GROUP_RINGTONE,
     * VOLUME_GROUP_ENTERTAINMENT
     */
    static int getVolumeGroupByAudioSourceId(int audioSourceId) {
        int volumeGroup;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
                volumeGroup = InfoControl.VOLUME_GROUP_NAVIGATION;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                volumeGroup = InfoControl.VOLUME_GROUP_TEL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                volumeGroup = InfoControl.VOLUME_GROUP_VR;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
                volumeGroup = InfoControl.VOLUME_GROUP_RINGTONE;
                break;
            default:
                volumeGroup = InfoControl.VOLUME_GROUP_ENTERTAINMENT;
                break;
        }
        return volumeGroup;
    }

    /**
     * AudioSourceId Loss info depending on Gain
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx   "AudioSourceID" Column-K (Detail)
     *
     * @param audioSourceId Audio Source Id
     * @return one of {@link AudioManager#AUDIOFOCUS_GAIN},
     * {@link AudioManager#AUDIOFOCUS_GAIN_TRANSIENT},
     * {@link AudioManager#AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK},
     */
    static int getAudioFocusLossForAudioSourceId(int audioSourceId) {
        int audioFocusLoss;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
                audioFocusLoss = AudioManager.AUDIOFOCUS_LOSS;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
                audioFocusLoss = AudioManager.AUDIOFOCUS_LOSS_TRANSIENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
                audioFocusLoss = AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK;
                break;
            default:
                audioFocusLoss = AudioManager.AUDIOFOCUS_NONE;
                break;
        }
        return audioFocusLoss;
    }
}
