/**
 * @file        SiriusxmHmiLogIds.java
 * @brief       This class is for saving Log IDs for Siriusxm HMI.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is for saving Log IDs for SiriusxmHmi.
 */
public class SiriusxmHmiLogIds {

    /**
     * Log Id for siriusxm set artist and song notification on create dialog.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ONCREATEDIALOG = 5001;

    /**
     * Log Id for siriusxm set artist and song notification on start.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ONSTART = 5002;

    /**
     * Log Id for siriusxm set artist and song notification on close button click.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ONCLOSE_BUTTONCLICK = 5003;

    /**
     * Log Id for siriusxm set artist and song notification add artist api call.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ADDARTISTALERT_API_CALL = 5004;

    /**
     * Log Id for siriusxm set artist and song notification add song api call.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ADDSONGALERT_API_CALL = 5005;

    /**
     * Log Id for siriusxm set artist and song notification add song api call.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_REMOVEARTISTALERT_API_CALL = 5006;

    /**
     * Log Id for siriusxm set artist and song notification add song api call.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_REMOVESONGALERT_API_CALL = 5007;

    /**
     * Log Id for siriusxm set artist and song notification add song api call.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_HANDLE_SYSTEM_UIVISIBILITY_GETDIALOG_NULL = 5008;

    /**
     * Log Id for siriusxm set artist and song notification musical layout
     * creator method artist and song alert info object null.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUT_CREATOR_ARTISTSONGALERTINFO_NULL = 5009;

    /**
     * Log Id for siriusxm set artist and song notification on notify chanel change.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ON_NOTIFY_CHANELCHANGE = 5010;

    /**
     * Log Id for siriusxm set artist and song notification current alert set count.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_CURRENT_SETALERT_COUNT = 5011;

    /**
     * Log Id for siriusxm set artist and song notification song tile click.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_SONG_TILE_CLICK = 5012;

    /**
     * Log Id for siriusxm set artist and song notification artist tile click.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ARTIST_TILE_CLICK = 5013;

    /**
     * Log Id for siriusxm set artist and song notification artist tile click max count check.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ARTIST_TILE_CLICK_MAXCOUNT = 5014;

    /**
     * Log Id for siriusxm set artist and song notification not artist or song notification.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_NOT_ARTIST_SONG_NOTIFICATION = 5015;


    /**
     * Log Id for siriusxm direct tune fragment before text changed.
     */
    public static final int SXM_DIRECT_TUNE_FRAGMENT_BEFORE_TEXT_CHANGED = 5016;

    /**
     * Log Id for siriusxm direct tune fragment after text changed.
     */
    public static final int SXM_DIRECT_TUNE_FRAGMENT_AFTER_TEXT_CHANGED = 5017;

    /**
     * Log Id for siriusxm direct tune fragment on create dialog.
     */
    public static final int SXM_DIRECT_TUNE_FRAGMENT_ONCREATEDIALOG = 5018;

    /**
     * Log Id for siriusxm direct tune fragment dismiss dialog.
     */
    public static final int SXM_DIRECT_TUNE_FRAGMENT_DISMISS_DIALOG = 5019;

    /**
     * Log Id for siriusxm direct tune fragment update now play tile view.
     */
    public static final int SXM_DIRECT_TUNE_UPDATE_NOWPLAY_TILE_VIEW = 5020;

    /**
     * Log Id for siriusxm direct tune fragment click not handled.
     */
    public static final int SXM_DIRECT_TUNE_CLICK_NOT_HANDLED = 5021;

    /**
     * Log Id for siriusxm direct tune fragment on direct tune indicator touch.
     */
    public static final int SXM_DIRECT_TUNE_ON_DIRECT_TUNE_INDICATOR_TOUCH = 5023;

    /**
     * Log Id for siriusxm direct tune fragment enable numbers in keyboard.
     */
    public static final int SXM_DIRECT_TUNE_ENABLE_NUMBERS_IN_KEYBOARD = 5024;

    /**
     * Log Id for siriusxm direct tune fragment enable numbers in keyboard.
     */
    public static final int SXM_DIRECT_TUNE_RESET_KEYBOARD = 5025;

    /**
     * Log Id for siriusxm direct tune fragment Channel seek click.
     */
    public static final int SXM_DIRECT_TUNE_CHANNEL_SEEK_CLICK = 5026;

    /**
     * Log Id for siriusxm direct tune fragment Channel available.
     */
    public static final int SXM_DIRECT_TUNE_ON_CHANNEL_AVAILABLE = 5027;

    /**
     * Log Id for siriusxm direct tune fragment Channel not available.
     */
    public static final int SXM_DIRECT_TUNE_ON_CHANNEL_NOT_AVAILABLE = 5028;

    /**
     * Log Id for siriusxm direct tune fragment Channel not available.
     */
    public static final int SXM_DIRECT_TUNE_HANDLE_UI_DISPLAY_GET_DIALOG_NULL = 5029;

    /**
     * Log Id for siriusxm direct tune fragment Channel logo get drawable null.
     */
    public static final int SXM_DIRECT_TUNE_HANDLE_CHANNEL_LOGO_GET_DRAWABLE_NULL = 5030;

    /**
     * Log Id for siriusxm direct tune fragment Channel logo uri null.
     */
    public static final int SXM_DIRECT_TUNE_HANDLE_CHANNEL_LOGO_URI_NULL = 5031;

    /**
     * Log Id for siriusxm direct tune presenter on click erase.
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_ONCLICK_ERASE = 5032;

    /**
     * Log Id for siriusxm direct tune presenter on click keypad first time click flag.
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_ONCLICK_KEYPAD_MISFIRSTTIMECLICK = 5036;

    /**
     * Log Id for siriusxm direct tune presenter update chanel info.
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_UPDATE_CHANNEL_INFO = 5037;

    /**
     * Log Id for siriusxm direct tune presenter update meta data info null.
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_UPDATE_META_DATA_INFO_NULL = 5038;

    /**
     * Log Id for siriusxm full screen popup show popup.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SHOW_POPUP = 5049;

    /**
     * Log Id for siriusxm full screen popup show popup type song.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SHOW_POPUP_TYPE_SONG = 5050;

    /**
     * Log Id for siriusxm full screen popup show popup type artist.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SHOW_POPUP_TYPE_ARTIST = 5051;

    /**
     * Log Id for siriusxm full screen popup show popup popup receipt number.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SHOW_POPUP_POPUP_RECEIPT_NUMBER = 5052;

    /**
     * Log Id for siriusxm full screen popup show popup exception.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SHOW_POPUP_EXCEPTION = 5053;

    /**
     * Log Id for siriusxm full screen popup show popup activity null.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SHOW_POPUP_ACTIVITY_NULL = 5054;

    /**
     * Log Id for siriusxm full screen popup show popup exit.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SHOW_POPUP_EXIT = 5055;

    /**
     * Log Id for siriusxm full screen popup set display position.
     */
    public static final int SXM_FULL_SCREEN_POPUP_SET_DISPLAY_POSITION = 5056;

    /**
     * Log Id for siriusxm full screen popup dismiss popup.
     */
    public static final int SXM_FULL_SCREEN_POPUP_DISMISS_POPUP = 5057;

    /**
     * Log Id for siriusxm full screen popup dismiss popup receipt number.
     */
    public static final int SXM_FULL_SCREEN_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = 5058;

    /**
     * Log Id for siriusxm full screen popup register receiver.
     */
    public static final int SXM_FULL_SCREEN_POPUP_REGISTER_RECEIVER = 5059;

    /**
     * Log Id for siriusxm full screen popup unregister receiver.
     */
    public static final int SXM_FULL_SCREEN_POPUP_UNREGISTER_RECEIVER = 5060;

    /**
     * Log Id for siriusxm full screen popup on receive.
     */
    public static final int SXM_FULL_SCREEN_POPUP_ON_RECEIVE = 5061;

    /**
     * Log Id for siriusxm full screen popup on receive clicked close button.
     */
    public static final int SXM_FULL_SCREEN_POPUP_ON_RECEIVE_CLICKED_CLOSE_BUTTON = 5062;

    /**
     * Log Id for siriusxm full screen popup on receive clicked primary button.
     */
    public static final int SXM_FULL_SCREEN_POPUP_ON_RECEIVE_CLICKED_PRIMARY_BUTTON = 5063;

    /**
     * Log Id for siriusxm full screen popup listner on list view get view.
     */
    public static final int SXM_FULL_SCREEN_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW = 5064;

    /**
     * Log Id for siriusxm full screen popup listener on seek bar progress changed.
     */
    public static final int SXM_FULL_SCREEN_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED = 5065;

    /**
     * Log Id for siriusxm full screen popup listener on state changed display status.
     */
    public static final int SXM_FULL_SCREEN_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS = 5066;

    /**
     * Log Id for siriusxm full screen popup listener popup not disposed.
     */
    public static final int SXM_FULL_SCREEN_POPUP_LISTENER_POPUP_NOT_DISPOSED = 5067;

    /**
     * Log Id for siriusxm toast popup show popup.
     */
    public static final int SXM_TOAST_POPUP_SHOW_POPUP = 5068;

    /**
     * Log Id for siriusxm toast popup show popup type song.
     */
    public static final int SXM_TOAST_POPUP_SHOW_POPUP_TYPE_SONG = 5069;

    /**
     * Log Id for siriusxm toast popup show popup type artist.
     */
    public static final int SXM_TOAST_POPUP_SHOW_POPUP_TYPE_ARTIST = 5070;

    /**
     * Log Id for siriusxm toast popup show popup  receipt number.
     */
    public static final int SXM_TOAST_POPUP_SHOW_POPUP_POPUP_RECEIPT_NUMBER = 5071;

    /**
     * Log Id for siriusxm toast popup show popup exception.
     */
    public static final int SXM_TOAST_POPUP_SHOW_POPUP_EXCEPTION = 5072;

    /**
     * Log Id for siriusxm toast popup show popup activity null.
     */
    public static final int SXM_TOAST_POPUP_SHOW_POPUP_ACTIVITY_NULL = 5073;

    /**
     * Log Id for siriusxm toast popup show popup exit.
     */
    public static final int SXM_TOAST_POPUP_SHOW_POPUP_EXIT = 5074;

    /**
     * Log Id for siriusxm toast popup set display position.
     */
    public static final int SXM_TOAST_POPUP_SET_DISPLAY_POSITION = 5075;

    /**
     * Log Id for siriusxm toast popup dismiss popup.
     */
    public static final int SXM_TOAST_POPUP_DISMISS_POPUP = 5076;

    /**
     * Log Id for siriusxm toast popup dismiss popup receipt number.
     */
    public static final int SXM_TOAST_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = 5077;

    /**
     * Log Id for siriusxm toast popup register receiver.
     */
    public static final int SXM_TOAST_POPUP_REGISTER_RECEIVER = 5078;

    /**
     * Log Id for siriusxm toast popup un register receiver.
     */
    public static final int SXM_TOAST_POPUP_UNREGISTER_RECEIVER = 5079;

    /**
     * Log Id for siriusxm toast popup on receive.
     */
    public static final int SXM_TOAST_POPUP_ON_RECEIVE = 5080;

    /**
     * Log Id for siriusxm toast popup on receive clicked primary button.
     */
    public static final int SXM_TOAST_POPUP_ON_RECEIVE_CLICKED_PRIMARY_BUTTON = 5081;

    /**
     * Log Id for siriusxm toast popup listener on list view get view.
     */
    public static final int SXM_TOAST_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW = 5082;

    /**
     * Log Id for siriusxm toast popup listener on seek bar progress changed.
     */
    public static final int SXM_TOAST_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED = 5083;

    /**
     * Log Id for siriusxm toast popup listener on state change display status.
     */
    public static final int SXM_TOAST_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS = 5084;

    /**
     * Log Id for siriusxm toast popup listener popup not disposed.
     */
    public static final int SXM_TOAST_POPUP_LISTENER_POPUP_NOT_DISPOSED = 5085;

    /**
     * Log Id for siriusxm popup presenter show popup popup type.
     */
    public static final int SXM_POPUP_PRESENTER_SHOW_POPUP_POPUP_TYPE = 5086;

    /**
     * Log Id for siriusxm popup presenter show popup popup status.
     */
    public static final int SXM_POPUP_PRESENTER_SHOW_POPUP_STATUS = 5087;

    /**
     * Log Id for siriusxm popup presenter dismiss popup popup receipt number.
     */
    public static final int SXM_POPUP_PRESENTER_DISMISS_POPUP_POPUP_RECEIPT_NUMBER = 5088;

    /**
     * Log Id for siriusxm popup presenter dismiss popup status.
     */
    public static final int SXM_POPUP_PRESENTER_DISMISS_POPUP_STATUS = 5089;

    /**
     * Log Id for siriusxm popup presenter dismiss all popup.
     */
    public static final int SXM_POPUP_PRESENTER_DISMISS_ALL_POPUP = 5090;

    /**
     * Log Id for siriusxm popup presenter register intent receipt number.
     */
    public static final int SXM_POPUP_PRESENTER_REGISTER_INTENT_RECEIPT_NUMBER = 5091;

    /**
     * Log Id for siriusxm artist song notification on create view artist song alert list size.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_ON_CREATE_VIEW_ARTIST_SONG_ALERT_LIST_SIZE = 5108;

    /**
     * Log Id for siriusxm artist and song notification on scroll done.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_ON_SCROLL_DONE = 5109;

    /**
     * Log Id for siriusxm artist and song notification on click.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_ON_CLICK = 5110;

    /**
     * Log Id for siriusxm artist and song notification get resources string exception.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_GET_RESOURCE_STRING_EXCEPTION = 5111;

    /**
     * Log Id for siriusxm artist and song notification on siriusxm artist and song remove.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_ON_SIRIUSXM_ARTIST_AND_SONG_REMOVE = 5112;

    /**
     * Log Id for siriusxm artist and song notification on item empty.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_ON_ITEM_EMPTY = 5113;

    /**
     * Log Id for siriusxm artist and song notification on touch touch not handled.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_ON_TOUCH_TOUCH_NOT_HANDLED = 5114;

    /**
     * Log Id for siriusxm browse fragment switch tab.
     */
    public static final int SXM_BROWSE_FRAGMENT_SWITCH_TAB = 5115;

