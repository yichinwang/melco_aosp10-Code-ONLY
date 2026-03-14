/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CpStackConst.java
/// @brief    CpStackConst.
/// @details  CpStackConst.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-09-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts;

/**
 * Const module of CarPlay.
 */

public class CpStackConst {
    /**
     * Event id for engine screen start notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFIY_SCREEN_STARTED = 1;
    /**
     * Event id for engine screen stop notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFIY_SCREEN_STOPPED = 2;
    /**
     * Event id for engine main audio start notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFIY_AUDIO_MAIN_STARTED = 3;
    /**
     * Event id for engine alt audio start notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFIY_AUDIO_ALT_STARTED = 4;
    /**
     * Event id for engine main audio stop notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFIY_AUDIO_MAIN_STOPPED = 5;
    /**
     * Event id for engine alt audio stop notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFIY_AUDIO_ALT_STOPPED = 6;
    /**
     * Event id for engine session stop notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFIY_SESSION_CLOSED = 7;

    /**
     * Device status is connected.
     * @hide
     */
    public static final int STACK_DEVICE_STATUS_CONNECTED = 1;
    /**
     * Device status is disconnected.
     * @hide
     */
    public static final int STACK_DEVICE_STATUS_DISCONNECTED = 2;
    /**
     * Device status is activated.
     * @hide
     */
    public static final int STACK_DEVICE_STATUS_ACTIVATED = 3;
    /**
     * Device status is activate failed.
     * @hide
     */
    public static final int STACK_DEVICE_STATUS_ACTIVAT_FAILED = 4;

    /**
     * Event id for engine device status change notification.
     * @hide
     */
    public static final int STACK_EVENT_DEVICE_STATUS_CHANGED = 0;
    /**
     * Event id for engine set input mode notification.
     * @hide
     */
    public static final int STACK_EVENT_SET_INPUT_MODE = 1;
    /**
     * Event id for engine disable bluetooth notification.
     * @hide
     */
    public static final int STACK_EVENT_DISABLE_BLUETOOTH = 2;
    /**
     * Event id for engine resource request notification.
     * @hide
     */
    public static final int STACK_EVENT_RESOURCE_REQUESTED = 3;
    /**
     * Event id for engine resource change notification.
     * @hide
     */
    public static final int STACK_EVENT_RESOURCE_CHANGED = 4;
    /**
     * Event id for engine app state change notification.
     * @hide
     */
    public static final int STACK_EVENT_APP_STATE_CHANGED = 5;
    /**
     * Event id for engine native ui launch notification.
     * @hide
     */
    public static final int STACK_EVENT_NATIVE_UI_LAUNCH = 6;
    /**
     * Event id for engine duck audio notification.
     * @hide
     */
    public static final int STACK_EVENT_DUCK_AUDIO = 7;
    /**
     * Event id for engine unduck audio notification.
     * @hide
     */
    public static final int STACK_EVENT_UNDUCK_AUDIO = 8;
    /**
     * Event id for engine general notification.
     * @hide
     */
    public static final int STACK_EVENT_NOTIFICATION = 9;
    /**
     * Event id for check if session start successfully
     * but not received session start from iPhone continuous 3 times.
     * @hide
     */
    public static final int STACK_EVENT_CHECK_EXIT_PROCESS = 11;

    public static final int STACK_EVENT_RESOURCE_REQUESTED_VERSION2 = 12;

    /**
     * Cmd id for release resource.
     * @hide
     */
    public static final int STACK_CMD_RELEASE_RESOURCE = 1;
    /**
     * Cmd id for launch app.
     * @hide
     */
    public static final int STACK_CMD_APP_LAUNCH = 2;
    /**
     * Cmd id for control audio.
     * @hide
     */
    public static final int STACK_CMD_AUDIO_CONTROL = 3;
    /**
     * Cmd id for release resource.
     * @hide
     */
    public static final int STACK_CMD_ACQUIRE_RESOURCE = 4;
    /**
     * Cmd id for send show surface.
     * @hide
     */
    public static final int STACK_CMD_CARPLAY_SHOW = 5;
    /**
     * Cmd id for start carplay service.
     * @hide
     */
    public static final int STACK_CMD_START_SERVICE = 6;
    /**
     * Cmd id for start carplay hid play.
     * @hide
     */
    public static final int STACK_CMD_HID_PLAY = 7;
    /**
     * Cmd id for start invoke Stack available.
     * @hide
     */
    public static final int STACK_CMD_SEND_AVAILABLE = 8;
    /**
     *Cmd id for start invoke allgo available.
     * @hide
     */
    public static final int STACK_CMD_SEND_IGNORE_SCREEN_RESOURCE_REQ = 9;
    /**
     * Cmd id for start invoke audio focus req.
     * @hide
     */
    public static final int STACK_CMD_SEND_AUDIOFOCUS_REQ = 10;


    public static final int KEY_PLAY = 0;
    public static final int KEY_PAUSE = 1;
    public static final int KEY_NEXTTRACK = 2;
    public static final int KEY_PREVTRACK = 3;
    public static final int KEY_PLAYPAUSE = 4;
    public static final int KEY_ACHOME = 5;
    public static final int KEY_ACBACK = 6;
    public static final int KEY_ACNAVI = 7;

