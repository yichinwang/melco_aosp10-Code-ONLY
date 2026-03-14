/**
 * @file        MediaConstants.java
 * @brief       This file contains the constants used for media hmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;

import java.lang.annotation.RetentionPolicy;

/**
 * @brief  This class defines the constants used in UI.
 */
public final class MediaConstants {

    /**
     * Media Service package name.
     */
    public static final String TAG_MEDIA_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.mediaservice";
    /**
     * Media Service class name.
     */
    public static final String TAG_MEDIA_SERVICE_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.mediaservice.MediaService";

    /**
     * Media Hmi broadcast init receiver action id.
     */
    public static final String MEDIA_HMI_INIT_BROADCAST_ACTION
            = "com.mitsubishielectric.ahu.app.media";

    /**
     * Media Hmi broadcast init receiver action id.
     */
    public static final String MEDIA_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.media";

    /**
     * Media Widget broadcast action name.
     */
    public static final String ACTION_LAUNCHER
            = "com.mitsubishielectric.ahu.launcher.ACTION_LAUNCHER_BROADCAST";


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
     * Media HMI trace log tag.
     */
    public static final String TAG = "MediaHmi";

    /**
     * Media HMI trace radio log tag.
     */
    public static final String RADIO_TAG = "RadioHmi";

    /**
     * Media HMI trace driver distraction log tag
     */
    public static final String DD_TAG = "DDHmi";
    /**
     * Constant string to store name not found exception.
     */
    public static final String NAME_NOT_FOUND_EXCEPTION = "Name not found exception";

    /**
     * Constant string to no such filed found exception.
     */
    public static final String NO_SUCH_FIELD_ERROR = "No such field exception";

    /**
     * Constant for keeping dl text status.
     */
    public static final String DB_DL_TXT_STATUS = "dltextstatus";

    /**
     * Empty string Id.
     */
    public static final String EMPTY_STRING = "";

    /**
     * Constant number string
     */
    public static final String DEFAULT_NUMBER_STRING = "123";

    /**
     * Hyphen string Id.
     */
    public static final String HYPHEN_STRING_SPACE = "- ";

    /**
     * Hyphen string Id.
     */
    public static final String SPACE_HYPHEN_STRING = " - ";


    /**
     * Empty string Id.
     */
    public static final String HYPHEN_STRING = "-";

    /**
     * AtTheRate string Id.
     */
    public static final String AT_THE_RATE_STRING = " @";

    /**
     * Constant to indicate key for line separator
     */
    public static final String RADIO_DAB_LINE_SEPARATOR = "line.separator";

    /**
     * Constant to indicate key for line separator unicode
     */
    public static final String RADIO_DAB_LINE_SEPARATOR_UNICODE = "\u001f";

    /**
     * Constant to store string  key for remove number and special characters.
     */
    public static final String MEDIA_HMI_REMOVE_SPL_CHAR_SYMBOL = "[~!@#$%^&*\\s(){}+=\\\\|?/<>_,.:;'\\\"+-]";

    /**
     * Constant to store string  key for remove number characters.
     */
    public static final String MEDIA_HMI_REMOVE_NUM_CHAR_SYMBOL = "[0-9]";

    /**
     * Constant to store string key checking number availability
     */
    public static final String MEDIA_HMI_NUMBER_AVAILABLE = ".*\\d.*";

    /**
     * Constant to store string  key for remove number and special characters for DAB.
     */
    public static final String MEDIA_DAB_HMI_REMOVE_NUMBER_SYMBOL = "[0-9~!@#$%^&*(){}+=\\\\|?/<>\"_,.:;\\s'+-]";

    /**
     * Empty space string Id.
     */
    public static final String EMPTY_SPACE_STRING = " ";

    /**
     * Display toast as under development to handle developing features.
     */
    public static final String CONST_DISPLAY_TOAST = "Under Development !";

    /**
     * String value to for radio fm.
     */
    public static final String RADIO_FM = "Radio FM";

    /**
     * String value to for radio am.
     */
    public static final String RADIO_AM = "Radio AM";

    /**
     * String value to for media
     */
    public static final String MEDIA = "Media";

    /**
     * String value to for Dab
     */
    public static final String DAB_STRING = "DAB String";

    /**
     * Unknown Metadata Id
     */
    public static final String UNKNOWN_METADATA = "unknown";

    /**
     * String value for null
     */
    public static final String NULL_STRING = "null";

    /**
     * Constant for passing media browse update status.
     */
    public static final String BUNDLE_BROWSE_LIST_UPDATE_STATUS = "BUNDLE_BROWSE_LIST_UPDATE_STATUS";

    /**
     * Constant for passing media browse resubscribe status.
     */
    public static final String BUNDLE_BROWSE_LIST_RESUBSCRIBE_STATUS = "BUNDLE_BROWSE_LIST_RESUBSCRIBE_STATUS";

    /**
     * Constant for passing media browse exit browse status.
     */
    public static final String BUNDLE_BROWSE_LIST_EXIT_BROWSE_STATUS = "BUNDLE_BROWSE_LIST_EXIT_BROWSE_STATUS";

    /**
     * Constant for passing channel index in Bundle from Now Playing to Linear Tuner.
     */
    public static final String STATUS_BAR_BUNDLE_SWTCH_PLAYING_TAB = "STATUS_BAR_BUNDLE_SWTCH_PLAYING_TAB";

    /**
     * Constant for passing LinearTunerCallback object.
     */
    public static final String BUNDLE_PARCEL_KEY = "BUNDLE_PARCEL_KEY";

    /**
     * Constant for passing Playback progress object.
     */
    public static final String BUNDLE_PROGRESS_PARCEL_KEY = "BUNDLE_PROGRESS_PARCEL_KEY";

    /**
     * Constant for passing SXM play head control touch from bundle.
     */
    public static final String BUNDLE_PLAYHEAD_TOUCH_STATUS = "BUNDLE_PLAYHEAD_TOUCH_STATUS";

    /**
     * Constant for storing Play head control status from bundle.
     */
    public static final String BUNDLE_PLAYHEAD_CONTROL_STATUS = "BUNDLE_PLAYHEAD_CONTROL_STATUS";

    /**
     * Constant for passing partition count.
     */
    public static final String BUNDLE_PARTITION_COUNT = "BUNDLE_PARTITION_COUNT";

    /**
     * Constant for passing Channel Modes, Left or Right.
     */
    public static final String BUNDLE_CHANNEL_MODE = "BUNDLE_CHANNEL_MODE";

    /**
     * Constant for passing channel index in Bundle from Now Playing to Linear Tuner.
     */
    public static final String BUNDLE_CHANNEL_INDEX = "BUNDLE_CHANNEL_INDEX";

    /**
     * Constant for passing browse direction in Bundle from MediaBrowse to MediaBrowseList.
     */
    public static final String BUNDLE_BROWSE_DIRECTION = "BUNDLE_BROWSE_DIRECTION";

    /**
     *Constant for passing channelLogoPath in Bundle.
     */
    public static final String BUNDLE_CHANNEL_LOGO_PATH = "channelLogoPath";

    /**
     *Constant for passing home name in Bundle.
     */
    public static final String NOTIFY_HOME_ASYNC_NAME = "asyncHomeName";

    /**
     *Constant for passing Visitor name in Bundle.
     */
    public static final String NOTIFY_VISITOR_ASYNC_NAME = "asyncVisitorName";

    /**
     *Constant for passing index in Bundle.
     */
    public static final String INDEX = "INDEX";

    /**
     *Constant for passing from shortcut extra in Bundle.
     */
    public static final String FROM_SHORTCUT = "from_shortcut";

    /**
     * String to store the string click_position
     */
    public static final String CLICKED_POSITION = "clicked_position";

    /**
     * Constant for initial search char candidates.
     */
    public static final String BUNDLE_SEARCH_CHAR_CANDIDATES = "BUNDLE_SEARCH_CHAR_CANDIDATES";

    /**
    * Constant for to store shortcut switch source action
    */
    public static final String SHORTCUT_ACTION_SWITCH_SOURCE =
            "com.mitsubishielectric.ahu.appservice.mediaservice.shortcutSourceSwitch";

    /**
    * Constant for to update shortcut data on launcher.
    */
    public static final String SHORTCUT_ACTION_UPDATE_SHORTCUT =
            "com.mitsubishielectric.ahu.hmi.INTENT_ACTION_UPDATE_SHORTCUT";


    /**
     * Constant for passing channel index in Bundle from Now Playing to Linear Tuner.
     */
    public static final String STATUS_BAR_BUNDLE = "STATUS_BAR_BUNDLE";

    /**
     * Constant for passing projection status in Bundle from Now Playing to Linear Tuner.
     */
    public static final String EXTRA_STATUS_BAR_PROJECTION_STATUS = "EXTRA_STATUS_BAR_PROJECTION_STATUS";

    /**
     * Constant for passing mute status in Bundle from Now Playing to Linear Tuner.
     */
    public static final String EXTRA_STATUS_BAR_MUTE_STATUS = "EXTRA_STATUS_BAR_MUTE_STATUS";

    /**
     * Constant for passing extra to Broadcast intent from Widget for status bar update
     */
    public static final String WIDGET_BROADCAST_EXTRA = "WIDGET_SCREEN";

    /**
     * String constant hmi resources project.
     */
    public static final String PACKAGE_NAME = "hmi.common.resources";

    /**
     * Constant to store resource type drawable
     */
    public static final String RESOURCE_TYPE_DRAWABLE = "drawable";

    /**
     * Constant for passing extra to Broadcast intent from Widget for status bar update
     */
    public static final String WIDGET_BROADCAST_EXTRA_STATUSBAR = "WIDGET_UPDATE_STATUSBAR";

    /**
     * Invalid item Id.
     */
    public static final int ITEM_INVALID = -1;

    /**
     * Constant value for zero.
     */
    public static final int CONST_ZERO = 0;

    /**
     * Seek bar thumb offset value
     */
    public static final int SEEKBAR_THUMB_OFFSET = 10;

    /**
     * Constant value for maximum partition count.
     */
    public static final int MAX_PARTITION_COUNT = 10;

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
     * Constant value for maximum visible count of source items in grid layout.
     */
    public static final int VISIBLE_SOURCE_COUNT = 6;

    /**
     * Constant value increase for two.
     */
    public static final int CONST_INC_FOUR = 4;

    /**
     * Constant value minimum list size.
     */
    public static final int CONST_MIN_LIST_SIZE = 4;

    /**
     * Constant value minimum list size.
     */
    public static final int PRESET_CONST_MIN_LIST_ITEM_SIZE = 5;

    /**
     * Constant value decrease for two.
     */
    public static final int CONST_DEC_FOUR = 4;

    /**
     * Constant for keeping preset popup span count for 8.4 inch devices.
     */
    public static final int SPAN_COUNT_EPF = 5;

    /**
     * Constant for keeping preset popup span count for 10.1 inch landscape devices.
     */
    public static final int SPAN_COUNT_TPO_L = 6;

    /**
     * Constant for keeping hold to save touch delay for presets.
     */
    public static final int PRESET_HOLD_TO_SAVE_HANDLER_DELAY = 500;

    /**
     * Constant for keeping onpageselected delay for presets.
     */
    public static final int PRESET_ON_PAGE_SELECTED_HANDLER_DELAY = 450;

    /**
     * Game time text size
     */
    public static final int GAME_TIME_TEXT_SIZE = 18;

    /**
     * Constant value for one.
     */
    public static final int CONST_ONE = 1;

    /**
     * Constant value for minus one.
     */
    public static final int CONST_MINUS_ONE = -1;

    /**
     * Constant value for two.
     */
    public static final int CONST_TWO = 2;

    /**
     * Constant value for default number of items for sources in 7 and 10.25.
     */
    public static final int DEF_SRC_ITEMS_COUNT = 6;

    /**
     * Constant value for default number of items for sources in 8.4 and 10.1L.
     */
    public static final int DEF_SRC_ITEMS_COUNT_EPF = 9;

    /**
     * Constant value for eight.
     */
    public static final int CONST_EIGHT = 8;

    /**
     * Constant value for nine.
     */
    public static final int CONST_NINE = 9;

    /**
     * Constant value for sixteen.
     */
    public static final int CONST_SIXTEEN = 16;

    /**
     * Constant value for disabling button.
     */
    public static final double DISABLE_ALPHA = 0.4;

    /**
     * Constant value for enabling button.
     */
    public static final double ENABLE_ALPHA = 1.0;

    /**
     * Constant value for ten.
     */
    public static final int CONST_TEN = 10;

    /**
     * Constant value for eleven.
     */
    public static final int CONST_ELEVEN = 11;

    /**
     * Constant value for twelve.
     */
    public static final int CONST_TWELVE = 12;

    /**
     * Constant value for hundred.
     */
    public static final int SCAN_PROGRESS_MAX_VALUE = 100;

    /**
     * Constant value for true.
     */
    public static final boolean CONST_TRUE = true;

    /**
     * Constant value for false.
     */
    public static final boolean CONST_FALSE = false;

    /**
     * Constant value for time delay.
     */
    public static final long HANDLER_DELAY = 500;

    /**
     * Constant value for ESM binder time delay.
     */
    public static final long EXTENDED_SERVICE_BINDER_HANDLER_DELAY = 1000;

    /**
     * Constant value for click from status bar delay.
     */
    public static final long STATUS_BAR_CLICK_DELAY = 1000;

    /**
     * Constant value for repeat time delay.
     */
    public static final long REPEAT_HANDLER_DELAY = 200;

    /**
     * Constant value for widget system time delay.
     */
    public static final long WIDGET_SYSTEM_TIME_DELAY = 200;

    /**
     * Constant value for scroll time delay.
     */
    public static final int TRACK_LIST_SCROLL_DELAY = 10000;

    /**
     * Static final int to store delay of cursor movement for tune knob.
     */
    public static final int CURSOR_MOVE_DELAY = 10;

    /**
     * Constant value for minimum alpha.
     */
    public static final int CONST_ALPHA_MIN = 0;

    /**
     * Constant value for maximum alpha.
     */
    public static final int CONST_ALPHA_MAX = 255;

    /**
     * Constant value of widget album art alpha value.
     **/
    public static final float CONST_WIDGET_ALBUM_ART_ALPHA = 0.1F;

    /**
     * Constant value of recycleview's positioin in category scrolling.
     **/
    public static final float CONST_CATEGORY_RECYCLEVIEW_POSITION_SCROLL = 0.860F;

    /**
     * Delay for setting selection status of BROWSE button on start up.
     */
    public static final int DELAY_TO_UPDATE_BROWSE_TAB = 2000;

    /**
     * Two seconds delay for updating the status bar radio case.
     */
    public static final int DELAY_TO_UPDATE_STATUS_BAR_FOR_AM_FM = 2000;

    /**
     * Delay for browse enter action
     */
    public static final int BROWSE_ENTER_ACTION_DELAY = 200;

    /**
     * Delay for scrolling preset item list while tune preset.
     */
    public static final int DELAY_TO_SCROLL_LIST = 400;

    /**
     * Delay for loading media browse list.
     */
    public static final int DELAY_TO_LOAD_BROWSE_LIST = 250;

    /**
     * Delay for scrolling preset item while tuning sxm item.
     */
    public static final int DELAY_TO_SCROLL_LIST_SXM = 2800;

    /**
     * Delay for showing scroll up and arrow button handler.
     */
    public static final int DELAY_TO_SHOW_SCROLL_ARROW = 300;

    /**
     * Delay for reloading setting list.
     */
    public static final int DELAY_TO_RELOAD_SETTING_LIST = 200;

