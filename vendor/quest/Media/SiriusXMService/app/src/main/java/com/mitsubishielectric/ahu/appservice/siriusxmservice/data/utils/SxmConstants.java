/*
 * @file      SiriusxmConstants.java
 * @brief     Sirius xm service constants
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @breif SxmConstants this is used to save the public static fields.
 */
public class SxmConstants {

    /**
     * Field for keeping the device id.
     */
    public static final String DEVICE_ID = "";

    /**
     * Field for keeping the client device id.
     */
    public static final String CLIENT_DEVICE_ID = "";

    /**
     * Field for keeping the effective client device id.
     */
    public static final String EFFECTIVE_CLIENT_DEVICE_ID = "";

    /**
     * Constant to keep back slash.
     */
    public static final String BACK_SLASH = "/";

    /**
     * Field for keeping the device path.
     */
    public static final String DEVICE_PATH = BACK_SLASH + "dev"
            + BACK_SLASH + "ttyHS11:8089";

    /**
     * Field for keeping the api Server.
     */
    public static final String API_SERVER = "api-k2int9.mountain.siriusxm.com";

    /**
     * Constant for keeping the default name for album art.
     */
    public static final String ALBUM_ART = "AlbumArt";

    /**
     * Constant for keeping the default name for channel logo.
     */
    public static final String CHANNEL_LOGO = "ChannelLogo";

    /**
     * Constant for keeping the default name for channel logo.
     */
    public static final String BACKGROUND = "Background";

    /**
     * Constant for keeping the default name for visitor team logo.
     */
    public static final String VISITOR_LOGO = "Visitor";

    /**
     * Constant for keeping the default name for category logo.
     */
    public static final String CATEGORY = "Category";

    /**
     * Constant for keeping the default name for super category logo.
     */
    public static final String SUPER_CATEGORY = "Supercategory";

    /**
     * Constant for keeping the default name for home team logo.
     */
    public static final String HOME_LOGO = "Home";

    /**
     * Constant for keeping the default name prefix for sports team.
     */
    public static final String SPORTS_TEAM = "sports_team";

    /**
     * Constant for keeping the default message for call back when no live games is available
     */
    public static final String NO_LIVE_GAMES = "No live games";

    /**
     * Constant for keeping the default name prefix for sports league.
     */
    public static final String SPORTS_LEAGUE = "sports_league";

    /**
     * Constant for keeping the default name prefix for sports league.
     */
    public static final String SPORTS_LEAGUE_LOGO = "sports_league_logo";

    /**
     * Constant for keeping the default album art directory
     */
    public static final String SXM_IMAGES_DIRECTORY = "SiriusxmArt";

    /**
     * Constant for keeping the default album art directory
     */
    public static final String NOW_PLAYING_DIRECTORY = "NowPlayImage";

    /**
     * Constant for keeping the default channel list logo name prefix.
     */
    public static final String CHANNEL_LIST_LOGO_NAME = "channel_list_logo";

    /**
     * Constant for keeping the default album image format.
     */
    public static final String FORMAT_JPG = ".jpg";

    /**
     * Constant for keeping the package name.
     */
    public static final String DL_PACKAGE_STRING = "com.siriusxm.svcsxedl";

    /**
     * Constant for keeping the service package name.
     */
    public static final String DL_SERVICE_STRING = "com.siriusxm.svcsxedl.SxeDlService";

    /**
     * Constant for keeping the service action name start.
     */
    public static final String DL_ACTION_START_SERVICE = "com.siriusxm.svcsxedl.START";

    /**
     * Constant for keeping the service extra data.
     */
    public static final String DL_EXTRA_DATA_SERVICES = "com.siriusxm.DataServices";

    /**
     * Constant for keeping the service enabled.
     */
    public static final String DL_ENABLED_SERVICES = "bcatimage,cclogo,gd,ivsm,phonetics,sportslogo,wbmd";

