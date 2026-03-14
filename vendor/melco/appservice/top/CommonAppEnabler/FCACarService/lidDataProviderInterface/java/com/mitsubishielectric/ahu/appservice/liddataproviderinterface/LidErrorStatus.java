/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.liddataproviderinterface;

public enum LidErrorStatus {
    ERR_NONE,
    /** FcaCarService has not been initialized yet, try again after a while */
    ERR_AGAIN,
    /** The value of the requested LID is invalid (might be not actual) */
    ERR_INVALID,
    /** The requested LID is not supported in the current configuration of HU */
    ERR_NOT_SUPPORTED,
    /** Some system error on the FcaCarservice's side has occurred */
    ERR_GENERIC,
    /** NumberFormatException occured during parsing a string-represented
     *  numeric value (if it cannot be parsed to number of a LID type). */
    ERR_WRONG_NUMBER_FORMAT
}
