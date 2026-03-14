/**
 * @file        SeekInfo.java
 * @brief       Class for now play seek info
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for holding Class for now play seek info.
 */
public class SeekInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *       field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<SeekInfo> CREATOR = new Creator<SeekInfo>() {
        @Override
        public SeekInfo createFromParcel(Parcel in) {
            return new SeekInfo(in);
        }

        @Override
        public SeekInfo[] newArray(int size) {
            return new SeekInfo[size];
        }
    };

    /**
     * Variable to store seek status
     */
    private int mSeekStatus;

    /**
     * Variable to store seek direction
     */
    private int mSeekDirection;

    /**
     * @brief Constructor for this class
     * @param seekStatus : seek status
     * @param seekDirection :  seek direction
     */
    public SeekInfo(int seekStatus, int seekDirection) {
        mSeekStatus = seekStatus;
        mSeekDirection = seekDirection;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public SeekInfo(Parcel in) {
        readFromParcel(in);
    }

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
        TraceLog.entryLog();
        if (dest != null) {
            dest.writeInt(mSeekStatus);
            dest.writeInt(mSeekDirection);
        } else {
            TraceLog.log(Log.WARN, TAG, "writeToParcel: parcel value is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get seek direction
     * @return int : The seek direction
     */
    public int getSeekDirection() {
        return mSeekDirection;
    }

    /**
     * @brief Function to set seek direction
     * @param seekDirection : seek direction to be set
     */
    public void setSeekDirection(int seekDirection) {
        mSeekDirection = seekDirection;
    }

    /**
     * @brief Function to get seek status
     * @return int : The seek status
     */
    public int getSeekStatus() {
        return mSeekStatus;
    }

    /**
     * @brief Function to set seek status
     * @param seekStatus : seek status to be set
     */
    public void setSeekStatus(int seekStatus) {
        mSeekStatus = seekStatus;
    }

    /**
     * @brief Read from parcel class
     * @param in : parcel object
     */
    private void readFromParcel(Parcel in) {
        TraceLog.entryLog();
        if (in != null) {
            mSeekStatus = in.readInt();
            mSeekDirection = in.readInt();
        } else {
            TraceLog.log(Log.WARN, TAG, "readFromParcel: parcel value is null");
        }
        TraceLog.exitLog();
    }
}