    /**
     * Constant value for source column count.
     */
    public static final int SOURCE_COLUMN_COUNT = 3;

    /**
     * Constant value for browse category column count.
     */
    public static final int BROWSE_CATEGORY_COLUMN_COUNT = 3;

    /**
     * Key for checking invalid position in list.
     */
    public static final int INVALID_POSITION = -1;

    /**
     * Radio constant value for maximum PS name character length.
     */
    public static final int MAX_PS_CHARACTER_LIMIT = 8;

    /**
     * Source selection constant value to hide favorites bar transparency.
     */
    public static final float BROWSE_FAVORITES_TRANSPARENCY = 0.3F;

    /**
     * Source selection constant value to blur background album art.
     */
    public static final float ALBUM_ART_BLUR_RADIUS = 5F;

    /**
     * Source selection drag and drop view background opaque.
     */
    public static final int DRAG_N_DROP_SHADOW_OPAQUE = 255;

    /**
     * Source selection constant value for drag and drop view transparency.
     */
    public static final int DRAG_N_DROP_SHADOW_TRANSPARENT = 150;

    /**
     * Source selection constant value for drag and drop view transparency.
     */
    public static final int DRAG_N_DROP_SHADOW_SEMI_TRANSPARENT = 235;

    /**
     * Scan progress delay.
     */
    public static final int SCAN_PROGRESS_TIMER_DELAY = 3000;

    /**
     * FM frequency division factor.
     */
    public static final int FM_FREQUENCY_DIVIDER = 1000;

    /**
     * Constant value for changing shortcut status after adding it.
     */
    public static final int SHORTCUT_STATUS_UPDATE_DELAY = 300;

    /**
     * String value to for none.
     */
    public static final String NONE = "none";

    /**
     * Constant value for single rows height.
     */
    public static final int HEIGHT_OF_SINGLE_ROW = 116;

    /**
     * Constant value for total rows reference.
     */
    public static final int TOTAL_ROW_REFERENCE = 500;

    /**
     * Constant value for temp end index.
     */
    public static final int TEMP_END_INDEX = 1000;

    /**
     * Constant value for max string length.
     */
    public static final int STRING_MAX_LEN = 100;

    /**
     * Constant for browse fragment tab position.
     */
    public static final int BROWSE_TAB_POSITION = 2;

    /**
     * Constant for phone application package name.
     */
    public static final String PHONE_APPLICATION_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Constant for intent action to add car life
     */
    public static final String INTENT_ACTION_TO_ADD_CAR_LIFE = "ACTION_ADD_CARLIFE_SHORTCUT";

    /**
     * Constant for source button top drawable set bound left value.
     */
    public static final int DRAWABLE_TOP_LEFT = 0;

    /**
     * Constant for source button top drawable set bound top value.
     */
    public static final int DRAWABLE_TOP_TOP = 40;

    /**
     * Constant for source button top drawable set bound left value.
     */
    public static final int DRAWABLE_TOP_RIGHT = 50;

    /**
     * Constant for source button top drawable set bound left value.
     */
    public static final int DRAWABLE_TOP_BOTTOM = 90;

    /**
     * Constant for storing the alpha value for related text.
     */
    public static final float RELATED_ALPHA_BLUR = .5F;

    /**
     * Constant for storing the alpha value for related text.
     */
    public static final float RELATED_ALPHA_VISIBLE = 1F;

    /**
     * Constant for balance unit for seven inch screens.
     */
    public static final double BALANCE_UNIT_SEVEN = 23.61111111111111;

    /**
     * Constant for balance fade pixel calculation.
     */
    public static final double BALANCE_FADE_PIXEL_CALC_SEVEN_POINT_FIVE = 7.5;

    /**
     * Constant for balance unit for 8.4 inch screens.
     */
    public static final double BALANCE_UNIT_EIGHT_POINT_FOUR = 22.333333333333332;

    /**
     * Constant for fade unit for seven inch screens.
     */
    public static final double FADE_UNIT_SEVEN = 14.277777777777779;

    /**
     * Constant for fade unit for 8.4 inch screens.
     */
    public static final double FADE_UNIT_EIGHT_POINT_FOUR = 15.88888888888889;

    /**
     * Constant for minimum fade value for seven inch screens.
     */
    public static final int MIN_FADE_VALUE_SEVEN = -8;

    /**
     * Constant for maximum fade value for seven inch screens.
     */
    public static final int MAX_FADE_VALUE_SEVEN = 250;

    /**
     * Constant for minimum fade value for 8.4 inch screens.
     */
    public static final int MIN_FADE_VALUE_EIGHT_POINT_FOUR = 1;

    /**
     * Constant for maximum fade value for 8.4 inch screens.
     */
    public static final int MAX_FADE_VALUE_EIGHT_POINT_FOUR = 288;

    /**
     *Constant for passing tuner result in Bundle.
     */
    public static final String BUNDLE_TUNER_RESULT = "BUNDLE_TUNER_RESULT";
    /**
     * Constant for passing MetaInfo object in Bundle.
     */
    public static final String BUNDLE_META_INFO = "BUNDLE_META_INFO";

    /**
     * Constants for storing iPod numeric jump key.
     */
    public static final String IPOD_NUMERIC_JUMP_KEY = "123";

    /**
     * Constants for storing MTP special char numeric key.
     */
    public static final String MTP_SPECIAL_CHAR_JUMP_KEY = "#";

    /**
     * Constants for storing MTP numeric jump key.
     */
    public static final String MTP_NUMERIC_JUMP_KEY = "*";

    /**
     * String value for minimum item to be shown per page.
     */
    public static final int MIN_PRESET_ITEMS_PER_PAGE = 4;

    /**
     * Constant value for switch to playing tab bundle.
     */
    public static final int CONST_SWITCH_TO_PLAY_TAB = 5;

    /**
     * Constant to indicate string store character class that matches any ascii character.
     */
    public static final String DAB_SORTING_CONST = "[^\\p{ASCII}]";

    /**
     * Constant for array index zero.
     */
    public static final int INDEX_ZERO = 0;

    /**
     * Constant for top pixel limit
     */
    public static final int TOP_PIXEL_LIMIT = 1;

    /**
     * Constant for default pixel value.
     */
    public static final int DEFAULT_PIXEL = 0;

    /**
     * Constant for scroll fade delay.
     */
    public static final int FADE_DELAY = 5000;

    /**
     * Constant value for index one.
     */
    public static final int INDEX_ONE = 1;

    /**
     * String value for minimum item to be shown per page for non toro regions.
     */
    public static final int MIN_PRESET_ITEMS_PER_PAGE_NON_TORO = 5;

    /**
     * Constant value for index two
     */
    public static final int INDEX_TWO = 2;

    /**
     * Constant value for index three
     */
    public static final int INDEX_THREE = 3;

    /**
     * Constant value for index four
     */
    public static final int INDEX_FOUR = 4;

    /**
     * Constant value for index five
     */
    public static final int INDEX_FIVE = 5;

    /**
     * Constant value for index six
     */
    public static final int INDEX_SIX = 6;

    /**
     * Constant value for index seven
     */
    public static final int INDEX_SEVEN = 7;

    /**
     * Constant value for index eight
     */
    public static final int INDEX_EIGHT = 8;

    /**
     * Constant value for index nine
     */
    public static final int INDEX_NINE = 9;

    /**
     * Constant value for index ten
     */
    public static final int INDEX_TEN = 10;

    /**
     * Constant value to store the max seek bar value for equalizer.
     */
    public static final int EQUALIZER_MAXVAL = 9;
    /**
     * Constant value to store the min seek bar value for equalizer.
     */
    public static final int EQUALIZER_MINVAL = -9;
    /**
     * Constant value to store the max seek bar value for aux.
     */
    public static final int AUX_MAXVAL = 3;
    /**
     * Constant value to store the min seek bar value for aux.
     */
    public static final int AUX_MINVAL = -3;
    /**
     * Constant value to store the min seek bar value for aux.
     */
    public static final int DD_DIALOG_TIMEOUT = 3000;

    /**
     * Constant value to store the min seek bar value for volume adjustment.
     */
    public static final int VOLUME_MINVAL = 0;
    /**
     * Constant value to store the max seek bar value for volume adjustment.
     */
    public static final int VOLUME_MAXVAL = 38;
    /**
     * Variable for storing Radio Direct Tune keypad backspace press delete time delay.
     */
    public static final int KEYPAD_TIMER_DELAY = 500;

    /**
     * Variable for storing Radio Direct Tune keypad backspace press time max value.
     */
    public static final int KEYPAD_TIMER_MAX = 9999999;

    /**
     * Variable for storing Radio Direct Tune keypad backspace press delete time interval.
     */
    public static final int KEYPAD_TIMER_INTERVAL = 200;
    /**
     * Constant value for status bar update max count.
     */
    public static final int MAX_STATUS_BAR_UPDATE_COUNT = 15;

    /**
     * Default custom switch index two
     */
    public static final int CUSTOM_SWITCH_INDEX_TWO = 2;

    /**
     * Variable for storing lowest FM frequency for Brazil region.
     */
    public static final int FM_LOWER_LIMIT_BRAZIL = 76000;

    /**
     * Constant value for status bar update delay.
     */
    public static final int STATUS_BAR_UPDATE_DELAY = 400;

    /**
     * Constant value for show volume popup delay for RU.
     */
    public static final int SHOW_VOLUME_POPUP_DELAY = 150;

    /**
     * Constant value for status bar update delay for switching application.
     */
    public static final int SWITCH_APP_STATUS_BAR_UPDATE_DELAY = 500;

    /**
     * Constant represents Aux source.
     */
    public static final String SOURCE_NAME_AUX = "AUX";

    /**
     * Constant represents USB  source.
     */
    public static final String SOURCE_NAME_USB = "USB";

    /**
     * Constant represents USB 1 source.
     */
    public static final String SOURCE_NAME_USB_ONE = "USB 1";

    /**
     * Constant represents USB 2 source.
     */
    public static final String SOURCE_NAME_USB_TWO = "USB 2";

    /**
     * Constant represents Ipod source.
     */
    public static final String SOURCE_NAME_IPOD = "IPOD";

    /**
     * Constant represents Android Auto source.
     */
    public static final String SOURCE_NAME_ANDROID_AUTO = "Android Auto";

    /**
     * Variable to store the shortcut edit mode bundle key.
     */
    public static final String EXTRA_EDIT_MODE = "edit_mode";

    /**
     * Launcher sets this flag to false before updating a shortcut. When the associated provider
     * updates the shortcut, it must set this flag to true. This means that the shortcut has
     * been updated and the launcher can handle it.
     */
    public static final String EXTRA_SHORTCUT_IS_UPDATED = "is_updated";

    /**
     * Variable to store the shortcut external update bundle key.
     */
    public static final String EXTRA_EXTERNAL_UPDATE = "external_update";

    /**
     * Variable to store the shortcut widget size bundle key.
     */
    public static final String EXTRA_WIDGET_SIZE = "widget_size";

    /**
     * Variable to store the shortcut widget size H100_W50.
     */
    public static final String WIDGET_SIZE_H100_W50 = "H100_W50";

    /**
     * Variable to store the shortcut widget size H50_W50.
     */
    public static final String WIDGET_SIZE_H50_W50 = "H50_W50";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String KEY_DELETE_SHORTCUT = "delete_shortcut";

    /**
     * Constant represents Carplay source.
     */
    public static final String SOURCE_NAME_CARPLAY = "CarPlay";

    /**
     * Constant represents Carplay source.
     */
    public static final String SOURCE_NAME_CARLIFE = "CarLife";

    /**
     * Constant represents Alexa source.
     */
    public static final String SOURCE_NAME_ALEXA = "ALEXA";

    /**
     * Constant value for auto cancel drag and drop event delay.
     */
    public static final int MEDIA_DRAG_N_DROP_CANCEL_DELAY = 100;

    /**
     * Constant value for media initialize time out delay.
     */
    public static final int MEDIA_INITIALIZE_TIME_OUT_DELAY = 20000;

    /**
     * Constant value for character beta.
     */
    public static final char SPECIAL_CHAR_BETA = 'ß';

    /**
     * Constant value for equivalaent value for beta.
     */
    public static final char CHAR_S = 's';

    /**
     * Constant value for FM frequency formatter
     */
    public static final String FM_FREQUENCY_DECIMAL_FORMATTER = "%.2f";

    /**
     * Constant value for scroll offset to page wise in recycler view
     */
    public static final int SCROLL_OFFSET_ALL_STATION_EIGHT_POINT_FOUR = 265;

    /**
     * Constant value for scroll offset to page wise in recycler view
     */
    public static final int SCROLL_OFFSET_ALL_STATION_TEN_POINT_ONE = 560;

    /**
     * Constant value for scroll offset to page wise in recycler view
     */
    public static final int SCROLL_OFFSET_PRESET_TEN_POINT_ONE = 430;

    /**
     * Constant value for Page Scroll offset 8.4"
     */
    public static final int SCROLL_OFFSET_PRESET_EIGHT_POINT_FOUR = 170;

    /**
     * Delay for Multiple browse enter action
     */
    public static final int MULTIPLE_BROWSE_ENTER_ACTION_DELAY = 800;

    /**
     * Constant value for popup hide delay.
     */
    public static final int POPUP_HIDE_DELAY_ON_PAUSE = 300;

    /**
     * Constant value for USB connected status.
     */
    public static final int CONST_USB_CONNECTED = 0;

    /**
     * Constant value for aux connected status.
     */
    public static final int CONST_AUX_CONNECTED = 1;

    /**
     * Constant value for Projection connected status.
     */
    public static final int CONST_PROJECTION_CONNECTED = 2;

    /**
     * Constant value for Alexa connected status.
     */
    public static final int CONST_ALEXA_CONNECTED = 3;

    /**
     * Constant for Radio Direct tune fragment tag.
     */
    public static final String RADIO_DIRECT_TUNE_FRAGMENT_TAG = "RADIO_DIRECT_TUNE";

    /**
     * Direct Tune Keypad digits.
     */
    public static final int DIGIT_ZERO = 0;
    public static final int DIGIT_ONE = 1;
    public static final int DIGIT_TWO = 2;
    public static final int DIGIT_THREE = 3;
    public static final int DIGIT_FOUR = 4;
    public static final int DIGIT_FIVE = 5;
    public static final int DIGIT_SIX = 6;
    public static final int DIGIT_SEVEN = 7;
    public static final int DIGIT_EIGHT = 8;
    public static final int DIGIT_NINE = 9;

