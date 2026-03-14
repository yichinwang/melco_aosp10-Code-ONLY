/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

public class LogParameter {

    LogParameter(String name, int type, int size) {
        mName = name;
        mType = type;
        mSize = size;
    }

    private String mName;

    private int mType;

    private int mSize;

    public String getName() {
        return mName;
    }

    public int getType() {
        return mType;
    }

    public int getSize() {
        return mSize;
    }
}
