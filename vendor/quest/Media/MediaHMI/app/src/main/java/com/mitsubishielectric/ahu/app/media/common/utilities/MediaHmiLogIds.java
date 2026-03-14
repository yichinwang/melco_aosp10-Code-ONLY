/**
 * @file        MediaHmiLogIds.java
 * @brief       This class is for saving Log IDs for MediaHmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rahul H
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

/**
 * @brief This class is for saving Log IDs for MediaHmi
 */
public class MediaHmiLogIds {


    /**
     * Log Id's starting from 11001 to 13000 is for Radio HMI SR22
     */
    public static final int RADIO_HMI_SR22_HEADER_ID_START = 11000;

    /**
     * Log Id's starting from 20000 to 25000 is for Media HMI SR22
     */
    public static final int MEDIA_HMI_SR22_HEADER_ID_START = 20000;

    /**
     * Log Id's starting from 25000 for Media HMI SR23
     */
    public static final int MEDIA_HMI_SR23_HEADER_ID_START = 25000;

    /**
     * Log dog id for Radio ranges from 1001 and 2500.
     */
    private static final int RADIO_HMI_HEADER_ID_START = 1000;

    /**
     * Log dog id for Media ranges from 2500.
     */
    private static final int MEDIA_HMI_HEADER_ID_START = 2500;

    /**
     * Log dog id for Dab ranges from 8000.
     */
    private static final int DAB_HMI_HEADER_ID_START = 8000;

    /**
     * Log dog id for Dab ranges upto 9000.
     */
    private static final int DAB_HMI_HEADER_ID_END = 9000;

    /**
     * Log dog id for Siriusxm ranges from 5000.
     */
    private static final int SIRIUSXM_HMI_HEADER_ID_START = 5000;

    /**
     * Log dog id for Siriusxm ranges from 5000.
     */
    private static final int SIRIUSXM_HMI_HEADER_ID_END = 6000;

    /**
     * Variable to represent stationInfo in RadioBrowseScanListAdapter.
     */
    public static final int RADIO_BROWSE_SCAN_LIST_ADAPTER_STATION_INFO
            = RADIO_HMI_HEADER_ID_START + 1;

    /**
     * Variable to represent highlighted index position in RadioBrowseScanListAdapter.
     */
    public static final int RADIO_BROWSE_SCAN_LIST_ADAPTER_HIGHLIGHTED_INDEX
            = RADIO_HMI_HEADER_ID_START + 2;

    /**
     * Variable to represent highlighted index position in RadioPresetManagerListAdapter.
     */
    public static final int RADIO_PRESET_MANAGER_LISTS_ADAPTER_HIGHLIGHTED_INDEX
            = RADIO_HMI_HEADER_ID_START + 3;

    /**
     * Variable to represent the station name in RadioPresetManagerListAdapter.
     */
    public static final int RADIO_PRESET_MANAGER_LISTS_ADAPTER_STATION_NAME
            = RADIO_HMI_HEADER_ID_START + 4;

    /**
     * Variable to represent the display frequency in RadioPresetManagerListAdapter.
     */
    public static final int RADIO_PRESET_MANAGER_LISTS_ADAPTER_DISPLAY_FREQUENCY
            = RADIO_HMI_HEADER_ID_START + 5;

    /**
     * Variable to represent stationInfo in RadioWidgetNowPlayFragment.
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_STATION_INFO
            = RADIO_HMI_HEADER_ID_START + 6;

    /**
     * Variable to represent metadata info in RadioWidgetNowPlayFragment.
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_METADATA_INFO
            = RADIO_HMI_HEADER_ID_START + 7;

    /**
     * Radio Module name not found exception
     */
    public static final int RADIO_NAME_NOT_FOUND_EXCEPTION
            = RADIO_HMI_HEADER_ID_START + 8;

    /**
     * Variable to represent update scroll position index in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_SCROLL_POS_UPDATE_INDEX
            = RADIO_HMI_HEADER_ID_START + 8;

    /**
     * Variable to represent current station frequency of highlightStation in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_HIGHLIGHT_CURRENT_STATION_FREQ
            = RADIO_HMI_HEADER_ID_START + 9;

    /**
     * Variable to represent on tune scan complete result in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_TUNE_SCAN_COMPLETE_RESULT
            = RADIO_HMI_HEADER_ID_START + 10;

    /**
     * Variable to represent on seek complete result in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_SEEK_COMPLETE_RESULT
            = RADIO_HMI_HEADER_ID_START + 11;

    /**
     * Variable to represent recycler state in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_RECYCLER_STATE
            = RADIO_HMI_HEADER_ID_START + 12;

    /**
     * Variable to represent preset list size in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 13;

    /**
     * Variable to represent preset index and visible item count of preset bank finder in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_BANK_FINDER_INDEX_ITEM_COUNT
            = RADIO_HMI_HEADER_ID_START + 14;

    /**
     * Variable to represent the position of item short press in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_SHORT_PRESS_POS
            = RADIO_HMI_HEADER_ID_START + 15;

    /**
     * Variable to represent the index of item long press in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_LONG_PRESS_INDEX
            = RADIO_HMI_HEADER_ID_START + 16;

    /**
     * Variable to represent the switch tab position in RadioBrowseSinglePaneFragment.
     */
    public static final int RADIO_BROWSE_FRAGMENT_SWITCH_TAB_POS
            = RADIO_HMI_HEADER_ID_START + 17;

    /**
     * Variable to represent the last fragment in RadioBrowseSinglePaneFragment.
     */
    public static final int RADIO_BROWSE_FRAGMENT_LAST_FRAGMENT
            = RADIO_HMI_HEADER_ID_START + 18;

    /**
     * Variable to represent the current playing station frequency in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_PLAYING_FREQ
            = RADIO_HMI_HEADER_ID_START + 19;

    /**
     * Variable to represent the scan list click position in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_CLICK_POS
            = RADIO_HMI_HEADER_ID_START + 20;

    /**
     * Variable to represent the key enter press in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_KNOB_EVENT_ENTER_KEY_PRESS
            = RADIO_HMI_HEADER_ID_START + 21;

    /**
     * Variable to represent tune knob scroll right step size in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_RIGHT_POS
            = RADIO_HMI_HEADER_ID_START + 22;

    /**
     * Variable to represent tune knob scroll left step size in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_LEFT_POS
            = RADIO_HMI_HEADER_ID_START + 23;

    /**
     * Variable to represent failed frequency status in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_GETING_FREQUENCY_STATUS
            = RADIO_HMI_HEADER_ID_START + 24;

    /**
     * Variable to represent the parameters of changeListItemPositionUp in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_ITEM_POS_UP_STEP
            = RADIO_HMI_HEADER_ID_START + 25;

    /**
     * Variable to represent the parameters of changeListItemPositionDown in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_ITEM_POS_DOWN_STEP
            = RADIO_HMI_HEADER_ID_START + 26;

    /**
     * Variable to represent stationInfoaArrayList of tuneStation in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_STATION_INFO_ARRAY_LIST
            = RADIO_HMI_HEADER_ID_START + 27;

    /**
     * Variable to represent load frequency in RadioDirectTuneFragment.
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_LOAD_FREQ
            = RADIO_HMI_HEADER_ID_START + 28;

    /**
     * Variable to represent on left arrow press exception in RadioDirectTuneFragment.
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_ON_LEFT_ARROW_PRESS
            = RADIO_HMI_HEADER_ID_START + 29;

    /**
     * Variable to represent on right arrow press exception in RadioDirectTuneFragment.
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_ON_RIGHT_ARROW_PRESS
            = RADIO_HMI_HEADER_ID_START + 30;


    /**
     * Variable to represent metadata info in RadioMetaDataFragment.
     */
    public static final int RADIO_META_DATA_FRAGMENT_METADATA_INFO
            = RADIO_HMI_HEADER_ID_START + 31;

    /**
     * Variable to represent station info in RadioMetaDataFragment.
     */
    public static final int RADIO_META_DATA_FRAGMENT_STATION_INFO
            = RADIO_HMI_HEADER_ID_START + 32;

    /**
     * Variable to represent add direct tune Exception in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ADD_DIRECT_TUNE_EXCEPTION
            = RADIO_HMI_HEADER_ID_START + 33;

    /**
     * Variable to represent onScrolledRight Exception in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_RIGHT_EXCEPTION
            = RADIO_HMI_HEADER_ID_START + 34;

    /**
     * Variable to represent onScrolledLeft Exception in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_LEFT_EXCEPTION
            = RADIO_HMI_HEADER_ID_START + 35;

    /**
     * Variable to represent onSeek complete result in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SEEK_COMPLETE_RESULT
            = RADIO_HMI_HEADER_ID_START + 36;

    /**
     * Variable to represent preset status of onPresetChanged in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_PRESET_CHANGED
            = RADIO_HMI_HEADER_ID_START + 37;

    /**
     * Variable to represent station info of onCurrentStationChange in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_CURRENT_STATION_CHANGE
            = RADIO_HMI_HEADER_ID_START + 38;

    /**
     * Variable to represent onStationNameClick position in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_STATION_NAME_CLICK_INDEX
            = RADIO_HMI_HEADER_ID_START + 39;

    /**
     * Variable to represent highlighted index in MixedPresetRecyclerViewAdapter.
     */
    public static final int MIXED_PRESET_ADAPTER_HIGHLIGHTED_INDEX
            = RADIO_HMI_HEADER_ID_START + 40;

    /**
     * Variable to represent preset frequency in MixedPresetRecyclerViewAdapter.
     */
    public static final int MIXED_PRESET_ADAPTER_PRESET_FREQ
            = RADIO_HMI_HEADER_ID_START + 41;

    /**
     * Variable to represent highlighted index in RadioPopupPresetPlayingAdapter.
     */
    public static final int RADIO_POPUP_PLAYING_ADAPTER_HIGHLIGHTED_INDEX
            = RADIO_HMI_HEADER_ID_START + 42;

    /**
     * Variable to represent notify event in MixedPresetModel.
     */
    public static final int MIXED_PRESET_MODEL_HMI_EVENT
            = RADIO_HMI_HEADER_ID_START + 43;

    /**
     * Variable to represent highlighted index in MixedPresetModel.
     */
    public static final int MIXED_PRESET_MODEL_HIGHLIGHTED_INDEX
            = RADIO_HMI_HEADER_ID_START + 44;

    /**
     * Variable to represent preset bank position in MixedPresetModel.
     */
    public static final int MIXED_PRESET_MODEL_PRESET_BANK_POS
            = RADIO_HMI_HEADER_ID_START + 45;

    /**
     * Variable to represent selected source in MixedPresetModel.
     */
    public static final int MIXED_PRESET_MODEL_SELECTED_SOURCE
            = RADIO_HMI_HEADER_ID_START + 46;

    /**
     * Variable to represent notify event in RadioBrowseModel.
     */
    public static final int RADIO_BROWSE_MODEL_HMI_EVENT
            = RADIO_HMI_HEADER_ID_START + 47;

    /**
     * Variable to represent notify event in RadioBrowseScanModel.
     */
    public static final int RADIO_BROWSE_SCAN_MODEL_HMI_EVENT
            = RADIO_HMI_HEADER_ID_START + 48;

    /**
     * Variable to represent highlighted index in RadioBrowseScanModel.
     */
    public static final int RADIO_BROWSE_SCAN_MODEL_HIGHLIGHTED_INDEX
            = RADIO_HMI_HEADER_ID_START + 49;

    /**
     * Variable to represent parameters of getStationList in RadioBrowseScanModel.
     */
    public static final int RADIO_BROWSE_SCAN_MODEL_GET_STATION_LIST
            = RADIO_HMI_HEADER_ID_START + 50;

    /**
     * Variable to represent notify event in RadioMetadataModel.
     */
    public static final int RADIO_METADATA_MODEL_HMI_EVENT
            = RADIO_HMI_HEADER_ID_START + 51;

    /**
     * Variable to represent notify event in RadioPlaybackControlModel.
     */
    public static final int RADIO_PLAYBACK_CONTROL_MODEL_HMI_EVENT
            = RADIO_HMI_HEADER_ID_START + 52;

    /**
     * Variable to represent parameters of seek in RadioPlaybackControlModel.
     */
    public static final int RADIO_PLAYBACK_CONTROL_MODEL_SEEK_PARAMS
            = RADIO_HMI_HEADER_ID_START + 53;

    /**
     * Variable to represent parameters of tuneScan in RadioPlaybackControlModel.
     */
    public static final int RADIO_PLAYBACK_CONTROL_MODEL_TUNE_SCAN_PARAMS
            = RADIO_HMI_HEADER_ID_START + 54;

    /**
     * Variable to represent parameters of step in RadioPlaybackControlModel.
     */
    public static final int RADIO_PLAYBACK_CONTROL_MODEL_STEP_PARAMS
            = RADIO_HMI_HEADER_ID_START + 55;

    /**
     * Variable to represent parameters of tuneFrequency in RadioPlaybackControlModel.
     */
    public static final int RADIO_PLAYBACK_CONTROL_MODEL_TUNE_FREQ_PARAMS
            = RADIO_HMI_HEADER_ID_START + 56;

    /**
     * Variable to represent the confirmation tone type in RadioPlaybackControlModel.
     */
    public static final int RADIO_PLAYBACK_CONTROL_MODEL_CONFIRMATION_TONE
            = RADIO_HMI_HEADER_ID_START + 57;

    /**
     * Variable to represent the presetInfoList size in RadioPopupPresetPlayingModel.
     */
    public static final int RADIO_POPUP_PLAYING_MODEL_PRESET_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 58;

    /**
     * Variable to represent tune preset in RadioPopupPresetPlayingModel.
     */
    public static final int RADIO_POPUP_PLAYING_MODEL_TUNE_PRESET
            = RADIO_HMI_HEADER_ID_START + 59;

    /**
     * Variable to represent the event notified in RadioPresetManagerModel.
     */
    public static final int RADIO_PRESET_MANAGER_MODEL_NOTIFY_EVENT
            = RADIO_HMI_HEADER_ID_START + 60;

    /**
     * Variable to represent the preset list item in that position on item click in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_ITEM_CLICK
            = RADIO_HMI_HEADER_ID_START + 61;

    /**
     * Variable to represent onScrollDone in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_ON_SCROLL_DONE
            = RADIO_HMI_HEADER_ID_START + 62;

    /**
     * Variable to represent the status of onSuccessTuningPresetInfo in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_SUCCESS_TUNING_STATUS
            = RADIO_HMI_HEADER_ID_START + 63;

    /**
     * Variable to represent onFailedTuningPresetInfo in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_FAILED_TUNING
            = RADIO_HMI_HEADER_ID_START + 64;

    /**
     * Variable to represent adapterRefresh method entry in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_ADAPTER_REFRESH
            = RADIO_HMI_HEADER_ID_START + 65;

    /**
     * Variable to represent seek result cancel in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_SEEK_RESULT_CANCEL
            = RADIO_HMI_HEADER_ID_START + 66;

    /**
     * Variable to represent invalid seek result in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_INVALID_SEEK_RESULT
            = RADIO_HMI_HEADER_ID_START + 67;

    /**
     * Variable to represent positionOptimiser method entry in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_POSITION_OPTIMISER
            = RADIO_HMI_HEADER_ID_START + 68;

    /**
     * Variable to represent parameters of presetPositionSaver in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_POSITION_SAVER
            = RADIO_HMI_HEADER_ID_START + 69;

    /**
     * Variable to represent presetBankShifter method entry in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_BANK_SHIFTER
            = RADIO_HMI_HEADER_ID_START + 70;

    /**
     * Variable to represent highlightPresetItem method entry in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_HIGHLIGHT_PRESET_ITEM
            = RADIO_HMI_HEADER_ID_START + 71;

    /**
     * Variable to represent action up event of onTouch in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_ACTION_UP_EVENT
            = RADIO_HMI_HEADER_ID_START + 72;

    /**
     * Variable to represent Touch event not handled in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_TOUCH_EVENT_NOT_HANDLED
            = RADIO_HMI_HEADER_ID_START + 73;

    /**
     * Variable to represent parameters of refreshPresetInfoItemHighlightion in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_REFRESH_PRESET_ITEM_HIGHLIGHTION_POS
            = RADIO_HMI_HEADER_ID_START + 74;

    /**
     * Variable to represent onPresetPrevClick method entry in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_PREV_CLICK
            = RADIO_HMI_HEADER_ID_START + 75;

    /**
     * Variable to represent onPresetNextClick method entry in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_NEXT_CLICK
            = RADIO_HMI_HEADER_ID_START + 76;

    /**
     * Variable to represent reloadPresetList method entry in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_RELOAD_PRESET_LIST
            = RADIO_HMI_HEADER_ID_START + 77;

    /**
     * Variable to represent onPresetChanged status in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_CHANGED_STATUS
            = RADIO_HMI_HEADER_ID_START + 78;

    /**
     * Variable to represent current station frequency of presetHighlightOperation in MixedPresetFragment.
     */
    public static final int MIXED_PRESET_FRAGMENT_CURRENT_STATION_FREQ
            = RADIO_HMI_HEADER_ID_START + 79;


    /**
     * Variable to represent stationInfo of onTuneComplete in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_TUNE_COMPLETE_STATION_INFO
            = RADIO_HMI_HEADER_ID_START + 80;

    /**
     * Variable to represent tune knob browse enter action in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_TUNE_BROWSE_ENTER_ACTION
            = RADIO_HMI_HEADER_ID_START + 81;

    /**
     * Variable to represent tune knob scroll right action in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION
            = RADIO_HMI_HEADER_ID_START + 82;

    /**
     * Variable to represent tune knob scroll left action in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION
            = RADIO_HMI_HEADER_ID_START + 83;

    /**
     * Variable to represent tune knob browse enter action not required in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 84;

    /**
     * Variable to represent tune knob scroll right action not required in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 85;

    /**
     * Variable to represent tune knob scroll left action not required in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 86;

    /**
     * Variable to represent highlightPresetItem method entry in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_HIGHLIGHT_PRESET_ITEM
            = RADIO_HMI_HEADER_ID_START + 87;

    /**
     * Variable to represent selected index is empty in RadioPresetManagerListsAdapter.
     */
    public static final int RADIO_PRESET_MANAGER_LISTS_ADAPTER_SELECTED_INDEX_EMPTY
            = RADIO_HMI_HEADER_ID_START + 88;

    /**
     * Variable to represent onNotifyRequestStationList method entry in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_REQ_STATION_LIST
            = RADIO_HMI_HEADER_ID_START + 89;

    /**
     * Variable to represent notify scan status in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_SCAN_STATUS
            = RADIO_HMI_HEADER_ID_START + 90;

    /**
     * Variable to represent parameters of onNotifyRequestStationListComplete in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_REQUEST_STATION_LIST
            = RADIO_HMI_HEADER_ID_START + 91;

    /**
     * Variable to represent parameters of onRequestScanStationListComplete in RadioBrowseScanFragment
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_REQ_SCAN_LIST_COMPLETE_PARAMS
            = RADIO_HMI_HEADER_ID_START + 93;

    /**
     * Variable to represent update station list size in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_UPDATE_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 94;

    /**
     * Variable to represent tune browse enter action in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_TUNE_BROWSE_ENTER_ACTION
            = RADIO_HMI_HEADER_ID_START + 95;

    /**
     * Variable to represent tune scroll right action in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION
            = RADIO_HMI_HEADER_ID_START + 96;

    /**
     * Variable to represent tune scroll left action in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION
            = RADIO_HMI_HEADER_ID_START + 97;

    /**
     * Variable to represent tune browse enter action not required in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 98;

    /**
     * Variable to represent tune scroll right action not required in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 99;

    /**
     * Variable to represent tune scroll left action not required in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 100;

    /**
     * Variable to represent parameters of updateSelectedListItem in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_UPDATE_SELECTED_LIST_ITEM_POS
            = RADIO_HMI_HEADER_ID_START + 101;

    /**
     * Variable to represent on page selected entry in RadioBrowseSinglePaneFragment.
     */
    public static final int RADIO_BROWSE_FRAGMENT_ON_PAGE_SELECTED
            = RADIO_HMI_HEADER_ID_START + 102;

    /**
     * Variable to represent on page unselected entry in RadioBrowseSinglePaneFragment.
     */
    public static final int RADIO_BROWSE_FRAGMENT_ON_PAGE_UNSELECTED
            = RADIO_HMI_HEADER_ID_START + 103;

    /**
     * Variable to represent parameters of handleOneDigitFmChannel in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_ONE_DIGIT_FM_CHANNEL
            = RADIO_HMI_HEADER_ID_START + 104;

    /**
     * Variable to represent parameters of handleTwoDigitFmChannel in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL
            = RADIO_HMI_HEADER_ID_START + 105;

    /**
     * Variable to represent parameters of handleThreeDigitFmChannel in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL
            = RADIO_HMI_HEADER_ID_START + 106;

    /**
     * Variable to represent length of amStation in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_VALIDATE_KEYBOARD_STATION_LEN
            = RADIO_HMI_HEADER_ID_START + 107;

    /**
     * Variable to represent list item for updation in RadioBrowseScanListAdapter.
     */
    public static final int RADIO_BROWSE_SCAN_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM
            = RADIO_HMI_HEADER_ID_START + 108;

    /**
     * Variable to represent list item for updation in RadioPresetManagerListAdapter.
     */
    public static final int RADIO_PRESET_MANAGER_LISTS_ADAPTER_UPDATE_SELECTED_ITEM
            = RADIO_HMI_HEADER_ID_START + 109;

    /**
     * Variable to represent preset next/previous touch listeners in MixedPresetFragment
     */
    public static final int MIXED_PRESET_FRAGMENT_PREVIOUS_NEXT_BUTTON_CLICKED
            = RADIO_HMI_HEADER_ID_START + 110;

    /**
     * Variable to represent status of lowest index Preset in MixedPresetFragment
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_HIGHLIGHT_OPERATION
            = RADIO_HMI_HEADER_ID_START + 111;

    /**
     * Variable to replace the radio scan fragment RadioBrowseSinglePaneFragment
     */
    public static final int RADIO_BROWSE_FRAGMENT_RADIO_SCAN
            = RADIO_HMI_HEADER_ID_START + 112;

    /**
     * Variable to indicate highlight item position in RadioBrowseScanFragment
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_HIGHLIGHTED_POS
            = RADIO_HMI_HEADER_ID_START + 113;

    /**
     * Variable to indicate selected list item position for tuning in RadioBrowseScanFragment
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_TUNE_STATION
            = RADIO_HMI_HEADER_ID_START + 114;

    /**
     * Variable to indicate highlight preset list item in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HIGHLIGHTED_STATION
            = RADIO_HMI_HEADER_ID_START + 115;

    /**
     * Variable to indicate left arrow button press in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_ON_LEFT_ARROW_PRESS_PARAMS
            = RADIO_HMI_HEADER_ID_START + 116;

    /**
     * Variable to indicate right arrow button press in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_ON_RIGHT_ARROW_PRESS_PARAMS
            = RADIO_HMI_HEADER_ID_START + 117;

    /**
     * Variable to indicate text for validating AM frequency in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_AM_FREQUENCY_VALIDATOR
            = RADIO_HMI_HEADER_ID_START + 118;

    /**
     * Variable to indicate text for validating FM frequency in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_FM_FREQUENCY_VALIDATOR
            = RADIO_HMI_HEADER_ID_START + 119;

    /**
     * Variable to indicate station input for handle one digital AM channel in  RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_ONE_DIGITAL_AM_CHANNEL
            = RADIO_HMI_HEADER_ID_START + 120;

    /**
     * Variable to indicate station input for handle two digital AM channel in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL
            = RADIO_HMI_HEADER_ID_START + 121;

    /**
     * Variable to indicate station input for handle three digital AM channel in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL
            = RADIO_HMI_HEADER_ID_START + 122;

    /**
     * Variable to indicate station input for tuner button validation in RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_TUNER_BUTTONS_VALIDATION
            = RADIO_HMI_HEADER_ID_START + 123;

    /**
     * Variable to indicate status of seek in RadioMetadataFragment
     */
    public static final int RADIO_META_DATA_FRAGMENT_SEEK_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 124;

    /**
     * Variable to indicate status of seek in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_SEEK_COMPLETE_RESULT
            = RADIO_HMI_HEADER_ID_START + 125;

    /**
     * Variable to indicate Highlight item position in RadioPresetManagerFragment
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_ON_TOUCH
            = RADIO_HMI_HEADER_ID_START + 126;

    /**
     * Variable to indicate Rotated step size of tune knob in RadioPresetManagerFragment
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP
            = RADIO_HMI_HEADER_ID_START + 127;

    /**
     * Variable to indicate Rotated step size of tune knob in RadioPresetManagerFragment
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN =
            RADIO_HMI_HEADER_ID_START + 128;


    /**
     * Variable to indicate rotated step size of tune knob for position up in  RadioPopupPresetPlayingFragment
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP
            = RADIO_HMI_HEADER_ID_START + 129;
    /**
     * Variable to indicate rotated step size of tune knob for position down in RadioPopupPresetPlayingFragment
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN
            = RADIO_HMI_HEADER_ID_START + 130;

    /**
     * Variable to indicate seek status success or cancelled in RadioEventListener
     */
    public static final int RADIO_EVENT_LISTENER_ON_SEEK_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 131;

    /**
     * Variable to indicate tune scan status success or cancelled in RadioEventListener
     */
    public static final int RADIO_EVENT_LISTENER_ON_TUNE_SCAN_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 132;

    /**
     * Variable to represent tune knob browse enter action in RadioBrowseSelectorFragment
     */
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_BROWSE_ENTER_ACTION
            = RADIO_HMI_HEADER_ID_START + 133;

    /**
     * Variable to represent tune scroll right action in RadioBrowseSelectorFragment.
     */
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION
            = RADIO_HMI_HEADER_ID_START + 134;

    /**
     * Variable to represent tune scroll left action in RadioBrowseSelectorFragment.
     */
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_LEFT_ACTION
            = RADIO_HMI_HEADER_ID_START + 135;

    /**
     * Variable to represent tune browse enter action not required in RadioBrowseSelectorFragment.
     */
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 136;

    /**
     * Variable to represent tune scroll right action not required in RadioBrowseSelectorFragment.
     */
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 137;

    /**
     * Variable to represent tune scroll left action not required in RadioBrowseSelectorFragment.
     */
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 138;

    /**
     * Variable to represent step size of tune knob in RadioBrowseSelectorFragment.
     */
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_UPDATE_SELECTED_ITEM
            = RADIO_HMI_HEADER_ID_START + 139;

    /**
     * Variable to represent highlight item position in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_HIGHLIGHT_POSITION
            = RADIO_HMI_HEADER_ID_START + 140;

    /**
     * Variable to represent tune knob browse enter action in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_TUNE_BROWSE_ENTER_ACTION
            = RADIO_HMI_HEADER_ID_START + 141;

    /**
     * Variable to represent tune scroll right action in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 142;

    /**
     * Variable to represent tune scroll left action in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_LEFT_ACTION
            = RADIO_HMI_HEADER_ID_START + 143;

    /**
     * Variable to represent tune knob browse action not required in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 144;

    /**
     * Variable to represent tune scroll right action is not required in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION
            = RADIO_HMI_HEADER_ID_START + 145;

    /**
     * Variable to represent tune scroll left action not required in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ
            = RADIO_HMI_HEADER_ID_START + 146;

    /**
     * Variable to represent the station info of radio when wave band is changed
     */
    public static final int RADIO_EVENT_LISTENER_WAVE_BAND_CHANGED
            = RADIO_HMI_HEADER_ID_START + 147;

    /**
     * Variable to represent the station info of radio when current station is changed
     */
    public static final int RADIO_EVENT_LISTENER_CURRENT_STATION_CHANGED
            = RADIO_HMI_HEADER_ID_START + 148;

    /**
     * Variable to represent the station meta data from radio service
     */
    public static final int RADIO_EVENT_LISTENER_META_DATA_CHANGED
            = RADIO_HMI_HEADER_ID_START + 149;

    /**
     * Variable to represent the station info of radio when tuning is completed
     */
    public static final int RADIO_EVENT_LISTENER_ON_TUNE_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 150;

    /**
     * Variable to represent the station info of radio when tune scan is continued
     */
    public static final int RADIO_EVENT_LISTENER_TUNE_SCAN_CONTINUE
            = RADIO_HMI_HEADER_ID_START + 151;

    /**
     * Variable to represent the station list size
     */
    public static final int RADIO_EVENT_LISTENER_STATION_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 152;

    /**
     * Variable to represent the station list scan progress
     */
    public static final int RADIO_EVENT_LISTENER_STATION_LIST_SCAN_PROGRESS
            = RADIO_HMI_HEADER_ID_START + 153;