    /**
     * For Direct Tune station frequency validation.
     */
    public static final int STATION_ONE = 1;
    public static final int STATION_FIVE = 5;
    public static final int STATION_SIX = 6;
    public static final int STATION_SEVEN = 7;
    public static final int STATION_EIGHT = 8;
    public static final int STATION_NINE = 9;
    public static final int STATION_TEN = 10;
    public static final int STATION_FIFTEEN = 15;
    public static final int STATION_SIXTHEEN = 16;
    public static final int STATION_SEVENTHEEN = 17;
    public static final int STATION_FIFTY_THREE = 53;
    public static final int STATION_FIFTY_TWO = 52;
    public static final int STATION_SEVENTY_SIX = 76;
    public static final int STATION_EIGHTY_SEVEN = 87;
    public static final int STATION_NINETY_FOUR = 94;
    public static final int STATION_NINETY_FIVE = 95;
    public static final int STATION_NINETY_NINE = 99;
    public static final int STATION_HUNDRED = 100;
    public static final int STATION_HUNDRED_SEVEN = 107;
    public static final int STATION_HUNDRED_EIGHT = 108;
    public static final int AM_STATION_DIGIT_ONES = 169;
    public static final int AM_STATION_HUNDRED_SEVENTHY = 170;
    public static final int AM_STATION_HUNDRED_SEVENTHY_ONE = 171;
    public static final int AM_STATION_THREE_DIGIT = 990;
    public static final int STATION_THOUSAND = 1000;
    public static final int STATION_THOUSAND_EIGHTY = 1080;
    public static final int STATION_EIGHTY_SEVEN_FIVE = 875;
    public static final int STATION_NINE_NINE_NINE = 999;
    public static final int FIVE_THIRTY_ONE = 531;
    public static final int FIVE_TWENTY_TWO = 522;
    public static final int TRIPLE_NINE = 999;
    public static final int EMEA_AM_STEP_SIZE = 9;
    public static final int STATION_ONE_SIXTY_ZERO = 160;
    public static final int STATION_ONE_SIXTY_ONE = 161;
    public static final double STATION_ONE_SIXTY_THREE = 163;
    public static final int STATION_ONE_SEVEN_ZERO = 170;
    public static final int ROW_MAX_FREQ = 1602;
    public static final int EMEA_MAX_FREQ = 1611;
    public static final int JAPAN_MAX_FREQ = 1629;
    public static final int AUSTRALIA_MAX_FREQ = 1701;
    public static final int THOUSAND_EIGHT = 1008;

    /**
     * For Direct Tune station text size.
     */
    public static final int SIZE_ZERO = 0;
    public static final int SIZE_ONE = 1;
    public static final int SIZE_TWO = 2;
    public static final int SIZE_THREE = 3;
    public static final int SIZE_FOUR = 4;

    public static final int ROUND_VALUE = 1000;
    public static final int POP_UP_TIME_OUT = 20000;
    public static final int TIME_OUT_ON_VALID = 5000;
    public static final String DEFAULT_MESSAGE = "Not handled";

    /**
     * Variable for keeping position of dab browse all button.
     */
    public static final int DAB_BROWSE_ALL = 1;

    /**
     * Variable for keeping dab browse preset button.
     */
    public static final int DAB_BROWSE_PRESET = 2;

    /**
     * Variable for keeping dab browse genre button.
     */
    public static final int DAB_BROWSE_GENRE = 3;

    /**
     * Variable for keeping dab browse ensamble button.
     */
    public static final int DAB_BROWSE_ENSAMBLE = 4;

    /**
     * Variable for keeping dab browse ensamble button.
     */
    public static final int DAB_BROWSE_REFRESH_LIST = 5;

    /**
     * Variable for keeping dab browse ensamble button.
     */
    public static final int DAB_INFO_BTN_PRESS = 1;

    /**
     * Variable for keeping dab browse ensamble button.
     */
    public static final int DAB_CLOSE_BTN_PRESS = 2;

    /**
     * Variable for keeping dab browse ensamble button.
     */
    public static final int DAB_INFO_PRESS_FLAG = -1;

    /**
     * For Browse list cursor timeout.
     */
    public static final int TUNE_KNOB_CURSOR_TIMEOUT = 5000;

    /**
     * Constant for LEFT Channel Mode.
     */
    public static final int CONST_PREV_CHANNEL_MODE = 3;

    /**
     * Constant for RIGHT Channel Mode.
     */
    public static final int CONST_NEXT_CHANNEL_MODE = 4;

    /**
     * Constant for showing navigation error during transition to Linear Tuner Screen.
     */
    public static final String NAVIGATION_ERROR = "SOMETHING WENT UNEXPECTED !!";

    /**
     * Constant for, on failed requesting Channel List from Service.
     */
    public static final String MSG_LT_FAILED_GETTING_LIST = "Oops ! Failed Getting Channel List";

    /**
     * Constant for, on failed requesting tune status after channel tuning.
     */
    public static final String MSG_LT_FAILED_ON_TUNE = "Failed to tune Channel !";

    /**
     * Track identifier in song id for MTP.
     */
    public static final String MTP_TRACK_IDENTIFIER = "T";

    /**
     * Track identifier in song id for MTP.
     */
    public static final String MTP_TRACK_IDENTIFIER_FOLDER_BROWSE = "FL";

    /**
     * String constant for underscore
     */
    public static final String MTP_TRACK_IDENTIFIER_UNDERSCORE = "_";

    /**
     * Regular expression for extracting MTP track number
     */
    public static final String MTP_TRACK_IDENTIFIER_REGEX = "[^0-9]";

    /**
     * Constant for Channel tagged as not Favorite.
     */
    public static final boolean CONST_FAVORITE_NOT_SELECTED = false;

    /**
     * Constant for default invalid value.
     */
    public static final int DEFAULT_INT_VALUE_INVALID = -1;
    /**
     * Constant for Channel tagged as Favorite.
     */
    public static final boolean CONST_FAVORITE_SELECTED = true;

    /**
     * Constant for default bundle value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * String value to for AM
     */
    public static final String AM = "am";

    /**
     * String value to for BAND
     */
    public static final String BAND = "BAND";

    /**
     * String value to for Frequency
     */
    public static final String FREQUENCY = "Frequency";

    /**
     * String value for Icon.
     */
    public static final String ICON = "Icon";

    /**
     * Key for storing Driver Distraction status
     */
    public static final String KEY_DD_STATUS = "KEY_DD_STATUS";

    /**
     * Key for storing Driver Distraction type
     */
    public static final String KEY_DD_TYPE = "KEY_DD_TYPE";

    /**
     * Constant to represent failed status when requesting PresetInfo List from Service.
     */
    public static final String MSG_RADIO_POPUP_PRESET_ERROR = "Failed to get PresetInfo List";

    /**
     * Constant for Radio Popup preset fragment.
     */
    public static final String RADIO_POPUP_PRESET_PLAYING_TAG = "RADIO POPUP PRESET";

    /**
     * Constant for passing preset index in Bundle from RadioMetadataAndPlaybackControlFragment to PopupPresetPlaying.
     */
    public static final String BUNDLE_PRESET_INDEX = "BUNDLE_PRESET_INDEX";

    /**
     * Constant for passing band in Bundle for Preset.
     */
    public static final String BUNDLE_BAND = "BUNDLE_BAND";

    /**
     * Constant for passing external input key in Bundle for Preset.
     */
    public static final String BUNDLE_EXTERNAL_KEY = "BUNDLE_EXTERNAL_KEY";

    /**
     * Constant to store RefreshPresetListListener instance bundle.
     */
    public static final String BUNDLE_REFRESH_POPUP_PRESET = "BUNDLE_REFRESH_POPUP_PRESET";

    /**
     * Constant for delay for search after smart search call.
     */
    public static final int DELAY_FOR_SMART_SEARCH_AFTER_BROWSE = 200;

    /**
     * Constant to keep the tune request status success delay.
     */
    public static final int DELAY_FOR_RESPONSE = 3000;

    /**
     * Constant to check the success status at regular intervals.
     */
    public static final int RESPONSE_CHECK_INTERVAL = 100;
    /**
     * Constant to store Vehicle extra key.
     */
    public static final String VEHICLE_EXTRA = "VEHICLE_EXTRA";

    /**
     * Constant MEDIA_EXTRA to store ExplicitIntent key.
     */
    public static final String MEDIA_EXTRA = "MEDIA_EXTRA";

    /**
     * Constant to store Bundle extra
     */
    public static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";

    /**
     * Constant to store Bundle extra for ItemRemoveClicklistener.
     */
    public static final String ITEM_REMOVE_CLICK_LISTENER = "ITEM_REMOVE_CLICK_LISTENER";

    /**
     * Constant to store bundle extra for max notification reached listener.
     */
    public static final String MAX_NOT_REACHED_LISTENER = "MAX_NOT_REACHED_LISTENER";

    /**
     * Constant to store Bundle extra for channel content.
     */
    public static final String CHANNEL_CONTENT = "CHANNEL_CONTENT";

    /**
     * Constant to store Bundle extra for Position.
     */
    public static final String POSITION = "POSITION";

    /**
     * Constant to store bundle extra for alert name.
     */
    public static final String ALERT_NAME = "ALERT_NAME";

    /**
     * Constant to store bundle extra for alert sports nick name.
     */
    public static final String ALERT_NICK_NAME = "ALERT_NICK_NAME";

    /**
     *  Constant to denote Browse category Heading delimiter.
     */
    public static final String BROWSE_CATEGORY_SLASH = "/";

    /**
     * Constant to store bundle extra for alert id.
     */
    public static final String BUNDLE_ALERT_INFO_ID = "ALERT_INFO_ID";

    /**
     * Constant to store bundle extra for alert id.
     */
    public static final String BUNDLE_WIDGET_SOURCE = "WIDGET_SOURCE";

    /**
     * Constant to store bundle extra for alert type.
     */
    public static final String BUNDLE_ALERT_TYPE = "ALERT_TYPE";

    /**
     * Constant to store bundle extra for team abreviation.
     */
    public static final String BUNDLE_TEAM_ABBR = "TEAM_ABBR";

    /**
     * Constant to denote radio announcement popup height
     */
    public static final int RADIO_ANNOUNCEMENT_POPUP_HEIGHT = 500;
    /**
     * Constant to denote radio announcement popup width
     */
    public static final int RADIO_ANNOUNCEMENT_POPUP_WIDTH = 1500;

    /**
     * Constant for delay for mtp album art loading.
     */
    public static final int DELAY_FOR_MTP_ALBUM_ART_LOAD = 300;

    /**
     * Constant for delay for removing status bar after 3 seconds after its added.
     */
    public static final long REMOVE_STATUS_BAR_DELAY = 3000;

    /**
     * Constant for storing constant zero
     */
    public static final long SXM_CHANNEL_CONSTANT_ZERO = 0L;

    /**
     * Constant to denote all drawable resource.
     */
    public static final String IC_STAR_NOT_SELECTED = "ic_star_not_selected";
    public static final String IC_STAR_SELECTED = "ic_star_selected";
    public static final String IC_TRASH_DISABLED = "ic_trash_disabled";

    /**
     *Constant for passing result in Bundle.
     */
    public static final String BUNDLE_RESULT = "BUNDLE_RESULT";

    /**
     * Constant for passing StationInfo object in Bundle.
     */
    public static final String BUNDLE_STATION_INFO = "BUNDLE_STATION_INFO";

    /**
     * Constant to store home application package name.
     */
    public static final String HOME_APP_PACKAGE_NAME = "com.mitsubishielectric.ahu.launcher";

    /**
     * Constant for passing radio scan type in Bundle.
     */
    public static final String BUNDLE_RADIO_SCAN_TYPE = "BUNDLE_RADIO_SCAN_TYPE";

    /**
     * Constant for passing status of AM browse scan.
     */
    public static final String BUNDLE_AM_SCAN_STATUS = "BUNDLE_AM_SCAN_STATUS";

    /**
     * Constant for passing status of FM browse scan.
     */
    public static final String BUNDLE_FM_SCAN_STATUS = "BUNDLE_FM_SCAN_STATUS";

    /**
     * Constant for passing status of bank scroll scan button click in radio browse fragments.
     */
    public static final String BUNDLE_SCAN_CLICK_STATUS = "BUNDLE_SCAN_CLICK_STATUS";


    /**
     * Constant for passing status of bank scroll scan button click in radio browse fragments.
     */
    public static final String BUNDLE_SCAN_SORT_MODE = "BUNDLE_SCAN_SORT_MODE";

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
     * Constant for keeping station list item count four.
     */
    public static final int STATION_LIST_FOUR_ITEM_COUNT = 4;

    /**
     * Constant for keeping station list item count five.
     */
    public static final int STATION_LIST_FIVE_ITEM_COUNT = 5;

    /**
     * Constant for keeping station list item count sixteen.
     */
    public static final int STATION_LIST_ITEM_COUNT_SIXTEEN = 16;

    /**
     * Int value for service state
     */
    public static final int SERVICE_STATUS = 1;

    /**
     * Constant for radio announcement invalid receipt id.
     */
    public static final int RADIO_ANNOUNCEMENT_INVALID_RECEIPT = -1;

    //Define constants above

    /**
     * Constant for passing StationIdInfo object in Bundle.
     */
    public static final String BUNDLE_STATION_ID_INFO = "STATION_ID_INFO";

    /**
     * Constant for passing preset list object in Bundle.
     */
    public static final String BUNDLE_PRESET_LIST = "PRESET_LIST";

    /**
     * Constant for passing BrowseList object in Bundle.
     */
    public static final String BUNDLE_TRACK_LIST = "BUNDLE_TRACK_LIST";

    /**
     * Constant for passing BrowseList size in Bundle.
     */
    public static final String BUNDLE_TRACK_LIST_SIZE = "BUNDLE_TRACK_LIST_SIZE";

    /**
     * Constant representing the character dot.
     */
    public static final String CHAR_DOT = ".";

    /**
     * Constant representing the alpha set for radio background.
     */
    public static final float RADIO_BACKGROUND_ALPHA = 0.15F;

    /**
     * Constant representing the alpha set for radio background on update
     */
    public static final float RADIO_BACKGROUND_ALPHA_ONE = 1F;

    /**
     * Constant representing the alpha set for sxm background on update
     */
    public static final float SXM_BACKGROUND_ALPHA = 0.4F;

    /**
     * Constant representing the Album size is one.
     */
    public static final int CONST_ALBUM_LEN_FOR_NAV_SONGS = 1;

    /**
     * Constant represents bundle key of source switch
     */
    public static final String SOURCE_SWITCH_BUNDLE_KEY = "MEDIA_SOURCE_DATA";

    /**
     * Constant represents action for source switch
     */
    public static final String ACTION_SOURCE_SWITCH = "com.mitsubishielectric.ahu.app.media.LOAD_SOURCE";

    /**
     * Constant represents bundle key of tab switch
     */
    public static final String TAB_SWITCH_BUNDLE_KEY = "extra_select_media_settings";

    /**
     * Constant represents action for media click
     */
    public static final String LOAD_SOURCE_POP_UP = "LOAD_SOURCE_POP_UP";

    /**
     * Constant for saving shortcut bundle information.
     */
    public static final String SHORTCUT_TYPE = "source";

    /**
     * Constant for saving shortcut bundle information.
     */
    public static final String SHORTCUT_STATUS = "shortcut_status";

    /**
     * Constant to store Invalid receipt number.
     */
    public static final int INVALID_RECEIPT_NUMBER = -1;

    /**
     * Constant to store Invalid queue id.
     */
    public static final int INVALID_QUEUE_ID = -1;

    /**
     * Constant to store DEFAULT_SHOWING_STATUS.
     */
    public static final int DEFAULT_SHOWING_STATUS = 0;

    /**
     * Constant to store ACTION_DAB_POPUP_PRIMARY_BUTTON.
     */
    public static final String ACTION_DAB_POPUP_PRIMARY_BUTTON
            = "com.mediahmi.radio.dab.action.DAB_POPUP_PRIMARY_BUTTON";

    /**
     * Constant to store POPUP_REQUEST_CODE.
     */
    public static final int POPUP_REQUEST_CODE = 1;

    /**
     * Constant to store BUNDLE_IS_FTA.
     */
    public static final String BUNDLE_IS_FTA = "BUNDLE_IS_FTA";

    /**
     * Constant to store POPUP_PRIMARY_BUTTON.
     */
    public static final String POPUP_PRIMARY_BUTTON = "Listen Now";

