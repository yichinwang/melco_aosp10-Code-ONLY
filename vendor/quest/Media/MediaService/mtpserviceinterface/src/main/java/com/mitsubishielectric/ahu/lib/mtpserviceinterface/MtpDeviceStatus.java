/**
 * @file        MtpDeviceStatus.class
 * @brief       Class for MtpDeviceStatus.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.lib.mtpserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for holding MtpDeviceStatus details.
 */
public class MtpDeviceStatus implements Parcelable {
    public static final Creator<MtpDeviceStatus> CREATOR = new Creator<MtpDeviceStatus>() {
        @Override
        public MtpDeviceStatus createFromParcel(Parcel in) {
            return new MtpDeviceStatus(in);
        }

        @Override
        public MtpDeviceStatus[] newArray(int size) {
            return new MtpDeviceStatus[size];
        }
    };

    /**
     * @brief Member variable for keeping connection status.
     */
    private int mConnectionStatus;

    /**
     * @brief Member variable for keeping shuffle status.
     */
    private int mShuffleStatus;

    /**
     * @brief Member variable for keeping repeat status.
     */
    private int mRepeatStatus;

    /**
     * Variable to store source type
     */
    private int mSourceType;

    /**
     * @brief Constructor for this class
     * @param connectionStatus : Connection status.
     */
    public MtpDeviceStatus(int connectionStatus) {
        mConnectionStatus = connectionStatus;
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : Parcel object.
     */
    public MtpDeviceStatus(Parcel in) {
        readFromParcel(in);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        TraceLog.entryLog();
        if (dest != null) {
            dest.writeInt(mConnectionStatus);
            dest.writeInt(mShuffleStatus);
            dest.writeInt(mRepeatStatus);
            dest.writeInt(mSourceType);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object dest is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        TraceLog.entryLog();
        TraceLog.entryLog();
        if (in != null) {
            mConnectionStatus = in.readInt();
            mShuffleStatus = in.readInt();
            mRepeatStatus = in.readInt();
            mSourceType = in.readInt();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get connection status.
     * @return int : connection status.
     */
    public int getConnectionStatus() {
        return mConnectionStatus;
    }

    /**
     * @brief Method to set connection status.
     * @param connectionStatus : Connection status.
     */
    public void setConnectionStatus(int connectionStatus) {
        mConnectionStatus = connectionStatus;
    }

    /**
     * @brief Method to get shuffle status.
     * @return int : Shuffle status.
     */
    public int getShuffleStatus() {
        return mShuffleStatus;
    }

    /**
     * @brief Method to set shuffle status.
     * @param shuffleStatus : Shuffle status.
     */
    public void setShuffleStatus(int shuffleStatus) {
        mShuffleStatus = shuffleStatus;
    }

    /**
     * @brief Method to get shuffle status.
     * @return  int : Repeat status.
     */
    public int getRepeatStatus() {
        return mRepeatStatus;
    }

    /**
     * @brief Method to set shuffle status.
     * @param repeatStatus : status
     */
    public void setRepeatStatus(int repeatStatus) {
        mRepeatStatus = repeatStatus;
    }

    /**
     * @brief Method to get source type
     * @return int: source type
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief Method to set source type
     * @param sourceType : source type
     */
    public void setSourceType(int sourceType) {
        mSourceType = sourceType;
    }
}