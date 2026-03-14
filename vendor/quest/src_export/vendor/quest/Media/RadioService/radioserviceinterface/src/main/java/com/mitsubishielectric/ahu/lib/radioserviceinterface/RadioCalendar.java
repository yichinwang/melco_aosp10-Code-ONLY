/**
 * @file      Calender.java
 * @brief     This is the class for EPG time information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

/**
 * @brief DAB Calender class
 */
public class RadioCalendar implements Parcelable, Comparable<RadioCalendar> {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<RadioCalendar> CREATOR = new Creator<RadioCalendar>() {

        // Return the instances of  Calender Parcelable class.
        public RadioCalendar createFromParcel(Parcel source) {
            return new RadioCalendar(source);
        }

        //Return the the size of Calender
        public RadioCalendar[] newArray(int size) {
            return new RadioCalendar[size];
        }
    };

    /**
     * Member variable for keeping the object of day.
     */
    private int mDayOfMonth;

    /**
     * Member variable for keeping the object of month.
     */
    private int mMonth;

    /**
     * Member variable for keeping the object of year.
     */
    private int mYear;

    /**
     * Member variable for keeping the object of hour.
     */
    private int mHourOfDay;

    /**
     * Member variable for keeping the object of minute
     */
    private int mMinute;

    /**
     * Member variable for keeping the object of second.
     */
    private int mSecond;

    /**
     * Member variable for keeping the direction of offset.
     */
    private int mLtoSign;

    /**
     * Member variable for keeping the offset.
     */
    private int mLtoOffset;

    /**
     * @brief This is empty constructor for Calender.
     */
    public RadioCalendar() {
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mDayOfMonth : " + mDayOfMonth);
        strBuffer.append(", mMonth : " + mMonth);
        strBuffer.append(", mYear : " + mYear);
        strBuffer.append(", mHourOfDay : " + mHourOfDay);
        strBuffer.append(", mMinute : " + mMinute);
        strBuffer.append(", mSecond : " + mSecond);
        strBuffer.append(", mLtoSign : " + mLtoSign);
        strBuffer.append(", mLtoOffset : " + mLtoOffset);
        return strBuffer.toString();
    }

    /**
     * @brief  Constructor for parcel class
     * @param  in: parcel object
     */
    protected RadioCalendar(Parcel in) {
        mDayOfMonth = in.readInt();
        mMonth = in.readInt();
        mYear = in.readInt();
        mHourOfDay = in.readInt();
        mMinute = in.readInt();
        mSecond = in.readInt();
        mLtoSign = in.readInt();
        mLtoOffset = in.readInt();
    }

    /**
     * @brief  This method is called for getting day of month
     * @return int: day of month
     */
    public int getDayOfMonth() {
        return mDayOfMonth;
    }

    /**
     * @brief  This method is called for set the day of month
     * @param  dayOfMonth : day of month of fate
     */
    public void setDayOfMonth(int dayOfMonth) {
        mDayOfMonth = dayOfMonth;
    }

    /**
     * @brief  This method is called for getting month
     * @return int: month
     */
    public int getMonth() {
        return mMonth;
    }

    /**
     * @brief  This method is called for set the month
     * @param  month: month of date
     */
    public void setMonth(int month) {
        mMonth = month;
    }

    /**
     * @brief  This method is called for getting year
     * @return int: year
     */
    public int getYear() {
        return mYear;
    }

    /**
     * @brief  This method is called for set the year
     * @param  year: year of date
     */
    public void setYear(int year) {
        mYear = year;
    }

    /**
     * @brief  This method is called for getting hour of day
     * @return int: hour of day
     */
    public int getHourOfDay() {
        return mHourOfDay;
    }

    /**
     * @brief  This method is called for set the hour of day
     * @param  hourOfDay: hour of day of time
     */
    public void setHourOfDay(int hourOfDay) {
        mHourOfDay = hourOfDay;
    }

    /**
     * @brief  This method is called for getting minute
     * @return int: minute
     */
    public int getMinute() {
        return mMinute;
    }

    /**
     * @brief  This method is called for set the minute
     * @param  minute: minute of time
     */
    public void setMinute(int minute) {
        mMinute = minute;
    }

    /**
     * @brief  This method is called for getting second
     * @return int: second
     */
    public int getSecond() {
        return mSecond;
    }

    /**
     * @brief  This method is called for set the second
     * @param  second: second of time
     */
    public void setSecond(int second) {
        mSecond = second;
    }

    /**
     * @brief  This method is called for getting offset direction
     * @return int: offset direction
     */
    public int getLtoSign() {
        return mLtoSign;
    }

    /**
     * @brief  This method is called for set the offset direction
     * @param  ltoSign: offset direction of time
     */
    public void setLtoSign(int ltoSign) {
        mLtoSign = ltoSign;
    }

    /**
     * @brief  This method is called for getting offset
     * @return int: offset
     */
    public int getLtoOffset() {
        return mLtoOffset;
    }

    /**
     * @brief  This method is called for set the offset
     * @param  ltoOffset: offset of time
     */
    public void setLtoOffset(int ltoOffset) {
        mLtoOffset = ltoOffset;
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
        dest.writeInt(mDayOfMonth);
        dest.writeInt(mMonth);
        dest.writeInt(mYear);
        dest.writeInt(mHourOfDay);
        dest.writeInt(mMinute);
        dest.writeInt(mSecond);
        dest.writeInt(mLtoSign);
        dest.writeInt(mLtoOffset);
    }

    @Override
    public int compareTo(@NonNull RadioCalendar Calender) {
        return (this).compareTo(Calender);
    }
}
