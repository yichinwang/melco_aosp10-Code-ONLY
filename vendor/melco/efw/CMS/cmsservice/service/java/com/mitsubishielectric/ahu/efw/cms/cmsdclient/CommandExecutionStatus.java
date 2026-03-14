/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

public enum CommandExecutionStatus {
    OK,
    FAIL;

    public byte toByte() {
        return (byte) ordinal();
    }
}
