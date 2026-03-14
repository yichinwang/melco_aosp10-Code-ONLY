/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    ResourceConst.java
/// @brief   ResourceConst.
/// @details The const of audio and screen status.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource;

public class ResourceConst {

    /**
     * Audio id for native media none.
     * @hide
     */
    public static final int NONE = -1;
    /**
     * Audio id for native media USB1.
     * @hide
     */
    public static final int USB1 = 0;
    /**
     * Audio id for native media USB1.
     * @hide
     */
    public static final int USB2 = 1;
    /**
     * Audio id for native media BTA.
     * @hide
     */
    public static final int BTA = 2;
    /**
     * Audio id for native media AUX.
     * @hide
     */
    public static final int AUX = 3;
    /**
     * Audio id for native media iPod.
     * @hide
     */
    public static final int IPOD = 5;
    /**
     * Audio id for native media iPod_2.
     * @hide
     */
    public static final int IPOD2 = 6;
    /**
     * Audio id for native media MTP.
     * @hide
     */
    public static final int MTP = 8;
    /**
     * Audio id for native media MTP2.
     * @hide
     */
    public static final int MTP2 = 9;
    /**
     * Audio id for native media AM.
     * @hide
     */
    public static final int RADIO_AM = 11;
    /**
     * Audio id for native media FM.
     * @hide
     */
    public static final int RADIO_FM = 13;
    /**
     * Audio id for native media SXM.
     * @hide
     */
    public static final int SXM = 16;

    /**
     * Audio id for native media Alexa_Music.
     * @hide
     */
    public static final int ALEXA_MUSIC = 59;

    /**
     * Audio focus Request.
     */
    public enum AudioFocusRequest {
        /**
         * Init default request audio focus.
         */
        AUDIOFOCUS_DEFAULT,
        /**
         * Media request audio focus.
         */
        AUDIOFOCUS_MEDIA_GAIN,
        /**
         * VR request audio focus.
         */
        AUDIOFOCUS_VR_GAIN,
        /**
         * Navi request audio focus.
         */
        AUDIOFOCUS_NAVI_GAIN,
        /**
         * Release media audio focus.
         */
        AUDIOFOCUS_MEDIA_RELEASE,
        /**
         * Release navi audio focus.
         */
        AUDIOFOCUS_NAVI_RELEASE,
        /**
         * Release VR audio focus.
         */
        AUDIOFOCUS_VR_RELEASE,
        //focus for CarLife start---->
        /**
         * Media request audio focus.
         */
        AUDIOFOCUS_CARLIFE_MEDIA_GAIN,
        /**
         * VR request audio focus.
         */
        AUDIOFOCUS_CARLIFE_VR_GAIN,
        /**
         * Navi request audio focus.
         */
        AUDIOFOCUS_CARLIFE_NAVI_GAIN,
        /**
         * Release media audio focus.
         */
        AUDIOFOCUS_CARLIFE_MEDIA_RELEASE,
        /**
         * Release VR audio focus.
         */
        AUDIOFOCUS_CARLIFE_VR_RELEASE,
        /**
         * Release navi audio focus.
         */
        AUDIOFOCUS_CARLIFE_NAVI_RELEASE,
        //focus for CarLife end------>
        /**
         * audio focus carplay media.
         */
        AUDIOFOCUS_CARPLAY_MEDIA,
        /**
         * audio focus carplay media.
         */
        AUDIOFOCUS_CARPLAY_MEDIA_RELEASE,
        /**
         * audio focus carplay default.
         */
        AUDIOFOCUS_CARPLAY_DEFAULT,
        /**
         * audio focus carplay telephony 16k.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY,
        /**
         * audio focus carplay telephony 16k release.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY_RELEASE,
        /**
         * audio focus carplay telephony_8K.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY_NB,
        /**
         * audio focus carplay telephony_8K release.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY_NB_RELEASE,
        /**
         * audio focus carplay telephony_32K.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY_SWB,
        /**
         * audio focus carplay telephony_32K release.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE,
        /**
         * audio focus carplay telephony_64K.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY_FB,
        /**
         * audio focus carplay telephony_64K release.
         */
        AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE,
        /**
         * audio focus carplay pacetime.
         */
        AUDIOFOCUS_CARPLAY_FACETIME,
        /**
         * audio focus carplay pacetime.
         */
        AUDIOFOCUS_CARPLAY_FACETIME_RELEASE,
        /**
         * audio focus carplay speach recognition.
         */
        AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION,
        /**
         * audio focus carplay speach recognition release.
         */
        AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION_RELEASE,
        /**
         * audio focus carplay alert.
         */
        AUDIOFOCUS_CARPLAY_ALERT,
        /**
         * audio focus carplay alert release.
         */
        AUDIOFOCUS_CARPLAY_ALERT_RELEASE,
        /**
         * audio focus carplay alternate no duck.
         */
        AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK,
        /**
         * audio focus carplay alternate no duck release.
         */
        AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK_RELEASE,
        /**
         * audio focus carplay alternate duck.
         */
        AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK,
        /**
         * audio focus carplay alternate duck release.
         */
        AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK_RELEASE,
    }

