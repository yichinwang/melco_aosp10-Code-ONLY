/**
 * @file       IpcServiceManagerConstants.java
 * @brief      Contains constants values for IpcManagerService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @brief Constant class for the IPC service manager.
 */
public final class IpcServiceManagerConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "IPCServiceManager";


    public static final String TIME_DATE_PERMISSION = "com.mitsubishielectric.ahu.appservice."
            + "ipcmanagerservice.TIME_AND_DATE_PERMISSION";

    /**
     * Constant defining constant used for handler request.
     */
    public static final String HANDLER_REQUEST = "request";

    /**
     * Constant defining constant used for handler request.
     */
    public static final String NAV_FOR_LANEGUIDANCE = "lane_guidance_info";

    /**
     * Constant defining constant used for not display.
     */
    public static final String NOT_DISPLAY = "\u0020";

    /**
     * Constant defining constant used for non highlighted.
     */
    public static final String NON_HIGHLIGHTED = "\u0069";

    /**
     * Constant defining constant used for highlighted.
     */
    public static final String HIGHLIGHTED = "\u0049";

    /**
     * Constant defining constant used for shared preference name.
     */
    public static final String SHARED_PREFERENCE_NAME = "IPCServiceManager_cmd_data_storage";

    /**
     * Constant defining constant used for handler request.
     */
    public static final String PREFERENCE_JSON_STRING_KEYWORD = "IPCServiceManager_cmd_data_storage_json_map";


    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant to denote binder type.
     */
    public static final String IPC_SERVICE_MANAGER_BINDER_TYPE = "binderType";

    /**
     * Constant for default byte value.
     */
    public static final byte DEFAULT_BYTE_VALUE = 0x00;

    /**
     * Constant for byte value one.
     */
    public static final byte BYTE_VALUE_ONE = 0x01;

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Carriage return value for new line.
     */
    public static final char VALUE_CARRIAGE_RETURN = 0x000D;

    /**
     * Ellipsized text return value for new line.
     */
    public static final char VALUE_ELLIPSIZED = 0x2026;

    /**
     * Default frame chunk size.
     */
    public static final int DEFAULT_FRAME_CHUNK_SIZE = 3;

    /**
     * UTF-16 conversion string tag.
     */
    public static final String UTF_16_STRING_NOTATION = "utf-16";

    /**
     * UTF-8 conversion string tag.
     */
    public static final String UTF_8_STRING_NOTATION = "utf-8";

    /**
     * UTF-16 ignore BOM index.
     */
    public static final int UTF_16_BOM_INDEX_POSITION = 2;

    /**
     * MSB and LSB completion check .
     */
    public static final int DEFAULT_MSB_LSB_CHECK_INDEX = 2;

    /**
     * MSB and LSB combine check .
     */
    public static final int DEFAULT_MSB_LSB_COMBINE_VALUE = 0;

    /**
     * Default frame chunk framed value.
     */
    public static final int DEFAULT_FRAMED_VALUE = 0;

    /**
     * Default message length increment value.
     */
    public static final int DEFAULT_MESSAGE_LENGTH_INCREMENT_VALUE = 1;

    /**
     * Constant for Ignition status position.
     */
    public static final int IGN_STATUS_ZERO_INDEX_POSITION = 0;

    /**
     * Constant for nav repitition absent.
     */
    public static final int NAV_REPITITION_ABSENT = 0;

    /**
     * Constant for nav repitition present.
     */
    public static final int NAV_REPITITION_PRESENT = 1;

    /**
     * Constant for OperationModeSts position.
     */
    public static final int IGN_STATUS_INDEX_POSITION = 1;

    /**
     * Constant for SystemState position.
     */
    public static final int SYSTEM_STATE_INDEX_POSITION = 3;

    /**
     * Constant for Telematic info response position.
     */
    public static final int TELEMATIC_INFO_STATUS_POSITION = 0;

    /**
     * Constant value for max message length.
     */
    public static final int MAX_FRAME_NUMBER = 31;

    /**
     * Constant value for default message length.
     */
    public static final int DEFAULT_MESSAGE_LENGTH = 0;

    /**
     * Constant value for pre info count for Telematic message.
     */
    public static final int PRE_INFO_COUNT = 2;

    /**
     * Constant value for pre info count for Telematic message.
     */
    public static final int PRE_INFO_COUNT_FOR_CHEROKEE = 1;

    /**
     * Constant value of index position of info code.
     */
    public static final int INFO_CODE_INDEX = 0;

    /**
     * Constant value of index position of info code.
     */
    public static final int TOTAL_LINE_CODE_INDEX = 0;

    /**
     * Constant value of index position of frame number.
     */
    public static final int FRAME_NUMBER_INDEX = 1;

    /**
     * Constant value of array size of info code data.
     */
    public static final int INFOCODE_REQUEST_SIZE = 1;

    /**
     * Constant for method ellipsize count for medium display.
     */
    public static final int MESSAGE_ELLIPSIZE_COUNT = 12;

    /**
     * Constant for method ellipsize Maximum character size limit for medium display.
     */
    public static final int MESSAGE_ELLIPSIZE_MAX_CHAR_SIZE_LIMIT = 14;

    /**
     * Constant for method ellipsize count for medium display.
     */
    public static final int MESSAGE_ELLIPSIZE_COUNT_FOR_CHEROKEE = 26;

    /**
     * Constant for default value of Ack count for retry.
     */
    public static final int MESSAGE_ACK_COUNT_DEFAULT = 0;

    /**
     * Constant for max char count in Phone Browsing.
     */
    public static final int BROWSING_CALL_CHAR_COUNT = 20;

    /**
     * Constant for max value of Ack count for retry.
     */
    public static final int MESSAGE_ACK_COUNT_MAX = 3;

    /**
     * Max Message size for IPC.
     */
    public static final int MAX_MESSAGE_SIZE = 192;

    /**
     * Message data part size. i.e mlb and lsb.
     */
    public static final int MESSAGE_DATA_PART_SIZE = 2;

    /**
     * Constant value of total line number.
     */
    public static final int TOTAL_LINE_NUMBER = 4;

    /**
     * Constant value of total line number for MX.
     */
    public static final int TOTAL_LINE_NUMBER_FOR_MX = 4;

    /**
     * Constant value of null data length.
     */
    public static final int LENGHT_OF_NULL_STRING = 1;

    /**
     * Constant value of phone details response index 0 .
     */
    public static final int PHONE_DETAILS_RESPONSE_INDEX_ZERO = 0;

    /**
     * Constant value of phone details response index 1 .
     */
    public static final int PHONE_DETAILS_RESPONSE_INDEX_ONE = 1;

    /**
     * Constant value of phone details response index 2 .
     */
    public static final int PHONE_DETAILS_RESPONSE_INDEX_TWO = 2;

    /**
     * Constant value of phone details response index 3 .
     */
    public static final int PHONE_DETAILS_RESPONSE_INDEX_THREE = 3;


    /**
     * Constant for Set Char Sequence Method name
     */
    public static final String SET_CHAR_SEQ_METHOD_NAME = "setText";

    /**
     * Constant for invalid popup receipt number.
     */
    public static final int INVALID_RECEIPT_NUMBER = -1;

    /**
     * Constant for pop up ok button request code.
     */
    public static final int OK_BUTTON_REQUEST_CODE = 1002;

    /**
     * Constant for popup display popup status dispose.
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_TIMER_VALUE = 250;

    /**
     * Constant for default int value.
     */
    public static final int INVALID_INT_VALUE = -1;

    /**
     * Constant for default lane guidance limit.
     */
    public static final int LANE_GUIDANCE_LIMIT = 9;

    /**
     * Constant for default int value.
     */
    public static final int EXECUTE_PRIORITY_REQ = -1;
    /**
     * Constant for pop up timout.
     */
    public static final int POPUP_TIMEOUT = 0;

    /**
     * Constant for default priority.
     */
    public static final int POPUP_PRIORITY = 3;

    /**
     * Constant for timer value for vehicle line G.Cherokee.
     */
    public static final int TIMER_FOR_CHEROKEE = 1000;

    /**
     * Constant for status value for vehicle line G.Cherokee.
     */
    public static final int TIMER_STATUS_FOR_CHEROKEE = 3;

    /**
     * Constant for status value for vehicle line G.Cherokee.
     */
    public static final int TIMER_STATUS_FOR_MX = 4;

    /**
     * Vehicle service Binder type.
     */
    public static final String BINDER_TYPE = "binderType";

    /**
     * Msg for vehicle model.
     */
    public static final String DATA_INIT_EXCEPTION_MSG = "Vehicle model is not yet recovered";

    /**
     * Constant for Line Numer One
     */
    public static final int LINE_NUMBER_ZERO = 0;

    /**
     * Constant for Line Numer One
     */
    public static final int LINE_NUMBER_ONE = 1;

    /**
     * Constant for LINE_NUMBER_FOUR.
     */
    public static final int LINE_NUMBER_FOUR = 4;

    /**
     * Constant for LINE_NUMBER_THREE.
     */
    public static final int LINE_NUMBER_THREE = 3;

    /**
     * Constant for LINE_NUMBER_TWO.
     */
    public static final int LINE_NUMBER_TWO = 2;

    /**
     * Constant for CLUSTER_BUTTON_REQUEST_SIZE.
     */
    public static final int CLUSTER_BUTTON_REQUEST_SIZE = 3;

    /**
     * Constant for FRAME_THREE.
     */
    public static final int FRAME_THREE = 3;

    /**
     * Constant for NO_REMAINDER.
     */
    public static final int NO_REMAINDER = 0;

    /**
     * Key used for fetching  Phone_Repetition or Audio_Rep Proxy parameter Absent.
     */
    public static final int REPETITION_ABSENT = 0;

    /**
     * Key used for fetching  Phone_Repetition or Audio_Rep Proxy parameter Present.
     */
    public static final int REPETITION_PRESENT = 1;

    /**
     * Key used for comparing STEERING_WHEEL_CONTROL_ABSENT Proxy parameter Absent.
     */
    public static final int STEERING_WHEEL_CONTROL_ABSENT = 0;

    /**
     * Key used for comparing STEERING_WHEEL_CONTROL_PRESENT Proxy parameter Absent.
     */
    public static final int STEERING_WHEEL_CONTROL_PRESENT = 1;

    /**
     * Constant for timer value for vehicle line for V-cpu response.
     */

    public static final int TIMER_FOR_VCPU_RESPONSE = 3000;

    /**
     * Constant for timer status for vehicle line for V-cpu response.
     */
    public static final int TIMER_STATUS_FOR_VCPU = 10;

    /**
     * Constant for method ellipsize count for medium display.
     */
    public static final int MESSAGE_ELLIPSIZE_COUNT_FOR_MX = 38;

    /**
     * Constant for method ellipsize count for Ducato and Tipo.
     */
    public static final int MESSAGE_ELLIPSIZE_COUNT_FOR_TIPO_AND_DUCATO = 28;

    /**
     * Constant for timer value for audio.
     */
    public static final int TIMER_FOR_AUDIO_D2DJDT = 1000;

    /**
     * Constant for timer value for phone.
     */
    public static final int TIMER_FOR_PHONE_D2DJDT = 500;

    /**
     * Constant for defining max language range
     */
    public static final int LANGUAGE_RANGE_VALUE = 22;

    /**
     * Constant for defining max language range
     */
    public static final long VEHICLE_LINE_CONFIGURATION = 521;

    /**
     * Constant for defining max language range
     */
    public static final int MODEL_YEAR = 22;

    /**
     * Constant each line character length for Gen3 vehicle line D2/DJ/DT/DS/RU
     */
    public static final int MESSAGE_ELLIPSIZE_COUNT_FOR_GEN_3 = 38;


    /**
     * Phone popup setting enable value
     */
    public static final int PHONE_POPUP_SETTING_ENABLE_VALUE = 1;

    /**
     * Logdog initialization IPC.
     */
    private static final int LOG_DOG_IPC_LOG = 3000;

    /**
     * Logdog initialization implementation log.
     */
    public static final int LOG_DOG_INITIALIZATION = LOG_DOG_IPC_LOG;

    /**
     * Logdog service bind successfully log.
     */
    public static final int ON_SERVICE_BIND_REQUESTED = LOG_DOG_IPC_LOG + 1;

    /**
     * Logdog service bind method entry log..
     */
    public static final int BIND_EXTENDED_SERVICE_METHOD_ENTRY = LOG_DOG_IPC_LOG + 2;

    /**
     * Logdog service bind successfully log.
     */
    public static final int EXTENDED_SERVICE_BOUND_SUCCESSFULLY = LOG_DOG_IPC_LOG + 3;

    /**
     * Logdog service bind failed log.
     */
    public static final int EXTENDED_SERVICE_BINDING_FAILED = LOG_DOG_IPC_LOG + 4;

    /**
     * Service already bounded.
     */
    public static final int EXTENDED_SERVICE_ALREADY_BOUNDED = LOG_DOG_IPC_LOG + 5;

    /**
     * Service destroy status..
     */
    public static final int IPC_SERVICE_DESTROYED = LOG_DOG_IPC_LOG + 6;

    /**
     * Phone browsing status log.
     */
    public static final int PHONE_BROWSING_NOTIFYING_STATUS_DATA = LOG_DOG_IPC_LOG + 7;

    /**
     * Phone status log.
     */
    public static final int PHONE_NOTIFYING_STATUS_DATA = LOG_DOG_IPC_LOG + 8;
    /**
     * Audio status log.
     */
    public static final int AUDIO_STATUS_LOG = LOG_DOG_IPC_LOG + 9;

    /**
     * Navigation status log.
     */
    public static final int NAVIGATION_NOTIFYING_STATUS_DATA = LOG_DOG_IPC_LOG + 10;

    /**
     * Service disconnected status log.
     */
    public static final int EXTENDED_SERVICE_DISCONNECTED = LOG_DOG_IPC_LOG + 11;

    /**
     * Extended Service connection failed status log.
     */
    public static final int EXTENDED_SERVICE_CONNECTION_FAILED = LOG_DOG_IPC_LOG + 12;

    /**
     * Service connected status log.
     */
    public static final int EXTENDED_SERVICE_CONNECTED = LOG_DOG_IPC_LOG + 13;

    /**
     * Service component status log.
     */
    public static final int CONNECTED_SERVICE_COMPONENT_DATA = LOG_DOG_IPC_LOG + 14;

    /**
     * vehicle config reader status log.
     */
    public static final int VEHICLE_CONFIG_SERVICE_CONNECTED = LOG_DOG_IPC_LOG + 15;

    /**
     * vehicle config reader status log.
     */
    public static final int CPU_COM_SERVICE_CONNECTED = LOG_DOG_IPC_LOG + 16;

    /**
     * Audio mode config reader status log.
     */
    public static final int AUDIO_CONFIG_SERVICE_CONNECTED = LOG_DOG_IPC_LOG + 17;

    /**
     * Audio manager binder error status log.
     */
    public static final int AUDIO_MANAGER_BINDER_ERROR = LOG_DOG_IPC_LOG + 18;

    /**
     * On cpu com message received status log.
     */
    public static final int CPU_COM_MESSAGE_RECEIVED = LOG_DOG_IPC_LOG + 19;

    /**
     * On cpu com un-handled message received status log.
     */
    public static final int UN_IDENTIFY_CPU_COM_MESSAGE_RECEIVED = LOG_DOG_IPC_LOG + 20;

    /**
     * Timer tick status  log.
     */
    public static final int PROCESSING_TIMER_TIME_OUT = LOG_DOG_IPC_LOG + 21;

    /**
     * Message processor next message status log.
     */
    public static final int NEXT_MESSAGE_PROCESS_INITIATED = LOG_DOG_IPC_LOG + 22;

    /**
     * Message processor process  message data log.
     */
    public static final int CURRENT_PROCESSING_MESSAGE_DATA = LOG_DOG_IPC_LOG + 23;

    /**
     * Navigation  message data log.
     */
    public static final int PROCESSING_NAVIGATION_MESSAGE_DATA = LOG_DOG_IPC_LOG + 24;

    /**
     * Telematic  message data log.
     */
    public static final int PROCESSING_TELEMATIC_MESSAGE_DATA = LOG_DOG_IPC_LOG + 25;

    /**
     * Re send  navigation  message data log.
     */
    public static final int RESENDING_NAVIGATION_MESSAGE_DATA = LOG_DOG_IPC_LOG + 26;

    /**
     * Re send telematic  message data log.
     */
    public static final int RESEEDING_TELEMATIC_MESSAGE_DATA = LOG_DOG_IPC_LOG + 27;

    /**
     * Operational mode status log.
     */
    public static final int IPC_MESSAGE_PROCESSING_OPERATIONAL_MODE_STATUS = LOG_DOG_IPC_LOG + 28;

    /**
     * Message response status log.
     */
    public static final int CPU_CUM_TELEMATIC_ACKNOWLEDGE_DATA = LOG_DOG_IPC_LOG + 29;

    /**
     * Message response time out status log.
     */
    public static final int PROCESSING_ITEM_IS_NULL = LOG_DOG_IPC_LOG + 30;

    /**
     * Re sed message counter status log.
     */
    public static final int CPU_CUM_TELEMATIC_ACK_COUNTER_DATA = LOG_DOG_IPC_LOG + 31;

    /**
     * Re sed message counter status log.
     */
    public static final int RE_TRY_COUNTER_LAPSE_STATUS = LOG_DOG_IPC_LOG + 32;

    /**
     * Message added in request queue status log.
     */
    public static final int NEW_DATA_ADDED_IN_REQUEST_QUEUE = LOG_DOG_IPC_LOG + 33;

    /**
     * Current dequeue message from request queue status log.
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_MESSAGE_DATA = LOG_DOG_IPC_LOG + 34;

    /**
     * Config service binder status log.
     */
    public static final int CONFIG_SERVICE_CONNECTION_FAILED = LOG_DOG_IPC_LOG + 35;

    /**
     * Config service data log.
     */
    public static final int CONFIG_SERVICE_RESPONSE_DATA = LOG_DOG_IPC_LOG + 36;

    /**
     * Cpu com sending command  log.
     */
    public static final int CPU_COM_COMMAND_SENDING_MESSAGE_DATA = LOG_DOG_IPC_LOG + 37;

    /**
     * Invalid Cpu com sending command data log.
     */
    public static final int INVALID_CPU_COM_SENDING_COMMAND = LOG_DOG_IPC_LOG + 38;

    /**
     * Invalid Cpu com sending command data is null log.
     */
    public static final int CPU_COM_INITIALIZATION_ERROR = LOG_DOG_IPC_LOG + 39;

    /**
     * Cpu com binder setting status log.
     */
    public static final int CPU_COM_CONNECTED_SUCCESSFULLY = LOG_DOG_IPC_LOG + 40;

    /**
     * Cpu com binder received status log.
     */
    public static final int CPU_COM_CONNECTION_FAILED = LOG_DOG_IPC_LOG + 41;

    /**
     * Compass display proxy status log.
     */
    public static final int COMPASS_DISPLAY_STATUS = LOG_DOG_IPC_LOG + 42;

    /**
     * Compass display available proxy status log.
     */
    public static final int COMPASS_DISPLAY_AVAILABLE_STATUS = LOG_DOG_IPC_LOG + 43;

    /**
     * Compass proxy data status log.
     */
    public static final int COMPASS_CURRENT_PROXY_DIRECTION_DATA = LOG_DOG_IPC_LOG + 44;

    /**
     * Telematic actual data log.
     */
    public static final int CURRENT_PROCESSING_TELEMATIC_ACTUAL_DATA = LOG_DOG_IPC_LOG + 45;

    /**
     * Telematic actual message data log.
     */
    public static final int TELEMATIC_ACTUAL_MESSAGE_DATA_LOG = LOG_DOG_IPC_LOG + 46;

    /**
     * Telematic actual message frame number data log.
     */
    public static final int CURRENT_TELEMATIC_MESSAGE_FRAME_COUNT = LOG_DOG_IPC_LOG + 47;

    /**
     * Cluster display data log.
     */
    public static final int CLUSTER_DISPLAY_TYPE = LOG_DOG_IPC_LOG + 48;

    /**
     * Telematic messsage received status log.
     */
    public static final int MESSAGE_RE_FORMATTED_MESSAGE_DATA = LOG_DOG_IPC_LOG + 49;

    /**
     * Telematic messsage formatting loop status log.
     */
    public static final int CURRENT_PROCESSING_MESSAGE_DETAILS = LOG_DOG_IPC_LOG + 50;

    /**
     * Telematic null char data formatting log.
     */
    public static final int NULL_CHAR_FORMATTING_DATA_LOG = LOG_DOG_IPC_LOG + 52;

    /**
     * Cpu com sending command data  log.
     */
    public static final int CPU_COM_SENDING_COMMAND_DATA = LOG_DOG_IPC_LOG + 55;

    /**
     * UTF-8 to UTF-16 conversion error.
     */
    public static final int UTF_8_UTF_16_CONVERSION_ERROR = LOG_DOG_IPC_LOG + 56;

    /**
     * Vehicle power manager binding failed.
     */
    public static final int VEHICLE_POWER_MANAGER_BINDING_FAILED = LOG_DOG_IPC_LOG + 57;

    /**
     * Vehicle power manager instantiation failed.
     */
    public static final int VEHICLE_POWER_MANAGER_INSTANTIATION_FAILED = LOG_DOG_IPC_LOG + 58;

    /**
     * Vehicle power manager subscription failed.
     */
    public static final int VEHICLE_POWER_MANAGER_SUBSCRIPTION_FAILED = LOG_DOG_IPC_LOG + 59;

    /**
     * System setting service phone repetition ack error.
     */
    public static final int IPC_SYSTEM_SETTING_ACK = LOG_DOG_IPC_LOG + 60;

    /**
     * System setting service connection success.
     */
    public static final int IPC_SYSTEM_SETTING_BINDING_SUCCESS = LOG_DOG_IPC_LOG + 61;

    /**
     * Sending Vehicle power manager for service started.
     */
    public static final int IPC_VEHICLE_POWER_MANAGER_STARTED = LOG_DOG_IPC_LOG + 62;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_PHONE_BROWSING_REQUEST_DATA = LOG_DOG_IPC_LOG + 63;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_DATA_ACCOMMODATION_ERROR = LOG_DOG_IPC_LOG + 64;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_AVAILABLE_REMAINING_SPACE = LOG_DOG_IPC_LOG + 65;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_FRAME_COUNT_EXCEED = LOG_DOG_IPC_LOG + 66;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_EXCEEDED_WHILE_ADDING_CARRIAGE_RETURN = LOG_DOG_IPC_LOG + 67;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_FRAME_DETAILS_STATUS = LOG_DOG_IPC_LOG + 68;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_MESSAGE_TOTAL_FRAME_COUNT = LOG_DOG_IPC_LOG + 69;

    /**
     * Sending Phone Browsing data.
     */
    public static final int IPC_BROWS_MESSAGE_PROCESS_FINISHED = LOG_DOG_IPC_LOG + 70;

    /**
     * System setting service binding failed.
     */
    public static final int IPC_SYSTEM_SETTING_BINDING_FAILED = LOG_DOG_IPC_LOG + 71;

    /**
     * System setting service subscription failed.
     */
    public static final int IPC_SYSTEM_SETTING_SUBSCRIPTION_FAILED = LOG_DOG_IPC_LOG + 72;

    /**
     * Current dequeue latest audio message from request queue status log.
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_MESSAGE_DATA = LOG_DOG_IPC_LOG + 73;

    /**
     * Media info code adding issue.
     */
    public static final int VEHICLE_MODEL_NAME = LOG_DOG_IPC_LOG + 74;

    /*
     * On cpu com message received status log for navigation manager.
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_EMPTY_MESSAGE_DATA = LOG_DOG_IPC_LOG + 75;

    /**
     * On cpu com un-handled message received status log for navigation manager.
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_EMPTY_MESSAGE_DATA = LOG_DOG_IPC_LOG + 76;

    /**
     * IPC Manager unsubscribe format listener null log
     */
    public static final int IPC_MANAGER_UNSUBSCRIBE_IPC_FORMAT_LISTENER_NULL = LOG_DOG_IPC_LOG + 77;

    /**
     * Telematic  Current dequeue latest phone message from request queue status log.
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_MESSAGE_DATA = LOG_DOG_IPC_LOG + 78;

    /**
     * Telematic  message data for cherokee log.
     */
    public static final int PROCESSING_TELEMATIC_MESSAGE_DATA_FOR_CHEROKEE = LOG_DOG_IPC_LOG + 79;

    /**
     * Operational mode status log for cherokee.
     */
    public static final int IPC_MESSAGE_PROCESSING_OPERATIONAL_MODE_STATUS_CHEROKEE = LOG_DOG_IPC_LOG
            + 80;

    /**
     * IPC Manager Context null Log.
     */
    public static final int IPC_MANAGER_NULL_CONTEXT = LOG_DOG_IPC_LOG + 81;

    /**
     * IPC Manager subscribe format listener null log
     */
    public static final int IPC_MANAGER_SUBSCRIBE_IPC_FORMAT_LISTENER_NULL = LOG_DOG_IPC_LOG + 82;

    /**
     * IPC Manager get status kind log
     */
    public static final int IPC_MANAGER_GET_STATUS_KIND = LOG_DOG_IPC_LOG + 83;

    /**
     * PC Manager subscribe service listener null log
     */
    public static final int IPC_MANAGER_SUBSCRIBE_IPC_SERVICE_LISTENER_NULL = LOG_DOG_IPC_LOG + 84;

    /**
     * PC Manager unsubscribe service listener null log
     */
    public static final int IPC_MANAGER_UNSUBSCRIBE_IPC_SERVICE_LISTENER_NULL = LOG_DOG_IPC_LOG + 85;

    /**
     * PC Manager invalid property subscription log
     */
    public static final int IPC_MANAGER_INVALID_PROPERTY_SUBSCRIPTION = LOG_DOG_IPC_LOG + 86;

    /**
     * PC Manager invalid property unsubscription log
     */
    public static final int IPC_MANAGER_INVALID_PROPERTY_UNSUBSCRIPTION = LOG_DOG_IPC_LOG + 87;

    /**
     * PC Manager invalid settings id log
     */
    public static final int IPC_MANAGER_GET_STATUS_INVALID_SETTINGS_ID = LOG_DOG_IPC_LOG + 88;

    /**
     * Power service listener null log.
     */
    public static final int IPC_MANAGER_SERVICE_NULL_SUBSCRIBE_PWR_SRV_LISTENER = LOG_DOG_IPC_LOG + 89;

    /**
     * Power service default log.
     */
    public static final int IPC_MANAGER_NOTIFY_VEHICLE_PWR_LISTENER = LOG_DOG_IPC_LOG + 90;

    /**
     * Power service listener null log.
     */
    public static final int IPC_MANAGER_NULL_POWER_SERVICE_NOTIFIER = LOG_DOG_IPC_LOG + 91;

    /**
     * Popup manager on state changed log.
     */
    public static final int POPUP_CNTRL_MNGR_ONSTATECHANGED = LOG_DOG_IPC_LOG + 92;

    /**
     * On SeekBar progress changed log.
     */
    public static final int IPC_MANAGER_INSIDE_ONSEEKBARPROGRESSCHANGED = LOG_DOG_IPC_LOG + 93;

    /**
     * Popup Id log.
     */
    public static final int POPUP_CONTROL_MNGR_POPUP_ID = LOG_DOG_IPC_LOG + 94;

    /**
     * Popup Ignition off popup log.
     */
    public static final int IPC_MANAGER_IGN_OFF_POPUP_PRESENT = LOG_DOG_IPC_LOG + 95;

    /**
     * Popup Show exception log.
     */
    public static final int IPC_MANAGER_SHOW_POPUP_EXCEPTION = LOG_DOG_IPC_LOG + 96;

    /**
     * Null popup notification lister log.
     */
    public static final int NULL_POPUP_NOTIFICATION_LISTENER = LOG_DOG_IPC_LOG + 97;

    /**
     * Popup notification lister error status log.
     */
    public static final int POPU_NOTIFICATION_LISTENER_ERROR_STATUS = LOG_DOG_IPC_LOG + 98;

    /**
     * Popup cancel exception log.
     */
    public static final int POPUP_CANCEL_EXCEPTION = LOG_DOG_IPC_LOG + 99;

    /**
     * Popup update exception log.
     */
    public static final int POPUP_UPDATE_EXCEPTION = LOG_DOG_IPC_LOG + 100;

    /**
     * Popup add observer null  log.
     */
    public static final int POPUP_ADD_OBSERVER_NULL = LOG_DOG_IPC_LOG + 101;

    /**
     * Popup add observer exception log.
     */
    public static final int POPUP_ADD_OBSERVER_EXCEPTION = LOG_DOG_IPC_LOG + 102;

    /**
     * Popup remove observer null log.
     */
    public static final int POPUP_REMOVE_OBSERVER_NULL = LOG_DOG_IPC_LOG + 103;

    /**
     * Popup register intent exception log.
     */
    public static final int POPUP_REGISTER_INTENT_EXCEPTION = LOG_DOG_IPC_LOG + 104;

    /**
     * Popup register intent null log.
     */
    public static final int POPUP_REGISTER_INTENT1_NULL = LOG_DOG_IPC_LOG + 105;

    /**
     * Popup register intent exception log.
     */
    public static final int POPUP_REGISTER_INTENT1_EXCEPTION = LOG_DOG_IPC_LOG + 106;

    /**
     * Popup remove observer exception log.
     */
    public static final int POPUP_REMOVE_OBSERVER_EXCEPTION = LOG_DOG_IPC_LOG + 107;

    /**
     * Popup get receipt intent null log.
     */
    public static final int POPUP_GET_RECEIPT_INTENT_NULL = LOG_DOG_IPC_LOG + 108;

    /**
     * Popup binder null log.
     */
    public static final int POPUP_SET_BINDER_NULL = LOG_DOG_IPC_LOG + 109;

    /**
     * Ign off dismiss true log.
     */
    public static final int IPC_MANAGER_IGN_OFF_DISMISS_TRUE_STATUS = LOG_DOG_IPC_LOG + 110;

    /**
     * Ign off dismiss log.
     */
    public static final int IPC_MANAGER_IGN_OFF_DISMISS_STATUS = LOG_DOG_IPC_LOG + 111;

    /**
     * Null popup control log.
     */
    public static final int IPC_MANAGER_NULL_POPUP_CONTROL = LOG_DOG_IPC_LOG + 112;

    /**
     * Popup Register intent null log.
     */
    public static final int POPUP_REGISTER_INTENT_NULL = LOG_DOG_IPC_LOG + 113;

    /**
     * Popup receipt number log.
     */
    public static final int IPC_FORMAT_SHOW_POPUP_RECEIPT_NUMBER = LOG_DOG_IPC_LOG + 114;

    /**
     * Popup listener status error.
     */
    public static final int POPUP_LISTENER_ERROR_STATUS = LOG_DOG_IPC_LOG + 115;

    /**
     * PopupControl Listener Receipt No log
     */
    public static final int IPC_MANAGER_ONSTATECHANGED_RECEIPT_NO = LOG_DOG_IPC_LOG + 116;

    /**
     * PopupControl Listener Dismiss log status
     */
    public static final int IPC_MANAGER_ONSTATECHANGED_DISMISS_STATUS = LOG_DOG_IPC_LOG + 117;

    /**
     * VSM package name log
     */
    public static final int IPC_MANAGER_VSM_PACKAGE_NAME = LOG_DOG_IPC_LOG + 118;

    /**
     * VSM service bind success
     */
    public static final int IPC_MANAGER_VSM_SERVICE_BIND_SUCCESS = LOG_DOG_IPC_LOG + 119;

    /**
     * VSM service bind faild
     */
    public static final int IPC_MANAGER_VSM_SERVICE_BIND_FAILED = LOG_DOG_IPC_LOG + 120;

    /**
     * Vehicle control package name log
     */
    public static final int IPC_MANAGER_VEHICLE_CONTROL_PACKAGE_NAME = LOG_DOG_IPC_LOG + 121;

    /**
     * Vehicle control service bind success
     */
    public static final int IPC_MANAGER_VEHICLE_CONTROL_SERVICE_BIND_SUCCESS = LOG_DOG_IPC_LOG + 122;

    /**
     * Vehicle control service bind failed
     */
    public static final int IPC_MANAGER_VEHICLE_CONTROL_SERVICE_BIND_FAILED = LOG_DOG_IPC_LOG + 123;

    /**
     * Comfort set service package name log
     */
    public static final int IPC_MANAGER_COMFORT_SET_SERVICE_PACKAGE_NAME = LOG_DOG_IPC_LOG + 124;

    /**
     * Comfort set  service bind success
     */
    public static final int IPC_MANAGER_COMFORT_SET_SERVICE_BIND_SUCCESS = LOG_DOG_IPC_LOG + 125;

    /**
     * Comfort set  service bind failed
     */
    public static final int IPC_MANAGER_COMFORT_SET_SERVICE_BIND_FAILED = LOG_DOG_IPC_LOG + 126;

    /**
     * IPC Manager value not found in map log
     */
    public static final int IPC_MANAGER_VALUE_NOT_FOUND_IN_MAP = LOG_DOG_IPC_LOG + 127;

    /**
     * Phone request log.
     */
    public static final int PHONE_NOTIFYING_INFO_DATA_FOR_CHEROKEE = LOG_DOG_IPC_LOG + 128;

    /**
     * Phone working status log.
     */
    public static final int PHONE_WORKING_STATUS_FOR_CHEROKEE = LOG_DOG_IPC_LOG + 129;

    /**
     * Timer log for G.Cherokee.
     */
    public static final int TIMER_STATUS_CHEROKEE = LOG_DOG_IPC_LOG + 130;

    /**
     * Next processing item type G.Cherokee log.
     */
    public static final int NEXT_PROCESSING_ITEM_TYPE_CHEROKEE = LOG_DOG_IPC_LOG + 131;

    /**
     * Resend data log.
     */
    public static final int RESENDING_DATA = LOG_DOG_IPC_LOG + 132;

    /**
     * Next data type log.
     */
    public static final int NEXT_DATA_TYPE = LOG_DOG_IPC_LOG + 133;

    /**
     * Data not added in queue log
     */
    public static final int NEW_DATA_NOT_ADDED_IN_REQUEST_QUEUE = LOG_DOG_IPC_LOG + 134;

    /**
     * Data not started for process in queue log
     */
    public static final int DATA_NOT_START_PROCESS_IN_REQUEST_QUEUE = LOG_DOG_IPC_LOG + 135;

    /**
     * PHONE_NOTIFYING_INFO_DATA_FOR_MX
     */
    public static final int MESSAGE_RE_FORMATTED_MESSAGE_DATA_MX_PHONE = LOG_DOG_IPC_LOG + 136;

    /**
     * CURRENT_PROCESSING_MESSAGE_DETAILS_MX_PHONE
     */
    public static final int CURRENT_PROCESSING_MESSAGE_DETAILS_MX_PHONE = LOG_DOG_IPC_LOG + 137;

    /**
     * MESSAGE_RE_FORMATTED_MESSAGE_DATA_MX_PHONE
     */
    public static final int INTERACTION_STATUS_SYSTEM_STATE = LOG_DOG_IPC_LOG + 138;

    /**
     * Telematic Request Phone type, phone repetition disabled log.
     */
    public static final int PHONE_REPETITION_DISABLED = LOG_DOG_IPC_LOG + 139;

    /**
     * AUDIO_MODE_SERVICE_CONNECTED
     */
    public static final int AUDIO_MODE_SERVICE_CONNECTED = LOG_DOG_IPC_LOG + 140;

    /**
     * IPC_SRV_AUD_MGR_INIT_AMM_INITIALIZED
     */
    public static final int IPC_SRV_AUD_MGR_INIT_AMM_INITIALIZED = LOG_DOG_IPC_LOG + 142;

    /**
     * IPC_ISM_SERVICE_CONNECTION_SUCCESS
     */
    public static final int IPC_ISM_SERVICE_CONNECTION_SUCCESS = LOG_DOG_IPC_LOG + 143;

    /**
     * IPC_ISM_SERVICE_CONNECTION_FAILED
     */
    public static final int IPC_ISM_SERVICE_CONNECTION_FAILED = LOG_DOG_IPC_LOG + 144;

    /**
     * IPC_ISM_AUDIO_MODE_UNSUBSCRIBE_FAILED
     */
    public static final int IPC_ISM_AUDIO_MODE_UNSUBSCRIBE_FAILED = LOG_DOG_IPC_LOG + 145;

    /**
     * IPC_ISM_AUDIO_MODE_SUBSCRIBE_FAILED
     */
    public static final int IPC_ISM_AUDIO_MODE_SUBSCRIBE_FAILED = LOG_DOG_IPC_LOG + 146;

    /**
     * IPC_ISM_SYSTEM_STATE_UNSUBSCRIBE_FAILED
     */
    public static final int IPC_ISM_SYSTEM_STATE_UNSUBSCRIBE_FAILED = LOG_DOG_IPC_LOG + 147;

    /**
     * IPC_ISM_SYSTEM_STATE_SUBSCRIBE_SUCCESS
     */
    public static final int IPC_ISM_SYSTEM_STATE_SUBSCRIBE_SUCCESS = LOG_DOG_IPC_LOG + 148;

    /**
     * IPC_ISM_SYSTEM_STATE_UNSUBSCRIBE_SUCCESS
     */
    public static final int IPC_ISM_SYSTEM_STATE_UNSUBSCRIBE_SUCCESS = LOG_DOG_IPC_LOG + 149;

    /**
     * IPC_ISM_SYSTEM_STATE_SUBSCRIBE_FAILED
     */
    public static final int IPC_ISM_SYSTEM_STATE_SUBSCRIBE_FAILED = LOG_DOG_IPC_LOG + 150;

    /**
     * IPC_ISM_SSTATE_CHANGE_SUBSCRIBE_SUCCESS
     */
    public static final int IPC_ISM_SSTATE_CHANGE_SUBSCRIBE_SUCCESS = LOG_DOG_IPC_LOG + 151;

    /**
     * IPC_ISM_SSTATE_CHANGE_SUBSCRIBE_FAILED
     */
    public static final int IPC_ISM_SSTATE_CHANGE_SUBSCRIBE_FAILED = LOG_DOG_IPC_LOG + 152;

    /**
     * IPC_ISM_SSTATE_CHANGE_ISM_NULL
     */
    public static final int IPC_ISM_SSTATE_CHANGE_ISM_NULL = LOG_DOG_IPC_LOG + 153;

    /**
     * IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_SUCCESS
     */
    public static final int IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_SUCCESS = LOG_DOG_IPC_LOG + 154;

    /**
     * IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_FAILED
     */
    public static final int IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_FAILED = LOG_DOG_IPC_LOG + 155;

    /**
     * IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_ISM_NULL
     */
    public static final int IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_ISM_NULL = LOG_DOG_IPC_LOG + 156;

    /**
     * REQUEST_QUEUE_CURRENT_DEQUEUE_INFO_MX_EMPTY_MESSAGE_DATA
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_INFO_MX_EMPTY_MESSAGE_DATA = LOG_DOG_IPC_LOG + 157;

    /**
     * REQUEST_QUEUE_CURRENT_DEQUEUE_INFO_MX_MESSAGE_DATA
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_INFO_MX_MESSAGE_DATA =
            LOG_DOG_IPC_LOG + 158;

    /**
     * REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_MX_MESSAGE_DATA
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_AUDIO_MX_MESSAGE_DATA =
            LOG_DOG_IPC_LOG + 159;


    /**
     * Log id for PHONE_REP_PROXI_FAILURE_OCCURED
     */
    public static final int PHONE_REP_PROXI_FAILURE_OCCURED = LOG_DOG_IPC_LOG + 160;


    /**
     * Log id for PHONE_REPETITION_VALUE
     */
    public static final int PHONE_REPETITION_VALUE = LOG_DOG_IPC_LOG + 161;


    /**
     * Log id for DEFAULT_PHONE_REPETITION_VALUE
     */
    public static final int DEFAULT_PHONE_REPETITION_VALUE = LOG_DOG_IPC_LOG + 162;


    /**
     * Log id for PHONE_SERVICE_MISPHONEREPETITION
     */
    public static final int MIS_PHONE_REPETITION = LOG_DOG_IPC_LOG + 163;

    /**
     * REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_MX_MESSAGE_DATA
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_MX_MESSAGE_DATA =
            LOG_DOG_IPC_LOG + 170;

    /**
     * REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_INFO_MX_EMPTY_MESSAGE_DATA
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_PHONE_INFO_MX_EMPTY_MESSAGE_DATA
            = LOG_DOG_IPC_LOG + 171;
    /**
     * Comfort set  service bind success
     */
    public static final int IPC_MANAGER_PERSONAL_ACC_SERVICE_BIND_SUCCESS = LOG_DOG_IPC_LOG + 172;

    /**
     * Comfort set  service bind failed
     */
    public static final int IPC_MANAGER_PERSONAL_ACC_SERVICE_BIND_FAILED = LOG_DOG_IPC_LOG + 173;

    //160 is reserved for o-r1l branch

    /**
     * NOTIFY_AUDIO_CHANGE_STATUS
     */
    public static final int NOTIFY_AUDIO_CHANGE_INVALID_VEHICLE = LOG_DOG_IPC_LOG + 174;

    /**
     * NOTIFY_HU_LOCKED_STATUS
     */
    public static final int NOTIFY_HU_LOCKED_STATUS = LOG_DOG_IPC_LOG + 175;

    /**
     * NOTIFY_AUDIO_OFF_STATUS
     */
    public static final int NOTIFY_AUDIO_OFF_STATUS = LOG_DOG_IPC_LOG + 176;

    /**
     * IPC_AUDIOMODE_MANAGER_NOTIFY_AUDIO_CHANGE_STATUS
     */
    public static final int IPC_AUDIOMODE_MANAGER_NOTIFY_AUDIO_CHANGE_STATUS = LOG_DOG_IPC_LOG + 177;

    /**
     * IPC_AUDIO_MODE_MANAGER_BINDER_SET
     */
    public static final int IPC_AUDIO_MODE_MANAGER_BINDER_SET = LOG_DOG_IPC_LOG + 178;

    /**
     * IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_MANAGER_NULL
     */
    public static final int IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_MANAGER_NULL
            = LOG_DOG_IPC_LOG + 179;

    /**
     * IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_MANAGER_REGISTER_MUTE_LISTENER_SUCCESS
     */
    public static final int IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_MANAGER_REGISTER_MUTE_LISTENER_SUCCESS
            = LOG_DOG_IPC_LOG + 180;

    /**
     * IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_BINDER_NULL
     */
    public static final int IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_BINDER_NULL
            = LOG_DOG_IPC_LOG + 181;

    /**
     * FRAMEWORK_SRV_REBOOT_RECEIVED
     */
    public static final int FRAMEWORK_SRV_REBOOT_RECEIVED
            = LOG_DOG_IPC_LOG + 182;

    /**
     * POPUP_SERVICE_CONNECTED
     */
    public static final int POPUP_SERVICE_CONNECTED
            = LOG_DOG_IPC_LOG + 183;

    /**
     * IPC Telematic Set Status
     */
    public static final int IPC_FORMATTER_SET_STATUS
            = LOG_DOG_IPC_LOG + 184;

    /**
     * IPC_FORMATTER_SET_STATUS_VEHICLE_MODEL_NAME
     */
    public static final int IPC_FORMATTER_SET_STATUS_VEHICLE_MODEL_NAME
            = LOG_DOG_IPC_LOG + 185;

    /**
     * IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED
     */
    public static final int IPC_FORMATTER_SET_STATUS_TEL_ACK_NOT_RECEIVED
            = LOG_DOG_IPC_LOG + 186;

    /**
     * IPC_FORMATTER_SET_STATUS_LIST_DATA_VEHICLE_MODEL_NAME
     */
    public static final int IPC_FORMATTER_SET_STATUS_LIST_DATA_VEHICLE_MODEL_NAME
            = LOG_DOG_IPC_LOG + 187;

    /**
     * IPC_FORMATTER_SET_STATUS_LIST_DATA_REQ_TYPE
     */
    public static final int IPC_FORMATTER_SET_STATUS_LIST_DATA_REQ_TYPE
            = LOG_DOG_IPC_LOG + 188;

    /**
     * IPC_FORMATTER_SET_STATUS_LIST_DATA_REQ_TYPE
     */
    public static final int IPC_FORMATTER_SET_STATUS_LIST_DATA_LENGTH
            = LOG_DOG_IPC_LOG + 189;

    /**
     * IPC_FORMATTER_SET_SETTING_CMD_NON_RECEPTION_SIGNAL
     */
    public static final int IPC_FORMATTER_SET_SETTING_CMD_NON_RECEPTION_SIGNAL
            = LOG_DOG_IPC_LOG + 190;

    /**
     * IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_SETUP_ACK
     */
    public static final int IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_SETUP_ACK
            = LOG_DOG_IPC_LOG + 191;

    /**
     * IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_RECEPTION_COUNT
     */
    public static final int IPC_FORMATTER_SET_SETTING_CMD_TELEMATIC_RECEPTION_COUNT
            = LOG_DOG_IPC_LOG + 192;

    /**
     * IPC_FORMATTER_NOTIFY_TEL_SETUP_CHANGE
     */
    public static final int IPC_FORMATTER_NOTIFY_TEL_SETUP_CHANGE
            = LOG_DOG_IPC_LOG + 193;

    /**
     * IPC_FORMATTER_NOTIFY_STATUS
     */
    public static final int IPC_FORMATTER_NOTIFY_STATUS
            = LOG_DOG_IPC_LOG + 194;

    /**
     * IPC_TEL_REQ_MAN_NOTIFY_STATUS
     */
    public static final int IPC_TEL_REQ_MAN_NOTIFY_STATUS
            = LOG_DOG_IPC_LOG + 195;

    /**
     * IPC_TEL_REQ_MAN_NOTIFY_STATUS_HANDLE_NULL
     */
    public static final int IPC_TEL_REQ_MAN_NOTIFY_STATUS_HANDLE_NULL
            = LOG_DOG_IPC_LOG + 196;

    /**
     * IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS
     */
    public static final int IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS
            = LOG_DOG_IPC_LOG + 197;

    /**
     * IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS_HANDLE_NULL
     */
    public static final int IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS_HANDLE_NULL
            = LOG_DOG_IPC_LOG + 198;

    /**
     * IPC_MANAGER_COMFORT_SET_SERVICE_GET_VALUE_ERROR
     */
    public static final int IPC_MANAGER_COMFORT_SET_SERVICE_GET_VALUE_ERROR
            = LOG_DOG_IPC_LOG + 199;

    /**
     * IPC_MANAGER_COMFORT_SET_SERVICE_GET_VALUES
     */
    public static final int IPC_MANAGER_COMFORT_SET_SERVICE_GET_VALUES
            = LOG_DOG_IPC_LOG + 200;

    /**
     * IPC_MANAGER_PERSONAL_ACC_SERVICE_GET_VALUE_ERROR
     */
    public static final int IPC_MANAGER_PERSONAL_ACC_SERVICE_GET_VALUE_ERROR
            = LOG_DOG_IPC_LOG + 201;

    /**
     * IPC_PERSONAL_ACC_SERVICE_GET_VALUES
     */
    public static final int IPC_PERSONAL_ACC_SERVICE_GET_VALUES
            = LOG_DOG_IPC_LOG + 202;

    /**
     * IPC_MANAGER_SYSTEM_SETTING_SERVICE_GET_VALUE_ERROR
     */
    public static final int IPC_MANAGER_SYSTEM_SETTING_SERVICE_GET_VALUE_ERROR
            = LOG_DOG_IPC_LOG + 203;

    /**
     * IPC_SYSTEM_SETTING_SERVICE_GET_VALUES
     */
    public static final int IPC_MANAGER_SYSTEM_SETTING_SERVICE_GET_VALUES
            = LOG_DOG_IPC_LOG + 204;

    /**
     * IPC_SYSTEM_SETTING_SERVICE_GET_VALUES remoteCallback
     */
    public static final int IPC_TEL_REQ_MAN_NOTIFY_STATUS_REMOTE_CALLBACK_COUNT
            = LOG_DOG_IPC_LOG + 205;

    /**
     * log id MESSAGE_PROCCESSOR_BLOCKED_STATE_NOTIFIED
     */
    public static final int MESSAGE_PROCCESSOR_BLOCKED_STATE_NOTIFIED
            = LOG_DOG_IPC_LOG + 206;

    /**
     * log id BLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET
     */
    public static final int BLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET
            = LOG_DOG_IPC_LOG + 207;

    /**
     * log id MUTE_REQ_NOT_AVAILABLE
     */
    public static final int MUTE_REQ_NOT_AVAILABLE
            = LOG_DOG_IPC_LOG + 208;

    /**
     * log id SEND_MUTE_REQ
     */
    public static final int SEND_MUTE_REQ
            = LOG_DOG_IPC_LOG + 209;

    /**
     * log id MESSAGE_PROCCESSOR_UNBLOCKED_STATE_NOTIFIED
     */
    public static final int MESSAGE_PROCCESSOR_UNBLOCKED_STATE_NOTIFIED
            = LOG_DOG_IPC_LOG + 210;

    /**
     * log id INITIATE_SENDING_PROCESSING_IS_TRUE
     */
    public static final int INITIATE_SENDING_PROCESSING_IS_TRUE
            = LOG_DOG_IPC_LOG + 211;

    /**
     * log id PRIORITY_DATA_ACTIVE
     */
    public static final int PRIORITY_DATA_ACTIVE
            = LOG_DOG_IPC_LOG + 212;

    /**
     * log id BLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET
     */
    public static final int UNBLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET
            = LOG_DOG_IPC_LOG + 213;


    /**
     * IPC META_DATA_NOTIFY log id
     */
    public static final int META_DATA_NOTIFY
            = LOG_DOG_IPC_LOG + 214;

    /**
     * IPC PROCESSING_TELEMATIC_META_DATA log id
     */
    public static final int PROCESSING_TELEMATIC_META_DATA
            = LOG_DOG_IPC_LOG + 215;

    /**
     * IPC META_DATA_MANAGER_INFO_CODE log id
     */
    public static final int META_DATA_MANAGER_INFO_CODE
            = LOG_DOG_IPC_LOG + 216;

    /**
     * IPC META_DATA_PREPARE_FM_REQ log id
     */
    public static final int META_DATA_PREPARE_FM_REQ
            = LOG_DOG_IPC_LOG + 217;

    /**
     * IPC META_DATA_RADIO_OR_DLS_TEXT log id
     */
    public static final int META_DATA_RADIO_OR_DLS_TEXT
            = LOG_DOG_IPC_LOG + 218;

    /**
     * IPC META_DATA_PREPARE_DAB_REQ log id
     */
    public static final int META_DATA_PREPARE_DAB_REQ
            = LOG_DOG_IPC_LOG + 219;

    /**
     * IPC META_DATA_PREPARE_DAB_REQ log id
     */
    public static final int META_DATA_PREPARE_OTHER_REQ
            = LOG_DOG_IPC_LOG + 220;

    /**
     * IPC META_DATA_PREPARE_DAB_REQ_SIZE log id
     */
    public static final int META_DATA_PREPARE_DAB_REQ_SIZE
            = LOG_DOG_IPC_LOG + 221;

    /**
     * IPC META_DATA_PREPARE_DAB_REQ log id
     */
    public static final int META_DATA_REQUEST_LIST_SIZE
            = LOG_DOG_IPC_LOG + 222;

    /**
     * IPC SEND_NEXT_META_DATA log id
     */
    public static final int SEND_NEXT_META_DATA
            = LOG_DOG_IPC_LOG + 223;

    /**
     * IPC SEND_TELEMATIC_CPU_MSG_REQ log id
     */
    public static final int SEND_TELEMATIC_CPU_MSG_REQ
            = LOG_DOG_IPC_LOG + 224;

    /**
     * IPC NAVIGATION_NOTIFYING_DATA_DISCARDED log id
     */
    public static final int NAVIGATION_NOTIFYING_DATA_DISCARDED
            = LOG_DOG_IPC_LOG + 225;

    /**
     * IPC PHONE_STATUS_NOTIFYING_DATA_DISCARDED log id
     */
    public static final int PHONE_STATUS_NOTIFYING_DATA_DISCARDED
            = LOG_DOG_IPC_LOG + 226;

    /**
     * IPC PHONE_BROWSING_STATUS_NOTIFYING_DATA_DISCARDED log id
     */
    public static final int PHONE_BROWSING_STATUS_NOTIFYING_DATA_DISCARDED
            = LOG_DOG_IPC_LOG + 227;

    /**
     * IPC NAVIGATION_DATA_DISCARDED log id
     */
    public static final int NAVIGATION_DATA_DISCARDED
            = LOG_DOG_IPC_LOG + 228;
    /**
     * IPC SYSTEM_STATE_NOTIFICATION log id
     */
    public static final int SYSTEM_STATE_NOTIFICATION = LOG_DOG_IPC_LOG + 229;

    /**
     * IPC_APP_START_RECEIVED log id
     */
    public static final int IPC_APP_START_RECEIVED = LOG_DOG_IPC_LOG + 230;

    /**
     * IPC_APP_RESUME_RECEIVED log id
     */
    public static final int IPC_APP_RESUME_RECEIVED = LOG_DOG_IPC_LOG + 231;

    /**
     * IPC_APP_RE_START_RECEIVED log id
     */
    public static final int IPC_APP_RE_START_RECEIVED = LOG_DOG_IPC_LOG + 232;

    /**
     * IPC VEHICLE_PWR_MANAGER_APP_START_RECEIVED mVehiclePwrServiceListener
     */
    public static final int VEHICLE_PWR_SERVICE_LISTER_VALUE = LOG_DOG_IPC_LOG + 233;
    /**
     * IPC NOTIFY_AUDIO_OFF_IDLE_STATUS log id
     */
    public static final int NOTIFY_AUDIO_OFF_IDLE_STATUS = LOG_DOG_IPC_LOG + 234;

    /**
     * IPC NOTIFY_AUDIO_OFF_RECOVERED_STATUS log id
     */
    public static final int NOTIFY_AUDIO_OFF_RECOVERED_STATUS = LOG_DOG_IPC_LOG + 235;

    /**
     * IPC SYSTEM_STATE_ANTITHEFT_CALLBACK log id
     */
    public static final int SYSTEM_STATE_ANTITHEFT_CALLBACK = LOG_DOG_IPC_LOG + 236;

    /**
     * IPC NOTIFY_HU_LOCKED_RECOVERED_STATUS log id
     */
    public static final int NOTIFY_HU_LOCKED_RECOVERED_STATUS = LOG_DOG_IPC_LOG + 237;

    /**
     * IPC SET_ISM_MANAGER_BINDER log id
     */
    public static final int SET_ISM_MANAGER_BINDER = LOG_DOG_IPC_LOG + 238;

    /**
     * IPC SET_ISM_MANAGER_BINDER_SUCCESSFUL log id
     */
    public static final int SET_ISM_MANAGER_BINDER_SUCCESSFUL = LOG_DOG_IPC_LOG + 239;

    /**
     * IPC IPC_ISM_MANAGER_ONSERVICE_CONNECTED log id
     */
    public static final int IPC_ISM_MANAGER_ONSERVICE_CONNECTED = LOG_DOG_IPC_LOG + 240;

    /**
     * IPC IPC_ISM_MANAGER_ONSERVICE_DISCONNECTED log id
     */
    public static final int IPC_ISM_MANAGER_ONSERVICE_DISCONNECTED = LOG_DOG_IPC_LOG + 241;

    /**
     * IPC AUDIO_MANAGER_MUTE_STATE_CALLBACK_RECEIVED log id
     */
    public static final int AUDIO_MANAGER_MUTE_STATE_CALLBACK_RECEIVED = LOG_DOG_IPC_LOG + 242;

    /**
     * IPC AUDIO_MANAGER_MUTE_STATE_ON_RECEIVED log id
     */
    public static final int AUDIO_MANAGER_MUTE_STATE_ON_RECEIVED = LOG_DOG_IPC_LOG + 243;

    /**
     * IPC AUDIO_MANAGER_MUTE_STATE_RECOVERED log id
     */
    public static final int AUDIO_MANAGER_MUTE_STATE_RECOVERED = LOG_DOG_IPC_LOG + 244;

    /**
     * IPC MESSAGE_PROCESSOR_ENQUEUE_REQ_ADDED_MSG_TO_QUEUE_ONLY log id
     */
    public static final int MESSAGE_PROCESSOR_ENQUEUE_REQ_ADDED_MSG_TO_QUEUE_ONLY = LOG_DOG_IPC_LOG + 245;

    /**
     * IPC MESSAGE_PROCESSOR_ENQUEUE_REQ_ALL_STATUS log id
     */
    public static final int MESSAGE_PROCESSOR_ENQUEUE_REQ_ALL_STATUS = LOG_DOG_IPC_LOG + 246;

    /**
     * IPC PRIORITY_DATA_HANDLER_UNBLOCKED_STATUS log id
     */
    public static final int PRIORITY_DATA_HANDLER_UNBLOCKED_STATUS = LOG_DOG_IPC_LOG + 247;

    /**
     * IPC PRIORITY_DATA_HANDLER_BLOCKED_STATUS log id
     */
    public static final int PRIORITY_DATA_HANDLER_BLOCKED_STATUS = LOG_DOG_IPC_LOG + 248;

    /**
     * IPC PRIORITY_DATA_HANDLER_UNBLOCKED_STATUS_TYPE log id
     */
    public static final int PRIORITY_DATA_HANDLER_UNBLOCKED_STATUS_TYPE = LOG_DOG_IPC_LOG + 249;

    /**
     * IPC PRIORITY_DATA_HANDLER_BLOCKED_STATUS_TYPE log id
     */
    public static final int PRIORITY_DATA_HANDLER_BLOCKED_STATUS_TYPE = LOG_DOG_IPC_LOG + 250;

    /**
     * IPC PRIORITY_DATA_HANDLER_RELEASE_AUDIO_OFF log id
     */
    public static final int PRIORITY_DATA_HANDLER_RELEASE_AUDIO_OFF = LOG_DOG_IPC_LOG + 251;

    /**
     * IPC PRIORITY_DATA_HANDLER_RELEASE_HU_LOCKED log id
     */
    public static final int PRIORITY_DATA_HANDLER_RELEASE_HU_LOCKED = LOG_DOG_IPC_LOG + 252;

    /**
     * IPC PRIORITY_DATA_HANDLER_RELEASE_AUDIO_MUTE log id
     */
    public static final int PRIORITY_DATA_HANDLER_RELEASE_AUDIO_MUTE = LOG_DOG_IPC_LOG + 253;

    /**
     * IPC TIMER_STATUS_VCPU log id
     */
    public static final int TIMER_STATUS_VCPU = LOG_DOG_IPC_LOG + 254;

    /**
     * IPC REQUEST_QUEUE_MANAGER_CLEAR_REQUEST_QUEUE_DONE log id
     */
    public static final int REQUEST_QUEUE_MANAGER_CLEAR_REQUEST_QUEUE_DONE = LOG_DOG_IPC_LOG + 255;

    /**
     * IPC IPC_APP_STOP_RECEIVED log id
     */
    public static final int IPC_APP_STOP_RECEIVED = LOG_DOG_IPC_LOG + 256;

    /**
     * IPC RESET_CALLED_FROM_APP_STOP log id
     */
    public static final int RESET_CALLED_FROM_APP_STOP = LOG_DOG_IPC_LOG + 257;

    /**
     * IPC IPC_APP_STOP_RECEIVED_CLEAR_QUEUE log id
     */
    public static final int IPC_APP_STOP_RECEIVED_CLEAR_QUEUE = LOG_DOG_IPC_LOG + 258;

    /**
     * IPC_FORMATTER_CYCLIC_TIMER_ON_STOP_CALLED
     */
    public static final int IPC_FORMATTER_CYCLIC_TIMER_ON_STOP_CALLED = LOG_DOG_IPC_LOG + 259;

    /**
     * IPC Telematic Set Status
     */
    public static final int IPC_FORMATTER_SET_STATUS_KIND_NOT_HANDLED
            = LOG_DOG_IPC_LOG + 260;

    /**
     * IPC Telematic Set Status
     */
    public static final int IPC_FORMATTER_SET_STATUS_CAR_LINE_NOT_HANDLED
            = LOG_DOG_IPC_LOG + 261;

    /**
     * Message processor next message status log.
     */
    public static final int NEXT_MESSAGE_PROCESS_NOT_INITIATED = LOG_DOG_IPC_LOG + 262;

    /**
     * Request queue size log.
     */
    public static final int REQUEST_QUEUE_SIZE = LOG_DOG_IPC_LOG + 263;


    /**
     * IPC trimmed data
     */
    public static final int IPC_REQUEST_DATA_MGR_TRIMMED_DATA
            = LOG_DOG_IPC_LOG + 264;
    /**
     * IPC_ISM_EA_STATE_CHANGE_SUBSCRIBE_SUCCESS log
     */
    public static final int IPC_ISM_EA_STATE_CHANGE_SUBSCRIBE_SUCCESS = LOG_DOG_IPC_LOG + 265;

    /**
     * IPC_ISM_EA_STATE_CHANGE_SUBSCRIBE_FAIL log
     */
    public static final int IPC_ISM_EA_STATE_CHANGE_SUBSCRIBE_FAIL = LOG_DOG_IPC_LOG + 266;

    /**
     * IPC_ISM_EA_STATE_CHANGE_UNSUBSCRIBE_SUCCESS log
     */
    public static final int IPC_ISM_EA_STATE_CHANGE_UNSUBSCRIBE_SUCCESS = LOG_DOG_IPC_LOG + 267;

    /**
     * IPC_ISM_EA_STATE_CHANGE_UNSUBSCRIBE_FAIL log
     */
    public static final int IPC_ISM_EA_STATE_CHANGE_UNSUBSCRIBE_FAIL = LOG_DOG_IPC_LOG + 268;

    /**
     * IPC_ISM_EA_STATE_CHANGE_RECEIVED log
     */
    public static final int IPC_ISM_EA_STATE_CHANGE_RECEIVED = LOG_DOG_IPC_LOG + 269;

    /**
     * IPC_NOTIFY_EA_CALL_STATE log
     */
    public static final int IPC_NOTIFY_EA_CALL_STATE = LOG_DOG_IPC_LOG + 270;

    /**
     * IPC_NOTIFY_NON_EA_CALL_STATE log
     */
    public static final int IPC_NOTIFY_NON_EA_CALL_STATE = LOG_DOG_IPC_LOG + 271;

    /**
     * IPC_MSG_PROCESSOR_EA_CALL_NOTIOFIED log
     */
    public static final int IPC_MSG_PROCESSOR_EA_CALL_NOTIOFIED = LOG_DOG_IPC_LOG + 272;

    /**
     * IPC_MSG_PROCESSOR_EA_CALL_NOTIOFIED log
     */
    public static final int IPC_MSG_PROCESSOR_NON_EA_CALL_NOTIOFIED = LOG_DOG_IPC_LOG + 273;

    /**
     * IPC IPC_META_DATA_DISCARDED log
     */
    public static final int IPC_META_DATA_DISCARDED = LOG_DOG_IPC_LOG + 274;

    /**
     * IPC_FORMATTER_FIRST_DATA_RECEIVED_TEL_ACK
     */
    public static final int IPC_FORMATTER_FIRST_DATA_RECEIVED_TEL_ACK = LOG_DOG_IPC_LOG + 275;

    /**
     * Log id for AUDIO_REP_PROXI_FAILURE_OCCURED
     */
    public static final int AUDIO_REP_PROXI_FAILURE_OCCURED = LOG_DOG_IPC_LOG + 276;


    /**
     * Log id for AUDIO_REPETITION_VALUE
     */
    public static final int AUDIO_REPETITION_VALUE = LOG_DOG_IPC_LOG + 277;


    /**
     * Log id for DEFAULT_AUDIO_REPETITION_VALUE
     */
    public static final int DEFAULT_AUDIO_REPETITION_VALUE = LOG_DOG_IPC_LOG + 278;

    /**
     * Log id for IS_AUDIO_REPETITION
     */
    public static final int IS_AUDIO_REPETITION = LOG_DOG_IPC_LOG + 279;


    /**
     * Log id for STEERING_WHEEL_CONTROL_PROXI_FAILURE_OCCURED
     */
    public static final int STEERING_WHEEL_CONTROL_PROXI_FAILURE_OCCURED = LOG_DOG_IPC_LOG + 280;

    /**
     * Log id for STEERING_WHEEL_CONTROL_PROXI_VALUE
     */
    public static final int STEERING_WHEEL_CONTROL_PROXI_VALUE = LOG_DOG_IPC_LOG + 281;

    /**
     * IPC_PHONE_REP_CLEAR_CMD_INVALID_VEHICLE_MODEL log
     */
    public static final int IPC_PHONE_REP_CLEAR_CMD_INVALID_VEHICLE_MODEL = LOG_DOG_IPC_LOG + 282;


    /**
     * IPC_PHONE_REP_CLEAR_CMD_ADDED_IN_QUEUE log
     */
    public static final int IPC_PHONE_REP_CLEAR_CMD_ADDED_IN_QUEUE = LOG_DOG_IPC_LOG + 283;


    /**
     * Log id for STATUS_LISTENER
     */
    public static final int SUBSCRIBE_STATUS_LISTENER = LOG_DOG_IPC_LOG + 284;

    /**
     * Log id for UNSUBSCRIBE_STATUS_LISTENER
     */
    public static final int UNSUBSCRIBE_STATUS_LISTENER = LOG_DOG_IPC_LOG + 285;

    /**
     * Log id for NOTIFY_STATUS
     */
    public static final int NOTIFY_STATUS = LOG_DOG_IPC_LOG + 286;

    /**
     * Log id for PHONE_DISP_MNGR_NOTIFY_STATUS
     */
    public static final int PHONE_DISP_MNGR_NOTIFY_STATUS = LOG_DOG_IPC_LOG + 287;

    /**
     * Log id for IPC_MANAGER_GET_STATUS_KIND_VALUE
     */
    public static final int IPC_MANAGER_GET_STATUS_KIND_AND_VALUE = LOG_DOG_IPC_LOG + 288;

    /**
     * Log id for NORMAL_RVC_BIND_NORMAL_RVC
     */
    public static final int NORMAL_RVC_BIND_NORMAL_RVC = LOG_DOG_IPC_LOG + 289;

    /**
     * Log id for NORMAL_RVC_ON_SERVICE_CONNECTED
     */
    public static final int NORMAL_RVC_ON_SERVICE_CONNECTED = LOG_DOG_IPC_LOG + 290;

    /**
     * Log id for NORMAL_RVC_ON_SERVICE_DISCONNECTED
     */
    public static final int NORMAL_RVC_ON_SERVICE_DISCONNECTED = LOG_DOG_IPC_LOG + 291;

    /**
     * Log id for NORMAL_RVC_GUID_LINES_VALUE
     */
    public static final int NORMAL_RVC_GUID_LINES_VALUE = LOG_DOG_IPC_LOG + 292;

    /**
     * IPC_NOTIFY_ALL_STATUS_RM_EXCEPTION
     */
    public static final int IPC_NOTIFY_ALL_STATUS_RM_EXCEPTION = LOG_DOG_IPC_LOG + 293;

    /**
     * IPC_NOTIFY_ALL_STATUS_RM_EXCEPTION
     */
    public static final int IPC_NOTIFY_ALL_STATUS_NULL_EXCEPTION
            = LOG_DOG_IPC_LOG + 294;

    /**
     * IPC_NOTIFY_ALL_STATUS_RM_EXCEPTION
     */
    public static final int IPC_NOTIFY_STATUS_RM_EXCEPTION
            = LOG_DOG_IPC_LOG + 295;

    /**
     * IPC_NOTIFY_ALL_STATUS_RM_EXCEPTION
     */
    public static final int IPC_NOTIFY_STATUS_NULL_EXCEPTION
            = LOG_DOG_IPC_LOG + 296;

    /**
     * IPC IPC_CPU_COM_INSTANCE_NULL log id
     */
    public static final int IPC_CPU_COM_INSTANCE_NULL = LOG_DOG_IPC_LOG + 297;

    /**
     * IPC IPC_MSG_PROCESS_APP_RESUME_CALLED log id
     */
    public static final int IPC_MSG_PROCESS_APP_RESUME_CALLED = LOG_DOG_IPC_LOG + 298;

    /**
     * IPC IPC_APP_RESUME_RECEIVED_VCPU_COM_STARTED log id
     */
    public static final int IPC_APP_RESUME_RECEIVED_VCPU_COM_STARTED = LOG_DOG_IPC_LOG + 299;

    /**
     * Log id for NORMAL_RVC_GUID_LINES_REMOTE_EXCEPTION
     */
    public static final int NORMAL_RVC_GUID_LINES_REMOTE_EXCEPTION = LOG_DOG_IPC_LOG + 300;


    /**
     * META_DATA_TAFFIC_ANNOUNCEMENT_NOTIFY log id
     */
    public static final int META_DATA_TAFFIC_ANNOUNCEMENT_NOTIFY
            = LOG_DOG_IPC_LOG + 301;

    /**
     * IPC SEEKING_IS_ENABLED log id
     */
    public static final int IPC_SEEKING_IS_ENABLED = LOG_DOG_IPC_LOG + 302;

    /**
     * Telematic Request Nav Turn by turn type, Navigation repetition disabled log.
     */
    public static final int NAVIGATION_REPETITION_DISABLED = LOG_DOG_IPC_LOG + 303;

    /**
     * Log id for RAIN_SENSOR_ADDED_IN_TELEMATIC_1
     */
    public static final int RAIN_SENSOR_ADDED_IN_TELEMATIC_1 = LOG_DOG_IPC_LOG + 304;

    /**
     * Log id for RAIN_SENSOR_ADDED_IN_TELEMATIC_2
     */
    public static final int RAIN_SENSOR_ADDED_IN_TELEMATIC_2 = LOG_DOG_IPC_LOG + 305;

    /**
     * variable which hold the id for IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON
     */
    public static final int IPC_FORMATTER_GET_RESPONSE_AFTER_IGN_ON = LOG_DOG_IPC_LOG + 306;

    /**
     * variable which hold the id for IPC_FORMATTER_SEND_REQUEST_AFTER_IGN_ON
     */
    public static final int IPC_FORMATTER_SEND_REQUEST_AFTER_IGN_ON = LOG_DOG_IPC_LOG + 307;

    /**
     * variable which hold the id for IPC_MANAGER_BINDER_HANDLER_NULL
     */
    public static final int IPC_MANAGER_BINDER_HANDLER_NULL = LOG_DOG_IPC_LOG + 308;

    /**
     * variable which hold the id for IPC_FORMATTER_TEL_STATUS_ACK_NO_ACK_REQUIRED_REQ_INVALID
     */
    public static final int IPC_FORMATTER_TEL_STATUS_ACK_NO_ACK_REQUIRED_REQ_INVALID
            = LOG_DOG_IPC_LOG + 309;


    /**
     * Logdog id MESSAGE_PROCESSOR_HANDLE_NAVIGATION.
     */
    public static final int MESSAGE_PROCESSOR_HANDLE_NAVIGATION = LOG_DOG_IPC_LOG + 311;

    /**
     * Logdog id MESSAGE_PROCESSOR_HANDLE_NAVIGATION_NO_PENDING_REQ.
     */
    public static final int MESSAGE_PROCESSOR_HANDLE_NAVIGATION_NO_PENDING_REQ = LOG_DOG_IPC_LOG
            + 312;

    /**
     * Logdog id MESSAGE_PROCESSOR_HANDLE_NAVIGATION_NO_PENDING_REQ.
     */
    public static final int NAVIGATION_MGR_GEN3_DATA_DISCARDED = LOG_DOG_IPC_LOG
            + 313;

    /**
     * Next processing item type .
     */
    public static final int NEXT_REQUEST_TYPE = LOG_DOG_IPC_LOG + 314;

    /**
     * Logdog id NOTIFYING_PHONE_POPUP_SETTING.
     */
    public static final int NOTIFYING_PHONE_POPUP_SETTING = LOG_DOG_IPC_LOG + 315;

    /**
     * Logdog id TIMER_STATUS_GEN3_MODEL.
     */
    public static final int TIMER_STATUS_GEN3_MODEL = LOG_DOG_IPC_LOG + 316;

    /**
     * variable which hold the id for IPC_MANAGER_TBM_SERVICE_BIND_SUCCESS
     */
    public static final int IPC_MANAGER_TBM_SERVICE_BIND_SUCCESS = LOG_DOG_IPC_LOG + 317;

    /**
     * variable which hold the id for IPC_MANAGER_TBM_SERVICE_BIND_FAILED
     */
    public static final int IPC_MANAGER_TBM_SERVICE_BIND_FAILED = LOG_DOG_IPC_LOG + 318;

    /**
     * variable which hold the id for IPC_MANAGER_TBM_SERVICE_WIFI_STS_ON
     */
    public static final int IPC_MANAGER_TBM_SERVICE_WIFI_STS_ON  = LOG_DOG_IPC_LOG + 319;

    /**
     * variable which hold the id for IPC_MANAGER_TBM_SERVICE_WIFI_STS_OFF
     */
    public static final int IPC_MANAGER_TBM_SERVICE_WIFI_STS_OFF  = LOG_DOG_IPC_LOG + 320;

    /**
     * variable which hold the id for IPC_MANAGER_TBM_SERVICE_INSTANCE_NULL
     */
    public static final int IPC_MANAGER_TBM_SERVICE_INSTANCE_NULL  = LOG_DOG_IPC_LOG + 321;

    /**
     * variable which hold the id for IPC_FORMATTER_SEND_ONLY_SIGNAL_SAVED
     */
    public static final int IPC_FORMATTER_SEND_ONLY_SIGNAL_SAVED = LOG_DOG_IPC_LOG + 322;

    /**
     * variable which hold the id for IPC_FORMATTER_GET_SEND_ONLY_SIGNAL_CALLED
     */
    public static final int IPC_FORMATTER_GET_SEND_ONLY_SIGNAL_CALLED = LOG_DOG_IPC_LOG + 323;

    /**
     * variable which hold the id for IPC_FORMATTER_SEND_ONLY_SIGNAL_CHECK_RESULT
     */
    public static final int IPC_FORMATTER_SEND_ONLY_SIGNAL_CHECK_RESULT = LOG_DOG_IPC_LOG + 324;

    /**
     * variable which hold the id for UTIL_RESOURCE_STRING_NO_SUCH_FIELD_ERROR
     */
    public static final int UTIL_RESOURCE_STRING_NO_SUCH_FIELD_ERROR = LOG_DOG_IPC_LOG + 325;

    /**
     * variable which hold the id for IGNITION_STATUS
     */
    public static final int IGNITION_STATUS = LOG_DOG_IPC_LOG + 326;

    /**
     * variable which hold the id for AUDIO_IS_CALL_ONGOING_ENTRY
     */
    public static final int AUDIO_IS_CALL_ONGOING_ENTRY = LOG_DOG_IPC_LOG + 327;

    /**
     * variable which hold the id for AUDIO_IS_CALL_ONGOING_MX_WL
     */
    public static final int AUDIO_IS_CALL_ONGOING_MX_WL = LOG_DOG_IPC_LOG + 328;

    /**
     * variable which hold the id for AUDIO_IS_CALL_ONGOING_ACTIVE
     */
    public static final int AUDIO_IS_CALL_ONGOING_ACTIVE = LOG_DOG_IPC_LOG + 329;
    /**
     * variable which hold IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED
     */
    public static final int IPC_FORMATTER_SET_STATUS_LIST_DATA_TEL_ACK_NOT_RECEIVED = LOG_DOG_IPC_LOG + 330;

    /**
     * variable which hold IPC_FORMATTER_SET_SETTING_LIST_DATA
     */
    public static final int IPC_FORMATTER_SET_SETTING_LIST_DATA = LOG_DOG_IPC_LOG + 331;

    /**
     * variable which hold IPC_FORMATTER_SET_SETTING_LIST_DATA_WL
     */
    public static final int IPC_FORMATTER_SET_SETTING_LIST_DATA_WL = LOG_DOG_IPC_LOG + 332;

    /**
     * variable which hold CPU_COM_MESSAGE_RECEIVED_DATA
     */
    public static final int CPU_COM_MESSAGE_RECEIVED_DATA = LOG_DOG_IPC_LOG + 333;

    /**
     * variable which hold IPC_FORMATTER_LANGUAGE_INVALID_RANGE
     */
    public static final int IPC_FORMATTER_LANGUAGE_INVALID_RANGE = LOG_DOG_IPC_LOG + 334;

    /**
     * variable which hold IPC_FORMATTER_LANGUAGE_INVALID_RANGE_LIST_DATA
     */
    public static final int IPC_FORMATTER_LANGUAGE_INVALID_RANGE_LIST_DATA = LOG_DOG_IPC_LOG + 335;

    /**
     * variable which hold the id for TELEMATIC_NAVIGATION_TURN_BY_TURN_DUV
     */
    public static final int TELEMATIC_NAVIGATION_TURN_BY_TURN_DUV =  LOG_DOG_IPC_LOG + 336;

    /**
     * variable which hold the id for TELEMATIC_NAVIGATION_TURN_BY_TURN
     */
    public static final int TELEMATIC_NAVIGATION_TURN_BY_TURN =  LOG_DOG_IPC_LOG + 337;

    /**
     * variable which hold the id for TELEMATIC_LANE_GUIDANCE
     */
    public static final int TELEMATIC_LANE_GUIDANCE =  LOG_DOG_IPC_LOG + 338;

    /**
     * variable which hold the id for NAVIGATION_TBT_DUV_PERPARE_ENTRY
     */
    public static final int NAVIGATION_TBT_DUV_PERPARE_ENTRY =  LOG_DOG_IPC_LOG + 339;

    /**
     * variable which hold the id for NAVIGATION_TBT_DUV_PERPARE_EXIT
     */
    public static final int NAVIGATION_TBT_DUV_PERPARE_EXIT =  LOG_DOG_IPC_LOG + 340;

    /**
     * variable which hold the id for LANEGUIDANCE_DUV_PERPARE_ENTRY
     */
    public static final int LANEGUIDANCE_DUV_PERPARE_ENTRY =  LOG_DOG_IPC_LOG + 341;


    /**
     * variable which hold the id for LANEGUIDANCE_DUV_PERPARE_EXIT
     */
    public static final int LANEGUIDANCE_DUV_PERPARE_EXIT =  LOG_DOG_IPC_LOG + 342;


    /**
     * variable which hold the id for TBT_INFO_DUV_PERPARE_ENTRY
     */
    public static final int TBT_INFO_DUV_PERPARE_ENTRY =  LOG_DOG_IPC_LOG + 343;

    /**
     * variable which hold the id for TBT_INFO_DUV_PERPARE_EXIT
     */
    public static final int TBT_INFO_DUV_PERPARE_EXIT =  LOG_DOG_IPC_LOG + 344;

    /**
     * variable which hold the id for TELEMATIC_TBT_INFO_REQ_DUV
     */
    public static final int TELEMATIC_TBT_INFO_REQ_DUV =  LOG_DOG_IPC_LOG + 345;

    /**
     * variable which hold  IPC_MANAGER_VEHICLE_SERVICE_GET_VALUES
     */
    public static final int IPC_MANAGER_VEHICLE_SERVICE_GET_VALUES = LOG_DOG_IPC_LOG + 346;

    /**
     * variable which hold  IPC_MANAGER_WORKING_STATUS
     */
    public static final int IPC_MANAGER_WORKING_STATUS = LOG_DOG_IPC_LOG + 347;

    /**
     * variable which hold IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA
     */
    public static final int IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA = LOG_DOG_IPC_LOG + 348;


    /**
     * variable which hold  IPC_MANAGER_CHANGE_REQ_PACK_NAME
     */
    public static final int IPC_MANAGER_CHANGE_REQ_PACK_NAME = LOG_DOG_IPC_LOG + 349;

    /**
     * variable which hold  IPC_MANAGER_ALL_KIND_SUB_API_DETAILS
     */
    public static final int IPC_MANAGER_ALL_KIND_SUB_API_DETAILS = LOG_DOG_IPC_LOG + 350;

    /**
     * variable which hold  IPC_MANAGER_SINGLE_KIND_SUB_API_DETAILS
     */
    public static final int IPC_MANAGER_SINGLE_KIND_SUB_API_DETAILS = LOG_DOG_IPC_LOG + 351;

    /**
     * variable which hold  IPC_TEL_REQ_MAN_NOTIFY_STATUS_REJECTION_CASE_DETAILS
     */
    public static final int IPC_TEL_REQ_MAN_NOTIFY_STATUS_REJECTION_CASE_DETAILS = LOG_DOG_IPC_LOG + 352;

    /**
     * variable which hold  IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NULL
     */
    public static final int IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NULL = LOG_DOG_IPC_LOG + 353;
    /**
     * variable which hold  PHONE_POP_UP_REQ_LATEST_AUDIO_INFO_NULL
     */
    public static final int PHONE_POP_UP_REQ_LATEST_AUDIO_INFO_NULL
            = LOG_DOG_IPC_LOG + 354;

    /**
     * variable which hold  IPC_NEXT_CYCLIC_DATA_HANDLING
     */
    public static final int IPC_NEXT_CYCLIC_DATA_HANDLING = LOG_DOG_IPC_LOG + 355;

    /**
     * variable which hold  IPC_RE_SENDING_DATA_INFO
     */
    public static final int IPC_RE_SENDING_DATA_INFO = LOG_DOG_IPC_LOG + 356;

    /**
     * variable which hold IPC_FORMATTER_GET_RESPONSE_WITH_INVALID_DATA
     */
    public static final int PROCESSING_TELEMATIC_META_DATA_TA
            = LOG_DOG_IPC_LOG + 357;

    /**
     * variable which hold IPC_RECEIVED_SAME_AS_STORED_VALUE
     */
    public static final int IPC_RECEIVED_SAME_AS_STORED_VALUE = LOG_DOG_IPC_LOG + 358;
    /**
     * variable which hold IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_1
     */
    public static final int IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_1 = LOG_DOG_IPC_LOG + 359;
    /**
     * variable which hold IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_WL
     */
    public static final int IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_WL = LOG_DOG_IPC_LOG + 360;
    /**
     * variable which hold IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_2
     */
    public static final int IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_2 = LOG_DOG_IPC_LOG + 361;
    /**
     * variable which hold IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_3
     */
    public static final int IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_3 = LOG_DOG_IPC_LOG + 362;
    /**
     * variable which hold IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_3
     */
    public static final int IPC_RECEIVED_SAME_AS_STORED_VALUE_TEL_4 = LOG_DOG_IPC_LOG + 363;
    /**
     * variable which hold IPC_RECEIVED_TEL_1_DATA
     */
    public static final int IPC_RECEIVED_TEL_1_DATA = LOG_DOG_IPC_LOG + 364;
    /**
     * variable which hold IPC_RECEIVED_TEL_1_WL_DATA
     */
    public static final int IPC_RECEIVED_TEL_1_WL_DATA = LOG_DOG_IPC_LOG + 365;
    /**
     * variable which hold IPC_RECEIVED_TEL_2_DATA
     */
    public static final int IPC_RECEIVED_TEL_2_DATA = LOG_DOG_IPC_LOG + 366;
    /**
     * variable which hold IPC_RECEIVED_TEL_3_DATA
     */
    public static final int IPC_RECEIVED_TEL_3_DATA = LOG_DOG_IPC_LOG + 367;
    /**
     * variable which hold IPC_RECEIVED_TEL_4_DATA
     */
    public static final int IPC_RECEIVED_TEL_4_DATA = LOG_DOG_IPC_LOG + 368;

    /**
     * variable which hold NAVIGATION_REPITION
     */
    public static final int NAVIGATION_REPITION = LOG_DOG_IPC_LOG + 369;

    /**
     * variable which hold IPC_MESSAGE_PROCESSING_SYSTEM_STATE_STATUS
     */
    public static final int IPC_MESSAGE_PROCESSING_SYSTEM_STATE_STATUS = LOG_DOG_IPC_LOG + 370;

    /**
     * variable which hold  IPC_MANAGER_POPUP_SETTING_VALUE
     */
    public static final int IPC_MANAGER_POPUP_SETTING_VALUE = LOG_DOG_IPC_LOG + 371;


    /**
     * variable which hold REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_MESSAGE_DATA
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_MESSAGE_DATA = LOG_DOG_IPC_LOG + 372;

    /**
     * variable which hold REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_EMPTY_MESSAGE_DATA
     */
    public static final int REQUEST_QUEUE_CURRENT_DEQUEUE_NAVIGATION_EMPTY_MESSAGE_DATA = LOG_DOG_IPC_LOG + 373;

    /**
     * variable which hold IPC_MESSAGE_PROCESSING_PREVIOUS_OPERATIONAL_STATUS_RECEIVED
     */
    public static final int IPC_MESSAGE_PROCESSING_PREVIOUS_OPERATIONAL_STATUS_RECEIVED = LOG_DOG_IPC_LOG + 374;

    /**
     * variable which hold the id for IPC_FORMATTER_SEND_REQUEST_AFTER_IGN_OFF
     */
    public static final int IPC_FORMATTER_SEND_REQUEST_AFTER_IGN_OFF = LOG_DOG_IPC_LOG + 375;

    /**
     * variable which hold the id for START_UP_SEQUENCE_COMPLETED
     */
    public static final int START_UP_SEQUENCE_COMPLETED = LOG_DOG_IPC_LOG + 376;

    /**
     * variable which hold the id for IPC_RECEIVED_TEL_DATA_AFTER_IGN_OFF
     */
    public static final int IPC_RECEIVED_TEL_DATA_AFTER_IGN_OFF = LOG_DOG_IPC_LOG + 377;

    /**
     * Feature set service package name log
     */
    public static final int IPC_MANAGER_FEATURE_SET_SERVICE_PACKAGE_NAME = LOG_DOG_IPC_LOG + 378;

    /**
     * Feature set service bind success
     */
    public static final int IPC_MANAGER_FEATURE_SET_SERVICE_BIND_SUCCESS = LOG_DOG_IPC_LOG + 379;

    /**
     * Feature set service bind failed
     */
    public static final int IPC_MANAGER_FEATURE_SET_SERVICE_BIND_FAILED = LOG_DOG_IPC_LOG + 380;

    /**
     * Feature set service Listener null
     */
    public static final int IPC_MANAGER_FEATURE_SET_SERVICE_NULL_CALLBACK = LOG_DOG_IPC_LOG + 381;

    /**
     * Feature set service Listener Value
     */
    public static final int IPC_MANAGER_FEATURE_SET_SERVICE_FEATURE_VALUE = LOG_DOG_IPC_LOG + 382;

    /**
     * Feature set service Exception on API call
     */
    public static final int IPC_MANAGER_FEATURE_SET_SERVICE_EXCEPTION = LOG_DOG_IPC_LOG + 383;

    /**
     * Notify all status data
     */
    public static final int IPC_TEL_REQ_MAN_NOTIFY_ALL_STATUS_RESPONSE_DATA = LOG_DOG_IPC_LOG + 384;

    /**
     * IPCformatter  vehicle model
     */
    public static final int IPC_FORMATTER_VEHICLE_MODEL_NAME = LOG_DOG_IPC_LOG + 385;

    /**
     * Feature set service requested Feature ID
     */
    public static final int IPC_MANAGER_FEATURE_SET_SERVICE_FEATURE_ID = LOG_DOG_IPC_LOG + 390;

    /**
     * Day Time Running Lights value from FSS
     */
    public static final int IPC_FORMATTER_DRLENABLE_FSS_VALUE = LOG_DOG_IPC_LOG + 392;

    /**
     * Day Time Running Lights default value
     */
    public static final int IPC_FORMATTER_DEFAULT_VALUE_DRLENABLE = LOG_DOG_IPC_LOG + 395;

    /**
     * Proceed Process change flag
     */
    public static final int IPC_FORMATTER_PROCESS_CHANGE = LOG_DOG_IPC_LOG + 396;

    /**
     * variable which hold the id for IPC_TEL_INFO_MSG_NOT_RECIEVED
     */
    public static final int IPC_TEL_INFO_MSG_NOT_RECIEVED = LOG_DOG_IPC_LOG + 397;

    /**
     * variable which hold the id for IS_TBT_LANEGUIDANCE_REQUEST
     */
    public static final int IS_TBT_LANEGUIDANCE_REQUEST = LOG_DOG_IPC_LOG + 398;

    /**
     * variable which hold the id for RESET_TO_DEFAULT
     */
    public static final int RESET_TO_DEFAULT = LOG_DOG_IPC_LOG + 399;

    /**
     * variable which hold the id for RESET_TO_DEFAULT_TBT
     */
    public static final int RESET_TO_DEFAULT_TBT = LOG_DOG_IPC_LOG + 400;

    /**
     * variable which hold the id for not supported vehicle model
     */
    public static final int IPC_NOTIFY_STATUS_REQ_PACKAGE_NAME_NOT_SUPPORTED = LOG_DOG_IPC_LOG + 401;

    /**
     * variable which hold the id for IPC_TEL_INFO_HU_LOCKACTIVE
     */
    public static final int IPC_TEL_INFO_HU_LOCKACTIVE = LOG_DOG_IPC_LOG + 402;
    /**
     * variable which hold the id for IPC_TEL_INFO_AUDIO_OFF
     */
    public static final int IPC_TEL_INFO_AUDIO_OFF = LOG_DOG_IPC_LOG + 403;
    /**
     * variable which hold the id for IPC_TEL_INFO_MUTE_ON
     */
    public static final int IPC_TEL_INFO_MUTE_ON = LOG_DOG_IPC_LOG + 404;
    /**
     * variable which hold the id for CLUSTER_PRIORITY_REQUEST_NULL
     */
    public static final int CLUSTER_PRIORITY_REQUEST_NULL = LOG_DOG_IPC_LOG + 405;

    /**
     * variable which hold the Turn By Turn object
     */
    public static final int NAVIGATION_TURN_BY_TURN = LOG_DOG_IPC_LOG + 406;

    /**
     * variable which hold the Distance to Turn binary value
     */
    public static final int DISTANCE_TO_TURN_BINARY = LOG_DOG_IPC_LOG + 407;

    /**
     * variable which defines carline condition for Amazon Alexa
     */
    public static final int CAR_MODEL_NOT_SATISFIED = LOG_DOG_IPC_LOG + 408;


    /**
     * variable which hold the Distance to Turn binary value
     */
    public static final int BINDING_ALL_SERVICES_ENTRY = LOG_DOG_IPC_LOG + 409;

    /**
     * variable which hold the IS_AUDIO_REQUEST_AVAILABLE
     */
    public static final int IS_AUDIO_REQUEST_AVAILABLE =  LOG_DOG_IPC_LOG + 410;
    /**
     * variable which hold IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_NOT_PROCESSING_DATA
     */
    public static final int IPC_FORMATTER_SET_STATUS_IS_PROCESSING_VEHICLE_SETTINGS
            = LOG_DOG_IPC_LOG + 411;

    /**
     * variable which hold the PROCESSING_TELEMATIC_FD1_SETTING
     */
    public static final int PROCESSING_TELEMATIC_FD1_SETTING = LOG_DOG_IPC_LOG + 412;
    /**
     * IPC_FORMATTER_SET_STATUS_BYTE_DATA_LENGTH_SINGLE_SIGNAL
     */
    public static final int IPC_FORMATTER_SET_STATUS_BYTE_DATA_LENGTH_SINGLE_SIGNAL
            = LOG_DOG_IPC_LOG + 413;
    /**
     * variable which hold IPC_RECEIVED_TEL_DT25_TIME_DATE_DATA
     */
    public static final int IPC_RECEIVED_TEL_DT25_TIME_DATE_DATA = LOG_DOG_IPC_LOG + 414;
    /**
     * variable which hold IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_BYTE_DATA_REMAINING_DATA
     */
    public static final int IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_BYTE_DATA_REMAINING_DATA
            = LOG_DOG_IPC_LOG + 415;
    /**
     * variable which hold IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_DATE_TIME
     */
    public static final int IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_DATE_TIME = LOG_DOG_IPC_LOG + 416;
    /**
     * variable which hold IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_NOT_PROCESSING_TIME_DATE
     */
    public static final int IPC_FORMATTER_SET_STATUS_SINGLE_REQUEST_NOT_PROCESSING_TIME_DATE
            = LOG_DOG_IPC_LOG + 417;

    /**
     * variable which hold the IPC_FORMATTER_RECEIVED_CMD_TEL_STATUS_ACK_NO_ACK_REQUIRED
     */
    public static final int IPC_FORMATTER_RECEIVED_CMD_TEL_STATUS_ACK_NO_ACK_REQUIRED
            = LOG_DOG_IPC_LOG + 418;

    /**
     * IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_VEHICLE_MODEL_NAME
     */
    public static final int IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_VEHICLE_MODEL_NAME
            = LOG_DOG_IPC_LOG + 419;

    /**
     * IPC_FORMATTER_SET_STATUS_LIST_DATA_REQ_TYPE
     */
    public static final int IPC_FORMATTER_SET_STATUS_SIGLE_REQUEST_BYTE_DATA_REQ_TYPE
            = LOG_DOG_IPC_LOG + 420;


    /**
     * variable which hold IPC_RECEIVED_SAME_AS_STORED_VALUE_TELEMATIC_FD_1_TEL_DT25
     */
    public static final int IPC_RECEIVED_SAME_AS_STORED_VALUE_TELEMATIC_FD_1_TEL_DT25
            = LOG_DOG_IPC_LOG + 421;

    /**
     * variable which hold IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA
     */
    public static final int IPC_RECEIVED_TELEMATIC_FD_1_DT25_DATA = LOG_DOG_IPC_LOG + 422;

    /**
     * variable which hold the TBT_DATA_VALUE
     */
    public static final int EXCEPTION_TBT_DATA_VALUE = LOG_DOG_IPC_LOG + 423;

    /**
     * IPC_MANAGER_SYSTEM_SETTINGS_SERVICE_GET_VALUES_BYTE_ARRAY
     */
    public static final int IPC_MANAGER_SYSTEM_SETTINGS_SERVICE_GET_VALUES_BYTE_ARRAY
            = LOG_DOG_IPC_LOG + 424;
    /**
     * IPC_MANAGER_SYSTEM_SETTINGS_SERVICE_GET_BYTE_ARRAY_VALUE_ERROR
     */
    public static final int IPC_MANAGER_SYSTEM_SETTINGS_SERVICE_GET_BYTE_ARRAY_VALUE_ERROR
            = LOG_DOG_IPC_LOG + 425;

    /**
     * variable which hold SHARED_PREFERENCE_MANAGER_CREATED
     */
    public static final int SHARED_PREFERENCE_MANAGER_CREATED
            = LOG_DOG_IPC_LOG + 426;

    /**
     * variable which hold SHARED_PREFERENCE_MANAGER_CONTEXT_NULL
     */
    public static final int SHARED_PREFERENCE_MANAGER_CONTEXT_NULL
            = LOG_DOG_IPC_LOG + 427;

    /**
     * variable which hold SHARED_PREFERENCE_MANAGER_STORE_DATA
     */
    public static final int SHARED_PREFERENCE_MANAGER_STORE_DATA
            = LOG_DOG_IPC_LOG + 428;

    /**
     * variable which hold SHARED_PREFERENCE_MANAGER_GET_STORED_DATA_JSON_EXCEPTION
     */
    public static final int SHARED_PREFERENCE_MANAGER_GET_STORED_DATA_JSON_EXCEPTION
            = LOG_DOG_IPC_LOG + 429;

    /**
     * variable which hold SHARED_PREFERENCE_MANAGER_GET_STORED_DATA
     */
    public static final int SHARED_PREFERENCE_MANAGER_GET_STORED_DATA
            = LOG_DOG_IPC_LOG + 430;

    /**
     * variable which hold SHARED_PREFERENCE_MANAGER_IS_STORED_VALUE_PRESENT
     */
    public static final int SHARED_PREFERENCE_MANAGER_IS_STORED_VALUE_PRESENT
            = LOG_DOG_IPC_LOG + 431;

    /**
     * variable which hold IPC_FORMATTER_SAVE_DATA_TO_PREFERENCE
     */
    public static final int IPC_FORMATTER_SAVE_DATA_TO_PREFERENCE
            = LOG_DOG_IPC_LOG + 432;

    /**
     * variable which hold IPC_FORMATTER_SAVE_DATA_TO_PREFERENCE_RETRY
     */
    public static final int IPC_FORMATTER_SAVE_DATA_TO_PREFERENCE_RETRY
            = LOG_DOG_IPC_LOG + 433;

    /**
     * variable which hold IPC_FORMATTER_LOAD_DATA_FROM_PREFERENCE
     */
    public static final int IPC_FORMATTER_LOAD_DATA_FROM_PREFERENCE
            = LOG_DOG_IPC_LOG + 434;

    /**
     * variable which hold IPC_FORMATTER_LOAD_DATA_FROM_PREFERENCE_RETRY
     */
    public static final int IPC_FORMATTER_LOAD_DATA_FROM_PREFERENCE_RETRY
            = LOG_DOG_IPC_LOG + 435;

    /**
     * variable which hold IPC_FORMATTER_SET_CONTEXT
     */
    public static final int IPC_FORMATTER_SET_CONTEXT
            = LOG_DOG_IPC_LOG + 436;

    /**
     * variable which hold SET_CAN_DBC_VALUES
     */
    public static final int SET_CAN_DBC_VALUES
            = LOG_DOG_IPC_LOG + 437;

    /**
     * variable which hold GET_PROPERTY_VALUES
     */
    public static final int GET_PROPERTY_VALUES
            = LOG_DOG_IPC_LOG + 438;

    /**
     * variable which hold NULL_INTERFACE
     */
    public static final int NULL_INTERFACE = LOG_DOG_IPC_LOG + 439;

    /**
     * variable which hold the PERMISSION_DENIED status
     */
    public static final int PERMISSION_DENIED_NOTIFY_FROM_UNKNOWN_APP =  LOG_DOG_IPC_LOG + 440;

    /**
     * variable which hold the MESSAGE_PROCESS created status
     */
    public static final int MESSAGE_PROCESSOR =  LOG_DOG_IPC_LOG + 441;

    /**
     * variable which hold the INFO_DATA_CLASS created status
     */
    public static final int INFO_DATA_CLASS =  LOG_DOG_IPC_LOG + 442;



    /**
     * @brief Constants for cluster state.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClusterStatus {
        int HU_LOCKED = 1;
        int AUDIO_OFF = 2;
        int AUDIO_MUTE = 3;
        int EA_CALL = 4;
    }

    /**
     * @brief Direction byte data for compass feature
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DirectionId {
        byte NORTH = 0b01111000;
        byte NORTH_EAST = 0b01111001;
        byte EAST = 0b01111010;
        byte SOUTH_EAST = 0b01111011;
        byte SOUTH = 0b01111100;
        byte SOUTH_WEST = 0b01111101;
        byte WEST = 0b01111110;
        byte NORTH_WEST = 0b01111111;
        byte SNA = 0b01110111;
    }

    /**
     * @brief Direction byte data for compass feature for vehicle line G.Cherokee
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface GcherokeeDirectionId {
        byte NORTH = 0b00000000;
        byte NORTH_EAST = 0b00000001;
        byte EAST = 0b00000010;
        byte SOUTH_EAST = 0b00000011;
        byte SOUTH = 0b00000100;
        byte SOUTH_WEST = 0b00000101;
        byte WEST = 0b00000110;
        byte NORTH_WEST = 0b00000111;
        byte NONE = 0b00001000;
        byte SNA = 0b00001111;
    }

    /**
     * @brief Direction byte data for navigation feature for vehicle line 363
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface NavigationInfoCodeId {
        byte CLEAR_NAVIGATION = 0b00001111;
        byte NAVIGATION = 0b00010000;
    }

    /**
     * @brief Tbt unit data
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface NavigationTbtUnit {
        int NO_UNITS = 0;
        int MILE = 3;
        int FEET = 4;
        int KM = 1;
        int METER = 2;
        int YARD = 5;
    }

    /**
     * @brief info byte data for Media features
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaInfoCodeId {
        byte CLEAR_AUDIO = 0b00000001;
        byte SEEKING = 0b00000000;
        byte FM = 0b00000010;
        byte AM = 0b00000011;
        byte USB1 = 0b00000110;
        byte USB2 = 0b00000111;
        byte BLUETOOTH = 0b00001001;
        byte DAB = 0b00001010;
        byte SAT = 0b00001011;
        byte IPOD = 0b00001100;
        byte AUX = 0b00001101;
        byte APPS = 0b00001110;
        byte ANDROID_AUTO = 0b00100000;
        byte APPLE_CAR_PLAY = 0b00100001;
        byte BAIDU_CAR_LIFE = 0b00100010;
        byte POWER_OFF = 0b00100011;
        byte MUTE = 0b00100010;
        byte SDCARD = 0b00001000;
    }

    /**
     * @brief pictogram data for Turn by turn features
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PictogramDataForMxAnd598 {
        String NAV_NOT_ACT = "0000000";
        String FOUR_WAY_GO_LEFT = "0000001";
        String FOUR_WAY_GO_RIGHT = "0000010";
        String SLIGHT_LEFT = "0000011";
        String SLIGHT_RIGHT = "0000100";
        String SHARP_LEFT = "0000101";
        String SHARP_RIGHT = "0000110";
        String KEEP_LEFT_AT_FORK = "0000111";
        String KEEP_RIGHT_AT_FORK = "0001000";
        String PROCEED_STRAIGHT = "0001001";
        String U_TURN_LEFT = "0001010";
        String EXIT_SLIGHT_LEFT = "0001011";
        String EXIT_SLIGHT_RIGHT = "0001100";
        String EXIT_JUNCTION_LEFT_GO_STRAIGHT = "0001101";
        String EXIT_JUNCTION_RIGHT_GO_STRAIGHT = "0001110";
        String APPROACHING_DESTINATION = "0001111";
        String OFF_ROUTE_RECALCULATING = "0010000";
        String OFF_ROUTE = "0010001";
        String PROCEED_TO_ROUTE = "0010010";
        String ROUND_ABOUT_N = "0010011";
        String ROUND_ABOUT_S = "0010100";
        String ROUND_ABOUT_E = "0010101";
        String ROUND_ABOUT_W = "0010110";
        String ROUND_ABOUT_NE = "0010111";
        String ROUND_ABOUT_NW = "0011000";
        String ROUND_ABOUT_SE = "0011001";
        String ROUND_ABOUT_SW = "0011010";
        String REACHED_DESTINATION = "0011011";
        String U_TURN_RIGHT = "0011100";
        String EXIT_NON_SPECIFIC = "0011101";
        String FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT = "0011110";
        String FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT = "0011111";
        String FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT = "0100000";
        String FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT = "0100001";
        String FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT = "0100010";
        String FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT = "0100011";
        String ROUND_ABOUT_N_RHD = "0100100";
        String ROUND_ABOUT_S_RHD = "0100101";
        String ROUND_ABOUT_E_RHD = "0100110";
        String ROUND_ABOUT_W_RHD = "0100111";
        String ROUND_ABOUT_NE_RHD = "0101000";
        String ROUND_ABOUT_NW_RHD = "0101001";
        String ROUND_ABOUT_SE_RHD = "0101010";
        String ROUND_ABOUT_SW_RHD = "0101011";
        String REVERSE_FORK_GO_STRAIGHT = "0101100";
        String REVERSE_FORK_GO_SHARP_RIGHT = "0101101";
        String REVERSE_FORK_GO_SHARP_LEFT = "0101110";
        String T_JUNCTION_LEFT_GO_STRAIGHT = "0101111";
        String T_JUNCTION_RIGHT_GO_STRAIGHT = "0110000";
        String T_JUNCTION_RIGHT_GO_RIGHT = "0110001";
        String T_JUNCTION_LEFT_GO_LEFT = "0110010";
        String MICHIGAN_LEFT = "0110011";
        String ONE_WAY_DO_NOT_ENTER = "0110100";
        String THREE_WAY_FORK_GO_SLIGHT_RIGHT = "0110101";
        String THREE_WAY_FORK_GO_STRAIGHT = "0110110";
        String THREE_WAY_FORK_GO_SLIGHT_LEFT = "0110111";
        String FOUR_WAY_INTERSECTION_GO_STRAIGHT = "0111000";
        String RIGHT_ON_SERVICE_DRIVE = "0111001";
        String HIWAY_SPLIT_GO_LEFT = "0111010";
        String HIWAY_SPLIT_GO_RIGHT = "0111011";
        String T_JUNCTION_GO_LEFT = "0111100";
        String T_JUNCTION_GO_RIGHT = "0111101";
        String TURN_LEFT_2 = "0111110";
        String TURN_LEFT_3 = "0111111";
        String TURN_RIGHT_2 = "1000000";
        String TURN_RIGHT_3 = "1000001";
        String DEPART = "1000010";
        String TAKE_FERRY = "1000011";
        String TAKE_CAR_TRAIN = "1000100";
        String RESTRICTED_AREA = "1000101";
        String TOLL_GATE = "1000110";
    }

    /**
     * @brief pictogram data for Turn by turn features
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PictogramData {
        String NAV_NOT_ACT = "0000000";
        String FOUR_WAY_GO_LEFT = "0111101";
        String FOUR_WAY_GO_RIGHT = "0111110";
        String SLIGHT_LEFT = "0111101";
        String SLIGHT_RIGHT = "0111110";
        String SHARP_LEFT = "1001010";
        String SHARP_RIGHT = "1001011";
        String KEEP_LEFT_AT_FORK = "1000111";
        String KEEP_RIGHT_AT_FORK = "1001000";
        String PROCEED_STRAIGHT = "1001100";
        String U_TURN_LEFT = "0001010";
        String EXIT_SLIGHT_LEFT = "1000111";
        String EXIT_SLIGHT_RIGHT = "1001000";
        String EXIT_JUNCTION_LEFT_GO_STRAIGHT = "1001100";
        String EXIT_JUNCTION_RIGHT_GO_STRAIGHT = "1001100";
        String APPROACHING_DESTINATION = "0001111";
        String OFF_ROUTE_RECALCULATING = "0010000";
        String OFF_ROUTE = "0000000";
        String PROCEED_TO_ROUTE = "1001100";
        String ROUND_ABOUT_N = "0010011";
        String ROUND_ABOUT_S = "1001001";
        String ROUND_ABOUT_E = "0010101";
        String ROUND_ABOUT_W = "0010110";
        String ROUND_ABOUT_NE = "0010111";
        String ROUND_ABOUT_NW = "0011000";
        String ROUND_ABOUT_SE = "0011001";
        String ROUND_ABOUT_SW = "0011010";
        String REACHED_DESTINATION = "0001111";
        String U_TURN_RIGHT = "0011100";
        String EXIT_NON_SPECIFIC = "0000000";
        String FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT = "1001000";
        String FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT = "1001010";
        String FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT = "1001011";
        String FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT = "1000111";
        String FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT = "1001100";
        String FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT = "1001100";
        String ROUND_ABOUT_N_RHD = "0100001";
        String ROUND_ABOUT_S_RHD = "1001001";
        String ROUND_ABOUT_E_RHD = "0100011";
        String ROUND_ABOUT_W_RHD = "0100100";
        String ROUND_ABOUT_NE_RHD = "0100101";
        String ROUND_ABOUT_NW_RHD = "0100110";
        String ROUND_ABOUT_SE_RHD = "0100111";
        String ROUND_ABOUT_SW_RHD = "0101000";
        String REVERSE_FORK_GO_STRAIGHT = "1001100";
        String REVERSE_FORK_GO_SHARP_RIGHT = "1001011";
        String REVERSE_FORK_GO_SHARP_LEFT = "1001010";
        String T_JUNCTION_LEFT_GO_STRAIGHT = "1001100";
        String T_JUNCTION_RIGHT_GO_STRAIGHT = "1001100";
        String T_JUNCTION_RIGHT_GO_RIGHT = "0111110";
        String T_JUNCTION_LEFT_GO_LEFT = "0111101";
        String MICHIGAN_LEFT = "0001010";
        String ONE_WAY_DO_NOT_ENTER = "0000000";
        String THREE_WAY_FORK_GO_SLIGHT_RIGHT = "1001000";
        String THREE_WAY_FORK_GO_STRAIGHT = "1001100";
        String THREE_WAY_FORK_GO_SLIGHT_LEFT = "1000111";
        String FOUR_WAY_INTERSECTION_GO_STRAIGHT = "1001100";
        String RIGHT_ON_SERVICE_DRIVE = "0011100";
        String HIWAY_SPLIT_GO_LEFT = "1000110";
        String HIWAY_SPLIT_GO_RIGHT = "1000101";
        String T_JUNCTION_GO_LEFT = "0111101";
        String T_JUNCTION_GO_RIGHT = "0111110";
        String TURN_LEFT_2 = "0111111";
        String TURN_LEFT_3 = "1000001";
        String TURN_RIGHT_2 = "1000000";
        String TURN_RIGHT_3 = "1000010";
        String DEPART = "0111100";
        String TAKE_FERRY = "0111010";
        String TAKE_CAR_TRAIN = "0000000";
        String RESTRICTED_AREA = "0000000";
        String TOLL_GATE = "0000000";
    }

    /**
     * @brief info byte data for Media features for 500 BEV vehicle model
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaInfoCodeIdForBev {
        byte ANDROID_AUTO = 0b00001110;
        byte APPLE_CAR_PLAY = 0b00001111;
        byte MUTE = 0b00100000;
    }

    /**
     * @brief info byte data for Media features for Ducato and Tipo vehicle model
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaInfoCodeIdForDucatoAndTipo {
        byte APPS = 0b00001110;
        byte ANDROID_AUTO = 0b00001110;
        byte APPLE_CAR_PLAY = 0b00001111;
        byte MUTE = 0b00100000;
    }

    /**
     * @brief info byte data for Media features
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaInfoCodeIdForCherokee {
        byte FM = 0b00000001;
        byte AM = 0b00000000;
        byte USB1 = 0b00010011;
        byte USB2 = 0b00011001;
        byte USB3 = 0b00001100;
        byte BLUETOOTH = 0b00010111;
        byte DAB = 0b00010010;
        byte SAT = 0b00001001;
        byte AUX = 0b00000110;
        byte APPS = 0b00011010;
        byte ANDROID_AUTO = 0b00000011;
        byte APPLE_CAR_PLAY = 0b00000010;
        byte POWER_OFF = 0b00011101;
        byte LOCKED_RADIO = 0b00011110;
        byte MUTE = 0b00011011;
        byte AUDIO_OFF = 0b00011101;
        byte UNKNOWN_SOURCE = 0b01111111;
        byte BAIDU_CAR_LIFE = 0b00001000;
        byte AMAZON_ALEXA = 0b00010000;
    }

    /**
     * @brief info byte data for Media features
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaInfoCodeIdDjDtD2 {
        byte NONE = 0b00000000;
        byte FM = 0b00000001;
        byte AM = 0b00000000;
        byte USB1 = 0b00010011;
        byte USB2 = 0b00011001;
        byte USB3 = 0b00001000;
        byte BLUETOOTH = 0b00010111;
        byte DAB = 0b00010010;
        byte SAT = 0b00001001;
        byte AUX = 0b00000110;
        byte APPS = 0b00011010;
        byte ANDROID_AUTO = 0b00000001;
        byte APPLE_CAR_PLAY = 0b00000010;
        byte HU_LOCKED = 0b00011110;
        byte MUTE = 0b00000011;
        byte AUDIO_OFF = 0b00011101;
        byte SNA = 0b00011111;
        byte AMAZON_ALEXA = 0b00000101;
    }


    /**
     * @brief info byte data for Media features for Promaster vehicle model
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaInfoCodeIdForPromaster {
        byte ANDROID_AUTO = 0b00001110;
        byte APPLE_CAR_PLAY = 0b00001111;
        byte BAIDU_CAR_LIFE = 0b00100011;
        byte MUTE = 0b00100000;
    }


    /**
     * @brief info byte data for Phone features
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneInfoCodeId {
        byte CLEAR_PHONE = 0b00010001;
        byte PHONE_READY = 0b00010010;
        byte PHONE_DISCONNECTED = 0b00010011;
        byte INCOMING_CALL = 0b00010100;
        byte OUTGOING_CALL = 0b00010101;
        byte ACTIVE_CALL = 0b00010110;
        byte CALL_HELD = 0b00010111;
        byte CALL_ENDED = 0b00011000;
        byte DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING = 0b00011001;
        byte DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD = 0b00011010;
        byte DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD = 0b00011011;
        byte DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD = 0b00011100;
        byte DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED = 0b00011101;
        byte DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING = 0b00011110;
    }

    /**
     * @brief info byte data for Phone Browser features
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBrowsingInfoCodeId {
        byte CLEAR_BROWSING = 0b00110100;
        byte FULL_LIST_LAST_CALL = 0b00100100;
        byte UPDATE_ROW_LAST_CALL = 0b00100101;
        byte LAST_MULTI_FRAME_LAST_CALL = 0b00100110;
        byte FULL_LIST_FAVOURITE = 0b00101100;
        byte UPDATE_ROW_FAVOURITE = 0b00101101;
        byte LAST_MULTIFRAME_FAVOURITE = 0b00101110;
        byte INFORMATION_NOT_AVAILABLE = 0b00110000;
        byte EMPTY_CALL_LIST = 0b00110001;
        byte SHOW_BROWSING = 0b00110011;
        byte EXIT_BROWSING = 0b00110101;
        byte EMPTY_FAVOURITE_LIST = 0b00111000;
    }

    /**
     * @brief info byte data for Phone features for vehicle line G.Cherokee
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneInfoCodeIdForCherokee {
        byte NO_TEXT = 0b00000000;
        byte INCOMING_CALL = 0b00000111;
        byte CALL_ACTIVE_OR_CALLING = 0b00001000;
        byte PHONE_NAME = 0b00001001;
        byte CONTACT_NAME_OR_PHONE_NUMBER = 0b00001010;
        byte SECOND_PHONE_INCOMING_CALL = 0b00001011;
        byte INCOMING_CALL_ON_CARPLAY = 0b00000111;
        byte CALL_ACTIVE_OR_CALLING_ON_CARPLAY = 0b00001000;
    }

    /**
     * @brief info byte data for Phone features for gen3 vehicle lin.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneInfoCodeIdForGen3Model {
        byte NO_TEXT = 0b00000000;
        byte INCOMING_CALL = 0b00000111;
        byte CALL_ACTIVE_OR_CALLING = 0b00000111;
        byte CONTACT_NAME_OR_PHONE_NUMBER = 0b00001000;
        byte INCOMING_CALL_ON_CARPLAY = 0b00000111;
        byte CALL_ACTIVE_OR_CALLING_ON_CARPLAY = 0b00000111;
    }

    /**
     * @brief info byte data for Phone features for vehicle line G.Cherokee and MX.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClusterButtonValueForCherokeeAndMx {
        byte BLANK = 0b00000000;
        byte PREVIOUS = 0b00000001;
        byte NEXT = 0b00000010;
        byte MUTE = 0b00000110;
        byte UNMUTE = 0b00001001;
        byte TRANSFER_CALL_TO_DEVICE = 0b00001010;
        byte PRESET_MINUS = 0b00001011;
        byte PRESET_PLUS = 0b00001100;
    }

    /**
     * Constant for line byte value.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface LineInfoForCherokeeAndMx {
        byte LINE_ONE_TYPE_CODE_FOR_CHEROKEE = 0b00000001;
        byte LINE_TWO_TYPE_CODE_FOR_CHEROKEE = 0b00000010;
        byte LINE_THREE_TYPE_CODE_FOR_CHEROKEE = 0b00000011;
        byte LINE_FOUR_TYPE_CODE_FOR_CHEROKEE = 0b00000100;
        byte LINE_NO_TEXT_DATA = 0b00000000;
    }

    /**
     * @brief Cluster display type parameter.
     */
    @IntDef({
            ClusterDisplayType.NO_DISPLAY_AVAILABLE,
            ClusterDisplayType.BASE_DISPLAY,
            ClusterDisplayType.MEDIUM_DISPLAY,
            ClusterDisplayType.HIGH_DISPLAY,
            ClusterDisplayType.TFT_BLACK_AND_WHITE,
            ClusterDisplayType.TFT_COLOR_DISPLAY,
            ClusterDisplayType.DISPLAY_10_25,
            ClusterDisplayType.DISPLAY_12_3,
            ClusterDisplayType.NOT_USED,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ClusterDisplayType {
        int NO_DISPLAY_AVAILABLE = 0;
        int BASE_DISPLAY = 1;
        int MEDIUM_DISPLAY = 2;
        int HIGH_DISPLAY = 3;
        int TFT_BLACK_AND_WHITE = 4;
        int TFT_COLOR_DISPLAY = 5;
        int DISPLAY_10_25 = 6;
        int DISPLAY_12_3 = 7;
        int NOT_USED = 8;
    }

    /**
     * @brief Message frame size parameter.
     */
    @IntDef({
            MultiFrameSize.DEFAULT,
            MultiFrameSize.SMALL,
            MultiFrameSize.MEDIUM,
            MultiFrameSize.LONG
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface MultiFrameSize {
        int DEFAULT = -1;
        int SMALL = 0;  // 0 to 3 chars
        int MEDIUM = 7; // 4 to 24 chars
        int LONG = 31; //25 to 96 chars
    }

    /**
     * @brief Message frame time parameter.
     */
    @IntDef({
            MultiFrameWaitTime.SMALL,
            MultiFrameWaitTime.LONG
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface MultiFrameWaitTime {
        int SMALL = 125;
        int LONG = 250;
    }

    /**
     * Constants for Operation mode status.
     */
    @IntDef({
            OperationModeStatus.INITIALIZATION,
            OperationModeStatus.IGNITION_OFF,
            OperationModeStatus.IGNITION_ON,
            OperationModeStatus.IGNITION_PRE_START,
            OperationModeStatus.IGNITION_START,
            OperationModeStatus.IGNITION_CRANKING,
            OperationModeStatus.IGNITION_ON_ENGINE_ON,
            OperationModeStatus.IGNITION_PRE_OFF,
            OperationModeStatus.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationModeStatus {
        int INITIALIZATION = 0;
        int IGNITION_OFF = 2;
        int IGNITION_ON = 4;
        int IGNITION_PRE_START = 5;
        int IGNITION_START = 6;
        int IGNITION_CRANKING = 7;
        int IGNITION_ON_ENGINE_ON = 8;
        int IGNITION_PRE_OFF = 10;
        int SNA = 15;
    }

    /**
     * Constants for Operation mode status.
     */
    @IntDef({
            SystemStateStatus.SLEEP,
            SystemStateStatus.STANDBY,
            SystemStateStatus.TIMED,
            SystemStateStatus.IDLE,
            SystemStateStatus.FULL,
            SystemStateStatus.LOGISITC_IDLE,
            SystemStateStatus.BENCH,
            SystemStateStatus.PARTIAL,
            SystemStateStatus.LOGISTIC_STANDBY,
            SystemStateStatus.LOGISTIC_SLEEP
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemStateStatus {
        int SLEEP = 0;
        int STANDBY = 1;
        int TIMED = 2;
        int IDLE = 3;
        int FULL = 4;
        int LOGISITC_IDLE = 5;
        int BENCH = 6;
        int PARTIAL = 7;
        int LOGISTIC_STANDBY = 8;
        int LOGISTIC_SLEEP = 9;
    }

    /**
     * Constants for Operation mode status for vehicle line G.Cherokee.
     */
    @IntDef({
            OperationModeStatusForCherokee.INITIALIZATION,
            OperationModeStatusForCherokee.IGN_LK,
            OperationModeStatusForCherokee.ACC,
            OperationModeStatusForCherokee.RUN,
            OperationModeStatusForCherokee.START,
            OperationModeStatusForCherokee.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationModeStatusForCherokee {
        int INITIALIZATION = 0;
        int IGN_LK = 1;
        int ACC = 3;
        int RUN = 4;
        int START = 5;
        int SNA = 7;
    }

    /**
     * Constants for Operation mode status for vehicle line DJ, D2, Dt.
     */
    @IntDef({
            PowerModeStatus.IGN_LK,
            PowerModeStatus.ACC,
            PowerModeStatus.RUN,
            PowerModeStatus.START,
            PowerModeStatus.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerModeStatus {
        int IGN_LK = 0;
        int ACC = 3;
        int RUN = 4;
        int START = 5;
        int SNA = 7;
    }

    /**
     * Constants for comfort enable status.
     */
    @IntDef({
            ComfortEnableActStatus.NOT_ACTIVE,
            ComfortEnableActStatus.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ComfortEnableActStatus {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }


    /**
     * Constants for receive status.
     */
    @IntDef({
            ReceiveStatus.RECEIVED,
            ReceiveStatus.NOT_RECEIVED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ReceiveStatus {
        int RECEIVED = 0;
        int NOT_RECEIVED = 1;
    }

    /**
     * Constants for Vehicle config.
     */
    @StringDef({
            VehicleProxy.CLUSTER_DISPLAY_TYPE,
            VehicleProxy.COMPASS_DISPLAY,
            VehicleProxy.VEHICLE_MODEL,
            VehicleProxy.PROXY_PHONE_REPETITION,
            VehicleProxy.PROXY_AUDIO_REPETITION,
            VehicleProxy.PROXY_NAV_REPETITION,
            VehicleProxy.STEERING_WHEEL_CONTROL_PROXI,
            VehicleProxy.VEHICLE_LINE_CONFIGURATION,
            VehicleProxy.MODEL_YEAR,
            VehicleProxy.PNET_PROXI_MODEL_YEAR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String CLUSTER_DISPLAY_TYPE = "PROXI_CLUSTER_DISPLAY_TYPE";
        String COMPASS_DISPLAY = "PROXI_COMPASS_DISPLAY";
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String MODEL_YEAR = "PROXI_MODEL_YEAR";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String PROXY_PHONE_REPETITION = "PROXI_PHONE_REPETITION";
        String PROXY_AUDIO_REPETITION = "PROXI_AUDIO_REPETITION";
        String PROXY_NAV_REPETITION = "PROXI_NAV_REPETITION";
        String STEERING_WHEEL_CONTROL_PROXI = "PROXI_AUDIO_STEERING_WHEEL_CONTROLS_ON_IPC";
        String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";

    }

    /**
     * @brief Compass Display status parameter.
     */
    @IntDef({
            CompassDisplay.ABSENT,
            CompassDisplay.PRESENT_ON_VP,
            CompassDisplay.PRESENT_ON_IPC,
            CompassDisplay.PRESENT_ON_BOTH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CompassDisplay {
        int ABSENT = 0;
        int PRESENT_ON_VP = 1;
        int PRESENT_ON_IPC = 2;
        int PRESENT_ON_BOTH = 3;
    }

    /**
     * @biref Call type details
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallType {
        char IN_COMING_CALL = 0x21b1;
        char OUT_GOING_CALL = 0x2193;
        char MISSED_CALL = 0x21b0;
        char FAVOURITE_CONTACT = 0x0020;
    }

    /**
     * @brief Constant for the incomming message type to
     *         IPC manager service.
     */
    @IntDef({
            MessageDataType.DEFAULT,
            MessageDataType.NAVIGATION,
            MessageDataType.TELEMATIC_AUDIO,
            MessageDataType.TELEMATIC_PHONE,
            MessageDataType.TELEMATIC_PHONE_DETAILS,
            MessageDataType.TELEMATIC_PHONE_BROWSER,
            MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE,
            MessageDataType.TELEMATIC_PHONE_FOR_MX,
            MessageDataType.TELEMATIC_PRIORITY_AUDIO,
            MessageDataType.TELEMATIC_META_DATA,
            MessageDataType.TELEMATIC_CURR_TIME_META_DATA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface MessageDataType {
        int DEFAULT = 0;
        int NAVIGATION = 1;
        int TELEMATIC_AUDIO = 2;
        int TELEMATIC_PHONE = 3;
        int TELEMATIC_PHONE_DETAILS = 4;
        int TELEMATIC_PHONE_BROWSER = 5;
        int TELEMATIC_PHONE_FOR_CHEROKEE = 6;
        int TELEMATIC_PHONE_FOR_MX = 7;
        int TELEMATIC_PRIORITY_AUDIO = 8;
        int TELEMATIC_META_DATA = 9;
        int TELEMATIC_CURR_TIME_META_DATA = 10;
        int EACALL_TYPE = 11;
        int TELEMATIC_PHONE_DETAILS_BROWSER = 12;
        int TELEMATIC_TRAFFIC_ANNOUNCEMENT_META_DATA = 13;
        int TELEMATIC_NAVIGATION_TURN_BY_TURN = 14;
        int TELEMATIC_LANE_GUIDANCE = 15;
        int TELEMATIC_PHONE_POPUP_SETTING = 16;
        int TELEMATIC_PHONE_TYPE2 = 17;

    }

    /**
     * @brief constant for popup text
     */
    @StringDef({

            PopupConstant.SETTING_ERROR_TITLE,
            PopupConstant.SETTING_ERROR_CONTENT,
            PopupConstant.BUTTON_OK,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupConstant {
        String SETTING_ERROR_TITLE = "vf_service_setting_error_title";
        String SETTING_ERROR_CONTENT = "vf_service_setting_error_content";
        String BUTTON_OK = "vf_service_button_string_ok";

    }


    /**
     * Id for PopUp.
     */
    @IntDef({
            PopUpId.SETTINGS_FAILURE_ACK,
            PopUpId.IGN_OFF,
            PopUpId.CANCELABLE_IGN_OFF,
            PopUpId.SETTING_SAVED_POPUP,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopUpId {
        int SETTINGS_FAILURE_ACK = 5;
        int IGN_OFF = 7;
        int CANCELABLE_IGN_OFF = 8;
        int SETTING_SAVED_POPUP = 11;
    }


    /**
     * Id for PopUp.
     */
    @StringDef({
            VehicleModel.TORO,
            VehicleModel.STRADA,
            VehicleModel.BEV,
            VehicleModel.TORO_MCA,
            VehicleModel.CHEROKEE,
            VehicleModel.RENEGADE,
            VehicleModel.MX,
            VehicleModel.DUCATO,
            VehicleModel.TIPO,
            VehicleModel.VEHICLE_363,
            VehicleModel.VEHICLE_376,
            VehicleModel.DUV598,
            VehicleModel.VEHICLE_DT,
            VehicleModel.VEHICLE_DT25,
            VehicleModel.VEHICLE_DJD2,
            VehicleModel.VEHICLE_DS,
            VehicleModel.VEHICLE_RU,
            VehicleModel.PROMASTER,
            VehicleModel.RENEGADE_MCA,
            VehicleModel.INVALID
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String TORO = "Toro";
        String STRADA = "Strada";
        String BEV = "500BEV";
        String TORO_MCA = "Toro MCA";
        String CHEROKEE = "G.Cherokee";
        String RENEGADE = "Renegade";
        String MX = "Compass";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String VEHICLE_363 = "363";
        String VEHICLE_376 = "376";
        String DUV598 = "598";
        String VEHICLE_DT = "DT";
        String VEHICLE_DT25 = "DT25";
        String VEHICLE_DJD2 = "DJ/D2";
        String VEHICLE_DS = "DS";
        String VEHICLE_RU = "RU";
        String PROMASTER = "637MCA";
        String RENEGADE_MCA = "RenegadeMca";
        String INVALID = "Invalid";
    }

    /**
     * @brief Ism service details.
     */
    @StringDef({
            IsmServiceInfo.PACKAGE_NAME,
            IsmServiceInfo.SERVICE_NAME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IsmServiceInfo {
        String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";
        String SERVICE_NAME = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager"
                + ".InfotainmentStateService";
    }

    /**
     * @brief Constants for cluster state.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface NavigationTbt {
        int DIST_TO_TURN_DATA_SIZE = 20;
        int DIST_TO_TURN_DATA_SIZE2 = 16;
        int RES_DIST_TO_TURN_DATA_SIZE = 2;
        int PICTOGRAM_SIZE = 7;
        int UNIT_SIZE = 3;
        int UNIT_SIZE2 = 8;
        int DIST_TO_TURN_START_INDEX_DATA1 = 0;
        int DIST_TO_TURN_START_INDEX_DATA2 = 8;
        int DIST_TO_TURN_START_INDEX_DATA3 = 16;
        int BINARY_RADIX_INDEX = 2;
        int VALUE_ZERO = 0;
        int VALUE_ONE = 1;
        int VALUE_TWO = 2;
        int VALUE_FOUR = 4;
        int NAV_NOT_ACT = 0;
    }

    /**
     * @brief Constants for cluster state.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface TimerCallbackStatus {
        int TIMER_STATUS_FOR_D2DJDT = 1;
        int TIMER_STATUS_FOR_NEXT_DATA = 2;
    }

    /**
     * @brief Constants for cluster state.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallStatus {
        byte NOT_ACTIVE = 0b00000000;
        byte ACTIVE = 0b00000001;
    }
    /*
     * Id for FSFCWPlusSetting_Req request value.
     */
    @IntDef({
            FsfcwPlusSettingReq.OFF,
            FsfcwPlusSettingReq.AUDIO,
            FsfcwPlusSettingReq.BRAKE,
            FsfcwPlusSettingReq.AUDIO_BRAKE,
            FsfcwPlusSettingReq.NOT_REQUEST,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FsfcwPlusSettingReq {
        int OFF = 0;
        int AUDIO = 1;
        int BRAKE = 2;
        int AUDIO_BRAKE = 3;
        int NOT_REQUEST = 4;
    }

    /*
     * Id for TSREnableReq request value.
     */
    @IntDef({
            TsrEnableReq.NOT_ACTIVE,
            TsrEnableReq.ACTIVE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TsrEnableReq {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * @brief Constants for cluster state.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CyclicDataType {
        int PHONE = 1;
        int AUDIO = 2;
    }

    /*
     * Id for PedEmBrkWarnActReq request value.
     */
    @IntDef({
            PedEmBrkWarnActReq.OFF,
            PedEmBrkWarnActReq.ON,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PedEmBrkWarnActReq {
        int OFF = 0;
        int ON = 1;
    }

}

