/**
 * @file       PhoneData.java
 * @brief      PhoneData provide the model to store the data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @biref Class to store the info code and utf text data.
 */
public class PhoneData implements Parcelable {

    public static final Creator<PhoneData> CREATOR = new Creator<PhoneData>() {
        @Override
        public PhoneData createFromParcel(Parcel in) {
            return new PhoneData(in);
        }

        @Override
        public PhoneData[] newArray(int size) {
            return new PhoneData[size];
        }
    };

    /**
     * Instance to store the Name or phone number.
     */
    private String mTextData;

    /**
     * Instance to store the contact call type.
     */
    private int mInfoCode;

    /**
     * @brief Parameter Constructor.
     * @param in Parcel Data.
     */
    protected PhoneData(Parcel in) {
        mTextData = in.readString();
        mInfoCode = in.readInt();
    }

    /**
     * @breif Default constructor
     */
    public PhoneData() {}

    /**
     * @brief Method to get text data.
     */
    public String getTextData() {
        return mTextData;
    }

    /**
     * @brief Method to set text data.
     * @param mTextData It can be any text data.
     */
    public void setTextData(String mTextData) {
        this.mTextData = mTextData;
    }

    /**
     * @brief Method to get info code.
     */
    public int getInfoCode() {
        return mInfoCode;
    }

    /**
     * @brief Method to set info code.
     * @param mInfoCode Info code to be set.
     */
    public void setInfoCode(int mInfoCode) {
        this.mInfoCode = mInfoCode;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mTextData);
        dest.writeInt(mInfoCode);
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return "" + mTextData + "," + mInfoCode;
    }
}
