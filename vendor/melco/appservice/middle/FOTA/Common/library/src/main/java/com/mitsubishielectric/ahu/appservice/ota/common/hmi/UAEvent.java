/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

public class UAEvent {

    private EUAEvent mEventType;
    private String   mStringData;
    private float    mFloatData;
    private int      mIntData;

    public UAEvent setEventType(EUAEvent type) {
        mEventType = type;
        return this;
    }

    public UAEvent setStringData(String data) {
        mStringData = data;
        return this;
    }

    public UAEvent setFloatData(float data) {
        mFloatData = data;
        return this;
    }

    public UAEvent setIntData(int data) {
        mIntData = data;
        return this;
    }

    public EUAEvent getEventType() {
        return mEventType;
    }

    public String getStringData() {
        return mStringData;
    }

    public float getFloatData() {
        return mFloatData;
    }

    public int getIntData() {
        return mIntData;
    }
}