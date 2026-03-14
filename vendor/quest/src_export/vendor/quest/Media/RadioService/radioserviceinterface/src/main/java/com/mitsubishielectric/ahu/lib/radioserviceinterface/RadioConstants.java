/**
 * @file      RadioConstants.java
 * @brief     This is the Constant class for Radio
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief Constant class for Radio service
 */
public class RadioConstants {

    /**
     * Constant for keeping the RadioConstants.TAG
     */
    public static final String TAG = "RadioService";

    /**
     * Constant for keeping the empty strings
     */
    public static final String EMPTY_STRING = "";

    /**
     * Constant for keeping the sharedPreference name
     */
    public static final String  PREF_RADIO = "PREF_RADIO";

    /**
     * Constant for key representing the last market in sharedPreference.
     */
    public static final String  PREF_LAST_MARKET = "PREF_LAST_MARKET";

    /**
     * Constant to keep back slash.
     */
    public static final String BACK_SLASH = "/";

    /**
     * Constant to indicate key for genre name to store in personal account.
     */
    public static final String RADIO_KEY_GENRE_NAME = "genre_name";

    /**
     * Member variable for keeping preset index.
     */
    public static final String COLUMN_PRESET_INDEX = "PresetIndex";

    /**
     * Constant for keeping the last band key
     */
    public static final String LAST_BAND= "RadioLastBand";

    /**
     * Constant for keeping the last band key
     */
    public static final String PERSONAL_ACNT_KEY_FOR_PRESET= "preset_data";

    /**
     * Constant for keeping the last band key
     */
    public static final String PERSONAL_ACNT_KEY_FOR_RADIO_SETTINGS= "radio_settings_data";

    /**
     * Constant for keeping the last band key for stationInfo
     */
    public static final String PERSONAL_ACNT_KEY_FOR_RADIO_STATION_INFO= "radio_station_info_data";

    /**
     * Constant for keeping the the preset count
     */
    public static final String PERSONAL_ACNT_KEY_FOR_RADIO_PRESET_COUNT= "radio_station_preset_count";

    /**
     * Constant to indicate key for frequency to store in personal account.
     */
    public static final String RADIO_KEY_FREQUENCY = "frequency";

    /**
     * Constant to indicate key for broadcast id to store in personal account.
     */
    public static final String RADIO_KEY_BROADCAST_ID = "broadcastId";

    /**
     * Constant to indicate key for station name to store in personal account.
     */
    public static final String RADIO_KEY_STATION_NAME = "station_name";

    /**
     * Constant to indicate key for station short name to store in personal account.
     */
    public static final String RADIO_KEY_STATION_SHORT_NAME = "station_short_name";

    /**
     * Constant to indicate key for physical id to store in personal account.
     */
    public static final String RADIO_KEY_PHYSICAL_ID = "physical_id";

    /**
     * Constant to indicate key for logical id to store in personal account.
     */
    public static final String RADIO_KEY_LOGICAL_ID = "logical_id";

    /**
     * Constant to indicate key for logical id type to store in personal account.
     */
    public static final String RADIO_KEY_LOGICAL_ID_TYPE = "logical_id_type";

    /**
     * Constant to indicate key for physical id type to store in personal account.
     */
    public static final String RADIO_KEY_PHYSICAL_ID_TYPE = "physical_id_type";

    /**
     * Constant to indicate key for station id info for last mode.
     */
    public static final String RADIO_KEY_STATION_ID_INFO = "station_id_info";

    /**
     * Constant to indicate key for dab service info label.
     */
    public static final String RADIO_KEY_STATION_INFO_DAB_SERVICE_INFO_LABEL = "dab_service_info_label";

    /**
     * Constant to indicate key for dab service info .
     */
    public static final String RADIO_KEY_DAB_SERVICE_INFO = "dab_service_info";

    /**
     * Constant to indicate default string value.
     */
    public static final String DEFAULT_STRING = "Invalid";

    /**
     * Constant to indicate seek up.
     */
    public static final String SEEK_UP = "SEEK_UP";

    /**
     * Constant to indicate seek down.
     */
    public static final String SEEK_DOWN = "SEEK_DOWN";

    /**
     * Constant to indicate tune nobe click.
     */
    public static final String TUNE_NOBE = "TUNE_NOBE";

    /**
     * Constant for passing status of EPG reason.
     */
    public static final String BUNDLE_EPG_REASON = "BUNDLE_EPG_REASON";

    /**
     * Constant for passing status of service id.
     */
    public static final String BUNDLE_SERVICE_ID = "BUNDLE_SERVICE_ID";

    /**
     * Constant for passing status of EPG list.
     */
    public static final String BUNDLE_EPG_LIST = "BUNDLE_EPG_LIST";

    /**
     * Constant to indicate default integer value.
     */
    public static final int DEFAULT_INT = -1 ;

    /**
     * Constant to denote invalid vehicle model
     */
    public static final int INVALID_VEHICLE_CONFIGURATION = 0;

    /**
     * Constant for keeping the Radio Service package name
     */
    public static final String RADIO_SERVICE_PACKAGE_NAME =
                                                     "com.mitsubishielectric.ahu.appservice.radioservice";

    /**
     * Constant for keeping the Radio Service class name
     */
    public static final String RADIO_SERVICE_CLASS_NAME =
                                           "com.mitsubishielectric.ahu.appservice.radioservice.RadioService";

    /**
     * Constant for keeping the IPC Service package name
     */
    public static final String IPC_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice";

    /**
     * Constant for keeping the IPC Service class name
     */
    public static final String IPC_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice.IpcManagerService";

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService";

    /**
     * Constant for keeping the FeatureSet Service package name
     */
    public static final String FEATURESET_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * Constant for keeping the FeatureSet Service class name
     */
    public static final String FEATURESET_SERVICE_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    /**
     * Constant to denote binder type.
     */
    public static final String RADIO_BINDER_TYPE = "binderType";

    /**
     * Constant for popup service.
     */
    public static final String BUNDLE_POPUP_TYPE = "BUNDLE_POPUP_TYPE";

    /**
     * Constant for get genre string Ipc manager.
     */
    public static final String RESOURSE_TYPE_STRING = "string";

    /**
     * Constant for get resource package name.
     */
    public static final String RESOURSE_PACKAGE_NAME = "hmi.common.resources";

    /**
     * Member variable for keeping the radio config handler thread name.
     */
    public static final String RADIO_CONFIG_HANDLER_THREAD_NAME = "RadioConfigHandlerThread";

    /**
     * Constant for tuner result.
     */
    public static final int TUNER_RESULT_ERR_NOTSUPPORT = -1;

    /**
     * Constant for maximum progress count.
     */
    public static final int MAX_SCAN_PROGRESS_COUNT = 100;

    /**
     * Constant value for zero.
     */
    public static final int CONST_ZERO = 0;

    /**
     * Constant value for one.
     */
    public static final int CONST_ONE = 1;

    /**
     * Constant value for two.
     */
    public static final int CONST_TWO = 2;

    /**
     * Constant value for three.
     */
    public static final int CONST_THREE = 3;

    /**
     * Constant value for four.
     */
    public static final int CONST_FOUR = 4;

    /**
     * Constant value for five.
     */
    public static final int CONST_FIVE = 5;

    /**
     * Constant value for six.
     */
    public static final int CONST_SIX = 6;

    /**
     * Constant value for seven.
     */
    public static final int CONST_SEVEN = 7;

    /**
     * Constant value for eight.
     */
    public static final int CONST_EIGHT = 8;

    /**
     * Constant for the AIDL notifications
     */
    public static final int AIDL_NOTIFY_BAND_CHANGE = 1;
    public static final int AIDL_NOTIFY_STATION_CHANGE = 2;
    public static final int AIDL_NOTIFY_METADATA_CHANGE = 3;
    public static final int AIDL_NOTIFY_SCAN_PROGRESS = 4;
    public static final int AIDL_NOTIFY_REQUEST_STATION_LIST_STATUS = 5;
    public static final int AIDL_NOTIFY_REQUEST_STATION_LIST_UPDATE = 6;
    public static final int AIDL_NOTIFY_PRESET_STATUS = 7;
    public static final int AIDL_NOTIFY_TUNE_STATUS = 8;
    public static final int AIDL_NOTIFY_TUNE_SCAN_CONTINUE_STATUS = 9;
    public static final int AIDL_NOTIFY_TUNE_SCAN_COMPLETE_STATUS = 10;
    public static final int AIDL_NOTIFY_SEEK_STATUS = 11;
    public static final int AIDL_NOTIFY_TUNER_STATE_CHANGE = 12;
    public static final int AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_STATUS = 13;
    public static final int AIDL_NOTIFY_STATION_LIST_SIZE = 14;
    public static final int AIDL_NOTIFY_RADIO_ACTIVE_CHANGED = 15;
    public static final int AIDL_NOTIFY_SCAN_RESULT_CANCEL = 16;
    public static final int AIDL_NOTIFY_TUNE_SCAN_COMPLETE = 17;
    public static final int AIDL_NOTIFY_AUDIO_STATE_CHANGED = 18;
    public static final int AIDL_NOTIFY_CANCEL_STATION_SCAN = 19;
    public static final int AIDL_NOTIFY_RADIO_ANNOUNCEMENT = 20;
    public static final int AIDL_NOTIFY_RADIO_MULTI_ANNOUNCEMENT = 21;
    public static final int AIDL_NOTIFY_RADIO_ANNOUNCEMENT_COMPLETE = 22;
    public static final int AIDL_NOTIFY_TUNER_INITIALIZE = 23;
    public static final int AIDL_NOTIFY_FAILED_STATION_FETCHING = 24;
    public static final int AIDL_NOTIFY_STATION_LOGO_CHANGED = 25;
    public static final int AIDL_NOTIFY_ALBUM_ART_CHANGED = 26;
    public static final int AIDL_NOTIFY_REQUEST_ALBUM_ART = 27;
    public static final int AIDL_NOTIFY_PRESET_ACCOUNT_CHANGE = 28;
    public static final int AIDL_NOTIFY_RADIO_CONNECTED = 29;
    public static final int AIDL_NOTIFY_RADIO_DISCONNECTED = 30;
    public static final int AIDL_NOTIFY_RADIO_FW_DISCONNECTED = 31;
    public static final int AIDL_NOTIFY_ANNOUNCEMENT_CHANGE = 32;
    public static final int AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE = 33;
    public static final int AIDL_NOTIFY_RADIO_ANNOUNCEMENT_STATUS_BAR = 34;
    public static final int AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY = 35;
    public static final int AIDL_NOTIFY_RADIO_EPG_LIST_UPDATE = 36;
    public static final int AIDL_NOTIFY_TIME_FORMAT = 37;
    public static final int AIDL_NOTIFY_AF_STATUS_CHANGE = 38;
    public static final int AIDL_NOTIFY_SLIDE_SHOW_STATUS_CHANGE = 39;
    public static final int AIDL_NOTIFY_RADIO_KEYSENSE_POPUP_STATUS = 40;


    /**
     * Constant for keeping the station list last index
     */
    public static final int STATION_LIST_LAST_INDEX = 4;

