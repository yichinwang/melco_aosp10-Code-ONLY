/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

public enum ECallRequest {
    CALL_REQUEST_NO_CALL(0),
    CALL_REQUEST_E_CALL(1),
    CALL_REQUEST_B_CALL(2),
    CALL_REQUEST_B1_CALL(3),
    CALL_REQUEST_B2_CALL(4),
    CALL_REQUEST_B3_CALL(5),
    CALL_REQUEST_IVA_CALL(6),
    CALL_REQUEST_B4_CALL(7);

    private final byte mValue;

    ECallRequest(int value) {
        mValue = (byte)value;
    }

    public byte getByte() {
        return mValue;
    }
}