    /**
     * Audio focus Notify.
     */
    public enum AudioFocusNotify {
        /**
         * Media get audio focus.
         */
        AUDIOFOCUS_GAIN,
        /**
         * VR get audio focus.
         */
        AUDIOFOCUS_VR_GAIN,
        /**
         * Navi get audio focus.
         */
        AUDIOFOCUS_NAVI_GAIN,
        /**
         * lost audio focus by Media .
         */
        AUDIOFOCUS_LOSS,
        /**
         * lost audio focus by VR.
         */
        AUDIOFOCUS_LOSS_TRANSIENT,
        /**
         * lost audio focus Navi.
         */
        AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK,
        /**
         * phone interrupt start.
         */
        AUDIOFOCUS_PHONE_INTERRUPT_START,
        /**
         * phone interrupt end.
         */
        AUDIOFOCUS_PHONE_INTERRUPT_END,
        /**
         * lost audio focus by information .
         */
        AUDIOFOCUS_INFORMATION_LOSS,
    }

    /**
     * Result of request audio focus.
     */
    public enum AudioFocusReqResult {
        /**
         * A failed focus change request.
         */
        AUDIOFOCUS_REQUEST_FAILED,
        /**
         * A successful focus change request.
         */
        AUDIOFOCUS_REQUEST_GRANTED,
        /**
         * A focus change request whose granting is delayed: the request was successful, but the
         * requester will only be granted audio focus once the condition that prevented immediate
         * granting has ended.
         * See {@link #requestAudioFocus(AudioFocusRequest)} and
         * {@link AudioFocusRequest.Builder#setAcceptsDelayedFocusGain(boolean)}
         */
        AUDIOFOCUS_REQUEST_DELAYED,
    }

    /**
     * Audio ID.
     */
    public enum AudioId {
        /**
         * Native Media.
         */
        NATIVE_MEDIA,
        /**
         * Native interrupt.
         */
        NATIVE_INTERRUPT,
        /**
         * Native high priority.
         */
        NATIVE_HIGHPRIORITY,
        /**
         * Projection AAP Media.
         */
        PROJECTION_AAP_MEDIA,
        /**
         * Projection AAP VR.
         */
        PROJECTION_AAP_VR,
        /**
         * Projection AAP 48k VR.
         */
        PROJECTION_AAP_VR_48k,
        /**
         * Projection AAP Navi.
         */
        PROJECTION_AAP_NAVI,
        //ad for CarLife---->start
        /**
         * Projection CARLIFE Media.
         */
        PROJECTION_CARLIFE_MEDIA,

