/**
 * @file      SiriusxmConstants.java
 * @brief     This is the constant class for siriusxm service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.provider.SyncStateContract;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief Constant class for siriusxm service.
 */
public class SiriusxmConstants {

    /**
     * Constant for keeping the TAG.
     */
    public static final String TAG = "SiriusxmService";

    /**
     * Constant for keeping the TAG for Profile.
     */
    public static final String PROFILE_TAG = "SiriusxmProfileService";

    /**
     * Constant for keeping the Radio Service package name.
     */
    public static final String SIRIUSXM_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.siriusxmservice";

    /**
     * Constant for keeping the Radio Service class name.
     */
    public static final String SIRIUSXM_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.siriusxmservice.SiriusxmService";

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.lib.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.lib.infotainmentstatemanager.InfotainmentStateService";

    /**
     * Constant for keeping the IPC Service package name.
     */
    public static final String IPC_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice";

    /**
     * Constant for keeping the IPC Service class name.
     */
    public static final String IPC_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice.IpcManagerService";

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu"
            + ".appservice.featuresetservice";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    /**
     * Constant for the CPU command SiriusXm.
     */
    public static final int CMD_SIRIUS = 0x95;

    /**
     * Constant for the sub command CAN mute getting request.
     */
    public static final int SUBCMD_CAN_MUTE_GET_REQ = 0x12;

    /**
     * Constant for the sub command CAN mute getting response.
     */
    public static final int SUBCMD_CAN_MUTE_GET_RESPONSE = 0x92;

    /**
     * Constant for the sub command CAN mute change notification.
     */
    public static final int SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION = 0x93;

    /**
     * Constant for passing LinearTunerCallback object.
     */
    public static final String PARCEL_KEY = "PARCEL_KEY";

    /**
     * String value to for "For You".
     */
    public static final String SXM_FOR_YOU = "For You";

    /**
     * String value to for "Pop".
     */
    public static final String SXM_POP = "Pop";

    /**
     * String value to for "Rock".
     */
    public static final String SXM_ROCK = "Rock";

    /**
     * String value to for "Dance/Electronica".
     */
    public static final String SXM_DANCE_ELECTRONICA = "Dance/Electronica";

    /**
     * String value to for "Country".
     */
    public static final String SXM_COUNTRY = "Country";

    /**
     * String value to for "Jazz/Standard".
     */
    public static final String SXM_JAZZ_STANDARD = "Jazz/Standard";

    /**
     * String value to for "Classical".
     */
    public static final String SXM_CLASSICAL = "Classical";

    /**
     * String value to for "Sports Talk".
     */
    public static final String TEXT_SPORTS_TALK = "Sports Talk";

    /**
     * String value to for "Live Sports".
     */
    public static final String TEXT_LIVE_SPORTS = "Live Sports";

    /**
     * String value to for "NFL Play-By-Play".
     */
    public static final String TEXT_NFL_PLAY_BY_PLAY = "NFL Play-By-Play";

    /**
     * String value to for "MLB Play-By-Play".
     */
    public static final String TEXT_MLB_PLAY_BY_PLAY = "MLB Play-By-Play";

    /**
     * String value to for "NBA Play-By-Play".
     */
    public static final String TEXT_NBA_PLAY_BY_PLAY = "NBA Play-By-Play";

    /**
     * String value to for "NHL Play-By-Play".
     */
    public static final String TEXT_NHL_PLAY_BY_PLAY = "NHL Play-By-Play";

    /**
     * Constant for passing LinearTunerCallback object.
     */
    public static final String NAVIGATION_ERROR = "SOMETHING WENT UNEXPECTED !!";

    /**
     * Constant to keep back slash.
     */
    public static final String BACK_SLASH = "/";

    /**
     * Constant for keeping the block explicit key
     */
    public static final String PERSONAL_ACNT_KEY_FOR_BLOCK_EXPLICIT = "block_explicit";

    /**
     * Constant for keeping the tune start key
     */
    public static final String PERSONAL_ACNT_KEY_FOR_TUNE_START = "tune_start";

    /**
     * Constant for keeping the sports team alert list for team id in profile
     */
    public static final String SPORTS_ALERT_TEAM_ID = "team_id";

    /**
     * Constant for keeping the sports team alert list for league id in profile
     */
    public static final String SPORTS_ALERT_LEAGUE_ID = "league_id";

    /**
     * Constant for keeping the sports team alert list for team id in profile
     */
    public static final String SPORTS_TEAM_ALERT_INFO = "sports_team_alert";

    /**
     * Constant for keeping the key for sports team alert in profile
     */
    public static final String  PERSONAL_ACNT_KEY_FOR_SPORTS_ALERT = "sports_alert";

     /**
     * Member variable for keeping success status.
     */
    public static final boolean RESULT_SUCCESS = true;

    /**
     * Member variable for keeping failure status.
     */
    public static final boolean RESULT_FAIL = false;

    /**
     * Constant for keeping the string constant for vehicle model
     */
    public static final String VEHICLE_MODEL_RU = "RU";

    /**
     * Constant for the AIDL notify band change.
     */
    public static final int AIDL_NOTIFY_BAND_CHANGE = 1;

    /**
     * Constant for keeping the invalid index.
     */
    public static final int INVALID_INDEX = -1;

    /**
     * Constant for the AIDL notify channel change.
     */
    public static final int AIDL_NOTIFY_CHANNEL_CHANGE = 2;

    /**
     * Constant for the AIDL notify metadata change.
     */
    public static final int AIDL_NOTIFY_METADATA_CHANGE = 3;

    /**
     * Constant for keeping the channel list last index
     */
    public static final int CHANNEL_LIST_LAST_INDEX = 12;

    /**
     * Constant for keeping the station list last index
     */
    public static final int STATION_LIST_LAST_INDEX = 12;

    /**
     * Constant for the AIDL notify current play channel index.
     */
    public static final int AIDL_NOTIFY_CURRENT_CHANNEL_INDEX = 6;

    /**
     * Constant for the AIDL notify channel logo change.
     */
    public static final int AIDL_NOTIFY_CHANNEL_LOGO_CHANGE = 7;

