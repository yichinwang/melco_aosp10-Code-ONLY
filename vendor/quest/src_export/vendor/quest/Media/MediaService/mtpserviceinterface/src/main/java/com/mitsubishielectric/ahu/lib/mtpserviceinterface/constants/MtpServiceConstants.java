/**
 * @file        MtpServiceConstants.java
 * @brief       This class is for saving constants of MtpService implementations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants;

import androidx.annotation.IntDef;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;


/**
 * @brief This class is for saving constants of MtpService implementations.
 */
public class MtpServiceConstants {


    /**
     * Constant for artist browse item
     */
    public static final int BROWSE_ITEM_TYPE_ARTIST = 1;

    /**
     * Constant for album browse item
     */
    public static final int BROWSE_ITEM_TYPE_ALBUM = 2;

    /**
     * Constant for genre browse item
     */
    public static final int BROWSE_ITEM_TYPE_GENRE = 4;

    /**
     * Constant for playlist browse item
     */
    public static final int BROWSE_ITEM_TYPE_PLAYLIST = 5;

    /**
     * Constant for songs browse item
     */
    public static final int BROWSE_ITEM_TYPE_SONG = 6;

    /**
     * Constant for folder browse item
     */
    public static final int BROWSE_ITEM_TYPE_FOLDER = 9;

    /**
     * Constant for default browse item
     */
    public static final int BROWSE_ITEM_TYPE_DEFAULT = -1;

    /**
     * Constant for delay for songs subscription.
     */
    public static final int DELAY_SUBSCRIPTION_FOR_SONGS = 500;

    /**
     * Constant for delay for songs subscription.
     */
    public static final int DELAY_GET_CMS_BINDER_RETRY = 1000;

    /**
     * Constant for Mtp service package name
     */
    public static final String MTP_BROWSER_SERVICE_PKG_NAME = "com.allgo.mediabrowserservice";

    /**
     * Constant for Mtp service class name
     */
    public static final String MTP_BROWSER_SERVICE_CLASS_NAME =
            "com.allgo.mediabrowserservice.MediaService";

    /**
     * Constant for MTP index value.
     */
    public static final int MTP_INDEX_DEFAULT_VALUE = 0;

    /**
     * Constant for MTP index value.
     */
    public static final int MTP_DEFAULT_LIST_SIZE = 100;

    /**
     * Constant for MTP subscription start index.
     */
    public static final int BROWSE_SUBSCRIPTION_PAGE = 0;

    /**
     * Constant for MTP subscription end index.
     */
    public static final int BROWSE_SUBSCRIPTION_PAGE_SIZE = 1000;

    /**
     * Constant for MTP keyboard search initializing delay.
     */
    public static final int SMART_SEARCH_KEYBOARD_INITIALIZING_DELAY = 750;

    /**
     * Constant for Mtp device connection status action.
     */
    public static final int MTP_DEVICE_CONNECTION_STATUS_ACTION = 1;

    /**
     * Constant for Mtp device scan status action.
     */
    public static final int MTP_DEVICE_SCAN_STATUS_ACTION = 0;

    /**
     * Constant for Mtp device connection status device type.
     */
    public static final int MTP_DEVICE_TYPE = 1;

    /**
     * Constant for converting byte array to string.
     */
    public static final int HEX_VALUE_FOR_FF = 0xff;

    /**
     * Constant for Mtp device connection notification type.
     */
    public static final int MTP_DEVICE_NOTIFICATION_TYPE_CONNECTION = 0;

    /**
     * Constant for Mtp device disconnection notification type.
     */
    public static final int MTP_DEVICE_NOTIFICATION_TYPE_DISCONNECTION = 1;

    /**
     * Constant for Mtp device scan started notification type.
     */
    public static final int MTP_DEVICE_NOTIFICATION_TYPE_SCAN_STARTED = 2;

    /**
     * Constant for Mtp device scan completed notification type.
     */
    public static final int MTP_DEVICE_NOTIFICATION_TYPE_SCAN_COMPLETED = 3;

