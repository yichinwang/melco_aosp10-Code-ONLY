/**
 * @file      DeviceReadData.java
 * @brief     This is the class for reading device data
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Class for reading device data.
 */
public class DeviceReadData implements Parcelable {

    /**
     * Member variable for keeping length of read data.
     */
    private int mLength;

    /**
     * Member variable for keeping data.
     */
    private String mReadData;

    /**
     * Member variable for keeping result.
     */
    private int mResult;

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DeviceReadData(Parcel in) {
        mLength = in.readInt();
        mReadData = in.readString();
        mResult = in.readInt();
    }

    /**
     * @brief This is the default constructor for DeviceReadData.
     */
    public DeviceReadData() {
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DeviceReadData> CREATOR = new Creator<DeviceReadData>() {
        // Return the instances of  StationInfo Parcelable class.
        @Override
        public DeviceReadData createFromParcel(Parcel in) {
            return new DeviceReadData(in);
        }

        //Return the the size of StationInfo.
        @Override
        public DeviceReadData[] newArray(int size) {
            return new DeviceReadData[size];
        }
    };

    /**
     * @brief  This method is called for getting
     * @return int: Read data length.
     */
    public int getLength() {
        return mLength;
    }

    /**
     * @brief This method is called for setting length.
     * @param length: Read data length.
     */
    public void setLength(int length) {
        mLength = length;
    }

    /**
     * @brief  This method is called for getting read data.
     * @return String: String read from device.
     */
    public String getReadData() {
        return mReadData;
    }

    /**
     * @brief This method is called for setting read data.
     * @param readData: Data read from device.
     */
    public void setReadData(String readData) {
        mReadData = readData;
    }

    /**
     * @brief  This method is called for getting result.
     * @return int: Read result.
     */
    public int getResult() {
        return mResult;
    }

    /**
     * @brief This method is called for setting result.
     * @param result: Read result.
     */
    public void setResult(int result) {
        mResult = result;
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
        dest.writeInt(mLength);
        dest.writeString(mReadData);
        dest.writeInt(mResult);
    }
}
