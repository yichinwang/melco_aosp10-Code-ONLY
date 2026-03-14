/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

/**
 * The class providing definition value.
 */
public class PopupConstants {
    /**
     * Minimum display priority.
     */
    public static final int SHOW_PRIORITY_MIN = 1;
    /**
     * Maximum display priority.
     */
    public static final int SHOW_PRIORITY_MAX = 10;

    /**
     * Removal type "remain".
     */
    public static final int REMOVAL_TYPE_REMAIN = 1;
    /**
     * Removal type "dispose".
     */
    public static final int REMOVAL_TYPE_DISPOSE = 2;

    /**
     * Reason of deletion - another popup display.
     */
    public static final int DISPOSE_OTHER_REQUEST = 0;
    /**
     * Reason of deletion - duration timed out.
     */
    public static final int DISPOSE_EXPIRED = 1;
    /**
     * Reason of deletion - cancel request by App.
     */
    public static final int DISPOSE_CANCELED = 2;
    /**
     * Reason of deletion - touch outside.
     */
    public static final int DISPOSE_TOUCH_OUTSIDE = 3;
    /**
     * Reason of deletion - error of view construction.
     */
    public static final int ERROR_REMOTE_VIEWS = 4;

    /**
     * Minimum time of duration.
     */
    public static final int DISPLAY_TIME_MIN = 0;
    /**
     * Maximum time of duration.
     */
    public static final int DISPLAY_TIME_MAX = 999 * 1000;
    /**
     * A value is not set.
     */
    public static final int NOT_SET_VALUE = Integer.MIN_VALUE;
    /**
     * Display status of popup - shown.
     */
    public static final int DISPLAY_STATUS_SHOW = 0;
    /**
     * Display status of popup - suspended.
     */
    public static final int DISPLAY_STATUS_REMAIN = 1;
    /**
     * Display status of popup - disposed.
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;
    /**
     * Display status of popup - error.
     */
    public static final int DISPLAY_STATUS_ERROR = 3;
    /**
     * Same priority popup judgement.
     */
    public static final boolean SAME_PRIORITY_POPUP_AFTER_WIN = false;
    /**
     * Minumum Display time valid when same priority judge.
     */
    public static final boolean SAME_PRIORITY_POPUP_APPLY_MINIMUM_DISPLAY_TIME = false;
    /**
     * Default minumum display time is display time.
     */
    public static final boolean DEFAULT_MINIMUM_DISPLAY_TIME_IS_DISPLAY_TIME = true;
    /**
     * Identifier of Popup background region - background is not present.
     */
    public static final int WINDOW_BACKGROUND_NONE = 0;
    /**
     * Identifier of Popup background region - background is transparent.
     */
    public static final int WINDOW_BACKGROUND_TRANSPARENT = 1;
    /**
     * Identifier of Popup background region - background with shade.
     */
    public static final int WINDOW_BACKGROUND_SHADE = 2;

    private PopupConstants() {
    }
}