    /**
     * Variable to represent the station list scan status when completed
     */
    public static final int RADIO_EVENT_LISTENER_STATION_LIST_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 154;

    /**
     * Variable to represent preset information when preset is changed
     */
    public static final int RADIO_EVENT_LISTENER_PRESET_CHANGED
            = RADIO_HMI_HEADER_ID_START + 155;

    /**
     * Variable to represent station list when request is made
     */
    public static final int RADIO_EVENT_LISTENER_REQUEST_STATION_LIST
            = RADIO_HMI_HEADER_ID_START + 156;

    /**
     * Variable to represent station list size when request is made
     */
    public static final int RADIO_EVENT_LISTENER_REQUEST_STATION_SCAN_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 157;

    /**
     * Variable to represent the status when radio is active or not
     */
    public static final int RADIO_EVENT_LISTENER_RADIO_ACTIVE_CHANGED
            = RADIO_HMI_HEADER_ID_START + 158;

    /**
     * Variable to represent the status whether audio state is changed or not
     */
    public static final int RADIO_EVENT_LISTENER_AUDIO_STATE_CHANGED
            = RADIO_HMI_HEADER_ID_START + 159;

    /**
     * PlaybackControlFragment current seek progress status
     */
    public static final int PLAYBACK_CONTROL_FRAGMENT_CURRENT_SEEK_PROGRESS_STATUS
            = RADIO_HMI_HEADER_ID_START + 160;

    /**
     * Variable to represent current station frequency of highlightStation in RadioPresetManagerFragment.
     */
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_HIGHLIGHT_CURRENT_STATION_FREQ
            = RADIO_HMI_HEADER_ID_START + 161;


    /**
     * Variable to represent the popup service exception.
     */
    public static final int ANNOUNCEMENT_HANDLER_REMOTE_VIEW_SECURITY_EXCEPTION = RADIO_HMI_HEADER_ID_START + 162;

    /**
     * Variable to represent the popup receipt number.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_RECEIPT_NUMBER = RADIO_HMI_HEADER_ID_START + 163;

    /**
     * Variable to represent the popup illegal argument exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_ILLEGAL_ARGUMENT_EXCEPTION = RADIO_HMI_HEADER_ID_START + 164;

    /**
     * Variable to represent the popup remote exception.
     */
    public static final int POPUP_SERVICE_REMOTE_EXCEPTION = RADIO_HMI_HEADER_ID_START + 165;

    /**
     * Variable to represent the popup cancel status.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS = RADIO_HMI_HEADER_ID_START + 166;

    /**
     * Variable to represent the popup cancel status exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS_EXCEPTION = RADIO_HMI_HEADER_ID_START + 167;

    /**
     * Variable to represent the popup update status.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS = RADIO_HMI_HEADER_ID_START + 168;

    /**
     * Variable to represent the popup cancel status exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS_EXCEPTION = RADIO_HMI_HEADER_ID_START + 169;


    /**
     * Variable to represent the receipt number.
     */
    public static final int ANNOUNCEMENT_HANDLER_CANCEL_RECEIPT = RADIO_HMI_HEADER_ID_START + 170;

    /**
     * Variable to represent the cancel return.
     */
    public static final int ANNOUNCEMENT_HANDLER_CANCEL_RETURN_VALUE = RADIO_HMI_HEADER_ID_START + 171;


    /**
     * Variable to represent an announcement receipt.
     */
    public static final int ANNOUNCEMENT_HANDLER_ON_RECEIVE_RECEIPT = RADIO_HMI_HEADER_ID_START + 172;

    /**
     * Variable to represent an invalid announcement.
     */
    public static final int ANNOUNCEMENT_HANDLER_ON_RECEIVE_INVALID = RADIO_HMI_HEADER_ID_START + 173;

    /**
     * Variable to represent a get list view.
     */
    public static final int ANNOUNCEMENT_HANDLER_LISTVIEW_GETVIEW = RADIO_HMI_HEADER_ID_START + 174;

    /**
     * Variable to represent a seek bar changes.
     */
    public static final int ANNOUNCEMENT_HANDLER_SEEKBAR_CHANGES = RADIO_HMI_HEADER_ID_START + 175;

    /**
     * Variable to represent a state param changes.
     */
    public static final int ANNOUNCEMENT_HANDLER_STATE_CHANGE_PARAM = RADIO_HMI_HEADER_ID_START + 176;

    /**
     * Variable to represent a state param changes.
     */
    public static final int ANNOUNCEMENT_HANDLER_SHOW_POPUP_RECEIPT_NO = RADIO_HMI_HEADER_ID_START + 177;

    /**
     * Variable to represent a receipt of popup transfer.
     */
    public static final int ANNOUNCEMENT_HANDLER_POPUP_RECEIPT = RADIO_HMI_HEADER_ID_START + 178;

    /**
     * Variable to represent a receipt no of popup transfer.
     */
    public static final int ANNOUNCEMENT_HANDLER_POPUP_RECEIPT_NO = RADIO_HMI_HEADER_ID_START + 179;

    /**
     * Variable to represent on announcement on radio event listener.
     */
    public static final int RADIO_EVENT_LISTENER_ON_ANNOUNCEMENT = RADIO_HMI_HEADER_ID_START + 180;

    /**
     * Variable to represent  announcement info type on AnnouncementStatusBarManager.
     */
    public static final int ANNOUNCEMENT_STATUSBAR_MNGR_ANNOUNCEMENT_INFO_TYPE = RADIO_HMI_HEADER_ID_START + 181;

    /**
     * Variable to represent  announcement info frequency on AnnouncementStatusBarManager.
     */
    public static final int ANNOUNCEMENT_STATUSBAR_MNGR_ANNOUNCEMENT_INFO_FREQ = RADIO_HMI_HEADER_ID_START + 182;

    /**
     * Variable to represent  announcement default type on AnnouncementStatusBarManager.
     */
    public static final int ANNOUNCEMENT_STATUSBAR_MNGR_ANNOUNCEMENT_INFO_DEFAULT = RADIO_HMI_HEADER_ID_START + 183;

    /**
     * Variable to represent click event in onReceive AnnouncementStatusBarManager.
     */
    public static final int ANNOUNCEMENT_STATUSBAR_MNGR_STATUSBAR_CLICK = RADIO_HMI_HEADER_ID_START + 184;

    /**
     * Variable to represent popup close on AnnnouncementHandler..
     */
    public static final int ANNOUNCEMENT_HANDLER_POPUP_CLOSE_RECEIPT = RADIO_HMI_HEADER_ID_START + 185;

    /**
     * Variable to represent on multiAnnouncement  on radio event listener.
     */
    public static final int RADIO_EVENT_LISTENER_ON_MULTI_ANNOUNCEMENT = RADIO_HMI_HEADER_ID_START + 186;

    /**
     * Variable to represent on announcementComplete on radio event listener.
     */
    public static final int RADIO_EVENT_LISTENER_ON_ANNOUNCEMENT_COMPLETE = RADIO_HMI_HEADER_ID_START + 187;

    /**
     * Variable to represent announcement info type on radio event listener.
     */
    public static final int ANNOUNCEMENT_HANDLER_ANNOUNCEMENT_INFO_TYPE = RADIO_HMI_HEADER_ID_START + 188;

    /**
     * Variable to represent announcement default type AnnouncementHandler.
     */
    public static final int ANNOUNCEMENT_HANDLER_ANNOUNCEMENT_INFO_DEFAULT = RADIO_HMI_HEADER_ID_START + 189;

    /**
     * Variable to represent  announcement create popup on AnnouncementHandler.
     */
    public static final int ANNOUNCEMENT_HANDLER_CREATE_POPUP = RADIO_HMI_HEADER_ID_START + 190;

    /**
     * Variable to represent  announcement info frequency on AnnouncementHandler.
     */
    public static final int ANNOUNCEMENT_HANDLER_ANNOUNCEMENT_INFO_FREQ = RADIO_HMI_HEADER_ID_START + 191;

    /**
     * Variable to represent  announcement close popup  on AnnouncementHandler.
     */
    public static final int ANNOUNCEMENT_HANDLER_CLOSE_POPUP = RADIO_HMI_HEADER_ID_START + 192;

    /**
     * Variable to represent  announcement cancel popup on AnnouncementHandler.
     */
    public static final int ANNOUNCEMENT_HANDLER_CANCEL_POPUP = RADIO_HMI_HEADER_ID_START + 193;

    /**
     * Variable to represent  fast seek progress in PlayBackControlFragment.
     */
    public static final int PLAYBACK_CONTROL_FRAGMENT_CURRENT_FAST_SEEK_PROGRESS_STATUS =
            RADIO_HMI_HEADER_ID_START + 194;

    /**
     * Variable to represent  cancel remote exception in RadioHmiService.
     */
    public static final int RADIO_HMI_SRV_CANCEL_REMOTE_EXCEPTION = RADIO_HMI_HEADER_ID_START + 195;

    /**
     * Variable to represent  cancel announcement remote exception in RadioHmiService.
     */
    public static final int RADIO_HMI_SRV_CANCEL_ANNOUNCEMENT_REMOTE_EXCEPTION = RADIO_HMI_HEADER_ID_START + 196;

    /**
     * Variable to represent  disable announcement remote exception in RadioHmiService.
     */
    public static final int RADIO_HMI_SRV_DISABLE_ANNOUNCEMENT_REMOTE_EXCEPTION = RADIO_HMI_HEADER_ID_START + 197;


    /**
     * Variable to represent the exception of getMarketArea in RadioHmiServiceInterface.
     */
    public static final int RADIO_HMI_SRV_INTERFACE_MARKET_AREA_EXCEP = RADIO_HMI_HEADER_ID_START + 198;

    /**
     * Variable to represent the market type in RadioHmi.
     */
    public static final int RADIO_HMI_SRV_INTERFACE_MARKET_TYPE = RADIO_HMI_HEADER_ID_START + 199;


    /**
     * Variable to represent theme change start in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PRESET_PLAYING_FRAGMENT_ONROOT_VIEW_UPDATE
            = RADIO_HMI_HEADER_ID_START + 200;

    /**
     * Variable to represent theme change start in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_ONROOT_VIEW_UPDATE
            = RADIO_HMI_HEADER_ID_START + 201;

    /**
     * Variable to represent theme change start inMixed preset fragment.
     */
    public static final int MIXED_PRESET_ONROOT_VIEW_UPDATE
            = RADIO_HMI_HEADER_ID_START + 202;


    /**
     * Variable to represent the start of validate keyboard function for fm.
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_VALIDATE_KEYBOARD
            = RADIO_HMI_HEADER_ID_START + 203;

    /**
     * Variable to represent the keyobard initialization based on region BRAZIL.
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL_BRAZIL
            = RADIO_HMI_HEADER_ID_START + 204;

    /**
     * Variable to represent the region configured return value from service.
     */
    public static final int RADIO_PLAYBACK_CONTROL_MODEL_GET_REGION
            = RADIO_HMI_HEADER_ID_START + 205;

    /**
     * Variable to represent the presets button press event index value.
     */
    public static final int RADIO_POPUP_PLAYING_FRAGMENT_ON_PRESETBUTTON_PRESSED
            = RADIO_HMI_HEADER_ID_START + 206;

    /**
     * Variable to represent the all presets button press event index value.
     */
    public static final int MIXED_PRESET_FRAGMENT_ALL_PRESET_BUTTON_CLICK
            = RADIO_HMI_HEADER_ID_START + 207;

    /**
     * Variable to represent the check presets saved return value true.
     */
    public static final int MIXED_PRESET_FRAGMENT_FUNCTION_CHECK_PRESET_DISABLE_BUTTON_TRUE
            = RADIO_HMI_HEADER_ID_START + 208;

    /**
     * Variable to represent the check presets saved return value false.
     */
    public static final int MIXED_PRESET_FRAGMENT_FUNCTION_CHECK_PRESET_DISABLE_BUTTON_FALSE
            = RADIO_HMI_HEADER_ID_START + 209;


    /**
     * Variable to represent the event onWaveBandChanged triggered in play back control fragment.
     */
    public static final int RADIO_PLAY_BACK_CONTROL_ONWAVEBANDCHNAGED
            = RADIO_HMI_HEADER_ID_START + 210;

    /**
     * Variable to represent the preset button status.
     */
    public static final int MIXED_PRESET_FRAGMENT_ON_PAGE_SELECT_PRESET_BUTTON_STATUS
            = RADIO_HMI_HEADER_ID_START + 211;

    /**
     * Variable to represent the preset scroll item position.
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_SCROLL_ITEM_POSITION
            = RADIO_HMI_HEADER_ID_START + 212;

    /**
     * Variable to represent first visible item position.
     */
    public static final int MIXED_PRESET_FRAGMENT_FIND_FIRST_VISIBLE_ITEM_POSITION
            = RADIO_HMI_HEADER_ID_START + 213;


    /**
     * Variable to represent currently highlighted station.
     */
    public static final int RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_STATION_FREQ
            = RADIO_HMI_HEADER_ID_START + 214;

    /**
     * Variable to represent store the preset item in preset list during the fast seek time.
     */
    public static final int RADIO_PRESET_LONG_PRESS_EVENT_STORE_PRESET
            = RADIO_HMI_HEADER_ID_START + 215;

    /**
     * Variable to represent store the page swipe listener event while drag seek button.
     */
    public static final int RADIO_DRAG_SEEK_BUTTON_PAGE_SWIPE_EVENT
            = RADIO_HMI_HEADER_ID_START + 216;


    /**
     * Variable to represent null object reference.
     */
    public static final int RADIO_HMI_MIXEDPRESET_OBJECT_REFEREANCE_NOT_NULL
            = RADIO_HMI_HEADER_ID_START + 217;


    /**
     * Variable to represent playing fragment preset tuned index.
     */
    public static final int RADIO_HMI_PLAYING_FRAG_PRESET_TUNED_INDEX
            = RADIO_HMI_HEADER_ID_START + 218;
    /**
     * Variable to indicate status of Radio playback control after tune scan completion
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_TUNE_SCAN_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 219;

    /**
     * Variable to indicate status of Radio playback control fragment when scrolled left
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_LEFT
            = RADIO_HMI_HEADER_ID_START + 220;

    /**
     * Variable to indicate status of Radio playback control fragment when scrolled right
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_RIGHT
            = RADIO_HMI_HEADER_ID_START + 221;

    /**
     * Variable to indicate invalid highlation index.
     */
    public static final int MIXED_PRESET_FRAGMENT_CURRENT_HIGHLATION_INVALID
            = RADIO_HMI_HEADER_ID_START + 222;

    /**
     * Variable to indicate current preset station index
     */
    public static final int MIXED_PRESET_FRAGMENT_CURRENT_STATION_INDEX
            = RADIO_HMI_HEADER_ID_START + 223;

    /**
     * Variable to indicate current preset station index
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_HIGHLIGHT_OPERATION_DAB
            = RADIO_HMI_HEADER_ID_START + 224;

    /**
     * Variable to represent the status whether audio state is changed or not
     */
    public static final int RADIO_EVENT_LISTENER_PHONE_CALL_STATE_CHANGED
            = RADIO_HMI_HEADER_ID_START + 225;

    /**
     * Variable to represent the status of TP
     */
    public static final int RADIO_EVENT_LISTENER_TP_STATUS
            = RADIO_HMI_HEADER_ID_START + 226;

    /**
     * Variable to represent the status of TA
     */
    public static final int RADIO_EVENT_LISTENER_TA_STATUS
            = RADIO_HMI_HEADER_ID_START + 227;

    /**
     * Variable to update the status of TA
     */
    public static final int RADIO_EVENT_LISTENER_UPDATE_TA_STATUS
            = RADIO_HMI_HEADER_ID_START + 228;


    /**
     * Variable for RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_SELECTED_INDEX
            = RADIO_HMI_HEADER_ID_START + 229;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_INTERFACE
            = RADIO_HMI_HEADER_ID_START + 230;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_TEXT_CHANGE_COUNT
            = RADIO_HMI_HEADER_ID_START + 231;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_AUDIO_STATE
            = RADIO_HMI_HEADER_ID_START + 232;

    public static final int RADIO_POPUP_PRESET_PLYING_MODEL_HMI_EVENT
            = RADIO_HMI_HEADER_ID_START + 233;
    public static final int RADIO_BROWSE_SELECTOR_FRAGMENT_ON_ITEM_SELECTED
            = RADIO_HMI_HEADER_ID_START + 234;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_AFTR_TXT_CHNGD
            = RADIO_HMI_HEADER_ID_START + 235;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_TUNE_KNOB_RIGHT
            = RADIO_HMI_HEADER_ID_START + 236;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_TUNE_KNOB_LEFT
            = RADIO_HMI_HEADER_ID_START + 237;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL_BRAZIL_STATION
            = RADIO_HMI_HEADER_ID_START + 238;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_REGION
            = RADIO_HMI_HEADER_ID_START + 239;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL_NAFTA
            = RADIO_HMI_HEADER_ID_START + 240;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_NAFTA
            = RADIO_HMI_HEADER_ID_START + 241;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_LATAM
            = RADIO_HMI_HEADER_ID_START + 242;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_EMEA
            = RADIO_HMI_HEADER_ID_START + 243;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_JPN
            = RADIO_HMI_HEADER_ID_START + 244;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_FOUR_DIGIT_FM_CHANNEL
            = RADIO_HMI_HEADER_ID_START + 245;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL_EMEA
            = RADIO_HMI_HEADER_ID_START + 246;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL_AUS
            = RADIO_HMI_HEADER_ID_START + 247;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL_JPN
            = RADIO_HMI_HEADER_ID_START + 248;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_EMEA
            = RADIO_HMI_HEADER_ID_START + 249;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_ROW
            = RADIO_HMI_HEADER_ID_START + 250;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_JPN
            = RADIO_HMI_HEADER_ID_START + 251;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_AUS
            = RADIO_HMI_HEADER_ID_START + 252;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_VALID_FREQ
            = RADIO_HMI_HEADER_ID_START + 253;
    public static final int RADIO_HMI_PLAYING_FRAG_PRESET_TUNED_BAND
            = RADIO_HMI_HEADER_ID_START + 254;

    /**
     * Variable to indicate switch to next bank scroll button index
     */
    public static final int RADIO_REFRESH_LIST_SWITCH_NEXT
            = RADIO_HMI_HEADER_ID_START + 255;

    /**
     * Variable to indicate refresh the station list of FM2
     */
    public static final int RADIO_REFRESH_LIST_LOAD_STATION_LIST_FM2
            = RADIO_HMI_HEADER_ID_START + 256;

    /**
     * Variable to indicate refresh station list size of FM2
     */
    public static final int RADIO_REFRESH_LIST_NOTIFY_REQ_STATION_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 257;

    /**
     * Variable to indicate params to highlight preset
     */
    public static final int MIXED_PRESET_FRAGMENT_HIGHLIGHT_PARAMS
            = RADIO_HMI_HEADER_ID_START + 258;

    /**
     * Variable to indicate params to highlight preset
     */
    public static final int PRESET_MNGR_FRAGMENT_CURRENT_STATION_FREQ
            = RADIO_HMI_HEADER_ID_START + 259;

    /**
     * Variable to indicate params to highlight preset
     */
    public static final int PRESET_MNGR_FRAGMENT_HIGHLIGHT_PARAMS
            = RADIO_HMI_HEADER_ID_START + 260;

    /**
     * Variable to indicate params to highlight preset
     */
    public static final int PRESET_MNGR_FRAGMENT_CURRENT_HIGHLATION_INVALID
            = RADIO_HMI_HEADER_ID_START + 261;

    /**
     * Variable to indicate tune complete.
     */
    public static final int POPUP_PRESET_FRAGMENT_TUNE_COMPLETE_RESULT
            = RADIO_HMI_HEADER_ID_START + 262;

    /**
     * Variable to indicate highlight item.
     */
    public static final int RADIO_POPUP_PRESET_ITEM_HIGHLIGHT
            = RADIO_HMI_HEADER_ID_START + 263;

    /**
     * Variable to represent onNotifyRequestStationList method entry in RadioBrowseScanFragment.
     */
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_REQ_STATION_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 264;

    /**
     * Variable to represent on announcement in status bar
     */
    public static final int RADIO_ON_ANNOUNCEMENT_STATUS_BAR
            = RADIO_HMI_HEADER_ID_START + 265;

    /**
     * Variable to represent the status whether audio state is changed or not
     */
    public static final int RADIO_EVENT_LISTENER_RADIO_PERSONAL_ACCOUNT_READY
            = RADIO_HMI_HEADER_ID_START + 266;

    /**
     * Variable to represent the radio popup preset pager fragment is service link
     */
    public static final int RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_STATION_IS_SERVICE_LINK
            = RADIO_HMI_HEADER_ID_START + 267;

    /**
     * Variable to represent the radio popup preset pager fragment station index.
     */
    public static final int RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_STATION_INDEX
            = RADIO_HMI_HEADER_ID_START + 268;

    /**
     * Variable to represent the radio popup preset pager fragment highlight invalid
     */
    public static final int RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_HIGHLIGHT_INVALID
            = RADIO_HMI_HEADER_ID_START + 269;

    /**
     * Variable to represent seek status in onclick of RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_ON_CLICK_SEEK_STATUS
            = RADIO_HMI_HEADER_ID_START + 270;

    /**
     * Variable to represent seek status in onclick of RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_ON_CLICK_FASTSEEK_STATUS
            = RADIO_HMI_HEADER_ID_START + 271;

    /**
     * Variable to represent onLongClick in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_ON_LONG_CLICK
            = RADIO_HMI_HEADER_ID_START + 272;

    /**
     * Variable to represent onRadioFastSeekPressed in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_ON_RADIO_FASTSEEK_PRESSED
            = RADIO_HMI_HEADER_ID_START + 273;

    /**
     * Variable to check long press is happened in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_ON_ACTION_CANCEL_LONG_CLICK_STATUS
            = RADIO_HMI_HEADER_ID_START + 274;

    /**
     * Variable to represent start timer method in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_START_TIMER
            = RADIO_HMI_HEADER_ID_START + 275;

    /**
     * Variable for RadioDirectTuneFragment
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_NON_EMEA
            = RADIO_HMI_HEADER_ID_START + 276;

    /**
     * Variable to represent kill timer method in RadioPlaybackControlFragment.
     */
    public static final int RADIO_PLAYBACK_CONTROL_KILL_TIMER
            = RADIO_HMI_HEADER_ID_START + 277;

    /**
     * Variable to indicate startTimer method in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_START_TIMER
            = RADIO_HMI_HEADER_ID_START + 278;

    /**
     * Variable to indicate kill timer method in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_KILL_TIMER
            = RADIO_HMI_HEADER_ID_START + 279;

    /**
     * Variable to indicate fast seek is started in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_RADIO_FASTSEEK_PRESSED
            = RADIO_HMI_HEADER_ID_START + 280;

    /**
     * Variable to indicate long clicked pressed before onclick in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_CLICK_IS_LONG_CLICK_PRESSED
            = RADIO_HMI_HEADER_ID_START + 281;

    /**
     * Variable to indicate prev button long clicked status in onNextActionCanceled in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_NXT_ACT_CANCELED_IS_PREV_LONG_CLICKED
            = RADIO_HMI_HEADER_ID_START + 282;

    /**
     * Variable to indicate nxt button long clicked status in onPrevActionCanceled in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_PREV_ACT_CANCELED_IS_NXT_LONG_CLICKED
            = RADIO_HMI_HEADER_ID_START + 283;

    /**
     * Variable to indicate onActionCancel in RadioWidgetNowPlayFragment
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_ACTION_CANCEL
            = RADIO_HMI_HEADER_ID_START + 284;

    /**
     * Variable to store the Radio station list size
     */
    public static final int RADIO_BROWSE_SCAN_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 285;

    /**
     * Variable to store the preset button press status in mixed preset
     */
    public static final int MIXED_PRESET_FRAGMENT_SEEK_COMPLETE_PRESET_BTN_PRESS_STATUS
            = RADIO_HMI_HEADER_ID_START + 286;

    /**
     * Variable to store the item long press status in mixed preset
     */
    public static final int MIXED_PRESET_FRAGMENT_SEEK_COMPLETE_ITEM_LONG_PRESSED
            = RADIO_HMI_HEADER_ID_START + 287;

    /**
     * Variable to store the Radio preset bank number
     */
    public static final int MIXED_PRESET_FRAGMENT_BANK_NUMBER
            = RADIO_HMI_HEADER_ID_START + 288;

    /**
     * Variable to store the Radio next preset bank on next click
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_NEXT_BANK_NUMBER
            = RADIO_HMI_HEADER_ID_START + 289;

    /**
     * Variable to store the Radio mixed preset visible item count
     */
    public static final int RADIO_PRESET_VISIBLE_ITEM_COUNT
            = RADIO_HMI_HEADER_ID_START + 290;

    /**
     * Variable to store the Radio preset bank number on fragment on create
     */
    public static final int MIXED_PRESET_FRAGMENT_PRESET_NEXT_BANK_NUMBER_ON_CREATE
            = RADIO_HMI_HEADER_ID_START + 291;

    /**
     * Variable to store the Radio mixed preset visible item count on next button click
     */
    public static final int MIXED_PRESET_VISIBLE_ITEM_COUNT_ON_TOUCH
            = RADIO_HMI_HEADER_ID_START + 292;

    /**
     * Variable to store the Dab Ensamble list size
     */
    public static final int DAB_ENSAMBLE_SUBLIST_SIZE
            = DAB_HMI_HEADER_ID_START + 1;


    /**
     * Variable to store the DAB Genre list size
     */
    public static final int DAB_GENRE_SUBLIST_SIZE
            = DAB_HMI_HEADER_ID_START + 2;

    /**
     * Variable to store the Radio widget highlighted preset index
     */
    public static final int RADIO_WIDGET_PRESET_HIGHLIGHT_INDEX
            = RADIO_HMI_HEADER_ID_START + 293;

    /**
     * Variable to store the Radio widget tuned preset index
     */
    public static final int RADIO_WIDGET_TUNED_PRESET_INDEX
            = RADIO_HMI_HEADER_ID_START + 294;

    /**
     * Variable to store the Radio widget personal account is ready
     */
    public static final int RADIO_WIDGET_PERSONAL_ACCOUNT_READY
            = RADIO_HMI_HEADER_ID_START + 295;

    /**
     * Variable to store the Radio widget highlight index out of range status
     */
    public static final int RADIO_WIDGET_HIGHLIGHT_INDEX_OUT_OF_RANGE
            = RADIO_HMI_HEADER_ID_START + 296;

    /**
     * Variable to store the Radio widget highlight index preset info
     */
    public static final int RADIO_WIDGET_HIGHLIGHT_PRESET_INFO
            = RADIO_HMI_HEADER_ID_START + 297;

    /**
     * Variable to store the Radio widget current playing station info
     */
    public static final int RADIO_WIDGET_CURRENT_STATION_INFO
            = RADIO_HMI_HEADER_ID_START + 298;

    /**
     * Variable to store the Radio widget prseet highlight position
     */
    public static final int RADIO_WIDGET_PRESET_HIGHLIGTH_POSITION
            = RADIO_HMI_HEADER_ID_START + 299;

    public static final int RADIO_DIRECT_TUNE_FRAGMENT_PRESET_BTN_PRESS
            = RADIO_HMI_HEADER_ID_START + 300;

    /**
     * Variable to store the Radio fast seek is true
     */
    public static final int RADIO_WIDGET_FASTSEEK_TRUE
             = RADIO_HMI_HEADER_ID_START + 301;

    /**
     * Variable to store the Three digit FM channel ROW
     */
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_ROW
            = RADIO_HMI_HEADER_ID_START + 302;

    /**
     * Variable to store the Radio widget preset press status
     */
    public static final int RADIO_WIDGET_PRESET_BUTTON_STATUS
            = RADIO_HMI_HEADER_ID_START + 303;

    /**
     * Variable to store the Radio widget onTuneComplete
     */
    public static final int RADIO_WIDGET_ON_TUNE_COMPLETE
            = RADIO_HMI_HEADER_ID_START + 304;

    /**
     * Variable to store the Radio Playback control fragment on scroll right link status
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_RIGHT_IS_SERVICE_LINK
            = RADIO_HMI_HEADER_ID_START + 305;
    /**
     * Variable to store the Radio Playback control fragment on scroll left link status
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_LEFT_IS_SERVICE_LINK
            = RADIO_HMI_HEADER_ID_START + 306;
    /**
     * Variable to store the Dab Playback control fragment on scroll left link stat
     */
    public static final int DAB_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_RIGHT_IS_SERVICE_LINK
            = RADIO_HMI_HEADER_ID_START + 307;
    /**
     * Variable to store the Dab Playback control fragment on scroll left link status
     */
    public static final int DAB_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_LEFT_IS_SERVICE_LINK
            = RADIO_HMI_HEADER_ID_START + 308;

