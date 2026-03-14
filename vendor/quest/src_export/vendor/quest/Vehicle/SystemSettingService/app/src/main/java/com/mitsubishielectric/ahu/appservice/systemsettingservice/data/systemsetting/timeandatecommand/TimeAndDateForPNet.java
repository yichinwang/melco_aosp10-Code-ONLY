/**
 * @file      TimeAndDate.java
 * @brief     This class is the structure for date and time in PNet.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

/**
 * @brief This class is the structure for date and time in PNet.
 */
public class TimeAndDateForPNet {

    /**
     * Member variable to hold the value of hour mode.
     */
    int mHourMode;

    /**
     * Member variable to hold the value of year.
     */
    int mYear;

    /**
     * Member variable to hold the value of month.
     */
    int mMonth;

    /**
     * Member variable to hold the value of day.
     */
    int mDay;

    /**
     * Member variable to hold the value of hour.
     */
    int mHour;

    /**
     * Member variable to hold the value of minute.
     */
    int mMinute;

    /**
     * Member variable to hold the value of second.
     */
    int mSecond;

    /**
     * Member variable to hold Year High.
     */
    byte mYearHigh;

    /**
     * Member variable to hold Year Low.
     */
    byte mYearLow;


    /**
     * @brief Parametrized constructor to initialize the variables based on the request.
     * @param data : Data int array.
     */
    public TimeAndDateForPNet(int[] data) {

        entryLog();
        mHourMode = data[0];
        mYear = data[1];
        mMonth = data[2];
        mDay = data[3];
        mHour = data[4];
        mMinute = data[5];
        mSecond = data[6];
        exitLog();
    }

    /**
     * @brief  Getter method to get the value of hour mode.
     * @return int : hour mode value.
     */
    public byte getHourMode() {

        entryLog();
        byte hourMode = (byte) mHourMode;
        exitLog();
        return hourMode;
    }

    /**
     * @brief Setter method to set the value of hour mode.
     * @param hourMode : hour mode value.
     */
    public void setHourMode(byte hourMode) {
        entryLog();
        this.mHourMode = hourMode;
        exitLog();
    }

    /**
     * @brief  Getter method to get the value of year.
     * @return int : year value.
     */
    public int getYear() {

        entryLog();
        exitLog();
        return mYear;
    }

    /**
     * @brief Setter method to set the value of year.
     * @param year : year value.
     */
    public void setYear(int year) {

        entryLog();
        this.mYear = year;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of month.
     * @return byte : month value.
     */
    public byte getMonth() {

        entryLog();
        byte month = (byte) mMonth;
        exitLog();
        return month;
    }

    /**
     * @brief Setter method to set the value of month.
     * @param month : month value.
     */
    public void setMonth(byte month) {

        entryLog();
        this.mMonth = month;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Day.
     * @return byte : day value.
     */
    public byte getDay() {

        entryLog();
        byte day = (byte) mDay;
        exitLog();
        return day;
    }

    /**
     * @brief Setter method to set the value of day.
     * @param day : day value.
     */
    public void setDay(byte day) {

        entryLog();
        this.mDay = day;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Hour.
     * @return byte : Hour value.
     */
    public byte getHour() {

        entryLog();
        byte hour = (byte) mHour;
        exitLog();
        return hour;
    }

    /**
     * @brief Setter method to set the value of hour.
     * @param hour : hour value.
     */
    public void setHour(byte hour) {

        entryLog();
        this.mHour = hour;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Minute.
     * @return byte : Minute value.
     */
    public byte getMinute() {

        entryLog();
        byte minute = (byte) mMinute;
        exitLog();
        return minute;
    }

    /**
     * @brief Setter method to set the value of Minute.
     * @param minute : Minute value.
     */
    public void setMinute(byte minute) {

        entryLog();
        this.mMinute = minute;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Second.
     * @return byte : Second value.
     */
    public byte getSecond() {

        entryLog();
        byte second = (byte) mSecond;
        exitLog();
        return second;
    }

    /**
     * @brief Setter method to set the value of Second.
     * @param second : Second value.
     */
    public void setSecond(byte second) {
        entryLog();
        this.mSecond = second;
        exitLog();
    }

    /**
     * @brief  Getter method to get the value of Year High.
     * @return byte : year high value.
     */
    public byte getYearHigh() {
        entryLog();
        exitLog();
        return mYearHigh;
    }

    /**
     * @brief Setter method to set the value of Year High.
     * @param yearHigh : year high value.
     */
    public void setYearHigh(byte yearHigh) {
        entryLog();
        this.mYearHigh = yearHigh;
        exitLog();
    }

    /**
     * @brief  Getter method to get the value of Year Low.
     * @return byte : year low value.
     */
    public byte getYearLow() {
        entryLog();
        exitLog();
        return mYearLow;
    }

    /**
     * @brief Setter method to set the value of Year Low.
     * @param yearLow : year low value.
     */
    public void setYearLow(byte yearLow) {
        entryLog();
        this.mYearLow = yearLow;
        exitLog();
    }

}
