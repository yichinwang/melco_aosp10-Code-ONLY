package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

public class TestConstants {
    // AudioModeService constants
    public static final int AMM_STOPPED = 0;
    public static final int AMM_STARTING = 1;
    public static final int AMM_STARTED = 2;

    public static final int SEQUENCE_NUMBER = 1;

    // AudioModeService fields
    public static final String AMM_STATE = "mAudioModeManagerState";
    public static final String AUDIO_MODE_CONNECTOR = "mAudioModeConnector";
    public static final String IS_VR_BLOWER_ENABLED = "mIsVrBlowerSettingEnabled";

    public static final String AUDIO_SETTINGS_NOTIFICATION_QUEUE = "mAudioSettingNotificationQueue";
    public static final String CONF_TONE_STATE_GETTING_QUEUE = "mConfirmationToneStateGettingResponseQueue";

    // AudioModeService methods
    public static final String SET_AMM_STATE = "setAudioModeManagerState";

    // AudioModeConnector fields
    public static final String SOURCE_CHANGE_PROCESSOR = "mSourceChangeSequenceProcessor";
    public static final String SOURCE_CHANGE_NOTIFICATIONS = "mSourceChangeStartNotifications";
    public static final String AUDIO_STATE_MACHINE = "mAudioStateMachine";

    // AudioStateMachine fields
    public static final String CURRENT_AUDIO_MODE_STATUS = "mCurrentAudioModeStatus";

    public static final String SYSTEM_FOCUS_LISTENER = "mSystemFocusListener";
    public final static String CLIENT_ID_1 = "clientId1";
    public final static String TEST_PACKAGE = "com.android.test";

    public static final String INFORMATION_SEQ_PROC = "mInformationSequenceProcessor";
    public static final String INFORMATION_INTERRUPT_RESPONSES = "mInformationInterruptResponses";
}
