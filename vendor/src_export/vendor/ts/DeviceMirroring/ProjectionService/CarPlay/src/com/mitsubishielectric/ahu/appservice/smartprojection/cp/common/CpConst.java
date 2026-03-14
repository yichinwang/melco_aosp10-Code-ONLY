/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CpConst.java
/// @brief    CpConst.
/// @details  CpConst.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.common;

/**
 * Const module of CarPlay.
 */

public class CpConst {

    public static final int MAC_ADDR_LEN = 6;

    public static final int ABORT_ERROR_CODE = -2;

    public static final int TRANSFER_TYPE_NONE = 0;
    public static final int TRANSFER_TYPE_TAKE = 1;
    public static final int TRANSFER_TYPE_BORROW_USER = 2;
    public static final int TRANSFER_TYPE_BORROW_NEVER = 3;
    public static final int TRANSFER_TYPE_NICE_TO_HAVE = 4;

    // Resource change entity.
    public static final int MSG_RESOURCE_SIZE = 4;
    public static final int MSG_SCREEN_ENTITY_FOOT = 0;
    public static final int MSG_PERSCREEN_ENTITY_FOOT = 2;
    public static final int MSG_AUDIO_ENTITY_FOOT = 1;
    public static final int MSG_PERAUDIO_ENTITY_FOOT = 3;

    public enum CarPlayDeviceStatus {

        /**
         * Connect Status is invalid.
         */
        CARPLAY_DEVICE_INVALID,

        /**
         * CarPlay device is connected.
         */
        CARPLAY_DEVICE_CONNECTED,

        /**
         * Device disconnected.
         */
        CARPLAY_DEVICE_DISCONNECTED,

        /**
         * Device activated. Network up and running.
         */
        CARPLAY_DEVICE_ACTIVATED,

        /**
         * Device activation failed.
         */
        CARPLAY_DEVICE_ACTIVATE_FAILED,

        /**
         * Device role switch failed.
         */
        CARPLAY_DEVICE_ROLESWITCH_FAILED;

        /**
         * Print value.
         */
        public String toString(CarPlayDeviceStatus xx) {
            return ((xx == CARPLAY_DEVICE_CONNECTED) ? "Connected" :
                    (xx == CARPLAY_DEVICE_DISCONNECTED) ? "Disconnected" :
                    (xx == CARPLAY_DEVICE_ACTIVATED) ? "Activated" :
                    (xx == CARPLAY_DEVICE_ACTIVATE_FAILED) ? "ActivatedFailed" :
                    (xx == CARPLAY_DEVICE_ROLESWITCH_FAILED) ? "RoleSwitchFailed" :
                    "Invalid");
        }
    }

    public enum CarPlayStartActivity {
        /**
         * default .
         */
        CARPLAY_DEFAULT_STARTACTIVITY,
        /**
         * touch icon.
         */
        CARPLAY_TOUCHICON_STARTACTIVITY,
        /**
         * touch icon + resume.
         */
        CARPLAY_RESUME_STARTACTIVITY;

        /**
         * Print value.
         */
        public static String toString(CarPlayStartActivity xx) {
            return ((xx == CARPLAY_DEFAULT_STARTACTIVITY) ? "default" :
                    (xx == CARPLAY_TOUCHICON_STARTACTIVITY) ? "touchicon" :
                            (xx == CARPLAY_RESUME_STARTACTIVITY) ? "resume" :
                                    "Invalid");
        }

    }

    public enum CarPlayTriState {

        /**
         * Controller entity none.
         */
        CARPLAY_TRISTATE_INVALID,

        /**
         * Accessory entity.
         */
        CARPLAY_TRISTATE_FALSE,

        /**
         * Controller entity is the Apple device.
         */
        CARPLAY_TRISTATE_TRUE;

        /**
         * Print value.
         */
        public String toString(CarPlayTriState xx) {
            return ((xx == CARPLAY_TRISTATE_INVALID) ? "Invalid" :
                    (xx == CARPLAY_TRISTATE_FALSE) ? "False" :
                    (xx == CARPLAY_TRISTATE_TRUE) ? "True" :
                    "Invalid");
        }
    }

    public enum CarPlayEntity {

        /**
         * Controller entity none.
         */
        CARPLAY_ENTITY_NONE,

        /**
         * Controller entity is the Apple device.
         */
        CARPLAY_ENTITY_CONTROLLER,

        /**
         * Accessory entity.
         */
        CARPLAY_ENTITY_ACCESSORY,

        /**
         * Intermediate entity waiting for available ack
         * from accessory to transition contoller entity.
         */
        CARPLAY_ENTITY_WAITING_AVAILABLE;

        /**
         * Print value.
         */
        public static String toString(CarPlayEntity xx) {
            return ((xx == CARPLAY_ENTITY_NONE) ? "None" :
                    (xx == CARPLAY_ENTITY_CONTROLLER) ? "Controller" :
                    (xx == CARPLAY_ENTITY_ACCESSORY) ? "Accessory" :
                    (xx == CARPLAY_ENTITY_WAITING_AVAILABLE) ? "WaitingAvailable" :
                    "Invalid");
        }
    }

