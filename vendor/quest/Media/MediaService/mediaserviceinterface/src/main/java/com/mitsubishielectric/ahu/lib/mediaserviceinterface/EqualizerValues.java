/**
 * @file        EqualizerValues.java
 * @brief       Class for audio settings equalizer
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for holding  audio settings equalizer values.
 */
public class EqualizerValues implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<EqualizerValues> CREATOR = new Creator<EqualizerValues>() {
        @Override
        public EqualizerValues createFromParcel(Parcel in) {
            return new EqualizerValues(in);
        }

        @Override
        public EqualizerValues[] newArray(int size) {
            return new EqualizerValues[size];
        }
    };

    /**
     * Variable to store bass.
     */
    private int mBass;

    /**
     * Variable to store middle.
     */
    private int mMiddle;

    /**
     * Variable to store treble.
     */
    private int mTreble;

    /**
     * @brief Constructor for this class.
     * @param bass : equalizer bass
     * @param middle : equalizer middle
     * @param treble : equalizer treble
     */
    public EqualizerValues(int bass, int middle, int treble) {
        mBass = bass;
        mMiddle = middle;
        mTreble = treble;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public EqualizerValues(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mBass = in.readInt();
            mMiddle = in.readInt();
            mTreble = in.readInt();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (dest != null) {
            dest.writeInt(mBass);
            dest.writeInt(mMiddle);
            dest.writeInt(mTreble);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object dest is null");
        }
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *              by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to get bass
     * @return int : bass
     */
    public int getBass() {
        return mBass;
    }

    /**
     * @brief Method to set bass
     * @param bass : Bass
     */
    public void setBass(int bass) {
        mBass = bass;
    }

    /**
     * @brief Method to get middle
     * @return int : Middle
     */
    public int getMiddle() {
        return mMiddle;
    }

    /**
     * @brief Method to set middle
     * @param middle : Middle
     */
    public void setMiddle(int middle) {
        mMiddle = middle;
    }

    /**
     * @brief Method to get treble
     * @return int : bass
     */
    public int getTreble() {
        return mTreble;
    }

    /**
     * @brief Method to set treble
     * @param treble : Treble
     */
    public void setTreble(int treble) {
        mTreble = treble;
    }
}