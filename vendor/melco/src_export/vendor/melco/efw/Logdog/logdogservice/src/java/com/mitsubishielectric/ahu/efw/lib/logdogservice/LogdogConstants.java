/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

/**
 * The class providing definition value.
 */
public class LogdogConstants {

    private LogdogConstants() {
        throw new IllegalStateException("Constant class");
    }

    ////////////////////////////////////////////////////////////
    // Constants for Logdog daemon interface
    ////////////////////////////////////////////////////////////
    // (1) Log output media type
    ////////////////////////////////////////////////////////////
    /**
     * Output media type: none
     */
    public static final int OUTPUT_KIND_NONE                = 0;

    /**
     * Output media type: External logger
     */
    public static final int OUTPUT_KIND_EXTERNALLOGGER      = 1;

    /**
     * Output media type: USB memory
     */
    public static final int OUTPUT_KIND_USB_MEMORY          = 2;

    /**
     * Output media type: SD card
     */
    public static final int OUTPUT_KIND_SD_CARD             = 3;

    /**
     * Output media type: eMMC
     */
    public static final int OUTPUT_KIND_UFS                 = 4;

    /**
     * Output media type: Standard
     */
    public static final int OUTPUT_KIND_STANDARD            = 9;

    ////////////////////////////////////////////////////////////
    // (2) Object type for backup request
    ////////////////////////////////////////////////////////////
    /**
     * Additional info to backup type: none
     */
    public static final int EXT_KIND_NONE                   = 0;

    /**
     * Additional info to backup type: Getting snapshot only
     */
    public static final int EXT_KIND_SNAPSHOT               = 1;

    /**
     * Additional info to backup type: Getting log only
     */
    public static final int EXT_KIND_LOGGET                 = 2;

    /**
     * Additional info to backup type: Getting both snapshot and log
     */
    public static final int EXT_KIND_SNAPSHOTANDLOGGET      = 3;

    /**
     * Additional info to backup type: Getting screencapture
     */
    public static final int LDD_EXT_KIND_SCREENCAPTURE      = 4;

    /**
     * Object type for backup request: periodic logging
     */
    public static final int EXT_KIND_PERIODIC = 5;

    ////////////////////////////////////////////////////////////
    // (3) Backup trigger type
    ////////////////////////////////////////////////////////////
    /**
     * Backup trigger type: none
     */
    public static final int TRIGGER_TYPE_NONE               = 0;

    /**
     * Backup trigger type: External device detection (USB or SD card)
     */
    public static final int TRIGGER_TYPE_USB                = 1;

    /**
     * Backup trigger type: Request from Diag
     */
    public static final int TRIGGER_TYPE_DIAG               = 2;

    /**
     * Backup trigger type: Reset
     */
    public static final int TRIGGER_TYPE_RESET              = 5;

    /**
     * Backup trigger type: Other sources
     */
    public static final int TRIGGER_TYPE_OTHER              = 9;

    ////////////////////////////////////////////////////////////
    // (4) Reason of backup setting failure
    ////////////////////////////////////////////////////////////
    /**
     * Reason of backup setting failure: none
     */
    public static final int ENABLE_INFO_NONE                       = 0;

    /**
     * Reason of backup setting failure: capturing screenshot failed
     */
    public static final int ENABLE_INFO_SCREENSHOT_FAILED          = -1;

    /**
     * Reason of backup setting failure: USB not inserted
     */
    public static final int ENABLE_INFO_NOT_INSERTED               = -2;

    /**
     * Reason of backup setting failure: media busy
     */
    public static final int ENABLE_INFO_BUSY                       = -3;

    /**
     * Reason of backup setting failure: media size error
     */
    public static final int ENABLE_INFO_SIZE_ERROR                 = -4;

    /**
     * Reason of backup setting failure: invalid argument(s)
     */
    public static final int ENABLE_INFO_INVLD_ARG                  = -5;

    /**
     * Reason of backup setting failure: during suspended
     */
    public static final int ENABLE_INFO_DURING_SUSPENDED           = -6;

    /**
     * Reason of backup setting failure: External Logger disabled
     */
    public static final int ENABLE_INFO_EXTERNALLOGGER_DISABLED    = -7;

    /**
     * Reason of backup setting failure: other
     */
    public static final int ENABLE_INFO_OTHER                      = -10;

    ////////////////////////////////////////////////////////////
    // (5) priority
    ////////////////////////////////////////////////////////////
    /**
     * LogdogLogRequest priority: RESET (Higher than PRIORITY_HIGH)
     */
    public static final int PRIORITY_RESET                  = 1;

    /**
     * LogdogLogRequest priority: HIGH
     */
    public static final int PRIORITY_HIGH                   = 2;

    /**
     * LogdogLogRequest priority: LOW
     */
    public static final int PRIORITY_LOW                    = 3;

    ////////////////////////////////////////////////////////////
    // (X) Depricated: for notification of configration change
    ////////////////////////////////////////////////////////////
    /**
     * Logdog config: Cyclic log saved in volatile memory enabled
     * (This constant may be replaced with what is defined in VehicleConfigList.)
     */
    public static final String LOGDOG_CYCLIC_RAM_SAVE       = "LOGDOG_CYCLIC_RAM_SAVE";

    /**
     * Logdog config: Logcat log saved in volatile memory enabled
     * (This constant may be replaced with what is defined in VehicleConfigList.)
     */
    public static final String LOGDOG_LOGCAT_RAM_SAVE       = "LOGDOG_LOGCAT_RAM_SAVE";

    /**
     * Logdog config: Kmsg log saved in volatile memory enabled
     * (This constant may be replaced with what is defined in VehicleConfigList.)
     */
    public static final String LOGDOG_KMSG_RAM_SAVE         = "LOGDOG_KMSG_RAM_SAVE";

    /**
     * Logdog config: Adb output of Logdog serial enabled
     * (This constant may be replaced with what is defined in VehicleConfigList.)
     */
    public static final String LOGDOG_SERIAL_ADB_OUTPUT     = "LOGDOG_SERIAL_ADB_OUTPUT";
}