    /**
     * Constant to store POPUP_SECONDARY_BUTTON.
     */
    public static final String POPUP_SECONDARY_BUTTON = "Cancel";

    /**
     * Constant to store POPUP_IS_PLAYNG_ON.
     */
    public static final String POPUP_IS_PLAYNG_ON = " is playing on ";

    /**
     * Constant to store POPUP_SONG_NOTIFICATION.
     */
    public static final String POPUP_SONG_NOTIFICATION = "Song Notification";

    /**
     * Constant to store POPUP_ARTIST_NOTIFICATION.
     */
    public static final String POPUP_ARTIST_NOTIFICATION = "Artist Notification";

    /*
     * Constant for keeping the mixed preset initial count for toro.
     */
    public static final int MIXED_PRESET_TORO_COUNT = 12;

    /**
     * Constant for keeping the mixed preset initial count for non toro.
     */
    public static final int MIXED_PRESET_NON_TORO_COUNT = 15;

    /**
     * Constant for keeping the preset popup list item count.
     */
    public static final int MIN_ITEM_COUNT_TORO = 4;

    /**
     * Constant for keeping the preset popup list item count.
     */
    public static final int MIN_ITEM_COUNT_NON_TORO = 5;

    /**
     * String value for minimum item to be shown per page.
     */
    public static final int MIN_PRESET_ITEMS_PER_PAGE_TORO = 4;

    /**
     * Constant for keeping the list item count decrement size for toro.
     */
    public static final int ITEM_DEC_SIZE_TORO = 4;

    /**
     * Constant for keeping the list item count decrement size for non toro.
     */
    public static final int ITEM_DEC_SIZE_NON_TORO = 5;

    /**
     * Constant for keeping the list item count increment size for toro.
     */
    public static final int ITEM_INC_SIZE_TORO = 4;

    /**
     * Constant for keeping the list item count increment size for non toro.
     */
    public static final int ITEM_INC_SIZE_NON_TORO = 5;

    /**
     * Constant for keeping the constant popup  type for function not available
     */
    public static final int POPUP_TYPE_FUNCTION_NOT_AVAILABLE = 99;

    /**
     * Constant for keeping the constant popup  type for service not available
     */
    public static final int POPUP_TYPE_SERVICE_NOT_AVAILABLE = 98;

    /**
     * Constant for keeping the constant for siriusxm service ready.
     */
    public static final int SXM_SERVICE_READY = 1;

    /**
     * Constant for keeping the listview item hieght.
     */
    public static final int LISTVIEW_ITEM_HIEGHT = 67;

    /**
     * Constant for keeping the fast scroll timer period in linear tuner.
     */
    public static final int FAST_SCROLL_TIMER_PERIOD = 100;

    /**
     * Constant for keeping the constant sixty seven.
     */
    public static final int CONST_SIXTY_SEVEN = 67;

    /**
     * Constant for keeping the delay to hide media tab during tab switching.
     */
    public static final long DELAY_MEDIA_TAB = 50;

    /**
     * Constant for keeping the delay to hide media tab during app switching in sxm browse.
     */
    public static final long SXM_DELAY_MEDIA_TAB = 50;

    /**
     * Constant for keeping the delay to show station not found popup when an invalid preset is clicked.
     */
    public static final long DELAY_STATION_NOT_FOUND = 10000;

    /**
     * Constant for keeping the delay to hide the playing single pane fragment.
     */
    public static final long DELAY_PLAYING_SINGLE_PANE_FRAGMENT = 100;

    /**
     * Constant for keeping the width of 50*50 widget for 10.25.
     */
    public static final int WIDGET_ONE_HALF_WIDTH = 808;

    /**
     * Constant for keeping the width of 33*33 widget for 10.25.
     */
    public static final int WIDGET_ONE_THIRD_WIDTH = 534;

    /**
     * Constant for keeping the maximum width of 33*33 widget for 10.25.
     */
    public static final int WIDGET_ONE_THIRD_WIDTH_MAX = 574;

    /**
     * Constant for keeping the minimum width of 33*33 widget for 10.25.
     */
    public static final int WIDGET_ONE_THIRD_WIDTH_MIN = 500;

    /**
     * Constant for keeping the width of 50*50 widget for 10.1P.
     */
    public static final int WIDGET_HALF = 1104;

    /**
     * Constant for keeping the height of 25% widget for 10.1L.
     */
    public static final int WIDGET_SMALL = 400;

    /**
     * Constant for keeping the maximum width of 25*25 widget for 10.1l.
     */
    public static final int WIDGET_QUARTER_HEIGHT_MAX_TEN_POINT_ONE_L = 400;

    /**
     * Constant for keeping the minimum width of 25*25 widget for 10.1L.
     */
    public static final int WIDGET_QUARTER_HEIGHT_MIN_TEN_POINT_ONE_L = 300;

    /**
     * Constant for keeping the maximum width of 25*25 widget for 8.4.
     */
    public static final int WIDGET_QUARTER_HEIGHT_MAX_EIGHT_POINT_FOUR = 260;

    /**
     * Constant for keeping the minimum width of 25*25 widget for 8.4.
     */
    public static final int WIDGET_QUARTER_HEIGHT_MIN_EIGHT_POINT_FOUR = 200;

    /**
     * Constant for keeping the maximum width of 50*50 widget for 10.1P.
     */
    public static final int WIDGET_HALF_WIDTH_MAX = 1162;

    /**
     * Constant for keeping the minimum width of 50*50 widget for 10.1P.
     */
    public static final int WIDGET_HALF_WIDTH_MIN = 1000;

    /**
     * Constant for keeping the width of 25*25 widget for 10.1L.
     */
    public static final int WIDGET_SMALL_TEN_POINT_ONE_L = 928;

    /**
     * Constant for keeping the Height of 25*25 widget for 10.1L.
     */
    public static final int WIDGET_HEIGHT_SMALL_TEN_POINT_ONE_L = 376;

    /**
     * Constant for keeping the bundle key value for sxm sports channel type.
     */
    public static final String SXM_SPORTS_ITEM_KEY = "item";

    /**
     * Constant for keeping siriusxm widget popup activity request code.
     */
    public static final int SXM_SPORTS_POPUP_REQUEST_CODE = 1001;

    /**
     * Constant for keeping the value of delay to update station highlation.
     */
    public static final int DELAY_TO_UPDATE_HIGHLATION = 150;

    /**
     * Constant for keeping the tune button click interval time.
     */
    public static final int TUNE_BUTTON_CLICK_INTERVAL = 2000;

    /**
     * Constant for keeping the seekbar touch block delay.
     */
    public static final int SEEKBAR_TOUCH_BLOCK_DELAY = 3500;

    /**
     * Constant to keep 1 sec time value for hidden-ABC-jump mode activation
     */
    public static final int KNOB_CHECK_TIMER = 1000;

    /**
     * Constant to keep 1 sec delay for hidden-ABC-jump mode deactivating
     */
    public static final int ABC_MODE_DEACTIVE_TIMER = 1000;

    /**
     * Constant to keep the count of knob turns to enter in to hidden-ABC-jump mode
     */
    public static final int KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC = 10;

    /**
     * Constant to keep minimum number of items in a list to activate hidden-ABC-jump mode
     */
    public static final int LIST_SIZE_FOR_HIDDEN_ABC_JUMP = 40;

    /**
     * Constant for passing DirectTuneCallback object.
     */
    public static final String BUNDLE_DIRECT_TUNE_PARCEL_KEY = "BUNDLE_DIRECT_TUNE_PARCEL_KEY";

    /**
     * Broadcast Action: An overlay package has changed. The
     * most common change is a state change that will change whether the
     * overlay is enabled or not.
     */
    public static final String ACTION_OVERLAY_CHANGED = "com.mitsubishielectric.ahu.intent.action.OVERLAY_CHANGED";

    /**
     * Constant representing 0 bias value for album art in 10.1P.
     */
    public static final float PLAYING_ALBUM_ART_ZERO_POIN_ZERO_FOUR_BIAS = 0.04F;

    /**
     * Constant representing 0.42 bias value for album art in 10.1P.
     */
    public static final float PLAYING_ALBUM_ART_POINT_FOUR_TWO_BIAS = 0.42F;

    /**
     * Constant representing 0.2075 bias value for album art in 10.1P.
     */
    public static final float PLAYING_ALBUM_ART_POINT_TWO_ZERO_SEVEN_FIVE = 0.2075F;

    /**
     * Constant representing 0.103 bias value for album art in 10.1P.
     */
    public static final float PLAYING_ALBUM_ART_POINT_ONE_ZERO_THREE = 0.103F;

    /**
     * Constant value for eighteen.
     */
    public static final int CONST_EIGHTEEN = 18;

    /**
     * Constant value for indicating on_pause_delay.
     */
    public static final int ON_PAUSE_DELAY = 500;

    /**
     * Constant value for keeping the FM/DAB refresh list timer.
     */
    public static final int REFRESH_LIST_HANDLER_DELAY = 3000;

    /**
     * Constant representing 0.0465 bias value for recycler view adjustment in 8.4.
     */
    public static final float RECYCLER_VIEW_HORIZONTAL_BIAS_WITHOUT_COMMON_LAYOUT = 0.0465F;

    /**
     * Constant representing 0.0465 bias value for recycler view adjustment in 10.1L.
     */
    public static final float RECYCLER_VIEW_HORIZONTAL_BIAS_WITHOUT_COMMON_LAYOUT_TPOL = 0.05F;

    /**
     * Constant representing 0.13 bias value for recycler view adjustment in 8.4.
     */
    public static final float RECYCLER_VIEW_HORIZONTAL_BIAS_WITH_COMMON_LAYOUT = 0.13F;

    /**
     * Constant representing 0.13 bias value for recycler view adjustment in 10.1L.
     */
    public static final float RECYCLER_VIEW_HORIZONTAL_BIAS_WITHO_COMMON_LAYOUT_TPOL = 0.142F;

    /**
     * Constant variable for the string 'The'
     */
    public static final String STRING_THE = "The ";

    /**
     * Constant for storing the snap helper.
     */
    public static final int SNAP_HELPER = 4000;

    /**
     * Constant variable for the string 'PAGE_POSITION'
     */
    public static final String PAGE_POSITION = "PAGE_POSITION ";

    /**
     * Constant variable for connection popup type
     */
    public static final String CONNECTION_POPUP_TYPE  = "POPUP_TYPE";

    /**
     * Constant variable to define the source change fragment load delay
     */
    public static final int SRC_CHANGE_FRAG_LOAD_DELAY = 400;

    /**
     * Constant to define the total preset bank count.
     */
    public static final int TOTAL_BANK_COUNT = 6;

    /**
     * Variable for holding device manager bundle from widget.
     */
    public static final String EXTRA_WIDGET = "EXTRA_WIDGET";

    /**
     * Variable for holding device manager bundle from media.
     */
    public static final String EXTRA_MEDIA = "EXTRA_MEDIA";

    /**
     * Bundle key for device manager screen.
     */
    public static final String KEY_SCREEN_ID = "KEY_SCREEN_ID";

    /**
     * This flag indicates whether a shortcut needs to be recovered. This flag is applicable when
     * user wants to restore deleted shortcut.
     */
    public static final String EXTRA_SHORTCUT_RECOVERY_MODE = "recovery_mode";

    /**
     * Variable for holding preset list size eighteen.
     */
    public static final int PRESET_LIST_SIZE_NINETEEN = 19;

    /**
     * Constant for keeping the tune button click interval time.
     */
    public static final int SXM_DIRECT_TUNE_BUTTON_CLICK_INTERVAL = 500;

    /**
     * Constant for keeping the sxm nowplay background update delay.
     */
    public static final int SXM_NOWPLAY_BACKGROUND_DELAY = 1000;

    /**
     * Constant for keeping the sxm set current fragment delay for category fragment.
     */
    public static final int SXM_SET_CATE_FRAG_DELAY = 200;

    /**
     * @brief  MediaConstants constructor.
     */
    private MediaConstants() {

    }

    /**
     * Index of media widget view pages.
     */
    public @interface WidgetPage {
        int PAGE_NOWPLAY = 0;
        int PAGE_SOURCE = 1;
    }

    /**
     * Index of media view pages.
     */
    public @interface TabIndex {
        int INVALID = -1;
        int SOURCE = 0;
        int PLAYING = 1;
        int BROWSE = 2;
        int SETTINGS = 3;
    }

    /**
     * Index of Manage button click page.
     */
    public @interface ManageBtnClick {
        int ARTIST = 2;
        int SPORTS = 1;
    }

