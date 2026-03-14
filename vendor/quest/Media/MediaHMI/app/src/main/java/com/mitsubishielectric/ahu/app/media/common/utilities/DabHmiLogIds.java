/**
 * @file        DabHmiLogIds.java
 * @brief       This class is for saving Log IDs for DAB HMI.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

/**
 * @brief This class is for saving Log IDs for Dab HMI.
 */
public class DabHmiLogIds {

    /**
     * Log Id's starting from 10001 to 13000 is for Radio HMI SR22
     */
    public static final int RADIO_HMI_SR22_HEADER_ID_START = 10000;


    /**
     * Log Id's starting from 13001 to 15000 is for Radio HMI SR23
     */
    public static final int RADIO_HMI_SR23_HEADER_ID_START = 13000;


    /**
     * Variable to represent Metadata info of DabMetadataFragment
     */
    public static final int DAB_META_DATA_FRAGMENT_METADATA_INFO = 8001;
    /**
     * Variable to represent status of skipStation api in DabPlaybackControlFragment
     */
    public static final int DAB_PLAYBACK_CONTROL_FRAGMENT_SKIP_STATION_STATUS =
            8002;

    /**
     * Variable to represent on page selected entry in DAB BrowseFragment.
     */
    public static final int DAB_BROWSE_FRAGMENT_ON_PAGE_SELECTED = 8003;
    /**
     * Variable to represent on page unselected entry in DAB BrowseFragment.
     */
    public static final int DAB_BROWSE_FRAGMENT_ON_PAGE_UNSELECTED_SELECTED =
            8004;
    /**
     * Variable to represent on page unselected entry in DAB BrowseFragment.
     */
    public static final int DAB_BROWSE_BROWSE_FRAGMENT_SWITCH_TAB_POS =
            8005;
    /**
     * Variable to represent on pop fragment entry in DAB BrowseFragment.
     */
    public static final int DAB_BROWSE_POP_FRAGMENT =
            8006;
    /**
     * Variable to represent on page unselected entry in DAB BrowseSelectorFragment.
     */
    public static final int DAB_BROWSE_SELECTOR_FRAGMENT_ON_PAGE_UNSELECTED_SELECTED =
            8007;
    /**
     * Variable to represent on page unselected entry in DAB BrowseSelectorFragment.
     */
    public static final int DAB_BROWSE_SELECTOR_FRAGMENT_ON_ITEM_SELECTED =
            8008;
    /**
     * Variable to represent onResume entry in DAB BrowseSelectorFragment.
     */
    public static final int DAB_BROWSE_SELECTOR_FRAGMENT_ON_RESUME =
            8009;
    /**
     * Variable to represent onTouch entry in DAB BrowseSelectorFragment.
     */
    public static final int DAB_BROWSE_SELECTOR_FRAGMENT_ON_TOUCH =
            8010;
    /**
     * Variable to represent onClick entry in DAB BrowseSelectorFragment.
     */
    public static final int DAB_BROWSE_SELECTOR_FRAGMENT_ON_CLICK =
            8011;
    /**
     * Variable to represent the last fragment in DAB BrowseFragment.
     */
    public static final int DAB_BROWSE_FRAGMENT_LAST_FRAGMENT = 8012;
    /**
     * Variable to represent the replaceBrowseFragment method entry.
     */
    public static final int DAB_REPLACE_BROWSE_FRAGMENT = 8013;

    /**
     * Variable to represent preset status of onPresetChanged in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_PRESET_CHANGED = 8014;


    /**
     * Variable to represent frequency before scroll to top in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_BEFORE_SCROLL_FREQ = 8015;

    /**
     * Variable to represent tune knob browse enter action in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_TUNE_BROWSE_ENTER_ACTION = 8016;

    /**
     * Variable to represent tune knob browse enter action not required in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ = 8017;

    /**
     * Variable to represent tune knob scroll right action in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION = 8018;

    /**
     * Variable to represent tune knob scroll right action not required in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ
            = 8019;

    /**
     * Variable to represent tune knob scroll left action in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION = 8020;

    /**
     * Variable to represent tune knob scroll left action not required in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ
            = 8021;

    /**
     * Variable to represent onStationNameClick position in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_STATION_NAME_CLICK_INDEX = 8022;

    /**
     * Variable to represent highlightPresetItem method entry in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_HIGHLIGHT_PRESET_ITEM
            = 8023;

    /**
     * Variable to represent the display frequency in DabPresetManagerListAdapter.
     */
    public static final int DAB_PRESET_MANAGER_LISTS_ADAPTER_DISPLAY_FREQUENCY = 8024;

    /**
     * Variable to represent the station name in DabPresetManagerListAdapter.
     */
    public static final int DAB_PRESET_MANAGER_LISTS_ADAPTER_STATION_NAME = 8025;

    /**
     * Variable to represent selected index is empty in DabPresetManagerListsAdapter.
     */
    public static final int DAB_PRESET_MANAGER_LISTS_ADAPTER_SELECTED_INDEX_EMPTY
            = 8026;

    /**
     * Variable to represent highlighted index position in DabPresetManagerListAdapter.
     */
    public static final int DAB_PRESET_MANAGER_LISTS_ADAPTER_HIGHLIGHTED_INDEX = 8027;

    /**
     * Variable to represent rotated step size of tune knob in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP = 8028;

    /**
     * Variable to represent rotated step size of tune knob in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN = 8029;

    /**
     * Variable to represent highlight item position in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_ON_TOUCH = 8030;

    /**
     * Variable to represent adapter highlighter is failed in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_ON_TOUCH_FAILED = 8031;

    /**
     * Variable to represent preset index in DabPresetManagerFragment.
     */
    public static final int DAB_PRESET_MANAGER_FRAGMENT_ON_LONG_CLICK = 8032;


    /**
     * Variable to represent the onNotifyRequestStationLst method entry in DabEnsambleSubListFragment Fragment.
     */
    public static final int DAB_ENSEMBLE_SUB_LIST_UPDATE_LIST = 8033;

    /**
     * Variable to represent the onNotifyRequestStationLstComplete method entry in DabEnsambleSubListFragment Fragment.
     */
    public static final int DAB_ENSEMBLE_SUB_LIST_COMPLETE_LIST = 8034;