    /**
     * Variable to store the Radio widget Market Area
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_MARKET_AREA
            = RADIO_HMI_HEADER_ID_START + 309;
    /**
     * Variable to store the Radio widget personal account status
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_RESUME_PERSONAL_ACC_STATUS
            = RADIO_HMI_HEADER_ID_START + 310;
    /**
     * Variable to store the Radio widget preset list size
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_RESUME_GET_PRESET_LIST
            = RADIO_HMI_HEADER_ID_START + 311;
    /**
     * Variable to store the Radio widget visible items count
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_GET_PRESET_LIST_VISIBLE_ITEMS_COUNT
            = RADIO_HMI_HEADER_ID_START + 312;
    /**
     * Variable to store the Radio widget preset size
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_GET_PRESET_LIST_SIZE
            = RADIO_HMI_HEADER_ID_START + 313;
    /**
     * Variable to store the Radiowidget setpreset method entry
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_SET_PRESET
            = RADIO_HMI_HEADER_ID_START + 314;
    /**
     * Variable to store the Radio widget empty preset
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_SET_PRESET_EMPTY_PRESET
            = RADIO_HMI_HEADER_ID_START + 315;
    /**
     * Variable to store the Radio widget getpreset form personal account ready
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_PERSONAL_ACCOUNT_READY_GET_PRESET
            = RADIO_HMI_HEADER_ID_START + 316;
    /**
     * Variable to store the Radio widget getpreset form onPresetChanged
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_PRESET_CHANGED_GET_PRESET
            = RADIO_HMI_HEADER_ID_START + 317;
    /**
     * Variable to store the Radio widget onPreset Item clicked
     */
    public static final int RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_PRESET_ITEM_CLICKED
            = RADIO_HMI_HEADER_ID_START + 318;


    /**
     * Variable to store the DAB info popup open status
     */
    public static final int DAB_INFO_POPUP_OPEN_STATUS
            = RADIO_HMI_HEADER_ID_START + 319;

    /**
     * Variable to store the DAB info popup open closed
     */
    public static final int DAB_INFO_POPUP_CLOSED
            = RADIO_HMI_HEADER_ID_START + 320;

    /**
     * Variable to store the DAB info popup open status
     */
    public static final int DAB_INFO_POPUP_OPEN_STATUS_ON_CLICK
            = RADIO_HMI_HEADER_ID_START + 321;

    /**
     * Variable to store the DAB top activity change
     */
    public static final int DAB_METADATA_TOP_ACT_CHANGE
            = RADIO_HMI_HEADER_ID_START + 322;

    /**
     * Variable to inform that info popup is closed while source popup opened
     */
    public static final int DAB_INFO_POPUP_CLOSED_FOR_SOURCE_POPUP
            = RADIO_HMI_HEADER_ID_START + 323;

    /**
     * Variable to store lowest and highest frequency of AM and FM
     */
    public static final int RADIO_WIDGET_FRAGMENT_FREQ_RANGE
            = RADIO_HMI_HEADER_ID_START + 324;

    /**
     * Variable to store lowest and highest frequency of AM and FM
     */
    public static final int RADIO_WIDGET_FRAGMENT_INVALID_BAND_OR_FREQ
            = RADIO_HMI_HEADER_ID_START + 325;

    /**
     * Variable to inform that invalid band or freq
     */
    public static final int RADIO_WIDGET_FRAGMENT_IS_VALID_FREQ_NULL
            = RADIO_HMI_HEADER_ID_START + 326;

    /**
     * Variable to check is valid frequency or not
     */
    public static final int RADIO_WIDGET_FRAGMENT_IS_VALID_FREQ
            = RADIO_HMI_HEADER_ID_START + 327;

    /**
     * Variable for link frequency
     */
    public static final int RADIO_WIDGET_LINK_FEQUENCY
            = RADIO_HMI_HEADER_ID_START + 328;

    /**
     * Variable for link data size
     */
    public static final int RADIO_WIDGET_DAB_LINK_STATUS
            = RADIO_HMI_HEADER_ID_START + 329;

    /**
     * Variable for Slide show settings type log
     */
    public static final int RADIO_IMAGE_INFO_LISTENER_SLIDE_SHOW_SETTINGS_TYPE
            = RADIO_HMI_HEADER_ID_START + 330;

    /**
     * Variable for Radio Hmi warning log
     */
    public static final int RADIO_HMI_WARN_LOG
            = RADIO_HMI_HEADER_ID_START + 331;

