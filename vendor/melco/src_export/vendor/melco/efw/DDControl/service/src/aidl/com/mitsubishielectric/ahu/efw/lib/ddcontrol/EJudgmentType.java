/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ddcontrol;

import android.os.Parcel;
import android.os.Parcelable;

public enum EJudgmentType implements Parcelable {
    Type1,
    Type2,
    Type3,
    Type4,
    Type5,
    Type6,
    Type7;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<EJudgmentType> CREATOR =
            new Parcelable.Creator<EJudgmentType>() {
                @Override
                public EJudgmentType createFromParcel(final Parcel source) {
                    return EJudgmentType.values()[source.readInt()];
                }

                @Override
                public EJudgmentType[] newArray(final int size) {
                    return new EJudgmentType[size];
                }
            };
}