    /**
     * Variable to represent the onNotifyRequestStationLst method entry in DabGenreSubListFragment Fragment.
     */
    public static final int DAB_GENRE_SUB_LIST_UPDATE_LIST = 8035;

    /**
     * Variable to represent the onNotifyRequestStationLstComplete method entry
     * in DabGenreChildManagerFragment Fragment.
     */
    public static final int DAB_GENRE_SUB_LIST_COMPLETE_LIST = 8036;

    /**
     * Variable to represent the setFilteredStationListByEnsemble method return
     * value check.
     */
    public static final int DAB_ENSEMBLE_SET_FILTER_STATION_LIST = 8037;

    /**
     * Variable to represent the setFilteredStationListByPty method return
     * value check.
     */
    public static final int DAB_GENRE_SET_FILTER_STATION_LIST = 8038;

    /**
     * Variable to represent status of skipStation api in DabWidgetNowplayFragment
     */
    public static final int DAB_WIDGET_PLAYBACK_CONTROL_FRAGMENT_SKIP_STATION_STATUS =
            8039;

    /**
     * Variable to represent the intial list items size in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_VALIDATE_BUTTONS
            = 8040;

    /**
     * Variable to represent DAB functionality available popup status
     */
    public static final int DAB_FUNCTION_AVAILABILITY_POPUP_STATUS =
            8041;

    /**
     * Variable to represent get setting list
     */
    public static final int DAB_GET_SETTING_LIST =
            8042;

    /**
     * Variable to represent get DAB setting list.
     */
    public static final int DAB_GET_RADIO_LIST =
            8043;

    /**
     * Variable to represent list click item.
     */
    public static final int DAB_ON_SETTING_LIST =
            8044;

    /**
     * Variable to on back button selected.
     */
    public static final int DAB_ON_BACK_BUTTON_SELECTED =
            8045;

    /**
     * Variable to on update setting list change
     */
    public static final int DAB_ON_UPDATE_SETTING_LIST_CHANGE =
            8046;

    /**
     * Variable to service response size.
     */
    public static final int DAB_SERVICE_RESPONCE_SIZE =
            8047;

    /**
     * Variable to fragment instance name
     */
    public static final int DAB_SETTINGS_INSTANCE_NAME =
            8048;

    /**
     * Variable to get AF.
     */
    public static final int DAB_GET_AF =
            8049;

    /**
     * Variable to set service flowing.
     */
    public static final int DAB_SET_SERV_FLOWING =
            8050;

    /**
     * Variable to get service flowing.
     */
    public static final int DAB_GET_SERV_FLOWING =
            8051;

    /**
     * Variable to set announcement
     */
    public static final int DAB_SET_ANNOUNCMENT =
            8052;

    /**
     * Variable to get announcement
     */
    public static final int DAB_GET_ANNOUNCMENT =
            8053;

    /**
     * Variable to get ensemble list
     */
    public static final int DAB_GET_ENSEMBLE_LIST =
            8054;

    /**
     * Variable to get genre list
     */
    public static final int DAB_GET_GENRE_LIST =
            8055;

    /**
     * Variable to get filtered station list
     */
    public static final int DAB_GET_FILTRED_STATION_LIST =
            8056;

    /**
     * Variable to get filtered station list by pty
     */
    public static final int DAB_GET_FILTRED_GENRE_LIST_PTY =
            8057;


    /**
     * Variable to get All list distraction state
     */
    public static final int MEDIA_HMI_DAB_BROWSE_LIST_FRAG_ON_CLICK_ABC_STATE_NOT_RECOGNISED =
            8058;
    /**
     * Variable to get state in all list
     */
    public static final int MEDIA_HMI_DAB_ALL_LIST_DISTRACTION_STATE =
            8059;
    /**
     * Variable to represent the scan list click position in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_CLICK_POS =
            8060;
    /**
     * Variable to represent onNotifyRequestStationList method entry in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_NOTIFY_REQ_STATION_LIST =
            8061;
    /**
     * Variable to represent the key enter press in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_BROWSE_KNOB_EVENT_ENTER_KEY_PRESS =
            8062;
    /**
     * Variable to represent tune browse enter action in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_TUNE_BROWSE_ENTER_ACTION =
            8063;
    /**
     * Variable to represent tune browse enter action not required in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ =
            8064;
    /**
     * Variable to represent tune knob scroll right step size in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_SCROLL_RIGHT_POS =
            8065;
    /**
     * Variable to represent tune scroll right action in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION =
            8066;
    /**
     * Variable to represent tune scroll right action not required in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ =
            8067;
    /**
     * Variable to represent tune knob scroll left step size in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_SCROLL_LEFT_POS =
            8068;
    /**
     * Variable to represent tune scroll left action in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_LEFT_ACTION =
            8069;
    /**
     * Variable to represent tune scroll left action not required in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ =
            8070;

    /**
     * Variable to represent on text changed Key pressed in dialog in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_ON_TXT_CHNG_PRESSED_KEY =
            8071;

    /**
     * Variable to represent tune scroll position in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_TUNE_STATION_POSITION =
            8072;

    /**
     * Variable to represent failed frequency status in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_GETING_FREQUENCY_STATUS_FAILED =
            8073;

    /**
     * Variable to represent stationInfoaArrayList of tuneStation in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_STATION_INFO_ARRAY_LIST_EMPTY =
            8074;

    /**
     * Variable to represent the current playing station frequency in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_PLAYING_FREQUENCY =
            8075;

    /**
     * Variable to represent the parameters of changeListItemPositionUp in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_ITEM_POS_UP_STEP =
            8076;

    /**
     * Variable to represent the parameters of changeListItemPositionDown in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_ITEM_POS_DOWN_STEP =
            8077;

    /**
     * Variable to represent parameters of updateSelectedListItem in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_UPDATE_SELECTED_LIST_ITEM_POS =
            8078;

    /**
     * Variable to Popup time out id in DabALlListFragment.
     */
    public static final int MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_ON_POPUP_TIME_OUT_ID =
            8079;

    /**
     * Variable to represent Popup time  id in DabALlListFragment.
     */
    public static final int MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_ON_BTN_SELECTED_POPUP_ID_BTN_ID =
            8080;