    /**
     * Log Id for siriusxm browse fragment switch tab parent fragment null.
     */
    public static final int SXM_BROWSE_FRAGMENT_SWITCH_TAB_PARENT_FRAGMENT_NULL = 5116;

    /**
     * Log Id for siriusxm browse fragment load category for you fragment.
     */
    public static final int SXM_BROWSE_FRAGMENT_LOAD_FOR_YOU = 5117;

    /**
     * Log Id for siriusxm browse fragment on load category.
     */
    public static final int SXM_BROWSE_FRAGMENT_ON_LOAD_CATEGORY = 5118;

    /**
     * Log Id for siriusxm category fragment on notify browse live sports list.
     */
    public static final int SXM_CATEGORY_FRAGMENT_ON_NOTIFY_BROWSE_LIVE_SPORTS_LIST = 5119;

    /**
     * Log Id for siriusxm confirmation fragment init failed to initialize.
     */
    public static final int SXM_CONFIRMATION_FRAGMENT_INIT_FAILED_TO_INITIALIZE = 5122;

    /**
     * Log Id for siriusxm confirmation fragment on start.
     */
    public static final int SXM_CONFIRMATION_FRAGMENT_ON_START = 5123;

    /**
     * Log Id for siriusxm confirmation fragment on create dialog.
     */
    public static final int SXM_CONFIRMATION_FRAGMENT_ON_CREATE_DIALOG = 5124;

    /**
     * Log Id for siriusxm confirmation fragment dismiss.
     */
    public static final int SXM_CONFIRMATION_FRAGMENT_DISMISS = 5125;

    /**
     * Log Id for siriusxm confirmation fragment is full screen.
     */
    public static final int SXM_CONFIRMATION_FRAGMENT_IS_FULL_SCREEN = 5126;

    /**
     * Log Id for siriusxm confirmation fragment get resource string.
     */
    public static final int SXM_CONFIRMATION_FRAGMENT_GET_RESOURCE_STRING = 5127;

    /**
     * Log Id for siriusxm for you fragment get image drawable file not found exception .
     */
    public static final int SXM_FOR_YOU_FRAGMENT_GET_IMAGE_DRAWABLE_FILE_NOT_FOUND_EXCEPTION = 5128;

    /**
     * Log Id for siriusxm for you fragment error while tuning channel .
     */
    public static final int SXM_FOR_YOU_FRAGMENT_ERROR_WHILE_TUNING_CHANNEL = 5129;

    /**
     * Log Id for siriusxm Linear tuner fragment init.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_INIT = 5130;

    /**
     * Log Id for siriusxm Linear tuner fragment failed to initialize the transaction.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_FAILED_TO_INITIALIZE_THE_TRANSACTION = 5131;

    /**
     * Log Id for siriusxm Linear tuner fragment on create.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_CREATE = 5132;

    /**
     * Log Id for siriusxm Linear tuner fragment on create view.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_CREATE_VIEW = 5133;

    /**
     * Log Id for siriusxm Linear tuner fragment on create view metadata fragment instance null.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_CREATE_VIEW_METADATA_FRAGMENT_INSTANCE_NULL = 5134;

    /**
     * Log Id for siriusxm Linear tuner fragment on attach.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_ATTACH = 5135;

    /**
     * Log Id for siriusxm Linear tuner fragment on resume.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_RESUME = 5136;

    /**
     * Log Id for siriusxm Linear tuner fragment on pause.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_PAUSE = 5137;

    /**
     * Log Id for siriusxm Linear tuner fragment on stop.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_STOP = 5138;

    /**
     * Log Id for siriusxm Linear tuner fragment on destroy view metadata fragment instance null .
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_DESTROY_VIEW_METADATA_FRAGMENT_INSTANCE_NULL = 5139;

    /**
     * Log Id for siriusxm Linear tuner fragment on destroy view.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_DESTROY_VIEW = 5140;

    /**
     * Log Id for siriusxm Linear tuner fragment on click lt parent layout.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_CLICK_LT_PARENT_LAYOUT = 5141;

    /**
     * Log Id for siriusxm Linear tuner fragment on success tuning channel.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_SUCCESS_TUNING_CHANNEL = 5142;

    /**
     * Log Id for siriusxm Linear tuner fragment on failed tuning channel.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_FAILED_TUNING_CHANNEL = 5143;

    /**
     * Log Id for siriusxm Linear tuner fragment set adapter.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_SET_ADAPTER = 5144;

    /**
     * Log Id for siriusxm Linear tuner fragment navigate back to now playing.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_NAVIGATE_BACK_TO_NOW_PALYING = 5145;

    /**
     * Log Id for siriusxm Linear tuner fragment navigate back to now playing unable to popstack.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_NAVIGATE_BACK_TO_NOW_PLAYING_UNABLE_TO_POPSTACK = 5146;

    /**
     * Log Id for siriusxm Linear tuner fragment scroll focus to position.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION = 5147;

    /**
     * Log Id for siriusxm Linear tuner fragment bundle operation bundle null.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_BUNDLE_OPERATION_BUNDLE_NULL = 5148;

    /**
     * Log Id for siriusxm Linear tuner fragment set up views and listener.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_SET_UP_VIEWS_AND_LISTENER = 5149;

    /**
     * Log Id for siriusxm Linear tuner fragment request list from presenter.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_REQUEST_LIST_FROM_PRESENTER = 5151;

    /**
     * Log Id for siriusxm Linear tuner fragment setup recycler.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_SETUP_RECYCLER = 5152;

    /**
     * Log Id for siriusxm Linear tuner fragment setup snap helper.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_SETUP_SNAP_HELPER = 5153;

    /**
     * Log Id for siriusxm Linear tuner fragment setup scroll.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_SETUP_SCROLL = 5154;

    /**
     * Log Id for siriusxm Linear tuner fragment on linear tuner touch.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_LINEAR_TUNER_TOUCH = 5155;

    /**
     * Log Id for siriusxm Linear tuner fragment on scrolled no horizontal scrolled direction.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLLED_NO_HORIZONTAL_SCROLLED_DIRECTION = 5156;

    /**
     * Log Id for siriusxm Linear tuner fragment on scroll state changed.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLL_STATE_CHANGED = 5157;

    /**
     * Log Id for siriusxm Linear tuner fragment on scroll state changed scroll idle state.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLL_STATE_CHANGED_SCROLL_IDLE_STATE = 5158;

    /**
     * Log Id for siriusxm Linear tuner fragment on scroll state changed scroll not idle state.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLL_STATE_CHANGED_SCROLL_NOT_IDLE_STATE = 5159;

    /**
     * Log Id for siriusxm Linear tuner presenter .
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER = 5160;

    /**
     * Log Id for siriusxm Linear tuner presenter get channel list .
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_GET_CHANNEL_LIST = 5161;

    /**
     * Log Id for siriusxm Linear tuner presenter on notify get channel list success .
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_ON_NOTIFY_GET_CHANNEL_LIST_SUCCESS = 5162;

    /**
     * Log Id for siriusxm Linear tuner presenter on notify get channel list failure .
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_ON_NOTIFY_GET_CHANNEL_LIST_FAILURE = 5163;

    /**
     * Log Id for siriusxm Linear tuner presenter on notify tune channel status .
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_ON_NOTIFY_TUNE_CHANNEL_STATUS = 5164;

    /**
     * Log Id for siriusxm Linear tuner presenter on notify tune channel status failed getting channel list.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_FAILED_GETTING_CHANNEL_LIST = 5165;

    /**
     * Log Id for siriusxm Linear tuner presenter release model resource.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_RELEASE_MODEL_RESOURCE = 5166;

    /**
     * Log Id for siriusxm Linear tuner presenter on item click list size null.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_ON_ITEM_CLICK_LIST_SIZE_NULL = 5167;

    /**
     * Log Id for siriusxm Linear tuner presenter bind row view channel list and context null.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_BIND_ROW_VIEW_CHANNELLIST_CONTEXT_NULL = 5168;

    /**
     * Log Id for siriusxm Linear tuner presenter get row view channel list null.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_GET_ROW_VIEW_CHANNELLIST_NULL = 5169;

    /**
     * Log Id for siriusxm Linear tuner presenter set up runnable.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_SET_UP_RUNNABLE = 5170;

    /**
     * Log Id for siriusxm Linear tuner presenter start tracking idle state.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_START_TRACKING_IDLE_STATE = 5171;

    /**
     * Log Id for siriusxm Linear tuner presenter stop tracking idle state.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_STOP_TRACKING_IDLE_STATE = 5172;

    /**
     * Log Id for siriusxm Linear tuner presenter unable to init stop tracking idle state.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_UNABLETO_INIT_STOP_TRACKING_IDLE_STATE = 5173;

    /**
     * Log Id for siriusxm Linear tuner presenter channel mode index.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_CHANNEL_MODE_INDEX = 5174;

    /**
     * Log Id for siriusxm Linear tuner presenter channel mode direction.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_CHANNEL_MODE_DIRECTION = 5175;

    /**
     * Log Id for siriusxm Linear tuner presenter init handler.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_INIT_HANDLER = 5176;

    /**
     * Log Id for siriusxm Linear tuner presenter bind normal channel info entity null.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_BIND_NORMAL_CHANNEL_INFO_ENTITY_NULL = 5177;

    /**
     * Log Id for siriusxm Linear tuner presenter init channel list.
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_INIT_CHANNEL_LIST = 5179;

    /**
     * Log Id for siriusxm tune control fragment on create bundle null.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ONCREATE_BUNDLE_NULL = 5183;

    /**
     * Log Id for siriusxm tune control fragment on create view.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ONCREATE_VIEW = 5184;

    /**
     * Log Id for siriusxm tune control fragment on attach.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ON_ATTACH = 5185;

    /**
     * Log Id for siriusxm tune control fragment on detach.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ON_DETACH = 5186;

    /**
     * Log Id for siriusxm tune control fragment on on click prev channel change indicator trapped.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ONCLICK_PREV_CHANNEL_INDICATOR_TRAPPED = 5187;

    /**
     * Log Id for siriusxm tune control fragment on click next channel change indicator trapped.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ONCLICK_NEXT_CHANNEL_INDICATOR_TRAPPED = 5188;

    /**
     * Log Id for siriusxm tune control fragment on click click event not handled.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ONCLICK_CLICK_EVENT_NOT_HANDLED = 5189;

    /**
     * Log Id for siriusxm tune control fragment on notify current channel change.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ON_NOTIFY_CURRENT_CHANNEL_CHANGE = 5190;

    /**
     * Log Id for siriusxm tune control fragment channel index.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_CHANNEL_INDEX = 5191;

    /**
     * Log Id for siriusxm tune control fragment channel index channel info null.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_LOAD_CHANNEL_INDEX_CHANNEL_INFO_NULL = 5192;

    /**
     * Log Id for siriusxm tune control fragment add direct tune null value.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ADD_DIRECT_TUNE_NULL_VALUE = 5193;

    /**
     * Log Id for siriusxm tune control fragment navigate to playing fragment.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_NAVIGATE_TO_PLAYING_FRAGMENT = 5194;

    /**
     * Log Id for siriusxm tune control presenter get current channel info.
     */
    public static final int SXM_TUNE_CONTROL_PRESENTER_GET_CURRENT_CHANNEL_INFO = 5195;

    /**
     * Log Id for siriusxm tune control presenter on notify current channel change.
     */
    public static final int SXM_TUNE_CONTROL_PRESENTER_ONNOTIFY_CURRENT_CHANNEL_CHANGE = 5196;

    /**
     * Log Id for siriusxm super category grid on create view.
     */
    public static final int SXM_SUPER_CATEGORY_GRID_ON_CREATE_VIEW = 5203;

    /**
     * Log Id for siriusxm  super category grid init super category grid.
     */
    public static final int SXM_SUPER_CATEGORY_GRID_INIT_SUPER_CATEGORY_ADAPTER = 5204;

    /**
     * Log Id for siriusxm super category grid on scroll done.
     */
    public static final int SXM_SUPER_CATEGORY_GRID_ON_SCROLL_DONE = 5205;

    /**
     * Log Id for siriusxm sub category fragment display error while tuning the channel.
     */
    public static final int SXM_SUB_CATEGORY_FRAGMENT_DISPLAY_ERROR_ERROR_TUNING_CHANNEL = 5212;

    /**
     * Log Id for siriusxm sports team fragment failed to initialize.
     */
    public static final int SXM_SPORTS_TEAM_FRAGMNENT_FAILED_TO_INITIALIZE = 5217;

    /**
     * Log Id for siriusxm sports team fragment on start.
     */
    public static final int SXM_SPORTS_TEAM_FRAGMENT_ON_START = 5218;

    /**
     * Log Id for siriusxm sports team fragment on create dialog.
     */
    public static final int SXM_SPORTS_TEAM_FRAGMENT_ON_CREATE_DIALOG = 5219;

    /**
     * Log Id for siriusxm sports team fragment on dismiss.
     */
    public static final int SXM_SPORTS_TEAM_FRAGMENT_ON_DISMISS = 5220;

    /**
     * Log Id for siriusxm sports team fragment is full screen.
     */
    public static final int SXM_SPORTS_TEAM_FRAGMENT_IS_FULL_SCREEN = 5221;

    /**
     * Log Id for siriusxm sports team fragment on scroll done.
     */
    public static final int SXM_SPORTS_TEAM_FRAGMENT_ON_SCROLL_DONE = 5222;

    /**
     * Log Id for siriusxm sports team fragment live sports onclick.
     */
    public static final int SXM_SUBCATEGORY_FRAGMENT_LIVE_SPORTS_ONCLICK = 5223;

    /**
     * Log Id for siriusxm sports notification fragment on scroll done.
     */
    public static final int SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE = 5227;

    /**
     * Log Id for siriusxm sports notification fragment on click.
     */
    public static final int SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_CLICK = 5228;

    /**
     * Log Id for siriusxm sports notification fragment get resource string exception.
     */
    public static final int SXM_SPORTS_NOTIFICATION_FRAGMENT_GET_RESOURCE_STRING_EXCEPTION = 5229;

    /**
     * Log Id for siriusxm sports notification fragment on item empty.
     */
    public static final int SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_ITEM_EMPTY = 5230;

    /**
     * Log Id for siriusxm sports notification fragment on touch not handled.
     */
    public static final int SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_TOUCH_NOT_HANDLED = 5231;

