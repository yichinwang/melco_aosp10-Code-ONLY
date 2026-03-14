/**
 * @file       TemperatureValue.java
 * @brief      TemperatureValue java holds the Temperature values.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.lib.hvacserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief TemperatureValue class holds the Temperature values. This class contains the
 *        definition of members which is the part of each Temperature values.
 */

public class TemperatureValue implements Parcelable {

    public static final Creator<TemperatureValue> CREATOR = new Creator<TemperatureValue>() {
        @Override
        public TemperatureValue createFromParcel(Parcel in) {
            return new TemperatureValue(in);
        }

        @Override
        public TemperatureValue[] newArray(int size) {
            return new TemperatureValue[size];
        }
    };

    /**
     * Variable to hold Temperature in celsius.
     */
    private float mCelsius;

    /**
     * Variable to hold Temperature in fahrenheit.
     */
    private int mFahrenheit;

    /**
     * Variable to hold rotation angle.
     */
    private int mRotationAngle;

    /**
     * Variable to check whether temp value is valid or not
     */
    private int mValidTemp = HvacServiceInterfaceConstants.INVALID_VALUE;

    /**
     * @brief Default constructor
     */
    public TemperatureValue() {
    }

    /**
     * @breif Parameterized constructor.
     * @param celsius : Temp in celsius
     * @param fahrenheit : Temp in fahrenheit
     */
    public TemperatureValue(float celsius, int fahrenheit) {
        this.mCelsius = celsius;
        this.mFahrenheit = fahrenheit;

    }

    protected TemperatureValue(Parcel in) {
        mCelsius = in.readFloat();
        mFahrenheit = in.readInt();
        mRotationAngle = in.readInt();
        mValidTemp = in.readInt();

    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeFloat(mCelsius);
        dest.writeInt(mFahrenheit);
        dest.writeInt(mRotationAngle);
        dest.writeInt(mValidTemp);

    }

    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to retrieve data as string.
     * @return Setting data : String.
     */
    @Override
    public String toString() {
        StringBuffer settingListItem = new StringBuffer("TemperatureValue{");
        settingListItem.append("mCelsius=" + mCelsius);
        settingListItem.append(", mFahrenheit=" + mFahrenheit);
        settingListItem.append(", mRotationAngle=" + mRotationAngle);
        settingListItem.append(", mValidTemp=" + mValidTemp);
        settingListItem.append("}");
        return settingListItem.toString();
    }

    /**
     * @brief Method to retrieve Temperature in celsius.
     * @return double : Temperature in celsius.
     */
    public float getCelsius() {
        return mCelsius;
    }

    /**
     * @brief Method to set Temperature in celsius.
     * @param mCelsius : Values of temperature in celsius.
     */
    public void setCelsius(float mCelsius) {
        this.mCelsius = mCelsius;
    }

    /**
     * @brief Method to retrieve Temperature in Fahrenheit.
     * @return int : Temperature in Fahrenheit.
     */
    public int getFahrenheit() {
        return mFahrenheit;
    }

    /**
     * @brief Method to set Temperature in Fahrenheit.
     * @param mFahrenheit : Value of temperature in Fahrenheit.
     */
    public void setFahrenheit(int mFahrenheit) {
        this.mFahrenheit = mFahrenheit;
    }

    /**
     * @brief Method to set rotation angle.
     * @return int : value of rotation angle.
     */
    public int getRotationAngle() {
        return mRotationAngle;
    }

    /**
     * @brief Method to set rotation angle.
     * @param mRotationAngle : Rotation angle.
     */
    public void setRotationAngle(int mRotationAngle) {
        this.mRotationAngle = mRotationAngle;
    }

    /**
     * @brief Method to check whether temp is valid or not
     * @return mValidTemp
     */
    public int getValidTemp() {
        return mValidTemp;
    }

    /**
     * @brief Method to set temp is valid or not
     * @param validTemp : valid temp
     */
    public void setValidTemp(int validTemp) {
        this.mValidTemp = validTemp;
    }
}
