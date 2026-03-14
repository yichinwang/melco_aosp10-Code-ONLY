/**
 * @file      EpgInfo.java
 * @brief     This is the class for EPG information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

/**
 * @brief DAB EpgInfo class
 */
public class EpgInfo implements Parcelable, Comparable<EpgInfo> {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<EpgInfo> CREATOR = new Creator<EpgInfo>() {

        // Return the instances of  EpgInfo Parcelable class.
        public EpgInfo createFromParcel(Parcel source) {
            return new EpgInfo(source);
        }

        //Return the the size of EpgInfo
        public EpgInfo[] newArray(int size) {
            return new EpgInfo[size];
        }
    };

    /**
     * Member variable for keeping the object of EPG start time.
     */
    private RadioCalendar mStartTime;

    /**
     * Member variable for keeping the object of EPG end time.
     */
    private RadioCalendar mEndTime;

    /**
     * Member variable for keeping the object of EPG program name.
     */
    private String mProgramName;

    /**
     * @brief This is empty constructor for EpgInfo.
     */
    public EpgInfo() {
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mStartTime : " + mStartTime);
        strBuffer.append(", mEndTime : " + mEndTime);
        strBuffer.append(", mProgramName : " + mProgramName);
        return strBuffer.toString();
    }

    /**
     * @brief  Constructor for parcel class
     * @param  in: parcel object
     */
    protected EpgInfo(Parcel in) {
        mStartTime = in.readParcelable(RadioCalendar.class.getClassLoader());
        mEndTime = in.readParcelable(RadioCalendar.class.getClassLoader());
        mProgramName = in.readString();
    }

    /**
     * @brief  This method is called for getting epg start time
     * @return Calendar: returns epg start time
     */
    public RadioCalendar getStartTime() {
        return mStartTime;
    }

    /**
     * @brief  This method is called for set the epg start time
     * @param  startTime : returns ensembleInfo
     */
    public void setStartTime(RadioCalendar startTime) {
        mStartTime = startTime;
    }

    /**
     * @brief  This method is called for getting epg end time
     * @return Calendar: returns epg end time
     */
    public RadioCalendar getEndTime() {
        return mEndTime;
    }

    /**
     * @brief  This method is called for set the epg end time
     * @param  endTime: epg end time
     */
    public void setEndTime(RadioCalendar endTime) {
        mEndTime = endTime;
    }

    /**
     * @brief  This method is called for getting epg program name
     * @return string: program name
     */
    public String getProgramName() {
        return mProgramName;
    }

    /**
     * @brief  This method is called for set the epg program name
     * @param  programName: program name
     */
    public void setProgramName(String programName) {
        mProgramName = programName;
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
     * @brief  Flatten this object in to a Parcel.
     * @param  dest: The Parcel in which the object should be written.
     * @param  flags: Additional flags about how the object should be written.
     *         May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable((Parcelable) mStartTime, flags);
        dest.writeParcelable((Parcelable) mEndTime, flags);
        dest.writeString(mProgramName);
    }

    @Override
    public int compareTo(@NonNull EpgInfo epgInfo) {
        return (this.getProgramName()).compareTo(epgInfo.getProgramName());
    }
}