    /**
     * Log Id for siriusxm sports league fragment on start.
     */
    public static final int SXM_SPORTS_LEAGUE_FRAGMENT_ON_START = 5235;

    /**
     * Log Id for siriusxm sports league fragment on create dialog.
     */
    public static final int SXM_SPORTS_LEAGUE_FRAGMENT_ON_CREATE_DIALOG = 5236;

    /**
     * Log Id for siriusxm sports league fragment on dismiss.
     */
    public static final int SXM_SPORTS_LEAGUE_FRAGMENT_ON_DISMISS = 5237;

    /**
     * Log Id for siriusxm sports league fragment is full screen.
     */
    public static final int SXM_SPORTS_LEAGUE_FRAGMENT_IS_FULL_SCREEN = 5238;

    /**
     * Log Id for siriusxm sports league fragment on scroll done.
     */
    public static final int SXM_SPORTS_LEAGUE_FRAGMENT_ON_SCROLL_DONE = 5239;

    /**
     * Log Id for siriusxm related content fragment name found exception.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_NAME_FOUND_EXCEPTION = 5240;

    /**
     * Log Id for siriusxm related content fragment on view created.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_ON_VIEW_CREATED = 5241;

    /**
     * Log Id for siriusxm related content fragment initialize ui.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_INITIALIZE_UI = 5244;

    /**
     * Log Id for siriusxm related content fragment add related content.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_ADD_RELATED_CONTENT = 5245;

    /**
     * Log Id for siriusxm related content fragment on click.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_ON_CLICK = 5246;

    /**
     * Log Id for siriusxm related content fragment on scroll done.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_ON_SCROLL_DONE = 5247;

    /**
     * Log Id for siriusxm related content fragment on notify related channel list.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_ENTRY = 5248;

    /**
     * Log Id for siriusxm related content fragment dismiss dialog.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_DISMISS_DIALOG = 5249;

    /**
     * Log Id for siriusxm related content view holder.
     */
    public static final int SXM_RELATED_CONTENT_VIEW_HOLDER = 5250;

    /**
     * Log Id for siriusxm play back control fragment on create view.
     */
    public static final int SXM_PLAY_BACK_CONTROL_FRAGMENT_ON_CREATE_VIEW = 5251;

    /**
     * Log Id for siriusxm play back control fragment on destroy.
     */
    public static final int SXM_PLAY_BACK_CONTROL_FRAGMENT_ON_DESTROY = 5252;

    /**
     * Log Id for siriusxm play back control fragment prev icon click.
     */
    public static final int SXM_PLAY_BACK_CONTROL_FRAGMENT_PREV_ICON_CLICK = 5253;

    /**
     * Log Id for siriusxm play back control fragment next icon click.
     */
    public static final int SXM_PLAY_BACK_CONTROL_FRAGMENT_NEXT_ICON_CLICK = 5254;

    /**
     * Log Id for siriusxm play back control fragment click not handled.
     */
    public static final int SXM_PLAY_BACK_CONTROL_FRAGMENT_CLICK_NOT_HANDLED = 5255;

    /**
     * Log Id for siriusxm play back control presenter seek direction.
     */
    public static final int SXM_PLAY_BACK_CONTROL_PRESENTER_SEEK_DIRECTION = 5256;

    /**
     * Log Id for siriusxm play back control presenter seek mode.
     */
    public static final int SXM_PLAY_BACK_CONTROL_PRESENTER_SEEK_MODE = 5257;

    /**
     * Log Id for siriusxm playing fragment on create view.
     */
    public static final int SXM_PLAYING_FRAGMENT_ON_CREATE_VIEW = 5258;

    /**
     * Log Id for siriusxm playing fragment on create bundle null.
     */
    public static final int SXM_PLAYING_FRAGMENT_ON_CREATE_BUNDLE_NULL = 5259;

    /**
     * Log Id for siriusxm playing fragment on attach.
     */
    public static final int SXM_PLAYING_FRAGMENT_ON_ATTACH = 5260;

    /**
     * Log Id for siriusxm playing fragment on destroy.
     */
    public static final int SXM_PLAYING_FRAGMENT_ON_DESTROY = 5261;

    /**
     * Log Id for siriusxm playing fragment add meta data fragment.
     */
    public static final int SXM_PLAYING_FRAGMENT_ADD_META_DATA_FRAGMENT = 5262;

    /**
     * Log Id for siriusxm playing fragment add seek bar control fragment.
     */
    public static final int SXM_PLAYING_FRAGMENT_ADD_SEEK_BAR_CONTROL_FRAGMENT = 5263;

    /**
     * Log Id for siriusxm playing fragment add play back control fragment.
     */
    public static final int SXM_PLAYING_FRAGMENT_ADD_PLAY_BACK_CONTROL_FRAGMENT = 5264;

    /**
     * Log Id for siriusxm playing fragment on click fragment null.
     */
    public static final int SXM_PLAYING_FRAGMENT_ONCLICK_FRAGMENT_NULL = 5265;

    /**
     * Log Id for siriusxm playing fragment set background color.
     */
    public static final int SXM_PLAYING_FRAGMENT_SET_BACKGROUND_COLOR = 5266;

    /**
     * Log Id for siriusxm playing fragment remove background color.
     */
    public static final int SXM_PLAYING_FRAGMENT_REMOVE_BACKGROUND_COLOR = 5267;

    /**
     * Log Id for siriusxm meta data fragment on create view.
     */
    public static final int SXM_META_DATA_FRAGMENT_ONCREATE_VIEW = 5271;

    /**
     * Log Id for siriusxm meta data fragment on click.
     */
    public static final int SXM_META_DATA_FRAGMENT_ONCLICK = 5272;

    /**
     * Log Id for siriusxm meta data fragment on click not handled.
     */
    public static final int SXM_META_DATA_FRAGMENT_ONCLICK_CLICK_NOT_HANDLED = 5273;

    /**
     * Log Id for siriusxm meta data fragment long click not handled.
     */
    public static final int SXM_META_DATA_FRAGMENT_LONG_CLICK_NOT_HANDLED = 5274;

    /**
     * Log Id for siriusxm meta data fragment on destroy.
     */
    public static final int SXM_META_DATA_FRAGMENT_ON_DESTROY = 5275;

    /**
     * Log Id for siriusxm meta data fragment on page selected.
     */
    public static final int SXM_META_DATA_FRAGMENT_ON_PAGE_SELECTED = 5276;

    /**
     * Log Id for siriusxm meta data fragment on page unselected.
     */
    public static final int SXM_META_DATA_FRAGMENT_ON_PAGE_UNSELECTED = 5277;

    /**
     * Log Id for siriusxm meta data fragment on notify related channel list size.
     */
    public static final int SXM_META_DATA_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_SIZE = 5278;

    /**
     * Log Id for siriusxm meta data fragment update album art.
     */
    public static final int SXM_META_DATA_FRAGMENT_UPDATE_ALBUM_ART = 5279;

    /**
     * Log Id for siriusxm meta data fragment set visitor team logo.
     */
    public static final int SXM_META_DATA_FRAGMENT_SET_VISITOR_TEAM_LOGO = 5281;

    /**
     * Log Id for siriusxm meta data fragment set hom team logo.
     */
    public static final int SXM_META_DATA_FRAGMENT_SET_HOME_TEAM_LOGO = 5282;


    /**
     * Log Id for siriusxm meta data fragment add direct tune exception.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_EXCEPTION = 5285;

    /**
     * Log Id for siriusxm meta data fragment add set notification exception.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_SET_NOTIFICATION_EXCEPTION = 5286;

    /**
     * Log Id for siriusxm meta data presenter mcurrent channel info null.
     */
    public static final int SXM_META_DATA_PRESENTER_MCURRENTCHANNELINFO_NULL = 5297;

    /**
     * Log Id for siriusxm meta data presenter on notify meta data change.
     */
    public static final int SXM_META_DATA_PRESENTER_ON_NOTIFY_META_DATA_CHANGE = 5298;

    /**
     * Log Id for siriusxm meta data presenter update live channel info.
     */
    public static final int SXM_META_DATA_PRESENTER_UPDATE_LIVE_CHANNEL_INFO = 5301;

    /**
     * Log Id for siriusxm meta data presenter update live channel info channel name and channel number empty.
     */
    public static final int SXM_META_DATA_PRESENTER_UPDATE_LIVE_CHANNEL_INFO_CHANNELNAME_NUMBER_EMPTY = 5302;

    /**
     * Log Id for siriusxm meta data presenter update sports channel info channel name and channel number empty.
     */
    public static final int SXM_META_DATA_PRESENTER_UPDATE_SPORTS_CHANNEL_INFO_CHANNELNAME_NUMBER_EMPTY = 5303;

    /**
     * Log Id for siriusxm meta data presenter update metadata artist name.
     */
    public static final int SXM_META_DATA_PRESENTER_UPDATE_METADATA_ARTIST_NAME = 5304;

    /**
     * Log Id for siriusxm meta data presenter update metadata metadata info null.
     */
    public static final int SXM_META_DATA_PRESENTER_UPDATE_METADATA_META_DATA_INFO_NULL = 5305;

    /**
     * Log Id for siriusxm meta data presenter update sports metadata metadata info null.
     */
    public static final int SXM_META_DATA_PRESENTER_UPDATE_SPORTS_METADATA_META_DATA_INFO_NULL = 5306;

    /**
     * Log Id for siriusxm meta data presenter set audio feed indicator.
     */
    public static final int SXM_META_DATA_PRESENTER_SET_AUDIO_FEED_INDICATOR = 5307;

    /**
     * Log Id for siriusxm meta data presenter set possesion status indicator.
     */
    public static final int SXM_META_DATA_PRESENTER_SET_POSSESION_STATUS_INDICATOR = 5308;

    /**
     * Log Id for siriusxm meta data presenter set top bottom indicator.
     */
    public static final int SXM_META_DATA_PRESENTER_SET_TOP_BOTTOM_INDICATOR = 5309;

    /**
     * Log Id for siriusxm meta data presenter set visitor favourite indicator.
     */
    public static final int SXM_META_DATA_PRESENTER_SET_VISITOR_FAVOURITE_INDICATOR = 5310;

    /**
     * Log Id for siriusxm meta data presenter set home favourite indicator.
     */
    public static final int SXM_META_DATA_PRESENTER_SET_HOME_FAVOURITE_INDICATOR = 5311;

    /**
     * Log Id for siriusxm meta data presenter handle metadata fall back metadata not available.
     */
    public static final int SXM_META_DATA_PRESENTER_HANDLE_METADATA_FALL_BACK_METADATA_NOTAVAILABLE = 5314;

    /**
     * Log Id for siriusxm meta data presenter kill timer handled.
     */
    public static final int SXM_META_DATA_PRESENTER_KILL_TIMER_HANDLED = 5315;

    /**
     * Log Id for siriusxm tune control fragment notify signal state change direct tune fragment null.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_ON_NOTIFY_SIGNAL_STATE_DIRECT_TUNE_NULL = 5334;

    /**
     * Log Id for siriusxm widget fragment for source selection click event.
     */
    public static final int SXM_WIDGET_FRAGMENT_SRC_SELECTION_CLICK = 5323;

    /**
     * Log Id for siriusxm widget fragment for seek previous click event.
     */
    public static final int SXM_WIDGET_FRAGMENT_SEEK_PREVIOUS_CLICK = 5324;

    /**
     * Log Id for siriusxm widget fragment for seek next click event.
     */
    public static final int SXM_WIDGET_FRAGMENT_SEEK_NEXT_CLICK = 5325;

    /**
     * Log Id for siriusxm widget fragment for play icon click event.
     */
    public static final int SXM_WIDGET_FRAGMENT_PLAY_ICON_CLICK = 5326;

    /**
     * Log Id for siriusxm widget fragment for pause icon click event.
     */
    public static final int SXM_WIDGET_FRAGMENT_PAUSE_ICON_CLICK = 5327;

    /**
     * Log Id for siriusxm widget fragment to represent click not handled.
     */
    public static final int SXM_WIDGET_FRAGMENT_CLICK_NOT_HANDLED = 5328;

    /**
     * Log Id for siriusxm widget fragment to represent live channel name.
     */
    public static final int SXM_WIDGET_FRAGMENT_LIVE_CHANNEL_NAME = 5329;

    /**
     * Log Id for siriusxm widget fragment to represent live channel number.
     */
    public static final int SXM_WIDGET_FRAGMENT_LIVE_CHANNEL_NUMBER = 5330;

    /**
     * Log Id for siriusxm widget fragment to represent live artist name.
     */
    public static final int SXM_WIDGET_FRAGMENT_LIVE_ARTIST_NAME = 5331;

    /**
     * Log Id for siriusxm widget fragment to represent live track name.
     */
    public static final int SXM_WIDGET_FRAGMENT_LIVE_TRACK_NAME = 5332;

    /**
     * Log Id for siriusxm widget fragment to play state.
     */
    public static final int SXM_WIDGET_FRAGMENT_PLAY_STATE = 5333;

    /**
     * Log Id for siriusxm channel list event
     */
    public static final int AIDL_NOTIFY_FILTERED_CHANNEL_LIST = 5335;

    /**
     * Log Id for siriusxm channel change event
     */
    public static final int AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE = 5336;

    /**
     * Log Id for siriusxm channel list event
     */
    public static final int AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE = 5337;

    /**
     * Log Id for siriusxm sports channel list event
     */
    public static final int AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST = 5338;

    /**
     * Log Id for siriusxm sports channel list event
     */
    public static final int AIDL_NOTIFY_FOR_YOU_LIST = 5339;


    /**
     * Log Id for siriusxm getAllNotifications exception.
     */
    public static final int SXM_GET_ALL_NOTIFICATION_EXCEPTION = 5317;

    /**
     *Log id for siriusxm getAllNotificationStatus.
     */
    public static final int SXM_GET_ALL_NOTIFICATIONS_STATUS = 5318;

    /**
     * Log id for siriusxm getContactPhoneNumber exception.
     */
    public static final int SXM_GET_CONTACT_PHONE_NUMBER_EXCEPTION = 5319;

    /**
     * Log id for siriusxm getAllArtistAndSongAlertStatus exception.
     */
    public static final int SXM_GET_ARTIST_AND_SONG_ALERT_STATUS_EXCEPTION = 5320;

