/**
 * @file        SiriusxmConstants.java
 * @brief       This file contains the constants used for siriusxm hmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

/**
 * @brief Implementation for SiriusXmConstants class.
 *        SiriusXmConstants contains constants for SiriusxmHMI.
 */
public class SiriusXmConstants {

    /**
     * Media HMI trace siriusxm log tag.
     */
    public static final String XM_TAG = "SiriusxmHmi";

    /**
     * String value for parent frament null trace log
     */
    public static final String PARENT_FRAGMENT_NULL = "Parent fragmment null";

    /**
     * String value for current source status null trace log
     */
    public static final String CURRENT_SOURCE_STATUS_NULL = "Current source status null";

    /**
     * String value for current source status null trace log
     */
    public static final String FRAGMENT_NOT_ATTACHED = "Fragment is not attached";

    /**
     * Constant string to rescheduled modal exception.
     */
    public static final String RESCHEDULED_MODAL_EXCEPTION = "Rescheduled modal exception";

    /**
     * Constant to store siriusxm linear tuner VIEW TYPE - NORMAL Tiles.
     */
    public static final int VIEW_TYPE_NORMAL = 1;

    /**
     * Constant to store siriusxm linear tuner VIEW TYPE - GAP Tile for representing GAP.
     */
    public static final int VIEW_TYPE_GAP = 2;

    /**
     * Siriusxm SuperCategory items.
     */
    public static final int SXM_CAT_MUSIC = 0;
    public static final int SXM_CAT_SPORTS = 1;
    public static final int SXM_CAT_NEWS = 2;
    public static final int SXM_CAT_TALK = 3;

    /**
     * Constant value for zero.
     */
    public static final int CONST_ZERO = 0;

    /**
     * Constant value for one.
     */
    public static final int CONST_ONE = 1;

    /**
     * Siriusxm constant value for channel number zero.
     */
    public static final int CHANNAL_NUMBER_ZERO_CASE = 0;

    /**
     * Siriusxm constant value for tune success.
     */
    public static final int TUNE_SUCCESS = 1;

    /**
     * Siriusxm constant value for maximum character length.
     */
    public static final int MAX_CHARACTER_LIMIT = 24;

    /**
     * Siriusxm constant value for maximum character length in now playing.
     */
    public static final int MAX_NOWPLAY_CHARACTER_LIMIT = 36;

    /**
     * Siriusxm constant value for maximum digit.
     */
    public static final int MAX_DIGIT = 9;

    /**
     * Constant for keeping invalid value for string.
     */
    public static final String INVALID_STRING_VALUE = "";

    /**
     * Constant for keeping white space for string.
     */
    public static final String INVALID_STRING_WHITE_SPACE = " ";

    /**
     * Constant for keeping @ value for string.
     */
    public static final String TEAM_SCORE_SEPERATOR_VALUE = "@";

    /**
     * Constant for keeping channel short string value.
     */
    public static final String CHANNEL_SHORT = "Ch ";

    /**
     * Siriusxm constant value for minimum digit.
     */
    public static final int MIN_DIGIT = 0;

    /**
     * Siriusxm constant value for array index zero.
     */
    public static final int INDEX_ZERO = 0;

    /**
     * Siriusxm constant value for keeping the string for back ground resource key variable
     */
    public static final String SET_BACKGROUND_RESOURCES = "setBackgroundResource";

    /**
     * Siriusxm constant value for index one.
     */
    public static final int INDEX_ONE = 1;

    /**
     * Siriusxm loading state timer delay.
     */
    public static final int SIRIUSXM_TIMER_DELAY = 3000;

    /**
     * Siriusxm loading state timer delay.
     */
    public static final int SIRIUSXM_TIMER_MAX = 6000;

    /**
     * Siriusxm timer interval.
     */
    public static final int SIRIUSXM_TIMER_INTERVAL = 1000;

    /**
     * Siriusxm tune knob delay.
     */
    public static final int SIRIUSXM_TUNE_KNOB_DELAY = 100;

