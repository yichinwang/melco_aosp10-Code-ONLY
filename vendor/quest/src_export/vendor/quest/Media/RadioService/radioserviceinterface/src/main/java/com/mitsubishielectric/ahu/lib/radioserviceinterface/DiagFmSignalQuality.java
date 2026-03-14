/**
 * @file      DiagFmSignalQuality.java
 * @brief     This is the class for radio FM signal quality information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief FM signal quality class.
 */
public class DiagFmSignalQuality implements Parcelable {

    /**
     * Member variable for keeping Bw.
     */
    private int mBw;

    /**
     * Member variable for keeping FeadbackAgc.
     */
    private int mFeadbackAgc;

    /**
     * Member variable for keeping IfKHz.
     */
    private int mIfKHz;

    /**
     * Member variable for keeping mInputAgc.
     */
    private int mInputAgc;

    /**
     * Member variable for keeping Level.
     */
    private int mLevel;

    /**
     * Member variable for keeping Multipath.
     */
    private int mMultipath;

    /**
     * Member variable for keeping TypeTuner.
     */
    private int mTypeTuner;

    /**
     * Member variable for keeping Usn.
     */
    private int mUsn;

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
        strBuffer.append(", mBw : " + mBw);
        strBuffer.append(", mFeadbackAgc : " + mFeadbackAgc);
        strBuffer.append(", mIfKHz : " + mIfKHz);
        strBuffer.append(", mInputAgc : " + mInputAgc);
        strBuffer.append(", mLevel : " + mLevel);
        strBuffer.append(", mMultipath : " + mMultipath);
        strBuffer.append(", mTypeTuner : " + mTypeTuner);
        strBuffer.append(", mUsn : " + mUsn);
        strBuffer.append(", mFrequency : " + mFrequency);
        return strBuffer.toString();
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DiagFmSignalQuality(Parcel in) {
        mBw = in.readInt();
        mFeadbackAgc = in.readInt();
        mIfKHz = in.readInt();
        mInputAgc = in.readInt();
        mLevel = in.readInt();
        mMultipath = in.readInt();
        mTypeTuner = in.readInt();
        mUsn = in.readInt();
        mFrequency = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DiagFmSignalQuality> CREATOR = new Creator<DiagFmSignalQuality>() {
        // Return the instances of  StationInfo Parcelable class.
        public DiagFmSignalQuality createFromParcel(Parcel in) {
            return new DiagFmSignalQuality(in);
        }

        //Return the the size of StationInfo.
        public DiagFmSignalQuality[] newArray(int size) {
            return new DiagFmSignalQuality[size];
        }
    };

    /**
     * @brief This is the default constructor for DiagFmSignalQuality.
     */
    public DiagFmSignalQuality() {
    }

    /**
     * @brief  This method is called for getting bw.
     * @return int: Returns bw.
     */
    public int getBw() {
        return mBw;
    }

    /**
     * @brief  This method is called for getting feadbackAgc.
     * @return int: Returns feadbackAgc.
     */
    public int getFeadbackAgc() {
        return mFeadbackAgc;
    }

    /**
     * @brief  This method is called for getting ifKHz.
     * @return int: Returns ifKHz.
     */
    public int getIfKHz() {
        return mIfKHz;
    }

    /**
     * @brief  This method is called for getting inpuRadioConstants.TAGc.
     * @return int: Returns inpuRadioConstants.TAGc.
     */
    public int getInputAgc() {
        return mInputAgc;
    }

    /**
     * @brief  This method is called for getting level.
     * @return int: Returns level.
     */
    public int getLevel() {
        return mLevel;
    }

    /**
     * @brief  This method is called for getting multipath.
     * @return int: Returns multipath.
     */
    public int getMultipath() {
        return mMultipath;
    }

    /**
     * @brief  This method is called for getting typeTuner.
     * @return int: Returns typeTuner.
     */
    public int getTypeTuner() {
        return mTypeTuner;
    }

    /**
     * @brief  This method is called for getting usn.
     * @return int: Returns usn.
     */
    public int getUsn() {
        return mUsn;
    }

    /**
     * @brief  This method is called for getting Frequency.
     * @return int: Returns Frequency.
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief This method is called for setting usn.
     * @param bw: Bw.
     */
    public void setBw(int bw) {
        mBw = bw;
    }

    /**
     * @brief This method is called for setting feadbackAgc.
     * @param feadbackAgc: Feadback agc.
     */
    public void setFeadbackAgc(int feadbackAgc) {
        mFeadbackAgc = feadbackAgc;
    }

    /**
     * @brief This method is called for setting ifKHz.
     * @param ifKHz: If in KHz.
     */
    public void setIfKHz(int ifKHz) {
        mIfKHz = ifKHz;
    }

    /**
     * @brief This method is called for setting inpuRadioConstants.TAGc.
     * @param inputAgc: Input agc.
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
     * @brief This method is called for setting multipath.
     * @param multipath: Multipath.
     */
    public void setMultipath(int multipath) {
        mMultipath = multipath;
    }

    /**
     * @brief This method is called for setting typeTuner.
     * @param typeTuner: Type tuner.
     */
    public void setTypeTuner(int typeTuner) {
        mTypeTuner = typeTuner;
    }

    /**
     * @brief This method is called for setting usn.
     * @param usn: usn.
     */
    public void setUsn(int usn) {
        mUsn = usn;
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
        dest.writeInt(mBw);
        dest.writeInt(mFeadbackAgc);
        dest.writeInt(mIfKHz);
        dest.writeInt(mInputAgc);
        dest.writeInt(mLevel);
        dest.writeInt(mMultipath);
        dest.writeInt(mTypeTuner);
        dest.writeInt(mUsn);
        dest.writeInt(mFrequency);
    }
}
