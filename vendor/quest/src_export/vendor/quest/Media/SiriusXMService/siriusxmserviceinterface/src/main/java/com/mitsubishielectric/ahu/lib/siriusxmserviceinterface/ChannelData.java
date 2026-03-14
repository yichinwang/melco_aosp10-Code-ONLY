/*
 * @file      ChannelData.java
 * @brief     This is the class for channel name and number for now playing screen loading state.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This is the class for channel name and number for now playing screen loading state.
 */
public class ChannelData implements Parcelable {

    /**
     * Member variable for keeping the channel number.
     */
    private long mChannelNumber;

    /**
     * Member variable for keeping the channel name.
     */
    private String mChannelName;

    /**
     * Member variable for keeping the channel logo.
     */
    private String mChannelLogo;

    /**
     * Member variable for keeping the channel short name.
     */
    private String mShortName;

    /**
     * @brief This is the parametrized constructor for ChannelData.
     * @param channelNumber : Current tuned channel number.
     * @param channelName   : Current tuned channel name.
     * @param channelLogo   : Current tuned channel logo.
     * @param shortName     : Current tuned channel short name.
     */
    public ChannelData(long channelNumber, String channelName, String channelLogo, String shortName) {
        mChannelNumber = channelNumber;
        mChannelName = Utils.getString(channelName);
        mChannelLogo = Utils.getString(channelLogo);
        mShortName = Utils.getString(shortName);
    }

    /**
     * @brief  This method is called for getting channel number.
     * @return long : Returns the Channel number.
     */
    public long getChannelNumber() {
        return mChannelNumber;
    }

    /**
     * @brief  This method is called for getting display Channel name.
     * @return String : Returns the Channel name to display.
     */
    public String getChannelName() {
        return mChannelName;
    }

    /**
     * @brief  This method is called for getting display Channel logo.
     * @return String : Returns the Channel logo to display.
     */
    public String getChannelLogo() {
        return mChannelLogo;
    }

    /**
     * @brief  This method is called for getting display Channel short name.
     * @return String : Returns the Channel short name to display.
     */
    public String getShortName() {
        return mShortName;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : A bitmask indicating the set of special object types marshaled
     *               by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *                May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(mChannelNumber);
        dest.writeString(mChannelName);
        dest.writeString(mChannelLogo);
        dest.writeString(mShortName);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : Parcel object.
     */
    protected ChannelData(Parcel in) {
        mChannelNumber = in.readLong();
        mChannelName = in.readString();
        mChannelLogo = in.readString();
        mShortName = in.readString();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Parcelable.Creator<ChannelData> CREATOR = new Parcelable.Creator<ChannelData>() {
        @Override
        public ChannelData createFromParcel(Parcel source) {
            return new ChannelData(source);
        }

        @Override
        public ChannelData[] newArray(int size) {
            return new ChannelData[size];
        }
    };

    /**
     * @return String : ChannelData object in human readable form
     * @brief This method will print the field in readable format.at.
     */
    @Override
    public String toString() {
        return "ChannelData{" +
                "mChannelNumber=" + mChannelNumber +
                ", mChannelName='" + mChannelName + '\'' +
                ", mChannelLogo='" + mChannelLogo + '\'' +
                ", mShortName='" + mShortName + '\'' +
                '}';
    }
}
