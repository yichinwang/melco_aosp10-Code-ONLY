/**
 * @file        OutSideRtcGetResStructure.java
 * @brief       This class represents the structure of telematic time and date  Response.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;



public class TelematicTimeDateStatusNotificationStructure {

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
     * @brief Default constructor to initialize variables to default value.
     */
    public TelematicTimeDateStatusNotificationStructure() {

        entryLog();
        mYear1 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mYear2 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mYear3 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mYear4 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMonth1 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMonth2 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDay1 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDay2 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHour1 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHour2 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMinute1 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMinute2 = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public TelematicTimeDateStatusNotificationStructure(byte[] data) {

        entryLog();
        mYear1 = data[0];
        mYear2 = data[1];
        mYear3 = data[2];
        mYear4 = data[3];
        mMonth1 = data[4];
        mMonth2 = data[5];
        mDay1 = data[6];
        mDay2 = data[7];
        mHour1 = data[8];
        mHour2 = data[9];
        mMinute1 = data[10];
        mMinute2 = data[11];
        exitLog();

    }

    /**
     * @brief  Getter method to get the value of year.
     * @return int : year value.
     */
    public int getYear1() {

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
     * @return int : year2 value.
     */
    public int getYear2() {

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
     * @return int : year3 value.
     */
    public int getYear3() {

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
     * @return int : year4 value.
     */
    public int getYear4() {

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
     * @brief  Getter method to get the value of year.
     * @return int : year value.
     */
    public int getYear() {

        entryLog();
        int year = Integer.parseInt(String.valueOf(mYear1)
                + String.valueOf(mYear2)
                + String.valueOf(mYear3)
                + String.valueOf(mYear4));
        exitLog();
        return year;
    }

    /**
     * @brief  Getter method to get the value of month.
     * @return int : month value.
     */
    public int getMonth() {

        entryLog();
        int month = Integer.parseInt(String.valueOf(mMonth1)
                + String.valueOf(mMonth2));
        exitLog();
        return month;
    }

    /**
     * @brief  Getter method to get the value of day.
     * @return int : day value.
     */
    public int getDay() {

        entryLog();
        int day = Integer.parseInt(String.valueOf(mDay1)
                + String.valueOf(mDay2));

        exitLog();
        return day;
    }

    /**
     * @brief  Getter method to get the value of hour.
     * @return int : hour value.
     */
    public int getHour() {

        entryLog();
        int hour = Integer.parseInt(String.valueOf(mHour1)
                + String.valueOf(mHour2));

        exitLog();
        return hour;
    }

    /**
     * @brief  Getter method to get the value of minute.
     * @return int : minute value.
     */
    public int getMinute() {

        entryLog();
        int hour = Integer.parseInt(String.valueOf(mMinute1)
                + String.valueOf(mMinute2));

        exitLog();
        return hour;
    }


    /**
     * @brief  Getter method to get the value of month.
     * @return int : month1 value.
     */
    public int getMonth1() {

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
     * @return int : month2 value.
     */
    public int getMonth2() {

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
     * @return int : day1 value.
     */
    public int getDay1() {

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
     * @return int : day2 value.
     */
    public int getDay2() {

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
     * @return int : hour1 value.
     */
    public int getHour1() {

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
     * @return int : hour2 value.
     */
    public int getHour2() {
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
     * @return int : minute1 value.
     */
    public int getMinute1() {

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
     * @return int : minute2 value.
     */
    public int getMinute2() {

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
     * @brief Method to check the valid Ipc Time
     * @return  boolean : boolean value of valid Ipc
     */
    public boolean checkIpcValid() {

        entryLog();
        boolean value;
        if (mYear1 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mYear2 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mYear3 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mYear4 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mMonth1 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mMonth2 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mDay1 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mDay2 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mHour1 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mHour2 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mMinute1 == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mMinute2 == SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
            value = false;
        } else {
            if ((!getIpcValue(mYear1)) && (!getIpcValue(mYear2)) && (!getIpcValue(mYear3))
                    && (!getIpcValue(mYear4)) && (!getIpcValue(mMonth1))
                    && (!getIpcValue(mMonth2)) && (!getIpcValue(mDay1)) && (!getIpcValue(mDay2))
                    && (!getIpcValue(mHour1)) && (!getIpcValue(mHour2))
                    && (!getIpcValue(mMinute1)) && (!getIpcValue(mMinute2))) {
                value = false;
            } else {
                value = true;
            }
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to get the valid Ipc
     * @return  boolean value : Data byte array of Time and date status notification.
     */
    private boolean getIpcValue(int value) {

        boolean check = false;
        if ((value >= 0) && (value <= 9)) {
            check = true;
        } else {
            check = false;
        }
        return check;
    }


}