    /**
     * Constant for delaying browse enter.
     */
    public static final int BROWSE_ENTER_DELAY = 100;

    /**
     * Siriusxm timer interval.
     */
    public static final int SIRIUSXM_COACHING_POPUP_DELAY = 100;

    /**
     * Siriusxm click timer interval.
     */
    public static final int SIRIUSXM_CLICK_DELAY = 500;

    /**
     * Siriusxm invalid position.
     */
    public static final int SIRIUSXM_INVALID_POSITION = -1;

    /**
     * Siriusxm timer interval for progress bar.
     */
    public static final int SIRIUSXM_PROGRESS_BAR_TIMER = 12000;

    /**
     * Siriusxm tile alpha value when contextual banner is enabled.
     */
    public static final float SIRIUSXM_CONTEXTUAL_LOW_ALPHA = 0.2F;

    /**
     * Siriusxm tile alpha value when disabled state.
     */
    public static final float SIRIUSXM_LOW_ALPHA = 0.2F;

    /**
     * Siriusxm tile alpha value for normal case.
     */
    public static final float SIRIUSXM_CONTEXTUAL_FULL_ALPHA = 1F;

    /**
     * Siriusxm tile alpha value for normal alpha.
     */
    public static final float SIRIUSXM_FULL_ALPHA = 1F;

    /**
     * Siriusxm contextual banner text character limit.
     */
    public static final int SIRIUSXM_CONTEXTUAL_CHAR_LIMIT = 19;

    /**
     * Siriusxm contextual banner text character limit.
     */
    public static final int SIRIUSXM_TRACK_NAME_CHAR_LIMIT = 24;

    /**
     * Constant for passing preset key in Bundle for SiriusXm.
     */
    public static final String BUNDLE_PRESET_KEY = "BUNDLE_PRESET_KEY";

    /**
     * Constant to store siriusxm confirmation fragment tag.
     */
    public static final String SIRIUSXM_CONFIRMATION_TAG = "SIRIUSXM_CONFIRMATION_TAG";

    /**
     * Constant to store siriusxm sports league list.
     */
    public static final String SIRIUSXM_SPORT_LEAGUE_LIST = "SIRIUSXM_SPORT_LEAGUE_LIST";

    /**
     * Constant to store siriusxm vehicle preset fragment tag.
     */
    public static final String SIRIUSXM_VEHICLE_PRESET_TAG = "SIRIUSXM_VEHICLE_PRESET_TAG";

    /**
     * Constant to store siriusxm team logo uri.
     */
    public static final String TEAM_LOGO_URI = "TEAM_LOGO_URI";

    /**
     * Constant to store siriusxm sports league id.
     */
    public static final String LEAGUE_ID = "LEAGUE_ID";

    /**
     * Constant to store siriusxm league list.
     */
    public static final String LEAGUE_LIST = "LEAGUE_LIST";

    /**
     * Constant to store artist and song priority.
     */
    public static final int PRIORITY_TWO = 2;

    /**
     * Constant to string value of sub category.
     */
    public static final String SUB_CATEGORY = "SubCategory";

    /**
     * Constant to store sports team fragment tag.
     */
    public static final String SIRIUSXM_SPORTS_TEAM = "SIRIUSXM_SPORTS_TEAM";

    /**
     * Constant to store sports league fragment tag.
     */
    public static final String SIRIUSXM_SPORTS_LEAGUE = "SIRIUSXM_SPORTS_LEAGUE";

    /**
     * Constant to store sports max notofications reached tag.
     */
    public static final String SIRIUSXM_MAX_NOTIFICATION_REACHED = "SIRIUSXM_MAX_NOTIFICATION_REACHED";

    /**
     * Constant to store minimum timer for slow to load screen.
     */
    public static final int SIRIUSXM_LOADING_TIMER = 1000;

    /**
     * Constant to store siriusxm sports list size.
     */
    public static final int SIRIUSXM_SPORTS_LIST_SIZE = 24;

