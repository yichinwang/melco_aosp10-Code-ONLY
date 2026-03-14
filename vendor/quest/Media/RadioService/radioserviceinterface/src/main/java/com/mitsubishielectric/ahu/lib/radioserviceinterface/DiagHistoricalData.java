/**
 * @file      DiagHistoricalData.java
 * @brief     This is the class for radio reception time information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio reception time class.
 */
public class DiagHistoricalData implements Parcelable {

    /**
     * Member variable for keeping wave band.
     */
    private int mBand;

    /**
     *  Member variable for keeping accumulated usage time(15min/unit).
     */
    private int mTotalUsageTime;

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DiagHistoricalData(Parcel in) {
        mBand = in.readInt();
        mTotalUsageTime = in.readInt();
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mBand : " + mBand);
        strBuffer.append(", mTotalUsageTime : " + mTotalUsageTime);
        return strBuffer.toString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DiagHistoricalData> CREATOR = new Creator<DiagHistoricalData>() {

        // Return the instances of  StationInfo Parcelable class.
        public DiagHistoricalData createFromParcel(Parcel in) {
            return new DiagHistoricalData(in);
        }

        //Return the the size of StationInfo.
        public DiagHistoricalData[] newArray(int size) {
            return new DiagHistoricalData[size];
        }
    };

    /**
     * @brief This is the parametrized constructor for DiagHistoricalData.
     * @param band: Wave band.
     * @param totalUsageTime: Accumulated usage time.
     */
    public DiagHistoricalData(int band, int totalUsageTime) {
        mBand = band;
        mTotalUsageTime = totalUsageTime;
    }

    /**
     * @brief  This method is called for getting band.
     * @return int: Returns band.
     */
    public int getBand() {
        return mBand;
    }

    /**
     * @brief This method is called for setting coChannel.
     * @param band: wave band.
     */
    public void setBand(int band) {
        mBand = band;
    }

    /**
     * @brief  This method is called for getting usage time.
     * @return int: Returns usage time.
     */
    public int getTotalUsageTime() {
        return mTotalUsageTime;
    }

    /**
     * @brief This method is called for setting coChannel.
     * @param totalUsageTime: Total usage time.
     */
    public void setTotalUsageTime(int totalUsageTime) {
        mTotalUsageTime = totalUsageTime;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mBand);
        dest.writeInt(mTotalUsageTime);
    }
}