    /**
     * Constant for keeping the service extra device path.
     */
    public static final String DL_EXTRA_DEVICE_PATH = "com.siriusxm.SdarsDevicePath";

    /**
     * Constant for keeping the service extra http port.
     */
    public static final String DL_EXTRA_HTTP_PORT = "com.siriusxm.HttpPort";

    /**
     * Constant for keeping the service http port.
     */
    public static final String DL_HTTP_PORT = "8089";

    /**
     * Constant for keeping the service extra server.
     */
    public static final String DL_EXTRA_SERVER = "com.siriusxm.Server";

    /**
     * Field for keeping the sxedl server.
     */
    public static final String SXE_DL_SERVER = "@svccsxe";

    /**
     * Field for keeping the APP Region.
     */
    public static final String APP_REGION = "US";

    /**
     * Field for keeping the sat Service Log Config String.
     */
    public static final String SAT_SERVICE_LOG_CONFIG_STRING = "";

    /**
     * Field for keeping the sat Service Log Config String.
     */
    public static final String SXM_DEMO_OEMID = "SXM_DEMO_OEMID";

    /**
     * Field for keeping the antenna state.
     */
    public static final int ANTENNA_STATE = 0;

    /**
     * Field for keeping the invalid value.
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Field for keeping the oem id key for shared preference.
     */
    public static final String OEM_ID_NVM_KEY = "OEM_ID";

    /**
     * Field for keeping the maximum profile count using to support + 1.
     */
    public static final int MAX_PROFILE_COUNT = 6;

    /**
     * Field for keeping the oem id prefix with index is actual oem id.
     */
    public static final String OEM_ID_PREFIX = "OEMID_";

    /**
     * Field for keeping the use antenna state pal.
     */
    public static final boolean USE_ANTENNA_STATUS_PAL = false;

    /**
     * Field for keeping the uart baud rate.
     */
    public static final int UART_BAUD_RATE = 2;

    /**
     * Constant for keeping folder name of For You tile background files directory.
     */
    public static final String CATEGORY_BG_TILE_PATH = "CategoryBgTile";

    /**
     * Constant for keeping folder name of For You tile background files directory.
     */
    public static final String RELATED_SPORTS_BG_PATH = "RelatedSportsTileBg";

    /**
     * Constant for keeping the name for you.
     */
    public static final String FOR_YOU = "ForYou";

    /**
     * Constant for keeping the name related sport background prefix.
     */
    public static final String RELATED_SPORTS = "relatedSports";

    /**
     * Constant for keeping folder name sports.
     */
    public static final String SPORTS = "sports";

    /**
     * Constant for keeping the name channel.
     */
    public static final String CHANNEL = "channel";

    /**
     * Field for keeping the S_TRANSMISSION_MODE.
     */
    public static final int S_TRANSMISSION_MODE = 1;

    /**
     * Constant for keeping the width of channel logo.
     */
    public static final int COLOR_CHANNEL_LOGO_WIDTH = 180;

    /**
     * Constant for keeping the height of channel logo.
     */
    public static final int COLOR_CHANNEL_LOGO_HEIGHT = 144;

    /**
     * Constant for keeping the width of category logo.
     */
    public static final int CATEGORY_ICON_ON_DARK_WIDTH = 75;

    /**
     * Constant for keeping the height of category logo.
     */
    public static final int CATEGORY_ICON_ON_DARK_HEIGHT = 75;

    /**
     * Constant for keeping the width of category image for tile background.
     */
    public static final int TILE_CATEGORY_BACKGROUND_WIDTH = 250;

    /**
     * Constant for keeping the height of category image for tile background.
     */
    public static final int TILE_CATEGORY_BACKGROUND_HEIGHT = 200;

    /**
     * Constant for keeping the width of album art image.
     */
    public static final int ALBUM_ART_IMAGE_WIDTH = 170;

    /**
     * Constant for keeping the height of album art image.
     */
    public static final int ALBUM_ART_IMAGE_HEIGHT = 170;

