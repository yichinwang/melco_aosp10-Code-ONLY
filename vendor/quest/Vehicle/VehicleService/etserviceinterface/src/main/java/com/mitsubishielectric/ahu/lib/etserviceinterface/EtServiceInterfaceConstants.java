/**
 * @file       EtServiceInterfaceConstants.java
 * @brief      EtServiceInterfaceConstants class contains constants related to EtService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.lib.etserviceinterface;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief   EtServiceInterfaceConstants class contains constants related to EtService.
 */
public final class EtServiceInterfaceConstants {

    /**
     * Constant to denote EtService package name.
     */
    public static final String ET_SERVICE_PACKAGE_NAME =
        "com.mitsubishielectric.ahu.appservice.vehicleservice.etservice";

    /**
     * Constant to denote EtService class name.
     */
    public static final String ET_SERVICE_CLASS_NAME =
        "com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.EtService";

    /**
     * Constant for invalid External Temperature value.
     */
    public static final int INVALID_EXT_TEMP_VALUE = -1000;

    /**
     * Constant to store Temperature unit data position.
     */
    public static final int TEMPERATURE_UNIT_POSITION = 17;

    /**
     * @brief Constants for EtService kinds.
     */
    @IntDef({
        Kind.INVALID,

        Kind.ET_UNIT,
        Kind.ET_VALUE,

        Kind.ET_UNIT_ACK,
        Kind.ET_VALUE_ACK,

        Kind.ET_UNIT_ERR,
        Kind.ET_VALUE_ERR
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Kind {
        int INVALID  = -1;

        int ET_UNIT  = 0;
        int ET_VALUE  = 1;

        int ET_UNIT_ACK  = 300;
        int ET_VALUE_ACK  = 301;

        int ET_UNIT_ERR  = 600;
        int ET_VALUE_ERR  = 601;

    }

    /**
     * @brief Constants for EtService values.
     */
    @IntDef({
        Unit.INVALID,
        Unit.UNIT_CELSIUS,
        Unit.UNIT_FAHRENHEIT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Unit {
        int INVALID  = -1;
        int UNIT_CELSIUS  = 0;
        int UNIT_FAHRENHEIT  = 1;
    }

    /**
     * @brief Constants for EtService values.
     */
    @IntDef({
        ErrorStatus.INVALID,
        ErrorStatus.ERR_SEND_IN_UART,
        ErrorStatus.ERR_SEND_CMD_NOT_EXIST,
        ErrorStatus.ERR_SEND_PERMISSION_DENIED,
        ErrorStatus.ERR_SUBS_CMD_PERMISSION_DENIED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ErrorStatus {
        int INVALID  = -1;
        int ERR_SEND_IN_UART = 0;
        int ERR_SEND_CMD_NOT_EXIST = 1;
        int ERR_SEND_PERMISSION_DENIED = 2;
        int ERR_SUBS_CMD_PERMISSION_DENIED = 3;
    }

    /**
     * @brief Constants for EtService values.
     */
    @IntDef({
        Acknowledgement.INVALID,
        Acknowledgement.ACK_OK,
        Acknowledgement.ACK_KO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Acknowledgement {
        int INVALID  = -1;
        int ACK_KO = 0;
        int ACK_OK = 1;
    }

    /**
     * Default constructor.
     */
    private EtServiceInterfaceConstants() {
        /**
         * Default constructor.
         */
    }

}