    /**
     * Constant for passing siriusxm ArtistSongAlertInfo class in Bundle.
     */
    public static final String BUNDLE_SXM_ARTISTSONG = "BUNDLE_SXM_ARTISTSONG";

    /**
     * Constant for passing siriusxm SportsTeamAlertInfo class in Bundle.
     */
    public static final String BUNDLE_SXM_SPORTSALERT = "BUNDLE_SXM_SPORTSALERT";

    /**
     * Constant for passing siriusxm channel type in Bundle.
     */
    public static final String BUNDLE_SXM_CHANNELTYPE = "BUNDLE_SXM_CHANNELTYPE";

    /**
     * Constant for passing siriusxm sports team list position in Bundle.
     */
    public static final String BUNDLE_SXM_SPORTS_TEAM_POSITION = "BUNDLE_SXM_SPORTS_TEAM_POSITION";

    /**
     * Constant for passing siriusxm sports team list item status in Bundle.
     */
    public static final String BUNDLE_SXM_SPORTS_TEAM_ALERT_STATUS = "BUNDLE_SXM_SPORTS_TEAM_ALERT_STATUS";

    /**
     * Constant to store ACTION_POPUP_CLOSE.
     */
    public static final String ACTION_POPUP_CLOSE = "com.mediahmi.siriusxm.action.CLOSE_POPUP";

    /**
     * Constant to store ACTION_POPUP_SWITCH_SCREEN.
     */
    public static final String ACTION_POPUP_SWITCH_SCREEN = "com.mediahmi.siriusxm.action.ACTION_POPUP_SWITCH_SCREEN";

    /**
     * Constant to store ACTION_POPUP_SWITCH_SCREEN_SETTINGS.
     */
    public static final String ACTION_POPUP_SWITCH_SCREEN_SETTINGS = "com.mediahmi.siriusxm.action"
            + ".ACTION_POPUP_SWITCH_SCREEN_SETTINGS";

    /**
     * Constant to store ACTION_POPUP_PRIMARY_BUTTON.
     */
    public static final String ACTION_POPUP_PRIMARY_BUTTON = "com.mediahmi.siriusxm.action.PRIMARY_BUTTON";

    /**
     * Constant to store ACTION_POPUP_SECONDARY_BUTTON.
     */
    public static final String ACTION_POPUP_SECONDARY_BUTTON = "com.mediahmi.siriusxm.action.SECONDARY_BUTTON";

    /**
     * Constant to store ACTION_NOTIFICATION_CLICK.
     */
    public static final String ACTION_NOTIFICATION_CLICK = "com.mediahmi.siriusxm.action.NOTIFICATION_CLICK";

    /**
     * Constant to store ACTION_NOTIFICATION_DELETE.
     */
    public static final String ACTION_NOTIFICATION_DELETE = "com.mediahmi.siriusxm.action.NOTIFICATION_DELETE";

    /**
     * String value to for "For You".
     */
    public static final String SXM_FOR_YOU = "For You";

    /**
     * String value to for "For You".
     */
    public static final String SXM_LIVE_GAMES = "Live Games";

    /**
     * String value "Call SiriusXM".
     */
    public static final String CALL_SXM = "Call SiriusXM";

    /**
     * String value to for "SXM".
     */
    public static final String SXM = "SXM";

    /**
     * String value to for default color.
     */
    public static final String BANK_SCROLLER_DEFAULT_COLOR = "divider";

    /**
     * String value to for selected color
     */
    public static final String BANK_SCROLLER_SELECTED_COLOR = "bg_apps_tab_strip";

    /**
     * String value to for "Music".
     */
    public static final String SXM_MUSIC = "Music";

    /**
     * String value to for "Sports".
     */
    public static final String SXM_SPORTS = "Sports";

    /**
     * String value to for "Sports".
     */
    public static final String SPORTS_GAME = "Sports Game";

    /**
     * String value to for "News".
     */
    public static final String SXM_NEWS = "News";