    /**
     * Variable to represent DD state not recognised  in DabALlListFragment.
     */
    public static final int MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_STATE_NOT_RECOGNISED =
            8081;

    /**
     * Variable to station list size onUpdateStationlist DabALlListFragment.
     */
    public static final int MEDIA_HMI_DAB_ALL_LIST_UPDATE_STATION_LIST_SIZE =
            8082;

    /**
     * Variable to represent DD state value in DabALlListFragment.
     */
    public static final int MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_STATE_VALUE =
            8083;

    /**
     * Variable to represent Scroll done position in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_SCROLL_DONE =
            8084;

    /**
     * Variable to the station list size in onNotifyRequestStationList in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_ON_NOTIFY_STATION_LIST_SIZE =
            8085;


    /**
     * Variable  for handling the source update in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_ACTIVE_SOURCE_TYPE =
            8086;

    /**
     * Variable for high light position in ontouch in DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_ON_TOUCH_HIGH_LIGHT_POSITION =
            8087;

    /**
     * Variable to notify the updating adapter failed DabALlListFragment.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_UPDATING_ADAPTER_HIGH_LIGHTER_FAILED =
            8088;

    /**
     * Variable to represent stationInfo in DabBrowseAllListAdapter.
     */
    public static final int DAB_BROWSE_ALL_LIST_ADAPTER_STATION_INFO =
            8089;

    /**
     * Variable to represent highlighted index position in DabBrowseAllListAdapter.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_ADAPTER_HIGH_LIGHTER_INDEX =
            8090;

    /**
     * Variable to notify the updating position in DabBrowseAllListAdapter.
     */
    public static final int DAB_ALL_LIST_FRAGMENT_UPDATING_ITEM_POSITION =
            8091;

    /**
     * Variable to keep the function not available popup show.
     */
    public static final int DAB_FUNCTION_NOT_AVAILABLE_POP_UP_SHOW_POPUP =
            8092;

    /**
     * Variable to keep the  activity is null in function not avail popup.
     */
    public static final int DAB_FUNCTION_NOT_AVAILABLE_POP_UP_ACTIVITY_IS_NULL =
            8093;

    /**
     * Variable to keep the receipt number in function not avail popup dismiss.
     */
    public static final int DAB_FUNCTION_NOT_AVAILABLE_POP_UP_DISMISS_RECEIPT_NUMBER =
            8094;

    /**
     * Variable to set the selected bank scroll button in DabMultipaneBrowseFragment
     */
    public static final int DAB_SET_BANK_SCROLL_BUTTON_SELECTED =
            8095;

    /**
     * Variable to the loadDabBrowseSection item in DabMultipaneBrowseFragment
     */
    public static final int DAB_LOAD_BROWSE_SECTION_ITEM =
            8096;

    /**
     * Variable to the loadDabBrowseSection item in DabMultipaneBrowseFragment
     */
    public static final int DAB_BANK_SCROLLER_SELECTED_ITEM =
            8097;

    /**
     * Variable to the loadDabBrowseSection item index in DabMultipaneBrowseFragment
     */
    public static final int DAB_BANK_SCROLLER_SELECTED_ITEM_INDEX =
            8098;

    /**
     * Variable to the keep id of  ensemble sublist replace
     */
    public static final int DAB_MULTIPANE_ENSEMBLE_SUB_LIST_REPLACE =
            8099;

    /**
     * Variable to the keep id of  genre sublist replace
     */
    public static final int DAB_MULTIPANE_GENRE_SUB_LIST_REPLACE =
            8100;


    /**
     * Variable to the keep dab linking status
     */
    public static final int DAB_STATION_INFO_DAB_LINKING =
            8101;

    /**
     * Variable to the keep fm linking
     */
    public static final int DAB_STATION_INFO_FM_LINKING =
            8102;

    /**
     * Variable to set AF.
     */
    public static final int DAB_SET_AF =
            8103;

    /**
     * Variable to keep status of remove announcement.
     */
    public static final int DAB_REMOVE_ANNOUNCEMENT_STATUS_BAR =
            8104;

    /**
     * Variable to keep status of remove pending announcement.
     */
    public static final int DAB_REMOVE_PENDING_ANNOUNCEMENT =
            8105;

    /**
     * Variable to keep status of clear playing announcement.
     */
    public static final int DAB_CLEAR_PLAYING_ANNOUNCEMENT =
            8106;

    /**
     * Variable to keep status of show pending announcement.
     */
    public static final int DAB_SHOW_PENDING_ANNOUNCEMENT =
            8107;

    /**
     * Variable to keep status of create announcement status bar.
     */
    public static final int DAB_CREATE_ANNOUNCEMENT_STATUS_BAR =
            8108;

    /**
     * Variable to keep status of add announcement status bar.
     */
    public static final int DAB_ADD_ANNOUNCEMENT_STATUS_BAR =
            8109;

    /**
     * Variable to keep status of show announcement popup.
     */
    public static final int DAB_SHOW_ANNOUNCEMENT_POPUP =
            8110;

    /**
     * Variable to keep status of cancel announcement.
     */
    public static final int DAB_CANCEL_ANNOUNCEMENT =
            8111;

    /**
     * Variable to keep status of cancel current announcement.
     */
    public static final int DAB_CANCEL_CURRENT_ANNOUNCEMENT =
            8112;

    /**
     * Variable to keep status of disable announcement.
     */
    public static final int DAB_DISABLE_ANNOUNCEMENT =
            8113;

    /**
     * Variable to keep status of start announcement.
     */
    public static final int DAB_START_ANNOUNCEMENT =
            8114;

    /**
     * Variable to keep status of add pending announcement.
     */
    public static final int DAB_ADD_PENDING_ANNOUNCEMENT =
            8115;

    /**
     * Variable to keep status of end announcement.
     */
    public static final int DAB_END_ANNOUNCEMENT =
            8116;

    /**
     * Variable to keep status of end pending announcement.
     */
    public static final int DAB_END_PENDING_ANNOUNCEMENT =
            8117;

    /**
     * Variable to keep status of service link status
     */
    public static final int DAB_TUNE_COMPLETE_SERVICE_LINK_STATUS =
            8118;

    /**
     * Variable to keep status of service link status
     */
    public static final int DAB_TUNE_COMPLETE_SERVICE_LINK_ENTRY =
            8119;