    /**
     * Constant for the AIDL notify album art change.
     */
    public static final int AIDL_NOTIFY_ALBUM_ART_CHANGE = 8;

    /**
     * Constant for keeping the station list first index.
     */
    public static final int CHANNEL_LIST_FIRST_INDEX = 0;

    /**
     * Constant for the AIDL notify current play channel index.
     */
    public static final int AIDL_NOTIFY_PLAY_STATE = 9;

    /**
     * Constant for the AIDL notify current play channel index.
     */
    public static final int AIDL_NOTIFY_TIME_SHIFT = 10;

    /**
     * Constant for the AIDL notify home team logo change.
     */
    public static final int AIDL_NOTIFY_HOME_LOGO_CHANGE = 11;

    /**
     * Constant for the AIDL notify visitor team logo change.
     */
    public static final int AIDL_NOTIFY_VISITOR_LOGO_CHANGE = 12;

    /**
     * Constant for the AIDL notify channel list updated.
     */
    public static final int AIDL_NOTIFY_CHANNEL_LIST = 13;

    /**
     * Constant for the AIDL notify channel list item logo ready.
     */
    public static final int AIDL_NOTIFY_CHANNEL_LIST_LOGO_READY = 14;

    /**
     * Constant for the AIDL notify home team data.
     */
    public static final int AIDL_NOTIFY_HOME_DATA_ASYNC = 15;

    /**
     * Constant for the AIDL notify visitor team data.
     */
    public static final int AIDL_NOTIFY_VISITOR_DATA_ASYNC= 16;

    /**
     * Constant for the AIDL notify channel change.
     */
    public static final int AIDL_NOTIFY_BACKGROUND_CHANGE = 17;

    /**
     * Constant for the AIDL notify live sports channel list.
     */
    public static final int AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST = 19;

    /**
     * Constant for the AIDL notify service state change.
     */
    public static final int AIDL_NOTIFY_SERVICE_STATE = 20;

    /**
     * Constant for the AIDL notify category logo list update.
     */
    public static final int AIDL_NOTIFY_CATEGORY_LIST= 23;

    /**
     * Constant for the AIDL notify category logo list update.
     */
    public static final int AIDL_NOTIFY_SUPER_CATEGORY_LIST= 24;

    /**
     * Constant for the AIDL notify category logo list update.
     */
    public static final int AIDL_NOTIFY_FILTERED_CHANNEL_LIST= 25;


    /**
     * Constant for the AIDL notify antenna status.
     */
    public static final int AIDL_NOTIFY_ANTENNA_STATUS = 26;

    /**
     * Constant for the AIDL notify signal strength.
     */
    public static final int AIDL_NOTIFY_SIGNAL_STRENGTH = 27;

    /**
     * Constant for the AIDL notify SDAR information.
     */
    public static final int AIDL_NOTIFY_SDAR_INFORMATION = 28;

    /**
     * Constant for the AIDL notify tune request.
     */
    public static final int AIDL_NOTIFY_DIAG_TUNE_REQUEST = 29;

    /**
     * Constant for the AIDL notify tune request.
     */
    public static final int AIDL_NOTIFY_TUNE_REQUEST = 30;

    /**
     * Constant for the AIDL notify audio availability.
     */
    public static final int AIDL_NOTIFY_AUDIO_AVAILABILITY = 31;

    /**
     * Constant for the AIDL notify related channel list.
     */
    public static final int AIDL_NOTIFY_RELATED_CHANNEL_LIST = 32;

    /**
     * Constant for the AIDL notify for you list.
     */
    public static final int AIDL_NOTIFY_FOR_YOU_LIST = 33;

    /**
     * Constant for the AIDL notify image state.
     */
    public static final int AIDL_NOTIFY_IMAGE_STATE = 34;

    /**
     * Constant for the AIDL notify image state.
     */
    public static final int AIDL_NOTIFY_FAMILY_SAFE = 35;

    /**
     * Constant for the AIDL notify image state.
     */
    public static final int AIDL_NOTIFY_TUNE_START= 36;

    /**
     * Constant for the AIDL notify contact phone number.
     */
    public static final int AIDL_NOTIFY_CONTACT_PHONE_NUMBER= 37;

    /**
     * Constant for the AIDL notify channel list updated.
     */
    public static final int AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT = 38;

    /**
     * Constant for the AIDL notify current sports team alert.
     */
    public static final int AIDL_NOTIFY_CURRENT_SPORTS_TEAM_ALERT = 39;

    /**
     * Constant for the AIDL notify current sports team alert.
     */
    public static final int AIDL_NOTIFY_FAVORITE_SPORTS_TEAM_LIST = 40;

    /**
     * Constant for the AIDL notify current sports team alert.
     */
    public static final int AIDL_NOTIFY_SPORTS_LEAGUE_LIST = 41;

    /**
     * Constant for the AIDL notify current sports team alert.
     */
    public static final int AIDL_NOTIFY_SPORTS_TEAM_LIST_FOR_LEAGUE = 42;

    /**
     * Constant for the AIDL notify user notification message.
     */
    public static final int AIDL_NOTIFY_USER_MESSAGE_NOTIFICATION = 43;

    /**
     * Constant for the AIDL notify screen navigation event.
     */
    public static final int AIDL_NOTIFY_SCREEN_NAVIGATION_EVENT = 44;

    /**
     * Constant for the AIDL notify all notification status.
     */
    public static final int AIDL_NOTIFY_ALL_NOTIFICATION_STATUS = 45;

    /**
     * Constant for the AIDL notify all artist and song notification status.
     */
    public static final int AIDL_NOTIFY_ALL_ARTIST_SONG_ALERT_STATUS = 46;

    /**
     * Constant for the AIDL notify all sports team notification status.
     */
    public static final int AIDL_NOTIFY_ALL_SPORT_TEAM_NOTIFICATION_STATUS = 47;

    /**
     * Constant for the AIDL notify signal state change event.
     */
    public static final int AIDL_NOTIFY_SIGNAL_STATE_CHANGE_EVENT = 48;