    /**
     * Media service events.
     */
    public @interface ServiceEvent {
        int AIDL_NOTIFY_BIND_STATUS                                     = 0;
        int AIDL_NOTIFY_SOURCE_STATE_CHANGE                             = 1;
        int AIDL_NOTIFY_TRACK_CHANGE                                    = 2;
        int AIDL_NOTIFY_PLAY_STATUS                                     = 3;
        int AIDL_NOTIFY_SEEK_CHANGE                                     = 4;
        int AIDL_NOTIFY_DEVICE_CONNECT                                  = 5;
        int AIDL_NOTIFY_FILE_ERROR                                      = 6;
        int AIDL_NOTIFY_CHANGE_WAVE_BAND                                = 7;
        int AIDL_NOTIFY_RADIO_METADATA                                  = 8;
        int AIDL_NOTIFY_STATION_CHANGE                                  = 9;
        int AIDL_NOTIFY_FAVORITE_CHANGE                                 = 10;
        int AIDL_NOTIFY_SHUFFLE_STATUS                                  = 11;
        int AIDL_NOTIFY_REPEAT_STATUS                                   = 12;
        int AIDL_NOTIFY_INDEXING_STATUS                                 = 13;
        int AIDL_NOTIFY_SIRIUSXM_METADATA                               = 14;
        int AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE                         = 15;
        int AIDL_NOTIFY_TUNE_STATUS                                     = 16;
        int AIDL_NOTIFY_BALANCE_FADE_CHANGE                             = 17;
        int AIDL_NOTIFY_SCAN_PROGRESS                                   = 18;
        int AIDL_NOTIFY_SCAN_COMPLETE                                   = 19;
        int AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST                       = 20;
        int AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE              = 21;
        int AIDL_NOTIFY_RADIO_PRESET_CHANGE                             = 22;
        int AIDL_NOTIFY_RADIO_PRESET_DELETE                             = 23;
        int AIDL_NOTIFY_TUNE_COMPLETE                                   = 24;
        int AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE                    = 25;
        int AIDL_NOTIFY_SURROUND_SOUND_SETTINGS                         = 26;
        int AIDL_NOTIFY_AUTO_PLAY_STATUS                                = 27;
        int AIDL_NOTIFY_AUTO_RADIO_STATUS                               = 28;
        int AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS                      = 29;
        int AIDL_NOTIFY_AUX_VOLUME_SETTINGS                             = 30;
        int AIDL_NOTIFY_EQUALIZER_SETTINGS                              = 31;
        int AIDL_NOTIFY_SIRIUSXM_CHANNEL_INDEX                          = 32;
        int AIDL_NOTIFY_TUNE_SCAN_CONTINUE                              = 33;
        int AIDL_NOTIFY_TUNE_SCAN_COMPLETE                              = 34;
        int AIDL_NOTIFY_CATEGORY_LIST_ITEMS                             = 35;
        int AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE_RESULT       = 36;
        int AIDL_NOTIFY_UPDATE_STATION_LIST                             = 37;
        int AIDL_NOTIFY_RADIO_SEEK_COMPLETE                             = 38;
        int AIDL_NOTIFY_TUNE_KNOB_BROWSE_ENTER                          = 39;
        int AIDL_NOTIFY_TUNE_KNOB_SCROLL_LEFT                           = 40;
        int AIDL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT                          = 41;
        int AIDL_NOTIFY_COVER_ART_PATH                                  = 42;
        int AIDL_NOTIFY_RADIO_ACTIVE_CHANGED                            = 43;
        int AIDL_NOTIFY_SERVICE_READY                                   = 44;
        int AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE                         = 45;
        int AIDL_NOTIFY_AUDIO_STATE_CHANGED                             = 46;
        int AIDL_NOTIFY_CANCEL_STATION_SCAN                             = 47;
        int AIDL_NOTIFY_PRESET_ADVANCE_PRESSED                          = 48;
        int AIDL_NOTIFY_PROJECTION_DEVICES                              = 49;
        int AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS                 = 50;
        int AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE                            = 51;
        int AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE                         = 52;
        int AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS                        = 53;
        int AIDL_NOTIFY_VOLUME_MUTE_STATE                               = 54;
        int AIDL_NOTIFY_CHANNEL_INFO_LIST                               = 55;
        int AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST                           = 56;
        int AIDL_NOTIFY_CATEGORY_LOGO_UPDATE                            = 57;
        int AIDL_NOTIFY_SUPER_CATEGORY_LIST                             = 58;
        int AIDL_NOTIFY_CATEGORY_LIST                                   = 59;
        int AIDL_NOTIFY_FILTERED_CHANNEL_LIST                           = 60;
        int AIDL_NOTIFY_SERVICE_STATE_READY                             = 61;
        int AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST                           = 62;
        int AIDL_NOTIFY_PLAY_STATE                                      = 63;
        int AIDL_NOTIFY_TUNE_REQUEST                                    = 64;
        int AIDL_NOTIFY_AUDIO_AVAILABILITY                              = 65;
        int AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST                   = 66;
        int AIDL_NOTIFY_FOR_YOU_LIST                                    = 67;
        int AIDL_NOTIFY_CATEGORY_INFO_LIST                              = 68;
        int AIDL_NOTIFY_ARTIST_AND_SONG_NOTIFICATION                    = 69;
        int AIDL_NOTIFY_RADIO_ANNOUNCEMENT                              = 70;
        int AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST                       = 71;
        int AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST                        = 72;
        int AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST                      = 73;
        int AIDL_NOTIFY_TUNE_START                                      = 74;
        int AIDL_NOTIFY_FAMILY_SAFE                                     = 75;
        int AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT                       = 76;
        int AIDL_NOTIFY_SPORTS_TEAM_DETAILS                             = 77;
        int AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER                   = 78;
        int AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE                    = 79;
        int AIDL_NOTIFY_SXM_NOTIFICATION                                = 80;
        int AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT                     = 81;
        int AIDL_NOTIFY_FAILED_STATION_FETCHING                         = 82;
        int AIDL_NOTIFY_PRESET_ACCOUNT_CHANGED                          = 83;
        int AIDL_NOTIFY_PRESET_SXM_CHANGED                              = 84;
        int AIDL_NOTIFY_STATION_LOGO_CHANGE                             = 85;
        int AIDL_NOTIFY_ALBUM_ART_CHANGE                                = 86;
        int AIDL_NOTIFY_REQUEST_ALBUM_ART                               = 87;
        int AIDL_NOTIFY_SIRIUSXM_ALL_NOTIFICATIONS                      = 88;
        int AIDL_NOTIFY_ARTIST_NOTIFICATION_STATUS                      = 89;
        int AIDL_NOTIFY_SPORTS_NOTIFICATION_STATUS                      = 90;
        int AIDL_NOTIFY_CAMERA_STATE                                    = 91;
        int AIDL_NOTIFY_VOLUME_CHANGE_STATE                             = 92;
        int AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT                      = 93;
        int AIDL_NOTIFY_CHANNEL_NOT_AVAILABLE                           = 94;
        int AIDL_NOTIFY_CUSTOMER_SUPPORT_WEB_ADDRESS                    = 95;
        int AIDL_NOTIFY_CALL_STATUS_CHANGED                             = 96;
        int AIDL_NOTIFY_BT_PROFILE_CHANGED                              = 97;
        int AIDL_NOTIFY_SIRIUSXM_PRESET_LIST                            = 98;
        int AIDL_NOTIFY_PRESET_GAME_EVENT_INFO                          = 99;
        int AIDL_NOTIFY_SCREEN_ON_OFF                                   = 100;
        int AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE                      = 103;
        int AIDL_NOTIFY_LIVE_PROGRESS_CHANGE                            = 105;
        int AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES                       = 106;
        int AIDL_NOTIFY_ALL_VOLUME_LEVEL                                = 107;
        int AIDL_NOTIFY_START_ANNOUNCEMENT                              = 108;
        int AIDL_NOTIFY_ADD_PENDING_ANNOUNCEMENT                        = 109;
        int AIDL_NOTIFY_END_ANNOUNCEMENT                                = 110;
        int AIDL_NOTIFY_END_PENDING_ANNOUNCEMENT                        = 111;
        int AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA                       = 112;
        int AIDL_NOTIFY_LOUDNESS_STATUS                                 = 113;
        int AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE                           = 114;
        int AIDL_NOTIFY_LIVE_SPORTS_CHANGE                              = 115;
        int AIDL_NOTIFY_SXM_LOGO_CHANGE                                 = 116;
        int AIDL_NOTIFY_TOP_ACTIVITY_CHANGE                             = 117;
        int AIDL_NOTIFY_ANNOUNCEMENT_DISABLED                           = 118;
        int AIDL_NOTIFY_PLAYING_LIST_CHANGED                            = 119;
        int AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE                         = 120;
        int AIDL_NOTIFY_UPDATE_TA_ICON                                  = 121;
        int AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_UP                    = 122;
        int AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_DOWN                  = 123;
        int AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE                          = 124;
        int AIDL_NOTIFY_SXM_DIRECT_TUNE_LOGO_CHANGE                     = 125;
        int AIDL_NOTIFY_UPDATE_LOWEST_PRESET                            = 126;
        int AIDL_NOTIFY_SXM_RIGHT_PRESSED                               = 127;
        int AIDL_NOTIFY_SXM_LEFT_PRESSED                                = 128;
        int AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED                         = 129;
        int AIDL_NOTIFY_SXM_NOTIFY_SPORTS_TEAM_STATUS                   = 130;
        int AIDL_NOTIFY_ANNOUNCEMENT_STATUS_BAR                         = 131;
        int AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY                    = 132;
        int AIDL_NOTIFY_EMERGENCY_CALL_STATUS                           = 133;
        int AIDL_NOTIFY_SPORTS_BANNER_LIST                              = 134;
        int AIDL_NOTIFY_A2DP_STATUS_CHANGE                              = 135;
        int AIDL_NOTIFY_PRESET_BUTTON_PRESSED                           = 136;
        int AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT                 = 137;
        int AIDL_NOTIFY_ALL_INBOX_MESSAGES                              = 138;
        int AIDL_NOTIFY_VOLUME_POPUP_DATA                               = 139;
        int AIDL_NOTIFY_PLAY_HEAD_CONTROL                               = 140;
        int AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE                        = 141;
        int AIDL_NOTIFY_EPG_LIST_UPDATE                                 = 142;
        int AIDL_NOTIFY_TIME_FORMAT_CHANGE                              = 143;
        int AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN                      = 144;
        int AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP               = 145;
        int AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE                     = 146;
        int AIDL_NOTIFY_DAB_PRESENCE_CHANGED                            = 147;
        int AIDL_NOTIFY_AF_STATUS_CHANGED                               = 148;
        int AIDL_NOTIFY_RELATED_LIST_API_ERROR                          = 149;
        int AIDL_NOTIFY_BACK_BUTTON_EVENT                               = 150;
        int AIDL_NOTIFY_SCREEN_OFF                                      = 151;
        int AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT                             = 152;
        int AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE                      = 153;
        int AIDL_NOTIFY_FAULT_EVENT                                     = 154;
        int AIDL_NOTIFY_LOCALE_CHANGE                                   = 155;
        int AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE                         = 156;
        int AIDL_NOTIFY_KEYSENSE_POPUP                                  = 157;
        int AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS                      = 158;
        int AIDL_NOTIFY_TUNE_STARTED_EVENT                              = 159;
        int AIDL_NOTIFY_AUTH_STATE_CHANGED                              = 160;
        int AIDL_NOTIFY_ALEXA_PRESENCE_CHANGED                          = 161;
        int AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGED                   = 162;
        int AIDL_NOTIFY_TUNE_CALLED                                     = 163;
        int AIDL_NOTIFY_MSP_LOGO_PATH                                   = 164;
        int AIDL_NOTIFY_CONTROLLER_CHANGED                              = 165;
        int AIDL_NOTIFY_THUMB_DOWN_STATE                                = 166;
        int AIDL_NOTIFY_THUMB_UP_STATE                                  = 167;
        int AIDL_NOTIFY_CONFIGURATION_CHANGE                            = 168;
        int AIDL_NOTIFY_STATUS_BAR_UPDATE                               = 169;
        int AIDL_NOTIFY_PROFILE_SWITCH                                  = 170;
    }

    /**
     * Media async request Id.
     */
    public @interface MediaRequest {
        int HMI_REQUEST_SWITCH_SOURCE = 0;
        int HMI_REQUEST_PLAY = 1;
        int HMI_REQUEST_PAUSE = 2;
        int HMI_REQUEST_SKIP = 3;
        int HMI_REQUEST_SEEK_MEDIA = 4;
        int HMI_REQUEST_SET_SHUFFLE = 5;
        int HMI_REQUEST_SET_REPEAT = 6;
        int HMI_REQUEST_SET_SOURCE_ITEMS = 7;
        int HMI_REQUEST_SET_FAVOURITE_ITEMS = 8;
        int HMI_REQUEST_JUMP_TO_POSITION = 9;
        int HMI_REQUEST_SET_BALANCE_FADE = 10;
        int HMI_REQUEST_AUTO_PLAY_SETTINGS = 11;
        int HMI_REQUEST_AUTO_RADIO_ON_SETTINGS = 12;
        int HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS = 13;
        int HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS = 14;
        int HMI_REQUEST_SURROUND_SOUND_SETTINGS = 15;
        int HMI_REQUEST_AUX_VOLUME_OFFSET = 16;
        int HMI_REQUEST_EQUALIZER_BASS = 17;
        int HMI_REQUEST_EQUALIZER_MIDDLE = 18;
        int HMI_REQUEST_EQUALIZER_TREBLE = 19;
        int HMI_REQUEST_BROWSE_LIST_ITEMS = 20;
        int HMI_REQUEST_PLAY_USING_CONTEXT = 21;
        int HMI_REQUEST_FOLDER_LIST_ITEMS = 22;
        int HMI_REQUEST_PROJECTION_VIEW = 23;
        int HMI_REQUEST_TRACK_LIST_ITEMS = 24;
        int HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM = 25;
        int HMI_REQUEST_SHOW_PROJECTION = 26;
        int HMI_REQUEST_GET_ALL_VOLUME_LEVEL = 27;
        int HMI_REQUEST_SET_VOLUME_LEVEL = 28;
        int HMI_REQUEST_LOUDNESS_ON_SETTINGS = 29;
        int HMI_REQUEST_PLAY_WITH_PRESS_ACTION = 30;
        int HMI_REQUEST_PAUSE_WITH_PRESS_ACTION = 31;
        int HMI_REQUEST_NEXT_WITH_PRESS_ACTION = 32;
        int HMI_REQUEST_PREVIOUS_WITH_PRESS_ACTION = 33;
        int HMI_REQUEST_SET_SHUFFLE_WITH_PRESS_ACTION = 34;
        int HMI_REQUEST_SET_REPEAT_WITH_PRESS_ACTION = 35;
        int HMI_REQUEST_SET_SEARCH_ACTION = 36;
        int HMI_REQUEST_SXM_MANAGE_NOTIFICATION = 37;
        int HMI_REQUEST_EXIT_BROWSE_ON_TRACK_PLAY = 38;
        int HMI_REQUEST_REWIND_FORWARD_SKIP = 39;
        int HMI_REQUEST_ADD_SHORTCUT = 40;
        int HMI_REQUEST_REMOVE_SHORTCUT = 41;
        int HMI_REQUEST_CHANGE_AUDIO_SOURCE = 42;
        int HMI_REQUEST_SHOW_EMERGENCY_CALL_POPUP = 43;
        int HMI_REQUEST_PLAY_CONF_TONE = 44;
        int HMI_REQUEST_SHOW_KS_POPUP = 45;
        int HMI_REQUEST_SET_THUMB_UP = 46;
        int HMI_REQUEST_SET_THUMB_DOWN = 47;
        int HMI_REQUEST_GET_STARTED = 48;
        int HMI_REQUEST_ALEXA_SESSION = 49;
    }

    /**
     * Media favorite bar index.
     */
    public @interface FavoriteBarIndex {
        int ZERO = 0;
        int ONE  = 1;
        int TWO  = 2;
        int THREE = 3;
    }

    /**
     * Setting List Category ids
     */
    public @interface SettingsCategoryId {
        int SETTINGS_LIST               = 0;
        int BALANCE_FADE                = 1;
        int EQUALIZER                   = 2;
        int SPEED_ADJUSTED_VOLUME       = 3;
        int SURROUND_SOUND              = 4;
        int AUX_VOLUME_OFFSET           = 5;
        int AUTO_PLAY                   = 6;
        int RADIO_OFF_WITH_DOOR         = 7;
        int AUTO_ON_RADIO               = 8;
        int SIRIUSXM_SETTINGS           = 9;
        int RADIO_SETTINGS              = 10;
        int LOUDNESS                    = 11;
        int VOLUME_ADJUSTMENT           = 12;
    }

    /**
     * Setting List Item state.
     */
    public @interface SettingsListState {
        int DISABLED    = 0;
        int ENABLED     = 1;
        int HIDE        = 2;
    }

    /**
     * Key event to identify touch or release action.
     */
    public @interface KeyEvents {
        int DOWN_EVENT      = 0;
        int UP_EVENT        = 1;
    }

    /**
     * All siriusxm seek direction constants will be added here.
     */
    public @interface SeekDirection {
        int SEEK_CURRENT = 0;
        int SEEK_NEXT = 1;
        int SEEK_PREVIOUS = 2;
    }

    /**
     * All siriusxm contextual banner types.
     */
    public @interface ContextualBannerType {
        int NO_BANNER = 0;
        int UPGRADE_BANNER = 1;
        int SUBSCRIBE_BANNER = 2;
        int TRYME_BANNER = 3;
    }

    /**
     * Radio Am/Fm async request Id.
     */
    public @interface RadioHmiRequest {
        int CHANGE_WAVE_BAND = 0;
        int TUNE_SCAN = 1;
        int CANCEL_TUNE_SCAN = 2;
        int STOP_TUNE_SCAN = 3;
        int SEEK = 4;
        int STEP = 5;
        int TUNE_FREQUENCY = 6;
        int REQUEST_SCAN_STATION_LIST = 7;
        int CHANGE_RADIO_MUTE = 8;
        int PLAY_CONF_TUNE = 9;
        int REQUEST_GET_STATION_LIST = 10;
        int SET_PRESET_HIGHLIGHT = 11;
        int SKIP_STATION = 12;
    }

    /**
     * Radio Am/Fm audio mute state.
     */
    public @interface RadioMuteState {
        int MUTE_OFF = 0;
        int MUTE_ON = 1;
        int MUTE_TOGGLE = 2;
    }

