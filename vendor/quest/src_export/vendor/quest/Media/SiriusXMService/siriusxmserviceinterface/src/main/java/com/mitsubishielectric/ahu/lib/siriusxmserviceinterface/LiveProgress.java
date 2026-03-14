/*
 * @file      MetaData.java
 * @brief     This is the class for live progress in now playing scree.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the class for live progress in now playing scree.
 */
public class LiveProgress implements Parcelable {

    /**
     * Member variable for keeping the time to live.
     */
    private long mTimeToLive;

    /**
     * Member variable for keeping the play percent of total buffer.
     */
    private int mPlayPercentOfTotalBuffer;

    /**
     * Member variable for keeping the play percent of filled buffer.
     */
    private int mPlayPercentOfFilledBuffer;

    /**
     * Member variable for keeping the buffer fill percent of total buffer.
     */
    private int mBufferFillPercentOfTotalBuffer;

    /**
     * Default Constructor.
     */
    public LiveProgress() {
    }

    /**
     * @brief This is method to set the time to live.
     * @param timeToLive : The time to live value in milliseconds.
     */
    public void setTimeToLive(long timeToLive) {
        this.mTimeToLive = timeToLive;
    }

    /**
     * @brief This is method to set the play percent of total buffer.
     * @param playPercentOfTotalBuffer : The play percent of total buffer.
     */
    public void setPlayPercentOfTotalBuffer(int playPercentOfTotalBuffer) {
        this.mPlayPercentOfTotalBuffer = playPercentOfTotalBuffer;
    }

    /**
     * @brief This is method to set the play percent of filled buffer.
     * @param playPercentOfFilledBuffer : The play percent of filled buffer.
     */
    public void setPlayPercentOfFilledBuffer(int playPercentOfFilledBuffer) {
        this.mPlayPercentOfFilledBuffer = playPercentOfFilledBuffer;
    }

    /**
     * @brief This is method to set the buffer fill percent of total buffer.
     * @param bufferFillPercentOfTotalBuffer : The buffer fill percent of total buffer.
     */
    public void setBufferFillPercentOfTotalBuffer(int bufferFillPercentOfTotalBuffer) {
        this.mBufferFillPercentOfTotalBuffer = bufferFillPercentOfTotalBuffer;
    }

    /**
     * @brief  This method is called for getting the time to live.
     * @return mTimeToLive : The time to live.
     */
    public long getTimeToLive() {
        return mTimeToLive;
    }

    /**
     * @brief  This method is called for getting the play percent of total buffer.
     * @return mPlayPercentOfTotalBuffer : The play percent of total buffer.
     */
    public int getPlayPercentOfTotalBuffer() {
        return mPlayPercentOfTotalBuffer;
    }

    /**
     * @brief  This method is called for getting play percent of filled buffer.
     * @return mPlayPercentOfFilledBuffer : The play percent of filled buffer.
     */
    public int getPlayPercentOfFilledBuffer() {
        return mPlayPercentOfFilledBuffer;
    }

    /**
     * @brief  This method is called for getting the buffer fill percent of total buffer.
     * @return mBufferFillPercentOfTotalBuffer : The buffer fill percent of total buffer.
     */
    public int getBufferFillPercentOfTotalBuffer() {
        return mBufferFillPercentOfTotalBuffer;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(this.mTimeToLive);
        dest.writeInt(this.mPlayPercentOfTotalBuffer);
        dest.writeInt(this.mPlayPercentOfFilledBuffer);
        dest.writeInt(this.mBufferFillPercentOfTotalBuffer);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected LiveProgress(Parcel in) {
        this.mTimeToLive = in.readLong();
        this.mPlayPercentOfTotalBuffer = in.readInt();
        this.mPlayPercentOfFilledBuffer = in.readInt();
        this.mBufferFillPercentOfTotalBuffer = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<LiveProgress> CREATOR = new Parcelable.Creator<LiveProgress>() {
        @Override
        public LiveProgress createFromParcel(Parcel source) {
            return new LiveProgress(source);
        }

        @Override
        public LiveProgress[] newArray(int size) {
            return new LiveProgress[size];
        }
    };

    /**
     * @brief  This overridden method will convert the object to readable format.
     * @return String : Object in readable form.
     */
    @Override
    public String toString() {
        return "LiveProgress{" +
                "mTimeToLive=" + mTimeToLive +
                ", mPlayPercentOfTotalBuffer=" + mPlayPercentOfTotalBuffer +
                ", mPlayPercentOfFilledBuffer=" + mPlayPercentOfFilledBuffer +
                ", mBufferFillPercentOfTotalBuffer=" + mBufferFillPercentOfTotalBuffer +
                '}';
    }
}
