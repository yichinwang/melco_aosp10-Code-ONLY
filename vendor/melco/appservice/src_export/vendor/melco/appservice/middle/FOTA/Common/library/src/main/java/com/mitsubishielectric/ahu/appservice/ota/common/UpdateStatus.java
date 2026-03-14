/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common;

public enum UpdateStatus {
    SUCCESSFUL,
    FAILED,
    RUNNING;

    public static UpdateStatus fromInteger(int value) {
        switch(value) {
            case 0: return SUCCESSFUL;
            case 1: return FAILED;
            case 2: return RUNNING;
            default: return null;
        }
    }
}