    /**
     * Constant for the AIDL notifications preset status
     */
    public static final int AIDL_NOTIFY_PRESET_STATUS = 49;

    /**
     * Constant for the AIDL notifications preset account status
     */
    public static final int AIDL_NOTIFY_PRESET_ACCOUNT_SXM_STATUS = 50;

    /**
     * Constant for the AIDL notify not channel available.
     */
    public static final int AIDL_NOTIFY_NOT_CHANNEL_AVAILABLE = 51;

    /**
     * Constant for the AIDL notify antenna state change event.
     */
    public static final int AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT = 52;

    /**
     * Constant for AIDL call status change notification.
     */
    public static final int AIDL_NOTIFY_CALL_STATUS_CHANGE = 54;

    /**
     * Constant for AIDL bluetooth profile change.
     */
    public static final int AIDL_NOTIFY_BT_PROFILE_CHANGE = 55;

    /**
     * Constant for the AIDL notifications preset list
     */
    public static final int AIDL_NOTIFY_SXM_PRESET_LIST = 56;

    /**
     * Constant for the AIDL notifications preset game event
     */
    public static final int AIDL_NOTIFY_SXM_PRESET_GAME_EVENT = 57;

    /**
     * Constant for the AIDL notifications tune failed
     */
    public static final int AIDL_NOTIFY_SXM_PRESET_TUNE_FAILED = 58;

    /**
     * Constant for the AIDL notifications
     */
    public static final int AIDL_NOTIFY_SXM_CREATE_OR_SWITCH_PROFILE_STATUS = 53;

    /**
     * Constant for the AIDL notifications
     */
    public static final int AIDL_NOTIFY_SXM_DELETE_PROFILE_STATUS = 59;

    /**
     * Constant for the AIDL notify contact web address.
     */
    public static final int AIDL_NOTIFY_CONTACT_WEB_ADDRESS = 60;

    /**
     * Constant for the AIDL notify subscription status change.
     */
    public static final int AIDL_NOTIFY_SXM_SUBSCRIPTION_CHANGE= 62;

    /**
     * Constant for the AIDL notify contact web address.
     */
    public static final int AIDL_NOTIFY_LIVE_PROGRESS_CHANGE= 63;

    /**
     * Constant for the AIDL notify subscription status change.
     */
    public static final int AIDL_NOTIFY_ENGINEERING_MODE = 62;

    /**
     * Constant for the AIDL notify factory reset complete status.
     */
    public static final int AIDL_NOTIFY_BASELINE_RESET_COMPLETE = 64;

    /**
     * Constant for the AIDL notify direct tune live meta data.
     */
    public static final int AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA = 65;

    /**
     * Constant for the AIDL notify reset Ivsm status.
     */
    public static final int AIDL_NOTIFY_RESET_IVSM_STATUS = 66;

    /**
     * Constant for the AIDL notify live sports update..
     */
    public static final int AIDL_NOTIFY_LIVE_SPORTS_CHANGE = 67;

    /**
     * Constant for the AIDL notify logo update event.
     */
    public static final int AIDL_NOTIFY_LOGO_UPDATE_EVENT = 68;

    /**
     * Constant for the AIDL notify Diag indication code of pellet string.
     */
    public static final int AIDL_NOTIFY_DIAG_INDICATION_CODE = 69;

    /**
     * Constant for the AIDL notify logo update event.
     */
    public static final int AIDL_NOTIFY_UART_CONNECTION = 70;

    /**
     * Constant for the AIDL notify Diag  pellet string.
     */
    public static final int AIDL_NOTIFY_DIAG_PELLET = 71;

    /**
     * Constant for the AIDL notify lowest preset index on tune scroll (For widget).
     */
    public static final int AIDL_NOTIFY_UPDATE_LOWEST_PRESET = 72;

    /**
     * Constant for the AIDL notify sports team alert status.
     */
    public static final int AIDL_NOTIFY_SPORTS_TEAM_ALERT_STATUS = 73;

    /**
     * Constant for the AIDL notify sports banner list update.
     */
    public static final int AIDL_NOTIFY_SPORTS_BANNER_LIST = 74;

    /**
     * Constant for the AIDL notify user inbox message change event.
     */
    public static final int AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT = 75;

    /**
     * Constant for the AIDL notify all inbox messages.
     */
    public static final int AIDL_NOTIFY_ALL_INBOX_MESSAGES = 76;

    /**
     * Constant for the AIDL notify firmware update progress.
     */
    public static final int AIDL_NOTIFY_FW_UP_PROGRESS = 77;

    /**
     * Constant for the AIDL notify firmware update status.
     */
    public static final int AIDL_NOTIFY_FW_UP_STATUS= 78;

    /**
     * Constant for the AIDL notify play head control.
     */
    public static final int AIDL_NOTIFY_PLAY_HEAD_CONTROL = 79;

    /**
     * Constant for the AIDL notify ivsm play complete.
     */
    public static final int AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE = 80;

    /**
     * Constant for the AIDL notify vehicle power service on app stop.
     */
    public static final int AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP = 81;

    /**
     * Constant for the AIDL notify related list API error.
     */
    public static final int AIDL_NOTIFY_RELATED_LIST_API_ERROR = 82;

    /**
     * Constant for the AIDL notify fault event.
     */
    public static final int AIDL_NOTIFY_FAULT_EVENT = 83;

   /**
     * Constant for the AIDL notify key sense status.
     */
    public static final int AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS = 84;

    /**
     * Constant for the AIDL notify tune started event.
     */
    public static final int AIDL_NOTIFY_TUNE_STARTED_EVENT = 85;

    /**
     * Constant for the AIDL notify channel number to status bar.
     */
    public static final int AIDL_NOTIFY_STATUS_BAR = 86;

    /**
     * Constant for the reading team name from bundle.
     */
    public static final String KEY_TEAM_NAME = "teamName";

    /**
     * Constant for the api call result success.
     */
    public static final String API_RESULT_SUCCESS = "SUCCESS";

    /**
     * Constant for the api call result fail.
     */
    public static final String API_RESULT_FAIL = "FAIL";

    /**
     * Constant for the api call result enabled.
     */
    public static final String API_RESULT_ENABLED = "enabled";

