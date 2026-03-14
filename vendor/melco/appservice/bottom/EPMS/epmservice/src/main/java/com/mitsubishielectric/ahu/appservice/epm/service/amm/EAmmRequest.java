/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

/** Enumerates requests from AMM */
public enum EAmmRequest {
    START_STREAM, // Start stream request
    STOP_STREAM; // Stop stream request

    public static EAmmRequest fromInt(int value) {
        return EAmmRequest.values()[value];
    }
}