    /**
     * Constant for keeping the width of channel background.
     */
    public static final int CATEGORY_BACKGROUND_LANDSCAPE_WIDTH = 1300;

    /**
     * Constant for keeping the width of channel background.
     */
    public static final int CATEGORY_BACKGROUND_LANDSCAPE_HEIGHT = 800;

    /**
     * Constant for keeping the quality of album art to be converted.
     */
    public static final int ALBUM_ART_QUALITY = 40;

    /**
     * Field for keeping the on demand continuous play enabled or not.
     */
    public static final boolean ON_DEMAND_CONTINUOUS_PLAY = true;

    /**
     * Field for keeping the tune start enabled or not.
     */
    public static final boolean IS_TUNE_START_ENABLED = true;

    /**
     * Field for keeping the should login using device id enabled or not.
     */
    public static final boolean SHOULD_LOGIN_USING_DEVICE_ID = true;

    /**
     * Constant for keeping authority of file provider.
     */
    public static final String AUTHORITY_FILE_PROVIDER
            = "com.mitsubishielectric.ahu.appservice.siriusxmservice.fileprovider";

    /**
     * Constant for keeping package name of media application.
     */
    public static final String MEDIA_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.media";

    /**
     * Constant for keeping package name of media application widget.
     */
    public static final String MEDIA_WIDGET_PACKAGE_NAME = "com.mea.meaa.launcher";

    /**
     * Constant for keeping the Radio Service class name
     */
    public static final String SIRIUSXM_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.siriusxmservice.SiriusxmService";

    /**
     * Constant for keeping folder name of sports files directory.
     */
    public static final String SPORTS_DIRECTORY_PATH = "SportsTeamLogos";

    /**
     * Constant for keeping folder name of category files directory.
     */
    public static final String CATEGORY_LOGO_DIR_PATH = "CategoryLogos";

    /**
     * Constant for keeping folder name of category files directory.
     */
    public static final String SUPER_CATEGORY_LOGO_DIR_PATH = "SuperCategoryLogos";

    /**
     * Constant for keeping folder name of category files directory.
     */
    public static final String USER_NOTIFICATION_ICON_DIR_PATH = "UserNotificationIcons";

    /**
     * Constant for keeping folder name of category files directory.
     */
    public static final String USER_NOTIFICATION_ICON = "UserNotificationIcon";

    /**
     * Constant for keeping folder name of category files directory.
     */
    public static final String PRESET_LOGO_DIR_PATH = "PresetLogos";

    /**
     * Constant for keeping folder name of category files directory.
     */
    public static final int DEFAULT_CHANNEL = 0;

    /**
     * Constant for identifying profile avatar.
     */
    public static final String PROFILE_AVATAR = "_avatar";

    /**
     * Constant for showing default name for profile.
     */
    public static final String DEFAULT_PROFILE_NAME = "User-";

    /**
     * Constant to store Channel prefix - Ch for IPC.
     */
    public static final String IPC_CHANNEL_PREFIX = "Ch ";

    /**
     * Contant to store Hyphen string for IPC.
     */
    public static final String IPC_HYPHEN_STRING_SPACE = " - ";

    /**
     * Contant to store Empty string for IPC.
     */
    public static final String EMPTY_STRING = "";

    /**
     * Contant to store blank string for IPC.
     */
    public static final String BLANK_SPACE = " ";

    /**
     * Contant to storing default channel number.
     */
    public static final int DEFAULT_CHANNEL_NUMBER = 1;

    /**
     * Constant for keeping the width of sports team logo.
     */
    public static final int SPORTS_TEAM_LOGO_WIDTH = 180;

    /**
     * Constant for keeping the height of sports team logo.
     */
    public static final int SPORTS_TEAM_LOGO_HEIGHT = 144;

    /**
     * Constant for keeping the width of league logo.
     */
    public static final int LEAGUE_LOGO_WIDTH = 150;