        /**
         * borrow user start 8
         * ROJECTION 3RD_ENT_TRANSIENT.
         */
        PROJECTION_3RD_ENT_TRANSIENT,
        /**
         * 9
         * ROJECTION 3RD_NAVI_GAIN.
         */
        PROJECTION_3RD_NAVI_GAIN,
        /**
         * 10
         * ROJECTION 3RD_NAVI_TRANSIENT.
         */
        PROJECTION_3RD_NAVI_TRANSIENT,
        /**
         * 11
         * ROJECTION 3RD_TEL_GAIN.
         */
        PROJECTION_3RD_TEL_GAIN,
        /**
         * 12
         * ROJECTION 3RD_TEL_TRANSIENT.
         */
        PROJECTION_3RD_TEL_TRANSIENT,
        /**
         * ROJECTION 3RD_TEL_MAYDUCK.
         */
        PROJECTION_3RD_TEL_MAYDUCK,
        /**
         * ROJECTION ALEXA_VR.
         */
        PROJECTION_ALEXA_VR,
        /**
         * ROJECTION INCOMING_RINGTONE.
         */
        PROJECTION_ALEXA_INCOMING_RINGTONE,
        /**
         * ROJECTION ALEXA_CALL.
         */
        PROJECTION_ALEXA_CALL,
        /**
         * borrow user end
         * ROJECTION OUTGOING_TONE.
         */
        PROJECTION_ALEXA_OUTGOING_TONE,
        /**
         * Projection CARLIFE VR.
         */
        PROJECTION_CARLIFE_VR,
        /**
         * Projection CARLIFE Navi.
         */
        PROJECTION_CARLIFE_NAVI,
        //ad for CarLife---->end
        /**
         * Projection carplay media.
         */
        PROJECTION_CARPLAY_MEDIA,
        /**
         * Projection carplay default.
         */
        PROJECTION_CARPLAY_DEFAULT,
        /**
         * Projection carplay telephony.
         */
        PROJECTION_CARPLAY_TELEPHONY,
        /**
         * Projection carplay telephony_8K.
         */
        PROJECTION_CARPLAY_TELEPHONY_NB,
        /**
         * Projection carplay pacetime.
         */
        PROJECTION_CARPLAY_FACETIME,
        /**
         * Projection carplay speach recognition.
         */
        PROJECTION_CARPLAY_SPEECHRECOGNITION,
        /**
         * Projection carplay alert.
         */
        PROJECTION_CARPLAY_ALERT,
        /**
         * carplay carplay alternate.
         */
        PROJECTION_CARPLAY_ALTERNATE_NODUCK,
        /**
         * carplay carplay alternate.
         */
        PROJECTION_CARPLAY_ALTERNATE_DUCK,
        /**
         * No application.
         */
        NO_APP,
        /**
         * carplay interrupt native Information.
         */
        NATIVE_INFO_AUDIO,
        /**
         * TOMTOM vr.
         */
        NATIVE_TOMTOM_VR,
        /**
         * ALEXA vr.
         */
        NATIVE_ALEXA_VR,
        /**
         * power state.
         */
        NATIVE_POWER_CHANGE,
        /**
         * TOMTOM navi.
         */
        NATIVE_TOMTOM_NAVI,
        /**
         * Telephone network 32k.
         */
        PROJECTION_CARPLAY_TELEPHONY_SWB,
        /**
         * Telephone network 48k.
         */
        PROJECTION_CARPLAY_TELEPHONY_FB,
    }

    /**
     * Screen ID.
     */
    public enum ScreenId {
        /**
         * Native Media.
         */
        NATIVE_MEDIA,
        /**
         * Projection Media.
         */
        PROJECTION_MEDIA,
        /**
         * USB Music.
         */
        USB_MUSIC,
        /**
         * BT Music.
         */
        BT_MUSIC,
        /**
         * IPOD Music.
         */
        IPOD_MUSIC,
        /**
         * FM.
         */
        RADIO_FM,
        /**
         * AM.
         */
        RADIO_AM,
        /**
         * Native Phone call.
         */
        NATIVE_PHONE_CALL,
        /**
         * Projection Phone call.
         */
        PROJECTION_PHONE_CALL,
        /**
         * Native Navi.
         */
        NATIVE_NAVI,
        /**
         * Projection Navi.
         */
        PROJECTION_NAVI,
        /**
         * Native VR.
         */
        NATIVE_VR,
        /**
         * Projection VR.
         */
        PROJECTION_VR,
        /**
         * Rear camera.
         */
        REAR_CAMERA,
        /**
         * No application.
         */
        NO_APP,
    }