    /**
     * Log Id for Media class are defined below
     */
    public static final int MEDIA_HMI_MAIN_ACT_ADD_BASE_FRGMNT_MEDIA_FRGMNT_INSTANCE
            = MEDIA_HMI_HEADER_ID_START + 1;
    public static final int MEDIA_HMI_MAIN_ACT_ADD_BASE_FRGMNT_NOT_MEDIA_FRGMNT_INSTANCE
            = MEDIA_HMI_HEADER_ID_START + 2;
    public static final int MEDIA_HMI_MAIN_ACT_ENABLE_DISABLE_MULTIPAGER_TAB_MEDIA_FRGMNT_INSTANCE
            = MEDIA_HMI_HEADER_ID_START + 3;
    public static final int MEDIA_HMI_MAIN_ACT_ON_WINDOW_FOCUS_CHNGD_HAS_FOCUS
            = MEDIA_HMI_HEADER_ID_START + 4;
    public static final int MEDIA_HMI_MAIN_ACT_UPDATE_ALBUM_ART
            = MEDIA_HMI_HEADER_ID_START + 5;
    public static final int MEDIA_HMI_MAIN_ACT_UPDATE_ALBUM_ART_WITH_DELAY
            = MEDIA_HMI_HEADER_ID_START + 6;
    public static final int MEDIA_HMI_MAIN_ON_THEME_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 7;
    public static final int MEDIA_HMI_MAIN_UNREGISTER_OVERLAY_CHANGES
            = MEDIA_HMI_HEADER_ID_START + 8;
    public static final int MEDIA_HMI_MAIN_REGISTER_OVERLAY_CHANGES
            = MEDIA_HMI_HEADER_ID_START + 9;
    public static final int MEDIA_HMI_MAIN_START_ROOT_UPDATE
            = MEDIA_HMI_HEADER_ID_START + 10;
    public static final int MEDIA_HMI_MAIN_SET_START_ROOT_UPDATE
            = MEDIA_HMI_HEADER_ID_START + 11;
    public static final int MEDIA_HMI_SHORTCUT_ACT_ON_CREATE
            = MEDIA_HMI_HEADER_ID_START + 12;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_UPDATE_PLYING_TAB
            = MEDIA_HMI_HEADER_ID_START + 13;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_UPDATE_PLYING_TAB_MEDIA_INIT
            = MEDIA_HMI_HEADER_ID_START + 14;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_ON_MEDIA_INIT_MEDIA_NOT_INIT
            = MEDIA_HMI_HEADER_ID_START + 15;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_ON_MEDIA_INIT_FRGMNT_NOT_ATTACHD
            = MEDIA_HMI_HEADER_ID_START + 16;
    public static final int MEDIA_WIDGET_FRAGMENT_UPDATE_PROJ_DEV_USB1_USB2_WIRELESS
            = MEDIA_HMI_HEADER_ID_START + 17;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 18;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_IS_NOT_ATTACHED_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 19;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 20;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_IS_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 21;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_UPDATE_PL_FRGMNT_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 22;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRGMNT_LOAD_PLYING_TAB_SRC_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 23;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 24;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_ON_CLICK_VIEW_ID
            = MEDIA_HMI_HEADER_ID_START + 25;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_ON_CLICK_INVALD_ITM
            = MEDIA_HMI_HEADER_ID_START + 26;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_UPDATE_SETTINGS_STATUS
            = MEDIA_HMI_HEADER_ID_START + 27;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_IS_NOT_ADDED_TO_ACTIVITY_UPDATE_SETTINGS_STATUS
            = MEDIA_HMI_HEADER_ID_START + 28;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_UPDATE_VIEW_SUR_SOUND_STATUS
            = MEDIA_HMI_HEADER_ID_START + 29;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_SET_SUR_SOUND_STATUS
            = MEDIA_HMI_HEADER_ID_START + 30;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_SET_SUR_SOUND_STATUS_DEFAULT_LVL_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 31;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_ON_CREAT_VIEW_PARENT_NOT_ISETTINGS_VIEW
            = MEDIA_HMI_HEADER_ID_START + 32;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_ON_CLICK_VIEW_ID
            = MEDIA_HMI_HEADER_ID_START + 33;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_CLICK_EVENT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 34;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_IS_NOT_ADDED_TO_ACTIVITY_UPDATE_SPEED_ADJ_VOL_SETTINGS
            = MEDIA_HMI_HEADER_ID_START + 35;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_UPDATE_VIEW_SET_TXT_EXECEPN
            = MEDIA_HMI_HEADER_ID_START + 36;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_UPDATE_VIEW_CRNT_SPEED_ADJ_VOL_LVL
            = MEDIA_HMI_HEADER_ID_START + 37;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_SET_SELECTD_VOL_LVL
            = MEDIA_HMI_HEADER_ID_START + 38;
    public static final int MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_SET_SELECTD_VOL_DEFAULT_LVL_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 39;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CREAT_VIEW_MARKET_AREA
            = MEDIA_HMI_HEADER_ID_START + 40;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_CREAT_VIEW
            = MEDIA_HMI_HEADER_ID_START + 41;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_SCROLL_DONE
            = MEDIA_HMI_HEADER_ID_START + 42;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_SCROLL_DONE_SCROLL_VALUE
            = MEDIA_HMI_HEADER_ID_START + 43;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_FAV_SHOW_HIDE_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 44;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_FAV_SHOW_HIDE
            = MEDIA_HMI_HEADER_ID_START + 45;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 46;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SELECTED_SRC
            = MEDIA_HMI_HEADER_ID_START + 47;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_INVOKE_SHOW_PROJECTION
            = MEDIA_HMI_HEADER_ID_START + 48;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_CRNT_AND_SELECTED_SRC
            = MEDIA_HMI_HEADER_ID_START + 49;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SAME_CRNT_AND_SELECTED_SRC
            = MEDIA_HMI_HEADER_ID_START + 50;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_STATE_ON_CLICK_NOT_RECOGNIZED
            = MEDIA_HMI_HEADER_ID_START + 51;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SRC_NOT_BT
            = MEDIA_HMI_HEADER_ID_START + 52;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_CLICK
            = MEDIA_HMI_HEADER_ID_START + 53;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_STATE_NOT_RECOGNIZED
            = MEDIA_HMI_HEADER_ID_START + 54;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_SRC_NOT_BT
            = MEDIA_HMI_HEADER_ID_START + 55;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_SRC_NOT_SELECTD_FROM_SRC_LIST
            = MEDIA_HMI_HEADER_ID_START + 56;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_BT_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 57;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_BT_CONN_NO_CHNG
            = MEDIA_HMI_HEADER_ID_START + 58;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_LONG_CLICK_DD_NOT_RESTRICTED
            = MEDIA_HMI_HEADER_ID_START + 59;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_PL_TAB_SRC_FRAGMENT_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 60;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_UPDATE_PL_TAB
            = MEDIA_HMI_HEADER_ID_START + 61;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_DEV_CONN_SRC_NOT_BT
            = MEDIA_HMI_HEADER_ID_START + 62;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_COMPONENT_NOT_ADDED_HANDLE_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 63;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_HANDLE_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 64;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_BROWSE_TAB_SRC_FRAGMENT_IS_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 65;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_UPDATE_BROWSE_TAB
            = MEDIA_HMI_HEADER_ID_START + 66;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_LONG_CLICK_DRAGGED_VIEW_POSITION
            = MEDIA_HMI_HEADER_ID_START + 67;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_DD_POPUP_ID
            = MEDIA_HMI_HEADER_ID_START + 68;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_DD_POPUP_BUTTON_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 69;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_NOTIFY_DB_STATE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 70;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_HIDE_DRAG_INFO_TEXT_IS_VEHICLE_MOVING
            = MEDIA_HMI_HEADER_ID_START + 71;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_NOT_RADIO
            = MEDIA_HMI_HEADER_ID_START + 72;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 73;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_IS_NOT_MEDIA
            = MEDIA_HMI_HEADER_ID_START + 74;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 75;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_NOTIFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 76;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_NOTIFY_PROJECTION_DEV
            = MEDIA_HMI_HEADER_ID_START + 77;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_CANCEL_DRAG_DROP
            = MEDIA_HMI_HEADER_ID_START + 78;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_RESET_SRC_ITM_FOR_PROJ_TYPE
            = MEDIA_HMI_HEADER_ID_START + 79;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_COMPONENT_NOT_ADDED_RESET_SRC_ITM_FOR_PROJ
            = MEDIA_HMI_HEADER_ID_START + 80;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 81;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_COMPUTE_VERTICAL_SCOLL_RANGE
            = MEDIA_HMI_HEADER_ID_START + 82;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_DROPPD_SRC_ITM_ADDED_AS_FAV
            = MEDIA_HMI_HEADER_ID_START + 83;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_DROPPED_FAV_ITM_REARRANGD
            = MEDIA_HMI_HEADER_ID_START + 84;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_ADDED_FAV_TO_EMPTY_FAV_SPACE
            = MEDIA_HMI_HEADER_ID_START + 85;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANG_FAV_BAR_SWAPPED_FAV_ITM
            = MEDIA_HMI_HEADER_ID_START + 86;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_CRNT_SRC_ORDER
            = MEDIA_HMI_HEADER_ID_START + 87;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_ACTIVE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 88;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_DEV_CONN_DEV_TYPE
            = MEDIA_HMI_HEADER_ID_START + 89;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_DEV_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 90;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED
            = MEDIA_HMI_HEADER_ID_START + 91;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_FAV_ORDER
            = MEDIA_HMI_HEADER_ID_START + 92;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_INVALD_DROP_POSITION
            = MEDIA_HMI_HEADER_ID_START + 93;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_SAME_DRAG_AND_DROP_POS
            = MEDIA_HMI_HEADER_ID_START + 94;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_VIEW_DROP_EVNT_CRNT_SRC_ORDER
            = MEDIA_HMI_HEADER_ID_START + 95;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_COMPONENT_NOT_ADDED_LOAD_SRC_PAGE
            = MEDIA_HMI_HEADER_ID_START + 96;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_DROP_SHADOW_EXCEPN
            = MEDIA_HMI_HEADER_ID_START + 97;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_COMPONENT_NOT_ADDED_RESET_SRC_ITM_BG
            = MEDIA_HMI_HEADER_ID_START + 98;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED_FAV_ORDER
            = MEDIA_HMI_HEADER_ID_START + 99;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED_FAV_REMOVE_FAILED
            = MEDIA_HMI_HEADER_ID_START + 100;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_DROP_POS_INVALD
            = MEDIA_HMI_HEADER_ID_START + 101;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ACTIVE_SRC
            = MEDIA_HMI_HEADER_ID_START + 102;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_SRC_IMG_DEFAULT_SRC_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 103;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_SRC_NAME_DEFAULT_SRC_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 104;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_SRC_NAME
            = MEDIA_HMI_HEADER_ID_START + 105;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_FAV_BTN_INDEX_INVALD_ID
            = MEDIA_HMI_HEADER_ID_START + 106;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_GET_FAV_BTN_INDEX
            = MEDIA_HMI_HEADER_ID_START + 107;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_LOAD_FAV_BAR_CRNT_FAV_ORDER
            = MEDIA_HMI_HEADER_ID_START + 108;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_HIDE_FAV_BAR_CONFIG
            = MEDIA_HMI_HEADER_ID_START + 109;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_TRANSPARENCY
            = MEDIA_HMI_HEADER_ID_START + 110;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_CONFIRM_ITM_AS_FAV
            = MEDIA_HMI_HEADER_ID_START + 111;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_PLAY_CONFIRMATION_TONE_SELECTED_SRC
            = MEDIA_HMI_HEADER_ID_START + 112;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_PLAY_CONFIRMATION_TONE_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 113;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_BT_CONNECTION_POPUP_ID
            = MEDIA_HMI_HEADER_ID_START + 114;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_BT_CONNECTION_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 115;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_BT_CONNECTION_POPUP
            = MEDIA_HMI_HEADER_ID_START + 116;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_FAV_BAR_INDEX_AND_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 117;
    public static final int MEDIA_HMI_SRC_FRAG_UPDATE_PLYING_TAB_MEDIA_FRAG_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 118;
    public static final int MEDIA_HMI_SRC_FRAG_NOT_ATTACHED_UPDATE_PLYING_TAB
            = MEDIA_HMI_HEADER_ID_START + 119;
    public static final int MEDIA_HMI_SRC_FRAG_UPDATE_BROWSE_TAB_MEDIA_FRAG_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 120;
    public static final int MEDIA_HMI_SRC_FRAG_NOT_ATTACHED_UPDATE_BROWSE_TAB
            = MEDIA_HMI_HEADER_ID_START + 121;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 122;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_ON_CREAT_VIEW
            = MEDIA_HMI_HEADER_ID_START + 123;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_ON_CLICK_SETTING_LIST
            = MEDIA_HMI_HEADER_ID_START + 124;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_POPULATE_FUN_LIST
            = MEDIA_HMI_HEADER_ID_START + 125;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_SET_LAST_SCROLL_POS
            = MEDIA_HMI_HEADER_ID_START + 126;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_SET_LAST_SCROLL_POS
            = MEDIA_HMI_HEADER_ID_START + 127;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_GET_SETTINGS_LIST_ITMS_INVALD_CATEGORY
            = MEDIA_HMI_HEADER_ID_START + 128;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_GET_SETTINGS_LIST_ITMS
            = MEDIA_HMI_HEADER_ID_START + 129;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_ENTER_BROWSE
            = MEDIA_HMI_HEADER_ID_START + 130;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE_CAT_ID
            = MEDIA_HMI_HEADER_ID_START + 131;
    public static final int MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 132;
    public static final int MEDIA_HMI_SETTINGS_FRAG_SWITCH_TO_SETTING_ITM_FRAG_ACTIVE_CAT_ID
            = MEDIA_HMI_HEADER_ID_START + 133;
    public static final int MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SPEED_ADJ_VOL
            = MEDIA_HMI_HEADER_ID_START + 134;
    public static final int MEDIA_HMI_SETTINGS_FRAG_SWITCH_TO_SETTING_ITM_FRAG_INVALD_ITM_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 135;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_BALANCE_FADE_CHNG_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 136;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SPEED_ADJ_VOL_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 137;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SURROUND_SOUND_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 138;
    public static final int MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SURROUND_SOUND
            = MEDIA_HMI_HEADER_ID_START + 139;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUTO_ON_RADIO_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 140;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_RADIO_OFF_WITH_DOOR_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 141;
    public static final int MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_RADIO_OFF_WITH_DOOR
            = MEDIA_HMI_HEADER_ID_START + 142;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUTOPLAY_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 143;
    public static final int MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_AUTOPLAY
            = MEDIA_HMI_HEADER_ID_START + 144;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUX_VOL_OFFSET_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 145;
    public static final int MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_AUX_VOL_OFFSET
            = MEDIA_HMI_HEADER_ID_START + 146;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_EQUALIZER_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 147;
    public static final int MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_EQUALIZER
            = MEDIA_HMI_HEADER_ID_START + 148;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_ON_CLICK_VIEW_ID
            = MEDIA_HMI_HEADER_ID_START + 149;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_AFTER_TXT_CHNGD_ENTRD_TXT
            = MEDIA_HMI_HEADER_ID_START + 150;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_SET_AVAIL_CHARAS
            = MEDIA_HMI_HEADER_ID_START + 151;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_SEARCH_STRING
            = MEDIA_HMI_HEADER_ID_START + 152;
    public static final int MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 153;
    public static final int MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_ON_CLICK_VIEW_ID
            = MEDIA_HMI_HEADER_ID_START + 154;
    public static final int MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_ON_CLICK_EVENT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 155;
    public static final int MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_UPDATE_VIEW_VALUE
            = MEDIA_HMI_HEADER_ID_START + 156;
    public static final int MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_UPDATE_SETTINGS
            = MEDIA_HMI_HEADER_ID_START + 157;
    public static final int MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_UPDATE_SETTINGS_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 158;
    public static final int MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_NOT_ADDED_UPDATE_SETTINGS
            = MEDIA_HMI_HEADER_ID_START + 159;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_DESTROY
            = MEDIA_HMI_HEADER_ID_START + 160;
    public static final int MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 161;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 162;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 163;
    public static final int MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 164;
    public static final int MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 165;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_INDEXING_STATUS_MEDIA_FRAG_NOT_INIT
            = MEDIA_HMI_HEADER_ID_START + 166;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_DEV_CONN_AND_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 167;
    public static final int MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 168;
    public static final int MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_TRK_CHNG
            = MEDIA_HMI_HEADER_ID_START + 169;
    public static final int MEDIA_HMI_PLYING_FRAG_DO_LIN_TUNER_TRANSACTIN
            = MEDIA_HMI_HEADER_ID_START + 170;
    public static final int MEDIA_HMI_PLYING_FRAG_LOAD_RAD_FRAG_ALREADY_CREATED
            = MEDIA_HMI_HEADER_ID_START + 171;
    public static final int MEDIA_HMI_PLYING_FRAG_LOAD_SRC_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 172;
    public static final int MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_FRAG_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 173;
    public static final int MEDIA_HMI_PLYING_FRAG_UPDATE_BROWSE_TAB_VISIBILITY_MEDIA_FRAG_NOT_INIT
            = MEDIA_HMI_HEADER_ID_START + 174;
    public static final int MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_TAB_NAME_MEDIA_FRAG_NOT_INIT
            = MEDIA_HMI_HEADER_ID_START + 175;
    public static final int MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY
            = MEDIA_HMI_HEADER_ID_START + 176;
    public static final int MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY_STATUS
            = MEDIA_HMI_HEADER_ID_START + 177;
    public static final int MEDIA_HMI_PLYING_FRAG_SHOW_HIDE_FAV_BAR
            = MEDIA_HMI_HEADER_ID_START + 178;
    public static final int MEDIA_HMI_MEDIA_FRAG_ON_MEDIA_INITIALIZE_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 179;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_ON_MEDIA_INITIALIZE
            = MEDIA_HMI_HEADER_ID_START + 180;
    public static final int MEDIA_HMI_MEDIA_FRAG_SWITCH_TAB_MEDIA_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 181;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_SWITCH_TAB
            = MEDIA_HMI_HEADER_ID_START + 182;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 183;
    public static final int MEDIA_HMI_MEDIA_FRAG_ON_NOTIFY_DEV_CONN_CHNG
            = MEDIA_HMI_HEADER_ID_START + 184;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_ON_NOTIFY_DEV_CONN_CHNG
            = MEDIA_HMI_HEADER_ID_START + 185;
    public static final int MEDIA_HMI_MEDIA_FRAG_UPDATE_VIEW_PAGER_MEDIA_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 186;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_VIEW_PAGER
            = MEDIA_HMI_HEADER_ID_START + 187;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_MEDIA_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 188;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_SRC_TAB_ADDED
            = MEDIA_HMI_HEADER_ID_START + 189;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_PLYING_TAB_ADDED
            = MEDIA_HMI_HEADER_ID_START + 190;
    public static final int MEDIA_HMI_MEDIA_FRAG_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 191;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_BROWSE_TAB_ADDED
            = MEDIA_HMI_HEADER_ID_START + 192;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_SETTINGS_TAB_ADDED
            = MEDIA_HMI_HEADER_ID_START + 193;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPAGER_FRAG_ADD_FAILED
            = MEDIA_HMI_HEADER_ID_START + 194;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_MEDIA_FRAG_FRAG_ALREADY_ADDED
            = MEDIA_HMI_HEADER_ID_START + 195;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPAGER_FRAG_ALREADY_ADDED
            = MEDIA_HMI_HEADER_ID_START + 196;
    public static final int MEDIA_HMI_MEDIA_FRAG_UPDATE_BROWSE_TAB_MEDIA_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 197;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_BROWSE_TAB
            = MEDIA_HMI_HEADER_ID_START + 198;
    public static final int MEDIA_HMI_MEDIA_FRAG_UPADATE_PLYING_TAB_NAME_MEDIA_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 199;
    public static final int MEDIA_HMI_MEDIA_FRAG_UPDATE_PLAYING_TAB_MEDIA_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 200;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_PLAYING_TAB
            = MEDIA_HMI_HEADER_ID_START + 201;
    public static final int MEDIA_HMI_MEDIA_FRAG_ISPLAYBACK_READY
            = MEDIA_HMI_HEADER_ID_START + 202;
    public static final int MEDIA_HMI_MEDIA_FRAG_ISENABLE_BROWSE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 203;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_VIEW_ID
            = MEDIA_HMI_HEADER_ID_START + 204;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_DEFAULT
            = MEDIA_HMI_HEADER_ID_START + 205;
    public static final int KEYBOARD_DIALOG_FRAGMENT_AFTER_TEXT_CHNGD_KEY_PRESSED
            = MEDIA_HMI_HEADER_ID_START + 206;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_CLICK_SELECTED_SRC
            = MEDIA_HMI_HEADER_ID_START + 207;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_CLICK_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 208;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_CLICK_SRC_NOT_BT
            = MEDIA_HMI_HEADER_ID_START + 209;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_NOTIFY_SRC_STATE_CHNG_SRC_NOT_BT
            = MEDIA_HMI_HEADER_ID_START + 210;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ATTACHED_FAILED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 211;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_NOTIFY_DD_STATE_CHNGD_JUDGMENT_TYPE_RESTRICT_STATE
            = MEDIA_HMI_HEADER_ID_START + 212;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ATTACHED_FAILED_ON_NOTIFY_FAV_CHNG
            = MEDIA_HMI_HEADER_ID_START + 213;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_NOTIFY_DEV_CONN_SRC_NOT_BT
            = MEDIA_HMI_HEADER_ID_START + 214;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ATTACHED_FAILED_ON_NOTIFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 215;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_HANDLE_BT_CONNECTION_STATUS
            = MEDIA_HMI_HEADER_ID_START + 216;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_LOAD_CRNT_FAVORITES
            = MEDIA_HMI_HEADER_ID_START + 217;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_LOAD_FAV_BAR_ITEM
            = MEDIA_HMI_HEADER_ID_START + 218;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_PL_CONFIRMATION_TONE_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 219;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_PL_CONFIRMATION_TONE_SRC_CONNECTED
            = MEDIA_HMI_HEADER_ID_START + 220;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_GET_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 221;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_BT_CONN_POPUP
            = MEDIA_HMI_HEADER_ID_START + 222;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_BT_CONN_POPUP_TIMEOUT
            = MEDIA_HMI_HEADER_ID_START + 223;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_BT_CONN_POPUP_BUTTON_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 224;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_SEEK_COMPLETE_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 225;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_ON_SEEK_COMPLETE_RESULT
            = MEDIA_HMI_HEADER_ID_START + 226;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 227;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_PROGRESS_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 228;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_ON_TOUCH_TOUCHED
            = MEDIA_HMI_HEADER_ID_START + 229;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_ON_TOUCH_RELEASED
            = MEDIA_HMI_HEADER_ID_START + 230;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_ON_TOUCH_ACTION_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 231;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_EQU_SETTINGS_EQU_VALUE
            = MEDIA_HMI_HEADER_ID_START + 232;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_NOT_ADDED_UPDATE_EQU_SETTINGS
            = MEDIA_HMI_HEADER_ID_START + 233;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_VIEW_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 234;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_FIND_BTN_ACTION_INVALD_BTN_TOUCH
            = MEDIA_HMI_HEADER_ID_START + 235;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_BASS
            = MEDIA_HMI_HEADER_ID_START + 236;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_MIDDLE
            = MEDIA_HMI_HEADER_ID_START + 237;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_TREBLE
            = MEDIA_HMI_HEADER_ID_START + 238;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_INVALD_ID
            = MEDIA_HMI_HEADER_ID_START + 239;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_TXT_INVALD_ID
            = MEDIA_HMI_HEADER_ID_START + 240;
    public static final int MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_PROGRESS_INVALD_ID
            = MEDIA_HMI_HEADER_ID_START + 241;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_PAGE_SELECTED_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 242;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_TAB_CLICKED_STATUS
            = MEDIA_HMI_HEADER_ID_START + 243;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_TAB_CLICKED_TAB_ENABLED
            = MEDIA_HMI_HEADER_ID_START + 244;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_SRC_STATE_CHNG_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 245;
    public static final int MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 246;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 247;
    public static final int MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 248;
    public static final int MEDIA_HMI_BROWSE_FRAG_UPDATE_VIEW_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 249;
    public static final int MEDIA_HMI_BROWSE_FRAG_UPDATE_VIEW_DEFAULT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 250;
    public static final int MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ADD_BROWSE_CAT
            = MEDIA_HMI_HEADER_ID_START + 251;
    public static final int MEDIA_HMI_BROWSE_FRAG_SET_RAD_BROWSE_LAST_MODE_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 252;
    public static final int MEDIA_HMI_BROWSE_FRAG_GET_RAD_BROWSE_LAST_MODE_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 253;
    public static final int MEDIA_HMI_BROWSE_FRAG_SHOW_INDEXING_PROGRESS_POPUP_TIMEOUT
            = MEDIA_HMI_HEADER_ID_START + 254;
    public static final int MEDIA_HMI_BROWSE_FRAG_SHOW_INDEXING_PROGRESS_POPUP_BUTTON_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 255;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_TAB_STATE_CHANGE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 256;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 257;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_CLICK_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 258;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_NOT_ADDED_UPDATE_SETTINGS
            = MEDIA_HMI_HEADER_ID_START + 259;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_UPDATE_VIEW_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 260;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ALIGN_BAL_FADE_INDICATOR
            = MEDIA_HMI_HEADER_ID_START + 261;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 262;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_ON_PROGRESS_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 263;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_VALUE_ON_STOP_TRKING_TOUCH
            = MEDIA_HMI_HEADER_ID_START + 264;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_VALUE_ON_TOUCH_DURATION
            = MEDIA_HMI_HEADER_ID_START + 265;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_VALUE_ON_TOUCH_DEFAULT_ACTN_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 266;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_UPDATE_AUX_VOL_OFFSET
            = MEDIA_HMI_HEADER_ID_START + 267;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_NOT_ADDED_UPDATE_SETTINGS
            = MEDIA_HMI_HEADER_ID_START + 268;
    public static final int MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_FIND_ACTN_INVALD_ID
            = MEDIA_HMI_HEADER_ID_START + 269;
    public static final int MEDIA_HMI_AUTO_ON_RAD_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 270;
    public static final int MEDIA_HMI_AUTO_ON_RAD_FRAG_ON_CLICK_VIEW_ID
            = MEDIA_HMI_HEADER_ID_START + 271;
    public static final int MEDIA_HMI_AUTO_ON_RAD_FRAG_ON_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 272;
    public static final int MEDIA_HMI_AUTO_ON_RAD_FRAG_UPDATE_VIEW_AUTO_ON_RAD_VALUE
            = MEDIA_HMI_HEADER_ID_START + 273;
    public static final int MEDIA_HMI_AUTO_ON_RAD_FRAG_UPDATE_SETTINGS_STATUS
            = MEDIA_HMI_HEADER_ID_START + 274;
    public static final int MEDIA_HMI_AUTO_ON_RAD_FRAG_UPDATE_SETTINGS_DEFAULT_ACTN_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 275;
    public static final int MEDIA_HMI_AUTO_ON_RAD_FRAG_NOT_ADDED_UPDATE_SETTINGS
            = MEDIA_HMI_HEADER_ID_START + 276;
    public static final int MEDIA_HMI_AUTO_PL_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 277;
    public static final int MEDIA_HMI_AUTO_PL_FRAG_ON_CLICK_CHOSEN_AUTO_PLAY_ID
            = MEDIA_HMI_HEADER_ID_START + 278;
    public static final int MEDIA_HMI_AUTO_PL_FRAG_ON_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 279;
    public static final int MEDIA_HMI_AUTO_PL_FRAG_UPDATE_VIEW_AUTO_PLAY_SETTING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 280;
    public static final int MEDIA_HMI_AUTO_PL_FRAG_UPDATE_AUTO_PLAY_SETTING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 281;
    public static final int MEDIA_HMI_AUTO_PL_FRAG_UPDATE_AUTO_PLAY_SETTING_DEFAULT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 282;
    public static final int MEDIA_HMI_AUTO_PL_FRAG_NOT_ADDED_UPDATE_AUTO_PLAY_SETTING
            = MEDIA_HMI_HEADER_ID_START + 283;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_ON_CREAT_PARENT_NOT_MEDIA_BROWSE_FRAG
            = MEDIA_HMI_HEADER_ID_START + 284;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_ON_SCROLL_DONE_SCROLL_VALUE
            = MEDIA_HMI_HEADER_ID_START + 285;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_NOT_ATTACHED_ON_SCROLL_DONE
            = MEDIA_HMI_HEADER_ID_START + 286;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_ON_CAT_ITEM_CLICK_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 287;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_ON_CAT_ITEM_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 288;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_CAT_TYPE
            = MEDIA_HMI_HEADER_ID_START + 289;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 290;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_NOT_ATTACHED_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 291;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_UPDATE_VIEW_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 292;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_UPDATE_VIEW_DEFAULT_NOT_HNDLED
            = MEDIA_HMI_HEADER_ID_START + 293;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_UPDATE_USB_BROWSE_CAT
            = MEDIA_HMI_HEADER_ID_START + 294;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_GET_CAT_TITLE_TYPE_ID
            = MEDIA_HMI_HEADER_ID_START + 295;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_GET_CAT_TITLE_DEFAULLT_NO_TYPE_ID
            = MEDIA_HMI_HEADER_ID_START + 296;
    public static final int MEDIA_HMI_MEDIA_BROWSE_FRAG_SELECT_CAT_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 297;
    public static final int MEDIA_HMI_MEDIA_BROWSE_FRAG_SELECT_CAT_BROWSE_DIRECTION
            = MEDIA_HMI_HEADER_ID_START + 298;
    public static final int MEDIA_HMI_MEDIA_BROWSE_FRAG_NOT_ATTACHED_SELECT_CAT
            = MEDIA_HMI_HEADER_ID_START + 299;
    public static final int MEDIA_HMI_MEDIA_BROWSE_FRAG_BACK_PRESSED_SELECTED_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 300;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_SEARCH_DD_NOT_RESTRICTED
            = MEDIA_HMI_HEADER_ID_START + 301;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_ABC_DD_NOT_RESTRICTED
            = MEDIA_HMI_HEADER_ID_START + 302;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_INVALD_ID
            = MEDIA_HMI_HEADER_ID_START + 303;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_MTP_BROWSE_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 304;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_ENTER_BROWSE
            = MEDIA_HMI_HEADER_ID_START + 305;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_CHNG_SEARCH_ABC_BTN_STATUS_STATE_NOT_RECOGNISED
            = MEDIA_HMI_HEADER_ID_START + 306;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_LEFT
            = MEDIA_HMI_HEADER_ID_START + 307;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_RIGHT
            = MEDIA_HMI_HEADER_ID_START + 308;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_JUDGMENT_TYPE
            = MEDIA_HMI_HEADER_ID_START + 309;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_RESTRICTION_STATE
            = MEDIA_HMI_HEADER_ID_START + 310;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_STATE_NOT_RESTRICTED
            = MEDIA_HMI_HEADER_ID_START + 311;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_INVALD_KEYBOARD_TYPE_CASE
            = MEDIA_HMI_HEADER_ID_START + 312;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_TRK_CHNG_ARRAY_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 313;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_TRK_CHNG_METADATA_SONG_ID
            = MEDIA_HMI_HEADER_ID_START + 314;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_TRK_CHNG_DATA_SET_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 315;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_CONN_DEV_CRNT_SRC_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 316;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_ON_NOTIFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 317;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CAT_LIST_ITMS_TYPE_BROWSE_TYPE_ITM_SIZE
            = MEDIA_HMI_HEADER_ID_START + 318;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CAT_LIST_ITMS_SIZE
            = MEDIA_HMI_HEADER_ID_START + 319;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CAT_LIST_ITMS_BROWSE_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 320;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_ON_NOTIFY_CAT_LIST_ITMS
            = MEDIA_HMI_HEADER_ID_START + 321;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_BROWSE_ON_CLICK_LIST_ITM_POSITION
            = MEDIA_HMI_HEADER_ID_START + 322;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_BROWSE_LIST_ITEM_ID
            = MEDIA_HMI_HEADER_ID_START + 323;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_BROWSE_LIST_ITEM_NAME
            = MEDIA_HMI_HEADER_ID_START + 324;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ACTIVE_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 325;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_BROWSE_LIST_ACTIVE_BROWSE_CONTXT
            = MEDIA_HMI_HEADER_ID_START + 326;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_ON_CLICK_BROWSE_LIST
            = MEDIA_HMI_HEADER_ID_START + 327;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_SCROLL_POS
            = MEDIA_HMI_HEADER_ID_START + 328;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_TEXT_CHNG_SEARCH_STRING
            = MEDIA_HMI_HEADER_ID_START + 329;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_TEXT_CHNG_EMPTY_TXT
            = MEDIA_HMI_HEADER_ID_START + 330;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_CHAR_CHNG_AVAILABLE_CHARS
            = MEDIA_HMI_HEADER_ID_START + 331;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_TXT_CHNG_PRESSED_KEY
            = MEDIA_HMI_HEADER_ID_START + 332;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_TXT_CHNG_SEARCH_ITM_INDEX_START_INDEX_ITM_COUNT
            = MEDIA_HMI_HEADER_ID_START + 333;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_TXT_CHNG_SCROLL_POS
            = MEDIA_HMI_HEADER_ID_START + 334;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_TXT_CHNG_NO_ABC_JUMP
            = MEDIA_HMI_HEADER_ID_START + 335;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_LAST_SCROLL_POS
            = MEDIA_HMI_HEADER_ID_START + 336;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_SET_LAST_SCROLL_POS
            = MEDIA_HMI_HEADER_ID_START + 337;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_NEXT_BROWSE_CAT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 338;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_NEXT_BROWSE_CAT_DEV_TYPE_IPOD
            = MEDIA_HMI_HEADER_ID_START + 339;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_NEXT_BROWSE_CAT
            = MEDIA_HMI_HEADER_ID_START + 340;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_HAS_NEXT_LVL_NO_ITM_TYPE
            = MEDIA_HMI_HEADER_ID_START + 341;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_VIEW_CRNT_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 342;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_VIEW_BROWSE_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 343;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_LOAD_CRNT_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 344;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_LOAD_SCROLL_DISPLACEMENT
            = MEDIA_HMI_HEADER_ID_START + 345;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD
            = MEDIA_HMI_HEADER_ID_START + 346;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_ITM
            = MEDIA_HMI_HEADER_ID_START + 347;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_ITMS_START_INDEX_GREATERTHAN_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 348;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_PROGRESS_BAR_VISIBILITY
            = MEDIA_HMI_HEADER_ID_START + 349;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSING_LIST_ERR_NO_ITMS_IN_LIST
            = MEDIA_HMI_HEADER_ID_START + 350;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_SONG_TO_PLAY_BROWSE_CONTXT
            = MEDIA_HMI_HEADER_ID_START + 351;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 352;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_ACTIVE_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 353;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_ACTIVE_BROWSE_CONTXT
            = MEDIA_HMI_HEADER_ID_START + 354;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_NOT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 355;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_ALL_SONGS_BROWSE_ACTIVE_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 356;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_ALL_SONGS_BROWSE_ACTIVE_BROWSE_CONTXT
            = MEDIA_HMI_HEADER_ID_START + 357;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_ALL_SONGS_BROWSE_DEFAULT_NXT_LVL
            = MEDIA_HMI_HEADER_ID_START + 358;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_SONGS_LIST_ACTIVE_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 359;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_SONGS_LIST_ACTIVE_BROWSE_CONTXT
            = MEDIA_HMI_HEADER_ID_START + 360;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_SONGS_LIST
            = MEDIA_HMI_HEADER_ID_START + 361;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_CAT_TYPE
            = MEDIA_HMI_HEADER_ID_START + 362;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_ALL_SONGS
            = MEDIA_HMI_HEADER_ID_START + 363;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_HANDLE_USB_BROWSE_LIST_USB_DEV_TYPE
            = MEDIA_HMI_HEADER_ID_START + 364;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_HANDLE_USB_BROWSE_LIST_SEARCH_USB_DEV_TYPE
            = MEDIA_HMI_HEADER_ID_START + 365;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_ACTIVE_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 366;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_ACTIVE_BROWSE_CONTXT
            = MEDIA_HMI_HEADER_ID_START + 367;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_CAT_TYPE
            = MEDIA_HMI_HEADER_ID_START + 368;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_LIST_TYPE
            = MEDIA_HMI_HEADER_ID_START + 369;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 370;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_FETCH_BROWSE_LIST_START_INDEX_AND_COUNT
            = MEDIA_HMI_HEADER_ID_START + 371;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_FETCH_BROWSE_LIST_ACTIVE_BROWSE_CAT_INFO
            = MEDIA_HMI_HEADER_ID_START + 372;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_FETCH_BROWSE_LIST_ACTIVE_BROWSE_CONTXT
            = MEDIA_HMI_HEADER_ID_START + 373;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSE_LIST_WITHOUT_SIZE_ITM_FETCH_INDEX
            = MEDIA_HMI_HEADER_ID_START + 374;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSE_LIST_WITHOUT_SIZE_ARRAY_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 375;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSE_LIST_WITHOUT_SIZE_NEED_NOT_HIGHLIGHT_CRNT_TRK
            = MEDIA_HMI_HEADER_ID_START + 376;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSE_LIST_WITHOUT_SIZE_DATA_SET_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 377;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BTA_BROWSE_LIST_WITHOUT_SIZE_ITM_FETCH_INDEX
            = MEDIA_HMI_HEADER_ID_START + 378;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BTA_BROWSE_LIST_WITHOUT_SIZE_ARRAY_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 379;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 380;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST_ITM_FETCH_INDEX
            = MEDIA_HMI_HEADER_ID_START + 381;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST_NEED_NOT_HIGHLIGHT_CRNT_TRK
            = MEDIA_HMI_HEADER_ID_START + 382;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST_DATA_SET_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 383;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_PLS_WAIT_POPUP_INVALD_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 384;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_PLS_WAIT_POPUP_EMPTY_TITLE
            = MEDIA_HMI_HEADER_ID_START + 385;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_PLS_WAIT_ON_POPUP_TIME_OUT_ID
            = MEDIA_HMI_HEADER_ID_START + 386;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_PLS_WAIT_ON_BTN_SELECTED_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 387;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_ON_POPUP_TIME_OUT_ID
            = MEDIA_HMI_HEADER_ID_START + 388;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_ON_BTN_SELECTED_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 389;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_STATE_NOT_RECOGNISED
            = MEDIA_HMI_HEADER_ID_START + 390;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_START_TIMER_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 391;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_STOP_TIMER_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 392;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_CREAT_VIEW_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 393;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_DESTROY
            = MEDIA_HMI_HEADER_ID_START + 394;
    public static final int MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_TRK_CHNG
            = MEDIA_HMI_HEADER_ID_START + 395;
    public static final int MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 396;
    public static final int MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_FILE_ERR
            = MEDIA_HMI_HEADER_ID_START + 397;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_NOTIFY_DEV_CONN_CONNECTED_DEV_CONN_STATUS_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 398;
    public static final int MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_ON_NOTIFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 399;
    public static final int MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_ON_NOTIFY_COVER_ART_PATH
            = MEDIA_HMI_HEADER_ID_START + 400;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_CLICK_IS_DETAILED_INFO_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 401;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_CLICK_ERR_TYPE
            = MEDIA_HMI_HEADER_ID_START + 402;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 403;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 404;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_TITLE_NAME
            = MEDIA_HMI_HEADER_ID_START + 405;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_TITLE_NAME_CRNT_TRACK
            = MEDIA_HMI_HEADER_ID_START + 406;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_CRNT_TRACK
            = MEDIA_HMI_HEADER_ID_START + 407;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_ARTIST_NAME
            = MEDIA_HMI_HEADER_ID_START + 408;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_ALBUM_NAME
            = MEDIA_HMI_HEADER_ID_START + 409;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_ARTIST_ALBUM_NAME
            = MEDIA_HMI_HEADER_ID_START + 410;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_PATH
            = MEDIA_HMI_HEADER_ID_START + 411;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 412;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 413;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO
            = MEDIA_HMI_HEADER_ID_START + 414;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_FAILED
            = MEDIA_HMI_HEADER_ID_START + 415;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_UPDATE_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 416;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_FILE_ERR_TYPE
            = MEDIA_HMI_HEADER_ID_START + 417;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_FILE_NOT_SUPPORT
            = MEDIA_HMI_HEADER_ID_START + 418;
    public static final int MEDIA_HMI_METADATA_FRAG_GET_BT_METADATA_STATUS
            = MEDIA_HMI_HEADER_ID_START + 419;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_DETAILS_SONG_NAME
            = MEDIA_HMI_HEADER_ID_START + 420;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_DETAILS_ARTIST_ALBUM_NAME
            = MEDIA_HMI_HEADER_ID_START + 421;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_TOTAL_TRACK
            = MEDIA_HMI_HEADER_ID_START + 422;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_ERR_ON_POPUP_TIMEOUT_ID
            = MEDIA_HMI_HEADER_ID_START + 423;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_ERR_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 424;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_DEV_ERR_STATUS_DEFAULT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 425;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_DEV_ERR_STATUS_MSG
            = MEDIA_HMI_HEADER_ID_START + 426;
    public static final int MEDIA_HMI_METADATA_FRAG_CLEAR_METADATA_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 427;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_EXPANDED_TRK_INFO_ARTIST_NAME
            = MEDIA_HMI_HEADER_ID_START + 428;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_EXPANDED_TRK_INFO_ALBUM_NAME
            = MEDIA_HMI_HEADER_ID_START + 429;
    public static final int MEDIA_HMI_METADATA_FRAG_EXPANDED_TRK_INFO_COMPOSER_NAME
            = MEDIA_HMI_HEADER_ID_START + 430;
    public static final int MEDIA_HMI_METADATA_FRAG_EXPANDED_TRK_INFO_GENDER_NAME
            = MEDIA_HMI_HEADER_ID_START + 431;
    public static final int MEDIA_HMI_METADATA_FRAG_EXPANDED_TRK_INFO_YEAR
            = MEDIA_HMI_HEADER_ID_START + 432;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_DEV_CONN_CONNECTED_DEV_CONN_STATUS_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 433;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 434;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_DESTROY
            = MEDIA_HMI_HEADER_ID_START + 435;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_IS_ADDED_FAILED_ON_NOTIFY_PLAY_STATUS
            = MEDIA_HMI_HEADER_ID_START + 436;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_FILE_ERR_TYPE
            = MEDIA_HMI_HEADER_ID_START + 437;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_IS_ADDED_FAILED_ON_NOTIFY_FILE_ERR
            = MEDIA_HMI_HEADER_ID_START + 438;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_TRK_CHNG_CONN_DEVICE_IPOD
            = MEDIA_HMI_HEADER_ID_START + 439;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_TRK_CHNG
            = MEDIA_HMI_HEADER_ID_START + 440;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_TRK_CHNG_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 441;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 442;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 443;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_REPEAT_STATUS
            = MEDIA_HMI_HEADER_ID_START + 444;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_REPEAT_STATUS
            = MEDIA_HMI_HEADER_ID_START + 445;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 446;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDEXING_PROGRESS_POPUP_ID
            = MEDIA_HMI_HEADER_ID_START + 447;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDEXING_PROGRESS_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 448;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDEXING_PROGRESS_POPUP_OK_BUTTON_PRESSED
            = MEDIA_HMI_HEADER_ID_START + 449;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_GET_REPEAT_STATUS
            = MEDIA_HMI_HEADER_ID_START + 450;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_CRNT_PLAY_STATUS
            = MEDIA_HMI_HEADER_ID_START + 451;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_PAUSE
            = MEDIA_HMI_HEADER_ID_START + 452;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_PLAY
            = MEDIA_HMI_HEADER_ID_START + 453;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_CRNT_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 454;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_NEW_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 455;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 456;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_PROGRESS_CHNGD_SEEK_TIME
            = MEDIA_HMI_HEADER_ID_START + 457;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_STOP_TRKING_TOUCH_JUMP_TO_POSITION
            = MEDIA_HMI_HEADER_ID_START + 458;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_LONG_PRESS_DURATION
            = MEDIA_HMI_HEADER_ID_START + 459;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_SKIP
            = MEDIA_HMI_HEADER_ID_START + 460;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_SEEK_STOP
            = MEDIA_HMI_HEADER_ID_START + 461;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_VIEW_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 462;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_VIEW_SRC_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 463;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 464;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PROGRESS_ELAPSED_TIME
            = MEDIA_HMI_HEADER_ID_START + 465;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PROGRESS_TOTAL_TIME
            = MEDIA_HMI_HEADER_ID_START + 466;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PLAY_STATUS
            = MEDIA_HMI_HEADER_ID_START + 467;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT
            = MEDIA_HMI_HEADER_ID_START + 468;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT_FORMATED_ELASPSED_TIME
            = MEDIA_HMI_HEADER_ID_START + 469;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT_FORMATED_TOTAL_TIME
            = MEDIA_HMI_HEADER_ID_START + 470;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 471;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_REPEAT_STATUS
            = MEDIA_HMI_HEADER_ID_START + 472;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_REPEAT_STATUS_DEFAULT_OFF
            = MEDIA_HMI_HEADER_ID_START + 473;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_GET_TIME_FORMAT_HOUR_MIN_SEC
            = MEDIA_HMI_HEADER_ID_START + 474;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_CRNT
            = MEDIA_HMI_HEADER_ID_START + 475;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_GET_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 476;
    public static final int MEDIA_HMI_PL_CNTRL_INACTIVE_FRAG_ON_CLICK_EVNT_HANDLED_NO_ACTN_DONE
            = MEDIA_HMI_HEADER_ID_START + 477;
    public static final int MEDIA_HMI_PL_CNTRL_INACTIVE_FRAG_ON_CLICK_EVNT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 478;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_ON_DESTROY
            = MEDIA_HMI_HEADER_ID_START + 479;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_ON_CLICK_EVNT_HANDLED_NO_ACTN_TO_BE_DONE
            = MEDIA_HMI_HEADER_ID_START + 480;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_ON_CLICK_EVNT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 481;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_VIEW_SRC_STATUS_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 482;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_STATUS_MSG_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 483;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_STATUS_MSG_TYPE_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 484;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_STATUS_MSG
            = MEDIA_HMI_HEADER_ID_START + 485;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_SHOW_MEDIA_POPUP_ON_POPUP_TIMEOUT_ID
            = MEDIA_HMI_HEADER_ID_START + 486;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_SHOW_MEDIA_POPUP_ON_BTN_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 487;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_TRK_NUMBER_INFO
            = MEDIA_HMI_HEADER_ID_START + 488;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_SHOW_BT_AUDIO_POPUP_OK_BUTTON_PRESSED
            = MEDIA_HMI_HEADER_ID_START + 489;
    public static final int MEDIA_HMI_BROWSE_CAT_ADAPTER_NO_ITMS
            = MEDIA_HMI_HEADER_ID_START + 490;
    public static final int MEDIA_HMI_BROWSE_CAT_ADAPTER_ICON_INVALD_CAT
            = MEDIA_HMI_HEADER_ID_START + 491;
    public static final int MEDIA_HMI_BROWSE_CAT_ADAPTER_TEXT_INVALD_CAT
            = MEDIA_HMI_HEADER_ID_START + 492;
    public static final int MEDIA_HMI_BROWSE_LIST_ADAPTER_ON_CLICK_ADAPTER_POS
            = MEDIA_HMI_HEADER_ID_START + 493;
    public static final int MEDIA_HMI_SETTING_LIST_ADAPTER_ON_CLICK_ADAPTER_POS
            = MEDIA_HMI_HEADER_ID_START + 494;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_PL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 495;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_CLICK_CRNT_PL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 496;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_TRK_CHNG
            = MEDIA_HMI_HEADER_ID_START + 497;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_NOTIFY_DEV_CONN_DEV_STATUS_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 498;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 499;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_COVER_ART_PATH
            = MEDIA_HMI_HEADER_ID_START + 500;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_VIEW_CRNT_SRC_SRC_STATUS_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 501;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_VIEW_FILE_ERR_TYPE
            = MEDIA_HMI_HEADER_ID_START + 502;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_TRK_INFO_CRNT_SRC_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 503;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_TRK_INFO_FAILED
            = MEDIA_HMI_HEADER_ID_START + 504;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_TRK_INFO_FILE_ERR_TYPE
            = MEDIA_HMI_HEADER_ID_START + 505;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_TRK_DETAILS_SONG_NAME
            = MEDIA_HMI_HEADER_ID_START + 506;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_TRK_DETAILS_ARTIST_ALBUM_NAME
            = MEDIA_HMI_HEADER_ID_START + 507;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_TITLE_NAME
            = MEDIA_HMI_HEADER_ID_START + 508;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_TITLE_NAME_CRNT_TRK
            = MEDIA_HMI_HEADER_ID_START + 509;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_PROGRESS
            = MEDIA_HMI_HEADER_ID_START + 510;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_SET_PROGRESS_BAR_LAYOUT
            = MEDIA_HMI_HEADER_ID_START + 511;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_ALBUM_ART
            = MEDIA_HMI_HEADER_ID_START + 512;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_ALBUM_ART_EXCEP
            = MEDIA_HMI_HEADER_ID_START + 513;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_FILE_ERR_STATUS_CRNT_STATUS
            = MEDIA_HMI_HEADER_ID_START + 514;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_STATUS_MSG_SRC_STATUS_SRC_TYPE_CONN_STATUS_DEV_TYPE
            = MEDIA_HMI_HEADER_ID_START + 515;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_STATUS_MSG
            = MEDIA_HMI_HEADER_ID_START + 516;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_ARTIST_AND_ALBUM_NAME_ARTIST
            = MEDIA_HMI_HEADER_ID_START + 517;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_ARTIST_AND_ALBUM_NAME_ALBUM
            = MEDIA_HMI_HEADER_ID_START + 518;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_ARTIST_AND_ALBUM_NAME_ARTISTALBUM
            = MEDIA_HMI_HEADER_ID_START + 519;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_FILE_ERR
            = MEDIA_HMI_HEADER_ID_START + 520;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 521;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 522;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_HANDLE_SRC_CHNG_ACTIVE_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 523;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_GET_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 524;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 525;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_LOAD_SRC_PAGE
            = MEDIA_HMI_HEADER_ID_START + 526;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_LOAD_SRC_PAGE
            = MEDIA_HMI_HEADER_ID_START + 527;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_HANDLE_DEV_CONN_DEV_TYPE_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 528;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_HANDLE_DEV_CONNECT
            = MEDIA_HMI_HEADER_ID_START + 529;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_RESET_SRC_ITM_BG
            = MEDIA_HMI_HEADER_ID_START + 530;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ON_SRC_CHNG_INVOKE_PROJ
            = MEDIA_HMI_HEADER_ID_START + 531;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ON_SRC_CHNG_CRNT_SRC_SELECTD_SRC
            = MEDIA_HMI_HEADER_ID_START + 532;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_ON_WIDGET_SOURCE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 533;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_UPDATE_PYING_TAB
            = MEDIA_HMI_HEADER_ID_START + 534;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_RESET_SRC_ITM_FOR_PROJ_TYPE_SRC
            = MEDIA_HMI_HEADER_ID_START + 535;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_ADDED_FAILED_RESET_SRC_ITM_FOR_PROJ
            = MEDIA_HMI_HEADER_ID_START + 536;
    public static final int MEDIA_HMI_SHORTCUT_FRAG_MEDIA_NOT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 537;
    public static final int MEDIA_HMI_SHORTCUT_FRAG_ADDED_FAILED_ON_MEDIA_INITIALIZE
            = MEDIA_HMI_HEADER_ID_START + 538;
    public static final int MEDIA_HMI_SHORTCUT_SELECTION_FRAG_GET_RESOURCE_ICON
            = MEDIA_HMI_HEADER_ID_START + 539;
    public static final int MEDIA_HMI_REAR_CAMERA_STATE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 540;
    public static final int MEDIA_HMI_POPUP_MGR_POPUP_DTLS
            = MEDIA_HMI_HEADER_ID_START + 541;
    public static final int MEDIA_HMI_POPUP_MGR_POPUP_NOT_FOUND
            = MEDIA_HMI_HEADER_ID_START + 542;
    public static final int MEDIA_HMI_POPUP_MGR_POPUP_DATA_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 543;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_POPUP_INFO
            = MEDIA_HMI_HEADER_ID_START + 544;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_TYPE_NOT_FOUND
            = MEDIA_HMI_HEADER_ID_START + 545;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_REG_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 546;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_VOL_INVALD_INPUT
            = MEDIA_HMI_HEADER_ID_START + 547;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_UPDATE_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 548;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_UPDATE_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 549;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_INVALD_INPUT
            = MEDIA_HMI_HEADER_ID_START + 550;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_REG_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 551;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_INVALD_INPUT
            = MEDIA_HMI_HEADER_ID_START + 552;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_TWO_BTN_POPUP_INFO
            = MEDIA_HMI_HEADER_ID_START + 553;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_TWO_BUTTON_REG_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 554;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_TWO_BUTTON_INVALD_INPUT
            = MEDIA_HMI_HEADER_ID_START + 555;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_POPUP_INFO
            = MEDIA_HMI_HEADER_ID_START + 556;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_RESULT
            = MEDIA_HMI_HEADER_ID_START + 557;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_UPDATE_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 558;
    public static final int MEDIA_HMI_POPUP_MGR_RECEIPT_NUM
            = MEDIA_HMI_HEADER_ID_START + 559;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_ONE_BTN_REG_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 560;
    public static final int MEDIA_HMI_POPUP_MGR_HIDE_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 561;
    public static final int MEDIA_HMI_POPUP_MGR_HIDE_INVALID_ID
            = MEDIA_HMI_HEADER_ID_START + 562;
    public static final int MEDIA_HMI_POPUP_MGR_ACTION
            = MEDIA_HMI_HEADER_ID_START + 563;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN
            = MEDIA_HMI_HEADER_ID_START + 564;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN1
            = MEDIA_HMI_HEADER_ID_START + 565;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN2
            = MEDIA_HMI_HEADER_ID_START + 566;
    public static final int MEDIA_HMI_POPUP_MGR_DEFAULT
            = MEDIA_HMI_HEADER_ID_START + 567;
    public static final int MEDIA_HMI_POPUP_MGR_POPUP_ID_INVALD
            = MEDIA_HMI_HEADER_ID_START + 568;
    public static final int MEDIA_HMI_POPUP_MGR_REG_POPUP_RECEIPT_NO
            = MEDIA_HMI_HEADER_ID_START + 569;
    public static final int MEDIA_HMI_POPUP_MGR_REG_POPUP_DTLS_POPUP_INFO
            = MEDIA_HMI_HEADER_ID_START + 570;
    public static final int MEDIA_HMI_POPUP_MGR_REG_POPUP_INVALD_INPUT
            = MEDIA_HMI_HEADER_ID_START + 571;
    public static final int MEDIA_HMI_POPUP_MGR_UNREG_POPUP_DTLS
            = MEDIA_HMI_HEADER_ID_START + 572;
    public static final int MEDIA_HMI_POPUP_MGR_UNREG_POPUP_SUCCESS
            = MEDIA_HMI_HEADER_ID_START + 573;
    public static final int MEDIA_HMI_POPUP_MGR_UNREG_POPUP_FAIL
            = MEDIA_HMI_HEADER_ID_START + 574;
    public static final int MEDIA_HMI_POPUP_MGR_POPUP_VISIBLE_CHECK
            = MEDIA_HMI_HEADER_ID_START + 575;
    public static final int MEDIA_HMI_VOLUME_CHANGE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 576;
    public static final int MEDIA_HMI_SHORTCUT_SELECTION_FRAG_SWITCH_SOURCE
            = MEDIA_HMI_HEADER_ID_START + 577;
    public static final int MEDIA_HMI_SHORTCUT_SELECTION_FRAG_IS_PROJECTION
            = MEDIA_HMI_HEADER_ID_START + 578;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_DROP_SHADOW_SHADW_BULDR_NULL
            = MEDIA_HMI_HEADER_ID_START + 579;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_DRAG_ENDED_FAV_SHADW_BULDR_NULL
            = MEDIA_HMI_HEADER_ID_START + 580;
    public static final int MEDIA_HMI_CURRENT_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 585;
    public static final int MEDIA_HMI_GET_PAGE_TAB_STATUS
            = MEDIA_HMI_HEADER_ID_START + 586;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_LONG_PRESS_DURATION
            = MEDIA_HMI_HEADER_ID_START + 587;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_SKIP
            = MEDIA_HMI_HEADER_ID_START + 588;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_SEEK_STOP
            = MEDIA_HMI_HEADER_ID_START + 589;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_NOTIFY_TRK_CHNG_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 590;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_PROGRESS_CHNGD_SEEK_TIME
            = MEDIA_HMI_HEADER_ID_START + 591;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_STOP_TRKING_TOUCH_JUMP_TO_POSITION
            = MEDIA_HMI_HEADER_ID_START + 592;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 593;
    public static final int MEDIA_HMI_TRK_LIST_DO_IN_BCKGRND
            = MEDIA_HMI_HEADER_ID_START + 594;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_NTFY_TRK_LIST_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 595;