    /**
     * Constant for the api call result disabled.
     */
    public static final String API_RESULT_DISABLED = "disabled";

    /**
     * Constant for the reading is team favourite from bundle.
     */
    public static final String KEY_IS_TEAM_FAVOURTIE = "isTeamFavourtie";

    /**
     * Constant for keeping the linear tuner list threshold.
     */
    public static final int LIST_MAX_THRESHOLD = 100;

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
     * Constant to indicate the team key for SXM sports team.
     */
    public static final String SXM_TEAM_KEY = "sxm_team_key";

    /**
     * Constant to indicate the league id of the team.
     */
    public static final String SXM_LEAGUE_ID = "sxm_league_id";

    /**
     * Constant to indicate logical id for SXM channel content in personal account service.
     */
    public static final String SXM_CHANNEL_LOGO = "sxm_channel_logo";

    /**
     * Constant to indicate logical id for SXM channel content type in personal account service.
     */
    public static final String SXM_CHANNEL_CONTENT_TYPE = "sxm_channel_content_type";

    /**
     * Constant to indicate id for Proxy model year.
     */
    public static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";

    /**
     * Constant to indicate the channel availability.
     */
    public static final String SXM_CHANNEL_AVAILABILITY = "sxm_channel_availability";

    /**
     * Constant to indicate block explicit status of channel.
     */
    public static final String SXM_CHANNEL_IS_MATURE = "sxm_channel_mature_status";

    /**
     * Constant to keep preset source radio.
     */
    public static final int PRESET_SOURCE_RADIO = 0;

    /**
     * Constant to keep preset source sirius.
     */
    public static final int PRESET_SOURCE_SIRIUS = 1;

    /**
     * Constant for keeping invalid value for string
     */
    public static final String INVALID_STRING_VALUE = "";

    /**
     * Constant for keeping invalid value
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Constant for keeping that no row exist in preset manager db.
     */
    public static final int ROW_NOT_EXIST_IN_DB = 0;

    /**
     * Constant for keeping the preset starting index
     */
    public static final int PRESET_START_INDEX = 0;

    /**
     * Constant for keeping the last band key
     */
    public static final String PERSONAL_ACNT_KEY_FOR_PRESET= "preset_data";

    /**
     * Constant to indicate key for band to store in personal account.
     */
    public static final String RADIO_KEY_BAND = "band";

    /**
     * Constant to indicate key for frequency to store in personal account.
     */
    public static final String RADIO_KEY_FREQUENCY = "frequency";

    /**
     * Constant to indicate key for broadcast id to store in personal account.
     */
    public static final String RADIO_KEY_BROADCAST_ID = "broadcastId";

    /**
     * Member variable for keeping preset index.
     */
    public static final String COLUMN_PRESET_INDEX = "PresetIndex";

    /**
     * Constant to indicate key for station name to store in personal account.
     */
    public static final String RADIO_KEY_STATION_NAME = "station_name";

    /**
     * Constant to indicate key for genre name to store in personal account.
     */
    public static final String RADIO_KEY_GENRE_NAME = "genre_name";

    /**
     * Constant to indicate key for physical id to store in personal account.
     */
    public static final String RADIO_KEY_PHYSICAL_ID = "physical_id";

    /**
     * Constant to indicate key for physical id type to store in personal account.
     */
    public static final String RADIO_KEY_PHYSICAL_ID_TYPE = "physical_id_type";

    /**
     * Constant to indicate key for logical id to store in personal account.
     */
    public static final String RADIO_KEY_LOGICAL_ID = "logical_id";

    /**
     * Constant to indicate key for logical id type to store in personal account.
     */
    public static final String RADIO_KEY_LOGICAL_ID_TYPE = "logical_id_type";

    /**
     * Constant for keeping the index default value zero.
     */
    public static final int INDEX = 0;

    /**
     * Constant for keeping the index one.
     */
    public static final int INDEX_ONE = 1;

    /**
     * Constant for keeping the index two.
     */
    public static final int INDEX_TWO = 2;

    /**
     * Constant for keeping the preset index addition factor
     */
    public static final int PRESET_INDEX_ADDITION_FACTOR = 1;

    /**
     * Key used for fetching corresponding market area.
     */
    public static final String PROXY_MARKET_AREA = "PROXI_MARKET_AREA";

    /**
     * Key used for fetching PROXI_AUDIO_REPETITION.
     */
    public static final String PROXI_AUDIO_REPETITION = "PROXI_AUDIO_REPETITION";

    /**
     * Constant to keep preset source sirius.
     */
    public static final int TUNER_RESULT_SUCCESS = 0;

    /**
     * Constant for keeping the key of parameter for screen navigation.
     */
    public static final String SCREEN_NAVIGATION_PARAM = "screen_navigation_param";

    /**
     * Constant for keeping the key of parameter for preset key.
     */
    public static final String PRESET_KEY = "preset_key";

    /**
     * Constant for keeping the zero value
     */
    public static final int ZERO_VALUE = 0;

    /**
     * Constant for keeping the one value
     */
    public static final int ONE_VALUE = 1;

    /**
     * Constant for keeping the dummy value passing through the handler
     */
    public static final int HANDLER_DUMMY_VALUE = 0;

    /**
     * Constant for keeping the GupId of profile.
     */
    public static final String GUPID_KEY_FOR_PROFILE= "sxm_profile_key";

    /**
     * Constant for keeping the baseline package path.
     */
    public static final String PACKAGE_PATH = BACK_SLASH + "data" + BACK_SLASH
            + "vendor" + BACK_SLASH + "sirius-xm"  + BACK_SLASH + "resources";

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    public static final int DD_DEFAULT_VALUE = 0;

    /**
     * Constant for keeping the destination path to restore golden package.
     */
    public static final String  DEST_PATH = BACK_SLASH + "data" + BACK_SLASH + "vendor" + BACK_SLASH
            + "sirius-xm" + BACK_SLASH;