    /**
     * Radio Am/Fm confirmation tone types.
     */
    public @interface ConfirmationTones {
        int CONFIRMATION_TONE_ZERO = 0;
        int CONFIRMATION_TONE_ONE = 1;
        int CONFIRMATION_TONE_TWO = 2;
    }

    /**
     * All keyboard type constants.
     */
    public @interface MediaKeyboardType {
        int INVALID_KEYBOARD = -1;
        int ABC_KEYBOARD = 0;
        int SEARCH_KEYBOARD = 1;
    }

    /**
     * Currently selected fragments tag.
     */
    public @interface FragmentsTag {
        int DEFAULT_FRAGMENT = 0;
        int PLAYING_FRAGMENT = 1;
        int BROWSE_FRAGMENT = 2;
        int DIRECT_TUNE_FRAGMENT = 3;
        int SOURCE_FRAGMENT = 4;
        int SETTINGS_FRAGMENT = 5;
        int SCAN_FRAGMENT = 6;
        int PRESET_FRAGMENT = 7;
        int PRESET_POPUP_DIALOG_FRAGMENT = 8;
        int TRACK_LIST_POPUP_DIALOG_FRAGMENT = 9;
        int GENRE_FRAGMENT = 10;
        int GENRE_CHILD_FRAGMENT = 11;
        int ENSEMBLE_FRAGMENT = 12;
        int ENSEMBLE_CHILD_FRAGMENT = 13;
        int REFRESH_LIST_FRAGMENT = 14;
        int DAB_SETTINGS_FRAGMENT = 15;
        int TUNE_CONTROL_FRAGMENT = 15;
        int SXM_DIRECT_TUNE_FRAGMENT = 16;
        int SUPER_CATEGORY_FRAGMENT = 17;
        int CATEGORY_FRAGMENT = 18;
        int SUB_CATEGORY_FRAGMENT = 19;
        int SXM_LINEAR_TUNER_FRAGMENT = 20;
        int SXM_SETTTING_LIST = 21;
        int SXM_NOTIFICATION_FRAGMENT = 22;
        int SXM_MANAGE_ARTIST_SONG_NOTIFICATION = 23;
        int SXM_SPORTS_NOTIFICATION_FRAGMENT = 24;
        int SXM_SPORTS_LEAGUE_FRAGMENT = 25;
        int SXM_SPORTS_TEAM_FRAGMENT = 26;
        int WIDGET_SOURCE_FRAGMENT = 27;
        int WIDGET_PLAYING_FRAGMENT = 28;
        int SXM_FORYOU_FRAGMENT = 29;
        int SXM_LIVESPORTS_FRAGMENT = 30;
        int SXM_HELPSUPPORT_FRAGMENT = 31;
        int PRESET_POPUP_PAGER_DIALOG_FRAGMENT = 32;
        int SXM_RELATED_FRAGMENT = 33;
    }

    /**
     * Active App status tag.
     */
    public @interface ActiveTag {
        int INACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Radio mixed preset scroll positions.
     */
    public @interface RadioPresetPositions {
        int SCROLL_POS_FOUR = 4;
        int SCROLL_POS_EIGHT = 8;
        int SCROLL_POS_SEVEN = 7;
        int SCROLL_POS_TWELVE = 12;
        int SCROLL_POS_FIFTEEN = 15;
        int SCROLL_POS_SIXTHEEN = 16;
        int SCROLL_POS_NINETEEN = 19;
        int SCROLL_POS_TWENTY = 20;
        int SCROLL_POS_TWENTY_THREE = 23;
        int SCROLL_POS_TWENTY_FOUR = 24;
        int SCROLL_POS_TWENTY_SEVEN = 27;
        int SCROLL_POS_THIRTY_ONE = 31;
        int SCROLL_POS_THIRTY_FIVE = 35;
        int SCROLL_POS_FIVE = 5;
        int SCROLL_POS_THIRTY_THREE = 33;
        int SCROLL_POS_TWENTY_EIGHT = 28;
        int SCROLL_POS_EIGHTEEN = 18;
        int SCROLL_POS_THIRTEEN = 13;
        int VISIBLE_COUNT_FIVE = 5;
        int VISIBLE_COUNT_TEN = 10;
        int VISIBLE_COUNT_FIFTEEN = 15;
        int VISIBLE_COUNT_TWENTY = 20;
        int VISIBLE_COUNT_TWENTY_FIVE = 25;
        int VISIBLE_COUNT_THIRTY = 30;
    }

    /**
     * MediaHMI application types.
     */
    public @interface ApplicationType {
        int MEDIA_HMI = 1;
        int MEDIA_WIDGET = 2;
    }

    /**
     * MediaHMI Popup Status .
     */
    public @interface PopupStatus {
        int VOLUME_POPUP_INACTIVE = 0;
        int VOLUME_POPUP_ACTIVE = 1;
        int EXPANDED_VOLUME_POPUP_ACTIVE = 2;
    }

    /**
     * Setting List Item state.
     */
    public @interface BrowseListItemState {
        int DISABLED    = 0;
        int ENABLED     = 1;
    }

    /**
     * Time format types.
     */
    public @interface TimeFormat {
        int TIME_FORMAT_12 = 0;
        int TIME_FORMAT_24 = 1;
    }

    /**
     * Application Color constants
     */
    public @interface ColorConst {
        String COLOR_AVAILABLE = "color_available";
        String COLORBACKGROUND = "colorBackground";
        String COLOR_BACKGROUND_LIGHT = "color_background_light";
        String COLOR_BACKGROUND_MENU = "color_background_menu";
        String COLOR_BACKGROUND_PRIMARY = "color_background_primary";
        String COLOR_BACKGROUND_PRIMARY_SCREEN = "color_background_primary_screen";
        String COLOR_BACKGROUND_SECONDARY = "color_background_secondary";
        String COLOR_BACKGROUND_SECONDARY_SCREEN_85 = "color_background_secondary_screen_85";
        String COLOR_BACKGROUND_SECONDARY_SCREEN_60 = "color_background_secondary_screen_60";
        String COLOR_BACKGROUND_STATUSBAR = "color_background_statusbar";
        String COLOR_COMFORT_COOL = "color_comfort_cool";
        String COLOR_BASE = "color_base";
        String COLOR_DISABLED = "color_disabled";
        String COLOR_DIVIDER = "color_divider";
        String COLOR_SELECTED = "color_selected";
        String COLOR_SELECTED_SCREEN_60 = "color_selected_screen_60";
        String COLOR_TRANSPARENT = "color_transparent";
        String COLOR_SILVER  = "color_silver";
    }

    /**
     * Application drawable constants.
     */
    public @interface DrawableConst {
        String APPS_MAIN_BG = "apps_main_bg";
        String BG_AUX = "bg_aux";
        String BG_WIDGET_AUX = "bg_widget_aux";
        String IC_ALBUM_64 = "ic_album_64";
        String IC_ANDROID_AUTO_64 = "ic_android_auto_64";
        String IC_ARROW_RIGHT_40 = "ic_arrow_right_40";
        String IC_ARROW_RIGHT_56 = "ic_arrow_right_56";
        String IC_ARROW_RIGHT_64 = "ic_arrow_right_64";
        String IC_AUXILIARY_64 = "ic_auxiliary_64";
        String IC_BLUETOOTH_64 = "ic_bluetooth_64";
        String IC_CARPLAY_64 = "ic_carplay_64";
        String IC_CARPLAY_ACTIVE_64 = "ic_carplay_active_64";
        String IC_EMPTY_64 = "ic_empty_64";
        String IC_EQUALIZER_SEEK_THUMB = "ic_equalizer_seek_thumb";
        String IC_FOLDER_64 = "ic_folder_64";
        String IC_FORWARD_80 = "ic_forward_80";
        String IC_FORWARD_DISABLED_80 = "ic_forward_disabled_80";
        String IC_FORWARD_SELECTED_80 = "ic_forward_selected_80";
        String IC_FORWARD_SELECTOR_80 = "ic_forward_selector_80";
        String IC_FULLSCREEN_64 = "ic_fullscreen_64";
        String IC_GENRE_64 = "ic_genre_64";
        String IC_INFO_40 = "ic_info_40";
        String IC_INFO_56 = "ic_info_56";
        String IC_INFO_DISABLED_40 = "ic_info_disabled_40";
        String IC_MEDIA_ANDRIOD_AUTO_COVER_IMG = "ic_media_andriod_auto_cover_img";
        String IC_MEDIA_AUXILIARY_COVER_IMG = "ic_media_auxiliary_cover_img";
        String IC_MEDIA_BACKGROUND_COVER = "ic_media_background_cover";
        String IC_MEDIA_BLUETOOTH_COVER_IMG = "ic_media_bluetooth_cover_img";
        String IC_MEDIA_CAR_PLAY_COVER_IMG = "ic_media_car_play_cover_img";
        String IC_MEDIA_CURSOR_UNDERSCORE = "ic_media_cursor_underscore";
        String IC_MEDIA_FAVORITE_BORDER = "ic_media_favorite_border";
        String IC_MEDIA_FAVORITE_DASHED_BORDER = "ic_media_favorite_dashed_border";
        String IC_MEDIA_USB_COVER_IMG = "ic_media_usb_cover_img";
        String IC_PAUSE_80 = "ic_pause_80";
        String IC_PLAY_40 = "ic_play_40";
        String IC_PLAY_64 = "ic_play_64";
        String IC_PLAY_80 = "ic_play_80";
        String IC_PLAY_ALBUM_ART_100 = "ic_play_album_art_100";
        String IC_PLAY_DISABLED_40 = "ic_play_disabled_40";
        String IC_PLAY_DISABLED_80 = "ic_play_disabled_80";
        String IC_PLAYLIST_64 = "ic_playlist_64";
        String IC_PLAY_SELECTED_40 = "ic_play_selected_40";
        String IC_PREVIOUS_DISABLED_80 = "ic_previous_disabled_80";
        String IC_PREVIOUS_SELECTED_80 = "ic_previous_selected_80";
        String IC_PREVIOUS_SELECTOR_80 = "ic_previous_selector_80";
        String IC_PROFILE_64 = "ic_profile_64";
        String IC_RADIO_AM_64 = "ic_radio_am_64";
        String IC_RADIO_FM_64 = "ic_radio_fm_64";
        String IC_REPEAT_1_80 = "ic_repeat_1_80";
        String IC_REPEAT_ALL_80 = "ic_repeat_all_80";
        String IC_REPEAT_DISABLED_80 = "ic_repeat_disabled_80";
        String IC_REPEAT_NONE_80 = "ic_repeat_none_80";
        String IC_SHUFFLE_DISABLED_80 = "ic_shuffle_disabled_80";
        String IC_SHUFFLE_SELECTED_80 = "ic_shuffle_selected_80";
        String IC_SHUFFLE_SELECTOR_80 = "ic_shuffle_selector_80";
        String IC_SIRIUS_XM_64 = "ic_sirius_xm_64";
        String IC_SONG_64 = "ic_song_64";
        String IC_SPEAKER_OFF_WHITE_64 = "ic_speaker_off_white_64";
        String IC_USB_64 = "ic_usb_64";
        String ITEM_MUSIC = "item_music";
        String MEDIA_PAY_CONTROL_SEEK_BAR = "media_pay_control_seek_bar";
        String MEDIA_WIDGET_PAY_CONTROL_SEEK_BAR = "media_widget_pay_control_seek_bar";
        String SELECTER_LIST_ITEM = "selecter_list_item";
        String IC_AUDIOBOOK_64 = "ic_audiobook_64";
        String IC_PODCAST_64 = "ic_podcast_64";
        String IC_IPOD_64 = "ic_ipod_64";
        String IC_METADATA_IPOD_COVER_IMG = "ic_metadata_ipod_cover_img";
        String IC_MEDIA_IPOD_COVER_IMG = "ic_media_ipod_cover_img";
        String IC_MEDIA_PLAY_ALBUM_DISABLE_100 = "ic_play_album_art_disabled_100";
        String IC_MEDIA_PLAY_ALBUM_ENABLE_100 = "ic_play_album_art_100";
        String BACKGROUND_SECONDARY_SELECTOR = "background_secondary_selector";

    }

    /**
     * Dimension constant for text resources.
     */
    public @interface DimenConst {
        String TEXT_SIZE_35_PX = "text_size_35_px";
        String TEXT_SIZE_40_PX = "text_size_40_px";
        String TEXT_SIZE_50_PX = "text_size_50_px";
        String TEXT_SIZE_60_PX = "text_size_60_px";
        String TEXT_SIZE_75_PX = "text_size_75_px";
    }

    /**
     * Media HMI font constants.
     */
    public @interface FontConst {
        String FUTURAPTFORFCA_BK = "futuraptforfca_bk";
        String FUTURAPTFORFCA_BK_30 = "futuraptforfca_bk_30";
        String FUTURAPTFORFCA_DM = "futuraptforfca_dm";
        String FUTURAPTFORFCA_DM_30 = "futuraptforfca_dm_30";
        String FUTURAPTFORFCA_MD = "futuraptforfca_md";
        String FUTURAPTFORFCA_MD_30 = "futuraptforfca_md_30";
        String SLATEFORFCA_BK = "slateforfca_bk";
        String SLATEFORFCA_BK_30 = "slateforfca_bk_30";
        String SLATEFORFCA_CONDBK = "slateforfca_condbk";
        String SLATEFORFCA_CONDBK_30 = "slateforfca_condbk_30";
        String SLATEFORFCA_CONDLT = "slateforfca_condlt";
        String SLATEFORFCA_CONDLT_30 = "slateforfca_condlt_30";
        String SLATEFORFCA_CONDRG = "slateforfca_condrg";
        String SLATEFORFCA_CONDRG_30 = "slateforfca_condrg_30";
        String SLATEFORFCA_LT = "slateforfca_lt";
        String SLATEFORFCA_LT_30 = "slateforfca_lt_30";
        String SLATEFORFCA_RG = "slateforfca_rg";
        String SLATEFORFCA_RG_30 = "slateforfca_rg_30";
        String NOTIFICATION_TITLE = "notification_title";
        String FUTURABT_BOOK = "futurabt_book";
        String APPS_TAB_LABEL = "apps_tab_label";
    }