    /**
     * Variable to represent the parameters of onKeyCB in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_KEY_CB
            = MEDIA_HMI_HEADER_ID_START + 596;

    /**
     * Variable to represent key browse enter in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_TUNE_BROWSE
            = MEDIA_HMI_HEADER_ID_START + 597;

    /**
     * Variable to represent the parameters of manageTuneKnobScroll in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_TUNE_KNOB_SCROLL
            = MEDIA_HMI_HEADER_ID_START + 598;

    /**
     * Variable to represent extended service connected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_CONNECTED
            = MEDIA_HMI_HEADER_ID_START + 599;

    /**
     * Variable to represent extended service disconnected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_EXTND_SRV_DISCONNECTED
            = MEDIA_HMI_HEADER_ID_START + 600;

    /**
     * Variable to represent hmi external key service connected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_HMI_EXT_KEY_SERVICE_CONNECTED
            = MEDIA_HMI_HEADER_ID_START + 601;

    /**
     * Variable to represent hmi external key service disconnected in ExternalInputKeyServiceManager.
     */
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_HMI_EXT_KEY_SERVICE_DISCONNECTED
            = MEDIA_HMI_HEADER_ID_START + 602;


    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_SET_SAME_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 603;

    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_SAME_REQUEST
            = MEDIA_HMI_HEADER_ID_START + 604;
    public static final int MEDIA_HMI_MEDIA_FRAG_SHOW_PROGRESS_BAR_SHOWN
            = MEDIA_HMI_HEADER_ID_START + 605;
    public static final int MEDIA_HMI_MEDIA_FRAG_SHOW_PROGRESS_BAR_HIDE
            = MEDIA_HMI_HEADER_ID_START + 606;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_SHOW_PROGRESS_BAR_SHOWN
            = MEDIA_HMI_HEADER_ID_START + 607;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_SHOW_PROGRESS_BAR_HIDE
            = MEDIA_HMI_HEADER_ID_START + 608;
    public static final int MEDIA_HMI_SERVC_IF_GET_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 609;
    public static final int MEDIA_HMI_SERVC_IF_GET_CRNT_SRC_STATE
            = MEDIA_HMI_HEADER_ID_START + 610;
    public static final int MEDIA_HMI_SERVC_IF_GET_CRNT_PLAY_STAT
            = MEDIA_HMI_HEADER_ID_START + 611;
    public static final int MEDIA_HMI_SERVC_IF_GET_CNCTN_STAT
            = MEDIA_HMI_HEADER_ID_START + 612;
    public static final int MEDIA_HMI_SERVC_IF_GET_RPT_STAT
            = MEDIA_HMI_HEADER_ID_START + 613;
    public static final int MEDIA_HMI_SERVC_IF_GET_SHUFFLE_STAT
            = MEDIA_HMI_HEADER_ID_START + 614;
    public static final int MEDIA_HMI_SERVC_IF_GET_INDX_STAT
            = MEDIA_HMI_HEADER_ID_START + 615;
    public static final int MEDIA_HMI_SERVC_IF_GET_VHCL_CONF
            = MEDIA_HMI_HEADER_ID_START + 616;
    public static final int MEDIA_HMI_SERVC_IF_SWTCH_SRC
            = MEDIA_HMI_HEADER_ID_START + 617;
    public static final int MEDIA_HMI_SERVC_IF_PLAY
            = MEDIA_HMI_HEADER_ID_START + 618;
    public static final int MEDIA_HMI_SERVC_IF_PAUSE
            = MEDIA_HMI_HEADER_ID_START + 619;
    public static final int MEDIA_HMI_SERVC_IF_SKIP
            = MEDIA_HMI_HEADER_ID_START + 620;
    public static final int MEDIA_HMI_SERVC_IF_JUMP_TO_POS
            = MEDIA_HMI_HEADER_ID_START + 621;
    public static final int MEDIA_HMI_SERVC_IF_SET_RPT_STAT
            = MEDIA_HMI_HEADER_ID_START + 622;
    public static final int MEDIA_HMI_SERVC_IF_SET_SHUFFLE_STAT
            = MEDIA_HMI_HEADER_ID_START + 623;
    public static final int MEDIA_HMI_SERVC_IF_GET_ALBM_ART
            = MEDIA_HMI_HEADER_ID_START + 624;
    public static final int MEDIA_HMI_SERVC_IF_GET_CRNT_TRACK_INFO
            = MEDIA_HMI_HEADER_ID_START + 625;
    public static final int MEDIA_HMI_SERVC_IF_GET_ERR_STAT
            = MEDIA_HMI_HEADER_ID_START + 626;
    public static final int MEDIA_HMI_SERVC_IF_GET_SRC_ITEMS
            = MEDIA_HMI_HEADER_ID_START + 627;
    public static final int MEDIA_HMI_SERVC_IF_SEEK_MEDIA
            = MEDIA_HMI_HEADER_ID_START + 628;
    public static final int MEDIA_HMI_SERVC_IF_GET_FAV_SRCS
            = MEDIA_HMI_HEADER_ID_START + 629;
    public static final int MEDIA_HMI_SERVC_IF_SET_FAV_SRCS
            = MEDIA_HMI_HEADER_ID_START + 630;
    public static final int MEDIA_HMI_SERVC_IF_GET_MEDIA_INIT_DATA
            = MEDIA_HMI_HEADER_ID_START + 631;
    public static final int MEDIA_HMI_SERVC_IF_GET_CATEGRY_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 632;
    public static final int MEDIA_HMI_SERVC_IF_GET_FOLDER_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 633;
    public static final int MEDIA_HMI_SERVC_IF_GET_CRNT_TRACK_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 634;
    public static final int MEDIA_HMI_SERVC_IF_GET_CATEGRY_LIST_ITEMS
            = MEDIA_HMI_HEADER_ID_START + 635;
    public static final int MEDIA_HMI_SERVC_IF_GET_FOLDER_ITEMS
            = MEDIA_HMI_HEADER_ID_START + 636;
    public static final int MEDIA_HMI_SERVC_IF_GET_CURNT_TRACK_LIST_ITEMS
            = MEDIA_HMI_HEADER_ID_START + 637;
    public static final int MEDIA_HMI_SERVC_IF_PLAY_USING_CONTEXT
            = MEDIA_HMI_HEADER_ID_START + 638;
    public static final int MEDIA_HMI_SERVC_IF_EXIT_BROWSE
            = MEDIA_HMI_HEADER_ID_START + 639;
    public static final int MEDIA_HMI_SERVC_IF_EXIT_LIST
            = MEDIA_HMI_HEADER_ID_START + 640;
    public static final int MEDIA_HMI_SERVC_IF_GET_SEARCH_ITEM_SIZE
            = MEDIA_HMI_HEADER_ID_START + 641;
    public static final int MEDIA_HMI_SERVC_IF_GET_SEARCH_CHARA_CANDIDATE
            = MEDIA_HMI_HEADER_ID_START + 642;
    public static final int MEDIA_HMI_SERVC_IF_GET_AVAIL_ABC_CHARS
            = MEDIA_HMI_HEADER_ID_START + 643;
    public static final int MEDIA_HMI_SERVC_IF_PLAY_CNFRM_TONE
            = MEDIA_HMI_HEADER_ID_START + 644;
    public static final int MEDIA_HMI_SERVC_IF_SHOW_PRJCTN
            = MEDIA_HMI_HEADER_ID_START + 645;
    public static final int MEDIA_HMI_SERVC_IF_GET_PRJCTN_STAT
            = MEDIA_HMI_HEADER_ID_START + 646;
    public static final int MEDIA_HMI_SERVC_IF_SLCT_ROOT_FLDR_ITEM
            = MEDIA_HMI_HEADER_ID_START + 647;
    public static final int MEDIA_HMI_SERVC_IF_GET_ROOT_FLDR_LIST_SIZE
            = MEDIA_HMI_HEADER_ID_START + 648;
    public static final int MEDIA_HMI_SERVC_IF_IS_CURNT_PLAY_LIST
            = MEDIA_HMI_HEADER_ID_START + 649;
    public static final int MEDIA_HMI_SERVC_IF_GET_SHORT_CUTS
            = MEDIA_HMI_HEADER_ID_START + 650;
    public static final int MEDIA_HMI_SERVC_IF_RMV_SHORT_CUT
            = MEDIA_HMI_HEADER_ID_START + 651;
    public static final int MEDIA_HMI_SERVC_IF_ADD_SHORT_CUT
            = MEDIA_HMI_HEADER_ID_START + 652;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_TABSTATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 653;
    public static final int MEDIA_HMI_PROJECTION_SOURCE_ACTIVE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 654;
    public static final int MEDIA_HMI_MAIN_ACT_SHOW_PROGRESS_BAR_VISIBILITY
            = MEDIA_HMI_HEADER_ID_START + 655;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_SWITCH_PAGE_ID
            = MEDIA_HMI_HEADER_ID_START + 656;
    public static final int MEDIA_HMI_SERVC_IF_SHOW_PROJECTION
            = MEDIA_HMI_HEADER_ID_START + 657;
    public static final int MEDIA_HMI_VOL_POPUP_SET_VOLUME_RANGE
            = MEDIA_HMI_HEADER_ID_START + 658;
    public static final int MEDIA_HMI_SHOW_VOL_POPUP
            = MEDIA_HMI_HEADER_ID_START + 659;
    public static final int MEDIA_HMI_VOL_POPUP_SHOW_EXP_VOLUME_POPUP
            = MEDIA_HMI_HEADER_ID_START + 660;
    public static final int MEDIA_HMI_VOL_POPUP_ON_STOP
            = MEDIA_HMI_HEADER_ID_START + 661;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_REMOVE
            = MEDIA_HMI_HEADER_ID_START + 662;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_ADD
            = MEDIA_HMI_HEADER_ID_START + 663;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_ISMUTE
            = MEDIA_HMI_HEADER_ID_START + 664;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_CURRENT_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 665;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_TOP_ACTIVITY
            = MEDIA_HMI_HEADER_ID_START + 666;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_CALL_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 667;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_WIDGET
            = MEDIA_HMI_HEADER_ID_START + 668;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_LOUDNESS_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 669;
    public static final int MEDIA_HMI_LOUDNESS_FRAGMENT_ID
            = MEDIA_HMI_HEADER_ID_START + 670;
    public static final int MEDIA_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE
            = MEDIA_HMI_HEADER_ID_START + 671;
    public static final int MEDIA_HMI_LOUDNESS_VALUE
            = MEDIA_HMI_HEADER_ID_START + 672;
    public static final int MEDIA_HMI_LOUDNESS_SETTING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 673;
    public static final int MEDIA_HMI_LOUDNESS_EVENT_NOT_HANDLE
            = MEDIA_HMI_HEADER_ID_START + 674;
    public static final int MEDIA_HMI_LOUDNESS_FRAGMENT_NOT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 675;
    public static final int MEDIA_HMI_LOUDNESS_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 676;
    public static final int MEDIA_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 677;
    public static final int MEDIA_HMI_VOLUME_ADJUST_CURRENT_PROGRESS
            = MEDIA_HMI_HEADER_ID_START + 678;
    public static final int MEDIA_HMI_VOLUME_ADJUST_TOUCHED
            = MEDIA_HMI_HEADER_ID_START + 679;
    public static final int MEDIA_HMI_VOLUME_ADJUST_RELEASED
            = MEDIA_HMI_HEADER_ID_START + 680;
    public static final int MEDIA_HMI_VOLUME_ADJUST_NOT_HANDLE
            = MEDIA_HMI_HEADER_ID_START + 681;
    public static final int MEDIA_HMI_VOLUME_ADJUST_EQUALIZER_VALUE
            = MEDIA_HMI_HEADER_ID_START + 682;
    public static final int MEDIA_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 683;
    public static final int MEDIA_HMI_INVALID_BUTTON_ACTION
            = MEDIA_HMI_HEADER_ID_START + 684;
    public static final int MEDIA_HMI_VOLUME_GROUP_VR
            = MEDIA_HMI_HEADER_ID_START + 685;
    public static final int MEDIA_HMI_VOLUME_GROUP_PHONE
            = MEDIA_HMI_HEADER_ID_START + 686;
    public static final int MEDIA_HMI_VOLUME_GROUP_ENTERTAINMENT
            = MEDIA_HMI_HEADER_ID_START + 687;
    public static final int MEDIA_HMI_VOLUME_GROUP_NAVIGATION
            = MEDIA_HMI_HEADER_ID_START + 688;
    public static final int MEDIA_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID
            = MEDIA_HMI_HEADER_ID_START + 689;
    public static final int MEDIA_HMI_UPDATE_TEXT_INVALID_ID
            = MEDIA_HMI_HEADER_ID_START + 690;
    public static final int MEDIA_HMI_UPDATE_TEXT_PROGRESS_ID
            = MEDIA_HMI_HEADER_ID_START + 691;
    public static final int MEDIA_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED
            = MEDIA_HMI_HEADER_ID_START + 692;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_DISABLED_VIEW
            = MEDIA_HMI_HEADER_ID_START + 693;
    public static final int MEDIA_HMI_APP_DRAWER_ENABLE_APP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 694;
    public static final int MEDIA_HMI_APP_DRAWER_DISABLE_APP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 695;
    public static final int MEDIA_HMI_SOURCE_SWITCH_SOURCE_TYPE
            = MEDIA_HMI_HEADER_ID_START + 696;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 697;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 698;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 699;
    public static final int MEDIA_HMI_MEDIA_FRAG_SHOW_HIDE_MEDIA_TAB
            = MEDIA_HMI_HEADER_ID_START + 700;
    public static final int MEDIA_HMI_MEDIA_FRAG_SWITCH_TAB
            = MEDIA_HMI_HEADER_ID_START + 701;
    public static final int MEDIA_HMI_MEDIA_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_INVOKED
            = MEDIA_HMI_HEADER_ID_START + 702;
    public static final int MEDIA_HMI_MEDIA_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_COMPLETED
            = MEDIA_HMI_HEADER_ID_START + 703;
    public static final int MEDIA_HIM_MEDIA_FRAG_ON_MEDIA_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 704;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_MEDIA_BIND_SUCCESS
            = MEDIA_HMI_HEADER_ID_START + 705;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_MEDIA_UNBIND
            = MEDIA_HMI_HEADER_ID_START + 706;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_RADIO_BIND_SUCCESS
            = MEDIA_HMI_HEADER_ID_START + 707;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_RADIO_UNBIND
            = MEDIA_HMI_HEADER_ID_START + 708;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_EXT_SRV_MGR_BIND_SUCCESS
            = MEDIA_HMI_HEADER_ID_START + 709;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_EXT_SRV_MGR_UNBIND
            = MEDIA_HMI_HEADER_ID_START + 710;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_IS_SERVICE_READY
            = MEDIA_HMI_HEADER_ID_START + 711;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_MEDIA_SERVICE_UNBIND
            = MEDIA_HMI_HEADER_ID_START + 712;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_RADIO_SERVICE_UNBIND
            = MEDIA_HMI_HEADER_ID_START + 713;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_KEYBOARD_VIS_STATUS
            = MEDIA_HMI_HEADER_ID_START + 714;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_ON_RCV_ACTION
            = MEDIA_HMI_HEADER_ID_START + 715;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_WIDGET
            = MEDIA_HMI_HEADER_ID_START + 716;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BNDLE
            = MEDIA_HMI_HEADER_ID_START + 717;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BNDLE_SHW_PRCTN
            = MEDIA_HMI_HEADER_ID_START + 718;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BNDLE_START_ACTIVITY
            = MEDIA_HMI_HEADER_ID_START + 719;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_HMI_EXTRA
            = MEDIA_HMI_HEADER_ID_START + 720;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_HMI_EXTRA_SCREEN_ID
            = MEDIA_HMI_HEADER_ID_START + 721;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_HMI_EXTRA_PHN_ACTV
            = MEDIA_HMI_HEADER_ID_START + 722;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_ON_RCV_INTENT_NULL
            = MEDIA_HMI_HEADER_ID_START + 723;
    public static final int MEDIA_HMI_SERVC_IF_GET_SRC_ITEMS_MARKET_AREA
            = MEDIA_HMI_HEADER_ID_START + 724;
    public static final int MEDIA_HMI_SERVC_IF_GET_SRC_ITEMS_USB_PRESENCE
            = MEDIA_HMI_HEADER_ID_START + 725;
    public static final int MEDIA_HMI_SERVC_IF_GET_SRC_ITEMS_AUX_PRESENCE
            = MEDIA_HMI_HEADER_ID_START + 726;
    public static final int MEDIA_HMI_SERVC_IF_GET_SRC_ITEMS_SOURCE_LIST
            = MEDIA_HMI_HEADER_ID_START + 727;
    public static final int MEDIA_HMI_SERVC_IF_GET_FAV_SRCS_MARKET_AREA
            = MEDIA_HMI_HEADER_ID_START + 728;
    public static final int MEDIA_HMI_SERVC_IF_GET_FAV_SRCS_FAV_LIST
            = MEDIA_HMI_HEADER_ID_START + 729;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_SHOW
            = MEDIA_HMI_HEADER_ID_START + 730;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 731;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_INIT
            = MEDIA_HMI_HEADER_ID_START + 732;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_UPDATE_FOR
            = MEDIA_HMI_HEADER_ID_START + 733;
    public static final int MEDIA_HMI_SRC_RESET_SOURCE_ITEM_PROJ
            = MEDIA_HMI_HEADER_ID_START + 734;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_NOTIFY_PL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 735;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_PLAYSTATUS
            = MEDIA_HMI_HEADER_ID_START + 736;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_CREATE
            = MEDIA_HMI_HEADER_ID_START + 737;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_PLAY_STATUS
            = MEDIA_HMI_HEADER_ID_START + 738;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_DEVICE_CONNECTION
            = MEDIA_HMI_HEADER_ID_START + 739;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_TRACK_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 740;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_SOURCE_STATE
            = MEDIA_HMI_HEADER_ID_START + 741;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 742;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDX_PRG_POPUP
            = MEDIA_HMI_HEADER_ID_START + 743;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 744;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PLAY_CONTROLS
            = MEDIA_HMI_HEADER_ID_START + 745;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_INDX_OBJ
            = MEDIA_HMI_HEADER_ID_START + 746;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PROGRESS_BAR
            = MEDIA_HMI_HEADER_ID_START + 747;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_CLEAR_PROGRESSBAR
            = MEDIA_HMI_HEADER_ID_START + 748;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_NOT_UPDATED_IN_TRACKS
            = MEDIA_HMI_HEADER_ID_START + 749;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_PROGRESS_UPDATE
            = MEDIA_HMI_HEADER_ID_START + 750;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_PROGRESS_UPDATE_ABC_INDEX
            = MEDIA_HMI_HEADER_ID_START + 751;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_INDEX
            = MEDIA_HMI_HEADER_ID_START + 752;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_START
            = MEDIA_HMI_HEADER_ID_START + 753;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_END
            = MEDIA_HMI_HEADER_ID_START + 754;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_COMPLETE
            = MEDIA_HMI_HEADER_ID_START + 755;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_PROGRESS
            = MEDIA_HMI_HEADER_ID_START + 756;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_WAIT_THREAD
            = MEDIA_HMI_HEADER_ID_START + 757;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_WAIT_THREAD_EXCEPTION
            = MEDIA_HMI_HEADER_ID_START + 758;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_NOTIFY_THREAD
            = MEDIA_HMI_HEADER_ID_START + 759;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ABC_SEARCH_INDEX
            = MEDIA_HMI_HEADER_ID_START + 760;
    public static final int MEDIA_LIVE_MODEL_GET_RESOURCE_ICON
            = MEDIA_HMI_HEADER_ID_START + 761;
    public static final int MEDIA_LIVE_MODEL_INIT_STATUS_BAR
            = MEDIA_HMI_HEADER_ID_START + 762;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_SOURCE_INFO
            = MEDIA_HMI_HEADER_ID_START + 763;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_POST_HANDLER
            = MEDIA_HMI_HEADER_ID_START + 764;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_SUPPORTED
            = MEDIA_HMI_HEADER_ID_START + 765;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_SOURCE_INFO_TRACK_NULL
            = MEDIA_HMI_HEADER_ID_START + 766;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_PHONE_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 767;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_STATE_INFO_NULL
            = MEDIA_HMI_HEADER_ID_START + 768;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_INIT
            = MEDIA_HMI_HEADER_ID_START + 769;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_SET_VOL_RANGE
            = MEDIA_HMI_HEADER_ID_START + 770;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_READING_ERR_ON_POPUP_TIMEOUT_ID
            = MEDIA_HMI_HEADER_ID_START + 771;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_READING_ERR_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 772;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_PAUSE
            = MEDIA_HMI_HEADER_ID_START + 773;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 774;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_NOTIFY_FILE_ERR
            = MEDIA_HMI_HEADER_ID_START + 775;
    public static final int MEDIA_HMI_METADATA_FRAG_SET_CURRENT_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 776;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_TITLE_NAME_GET_ALBUM_SONG_NAME
            = MEDIA_HMI_HEADER_ID_START + 777;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_IS_DEFAULT
            = MEDIA_HMI_HEADER_ID_START + 778;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_UPDATE_FILE_ERROR_NOT_SUPPORT
            = MEDIA_HMI_HEADER_ID_START + 779;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDATE_UPDATE_FILE_ERROR_READING
            = MEDIA_HMI_HEADER_ID_START + 780;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_BROWSE_ENTER
            = MEDIA_HMI_HEADER_ID_START + 781;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_RUNNABLE_SEEK_START
            = MEDIA_HMI_HEADER_ID_START + 782;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_VISIBILITY
            = MEDIA_HMI_HEADER_ID_START + 783;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_CHECK_PROGRESS_BAR_AVAILABILITY
            = MEDIA_HMI_HEADER_ID_START + 784;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_UPDT_ALL_FRAG_VIEW
            = MEDIA_HMI_HEADER_ID_START + 785;
    public static final int MEDIA_HMI_PLYING_FRAG_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 786;
    public static final int MEDIA_HMI_SRC_FRAG_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 787;
    public static final int MEDIA_HMI_SRC_FRAG_IS_NOT_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 788;
    public static final int MEDIA_HMI_PLYING_FRAG_IS_NOT_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 789;
    public static final int MEDIA_HMI_BROWSE_FRAG_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 790;
    public static final int MEDIA_HMI_BROWSE_FRAG_IS_NOT_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 791;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 792;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_UPDT_FRAG_VIEW_NOT_HANDLE
            = MEDIA_HMI_HEADER_ID_START + 793;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_UPDT_FRAG_VIEW_FRAG_INDEX
            = MEDIA_HMI_HEADER_ID_START + 794;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 795;
    public static final int MEDIA_HMI_SETTINGS_FRAG_IS_NOT_ADDED_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 796;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ONCREATE
            = MEDIA_HMI_HEADER_ID_START + 797;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_SELECTED_SOURCE
            = MEDIA_HMI_HEADER_ID_START + 798;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_PROJECTION_DEVICE
            = MEDIA_HMI_HEADER_ID_START + 799;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_FAV_BTN_STYLE
            = MEDIA_HMI_HEADER_ID_START + 800;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_LOAD_SRC_PAGE_CONTENT
            = MEDIA_HMI_HEADER_ID_START + 801;
    public static final int MEDIA_HMI_PLYING_FRAG_SWITCH_TO_SOURCE_TAB
            = MEDIA_HMI_HEADER_ID_START + 802;
    public static final int MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_TAB_STATE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 803;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_PL_TAB
            = MEDIA_HMI_HEADER_ID_START + 804;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 805;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_NOTIFY_SRC_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 806;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_NOTIFY_DEVICE_CONNECTION
            = MEDIA_HMI_HEADER_ID_START + 807;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_REARRANGE_FAV_BAR
            = MEDIA_HMI_HEADER_ID_START + 808;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_TUNE_KNOB_SCROLLED_LEFT
            = MEDIA_HMI_HEADER_ID_START + 809;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_TUNE_KNOB_SCROLLED_RIGHT
            = MEDIA_HMI_HEADER_ID_START + 810;
    public static final int MEDIA_HMI_SRC_FRAG_ON_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 811;
    public static final int MEDIA_HMI_SRC_FRAG_ON_PAGE_UNSELECTED
            = MEDIA_HMI_HEADER_ID_START + 812;
    public static final int MEDIA_HMI_SRC_FRAG_ADD_SOURCE_SELECTION_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 813;
    public static final int MEDIA_HMI_SRC_FRAG_SWITCH_TAB
            = MEDIA_HMI_HEADER_ID_START + 814;
    public static final int MEDIA_HMI_SRC_FRAG_UPDATE_PLAYING_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 815;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_PAGE_SWIPE_INITIATED
            = MEDIA_HMI_HEADER_ID_START + 816;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_PAGE_UNSELECTED
            = MEDIA_HMI_HEADER_ID_START + 817;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_TAB_STATE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 818;
    public static final int MEDIA_HMI_PLYING_FRAG_NOTIFY_SOURCE_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 819;
    public static final int MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 820;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 821;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 822;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_DEVICE_CONNECTION
            = MEDIA_HMI_HEADER_ID_START + 823;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_FILE_ERROR
            = MEDIA_HMI_HEADER_ID_START + 824;
    public static final int MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 825;
    public static final int MEDIA_HMI_PLYING_FRAG_UPDATE_BROWSE_TAB_VISIBILITY
            = MEDIA_HMI_HEADER_ID_START + 826;
    public static final int MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_TAB_NAME
            = MEDIA_HMI_HEADER_ID_START + 827;
    public static final int MEDIA_HMI_PLYING_FRAG_LOAD_FAV_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 828;
    public static final int MEDIA_HMI_PLYING_FRAG_LOAD_RADIO_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 829;
    public static final int MEDIA_HMI_PLYING_FRAG_LOAD_PLAY_CONTROL_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 830;
    public static final int MEDIA_HMI_PLYING_FRAG_LOAD_METADATA_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 831;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_PAGE_UNSELECTED
            = MEDIA_HMI_HEADER_ID_START + 832;
    public static final int MEDIA_HMI_BROWSE_FRAG_SHOW_INDEXING_PROGRESS_POPUP
            = MEDIA_HMI_HEADER_ID_START + 833;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_TAB_STATE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 834;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_PAGE_SWIPE_INITIALED
            = MEDIA_HMI_HEADER_ID_START + 835;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 836;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_WAVE_BAND_CHNGD
            = MEDIA_HMI_HEADER_ID_START + 837;
    public static final int MEDIA_HMI_BROWSE_FRAG_SWITCH_TAB
            = MEDIA_HMI_HEADER_ID_START + 838;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 839;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_PAGE_UNSELECTED
            = MEDIA_HMI_HEADER_ID_START + 840;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SRC_STATE_CHNG
            = MEDIA_HMI_HEADER_ID_START + 841;
    public static final int MEDIA_HMI_SETTINGS_FRAG_SWITCH_TAB
            = MEDIA_HMI_HEADER_ID_START + 842;
    public static final int MEDIA_HMI_SRC_FRAG_ON_TAB_CLICKED
            = MEDIA_HMI_HEADER_ID_START + 843;
    public static final int MEDIA_HMI_SRC_FRAG_ON_TAB_STATE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 844;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_TAB_CLICKED
            = MEDIA_HMI_HEADER_ID_START + 845;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_TAB_CLICKED
            = MEDIA_HMI_HEADER_ID_START + 846;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_TAB_STATE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 847;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_EMPTY_SOURCE_LIST
            = MEDIA_HMI_HEADER_ID_START + 848;
    public static final int MEDIA_HMI_SHORTCUT_REMOVED
            = MEDIA_HMI_HEADER_ID_START + 849;
    public static final int MEDIA_HMI_SHORTCUT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 850;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_HANDLE_EXTRA_STATUS_BUNDLE_CLICK
            = MEDIA_HMI_HEADER_ID_START + 851;
    public static final int MEDIA_HMI_MEDIA_FRAG_GET_CURRENT_TAB_INDEX
            = MEDIA_HMI_HEADER_ID_START + 852;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_FILE_ERR_NO_CHNG_PROGRESS_TIME
            = MEDIA_HMI_HEADER_ID_START + 853;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_CLICK_DETAILED_INFO_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 854;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_CLICK_NOT_HANDLED_ERR
            = MEDIA_HMI_HEADER_ID_START + 855;
    public static final int MEDIA_HMI_SHORTCUT_SELECTION_FRAG_SHORTCUT_CREATE_ID
            = MEDIA_HMI_HEADER_ID_START + 856;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_SELECTED_DISABLED_SHORTCUT
            = MEDIA_HMI_HEADER_ID_START + 857;
    public static final int MEDIA_HIM_SHORTCUT_SAL_FRAG_SELECTED_CANCEL_ADD_SHORTCUT
            = MEDIA_HMI_HEADER_ID_START + 858;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_DD_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 859;
    public static final int MEDIA_HMI_UPDATED_SHORTCUT
            = MEDIA_HMI_HEADER_ID_START + 860;
    public static final int MEDIA_HMI_TOGGLED_SHORTCUT
            = MEDIA_HMI_HEADER_ID_START + 861;
    public static final int MEDIA_HMI_BROWSE_FRAG_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 862;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SHOW_PROJECTION
            = MEDIA_HMI_HEADER_ID_START + 863;
    public static final int MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_BROWSE_TAB_NOT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 864;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_VIEW
            = MEDIA_HMI_HEADER_ID_START + 865;
    public static final int MEDIA_HMI_MEDIA_FRAG_TOP_ACT_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 866;
    public static final int MEDIA_HMI_NOT_VOL_POPUP_MGR_INIT
            = MEDIA_HMI_HEADER_ID_START + 867;


