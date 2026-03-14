/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import android.os.Parcel;
import android.os.Parcelable;

public enum EAutoSwitchOnMode implements Parcelable {
    RECALL_LAST,
    NOT_ACTIVE,
    ACTIVE,
    UNKNOWN;

    private static final int INT_RECALL_LAST = 0;
    private static final int INT_NOT_ACTIVE = 1;
    private static final int INT_ACTIVE = 2;

    public static EAutoSwitchOnMode fromInt(int intValue) throws IllegalArgumentException {
        EAutoSwitchOnMode state = EAutoSwitchOnMode.UNKNOWN;

        switch (intValue) {
            case INT_RECALL_LAST:
                state = EAutoSwitchOnMode.RECALL_LAST;
                break;
            case INT_NOT_ACTIVE:
                state = EAutoSwitchOnMode.NOT_ACTIVE;
                break;
            case INT_ACTIVE:
                state = EAutoSwitchOnMode.ACTIVE;
                break;
            default:
                throw new IllegalArgumentException();
        }

        return state;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EAutoSwitchOnMode> CREATOR =
            new Creator<EAutoSwitchOnMode>() {
                @Override
                public EAutoSwitchOnMode createFromParcel(final Parcel source) {
                    return EAutoSwitchOnMode.values()[source.readInt()];
                }

                @Override
                public EAutoSwitchOnMode[] newArray(final int size) {
                    return new EAutoSwitchOnMode[size];
                }
            };
}