    /**
     * Constant for keeping the height of album league logo.
     */
    public static final int LEAGUE_LOGO_HEIGHT = 150;

    /**
     * Constant for keeping the is preset default key for personal account.
     */
    public static final String IS_DEFAULT_PRESET = "isPresetDefault";

    /**
     * Constant for store the last tuned channel number.
     */
    public static final String LAST_TUNED_CHANNEL_NUMBER = "lastTunedChannelNumber";

    /**
     * Member variable to store shared preference key.
     */
    public static final String SXM_HISTORIC_COUNTER_KEY = "sxmHistoricPlayTime";

    /**
     * Member variable to store shared preference key.
     */
    public static final String STOP_TIMER_KEY = "sxmHistoricTimer";

    /**
     * Constant for keeping default value for shared preferences.
     */
    public static final int DEFAULT_VALUE = 0;

    /**
     * Constant for keeping the default value for timer.
     */
    public static final long DEFAULT_TIMER_VALUE = 0L;

    /**
     * Constant for keeping value of three.
     */
    public static final int VALUE_THREE = 3;

    /**
     * Constant for keeping value of ten.
     */
    public static final int VALUE_TEN = 10;

    /**
     * Constant for keeping compare event is same.
     */
    public static final int EQUAL = 0;

    /**
     * Constant for keeping sport super category name.
     */
    public static final String SPORTS_CATEGORY = "Sports";

    /**
     * Constant for integer 0 value.
     */
    public static final int ZERO = 0;

    /**
     * Constant for integer 1 value.
     */
    public static final int ONE = 1;

    /**
     * Constant for integer 2 value.
     */
    public static final int TWO = 2;
    /**
     * Constant for integer 4 value.
     */
    public static final int FOUR = 4;

    /**
     * Field which is the key of ForYou type for async result data.
     */
    public static final String FOR_YOU_TYPE_KEY = "for_you_type";

    /**
     * Field which is the key of the index value for async result data.
     */
    public static final String LIST_INDEX_KEY = "for_you_index";

    /**
     * Field defined to identify the for background.
     */
    public static final short FOR_YOU_BG = 3;

    /**
     * Field defined for home sports team.
     */
    public static final short FOR_YOU_SPORTS_HOME = 4;

    /**
     * Field defined for away sports team.
     */
    public static final short FOR_YOU_SPORTS_AWAY = 5;

    /**
     * Field defined for home sports team icon.
     */
    public static final short FOR_YOU_SPORTS_HOME_ICON = 6;

    /**
     * Field defined for away sports team icon.
     */
    public static final short FOR_YOU_SPORTS_AWAY_ICON = 7;

    /**
     * Constant for value three.
     */
    public static final int THREE = 3;

    /**
     * Constant for user notification null message.
     */
    public static final String USER_NOTIFICATION_IS_NULL = "userNotification is null";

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
     * Constant value for 50 byte pellet array size.
     */
    public static final int PELLET_LIST_SIZE = 50;