    /**
     * Log Id for Non Toro are defined below
     */
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_LOAD_TRK_INFO_FILE_ERR_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1000;
    public static final int MEDIA_HMI_AUX_PLAYING_FRAG_LOAD_AUX_DATA_CRNT_SRC
            = MEDIA_HMI_HEADER_ID_START + 1001;
    public static final int MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_PA_UPDT
            = MEDIA_HMI_HEADER_ID_START + 1002;
    public static final int MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW
            = MEDIA_HMI_HEADER_ID_START + 1003;
    public static final int MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 1004;
    public static final int MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_INVALD_ITM_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1005;

    public static final int MEDIA_HMI_SHUFFLE_STATUS_HANDLER
            = MEDIA_HMI_HEADER_ID_START + 867;
    public static final int MEDIA_HMI_MEDIA_FRAG_UPDATE_VIEW_PAGER
            = MEDIA_HMI_HEADER_ID_START + 868;
    public static final int MEDIA_HMI_MEDIA_FRAG_UPDATE_TAB_TITLE
            = MEDIA_HMI_HEADER_ID_START + 869;
    public static final int MEDIA_HMI_MAIN_ACT_ONCNFG_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 870;
    public static final int MEDIA_HMI_MAIN_ACT_ONCNFG_FRAG_INSTANCE_NOT_MEDIA
            = MEDIA_HMI_HEADER_ID_START + 871;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_VOL_POPUP_ATTACH_SERVICE
            = MEDIA_HMI_HEADER_ID_START + 872;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_VOL_POPUP_DETACH_SERVICE
            = MEDIA_HMI_HEADER_ID_START + 873;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_ON_DROP_DOWN_CLICK
            = MEDIA_HMI_HEADER_ID_START + 874;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_GRP_VOL_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 875;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_SHOW_VOL_POPUP
            = MEDIA_HMI_HEADER_ID_START + 876;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_SHOW_EXP_VOL_POPUP_ICON
            = MEDIA_HMI_HEADER_ID_START + 877;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_SHOW_EXP_VOL_POPUP_GROUP_VOLUME
            = MEDIA_HMI_HEADER_ID_START + 878;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_ON_STOP_ENTRY
            = MEDIA_HMI_HEADER_ID_START + 879;
    public static final int MEDIA_LIVE_MODEL_NOTIFY_EVENT
            = MEDIA_HMI_HEADER_ID_START + 880;
    public static final int MEDIA_LIVE_MODEL_VOL_CHANGE_STATE
            = MEDIA_HMI_HEADER_ID_START + 881;
    public static final int MEDIA_LIVE_MODEL_ALL_VOL_LEVEL_REQ_ID
            = MEDIA_HMI_HEADER_ID_START + 882;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_SHOW_VOL_POPUP_ICON
            = MEDIA_HMI_HEADER_ID_START + 883;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_GET_ACTIVE_GRP_ICON
            = MEDIA_HMI_HEADER_ID_START + 884;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_GET_NEW_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 885;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_HANDLE_NEXT_PREV_TOUCH_RUNNABLE_SEEK_START
            = MEDIA_HMI_HEADER_ID_START + 886;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_HANDLE_NEXT_PREV_TOUCH_LONG_PRESS_DURATION
            = MEDIA_HMI_HEADER_ID_START + 887;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_HANDLE_NEXT_PREV_TOUCH_SKIP
            = MEDIA_HMI_HEADER_ID_START + 888;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_HANDLE_NEXT_PREV_TOUCH_SEEK_STOP
            = MEDIA_HMI_HEADER_ID_START + 889;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_GET_NEXT_REPEAT_STATUS
            = MEDIA_HMI_HEADER_ID_START + 890;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_NEW_SHUFFLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 891;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_GET_CURRENT_DEV_TYPE
            = MEDIA_HMI_HEADER_ID_START + 892;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_HANDLE_IDEVICE_PLAY_PAUSE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 893;
    public static final int MEDIA_HMI_TRK_LIST_SONG_ID
            = MEDIA_HMI_HEADER_ID_START + 894;
    public static final int MEDIA_HMI_TRK_LIST_CURRENT_SONG_ID
            = MEDIA_HMI_HEADER_ID_START + 895;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_SHOW_DD_POPUP_OK_BUTTON_PRESSED
            = MEDIA_HMI_HEADER_ID_START + 896;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_POPUP_OK_BUTTON_PRESSED
            = MEDIA_HMI_HEADER_ID_START + 897;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_SHOW_DD_ON_POPUP_TIME_OUT_ID
            = MEDIA_HMI_HEADER_ID_START + 898;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_SHOW_DD_ON_BTN_SELECTED_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 899;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_SHOW_DD_POPUP_OK_BUTTON_PRESSED
            = MEDIA_HMI_HEADER_ID_START + 900;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UPDATE_FAV_CONTROLS
            = MEDIA_HMI_HEADER_ID_START + 901;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_ON_NOTIFY_DD_NOT_RESTRICTED
            = MEDIA_HMI_HEADER_ID_START + 902;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_ON_CREATE_DD_NOT_RESTRICTED
            = MEDIA_HMI_HEADER_ID_START + 903;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_DD_NOTIFY_NOT_RESTRICTED
            = MEDIA_HMI_HEADER_ID_START + 904;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_TOUCH_TOUCHED
            = MEDIA_HMI_HEADER_ID_START + 905;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_TOUCH_RELEASED
            = MEDIA_HMI_HEADER_ID_START + 906;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_TOUCH_ACTION_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 907;
    public static final int MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_FIND_BTN_ACTION_INVALD_BTN_TOUCH
            = MEDIA_HMI_HEADER_ID_START + 908;

    public static final int MEDIA_HMI_REPEAT_STATUS_HANDLER
            = MEDIA_HMI_HEADER_ID_START + 909;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPANE_BROWSE_TAB_ADDED
            = MEDIA_HMI_HEADER_ID_START + 910;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_SOURCE_POPUP_INFO
            = MEDIA_HMI_HEADER_ID_START + 911;
    public static final int MEDIA_HMI_SERVC_IF_GET_CRNT_REC_SOURCE
            = MEDIA_HMI_HEADER_ID_START + 912;
    public static final int MEDIA_HMI_SOURCE_CONN_TIME_OUT_POPUP_TIMEOUT
            = MEDIA_HMI_HEADER_ID_START + 913;
    public static final int MEDIA_HMI_SOURCE_CONN_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 914;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON1
            = MEDIA_HMI_HEADER_ID_START + 915;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON2
            = MEDIA_HMI_HEADER_ID_START + 916;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON3
            = MEDIA_HMI_HEADER_ID_START + 917;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON4
            = MEDIA_HMI_HEADER_ID_START + 918;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON5
            = MEDIA_HMI_HEADER_ID_START + 919;
    public static final int MEDIA_HMI_POPUP_MGR_HANDLE_BROADCAST_CLICK_SOURCE_POPUP_BUTTON6
            = MEDIA_HMI_HEADER_ID_START + 920;


    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_DISABLE_SEEKBAR
            = MEDIA_HMI_HEADER_ID_START + 1051;
    public static final int RADIO_CONTENT_LINEAR_LAYOUT_INDEX_OUT_EXCEPTION
            = MEDIA_HMI_HEADER_ID_START + 1052;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED
            = MEDIA_HMI_HEADER_ID_START + 1053;
    public static final int MEDIA_HMI_SERVC_IF_GET_SEARCH_ITEM_SIZE_PARAMS
            = MEDIA_HMI_HEADER_ID_START + 1054;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_HIDE_KEY
            = MEDIA_HMI_HEADER_ID_START + 1055;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_HIDE_KEY_CHNG
            = MEDIA_HMI_HEADER_ID_START + 1056;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_TEXT_CHNG_DEV_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1057;
    public static final int MEDIA_HMI_SERVC_START_OR_STOP_SEARCH
            = MEDIA_HMI_HEADER_ID_START + 1058;
    public static final int MEDIA_HMI_SERVC_TEAR_DOWN_SEARCH
            = MEDIA_HMI_HEADER_ID_START + 1059;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_LONG_CLICK_STATE_NOT_RECOGNIZED
            = MEDIA_HMI_HEADER_ID_START + 1060;
    public static final int MEDIA_HMI_BROWSE_CAT_FRAG_INVALID_CATEGORY_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1061;
    public static final int MEDIA_HMI_BRWS_PARTTN_WITH_SCRL_BR
            = MEDIA_HMI_HEADER_ID_START + 1062;
    public static final int MEDIA_HMI_BRWS_PARTTN_WITHOUT_SCRL_BR
            = MEDIA_HMI_HEADER_ID_START + 1063;
    public static final int MEDIA_HMI_MEDIA_FRAG_MULTI_PAGER_ADDED
            = MEDIA_HMI_HEADER_ID_START + 1064;
    public static final int MEDIA_HMI_BRWS_WITH_SCRL_BR
            = MEDIA_HMI_HEADER_ID_START + 1065;
    public static final int MEDIA_HMI_BRWS_WITHOUT_SCRL_BR
            = MEDIA_HMI_HEADER_ID_START + 1066;
    public static final int MEDIA_HMI_MEDIA_WIDGET_WIDTH
            = MEDIA_HMI_HEADER_ID_START + 1067;
    public static final int MEDIA_HMI_MEDIA_WIDGET_HEIGHT
            = MEDIA_HMI_HEADER_ID_START + 1068;
    public static final int MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_INTENT_EXTRA
            = MEDIA_HMI_HEADER_ID_START + 1069;
    public static final int MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_BUNDLE_NULL
            = MEDIA_HMI_HEADER_ID_START + 1070;
    public static final int MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_INTENT_NULL
            = MEDIA_HMI_HEADER_ID_START + 1071;
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_SET_EIK_SRV_BINDER_NULL
            = MEDIA_HMI_HEADER_ID_START + 1072;
    public static final int EXT_INPUT_KEY_SERVICE_MNGR_SET_EIK_SRV_BINDER_SET_BINDER
            = MEDIA_HMI_HEADER_ID_START + 1073;
    public static final int MEDIA_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_IS_NULL
            = MEDIA_HMI_HEADER_ID_START + 1074;
    public static final int MEDIA_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_SET_BINDER
            = MEDIA_HMI_HEADER_ID_START + 1075;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_EXT_SRV_MGR_NOT_NULL
            = MEDIA_HMI_HEADER_ID_START + 1076;
    public static final int MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_SET_UPDATE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1077;
    public static final int MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_SWITCH_TO_PLAY
            = MEDIA_HMI_HEADER_ID_START + 1078;
    public static final int MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_ADD_BROWSE_CAT_LAST_INDEX
            = MEDIA_HMI_HEADER_ID_START + 1079;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CREATE_UPDATE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1080;
    public static final int MEDIA_HMI_MULTIPANE_BROWSE_FRAG_ON_NOTIFY_DEV_CONNECT
            = MEDIA_HMI_HEADER_ID_START + 1081;
    public static final int MEDIA_HMI_MULTIPANE_BROWSE_FRAG_ON_NOTIFY_INDEXING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1082;
    public static final int MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_SET_UPDATE_INDEXING_COMPLETE
            = MEDIA_HMI_HEADER_ID_START + 1083;
    public static final int MEDIA_HMI_DRIVER_DISTRACTION_JUDGEMENT_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1084;
    public static final int MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPANE_VERTICAL_BROWSE_TAB_ADDED
            = MEDIA_HMI_HEADER_ID_START + 1085;
    public static final int MEDIA_HMI_MEDIA_FADE_IS_SETTING_ABSENT
            = MEDIA_HMI_HEADER_ID_START + 1086;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_RESET_TRK_VIEW
            = MEDIA_HMI_HEADER_ID_START + 1087;
    public static final int MEDIA_HMI_TRK_POP_FRAG_RESET_TRK_VIEW
            = MEDIA_HMI_HEADER_ID_START + 1088;
    public static final int MEDIA_HMI_SRC_POPUP_ON_CLICK_SHOW_PROJECTION
            = MEDIA_HMI_HEADER_ID_START + 1089;
    public static final int MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_UPDATEVIEW
            = MEDIA_HMI_HEADER_ID_START + 1090;
    public static final int MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_ONCREATEVIEW
            = MEDIA_HMI_HEADER_ID_START + 1091;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_COMMON
            = MEDIA_HMI_HEADER_ID_START + 1092;
    public static final int MEDIA_HMI_SETTING_SURROUND_AVAILABLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1093;
    public static final int MEDIA_HMI_SETTING_MODEL_SURROUND_AVAILABLE_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1094;
    /**
     * Variable to indicate rotated step size of tune knob for position up in  RadioPopupPresetPlayingFragment
     */
    public static final int RADIO_POPUP_PRESET_PAGER_PLAYING_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP
            = RADIO_HMI_HEADER_ID_START + 1089;

    /**
     * Variable to indicate rotated step size of tune knob for position down in  RadioPopupPresetPlayingFragment
     */
    public static final int RADIO_POPUP_PRESET_PAGER_PLAYING_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN
            = RADIO_HMI_HEADER_ID_START + 1090;

    /**
     * Variable to represent highlight item position in RadioPopupPresetPlayingFragment.
     */
    public static final int RADIO_POPUP_PRESET_PAGER_PLAYING_FRAGMENT_HIGHLIGHT_POSITION
            = RADIO_HMI_HEADER_ID_START + 1091;

    /**
     * Variable to represent the SirusXM LONG_PRESS of SEEK_UP in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_LONG_PRESS_SEEK_UP
            = MEDIA_HMI_HEADER_ID_START + 1093;

    /**
     * Variable to represent the SirusXM LONG_PRESS of SEEK_DOWN in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_LONG_PRESS_SEEK_DOWN
            = MEDIA_HMI_HEADER_ID_START + 1094;

    /**
     * Variable to represent the SirusXM RELEASE of SEEK in ExternalInputKeyEventListener.
     */
    public static final int EXT_INPUT_LISTENER_SEEK_RELEASE
            = MEDIA_HMI_HEADER_ID_START + 1095;

    /**
     * Variable to represent an announcement status bar during action wait.
     */
    public static final int SHOW_ANNOUNCEMENT_DURING_ACTION_WAIT = RADIO_HMI_HEADER_ID_START + 1096;

    /**
     * Variable to represent an RadioPlayBackControlFragment onTouch and event
     */
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_TOUCH_EVENT = RADIO_HMI_HEADER_ID_START + 1097;

    /**
     * Variable to represent an RadioPlayBackControlFragment cancelFastSeekHold
     */
    public static final int RADIO_CANCEL_FAST_SEEK_HOLD = RADIO_HMI_HEADER_ID_START + 1098;

    /**
     * Variable to represent an RadioPlayBackControlFragment onPrevActionCanceled
     */
    public static final int RADIO_ON_PREVIOUS_ACTION_CANCELED = RADIO_HMI_HEADER_ID_START + 1099;

    /**
     * Variable to represent an RadioPlayBackControlFragment onNextActionCanceled
     */
    public static final int RADIO_ON_NEXT_ACTION_CANCELED = RADIO_HMI_HEADER_ID_START + 1100;



    /**
     * Variable to represent mixed preset on current station change else case.
     */
    public static final int MIXED_PRESET_ON_CURRENT_STATION_CHANGE = RADIO_HMI_HEADER_ID_START + 1101;

    /**
     * Variable to represent mixed preset station info hash map cleared.
     */
    public static final int MIXED_PRESET_STATION_INFO_HASHMAP_CLEARED = RADIO_HMI_HEADER_ID_START + 1102;

    /**
     * Variable to represent mixed preset station info hash map details.
     */
    public static final int MIXED_PRESET_STATION_INFO_HASHMAP_DETAILS = RADIO_HMI_HEADER_ID_START + 1103;

    public static final int MEDIA_LIVE_MODEL_STATUSBAR_CARLIFE_UPDATE_REQUIRED
            = MEDIA_HMI_HEADER_ID_START + 1096;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_TRACK_LIST_THREAD_STATE
            = MEDIA_HMI_HEADER_ID_START + 1097;
    public static final int MEDIA_HMI_VOLUME_ADJUST_SET_VOLUME_VALUE
            = MEDIA_HMI_HEADER_ID_START + 1098;
    public static final int MEDIA_HMI_VOLUME_ADJUST_UPDATE_SETTING_VOLUME_LENGTH
            = MEDIA_HMI_HEADER_ID_START + 1099;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_INDX_STS_CHNG
            = MEDIA_HMI_HEADER_ID_START + 1100;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_NOTIFY_INDX_STS
            = MEDIA_HMI_HEADER_ID_START + 1101;
    public static final int MEDIA_HMI_BROWSE_FRAG_NOT_ADDED_ON_NOTIFY_INDX_STS_CHNG
            = MEDIA_HMI_HEADER_ID_START + 1102;
    public static final int MEDIA_HMI_SERVC_IF_PROJ_SOURCE_START
            = MEDIA_HMI_HEADER_ID_START + 1103;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_CONNECTION_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1104;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_CONNECTION_POPUP_ID
            = MEDIA_HMI_HEADER_ID_START + 1105;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_CONNECTION_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 1106;
    public static final int MEDIA_HMI_SHOW_SET_PROJ_CONNECTION_IS_ADDED
            = MEDIA_HMI_HEADER_ID_START + 1107;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SET_PROJ_FUNC_NA_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1108;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_FUNC_NA_POPUP_ID
            = MEDIA_HMI_HEADER_ID_START + 1109;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_FUNC_NA_POPUP_ID_BTN_ID
            = MEDIA_HMI_HEADER_ID_START + 1110;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_HANDLE_FUNC_NA_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1111;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_SET_AVAIL_CHARAS_TO_KB
            = MEDIA_HMI_HEADER_ID_START + 1112;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_HIDE_PROJ_CONNECTION_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1113;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_HANDLE_PROJ_CONNECTION_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1114;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_HANDLE_SOURCE_STATE_PROJ_CONNECTION_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1115;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_DISABLED_APP_LIST
            = MEDIA_HMI_HEADER_ID_START + 1116;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_ENABLED_APP_LIST
            = MEDIA_HMI_HEADER_ID_START + 1117;
    public static final int MEDIA_LIVE_MODEL_IS_PROJECTION_ACTIVE
            = MEDIA_HMI_HEADER_ID_START + 1118;
    public static final int MEDIA_LIVE_MODEL_VOLUME_GROUP
            = MEDIA_HMI_HEADER_ID_START + 1119;
    public static final int MEDIA_LIVE_MODEL_VOLUME_LEVEL
            = MEDIA_HMI_HEADER_ID_START + 1120;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MGR_UNRGSTR_ESM_BRCVR
            = MEDIA_HMI_HEADER_ID_START + 1121;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MGR_RGSTR_ESM_BRCVR
            = MEDIA_HMI_HEADER_ID_START + 1122;

    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_PROJ_HIDE_FUNC_NA_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1127;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ABC_SEARCH_STRING
            = MEDIA_HMI_HEADER_ID_START + 1128;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CREATE_VIEW_ABC_STRING
            = MEDIA_HMI_HEADER_ID_START + 1129;
    public static final int MEDIA_HMI_PLYING_FRAG_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1130;
    public static final int MEDIA_HMI_SERVC_EVN_LSR_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1131;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_NFY_EMR_CALL
            = MEDIA_HMI_HEADER_ID_START + 1132;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_NFY_EMR_CALL_OBJ
            = MEDIA_HMI_HEADER_ID_START + 1133;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_SHW_EMR_CALL_POPUP_HMI_SRV_INF_NULL
            = MEDIA_HMI_HEADER_ID_START + 1134;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_SHW_EMR_CALL_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1135;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_GET_EMR_CALL_HMI_DATA_NULL
            = MEDIA_HMI_HEADER_ID_START + 1136;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_GET_EMR_CALL_STS
            = MEDIA_HMI_HEADER_ID_START + 1137;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1138;
    public static final int MEDIA_HMI_SHORTCUT_SRC_SEL_FRAG_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1139;
    public static final int MEDIA_HMI_SRC_SELECTN_LARGE_FRGMNT_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1140;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1141;
    public static final int MEDIA_HMI_SRC_SELECTN_SMALL_FRGMNT_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1142;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_NFY_EMR_CALL_STS
            = MEDIA_HMI_HEADER_ID_START + 1143;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_NFY_EMR_CALL_DTA_NULL
            = MEDIA_HMI_HEADER_ID_START + 1144;
    public static final int MEDIA_HMI_BASE_PSR_IMPL_NFY_EMR_CALL_STS_VIEW_NULL
            = MEDIA_HMI_HEADER_ID_START + 1145;
    public static final int MEDIA_HMI_BASE_PSR_IMPL_NFY_EMR_CALL_STS
            = MEDIA_HMI_HEADER_ID_START + 1146;
    public static final int MEDIA_HMI_BASE_PSR_IMPL_GET_EMR_CALL_STS_MODEL_NULL
            = MEDIA_HMI_HEADER_ID_START + 1147;
    public static final int MEDIA_HMI_SERVC_IF_GET_EMR_CALL_STATUS_RUN_TM_EXCP
            = MEDIA_HMI_HEADER_ID_START + 1148;
    public static final int MEDIA_HMI_BASE_PSR_IMPL_GET_EMR_CALL_STS
            = MEDIA_HMI_HEADER_ID_START + 1149;
    public static final int MEDIA_HMI_BASE_PSR_IMPL_SHW_EMR_CALL_POPUP_MODEL_NULL
            = MEDIA_HMI_HEADER_ID_START + 1150;
    public static final int MEDIA_HMI_BASE_PSR_IMPL_SHW_EMR_CALL_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1151;
    public static final int MEDIA_HMI_SERVC_IF_GET_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1152;
    public static final int MEDIA_HMI_SERVC_IF_SHW_EMR_CALL_POPUP_RUN_TM_EXCP
            = MEDIA_HMI_HEADER_ID_START + 1153;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_NFY_EMR_CALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1154;
    public static final int MEDIA_HMI_SERVC_IF_SHW_EMR_CALL_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1155;
    public static final int MEDIA_LIVE_MODEL_HNDL_BT_SRTCUT_ON_ENCY_CALL
            = MEDIA_HMI_HEADER_ID_START + 1156;
    public static final int  MEDIA_HMI_LIVE_MDL_IMPL_GET_APP_NAME
            = MEDIA_HMI_HEADER_ID_START + 1157;
    public static final int MEDIA_HMI_POPUP_MGR_GET_BT_SOURCE_ICON_HMIDATA_NULL
            = MEDIA_HMI_HEADER_ID_START + 1158;
    public static final int MEDIA_HMI_POPUP_MGR_GET_BT_SOURCE_ICON_ECALL_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1159;
    public static final int MEDIA_HMI_MENU_POSITION_VISIBILITY
            = MEDIA_HMI_HEADER_ID_START + 1160;
    public static final int MEDIA_HMI_MENU_BAR_CARET_ICON_DOWN
            = MEDIA_HMI_HEADER_ID_START + 1161;
    public static final int MEDIA_HMI_MENU_BAR_CARET_ICON_UP
            = MEDIA_HMI_HEADER_ID_START + 1162;
    public static final int MEDIA_HMI_MENU_BAR_CARET_ICON_NONE
            = MEDIA_HMI_HEADER_ID_START + 1163;
    public static final int MMA_TIMER_CANCEL
            = MEDIA_HMI_HEADER_ID_START + 1164;
    public static final int MMA_TIMER_EXECUTED
            = MEDIA_HMI_HEADER_ID_START + 1165;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_PROFILE_INFO
            = MEDIA_HMI_HEADER_ID_START + 1166;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_ACTIVE_PROJ_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1167;
    public static final int CURRENT_TAB_GET_TOP_ACTIVITY
            = MEDIA_HMI_HEADER_ID_START + 1168;
    public static final int MEDIA_STATUSBAR_MANAGER_INIT_STATUSBAR
            = MEDIA_HMI_HEADER_ID_START + 1169;
    public static final int MEDIA_STATUSBAR_MANAGER_ADD_STATUSBAR
            = MEDIA_HMI_HEADER_ID_START + 1170;
    public static final int MEDIA_STATUSBAR_MANAGER_REMOVE_STATUSBAR
            = MEDIA_HMI_HEADER_ID_START + 1171;
    public static final int MEDIA_LIVE_MODEL_STATUS_BAR_UPDATE_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1172;
    public static final int MEDIA_STATUSBAR_MANAGER_REMOVE_STATUSBAR_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1173;
    public static final int MEDIA_STATUSBAR_MANAGER_ADD_STATUSBAR_PRIORITY
            = MEDIA_HMI_HEADER_ID_START + 1174;

