/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

public final class LidValue implements Parcelable {
    public static final int TYPE_ERR_NOT_SUPPORTED = -1;
    public static final int TYPE_ERR_GENERIC = 0;
    public static final int TYPE_INT = 1;
    public static final int TYPE_FLOAT = 2;

    private String name;
    private int type = TYPE_ERR_GENERIC;
    private Number numValue;

    public String name() {
        return name;
    }

    public int type() {
        return type;
    }

    public int intValue() throws ClassCastException {
        if (type != TYPE_INT) {
            throw new ClassCastException();
        }

        return numValue.intValue();
    }

    public float floatValue() throws ClassCastException {
        if (type != TYPE_FLOAT) {
            throw new ClassCastException();
        }

        return numValue.floatValue();
    }

    public static final Parcelable.Creator<LidValue> CREATOR = new Parcelable.Creator<LidValue>() {
        public LidValue createFromParcel(Parcel in) {
            return new LidValue(in);
        }

        public LidValue[] newArray(int size) {
            return new LidValue[size];
        }
    };

    public static LidValue CreateErrNotSupported(String name) {
        LidValue result = new LidValue();
        result.name = name;
        result.type = TYPE_ERR_NOT_SUPPORTED;
        return result;
    }

    public static LidValue CreateErrGeneric(String name) {
        LidValue result = new LidValue();
        result.name = name;
        result.type = TYPE_ERR_GENERIC;
        return result;
    }

    public LidValue() {
    }

    public LidValue(String name, int value) {
        this.name = name;
        this.type = TYPE_INT;
        this.numValue = new Integer(value);
    }

    public LidValue(String name, float value) {
        this.name = name;
        this.type = TYPE_FLOAT;
        this.numValue = new Float(value);
    }

    private LidValue(Parcel in) {
        readFromParcel(in);
    }

    public void writeToParcel(Parcel out, int flags) {
        out.writeString(name);
        out.writeInt(type);
        switch (type) {
        case TYPE_INT:
            out.writeInt(numValue.intValue());
            break;
        case TYPE_FLOAT:
            out.writeFloat(numValue.floatValue());
            break;
        }
    }

    public void readFromParcel(Parcel in) {
        name = in.readString();
        type = in.readInt();
        switch (type) {
        case TYPE_INT:
            numValue = new Integer(in.readInt());
            break;
        case TYPE_FLOAT:
            numValue = new Float(in.readFloat());
            break;
        }
    }

    public int describeContents() {
        return 0;
    }
}
