/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import android.annotation.NonNull;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * Change entity's flag event descriptor Instance is created and sent by ExtNetworkService to
 * IEntityEventListeners
 */
public class ChangeFlagEvent implements Parcelable {

    /** Bit mask to set and check is flag added or dropped. */
    private static final int FLAG_ADDED = 0x01;

    /** Name of the changed entity's flag */
    private String mFlag;

    /** Bit mask for storing event flags e.g. {@link #FLAG_ADDED} */
    private int mStatus;

    /**
     * Initialize event descriptor with flag and flag state.
     *
     * @param flag is a name of changed entity's flag.
     * @param added should be <code>true</code> if flag has been added and <code>false</code> if
     *     removed
     * @exception IllegalArgumentException if <code>null</code> or empty flag parameter is passed.
     */
    public ChangeFlagEvent(@NonNull String flag, boolean added) {
        if (flag == null || flag.isEmpty()) {
            throw new IllegalArgumentException("It is impossible to set null or empty flag");
        }
        mFlag = flag;
        if (added) {
            mStatus |= FLAG_ADDED;
        }
    }

    /** @return name of changed flag. */
    @NonNull
    public String getFlag() {
        return mFlag;
    }

    /** @return <code>true</code> if flag has been added. */
    public boolean isAdded() {
        return (mStatus & FLAG_ADDED) != 0;
    }

    /**
     * Deserialize event from Parcel object.
     *
     * @param in is a Parcel object
     */
    private ChangeFlagEvent(Parcel in) {
        this(in.readString(), (in.readInt() & FLAG_ADDED) != 0);
    }

    /** Is used by {@link android.os.Binder} object to deserialize event from Parcel. */
    public static final Creator<ChangeFlagEvent> CREATOR =
            new Creator<ChangeFlagEvent>() {
                @Override
                public ChangeFlagEvent createFromParcel(Parcel in) {
                    return new ChangeFlagEvent(in);
                }

                @Override
                public ChangeFlagEvent[] newArray(int size) {
                    return new ChangeFlagEvent[Math.max(0, size)];
                }
            };

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Serialize event to Parcel object
     *
     * @see Parcelable#writeToParcel(Parcel, int)
     */
    @Override
    public void writeToParcel(Parcel out, int i) {
        out.writeString(mFlag);
        out.writeInt(mStatus);
    }

    /** @return short string representation of event. Overridden for logdog. */
    @Override
    public String toString() {
        return "ChFlgEvt[f:" + mFlag + ", a: " + isAdded() + "]";
    }
}