    /**
     * All DefaultPreset type constants will be added here.
     */
    @IntDef({DefaultPreset.INVALID, DefaultPreset.FALSE, DefaultPreset.TRUE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DefaultPreset {
        int INVALID = -1;
        int FALSE = 0;
        int TRUE = 1;
    }

    /**
     * Preset content type constants will be added here.
     */
    @IntDef({PresetContentType.CHANNEL, PresetContentType.SPORTS_TEAM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PresetContentType {
        int CHANNEL = 1;
        int SPORTS_TEAM = 2;
    }

    /**
     * Sports pxp category types.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface SportsPxpCategoryType {
        String NHL_PXP = "NHL Play-by-Play";
        String NFL_PXP = "NFL Play-by-Play";
        String NBA_PXP = "NBA Play-by-Play";
        String MLB_PXP = "MLB Play-by-Play";
        String OTHER_PXP = "Other Play-by-Play";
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

    //SonarQube BugFix

    /**
     * Constant for keeping name.
     */
    public static final String NAME = " name : ";

    /**
     * Constant for keeping mProfileManager is null. not expected..
     */
    public static final String M_PROFILE_MANAGER_IS_NULL_NOT_EXPECTED = "mProfileManager is null. not expected.";

    /**
     * Constant for keeping gupid.
     */
    public static final String GUP_ID = "gupId: ";

    /**
     * Constant for keeping artists are null.
     */
    public static final String ARTISTS_ARE_NULL = "artists are null";

    /**
     * Constant for keeping getArtistAndSongAlerts failed.
     */
    public static final String GET_ARTIST_AND_SONG_ALERTS_FAILED = "getArtistAndSongAlerts failed";

    /**
     * Constant path for golden package.
     */
    public static final String GOLDEN_PAKCAGE_PATH
            = BACK_SLASH + "data" + BACK_SLASH + "data" + BACK_SLASH
            + "com.mitsubishielectric.ahu.appservice.siriusxmservice" + BACK_SLASH + "files" + BACK_SLASH
            + "data" + BACK_SLASH + "public" + BACK_SLASH + "gp";

    /**
     * Constant golden package source path.
     */
    public static final String GOLDEN_PAKAGE_SOURCE = "/vendor/priv-app/MeaaSiriusXMService/golden_package/public/";

    /**
     * Constant golden package destination path.
     */
    public static final String GOLDEN_PACKAGE_DESTINATION
            = "/data/data/com.mitsubishielectric.ahu.appservice.siriusxmservice/files/data/";

    /**
     * Channel list change event delay to prevent multiple channel list change notification to HMI
     */
    public static final int CHANNEL_LIST_CHANGE_DELAY_MILLIS = 300;

    /**
     * English language locale.
     */
    public static final String EN = "en";

    /**
     * French language locale.
     */
    public static final String FR = "fr";

    /**
     *Constant to store svc path.
     */
    public static final String SET_PROP_SVC_RESTART = "setprop vendor.svc_csxe.daemon_restart restart";

    /**
     * All Status type constants will be added here.
     */
    @IntDef({Status.FALSE, Status.TRUE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Status {
        int FALSE = 0;
        int TRUE = 1;
    }

    /**
     * Event Id constants for channel change event.
     */
    @IntDef({ChannelChange.NONE, ChannelChange.LIST, ChannelChange.TABLE, ChannelChange.BANNER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ChannelChange {
        int NONE = 0;
        int LIST = 1;
        int TABLE = 2;
        int BANNER = 3;
    }

    /**
     * Constant for keeping execute wake up delay on DLConnection lost error.
     */
    public static final int DLCONNECTION_LOST_EXECUTE_WAKEUP_DELAY = 2000;

    /**
     * Constant for keeping execute restart delay on DLConnection lost error.
     */
    public static final int DLCONNECTION_LOST_EXECUTE_RESTART_DELAY = 5000;

    /**
     * Constant for keeping  count down timer delay on DLConnection lost error.
     */
    public static final int DLCONNECTION_LOST_EXECUTE_COUNT_DOWN_DELAY = 1000;

    /**
     * Constant to keep tune delay for timer.
     */
    public static final int TUNE_TIMER_DELAY = 5000;

    /**
     * Constant to keep tune timer interval.
     */
    public static final int TUNE_TIMER_INTERVAL = 500;

    /**
     * Member variable to store shutdown failed count shared preference key.
     */
    public static final String SXM_SHUTDOWN_FAILED_COUNT_KEY = "sxmShutdownFailedKey";

    /**
     * Constant to denote onAppStop Max count.
     */
    public static final int ONAPPSTOP_MAX_VALUE = 6;

    /**
     * Constant to keep signal availability timer to print every 10 seconds.
     */
    public static final int SIGNAL_TIMER_TEN_SEC = 10000;

}


