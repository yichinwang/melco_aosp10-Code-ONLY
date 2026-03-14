/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

/**
 * Change entity's extra data event descriptor. Instance is created and sent by ExtNetworkService to
 * IEntityEventListeners.
 */
public class ChangeExtraDataEvent implements Parcelable {

    /** Changed extra data key. */
    private String mKey;

    /** New extra data value. */
    private String mNewValue;

    /** Previous extra data value stored by key. */
    private String mOldValue;

    /**
     * Initialize new ExtraData change event.
     *
     * @param key is a key of changed extra data.
     * @param newValue is a new value of extra data.
     * @param oldValue is a previous value of extra data.
     */
    public ChangeExtraDataEvent(
            @NonNull String key, @Nullable String newValue, @Nullable String oldValue) {
        if (TextUtils.isEmpty(key)) {
            throw new IllegalArgumentException(
                    "It is impossible to set extra" + " data with empty key");
        }
        mKey = key;
        mNewValue = newValue;
        mOldValue = oldValue;
    }

    /** @return key of changed extra data. */
    @NonNull
    public String getKey() {
        return mKey;
    }

    /** @return new value of extra data. */
    @Nullable
    public String getNewValue() {
        return mNewValue;
    }

    /** @return old value of extra data. */
    @Nullable
    public String getOldValue() {
        return mOldValue;
    }

    /**
     * Deserialize ChangeExtraDataEvent.
     *
     * @param in is a Parcel object
     */
    private ChangeExtraDataEvent(Parcel in) {
        this(in.readString(), in.readString(), in.readString());
    }

    /** Is used by {@link android.os.Binder} object to deserialize event from Parcel. */
    public static final Creator<ChangeExtraDataEvent> CREATOR =
            new Creator<ChangeExtraDataEvent>() {
                @Override
                public ChangeExtraDataEvent createFromParcel(Parcel in) {
                    return new ChangeExtraDataEvent(in);
                }

                @Override
                public ChangeExtraDataEvent[] newArray(int size) {
                    return new ChangeExtraDataEvent[Math.max(0, size)];
                }
            };

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /** Serialize event to Parcel object */
    @Override
    public void writeToParcel(Parcel out, int i) {
        out.writeString(mKey);
        out.writeString(mNewValue);
        out.writeString(mOldValue);
    }

    @Override
    public String toString() {
        return "ChExtDtEvt[k: "
                + getKey()
                + ", v: "
                + getNewValue()
                + ", o: "
                + getOldValue()
                + "]";
    }
}