    /**
     * Variable to keep status of service link value
     */
    public static final int DAB_TUNE_COMPLETE_SERVICE_LINK =
            8120;

    /**
     * Variable to keep status of service link value
     */
    public static final int DAB_TUNE_COMPLETE_SERVICE_LINK_TUNE_ENTRY =
            8121;

    /**
     * Variable to keep status of album art change
     */
    public static final int DAB_ALBUM_ART_CHANGE =
            8122;

    /**
     * Variable to keep status of request album art change
     */
    public static final int DAB_REQUEST_ALBUM_ART =
            8123;

    /**
     * Variable to keep status of update station change logo
     */
    public static final int DAB_UPDATE_STATION_CHANGE_LOGO =
            8124;

    /**
     * Variable to keep status of album art update
     */
    public static final int DAB_UPDATE_ALBUM_ART =
            8125;

    /**
     * Variable to keep status of cover art change status
     */
    public static final int DAB_DEFAULT_COVER_ART_CHANGE =
            8126;

    /**
     * Variable to keep status of reception in mixed preset fragment
     */
    public static final int MIXED_PRESET_FRAGMENT_RECEPTION_STATUS =
            8127;

    /**
     * Variable to keep status radio settings model
     */
    public static final int RADIO_SETTINGS_MODEL_IMP =
            8128;

    /**
     * Variable to keep status of announcement disable type
     */
    public static final int RADIO_SETTINGS_ANNOUNCEMENT_DISABLE =
            8129;
    /**
     * Variable to keep status of announcement disable type in RadioSettingsListFragment
     */
    public static final int RADIO_SETTINGS_ANNOUNCEMENT_DISABLE_FRAGMENT =
            8130;

    /**
     * Variable to keep status of announcement disable type in RadioSettingsListFragment adapter
     */
    public static final int RADIO_SETTINGS_ANNOUNCEMENT_DISABLE_ADAPTER_SETTINGS =
            8131;

    /**
     * Variable to keep status of announcement disable type in DabAnnouncement fragment
     */
    public static final int RADIO_SETTINGS_ANNOUNCEMENT_DISABLE_DAB =
            8132;

    /**
     * Variable to keep status of announcement disable type in DabAnnouncementSettingsList adapter
     */
    public static final int RADIO_SETTINGS_DAB_ANNOUNCEMENT_DISABLE_ADAPTER_SETTINGS =
            8133;

    /**
     * Variable to represent on announcementDisabled on radio event listener.
     */
    public static final int RADIO_EVENT_LISTENER_ON_ANNOUNCEMENT_DISABLED = 8134;


    /**
     * Variable to keep antenna removal reception status
     */
    public static final int ANTENNA_RECEPTION_STATUS =
            8135;

    /**
     * Variable to keep antenna removal reception status for
     * first time short reception
     */
    public static final int ANTENNA_RECEPTION_SHORT_RECEPTION =
            8136;

    /**
     * Variable to represent metadata during service linking.
     */
    public static final int DAB_META_DATA_SERVICE_LINKING
            = 8137;

    /**
     * Variable to represent station info during service linking.
     */
    public static final int DAB_STATION_INFO_SERVICE_LINKING
            = 8138;

    /**
     * Variable to represent reception status inside run method.
     */
    public static final int MIXED_PRESET_FRAGMENT_RECEPTION_STATUS_INSIDE_RUN
            = 8139;

    /**
     * Variable to represent station tuned status.
     */
    public static final int MIXED_PRESET_FRAGMENT_STATION_TUNED_STATUS
            = 8140;

    /**
     * Variable to represent station not found popup status..
     */
    public static final int DAB_STATION_NOT_AVAILABLE_POPUP_STATUS
            = 8141;

    /**
     * Variable to represent direct tune button click ignored.
     */
    public static final int DIRECT_TUNE_BUTTON_CLICK_EVENT_IGNORED
            = 8142;

    /**
     * Variable to represent direct tune button click handled.
     */
    public static final int DIRECT_TUNE_BUTTON_CLICK_EVENT_HANDLED
            = 8143;

    /**
     * Variable to represent station not found popup status..
     */
    public static final int ANNOUNCEMENT_STATUS_BAR_DURING_CALL
            = 8144;

    /**
     * Variable to keep status of end announcement.
     */
    public static final int PHONE_CALL_STATE_CHANGED
            = 8145;

    /**
     * Variable to indicate DAB meta data is null
     */
    public static final int DAB_META_INFO_NULL
            = 8146;

    /**
     * Variable to indicate Station Info is null
     */
    public static final int DAB_STATION_INFO_NULL
            = 8147;

    /**
     * Variable to indicate the else case log
     */
    public static final int DAB_ELSE_CASE_LOG_CONSTANT
            = 8148;

    /**
     * Variable to indicate the else case log
     */
    public static final int DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT
            = 8149;

    /**
     * Variable to indicate onCurrentStationChange in AM/FM
     */
    public static final int DAB_ON_CURRENT_STATION_CHANGED
            = 8150;

    /**
     * log id for genre list size for load genre list
     */
    public static final int DAB_GENRE_MNGR_FRAGMENT_LOAD_GENRE_LIST
            = 8151;

    /**
     * log id for ensemble list size for load ensemble list
     */
    public static final int DAB_ENSEMBLE_LIST_FRAGMENT_LOAD_ENSEMBLE_LIST
            = 8152;

    /**
     * log id for ensemble list size for load ensemble list
     */
    public static final int RADIO_HMI_OBJECT_REFEREANCE_NOT_NULL
            = 8153;

    /**
     * Variable to indicate reception during invalid preset click.
     */
    public static final int DAB_META_DATA_FRAGMENT_INVALID_PRESET_CLICK_RECEPTION
            = 8154;

    /**
     * Variable to indicate invalid preset station name.
     */
    public static final int DAB_META_DATA_FRAGMENT_INVALID_PRESET_STATION_NAME
            = 8155;

    /**
     * Variable to indicate tuned preset station name.
     */
    public static final int RADIO_HMI_SERVICE_TUNED_PRESET_NAME
            = 8156;

    /**
     * Variable to indicate reception of invalid preset in dab widget now play.
     */
    public static final int DAB_WIDGET_NOW_PLAY_RECEPTION
            = 8157;