    /**
     * String value to for "Traffic".
     */
    public static final String SXM_TRAFFIC = "Traffic";

    /**
     * String value to for "Talk".
     */
    public static final String SXM_TALK = "Talk";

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
     * String value to for "BUNDLE_SXM_MANGE_NOTIFICATION".
     */
    public static final String BUNDLE_SXM_MANGE_NOTIFICATION = "BUNDLE_SXM_MANGE_NOTIFICATION";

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
     * Constant to denote all drawable resource.
     */
    public static final String IC_SXM_POP = "ic_sxm_pop";
    public static final String IC_SXM_ROCK = "ic_sxm_rock";
    public static final String IC_SXM_DANCE_ELECTRONICA = "ic_sxm_dance_electronica";
    public static final String IC_SXM_COUNTRY = "ic_sxm_country";
    public static final String IC_SXM_JAZZ_STANDARD = "ic_sxm_jazz_standard";
    public static final String IC_SXM_CLASSICAL = "ic_sxm_classical";
    public static final String IC_SXM_FOR_YOU = "ic_sxm_for_you";
    public static final String IC_SXM_MUSIC = "ic_sxm_music";
    public static final String IC_SXM_SPORTS = "ic_sxm_sports";
    public static final String IC_SXM_NEWS = "ic_sxm_news";
    public static final String IC_SXM_TALK = "ic_sxm_talk";
    public static final String SPORTS_ARTIST = "sports_artist";
    public static final String SPORTS_LEAGUE = "sports_league";
    public static final String SPORTS_TEAM = "sports_team";
    public static final String SPORTS_LEAGUE_MSG = "Tap to select a sports league";
    public static final String SPORTS_TEAM_MSG = "Tap to add a team to your notifications";
    public static final String SPORTS_NOTIFICATION_MSG = "Tap to enable/disable notifications."
            + " Press and hold a tile to delete";

    /**
     * Constant SXM_EXTRA_NOTIFICATION to store ExplicitIntent key.
     */
    public static final String SXM_EXTRA_NOTIFICATION = "SXM_EXTRA_NOTIFICATION";

    /**
     * String value for contextual banner for subscribe to listen.
     */
    public static final String SXM_CONTEXTUAL_BANNER_SUBSCRIBE_TO_LISTEN = "Subscribe to listen";

    /**
     * String value for contextual banner for upgrade to listen.
     */
    public static final String SXM_CONTEXTUAL_BANNER_UPGRADE_TO_LISTEN = "Upgrade to listen";

    /**
     * String value for contextual banner for try me.
     */
    public static final String SXM_CONTEXTUAL_BANNER_TRY_ME = "Try me";

    /**
     * String value for background resources
     */
    public static final String SET_BG_RESOURCES = "setBackgroundResource";

    /**
     *  String value for category id
     */
    public static final String SXM_CATEGORY_ID = "category_id";

    /**
     *  String value for sub category id
     */
    public static final String SXM_SUB_CATEGORY_ID = "sub_category_id";

    /**
     * String value for contextual banner for music.
     */
    public static final String SXM_MUSIC_CONTEXTUAL_BANNER_SUBSCRIBE_TO_LISTEN = "Subscribe to listen";

    /**
     * Constant to store BUNDLE_SXM_QUEUE_ID.
     */
    public static final String BUNDLE_SXM_QUEUE_ID = "BUNDLE_SXM_QUEUE_ID";

    /**
     * Constant to store BUNDLE_SXM_PHONE_CONNECTED.
     */
    public static final String BUNDLE_SXM_PHONE_CONNECTED = "BUNDLE_SXM_PHONE_CONNECTED";

    /**
     * Constant to store BUNDLE_SXM_PRIMARY_BUTTON_TEXT.
     */
    public static final String BUNDLE_SXM_PRIMARY_BUTTON_TEXT = "BUNDLE_SXM_PRIMARY_BUTTON_TEXT";