    /**
     * HardKey id for play.
     * @hide
     */
    public static final int STACK_HARDKEY_PLAY = 0;
    /**
     * HardKey id for pause.
     * @hide
     */
    public static final int STACK_HARDKEY_PAUSE = 1;
    /**
     * HardKey id for next track.
     * @hide
     */
    public static final int STACK_HARDKEY_NEXTTRACK = 2;
    /**
     * HardKey id for prev track.
     * @hide
     */
    public static final int STACK_HARDKEY_PERVTRACK = 3;
    /**
     * HardKey id for playpause.
     * @hide
     */
    public static final int STACK_HARDKEY_PLAYPAUSE = 4;
    /**
     * HardKey id for home.
     * @hide
     */
    public static final int STACK_HARDKEY_HOME = 5;
    /**
     * HardKey id for back.
     * @hide
     */
    public static final int STACK_HARDKEY_BACK = 6;
    /**
     * HardKey id for navi.
     * @hide
     */
    public static final int STACK_HARDKEY_NAVI = 7;

    // stack entity define.
    /**
     * Entity none.
     * @hide
     */
    public static final int STACK_ENTITY_NONE = 0;
    /**
     * Entity controller.
     * @hide
     */
    public static final int STACK_ENTITY_CONTROLLER = 1;
    /**
     * Entity accessory.
     * @hide
     */
    public static final int STACK_ENTITY_ACCESSORY = 2;
    /**
     * Entity waiting available.
     * @hide
     */
    public static final int STACK_ENTITY_WAITING_AVAILABLE = 3;


    // stack app state define.
    /**
     * App state none.
     * @hide
     */
    public static final int STACK_APPSTATE_NONE = 0;
    /**
     * App state speech.
     * @hide
     */
    public static final int STACK_APPSTATE_SPEECH = 1;
    /**
     * App state phonecall.
     * @hide
     */
    public static final int STACK_APPSTATE_PHONECALL = 2;
    /**
     * App state turnbyturn.
     * @hide
     */
    public static final int STACK_APPSTATE_TURNBYTURN = 3;

    // stack main audio type define.
    /**
     * Main audio type unknown.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_UNKNOWN = -1;
    /**
     * Main audio type none.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_NONE = 0;
    /**
     * Main audio type default.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_DEFAULT = 1;
    /**
     * Main audio type main.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_MEDIA = 2;
    /**
     * Main audio type phone.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_PHONE = 3;
    /**
     * Main audio type siri.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_SPEECHRECOG = 4;
    /**
     * Main audio type alert.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_ALERT = 5;
    /**
     * Main audio type siri speaking.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_SIRI_SPEAKING = 6;
    /**
     * Main audio type siri recognizing.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_SIRI_RECOGNIZING = 7;
    /**
     * Main audio type duck.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_DUCK = 8;
    /**
     * Main audio type unduck.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_UNDUCK = 9;

    /**
     * Main audio type unduck.
     * @hide
     */
    public static final int STACK_AUDIO_MAIN_FACETIME = 10;

    /**
     * Speech mode none.
     * @hide
     */
    public static final int STACK_SPEECH_NONE = -1;

    /**
     * Speech mode none.
     * @hide
     */
    public static final int STACK_SPEECH_INVALID = 0;
    /**
     * Speech mode speaking.
     * @hide
     */
    public static final int STACK_SPEECH_SPEAKING = 1;
    /**
     * Speech mode recognizing.
     * @hide
     */
    public static final int STACK_SPEECH_RECOGNIZING = 2;



    /**
     * App type : home.
     * @hide
     */
    public static final int STACK_APP_HOME = 1;
    /**
     * App type : music.
     * @hide
     */
    public static final int STACK_APP_MUSIC = 2;
    /**
     * App type : now playing.
     * @hide
     */
    public static final int STACK_APP_NOWPLAING = 3;
    /**
     * App type : phone.
     * @hide
     */
    public static final int STACK_APP_PHONE = 4;
    /**
     * App type : default.
     * @hide
     */
    public static final int STACK_APP_DEFAULT = 5;

    /**
     * Notify type : screen started.
     * @hide
     */
    public static final int NOTIFY_SCREEN_STARTED = 1;
    /**
     * Notify type : screen stopped.
     * @hide
     */
    public static final int NOTIFY_SCREEN_STOPPED = 2;
    /**
     * Notify type : main audio started.
     * @hide
     */
    public static final int NOTIFY_AUDIO_MAIN_STARTED = 3;
    /**
     * Notify type : alert audio started.
     * @hide
     */
    public static final int NOTIFY_AUDIO_ALT_STARTED = 4;
    /**
     * Notify type : main audio stopped.
     * @hide
     */
    public static final int NOTIFY_AUDIO_MAIN_STOPPED = 5;
    /**
     * Notify type : alert audio stopped.
     * @hide
     */
    public static final int NOTIFY_AUDIO_ALT_STOPPED = 6;


    public static final int AUDIO_MAIN_MEDIA = 4;

    public static final int RESOURCE_SCREEN = 1;
    public static final int RESOURCE_AUDIO = 2;

}

