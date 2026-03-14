/**
 * @file        PhoneConstants.java
 * @brief       Files contains constants shared by PhoneService and PhoneHMI
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */
package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.bluetooth.BluetoothProfile;
import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief   This class contains constants shared by PhoneService and PhoneHMI
 */
public final class PhoneConstants {
    public static final String TAG = "PhoneService";
    public static final int IN_PROGRESS = 1;
    public static final int SUCCESS = 2;
    public static final int FAILURE = 3;
    public static final int DEFAULT_DESCRIPTOR_VALUE = 0;
    public static final String TABLE_NAME = "DeviceDetails";
    public static final String COLUMN_DEVICE_NAME = "DeviceName";
    public static final String DB_AUTHORITY = "com.mitsubishielectric.ahu.appservice.phoneservice.data.UserDbProvider";
    public static final String DB_PATH = "devicedetails";

    public static final int FUNCTION_STATE_CONNECT = BluetoothProfile.STATE_CONNECTED;
    public static final int FUNCTION_STATE_DISCONNECT = BluetoothProfile.STATE_DISCONNECTED;
    public static final int DEFAULT_INITIALIZE_VALUE = 0;

    /**
     * Constants to indicate phone service package name.
     */
    public static final String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.phoneservice";

    /**
     * Constants to indicate phone service class name.
     */
    public static final String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService";

    /**
     * Constant indicates intent action.
     */
    public static final String INTENT_ACTION = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Constant indicates intent action.
     */
    public static final String INTENT_ACTION_PHONE = "com.mitsubishielectric.ahu.app.phone";


    /**
     * True expression to write boolean to parcel
     */
    public static final int TRUE_EXPRESSION = 1;

    /**
     * False expression for writing boolen to parcel
     */
    public static final int FALSE_EXPRESSION = 0;


    public static final boolean TRUE = true;

    public static final boolean FALSE = false;

    /**
     * String constant to indicate default auto reply message
     */
    public static final String DEFAULT_AUTO_REPLY_MESSAGE = "I am currently driving."
            + " I will respond later.";

    /**
     * Constant to represent default index value.
     */
    public static final int DEFAULT_INDEX_ZERO = 0;

    /**
     * Constant to represent default index value.
     */
    public static final int DEFAULT_VALUE_ONE = 1;

    /**
     * Constant indicates empty contact name.
     *
     */
    public static final String EMPTY_CONTACT_NAME = "";

    /**
     * Constant indicates invalid type.
     */
    public static final int INVALID_TYPE = -1;

    /**
     * Constant indicates single hyphen.
     */
    public static final String SINGLE_HYPHEN = "-";

    /**
     * Constant indicates call list size 2.
     */
    public static final int CALL_LIST_SIZE_ONE = 1;

    /**
     * Constant indicates call list size 2.
     */
    public static final int CALL_LIST_SIZE_TWO = 2;

    /**
     * Constant to represent default delay value.
     */
    public static final int DELAY_ZERO = 0;

    /**
     * Constant value for phone service.
     */
    public static final String EXTRA_PHONE_SERVICE_PU0540_VR_POPUP = "EXTRA_PHONE_SERVICE_PU0540_VR_POPUP";

    /**
     * Constant value for external back key .
     */
    public static final String EXTRA_BACK_BUTTON_PRESS = "EXTRA_BACK_BUTTON_PRESS";


    /**
     * Constant indicates extras for incoming call at idle state
     */
    public static final String EXTRA_CALL_AT_IDLE_STATE = "EXTRA_INCOMING_CALL_IDLE_STATE";

