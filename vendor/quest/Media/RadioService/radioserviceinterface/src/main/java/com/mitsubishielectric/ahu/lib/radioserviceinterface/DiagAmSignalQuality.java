/**
 * @file      DiagAmSignalQuality.java
 * @brief     This is the class for radio AM signal quality information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief AM signal quality class.
 */
public class DiagAmSignalQuality implements Parcelable {

    /**
     * Member variable for keeping Adjacent.
     */
    private int mAdjacent;

    /**
     * Member variable for keeping CoChannel.
     */
    private int mCoChannel;

    /**
     * Member variable for keeping FeadbackAgc.
     */
    private int mFeadbackAgc;

    /**
     * Member variable for keeping IfKHz.
     */
    private int mIfKHz;

    /**
     * Member variable for keeping  InpuRadioConstants.TAGc.
     */
    private int mInputAgc;

    /**
     * Member variable for keeping Level.
     */
    private int mLevel;

    /**
     * Member variable for keeping frequency
     */
    private int mFrequency;

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mAdjacent : " + mAdjacent);
        strBuffer.append(", mCoChannel : " + mCoChannel);
        strBuffer.append(", mFeadbackAgc : " + mFeadbackAgc);
        strBuffer.append(", mIfKHz : " + mIfKHz);
        strBuffer.append(", mInputAgc : " + mInputAgc);
        strBuffer.append(", mLevel : " + mLevel);
        strBuffer.append(", mFrequency : " + mFrequency);
        return strBuffer.toString();
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DiagAmSignalQuality(Parcel in) {
        mAdjacent = in.readInt();
        mCoChannel = in.readInt();
        mFeadbackAgc = in.readInt();
        mIfKHz = in.readInt();
        mInputAgc = in.readInt();
        mLevel = in.readInt();
        mFrequency = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DiagAmSignalQuality> CREATOR = new Creator<DiagAmSignalQuality>() {
        // Return the instances of  StationInfo Parcelable class.
        public DiagAmSignalQuality createFromParcel(Parcel in) {
            return new DiagAmSignalQuality(in);
        }

        //Return the the size of StationInfo.
        public DiagAmSignalQuality[] newArray(int size) {
            return new DiagAmSignalQuality[size];
        }
    };

    /**
     * @brief This is the default constructor for DiagAmSignalQuality.
     */
    public DiagAmSignalQuality() {

    }

    /**
     * @brief  This method is called for getting adjacent.
     * @return int: Returns adjacent.
     */
    public int getAdjacent() {
        return mAdjacent;
    }

    /**
     * @brief  This method is called for getting CoChannel.
     * @return int: returns CoChannel.
     */
    public int getCoChannel() {
        return mCoChannel;
    }

    /**
     * @brief  This method is called for getting FeadbackAgc.
     * @return int: Returns FeadbackAgc.
     */
    public int getFeadbackAgc() {
        return mFeadbackAgc;
    }

    /**
     * @brief  This method is called for getting IfKHz.
     * @return int: returns IfKHz.
     */
    public int getIfKHz() {
        return mIfKHz;
    }

    /**
     * @brief  This method is called for getting InpuRadioConstants.TAGc.
     * @return int: Returns InpuRadioConstants.TAGc.
     */
    public int getInputAgc() {
        return mInputAgc;
    }

    /**
     * @brief  This method is called for getting Level.
     * @return int: Returns Level.
     */
    public int getLevel() {
        return mLevel;
    }

    /**
     * @brief  This method is called for getting Frequency.
     * @return int: Returns Frequency.
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief This method is called for setting adjacent.
     * @param adjacent: adjacent.
     */
    public void setAdjacent(int adjacent) {
        mAdjacent = adjacent;
    }

    /**
     * @brief This method is called for setting coChannel.
     * @param coChannel: CoChannel.
     */
    public void setCoChannel(int coChannel) {
        mCoChannel = coChannel;
    }

    /**
     * @brief This method is called for setting feadbackAgc.
     * @param feadbackAgc: FeadbackAgc.
     */
    public void setFeadbackAgc(int feadbackAgc) {
        mFeadbackAgc = feadbackAgc;
    }

    /**
     * @brief This method is called for setting ifKHz.
     * @param ifKHz: IfKHz.
     */
    public void setIfKHz(int ifKHz) {
        mIfKHz = ifKHz;
    }

    /**
     * @brief This method is called for setting inpuRadioConstants.TAGc.
     * @param inputAgc: InpuRadioConstants.TAGc.
     */
    public void setInputAgc(int inputAgc) {
        mInputAgc = inputAgc;
    }

    /**
     * @brief This method is called for setting level.
     * @param level: Level.
     */
    public void setLevel(int level) {
        mLevel = level;
    }

    /**
     * @brief This method is called for setting Frequency.
     * @param frequency: Frequency.
     */
    public void setFrequency(int frequency) {
        mFrequency = frequency;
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
        dest.writeInt(mAdjacent);
        dest.writeInt(mCoChannel);
        dest.writeInt(mFeadbackAgc);
        dest.writeInt(mIfKHz);
        dest.writeInt(mInputAgc);
        dest.writeInt(mLevel);
        dest.writeInt(mFrequency);
    }
}
