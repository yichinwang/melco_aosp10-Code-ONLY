/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddpopup;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public class Constants {
    public static final int INVALID_RECEIPT = -1;
    public static final int INVALID_TYPE = -1;
    public static final int INVALID_POSITION = -1;
    public static final long EXTENDED_SERVICE_BINDER_HANDLER_DELAY = 1000;
    public static final String CANCEL_POPUP = "Cancel";
    public static final String ACTION_DDL_BUTTON_CLICK_OK = "ACTION_DDL_BUTTON_CLICK_OK";
    public static final String ACTION_DDL_BUTTON_CLICK_CLOSE = "ACTION_DDL_BUTTON_CLICK_CLOSE";
    public static final int POPUP_PRIORITY = 4;
    public static final int POPUP_DISPLAY_TIME_DEFAULT = 0;
    /**
     * Constants used for the Driver Distraction States
     */
    public static final int DRIVER_DISTRACTION_STATE_RESTRICTED = JudgmentState.RESTRICTED;
    public static final int DRIVER_DISTRACTION_STATE_NOT_RESTRICTED = JudgmentState.NOT_RESTRICTED;

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    @IntDef({JudgmentState.RESTRICTED,
            JudgmentState.NOT_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentState {
        int NOT_RESTRICTED = 0;
        int RESTRICTED = 1;
    }
}