    /**
     * Constant for Mtp device scan completed notification type.
     */
    public static final int MTP_BROWSE_SEARCH_SORT_MODE = 0;

    /**
     * Constant for NUMBER_REGX_PATTERN.
     */
    public static final String NUMBER_REGX_PATTERN = "[+-]?[0-9]+";
    /**
     * Constant for Parent id of root.
     */
    public static final String PARENT_ID_ROOT = "__ROOT__";

    /**
     * Constant for Parent id of songs.
     */
    public static final String PARENT_ID_SONGS = "__SONGS__";

    /**
     * Constant for parent of device id.
     */
    public static final String  PARENT_ID_DEVICE_ID = "__DEVICE_ID__";

    /**
     * Constant for parent id of artists.
     */
    public static final String PARENT_ID_ARTISTS = "__ARTIST__";

    /**
     * Constant for parent id of albums.
     */
    public static final String PARENT_ID_ALBUMS = "__ALBUMS__";

    /**
     * Constant for parent id of Genres
     */
    public static final String PARENT_ID_GENRES = "__GENRES__";

    /**
     * Constant for parent id of playlists
     */
    public static final String PARENT_ID_PLAYLISTS = "__PLAYLIST__";

    /**
     * Constant for parent id of folders.
     */
    public static final String PARENT_ID_FOLDERS = "__FOLDER__";

    /**
     * Constant for parent id of folders.
     */
    public static final String PARENT_ID_ARTIST_ALBUM = "ART_ALB";

    /**
     * Constant for parent id of folders.
     */
    public static final String ID_ARTIST_ALBUM_TRACK = "ART_ALB_T";

    /**
     * Constant for parent id for next level of play list.
     */
    public static final String PLAYLIST_SECOND_LEVEL_ID = "PL";

    /**
     * Constant for parent id of folders.
     */
    public static final String ID_SUB_STRING_FOLDER = "FL";

    /**
     * Constant for parent id of all songs in folders.
     */
    public static final String ID_SUB_STRING_FOLDER_ALL_SONG = "SF";

    /**
     * Constant for parent id of artists.
     */
    public static final String SEARCH_QUERY_ARTISTS = "artist";

    /**
     * Constant for parent id of albums.
     */
    public static final String SEARCH_QUERY_ALBUMS = "album";

    /**
     * Constant for parent id of Genres
     */
    public static final String SEARCH_QUERY_GENRES = "genre";

    /**
     * Constant for parent id of playlists
     */
    public static final String SEARCH_QUERY_PLAYLISTS = "playlist";

    /**
     * Constant for Parent id of songs.
     */
    public static final String SEARCH_QUERY_SONGS = "song";
    /**
     * Constant for Parent id of songs.
     */
    public static final String UNKNOWN_CATEGORY_NAME_FROM_STACK = "<unknown>";

    /**
     * Constant for Parent id of songs.
     */
    public static final String UNKNOWN_CATEGORY_NAME_TO_HMI = "Unknown";

    /**
     * Constant for Parent id of songs.
     */
    public static final String DEFAULT_MEDIA_ITEM_ID = "-1";

    /**
     * Member variable to hold mtp Package name
     */
    public static final String TAG_MTP_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.mtpservice";

    /**
     * Member variable to hold mtp class name
     */
    public static final String TAG_MTP_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.mtpservice.MtpService";

    /**
     * Member variable to hold key of MTP subscription bundle start index
     */
    public static final String SUBSCRIPTION_BUNDLE_KEY_PAGE =
            "android.media.browse.extra.PAGE";

    /**
     * Member variable to hold key of MTP subscription bundle end index
     */
    public static final String SUBSCRIPTION_BUNDLE_KEY_PAGE_SIZE =
            "android.media.browse.extra.PAGE_SIZE";

    /**
     * Member variable to hold key of MTP subscription bundle sort mode
     */
    public static final String SUBSCRIPTION_BUNDLE_KEY_SORT_MODE = "browse_sort_mode";

    /**
     * Member variable to hold key of MTP subscription bundle sort mode
     */
    public static final String SEARCH_CATEGORY_STRING_SEPERATOR = "?";