    /**
     * Constant for keeping the source path for golden package.
     */
    public static final String GOLDEN_PACKAGE_SRC_PATH = BACK_SLASH + "vendor" + BACK_SLASH
            + "etc" + BACK_SLASH + "MeaaSiriusXMService" + BACK_SLASH + "sxmbaselines" + BACK_SLASH + "resources" + BACK_SLASH;

    /**
     * Constant for keeping the command hexadecimal.
     */
    public static final int CMD = 0x22;

    /**
     * Constant for keeping the sub command hexadecimal.
     */
    public static final int SUBCMD = 0x31;

    /**
     * Constant for keeping the value of siriusxm antenna state connected.
     */
    public static final int SXM_ANTENNA_STATE_CONNECT = 0;

    /**
     * Constant for keeping the value of siriusxm antenna state open.
     */
    public static final int SXM_ANTENNA_STATE_OPEN = 1;

    /**
     * Constant for keeping the value of siriusxm antenna state short.
     */
    public static final int SXM_ANTENNA_STATE_SHORT = 2;

    /**
     * Constant for keeping the siriusxm antenna state cpu command delay for short.
     */
    public static final int SXM_ANTENNA_STATE_CPU_COM_DELAY = 5000;

    /**
     * Constant for keeping the emma shutdown delay for baseline reset.
     */
    public static final int SXM_BASELINE_EMMA_SHUTDOWN_DELAY = 5000;

    /**
     * Constant for keeping the emma shutdown sleep thread delay for baseline reset.
     */
    public static final int SXM_BASELINE_EMMA_SHUTDOWN_SLEEP_DELAY = 100;

    /**
     * Constant for keeping the siriusxm IVSM reset delay.
     */
    public static final int SXM_IVSM_RESET_DELAY = 5000;

    /**
     * Constant for keeping the EIK sub retry count.
     */
    public static final int EIK_RETRY_COUNT = 10;

    /**
     * Constant for keeping the EIK delay
     */
    public static final int EIK_DELAY = 100;

    /**
     * Constant for keeping the tuning delay for hardkey.
     */
    public static final int SXM_TUNE_DELAY = 400;

    /**
     * Constant for tuning timer interval.
     */
    public static final int TUNE_TIMER_INTERVAL = 100;

    /**
     * Constant for keeping the siriusxm IVSM file location.
     */
    public static final String PACKAGE_PATH_IVSM = BACK_SLASH + "storage" + BACK_SLASH + "emulated"
            + BACK_SLASH + "0" + BACK_SLASH + "sirius-xm" + BACK_SLASH + "resources" + BACK_SLASH + "T_ivsm_cycle";

    /***
     * Constant for keeping OK status message.
     */
    public static final String OK = "OK";

    /**
     * Constant for keeping Error message.
     */
    public static final String ERROR = "Error";

    /**
     * Constant for keeping Valid message.
     */
    public static final String VALID = "Valid";

    /**
     * Constant for keeping Invalid message.
     */
    public static final String INVALID = "Invalid";

    /**
     * Constant for keeping path literal.
     */
    public static final String PATH_LITERAL = "/";

    /**
     * Constant to keep back slash.
     */
    public static final String HYPHEN = "-";

    /**
     * Constant to denote invalid vehicle model
     */
    public static final int INVALID_VEHICLE_CONFIGURATION = 0;

    /**
     * Constant to keep Preset total item count in NAFTA region.
     */
    public static final int SXM_PRESET_TOTAL_ITEM_NAFTA = 30;

    /**
     * Constant to keep Preset total item count in NAFTA region 10.1L device.
     */
    public static final int SXM_PRESET_TOTAL_ITEM_NAFTA_10P1L = 36;
    /**
     * Constant to keep preset tune delay time in millis.
     */
    public static final long TUNE_PRESET_DELAY = 1000;

    /**
     * Key for getting cloud account data loaded notification.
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
    public static final int  PA_MODULE_ID_SIRIUSXM = 31;

    /**
     * Constant for valet Mode.
     */
    public static final int VALET_MODE = 6;

    /**
     *@brief This is default constructor for SiriusxmConstants.
     */
    private SiriusxmConstants() {
    }

    /**
     * @brief All image type constants will be added here.
     */
    @IntDef({ImageType.BACKGROUND, ImageType.ALBUM_ART,
            ImageType.CHANNEL_LOGO, ImageType.HOME_LOGO, ImageType.VISITOR_LOGO,
            ImageType.CATEGORY, ImageType.SUPER_CATEGORY, ImageType.CHANNEL_LIST_LOGO})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ImageType {
        short BACKGROUND = 1;
        short ALBUM_ART = 2;
        short CHANNEL_LOGO = 3;
        short HOME_LOGO = 4;
        short VISITOR_LOGO = 5;
        short CATEGORY = 6;
        short SUPER_CATEGORY = 7;
        short CHANNEL_LIST_LOGO = 8;
    }