    /**
     * Screen priority ID.
     */
    public enum ScreenPriorityId {
        /**
         * Priority level default.
         */
        PRIORITY_LEVEL_DEFAULT,
        /**
         * Priority level 1.
         */
        PRIORITY_LEVEL_ONE,
        /**
         * Priority level 2.
         */
        PRIORITY_LEVEL_TWO,
        /**
         * Priority level 3.
         */
        PRIORITY_LEVEL_THREE,
        /**
         * Priority level 4.
         */
        PRIORITY_LEVEL_FOUR,
        /**
         * Priority level 5.
         */
        PRIORITY_LEVEL_FIVE,
        /**
         * Priority level 6.
         */
        PRIORITY_LEVEL_SIX,
        /**
         * Priority level 7.
         */
        PRIORITY_LEVEL_SEVEN,
        /**
         * Priority level 8.
         */
        PRIORITY_LEVEL_EIGHT,
        /**
         * Priority level 9.
         */
        PRIORITY_LEVEL_NINE,
        /**
         * Priority level 10.
         */
        PRIORITY_LEVEL_TEN,
        /**
         * Priority level 11.
         */
        PRIORITY_LEVEL_ELEVEN,
        /**
         * Priority level 12.
         */
        PRIORITY_LEVEL_TWELEV,
        /**
         * Priority level 13.
         */
        PRIORITY_LEVEL_THIRTEEN,
        /**
         * Priority level customize.
         */
        PRIORITY_LEVEL_CUSTOMIZE,
        /**
         * Priority level max.
         */
        PRIORITY_LEVEL_MAX,
    }

    /**
     * Video focus Request.
     */
    public enum VideoFocusRequest {
        /**
         * Request showing projection video.
         */
        VIDEOFOCUS_REQUEST_PROJECTED,
        /**
         * Request hiding native video.
         */
        VIDEOFOCUS_REQUEST_NATIVE,
        /**
         * Request to show AA in 480P.
         */
        VIDEOFOCUS_REQUEST_AA_480P,
        /**
         * Request to show AA in 720P.
         */
        VIDEOFOCUS_REQUEST_AA_720P,
        /**
         * Request hiding native video for cp.
         */
        VIDEOFOCUS_REQUEST_NATIVE_FOR_CP,
        /**
         * On HU received video data from phone.
         */
        VIDEOFOCUS_REQUEST_VIDEO_DATA,
        /**
         * Request to show AA in 1080P.
         */
        VIDEOFOCUS_REQUEST_AA_1080P,
    }

    /**
     * Result of request video focus.
     */
    public enum VideoFocusReqResult {
        /**
         * A failed focus change request.
         */
        VIDEOFOCUS_REQUEST_FAILED,
        /**
         * A successful focus change request.
         */
        VIDEOFOCUS_REQUEST_GRANTED,
    }

    /**
     * Result of request video focus.
     */
    public enum DuckReqResult {
        /**
         * A failed focus change request.
         */
        DUCK_REQUEST_FAILED,
        /**
         * A successful focus change request.
         */
        DUCK_REQUEST_GRANTED,
    }