    /**
     * Constant to hold key of MTP shuffle mode notification type
     */
    public static final int REPEAT_MODE_NOTIFICATION_TYPE = 7;

    /**
     * Constant to hold key of MTP repeat mode notification type
     */
    public static final int SHUFFLE_MODE_NOTIFICATION_TYPE = 6;

    /**
     * Constant string to hold key for action
     */
    public static final String KEY_ACTION = "action";

    /**
     * Constant string to hold key for device type
     */
    public static final String KEY_DEVICE_TYPE = "device_type";

    /**
     * Constant string to hold key for action
     */
    public static final String KEY_NOTIFICATION_TYPE = "notification_type";

    /**
     * Constant string to hold key for device type
     */
    public static final String KEY_DEVICE_NAME = "device_name";

    /**
     * Constant string to hold key for action
     */
    public static final String KEY_NOTIFICATION_DATA = "notification_data";

    /**
     * Constant string to hold key for device type
     */
    public static final String KEY_DEVICE_PORT_NUM = "device_port_num";

    /**
     * Constant string to hold value for zero playable files
     */
    public static final String FILE_NOT_FOUND_NOTIFICATION = "ZERO ENTRIES";

    /**
     * Constant string to hold prefix of track id
     */
    public static final String PREFIX_TRACK_ID = "T";

    /**
     * Constant string to hold invalid track id
     */
    public static final String INVALID_TRACK_ID = "INVALID";

    /**
     * Constant string to hold default integer value in a bundle
     */
    public static final int KEY_PLAYABLE_ITEMS_FOUND = 12;

    /**
     * Constant for default index.
     */
    public static final int DEFAULT_INDEX = -1;

    /**
     * Constant for index value zero
     */
    public static final int INDEX_VALUE_ZERO = 0;

    /**
     * Constant for value zero
     */
    public static final int CONST_ZERO = 0;

    /**
     * Constant for index value one
     */
    public static final int INDEX_VALUE_ONE = 1;

    /**
     * Constant for index value one
     */
    public static final int INDEX_VALUE_TWO = 2;

    /**
     * Constant string to hold default integer value in a bundle
     */
    public static final int BUNDLE_DEFAULT_VALUE = -1;

    /**
     * Constant string to hold key to get default vale
     */
    public static final String KEY_LIST_SIZE = "list_size";

    /**
     * Constant string to hold key to get default vale
     */
    public static final String KEY_ABC_INDEX_TABLE = "com.allgo.mediaservice.index_table";

    /**
     * Constant string to hold custom action for abc index table
     */
    public static final String CUSTOM_ACTION_ABC_INDEX_TABLE = "com.allgo.mediaservice.index_table";

    /**
     * Constant for delay for songs subscription.
     */
    public static final int DELAY_FOR_GETTING_ABC_INDEX_TABLE = 500;

    /**
     * Constant for delay for Smart Search.
     */
    public static final int DELAY_FOR_SMART_SEARCH = 300;

    /**
     * Constant string to hold custom action for abc index table
     */
    public static final String CUSTOM_ACTION_BROWSE_LIST_SIZE = "com.allgo.mediaservice.queue_size";

    /**
     * Constant for delay for songs subscription.
     */
    public static final int DELAY_FOR_GETTING_BROWSE_LIST_SIZE = 500;

    /**
     * Regular expression for extracting MTP track number
     */
    public static final String MTP_TRACK_IDENTIFIER_REGEX = "[^0-9]";

    /**
     * String constant which represents last browse mode
     */
    public static final String SEARCH_CATEGORY_LAST_MODE = "#";

    /**
     * String constant which represents smart search
     */
    public static final String SMART_SEARCH_IDENTIFIER = "@";

    /**
     * Constant to hold key of MTP file error notification type
     */
    public static final int FILE_ERROR_NOTIFICATION_TYPE = 4;

    /**
     * Constant to hold key of MTP file error notification type
     */
    public static final int PLAYBACK_ERROR = 26;

    /**
     * Constant string to hold key to get default vale
     */
    public static final String KEY_SMART_SEARCH = "smart_search";