    /**
     * Log id for siriusxm getAllSportsAlertTeamStatus exception.
     */
    public static final int SXM_GET_ALL_SPORT_ALERT_TEAM_STATUS = 5321;

    /**
     * Log id for siriusxm onNotifyContactPhoneNumber() in help and support fragment.
     */
    public static final int SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER = 5322;

    /**
     * Log id for siriusxm notify Web address empty value.
     */
    public static final int SXM_HELP_AND_SUPPORT_NOTIFY_WEB_ADDRESS = 5340;

    /**
     * Log id for siriusxm notify web address exception.
     */
    public static final int SXM_SUPPORT_WEB_ADDRESS_EXCEPTION = 5341;

    /**
     * Log id for dial exception.
     */
    public static final int SXM_DIAL_EXCEPTION = 5342;

    /**
     * Log id for getActivePhone exception.
     */
    public static final int SXM_GET_ACTIVE_PHONE_EXCEPTION = 5343;

    /**
     * Log id for isActiveCallAvailable exception.
     */
    public static final int SXM_IS_ACTIVE_CALL_AVAILABLE_EXCEPTION = 5344;

    /**
     * Log Id for sxm toast notification market notification.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_MARKET_NOTIFICATION = 5345;

    /**
     * Log Id for sxm full screen notification market notification logo uri null.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_NOTIFICATION_LOGO_URI_NULL = 5346;

    /**
     * Log Id for sxm toast notification market notification logo uri null.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_MARKET_NOTIFICATION_LOGO_URI_NULL = 5347;

    /**
     * Log Id for sxm full screen notification market notification logo uri set exception.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_NOTIFICATION_LOGO_URI_EXCEPTION = 5348;

    /**
     * Log Id for sxm toast notification market notification logo uri set exception.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_MARKET_NOTIFICATION_LOGO_URI_EXCEPTION = 5349;

    /**
     * Log Id for sxm full screen notification set home logo ui.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_HOMELOGO_UI = 5350;

    /**
     * Log Id for sxm full screen notification set home logo ui logouri exception.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_HOMELOGO_UI_LOGO_URI_EXCEPTION = 5351;

    /**
     * Log Id for sxm full screen notification set home logo ui logouri null.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_HOMELOGO_UI_LOGO_URI_NULL = 5352;

    /**
     * Log Id for sxm full screen notification set home logo ui fallback text.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_HOMELOGO_UI_FALLBACKTEXT = 5353;

    /**
     * Log Id for sxm toast notification set home logo ui.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI = 5354;

    /**
     * Log Id for sxm toast notification set home logo ui logouri exception.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI_LOGO_URI_EXCEPTION = 5355;

    /**
     * Log Id for sxm toast notification set home logo ui logouri null.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI_LOGO_URI_NULL = 5356;

    /**
     * Log Id for sxm toast notification set home logo ui fallback text.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI_FALLBACKTEXT = 5357;

    /**
     * Log Id for sxm full screen notification show popup.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SHOW_POPUP = 5358;

    /**
     * Log Id for sxm toast notification show popup.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SHOW_POPUP = 5359;

    /**
     * Log Id for sxm full screen notification market notification.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_NOTIFICATION = 5360;

    /**
     * Log Id for sxm full screen notification set away logo ui.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_AWAYLOGO_UI = 5361;

    /**
     * Log Id for sxm full screen notification set away logo ui logo uri exception.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_AWAYLOGO_UI_LOGO_URI_EXCEPTION = 5362;

    /**
     * Log Id for sxm full screen notification set away logo uri logo uri is null.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_AWAYLOGO_UI_LOGO_URI_NULL = 5363;

    /**
     * Log Id for sxm full screen notification set away logo fallback text.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_AWAYLOGO_UI_FALLBACKTEXT = 5364;

    /**
     * Log Id for sxm toast notification set away logo ui.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI = 5365;

    /**
     * Log Id for sxm toast notification set away logo ui logo uri exception.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI_LOGO_URI_EXCEPTION = 5366;

    /**
     * Log Id for sxm toast notification set away logo uri logo uri is null.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI_LOGO_URI_NULL = 5367;

    /**
     * Log Id for sxm toast notification set away logo fallback text.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI_FALLBACKTEXT = 5368;

    /**
     * Log Id for sxm toast notification set title ui .
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_TITLE_UI_TITLE_VISIBLE = 5369;

    /**
     * Log Id for sxm toast notification popup on receive.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_POPUP_ON_RECEIVE = 5370;

    /**
     * Log Id for sxm toast notification popup action primary button .
     */
    public static final int SXM_TOAST_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_PRIMARY_BUTTON = 5371;

    /**
     * Log Id for sxm toast notification popup register receiver.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_POPUP_REGISTER_RECEIVER = 5372;

    /**
     * Log Id for sxm toast notification popup unregister receiver.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_POPUP_UNREGISTER_RECEIVER = 5373;

    /**
     * Log Id for sxm toast notification popup user message info null.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_USERMESSAGEINFO_NULL = 5374;

    /**
     * Log Id for sxm toast notification popup dismiss popup.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_DISMISS_POPUP = 5375;

    /**
     * Log Id for sxm toast notification popup dismiss popup receipt number.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = 5376;

    /**
     * Log Id for sxm toast notification popup set current message event visible api failed.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_CURRENT_MESSAGE_EVENT_VISIBLE_API_FAILED = 5377;

    /**
     * Log Id for sxm full screen notification popup user message info null.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_USERMESSAGEINFO_NULL = 5378;

    /**
     * Log Id for sxm full screen notification popup dismiss popup.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_DISMISS_POPUP = 5379;

    /**
     * Log Id for sxm full screen notification popup dismiss popup receipt number.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = 5380;

    /**
     * Log Id for sxm full screen notification popup set current message event visible api failed.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_SET_CURRENT_MESSAGE_EVENT_VISIBLE_API_FAILED = 5381;

    /**
     * Log Id for sxm full screen notification popup register receiver.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_REGISTER_RECEIVER = 5382;

    /**
     * Log Id for sxm full screen notification popup unregister receiver.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_UNREGISTER_RECEIVER = 5383;

    /**
     * Log Id for sxm full screen notification popup on receive.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE = 5384;

    /**
     * Log Id for sxm full screen notification popup action close button .
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_CLOSE = 5385;

    /**
     * Log Id for sxm full screen notification popup action primary button .
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_PRIMARY_BUTTON = 5386;

    /**
     * Log Id for sxm full screen notification popup action primary button .
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_SECONDARY_BUTTON = 5387;

    /**
     * Log Id for sxm notify service state inside playing presenter.
     */
    public static final int SXM_PLAYING_PRESENTER_ON_NOTIFY_SERVICE_STATE = 5391;

    /**
     * Log Id for sxm subscription status change event.
     */
    public static final int SXM_SUBSCRIPTION_STATUS_CHANGE = 5392;

    /**
     * Log Id for siriusxm playback control fragment notify play state.
     */
    public static final int SXM_PLAYBACK_CONTROL_ON_NOTIFY_PLAYSTATE = 5388;

    /**
     * Log Id for sirisuxm progress bar fragment inside onCreate.
     */
    public static final int SXM_PROGRESS_BAR_ONCREATE = 5389;

    /**
     *Log id for siriusxm initialise channel list function.
     */
    public static final int SXM_INITIALISE_CHANNEL_LIST = 5390;

    /**
     * Log id for siriusxm getCurrentLiveProgress exception.
     */
    public static final int SXM_GETCURRENT_LIVE_PROGRESS_EXCEPTION = 5393;

    /**
     * Log id for siriusxm tuneToTeamBroadcast exception.
     */
    public static final int SXM_TUNE_TO_BROADCAST_EXCEPTION = 5394;

    /**
     * Log Id for siriusxm maximum notifications reached.
     */
    public static final int SXM_MAX_NOTIFICATION_FRAGMENT_ON_START = 5395;

    /**
     * Log Id for siriusxm notification on click.
     */
    public static final int SXM_MAX_NOTIFICATION_FRAGMENT_ON_CLICK = 5396;

    /**
     * Log Id for siriusxm tune preset with key error.
     */
    public static final int SXM_TUNE_PRESET_WITH_KEY_ERROR = 5397;

    /**
     * Log Id for siriusxm for home team channel number.
     */
    public static final int SXM_META_DATA_PRESENTER_HOME_CHANNEL = 5398;

    /**
     * Log Id for siriusxm for away team channel number.
     */
    public static final int SXM_META_DATA_PRESENTER_AWAY_CHANNEL = 5399;

    /**
     * Log Id for siriusxm for list size after for you tile added..
     */
    public static final int SXM_SUPER_CATEGORY_GRID_ADD_FOR_YOU_TILE = 5400;

    /**
     * Log Id for siriusxm super category size
     */
    public static final int SXM_SUPER_CATEGORY_GRID_NOTIFY_SUPER_CATEGORY_LIST = 5401;

    /**
     * Log Id for siriusxm category size
     */
    public static final int SXM_CATEGORY_ON_NOTIFY_CATEGORY_LIST = 5402;

    /**
     * Log Id for siriusxm category size from service
     */
    public static final int SXM_CATEGORY_CATEGORY_LIST_FROM_SERVICE = 5403;

    /**
     * Log Id for siriusxm category size after adding live sports from service
     */
    public static final int SXM_CATEGORY_CATEGORY_LIST_WITH_LIVE_SPORTS = 5404;

    /**
     * Log Id for siriusxm category live sports list size
     */
    public static final int SXM_CATEGORY_LIVE_SPORTS_LIST_SIZE = 5405;

    /**
     * Log Id for siriusxm category live sports list size
     */
    public static final int SXM_SUB_CATEGORY_ON_NOTIFY_CHANNEL = 5406;

    /**
     * Log Id for siriusxm live sports list size.
     */
    public static final int SXM_LIVE_SPORTS_ON_NOTIFY_LIST = 5407;

    /**
     * Log Id for siriusxm For you list size.
     */
    public static final int SXM_FOR_YOU_ON_NOTIFY_LIST = 5408;

    /**
     * Log Id for siriusxm AwayTeam Abvn.
     */
    public static final int SXM_FOR_YOU_AWAY_TEAM_ABVB = 5409;

    /**
     * Log Id for siriusxm HomeTeam Abvn.
     */
    public static final int SXM_FOR_YOU_HOME_TEAM_ABVB = 5410;

    /**
     * Log Id for siriusxm Away Team logo.
     */
    public static final int SXM_FOR_YOU_AWAY_TEAM_LOGO = 5411;

    /**
     * Log Id for siriusxm Home Team logo.
     */
    public static final int SXM_FOR_YOU_HOME_TEAM_LOGO = 5412;

    /**
     * Log Id for siriusxm Channel name.
     */
    public static final int SXM_FOR_YOU_CHANNEL_NAME = 5413;

    /**
     * Log Id for siriusxm Channel logo.
     */
    public static final int SXM_FOR_YOU_CHANNEL_LOGO = 5414;

    /**
     * Log Id for siriusxm for you contextual banner.
     */
    public static final int SXM_FOR_YOU_LIVE_CHANNEL_CONTEXTUAL_BANNER = 5415;

    /**
     * Log Id for siriusxm sub category channel logo.
     */
    public static final int SXM_SUB_CATEGORY_PRESENTER_CHANNEL_LOGO = 5416;

    /**
     * Log Id for siriusxm sub category channel logo.
     */
    public static final int SXM_SUB_CATEGORY_PRESENTER_CHANNEL_NAME = 5417;

    /**
     * Log Id for siriusxm sub category live sports home logo.
     */
    public static final int SXM_SUB_CATEGORY_LIVE_PRESENTER_HOME_LOGO = 5418;

    /**
     * Log Id for siriusxm sub category live sports home abvn.
     */
    public static final int SXM_SUB_CATEGORY_LIVE_PRESENTER_HOME_ABVN = 5419;

    /**
     * Log Id for siriusxm sub category live sports away team logo.
     */
    public static final int SXM_SUB_CATEGORY_LIVE_PRESENTER_AWAY_LOGO = 5420;

    /**
     * Log Id for siriusxm sub category live sports home abvn.
     */
    public static final int SXM_SUB_CATEGORY_LIVE_PRESENTER_AWAY_ABVN = 5421;

    /**
     * Log Id for siriusxm progress bar live progress notify.
     */
    public static final int SXM_PROGRESS_BAR_TIME_STAMP = 5455;

    /**
     * Log Id for siriusxm progress bar buffer percent.
     */
    public static final int SXM_PROGRESS_BAR_BUFFER_PERCENT = 5456;

    /**
     * Log Id for siriusxm progress bar total buffer percent.
     */
    public static final int SXM_PROGRESS_BAR_TOTAL_BUFFER = 5457;

    /**
     * Log Id for siriusxm settings sports alert status.
     */
    public static final int SXM_SETTINGS_SPORTS_ALERT_STATUS = 5458;

    /**
     * Log Id for siriusxm settings artist alert status.
     */
    public static final int SXM_SETTINGS_ARTIST_ALERT_STATUS = 5459;

    /**
     * Log Id for siriusxm settings tune start status.
     */
    public static final int SXM_SETTINGS_TUNE_START_STATUS = 5460;

    /**
     * Log Id for siriusxm settings subsription status.
     */
    public static final int SXM_SETTINGS_SUBSCRIPTION_STATUS = 5461;

    /**
     * Log Id for siriusxm settings block explicit status.
     */
    public static final int SXM_SETTINGS_BLOCK_EXPLICIT_STATUS = 5462;

    /**
     * Log Id for siriusxm settings all notifications status.
     */
    public static final int SXM_SETTINGS_ALL_NOTIFICATION_STATUS = 5463;

    /**
     * Log Id for siriusxm related content list size.
     */
    public static final int SXM_RELATED_CONTENT_LIST_SIZE = 5464;

    /**
     * Log Id for siriusxm popup queue id.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_QUEUEID = 5422;

    /**
     * Log Id for siriusxm popup receipt no.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_RECEIPTNO = 5423;

    /**
     * Log Id for siriusxm show popup exception .
     */
    public static final int SXM_TOAST_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_SHOW_POPUP_EXCEPTION = 5424;

    /**
     * Log Id for sirius xm toast popup action close .
     */
    public static final int SXM_TOAST_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_CLOSE = 5425;