    /**
     * Constants to represent CAN mute state change notification tye.
     */
    @IntDef({CanMuteStateChangeType.FLEET_VEHICLE_MUTE,
            CanMuteStateChangeType.KEY_SENSE_ENTERTAINMENT_MUTE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface CanMuteStateChangeType {
        int FLEET_VEHICLE_MUTE = 0;
        int KEY_SENSE_ENTERTAINMENT_MUTE = 1;
    }

    /**
     * All siriusxm Image selector types.
     */
    public @interface ImageSelector {
        int CATEGORY_ICON_ON_DARK_MEDIUM = 1;
        int CATEGORY_ICON_ON_DARK = 2;
        int TEAM_LOGO_ON_DARK_MEDIUM = 3;           // Can be used for ForYou, Preset Home and Away Team, Alert.
        int CATEGORY_BACKGROUND = 4;                // ForYou live channel background and sports channel background.
        int CHANNEL_COLOR_CHANNEL_LOGO_ON_DARK = 5; // For Preset channel logo,
        int LEAGUE_LOGO_ON_DARK_MEDIUM = 6;         // For Alert Sports league
        int CATEGORY_BACKGROUND_LANDSCAPE = 7;
        int TEAM_LOGO_ON_DARK = 8;
        int ALBUM_IMAGE_MEDIUM = 9;
        int IVSM_ICON= 10;
        int CATEGORY_ICON_ON_LIGHT= 11;
        int CHANNEL_COLOR_CHANNEL_LOGO_ON_LIGHT= 12;
        int TEAM_LOGO_ON_LIGHT= 13;
        int LEAGUE_LOGO_ON_LIGHT_MEDIUM= 15;
        int CATEGORY_ICON_ON_LIGHT_MEDIUM = 16;

    }

    /**
     * @brief Remove item from sports team result type constants will be added here.
     */
    @IntDef({RemoveTeam.RESULT_SUCCESS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RemoveTeam {
        int RESULT_SUCCESS = 1;
        int RESULT_FAIL = 0;
    }

    /**
     * @brief All Tuner Result type constants will be added here.
     */
    @IntDef({TunerResult.RESULT_SUCCESS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TunerResult {
        int RESULT_SUCCESS = 1;
        int RESULT_FAIL = 0;
    }

    /**
     * @brief All seek mode constants will be added here.
     */
    @IntDef({TunerResult.RESULT_SUCCESS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeekMode {
        int SEEK_FREQUENCY = 0;
        int SEEK_PI = 1;
    }

    /**
     * @brief Constants for identifying last active fragment.
     */
    @IntDef({LastModeBrowseFragment.SIRIUS_MUSIC})
    @Retention(RetentionPolicy.SOURCE)
    public @interface LastModeBrowseFragment {
        int SIRIUS_MUSIC = 0;
        int SIRIUS_SPORTS = 1;
        int SIRIUS_NEWS = 2;
        int SIRIUS_TALK = 3;
    }

    /**
     * @brief All seek direction constants will be added here.
     */
    @IntDef({TunerResult.RESULT_SUCCESS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeekDirection {
        int SEEK_NEXT = 1;
        int SEEK_PREVIOUS = 2;
    }

    /**
     * @brief All source type constants will be added here.
     */
    @IntDef({BandType.BAND_FM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BandType {
        int NONE = -1;
        int BAND_FM = 1;
        int BAND_AM = 2;
        int BAND_SIRIUS = 3;
        int BAND_DAB = 4;
    }

    /**
     * All play state type constants will be added here
     */
    @IntDef({PlayState.PLAY, PlayState.PAUSE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PlayState {
        int UNKNOWN = 1;
        int PLAY = 1;
        int PAUSE = 2;
    }

    /**
     * All Time Shift constants will be added here
     */
    @IntDef({TimeShift.LIVE, TimeShift.FORWARD, TimeShift.BACKWARD, TimeShift.BEGINNING_OF_BUFFER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TimeShift {
        int LIVE = 1;
        int FORWARD = 2;
        int BACKWARD = 3;
        int BEGINNING_OF_BUFFER = 4;
    }

    /**
     * All Tuner Result type constants will be added here
     */
    @IntDef({ApiResult.RESULT_SUCCESS, ApiResult.RESULT_FAIL, ApiResult.RESULT_INVALID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ApiResult {
        int RESULT_SUCCESS = 1;
        int RESULT_FAIL = 0;
        int RESULT_INVALID = -1;
    }

    /**
     * Diffrent types of sirius xm channels.irius
     */
    @IntDef({ChannelType.LIVE, ChannelType.SPORTS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ChannelType {
        int LIVE = 1;
        int SPORTS = 2;
    }

    /**
     * Types of audio feed states.
     */
    @IntDef({AudioFeed.NATIONAL, AudioFeed.AWAY, AudioFeed.HOME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioFeed {
        int NATIONAL = 1;
        int AWAY = 2;
        int HOME = 3;
    }

    /**
     * Types of ball possession status.
     */
    @IntDef({BallPossession.NATIONAL, BallPossession.AWAY, BallPossession.HOME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BallPossession {
        int NATIONAL = 1;
        int AWAY = 2;
        int HOME = 3;
    }

    /**
     * Types of bottom indicator status.
     */
    @IntDef({TopBottom.ERROR, TopBottom.TOP, TopBottom.BOTTOM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TopBottom {
        int ERROR = 1;
        int TOP = 2;
        int BOTTOM = 3;
        int MIDDLE = 4;
        int END = 5;
        int FINAL = 6;
    }

    /**
     * Type constants for song and artist.
     */
    @IntDef({SongArtistType.SONG, SongArtistType.ARTIST})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SongArtistType {
        int SONG = 1;
        int ARTIST = 2;
    }

    /**
     * Parameters to be passed to point the operation add or remove.
     */
    @IntDef({AddRemoveAlert.ADD, AddRemoveAlert.REMOVE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AddRemoveAlert {
        int ADD = 1;
        int REMOVE = 2;
    }

    /**
     * Parameters to be passed to point the operation enable or disable.
     */
    @IntDef({AlertNotifications.ENABLE, AlertNotifications.DISABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AlertNotifications {
        int ENABLE = 1;
        int DISABLE = 2;
    }

    /**
     * States of the service.
     */
    @IntDef({ServiceState.READY, ServiceState.STOPPED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ServiceState {
        int READY = 1;
        int STOPPED = 2;
    }
    /**
     * States of the logo state.
     */
    @IntDef({ImageState.READY, ImageState.NOT_READY, ImageState.LOADING})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ImageState {
        int READY = 1;
        int NOT_READY = 2;
        int LOADING = 3;
    }

    /**
     * @brief All set notification tile type constants will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface TileType {
        int NONE = 0;
        int SONG = 1;
        int ARTIST = 2;
        int HOME_TEAM = 3;
        int VIST_TEAM = 4;
    }

    /**
     * @brief All set notification tile type constants will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface SubscriptionStatus {
        int ERROR = 1;
        int SUBSCRIBED = 2;
        int NOT_SUBSCRIBED = 3;
        int SUBSCRIBED_DATA_SERVICES = 4;
        int SUSPEND_ALERT = 5;
        int SUSPEND_ALERT_DATA_SERVICES = 6;
        int SUSPENDED = 7;
    }

    /**
     * @brief All set notification tile type constants will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface NotificationAciton {
        int PRIMARY_BUTTON = 1;
        int SECONDARY_BUTTON = 2;
        int TERTIARY_BUTTON = 3;
        int DISMISS_BUTTON= 4;
        int AUTO_DISMISSED = 5;
    }

    /**
     * @brief All screen name constants will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface Screen {
        String NONE = "None";
        String WELCOME = "Welcome";
        String NOW_PLAYING = "NowPlaying";
        String LINEAR_TUNER = "LinearTuner";
        String DIRECT_TUNER= "DirectTune";
        String RECOMMENDED = "Recommended";
        String HOME = "Home";
        String DIAL_PHONE = "DialPhone";
        String MANAGE_TEAMS_NOTIFICATION = "ManageTeamsNotifications";
        String MANAGE_ARTIST_NOTIFICATION = "ManageArtistSongNotifications";
        String DISMISS = "Dismiss";
    }

    /**
     * Constants for Preset count based on region.
     */
    @IntDef({PresetCount.MARKET_TYPE_LATAM})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface PresetCount {
        int MARKET_TYPE_LATAM = 24;
        int MARKET_TYPE_NON_LATAM = 30;
        int TEN_POINT_ONE_NON_LATAM = 36;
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
     * @brief Vehicle favorite type constants.
     */
    @IntDef({VehicleFavType.CHANNEL, VehicleFavType.AWAY_TEAM, VehicleFavType.HOME_TEAM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleFavType {
        int CHANNEL = 0;
        int AWAY_TEAM = 1;
        int HOME_TEAM = 2;
    }

    /**
     * @brief Vehicle favorite type constants.
     */
    @IntDef({PresetItemType.CHANNEL, PresetItemType.AWAY_TEAM, PresetItemType.HOME_TEAM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PresetItemType {
        int CHANNEL = 0;
        int AWAY_TEAM = 1;
        int HOME_TEAM = 2;
    }

    /**
     * @brief All Game state will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface GameState {
        int PREGAME = 1;
        int DELAYED = 2;
        int SCHEDULED = 3;
        int IN_PROGRESS = 4;
        int RESCHEDULED = 5;
        int SUSPENDED = 6;
        int TERMINATED = 7;
        int ABANDONED = 8;
        int FINAL = 9;
        int UNKNOWN = 10;
    }

    /**
     * Siriusxm SiriusxmGameState Id.
     */
    public @interface SiriusxmGameState {
        String PREGAME = "Pre-game";
        String DELAYED = "Delayed";
        String SCHEDULED = "Scheduled";
        String IN_PROGRESS = "InProgress";
        String RESCHEDULED = "Rescheduled";
        String SUSPENDED = "Suspended";
        String TERMINATED = "Terminated";
        String ABANDONED = "Abandoned";
        String FINAL = "Final";
        String UNKNOWN = "Unknown";
        String UPCOMING = "Upcoming";
    }

    /**
     * @brief ExternalInputKey service events
     */
    public @interface ExtInputKeyAidlNotification {
        int PRESET_ADVANCE_PRESS = 1;
        int SCREEN_ON_OFF = 2;
        int RIGHT_PRESS = 3;
        int LEFT_PRESS = 4;
    }

    /**
     * @brief Siriusxm confirmation tone types.
     */
    public @interface confirmationTones {
        int CONFIRMATION_TONE_1 = 0;
        int CONFIRMATION_TONE_2 = 1;
        int CONFIRMATION_TONE_3 = 2;
        int FX_KEYPRESS_INVALID = 9;
    }

    /**
     * Constants for siriusxm audio state
     */
    public @interface AudioState {
        int AUDIO_STATUS_PLAY = 0;
        int AUDIO_STATUS_PAUSE = 1;
    }


    /**
     * @brief All seek direction constants will be added here.
     */
    @IntDef({HardKeyDirection.NEXT, HardKeyDirection.PREVIOUS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface HardKeyDirection {
        int NEXT = 1;
        int PREVIOUS = 2;
    }

    /**
     * @brief Constants for source types.
     */
    @IntDef({SourceType.SIRIUS_XM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SourceType {
        int SIRIUS_XM = 6;
    }

    /**
     * @brief User profile state will be added here.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProfileState {
        int CREATE_PROFILE = 1;
        int SWITCH_PROFILE = 2;
    }

    /**
     * @brief Switch broadcast items.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface BroadCast {
        int AWAY = 1;
        int HOME = 2;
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
        int TYPE_1 = 1; // parked
        int TYPE_2 = 2;
        int TYPE_3 = 3;
        int TYPE_4 = 4;
        int TYPE_5 = 5;
        int TYPE_6 = 6;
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
     * User mute state
     */
    @IntDef({MuteState.OFF,
            MuteState.ON})
    public @interface MuteState {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * User data reset state.
     */
    @IntDef({UserResetStatus.STARTED,
            UserResetStatus.COMPLETED})
    public @interface UserResetStatus {
        int STARTED = 1;
        int COMPLETED = 0;
    }

    /**
     * User data reset state.
     */
    @IntDef({LogoItem.LIVE_CHANNEL, LogoItem.CATEGORY,
            LogoItem.SUPER_CATEGORY, LogoItem.SPORTS_LEAGUE,
            LogoItem.SPORTS_TEAM})
    public @interface LogoItem {
        // NB : This constant should be aligned with the swigValue of
        //      static final object of LogoItemInfo.LogoItem.
        int LIVE_CHANNEL = 1;
        int CATEGORY = 2;
        int SUPER_CATEGORY = 3;
        int SPORTS_LEAGUE = 4;
        int SPORTS_TEAM = 5;
    }

    /**
     * SiriusXM Diagnostics IndicationCode Id.
     */
    @StringDef({SiriusxmDiagIndicationCode.IC_NOMINAL, SiriusxmDiagIndicationCode.IC_FAIL,
            SiriusxmDiagIndicationCode.IC_FA_ALREADY_SELECTED, SiriusxmDiagIndicationCode.IC_FA_MPA_INVALID,
            SiriusxmDiagIndicationCode.IC_FA_OTA_INVALID, SiriusxmDiagIndicationCode.IC_FA_INDEX_INVALID,
            SiriusxmDiagIndicationCode.IC_FA_SELECTION_REQUIRED, SiriusxmDiagIndicationCode.IC_FA_ERROR_CRYPTO})
    public @interface SiriusxmDiagIndicationCode {
        String IC_NOMINAL = "IC_NOMINAL";
        String IC_FAIL = "IC_FAIL";
        String IC_FA_ALREADY_SELECTED = "IC_FA_ALREADY_SELECTED";
        String IC_FA_MPA_INVALID = "IC_FA_MPA_INVALID";
        String IC_FA_OTA_INVALID = "IC_FA_OTA_INVALID";
        String IC_FA_INDEX_INVALID = "IC_FA_INDEX_INVALID";
        String IC_FA_SELECTION_REQUIRED = "IC_FA_SELECTION_REQUIRED";
        String IC_FA_ERROR_CRYPTO = "IC_FA_ERROR_CRYPTO";
    }

    /**
     * Notification message type.
     */
    @IntDef({NotificationMessageType.DEFAULT,
            NotificationMessageType.ARTIST,
            NotificationMessageType.SPORTS,
            NotificationMessageType.IVSM})
    public @interface NotificationMessageType {
        int DEFAULT = 0;
        int ARTIST = 1;
        int SPORTS = 2;
        int IVSM = 3;
    }

    /**
     *  Integer Constants for Vehicle Model Year.
     */
    @IntDef({
            VehicleModelYear.DTMY25
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModelYear {
        int DTMY25 = 25;
    }

    /**
     * Constants for radio SiriusXm audio mute state.
     */
    public @interface SiriusXmMuteState {
        int MUTE_OFF = 0;
        int MUTE_ON = 1;
        int MUTE_TOGGLE = 2;
    }

    /**
     * @brief ExternalInputKey preset hardkey
     */
    public @interface PresetHardKeys {
        int PRESET_ADVANCE = 9;
        int RIGHT = 10;
        int LEFT = 11;
    }

    /**
     * Constants defined for firmware update status.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
            FirmwareUpdateStatus.EMMA_NOT_READY,
            FirmwareUpdateStatus.START_SERVICE_FAILED,
            FirmwareUpdateStatus.FILE_UPLOAD_FAILED,
            FirmwareUpdateStatus.UPDATE_API_FAILED,
            FirmwareUpdateStatus.FIRMWARE_UPDATE_UNKNOWN,
            FirmwareUpdateStatus.FIRMWARE_UPDATE_IDLE,
            FirmwareUpdateStatus.FIRMWARE_UPDATE_READY,
            FirmwareUpdateStatus.FIRMWARE_UPDATE_IN_PROGRESS,
            FirmwareUpdateStatus.FIRMWARE_UPDATE_ABORTED,
            FirmwareUpdateStatus.FIRMWARE_UPDATE_FAILED,
            FirmwareUpdateStatus.FIRMWARE_UPDATE_SUCCESS,
            FirmwareUpdateStatus.MODULE_RESET_SUCCESS,
            FirmwareUpdateStatus.MODULE_RESET_UPDATING,
            FirmwareUpdateStatus.MODULE_RESET_ERROR,
            FirmwareUpdateStatus.FILE_NOT_EXIST,
            FirmwareUpdateStatus.FILE_IO_EXCEPTION,
            FirmwareUpdateStatus.FILE_COP_NOT_FOUND,
            FirmwareUpdateStatus.FILE_CAP_NOT_FOUND,
            FirmwareUpdateStatus.FILE_COP_UPLOAD_FAILED,
            FirmwareUpdateStatus.FILE_CAP_UPLOAD_FAILED,
    })
    public @interface FirmwareUpdateStatus {
        int EMMA_NOT_READY                   = 1;
        int START_SERVICE_FAILED             = 2;
        int FILE_UPLOAD_FAILED               = 3;
        int UPDATE_API_FAILED                = 4;
        int FIRMWARE_UPDATE_UNKNOWN          = 5;
        int FIRMWARE_UPDATE_IDLE             = 6;
        int FIRMWARE_UPDATE_READY            = 7;
        int FIRMWARE_UPDATE_IN_PROGRESS      = 8;
        int FIRMWARE_UPDATE_ABORTED          = 9;
        int FIRMWARE_UPDATE_FAILED           = 10;
        int FIRMWARE_UPDATE_SUCCESS          = 11;
        int MODULE_RESET_SUCCESS             = 12;
        int MODULE_RESET_UPDATING            = 13;
        int MODULE_RESET_ERROR               = 14;
        int FILE_NOT_EXIST                   = 15;
        int FILE_IO_EXCEPTION                = 16;
        int FILE_COP_NOT_FOUND               = 17;
        int FILE_CAP_NOT_FOUND               = 18;
        int FILE_COP_UPLOAD_FAILED           = 19;
        int FILE_CAP_UPLOAD_FAILED           = 20;
    }

    /**
     * Different types of IPC audio status.
     */
    @IntDef({IpcAudioStatusType.CHANNEL, IpcAudioStatusType.METADATA, IpcAudioStatusType.SEEK})
    public @interface IpcAudioStatusType {
        int CHANNEL = 1;
        int METADATA = 2;
        int SEEK = 3;
        int CLEAR_AUDIO = 0;
    }

    /**
     * @brief Audio availability status.
     */
    public @interface Audio {
        int AVAILABLE = 1;
        int NOT_AVAILABLE = 2;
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
     * @brief Vehicle Model String constants.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModelString {
        String UNKNOWN = "Unknown";
    }

    /**
     * @brief Vehicle Model String constants.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModelYearText {
        String DT = "DT";
    }

    /**
     * Audio Repetition from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioRepetition {
        int ABSENT = 0;
        int PRESENT  = 1;
    }

    /**
     * @brief EMMA fault event types.
     */
    @IntDef({FaultEvent.NO_FAULT_ERROR, FaultEvent.SAT_MODULE_ERROR, FaultEvent.SAT_TEMP_ERROR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface FaultEvent {
        int NO_FAULT_ERROR = 0;
        int SAT_MODULE_ERROR = 1;
        int SAT_TEMP_ERROR = 2;
    }
}