    /**
     * Constant to hold intelligent search reference buffer size
     */
    public static final int INTELLIGENT_SEARCH_REF_BUF_SIZE = 1104;

    /**
     * Constant string to store intelligent search null character
     */
    public static final char NULL_CHARACTER = '0';

    /**
     * Static Variable that keeps the default expected value from MTP stack for subscription.
     */
    public static final int DEFUALT_LEN_FOR_SUBSCRPTN = 1000;

    /**
     * Static Variable that keeps the default expected value from MTP stack for subscription.
     */
    public static final int DEFUALT_ENTRY_FOR_SUBSCRIPTN = -2;

    /**
     * Static Variable that keeps the default expected value from MTP stack for subscription.
     */
    public static final int DEFUALT_ENTRY_FIRST_SUBSCRIPTION = -1;

    /**
     * Static Variable that keeps the default expected value from MTP stack for subscription.
     */
    public static final int SUBSCRIPTION_COMPLETED = 0;

    /**
     * Constant for file reading error timer delay
     */
    public static final int FILE_READING_ERROR_TIMER_DELAY = 5000;

    /**
     * Constant integer to hold key value for resume playback failed
     */
    public static final int KEY_RESUME_PLAYBACK_FAILED = 14;

    /**
     * Constant integer to hold key value for resume playback failed
     */
    public static final int KEY_RESOURCE_NOT_AVAILABLE = 18;

    /**
     * Constant integer to hold key value for scan failed notification
     */
    public static final int KEY_SCAN_FAILED = 8;

    /**
     * Constant string to hold device id pre identifier
     */
    public static final String DEVICE_ID_IDENTIFIER = "__DEVICE_ID__";

    /**
     * Constant string to hold bundle key for device id
     */
    public static final String KEY_DEVICE_ID = "deviceID";

    /**
     * Constant string to hold custom action for resume playback
     */
    public static final String CUSTOM_ACTION_RESUME_PLAY_BACK = "com.allgo.mediaservice.play_device";

    /**
     * Static variable that keeps ID for Handler WHAT for handling request to Media TransferControl.
     */
    public static final int CUSTOM_ACTION_BROWSE_LIST_SIZE_WHT = 100;

    /**
     * Static variable that keeps ID for Handler WHAT for handling request to Smart Search.
     */
    public static final int SMART_SEARCH_WHT = 101;

    /**
     * Static variable that keeps ID for Handler WHAT for handling request to character Search.
     */
    public static final int CHAR_SEARCH_WHT = 102;

    /**
     * Static variable that keeps ID for Handler WHAT for handling request to Subscribe for Songs .
     */
    public static final int SUBSCRIPTION_FOR_SONGS_WHT = 103;

    /**
     * Static variable that keeps ID for Handler Message WHAT for subscribe for an ID.
     */
    public static final int  SUBSCRIBE_FOR_ID_WHT = 104;

    /**
     * Static variable that keeps ID for Handler Message WHAT for subscribe for an ID.
     */
    public static final int SEND_CUSTOM_ACTION_FOR_GETTING_CURRENT_PLAY_LIST = 105;

    /**
     * Constant for delay for songs subscription.
     */
    public static final int DELAY_FOR_SENDING_CUSTOM_ACTION_FOR_PLAY_LIST = 200;


    /**
     * Constant string to hold key to get default vale
     */
    public static final String CUSTOM_ACTION_FOR_PLAY_LIST = "com.allgo.mediaservice.shuffle_list";

    /**
     * Static variable that keeps KEY of Character Search, which will be handled inside the
     * Handler that performs character search.
     */
    public static final String CHAR_SEARCH_KEY = "CHAR_SEAR_KEY";

    /**
     * Static variable that keeps KEY for subscription of particular paren ID.
     */
    public static final String SUBSCRIBE_PARENT_ID_KEY = "SUBSCRIBE_PARENT_ID_KEY";

    /**
     * Static variable that keeps KEY for subscription of particular paren ID.
     */
    public static final String SUBSCRIBE_WITH_INDEX = "SUBSCRIBE_WITH_INDEX";