    /**
     * Log Id for sirius xm toast popup listener display status.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_LISTENER_ONSTATECHANGED_DISPLAYSTATUS = 5426;

    /**
     * Log Id for sirius xm toast popup listener auto dismissed notification.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_LISTENER_ONSTATECHANGED_AUTODISMISSED = 5427;

    /**
     * Log Id for sirius xm popup queue id.
     */
    public static final int SXM_FULLSCREEN_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_QUEUEID = 5428;

    /**
     * Log Id for sirius xm  receipt no.
     */
    public static final int SXM_FULLSCREEN_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_RECEIPTNO = 5429;

    /**
     * Log Id for sirius xm popup queue id in on receive.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_QUEUE_ID = 5430;

    /**
     * Log Id for sirius xm popup queue id in on receive.
     */
    public static final int SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_QUEUE_ID = 5431;

    /**
     * Log Id for sirius xm toast popup listener display status.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_LISTENER_ONSTATECHANGED_DISPLAYSTATUS = 5432;

    /**
     * Log Id for sirius xm toast popup listener auto dismissed notification.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_LISTENER_ONSTATECHANGED_AUTODISMISSED = 5433;

    /**
     * Log Id for aidl notification received in media live model.
     */
    public static final int SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_NOTIFICATION = 5434;

    /**
     * Log Id for aidl screen navigation event received in media live model.
     */
    public static final int SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT = 5435;

    /**
     * Log Id for screen name in screen navigation event received in media live model.
     */
    public static final int SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT_SCREEN = 5436;

    /**
     * Log Id for param name in screen navigation event received in media live model.
     */
    public static final int SXM_MLM_RECEIVED_AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT_PARAM = 5437;

    /**
     * Log Id for call in progress while click on dial a phone button.
     */
    public static final int SXM_MLM_RECEIVED_SCREEN_NAVIGATION_EVENT_DIAL_PHONE_CALL_PROGRESS = 5438;

    /**
     * Log Id for active phone is null.
     */
    public static final int SXM_MLM_RECEIVED_SCREEN_NAVIGATION_EVENT_ACTIVE_PHONE_NULL = 5439;

    /**
     * Log Id for receiving artist and song notification in media live model.
     */
    public static final int SXM_MLM_RECEIVED_AIDL_NOTIFY_ARTIST_AND_SONG_NOTIFICATION = 5440;

    /**
     * Log Id for set artist and song notification  api called.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADDSETARTISTNOTIFICATION_CALLED = 5441;

    /**
     * Log Id for get sports details api called.
     */
    public static final int SXM_META_DATA_FRAGMENT_GETSPORTSDETAILS_CALLED = 5442;

    /**
     * Log Id for no api called.
     */
    public static final int SXM_META_DATA_FRAGMENT_NO_SPORTS_ARTIST_API_CALLED = 5443;

    /**
     * Log Id for dialog fragment is null.
     */
    public static final int SXM_META_DATA_FRAGMENT_DIALOGFRAGMENT_NOT_NULL = 5444;

    /**
     * Log Id for fragment manger is null.
     */
    public static final int SXM_META_DATA_FRAGMENT_FRAGMENTMANAGER_NULL = 5445;

    /**
     * Log Id for alert info null.
     */
    public static final int SXM_META_DATA_FRAGMENT_ALERT_INFO_NULL = 5446;

    /**
     * Log Id for current sports details event.
     */
    public static final int SXM_META_DATA_FRAGMENT_RECEIVED_CURRENT_SPORTS_DETAILS_EVENT = 5447;

    /**
     * Log Id for sports alert null.
     */
    public static final int SXM_META_DATA_FRAGMENT_SPORTSALERT_NULL = 5448;

    /**
     * Log Id for dialog fragment is null.
     */
    public static final int SXM_META_DATA_FRAGMENT_DIALOGFRAGMENT_NULL_SPORTS = 5449;

    /**
     * Log Id for fragment manger is null.
     */
    public static final int SXM_META_DATA_FRAGMENT_FRAGMENTMANAGER_NULL_SPORTS = 5450;

    /**
     * Log Id for is enabled value.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_ISENABLED_VALUE = 5451;

    /**
     * Log Id for tile type invalid.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_TILETYPE_INVALID = 5452;

    /**
     * Log Id for artist and song available.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_ARTIST_SONG_AVAILABLE = 5453;

    /**
     * Log Id for song available.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_SONG_AVAILABLE = 5454;

    /**
     * Log Id for artist available.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_ARTIST_AVAILABLE = 5466;

    /**
     * Log Id for musical layout creator un available.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_MUSICLAYOUTCREATOR_UNAVAILABLE = 5467;

    /**
     * Log Id for current count for added notification.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_CURRENT_COUNT = 5468;

    /**
     * Log Id for set sport dialog dismiss.
     */
    public static final int SXM_SET_SPORTS_DISMISS_DIALOG = 5469;

    /**
     * Log Id for set sports add remove api call team id .
     */
    public static final int SXM_SET_SPORTS_ADD_REMOVE_API_TEAMID_AWAY = 5470;

    /**
     * Log Id for set sports add remove api call league id .
     */
    public static final int SXM_SET_SPORTS_ADD_REMOVE_API_LEAGUEID_AWAY = 5471;

    /**
     * Log Id for set sports add api called.
     */
    public static final int SXM_SET_SPORTS_ADD_API_CALLED_AWAY = 5472;

    /**
     * Log Id for set sports remove api called.
     */
    public static final int SXM_SET_SPORTS_REMOVE_API_CALLED_AWAY = 5473;

    /**
     * Log Id for set sports add remove api call team id .
     */
    public static final int SXM_SET_SPORTS_ADD_REMOVE_API_TEAMID_HOME = 5474;

    /**
     * Log Id for set sports add remove api call league id .
     */
    public static final int SXM_SET_SPORTS_ADD_REMOVE_API_LEAGUEID_HOME = 5475;

    /**
     * Log Id for set sports add api called.
     */
    public static final int SXM_SET_SPORTS_ADD_API_CALLED_HOME = 5476;

    /**
     * Log Id for set sports remove api called.
     */
    public static final int SXM_SET_SPORTS_REMOVE_API_CALLED_HOME = 5477;

    /**
     * Log Id for alert info.
     */
    public static final int SXM_SET_SPORTS_UPDATEVIEW_ALERTINFO = 5478;

    /**
     * Log Id for is enabled value.
     */
    public static final int SXM_SET_SPORTS_NOTIFICATION_ISENABLED_VALUE = 5479;

    /**
     * Log Id for set sports tile type invalid.
     */
    public static final int SXM_SET_SPORTS_NOTIFICATION_TILETYPE_INVALID = 5480;

    /**
     * Log Id for set sports home tile clicked.
     */
    public static final int SXM_SET_SPORTS_NOTIFICATION_HOME_TILE_CLICK = 5481;

    /**
     * Log Id for set sports away tile clicked.
     */
    public static final int SXM_SET_SPORTS_NOTIFICATION_AWAY_TILE_CLICK = 5482;

    /**
     * Log Id for set sports home tile max count.
     */
    public static final int SXM_SET_SPORTS_NOTIFICATION_HOME_TILE_CLICK_MAXCOUNT = 5483;

    /**
     * Log Id for set sports away tile max count.
     */
    public static final int SXM_SET_SPORTS_NOTIFICATION_AWAY_TILE_CLICK_MAXCOUNT = 5484;

    /**
     * Log Id for set sports layout creator away team name.
     */
    public static final int SXM_SET_SPORTS_LAYOUTCREATOR_AWAYTEAMNAME = 5485;

    /**
     * Log Id for set sports layout creator home team name.
     */
    public static final int SXM_SET_SPORTS_LAYOUTCREATOR_HOMETEAMNAME = 5486;

    /**
     * Log Id for set sports layout creator home logo uri.
     */
    public static final int SXM_SET_SPORTS_LAYOUTCREATOR_HOMELOGOURI = 5487;

    /**
     * Log Id for set sports layout creator away logo uri.
     */
    public static final int SXM_SET_SPORTS_LAYOUTCREATOR_AWAYLOGOURI = 5488;

    /**
     * Log Id for set sports layout creator away logo abvsn.
     */
    public static final int SXM_SET_SPORTS_LAYOUTCREATOR_AWAYLOGOABVSN = 5489;

    /**
     * Log Id for set sports layout creator home logo abvsn.
     */
    public static final int SXM_SET_SPORTS_LAYOUTCREATOR_HOMELOGOABVSN = 5490;

    /**
     * Log Id for set sports layout creator maximum alert set count.
     */
    public static final int SXM_SET_SPORTS_LAYOUTCREATOR_MAXCURRENTCOUNT = 5491;

    /**
     * Log Id for set sports notify channel change.
     */
    public static final int SXM_SET_SPORTS_NOTIFICATION_ON_NOTIFY_CHANELCHANGE = 5492;

    /**
     * Log Id for set sports no sports channel type.
     */
    public static final int SXM_SET_SPORTS_UPDATEVIEW_NO_SPORTSCHANNEL_TYPE = 5493;

    /**
     * Log Id for phone connected in full screen notification.
     */
    public static final int SXM_FULL_SCREEN_ON_RECEIVE_PRIMARY_BUTTON_PHONE_CONNECTED = 5494;

    /**
     * Log Id for no phone connected in full screen notification.
     */
    public static final int SXM_FULL_SCREEN_ON_RECEIVE_PRIMARY_BUTTON_NO_PHONE_CONNECTED = 5495;

    /**
     * Log Id for phone connected in toast notification.
     */
    public static final int SXM_TOAST_ON_RECEIVE_PRIMARY_BUTTON_PHONE_CONNECTED = 5496;

    /**
     * Log Id for no phone connected in toast notification.
     */
    public static final int SXM_TOAST_ON_RECEIVE_PRIMARY_BUTTON_NO_PHONE_CONNECTED = 5497;

    /**
     * Log Id for is phone connected status.
     */
    public static final int SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED = 5498;

    /**
     * Log Id for primary button text.
     */
    public static final int SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_PRIMARYBUTTONTEXT = 5499;

    /**
     * Log Id for is phone connected status.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED = 5500;

    /**
     * Log Id for primary button text.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_PRIMARYBUTTONTEXT = 5501;

    /**
     * Log Id for fav sports team list size.
     */
    public static final int SXM_SPORTS_ALERT_FAV_LIST_SIZE = 5506;

    /**
     * Log Id for sxm metadata notify event.
     */
    public static final int SXM_METADATA_NOTIFYEVENT = 5507;

    /**
     * Log Id for sxm metadata screen navigation event.
     */
    public static final int SXM_META_DATA_FRAGMENT_SCREEN_NAVIGATION_EVENT = 5508;

    /**
     * Log Id for screen size.
     */
    public static final int SCREEN_SIZE_SETTINGS_ADAPTER = 5509;

    /**
     * Log Id for siriusxm multi pane browse fragment context is null.
     */
    public static final int SXM_MULTI_PANE_BROWSE_FRAGMENT_CONTEXT_NULL = 5510;

    /**
     * Log Id for siriusxm multi pane browse fragment BankScroller Fragment tag is null .
     */
    public static final int SXM_MULTI_PANE_BROWSE_FRAGMENT_TAG_NULL = 5511;

    /**
     * Log Id for fragment tag null.
     */
    public static final int SXM_MULTIPANE_BROWSE_FRAGMENT_TAG_NULL = 5513;

    /**
     * Log Id for fragment context null.
     */
    public static final int SXM_MULTIPANE_BROWSE_FRAGMENT_CONTEXT_NULL = 5514;

    /**
     * Variable to represent mixed preset tune request start status.
     */
    public static final int MIXED_PRESET_START_TIMER_TUNE_REQUEST = 5515;

    /**
     * Variable to represent mixed preset timer on finish executed..
     */
    public static final int MIXED_PRESET_START_TIMER_ONFINISH = 5516;

    /**
     * Variable to represent mixed preset tune request start status.
     */
    public static final int MIXED_PRESET_TUNE_REQUEST_KILL_TIMER = 5517;

    /**
     * Log Id browse filtered category list super category name.
     */
    public static final int SXM_BROWSE_CATEGORY_PRESENTER_GET_FILTERED_CATEGORY_LIST_CATEGORY_NAME = 5518;

    /**
     * Log Id browse get image uri string type.
     */
    public static final int SXM_BROWSE_CATEGORY_PRESENTER_GET_IMAGE_URI_STRING = 5519;

    /**
     * Log Id browse set live sports availability.
     */
    public static final int SXM_BROWSE_CATEGORY_PRESENTER_SET_LIVE_SPORTS_AVAILABILITY = 5520;

    /**
     * Log Id meta data audio availability.
     */
    public static final int SXM_META_DATA_PRESENTER_AUDIO_AVAILABILITY = 5521;

    /**
     * Log Id meta data signal availability.
     */
    public static final int SXM_META_DATA_PRESENTER_SIGNAL_AVAILABILITY = 5522;

    /**
     * Log Id meta data antenna availability.
     */
    public static final int SXM_META_DATA_PRESENTER_ANTENNA_AVAILABILITY = 5523;

    /**
     * Log Id for check subscription status.
     */
    public static final int SXM_PLAYING_PRESENTER_CHECK_SUBSCRIPTION_STATUS = 5524;

    /**
     * Log Id for Related content item position.
     */
    public static final int SXM_RELATED_PRESENTER_POSITION = 5525;

    /**
     * Log Id for Related content item position.
     */
    public static final int SXM_SUB_CATEGORY_PRESENTER_SUPER_CATEGORY_NAME = 5526;

    /**
     * Log Id for Related content item position.
     */
    public static final int SXM_SUB_CATEGORY_PRESENTER_CATEGORY_NAME = 5527;

    /**
     * Log Id for away team abbreviation.
     */
    public static final int SXM_SUB_CATEGORY_LIVE_AWAY_TEAM_ABVN = 5528;

    /**
     * Log Id for home team abbreviation.
     */
    public static final int SXM_SUB_CATEGORY_LIVE_HOME_TEAM_ABVN = 5529;

    /**
     * Log Id for fragment context null.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_TYPE = 5530;

    /**
     * Log Id browse presenter onNotify service state.
     */
    public static final int SXM_BROWSE_PRESENTER_ON_NOTIFY_SERVICE_STATE = 5531;