    /**
     * Constant for keeping the station list first index
     */
    public static final int STATION_LIST_FIRST_INDEX = 0;

    /**
     * Constant for keeping that no row exist in preset manager db.
     */
    public static final int ROW_NOT_EXIST_IN_DB = 0;

    /**
     * Constant for keeping resultant value after frequency division in FM
     */
    public static final int FREQ_ROUNDING_RESULT = 0;

    /**
     * Constant for keeping the AM start frequency.
     */
    public static final int AM_LOWER_FREQUENCY = 530;

    /**
     * Constant for keeping the DAB start frequency.
     */
    public static final int DAB_LOWER_FREQUENCY = 174928 ;

    /**
     * Constant for keeping the DAB end frequency for EU region.
     */
    public static final int DAB_UPPER_FREQUENCY_EU = 293200 ;

    /**
     * Constant for keeping the DAB end frequency for Australia region.
     */
    public static final int DAB_UPPER_FREQUENCY_AU = 229072 ;

    /**
     * Constant for keeping the DAB start frequency for ROW region.
     */
    public static final int DAB_LOWER_FREQUENCY_ROW = 175280 ;

    /**
     * Constant for keeping the DAB end frequency for ROW region.
     */
    public static final int DAB_UPPER_FREQUENCY_ROW = 214736 ;

    /**
     * Constant for keeping the DAB step range.
     */
    public static final int DAB_SPACING = 1712;

    /**
     * Constant to indicate key for band to store in personal account.
     */
    public static final String RADIO_KEY_BAND = "band";

    /**
     * Constant to indicate key for traffic Announcement to store in personal account.
     */
    public static final String RADIO_TRAFFIC_ANNOUNCEMENT_RES = "traffic_Announcement";

    /**
     * Constant to indicate key for dab announcement to store in personal account.
     */
    public static final String RADIO_DAB_ANNOUNCEMENT_RES = "dab_announcement";

    /**
     * Constant to indicate key for alternative frequency to store in personal account.
     */
    public static final String RADIO_ALTERNATIVE_FREQUENCY_RES = "alternative frequency";

    /**
     * Constant to indicate key for regional to store in personal account.
     */
    public static final String RADIO_REGIONAL_RES = "regional";

    /**
     * Constant to indicate key for emergency alarm to store in personal account.
     */
    public static final String RADIO_EMERGENCY_ALARM_RES = "emergency_alarm";

    /**
     * Constant to indicate key for dab event announcement to store in personal account.
     */
    public static final String RADIO_DAB_EVENT_ANNOUNCEMENT_RES = "dab_event_announcement";

    /**
     * Constant to indicate key for dab alarm to store in personal account.
     */
    public static final String RADIO_DAB_ALARM = "dab_alarm";

    /**
     * Constant to indicate key for dab financial report to store in personal account.
     */
    public static final String RADIO_DAB_FINANCIAL_REPORT_RES = "dab_financial_report";

    /**
     * Constant to indicate key for dab news flash to store in personal account.
     */
    public static final String RADIO_DAB_NEWS_FLASH_RES = "dab_news_flash";

    /**
     * Constant to indicate key for dab program information to store in personal account.
     */
    public static final String RADIO_DAB_PROGRAM_INFORMATION_RES = "dab_program_information";

    /**
     * Constant to indicate key for dab special event to store in personal account.
     */
    public static final String RADIO_DAB_SPECIAL_EVENT_RES = "dab_special_event";

    /**
     * Constant to indicate key for dab sport event to store in personal account.
     */
    public static final String RADIO_DAB_SPORT_REPORT_RES = "dab_sport_event";

    /**
     * Constant to indicate key for dab transport flash to store in personal account.
     */
    public static final String RADIO_DAB_TRANSPORT_FLASH_RES = "dab_transport_flash";

    /**
     * Constant to indicate key for dab warning announcement to store in personal account.
     */
    public static final String RADIO_DAB_WARNING_ANNOUNCEMENT_RES = "dab_warning_announcement";

    /**
     * Constant to indicate key for dab warning announcement to store in personal account.
     */
    public static final String RADIO_DAB_WEATHER_FLASH_RES = "dab_weather_announcement";

    /**
     * Constant to indicate key for dab warning announcement to store in personal account.
     */
    public static final String RADIO_DAB_ROAD_TRAFFIC_FLASH_RES = "dab_road_traffic_announcement";

    /**
     * Constant to indicate key for dab select all to store in personal account.
     */
    public static final String RADIO_DAB_SELECT_ALL_RES = "dab_select_all";

    /**
     * Constant to indicate key for station info band mode to store in personal account.
     */
    public static final String RADIO_STATION_INFO_BAND_MODE_RES = "station_info_band_mode";

    /**
     * Constant to indicate key for station info frequency to store in personal account.
     */
    public static final String RADIO_STATION_INFO_FREQUENCY_RES = "station_info_frequency";

    /**
     * Constant to indicate key for station info signal strength to store in personal account.
     */
    public static final String RADIO_STATION_INFO_SIGNAL_STRENGTH_RES = "station_info_signal_strength";

    /**
     * Constant to indicate key for station info station name to store in personal account.
     */
    public static final String RADIO_STATION_INFO_STATION_NAME_RES = "station_info_station_name";

    /**
     * Constant to indicate key for station info service short name to store in personal account.
     */
    public static final String RADIO_STATION_INFO_SERVICE_SHORT_NAME_RES = "station_info_service_short_name";

    /**
     * Constant to indicate key for station info genre name to store in personal account.
     */
    public static final String RADIO_STATION_INFO_GENRE_NAME_RES = "station_info_genre_name";

    /**
     * Constant to indicate key for Slide Show settings type to store in personal account.
     */
    public static final String RADIO_SLIDE_SHOW_SETTINGS_TYPE_RES = "slide_show_settings_type";

    /**
     * Constant to indicate key for station info traffic program to store in personal account.
     */
    public static final String RADIO_STATION_INFO_TRAFFIC_PROG_RES = "station_info_traffic_prog";

    /**
     * Constant to indicate key for station info traffic announcement active to store in personal account.
     */
    public static final String RADIO_STATION_INFO_TRAFFIC_ANNOUNCMNT_RES = "station_info_traffic_announcmnt";

    /**
     * Constant for keeping the AM end frequency.
     */
    public static final int AM_UPPER_FREQUENCY = 1710;

    /**
     * Constant for keeping the FM start frequency.
     */
    public static final int FM_LOWER_FREQUENCY = 87500;

    /**
     * Constant for keeping the FM end frequency.
     */
    public static final int FM_UPPER_FREQUENCY = 108000;

    /**
     * Constant for keeping the FM start frequency in hmi.
     */
    public static final int STATION_FM_FIRST_LIMIT = 875;

    /**
     * Constant for keeping the FM end frequency in hmi.
     */
    public static final int STATION_FM_LAST_LIMIT = 1080;

    /**
     * Constant for keeping the AM step range.
     */
    public static final int AM_STEP_SIZE = 10;

    /**
     * Constant for keeping the EIK sub retry count.
     */
    public static final int EIK_RETRY_COUNT = 10;

    /**
     * Constant for rounding frequency.
     */
    public static final int FREQ_ROUNDING_INDEX = 1;

    /**
     * Constant for keeping the FM step range.
     */
    public static final int FM_STEP_SIZE = 100;

    /**
     * Constant for keeping the FM  division factor
     */
    public static final int FM_FREQUENCY_DIVISION = 1000;

    /**
     * Constant for keeping the station list index increment/decrement
     */
    public static final int STATION_LIST_INDEX_INC_DEC = 1;

    /**
     * Constant for keeping the progress status
     */
    public static final int SCAN_PROGRESS = 2;

    /**
     * Constant for keeping the random constant
     */
    public static final int RANDOM_FACTOR = 10;

    /**
     * Constant for keeping the reminder constant
     */
    public static final int REMINDER_FACTOR = 2;

    /**
     * Constant for keeping the default value
     */
    public static final int DEFAULT_VALUE = 0;

    /**
     * Constant for keeping the default value
     */
    public static final int DEFAULT_ONE = 1;
    /**
     * Constant for keeping invalid value
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Constant for keeping TRAFFIC_ENABLE value
     */
    public static final int TRAFFIC_ENABLE = 40;

    /**
     * Constant for keeping TRAFFIC_DISABLE value
     */
    public static final int TRAFFIC_DISABLE = 41;

    /**
     * Constant for keeping DAB_ANNOUNCEMENT_DISABLE
     * with back button click
     */
    public static final int DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON = -999;

    /**
     * Constant for keeping DAB_ANNOUNCEMENT_ENABLE
     * with back button click
     */
    public static final int DAB_ANNOUNCEMENT_ENABLE_BACK_BUTTON = -988;

    /**
     * Constant for keeping DAB_ANNOUNCEMENT_ENABLE value
     */
    public static final int DAB_ANNOUNCEMENT_ENABLE = 50;

    /**
     * Constant for keeping DAB_ANNOUNCEMENT_ENABLE value
     */
    public static final int DAB_ANNOUNCEMENT_DISABLE = 51;

    /**
     * Constant for keeping max item count for preset
     */
    public static final int PRESET_ITEM_MAX_COUNT = 24;

    /**
     * Constant for keeping the timer delay to update HMI while fast seek in AM band
     */
    public static final int FAST_SEEK_STATION_UPDATE_DELAY_AM = 200;

    /**
     * Constant for keeping the timer delay to update HMI while fast seek in FM band
     */
    public static final int FAST_SEEK_STATION_UPDATE_DELAY_FM = 100;

    /**
     * Constant for keeping the band traversal times while fast seek
     */
    public static final int BAND_TRAVERSAL_TIMES = 2;

    /**
     * Constant for keeping the index subtraction factor
     */
    public static final int STATION_INDEX_SUBTRACTION_FACTOR = 1;

    /**
     * Constant for keeping the preset index addition factor
     */
    public static final int PRESET_INDEX_ADDITION_FACTOR = 1;

    /**
     * Constant for keeping the index
     */
    public static final int INDEX = 0;

    /**
     * Constant for keeping the dummy value passing through the handler
     */
    public static final int HANDLER_DUMMY_VALUE = 0;

    /**
     * Constant for keeping the preset starting index
     */
    public static final int PRESET_START_INDEX = 0;

    /**
     * Constant for keeping the Radio starting index
     */
    public static final int RADIO_SETTING_START_INDEX = 0;

    /**
     * Constant for keeping the Radio staton info starting index
     */
    public static final int RADIO_STATION_INFO_START_INDEX = 0;

    /**
     * Constant for keeping the zero value
     */
    public static final int ZERO_VALUE = 0;

    /**
     * Constant for keeping the one value
     */
    public static final int ONE_VALUE = 1;

    /**
     * Constant for keeping the two value
     */
    public static final int TWO_VALUE = 2;

    /**
     * Constant for keeping the two value
     */
    public static final int THREE_VALUE = 3;

    /**
     * Constant for keeping maximum fm station count
     */
    public static final int MAX_FM_STATION_COUNT = 50;

    /**
     * Constant for keeping maximum am station count
     */
    public static final int MAX_AM_STATION_COUNT = 50;

