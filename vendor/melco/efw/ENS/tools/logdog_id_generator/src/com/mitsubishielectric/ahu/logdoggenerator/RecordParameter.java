package com.mitsubishielectric.ahu.logdoggenerator;

public class RecordParameter {

    private String mName;
    private int mType;
    private int mSize;

    RecordParameter(String name, int type, int size) {
        mName = name;
        mType = type;
        mSize = size;
    }

    public String getName() {
        return mName;
    }

    public int getSize() {
        return mSize;
    }

    public int getType() {
        return mType;
    }
}
