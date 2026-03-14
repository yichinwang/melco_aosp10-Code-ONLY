/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

/** Enumerates status from AMM */
public enum EStartStopStreamResult {
    /** These values MUST be kept in sync with EStartStopStreamResult in types.hal in EPMD! */
    NO_ERROR,
    USB_DISCONNECTED,
    START_STOP_STREAMING_CMD_FAILED,
    LAN9360_RESPONSES_ERROR,
    OTHER_ERROR;

    public static EStartStopStreamResult fromInt(int value) {
        return EStartStopStreamResult.values()[value];
    }
}
