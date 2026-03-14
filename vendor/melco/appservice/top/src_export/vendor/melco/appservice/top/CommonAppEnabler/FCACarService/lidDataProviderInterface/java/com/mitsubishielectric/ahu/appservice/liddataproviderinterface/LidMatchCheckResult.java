/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.liddataproviderinterface;

import android.annotation.NonNull;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * Use the following guideline to properly use this DTO:
 *
 * 1) ILidDataProvider.checkLidMatchCheckResult():
 *        1.1) "boolean isError()" - to check whether any error occured while checking LID data;
 *        1.2) "LidErrorStatus getError()" - to get an error code;
 *        1.3) "String getName()" - to get name of LID this LidMatchCheckResult is associated with;
 *        1.4) "boolean getResult()" - to get result of checking for matching to the expected value
 */
public final class LidMatchCheckResult implements Parcelable {
    private final String mName;
    private final LidErrorStatus mError;

    /** Denotes whether the current value of the requested LID matches
     *  the specified expected value or not. */
    private final boolean mResult;

    /*
     * ************************************************************************
     * The following API is designed for usage by clients of FcaCarService
     * ************************************************************************
     */

    public String getName() {
        return mName;
    }

    public boolean isError() {
        return mError != LidErrorStatus.ERR_NONE;
    }

    public LidErrorStatus getError() {
        return mError;
    }

    public boolean getResult() {
        return mResult;
    }

    /*
     * ************************************************************************
     * The following API is designed only for internal usage by FcaCarService
     * ************************************************************************
     */

    /** To create the resulting object that contains a valid result */
    public LidMatchCheckResult(@NonNull String name, boolean result) {
        mName = name;
        mResult = result;
        mError = LidErrorStatus.ERR_NONE;
    }

    /** To create the resulting object that contains error code */
    public LidMatchCheckResult(@NonNull String name, @NonNull LidErrorStatus errorCode) {
        mName = name;
        mResult = false;
        mError = errorCode;
    }

    /** For marshalling/unmarshalling purposes */
    private LidMatchCheckResult(@NonNull Parcel in) {
        mName = in.readString();
        mError = LidErrorStatus.values()[in.readInt()];
        mResult = in.readBoolean();
    }

    /** For marshalling/unmarshalling purposes */
    @Override
    public void writeToParcel(@NonNull Parcel out, int flags) {
        out.writeString(mName);
        out.writeInt(mError.ordinal());
        out.writeBoolean(mResult);
    }

    /** For marshalling/unmarshalling purposes */
    public static final Parcelable.Creator<LidMatchCheckResult> CREATOR =
            new Parcelable.Creator<LidMatchCheckResult>() {
        public LidMatchCheckResult createFromParcel(@NonNull Parcel in) {
            return new LidMatchCheckResult(in);
        }

        public LidMatchCheckResult[] newArray(int size) {
            return new LidMatchCheckResult[size];
        }
    };

    /** For marshalling/unmarshalling purposes */
    @Override
    public int describeContents() {
        return 0;
    }
}
