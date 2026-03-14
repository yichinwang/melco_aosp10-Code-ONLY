/**
 * @file      TimeAndDate.java
 * @brief     This class is the structure for date and time .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

/**
 * @brief     This class is the structure for date and time .
 */
public class TimeAndDateForWl {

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
     * Member variable to hold the value of state.
     */
    byte mState;

    /**
     * Member variable to hold the value of year.
     */
    byte mYear1;

    /**
     * Member variable to hold the value of year.
     */
    byte mYear2;

    /**
     * Member variable to hold the value of year.
     */
    byte mYear3;

    /**
     * Member variable to hold the value of year.
     */
    byte mYear4;

    /**
     * Member variable to hold the value of month.
     */
    byte mMonth1;

    /**
     * Member variable to hold the value of month.
     */
    byte mMonth2;

    /**
     * Member variable to hold the value of day.
     */
    byte mDay1;

    /**
     * Member variable to hold the value of day.
     */
    byte mDay2;

    /**
     * Member variable to hold the value of hour.
     */
    byte mHour1;

    /**
     * Member variable to hold the value of hour.
     */
    byte mHour2;

    /**
     * Member variable to hold the value of minute.
     */
    byte mMinute1;

    /**
     * Member variable to hold the value of minute.
     */
    byte mMinute2;

    /**
     * Member variable to hold GPS Year High.
     */
    byte mGpsYearHigh;

    /**
     * Member variable to hold Gps Year Low.
     */
    byte mGpsYearLow;

    /**
     * Member variable to hold Gps Month.
     */
    byte mGpsMonth;

    /**
     * Member variable to hold Gps day.
     */
    byte mGpsday;

    /**
     * Member variable to hold Gps Hour.
     */
    byte mGpsHour;

    /**
     * Member variable to hold Gps Minute.
     */
    byte mGpsMinute;

    /**
     * Member variable to hold Gps Second high.
     */
    byte mGpsSecondHigh;

    /**
     * Member variable to hold Gps Second low.
     */
    byte mGpsSecondLow;