    /**
     * Constant for keeping maximum dab station count
     */
    public static final int MAX_DAB_STATION_COUNT = 1024;

    /**
     * Constant for keeping min scan  value
     */
    public static final float MIN_VALUE = 0;

    /**
     * Constant for keeping max scan value
     */
    public static final float MAX_VALUE = 100;

    /**
     * Constant for keeping default step size
     */
    public static final int DEFAULT_STEP_SIZE = 1;

    /**
     * Constant for keeping DAB linking value.
     */
    public static final String DAB_LINKING_VALUE = "dabLinkingStatus";

    /**
     * Constant for keeping FM linking value.
     */
    public static final String FM_LINKING_VALUE = "fmLinkingStatus";

    /**
     * Constant to keep log message for result.
     */
    public static final String TAG_RESULT = "result : ";

    /**
     * Constant to keep log message for band.
     */
    public static final String TAG_BAND = "band: ";

    

    /**
     * Constant to keep log message for tuner type.
     */
    public static final String TAG_TUNER_TYPE = " tunerType: ";

    /**
     * Constant to keep log message for status.
     */
    public static final String TAG_STATUS = "status: ";

    /**
     * Key used for fetching corresponding market area.
     */
    public static final String PROXY_MARKET_AREA = "PROXI_MARKET_AREA";

    /**
     * Constant for keeping the station or album art directory
     */
    public static final String DAB_IMAGES_DIRECTORY = "DabArt";

    /**
     * Constant for keeping the station logo name prefix
     */
    public static final String DAB_STATION_LOGO_NAME = "station_logo";

    /**
     * Constant for keeping the album art name prefix
     */
    public static final String DAB_ALBUM_ART_NAME = "album_art";

    /**
     * Constant for keeping the default image format.
     */
    public static final String FORMAT_JPG = ".jpg";

    /**
     * Constant used for authority of file provider.
     */
    public static final String FILE_PROVIDER_AUTHORITY =
            "com.mitsubishielectric.ahu.appservice.radioservice.fileprovider";

    /**
     * Constant for keeping package name of media application.
     */
    public static final String MEDIA_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.media";

    /**
     * Constant for indicating invalid album art image
     */
    public static final int ALBUMART_INVALID_IMAGE = 0;

    /**
     * Constant to indicate key for preset channel logo to store in personal account.
     */
    public static final String PRESET_CHANNEL_LOGO = "preset_channel_logo";

    /**
     * Constant to indicate key for preset channel wsid to store in personal account.
     */
    public static final String PRESET_CHANNEL_WSID = "preset_channel_wsid";

    /**
     * Constant to indicate key for preset content type to store in personal account.
     */
    public static final String PRESET_CHANNEL_TYPE = "preset_channel_type";

    /**
     * Constant to indicate key for preset channel name to store in personal account.
     */
    public static final String PRESET_CHANNEL_NAME = "preset_channel_name";

    /**
     * Constant to indicate key for preset artist name to store in personal account.
     */
    public static final String PRESET_ARTIST_NAME = "preset_artist_name";

    /**
     * Constant to indicate key for preset channel description to store in personal account.
     */
    public static final String PRESET_CHANNEL_DESCRIPTION = "preset_channel_description";

    /**
     * Constant to indicate key for preset score to store in personal account.
     */
    public static final String PRESET_SCORE = "preset_score";

    /**
     * Constant to indicate key for preset channel availability to store in personal account.
     */
    public static final String PRESET_CHANNEL_AVAILABILITY = "preset_channel_availability";

    /**
     * Constant to indicate key for preset preset content type to store in personal account.
     */
    public static final String PRESET_SOURCE_TYPE = "preset_content_type";

    /**
     * Constant to keep preset source radio.
     */
    public static final int PRESET_SOURCE_RADIO = 0;

    /**
     * Constant to keep preset source sirius.
     */
    public static final int PRESET_SOURCE_SIRIUS = 1;

    /**
     * Constant for keeping invalid value
     */
    public static final String INVALID_STRING_VALUE = "";

    /**
     * Key used for fetching corresponding country code.
     */
    public static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";

    /**
     * Key used for fetching FM2 presence.
     */
    public static final String PROXI_FM2_PRESENCE = "PROXI_FM2_PRESENCE";

    /**
     * Key used for fetching DAB presence.
     */
    public static final String PROXI_DAB_PRESENCE = "PROXI_DAB_PRESENCE";

    /**
     * Key used for fetching PROXI_AUDIO_REPETITION.
     */
    public static final String PROXI_AUDIO_REPETITION = "PROXI_AUDIO_REPETITION";

    /**
     * Key used for fetching PROXI_CLUSTER_DISPLAY_TYPE.
     */
    public static final String PROXI_CLUSTER_DISPLAY_TYPE = "PROXI_CLUSTER_DISPLAY_TYPE";

    /**
     * Key used for fetching PROXI_MODEL_YEAR.
     */
    public static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";

    /**
     * Constant value for proxy present.
     */
    public static final int PROXI_PRESENT = 1;

    /**
     * Constant value for proxy absent.
     */
    public static final int PROXI_ABSENT = 0;

    /**
     * Constant for keeping the AM start frequency for Europe.
     */
    public static final int AM_LOWER_FREQUENCY_EUROPE = 531;

    /**
     * Constant for keeping the AM upper frequency for Europe.
     */
    public static final int AM_UPPER_FREQUENCY_EUROPE = 1611;

    /**
     * Constant for keeping the AM step size.
     */
    public static final int AM_SPACING = 10;

    /**
     * Constant for keeping the AM step size for europe.
     */
    public static final int AM_SPACING_EUROPE = 9;

    /**
     * Constant for keeping the FM start frequency for Brazil.
     */
    public static final int FM_LOWER_FREQUENCY_BRAZIL = 76000;

    /**
     * Constant for keeping the FM end frequency for Brazil.
     */
    public static final int FM_UPPER_FREQUENCY_BRAZIL = 108000;

    /**
     * Constant for keeping the FM start frequency for South America.
     */
    public static final int FM_LOWER_FREQUENCY_SA = 87500;

    /**
     * Constant for keeping the FM end frequency for South America.
     */
    public static final int FM_UPPER_FREQUENCY_SA = 108000;

    /**
     * Constant for keeping the FM start frequency for JAPAN.
     */
    public static final int FM_LOWER_FREQUENCY_JAPAN = 76000;

    /**
     * Constant for keeping the FM end frequency for JAPAN.
     */
    public static final int FM_UPPER_FREQUENCY_JAPAN = 95000;

    /**
     * Constant for keeping the FM start frequency for North America.
     */
    public static final int FM_LOWER_FREQUENCY_NA = 87700;

    /**
     * Constant for keeping the FM end frequency for North America.
     */
    public static final int FM_UPPER_FREQUENCY_NA = 107900;

    /**
     * Constant for keeping the FM start frequency for Europe.
     */
    public static final int FM_LOWER_FREQUENCY_EU = 87500;

    /**
     * Constant for keeping the FM end frequency Europe.
     */
    public static final int FM_UPPER_FREQUENCY_EU = 108000;

    /**
     * Constant for keeping the FM step size.
     */
    public static final int FM_SPACING = 100;

    /**
     * Constant for keeping the FM step size for South and North America.
     */
    public static final int FM_SPACING_AMERICA = 200;

    /**
     * Constant for keeping the FM step size for Europe.
     */
    public static final int FM_SPACING_EU = 50;

    /**
     * Constant for keeping the key of parameter for preset key.
     */
    public static final String PRESET_KEY = "preset_key";

    /**
     * Constant for keeping the key of parameter for preset key.
     */
    public static final String PRESET_DATA = "get_preset_data";

    /**
     * Constant for keeping the key of parameter for get_preset_count.
     */
    public static final String PRESET_COUNT = "get_preset_count";

    /**
     * Constant for keeping the setting disable value
     */
    public static final int SETTINGS_DISABLE = 0;

    /**
     * Constant for keeping the setting disable value
     */
    public static final int SETTINGS_ENABLE = 1;

    /**
     * Constant for keeping the Success value
     */
    public static final int SUCCESS_VALUE = 1;

    /**
     * Constant for keeping the AM start frequency for Australia.
     */
    public static final int AM_LOWER_FREQUENCY_AUSTRALIA = 531;

    /**
     * Constant for keeping the AM upper frequency for Australia.
     */
    public static final int AM_UPPER_FREQUENCY_AUSTRALIA = 1701;

    /**
     * Constant for keeping the AM step size for Australia.
     */
    public static final int AM_SPACING_AUSTALIA = 9;

    /**
     * Constant for keeping the AM start frequency for ROW.
     */
    public static final int AM_LOWER_FREQUENCY_ROW = 531;

    /**
     * Constant for keeping the AM upper frequency for ROW.
     */
    public static final int AM_UPPER_FREQUENCY_ROW = 1602;

    /**
     * Constant for keeping the AM step size for ROW.
     */
    public static final int AM_SPACING_ROW = 9;

    /**
     * Constant for keeping the AM start frequency for Japan.
     */
    public static final int AM_LOWER_FREQUENCY_JAPAN = 522;

    /**
     * Constant for keeping the AM upper frequency for Japan.
     */
    public static final int AM_UPPER_FREQUENCY_JAPAN = 1629;

    /**
     * Constant for keeping the AM step size for Japan.
     */
    public static final int AM_SPACING_JAPAN = 9;

    /**
     * Constant for keeping the AM start frequency for China.
     */
    public static final int AM_LOWER_FREQUENCY_CHINA = 531;

    /**
     * Constant for keeping the AM upper frequency for China.
     */
    public static final int AM_UPPER_FREQUENCY_CHINA = 1629;

    /**
     * Constant for keeping the AM step size for China.
     */
    public static final int AM_SPACING_CHINA = 9;

    /**
     * Constant for keeping the AM start frequency for South Korea.
     */
    public static final int AM_LOWER_FREQUENCY_SK = 531;

    /**
     * Constant for keeping the AM upper frequency for South Korea.
     */
    public static final int AM_UPPER_FREQUENCY_SK = 1602;

    /**
     * Constant for keeping the AM step size for South Korea.
     */
    public static final int AM_SPACING_SK = 9;

    /**
     * Constant for keeping the maximum frequency length europe.
     */
    public static final int MAX_FREQUENCY_LENGTH_EUROPE = 5;

    /**
     * Constant for keeping the europe frequency length four.
     */
    public static final int MAX_FREQUENCY_LENGTH_FOUR_EUROPE = 4;

    /**
     * Constant for keeping the DAB album art compression rate.
     */
    public static final int ALBUM_ART_COMPRESSION_RATE = 80;

    /**
     * Constant for keeping the is preset default key for personal account.
     */
    public static final String IS_DEFAULT_PRESET = "isPresetDefault";

    /**
     * Constant for keeping the tuner status type none
     */
    public static final int TUNER_USESTATUS_TYPE_NONE = RadioCommon.TUNER_USESTATUS_TYPE_NONE;

    /**
     * Constant for keeping the tuner status type am
     */
    public static final int TUNER_USESTATUS_TYPE_AM = RadioCommon.TUNER_USESTATUS_TYPE_AM;

