/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.epmd;

/** Enumerates StartupResult, received from EPMD */
public enum EStartupResult {
    NO_ERROR_NORMAL_OPERATION,
    NO_ERROR_UNDER_UPDATE,
    FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED,
    BOOTLOADER_IS_CORRUPTED,
    UNCONFIRMED;

    public static EStartupResult fromInt(int value) {
        if (value >= 0 && value < EStartupResult.values().length) {
            return EStartupResult.values()[value];
        } else {
            throw new IllegalArgumentException("Invalid argument received");
        }
    }
}
