/**
 * @file      DabChannelInfo.java
 * @brief     This is the class for Dab channel info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Set;

/**
 * @brief Radio DabSettingInfo class.
 */
public class DabChannelInfo implements Parcelable {

    /**
     * Member variable for keeping the channel label.
     */
    private String mLabel;

    /**
     * Member variable for keeping the channel frequency.
     */
    private int mFrequency;

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DabChannelInfo> CREATOR = new Creator<DabChannelInfo>() {

        // Return the instances of FmSettingInfo Parcelable class.
        @Override
        public DabChannelInfo createFromParcel(Parcel in) {
            return new DabChannelInfo(in);
        }

        //Return the the size of FmSettingInfo.
        @Override
        public DabChannelInfo[] newArray(int size) {
            return new DabChannelInfo[size];
        }
    };

    /**
     * @brief Default constructor.
     */
    public DabChannelInfo() {
    }

    /**
     * @brief This method is called to get channel label.
     * @return string : Channel label.
     */
    public String getLabel() {
        return mLabel;
    }

    /**
     * @brief This method is called to set channel label.
     * @param label : Channel label.
     */
    public void setLabel(String label) {
        mLabel = label;
    }

    /**
     * @brief This method is called to get channel frequency.
     * @return int : Channel frequency.
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief This method is called to set channel frequency.
     * @param frequency : Channel frequency.
     */
    public void setFrequency(int frequency) {
        mFrequency = frequency;
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DabChannelInfo(Parcel in) {
        mLabel = in.readString();
        mFrequency = in.readInt();
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        return "DabChannelInfo{" +
                "mLabel=" + mLabel +
                ", mFrequency=" + mFrequency +
                '}';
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
        dest.writeString(mLabel);
        dest.writeInt(mFrequency);
    }
}
