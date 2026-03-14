/**
 * @file        SoundSettingAdjust.java
 * @brief       Class for audio sound setting adjustment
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
 * @brief Class for holding  audio sound setting adjustment values.
 */
public class SoundSettingAdjust implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<SoundSettingAdjust> CREATOR = new Creator<SoundSettingAdjust>() {
        @Override
        public SoundSettingAdjust createFromParcel(Parcel in) {
            return new SoundSettingAdjust(in);
        }

        @Override
        public SoundSettingAdjust[] newArray(int size) {
            return new SoundSettingAdjust[size];
        }
    };

    /**
     * Variable to store key event.
     */
    private int mKeyEvent;

    /**
     * Variable to store value.
     */
    private int mValue;

    /**
     * @brief Constructor for this class.
     * @param keyEvent : Key event for sound setting adjustment.
     * @param value : Sound setting value.
     */
    public SoundSettingAdjust(int keyEvent, int value) {
        mKeyEvent = keyEvent;
        mValue = value;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public SoundSettingAdjust(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mKeyEvent = in.readInt();
            mValue = in.readInt();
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
            dest.writeInt(mKeyEvent);
            dest.writeInt(mValue);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object dest is null");
        }
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *             by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to get key event
     * @return int : key event
     */
    public int getKeyEvent() {
        return mKeyEvent;
    }

    /**
     * @brief Method to set key event
     * @param keyEvent : key event
     */
    public void setKeyEvent(int keyEvent) {
        mKeyEvent = keyEvent;
    }

    /**
     * @brief Method to get value
     * @return int : value
     */
    public int getValue() {
        return mValue;
    }

    /**
     * @brief Method to set value
     * @param value : value
     */
    public void setValue(int value) {
        mValue = value;
    }
}