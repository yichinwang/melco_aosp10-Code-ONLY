/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.liddataproviderinterface;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * Use the following guideline to properly use this DTO:
 *
 * 1) ILidDataProvider.getLidValue():
 *        1.1) "boolean isError()" - to check whether any error occured while fetching LID data;
 *        1.2) "LidErrorStatus getError()" - to get an error code;
 *        1.3) "String getName()"  - to get a name of LID this LidValue is associated with;
 *        1.4) "Number getValue()" - to get a value of LID this LidValue is associated with;
 *        1.5) "Type getType()"    - to get a type of data to properly interpret the result of
 *                                   "Number getValue()" method. Also, can be used to get an
 *                                   error code if "boolean isError()" returns "true".
 */
public final class LidValue implements Parcelable {
    private final String mName;
    private final Type mType;
    private final Number mValue;
    private final LidErrorStatus mError;

    /*
     * ************************************************************************
     * The following API is designed for usage by clients of FcaCarService
     * ************************************************************************
     */

    public enum Type {
        VAL_UNDEFINED,
        /** Define the data type for interpreting the "mValue" */
        VAL_INT,
        VAL_FLOAT,
        VAL_LONG
    }

    public String getName() {
        return mName;
    }

    public boolean isError() {
        return mError != LidErrorStatus.ERR_NONE;
    }

    public LidErrorStatus getError() {
        return mError;
    }

    public Type getType() {
        return mType;
    }

    /** The returned Number can be casted by a user considering the Type ("getType()") */
    @Nullable
    public Number getValue() {
        return mValue;
    }

    /*
     * ************************************************************************
     * The following API is designed only for internal usage by FcaCarService
     * ************************************************************************
     */

    /** For the creation of an object that represents a LID by name and an error code
     *  instead of a valid value because it has not been fetched */
    public LidValue(@NonNull String name, @NonNull LidErrorStatus errorType) {
        mName = name;
        mError = errorType;
        mType = Type.VAL_UNDEFINED;
        mValue = null;
    }

    /** For the creation of an object that represents a LID by name and its valid "int" value */
    public LidValue(@NonNull String name, int value) {
        mName = name;
        mType = Type.VAL_INT;
        mValue = Integer.valueOf(value);
        mError = LidErrorStatus.ERR_NONE;
    }

    /** For the creation of an object that represents a LID by name and its valid "float" value */
    public LidValue(@NonNull String name, float value) {
        mName = name;
        mType = Type.VAL_FLOAT;
        mValue = Float.valueOf(value);
        mError = LidErrorStatus.ERR_NONE;
    }

    /** For the creation of an object that represents a LID by name and its valid "long" value */
    public LidValue(@NonNull String name, long value) {
        mName = name;
        mType = Type.VAL_LONG;
        mValue = Long.valueOf(value);
        mError = LidErrorStatus.ERR_NONE;
    }

    /** For marshalling/unmarshalling purposes */
    private LidValue(@NonNull Parcel in) {
        mName = in.readString();
        mType = Type.values()[in.readInt()];
        mError = LidErrorStatus.values()[in.readInt()];

        switch (mType) {
            case VAL_INT:
                mValue = new Integer(in.readInt());
                break;
            case VAL_FLOAT:
                mValue = new Float(in.readFloat());
                break;
            case VAL_LONG:
                mValue = new Long(in.readLong());
                break;
            default:
                mValue = null;
        }
    }

    /** For marshalling/unmarshalling purposes */
    @Override
    public void writeToParcel(@NonNull Parcel out, int flags) {
        out.writeString(mName);
        out.writeInt(mType.ordinal());
        out.writeInt(mError.ordinal());

        switch (mType) {
            case VAL_INT:
                out.writeInt(mValue.intValue());
                break;
            case VAL_FLOAT:
                out.writeFloat(mValue.floatValue());
                break;
            case VAL_LONG:
                out.writeLong(mValue.longValue());
                break;
            default:
                // not a use case because mValue will not be initialized
        }
    }

    /** For marshalling/unmarshalling purposes */
    public static final Parcelable.Creator<LidValue> CREATOR = new Parcelable.Creator<LidValue>() {
        public LidValue createFromParcel(@NonNull Parcel in) {
            return new LidValue(in);
        }

        public LidValue[] newArray(int size) {
            return new LidValue[size];
        }
    };

    /** For marshalling/unmarshalling purposes */
    @Override
    public int describeContents() {
        return 0;
    }
}