    /**
     * Log Id browse super category presenter onNotify service state.
     */
    public static final int SXM_BROWSE_SUPER_CATEGORY_PRESENTER_ON_NOTIFY_SERVICE_STATE = 5532;

    /**
     * Log Id browse category hash list super category name.
     */
    public static final int SXM_BROWSE_CATEGORY_PRESENTER_HASH_LIST_SUPER_CATEGORY_NAME = 5533;

    /**
     * Log Id for storing mixed preset tune request event.
     */
    public static final int SXM_MIXED_PRESET_ITEM_TUNE_REQUEST_EVENT = 5534;

    /**
     * Log Id for storing siriusxm channel name in mixed preset view holder.
     */
    public static final int SXM_MIXED_PRESET_CHANNEL_NAME = 5535;

    /**
     * Log Id for storing mixed preset highlight index.
     */
    public static final int MIXED_PRESESET_HIGHLIGHT_INDEX_ADAPTER = 5536;

    /**
     * Variable to represent profile change status.
     */
    public static final int SXM_SUBSCRIPTION_MODAL_PROFILE_CHANGE = 5537;

    /**
     * Variable to represent profile change status.
     */
    public static final int SXM_FULLSCREEN_NOTIFICATION_PROFILE_CHANGE = 5538;

    /**
     * Variable to represent profile change status.
     */
    public static final int SXM_TOAST_NOTIFICATION_PROFILE_CHANGE = 5539;

    /**
     * Variable to represent init sports league fragment.
     */
    public static final int SXM_INIT_SPORTS_LEAGUE_FRAGMENT = 5540;

    /**
     * Variable to represent init sports league fragment failed.
     */
    public static final int SXM_INIT_SPORTS_LEAGUE_FRAGMENT_FAILED = 5541;

    /**
     * Variable to represent sport league fragment on create view.
     */
    public static final int SXM_SPORTS_LEAGUE_FRAGMENT_ON_CREATE_VIEW = 5542;

    /**
     * Variable to represent init sports team fragment.
     */
    public static final int SXM_INIT_SPORTS_TEAM_FRAGMENT = 5543;

    /**
     * Variable to represent set sports league fragment.
     */
    public static final int SXM_SET_ADAPTER_SPORTS_LEAGUE_FRAGMENT = 5544;

    /**
     * Variable to represent set sports team fragment.
     */
    public static final int SXM_SET_ADAPTER_SPORTS_TEAM_FRAGMENT = 5545;

    /**
     * Variable to represent ForYou Fragment Tune knob Browse enter.
     */
    public static final int SXM_FORYOU_TUNEKNOB_BROWSEENTER_ENTRY = 5546;

    /**
     * Variable to represent ForYou Fragment Tune knob right step size.
     */
    public static final int SXM_FORYOU_TUNEKNOB_RIGHT_STEPSIZE = 5547;

    /**
     * Variable to represent ForYou Fragment Tune knob right selected position.
     */
    public static final int SXM_FORYOU_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5548;

    /**
     * Variable to represent ForYou Fragment Tune knob left step size.
     */
    public static final int SXM_FORYOU_TUNEKNOB_LEFT_STEPSIZE = 5549;

    /**
     * Variable to represent ForYou Fragment Tune knob left selected position.
     */
    public static final int SXM_FORYOU_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5550;

    /**
     * Variable to represent Sub Category Fragment Tune knob browse enter.
     */
    public static final int SXM_SUBCATEGORY_TUNEKNOB_BROWSEENTER_ENTRY = 5551;

    /**
     * Variable to represent Sub Category Fragment Tune knob right step size.
     */
    public static final int SXM_SUBCATEGORY_TUNEKNOB_RIGHT_STEPSIZE = 5552;

    /**
     * Variable to represent Sub Category Fragment Tune knob right selected position.
     */
    public static final int SXM_SUBCATEGORY_TUNEKNOB_RIGHT_HIGHTLIGHT_POS = 5553;

    /**
     * Variable to represent Sub Category Fragment Tune knob left step size.
     */
    public static final int SXM_SUBCATEGORY_TUNEKNOB_LEFT_STEPSIZE = 5554;

    /**
     * Variable to represent Sub Category Fragment Tune knob right selected position.
     */
    public static final int SXM_SUBCATEGORY_TUNEKNOB_LEFT_HIGHTLIGHT_POS = 5555;

    /**
     * Variable to represent Live sports Sub Category Fragment Tune knob browse enter.
     */
    public static final int SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_BROWSEENTER_ENTRY = 5556;

    /**
     * Variable to represent Live sports Sub Category Fragment Tune knob left step size.
     */
    public static final int SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_LEFT_STEPSIZE = 5557;

    /**
     * Variable to represent Live sports Sub Category Fragment Tune knob right step size.
     */
    public static final int SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_RIGHT_STEPSIZE = 5558;

    /**
     * Variable to represent Live sports Sub Category Fragment Tune knob right selected position.
     */
    public static final int SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5559;

    /**
     * Variable to represent Live sports Sub Category Fragment Tune knob left selected position.
     */
    public static final int SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5560;

    /**
     * Variable to represent Help and Support Fragment Tune knob browse enter.
     */
    public static final int SXM_HELP_AND_SUPPORT_TUNEKNOB_BROWSEENTER_ENTRY = 5661;

    /**
     * Variable to represent artist song notification fragment tune knob browse enter.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_BROWSEENTER_ENTRY = 5562;

    /**
     * Variable to represent artist song notification fragment tune knob right step size.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_STEPSIZE = 5563;

    /**
     * Variable to represent artist song notification fragment tune knob right selected position.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5564;

    /**
     * Variable to represent artist song notification fragment tune knob left step size.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_STEPSIZE = 5565;

    /**
     * Variable to represent artist song notification fragment tune knob left selected position.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5566;

    /**
     * Variable to represent artist song notification fragment tune knob next selected position.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_ENABLED_ITEM_FLAG = 5567;

    /**
     * Variable to represent artist song notification fragment tune knob right tile item enabled.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_ITEMENABLE = 5568;

    /**
     * Variable to represent artist song notification fragment tune knob left tile item enabled.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_ITEMENABLE = 5569;

    /**
     * Variable to represent sports league fragment tune knob bowse enter.
     */
    public static final int SXM_SPORTS_LEAGUE_TUNEKNOB_BROWSEENTER_ENTRY = 5570;

    /**
     * Variable to represent sports league fragment tune knob right step size.
     */
    public static final int SXM_SPORTS_LEAGUE_TUNEKNOB_RIGHT_STEPSIZE = 5571;

    /**
     * Variable to represent sports league fragment tune knob right selected position.
     */
    public static final int SXM_SPORTS_LEAGUE_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5572;

    /**
     * Variable to represent sports league fragment tune knob right step size.
     */
    public static final int SXM_SPORTS_LEAGUE_TUNEKNOB_LEFT_STEPSIZE = 5573;

    /**
     * Variable to represent sports league fragment tune knob right selected position.
     */
    public static final int SXM_SPORTS_LEAGUE_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5574;

    /**
     * Variable to represent sports notification fragment tune knob browse enter.
     */
    public static final int SXM_SPORTS_NOTIFICATION_TUNEKNOB_BROWSEENTER_ENTRY = 5575;

    /**
     * Variable to represent sports notification fragment tune knob right step size.
     */
    public static final int SXM_SPORTS_NOTIFICATION_TUNEKNOB_RIGHT_STEPSIZE = 5576;

    /**
     * Variable to represent sports notification fragment tune knob right selected position.
     */
    public static final int SXM_SPORTS_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5577;

    /**
     * Variable to represent sports notification fragment tune knob left step size.
     */
    public static final int SXM_SPORTS_NOTIFICATION_TUNEKNOB_LEFT_STEPSIZE = 5578;

    /**
     * Variable to represent sports notification fragment tune knob left selected position.
     */
    public static final int SXM_SPORTS_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5579;

    /**
     * Variable to represent sports notification fragment tune knob next selected position.
     */
    public static final int SXM_SPORTS_NOTIFICATION_TUNEKNOB_ENABLED_ITEM_FLAG = 5580;

    /**
     * Variable to represent sports team fragment tune knob browse enter.
     */
    public static final int SXM_SPORTS_TEAM_TUNEKNOB_BROWSEENTER = 5581;

    /**
     * Variable to represent sports team fragment tune knob right step size.
     */
    public static final int SXM_SPORTS_TEAM_TUNEKNOB_RIGHT_STEPSIZE = 5582;

    /**
     * Variable to represent sports team fragment tune knob right selected position.
     */
    public static final int SXM_SPORTS_TEAM_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5583;

    /**
     * Variable to represent sports team fragment tune knob left step size.
     */
    public static final int SXM_SPORTS_TEAM_TUNEKNOB_LEFT_STEPSIZE = 5584;

    /**
     * Variable to represent sports team fragment tune knob right selected position.
     */
    public static final int SXM_SPORTS_TEAM_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5585;

    /**
     * Variable to represent notification fragment tune knob browse enter.
     */
    public static final int SXM_NOTIFICATION_TUNEKNOB_BROWSEENTER_ENTRY = 5586;

    /**
     * Variable to represent notification fragment tune knob right step size.
     */
    public static final int SXM_NOTIFICATION_TUNEKNOB_RIGHT_STEPSIZE = 5587;

    /**
     * Variable to represent notification fragment tune knob right selected position.
     */
    public static final int SXM_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5588;

    /**
     * Variable to represent notification fragment tune knob left step size.
     */
    public static final int SXM_NOTIFICATION_TUNEKNOB_LEFT_STEPSIZE = 5589;

    /**
     * Variable to represent notification fragment tune knob left selected position.
     */
    public static final int SXM_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5590;

    /**
     * Variable to represent SXM settings list fragment tune knob browse enter.
     */
    public static final int SXM_SETTINGS_LIST_TUNEKNOB_BROWSEENTER_ENTRY = 5591;

    /**
     * Variable to represent SXM settings list fragment tune knob right step size.
     */
    public static final int SXM_SETTINGS_LIST_TUNEKNOB_RIGHT_STEPSIZE = 5592;

    /**
     * Variable to represent SXM settings list fragment tune knob right selected position.
     */
    public static final int SXM_SETTINGS_LIST_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5593;

    /**
     * Variable to represent SXM settings list fragment tune knob left step size.
     */
    public static final int SXM_SETTINGS_LIST_TUNEKNOB_LEFT_STEPSIZE = 5594;

    /**
     * Variable to represent SXM settings list fragment tune knob left selected position.
     */
    public static final int SXM_SETTINGS_LIST_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5595;

    /**
     * Variable to represent SXM playback control fragment next channel index.
     */
    public static final int SXM_PLAYBACK_CONTROL_FRAGMENT_CHANNEL_INDEX = 5596;

    /**
     * Variable to represent SXM playback control fragment linear tuner callback is null.
     */
    public static final int SXM_PLAYBACK_CONTROL_FRAGMENT_LINEAR_TUNER_CALLBACK_NULL = 5597;

    /**
     * Variable to represent SXM channel name while in loading state.
     */
    public static final int SXM_LOADING_STATE_CHANNEL_NAME = 5598;

    /**
     * Variable to represent channel data received is null.
     */
    public static final int SXM_LOADING_STATE_INFO_NULL = 5599;

    /**
     * Variable to represent driver distraction state in sports notification.
     */
    public static final int SXM_SPORTS_NOTIFICATION_DRIVER_DISTRACTION_STATE = 5600;

    /**
     * Variable to represent driver distraction state in artist and song adapter.
     */
    public static final int SXM_ARTIST_SONG_ADAPTER_DRIVER_DISTRACTION_STATE = 5601;

    /**
     * Variable to represent driver distraction enabled state.
     */
    public static final int SXM_SPORTS_NOTIFICATION_DRIVER_DISTRACTION_ENABLED = 5602;

    /**
     * Variable to represent preset details in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_HARDKEY_PRESET_DETAILS = 5603;

    /**
     * Variable to represent tune preset key in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_TUNE_PRESET_WITH_KEY = 5604;

    /**
     * Variable to represent tune preset key with channel number in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_TUNE_PRESET_WITH_KEY_CHNUM = 5605;

    /**
     * Variable to represent tune preset key without channel number in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_TUNE_PRESET_WITH_KEY_NOT_CHNUM = 5606;

    /**
     * Variable to represent Category Fragment Tune knob browse enter.
     */
    public static final int SXM_CATEGORY_TUNEKNOB_BROWSEENTER_ENTRY = 5607;

    /**
     * Variable to represent Category Fragment Tune knob right step size.
     */
    public static final int SXM_CATEGORY_TUNEKNOB_RIGHT_STEPSIZE = 5608;

    /**
     * Variable to represent Category Fragment Tune knob right selected position.
     */
    public static final int SXM_CATEGORY_TUNEKNOB_RIGHT_HIGHLIGHT_POS = 5609;

    /**
     * Variable to represent Category Fragment Tune knob left step size.
     */
    public static final int SXM_CATEGORY_TUNEKNOB_LEFT_STEPSIZE = 5610;

    /**
     * Variable to represent Category Fragment Tune knob left selected position.
     */
    public static final int SXM_CATEGORY_TUNEKNOB_LEFT_HIGHLIGHT_POS = 5611;

    /**
     * Variable to store Preset bank position after updating scroll.
     */
    public static final int SXM_UPDATE_SCROLL_POSITION = 5612;

    /**
     * Variable to store application details on preset hardkey.
     */
    public static final int SXM_PRESET_BUTTON_APP_DETAIL = 5621;

    /**
     * Variable to represent preset hardkey not pressed.
     */
    public static final int SXM_PRESET_BUTTON_NOT_PRESSED = 5622;

    /**
     * Variable to represent next preset hardkey.
     */
    public static final int SXM_HARDKEY_NEXT_PRESET = 5623;

    /**
     * Variable to represent previous preset hardkey.
     */
    public static final int SXM_HARDKEY_PREV_PRESET = 5624;

    /**
     * Variable to represent empty list highlight position hardkey.
     */
    public static final int SXM_CHECKEMPTY_LIST_HIGHLIGHT_POS = 5625;

    /**
     * Variable to represent empty list preset hardkey.
     */
    public static final int SXM_CHECKEMPTY_LIST_HIGHLIGHT_POS_INVALID = 5626;