    /**
     * Variable to indicate invalid preset station name in dab widget now play.
     */
    public static final int DAB_WIDGET_NOW_PLAY_INVALID_STATION_NAME
            = 8158;

    /**
     * Variable to indicate reception of invalid preset in dab widget now play wl.
     */
    public static final int DAB_WIDGET_NOW_PLAY_WL_RECEPTION
            = 8159;

    /**
     * Variable to indicate invalid preset station name in dab widget now play wl.
     */
    public static final int DAB_WIDGET_NOW_PLAY_WL_INVALID_STATION_NAME
            = 8160;

    /**
     * Variable to indicate invalid preset fallback values.
     */
    public static final int DAB_META_DATA_FRAGMENT_INVALID_FALLBACK
            = 8161;

    /**
     * Variable to indicate the reception during show popup.
     */
    public static final int SHOW_POPUP_INFO
            = 8162;

    /**
     * Variable to indicate reception during short antenna.
     */
    public static final int ANTENNA_RECEPTION_WL_SHORT_RECEPTION
            = 8163;
    /**
     * log id for dab announcement enable type
     */
    public static final int DAB_ANNOUNCEMENT_ENABLE
            = 8164;

    /**
     * log id for dab announcement disable type
     */
    public static final int DAB_ANNOUNCEMENT_DISABLE_TYPE
            = 8165;

    /**
     * log id for dab settings data
     */
    public static final int DAB_SETTINGS_DATA
            = 8166;
    /**
     * log id for radio hmi bind status
     */
    public static final int RADIO_HMI_BIND_STATUS
            = 8167;

    /**
     * log id for service bind type.
     */
    public static final int SERVICE_BIND_TYPE
            = 8168;

    /**
     * Variable to represent the long press item position and current source in popup pager.
     */
    public static final int RADIO_POPUP_PRESET_PAGER_POSITION_AND_SOURCE
            = 8169;

    /**
     * Variable to represent the long press item position and current source.
     */
    public static final int RADIO_POPUP_PRESET_PLAYING_POSITION_AND_SOURCE
            = 8170;

    /**
     * Variable to indicate short label of station name
     */
    public static final int DAB_STATION_NAME_SHORT_LABEL
            = 8171;
    /**
     * log id for onCurrentStationChanged call back in MixedPresetFragment
     */
    public static final int MIXD_PRESET_ONCURN_STN_CHND
            = 8172;

    /**
     * log id for onWaveBandChanged call back in MixedPresetFragment
     */
    public static final int MIXD_PRESET_ON_WAVE_BAND_CHND
            = 8173;

    /**
     * log id for onTuneComplete call back in MixedPresetFragment
     */
    public static final int MIXD_PRESET_ON_TUNE_CMPLTD
            = 8174;

    /**
     * log id for metadata information in dab metadata fragment.
     */
    public static final int DAB_META_DATA_FRAGMENT_META_INFO
            = 8175;

    /**
     * log id for metadata information in radio metadata fragment.
     */
    public static final int RADIO_META_DATA_FRAGMENT_META_INFO_LINKING
            = 8176;
    /**
     * log id for getting Region.
     */
    public static final int RADIO_SETUP_REGION
            = 8177;

    /**
     * log id for getting Radio setting list size
     */
    public static final int RADIO_SETUP_LIST_SIZE
            = 8178;

    /**
     * log id for getting dab presence status
     */
    public static final int DAB_DAB_PRESENCE_STATUS
            = 8179;

    /**
     * log id for getting dab presence type
     */
    public static final int DAB_DAB_PRESENCE_TYPE
            = 8180;

    /**
     * log id for getting reception value in onCreateView.
     */
    public static final int DAB_META_DATA_FRAGMENT_ON_CREATE_RECEPTION
            = 8181;

    /**
     * log id indicates the current band is not radio.
     */
    public static final int RADIO_POPUP_PRESET_PLAYING_NOT_RADIO_BAND
            = 8182;

    /**
     * log id for getting the current band to highlight.
     */
    public static final int RADIO_POPUP_PRESET_PLAYING_HIGHLIGHT_BAND
            = 8183;

    /**
     * log id indicates that the preset list is filtered by frequency.
     */
    public static final int RADIO_POPUP_PRESET_PLAYING_FREQUENCY_FILTER
            = 8184;

    /**
     * log id indicates the current preset index.
     */
    public static final int RADIO_POPUP_PRESET_PLAYING_CURRENT_INDEX
            = 8185;

    /**
     * log id indicates whether the playing station is secondary or not.
     */
    public static final int MIXED_PRESET_FRAGMENT_SECONDARY_STATION
            = 8186;

    /**
     * log id indicates the preset stored status for secondary station highlation.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_STORED_STATUS
            = 8187;

    /**
     * log id indicates the all station list size notified from service.
     */
    public static final int DAB_ALL_LIST_NOTIFY = 8188;

    /**
     * log id indicates the temporary all station list size notified from service.
     */
    public static final int DAB_ALL_LIST_NOTIFY_TEMP = 8189;

    /**
     * log id indicates the temporary all station list size on station list complete.
     */
    public static final int DAB_ALL_LIST_NOTIFY_STATION_LIST_COMPLETE = 8190;

    /**
     * log id indicates the all station list size on station list complete.
     */
    public static final int DAB_ALL_LIST_NOTIFY_COMPLETE = 8191;

    /**
     * log id indicates the genre station list size on station list complete.
     */
    public static final int DAB_GENRE_LIST_ALL = 8192;

    /**
     * log id indicates the genre station list size notified from service.
     */
    public static final int GENRE_NOTIFY_LIST = 8193;

    /**
     * log id indicates the temporary genre station list size notified from service.
     */
    public static final int GENRE_NOTIFY_LIST_TEMP = 8194;

    /**
     * log id indicates the temporary genre station list size on station list complete.
     */
    public static final int GENRE_NOTIFY_LIST_COMPLETE = 8195;

    /**
     * log id indicates the ensemble station list size on station list complete.
     */
    public static final int NOTIFY_ENSEMBLE_LIST_ALL = 8196;

    /**
     * log id indicates the ensemble station list size notified from service.
     */
    public static final int NOTIFY_ENSEMBLE = 8197;