    @IntDef({
            PopupType.NO_PHONE_CONNECTED,
            PopupType.DD_POPUP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupType {
        int NO_PHONE_CONNECTED = 19;
        int DD_POPUP = 18;
    }

    /**
     * PhoneConstants for System Settings type.
     */
    @IntDef({SystemSettings.NOTIFICATION_MISSED_CALLS_MESSAGE,
            SystemSettings.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
            SystemSettings.PHONE_REPETITION_STATUS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemSettings {
        int NOTIFICATION_MISSED_CALLS_MESSAGE = 0;
        int PHONE_POP_UPS_DISPLAY_IN_CLUSTER = 1;
        int PHONE_REPETITION_STATUS = 2;
    }

    /**
     * All Driver Distraction JudgmentType constants will be added here.
     */
    @IntDef({JudgmentType.TYPE_1,
            JudgmentType.TYPE_2,
            JudgmentType.TYPE_3,
            JudgmentType.TYPE_4,
            JudgmentType.TYPE_5,
            JudgmentType.TYPE_6})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentType {
        int TYPE_1 = 0;
        int TYPE_2 = 1;
        int TYPE_3 = 2;
        int TYPE_4 = 3;
        int TYPE_5 = 4;
        int TYPE_6 = 5;
    }

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    @IntDef({JudgmentState.RESTRICTED,
            JudgmentState.NOT_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentState {
        int NOT_RESTRICTED = 0;
        int RESTRICTED = 1;
    }

    /**
     * Represents the constant for ContactsImageProvider.
     */
    public static final String CONTACTS_IMAGE_PROVIDER_AUTHORITY =
            "com.mitsubishielectric.ahu.appservice.phoneservice.ContactsImageProvider";

    /**
     *  Represents the constant for contact image.
     */
    public static final String CONTACTS_IMAGE_PROVIDER_CONTENT_PATH = "contactimage";

    /**
     *  Represents the constant for contact cursor.
     */
    public static final String CONTACTS_CURSOR = "vnd.android.cursor.dir/vnd.";

    /**
     *  Represents the constant for contact image provider.
     */
    public static final int CONTACTS_IMAGE_PROVIDER_CODE = 0;

    /**
     * Represents the constant for dot symbol.
     */
    public static final String DOT_SYMBOL = ".";

    /**
     * Variable for holding call termination timeout value in millisecond.
     */
    public static final int CALL_TERMINATION_TIMEOUT = 5000;

    /**
     * Variable for providing call termination timeout value for vehicle module.
     */
    public static final int CALL_TERMINATION_TIMEOUT_FOR_VEHICLE = CALL_TERMINATION_TIMEOUT + 1000;

    /**
     * Constant indicates empty contact name.
     *
     */
    public static final String EMPTY_STRING = "";

    /**
     * PhoneConstants indicates missed call notification keys.
     */
    @StringDef({MissedCallNotification.KEY_DEVICE_ID,
            MissedCallNotification.KEY_DISPLAY_NAME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface  MissedCallNotification {
        String KEY_DISPLAY_NAME = "Missed_Call_Display_Name";
        String KEY_DEVICE_ID = "Missed_Call_Device_Id";
    }

    /**
     * PhoneConstants indicates ringtone mute status.
     */
    @StringDef({RingtoneMuteStatusNotification.KEY_RINGTONE_MUTE_STATUS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface  RingtoneMuteStatusNotification {
        String KEY_RINGTONE_MUTE_STATUS = "key_ringtone_mute_status";
    }

    /**
     * PhoneConstants indicates Data table column names.
     */
    @StringDef({DataColumn.ID,
            DataColumn.MIME_TYPE,
            DataColumn.RAW_CONTACT_ID,
            DataColumn.DATA1,
            DataColumn.DATA2,
            DataColumn.DATA3,
            DataColumn.DATA5,
            DataColumn.DATA15,
            DataColumn.IS_FAVORITE,
            DataColumn.IS_SHORTCUT,
            DataColumn.FAVORITE_POSITION,
            DataColumn.SHORTCUT_ID,
            DataColumn.PHONETIC_NAME_STYLE,
            DataColumn.PHONETIC_DISPLAY_NAME,
            DataColumn.PINYIN,
            DataColumn.LANGUAGE_TYPE,
            DataColumn.SECONDARY_DISPLAY_NAME,
            DataColumn.INDEX_NAME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DataColumn {
        String ID = "_id";
        String MIME_TYPE = "mimetype";
        String RAW_CONTACT_ID = "raw_contact_id";
        String DATA1 = "data1";
        String DATA2 = "data2";
        String DATA3 = "data3";
        String DATA5 = "data5";
        String PHONETIC_NAME_STYLE = "phonetic_name_style";
        String PHONETIC_FIRST_NAME = "phonetic_first_name";
        String PHONETIC_SECOND_NAME = "phonetic_second_name";
        String PHONETIC_LAST_NAME = "phonetic_last_name";
        String DATA15 = "data15";
        String IS_FAVORITE = "is_favorite";
        String IS_SHORTCUT = "is_shortcut";
        String SHORTCUT_ID = "shortcut_id";
        String FAVORITE_POSITION = "favorite_position";
        String KEYWORDS = "keywords";
        String PHONETIC_DISPLAY_NAME = "phonetic_display_name";
        String PINYIN = "pinyin";
        String LANGUAGE_TYPE = "language_type";
        String SECONDARY_DISPLAY_NAME = "formatted_name";
        String INDEX_NAME = "index_name";

    }

    /**
     * Constant indicates for incoming calls
     */
    @StringDef({IncomingCall.KEY_INCOMINGCALL_DATA,
            IncomingCall.IS_CALLAVAILABLE_ONTWOPHONES,
            IncomingCall.INCOMINGCALL_ACTION,
            IncomingCall.CLOSE_INCOMINGCALL_DATA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IncomingCall {
        String KEY_INCOMINGCALL_DATA = "keyIncomingCallData";
        String IS_CALLAVAILABLE_ONTWOPHONES = "isCallAvailbleOnTwoPhones";
        String INCOMINGCALL_ACTION = INTENT_ACTION_PHONE;
        String CLOSE_INCOMINGCALL_DATA = "CLOSE_INCOMING_CALL_DATA";
    }

    /**
     * Constant indicates close intent action.
     */
    public static final String CLOSE_INCOMINGCALL_ACTION = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Constants for call end notification
     */
    @IntDef({CallEndConst.CONST_ZERO,
            CallEndConst.CONST_ONE,
            CallEndConst.CONST_TWO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallEndConst {
        int CONST_ZERO = 0;
        int CONST_ONE = 1;
        int CONST_TWO = 2;
    }

    /**
     *  *Constants for popup broadcast flags.
     */
    @IntDef({PopupFlags.FLAG_ZERO,
            PopupFlags.FLAG_ONE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupFlags {
        int FLAG_ZERO = 0;
        int FLAG_ONE = 1;
    }

    /**
     * Constants for PU0047 popup
     */
    @IntDef({PU0047Const.CONST_ZERO,
            PU0047Const.CONST_ONE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PU0047Const {
        int CONST_ZERO = 0;
        int CONST_ONE = 1;
    }

    /**
     * Constants for close incoming popup
     */
    @IntDef({CloseIncoming.CONST_ZERO,
            CloseIncoming.CONST_ONE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface CloseIncoming {
        int CONST_ZERO = 0;
        int CONST_ONE = 1;
    }

    /**
     * Constant indicates for PU0047 popup
     */
    @StringDef({PU0047.KEY_PU0047,
            PU0047.KEY_PU0047,
            PU0047.AUDIO_CONNECT_STATUS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PU0047 {
        String KEY_PU0047 = "keyPU0047";
        String INTENT_ACTION = INTENT_ACTION_PHONE;
        String AUDIO_CONNECT_STATUS = "AudioConnectStatus";
    }

    /**
     * Constant indicates for PU0047 popup
     */
    @StringDef({SHORTCUTLISTENER.KEY_SHORTCUT_LISTENER,
            SHORTCUTLISTENER.VALUE_SHORTCUT_LISTENER
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SHORTCUTLISTENER {
        String KEY_SHORTCUT_LISTENER = "KEY_SHORTCUT_LISTENER";
        String VALUE_SHORTCUT_LISTENER = "SHORTCUT_LISTENER";
    }

    /**
     * Constant indicates for call end notification
     */
    @StringDef({CALL_END.KEY_CALL_END,
            CALL_END.INTENT_ACTION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CALL_END {
        String KEY_CALL_END = "keyCallEnd";
        String INTENT_ACTION = INTENT_ACTION_PHONE;
    }

    /**
     * Key for PowerOff event type
     */
    public static final String KEY_POWER_MODE_EVENT_TYPE = "POWER_MODE_EVENT_TYPE";

    /**
     * Constants for Power Mode popup
     */
    @IntDef({PowerModePopupType.POWER_OFF,
            PowerModePopupType.CANT_POWER_OFF,
            PowerModePopupType.UNKNOWN})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerModePopupType {
        int POWER_OFF = 0;
        int CANT_POWER_OFF = 1;
        int UNKNOWN = 2;
    }

    /**
     * Constants for Power Off state
     */
    @IntDef({PowerOffState.POWER_OFF,
            PowerOffState.NOT_POWER_OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerOffState {
        int POWER_OFF = 0;
        int NOT_POWER_OFF = 1;
    }

    /**
     * Constants for Phone Screen Display state
     */
    @IntDef({PhoneDisplayState.SHOW,
            PhoneDisplayState.HIDE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneDisplayState {
        int SHOW = 0;
        int HIDE = 1;
    }

    /**
     * Constants for System state
     */
    @IntDef({SystemState.UNKNOWN,
            SystemState.IDLE,
            SystemState.SLEEP,
            SystemState.TIMED,
            SystemState.FULL,
            SystemState.LOGISTIC_IDLE,
            SystemState.BENCH,
            SystemState.PARTIAL,
            SystemState.LOGISTIC_STANDBY,
            SystemState.LOGISTIC_SLEEP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemState {
        int UNKNOWN = 0;
        int IDLE = 1;
        int SLEEP =2;
        int TIMED = 3;
        int FULL = 4;
        int LOGISTIC_IDLE = 5;
        int BENCH = 6;
        int PARTIAL = 7;
        int LOGISTIC_STANDBY = 8;
        int LOGISTIC_SLEEP = 9;
    }



    /**
     * Constants to indicate indexes of Emergency numbers.
     */
    public static final int EMERGENCY_NUMBER_INDEX = 0;
    public static final int TOWING_NUMBER_INDEX = 1;

    /**
     * Integer constants for Market Type.
     */
    public static final int NAFTA = 1;
    public static final int NON_NAFTA = 0;
    public static final int MASERATI = 2;

    /**
     * Key used to send shortcut ids to remove from HMI
     */
    public static final String BUNDLE_DEVICE_DELETE_SHORTCUT_IDS = "BUNDLE_DEVICE_DELETE_SHORTCUT_IDS";
    /**
     * Key used to send shortcut ids to grayout from HMI
     */
    public static final String BUNDLE_DEVICE_GRAYOUT_SHORTCUT_IDS = "BUNDLE_DEVICE_GRAYOUT_SHORTCUT_IDS";
    /**
     * Key used to send shortcut ids to update in personal account from HMI
     */
    public static final String BUNDLE_DEVICE_UPDATE_SHORTCUT_IDS_TO_PERSONAL_ACCOUNT = "BUNDLE_DEVICE_UPDATE_SHORTCUT_IDS_TO_PERSONAL_ACCOUNT";

    /**
     * Key used to send device id to HMI
     */
    public static final String BUNDLE_DEVICE_ADDRESS = "BUNDLE_DEVICE_ADDRESS";
    /**
     * Constant value for siri started status.
     */
    public static final String SIRI_STARTED = "SIRI_STARTED";

    /**
     * Constant value for siri ended status.
     */
    public static final String SIRI_ENDED = "SIRI_ENDED";

    /**
     * Constant used to create object hashcode
     */
    public static final int HASHCODE_CONSTANT = 23;

    /**
     * Constant to pass extra data notification
     */
    public static final String CONST_MISSED_CALL_NOTIFICATION_EXTRA =
            "CONST_MISSED_CALL_NOTIFICATION_EXTRA";

    /**
     * Constant to pass extra data notification
     */
    public static final String CONST_RINGTONE_MUTE_STATUS =
            "CONST_RINGTONE_MUTE_STATUS_EXTRA";

    /**
     * Constant used  to notify siri not available
     */
    public static final int SIRI_NOTIFY = 27;

    /**
     * Key used to inform about DB decryption
     */
    public static final String BUNDLE_DB_DECRYPTION_COMPLETED = "BUNDLE_DB_DECRYPTION_COMPLETED";

    /**
     * @brief Constructor.
     */
    private PhoneConstants() {
        //Do Nothing
    }
}