    /**
     * Constant for keeping the tuner status FM Tuned(No PhaseDiversity)
     */
    public static final int TUNER_USESTATUS_TYPE_FM_NOPD = RadioCommon.TUNER_USESTATUS_TYPE_FM_NOPD;

    /**
     * Constant for keeping the tuner status FM Tuned(PhaseDiversity)
     */
    public static final int TUNER_USESTATUS_TYPE_FM_PD = RadioCommon.TUNER_USESTATUS_TYPE_FM_PD;

    /**
     * Constant for keeping the tuner status FM Tuned(Back Search)
     */
    public static final int TUNER_USESTATUS_TYPE_FM_BGS = RadioCommon.TUNER_USESTATUS_TYPE_FM_BGS;

    /**
     * Constant for keeping the tuner status FM Tuned(AF Check)
     */
    public static final int TUNER_USESTATUS_TYPE_FM_AF = RadioCommon.TUNER_USESTATUS_TYPE_FM_AF;

    /**
     * Constant for keeping the tuner status FM Tuned(Link Tuned)
     */
    public static final int TUNER_USESTATUS_TYPE_FM_LINK = RadioCommon.TUNER_USESTATUS_TYPE_FM_LINK;

    /**
     * Constant for keeping DAB tune status
     */
    public static final int TUNER_USESTATUS_TYPE_DAB = RadioCommon.TUNER_USESTATUS_TYPE_DAB;

    /**
     * Constant for keeping status DAB Tuned(Back Search)
     */
    public static final int TUNER_USESTATUS_TYPE_DAB_BGS = RadioCommon.TUNER_USESTATUS_TYPE_DAB_BGS;

    /**
     * Constant for keeping status DAB Tuned(Link Tuned)
     */
    public static final int TUNER_USESTATUS_TYPE_DAB_LINK = RadioCommon.TUNER_USESTATUS_TYPE_DAB_LINK;

    /**
     * Constant to keep the maximum length of dab station name to be show in status bar.
     */
    public static final int STATUS_BAR_DAB_STATION_MAX_LENGTH = 8;

    /**
     * Constant to indicate logical id for SXM channel content in personal account service.
     */
    public static final String SXM_KEY_CHANNEL_CONTENT = "sxm_channel_content";

    /**
     * Constant to indicate logical id for SXM channel name in personal account service.
     */
    public static final String SXM_CHANNEL_NAME = "sxm_channel_name";

    /**
     * Constant to indicate logical id for SXM channel number in personal account service.
     */
    public static final String SXM_CHANNEL_NUMBER = "sxm_channel_number";

    /**
     * Constant to indicate logical id for SXM channel content in personal account service.
     */
    public static final String SXM_CHANNEL_WSID= "sxm_channel_wsid";

    /**
     * Constant to indicate the team id for SXM sports team.
     */
    public static final String SXM_TEAM_ID = "sxm_team_id";

    /**
     * Constant to indicate the league id of the team.
     */
    public static final String SXM_LEAGUE_ID = "sxm_league_id";

    /**
     * Constant to indicate the team key for SXM sports team.
     */
    public static final String SXM_TEAM_KEY = "sxm_team_key";

    /**
     * Constant to indicate logical id for SXM channel content in personal account service.
     */
    public static final String SXM_CHANNEL_LOGO = "sxm_channel_logo";

    /**
     * Constant to indicate logical id for SXM channel content type in personal account service.
     */
    public static final String SXM_CHANNEL_CONTENT_TYPE = "sxm_channel_content_type";

    /**
     * Constant to indicate the channel availability.
     */
    public static final String SXM_CHANNEL_AVAILABILITY = "sxm_channel_availability";

    /**
     * Constant to indicate block explicit status of channel.
     */
    public static final String SXM_CHANNEL_IS_MATURE = "sxm_channel_mature_status";

    /**
     * Constant to indicate Text id from Resourcemanager for String FM
     */
    public static final String SOURCE_RADIO_FM_SHORT_NAME = "cluster_fm_text";

    /**
     * Constant to indicate Text id from Resourcemanager for String AM
     */
    public static final String SOURCE_RADIO_AM_SHORT_NAME = "cluster_am_text";

    /**
     * Constant to indicate Text id from Resourcemanager for String DAB
     */
    public static final String SOURCE_RADIO_DAB_SHORT_NAME = "cluster_dab_text";

    /**
     * Constant to indicate Text id from Resource manager for String DAB Unknown artist
     */
    public static final String SOURCE_RADIO_DAB_UNKNOWN = "cluster_unknown_text";
    
    /**
     * Constant to indicate Text id from Resource manager for String TA text
     */
    public static final String SOURCE_RADIO_TA_TEXT = "cluster_traffic_announcement_text";

    /**
     * Constant to add space in between text.
     */
    public static final String STRING_SPACE = " ";

    /**
     * Constant to indicate key for service link status in last mode.
     */
    public static final String RADIO_KEY_SERVICE_LINK_STATUS = "service_link_status";

    /**
     * Hyphen string Id.
     */
    public static final String HYPHEN_STRING_SPACE = "- ";

    /**
     * Constant to check null string
     */
    public static final String STRING_NULL = "null";

    /**
     * Constant to store the maximum list size to notify hmi.
     */
    public static final int MAX_LIST_SIZE_TO_TRANSACT = 128;

    /**
     * AMM integer value for FM
     */
    public static final int BAND_FM_AMM = 16;
    /**
     * AMM integer value for DAB
     */
    public static final int BAND_DAB_AMM = 17;

    /**
     *@brief This is private the default constructor for RadioConstants
     */
    private RadioConstants() {
    }