    /**
     * Constant to store BUNDLE_SXM_SECONDARY_BUTTON_TEXT.
     */
    public static final String BUNDLE_SXM_SECONDARY_BUTTON_TEXT = "BUNDLE_SXM_SECONDARY_BUTTON_TEXT";

    /**
     * Constant to store BUNDLE_SXM_FROM_NOTI_CENTER.
     */
    public static final String BUNDLE_SXM_FROM_NOTI_CENTER = "BUNDLE_SXM_NOTI_CENTER";

    /**
     * Constant to store BUNDLE_SXM_MESSAGE_DATA.
     */
    public static final String BUNDLE_SXM_MESSAGE_DATA = "BUNDLE_SXM_MESSAGE_DATA";

    /**
     * Constant to store BUNDLE_SXM_MESSAGE_DATA.
     */
    public static final String BUNDLE_NOTIFICATION_DETAILS = "BUNDLE_NOTIFICATION_DETAILS";

    /**
     * Constant to store BUNDLE_SXM_MESSAGE_DATA.
     */
    public static final String BUNDLE_NOTIFICATION_EXTRA =  "BUNDLE_NOTIFICATION_EXTRA";

    /**
     * Constant for Linear Tuner Fragment.
     */
    public static final String LINEAR_TUNER_TAG = "LINEAR TUNER FRAGMENT";

    /**
     * Constant to store POPUP_TYPE_SXM.
     */
    public static final int POPUP_TYPE_SXM = 2;

    /**
     * Maximum count of points in an axis.
     */
    public static final int SXM_MAXIMUM_ALERT_SET_COUNT = 24;

    /**
     * Constant value for rotation angle zero degree.
     */
    public static final int SXM_ROTATE_ZERO = 0;

    /**
     * Constant value for rotation angle 180 degree.
     */
    public static final int SXM_ROTATE_180 = 180;

    /**
     * Constant to store POPUP_DISPLAY_TIMEOUT_ARTIST_SONG.
     */
    public static final int POPUP_DISPLAY_TIMEOUT_SXM_POPUP = 15;

    /**
     * Constant to store SIRIUSXM_COACHING_TEXT_TIMEOUT.
     */
    public static final int SIRIUSXM_COACHING_TEXT_TIMEOUT = 15;

    /**
     * Constant to store POPUP_TYPE_SONG_ARTIST_NOTIFICATION.
     */
    public static final int POPUP_TYPE_SONG_ARTIST_NOTIFICATION = 1;

    /**
     * Constant to store BUNDLE_SCREEN_NAME_SXM.
     */
    public static final String BUNDLE_SCREEN_NAME_SXM = "SCREEN_NAME_SXM";

    /**
     * Constant to store BUNDLE_PARAM_SXM.
     */
    public static final String BUNDLE_PARAM_SXM = "PARAM_SXM";
    /**
     * Constant for keeping the one hour timestamp.
     */
    public static final int SIRIUSXM_PROGRESS_BAR_HOUR = 3600000;

    /**
     * Constant for storing siirusxm progress buffer size.
     */
    public static final int SIRIUSXM_PROGRESS_MAX = 100;

    /**
     * Constant to store BUNDLE_CHANNEL_NUMBER.
     */
    public static final String BUNDLE_CHANNEL_NUMBER = "BUNDLE_CHANNEL_NUMBER";

    /**
     * Constant to store BUNDLE_RECEIPT_NUMBER.
     */
    public static final String BUNDLE_RECEIPT_NUMBER = "BUNDLE_RECEIPT_NUMBER";

    /**
     * Constant to store BUNDLE_POPUP_FROM_WIDGET.
     */
    public static final String BUNDLE_POPUP_FROM_WIDGET = "BUNDLE_POPUP_FROM_WIDGET";

    /**
     * Constant for keeping the Tile width of popup
     */
    public static final int TILE_WIDTH = 450;

    /**
     * Constant for keeping the Tile Logo width of popup
     */
    public static final int TILE_LOGO_WIDTH = 80;

