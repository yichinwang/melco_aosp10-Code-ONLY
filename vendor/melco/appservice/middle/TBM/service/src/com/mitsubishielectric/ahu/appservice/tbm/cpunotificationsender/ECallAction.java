/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

public enum ECallAction {
    NO_ACTION(0),
    INIZIATE(1),
    START(2),
    CANCEL(3),
    TERMINATE(4);

    private byte mValue;

    private ECallAction(int value) {
        mValue = (byte)value;
    }

    public byte getByte() {
        return mValue;
    }
}
