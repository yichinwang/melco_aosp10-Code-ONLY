 /*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

public class SmmEvent {
    private ESmmEventType mSmmEventType;
    private String mStringData;
    private int mIntData;

    public SmmEvent(ESmmEventType type) {
        mSmmEventType = type;
    }

    public ESmmEventType getEventType() {
        return mSmmEventType;
    }

    public String getString() {
        return mStringData;
    }

    public int getInt() {
        return mIntData;
    }

    public SmmEvent setEventType(ESmmEventType type) {
        mSmmEventType = type;
        return this;
    }

    public SmmEvent setString(String data) {
        mStringData = data;
        return this;
    }

    public SmmEvent setInt(int data) {
        mIntData = data;
        return this;
    }
}