    /**
     * Constant for keeping the Tile margin top of popup
     */
    public static final int TILE_MARGIN_TOP = 30;

    /**
     * Constant for keeping the Tile margin bottom of popup
     */
    public static final int TILE_MARGIN_BOTTOM = 30;

    /**
     * Constant for keeping the Tile margin left of popup
     */
    public static final int TILE_MARGIN_LEFT = 20;

    /**
     * Constant for keeping the Tile margin right of popup
     */
    public static final int TILE_MARGIN_RIGHT = 20;

    /**
     * Constant for keeping the Tile image height of popup
     */
    public static final int TILE_IMAGE_HEIGHT = 120;

    /**
     * Constant for keeping the Tile text size of popup
     */
    public static final int TEXT_SIZE = 25;

    /**
     * Constant value to store the image layout params.
     */
    public static final int IMAGE_LAYOUT_PARAMS = 40;

    /**
     * Constant for keeping notification dialogue fragment delay value
     */
    public static final int SXM_NOTIFICATION_FRAGMENT_DELAY = 100;

    /**
     * Constant for keeping notification popup delay value
     */
    public static final int SXM_NOTIFICATION_POPUP_DELAY = 30;

    /**
     * Constant for keeping fragment loading delay value
     */
    public static final int SXM_FRAG_LOAD_DELAY = 100;

    /**
     * Constant for keeping bundle key value for tune request status.
     */
    public static final String BUNDLE_SXM_TUNE_STATUS = "tune_status";

    /**
     * Constant for keeping bundle key value for neritic tuning or not.
     */
    public static final String BUNDLE_SXM_ISNERITIC_TUNING = "isneritic_tuning";

    /**
     * Constant for keeping bundle value for identifying block explicit model popup
     */
    public static final String POPUP_MODEL_BLOCK_EXPLICIT = "BLOCK_EXPLICIT_MODEL";

    /**
     * Constant for keeping bundle value for identifying game scheduled model popup
     */
    public static final String POPUP_MODEL_GAME_SCHEDULED = "POPUP_MODEL_GAME_SCHEDULED";

    /**
     * Constant for bundle tab position.
     */
    public static final String BUNDLE_TAB_STRING = "BUNDLE_TAB_POSITION";

    /**
     * Constant for keeping siriusxm settings fragment loading delay value
     */
    public static final long SXM_SETTINGS_DELAY = 100;

    /**
     * Constant for keeping the sxm audio status.
     */
    public static final String BUNDLE_AUDIO_AVAILABILITY = "audio_availaility";

    /**
     * Constant for keeping the sxm audio timeout.
     */
    public static final String BUNDLE_AUDIO_TIME_OUT = "audio_timeout";

    /**
     * Constant to store marketing notification priority.
     */
    public static final int PRIORITY_THREE = 3;

    /**
     * Constant to store POPUP_DISPLAY_TIMEOUT.
     */
    public static final int POPUP_DISPLAY_TIMEOUT_SXM = 8;

    /**
     * Constant to store PRESET_INFO_CHANNEL_CONTENT.
     */
    public static final String PRESET_INFO_CHANNEL_CONTENT = "PRESET_INFO_CHANNEL_CONTENT";

    /**
     * Constant to denote invalid vehicle model
     */
    public static final int SXM_TOGGLE_SWITCH_DELAY = 300;

    /**
     * Constant to denote eight point four and seven rounded corner for you value.
     */
    public static final float SXM_EIGHT_POINT_FOUR_ROUND_CORNER = 0.008F;

    /**
     * Constant to denote eight point four and seven rounded corner for you value.
     */
    public static final float SXM_EIGHT_POINT_FOUR_WIDGET_ROUND_CORNER = 0.015F;

    /**
     * Constant to denote ten point one rounded corner for you value.
     */
    public static final float SXM_TEN_POINT_ONE_ROUND_CORNER = 0.015F;

