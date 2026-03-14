/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ddcontrol;

import android.os.Parcel;
import android.os.Parcelable;

/** Restriction state */
public enum ERestrictionState implements Parcelable {
    RESTRICTED,
    NOT_RESTRICTED;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<ERestrictionState> CREATOR =
            new Creator<ERestrictionState>() {
                @Override
                public ERestrictionState createFromParcel(final Parcel source) {
                    return ERestrictionState.values()[source.readInt()];
                }

                @Override
                public ERestrictionState[] newArray(final int size) {
                    return new ERestrictionState[size];
                }
            };
}