    /**
     * Variable to represent preset hardkey details.
     */
    public static final int SXM_HARDKEY_PRESET_DETAILS = 5627;

    /**
     * Variable to represent preset hardkey details.
     */
    public static final int SXM_PRESET_HARDKEY_INFO = 5628;

    /**
     * Variable to represent channel content of preset list.
     */
    public static final int SXM_MIXED_PRESET_FRAGMENT_SHORT_PRESS_CHCONTENT = 5630;

    /**
     * Variable to represent SiriusXM notification manager.
     */
    public static final int SXM_NOTIFICATION_CENTER_MANAGER = 5631;

    /**
     * Variable to represent SiriusXM toast notification listener.
     */
    public static final int SXM_TOAST_NOTIFICATIONS_LISTENER = 5632;

    /**
     * Variable to store sxm preset content.
     */
    public static final int SXM_PRESET_CONTENT = 5629;

    /**
     * Variable to represent MixedPreset flag details.
     */
    public static final int MIXED_PRESET_ONCREATE_FLAG_STATUS = 5633;

    /**
     * Variable to represent MixedPreset highlight details.
     */
    public static final int MIXED_PRESET_REFRESHADAPTER_SETHIGHLIGHT = 5634;

    /**
     * Variable to represent MixedPreset highlight preset item details.
     */
    public static final int MIXED_PRESET_HIGHLIGHTPRESETITEM = 5635;

    /**
     * Variable to represent MixedPreset preset highlight operation details.
     */
    public static final int MIXED_PRESET_PRESETHIGHLIGHTOP_SETINDEX = 5636;

    /**
     * Variable to represent MixedPreset preset highlight operation sirius details.
     */
    public static final int MIXED_PRESET_HIGHLIT_OPERSIRIUS = 5637;

    /**
     * Variable to store sxm bind status.
     */
    public static final int SXM_SERVICE_BIND_STATUS = 5650;

    /**
     * Variable to store sxm service interface is null.
     */
    public static final int SXM_SERVICE_INTERFACE_NULL = 5651;

    /**
     * Variable to store sxm service interface not null.
     */
    public static final int SXM_SERVICE_INTERFACE_NOT_NULL = 5652;

    /**
     * Variable to store sxm presence.
     */
    public static final int SXM_PRESENCE_VEHICLE = 5653;

    /**
     * Variable to store sxm bind service connection success.
     */
    public static final int SXM_SERVICE_CONNECTION_SUCCESS = 5654;

    /**
     * Variable to store sxm disconnected status.
     */
    public static final int SXM_SERVICE_DISCONNECTED = 5655;

    /**
     * Variable to store Media service interface is null.
     */
    public static final int MEDIA_INTERFACE_NULL = 5656;

    /**
     * Variable to store sxm bind status.
     */
    public static final int SXM_BIND_STATUS = 5657;

    /**
     * Variable to store Metadata variable status.
     */
    public static final int SXM_METADATA_VARIABLE_STATUS = 5658;

    /**
     * Variable to store audio availability status.
     */
    public static final int SXM_AUDIO_FALLBACK_STATUS = 5659;

    /**
     * Variable to store timer task entry in metadata presenter.
     */
    public static final int SXM_METADATA_TIMER_ENTRY = 5660;

    /**
     * Variable to store set loading state info in timer.
     */
    public static final int SXM_TIMER_SET_LOADING_STATE = 5661;

    /**
     * Variable to store initialise entry for metadata presenter.
     */
    public static final int INITIALISE_VIEW_ENTRY = 5662;

    /**
     * Variable to store dismiss popup full screen in on app stop.
     */
    public static final int SXM_FULL_SCREEN_DISMISS_POPUP_ON_APP_STOP = 5663;

    /**
     * Variable to store dismiss popup toast in on app stop.
     */
    public static final int SXM_TOAST_DISMISS_POPUP_ON_APP_STOP = 5664;

    /**
     * Variable to store no popup available in on app stop.
     */
    public static final int NO_POPUP_AVAILABLE_ON_APP_STOP = 5665;

    /**
     * Variable to store set active popup receipt number.
     */
    public static final int SET_ACTIVE_POPUP_RECEIPT_NUMBER = 5666;

    /**
     * Variable to store store popup dismiss status.
     */
    public static final int POPUP_DISMISS_STATUS = 5667;

    /**
     * Variable to represent register global layout.
     */
    public static final int SXM_REGISTER_GLOBAL_LAYOUT = 5668;

    /**
     * Variable to represent register global layout.
     */
    public static final int SXM_RESGISTER_GLOBAL_LAYOUT_ALIVE = 5669;

    /**
     * Variable to represent register global layout.
     */
    public static final int SXM_REGISTER_GLOBAL_LAYOUT_NEWOBJ = 5670;

    /**
     * Variable to represent unregister global layout.
     */
    public static final int SXM_UNREGISTER_GLOBAL_LAYOUT = 5671;

    /**
     * Variable to represent unregister global layout.
     */
    public static final int SXM_UNRESGISTER_GLOBAL_LAYOUT_ALIVE = 5672;

    /**
     * Variable to represent unregister global layout.
     */
    public static final int SXM_UNREGISTER_GLOBAL_LAYOUT_NEWOBJ = 5673;

    /**
     * Variable to store onStateChanged display status.
     */
    public static final int SXM_DRIVER_FALLBACK_STATE_CHANGED_DISPLAY_STATUS = 5674;

    /**
     * Variable to represent Related browse enter current fragment.
     */
    public static final int SXM_REALTED_TUNEKNOB_BROWSEENTER_CURRFRAG = 5675;

    /**
     * Variable to represent Related tune right stepsize.
     */
    public static final int SXM_REALTED_TUNEKNOB_RIGHT_STEPSIZE = 5676;

    /**
     * Variable to represent Related tune left stepsize.
     */
    public static final int SXM_RELATED_TUNEKNOB_LEFT_STEPSIZE = 5677;

    /**
     * Variable to represent Related tune right current frag.
     */
    public static final int SXM_REALTED_TUNEKNOB_RIGHT_CURRFRAG = 5678;

    /**
     * Variable to represent Related tune left current frag.
     */
    public static final int SXM_REALTED_TUNEKNOB_LEFT_CURRFRAG = 5679;

    /**
     * Variable to represent Tunecontrol tune left current frag.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_TUNE_LEFT = 5680;

    /**
     * Variable to represent Tune control tune right current frag.
     */
    public static final int SXM_TUNE_CONTROL_FRAGMENT_TUNE_RIGHT = 5681;

    /**
     * Variable to represent related tune right current frag.
     */
    public static final int SXM_RELATED_TUNEKNOB_RIGHT_HIGHTLIGHT_POS = 5682;

    /**
     * Variable to represent related tune left current frag.
     */
    public static final int SXM_RELATED_TUNEKNOB_LEFT_HIGHTLIGHT_POS = 5683;

    /**
     * Variable to represent DirectTune nowplay channelinfo.
     */
    public static final int SXM_DIRECT_TUNE_CHANNELINFO = 5684;

    /**
     * Variable to represent related API status.
     */
    public static final int SXM_RELATED_LIST_API_STATUS = 5685;

    /**
     * Variable to represent text update when related API error status is notified.
     */
    public static final int SXM_UPDATE_RELATED_AFTER_API_ERROR_CALL = 5686;

    /**
     * Variable to represent sports notification fragment tune knob.
     */
    public static final int SXM_SPORTS_NOTIFICATION_TUNEKNOB = 5687;

    /**
     * Variable to represent source type in Mixed preset.
     */
    public static final int MIXED_PRESET_NOTIFY_SOURCE_CHANGE = 5688;

    /**
     * Variable to represent Sxm game modal.
     */
    public static final int SXM_GAME_MODAL = 5689;

    /**
     * Variable to represent phone status of full screen notification.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_NOTIFICATION_PHONE_STATUS = 5690;

    /**
     * Variable to represent Event notified on sxm playing model related chanel list size.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_ON_NOTIFY_EVENT_RELATED_CHANNEL_LIST_SIZE = 5691;

    /**
     * Variable to represent banner in channel list.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_UPDATE_BANNER_IN_CHANNEL_LIST = 5692;

    /**
     * Variable to represent sxm playing presenter onNotify related chanel list size.
     */
    public static final int SXM_PLAYING_PRESENTER_IMPL_ON_NOTIFY_RELATED_CHANNEL_LIST_SIZE = 5693;

    /**
     * Variable to represent related channel fragment isTimmer running value
     */
    public static final int SXM_RELATED_CONTENT_IS_TIMER_RUNNING = 5694;

    /**
     * Variable to represent related channel fragment on notify channel list entry
     */
    public static final int SXM_META_DATA_PLAYBACK_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_ENTRY = 5695;

    /**
     * Variable to represent related channel fragment on notify channel list null.
     */
    public static final int SXM_META_DATA_PLAYBACK_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_NULL = 5696;

    /**
     * Variable to represent playing model implementation for async task started
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STARTED = 5697;

    /**
     * Variable to represent playing model implementation for async task not started
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_NOT_STARTED = 5698;

    /**
     * Variable to represent playing model implementation for async task cancel.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_CANCELED = 5699;

    /**
     * Variable to represent playing model implementation for async task is null.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_IS_NULL = 5700;

    /**
     * Variable to represent playing model implementation for async task status before cancel.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_BEFORE_CANCEL = 5701;

    /**
      * Variable to represent playing model implementation for async task status after cancel.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_AFTER_CANCEL = 5702;

    /**
      * Variable to represent playing model implementation for async task status status in boolean
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_BOOLEAN = 5703;

    /**
     * Variable to represent playing model implementation for async task executed.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_EXECUTED = 5704;

    /**
     * Variable to represent playing model implementation for async task executed and banner list size.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_EXECUTED_BANNER_LIST_SIZE = 5705;

    /**
     * Variable to represent playing model implementation for async task executed and contextual banner.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_EXECUTED_CONTEXTUAL_BANNER = 5706;

    /**
     * Variable to represent playing model implementation for banner update event
     */
    public static final int SXM_PLAYING_MODEL_IMPL_BANNER_UPDATE_LIST = 5707;

    /**
     * Variable to represent playing model implementation foron post execute.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_ON_POST_EXECUTE = 5708;

    /**
     * Variable to represent sxm subscription popup
     */
    public static final int SXM_SUBSCRIPTION_MODEL_SHOW_POPUP = 5691;

    /**
     * Variable to represent SXM subscription model phone status.
     */
    public static final int SXM_SUBSCRIPTION_MODEL_PHONE_STATUS = 5692;

    /**
     * Variable to represent sxm sub category details
     */
    public static final int SXM_SUB_CATEGORY_DETAILS = 5693;

    /**
     * Variable to represent sxm direct tune contextual banner.
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_CONTEXTUAL_BANNER = 5694;

    /**
     * Variable to represent sxm direct tune go button actions
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_GO_BUTTON = 5695;

    /**
     * Variable to represent sxm linear tuner  banner
     */
    public static final int SXM_LINEAR_TUNER_PRESENTER_CONTEXTUAL_BANNER = 5696;

    /**
     * Variable to represent sxm full screen notification button text
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_BUTTON_TEXT = 5697;

    /**
     * Variable to represent the status of phone connected to bluetooth.
     */
    public static final int SXM_SUBSCRIPTION_MODAL_SET_PRIMARY_BUTTON_BT_STATUS = 5698;

    /**
     * Variable to represent Sxm profile status undefined.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_PROFILE_STATE_UNDEFINED = 5699;

    /**
     * Variable to represent sxm relative button click.
     */
    public static final int SXM_META_DATA_FRAGMENT_RELATED_BUTTON_CLICK = 5700;

    /**
     * Variable to represent the siriusxm settings tune scroll left.
     */
    public static final int SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_LEFT = 5701;

    /**
     * Variable to represent the siriusxm settings tune scroll right.
     */
    public static final int SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_RIGHT = 5702;

    /**
     * Variable to represent Event notified on sxm playing model.
     */
    public static final int SXM_PLAYING_MODEL_IMPL_ON_NOTIFY_EVENT = 5703;


    /**
     * Variable to represent the thread started status.
     */
    public static final int SXM_SETTINGS_BLOCK_EXPLICIT_THREAD_STARTED = 5704;

    /**
     * Variable to represent the check list status.
     */
    public static final int SXM_SETTINGS_CHECK_LIST_ITEM_STATUS = 5705;

    /**
     * Variable to represent the block explicit status.
     */
    public static final int SXM_SETTINGS_CHANGE_BLOCK_EXPLICIT_STATUS = 5706;

    /**
     * Variable to represent source change to sxm in initial boot up.
     */
    public static final int SXM_SOURCE_SWITCH_SXM = 5708;

    /**
     * Variable to represent the metadata notification status.
     */
    public static final int SXM_METADATA_PRESENTER_HANDLE_NOTIFICATION = 5709;

    /**
     * Variable to represent metadata subscription status.
     */
    public static final int SXM_METADATA_PRESENTER_SUBSCRIPTION = 5710;

    /**
     * Variable to represent metadata count timer status.
     */
    public static final int SXM_METADATA_PRESENTER_COUNT_TIMER = 5711;

    /**
     * Variable to represent sxm settings oncreate view
     */
    public static final int SXM_SETTINGS_HORIZONTAL_ONCREATE_VIEW = 5712;

    /**
     * Variable to represent sxm settings add bank scroller.
     */
    public static final int SXM_SETTINGS_HORIZONTAL_ADD_BANK_SCROLLER = 5713;

    /**
     * Variable to represent sxm settings on item click.
     */
    public static final int SXM_SETTINGS_HORIZONTAL_ITEM_ON_CLICK = 5714;

    /**
     * Variable to represent sxm settings on resume.
     */
    public static final int SXM_SETTINGS_HORIZONTAL_ON_RESUME = 5715;

    /**
     * Variable to represent sxm metadata navigate to manage.
     */
    public static final int SXM_METADATA_NAVIGATE_MANAGE = 5716;

    /**
     * Variable to represent metadata switch to manage.
     */
    public static final int SXM_METADATA_SWITCH_MANAGE = 5717;

    /**
     * Variable to represent sxm settings add settings item.
     */
    public static final int SXM_SETTINGS_ADD_SETTINGS_ITEM = 5718;

