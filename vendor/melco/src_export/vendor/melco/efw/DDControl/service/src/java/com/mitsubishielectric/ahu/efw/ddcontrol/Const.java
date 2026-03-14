/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

public final class Const {
    public static final String DIAGNOSTIC_PERMISSION =
            "com.mitsubishielectric.ahu.efw.ddcontrol.permission.TEMPORARY_DISABLE";

    // V-CPU commands
    public static final int VEHICLE_SPEED_NOTIFICATION = 0xF980;
    public static final int PARKING_BREAK_NOTIFICATION = 0xF984;
    public static final int PARKING_BREAK_REQUEST = 0xF904;
    public static final int SHIFT_LEVER_POSITION_NOTIFICATION = 0xF986;
    public static final int SHIFT_LEVER_POSITION_REQUEST = 0xF906;

    public static final long CPU_COMM_MESSAGE_MISSING_MAX_INTERVAL_MS = 3000;
    public static final long TIMER_PERIOD_MS = 100;
    // Speed value = 5121 (SPEED_UNKNOWN_VALUE),
    // see Inter-CPU_message_design_document, Sheet Cmd-F9;F:30, we should treat
    // it as an unknown value. This is a special case, DDC should not restrict operation.
    public static final int SPEED_UNKNOWN_VALUE = 5121;
    public static final int SPEED_VSO_SIG_SNA = 5120;
    public static final int UNIT_OF_VEHICLE_SPEED_MPH = 1;
    public static final int UNIT_OF_VEHICLE_SPEED_KPH = 0;
    public static final double KILOMETERS_IN_MILE = 1.609;
    public static final int DECIMAL_ORDER_OF_MATH_MAGNITUDE = 10;
    public static final int SIZE_OF_SPEED_CMD_DATA = 6;
    public static final int SIZE_OF_SHIFT_LEVER_CMD_DATA = 2;
    public static final int MAX_VALID_VEHICLE_SPEED = 5120;
    public static final int MIN_VALID_VEHICLE_SPEED = 0;
    public static final long NAN_VALUE_OF_TIMESTAMP = -1;
    public static final int NUMBER_OF_THREADS = 1;
    public static final boolean IS_DDC_ENABLED_BY_DEFAULT = true;

    public static final ERestrictionState DEFAULT_JUDGMENT_STATE_VALUE =
            ERestrictionState.NOT_RESTRICTED;

    public static final String LOGDOG_SERIAL_PROPERTY = "persistent.ddc.enable.logdog.serial";

    public static final int DEFAULT_TYPE2_MAX_SPEED_THRESHOLD = 0;
    public static final int DEFAULT_TYPE2_MIN_TIME_THRESHOLD = 1;
    public static final int DEFAULT_TYPE3_MIN_TIME_THRESHOLD = 1;
    public static final int DEFAULT_TYPE4_RESTRICTION_CANCELLATION_SPEED = 30;
    public static final int DEFAULT_TYPE4_RESTRICTION_MAX_SPEED = 50;
    public static final int DEFAULT_TYPE5_RESTRICTION_CANCELLATION_SPEED = 0;
    public static final int DEFAULT_TYPE5_RESTRICTION_MAX_SPEED = 1;
    public static final int DEFAULT_TYPE6_RESTRICTION_CANCELLATION_SPEED = 0;
    public static final int DEFAULT_TYPE6_RESTRICTION_MAX_SPEED = 1;
    public static final int DEFAULT_TYPE7_RESTRICTION_CANCELLATION_SPEED = 0;
    public static final int DEFAULT_TYPE7_RESTRICTION_MAX_SPEED = 1;

    public static final byte CAN_P_NET = 3;
    public static final ECanArchitecture DEFAULT_CAN_ARCH = ECanArchitecture.COMMON;

    public static final boolean DEFAULT_GEARBOX = false;
    public static final boolean AUTOMATIC_GEARBOX = true;
    public static final boolean MANUAL_GEARBOX = DEFAULT_GEARBOX;

    public static final byte GEARBOX_MTX = 1;
    public static final byte GEARBOX_MTA = 2;
    public static final byte GEARBOX_DDCT = 3;
    public static final byte GEARBOX_ATX = 4;
    public static final byte GEARBOX_P_NET_AUTOMATIC = 0;
    public static final byte GEARBOX_P_NET_MANUAL = 1;
}
