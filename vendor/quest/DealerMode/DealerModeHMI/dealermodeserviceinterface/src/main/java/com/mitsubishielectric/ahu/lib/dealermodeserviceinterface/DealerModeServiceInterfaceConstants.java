/**
 * @file DealerModeServiceInterfaceConstants.java
 * @brief DealerModeServiceInterfaceConstants class contains all the constants related to DealerModeService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.lib.dealermodeserviceinterface;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @brief DealerModeServiceInterfaceConstants class contains all the constants related to DealerModeService.
 */
public final class DealerModeServiceInterfaceConstants {

    /**
     * Constant for invalid value
     */
    public static final String INVALID_VALUE = "NA";


    /**
     * Default constructor.
     */
    private DealerModeServiceInterfaceConstants() {
        /**
         * Default constructor.
         */
    }


    /**
     * Constant for Dealer mode request Id
     */
    @IntDef({
            DealerModeKindId.HW_PART_NUMBER,
            DealerModeKindId.SW_VERSION_NUMBER,
            DealerModeKindId.SERIAL_NUMBER,
            DealerModeKindId.EQ_VERSION,
            DealerModeKindId.DOWNLOAD_EQ_SETTINGS,
            DealerModeKindId.EQ_SETTING_DATA,
            DealerModeKindId.EQ_SETTING_END_DATA,
            DealerModeKindId.EQ_SETTING_ERROR_DATA,
            DealerModeKindId.EQ_SETTING_DATA_COUNT,
            DealerModeKindId.EQ_SETTING_TIME_OUT,
            DealerModeKindId.USB_EJECT,
            DealerModeKindId.IGNITION_OFF,
            DealerModeKindId.DOWNLOAD_EQ_SETTINGS_NEXT_DATA,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DealerModeKindId {
        int HW_PART_NUMBER = 0;
        int SW_VERSION_NUMBER = 1;
        int SERIAL_NUMBER = 2;
        int EQ_VERSION = 3;
        int DOWNLOAD_EQ_SETTINGS = 4;
        int EQ_SETTING_DATA = 5;
        int EQ_SETTING_END_DATA = 6;
        int EQ_SETTING_ERROR_DATA = 7;
        int EQ_SETTING_DATA_COUNT = 8;
        int EQ_SETTING_TIME_OUT = 9;
        int USB_EJECT = 10;
        int IGNITION_OFF = 11;
        int DOWNLOAD_EQ_SETTINGS_NEXT_DATA = 12;
        int UART_CONNECTION = 13;

    }

    /**
     * Id for Sam Status.
     */

    @IntDef({
            SamStatus.PRESENT,
            SamStatus.ABSENT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SamStatus {
        int PRESENT = 1;
        int ABSENT = 0;
    }
}
