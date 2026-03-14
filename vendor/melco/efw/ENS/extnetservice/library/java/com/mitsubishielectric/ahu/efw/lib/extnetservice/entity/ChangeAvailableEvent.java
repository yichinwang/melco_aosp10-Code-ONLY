/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Change entity's available state event descriptor. Instance is created and sent by
 * ExtNetworkService to IEntityEventListeners.
 */
public final class ChangeAvailableEvent implements Parcelable {

    /** Bit mask to set and check for available state of entity in event. */
    private static final int AVAILABLE_FLAG = 0x01;

    /** Bit mask of event flags e.g. {@link #AVAILABLE_FLAG} */
    private int mFlags;

    /**
     * Initialise event with new available state of entity.
     *
     * @param available is new available state of entity.
     */
    public ChangeAvailableEvent(boolean available) {
        if (available) {
            mFlags |= AVAILABLE_FLAG;
        }
    }

    /**
     * Deserialize ChangeAvailableEvent.
     *
     * @param in is Parcel object with serialized ChangeAvailableEvent.
     */
    private ChangeAvailableEvent(Parcel in) {
        mFlags = in.readInt();
    }

    /**
     * Return available value of entity after changes.
     *
     * @return <code>true</code> is entity is available.
     */
    public boolean isAvailable() {
        return (mFlags & AVAILABLE_FLAG) != 0;
    }

    /** Is used by {@link android.os.Binder} object to deserialize Entity from Parcel. */
    public static final Creator<ChangeAvailableEvent> CREATOR =
            new Creator<ChangeAvailableEvent>() {
                @Override
                public ChangeAvailableEvent createFromParcel(Parcel in) {
                    return new ChangeAvailableEvent(in);
                }

                @Override
                public ChangeAvailableEvent[] newArray(int size) {
                    return new ChangeAvailableEvent[Math.max(0, size)];
                }
            };

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /** Serialize entity to Parcel object */
    @Override
    public void writeToParcel(Parcel out, int i) {
        out.writeInt(mFlags);
    }

    /** @return short string representation of event. Overridden for logdog. */
    @Override
    public String toString() {
        return "ChAvlEvt[avl: " + isAvailable() + "]";
    }
}
