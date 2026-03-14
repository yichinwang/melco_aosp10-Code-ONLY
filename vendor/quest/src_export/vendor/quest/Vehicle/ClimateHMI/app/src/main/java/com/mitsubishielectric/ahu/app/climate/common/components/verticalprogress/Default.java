/**
 * @file       Default.java
 * @brief      Default class to provide the progress default value.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components.verticalprogress;

import android.graphics.Color;

/**
 * @biref Interface class for the default value.
 */
interface Default {

    /**
     * Default progress color.
     */
    int FIRST_DEFAULT_COLOR = Color.WHITE;

    /**
     * Default progress color.
     */
    int SECOND_DEFAULT_COLOR = Color.WHITE;

    /**
     * Default anim duration color.
     */
    int DEFAULT_ANIM_DURATION = 50;

    /**
     * Default progress max value.
     */
    int DEFAULT_MAX =  100;

    /**
     * Default progress min value.
     */
    int DEFAULT_MIN =  0;

    /**
     * Default progress width.
     */
    int DEFAULT_PROGRESS_WIDTH = 10;

    /**
     * Default progress arc factor.
     */
    int THUMB_ARC_FACTOR = 4;

    /**
     * Default progress touch arc factor.
     */
    int THUMB_ARC_TOUCH_FACTOR = 5;

    /**
     * Default progress padding top and bottom.
     */
    int DEFAULT_PADDING = 10;

    /**
     * Default value.
     */
    int DEFAULT_VALUE = 0;

    /**
     * Default value.
     */
    int DEFAULT_DIVIDER = 2;

    /**
     * Default value.
     */
    boolean CLICK_ACTION_DISABLE = false;

    /**
     * Default value.
     */
    boolean CLICK_ACTION_ENABLE = true;

    /**
     * Default anim duration color.
     */
    int CLICKED_THRESHOLD = 20;

    /**
     * Default value.
     */
    int DEFAULT_TEXT_COLOR = Color.WHITE;

    /**
     * Default divider
     */
    int DEFAULT_TEXT_DIVIDER = 2;

    /**
     * Default value.
     */
    boolean FINGER_MOVED_OUT = false;

    /**
     * Default value.
     */
    boolean FINGER_MOVED_IN = true;
}

