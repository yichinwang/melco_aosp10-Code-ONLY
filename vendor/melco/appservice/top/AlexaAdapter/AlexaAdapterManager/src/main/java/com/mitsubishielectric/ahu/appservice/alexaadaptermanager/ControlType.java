/**
 * @file        ControlType.java
 * Constants files used to identify the control type.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Class to store the Type of play control (button).
 */
public enum ControlType implements Parcelable {
    /**
     * Play or Pause button
     * */
    PLAY_PAUSE,

    /**
     * Next button
     * */
    NEXT,

    /**
     * Previous button
     * */
    PREVIOUS,

    /**
     * Shuffle button
     * */
    SHUFFLE,

    /**
     * Loop button
     * */
    LOOP,

    /**
     * Thumb Up button
     * */
    THUMBS_UP,

    /**
     * Thumb Down button
     * */
    THUMBS_DOWN,

    /**
     * Progress bar
     * */
    PROGRESS_BAR;

    /**
     * Variable to store the parcelable object creation.
     */
    public static final Creator<ControlType> CREATOR = new Creator<ControlType>() {
        @Override
        public ControlType createFromParcel(Parcel in) {
            return ControlType.valueOf(in.readString());
        }

        @Override
        public ControlType[] newArray(int size) {
            return new ControlType[size];
        }
    };

    /**
     * Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name());
    }
}