    /**
     * Static variable that keeps the value of invalid category size.
     */
    public static final int INVALID_CATEGORY_SIZE = -1;

    /**
     * Static variable that keeps the value of zero for category size .
     */
    public static final int CATEGORY_SIZE_ZERO = 0;

    /**
     * Static variable that keeps the default value of expected number od responses.
     */
    public static final int DEFAULT_EXPECTED_RESP_SIZE = 1;

    /**
     * Static variable that keeps the value of invalid category size.
     */
    public static final int DEFAULT_COLLECION_SET_SIZE = 0;

    /**
     * Static variable that denotes all response received for subscription.
     */
    public static final int ALL_RESPONSE_RECEIVED = 0;

    /**
     * Static variable that keeps Bundle KEY for playing context.
     */
    public static final String KEY_PLAYING_CONTEXT = "playing_context";

    /**
     * Static variable that keeps context type now playing.
     */
    public static final String CONTEXT_NOW_PLAYING = "NowPlayingList";

    /**
     * Static variable that keeps context type metadata category.
     */
    public static final String CONTEXT_METADATA_CATEGORY = "metaData_Category";

    /**
     * Constant string to store intelligent search reference buffer
     */
    private static final String[] INTELLIGENT_SEARCH_REF_BUF = {"0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", " ", "!", "\"", "#", "$", "%", "&", "'", "(", ")", "*", "+", ",",
        "-", ".", "/", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", ":", ";", "<",
        "=", ">", "'?'", "@", "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L",
        "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z", "[", "\\",
        "]", "^", "_", "`", "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l",
        "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z", "{", "|",
        "}", "~", " ", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "Â¡", "Â¢", "Â£", "Â¤", "Â¥", "Â¦", "Â§", "Â¨", "Â©", "Âª", "Â«",
        "Â¬", "0", "Â®", "Â¯", "Â°", "Â±", "Â²", "Â³", "Â´", "Âµ", "Â¶", "Â·", "Â¸", "Â¹", "Âº",
        "Â»", "Â¼", "Â½", "Â¾", "Â¿", "Ã€", "Ã", "Ã‚", "Ãƒ", "Ã„", "Ã…", "Ã†", "Ã‡", "Ãˆ",
        "Ã‰", "ÃŠ", "Ã‹", "ÃŒ", "Ã", "ÃŽ", "Ã", "Ã", "Ã‘", "Ã’", "Ã“", "Ã”", "Ã•", "Ã–", "0",
        "Ã˜", "Ã™", "Ãš", "Ã›", "Ãœ", "Ã", "Ãž", "ÃŸ", "Ã ", "Ã¡", "Ã¢", "Ã£", "Ã¤", "Ã¥",
        "Ã¦", "Ã§", "Ã¨", "Ã©", "Ãª", "Ã«", "Ã¬", "Ã­", "Ã®", "Ã¯", "Ã°", "Ã±", "Ã²", "Ã³",
        "Ã´", "Ãµ", "Ã¶", "0", "Ã¸", "Ã¹", "Ãº", "Ã»", "Ã¼", "Ã½", "Ã¾", "Ã¿", "Ä€", "Ä", "Ä‚",
        "Äƒ", "Ä„", "Ä…", "Ä†", "Ä‡", "Äˆ", "Ä‰", "ÄŠ", "Ä‹", "ÄŒ", "Ä", "ÄŽ", "Ä", "Ä",
        "Ä‘", "Ä’", "Ä“", "Ä”", "Ä•", "Ä–", "Ä—", "Ä˜", "Ä™", "Äš", "Ä›", "Äœ", "Ä", "Äž",
        "ÄŸ", "Ä ", "Ä¡", "Ä¢", "Ä£", "Ä¤", "Ä¥", "Ä¦", "Ä§", "Ä¨", "Ä©", "Äª", "Ä«", "Ä¬",
        "Ä­", "Ä®", "Ä¯", "Ä°", "Ä±", "Ä²", "Ä³", "Ä´", "Äµ", "Ä¶", "Ä·", "Ä¸", "Ä¹", "Äº",
        "Ä»", "Ä¼", "Ä½", "Ä¾", "Ä¿", "Å€", "Å", "Å‚", "Åƒ", "Å„", "Å…", "Å†", "Å‡", "Åˆ",
        "Å‰", "ÅŠ", "Å‹", "ÅŒ", "Å", "ÅŽ", "Å", "Å", "Å‘", "Å’", "Å“", "Å”", "Å•", "Å–",
        "Å—", "Å˜", "Å™", "Åš", "Å›", "Åœ", "Å", "Åž", "ÅŸ", "Å ", "Å¡", "Å¢", "Å£", "Å¤",
        "Å¥", "Å¦", "Å§", "Å¨", "Å©", "Åª", "Å«", "Å¬", "Å­", "Å®", "Å¯", "Å°", "Å±", "Å²",
        "Å³", "Å´", "Åµ", "Å¶", "Å·", "Å¸", "Å¹", "Åº", "Å»", "Å¼", "Å½", "Å¾", "f", "Æ€", "Æ",
        "Æ‚", "Æƒ", "Æ„", "Æ…", "Æ†", "Æ‡", "Æˆ", "Æ‰", "ÆŠ", "Æ‹", "ÆŒ", "Æ", "ÆŽ", "Æ",
        "Æ", "Æ‘", "Æ’", "Æ“", "Æ”", "Æ•", "Æ–", "Æ—", "Æ˜", "Æ™", "Æš", "Æ›", "Æœ",
        "Æ", "Æž", "ÆŸ", "Æ ", "Æ¡", "Æ¢", "Æ£", "Æ¤", "Æ¥", "Æ¦", "Æ§", "Æ¨", "Æ©", "Æª",
        "Æ«", "Æ¬", "Æ­", "Æ®", "Æ¯", "Æ°", "Æ±", "Æ²", "Æ³", "Æ´", "Æµ", "Æ¶", "Æ·", "Æ¸",
        "Æ¹", "Æº", "Æ»", "Æ¼", "Æ½", "Æ¾", "Æ¿", "Ç€", "Ç", "Ç‚", "Ç„", "-", "Ç…", "Ç†", "Ç‡",
        "Çˆ", "Ç‰", "ÇŠ", "Ç‹", "ÇŒ", "Ç", "ÇŽ", "Ç", "Ç", "Ç‘", "Ç’", "Ç“", "Ç”", "Ç•",
        "Ç–", "Ç—", "Ç˜", "Ç™", "Çš", "Ç›", "Çœ", "Ç", "Çž", "ÇŸ", "Ç ", "Ç¡", "Ç¢", "Ç£",
        "Ç¤", "Ç¥", "Ç¦", "Ç§", "Ç¨", "Ç©", "Çª", "Ç«", "Ç¬", "Ç­", "Ç®", "Ç¯", "Ç°", "Ç±",
        "Ç²", "Ç³", "Ç´", "Çµ", "Ç¶", "Ç·", "Ç¸", "Ç¹", "Çº", "Ç»", "Ç¼", "Ç½", "Ç¾", "Ç¿",
        "È€", "È", "È‚", "Èƒ", "È„", "È…", "È†", "È‡", "Èˆ", "È‰", "ÈŠ", "È‹", "ÈŒ", "È",
        "ÈŽ", "È", "È", "È‘", "È’", "È“", "È”", "È•", "È–", "È—", "È˜", "È™", "Èš", "È›",
        "Èœ", "È", "Èž", "ÈŸ", "È ", "È¡", "È¢", "È£", "È¤", "È¥", "È¦", "È§", "È¨", "È©",
        "Èª", "È«", "È¬", "È­", "È®", "È¯", "È°", "È±", "È²", "È³", "È´", "Èµ", "È¶", "È·",
        "È¸", "È¹", "Èº", "È»", "È¼", "È½", "È¾", "È¿", "É€", "É", "É‚", "Éƒ", "É„", "É…",
        "É†", "É‡", "Éˆ", "É‰", "ÉŠ", "É‹", "ÉŒ", "É", "ÉŽ", "É",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "É™", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0", "0",
        "Ð", "Ð‘", "Ð’", "Ð“", "Ð”", "Ð•", "Ð–", "Ð—", "Ð˜", "Ð™", "Ðš", "Ð›", "Ðœ", "Ð",
        "Ðž", "ÐŸ", "Ð ", "Ð¡", "Ð¢", "Ð£", "Ð¤", "Ð¥", "Ð¦", "Ð§", "Ð¨", "Ð©", "Ðª", "Ð«",
        "Ð¬", "Ð­", "Ð®", "Ð¯", "Ð°", "Ð±", "Ð²", "Ð³", "Ð´", "Ðµ", "Ð¶", "Ð·", "Ð¸", "Ð¹",
        "Ðº", "Ð»", "Ð¼", "Ð½", "Ð¾", "Ð¿", "Ñ€", "Ñ", "Ñ‚", "Ñƒ", "Ñ„", "Ñ…", "Ñ†", "Ñ‡",
        "Ñˆ", "Ñ‰", "ÑŠ", "Ñ‹", "ÑŒ", "Ñ", "ÑŽ", "Ñ"};


    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    public MtpServiceConstants() {
        //Default constructor for this class.
    }