    /**
     * String resource constants.
     */
    public @interface StringConst {
        String MEDIA_USB_TEXTVIEW_SRC = "media_usb_textview_src";
        String RADIO_AMFM_TEXTVIEW_SRC_FM = "radio_amfm_textview_src_fm";
        String RADIO_AMFM_TEXTVIEW_SRC_AM = "radio_amfm_textview_src_am";
        String MEDIA_BT_TEXTVIEW_SRC_ONE = "media_bt_textview_src_one";
        String MEDIA_BT_TEXTVIEW_SRC_TWO = "media_bt_textview_src_two";
        String MEDIA_AUX_TEXTVIEW_SRC = "media_aux_textview_src";
        String MEDIA_TABVIEW_NAME_SOURCE = "media_tabview_name_source";
        String MEDIA_TABVIEW_NAME_PLAYING = "media_tabview_name_playing";
        String MEDIA_TABVIEW_NAME_BROWSE = "media_tabview_name_browse";
        String MEDIA_TABVIEW_NAME_SETTINGS = "media_tabview_name_settings";
        String MEDIA_TEXTVIEW_ERROR_NO_USB = "media_textview_error_no_usb";
        String MEDIA_TEXTVIEW_ERROR_NO_BT = "media_textview_error_no_bt";
        String MEDIA_TEXT_UNKNOWN_METADATA = "media_text_unknown_metadata";
        String MEDIA_TEXTVIEW_UNKNOWN_TRACK = "media_textview_unknown_track";
        String MEDIA_TEXTVIEW_LABEL_ARTIST_EXPANDED = "media_textview_label_artist_expanded";
        String MEDIA_TEXTVIEW_LABEL_TITLE_EXPANDED = "media_textview_label_title_expanded";
        String MEDIA_TEXTVIEW_LABEL_ALBUM_EXPANDED = "media_textview_label_album_expanded";
        String MEDIA_TEXTVIEW_LABEL_COMPOSER_EXPANDED = "media_textview_label_composer_expanded";
        String MEDIA_TEXTVIEW_LABEL_GENRE_EXPANDED = "media_textview_label_genre_expanded";
        String MEDIA_TEXTVIEW_LABEL_YEAR_EXPANDED = "media_textview_label_year_expanded";
        String MEDIA_USB_METADATA_SOURCE_NAME = "media_usb_metadata_source_name";
        String MEDIA_BT_TEXTVIEW_METADATA_SOURCE_NAME = "media_bt_textview_metadata_source_name";
        String MEDIA_AUX_TEXTVIEW_METADATA_SOURCE_NAME = "media_aux_textview_metadata_source_name";
        String MEDIA_AUX_TEXTVIEW_METADATA_SONG_NAME = "media_aux_textview_metadata_song_name";
        String MEDIA_AUX_TEXTVIEW_METADATA_ARTIST_NAME = "media_aux_textview_metadata_artist_name";
        String MEDIA_TEXTVIEW_READING_DEVICE = "media_textview_reading_device";
        String MEDIA_TEXTVIEW_NO_MEDIA_FILES = "media_textview_no_media_files";
        String MEDIA_TEXTVIEW_USB_ERROR = "media_textview_usb_error";
        String MEDIA_TEXTVIEW_DEVICE_ERROR = "media_textview_device_error";
        String MEDIA_TEXTVIEW_FILE_NOT_SUPPORTED = "media_textview_file_not_supported";
        String RADIO_AMFM_TEXTVIEW_SRC_FM_SHORT_NAME = "radio_amfm_textview_src_fm_short_name";
        String RADIO_AMFM_TEXTVIEW_SRC_AM_SHORT_NAME = "radio_amfm_textview_src_am_short_name";
        String MEDIA_AUX_TEXTVIEW_SRC_SHORT_NAME = "media_aux_textview_src_short_name";
        String MEDIA_TEXTVIEW_FAV_INFO_TEXT = "media_textview_fav_info_text";
        String MEDIA_TEXTVIEW_FAV_BAR_HIDE_TEXT = "media_textview_fav_bar_hide_text";
        String MEDIA_TEXTVIEW_FAV_BAR_SHOW_TEXT = "media_textview_fav_bar_show_text";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_TRACKS = "media_textview_browse_category_tracks";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_SONGS = "media_textview_browse_category_songs";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_ARTIST = "media_textview_browse_category_artist";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_ALBUM = "media_textview_browse_category_album";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_GENRE = "media_textview_browse_category_genre";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_FOLDER = "media_textview_browse_category_folder";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_PLAYLIST = "media_textview_browse_category_playlist";
        String MEDIA_LIST_TEXT_SETTING_LIST_ITEM_BAL_FAD = "media_list_text_setting_list_item_bal_fad";
        String MEDIA_LIST_TEXT_SETTING_LIST_ITEM_EQUALIZER = "media_list_text_setting_list_item_equalizer";
        String MEDIA_LIST_TEXT_SETTING_LIST_ITEM_SPD_ADJ_VOL = "media_list_text_setting_list_item_spd_adj_vol";
        String MEDIA_LIST_TEXT_SETTING_LIST_ITEM_SURR_SOUND = "media_list_text_setting_list_item_surr_sound";
        String MEDIA_LIST_TEXT_SETTING_LIST_ITEM_AUX_VOL_OFFSET = "media_list_text_setting_list_item_aux_vol_offset";
        String MEDIA_LIST_TEXT_SETTING_LIST_ITEM_AUTO_PLAY = "media_list_text_setting_list_item_auto_play";
        String RADIO_AMFM_TEXTVIEW_TEXT_SETTING_LIST_ITEM_RADIO_OFF_WITH_DOOR =
                "radio_amfm_textview_text_setting_list_item_radio_off_with_door";
        String MEDIA_LIST_TEXT_SETTING_LIST_ITEM_AUTO_ON_RADIO = "media_list_text_setting_list_item_auto_on_radio";
        String MEDIA_TEXTVIEW_SPEED_ADJUSTED_VOL_TEXT = "media_textview_speed_adjusted_vol_text";
        String MEDIA_TEXTVIEW_SPEED_ADJUSTED_VOL_OFF = "media_textview_speed_adjusted_vol_off";
        String MEDIA_TEXTVIEW_SPEED_ADJUSTED_VOL_ONE = "media_textview_speed_adjusted_vol_one";
        String MEDIA_TEXTVIEW_SPEED_ADJUSTED_VOL_TWO = "media_textview_speed_adjusted_vol_two";
        String MEDIA_TEXTVIEW_SPEED_ADJUSTED_VOL_THREE = "media_textview_speed_adjusted_vol_three";
        String MEDIA_TEXTVIEW_SURROUND_SOUND_MODE_TEXT = "media_textview_surround_sound_mode_text";
        String MEDIA_TEXTVIEW_SURROUND_SOUND_ON_TEXT = "media_textview_surround_sound_on_text";
        String MEDIA_TEXTVIEW_SURROUND_SOUND_OFF_TEXT = "media_textview_surround_sound_off_text";
        String MEDIA_TEXTVIEW_AUTOPLAY_ON_TEXT = "media_textview_autoplay_on_text";
        String MEDIA_TEXTVIEW_AUTOPLAY_OFF_TEXT = "media_textview_autoplay_off_text";
        String MEDIA_TEXTVIEW_AUTOPLAY_RECALL_TEXT = "media_textview_autoplay_recall_text";
        String MEDIA_USB_TEXTVIEW_AUTOPLAY_TEXT = "media_usb_textview_autoplay_text";
        String RADIO_AMFM_TEXTVIEW_AUTO_RADIO_BUTTON_ON_TEXT = "radio_amfm_textview_auto_radio_button_on_text";
        String RADIO_AMFM_TEXTVIEW_AUTO_RADIO_BUTTON_OFF_TEXT = "radio_amfm_textview_auto_radio_button_off_text";
        String RADIO_AMFM_TEXTVIEW_AUTO_RADIO_BUTTON_RECALL_TEXT = "radio_amfm_textview_auto_radio_button_recall_text";
        String RADIO_AMFM_TEXTVIEW_AUTO_RADIO_ON_TEXT = "radio_amfm_textview_auto_radio_on_text";
        String RADIO_AMFM_TEXTVIEW_RADIO_OFF_WITH_DOOR_BUTTON_ON_TEXT =
                "radio_amfm_textview_radio_off_with_door_button_on_text";
        String RADIO_AMFM_TEXTVIEW_RADIO_OFF_WITH_DOOR_BUTTON_OFF_TEXT =
                "radio_amfm_textview_radio_off_with_door_button_off_text";
        String RADIO_AMFM_TEXTVIEW_RADIO_OFF_WITH_DOOR_TEXT = "radio_amfm_textview_radio_off_with_door_text";
        String MEDIA_AUX_TEXTVIEW_VOLUME_OFFSET_SHOW_TEXT = "media_aux_textview_volume_offset_show_text";
        String MEDIA_TEXTVIEW_BASS_TEXT = "media_textview_bass_text";
        String MEDIA_TEXTVIEW_MIDDLE_TEXT = "media_textview_middle_text";
        String MEDIA_TEXTVIEW_TREBLE_TEXT = "media_textview_treble_text";
        String MEDIA_TEXTVIEW_FRAGMENT_BALANCE_FADE_TITLE = "media_textview_fragment_balance_fade_title";
        String MEDIA_TEXTVIEW_BROWSE_LIST_NO_ITEMS = "media_textview_browse_list_no_items";
        String MEDIA_TEXTVIEW_BROWSE_LIST_ALL_SONGS = "media_textview_browse_list_all_songs";
        String MEDIA_TEXTVIEW_LIST_LOADING_TEXT = "media_textview_list_loading_text";
        String MEDIA_TEXTVIEW_TOTAL_SONG_COUNT = "media_textview_total_song_count";
        String MEDIA_TEXTVIEW_DUMMY_ARTIST_NAME_EXPANDED = "media_textview_dummy_artist_name_expanded";
        String MEDIA_TEXTVIEW_DUMMY_TITLE_NAME_EXPANDED = "media_textview_dummy_title_name_expanded";
        String MEDIA_TEXTVIEW_DUMMY_ALBUM_NAME_EXPANDED = "media_textview_dummy_album_name_expanded";
        String MEDIA_TEXTVIEW_DUMMY_COMPOSER_NAME_EXPANDED = "media_textview_dummy_composer_name_expanded";
        String MEDIA_TEXTVIEW_DUMMY_GENRE_NAME_EXPANDED = "media_textview_dummy_genre_name_expanded";
        String MEDIA_TEXTVIEW_DUMMY_YEAR_EXPANDED = "media_textview_dummy_year_expanded";
        String MEDIA_TEXTVIEW_DUMMY_START_SEEK_TIME = "media_textview_dummy_start_seek_time";
        String MEDIA_TEXTVIEW_DUMMY_STOP_SEEK_TIME = "media_textview_dummy_stop_seek_time";
        String HOME_SHORTCUT_MEDIA = "home_shortcut_media";
        String MEDIA_TEXTVIEW_FAV_DRAG_INFO_TEXT = "media_textview_fav_drag_info_text";
        String ALL_PRESET = "all_preset";
        String MEDIA_IPOD_TEXTVIEW_METADATA_SOURCE_NAME_ONE = "media_ipod_textview_metadata_source_name_one";
        String MEDIA_IPOD_TEXTVIEW_METADATA_SOURCE_NAME_TWO = "media_ipod_textview_metadata_source_name_two";
        String MEDIA_USB_TEXTVIEW_METADATA_SOURCE_NAME_ONE = "media_usb_textview_metadata_source_name_one";
        String MEDIA_USB_TEXTVIEW_METADATA_SOURCE_NAME_TWO = "media_usb_textview_metadata_source_name_two";
        String MEDIA_TEXTVIEW_UNKNOWN_ARTIST = "media_textview_unknown_artist";
        String MEDIA_TEXTVIEW_UNKNOWN_ALBUM = "media_textview_unknown_album";
        String MEDIA_TEXTVIEW_UNKNOWN_METADATA = "media_textview_unknown_metadata";
        String MEDIA_TEXT_POPUP_NO_BT_CONNECTED = "media_text_popup_no_bt_connected";
        String MEDIA_TEXT_POPUP_PAIR_BT = "media_text_popup_pair_bt";
        String MEDIA_TEXT_POPUP_YES = "media_text_popup_yes";
        String MEDIA_TEXT_POPUP_NO = "media_text_popup_no";
        String MEDIA_TEXT_POPUP_OK = "media_text_popup_ok";
        String MEDIA_TEXT_POPUP_DEFAULT_TITLE = "media_text_popup_default_title";
        String MEDIA_TEXT_POPUP_MESSAGE = "media_text_popup_message";
        String MEDIA_TEXT_POPUP_TITLE_BROWSE = "media_text_popup_title_browse";
        String MEDIA_TEXT_POPUP_BODY_BROWSE = "media_text_popup_body_browse";
        String MEDIA_TEXT_POPUP_BT_FUNCTION_NOT_AVAILABLE = "media_text_popup_bt_function_not_available";
        String MEDIA_TEXT_POPUP_VEHICLE_IN_MOTION = "media_text_popup_vehicle_in_motion";
        String MEDIA_TEXT_POPUP_VEHICLE_IN_MOTION_FUNCTION = "media_text_popup_vehicle_in_motion_function";
        String MEDIA_TEXT_POPUP_PLEASE_WAIT_TITLE_LOADING = "media_text_popup_please_wait_title_loading";
        String MEDIA_TEXT_POPUP_PLEASE_WAIT_TITLE_USB = "media_text_popup_please_wait_title_usb";
        String MEDIA_TEXT_POPUP_PLEASE_WAIT_TITLE_BT = "media_text_popup_please_wait_title_bt";
        String MEDIA_TEXT_POPUP_PLEASE_WAIT_TITLE_IPOD = "media_text_popup_please_wait_title_ipod";
        String MEDIA_TEXT_POPUP_PLEASE_WAIT_BODY = "media_text_popup_please_wait_body";
        String MEDIA_USB_TEXTVIEW_SRC_ONE = "media_usb_textview_src_one";
        String MEDIA_USB_TEXTVIEW_SRC_TWO = "media_usb_textview_src_two";
        String RADIO_AMFM_TEXTVIEW_SETTING_LIST_ITEM_RADIO_OFF_WITH_DOOR =
                "radio_amfm_textview_setting_list_item_radio_off_with_door";
        String MEDIA_TEXTVIEW_ABC_JUMP_TEXT = "media_textview_abc_jump_text";
        String MEDIA_USB_TEXTVIEW_MSG_CONNECT_DEVICE = "media_usb_textview_msg_connect_device";
        String MEDIA_AUX_TEXTVIEW_ERROR_NO_DEVICE = "media_aux_textview_error_no_device";
        String MEDIA_BT_TEXTVIEW_ERROR_NO_DEVICE = "media_bt_textview_error_no_device";
        String MEDIA_BT_TEXTVIEW_ERROR_PRESS_PLAY = "media_bt_textview_error_press_play";
        String TEXT_DEVICE_CONNECT_ERROR = "text_device_connect_error";
        String TEXT_STOP_STATE_ERROR = "text_stop_state_error";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_AUDIOBOOK = "media_textview_browse_category_audiobook";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_PODCAST = "media_textview_browse_category_podcast";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_MUSICRADIO = "media_textview_browse_category_musicradio";
        String MEDIA_TEXTVIEW_BROWSE_CATEGORY_COMPOSER = "media_textview_browse_category_composer";
        String MEDIA_TEXTVIEW_LIST_SORT_A_Z = "media_textview_list_sort_a_z";
        String MEDIA_TEXTVIEW_LIST_SORT_Z_A = "media_textview_list_sort_z_a";
        String MEDIA_TEXTVIEW_DEFAULT_SONG = "media_textview_default_song";
        String MEDIA_TEXTVIEW_FRAGMENT_AUTO_PLAY_TITLE = "media_textview_fragment_auto_play_title";
        String MEDIA_TEXTVIEW_FRAGMENT_EQUALIZER_TITLE = "media_textview_fragment_equalizer_title";
        String MEDIA_TABVIEW_NAME_PLAYING_SXM = "media_tabview_name_playing_sxm";
        String MEDIA_BT_TEXTVIEW_SRC_ONE_SHORT_NAME = "media_bt_textview_src_one_short_name";
        String RADIO_SXM_TEXTVIEW_SRC_SHORT_NAME = "radio_sxm_textview_src_short_name";
        String MEDIA_PROJECTION_BUTTON_CARPLAY = "media_projection_button_carplay";
        String MEDIA_PROJECTION_BUTTON_ANDROIDAUTO = "media_projection_button_androidauto";
        String MEDIA_STATUS_BAR_AUDIO_MUTED_TEXT = "media_status_bar_audio_muted_text";
        String MEDIA_STATUS_BAR_NO_DEVICE_TEXT = "media_status_bar_no_device_text";
        String MEDIA_TEXTVIEW_BT_AUDIO_NOT_AVAILABLE = "media_textview_bt_audio_not_available";
        String RADIO_SXM_TEXTVIEW_SRC = "radio_sxm_textview_src";
        String RADIO_DAB_ANTENNA_DISCONNECT_TEXT = "radio_dab_antenna_disconnect_text";
        String RADIO_ANNOUNCEMENT_FLAG_TA = "radio_textview_ta_flag";
        String RADIO_ANNOUNCEMENT_FLAG_TP = "radio_textview_tp_flag";
        String RADIO_DAB_FUNCTION_NOT_AVAILABLE = "media_textview_function_not_available";
        String MEDIA_TEXTVIEW_TITLE_SEARCH = "media_textview_title_search";
        String MEDIA_PROJECTION_BUTTON_ANDROID = "media_projection_button_android";
        String MEDIA_PROJECTION_BUTTON_CARLIFE = "media_projection_button_carlife";
    }