    /**
     * All source type constants will be added here
     */
    @IntDef({Band.BAND_FM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Band {
        int BAND_OFF = 1001;
        int BAND_AM = 0;
        int BAND_FM = 1;
        int BAND_DAB = 1003;
        int BAND_CURRENT = 1000;
        int NONE = -1;
    }

    /**
     * All Tuner Result type constants will be added here
     */
    @IntDef({TunerResult.TUNER_RESULT_SUCCESS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TunerResult {
        int TUNER_RESULT_SUCCESS = 0;
        int TUNER_RESULT_FAILED = -1;
        int TUNER_RESULT_ERR_INIT = -2;
        int TUNER_RESULT_ERR_NOTSUPPORT = -5;
        int TUNER_RESULT_ERR_PARAM = -3;
        int TUNER_RESULT_ERR_VALIANT = -4;
    }

    /**
     * All seek mode constants will be added here
     */
    @IntDef({SeekMode.SEEK_MODE_NORMAL})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeekMode {
        int SEEK_MODE_NORMAL = 0;
        int SEEK_MODE_PICODE = 2;
    }

    /**
     * All scan mode constants will be added here
     */
    @IntDef({ScanMode.TUNESCAN_MODE_NORMAL})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScanMode {
        int TUNESCAN_MODE_NORMAL = 0;
        int TUNESCAN_MODE_PICODE = 2;
    }

    /**
     * All seek direction constants will be added here
     */
    @IntDef({Direction.DIRECTION_UP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Direction {
        int DIRECTION_UP = 0;
        int DIRECTION_DOWN = 1;
    }

    /**
     * All tuner type constants will be added here
     */
    @IntDef({TunerType.TUNER_TYPE_MAIN})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TunerType {
        int TUNER_TYPE_MAIN = 0;
        int TUNER_TYPE_SUB = 1;
        int TUNER_TYPE_PHASEDIVER = 2;
        int TUNER_TYPE_MAX = TUNER_TYPE_PHASEDIVER;
        int TUNER_TYPE_MIN = TUNER_TYPE_MAIN;
    }

    /**
     * All tuner scan type constants will be added here
     */
    @IntDef({TunerScanType.TUNER_SCAN_TYPE_FORETUNER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TunerScanType {
        int TUNER_SCAN_TYPE_FORETUNER = 1;
        int TUNER_SCAN_TYPE_BCAKTUNER = 2;
        int TUNER_SCAN_TYPE_FORETUNER_MAX = 2;
        int TUNER_SCAN_TYPE_FORETUNER_MIN = 1;
    }

    /**
     * All seek and scan cancel type constants will be added here
     */
    @IntDef({CancelType.CANCEL_TYPE_CANCEL})
    @Retention(RetentionPolicy.SOURCE)
    public @interface CancelType {
        int CANCEL_TYPE_CANCEL = 0;
        int CANCEL_TYPE_STOP = 1;
    }

    /**
     * All mute type constants will be added here
     */
    @IntDef({MuteType.MUTE_TYPE_AUDIO_MUTE_OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MuteType {
        int MUTE_TYPE_AUDIO_MUTE_OFF = 1;
        int MUTE_TYPE_AUDIO_MUTE_ON = 2;
    }

    /**
     * All seek results constants will be added here
     */
    @IntDef({SeekResult.SEEK_RESULT_SUCCESS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeekResult {
        int SEEK_RESULT_SUCCESS = 0;
        int SEEK_RESULT_STOP = 1;
        int SEEK_RESULT_CANCEL = 2;
        int SEEK_RESULT_FAILED = 3;
        int SEEK_RESULT_CHANGE_SCAN = 4;
    }

    /**
     * All scan results constants will be added here
     */
    @IntDef({TuneScanResult.TUNESCAN_RESULT_STOP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TuneScanResult {
        int TUNESCAN_RESULT_STOP = 1;
        int TUNESCAN_RESULT_CANCEL = 2;
        int TUNESCAN_RESULT_FAILED = 3;
        int TUNESCAN_RESULT_CHANGE_SEEK = 4;
    }

    /**
     * All request result constants will be added here
     */
    @IntDef({RequestResult.REQUEST_RESULT_COMPLETE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RequestResult {
        int REQUEST_RESULT_COMPLETE = 5;
        int REQUEST_RESULT_CANCEL = 6;
    }


    /**
     * All sort order constants will be added here
     */
    @IntDef({SORT_ORDER.SORT_ORDER_ASCENDING})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SORT_ORDER {
        int SORT_ORDER_ASCENDING = 0;
        int SORT_ORDER_DESCENDING = 1;
    }


    /**
     * All sort mode constants will be added here
     */
    @IntDef({SORT_MODE.SORT_MODE_FREQUENCY,
            SORT_MODE.SORT_MODE_SERVICENAME,
            SORT_MODE.SORT_MODE_SERVICEID,
            SORT_MODE.SORT_MODE_PTYCODE,
            SORT_MODE.SORT_MODE_SIGNALSTRENGTH})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SORT_MODE {
        int SORT_MODE_FREQUENCY = 0;
        int SORT_MODE_SERVICENAME = 1;
        int SORT_MODE_SERVICEID = 2;
        int SORT_MODE_PTYCODE = 3;
        int SORT_MODE_SIGNALSTRENGTH = 4;
    }

    /**
     * All interface id constants will be added here
     */
    @IntDef({INTERFACE_ID.SET_BAND})
    @Retention(RetentionPolicy.SOURCE)
    public @interface INTERFACE_ID {
        int SET_BAND = 1;
        int TUNE = 2;
        int PRESET_TUNE = 3;
        int STEP = 4;
        int SEEK = 5;
        int SCAN = 6;
        int SEEK_CANCEL = 7;
        int SEEK_STOP = 8;
        int INIT = 9;
        int SCAN_CANCEL = 10;
        int TUNE_SCAN = 11;
        int INVALID = -1;
    }

    /**
     * Radio Am/Fm confirmation tone types.
     */
    public @interface confirmationTones{
        int CONFIRMATION_TONE_1 = 0;
        int CONFIRMATION_TONE_2 = 1;
        int CONFIRMATION_TONE_3 = 2;
        int FX_KEYPRESS_INVALID = 9;
    }

    /**
     * Radio action types.
     */
    public @interface ActionTypes{
        int ACTION_START = 0;
        int ACTION_STOP = 1;
    }

    /**
     * ExternalInputKey service events
     */
    public @interface ExtInputKeyAidlNotification {
        int PRESET_ADVANCE_PRESS = 1;
        int SCREEN_ON_OFF = 2;
    }

    /**
     * Constant for the engineering mode AIDL notifications.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface EngModeAidlNotification {
        int NOTIFY_START = 1;
        int NOTIFY_END = 2;
        int NOTIFY_SIGNAL_QUALITY_AM = 3;
        int NOTIFY_SIGNAL_QUALITY_FM = 4;
        int NOTIFY_ANTENNA_STATUS = 5;
        int NOTIFY_CURRENT_STATION = 6;
        int NOTIFY_TUNE_COMPLETE = 7;
        int NOTIFY_STEP_COMPLETE = 8;
        int NOTIFY_SEEK_COMPLETE = 9;
        int NOTIFY_CHANGE_BAND = 10;
        int NOTIFY_HISTORICAL_DATA = 11;
        int NOTIFY_REQUEST_RESULT = 12;
        int NOTIFY_READ_DEVICE = 13;
        int NOTIFY_SIGNAL_QUALITY_DAB = 14;
        int TUNER_USE_STATE_CHANGED = 15;
        int VENDOR_STATUS_CHANGED = 16;
    }

    /**
     * Constant for the engineering mode AIDL notifications.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioMediaDiagAidlNotification {
        int NOTIFY_BAND_CHANGE = 1;
        int NOTIFY_DAB_PRESENCE = 2;
    }

    /**
     * Constants for Diag/Engineering mode request types.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DiagRequestType {
        int DIAG_REQUEST_TYPE_TUNE_FREQUENCY = 101;
        int DIAG_REQUEST_TYPE_SEEK = 102;
        int DIAG_REQUEST_TYPE_STEP = 103;
        int DIAG_REQUEST_TYPE_CHANGEBAND = 104;
        int DIAG_REQUEST_TYPE_CANCELSEEK = 201;
        int DIAG_REQUEST_TYPE_STOPSEEK = 202;
        int DIAG_REQUEST_TYPE_IMPORTDIAGUSERDATA = 301;
        int DIAG_REQUEST_TYPE_WRITE_DEVICE = 401;
    }

    /**
     * Constants for Diag/Engineering mode request result.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DiagRequestResult {
        int DIAG_REQUEST_RESULT_SUCCESS = 0;
        int DIAG_REQUEST_RESULT_CANCEL = 1;
        int DIAG_REQUEST_RESULT_STOP = 2;
        int DIAG_REQUEST_RESULT_FAILED = -1;
        int DIAG_REQUEST_RESULT_ERR_INIT = -2;
        int DIAG_REQUEST_RESULT_ERR_PARAM = -3;
        int DIAG_REQUEST_RESULT_ERR_VALIANT = -4;
        int DIAG_REQUEST_RESULT_ERR_NOTSUPPORT = -5;
    }

    /**
     * Constants for identifying engineering/diag/dealer mode.
     */
    @IntDef({DiagMode.DIAG_MODE_OFF})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface DiagMode {
        int DIAG_MODE_OFF = -1;
        int DIAG_MODE_DIAG = 0;
        int DIAG_MODE_ENGINEERINGMODE = 1;
        int DIAG_MODE_DEALERMODE = 2;
        int DIAG_MODE_FIRMWAREUPDATE = 3;
    }

    /**
     * Constants for radio Am/Fm audio mute state.
     */
    public @interface RadioMuteState {
        int MUTE_OFF = 0;
        int MUTE_ON = 1;
        int MUTE_TOGGLE = 2;
    }

    /**
     * Constants for radio audio state
     */
    public @interface AudioState {
        int AUDIO_STATUS_PLAY = 0;
        int AUDIO_STATUS_PAUSE = 1;
        int AUDIO_STATUS_RESUME = 2;
        int AUDIO_STATUS_PAUSE_BY_MUTE = 3;
    }

    /**
     * Constants for radio fm2 proxy
     */
    public @interface fm2Proxy {
        int FM2_PROXY_ABSENT = 0;
        int FM2_PROXY_PRESENT = 1;
    }

    /**
     * Constants for radio call state
     */
    public @interface CallState {
        int NOT_ACTIVE_STATE = 0;
        int ACTIVE_STATE = 1;
        int UNKNOWN_STATE = 2;
        int INVALID_CALL_STATE = -1;
    }

    /**
     * Constants for identifying last active fragment.
     */
    @IntDef({LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface LastModeBrowseFragment {
        int RADIO_BROWSE_FRAGMENT = 0;
        int RADIO_SCAN_FRAGMENT = 1;
        int RADIO_PRESETMANAGER_FRAGMENT = 2;
        int RADIO_DAB_GENRE_FRAGMENT = 3;
        int RADIO_DAB_ALL_STATIONS_FRAGMENT = 4;
        int RADIO_DAB_ENSAMBLE_FRAGMENT = 5;
    }

    /**
     * Constants for Market Type.
     */
    @IntDef({MarketType.MARKET_TYPE_LATAM})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface MarketType {
        int MARKET_TYPE_NAFTA = 0;
        int MARKET_TYPE_EMEA = 1;
        int MARKET_TYPE_LATAM = 2;
        int MARKET_TYPE_APAC = 3;
    }

    /**
     * Constants for last mode table column name.
     */
    @Retention(RetentionPolicy.RUNTIME)
    public @interface LastModeTableColumn {
        String COLUMN_LAST_SOURCE = "LastSourceType";
        String COLUMN_LAST_FREQUENCY = "LastFrequency";
        String COLUMN_LAST_MUTE_STATE = "LastMuteState";
    }

    /**
     * Constants for service link types.
     */
    @IntDef({ServiceLinkType.SERVICELINK_TYPE_OFF})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ServiceLinkType {
        int SERVICELINK_TYPE_HADRLINK_DAB_DAB = 0x1;
        int SERVICELINK_TYPE_HADRLINK_DAB_FM = 0x2;
        int SERVICELINK_TYPE_OFF = 0x0;
        int SERVICELINK_TYPE_SOFTLINK_DAB_DAB = 0x4;
        int SERVICELINK_TYPE_SOFTRLINK_DAB_FM = 0x8;
        int SERVICELINK_TYPE_ON = (SERVICELINK_TYPE_HADRLINK_DAB_DAB | SERVICELINK_TYPE_HADRLINK_DAB_FM |
                SERVICELINK_TYPE_SOFTLINK_DAB_DAB | SERVICELINK_TYPE_SOFTRLINK_DAB_FM);
    }

    /**
     * Constants for af types.
     */
    @Retention(RetentionPolicy.RUNTIME)
    public @interface AfType {
        int AF_TYPE_OFF = 0x0;
        int AF_TYPE_AF = 0x1;
        int AF_TYPE_REGION =  0x2;
        int AF_TYPE_ON = (AF_TYPE_AF | AF_TYPE_REGION);
    }

    /**
     * Constants for Deemphasis type.
     */
    @IntDef({Deemphasis.DEEMPHASIS_UNKOWN})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Deemphasis {
        int DEEMPHASIS_D50 = 1;
        int DEEMPHASIS_D75 = 2;
        int DEEMPHASIS_UNKOWN = 0;
    }

    /**
     * Constants for RDS type.
     */
    @IntDef({RdsType.RDS_TYPE_NONE})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface RdsType {
        int RDS_TYPE_NONE = 0;
        int RDS_TYPE_RBDS = 2;
        int RDS_TYPE_RDS = 1;
    }

    /**
     * Constants for fss region.
     */
    @IntDef({FssRegion.REGION_FSS_EUROPE})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface FssRegion {
        int REGION_FSS_EUROPE =  0;
        int REGION_FSS_NORTH_AMERICA = 1;
        int REGION_FSS_SOUTH_AMERICA = 2;
        int REGION_FSS_AUSTRALIA = 3;
        int REGION_FSS_ROW = 4;
        int REGION_FSS_JAPAN = 5;
        int REGION_FSS_CHINA =  6;
        int REGION_FSS_SOUTH_KOREA = 7;
        int REGION_FSS_BRAZIL = 8;
        int REGION_FSS_UAE = 100;
        int REGION_FSS_SAUDI_ARABIA = 101;
    }

    /**
     * Constants for region.
     */
    @IntDef({Region.REGION_VENDOR_START})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Region {
        int REGION_VENDOR_START = 1000;
        int REGION_VENDOR_EUROPE =  REGION_VENDOR_START + 1;
        int REGION_VENDOR_NORTH_AMERICA = REGION_VENDOR_START + 2;
        int REGION_VENDOR_SOUTH_AMERICA = REGION_VENDOR_START + 3;
        int REGION_VENDOR_AUSTRALIA = REGION_VENDOR_START + 4;
        int REGION_VENDOR_ROW = REGION_VENDOR_START + 5;
        int REGION_VENDOR_JAPAN = REGION_VENDOR_START + 6;
        int REGION_VENDOR_CHINA =  REGION_VENDOR_START + 7;
        int REGION_VENDOR_SOUTH_KOREA = REGION_VENDOR_START + 8;
        int REGION_VENDOR_BRAZIL = REGION_VENDOR_START + 9;
    }

    /**
     * Constants for proxi europe country code.
     */
    @IntDef({ProxiCountryCodeEurope.UNITED_KINGDOM})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeEurope {
        int ALBANIA = 206;
        int ANDORRA = 205;
        int AUSTRIA = 129;
        int AZORES = 46;
        int BELARUS = 20;
        int BELGIUM = 21;
        int BOSNIA_HERZEGOVINA = 26;
        int BOTSWANA = 27;
        int BULGARIA = 32;
        int CROATIA = 51;
        int CYPRUS = 54;
        int CZECH_REPUBLIC = 55;
        int DENMARK = 56;
        int ESTONIA = 65;
        int FIJI = 69;
        int FINLAND = 70;
        int FRANCE = 71;
        int GEORGIA = 76;
        int GERMANY = 7;
        int GIBRALTAR = 79;
        int GREECE = 80;
        int GREENLAND = 81;
        int HUNGARY = 92;
        int ICELAND = 93;
        int IRELAND = 98;
        int ITALY = 100;
        int KAZAKHSTAN = 105;
        int KYRGHYSTAN = 109;
        int LATVIA = 111;
        int LESOTHO = 113;
        int LIECHTENSTEIN = 222;
        int LITHUANIA = 116;
        int LUXEMBOURG = 220;
        int MACEDONIA = 223;
        int MALTA_GOZO = 123;
        int MAURITANIA = 126;
        int MOLDOVA = 132;
        int MONACO = 133;
        int MONTENEGRO = 224;
        int NETHERLANDS = 140;
        int NORWAY = 148;
        int POLAND = 157;
        int PORTUGAL = 158;
        int REUNION = 221;
        int ROMANIA = 161;
        int RUSSIA = 162;
        int SERBIA = 167;
        int SLOVAKIA = 171;
        int SLOVENIA = 172;
        int SPAIN = 177;
        int SWEDEN = 187;
        int SWITZERLAND =  8;
        int TAJIKISTAN =  191;
        int TURKEY =  198;
        int TURKMENISTAN =  199;
        int UKRAINE = 203;
        int UNITED_KINGDOM = 5;
        int UZBEKISTAN = 208;
        int VATICAN_CITY = 210;
    }

    /**
     * Constants for proxi north america country code.
     */
    @IntDef({ProxiCountryCodeNorthAmerica.US})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeNorthAmerica {
        int ANGUILLA = 77;
        int ANTARTICA = 188;
        int ANTIGUA = 120;
        int ARUBA = 12;
        int BAHAMAS = 61;
        int BARBADOS = 19;
        int BELIZE = 22;
        int BERMUDA = 24;
        int BRITISH_VIRGIN_ISLANDS = 30;
        int CANADA = 4;
        int CAYMAN_ISLANDS = 42;
        int CUBA = 52;
        int DOMINICA = 58;
        int GRENADA = 82;
        int GUAM = 84;
        int HAITI = 89;
        int JAMAICA = 102;
        int MEXICO = 14;
        int NETHERLANDS_ANTILLES = 141;
        int PUERTO_RICO = 159;
        int ST_KITTS_AND_NEVIS = 179;
        int ST_LUCIA = 180;
        int ST_PIERRE_MIQUELON = 181;
        int ST_THOMAS_AND_US_VIRGIN_ISLANDS = 182;
        int ST_VINCENT = 183;
        int TRINIDAD_AND_TOBAGO = 196;
        int TURKS_AND_CAICOS_ISLAND = 200;
        int US = 2;

    }

    /**
     * Constants for proxi south america country code.
     */
    @IntDef({ProxiCountryCodeSouthAmerica.ARGENTINA})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeSouthAmerica {
        int ARGENTINA = 211;
        int BOLIVIA = 25;
        int CHILE = 45;
        int COLOMBIA = 47;
        int COSTA_RICA = 50;
        int DOMINICAN_REPUBLIC = 59;
        int ECUADOR = 60;
        int EL_SALVADOR = 62;
        int GUATEMALA = 85;
        int GUYANA = 88;
        int HONDURAS = 90;
        int NICARAGUA = 144;
        int PANAMA = 151;
        int PARAGUAY = 153;
        int PERU = 154;
        int URUGUAY = 2017;
        int VENEZUELA = 13;

    }

    /**
     * Constants for proxi australia country code.
     */
    @IntDef({ProxiCountryCodeAustralia.AUSTRALIA})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeAustralia {
        int AUSTRALIA = 10;
    }

    /**
     * Constants for proxi ROW country code.
     */
    @IntDef({ProxiCountryCodeRow.AFGAHANISTAN})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeRow {
        int AFGAHANISTAN = 1;
        int ALGERIA = 3;
        int AMERICAN_SAMOA = 39;
        int ANGOLA = 103;
        int ARMENIA = 95;
        int AZERBAIJAN = 28;
        int BAHRAIN = 18;
        int BENIN = 23;
        int BHUTAN = 36;
        int BRITISH_INDIA_OCEAN = 29;
        int BRUNEI = 31;
        int BURKINA_FASO = 33;
        int BURMA = 34;
        int BURUNDI = 35;
        int CAMBODIA = 37;
        int CAMEROON = 38;
        int CANARY_ISLANDS = 40;
        int CAPE_VERDE = 41;
        int CENTRAL_AFRICAN_REPUBLIC = 43;
        int CEUTA = 53;
        int CHAD = 44;
        int COMOROS = 48;
        int CONGO = 49;
        int EGYPT = 17;
        int EQUATORIAL_GUINEA = 63;
        int ERITREA = 64;
        int ETHOPIA = 66;
        int FAROE_ISLANDS = 67;
        int FALKLAND_ISLANDS = 68;
        int FRENCH_GUIANA = 72;
        int FRENCH_POLYNESIA = 73;
        int GABON = 74;
        int GAMBIA = 75;
        int GHANA = 78;
        int GUADELOUPE = 83;
        int GUINEA = 86;
        int GUINEA_BISSAU = 87;
        int INDIA = 94;
        int INDONESIA = 11;
        int IRAN = 96;
        int IRAQ = 97;
        int ISRAEL = 99;
        int IVORY_COAST = 101;
        int JORDAN = 104;
        int KENYA = 106;
        int KIRIBATI = 107;
        int KUWAIT = 108;
        int LAOS = 110;
        int LEBANON = 112;
        int LIBERIA = 114;
        int LIBYA = 115;
        int MADAGASCAR = 118;
        int MALAWI = 119;
        int MALAYSIA = 9;
        int MALDIVES = 121;
        int MALI = 122;
        int MARSHALL_ISLANDS = 124;
        int MARTINIQUE = 125;
        int MAURITIUS = 127;
        int MAYOTTE = 128;
        int MICRONESIA = 130;
        int MONGOLIA = 134;
        int MOROCCO = 135;
        int MOZAMBIQUE = 136;
        int NAMBIA = 137;
        int NAURU = 138;
        int NEPAL = 139;
        int NEW_CALEDONIA = 142;
        int NEW_ZEALAND = 143;
        int NIGER = 145;
        int NIGERIA = 146;
        int NORTH_KOREA = 147;
        int OMAN = 149;
        int PAKISTAN = 150;
        int PAPUA_NEW_GUINEA = 152;
        int PHILIPPINES = 155;
        int PITCAIRN_ISLANDS = 156;
        int QATAR = 160;
        int REPUBLIC_OFSOUTH_SUDAN = 226;
        int RWANDA = 163;
        int SAO_TOME = 164;
        int SAUDI_ARABIA = 165;
        int SENEGAL = 166;
        int SEYCHELLES = 168;
        int SIERRA_LEONE = 169;
        int SINGAPORE = 170;
        int SOLOMON_ISLANDS = 173;
        int SOMALIA = 174;
        int SOUTH_AFRICA = 175;
        int SRI_LANKA = 178;
        int SUDAN = 184;
        int SURINAME = 185;
        int SWAZILAND = 186;
        int SYRIA = 189;
        int TANZANIA = 192;
        int THAILAND = 193;
        int TOGO = 194;
        int TONGA = 195;
        int TUNISIA = 197;
        int TUVALU = 201;
        int UGANDA = 202;
        int UNITED_ARAB_EMIRATES = 204;
        int VANUATU = 209;
        int VIETNAM = 212;
        int WALLIS_FUTUNA = 213;
        int WESTERN_SAMOA = 214;
        int WORLD = 0;
        int YEMEN = 215;
        int ZAIRE = 217;
        int ZAMBIA = 218;
        int ZIMBABWE = 219;

    }

    /**
     * Constants for proxi japan country code.
     */
    @IntDef({ProxiCountryCodeJapan.JAPAN})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeJapan {
        int JAPAN = 6;
    }

    /**
     * Constants for proxi china country code.
     */
    @IntDef({ProxiCountryCodeChina.CHINA_MAINLAND})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeChina {
        int CHINA_MAINLAND = 16;
        int HONG_KONG = 91;
        int MACAO = 117;
        int TAIWAN = 190;
    }

    /**
     * Constants for proxi brazil country code.
     */
    @IntDef({ProxiCountryCodeBrazil.BRAZIL})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeBrazil {
        int BRAZIL = 15;
    }

    /**
     * Constants for proxi south korea country code.
     */
    @IntDef({ProxiCountryCodeSouthKorea.SOUTH_KOREA})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ProxiCountryCodeSouthKorea {
        int SOUTH_KOREA = 176;
    }

    /**
     * Constants for announcement priority.
     */
    @IntDef({AnnouncementPriority.ANNOUNCEMENT_PRIORITY_CRITICAL})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface AnnouncementPriority {
        int ANNOUNCEMENT_PRIORITY_CRITICAL = 1000;
        int ANNOUNCEMENT_PRIORITY_NORMAL = 200;
    }

    /**
     * Radio popup types.
     */
    @IntDef({PopupType.RADIO_HMI_UPDATE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupType {
        int RADIO_HMI_UPDATE = 0;
    }

    /**
     * Radio popup types.
     */
    @IntDef({AnnouncementType.TYPE_RDS_TRAFFIC,
            AnnouncementType.TYPE_DAB_ALARM,
            AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH,
            AnnouncementType.TYPE_DAB_TRANSPORT_FLASH,
            AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE,
            AnnouncementType.TYPE_DAB_NEWS_FLASH,
            AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH,
            AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS,
            AnnouncementType.TYPE_DAB_SPECIAL_EVENT,
            AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION,
            AnnouncementType.TYPE_DAB_SPORT_REPORT,
            AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT,
            AnnouncementType.TYPE_RDS_PTY_ALARM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AnnouncementType {
        int TYPE_RDS_PTY_ALARM = 100;
        int TYPE_RDS_TRAFFIC = 200;
        int TYPE_DAB_ALARM = 1000;
        int TYPE_DAB_ROAD_TRAFFIC_FLASH = 1001;
        int TYPE_DAB_TRANSPORT_FLASH = 1002;
        int TYPE_DAB_WARNING_AND_SERVICE = 1003;
        int TYPE_DAB_NEWS_FLASH = 1004;
        int TYPE_DAB_AREA_WEATHER_FLASH = 1005;
        int TYPE_DAB_EVENT_ANNOUNCEMENTS = 1006;
        int TYPE_DAB_SPECIAL_EVENT = 1007;
        int TYPE_DAB_PROGRAM_INFORMATION = 1008;
        int TYPE_DAB_SPORT_REPORT = 1009;
        int TYPE_DAB_FIANANCIAL_REPORT = 1010;
        int TYPE_DAB_DAB_ANNOUNCEMENT = -8888;
    }

    /**
     * Radio popup types.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AnnouncementIds {
        int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM = 22;
        int AUDIOSOURCE_ID_ENT_TA_SELF_RDS_TRAFFIC = 27;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM = 28;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ROAD_TRAFFIC_FLASH = 29;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH = 30;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_WARNING_AND_SERVICE = 31;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_NEWS_FLASH = 32;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_AREA_WEATHER_FLASH = 33;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_EVENT_ANNOUNCEMENTS = 34;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPECIAL_EVENT = 35;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_PROGRAM_INFORMATION = 36;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT = 37;
        int AUDIOSOURCE_ID_ENT_TA_SELF_DAB_FIANANCIAL_REPORT = 38;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM = 43;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC = 48;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM = 49;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH = 50;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH = 51;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE = 52;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH = 53;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH = 54;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS = 55;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT = 89;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION = 90;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT = 91;
        int AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FIANANCIAL_REPORT = 92;
    }

    /**
     * Constants for last mode table column name.
     */
    @StringDef({VehicleConfigProxi.PROXY_MARKET_AREA, VehicleConfigProxi.PROXI_FM2_PRESENCE})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface VehicleConfigProxi {
        String PROXY_MARKET_AREA = RadioConstants.PROXY_MARKET_AREA;
        String PROXI_FM2_PRESENCE = RadioConstants.PROXI_FM2_PRESENCE;
    }

    /**
     * Constants for Preset count based on region.
     */
    @IntDef({PresetCount.MARKET_TYPE_LATAM})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface PresetCount {
        int MARKET_TYPE_LATAM = 24;
        int MARKET_TYPE_NON_LATAM = 30;
    }

    /**
     * Constants for PhaseDiversityType.
     */
    public @interface PhaseDiversityType {
        int PHASEDIVERSITY_TYPE_OFF = 0;
        int PHASEDIVERSITY_TYPE_ON = 1;
        int PHASEDIVERSITY_TYPE_AUTO = 2;
    }

    /**
     * DAB region based frequency constants will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DabChannelFrequency {
        int EUROPE_CHANNEL_FREQUENCY_1 = 174928;
        int EUROPE_CHANNEL_FREQUENCY_2 = 176640;
        int EUROPE_CHANNEL_FREQUENCY_3 = 178352;
        int EUROPE_CHANNEL_FREQUENCY_4 = 180064;
        int EUROPE_CHANNEL_FREQUENCY_5 = 181936;
        int EUROPE_CHANNEL_FREQUENCY_6 = 183648;
        int EUROPE_CHANNEL_FREQUENCY_7 = 185360;
        int EUROPE_CHANNEL_FREQUENCY_8 = 187072;
        int EUROPE_CHANNEL_FREQUENCY_9 = 188928;
        int EUROPE_CHANNEL_FREQUENCY_10 = 190640;
        int EUROPE_CHANNEL_FREQUENCY_11 = 192352;
        int EUROPE_CHANNEL_FREQUENCY_12 = 194064;
        int EUROPE_CHANNEL_FREQUENCY_13 = 195936;
        int EUROPE_CHANNEL_FREQUENCY_14 = 197648;
        int EUROPE_CHANNEL_FREQUENCY_15 = 199360;
        int EUROPE_CHANNEL_FREQUENCY_16 = 201072;
        int EUROPE_CHANNEL_FREQUENCY_17 = 202928;
        int EUROPE_CHANNEL_FREQUENCY_18 = 204640;
        int EUROPE_CHANNEL_FREQUENCY_19 = 206352;
        int EUROPE_CHANNEL_FREQUENCY_20 = 208064;
        int EUROPE_CHANNEL_FREQUENCY_21 = 209936;
        int EUROPE_CHANNEL_FREQUENCY_22 = 211648;
        int EUROPE_CHANNEL_FREQUENCY_23 = 213360;
        int EUROPE_CHANNEL_FREQUENCY_24 = 215072;
        int EUROPE_CHANNEL_FREQUENCY_25 = 210096;
        int EUROPE_CHANNEL_FREQUENCY_26 = 216928;
        int EUROPE_CHANNEL_FREQUENCY_27 = 218640;
        int EUROPE_CHANNEL_FREQUENCY_28 = 220352;
        int EUROPE_CHANNEL_FREQUENCY_29 = 222064;
        int EUROPE_CHANNEL_FREQUENCY_30 = 217088;
        int EUROPE_CHANNEL_FREQUENCY_31 = 223936;
        int EUROPE_CHANNEL_FREQUENCY_32 = 225648;
        int EUROPE_CHANNEL_FREQUENCY_33 = 227360;
        int EUROPE_CHANNEL_FREQUENCY_34 = 229072;
        int EUROPE_CHANNEL_FREQUENCY_35 = 224096;
        int EUROPE_CHANNEL_FREQUENCY_36 = 230784;
        int EUROPE_CHANNEL_FREQUENCY_37 = 232496;
        int EUROPE_CHANNEL_FREQUENCY_38 = 234208;
        int EUROPE_CHANNEL_FREQUENCY_39 = 235776;
        int EUROPE_CHANNEL_FREQUENCY_40 = 237488;
        int EUROPE_CHANNEL_FREQUENCY_41 = 239200;
        int AUSTRALIA_CHANNEL_FREQUENCY_1 = 174928;
        int AUSTRALIA_CHANNEL_FREQUENCY_2 = 176640;
        int AUSTRALIA_CHANNEL_FREQUENCY_3 = 178352;
        int AUSTRALIA_CHANNEL_FREQUENCY_4 = 180064;
        int AUSTRALIA_CHANNEL_FREQUENCY_5 = 181936;
        int AUSTRALIA_CHANNEL_FREQUENCY_6 = 183648;
        int AUSTRALIA_CHANNEL_FREQUENCY_7 = 185360;
        int AUSTRALIA_CHANNEL_FREQUENCY_8 = 187072;
        int AUSTRALIA_CHANNEL_FREQUENCY_9 = 188928;
        int AUSTRALIA_CHANNEL_FREQUENCY_10 = 190640;
        int AUSTRALIA_CHANNEL_FREQUENCY_11 = 192352;
        int AUSTRALIA_CHANNEL_FREQUENCY_12 = 194064;
        int AUSTRALIA_CHANNEL_FREQUENCY_13 = 195936;
        int AUSTRALIA_CHANNEL_FREQUENCY_14 = 197648;
        int AUSTRALIA_CHANNEL_FREQUENCY_15 = 199360;
        int AUSTRALIA_CHANNEL_FREQUENCY_16 = 201072;
        int AUSTRALIA_CHANNEL_FREQUENCY_17 = 202928;
        int AUSTRALIA_CHANNEL_FREQUENCY_18 = 204640;
        int AUSTRALIA_CHANNEL_FREQUENCY_19 = 206352;
        int AUSTRALIA_CHANNEL_FREQUENCY_20 = 208064;
        int AUSTRALIA_CHANNEL_FREQUENCY_21 = 209936;
        int AUSTRALIA_CHANNEL_FREQUENCY_22 = 211648;
        int AUSTRALIA_CHANNEL_FREQUENCY_23 = 213360;
        int AUSTRALIA_CHANNEL_FREQUENCY_24 = 215072;
        int AUSTRALIA_CHANNEL_FREQUENCY_25 = 210096;
        int AUSTRALIA_CHANNEL_FREQUENCY_26 = 216928;
        int AUSTRALIA_CHANNEL_FREQUENCY_27 = 218640;
        int AUSTRALIA_CHANNEL_FREQUENCY_28 = 220352;
        int AUSTRALIA_CHANNEL_FREQUENCY_29 = 222064;
        int AUSTRALIA_CHANNEL_FREQUENCY_30 = 217088;
        int AUSTRALIA_CHANNEL_FREQUENCY_31 = 223936;
        int AUSTRALIA_CHANNEL_FREQUENCY_32 = 225648;
        int AUSTRALIA_CHANNEL_FREQUENCY_33 = 227360;
        int AUSTRALIA_CHANNEL_FREQUENCY_34 = 229072;
        int AUSTRALIA_CHANNEL_FREQUENCY_35 = 224096;
        int ROW_CHANNEL_FREQUENCY_1 = 175280;
        int ROW_CHANNEL_FREQUENCY_2 = 177008;
        int ROW_CHANNEL_FREQUENCY_3 = 178736;
        int ROW_CHANNEL_FREQUENCY_4 = 181280;
        int ROW_CHANNEL_FREQUENCY_5 = 183008;
        int ROW_CHANNEL_FREQUENCY_6 = 184736;
        int ROW_CHANNEL_FREQUENCY_7 = 187280;
        int ROW_CHANNEL_FREQUENCY_8 = 189008;
        int ROW_CHANNEL_FREQUENCY_9 = 190736;
        int ROW_CHANNEL_FREQUENCY_10 = 193280;
        int ROW_CHANNEL_FREQUENCY_11 = 195008;
        int ROW_CHANNEL_FREQUENCY_12 = 196736;
        int ROW_CHANNEL_FREQUENCY_13 = 199280;
        int ROW_CHANNEL_FREQUENCY_14 = 201008;
        int ROW_CHANNEL_FREQUENCY_15 = 202736;
        int ROW_CHANNEL_FREQUENCY_16 = 205280;
        int ROW_CHANNEL_FREQUENCY_17 = 207008;
        int ROW_CHANNEL_FREQUENCY_18 = 208736;
        int ROW_CHANNEL_FREQUENCY_19 = 211280;
        int ROW_CHANNEL_FREQUENCY_20 = 213008;
        int ROW_CHANNEL_FREQUENCY_21 = 214736;
    }

    /**
     * DAB region based frequency label constants will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DabChannelFrequencyLabel {
        String EUROPE_CHANNEL_FREQUENCY_LABEL_1 = "5A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_2 = "5B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_3 = "5C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_4 = "5D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_5 = "6A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_6 = "6B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_7 = "6C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_8 = "6D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_9 = "7A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_10 = "7B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_11 = "7C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_12 = "7D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_13 = "8A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_14 = "8B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_15 = "8C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_16 = "8D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_17 = "9A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_18 = "9B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_19 = "9C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_20 = "9D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_21 = "10A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_22 = "10B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_23 = "10C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_24 = "10D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_25 = "10N";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_26 = "11A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_27 = "11B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_28 = "11C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_29 = "11D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_30 = "11N";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_31 = "12A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_32 = "12B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_33 = "12C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_34 = "12D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_35 = "12N";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_36 = "13A";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_37 = "13B";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_38 = "13C";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_39 = "13D";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_40 = "13E";
        String EUROPE_CHANNEL_FREQUENCY_LABEL_41 = "13F";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_1 = "5A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_2 = "5B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_3 = "5C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_4 = "5D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_5 = "6A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_6 = "6B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_7 = "6C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_8 = "6D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_9 = "7A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_10 = "7B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_11 = "7C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_12 = "7D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_13 = "8A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_14 = "8B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_15 = "8C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_16 = "8D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_17 = "9A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_18 = "9B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_19 = "9C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_20 = "9D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_21 = "10A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_22 = "10B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_23 = "10C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_24 = "10D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_25 = "10N";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_26 = "11A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_27 = "11B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_28 = "11C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_29 = "11D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_30 = "11N";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_31 = "12A";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_32 = "12B";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_33 = "12C";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_34 = "12D";
        String AUSTRALIA_CHANNEL_FREQUENCY_LABEL_35 = "12N";
        String ROW_CHANNEL_FREQUENCY_LABEL_1 = "7A";
        String ROW_CHANNEL_FREQUENCY_LABEL_2 = "7B";
        String ROW_CHANNEL_FREQUENCY_LABEL_3 = "7C";
        String ROW_CHANNEL_FREQUENCY_LABEL_4 = "7D";
        String ROW_CHANNEL_FREQUENCY_LABEL_5 = "8A";
        String ROW_CHANNEL_FREQUENCY_LABEL_6 = "8B";
        String ROW_CHANNEL_FREQUENCY_LABEL_7 = "8C";
        String ROW_CHANNEL_FREQUENCY_LABEL_8 = "8D";
        String ROW_CHANNEL_FREQUENCY_LABEL_9 = "9A";
        String ROW_CHANNEL_FREQUENCY_LABEL_10 = "9B";
        String ROW_CHANNEL_FREQUENCY_LABEL_11 = "9C";
        String ROW_CHANNEL_FREQUENCY_LABEL_12 = "9D";
        String ROW_CHANNEL_FREQUENCY_LABEL_13 = "10A";
        String ROW_CHANNEL_FREQUENCY_LABEL_14 = "10B";
        String ROW_CHANNEL_FREQUENCY_LABEL_15 = "10C";
        String ROW_CHANNEL_FREQUENCY_LABEL_16 = "10D";
        String ROW_CHANNEL_FREQUENCY_LABEL_17 = "11A";
        String ROW_CHANNEL_FREQUENCY_LABEL_18 = "11B";
        String ROW_CHANNEL_FREQUENCY_LABEL_19 = "11C";
        String ROW_CHANNEL_FREQUENCY_LABEL_20 = "11D";
        String ROW_CHANNEL_FREQUENCY_LABEL_21 = "12A";
    }

    /**
     * Constants for vehicle configuration
     */
    @IntDef({
            VehicleLineConfiguration.TORO,
            VehicleLineConfiguration.STRADA,
            VehicleLineConfiguration.WL,
            VehicleLineConfiguration.DUV,
            VehicleLineConfiguration.COMPASS_M1,
            VehicleLineConfiguration.COMPASS_M4,
            VehicleLineConfiguration.COMPASS_M6,
            VehicleLineConfiguration.COMPASS_MV,
            VehicleLineConfiguration.COMPASS_MP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO  = 53;
        int STRADA = 102;
        int WL = 101;
        int DUV = 110;
        int COMPASS_M1 = 86;
        int COMPASS_MV = 106;
        int COMPASS_MP = 93;
        int COMPASS_M4 = 98;
        int COMPASS_M6 = 99;
    }

    /**
     * Constants for cluster display type.
     */
    @IntDef({
            ClusterDisplayType.NO_DISPLAY_AVAILABLE,
            ClusterDisplayType.BASE_DISPLAY,
            ClusterDisplayType.MEDIUM_DISPLAY,
            ClusterDisplayType.HIGH_DISPLAY,
            ClusterDisplayType.TFT_BW_DISPLAY,
            ClusterDisplayType.TFT_COLOR_DISPLAY
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClusterDisplayType {
        int NO_DISPLAY_AVAILABLE = 0;
        int BASE_DISPLAY = 1;
        int MEDIUM_DISPLAY = 2;
        int HIGH_DISPLAY = 3;
        int TFT_BW_DISPLAY = 4;
        int TFT_COLOR_DISPLAY = 5;
    }

    /**
     * Constants for model year.
     */
    @IntDef({
            ModelYear.MY19,
            ModelYear.MY20,
            ModelYear.MY21,
            ModelYear.MY22,
            ModelYear.MY23,
            ModelYear.MY25
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ModelYear {
        int MY19 = 19;
        int MY20 = 20;
        int MY21 = 21;
        int MY22 = 22;
        int MY23 = 23;
        int MY25 = 25;
    }

    /**
     * Constants for dab station component type.
     */
    public @interface dabStationComponentType {
        int DAB_SCIDS_TYPE_PRIMARY = 0;
        int DAB_SCIDS_TYPE_SECONDARY_1 = 1;
        int DAB_SCIDS_TYPE_SECONDARY_2 = 2;
        int DAB_SCIDS_TYPE_SECONDARY_3 = 3;
        int DAB_SCIDS_TYPE_SECONDARY_4 = 4;
        int DAB_SCIDS_TYPE_SECONDARY_5 = 5;
        int DAB_SCIDS_TYPE_SECONDARY_6 = 6;
        int DAB_SCIDS_TYPE_SECONDARY_7 = 7;
        int DAB_SCIDS_TYPE_SECONDARY_8 = 8;
        int DAB_SCIDS_TYPE_SECONDARY_9 = 9;
        int DAB_SCIDS_TYPE_SECONDARY_10 = 10;
        int DAB_SCIDS_TYPE_SECONDARY_11 = 11;
        int DAB_SCIDS_TYPE_SECONDARY_12 = 12;
        int DAB_SCIDS_TYPE_SECONDARY_13 = 13;
        int DAB_SCIDS_TYPE_SECONDARY_14 = 14;
        int DAB_SCIDS_TYPE_SECONDARY_15 = 15;
        int DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY = -1;
    }

    /**
     * Constants for reception state.
     */
    @IntDef({
            Reception.RECEPTION_LOSS_LONG,
            Reception.RECEPTION_LOSS_SHORT,
            Reception.RECEPTION_UNKNOWN,
            Reception.RECEPTION_VALID,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Reception {
        int RECEPTION_UNKNOWN = 0;
        int RECEPTION_LOSS_SHORT = 1;
        int RECEPTION_LOSS_LONG = 2;
        int RECEPTION_VALID = 3;
    }

    /**
     * Constants for IPC Interface Kind.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcInterfaceKind {
        int AUDIO_REPETITION = 1360;
    }

    /**
     * Constants for IPC Radio Text.
     */
    @IntDef({
            RadioText.NO_INFO,
            RadioText.ARTIST,
            RadioText.COMPOSER,
            RadioText.CONDUCTER,
            RadioText.BAND,
            RadioText.COMMENT,
            RadioText.TITLE,
            RadioText.COMPOSITION,
            RadioText.MOVEMENT,
            RadioText.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioText {
        int NO_INFO = 0;
        int ARTIST = 1;
        int COMPOSER = 2;
        int CONDUCTER = 3;
        int BAND = 4;
        int COMMENT = 5;
        int TITLE = 6;
        int COMPOSITION = 7;
        int MOVEMENT = 8;
        int SNA = 15;
    }

    /**
     * @brief IPC Traffic announcement in sec
     */
    @IntDef({
            TrafficAnnouncement.NO_INFO,
            TrafficAnnouncement.DISABLED,
            TrafficAnnouncement.ENABLED,
            TrafficAnnouncement.ACTIVE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrafficAnnouncement {
        int NO_INFO = 0;
        int DISABLED = 1;
        int ENABLED = 2;
        int ACTIVE = 3;
    }

    /**
     * Constants for screen size
     */
    @IntDef({ScreenSize.SEVEN_INCH, ScreenSize.EIGHT_INCH, ScreenSize.NINE_INCH,
            ScreenSize.TEN_INCH, ScreenSize.TEN_POINT_TWO_FIVE_INCH,
            ScreenSize.EIGHT_POINT_FOUR, ScreenSize.TEN_POINT_ONE, ScreenSize.TEN_POINT_ONE_P})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenSize {
        int SEVEN_INCH = 1;
        int EIGHT_INCH = 2;
        int NINE_INCH = 3;
        int TEN_INCH = 4;
        int TEN_POINT_TWO_FIVE_INCH = 5;
        int EIGHT_POINT_FOUR = 6;
        int TEN_POINT_ONE = 7;
        int TEN_POINT_ONE_P = 8;
    }

    /**
     * Constants for announcement priority.
     */
    @IntDef({EpgReason.EPG_UPDATE_REASON_EPG_INFOMATION,
            EpgReason.EPG_UPDATE_REASON_CURRENT_STATION})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface EpgReason {
        int EPG_UPDATE_REASON_EPG_INFOMATION = 1;
        int EPG_UPDATE_REASON_CURRENT_STATION = 2;
    }

    /**
     * Constants for time format.
     */
    @IntDef({TimeFormat.TIME_FORMAT_12, TimeFormat.TIME_FORMAT_24})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TimeFormat {
        int TIME_FORMAT_12 = 0;
        int TIME_FORMAT_24 = 1;
    }

    /**
     * @brief Constants for identifying the active button action.
     */
    @IntDef({
            ActiveButtonAction.TOUCH_FAST_SEEK,
            ActiveButtonAction.SWC_FAST_SEEK,
            ActiveButtonAction.SWC_SEEK,
            ActiveButtonAction.NO_ACTION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ActiveButtonAction {
        int TOUCH_FAST_SEEK  = 3;
        int SWC_FAST_SEEK  = 2;
        int SWC_SEEK = 1;
        int NO_ACTION = 0;
    }

    /**
     * @brief Constants for identifying the Slideshow settings
     */
    @IntDef({
            DisplayImageType.DISPLAY_IMAGE_TYPE_NONE,
            DisplayImageType.DISPLAY_IMAGE_TYPE_ALBUMART,
            DisplayImageType.DISPLAY_IMAGE_TYPE_STATIONLOGO,
            DisplayImageType.DISPLAY_IMAGE_TYPE_ALL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayImageType {
        int DISPLAY_IMAGE_TYPE_NONE  = 0;
        int DISPLAY_IMAGE_TYPE_ALBUMART  = 1;
        int DISPLAY_IMAGE_TYPE_STATIONLOGO = 2;
        int DISPLAY_IMAGE_TYPE_ALL = DISPLAY_IMAGE_TYPE_ALBUMART | DISPLAY_IMAGE_TYPE_STATIONLOGO;
    }


    /**
     * Constant for logging json exception
     */
    public static final String JSON_EXCEPTION = "JSONException:";

    /**
     * Constant for logging Remote exception
     */
    public static final String REMOTE_EXCEPTION = "Remote Exception:";

    /**
     * Constant for logging SQLiteReadOnlyDatabaseException
     */
    public static final String SQLITE_READ_ONLY_DB_EXCEPTION = "SQLiteReadOnlyDatabaseException";


    /**
     *  Integer Constants for Can Architecture.
     */
    @IntDef({

            CanArchitecture.ATL_LO,
            CanArchitecture.ATL_MID,
            CanArchitecture.ATL_HI,
            CanArchitecture.P_NET
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CanArchitecture {

        int ATL_LO = 0;
        int ATL_MID = 1;
        int ATL_HI = 2;
        int P_NET = 3;
    }

    /**
     * Constants for key sense volume entertainment mute state.
     */
    @IntDef({RadioConstants.KeySenseMuteStatus.MUTE_OFF,
            RadioConstants.KeySenseMuteStatus.MUTE_ON})
    public @interface KeySenseMuteStatus {
        int MUTE_OFF = 0;
        int MUTE_ON = 1;
    }

    /**
     * Key used for fetching corresponding CAN architecture.
     */
    public static final String PROXY_CAN_ARCHI = "CAN_ARCHI";

    /**
     * Key used for fetching corresponding destination.
     */
    public static final String PROXY_DESTINATION = "PNET_PROXI_DESTINATION";

    /**
     * Key for getting cloud account data loaded notification(Ref: CACAQ-20893).
     */
    public static final int CLOUD_ACCOUNT_DATA_LOADED = 21;

    /**
     * Key for getting cloud account preset data.
     */
    public static final String CONNECTED_PROFILE_PRESET_KEY = "Preset_01_to_Preset_50";

    /**
     * Key for getting cloud account preset data.
     */
    public static final String R1L_PRESET_KEY = "preset_data";

    /**
     * Module id for Radio in PA(Ref: CACAQ-20893).
     */
    public static final int  PA_MODULE_ID_RADIO = 9;
}