    /**
     * log id indicates the temporary ensemble station list size notified from service.
     */
    public static final int NOTIFY_ENSEMBLE_TEMP = 8198;

    /**
     * log id indicates the temporary ensemble station list size on station list complete.
     */
    public static final int NOTIFY_ENSEMBLE_TEMP_COMPLETE = 8199;

    /**
     * log id indicates the all station list size in adapter.
     */
    public static final int DAB_ALL_LIST_ADAPTER = 8200;

    /**
     * log id indicates the station list size notified from service.
     */
    public static final int RADIO_SCAN_LIST_SIZE = 8201;

    /**
     * log id indicates the temporary station list size notified from service.
     */
    public static final int RADIO_SCAN_LIST_SIZE_TEMP = 8202;

    /**
     * log id indicates the temporary station list size on station list complete.
     */
    public static final int RADIO_SCAN_LIST_SIZE_TEMP_COMPLETE = 8203;

    /**
     * log id indicates the station list size on station list complete.
     */
    public static final int RADIO_SCAN_LIST_SIZE_COMPLETE = 8204;

    /**
     * log id indicates the all station list empty.
     */
    public static final int DAB_ALL_LIST_NOTIFY_LIST_EMPTY = 8205;

    /**
     * log id indicates the ensemble station list empty.
     */
    public static final int DAB_ALL_LIST_NOTIFY_ENSEMBLE_LIST_EMPTY = 8206;

    /**
     * log id indicates the genre station list empty.
     */
    public static final int DAB_ALL_LIST_NOTIFY_GENRE_LIST_EMPTY = 8207;

    /**
     * log id indicates the retry popup visibility
     */
    public static final int RADIO_SCAN_RETRY_POP_UP = 8208;

    /**
     * log id indicates the dab presence value
     */
    public static final int RADIO_SCAN_FM2_PRESENCE = 8209;

    /**
     * log id indicates the band value
     */
    public static final int RADIO_SCAN_BAND = 8210;

    /**
     * Variable to update station list
     */
    public static final int DAB_RFRSH_UPDATE_LIST = 8211;

    /**
     * log id indicates radio playing fragment.
     */
    public static final int RADIO_HMI_PLYING_REPLACEMENT = 8212;

    /**
     * log id indicates the status of register global layout listener.
     */
    public static final int MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR = 8213;

    /**
     * log id indicates the live register global layout listener.
     */
    public static final int MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE = 8214;

    /**
     * log id indicates the new register global layout listener.
     */
    public static final int MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW = 8215;

    /**
     * log id indicates the status of unregister global layout listener.
     */
    public static final int MEDIA_HMI_UNRGTR_GBL_RGTR_LAYOUT_LSNR = 8216;

    /**
     * log id indicates the live unregister global layout listener.
     */
    public static final int MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_ALIVE = 8217;

    /**
     * log id indicates the new unregister global layout listener..
     */
    public static final int MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW = 8218;

    /**
     * log id indicates link station in DabMetadatafragment
     */
    public static final int DAB_METADAFRGMNT_LINK_STATION = 8219;

    /**
     * log id indicates on touch action in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_ON_TOUCH = 8220;

    /**
     * log id indicates next cursor position in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_NEXT_CURSOR_POS = 8221;

    /**
     * log id indicates cursor down stepsize in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_CURSOR_DOWN = 8222;

    /**
     * log id indicates cursor up stepsize in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_CURSOR_UP = 8223;

    /**
     * log id indicates on touch action in RadioBrowseScanFragment adapter.
     */
    public static final int RADIO_BROWSE_SCAN_ADAPTER_ON_TOUCH = 8224;

    /**
     * log id indicates next cursor position in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MGR_NEXT_CURSOR_POS = 8225;

    /**
     * log id indicates cursor down action in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MGR_CURSOR_DOWN = 8226;

    /**
     * log id indicates cursor up action in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MGR_CURSOR_UP = 8227;

    /**
     * log id indicates link station in DabMetadatafragment
     */
    public static final int DAB_ALL_LIST_NEXT_POS = 8228;

    /**
     * log id indicates link station in DabMetadatafragment
     */
    public static final int DAB_ALL_LIST_CURSOR_DOWN = 8229;

    /**
     * log id indicates link station in DabMetadatafragment
     */
    public static final int DAB_ALL_LIST_CURSOR_UP = 8230;

    /**
     * log id indicates link station in DabMetadatafragment
     */
    public static final int DAB_GENRE_MNGR_FRAGMENT_NEXT_POS = 8231;

    /**
     * Log id to indicate tuned preset station short name.
     */
    public static final int RADIO_HMI_SERVICE_TUNED_PRESET_SHORT_NAME = 8232;

    /**
     * Log id to indicate country code.
     */
    public static final int RADIO_HMI_SERVICE_GET_COUNTRY_CODE = 8233;

    /**
     * log id indicates preset popup
     */
    public static final int PRESET_POPUP = 8234;

    /**
     * log id indicates link station list in Ensemble Sublist fragment
     */
    public static final int DAB_ENSEMBLE_LIST_IN_STATION_LIST_FRAGMENT = 8235;

    /**
     * log id indicates link station list in Genre Sublist fragment
     */
    public static final int DAB_GENRE_FILTER_STATION_LIST_IN_STATION_FRAGEMENT = 8236;

    /**
     * log id to indicate preset button click status
     */
    public static final int RADIO_WIDGET_SEEK_CANCEL_PRESET_PRESS_STATUS
            = 8237;
    /**
     * log id indicates station info received on wave band change
     */
    public static final int AIDL_NOTIFY_CHANGE_WAVE_BAND_STATION_INFO = 8238;

    /**
     * log id indicates cancelling of the station list scan request on pause
     */
    public static final int CANCEL_REQUEST_STATION_LIST_ON_PAUSE = 8239;

    /**
     * log id indicates radio browse fragment is added
     */
    public static final int RADIO_BROWSE_SINGLE_PANE_VIEW_ADDED = 8240;

    /**
     * log id indicates radio browse last mode fragment
     */
    public static final int RADIO_BROWSE_LAST_MODE_FRAGMENT = 8241;

    /**
     * log id indicates preset button press status in mixed preset
     */
    public static final int MIXD_PRESET_ONCURN_STN_CHND_PRESET_BTN_PRESS_STATUS = 8242;