    public static final int MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1175;
    public static final int MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1176;
    public static final int MEDIA_LIVE_MODEL_IMPL_UPDATE_SHORTCUT_EVENT
            = MEDIA_HMI_HEADER_ID_START + 1177;
    public static final int MEDIA_SHORTCUT_PROVIDER_IMPL_DELETE_SHORTCUT_EVENT
            = MEDIA_HMI_HEADER_ID_START + 1178;
    public static final int MEDIA_SHORTCUT_PROVIDER_IMPL_UPDATE_SHORTCUT_EVENT
            = MEDIA_HMI_HEADER_ID_START + 1179;
    public static final int MEDIA_SHORTCUT_PROVIDER_IMPL_UPDATE_SHORTCUT_INVALID_SOURCE
            = MEDIA_HMI_HEADER_ID_START + 1180;
    public static final int MEDIA_SHORTCUT_ACTIVITY_INVALID_SHORTCUT_ID_RECEIVED
            = MEDIA_HMI_HEADER_ID_START + 1181;
    public static final int MEDIA_SHORTCUT_ACTIVITY_SHORTCUT_ID_RECEIVED
            = MEDIA_HMI_HEADER_ID_START + 1182;

    public static final int MEDIA_HMI_RADIO_PLY_BCK_FRGMNT_TUNEKNOB_RIGHT
            = MEDIA_HMI_HEADER_ID_START + 1183;
    public static final int MEDIA_HMI_RADIO_PLY_BCK_FRGMNT_TUNEKNOB_LEFT
            = MEDIA_HMI_HEADER_ID_START + 1184;
    public static final int MEDIA_HMI_DAB_PLY_BCK_FRGMNT_TUNEKNOB_RIGHT
            = MEDIA_HMI_HEADER_ID_START + 1185;
    public static final int MEDIA_HMI_DAB_PLY_BCK_FRGMNT_TUNEKNOB_LEFT
            = MEDIA_HMI_HEADER_ID_START + 1186;

    public static final int MEDIA_HMI_MULTIPANE_BROWSE_FRAG_ON_NOTIFY_INDEXING_STATUS_TRIGGER
            = MEDIA_HMI_HEADER_ID_START + 1187;
    public static final int MEDIA_HMI_BROWSE_VER_FRAG_ON_NOTIFY_INDX_STS_EVENT
            = MEDIA_HMI_HEADER_ID_START + 1188;
    public static final int MEDIA_HMI_BROWSE_SINGLE_PANE_FRAG_ON_NOTIFY_INDX_STS_EVENT
            = MEDIA_HMI_HEADER_ID_START + 1189;
    public static final int MEDIA_HMI_MEDIA_BROWSE_MULTI_HORI_FRAG_CLR_BTA_BRW
            = MEDIA_HMI_HEADER_ID_START + 1190;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_NFY_INDX_EVENT
            = MEDIA_HMI_HEADER_ID_START + 1191;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_NFY_INDX_SRC
            = MEDIA_HMI_HEADER_ID_START + 1192;
    public static final int MEDIA_HMI_SERVC_IF_GET_BT_BROWSE_LIST_COMPLETION_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1193;
    public static final int MEDIA_HMI_MEDIA_BROWSE_FRAG_SET_BRW_COMP_STS
            = MEDIA_HMI_HEADER_ID_START + 1194;
    public static final int MEDIA_HMI_MEDIA_BROWSE_SNGLE_FRAG_SET_BRW_CMP_STS
            = MEDIA_HMI_HEADER_ID_START + 1195;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_STRT_BLK_BRW_CLBK
            = MEDIA_HMI_HEADER_ID_START + 1196;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_STRT_BLK_BRW_CLBK_VALUE
            = MEDIA_HMI_HEADER_ID_START + 1197;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_STP_BLK_BRW_CLBK
            = MEDIA_HMI_HEADER_ID_START + 1198;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_STP_BLK_BRW_CLBK_CNCL
            = MEDIA_HMI_HEADER_ID_START + 1199;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CGY_LT_ITM
            = MEDIA_HMI_HEADER_ID_START + 1200;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_SONG_TO_PLAY_BROWSE_LT_CMP_STS
            = MEDIA_HMI_HEADER_ID_START + 1201;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_ON_CREATE_RESUB_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1202;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_SONG_TO_PLAY_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1203;
    public static final int MEDIA_HMI_MEDIA_MULTIPANE_BROWSE_FRAG_ADD_BROWSE_LST_VIEW
            = MEDIA_HMI_HEADER_ID_START + 1204;
    public static final int MEDIA_HMI_MEDIA_SINGLE_PANE_BROWSE_FRAG_ADD_BROWSE_LST_VIEW
            = MEDIA_HMI_HEADER_ID_START + 1205;
    public static final int MEDIA_HMI_BROWSE_FRAG_ON_LD_INTL_BRW_SCRN
            = MEDIA_HMI_HEADER_ID_START + 1206;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_HANDLE_BT_CURRENT_ACTIVITY
            = MEDIA_HMI_HEADER_ID_START + 1207;
    public static final int MEDIA_HMI_PLYING_REPLACEMENT_RUNNABLE
            = MEDIA_HMI_HEADER_ID_START + 1208;
    public static final int MEDIA_HMI_PLYING_REPLACEMENT
            = MEDIA_HMI_HEADER_ID_START + 1209;
    public static final int MF_DISPATCH_EVENT_X_POS
            = MEDIA_HMI_HEADER_ID_START + 1210;
    public static final int MF_DISPATCH_EVENT_Y_POS
            = MEDIA_HMI_HEADER_ID_START + 1211;
    public static final int MEDIA_HMI_EXIT_BROWSE_ON_PLAY_TRACK
            = MEDIA_HMI_HEADER_ID_START + 1212;

    public static final int MEDIA_HMI_BASE_FRAGMENT_ON_CREATE
            = MEDIA_HMI_HEADER_ID_START + 1213;
    public static final int MEDIA_HMI_BASE_FRAGMENT_GET_PAGE_POS
            = MEDIA_HMI_HEADER_ID_START + 1214;
    public static final int MEDIA_HMI_MEDIA_FRAG_RPLCE_FRAG_POS
            = MEDIA_HMI_HEADER_ID_START + 1215;
    public static final int MEDIA_HMI_BASE_FRAGMENT_SET_PAGE_POS
            = MEDIA_HMI_HEADER_ID_START + 1216;
    public static final int MEDIA_HMI_BASE_FRAGMENT_ACTION_POSTED
            = MEDIA_HMI_HEADER_ID_START + 1217;
    public static final int MEDIA_HMI_MEDIA_FRAG_VIEW_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1218;
    public static final int MEDIA_HMI_MENU_BAR_SET_CARET_ICON
            = MEDIA_HMI_HEADER_ID_START + 1219;
    public static final int MEDIA_HMI_METADATA_FRAG_CLR_ALBUM_ART
            = MEDIA_HMI_HEADER_ID_START + 1220;
    public static final int MEDIA_HMI_METADATA_FRAG_SHOW_FULL_SCREEN_ALBUM_ART
            = MEDIA_HMI_HEADER_ID_START + 1221;
    public static final int MEDIA_SHORTCUT_PROVIDER_IMPL_WIDGET_OPTIONS_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 1222;
    public static final int MEDIA_SHORTCUT_PROVIDER_IMPL_UPDATE_SHORTCUT
            = MEDIA_HMI_HEADER_ID_START + 1223;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_HNDL_BT_SRTCT
            = MEDIA_HMI_HEADER_ID_START + 1224;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_SHCT_ID_INVALID
            = MEDIA_HMI_HEADER_ID_START + 1225;
    public static final int MEDIA_HMI_BROWSE_LIST_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1226;
    public static final int MEDIA_HMI_BROWSE_LIST_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1227;
    public static final int MEDIA_HMI_BROWSE_LIST_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1228;
    public static final int MEDIA_HMI_BROWSE_LIST_UN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1229;
    public static final int MEDIA_HMI_BROWSE_LIST_UN_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1230;
    public static final int MEDIA_HMI_BROWSE_LIST_UN_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1231;
    public static final int MEDIA_HMI_BROWSE_LIST_ON_GLBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1232;
    public static final int MEDIA_HMI_BROWSE_LIST_INIT_SCROLL_BAR
            = MEDIA_HMI_HEADER_ID_START + 1233;
    public static final int MEDIA_HMI_BROWSE_LIST_ON_RESUME
            = MEDIA_HMI_HEADER_ID_START + 1234;
    public static final int MEDIA_HMI_BRWS_PARTTN_UN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1235;
    public static final int MEDIA_HMI_BRWS_PARTTN_UN_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1236;
    public static final int MEDIA_HMI_BRWS_PARTTN_UN_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1237;
    public static final int MEDIA_HMI_BRWS_PARTTN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1238;
    public static final int MEDIA_HMI_BRWS_PARTTN_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1239;
    public static final int MEDIA_HMI_BRWS_PARTTN_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1240;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1241;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1242;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1243;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_UN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1244;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_UN_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1245;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_UN_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1246;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1247;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1248;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1249;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1250;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1251;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1252;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1253;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1254;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1255;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1256;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1257;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1258;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1259;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1260;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1261;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1262;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UN_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1263;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_UN_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1264;
    public static final int MEDIA_HMI_BRWS_PARTTN_ON_GLBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1265;
    public static final int MEDIA_HMI_SHORTCUT_SEL_FRAG_ON_GLBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1266;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_ON_GLBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1267;
    public static final int MEDIA_HMI_SETTINGS_LIST_FRAG_ON_GLBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1268;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_GLBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1269;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSE_LIST_ADAPTER_SCROLL_BAR
            = MEDIA_HMI_HEADER_ID_START + 1270;
    public static final int MEDIA_HMI_SERVC_EVN_LSR_NFY_DAB_PRE_CHND
            = MEDIA_HMI_HEADER_ID_START + 1271;
    public static final int MEDIA_HMI_SRC_SELECTN_SMALL_FRGMNT_NFY_DAB_PRE_CHND
            = MEDIA_HMI_HEADER_ID_START + 1272;
    public static final int MEDIA_HMI_WIDGET_SRC_SELECTN_FRAG_NFY_DAB_PRE_CHND
            = MEDIA_HMI_HEADER_ID_START + 1273;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_FRGMNT_NFY_DAB_PRE_CHND
            = MEDIA_HMI_HEADER_ID_START + 1274;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_MDL_HNL_SRC_CNTN_APP_SCN_SRC_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1275;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_MDL_HNL_SRC_CNTN_APP_SCN_CNTN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1276;
    public static final int MEDIA_HMI_LVE_MDL_INT_HMI_APPS_SCREEN
            = MEDIA_HMI_HEADER_ID_START + 1277;
    public static final int MEDIA_HMI_APP_DRAWER_DISABLE_APP_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1278;
    public static final int MEDIA_HMI_APP_DRAWER_ENABLE_APP_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1279;
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_ON_RESUME
            = MEDIA_HMI_HEADER_ID_START + 1280;
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_STATION_LIST_CANCEL
            = MEDIA_HMI_HEADER_ID_START + 1281;
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_STATION_LIST_CANCEL_NOT_SEVEN
            = MEDIA_HMI_HEADER_ID_START + 1282;
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_ON_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1283;
    public static final int RADIO_HMI_SRV_INTERFACE_HANDLER_ALREADY_STARTED
            = MEDIA_HMI_HEADER_ID_START + 1284;
    public static final int RADIO_HMI_SRV_INTERFACE_RADIO_ASYNC_HANDLER_STARTED
            = MEDIA_HMI_HEADER_ID_START + 1285;
    public static final int MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL
            = MEDIA_HMI_HEADER_ID_START + 1286;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1287;
    public static final int MEDIA_HMI_SEARCH_DIALOG_FRAG_PAGE_UNSELECTED
            = MEDIA_HMI_HEADER_ID_START + 1288;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1289;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_PAGE_UNSELECTED
            = MEDIA_HMI_HEADER_ID_START + 1290;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_PAGE_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1291;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_PAGE_UNSELECTED
            = MEDIA_HMI_HEADER_ID_START + 1292;

    /**
     * Log Id for SR22 Media class are defined below
     */
    public static final int MEDIA_HMI_VOLUME_GROUP_PHONE_RING
            = MEDIA_HMI_SR22_HEADER_ID_START + 1;
    public static final int MEDIA_HMI_VOLUME_ADJUST_UPDT_VIEW
            = MEDIA_HMI_SR22_HEADER_ID_START + 2;
    public static final int MEDIA_HMI_VOLUME_ADJUST_LIST_SCRL_FRG_ADDED
            = MEDIA_HMI_SR22_HEADER_ID_START + 3;
    public static final int MEDIA_HMI_VOLUME_ADJUST_ON_PAUSE
            = MEDIA_HMI_SR22_HEADER_ID_START + 4;
    public static final int MEDIA_HMI_VOLUME_ADJUST_UPDATE_SETTING
            = MEDIA_HMI_SR22_HEADER_ID_START + 5;
    public static final int MEDIA_HMI_VOLUME_ADJUST_ON_BTN_CLICK
            = MEDIA_HMI_SR22_HEADER_ID_START + 6;
    public static final int MEDIA_HMI_VOLUME_ADJUST_IS_SCRL_BTM
            = MEDIA_HMI_SR22_HEADER_ID_START + 7;
    public static final int MEDIA_HMI_VOLUME_ADJUST_IS_SCRL_TOP
            = MEDIA_HMI_SR22_HEADER_ID_START + 8;
    public static final int MEDIA_HMI_VOLUME_ADJUST_ON_SCRL_CHNG_FRG_NOT_ADDED
            = MEDIA_HMI_SR22_HEADER_ID_START + 9;
    public static final int MEDIA_HMI_SERVC_IF_FWD_REW_SKIP
            = MEDIA_HMI_SR22_HEADER_ID_START + 10;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_TRACK_CHANGE_MEDIA_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 11;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_TRACK_CHANGE_SAME_MEDIA_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 12;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_INDEXING_STATUS_MED_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 13;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_IPOD_CNTRL
            = MEDIA_HMI_SR22_HEADER_ID_START + 14;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_HNDL_FW_RE_TOUCH
            = MEDIA_HMI_SR22_HEADER_ID_START + 15;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_IS_MED_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 16;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_IS_MED_TYPE_MUCK
            = MEDIA_HMI_SR22_HEADER_ID_START + 17;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_VIEW_INDEX
            = MEDIA_HMI_SR22_HEADER_ID_START + 18;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST
            = MEDIA_HMI_SR22_HEADER_ID_START + 19;
    public static final int MEDIA_HMI_BROWSE_LIST_ITM_CNT
            = MEDIA_HMI_SR22_HEADER_ID_START + 20;
    public static final int MEDIA_HMI_BROWSE_LIST_IS_IDEVICE
            = MEDIA_HMI_SR22_HEADER_ID_START + 21;
    public static final int MEDIA_HMI_PLYING_FRAG_IS_ENABLE
            = MEDIA_HMI_SR22_HEADER_ID_START + 22;
    public static final int MEDIA_HMI_METADATA_FRAG_CONG_PLAY_BTN
            = MEDIA_HMI_SR22_HEADER_ID_START + 23;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDT_TRK_NO
            = MEDIA_HMI_SR22_HEADER_ID_START + 24;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_UPDT_TRK_NO
            = MEDIA_HMI_SR22_HEADER_ID_START + 25;
    public static final int MEDIA_HMI_TRK_LIST_POP_NTFY_TRH_CNG
            = MEDIA_HMI_SR22_HEADER_ID_START + 26;
    public static final int MEDIA_HMI_TRK_LIST_POP_GET_LIST
            = MEDIA_HMI_SR22_HEADER_ID_START + 27;
    public static final int MEDIA_HMI_TRK_LIST_POP_GET_ITEM_COUNT
            = MEDIA_HMI_SR22_HEADER_ID_START + 28;
    public static final int MEDIA_HMI_TRK_LIST_POP_IS_IDEVICE
            = MEDIA_HMI_SR22_HEADER_ID_START + 29;
    public static final int MEDIA_HMI_MEDIA_FRAG_ISENABLE
            = MEDIA_HMI_SR22_HEADER_ID_START + 30;
    public static final int MEDIA_HMI_MEDIA_FRAG_NTFY_PRO_ACT_STS
            = MEDIA_HMI_SR22_HEADER_ID_START + 31;
    public static final int MEDIA_HMI_PLAY_SGL_PAN_FRG_ISENABLE
            = MEDIA_HMI_SR22_HEADER_ID_START + 32;
    public static final int MEDIA_HMI_PLAY_MULTI_PAN_FRG_ISENABLE
            = MEDIA_HMI_SR22_HEADER_ID_START + 33;
    public static final int MEDIA_HMI_METADATA_FRAG_UPDT_TRK_LIST_VIEW
            = MEDIA_HMI_SR22_HEADER_ID_START + 34;
    public static final int MEDIA_HMI_PLYING_FRAG_IS_DEVICE
            = MEDIA_HMI_SR22_HEADER_ID_START + 35;
    public static final int MEDIA_HMI_PLYING_FRAG_NTFY_CUR_PLAY_LIST_CHG
            = MEDIA_HMI_SR22_HEADER_ID_START + 36;
    public static final int MEDIA_HMI_PLYING_FRAG_SET_TRACK_POPUP
            = MEDIA_HMI_SR22_HEADER_ID_START + 37;
    public static final int MEDIA_HMI_PLYING_FRAG_IS_TRK_POP_VSBL
            = MEDIA_HMI_SR22_HEADER_ID_START + 38;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_WITH_IMG_POPUP_INFO
            = MEDIA_HMI_SR22_HEADER_ID_START + 39;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_BTN_LESS_WITH_IMG_POPUP_INFO_REG_EXCEPTN
            = MEDIA_HMI_SR22_HEADER_ID_START + 40;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_VOL_LIMIT_POPUP
            = MEDIA_HMI_SR22_HEADER_ID_START + 41;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_VOL_LIMIT_POPUP_ID
            = MEDIA_HMI_SR22_HEADER_ID_START + 42;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_MUTE_STATE_POPUP
            = MEDIA_HMI_SR22_HEADER_ID_START + 43;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_MUTE_POPUP_ID
            = MEDIA_HMI_SR22_HEADER_ID_START + 44;
    public static final int MEDIA_HMI_SHORTCUT_SEL_SOURCE
            = MEDIA_HMI_SR22_HEADER_ID_START + 45;
    public static final int MEDIA_HMI_SERVC_SHOW_POPUP
            = MEDIA_HMI_SR22_HEADER_ID_START + 46;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_NFY_EVENT_APP_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 47;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_NFY_KS_VOL_LIMIT
            = MEDIA_HMI_SR22_HEADER_ID_START + 48;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_NFY_KS_ENTMT_MUTE_STATE
            = MEDIA_HMI_SR22_HEADER_ID_START + 49;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_POPUP_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 50;
    public static final int MEDIA_LIVE_MODEL_APP_DRAWER
            = MEDIA_HMI_SR22_HEADER_ID_START + 51;
    public static final int MEDIA_HMI_MAIN_ACT_APP_DRAWER
            = MEDIA_HMI_SR22_HEADER_ID_START + 52;
    public static final int MEDIA_HMI_VOLUME_ADJUST_ENT_VALUE_RESET
            = MEDIA_HMI_SR22_HEADER_ID_START + 53;
    public static final int MEDIA_HMI_VOLUME_ADJUST_ENT_VALUE_UPDT
            = MEDIA_HMI_SR22_HEADER_ID_START + 54;
    public static final int MEDIA_HMI_VOL_POPUP_MGR_HIDE_VOL_POPUP
            = MEDIA_HMI_SR22_HEADER_ID_START + 55;
    public static final int MEDIA_HMI_LVE_MDL_INT_HMI_DATA_MUTE_STATUS
            = MEDIA_HMI_SR22_HEADER_ID_START + 56;
    public static final int MEDIA_HMI_SERVC_GET_KEYSENSE_MUTE_STAT
            = MEDIA_HMI_SR22_HEADER_ID_START + 57;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_MANAGER_BIND_SERVICE_READY
            = MEDIA_HMI_SR22_HEADER_ID_START + 58;
    public static final int MEDIA_HMI_BIND_SERVICE_APPLICATION_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 59;
    public static final int MEDIA_HMI_MDL_IMPL_SERVICE_READY_STATUS
            = MEDIA_HMI_SR22_HEADER_ID_START + 60;
    public static final int MEDIA_HMI_MDL_IMPL_SERVICE_READY_ACTIONS
            = MEDIA_HMI_SR22_HEADER_ID_START + 61;
    public static final int MEDIA_HMI_MEDIA_UTILS_SHORTCUT_DRAWABLE
            = MEDIA_HMI_SR22_HEADER_ID_START + 62;
    public static final int MEDIA_HMI_SUR_SOUND_FRGMNT_INIT_SURROUND_SOUND
            = MEDIA_HMI_SR22_HEADER_ID_START + 63;
    public static final int MEDIA_LIVE_MODEL_RMV_STATUSBAR_SRC_CONN_STATUS
            = MEDIA_HMI_SR22_HEADER_ID_START + 64;
    public static final int MEDIA_LIVE_MODEL_RMV_STATUSBAR_TYPE_KEYSENSE_MUTE_STATUS
            = MEDIA_HMI_SR22_HEADER_ID_START + 65;
    public static final int MEDIA_LIVE_MODEL_NTFY_EVNT_DEV_CONN_SRC_CRNT_SRC_KEYSENSE_MUTE_STATUS
            = MEDIA_HMI_SR22_HEADER_ID_START + 66;
    public static final int MEDIA_LIVE_MODEL_UPDATE_MUTE_STATUSBAR
            = MEDIA_HMI_SR22_HEADER_ID_START + 67;
    public static final int MEDIA_LIVE_MODEL_NTFY_EVNT_SRC_STATE_CHNG_SRC_TYPE_SRC_STATUS_MUTE_STATUS
            = MEDIA_HMI_SR22_HEADER_ID_START + 68;
    public static final int MEDIA_LIVE_MODEL_NTFY_EVNT_SRC_STATE_CHNG_STATUS_BAR_TYPE
            = MEDIA_HMI_SR22_HEADER_ID_START + 69;
    public static final int MEDIA_LIVE_MODEL_UPDATE_MUTE_STATUSBAR_REQUESTED
            = MEDIA_HMI_SR22_HEADER_ID_START + 70;
    public static final int MEDIA_HMI_SERVC_IF_GET_DB_STATE
            = MEDIA_HMI_SR22_HEADER_ID_START + 71;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_NFY_DD_STATE
            = MEDIA_HMI_SR22_HEADER_ID_START + 72;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_HIDE_DD_STATE
            = MEDIA_HMI_SR22_HEADER_ID_START + 73;
    public static final int MEDIA_HMI_POPUP_MGR_SHOW_INFO_POPUP_RESULT
            = MEDIA_HMI_SR22_HEADER_ID_START + 74;
    public static final int MEDIA_HMI_POPUP_INFO_POPUP_METADATA
            = MEDIA_HMI_SR22_HEADER_ID_START + 75;
    public static final int MEDIA_HMI_METADATA_FRAG_INFO_POPUP_VISIBILTY
            = MEDIA_HMI_SR22_HEADER_ID_START + 76;
    public static final int MEDIA_HMI_MEDIA_BCAST_RCVR_ON_RCV
            = MEDIA_HMI_SR22_HEADER_ID_START + 77;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_UPDT_STATUS_VSBL
            = MEDIA_HMI_SR22_HEADER_ID_START + 78;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_ON_DESTROY
            = MEDIA_HMI_SR22_HEADER_ID_START + 79;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_SWITCH_PAGE
            = MEDIA_HMI_SR22_HEADER_ID_START + 80;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_SEND_BRDCST_TO_HMI
            = MEDIA_HMI_SR22_HEADER_ID_START + 81;
    public static final int MEDIA_HMI_BROWSE_LIST_HIDE_LTR_POPUP
            = MEDIA_HMI_SR22_HEADER_ID_START + 82;
    public static final int MEDIA_HMI_BROWSE_LIST_SHOW_LTR_POPUP
            = MEDIA_HMI_SR22_HEADER_ID_START + 83;
    public static final int MEDIA_HMI_RELOAD_NOW_PLAY_WIDGET
            = MEDIA_HMI_SR22_HEADER_ID_START + 84;
    public static final int MEDIA_HMI_SRC_WIDGET_ON_CREATE
            = MEDIA_HMI_SR22_HEADER_ID_START + 85;
    public static final int MEDIA_HMI_SRC_WIDGET_RELOAD_SRC_PAGE
            = MEDIA_HMI_SR22_HEADER_ID_START + 86;
    public static final int MEDIA_HMI_SRC_WIDGET_ADD_PRJ_SRC
            = MEDIA_HMI_SR22_HEADER_ID_START + 87;
    public static final int MEDIA_HMI_SRC_WIDGET_UPDT_SRC_ORDER
            = MEDIA_HMI_SR22_HEADER_ID_START + 88;
    public static final int MEDIA_HMI_SETTINGS_MLTPNE_HRTL_FRAG_NTFY_TOP_ACTIVITY_CHNG
            = MEDIA_HMI_SR22_HEADER_ID_START + 89;
    public static final int MEDIA_HMI_SETTINGS_MLTPNE_HRTL_FRAG_ITM_ON_CLK
            = MEDIA_HMI_SR22_HEADER_ID_START + 90;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_VISIBLE_TO_USER
            = MEDIA_HMI_SR22_HEADER_ID_START + 91;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_VISIBLE_TO_USER_ONRESUME
            = MEDIA_HMI_SR22_HEADER_ID_START + 92;


    /**
     * Log Id for SR23 Media class are defined below
     */
    public static final int  MEDIA_HMI_MEDIA_FADE_IS_SETTING_MSG
            = MEDIA_HMI_SR23_HEADER_ID_START + 1;
    public static final int MEDIA_HMI_POPUP_MGR_GET_POPUP_REC_NUM
            = MEDIA_HMI_SR23_HEADER_ID_START + 2;
    public static final int  MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_BALANCE_FADE_VALUES
            = MEDIA_HMI_SR23_HEADER_ID_START + 3;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_BALANCE_FADE_OLD_PIXEL_POS
            = MEDIA_HMI_SR23_HEADER_ID_START + 4;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_BALANCE_FADE_NEW_PIXEL_POS
            = MEDIA_HMI_SR23_HEADER_ID_START + 5;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_PA_UPDT_STATUS
            = MEDIA_HMI_SR23_HEADER_ID_START + 6;