    /**
     * All popup type related constants.
     */
    @IntDef({MediaConstants.MediaPopupType.BUTTONLESS,
            MediaConstants.MediaPopupType.ONE_BUTTON,
            MediaConstants.MediaPopupType.TWO_BUTTON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaPopupType {
        int BUTTONLESS = 0;
        int ONE_BUTTON = 1;
        int TWO_BUTTON = 2;
        int SOURCE_POPUP = 3;
        int INFO_POPUP = 4;
        int BUTTON_LESS_WITH_IMG_POPUP = 5;
    }

    /**
     * All popup priority related MediaConstants.
     */
    @IntDef({MediaConstants.MediaPriority.CATEGORY_2,
            MediaConstants.MediaPriority.CATEGORY_3})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaPriority {
        int CATEGORY_2 = 3;
        int CATEGORY_3 = 2;
    }

    /**
     * All popup timeout related MediaConstants.
     */
    @IntDef({MediaConstants.MediaPopupTimeout.NO_TIMEOUT,
            MediaConstants.MediaPopupTimeout.TWO_SEC_TIMEOUT,
            MediaConstants.MediaPopupTimeout.THREE_SEC_TIMEOUT,
            MediaConstants.MediaPopupTimeout.FIVE_SEC_TIMEOUT,
            MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaPopupTimeout {
        int NO_TIMEOUT = 0;
        int TWO_SEC_TIMEOUT = 2;
        int THREE_SEC_TIMEOUT = 3;
        int FIVE_SEC_TIMEOUT = 5;
        int DEFAULT_TIMEOUT = 10;
    }

    /**
     * All popup closeable status related MediaConstants.
     */
    @IntDef({MediaConstants.MediaPopupCloseableStatus.CLOSEABLE,
            MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaPopupCloseableStatus {
        int CLOSEABLE = 0;
        int NOT_CLOSEABLE = 1;
    }

    /**
     * All popup action MediaConstants.
     */
    @StringDef({MediaConstants.MediaPopupAction.BUTTON_CLOSE,
            MediaConstants.MediaPopupAction.BUTTON_CLICK,
            MediaConstants.MediaPopupAction.BUTTON1_CLICK,
            MediaConstants.MediaPopupAction.BUTTON2_CLICK})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaPopupAction {
        String BUTTON_CLOSE = "button_close";
        String BUTTON_CLICK = "button_click";
        String BUTTON1_CLICK = "button1_click";
        String BUTTON2_CLICK = "button2_click";
        String SOURCE_BUTTON1_CLICK = "source_button1_click";
        String SOURCE_BUTTON2_CLICK = "source_button2_click";
        String SOURCE_BUTTON3_CLICK = "source_button3_click";
        String SOURCE_BUTTON4_CLICK = "source_button4_click";
        String SOURCE_BUTTON5_CLICK = "source_button5_click";
        String SOURCE_BUTTON6_CLICK = "source_button6_click";
    }

    /**
     * All popup button id MediaConstants.
     */
    @IntDef({MediaConstants.MediaPopupButtonId.BUTTON_CLOSE,
            MediaConstants.MediaPopupButtonId.SINGLE_BUTTON,
            MediaConstants.MediaPopupButtonId.BUTTON1,
            MediaConstants.MediaPopupButtonId.BUTTON2,
            MediaConstants.MediaPopupButtonId.SOURCE_BUTTON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaPopupButtonId {
        int BUTTON_CLOSE = 0;
        int SINGLE_BUTTON = 1;
        int BUTTON1 = 2;
        int BUTTON2 = 3;
        int SOURCE_BUTTON = 4;
    }


    /**
     * All Notification id MediaConstants.
     */
    @IntDef({MediaConstants.MediaStatusBarIds.NO_DEVICE,
            MediaConstants.MediaStatusBarIds.AUDIO_MUTED,
            MediaConstants.MediaStatusBarIds.ANNOUNCEMENT,
            MediaConstants.MediaStatusBarIds.CAR_LIFE,
            MediaConstants.MediaStatusBarIds.SONG_INFO,
            MediaConstants.MediaStatusBarIds.PROJECTION})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaStatusBarIds {
        int NO_DEVICE = 5000;
        int AUDIO_MUTED = 5001;
        int ANNOUNCEMENT = 5002;
        int CAR_LIFE = 5003;
        int SONG_INFO = 5004;
        int PROJECTION = 5005;
    }

    /**
     * All popup id constants.
     */
    public @interface MediaPopupId {
        int VOLUME_CHANGE = 0;
        int BTA_CONNECTION = 1;
        int NO_MEDIA_FILES = 2;
        int DEVICE_ERROR = 3;
        int FILE_ERROR = 4;
        int DRIVER_DISTRACTION = 5;
        int BROWSE_LOADING = 6;
        int PLEASE_WAIT_USB = 7;
        int READING = 8;
        int A2DP_CONNECTION_ERROR = 9;
        int PLEASE_WAIT_BTA = 10;
        int FILE_READING_ERROR = 11;
        int MEDIA_SOURCE_POPUP = 12;
        int INFO_POPUP = 13;
        int PROJECTION_CONNECTION = 14;
        int PROJECTION_FUNC_NOT_AVAILABLE = 15;
        int KEY_SENSE_VOL_LIMIT = 16;
        int KEY_SENSE_ENT_MUTE = 17;
    }

    /**
     * All VolumeInfoKey constants.
     */
    public @interface VolumeInfoKey {
        String VOLUME_GROUP = "VOLUME_GROUP";
        String VOLUME_LEVEL = "VOLUME_LEVEL";
    }

    /**
     * All BrowseProgressEvents constants.
     */
    public @interface BrowseProgressEvents {
        int HIDE_LOADING      = 0;
        int UPDATE_ADAPTER    = 1;
        int LIST_ERROR        = 2;
        int NEXT_LEVEL        = 3;
    }

    /**
     * DAB Browse bundle keys
     */
    public @interface BrowseBundleKey {
        String POSITION = "position";
        String GENRE_NAME = "genreName";
        String ENSEMBLE_NAME = "ensembleName";
        String CLICKED_POSITION = "clicked_position";
    }

    /**
     * Country Code constants.
     */
    public @interface CountryCode {
        int CHINA = 16;
        int HONK_KONG = 91;
        int SOUTH_KOREA = 176;
    }

    /**
     * PresetPager page constants.
     */
    public @interface PresetPager {
        int FIRST_PAGE = 0;
        int SECOND_PAGE = 1;
    }

    /**
     * Linear Tuner fast scroll timer constants.
     */
    public @interface SxmLinearTunerTimer {
        int TIME_250 = 250;
        int TIME_200 = 200;
        int TIME_150 = 150;
    }

    /**
     * Statusbar priority constants.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MediaConstants.StatusBarPriority.NO_DEVICE,
            MediaConstants.StatusBarPriority.AUDIO_MUTED,
            MediaConstants.StatusBarPriority.PROJECTION,
            MediaConstants.StatusBarPriority.ANNOUNCEMENT,
            MediaConstants.StatusBarPriority.SONG_INFO,
            MediaConstants.StatusBarPriority.CARLIFE})
    public @interface StatusBarPriority {
        int NO_DEVICE = 900;
        int AUDIO_MUTED = 800;
        int PROJECTION = 300;
        int ANNOUNCEMENT = 250;
        int SONG_INFO = 201;
        int CARLIFE = 200;
    }

    /**
     * Media StatusBar type constants.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MediaConstants.MediaStatusBarType.NO_DEVICE,
            MediaConstants.MediaStatusBarType.AUDIO_MUTED,
            MediaConstants.MediaStatusBarType.PROJECTION,
            MediaConstants.MediaStatusBarType.ANNOUNCEMENT,
            MediaConstants.MediaStatusBarType.SONG_INFO,
            MediaConstants.MediaStatusBarType.CARLIFE})
    public @interface MediaStatusBarType {
        int NO_DEVICE = 0;
        int AUDIO_MUTED = 1;
        int PROJECTION = 2;
        int ANNOUNCEMENT = 3;
        int SONG_INFO = 4;
        int CARLIFE = 5;
    }

    /**
     * All A2dpInfoKey constants.
     */
    public @interface A2dpInfoKey {
        String A2DP_SOURCE = "A2DP_SOURCE";
        String A2DP_STATUS = "A2DP_STATUS";
    }

    /**
     * All volumelimitinfo constants.
     */
    public @interface VolumeLimitInfoKey {
        String VOLUME_LIMIT_STATUS = "VOLUME_LIMIT_STATUS";
        String VOLUME_LIMIT_LEVEL = "VOLUME_LIMIT_LEVEL";
    }

    /**
     * All SbrInfo constants.
     */
    public @interface SbrInfoKey {
        String SBR_MUTE_STATUS = "SBR_MUTE_STATUS";
        String SBR_POPUP_STATUS = "SBR_POPUP_STATUS";
    }

    /**
     * Constants for Source Popup icons.
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({SourcePopup.IC_RADIO_AM_64,
            SourcePopup.IC_RADIO_FM_64,
            SourcePopup.IC_IPOD_1_64,
            SourcePopup.IC_USB_1_DISABLED_64,
            SourcePopup.IC_USB_1_64,
            SourcePopup.IC_IPOD_2_64,
            SourcePopup.IC_USB_2_DISABLED_64,
            SourcePopup.IC_AUXILIARY_64,
            SourcePopup.IC_AUXILIARY_DISABLED_64,
            SourcePopup.IC_BLUETOOTH_DISABLED_64,
            SourcePopup.IC_BLUETOOTH_64,
            SourcePopup.IC_RADIO_DAB_64,
            SourcePopup.IC_SIRIUS_XM_64,
            SourcePopup.IC_ANDROID_AUTO_DISABLED_64,
            SourcePopup.IC_ANDROID_AUTO_CONN_64,
            SourcePopup.IC_CARPLAY_ICON_64,
            SourcePopup.IC_CARLIFE_64,
            SourcePopup.IC_ALEXA_ENABLED_64,
            SourcePopup.IC_ALEXA_DISABLED_64})
    public @interface SourcePopup {
        String IC_RADIO_AM_64 = "ic_radio_am_64";
        String IC_RADIO_FM_64 = "ic_radio_fm_64";
        String IC_IPOD_1_64 = "ic_ipod_1_64";
        String IC_USB_1_DISABLED_64 = "ic_usb_1_disabled_64";
        String IC_USB_1_64 = "ic_usb_1_64";
        String IC_IPOD_2_64 = "ic_ipod_2_64";
        String IC_USB_2_64 = "ic_usb_2_64";
        String IC_USB_2_DISABLED_64 = "ic_usb_2_disabled_64";
        String IC_AUXILIARY_64 = "ic_auxiliary_64";
        String IC_AUXILIARY_DISABLED_64 = "ic_auxiliary_disabled_64";
        String IC_BLUETOOTH_DISABLED_64 = "ic_bluetooth_disabled_64";
        String IC_BLUETOOTH_64 = "ic_bluetooth_64";
        String IC_RADIO_DAB_64 = "ic_radio_dab_64";
        String IC_SIRIUS_XM_64 = "ic_sirius_xm_64";
        String IC_ANDROID_AUTO_DISABLED_64 = "ic_android_auto_disabled_64";
        String IC_ANDROID_AUTO_CONN_64 = "ic_android_auto_connected_64";
        String IC_CARPLAY_ICON_64 = "ic_carplay_icon_64";
        String IC_CARLIFE_64 = "ic_carlife_64";
        String IC_ALEXA_ENABLED_64 = "ic_alexa_64";
        String IC_ALEXA_DISABLED_64 = "ic_alexa_disabled_64";
    }

    /**
     * Constants for Reading popup icon.
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({ReadingPopup.IC_POPUP_NOTIFICATION_USB})
    public @interface ReadingPopup {
        String IC_POPUP_NOTIFICATION_USB = "ic_popup_notification_usb";
    }

    /**
     * Constants for exit current track.
     */
    @IntDef({MediaConstants.ExitCurrentTrack.TRACK_LIST_DEFAULT,
            MediaConstants.ExitCurrentTrack.TRACK_LIST_PLAY})
    public @interface ExitCurrentTrack {
        int TRACK_LIST_DEFAULT = 0;
        int TRACK_LIST_PLAY = 1;
    }

    /**
     * Constants for popup value.
     */
    @IntDef({MediaConstants.PopupType.BTA_CONNECTION_REQUEST,
            MediaConstants.PopupType.CAR_PLAY_CONNECTION_REQUEST,
            MediaConstants.PopupType.ANDROID_AUTO_CONNECTION_REQUEST})
    public @interface PopupType {
        int BTA_CONNECTION_REQUEST = 1;
        int CAR_PLAY_CONNECTION_REQUEST = 2;
        int ANDROID_AUTO_CONNECTION_REQUEST = 3;
    }

    /**
     * Constants for device manager screen.
     */
    @IntDef({MediaConstants.DeviceManagerScreen.PAIRING_SCREEN,
            MediaConstants.DeviceManagerScreen.DEVICE_LIST_SCREEN,
            MediaConstants.DeviceManagerScreen.DEFAULT})
    public @interface DeviceManagerScreen {
        int PAIRING_SCREEN = 0;
        int DEVICE_LIST_SCREEN = 1;
        int DEFAULT = 2;
    }

    /**
     * Index of view visibility
     */
    public @interface View {
        int DISAPPEARING = 1;
        int APPEARING = 2;
    }

    /**
     * Constants for Can Architecture.
     */
    @IntDef({ICanArchitecture.ATL_LO,
            ICanArchitecture.ATL_MID,
            ICanArchitecture.ATL_HI,
            ICanArchitecture.P_NET})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICanArchitecture {
        int ATL_LO = 0;
        int ATL_MID = 1;
        int ATL_HI = 2;
        int P_NET = 3;
    }

    /**
     * Constants for key sense popup icons.
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({KeySensePopup.IC_SPEAKER_64,
            KeySensePopup.IC_MEDIA_SPEAKER_80})
    public @interface KeySensePopup {
        String IC_SPEAKER_64 = "ic_speaker_64";
        String IC_MEDIA_SPEAKER_80 = "ic_media_speaker_80";
    }

    /**
     * Constants for key sense volume entertainment mute state.
     */
    @IntDef({MediaConstants.KeySenseMuteStatus.MUTE_OFF,
            MediaConstants.KeySenseMuteStatus.MUTE_ON})
    public @interface KeySenseMuteStatus {
        int MUTE_OFF = 0;
        int MUTE_ON = 1;
    }
}