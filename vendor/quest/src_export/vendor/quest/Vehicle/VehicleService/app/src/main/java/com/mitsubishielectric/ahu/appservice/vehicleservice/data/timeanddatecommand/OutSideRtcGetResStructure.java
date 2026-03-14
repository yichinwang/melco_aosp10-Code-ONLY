/**
 * @file OutSideRtcGetResStructure.java
 * @brief This class represents the structure of Rtc Get Response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.timeanddatecommand;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.KEYSENSE_TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class represents the structure of Rtc Get Response.
 */
public class OutSideRtcGetResStructure {

    /**
     * Member variable to hold the value of year.
     */
    byte[] mYear;

    /**
     * Member variable to hold the value of month.
     */
    byte mMonth;

    /**
     * Member variable to hold the value of day.
     */
    byte mDay;

    /**
     * Member variable to hold the value of hour.
     */
    byte mHour;

    /**
     * Member variable to hold the value of minute.
     */
    byte mMinute;

    /**
     * Member variable to hold the value of reserve.
     */
    byte mReserve;

    /**
     * Member variable to hold the value of state.
     */
    byte mState;

    /**
     * Member variable to hold the value of result year.
     */
    int mResultYear = Util.getDefaultYear();

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public OutSideRtcGetResStructure(byte[] data) {

        entryLog();
        mYear = new byte[]{data[0], data[1]};
        mMonth = data[2];
        mDay = data[3];
        mHour = data[4];
        mMinute = data[5];
        mReserve = data[6];
        mState = data[7];
        mResultYear = (mYear[1] & 0xFF) | ((mYear[0] & 0xFF) << 8);


        TraceLog.log(Log.INFO, KEYSENSE_TAG, "GET OUTSIDE_RTC RESPONSE - mYear"
            + mYear + ", mMonth " + mMonth + ", mDay " + mDay
            + ", Hour: " + mHour + ", Min: " + mMinute + ", mReserve " + mReserve);
        exitLog();

    }

    /**
     * @brief Getter method to get the value of year.
     * @return byte[] : year value.
     */
    public byte[] getYear() {

        entryLog();
        exitLog();
        return mYear;
    }

    /**
     * @brief Setter method to set the value of year.
     * @param year : year value.
     */
    public void setYear(byte[] year) {

        entryLog();
        this.mYear = year;
        mResultYear = (mYear[1] & 0xFF) | ((mYear[0] & 0xFF) << 8);
        exitLog();

    }

    /**
     * @brief Getter method to get the value of month.
     * @return byte : month value.
     */
    public byte getMonth() {

        entryLog();
        exitLog();
        return mMonth;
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
     * @brief Getter method to get the value of Day.
     * @return byte : month value.
     */
    public byte getDay() {

        entryLog();
        exitLog();
        return mDay;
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
     * @brief Getter method to get the value of Hour.
     * @return byte : Hour value.
     */
    public byte getHour() {

        entryLog();
        exitLog();
        return mHour;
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
     * @brief Getter method to get the value of Minute.
     * @return byte : Minute value.
     */
    public byte getMinute() {

        entryLog();
        exitLog();
        return mMinute;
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
     * @brief Getter method to get the value of Reserve.
     * @return byte : Reserve value.
     */
    public byte getSecond() {

        entryLog();
        exitLog();
        return mReserve;
    }

    /**
     * @brief Setter method to set the value of Reserve.
     * @param reserve : Reserve value.
     */
    public void setSecond(byte reserve) {

        entryLog();
        this.mReserve = reserve;
        exitLog();

    }

    /**
     * @brief Getter method to get the value of State.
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
     * @brief Getter method to get the value of year.
     * @return int : year value.
     */
    public int getResultYear() {

        entryLog();
        exitLog();
        return mResultYear;
    }

    /**
     * @brief Setter method to get the value of year.
     * @param resultYear : year value.
     */
    public void setResultYear(int resultYear) {
        entryLog();
        mResultYear = resultYear;
        exitLog();
    }

    /**
     * @brief Method to check the valid Rtc Time
     * @return boolean : boolean value of valid Rtc
     */
    public boolean checkRtcValid() {

        entryLog();
        boolean check = true;
        if (getResultYear() < 0 || getResultYear() > 65534) {
            check = false;
        }
        if (mMonth < VehicleServiceConstants.INITIAL_VALUE_ONE || mMonth > VehicleServiceConstants
            .MAX_MONTH_VALUE) {
            check = false;
        }
        if (mDay < VehicleServiceConstants.INITIAL_VALUE_ONE || mDay > VehicleServiceConstants
            .MAX_DAY_VALUE) {
            check = false;
        }
        if (mHour < 0 && mHour > 23) {
            check = false;
        }
        if (mMinute < 0 && mMinute > 59) {
            check = false;
        }
        if (mState == 0) {
            check = false;
        }

        TraceLog.log(Log.WARN, "TIMERESET", "check RTC valid " + check);
        exitLog();
        return check;

    }


}
