/**
 * @file        CarPlayConnectionState.java
 * CarPlay device Connection state.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Class to store the CarPlay device connection state.
 */
public enum CarPlayConnectionState implements Parcelable {
    /**
     * CarPlay has been connected.
     * */
    CONNECTED,
    /**
     * CarPlay has been disconnected.
     * */
    DISCONNECTED;

    /**
     * Variable to store the parcelable object creation.
     */
    public static final Creator<CarPlayConnectionState> CREATOR = new Creator<CarPlayConnectionState>() {
        @Override
        public CarPlayConnectionState createFromParcel(Parcel in) {
            return CarPlayConnectionState.valueOf(in.readString());
        }

        @Override
        public CarPlayConnectionState[] newArray(int size) {
            return new CarPlayConnectionState[size];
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
