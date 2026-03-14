/**
 * @file        CommonControlConstants.java
 * @brief       Class contains constants related to common components
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony Augustine
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.common;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief Class contains constants related to common components
 */
public final class CommonControlConstants {

    /**
     * TAG constant for logging
     */
    public static final String TAG = "COMMON";

    /**
     *Constant for logging View is null
     */
    public static final String VIEW_IS_NULL = "View is null";
    /**
     *    Constant for logging callback when value changed
     */
    public static final String COMMON_LIST_ADAPTER_CALLBACK = "Value changed callbacks not added";

    /**
     *    Constant for logging if recyclerview is null
     */
    public static final String RECYCLERVIEW_IS_NULL = "recyclerView is null";
    /**
     * Constant for representing available tab alpha in multipager tablayout
     */
    public static final float AVAILABLE_TAB_ALPHA = 1.0F;

    /**
     * Constant for representing unavailable tab alpha in multipager tablayout
     */
    public static final float UNAVAILABLE_TAB_ALPHA = 0.4F;

    /**
     * Constant stores value for invalid page of multipager.
     */
    public static final int INVALID_PAGE = -1;

    /**
     * Constant stores value for index for first page of multipager.
     */
    public static final int FIRST_PAGE = 0;

    /**
     * Constant stores default scroll offset value.
     */
    public static final int SCROLL_DEFAULT_OFFSET = 1;

    /**
     * Constant stores number of items to be displayed.
     */
    public static final int VISIBLE_ITEM_COUNT = 3;

    /**
     * Constant representing empty string.
     */
    public static final String EMPTY_STRING = "";

    /**
     *Constant stores array length zero.
     */
    public static final int LENGTH_ZERO = 0;

    /**
     *Constant stores array index vale zero.
     */
    public static final int INDEX_ZERO = 0;

    /**
     *Constant to stores boolean value true.
     */
    public static final boolean TRUE = true;


    /**
     *Constant to stores boolean value false.
     */
    public static final boolean FALSE = false;

    /**
     * Constant to store id for list scroller up button.
     */
    public static final int UP_BUTTON = 1;

    /**
     * Constant to store id for list scroller down button.
     */
    public static final int DOWN_BUTTON = 2;

    /**
     * Constant to store id for both up and down button.
     */
    public static final int UP_AND_DOWN_BUTTON = 3;

    /**
     * Constant to store id for both up and down button
     * to handle item in between screens size.
     */
    public static final int UP_DOWN_BUTTON = 4;

    /**
     * Static final int to store delay of cursor movement for tune knob.
     */
    public static final int DELAY_CURSOR_SCROLL = 10;

    /**
     * Static final int to store delay for browse enter action
     */
    public static final int BROWSE_ENTER_ACTION_DELAY = 200;

    /**
     * Instance to store the audio setting min position
     */
    public static final int AUDIO_SETTING_MIN = 0;

    /**
     * Instance to store the Aux max position
     */
    public static final int AUDIO_SETTING_AUX_MAX = 6;

    /**
     * Instance to store the equalizer max position
     */
    public static final int AUDIO_SETTING_EQL_MAX = 18;

    /**
     * Constant to store first item position.
     */
    public static final int CONST_ONE = 1;

    /**
     * Constant to store resource type string
     */
    public static final String RESOURSE_TYPE_STRING = "string";

    /**
     * Constant to store resource type color
     */
    public static final String RESOURSE_TYPE_COLOR = "color";

    /**
     * Constant to store resource type drawable
     */
    public static final String RESOURSE_TYPE_DRAWABLE = "drawable";

    /**
     * Constant to log thumb height
     */
    public static final String LOG_THUMB_HEIGHT = "thumb height is in between"
            + " scrollbar height and minimum scrollbar height";
    /**
     * Constant to store color value
     */
    public static final String COLOR_DISABLED = "color_disabled";
    public static final String COLOR_SELECTED = "color_selected";
    public static final String COLOR_BACKGROUND_SECONDARY = "color_background_secondary";
    public static final String COMMON_LIST_SELECTOR = "common_list_selector";

    /**
     * Constant to store bank scroller values starts
     */
    public static final int BANK_SCROLLER_START = 1;
    public static final int BANK_SCROLLER_INDEX_ZERO = 0;
    public static final int BANK_SCROLLER_INDEX_ONE = 1;
    public static final int BANK_SCROLLER_INDEX_TWO = 2;
    public static final int BANK_SCROLLER_INDEX_RESET = -1;
    public static final int BANK_SCROLL_PER_PAGE_SIZE_FOR_BUTTON = 3;
    public static final int BANK_SCROLL_PER_PAGE_SIZE_FOR_EIGHT_POINT_FOUR_BUTTON = 4;
    public static final int BANK_SCROLL_PER_PAGE_SIZE_FOR_IMG_BUTTON = 2;
    public static final int BANK_SCROLL_FIRST_PAGE_SIZE_BTN = 4;
    public static final int BANK_SCROLL_FIRST_PAGE_SIZE_FOR_EIGHT_POINT_FOUR_BUTTON = 5;
    public static final int BANK_SCROLL_FIRST_PAGE_SIZE_IMG_BTN = 3;
    public static final int BANK_SCROLL_FIRST_PAGE_SIZE_IMG_BTN_FOR_EIGHT_POINT_FOUR = 4;
    public static final String BANK_SCROLLER_BUTTON_TITLES = "buttonTitles";
    public static final String BANK_SCROLLER_ITEMS_PER_PAGE = "itemsPerPage";
    public static final String BANK_SCROLLER_DEFAULT_COLOR = "defaultColor";
    public static final String BANK_SCROLLER_SELECTED_COLOR = "selectedColor";
    public static final String BANK_SCROLLER_ICON_IDS = "iconIds";
    public static final String BANK_SCROLLER_BTN_IDS_TO_DISABLE = "buttonIdsToDisable";
    public static final String BANK_SCROLLER_BUTTON_SELECTOR = "buttonSelector";
    public static final String BANK_SCROLLER_UP_BUTTON_SELECTOR = "upButtonSelector";
    public static final String BANK_SCROLLER_DOWN_BUTTON_SELECTOR = "downButtonSelector";
    public static final String BANK_SCROLLER_SELECTED_BUTTON_ID = "selectedButtonId";
    public static final String BANK_SCROLLER_SELETOR_DISABLED = "_disabled";


    /*Constant to store bank scroller values ends*/

    /**
     * Constants for screen size
     */

    @IntDef({ScreenSize.SEVEN_INCH, ScreenSize.EIGHT_INCH, ScreenSize.NINE_INCH,
            ScreenSize.TEN_INCH, ScreenSize.TEN_POINT_TWO_FIVE_INCH})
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
     * @brief Private constructor to disable the object initialization
     */
    private CommonControlConstants() {

    }
}