    public enum CarPlayResource {

        /**
         * None.
         */
        CARPLAY_RESOURCE_NONE,

        /**
         * Screen resource. The main display for the system.
         */
        CARPLAY_RESOURCE_SCREEN,

        /**
         * Main audio resource. This audio stream is used for input,
         * output or full-duplex audio, used by telephony and media.
         */
        CARPLAY_RESOURCE_AUDIO;

        /**
         * Print value.
         */
        public String toString(CarPlayResource xx) {
            return ((xx == CARPLAY_RESOURCE_SCREEN) ? "Screen" :
                    (xx == CARPLAY_RESOURCE_AUDIO) ? "Audio" :
                    "Invalid");
        }
    }

    public enum CarPlayResourceStatus {

        /**
         * Resource is being used as of now but may become available later.
         */
        CARPLAY_RESOURCE_STATUS_BUSY,

        /**
         * Resource can be used now.
         */
        CARPLAY_RESOURCE_STATUS_AVAILABLE;

        /**
         * Print value.
         */
        public String toString(CarPlayResourceStatus xx) {
            return ((xx == CARPLAY_RESOURCE_STATUS_BUSY) ? "Busy" :
                    (xx == CARPLAY_RESOURCE_STATUS_AVAILABLE) ? "Available" :
                    "Invalid");
        }
    }

    public enum CarPlayConstraint {

        /**
         * Invalid constraint.
         */
        CARPLAY_CONSTRAINT_INVALID,

        /**
         * The other entity may take/borrow the resource at any time.
         */
        CARPLAY_CONSTRAINT_ANYTIME,

        /**
         * Resource may be taken or borrowed if user requests.
         */
        CARPLAY_CONSTRAINT_USER,

        /**
         * The other entity may not take or borrow this resource under any circumstances.
         */
        CARPLAY_CONSTRAINT_NEVER;

        /**
         * Print value.
         */
        public static String toString(CarPlayConstraint xx) {
            return ((xx == CARPLAY_CONSTRAINT_INVALID) ? "Invalid" :
                    (xx == CARPLAY_CONSTRAINT_ANYTIME) ? "Anytime" :
                    (xx == CARPLAY_CONSTRAINT_USER) ? "User" :
                    (xx == CARPLAY_CONSTRAINT_NEVER) ? "Never" :
                    "Invalid");
        }
    }

    public enum CarPlayPriority {

        /**
         * Invalid priority.
         */
        CARPLAY_PRIORITY_INVALID,

        /**
         * Transfer succeeds only if constraint is CARPLAY_CONSTRAINT_ANYTIME.
         */
        CARPLAY_PRIORITY_NICETOHAVE,

        /**
         * Transfer succeeds only if constraint is CARPLAY_CONSTRAINT_ANYTIME
         * or CARPLAY_CONSTRAINT_USER.
         */
        CARPLAY_PRIORITY_USER;

        /**
         * Print value.
         */
        public String toString(CarPlayPriority xx) {
            return ((xx == CARPLAY_PRIORITY_INVALID) ? "Invalid" :
                    (xx == CARPLAY_PRIORITY_NICETOHAVE) ? "NiceToHave" :
                    (xx == CARPLAY_PRIORITY_USER) ? "User" :
                    "Invalid");
        }
    }

    public enum CarPlayTransfer {

        /**
         * Transfer succeeds only if constraint is CARPLAY_CONSTRAINT_ANYTIME
         * or CARPLAY_CONSTRAINT_USER.
         */
        CARPLAY_TRANSFER_NONE,

        /**
         * Ownership of the resource is permanently transferred to the other entity.
         */
        CARPLAY_TRANSFER_TAKE,

        /**
         * Indicates that a resource is no longer needed.
         */
        CARPLAY_TRANSFER_UNTAKE,

        /**
         * Ownership is temporarily transferred.
         */
        CARPLAY_TRANSFER_BORROW,

        /**
         * Release ownership of a resource that was acquired temporarily.
         */
        CARPLAY_TRANSFER_UNBORROW;

        /**
         * Print value.
         */
        public static String toString(CarPlayTransfer xx) {
            return ((xx == CARPLAY_TRANSFER_NONE) ? "None" :
                    (xx == CARPLAY_TRANSFER_TAKE) ? "Take" :
                    (xx == CARPLAY_TRANSFER_UNTAKE) ? "Untake" :
                    (xx == CARPLAY_TRANSFER_BORROW) ? "Borrow" :
                    (xx == CARPLAY_TRANSFER_UNBORROW) ? "Unborrow" :
                    "Invalid");
        }
        /*
        private CarPlayTransfer(int index) {
            this.cpValue = index;
        }

        public int cpValue = 0;*/
    }

    public enum CarPlayAppState {

        /**
         * Application state none.
         */
        CARPLAY_APPSTATE_NONE,

        /**
         * An entity is engaged in a phone call.
         */
        CARPLAY_APPSTATE_SPEECH,

        /**
         * An entity is engaged in a phone call.
         */
        CARPLAY_APPSTATE_PHONECALL,