    /**
     * @brief Parametrized constructor to initialize the variables based on the request.
     * @param data : Data int array.
     */
    public TimeAndDateForWl(int[] data, byte state) {

        entryLog();
        mYear = data[0];
        mMonth = data[1];
        mDay = data[2];
        mHour = data[3];
        mMinute = data[4];
        mState = state;
        exitLog();
    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the request.
     * @param year : year value.
     * @param month : month value.
     * @param day : day value.
     * @param hour : hour value.
     * @param minute : minute value.
     */
    public TimeAndDateForWl(int year, int month, int day, int hour, int minute) {

        entryLog();

        final char[] cYear = String.valueOf(year).toCharArray();
        final char[] cMonth = new char[2];
        final char[] cHour = new char[2];
        final char[] cMinute = new char[2];
        final char[] cDay = new char[2];

        if (String.valueOf(month).toCharArray().length == 1) {
            cMonth[0] =  String.valueOf(0).toCharArray()[0];
            cMonth[1] =  String.valueOf(month).toCharArray()[0];
        } else {
            cMonth[0] =  String.valueOf(month).toCharArray()[0];
            cMonth[1] =  String.valueOf(month).toCharArray()[1];

        }

        if (String.valueOf(hour).toCharArray().length == 1) {
            cHour[0] =  String.valueOf(0).toCharArray()[0];
            cHour[1] =  String.valueOf(hour).toCharArray()[0];
        } else {
            cHour[0] =  String.valueOf(hour).toCharArray()[0];
            cHour[1] =  String.valueOf(hour).toCharArray()[1];

        }

        if (String.valueOf(minute).toCharArray().length == 1) {
            cMinute[0] =  String.valueOf(0).toCharArray()[0];
            cMinute[1] =  String.valueOf(minute).toCharArray()[0];
        } else {
            cMinute[0] =  String.valueOf(minute).toCharArray()[0];
            cMinute[1] =  String.valueOf(minute).toCharArray()[1];
        }

        if (String.valueOf(day).toCharArray().length == 1) {
            cDay[0] =  String.valueOf(0).toCharArray()[0];
            cDay[1] =  String.valueOf(day).toCharArray()[0];
        } else {
            cDay[0] =  String.valueOf(day).toCharArray()[0];
            cDay[1] =  String.valueOf(day).toCharArray()[1];
        }

        mYear1 = (byte) (Integer.valueOf(cYear[0]) - 48);
        mYear2 = (byte) (Integer.valueOf(cYear[1]) - 48);
        mYear3 = (byte) (Integer.valueOf(cYear[2]) - 48);
        mYear4 = (byte) (Integer.valueOf(cYear[3]) - 48);
        mMonth1 = (byte) (Integer.valueOf(cMonth[0]) - 48);
        mMonth2 = (byte) (Integer.valueOf(cMonth[1]) - 48);
        mDay1 = (byte) (Integer.valueOf(cDay[0]) - 48);
        mDay2 = (byte) (Integer.valueOf(cDay[1]) - 48);
        mHour1 = (byte) (Integer.valueOf(cHour[0]) - 48);
        mHour2 = (byte) (Integer.valueOf(cHour[1]) - 48);
        mMinute1 = (byte) (Integer.valueOf(cMinute[0]) - 48);
        mMinute2 = (byte) (Integer.valueOf(cMinute[1]) - 48);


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
     * @brief  Getter method to get the value of State.
     * @return byte : State value.
     */
    public byte getState() {

        entryLog();
        exitLog();
        return mState;
    }

    /**
     * @brief Setter method to set the value of State.
     * @param state : Reserve value.
     */
    public void setState(byte state) {

        entryLog();
        this.mState = state;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of year.
     * @return byte : year value.
     */
    public byte getYear1() {

        entryLog();
        exitLog();
        return mYear1;
    }

    /**
     * @brief Setter method to set the value of year.
     * @param year1 : year1 value.
     */
    public void setYear1(byte year1) {

        entryLog();
        this.mYear1 = year1;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of year.
     * @return byte : year2 value.
     */
    public byte getYear2() {

        entryLog();
        exitLog();
        return mYear2;
    }

    /**
     * @brief Setter method to set the value of year.
     * @param year2 : year2 value.
     */
    public void setYear2(byte year2) {

        entryLog();
        this.mYear2 = year2;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of year.
     * @return byte : year3 value.
     */
    public byte getYear3() {

        entryLog();
        exitLog();
        return mYear3;
    }

    /**
     * @brief Setter method to set the value of year.
     * @param year3 : year3 value.
     */
    public void setYear3(byte year3) {

        entryLog();
        this.mYear3 = year3;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of year.
     * @return byte : year4 value.
     */
    public byte getYear4() {

        entryLog();
        exitLog();
        return mYear4;
    }

    /**
     * @brief Setter method to set the value of year.
     * @param year4 : year4 value.
     */
    public void setYear4(byte year4) {

        entryLog();
        this.mYear4 = year4;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of month.
     * @return byte : month1 value.
     */
    public byte getMonth1() {

        entryLog();
        exitLog();
        return mMonth1;
    }

    /**
     * @brief Setter method to set the value of month.
     * @param month1 : month1 value.
     */
    public void setMonth1(byte month1) {

        entryLog();
        this.mMonth1 = month1;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of month.
     * @return byte : month2 value.
     */
    public byte getMonth2() {

        entryLog();
        exitLog();
        return mMonth2;
    }

    /**
     * @brief Setter method to set the value of month.
     * @param month2 : month2 value.
     */
    public void setMonth2(byte month2) {

        entryLog();
        this.mMonth2 = month2;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of day.
     * @return byte : day1 value.
     */
    public byte getDay1() {

        entryLog();
        exitLog();
        return mDay1;
    }

    /**
     * @brief Setter method to set the value of day.
     * @param day1 : day value.
     */
    public void setDay1(byte day1) {

        entryLog();
        this.mDay1 = day1;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of day.
     * @return byte : day2 value.
     */
    public byte getDay2() {

        entryLog();
        exitLog();
        return mDay2;
    }

    /**
     * @brief Setter method to set the value of day.
     * @param day2 : day value.
     */
    public void setDay2(byte day2) {

        entryLog();
        this.mDay2 = day2;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of hour.
     * @return byte : hour1 value.
     */
    public byte getHour1() {

        entryLog();
        exitLog();
        return mHour1;
    }

    /**
     * @brief Setter method to set the value of hour.
     * @param hour1 : hour1 value.
     */
    public void setHour1(byte hour1) {

        entryLog();
        this.mHour1 = hour1;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of hour.
     * @return byte : hour2 value.
     */
    public byte getHour2() {

        entryLog();
        exitLog();
        return mHour2;
    }

    /**
     * @brief Setter method to set the value of hour.
     * @param hour2 : hour2 value.
     */
    public void setHour2(byte hour2) {

        entryLog();
        this.mHour2 = hour2;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of minute.
     * @return byte : minute1 value.
     */
    public byte getMinute1() {

        entryLog();
        exitLog();
        return mMinute1;
    }

    /**
     * @brief Setter method to set the value of minute.
     * @param minute1 : minute1 value.
     */
    public void setMinute1(byte minute1) {

        entryLog();
        this.mMinute1 = minute1;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of minute.
     * @return byte : minute2 value.
     */
    public byte getMinute2() {

        entryLog();
        exitLog();
        return mMinute2;
    }

    /**
     * @brief Setter method to set the value of minute.
     * @param minute2 : minute2 value.
     */
    public void setMinute2(byte minute2) {

        entryLog();
        this.mMinute2 = minute2;
        exitLog();

    }


    /**
     * @brief  Getter method to get the value of Gps Year High.
     * @return byte : gps year high value.
     */
    public byte getGpsYearHigh() {

        entryLog();
        exitLog();
        return mGpsYearHigh;
    }

    /**
     * @brief Setter method to set the value of Gps Year High.
     * @param yearHigh : gps year high value.
     */
    public void setGpsYearHigh(byte yearHigh) {

        entryLog();
        this.mGpsYearHigh = yearHigh;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Gps Year Low.
     * @return byte : gps year low value.
     */
    public byte getGpsYearLow() {

        entryLog();
        exitLog();
        return mGpsYearLow;
    }

    /**
     * @brief Setter method to set the value of Gps Year Low.
     * @param yearLow : gps year low value.
     */
    public void setGpsYearLow(byte yearLow) {

        entryLog();
        this.mGpsYearLow = yearLow;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Gps Month.
     * @return byte : gps month value.
     */
    public byte getGpsMonth() {

        entryLog();
        exitLog();
        return mGpsMonth;
    }

    /**
     * @brief Setter method to set the value of Gps Month.
     * @param month : gps month value.
     */
    public void setGpsMonth(int month) {

        entryLog();
        this.mGpsMonth = (byte) month;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Gps Day.
     * @return byte : gps day value.
     */
    public byte getGpsDay() {

        entryLog();
        exitLog();
        return mGpsday;
    }

    /**
     * @brief Setter method to set the value of Gps Day.
     * @param day : gps day value.
     */
    public void setGpsday(int day) {

        entryLog();
        this.mGpsday = (byte) day;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Gps hour.
     * @return byte : gps hour value.
     */
    public byte getGpsHour() {

        entryLog();
        exitLog();
        return mGpsHour;
    }

    /**
     * @brief Setter method to set the value of Gps hour.
     * @param hour : gps hour value.
     */
    public void setGpsHour(int hour) {

        entryLog();
        this.mGpsHour = (byte) hour;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Gps minute.
     * @return byte : gps minute value.
     */
    public byte getGpsMinute() {

        entryLog();
        exitLog();
        return mGpsMinute;
    }

    /**
     * @brief Setter method to set the value of Gps minute.
     * @param minute : gps minute value.
     */
    public void setGpsMinute(int minute) {

        entryLog();
        this.mGpsMinute = (byte) minute;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Gps second high.
     * @return byte : gps second high value.
     */
    public byte getGpsSecondHigh() {

        entryLog();
        exitLog();
        return mGpsSecondHigh;
    }

    /**
     * @brief Setter method to set the value of Gps minute.
     * @param secondHigh : gps second high value.
     */
    public void setGpsSecondHigh(byte secondHigh) {

        entryLog();
        this.mGpsSecondHigh = secondHigh;
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of Gps second low.
     * @return byte : gps second low value.
     */
    public byte getGpsSecondLow() {

        entryLog();
        exitLog();
        return mGpsSecondLow;
    }

    /**
     * @brief Setter method to set the value of Gps second low.
     * @param secondLow : gps second low value.
     */
    public void setGpsSecondLow(byte secondLow) {

        entryLog();
        this.mGpsSecondLow = secondLow;
        exitLog();

    }
}