    /**
     * @brief All Mtp notification constants will be added here
     */
    @IntDef({MtpAidlTags.NOTIFY_TRACK_CHANGE, MtpAidlTags.NOTIFY_PROGRESS_UPDATE,
            MtpAidlTags.NOTIFY_PLAY_STATUS, MtpAidlTags.NOTIFY_CONNECTION_STATUS,
            MtpAidlTags.NOTIFY_ERROR_STATUS, MtpAidlTags.NOTIFY_DB_ERROR,
            MtpAidlTags.NOTIFY_REPEAT_STATUS, MtpAidlTags.NOTIFY_SHUFFLE_STATUS,
            MtpAidlTags.NOTIFY_INDEXING_STATUS, MtpAidlTags.NOTIFY_CATEGORY_LIST_ITEMS,
            MtpAidlTags.NOTIFY_FOLDER_LIST_ITEMS, MtpAidlTags.NOTIFY_RACE_CONNECTION_STATUS,
            MtpAidlTags.NOTIFY_BROWSE_LIST_SIZE, MtpAidlTags.NOTIFY_CURRENT_PLAY_LIST
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface MtpAidlTags {
        int NOTIFY_TRACK_CHANGE = 1;
        int NOTIFY_PROGRESS_UPDATE = 2;
        int NOTIFY_PLAY_STATUS = 3;
        int NOTIFY_CONNECTION_STATUS = 4;
        int NOTIFY_ERROR_STATUS = 5;
        int NOTIFY_DB_ERROR = 6;
        int NOTIFY_REPEAT_STATUS = 7;
        int NOTIFY_SHUFFLE_STATUS = 8;
        int NOTIFY_INDEXING_STATUS = 9;
        int NOTIFY_CATEGORY_LIST_ITEMS = 10;
        int NOTIFY_FOLDER_LIST_ITEMS = 11;
        int NOTIFY_RACE_CONNECTION_STATUS = 12;
        int NOTIFY_BROWSE_LIST_SIZE = 13;
        int NOTIFY_CURRENT_PLAY_LIST = 14;
        int NOTIFY_CHARACTER_CANDIDATES = 15;
        int AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED = 16;
    }

    /**
     * All Folder kind constants will be added here
     */
    @IntDef({Constants.FolderKind.FOLDERKIND_FOLDER, Constants.FolderKind.FOLDERKIND_FILE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface FolderKind {
        int FOLDERKIND_FOLDER = 0;
        int FOLDERKIND_FILE = 1;
    }

    /**
     * @brief Method to get intelligent search buffer.
     * @return String array of intelligent search buffer.
     */
    public static String[] getSearchBuffer() {
        return Arrays.copyOf(INTELLIGENT_SEARCH_REF_BUF, INTELLIGENT_SEARCH_REF_BUF.length);
    }
}
