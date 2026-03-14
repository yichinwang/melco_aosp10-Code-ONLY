/**
 * @file        ImageType.java
 * File used to store ImageType of the SharedMemory.
 * @copyright   COPYRIGHT (C) 08/11/21 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * class to store the value of imageType.
 */
public enum ImageType implements Parcelable {
    /**
     * Album cover art.
     * */
    COVER_ART,

    /**
     * MSP (Music Service Provider) logo for day time.
     * */
    MSP_LOGO_DAY,

    /**
     * MSP (Music Service Provider) logo for night time.
     * */
    MSP_LOGO_NIGHT;

    /**
     * Variable to store the parcelable object creation.
     */
    public static final Creator<ImageType> CREATOR = new Creator<ImageType>() {
        @Override
        public ImageType createFromParcel(Parcel in) {
            return ImageType.valueOf(in.readString());
        }

        @Override
        public ImageType[] newArray(int size) {
            return new ImageType[size];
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