        /**
         * An entity is performing turn-by-turn navigation.
         */
        CARPLAY_APPSTATE_TURNBYTURN;

        /**
         * Print value.
         */
        public String toString(CarPlayAppState xx) {
            return ((xx == CARPLAY_APPSTATE_NONE) ? "None" :
                    (xx == CARPLAY_APPSTATE_SPEECH) ? "Speech" :
                    (xx == CARPLAY_APPSTATE_PHONECALL) ? "PhoneCall" :
                    (xx == CARPLAY_APPSTATE_TURNBYTURN) ? "TurnByTurn" :
                   "Invalid");
        }
    }

    public enum CarPlaySpeechMode {

        /**
         * Invalid speech.
         */
        CARPLAY_SPEECH_INVALID,

        /**
         * No speech related states are active.
         */
        CARPLAY_SPEECH_NONE,

        /**
         * An entity is speaking to the user.
         */
        CARPLAY_SPEECH_SPEAKING,

        /**
         * An entity is recording audio to recognize speech from the user.
         */
        CARPLAY_SPEECH_RECOGNIZING;

        /**
         * Print value.
         */
        public String toString(CarPlaySpeechMode xx) {
            return ((xx == CARPLAY_SPEECH_INVALID) ? "Invalid" :
                    (xx == CARPLAY_SPEECH_NONE) ? "None" :
                    (xx == CARPLAY_SPEECH_SPEAKING) ? "Speaking" :
                    (xx == CARPLAY_SPEECH_RECOGNIZING) ? "Recognizing" :
                    "Invalid");
        }
    }

    public enum CarPlayPlayKey {

        /**
         * Invalid speech.
         */
        CARPLAY_KEY_HOME,

        /**
         * No speech related states are active.
         */
        CARPLAY_KEY_PLAY,

        /**
         * An entity is speaking to the user.
         */
        CARPLAY_KEY_PAUSE,

        /**
         * An entity is recording audio to recognize speech from the user.
         */
        CARPLAY_KEY_PLAYPAUSE,

        /**
         * An entity is recording audio to recognize speech from the user.
         */
        CARPLAY_KEY_NEXTTRACK,


        /**
         * An entity is recording audio to recognize speech from the user.
         */
        CARPLAY_KEY_PREVTRACK;

        /**
         * Print value.
         */
        public String toString(CarPlayPlayKey xx) {
            return ((xx == CARPLAY_KEY_HOME) ? "Home" :
                    (xx == CARPLAY_KEY_PLAY) ? "Play" :
                    (xx == CARPLAY_KEY_PAUSE) ? "Pause" :
                    (xx == CARPLAY_KEY_PLAYPAUSE) ? "PlayPause" :
                    (xx == CARPLAY_KEY_NEXTTRACK) ? "NextTrack" :
                    (xx == CARPLAY_KEY_PREVTRACK) ? "PrevTrack" :
                    "Invalid");
        }
    }

    /**
     * Power status.
     */
    public enum AppStatus {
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
     * Resource status.
     */
    public enum ResourceStatus {
        /**
         * Resource in borrow never.
         */
        RESOURCE_IN_BORROW_NEVER,
        /**
         * Resource in borrow user.
         */
        RESOURCE_IN_BORROW_USER,
        /**
         * Resource in take.
         */
        RESOURCE_IN_TAKE,
        /**
         * Resource in nice to have.
         */
        RESOURCE_IN_NICE_TO_HAVE,
    }

    /**
     * Resource status.
     */
    public enum BorrowType {
        /**
         * Borrow type none.
         */
        BORROW_TYPE_NONE,
        /**
         * Borrow type backcamera.
         */
        BORROW_TYPE_BACKCAMERA,
        /**
         * Borrow type display off.
         */
        BORROW_TYPE_DISPLAY_OFF,
        /**
         * Borrow type standby.
         */
        BORROW_TYPE_STANDBY,
        /**
         * Borrow type phone.
         */
        BORROW_TYPE_PHONE,
        /**
         * Borrow type native vr.
         */
        BORROW_TYPE_NATIVE_VR,
        /**
         * Borrow type UI Notification.
         */
        BORROW_TYPE_UI_NOTIFICATION,
        /**
         * Borrow type audio off.
         */
        BORROW_TYPE_AUDIO_OFF,
        /**
         * Borrow type 3rd app.
         */
        BORROW_TYPE_3RD_APP,
    }

    /**
     * Appearance Mode.
     */
    public enum CarPlayAppearanceMode {
        /**
         * Light.
         */
        APPEARANCEMODE_LIGHT,
        /**
         * Dark.
         */
        APPEARANCEMODE_DARK,
    }

    /**
     * Appearance Mode.
     */
    public enum CarPlayAppearanceSetting {
        /**
         * Automatic.
         */
        APPEARANCESETTING_AUTOMATIC,
        /**
         * UserChoice.
         */
        APPEARANCESETTING_USERCHOICE,
        /**
         * Always.
         */
        APPEARANCESETTING_ALWAYS,
    }
}