    /**
     * log id indicates radio widget highlight index
     */
    public static final int DAB_WIDGET_PRESET_HIGHLIGHT_INDEX = 8243;

    /**
     * log id indicates personal account status in mixed preset
     */
    public static final int MIXD_PRESET_ONCREATE_PERSONAL_ACC_STATUS = 8244;

    /**
     * log id indicates the linking status in DabMetadataFragment.
     */
    public static final int DAB_METADATA_LINKING_STATUS = 8245;

    /**
     * Log id indicates the Slide Show status in Radio HMI service interface.
     */
    public static final int DAB_SLIDE_SHOW_DISPLAY_STATUS = 8246;

    /**
     * Log id indicates the Slide Show status in DabMetadataFragment.
     */
    public static final int DAB_SLIDE_SHOW_DISPLAY_STATUS_DAB_META_DATA_FRAG = 8247;

    /**
     * Log id indicates the Slide Show status in onDisplayImageTypeChanged method.
     */
    public static final int DAB_SLIDE_SHOW_DISPLAY_STATUS_ON_DISPLAY_TYPE_CHANGED = 8248;

    /**
     * Log id indicates the Slide Show status in update Station logo method.
     */
    public static final int DAB_SLIDE_SHOW_DISPLAY_STATUS_UPDATE_STATION_LOGO = 8249;

    /**
     * Log id indicates the Slide Show status in update Album art method.
     */
    public static final int DAB_SLIDE_SHOW_DISPLAY_STATUS_UPDATE_ALBUM_ART = 8250;

    /**
     * Log id indicates the Slide Show status in updateSlideShowImage.
     */
    public static final int DAB_SLIDE_SHOW_DISPLAY_STATUS_INFO_POPUP = 8251;

    /**
     * log id indicates the all station abc list.
     */
    public static final int DAB_ALL_LIST_ABC_ARRAY = 8252;

    /**
     * Variable to keep the service not available popup show.
     */
    public static final int DAB_SERVICE_NOT_AVAILABLE_POP_UP_SHOW_POPUP
            = RADIO_HMI_SR22_HEADER_ID_START + 1;

    /**
     * log id to keep the driver distraction state.
     */
    public static final int DRIVER_DISTRACTION_RESTRICTION_STATE
            = RADIO_HMI_SR22_HEADER_ID_START + 2;

    /**
     * log id for zoomed slideshow.
     */
    public static final int DAB_ZOOMED_SLIDESHOW_IMAGE
            = RADIO_HMI_SR22_HEADER_ID_START + 3;

    /**
     * log id for zoomed slideshow visibility status.
     */
    public static final int DAB_HMI_ZOOMED_SLIDESHOW_SHOWN_STATUS
            = RADIO_HMI_SR22_HEADER_ID_START + 4;

    /**
     * log id for onCurrentEpgChanged epg list size
     */
    public static final int DAB_HMI_DABMETA_ONCRNT_EPG_LIST
            = RADIO_HMI_SR22_HEADER_ID_START + 5;

    /**
     * log id for getCurrentStationEpgList epg list size
     */
    public static final int DAB_HMI_RADIO_HMI_SRV_EPG_LIST
            = RADIO_HMI_SR22_HEADER_ID_START + 6;

    /**
     * Log id for epg list
     */
    public static final int DAB_EPG_LIST_LOG_CONSTANT
            = RADIO_HMI_SR22_HEADER_ID_START + 7;

    /**
     * Log id for EPG list visibility in DABNOWPLAYINGFRAGMENT
     */
    public static final int DAB_NOW_PLAY_SET_EPG_LIST_VISIBILITY
            = RADIO_HMI_SR22_HEADER_ID_START + 8;

    /**
     * Log id for click of guide button in DABNOWPLAYINGFRAGMENT
     */
    public static final int DAB_NOW_PLAY_ON_EXTRA_BUTTON_CLICKED
            = RADIO_HMI_SR22_HEADER_ID_START + 9;

    /**
     * Log id for close EPG list in DABNOWPLAYINGFRAGMENT
     */
    public static final int DAB_NOW_PLAY_CLOSE_EPG_LIST
            = RADIO_HMI_SR22_HEADER_ID_START + 10;

    /**
     * Log id for check whether EPG list is open or not in DABNOWPLAYINGFRAGMENT
     */
    public static final int DAB_NOW_PLAY_IS_EPG_LIST_SHOWNN
            = RADIO_HMI_SR22_HEADER_ID_START + 11;

    /**
     * Log id for EPG list size
     */
    public static final int DAB_EPG_LIST_LOAD_EPG_LIST_SIZE
            = RADIO_HMI_SR22_HEADER_ID_START + 12;

    /**
     * Log id for EPG list on close
     */
    public static final int DAB_EPG_LIST_ON_CLOSE
            = RADIO_HMI_SR22_HEADER_ID_START + 13;

    /**
     * Log id for on current EPG changed
     */
    public static final int DAB_EPG_LIST_ON_CRNT_EPG_CHANGED_REASON_LIST_SIZE
            = RADIO_HMI_SR22_HEADER_ID_START + 14;

    /**
     * Log id for onTimeFormatChanged
     */
    public static final int RADIO_EVENT_LISTENER_TIME_FORMAT
            = RADIO_HMI_SR22_HEADER_ID_START + 15;

    /**
     * Log id for getCurrentTimeFormat
     */
    public static final int RADIO_HSM_CURRENT_TIME_FORMAT
            = RADIO_HMI_SR22_HEADER_ID_START + 16;

    /**
     * Log id for onTimeFormatChanged
     */
    public static final int DAB_EPG_FRAGMNT_TIME_CHANGED
            = RADIO_HMI_SR22_HEADER_ID_START + 17;

    /**
     * Log id for handleExtraButtonClick
     */
    public static final int DAB_METAFRGMNT_HANDLE_CLICK
            = RADIO_HMI_SR22_HEADER_ID_START + 18;

    /**
     * Variable to represent on country code
     */
    public static final int RBMPHF_LOAD_CATEGORY_COUNTRCODE
            = RADIO_HMI_SR22_HEADER_ID_START + 19;

