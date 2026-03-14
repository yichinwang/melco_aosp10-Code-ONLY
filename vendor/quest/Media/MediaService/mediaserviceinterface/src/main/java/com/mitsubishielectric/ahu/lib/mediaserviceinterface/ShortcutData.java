/**
 * @file       ShortcutData.java
 * @brief      This file contains implementation of ShortcutData class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Class for storing a shortcut data.
 */
public class ShortcutData implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *       field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<ShortcutData> CREATOR = new Parcelable.Creator<ShortcutData>() {
        @Override
        public ShortcutData createFromParcel(Parcel source) {
            return new ShortcutData(source);
        }

        @Override
        public ShortcutData[] newArray(int size) {
            return new ShortcutData[size];
        }
    };

    /**
     * Integer variable to store source type
     */
    private final int mSourceType;

    /**
     * String variable to shortcut id
     */
    private final String mShortcutId;

    /**
     * String variable to store mWidgetSize
     */
    private final String mWidgetSize;

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public ShortcutData(Parcel in) {
        this.mSourceType = in.readInt();
        this.mShortcutId = in.readString();
        this.mWidgetSize = in.readString();
    }

    /**
     * @brief constrictor for this class
     * @param mSourceType :  source type
     * @param mShortcutId : shortcut id
     * @param mWidgetSize : widget size
     */
    public ShortcutData(int mSourceType, String mShortcutId, String mWidgetSize) {
        this.mSourceType = mSourceType;
        this.mShortcutId = mShortcutId;
        this.mWidgetSize = mWidgetSize;
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *       instance's marshaled representation. For example, if the object will
     *       include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *       the return value of this method must include the
     *       @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return a bitmask indicating the set of special object types marshaled
     *        by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest :  The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mSourceType);
        dest.writeString(this.mShortcutId);
        dest.writeString(this.mWidgetSize);
    }

    /**
     * @brief Method to get source type.
     * @return source type
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief Method to get shortcut id.
     * @return shortcut id
     */
    public String getShortcutId() {
        return mShortcutId;
    }

    /**
     * @brief Method to get widget size.
     * @return widget size
     */
    public String getWidgetSize() {
        return mWidgetSize;
    }
}