    public static final int MEDIA_LIVE_MODEL_STATUSBAR_REMOVE_INSIDE_RUNNABLE
            = RADIO_HMI_SR22_HEADER_ID_START + 1;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_INIT_INSIDE_RUNNABLE
            = RADIO_HMI_SR22_HEADER_ID_START + 2;
    public static final int MEDIA_LIVE_MODEL_STATUSBAR_REMOVE_UPDATE_STATION
            = RADIO_HMI_SR22_HEADER_ID_START + 3;
    public static final int RADIO_EVENT_LISTENER_RADIO_EPG_UPDATE
            = RADIO_HMI_SR22_HEADER_ID_START + 4;
    public static final int RADIO_WIDGET_IS_VIEW_CREATED
            = RADIO_HMI_SR22_HEADER_ID_START + 5;
    public static final int RADIO_WIDGET_IS_ATTACHED
            = RADIO_HMI_SR22_HEADER_ID_START + 6;
    public static final int RADIO_WIDGET_SET_IS_VIEW_CREATED_STATUS
            = RADIO_HMI_SR22_HEADER_ID_START + 7;
    public static final int MEDIA_HMI_SRV_INTERFACE_RADIO_ASYNC_HANDLER_STARTED
            = MEDIA_HMI_HEADER_ID_START + 1287;
    public static final int MEDIA_HMI_SRV_INTERFACE_HANDLER_ALREADY_STARTED
            = MEDIA_HMI_HEADER_ID_START + 1288;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_LINKING_LOAD_FREQUENCY
            = MEDIA_HMI_HEADER_ID_START + 1289;
    public static final int MEDIA_HMI_SERVC_IF_SET_MEDIA_HMI_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1290;
    public static final int MEDIA_HMI_SERVC_IF_SET_MEDIA_HMI_READY
            = MEDIA_HMI_HEADER_ID_START + 1291;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_HIDE_KEY
            = MEDIA_HMI_HEADER_ID_START + 1292;
    public static final int MEDIA_HMI_EXT_KEY_MGR_PRIORITY_REG
            = MEDIA_HMI_HEADER_ID_START + 1293;
    public static final int MEDIA_HMI_EXT_KEY_MGR_PRIORITY_REG_RETRY
            = MEDIA_HMI_HEADER_ID_START + 1294;
    public static final int MEDIA_HMI_EXT_KEY_MGR_UN_REG_SXM_KEY
            = MEDIA_HMI_HEADER_ID_START + 1295;
    public static final int MEDIA_HMI_EXT_KEY_MGR_REG_SXM_KEY
            = MEDIA_HMI_HEADER_ID_START + 1296;
    public static final int MEDIA_HMI_EXT_KEY_MGR_SET_MED_EXT_RUNN
            = MEDIA_HMI_HEADER_ID_START + 1297;
    public static final int MEDIA_HMI_EXT_KEY_MGR_REM_MED_EXT_RUNN
            = MEDIA_HMI_HEADER_ID_START + 1298;
    public static final int MEDIA_HMI_EXT_KEY_MGR_SET_SXM_EXT_RUNN
            = MEDIA_HMI_HEADER_ID_START + 1299;
    public static final int MEDIA_HMI_EXT_KEY_MGR_REM_SXM_EXT_RUNN
            = MEDIA_HMI_HEADER_ID_START + 1300;
    public static final int RADIO_META_DATA_FRAGMENT_IS_VALID_FREQ_NULL
            = MEDIA_HMI_HEADER_ID_START + 1301;
    public static final int RADIO_META_DATA_FRAGMENT_IS_VALID_FREQ
            = MEDIA_HMI_HEADER_ID_START + 1302;
    public static final int RADIO_META_DATA_FRAGMENT_STATION_FREQ
            = MEDIA_HMI_HEADER_ID_START + 1303;
    public static final int RADIO_META_DATA_FRAGMENT_LINKING_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1304;
    public static final int RADIO_META_DATA_FRAGMENT_GET_LINK
            = MEDIA_HMI_HEADER_ID_START + 1305;
    public static final int RADIO_META_DATA_FRAGMENT_FREQ_RANGE
            = MEDIA_HMI_HEADER_ID_START + 1306;
    public static final int RADIO_META_DATA_FRAGMENT_INVALID_BAND_OR_FREQ
            = MEDIA_HMI_HEADER_ID_START + 1307;
    public static final int MEDIA_HMI_SERVC_IF_IS_BT_PAIRED_DEVICE_AVAILABLE_EXCP
            = MEDIA_HMI_HEADER_ID_START + 1308;
    public static final int MEDIA_HMI_SERVC_IF_IS_BT_PAIRED_DEVICE_AVAILABLE
            = MEDIA_HMI_HEADER_ID_START + 1309;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_BT_CONN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1310;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_CHNG_STATE
            = MEDIA_HMI_HEADER_ID_START + 1311;
    public static final int MEDIA_HMI_SRC_SELECTN_FRGMNT_HANDLE_SRC_ACN_STATE
            = MEDIA_HMI_HEADER_ID_START + 1312;
    public static final int MEDIA_HMI_FAV_BAR_FRAG_HANDLE_BT_CURRENT_FAV_BAR_PAUSE
            = MEDIA_HMI_HEADER_ID_START + 1313;
    public static final int MEDIA_HMI_MEDIA_FRAG_BT_CONN_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1314;
    public static final int MEDIA_HMI_LANGUAGE_CHANGE_UPDATE
            = MEDIA_HMI_HEADER_ID_START + 1316;
    public static final int MEDIA_HMI_SMART_KEYBOARD_MNGR_LOGS
            = MEDIA_HMI_HEADER_ID_START + 1317;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_PRESS_PLY
            = MEDIA_HMI_HEADER_ID_START + 1318;
    public static final int MEDIA_HMI_MEDIA_WIDGET_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_INVOKED
            = MEDIA_HMI_HEADER_ID_START + 1319;
    public static final int MEDIA_HMI_MEDIA_WIDGET_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_COMPLETED
            = MEDIA_HMI_HEADER_ID_START + 1320;
    public static final int MIXED_PRESET_FRAGMENT_BANK_POS
            = MEDIA_HMI_HEADER_ID_START + 1321;
    public static final int RADIO_DIRECT_TUNE_DISMISS
            = MEDIA_HMI_HEADER_ID_START + 1322;
    public static final int RADIO_DIRECT_TUNE_CLEAR_FLAGS
            = MEDIA_HMI_HEADER_ID_START + 1323;
    public static final int MEDIA_LIVE_MODEL_SOURCE_SHORTCUT
            = MEDIA_HMI_HEADER_ID_START + 1324;
    public static final int MEDIA_HMI_SRC_MEDIA_LIVE_HANDLE_BT_SOURCE_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1325;
    public static final int MEDIA_HMI_LVE_MDL_BT_CONN_POPUP
            = MEDIA_HMI_HEADER_ID_START + 1326;
    public static final int MEDIA_HMI_LVE_MDL_BT_CONN_POPUP_TIMEOUT
            = MEDIA_HMI_HEADER_ID_START + 1327;
    public static final int MEDIA_HMI_LVE_MDL_BT_CONN_POPUP_BUTTON_SELECTED
            = MEDIA_HMI_HEADER_ID_START + 1328;
    public static final int MEDIA_HMI_LIVE_MDL_IMPL_DELETED_SHORTCUTS
            = MEDIA_HMI_HEADER_ID_START + 1329;
    public static final int MEDIA_SHORTCUT_PROVIDER_IMPL_DATA_CORR
            = MEDIA_HMI_HEADER_ID_START + 1330;
    public static final int RADIO_META_DATA_FRAGMENT_CURRENT_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 1331;
    public static final int RADIO_META_DATA_FRAGMENT_LOAD_STATION_FREQ
            = MEDIA_HMI_HEADER_ID_START + 1332;
    public static final int RADIO_META_DATA_FRAGMENT_NO_SEEK
            = MEDIA_HMI_HEADER_ID_START + 1333;
    public static final int RADIO_BROWSE_SCAN_FRAGMENT_POP_BACK
            = MEDIA_HMI_HEADER_ID_START + 1334;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_CHK_IPOD_REQ_RES
            = MEDIA_HMI_HEADER_ID_START + 1335;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_CHK_IPOD_REQ_RCD
            = MEDIA_HMI_HEADER_ID_START + 1336;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_SET_CURNT_BRW_RQST_CHND
            = MEDIA_HMI_HEADER_ID_START + 1337;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_LD_USB_LST_FRM_SZ
            = MEDIA_HMI_HEADER_ID_START + 1338;
    /**
     * @brief VPS connection and early app started logs
     */
    public static final int VEHICLE_POWER_SERVICE_SUBSCRIBE_SUCCESS
            = MEDIA_HMI_HEADER_ID_START + 1335;
    public static final int VEHICLE_POWER_SERVICE_CONNECTION_FAILED
            = MEDIA_HMI_HEADER_ID_START + 1336;
    public static final int VEHICLE_POWER_SERVICE_EARLY_APP_START_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1337;
    public static final int VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED
            = MEDIA_HMI_HEADER_ID_START + 1338;
    public static final int VEHICLE_POWER_SERVICE_EARLY_APP_START_FALSE
            = MEDIA_HMI_HEADER_ID_START + 1339;
    public static final int VEHICLE_POWER_SERVICE_EARLY_APP_START_TRUE
            = MEDIA_HMI_HEADER_ID_START + 1340;
    public static final int VEHICLE_POWER_SERVICE_INSTANCE_NULL
            = MEDIA_HMI_HEADER_ID_START + 1341;
    public static final int ESM_INSTANCE_NULL
            = MEDIA_HMI_HEADER_ID_START + 1342;
    public static final int VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED_SXM
            = MEDIA_HMI_HEADER_ID_START + 1343;
    public static final int VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED_RADIO
            = MEDIA_HMI_HEADER_ID_START + 1344;
    public static final int VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED_MEDIA
            = MEDIA_HMI_HEADER_ID_START + 1345;
    public static final int EXT_BIND_SUCCESS
            = MEDIA_HMI_HEADER_ID_START + 1346;
    public static final int EXT_BIND_FAILED
            = MEDIA_HMI_HEADER_ID_START + 1347;
    public static final int EXT_UNBIND
            = MEDIA_HMI_HEADER_ID_START + 1348;
    public static final int EXT_SERVICE_CONNECTED
            = MEDIA_HMI_HEADER_ID_START + 1349;
    public static final int EXT_SERVICE_DIS_CONNECTED
            = MEDIA_HMI_HEADER_ID_START + 1350;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_CURSOR_POSITION
            = MEDIA_HMI_HEADER_ID_START + 1350;


    public static final int MEDIA_HMI_TRK_LIST_SCR_RUNN
            = MEDIA_HMI_HEADER_ID_START + 1351;
    public static final int MEDIA_HMI_TRK_LIST_SCR_TO_CUR_SNG
            = MEDIA_HMI_HEADER_ID_START + 1352;
    public static final int MEDIA_HMI_TRK_LIST_GET_LIST
            = MEDIA_HMI_HEADER_ID_START + 1353;
    public static final int MEDIA_HMI_TRK_LIST_PGRS_UPT
            = MEDIA_HMI_HEADER_ID_START + 1354;
    public static final int MEDIA_HMI_PLYING_FRAG_ON_NTFY_DEV_CONN
            = MEDIA_HMI_HEADER_ID_START + 1355;
    public static final int MEDIA_HMI_PLYING_FRAG_UPDT_VIEW
            = MEDIA_HMI_HEADER_ID_START + 1356;
    public static final int MEDIA_HMI_TRK_LIST_ERROR
            = MEDIA_HMI_HEADER_ID_START + 1357;
    public static final int MEDIA_HMI_TRK_LIST_UPDT_COM_VIS
            = MEDIA_HMI_HEADER_ID_START + 1358;
    public static final int MEDIA_HMI_TRK_LIST_GET_ITM_CNT
            = MEDIA_HMI_HEADER_ID_START + 1359;
    public static final int MEDIA_HMI_TRK_LIST_IS_IDEVICE
            = MEDIA_HMI_HEADER_ID_START + 1360;
    public static final int MEDIA_HMI_TRK_LIST_TRK_CHNGE
            = MEDIA_HMI_HEADER_ID_START + 1361;
    public static final int MEDIA_HMI_TRK_LIST_FRAG_UPDATE_VIEW_VAL
            = MEDIA_HMI_HEADER_ID_START + 1362;
    public static final int MEDIA_SHORTCUT_PROVIDER_GET_RECOV_MOD_STS
            = MEDIA_HMI_HEADER_ID_START + 1363;
    public static final int MEDIA_HMI_METADATA_FRAG_ON_CLICK_IS_INFO_ENABLED
            = MEDIA_HMI_HEADER_ID_START + 1364;
    public static final int MEDIA_NOW_PLAYING_FRAG_SHOW_HIDE_TRACKS_CURRENT_FRAGMENT
            = MEDIA_HMI_HEADER_ID_START + 1365;
    public static final int MEDIA_EXT_KEY_BACK_BUTTON_REGISTERED
            = MEDIA_HMI_HEADER_ID_START + 1366;
    public static final int MEDIA_EXT_KEY_BACK_BUTTON_UNREGISTERED
            = MEDIA_HMI_HEADER_ID_START + 1367;
    public static final int EXT_INPUT_LISTENER_BACK_BUTTON
            = MEDIA_HMI_HEADER_ID_START + 1368;
    public static final int MEDIA_HMI_ISM_SERVICE_CONNECTED
            = MEDIA_HMI_HEADER_ID_START + 1369;
    public static final int MEDIA_HMI_SCREEN_OFF_SUBSCRIBED
            = MEDIA_HMI_HEADER_ID_START + 1370;
    public static final int MEDIA_HMI_SCREEN_OFF_INSTANCE_IS_NULL
            = MEDIA_HMI_HEADER_ID_START + 1371;
    public static final int MEDIA_HMI_ISM_SERVICE_DISCONNECTED
            = MEDIA_HMI_HEADER_ID_START + 1372;
    public static final int MEDIA_HMI_ISM_BIND_SUCCESSFUL
            = MEDIA_HMI_HEADER_ID_START + 1373;
    public static final int MEDIA_HMI_SCREEN_OFF_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1374;
    public static final int MEDIA_HMI_PPLCM_STACK_EMPTY
            = MEDIA_HMI_HEADER_ID_START + 1375;
    public static final int MEDIA_HMI_BROWSE_LIST_BK_BTN_CLICKED
            = MEDIA_HMI_HEADER_ID_START + 1376;
    public static final int MEDIA_HMI_BROWSE_LIST_SCRN_OFF_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1377;
    public static final int MEDIA_HMI_BROWSE_LIST_UNSUBSCRIBED_ON_SCREEN_OFF
            = MEDIA_HMI_HEADER_ID_START + 1378;
    public static final int MEDIA_HMI_BROWSE_LIST_HK_SUBSCRIPTION_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1379;
    public static final int MEDIA_HMI_BROWSE_LIST_HK_UNSUBSCRIPTION_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1380;
    public static final int DIFF_STATION_PLAYING
            = MEDIA_HMI_HEADER_ID_START + 1381;
    public static final int MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED
            = MEDIA_HMI_HEADER_ID_START + 1382;
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_ON_TOUCH_ADAPTER
            = MEDIA_HMI_HEADER_ID_START + 1383;
    public static final int MEDIA_HMI_MEDIA_ACTIVITY_LINEAR_LAYOUT_SET_VISIBILITY
            = MEDIA_HMI_HEADER_ID_START + 1384;
    public static final int MIXED_PRESET_FRAGMENT_ON_TUNE_COMPLETE
            = MEDIA_HMI_HEADER_ID_START + 1385;
    public static final int MEDIA_HMI_MAIN_ACT_UPDATE_LANGUAGE
            = MEDIA_HMI_HEADER_ID_START + 1386;
    public static final int MEDIA_NOTIFY_LOCALE_CHANGE_CALLED
            = MEDIA_HMI_HEADER_ID_START + 1387;
    public static final int MEDIA_UPDATE_STATUS_BAR_ON_LOCALE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1388;
    public static final int DAB_WIDGET_ON_PRESET_TOUCH
            = MEDIA_HMI_HEADER_ID_START + 1389;
    public static final int DAB_WIDGET_PRESET_ITEM_LONG_CLICK
            = MEDIA_HMI_HEADER_ID_START + 1390;
    public static final int MIXED_PRESET_ADAPTER_LONG_PRESS
            = MEDIA_HMI_HEADER_ID_START + 1391;
    public static final int MIXED_PRESET_ADAPTER_TOUCH_ACTION
            = MEDIA_HMI_HEADER_ID_START + 1392;
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_ON_TOUCH_ACTION
            = MEDIA_HMI_HEADER_ID_START + 1393;
    public static final int RADIO_PRESET_MANAGER_FRAGMENT_ON_LONG_PRESS
            = MEDIA_HMI_HEADER_ID_START + 1394;
    public static final int RADIO_WIDGET_ITEM_TOUCH_ACTION
            = MEDIA_HMI_HEADER_ID_START + 1395;
    public static final int PRESET_POPUP_PAGER_ADAPTER_NULL
            = MEDIA_HMI_HEADER_ID_START + 1396;
    public static final int MEDIA_SHORTCUT_PROVIDER_APP_WIDGET_OPTIONS_CHANGED_SIZE
            = MEDIA_HMI_HEADER_ID_START + 1397;
    public static final int MEDIA_SHORTCUT_PROVIDER_UPDATE_SHORTCUT_WIDGET_SIZE
            = MEDIA_HMI_HEADER_ID_START + 1398;
    public static final int MEDIA_SHORTCUT_PROVIDER_GET_WIDGET_SIZE
            = MEDIA_HMI_HEADER_ID_START + 1399;
    public static final int MEDIA_LIVE_MODEL_UPDATE_WIDGET_SIZE_DATA_SIZE
            = MEDIA_HMI_HEADER_ID_START + 1400;
    public static final int MEDIA_LIVE_MODEL_GET_SHORTCUT_DATA_WIDGET_SIZE
            = MEDIA_HMI_HEADER_ID_START + 1401;
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SEEK_COMPLETE_TOUCH_FAST_SEEK
            = MEDIA_HMI_HEADER_ID_START + 1402;
    public static final int RADIO_PLAYBACK_FRAGMENT_ON_TUNE_SCAN_COMPLETE_TOUCH_FAST_SEEK
            = MEDIA_HMI_HEADER_ID_START + 1403;
    public static final int RADIO_WIDGET_SEEK_COMPLETE_TOUCH_FAST_SEEK
            = MEDIA_HMI_HEADER_ID_START + 1404;
    public static final int RADIO_WIDGET_TUNE_SCAN_COMPLETE_TOUCH_FAST_SEEK
            = MEDIA_HMI_HEADER_ID_START + 1405;
    public static final int RADIO_WIDGET_LONG_CLICK
            = MEDIA_HMI_HEADER_ID_START + 1406;
    public static final int RADIO_DIRECT_TUNE_FAST_SEEK
            = MEDIA_HMI_HEADER_ID_START + 1407;
    public static final int RADIO_HMI_SRV_STOP_TUNE_SCAN
            = MEDIA_HMI_HEADER_ID_START + 1408;
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_TUNE_RIGHT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 1409;
    public static final int RADIO_PLAYBACK_CONTROL_FRAGMENT_TUNE_LEFT_NOT_HANDLED
            = MEDIA_HMI_HEADER_ID_START + 1410;
    public static final int MEDIA_HMI_BROWSE_LIST_FRAG_HIDEN_ABC_CANCELED
            = MEDIA_HMI_HEADER_ID_START + 1411;
    public static final int MEDIA_HMI_MAIN_SHORTCUT_TEXT_COLOR
            = MEDIA_HMI_HEADER_ID_START + 1411;
    public static final int RADIO_META_DATA_FRAGMENT_STATION_INFO_FREQUENCY
            = MEDIA_HMI_HEADER_ID_START + 1412;
    public static final int MEDIA_HMI_TRK_POPUP_FRAG_UPDATE_VIEW_SONG_DTLS
            = MEDIA_HMI_HEADER_ID_START + 1413;
    public static final int MEDIA_HMI_TRK_POPUP_SCROLL_RUNNABLE
            = MEDIA_HMI_HEADER_ID_START + 1414;
    public static final int MEDIA_HMI_SHORTCUT_ON_STOP_TOP_ACT
            = MEDIA_HMI_HEADER_ID_START + 1415;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_LOAD_FREQ_MARKET_AREA
            = MEDIA_HMI_HEADER_ID_START + 1416;
    public static final int RADIO_DIRECT_TUNE_FRAGMENT_LOAD_FREQ_AFTER_FORMAT
            = MEDIA_HMI_HEADER_ID_START + 1417;
    public static final int MEDIA_HMI_ALEXA_AUTH_STATE_AVAILABLE
            = MEDIA_HMI_HEADER_ID_START + 1418;
    public static final int MEDIA_HMI_ALEXA_AUTH_STATE_AVAILABLE_EXCP
            = MEDIA_HMI_HEADER_ID_START + 1419;
    public static final int MEDIA_HMI_SRC_SELECTN_SMALL_FRGMNT_NOTIFY_ALEXA_PRESENCE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 1420;
    public static final int MEDIA_HMI_SRC_SELECTN_LARGE_FRGMNT_NOTIFY_ALEXA_PRESENCE_CHANGED
            = MEDIA_HMI_HEADER_ID_START + 1421;
    public static final int MEDIA_HMI_SRC_SELECTN_LARGE_FRGMNT_AUTH_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1422;
    public static final int MEDIA_HMI_SRC_SELECTN_SMALL_FRGMNT_AUTH_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1423;
    public static final int MEDIA_HMI_SRC_SELECTN_WIDGET_FRGMNT_AUTH_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1424;
    public static final int MEDIA_HMI_SRC_SELECTN_WIDGET_FRGMNT_ALEXA_PRESENCE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1425;
    public static final int MEDIA_HMI_SRC_FAV_BAR_AUTH_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1426;
    public static final int MEDIA_HMI_SEEKBAR_RELEASE_TOUCH_ACTION
            = MEDIA_HMI_HEADER_ID_START + 1427;
    public static final int MEDIA_HMI_SERVC_IF_SET_THUMB_UP_STATE
            = MEDIA_HMI_HEADER_ID_START + 1428;
    public static final int MEDIA_HMI_SERVC_IF_SET_THUMB_DOWN_STATE
            = MEDIA_HMI_HEADER_ID_START + 1429;
    public static final int MEDIA_HMI_SERVC_IF_GET_THUMB_UP_STATE
            = MEDIA_HMI_HEADER_ID_START + 1430;
    public static final int MEDIA_HMI_SERVC_IF_GET_THUMB_DOWN_STATE
            = MEDIA_HMI_HEADER_ID_START + 1431;
    public static final int MEDIA_HMI_SERVC_IF_GET_CTRL_LIST
            = MEDIA_HMI_HEADER_ID_START + 1432;
    public static final int MEDIA_HMI_SERVC_IF_GET_MSP_LOGO
            = MEDIA_HMI_HEADER_ID_START + 1433;
    public static final int MEDIA_HMI_SRC_NOW_PLAYING_AUTH_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1434;
    public static final int MEDIA_HMI_SRC_MSP_LOGO_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1435;
    public static final int MEDIA_HMI_METADATA_FRAG_LOAD_MSP_LOGO_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 1436;
    public static final int MEDIA_HMI_WIDGET_NOW_PLAY_FRAG_LOAD_MSP_LOGO_EXCEPTN
            = MEDIA_HMI_HEADER_ID_START + 1437;
    public static final int MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_AUTH_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1438;
    public static final int MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_NOTIFY_ON_CONTROLLER_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1439;
    public static final int MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_FAILED_TO_NOTIFY_ON_CONTROLLER_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1440;
    public static final int MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_PLAY_CONTROLS
            = MEDIA_HMI_HEADER_ID_START + 1441;
    public static final int MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_PLAY_PAUSE_BUTTON_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1442;
    public static final int MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_NEXT_BUTTON_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1443;
    public static final int MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_PREV_BUTTON_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1444;
    public static final int MEDIA_HMI_SRC_NOW_PLAYING_ADD_ALEXA_PLAY_CONTROLS
            = MEDIA_HMI_HEADER_ID_START + 1445;
    public static final int MEDIA_HMI_THUMB_UP_STATUS_HANDLER
            = MEDIA_HMI_HEADER_ID_START + 1446;
    public static final int MEDIA_HMI_THUMB_DOWN_STATUS_HANDLER
            = MEDIA_HMI_HEADER_ID_START + 1447;
    public static final int MEDIA_HMI_SRC_ALEXA_PLAY_BACK_CONTROL_AUTH_STATE_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1448;
    public static final int MEDIA_HMI_SRC_ALEXA_PLAY_CONTROL_NOTIFY_ON_CONTROLLER_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1449;
    public static final int MEDIA_HMI_SRC_ALEXA_PLAY_CONTROL_FAILED_TO_NOTIFY_ON_CONTROLLER_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1450;
    public static final int MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_ON_NOTIFY_THUMB_UP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1451;
    public static final int MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_ON_NOTIFY_THUMB_DOWN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1452;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_THUMB_UP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1453;
    public static final int MEDIA_HMI_ALEX_PL_CNTRL_FRAG_IS_ADDED_FAILED_ON_NOTIFY_AUTH_STATE
            = MEDIA_HMI_HEADER_ID_START + 1454;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_THUMB_DOWN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1455;
    public static final int MEDIA_HMI_SRC_ALEXA_PLAY_CNTRL_UPDATE_PLAY_CONTROLS
            = MEDIA_HMI_HEADER_ID_START + 1456;
    public static final int MEDIA_HMI_SRC_ALEXA_PLAY_CNTRL_UPDATE_ALEXA_BUTTON
            = MEDIA_HMI_HEADER_ID_START + 1457;
    public static final int MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_PLAY_PAUSE_BUTTON_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1458;
    public static final int MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_NEXT_BUTTON_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1459;
    public static final int MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_PREV_BUTTON_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1460;
    public static final int MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_THUMB_UP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1461;
    public static final int MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_THUMB_DOWN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1462;
    public static final int MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_OPEN_ALEXA_SESSION
            = MEDIA_HMI_HEADER_ID_START + 1463;
    public static final int MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_GET_THUMB_UP_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1464;
    public static final int MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_GET_THUMB_DOWN_STATUS
            = MEDIA_HMI_HEADER_ID_START + 1465;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_TRK_CHNG
            = MEDIA_HMI_HEADER_ID_START + 1466;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_ALEXA_STATUS_MSG
            = MEDIA_HMI_HEADER_ID_START + 1467;
    public static final int MEDIA_HMI_STATUS_MSG_FRAG_CLEAR_ALEXA_STATUS_MSG
            = MEDIA_HMI_HEADER_ID_START + 1468;
    public static final int MEDIA_HMI_WIDGET_FRAGMENT_INITIALIZED
            = MEDIA_HMI_HEADER_ID_START + 1469;
    public static final int MEDIA_HMI_SERVICE_INTERFACE_LAUNCH
            = MEDIA_HMI_HEADER_ID_START + 1470;
    public static final int MEDIA_GET_DEVICE_TYPE
            = MEDIA_HMI_HEADER_ID_START + 1471;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_NFY_TUNE_KNOB_SCROLL_RIGHT
            = MEDIA_HMI_HEADER_ID_START + 1472;
    public static final int MEDIA_HMI_BASE_MDL_IMPL_NFY_TUNE_KNOB_SCROLL_LEFT
            = MEDIA_HMI_HEADER_ID_START + 1473;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SCROLL_RIGHT
            = MEDIA_HMI_HEADER_ID_START + 1474;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SKIP_NEXT
            = MEDIA_HMI_HEADER_ID_START + 1475;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SCROLL_LEFT
            = MEDIA_HMI_HEADER_ID_START + 1476;
    public static final int MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SKIP_PREV
            = MEDIA_HMI_HEADER_ID_START + 1477;
    public static final int MEDIA_HMI_BASE_MODEL_NOTIFY_EVENT
            = MEDIA_HMI_HEADER_ID_START + 1478;
    public static final int MEDIA_HMI_WIDGET_FRGMNT_CURRENT_ACTIVITY
            = MEDIA_HMI_HEADER_ID_START + 1479;
    public static final int MEDIA_HMI_METADATA_GET_TOPACTIVITY
            = MEDIA_HMI_HEADER_ID_START + 1480;
    public static final int MEDIA_NOTIFY_CONFIGURATION_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1481;
    public static final int MEDIA_HMI_SHORTCUT_FRAG_ON_CONFIG_CHANGE
            = MEDIA_HMI_HEADER_ID_START + 1482;
    public static final int MEDIA_HMI_BAL_FADE_FRAG_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1483;
    public static final int MEDIA_HMI_BAL_FADE_FRAG_RGR_GBL_LAYOUT_LSNR_ALIVE
            = MEDIA_HMI_HEADER_ID_START + 1484;
    public static final int MEDIA_HMI_BAL_FADE_FRAG_RGR_GBL_LAYOUT_LSNR_NEW
            = MEDIA_HMI_HEADER_ID_START + 1485;
    public static final int MEDIA_HMI_BAL_FADE_FRAG_UN_RGR_GBL_LAYOUT_LSNR
            = MEDIA_HMI_HEADER_ID_START + 1486;
    public static final int MEDIA_HMI_MEDIA_BALANCE_FADE_SPHERE_CENTER_POINT
            = MEDIA_HMI_HEADER_ID_START + 1487;
    public static final int MEDIA_HMI_BAL_FADE_LAYOUT_WIDTH_HEIGHT
            = MEDIA_HMI_HEADER_ID_START + 1488;
    public static final int MULTIPLE_BROWSE_ENTER_ACTION_IGNORED
            = MEDIA_HMI_HEADER_ID_START + 1489;

    /**
     * @brief MediaHmiLogIds constructor.
     */
    private MediaHmiLogIds() {
        //Private constructor for MediaHmiLogIds class
    }
}