    /**
     * Variable to represent on country code
     */
    public static final int RBSF_LOAD_CATEGORY_COUNTRCODE
            = RADIO_HMI_SR22_HEADER_ID_START + 20;

    /**
     * Log id for sortmode and currentband
     */
    public static final int RRFLF_STATION_LIST_DATA
            = RADIO_HMI_SR22_HEADER_ID_START + 21;

    /**
     * Log id for setSortButtonHighlight
     */
    public static final int RBSF_SORT_BUTTON
            = RADIO_HMI_SR22_HEADER_ID_START + 22;

    /**
     * Log id for setSortButtonVisibility
     */
    public static final int RBSF_SORT_BUTTON_VISIBILITY
            = RADIO_HMI_SR22_HEADER_ID_START + 23;

    /**
     * Log id for loadStationList
     */
    public static final int RBSF_LOAD_STATION_DATA
            = RADIO_HMI_SR22_HEADER_ID_START + 24;

    /**
     * Log id for handleSourceChange
     */
    public static final int RGCMF_HANDLE_SOURCE_CHANGE
            = RADIO_HMI_SR22_HEADER_ID_START + 25;

    /**
     * Log id for handleSourceChange
     */
    public static final int DESLF_HANDLE_SOURCE_CHANGE
            = RADIO_HMI_SR22_HEADER_ID_START + 26;

    /**
     * Log id for ensemble onTextChange
     */
    public static final int DAB_ENSEMBLE_LIST_FRAGMENT_ON_TXT_CHNG_PRESSED_KEY
            = RADIO_HMI_SR22_HEADER_ID_START + 27;

    /**
     * Log id for genre onTextChange
     */
    public static final int DAB_GENRE_MNGR_FRAGMENT_ON_TXT_CHNG_PRESSED_KEY
            = RADIO_HMI_SR22_HEADER_ID_START + 28;

    /**
     * Log id for ensemble available abc character list size
     */
    public static final int DAB_ENSEMBLE_AVAILABLE_ABC_CHAR_SIZE
            = RADIO_HMI_SR22_HEADER_ID_START + 29;

    /**
     * Log id for genre available abc character list size
     */
    public static final int DAB_GENRE_AVAILABLE_ABC_CHAR_SIZE
            = RADIO_HMI_SR22_HEADER_ID_START + 30;

    /**
     * Log id for widget preset display
     */
    public static final int RADIO_WIDGET_PRESET_POSITION
            = RADIO_HMI_SR22_HEADER_ID_START + 31;
    public static final int RADIO_WIDGET_PRESET_SAME_SOURCE
            = RADIO_HMI_SR22_HEADER_ID_START + 32;
    public static final int RADIO_WIDGET_PRESET_SOURCE
            = RADIO_HMI_SR22_HEADER_ID_START + 33;
    public static final int RADIO_WIDGET_PRESET_LIST_NULL
            = RADIO_HMI_SR22_HEADER_ID_START + 34;
    public static final int RADIO_WIDGET_PRESET_HIGHLIGHT_INDEX
            = RADIO_HMI_SR22_HEADER_ID_START + 35;
    public static final int RADIO_WIDGET_PRESET_INFO_NULL
            = RADIO_HMI_SR22_HEADER_ID_START + 36;
    public static final int RADIO_WIDGET_PRESET_STATION_NULL
            = RADIO_HMI_SR22_HEADER_ID_START + 37;
    public static final int RADIO_WIDGET_PRESET_HIGHLIGHT_FAILED
            = RADIO_HMI_SR22_HEADER_ID_START + 38;
    public static final int RADIO_WIDGET_PRESET_LOWEST_INDEX
            = RADIO_HMI_SR22_HEADER_ID_START + 39;
    public static final int RADIO_WIDGET_PRESET_GET_HIGHLIGHT_INDEX
            = RADIO_HMI_SR22_HEADER_ID_START + 40;
    public static final int RADIO_WIDGET_PRESET_SOURCE_TYPE
            = RADIO_HMI_SR22_HEADER_ID_START + 41;
    public static final int DAB_ENSEMBLE_REFRESH_CLICK_ENSEMBLE_POSITION
            = RADIO_HMI_SR22_HEADER_ID_START + 42;
    public static final int DAB_ENSEMBLE_LIST_SIZE
            = RADIO_HMI_SR22_HEADER_ID_START + 43;
    public static final int DAB_CLICKED_GENRE_ITEM_INFO
            = RADIO_HMI_SR22_HEADER_ID_START + 44;

    /**
     * Log id for Back button Implementation
     */
    public static final int DAB_HARD_KEY_SUBSCRIBED
            = RADIO_HMI_SR22_HEADER_ID_START + 45;
    public static final int DAB_HARD_KEY_UNSUBSCRIBED
            = RADIO_HMI_SR22_HEADER_ID_START + 46;
    public static final int DAB_SCREEN_OFF_ON_STATUS
            = RADIO_HMI_SR22_HEADER_ID_START + 47;
    public static final int DAB_POP_UP_DISPLAY_STATUS
            = RADIO_HMI_SR22_HEADER_ID_START + 48;
    public static final int DAB_HK_RECEIVER_UNSUBSCRIBED_ON_SCREEN_OFF
            = RADIO_HMI_SR22_HEADER_ID_START + 49;
    public static final int DAB_WIDGET_IS_VIEW_CREATED
            = RADIO_HMI_SR22_HEADER_ID_START + 50;
    public static final int DAB_WIDGET_IS_ATTACHED
            = RADIO_HMI_SR22_HEADER_ID_START + 51;
    public static final int DAB_WIDGET_SET_IS_VIEW_CREATED_STATUS
            = RADIO_HMI_SR22_HEADER_ID_START + 52;
    public static final int RADIO_KEYSENSE_STATUS
            = RADIO_HMI_SR22_HEADER_ID_START + 53;
    public static final int RADIO_KEYSENSE_STATUS_IN_MIXEDPRESET
            = RADIO_HMI_SR22_HEADER_ID_START + 54;
    public static final int RADIO_KEYSENSE_STATUS_IN_PLAY_BACK
            = RADIO_HMI_SR22_HEADER_ID_START + 55;
    public static final int RADIO_KEYSENSE_POPUP_IS_SHOWN
            = RADIO_HMI_SR22_HEADER_ID_START + 56;


}
