/*
 * @file       CommonControlLoger.java
 * @brief      Class for handling the images and string from a common location
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.common;

/**
 * @brief Common control Logger constants
 */
public class CommonControlLoggerConstants {

    /**
     *Header id start from 11.id 0 to 10 reserved for common log like null pointer exception.
     *Log id from 1 to 1000 reserved for common control
     */
    public static final int HEADER_ID_START = 10;

    /**
     * Common control Multi pager fragment Change
     */
    public static final int MULTIPAGER_FRAGMENT_PAGE_CHANGE_LISTENER_ADDED = HEADER_ID_START + 1;
    /**
     * Common control Multi pager fragment Change listener
     */
    public static final int MULTIPAGER_FRAGMENT_PAGE_CHANGE_LISTENER_NOT_ADDED = HEADER_ID_START + 2;
    /**
     * Common control multipager Fragment Added
     */
    public static final int MULTIPAGER_FRAGMENT_PAGE_ADDED = HEADER_ID_START + 3;
    /**
     * Common control multipager Fragment position out of bound
     */
    public static final int MULTIPAGER_FRAGMENT_POSITION_OUT_OF_BOUND = HEADER_ID_START + 4;
    /**
     * Common control multipager Fragment Multipager is not initialized
     */
    public static final int MULTIPAGER_FRAGMENT_MULTIPAGER_IS_NOT_INITIALISED = HEADER_ID_START + 5;
    /**
     * Common control multipager Fragment tab index
     */
    public static final int MULTIPAGER_TAB_SWITCHING_TO = HEADER_ID_START + 6;
    /**
     * Common control multipager Fragment tab disabled
     */
    public static final int MULTIPAGER_TAB_SWITCHING_DISABLED_TO = HEADER_ID_START + 7;
    /**
     * Common control multipager Fragment Initial tab
     */
    public static final int MULTIPAGER_FRAGMENT_INITIAL_TAB = HEADER_ID_START + 8;
    /**
     * Common control multipager Fragment Fragment not initialized
     */
    public static final int MULTIPAGER_FRAGMENT_NOT_INITIALISED = HEADER_ID_START + 9;
    /**
     * Common control multipager Fragment Remove tab
     */
    public static final int MULTIPAGER_FRAGMENT_CANT_REMOVE_ACTIVE_TAB = HEADER_ID_START + 10;
    /**
     * Common control multipager Fragment Disable tab
     */
    public static final int MULTIPAGER_FRAGMENT_CANT_DISABLE_ACTIVE_TAB = HEADER_ID_START + 11;
    /**
     * Common control multipager Fragment Multipager current tab
     */
    public static final int MULTIPAGER_FRAGMENT_ADD_AND_DISPLAY_CURRENT_TAB = HEADER_ID_START + 12;
    /**
     * Common control multipager Fragment page title not set
     */
    public static final int MULTIPAGER_FRAGMENT_PAGE_TITLE_NOT_SET = HEADER_ID_START + 13;
    /**
     * Common control multipager Fragment page initialzed
     */
    public static final int MULTIPAGER_FRAGMENT_PAGE_INITIALIZED = HEADER_ID_START + 14;
    /**
     * Common control Tabitemview button click
     */
    public static final int TAB_ITEM_VIEW_BUTTON_CLICK = HEADER_ID_START + 15;
    /**
     * Common control Tab View title not set
     */
    public static final int TAB_VIEW_TITLE_NOT_SET_EMPTY_TITLE = HEADER_ID_START + 16;
    /**
     * Common control Tab View index out of bound
     */
    public static final int TAB_VIEW_INDEX_OUT_OF_BOUND = HEADER_ID_START + 17;
    /**
     * Common control Tab View listener added
     */
    public static final int TAB_VIEW_LISTENER_ALREADY_ADDED = HEADER_ID_START + 18;
    /**
     * Common control Tab View tab details
     */
    public static final int TAB_VIEW_TAB_DETAILS = HEADER_ID_START + 19;
    /**
     * Common control Tab View currently selected tab position
     */
    public static final int TAB_VIEW_TAB_CURRENT_ITEM = HEADER_ID_START + 20;
    /**
     * Common control Scroll fragment selected position details
     */
    public static final int SCROLL_FRAGMENT_SCROLL_POSITION = HEADER_ID_START + 21;
    /**
     * Common control Scroll fragment selected position details
     */
    public static final int SCROLL_FRAGMENT_INVALID_TOUCH_EVENT_FOR_INCREASE_BUTTON = HEADER_ID_START + 22;
    /**
     * Common control Scroll fragment selected position details
     */
    public static final int SCROLL_FRAGMENT_INVALID_TOUCH_EVENT_FOR_DECREASE_BUTTON = HEADER_ID_START + 23;
    /**
     * Common control Scroll fragment selected position details
     */
    public static final int SCROLL_FRAGMENT_INVALID_TOUCH_EVENT_FOR_SCROLL_HANDLE = HEADER_ID_START + 24;
    /**
     * Common control tune-knob adapter scroll left event.
     */
    public static final int TUNE_KNOB_ADAPTER_SCROLL_LEFT = HEADER_ID_START + 25;
    /**
     * Common control tune-knob adapter scroll right event.
     */
    public static final int TUNE_KNOB_ADAPTER_SCROLL_RIGHT = HEADER_ID_START + 26;
    /**
     * Common control tune-knob adapter browse enter.
     */
    public static final int TUNE_KNOB_ADAPTER_BROWSE_ENTER = HEADER_ID_START + 27;
    /**
     * Common control tune-knob adapter cursor removed for the position.
     */
    public static final int TUNE_KNOB_ADAPTER_REMOVED_CURSOR = HEADER_ID_START + 28;
    /**
     * Common control tune-knob adapter cursor hided for the position.
     */
    public static final int TUNE_KNOB_ADAPTER_HIDE_CURSOR = HEADER_ID_START + 29;

    /**
     * Common control bankScroll pages values
     */
    public static final int BANK_SCROLL_LOAD_DATA = HEADER_ID_START + 30;

    public static final int BANK_SCROLL_LOAD_PAGE_IS_BTN_TEXT_WITH_ICON = HEADER_ID_START + 31;

    public static final int BANK_SCROLL_SET_UP_BUTTON_VISIBILITY_INDEX = HEADER_ID_START + 32;

    public static final int BANK_SCROLL_SET_DOWN_BUTTON_VISIBILITY_INDEX = HEADER_ID_START + 33;

    /**
     * Common control multipager Fragment tab index
     */
    public static final int MULTIPAGER_FRAGMENT_HIDE_TAB = HEADER_ID_START + 34;
    public static final int BANKSCROLL_EXCEPTION_SET_ENABLE_BUTTONS = HEADER_ID_START + 36;

    private CommonControlLoggerConstants() {
        throw new IllegalStateException("Utility class");
    }

}
