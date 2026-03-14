/**
 * @file        SettingsConfig.java
 * @brief       Class for settings configurations.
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
 * @brief Class for holding  settings configurations.
 */
public class SettingsConfig implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<SettingsConfig> CREATOR = new Creator<SettingsConfig>() {
        @Override
        public SettingsConfig createFromParcel(Parcel in) {
            return new SettingsConfig(in);
        }

        @Override
        public SettingsConfig[] newArray(int size) {
            return new SettingsConfig[size];
        }
    };

    /**
     * Variable to store surround status.
     */
    private int mSurroundStatus;

    /**
     * @brief Constructor for this class.
     * @param surroundStatus : surround status
     */
    public SettingsConfig(int surroundStatus) {
        mSurroundStatus = surroundStatus;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public SettingsConfig(Parcel in) {
        readFromParcel(in);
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
            dest.writeInt(mSurroundStatus);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object dest is null");
        }
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mSurroundStatus = in.readInt();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Method to get surround status
     * @return int : Surround status
     */
    public int getSurroundStatus() {
        return mSurroundStatus;
    }

    /**
     * @brief Method to set surround status
     * @param surroundStatus : Surround Status
     */
    public void setSurroundStatus(int surroundStatus) {
        mSurroundStatus = surroundStatus;
    }
}