    /**
     * Constant to denote ten point one rounded corner widget value.
     */
    public static final float SXM_TEN_POINT_ONE_WIDGET_ROUND_CORNER = 0.017F;

    /**
     * Constant to denote browse enter click with a delay of 2000 ms.
     */
    public static final long SIRIUS_BROWSE_ENTER_DELAY = 2000;

    /**
     * Constant to denote start of scroll with delay of 1000 ms after scroll is stopped.
     */
    public static final long SIRIUS_START_SCROLL_WITH_DELAY = 1000;

    /**
     * Constant to denote listen now text.
     */
    public static final String LISTEN_NOW_TEXT = "Listen Now";

    /**
     * Siriusxm SiriusxmGameState Id.
     */
    public @interface SiriusxmGameState {
        String PREGAME = "Pregame";
        String DELAYED = "Delayed";
        String SCHEDULED = "Scheduled";
        String IN_PROGRESS = "InProgress";
        String RESCHEDULED = "Rescheduled";
        String SUSPENDED = "Suspended";
        String TERMINATED = "Terminated";
        String ABANDONED = "Abandoned";
        String FINAL = "Final";
        String UNKNOWN = "Unknown";
    }

    /**
     * Siriusxm confirmation tone types.
     */
    public @interface ConfirmationToneTypes {
        int CONFIRMATION_TONE_1 = 0;
        int CONFIRMATION_TONE_2 = 1;
        int CONFIRMATION_TONE_3 = 2;
    }

    /**
     * Siriusxm Alert tone types.
     */
    public @interface AlertToneTypes {
        int ALERT_TONE_1 = 0;
        int ALERT_TONE_2 = 1;
        int ALERT_TONE_3 = 2;
    }

    /**
     * Siriusxm ForYou Tile types.
     */
    public @interface ForYouTileTypes {
        int LIVE_CHANNEL = 0;
        int LIVE_SPORTS = 2;
    }

    /**
     * Siriusxm Alert tone types.
     */
    public @interface PlayToneTypes {
        int PLAY_TONE_1 = 0;
        int PLAY_TONE_2 = 1;
        int PLAY_TONE_3 = 2;
        int PLAY_TONE_INVALID = 9;
    }


    /**
     * Siriusxm Settings Id.
     */
    public @interface SiriusxmSettingsList {
        int ACCOUNT_ALL_ACCESS = 0;
        int NOTIFICATIONS = 1;
        int MANAGE_NOTIFICATIONS = 2;
        int BLOCK_EXPLICIT = 3;
        int TUNE_START = 4;
        int SIRIUSXM_HELP_SUPPORT = 5;
    }

    /**
     * Sirrusxm Manage Notifications Id.
     */
    public @interface SiriusxmNotificationSettings {
        int ARTIST_SONG_NOTIFICATION = 0;
        int MANAGE_ARTIST_SONG_NOTIFICATION = 1;
        int SPORTS_NOTIFICATION = 2;
        int MANAGE_SPORTS_NOTIFICATION = 3;
    }

    /**
     * Siriusxm settings type.
     */
    public @interface SiriusxmSettingsItemType {
        int SETTINGS_TYPE_NORMAL = 1;
        int SETTINGS_TYPE_BUTTON = 2;
        int SETTINGS_ACCOUNT_ACCESS = 3;
    }

    /**
     * Siriusxm popup modal type.
     */
    public @interface SiriusxmPopupModalType {
        int POPUP_TYPE_SUBSCRIBE = 1;
        int POPUP_TYPE_UPSELL = 2;
    }

    /**
     * Siriusxm mixed preset function type.
     */
    public @interface SiriusxmPresetFunctionType {
        int REFRESH_ADAPTER = 1;
        int RELOAD_PRESET_LIST = 2;
        int HIGHLIGHT_STATION = 3;
    }

    /**
     * Constants for key sense volume entertainment mute state.
     */
    public @interface KeySenseMuteStatus {
        int MUTE_OFF = 0;
        int MUTE_ON = 1;
    }
}