    /**
     * Mic focus Request.
     */
    public enum MicFocusRequest {
        /**
         * request androidauto defualt .
         */
        MICFOCUS_REQUEST_DEFAULT,
        /**
         * request androidauto vr .
         */
        MICFOCUS_REQUEST_ANDROIDAUTO_VR,
        /**
         * request carplay vr.
         */
        MICFOCUS_REQUEST_CARPLAY_SPEECHRECOGNITION,
        /**
         * request carplay phone network 8k.
         */
        MICFOCUS_REQUEST_CARPLAY_TELEPHONY_NB,
        /**
         * request carplay phone.
         */
        MICFOCUS_REQUEST_CARPLAY_TELEPHONY,
        /**
         * request carplay facetime.
         */
        MICFOCUS_REQUEST_CARPLAY_FACETIME,
        /**
         * request carplay phone network 32k.
         */
        MICFOCUS_REQUEST_CARPLAY_TELEPHONY_SWB,
        /**
         * request carplay phone network 64k.
         */
        MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB,
        /**
         * Release mic focus androidauto vr.
         */
        MICFOCUS_RELEASE_ANDROIDAUTO_VR,
        /**
         * Release mic focus carplay vr.
         */
        MICFOCUS_RELEASE_CARPLAY_SPEECHRECOGNITION,
        /**
         * Release mic focus carplay phone network 8k.
         */
        MICFOCUS_RELEASE_CARPLAY_TELEPHONY_NB,
        /**
         * Release mic focus carplay call.
         */
        MICFOCUS_RELEASE_CARPLAY_TELEPHONY,
        /**
         * Release mic focus carplay facetime.
         */
        MICFOCUS_RELEASE_CARPLAY_FACETIME,
        /**
         * Release carplay phone network 32k.
         */
        MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB,
        /**
         * Release carplay phone network 64k.
         */
        MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB,
        /**
         * request CarLife vr .
         */
        MICFOCUS_REQUEST_CARLIFE_VR,
        /**
         * release CarLife vr .
         */
        MICFOCUS_RELEASE_CARLIFE_VR,
    }

    /**
     * Result of request mic focus.
     */
    public enum MicFocusReqResult {
        /**
         * A failed focus change request.
         */
        MICFOCUS_REQUEST_FAILED,
        /**
         * A successful focus change request.
         */
        MICFOCUS_REQUEST_GRANTED,
        /**
         * A successful focus change request.
         */
        MICFOCUS_REQUEST_RELEASE_NOTIFICATION,
    }

    public enum MicChangeEvent {
        EVENT_NOT_GRANTED,
        EVENT_GRANTED,
        EVENT_RELEASE_NOTIFICATION,
        EVENT_ERROR,
    }

    /**
     * Last video mode.
     */
    public enum LastVideoMode {
        /**
         * Projection mode.
         */
        PROJECTION_MODE,
        /**
         * Native mode.
         */
        NATIVE_MODE,
    }

    /**
     * Application type of HU.
     */
    public enum AppType {
        /**
         * Native phone call.
         */
        NATIVE_PHONE,
        /**
         * Native siri.
         */
        NATIVE_SIRI,
        /**
         * Native NAVI.
         */
        NATIVE_NAVI,
        /**
         * Native BTA.
         */
        NATIVE_BTA,
        /**
         * Rear camera.
         */
        REAR_CAMERA,
        /**
         * Native Ipod.
         */
        NATIVE_IPOD,
    }

    /**
     * Application state of HU.
     */
    public enum AppState {
        /**
         * HU app is on.
         */
        APP_ON,
        /**
         * HU app is off.
         */
        APP_OFF,
    }

    /**
     * Native Vr status.
     */
    public enum NativeVrStatus {
        /**
         * Native Vr screen is on.
         */
        STATUS_ON,
        /**
         * Native Vr screen is off.
         */
        STATUS_OFF,
    }

    /**
     * Screen status.
     */
    public enum ScreenStatus {
        /**
         * Screen is on.
         */
        STATUS_ON,
        /**
         * Screen is off.
         */
        STATUS_OFF,
    }

    /**
     * Power status.
     */
    public enum PowerStatus {
        /**
         * Power is on.
         */
        STATUS_ON,
        /**
         * Power is off.
         */
        STATUS_OFF,
    }

    /**
     * Power status.
     */
    public enum PowerOffConfirmStatus {
        /**
         * Power is on.
         */
        STATUS_ON,
        /**
         * Power is off.
         */
        STATUS_OFF,
    }

    /**
     * PhoneStatus status for power off manager.
     */
    public enum PhoneStatus {
        /**
         * Power is on.
         */
        STATUS_ON,
        /**
         * Power is off.
         */
        STATUS_OFF,
    }

    /**
     * PhoneDisplayStatus display status for power off manager.
     */
    public enum PhoneDisplayStatus {
        /**
         * Power is on.
         */
        STATUS_ON,
        /**
         * Power is off.
         */
        STATUS_OFF,
    }

}
