package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

/**
 * Class for {@link com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers}
 * constants
 */
public final class Const {
    private Const() {}

    /** Common constants */
    public static final byte USER_OFF = 0;

    public static final byte USER_ON = 1;

    public static final int STATE_OFF = 0;
    public static final int STATE_ON = 1;

    public static final int INTERACTION_STATUS_DATA_SIZE = 22;

    public static final int INTERACTION_STATUS_DATA_MIN_SIZE = 21;
    public static final int INTERACTION_STATUS_DATA_MAX_SIZE = 22;

    /** AntitheftUserNotificationReceiver */
    public static final byte ANTITHEFT_STATE_OFF = 0;

    public static final byte ANTITHEFT_STATE_ON = 1;

    /** AbnormalNotificationReceiver */
    public static final boolean ABNORMAL_STATUS_OFF = false;

    public static final boolean ABNORMAL_STATUS_ON = true;

    public static final int UNDER_VOLTAGE1 = 1;
    public static final int UNDER_VOLTAGE2 = 2;
    public static final int OVER_VOLTAGE1 = 3;
    public static final int OVER_VOLTAGE2 = 4;
    public static final int HU_TEMPERATURE = 5;
    public static final int DISPLAY_TEMPERATURE1 = 6;
    public static final int DISPLAY_TEMPERATURE2 = 8;
    public static final int LOAD_SHED_MODE = 7;

    /** VcpuActivationTypeReceiver */
    public static final int VCPU_ACTIVATION_TYPE = 7;

    public static final int VCPU_ACTIVATION_TYPE_COMMAND_SIZE = 3;
    public static final int VCPU_ACTIVATION_TYPE_OFFICIAL_SW = 1;
    public static final int VCPU_ACTIVATION_TYPE_PBL = 2;

    /** AudioModeNotificationReceiver */
    public static final int AUDIO_OFF = 0;

    public static final int AUDIO_EX_ENT = 1;
    public static final int AUDIO_ON = 2;

    /** BtAndWifiNotificationReceiver */
    public static final int BT_WIFI_INACTIVE = 0;

    public static final int BT_WIFI_ACTIVE = 1;

    /** RadioOffDelayReceiver (PwrAccDelayAct) */
    public static final int RADIO_OFF_DELAY_MAX_VALUE = 65534;

    /** HuStatusReplyReceiver */
    public static final int RESET_REASON_DATA_INDEX = 1;

    public static final int HU_STATUS_DATA_MIN_SIZE = 4;
    public static final int HU_STATUS_DATA_MAX_SIZE = 5;

    /** LoadShedReceiver */
    public static final int LOAD_SHED_ON = 1;

    public static final int LOAD_SHED_OFF = 0;

    public static final int LOAD_SHED_INVALID_DATA = -1;

    /** PhoneCallNotificationReceiver */
    public static final int NOT_ACTIVE = 0;

    public static final int ACTIVE = 1;
    public static final byte PHONE_CALL_INFO_TYPE = 1;

    /** RearCameraStateReceiver */
    public static final int DISPLAYED = 1;

    public static final int NOT_DISPLAYED = 0;

    /** ShutdownAnimationReceiver */
    public static final int CMD = 0x71;

    public static final int SUB_CMD_DISPLAY_REQUEST = 0x0B;
    public static final int SUB_CMD_CANCEL_DISPLAY_REQUEST = 0x0C;

    /** EmergencyAudioStatusNotificationReceiver */
    public static final int DATA_LENGTH_EA_CHANGE_REPLY = 3;

    public static final int DATA_TYPE_E_CALL_INFO = 2;
    public static final int DATA_TYPE_A_CALL_INFO = 3;

    /** SystemStateTransitionSecondAppPopupRequestReceiver */
    public static final int CAUSE_SECOND_APP_POPUP_REQUEST = 5;

    public static final int DATA_VALUE_SECOND_APP_POPUP_REQUEST = 1;

    /** PowerKeyPressEventReceiver */
    public static final int DATA_LENGTH_KEY_OPERATION_MESSAGE = 7;

    public static final int POWER_ON_KEY_PRESSED = 0b10;
}