    /**
     * Variable to represent the service action ready status.
     */
    public static final int MEDIA_LIVE_MODEL_SERVICE_ACTION_READY = 5719;

    /**
     * Variable to represent start media live model
     */
    public static final int MEDIA_LIVE_MODEL_START_MEDIA_LIVE_MODEL = 5720;

    /**
     * Variable to represent service ready.
     */
    public static final int MEDIA_LIVE_MODEL_NOTIFY_EVENT_SERVICE_READY = 5721;

    /**
     * Variable to represent service action status false.
     */
    public static final int MEDIA_LIVE_MODEL_SERVICE_ACTION_READY_FALSE = 5722;

    /**
     * Variable to represent init data in sxm hmi data.
     */
    public static final int MEDIA_LIVE_MODEL_INIT_SXM_HMI_DATA = 5723;

    /**
     * Variable to represent start live model log.
     */
    public static final int MEDIA_BROADCAST_RECEIVER_START_LIVE_MODEL = 5724;

    /**
     * Variable to represent start live model service ready log.
     */
    public static final int MEDIA_BROADCAST_RECEIVER_START_LIVE_MODEL_SERVICE_READY = 5725;

    /**
     * Variable to represent direct tune channel availability.
     */
    public static final int MEDIA_LIVE_MODEL_INIT_SXM_HMI_DATA_CHANNEL_AVAILABILITY = 5726;

    /**
     * Variable to represent direct tune channel data index.
     */
    public static final int MEDIA_LIVE_MODEL_INIT_SXM_HMI_DATA_CHANNEL_INDEX = 5727;

    /**
     * Variable to represent direct tune channel availability status.
     */
    public static final int SXM_DIRECT_TUNE_CHANNEL_AVAILABILITY_STATUS = 5728;

    /**
     * Variable to represent channel not available status.
     */
    public static final int SXM_DIRECT_TUNE_CHANNEL_CHANNEL_NOT_AVAILABLE = 5729;

    /**
     * Variable to represent direct tune channel seek index.
     */
    public static final int SXM_DIRECT_TUNE_CHANNEL_SEEK_INDEX = 5730;

    /**
     * Variable to represent direct tune on create view.
     */
    public static final int SXM_DIRECT_TUNE_FRAGMENT_ON_CREATE_VIEW = 5731;

    /**
     * Variable to represent direct tune channel view created selected.
     */
    public static final int SXM_DIRECT_TUNE_FRAGMENT_ON_VIEW_CREATED = 5732;

    /**
     * Variable to represent direct tune dismiss dialog.
     */
    public static final int SXM_DIRECT_TUNE_FRAGMENT_DISMISS_DIALOG_ON_CLOSE_BUTTON_CLICK = 5733;

    /**
     * Variable to represent meta data added.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE = 5734;

    /**
     * Variable to represent meta data click rejected.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_CLICK_REJECTED = 5735;

    /**
     * Variable to represent meta data fragment not null.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_DIALOG_FRAGMENT_NOT_NULL = 5736;

    /**
     * Variable to represent meta data fragment manager not null.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_DIRECT_TUNE_FRAGMENT_MANAGER_NULL = 5737;

    /**
     * Variable to represent artist song notification tune dismiss button click.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_FRAGMENT_DISMISS_DIALOG_ON_DONE_BUTTON_CLICK = 5738;

    /**
     * Variable to represent artist song notification tune dismiss dialog.
     */
    public static final int SXM_ARTIST_SONG_NOTIFICATION_FRAGMENT_DISMISS_DIALOG = 5739;

    /**
     * Variable to represent meta data fragment set sports live click rejected.
     */
    public static final int SXM_META_DATA_FRAGMENT_SET_SPORTS_LIV_ICON_CLICK_REJECTED = 5740;

    /**
     * Variable to represent meta data fragment add set sports notification fragment entered.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_SET_ARTIST_NOTIFICATION_ENTERED = 5741;

    /**
     * Variable to represent meta data fragment signal unavailable.
     */
    public static final int SXM_META_DATA_FRAGMENT_ADD_SET_ARTIST_NOTIFICATION_SIGNAL_UNAVAILABLE = 5742;

    /**
     * Variable to represent meta data fragment dismiss direct tune.
     */
    public static final int SXM_METADATA_AND_PLAYBACK_FRAGMENT_DISMISS_DIREC_TUNE = 5743;

    /**
     * Variable to represent meta data fragment manager null.
     */
    public static final int SXM_META_DATA_FRAGMENT_GET_FRAGMENTMANAGER_IS_NULL = 5744;

    /**
     * Variable to represent meta data fragment manager invalid click.
     */
    public static final int SXM_META_DATA_FRAGMENT_RELATED_BUTTON_CLICK_INVALID = 5745;

    /**
     * Variable to represent related content init fragment.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_INIT = 5746;

    /**
     * Variable to represent related content fragment not null.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT_NOT_NULL = 5747;

    /**
     * Variable to represent direct tune dismiss dialog.
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_DISMSS_DIALOG_SETUP_RUNNABLE = 5762;

    /**
     * Variable to represent sxm get preset method.
     */
    public static final int SIRIUS_SERVICE_INTERFACE_GET_SIRIUS_XM_PRESET = 5748;

    /**
     * Variable to represent sxm get preset not null.
     */
    public static final int SIRIUS_SERVICE_INTERFACE_GET_SIRIUS_XM_PRESET_INTERFACE_NOT_NULL = 5749;

    /**
     * Variable to represent sxm get preset null.
     */
    public static final int SIRIUS_SERVICE_INTERFACE_GET_SIRIUS_XM_PRESET_INTERFACE_IS_NULL = 5750;

    /**
     * Variable to represent sxm get sxm service state.
     */
    public static final int MEDIA_HMI_SETTING_MODEL_SERVICE_STATE = 5751;

    /**
     * Variable to represent sxm get sxm service state ready.
     */
    public static final int MIXED_PRESET_MODEL_SERVICE_READY = 5752;

    /**
     * Variable to represent sxm get sxm service state ready and get preset.
     */
    public static final int MIXED_PRESET_MODEL_SERVICE_READY_GET_PRESET = 5753;

    /**
     * Variable to represent get preset..
     */
    public static final int SIRIUS_PLAYING_MODEL_GET_PRESET = 5754;

    /**
     * Variable to represent sxm get sxm service state ready.
     */
    public static final int MEDIA_HMI_SETTING_MPHF_SERVICE_STATE_READY = 5755;

    /**
     * Variable to represent sxm get sxm service state not ready.
     */
    public static final int MEDIA_HMI_SETTING_MPHF_SERVICE_STATE_READY_NOT_READY = 5756;

    /**
     * Variable to represent sxm get sxm preset content.
     */
    public static final int MIXED_PRESET_GET_PRESET_CONTENT = 5757;

    /**
     * Variable to represent radio personal account ready.
     */
    public static final int MIXED_PRESET_FRAGMENT_ON_RADIO_PA_READY = 5758;

    /**
     * Variable to represent radio personal account ready true.
     */
    public static final int MIXED_PRESET_RADIO_PA_STATUS = 5759;

    /**
     * Variable to represent radio personal account ready false.
     */
    public static final int MIXED_PRESET_RADIO_PA_STATUS_FALSE = 5760;

    /**
     * Variable to represent get sxm preset exception.
     */
    public static final int SIRIUS_SERVICE_INTERFACE_GET_SIRIUS_XM_PRESET_EXCEPTION = 5761;

    /**
     * Variable to represent the background update from sxm.
     */
    public static final int SIRIUS_UPDATE_BACKGROUND = 5762;

    /**
     * Variable to represent background update from Linear tuner.
     */
    public static final int SIRIUS_LINEAR_TUNER_BG_UPDATE = 5763;

    /**
     * Variable to represent the background update from media.
     */
    public static final int MEDIA_UPDATE_BACKGROUND = 5764;

    /**
     * VAriable to represent update through drag.
     */
    public static final int DRAG_BACKGROUND_UPDATE = 5765;

    /**
     * Variable to represent the background update from media.
     */
    public static final int MEDIA_UPDATE_BACKGROUND_ENTRY = 5766;

    /**
     * VAriable to represent update through drag.
     */
    public static final int DRAG_BACKGROUND_UPDATE_ENTRY = 5767;

    /**
     * Variable to represent the background update from sxm.
     */
    public static final int SIRIUS_UPDATE_BACKGROUND_ENTRY = 5768;

    /**
     * Variable to represent the background uri is null.
     */
    public static final int SIRIUS_BG_URI_NULL = 5769;

    /**
     * Variable to represent the direct tune key sense.
     */
    public static final int SXM_DIRECT_TUNE_PRESENTER_KEY_SENSE_MUTE_STATE_ON = 5770;

    /**
     * Variable to represent the sub category key sense.
     */
    public static final int SXM_SUB_CATEGORY_PRESENTER_KEY_SENSE_MUTE_STATE_ON = 5771;

    /**
     * Variable to represent the related content key sense.
     */
    public static final int SXM_RELATED_CONTENT_PRESENTER_KEY_SENSE_MUTE_STATE_ON = 5772;

    /**
     * Variable to represent the Live sports browse content key sense.
     */
    public static final int SXM_SUB_CATEGORY_LIVE_SPORTS_PRESENTER_KEY_SENSE_MUTE_STATE_ON = 5773;

    /**
     * Variable to represent the For you content key sense.
     */
    public static final int SXM_FOR_YOU_KEY_SENSE_MUTE_STATE_ON = 5774;

    /**
     * Variable to represent the media model key sense.
     */
    public static final int SXM_MEDIA_LIVE_MODEL_KEY_SENSE_MUTE_STATE_ON = 5775;

    /**
     * Variable to represent the Linear tuner content key sense.
     */
    public static final int SXM_LINEAR_TUNER_FRAGMENT_KEY_SENSE_MUTE_STATE_ON = 5776;

    /**
     * Variable to represent the playback content key sense.
     */
    public static final int SXM_PLAY_BACK_FRAGMENT_KEY_SENSE_MUTE_STATE_ON = 5777;

    /**
     * Variable to represent the widget content key sense.
     */
    public static final int SXM_WIDGET_FRAGMENT_KEY_SENSE_MUTE_STATE_ON = 5778;

    /**
     * Variable to represent the log for keysense.
     */
    public static final int AIDL_NOTIFY_SIRIUSXM_KEY_SENSE_POPUP = 5779;

    /**
     * Variable to represent the log for keysense.
     */
    public static final int AIDL_NOTIFY_SIRIUSXM_KEY_SENSE_POPUP_SHOWN = 5780;

    /**
     * Variable to represent text of the primary and secondary button of IVSM.
     */
    public static final int SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_NOTIFICATION_RESOURCE_TEXT = 5781;

    /**
     * Variable to represent artist song notification is enabled status.
     */
    public static final int SXM_ARTIST_SONG_ADAPTER_IS_ALERT_ENABLE = 5781;

    /**
     * Variable to represent log for siriusxm help and support page.
     */
    public static final int SXM_HELP_AND_SUPPORT_DETAILS = 5782;

    /**
     * Variable to represent log for siriusxm back button action.
     */
    public static final int SXM_ACTION_BACK_BUTTON = 5783;

    /**
     * Variable to represent radio id.
     */
    public static final int SXM_RADIO_ID = 5784;

    /**
     * Variable to represent sxm background image status.
     */
    public static final int SXM_BACKGROUND_IMAGE = 5785;

    /**
     * Log Id for siriusxm popup dismiss popup receipt number.
     */
    public static final int SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = 5786;

    /**
     * Variable to represent the settings multipane on click.
     */
    public static final int SETTINGS_MULTIPANE_HORIZONTAL_FRAGMENT = 5787;

    /**
     * Variable to represent the block explicit status.
     */
    public static final int SETTINGS_MULTIPANE_FRAGMENT_WWITCH_TO_SXM_NOTIFICATION_FRAGMENT = 5788;

    /**
     * Variable to represent the settings multipane sxm notifcation method called.
     */
    public static final int SIRIUSXM_NOTIFICATION_FRAGMENT = 5789;

    /**
     * Variable to represent the SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_PAGE_SELECTED called .
     */
    public static final int SXM_SPORTS_NOTIFICATION_FRAGMENT = 5790;

    /**
     * Variable to represent Siriusxm service interface error.
     */
    public static final int SXM_SERVICE_INTERFACE_ERROR = 5791;

    /**
     * Variable to represent the settings list on click .
     */
    public static final int SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS = 5792;

    /**
     * Log Id for widget fragment background image.
     */
    public static final int SXM_WIDGET_FRAGMENT_BACKGROUND_IMAGE = 5794;

    /**
     * Log Id for widget fragment channel change.
     */
    public static final int SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE = 5795;

    /**
     * Variable to represent Siriusxm popup model class.
     */
    public static final int SXM_POPUP_MODEL_STATUS = 5796;

    /**
     * Variable to represent status of bitmap.
     */
    public static final int SXM_BITMAP_STATUS = 5797;

    /**
     * Variable to represent SXM_SUPER_CATEGORY_FRAGMENT.
     */
    public static final int SXM_SUPER_CATEGORY_FRAGMENT = 5799;

    /**
     * Variable to represent SXM_SUPER_CATEGORY_FRAGMENT.
     */
    public static final int SXM_RELATED_CONTENT_FRAGMENT = 5798;


    /**
     * Log Id for siriusxm set artist and song notification song tile click max count check.
     */
    public static final int SXM_SET_ARTISTSONG_NOTIFICATION_SONG_TILE_CLICK_MAXCOUNT = 5793;

    /**
     * Variable to represent current fragment value.
     */
    public static final int SXM_CURRFRAG_VALUE = 5801;

    /**
     * Log id for channel list.
     */
    public static final int SXM_GET_CHANNEL_LIST_FAILED = 5802;

    /**
     * Log id for channel list.
     */
    public static final int SXM_GET_CHANNEL_LIST = 5803;

    /**
     * Log id for preset touch status.
     */
    public static final int SXM_PRESET_TOUCH_STATUS = 5804;

    /**
     * Log Id for Linear Tuner shown status
     */
    public static final int SXM_PRESET_LINEAR_TUNER_SHOWN = 5805;

    /**
     * @brief Constructor of SiriusxmHmiLogIds class
     */
    private SiriusxmHmiLogIds() {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "constructor");
    }
}
