/**
 * @file      AmSettingInfo.java
 * @brief     This is the class for AM radio settings info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio AmSettingInfo class.
 */
public class AmSettingInfo implements Parcelable {

    /**
     * Member variable for keeping the supported band.
     */
    private boolean mBandSupported;

    /**
     * Member variable for keeping the lower frequency.
     */
    private int mLowerFrequency;

    /**
     * Member variable for keeping the upper frequency.
     */
    private int mUpperFrequency;

    /**
     * Member variable for keeping the step size.
     */
    private int mStep;

    /**
     * Member variable for keeping the frequency step width during Scan .
     */
    private int mStepScan;

    /**
     * Member variable for keeping the supported Hd-radio.
     */
    private boolean mHdRadioSupported;

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<AmSettingInfo> CREATOR = new Creator<AmSettingInfo>() {

        // Return the instances of AmSettingInfo Parcelable class.
        @Override
        public AmSettingInfo createFromParcel(Parcel in) {
            return new AmSettingInfo(in);
        }

        //Return the the size of AmSettingInfo.
        @Override
        public AmSettingInfo[] newArray(int size) {
            return new AmSettingInfo[size];
        }
    };

    /**
     * @brief Default constructor.
     */
    public AmSettingInfo() {
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected AmSettingInfo(Parcel in) {
        mBandSupported = in.readByte() != 0;
        mLowerFrequency = in.readInt();
        mUpperFrequency = in.readInt();
        mStep = in.readInt();
        mStepScan = in.readInt();
        mHdRadioSupported = in.readByte() != 0;
    }

    /**
     * @brief This method is called to set band supported.
     * @param bandSupported : band supported.
     */
    public void setBandSupported(boolean bandSupported) {
        mBandSupported = bandSupported;
    }

    /**
     * @brief This method is called to set lower frequency.
     * @param lowerFrequency : AM lower frequency.
     */
    public void setLowerFrequency(int lowerFrequency) {
        mLowerFrequency = lowerFrequency;
    }

    /**
     * @brief This method is called to set upper frequency.
     * @param upperFrequency : AM upper frequency.
     */
    public void setUpperFrequency(int upperFrequency) {
        mUpperFrequency = upperFrequency;
    }

    /**
     * @brief This method is called to set step size.
     * @param step : step size.
     */
    public void setStep(int step) {
        mStep = step;
    }

    /**
     * @brief This method is called to set step size during scan.
     * @param stepScan : step size.
     */
    public void setStepScan(int stepScan) {
        mStepScan = stepScan;
    }

    /**
     * @brief This method is called to set hd radio supported.
     * @param hdRadioSupported : hd radio supported.
     */
    public void setHdRadioSupported(boolean hdRadioSupported) {
        mHdRadioSupported = hdRadioSupported;
    }

    /**
     * @brief  This method is to get supported band.
     * @return boolean : returns band.
     */
    public boolean getBandSupported() {
        return mBandSupported;
    }

    /**
     * @brief  This method is to get lower frequency.
     * @return int : returns AM lower frequency.
     */
    public int getLowerFrequency() {
        return mLowerFrequency;
    }

    /**
     * @brief  This method is to get upper frequency.
     * @return int : returns AM upper frequency
     */
    public int getUpperFrequency() {
        return mUpperFrequency;
    }

    /**
     * @brief  This method is to get step size.
     * @return int : returns step size.
     */
    public int getStep() {
        return mStep;
    }

    /**
     * @brief  This method is to get step size during scan.
     * @return int : returns step size.
     */
    public int getStepScan() {
        return mStepScan;
    }

    /**
     * @brief  This method is to get Hd radio support data.
     * @return boolean : returns hd radio supported data.
     */
    public boolean getHdRadioSupported() {
        return mHdRadioSupported;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        return "AmSettingInfo{" +
                "mBandSupported=" + mBandSupported +
                ", mLowerFrequency=" + mLowerFrequency +
                ", mUpperFrequency=" + mUpperFrequency +
                ", mStep=" + mStep +
                ", mStepScan=" + mStepScan +
                ", mHdRadioSupported=" + mHdRadioSupported +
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
        dest.writeByte((byte) (mBandSupported ? 1 : 0));
        dest.writeInt(mLowerFrequency);
        dest.writeInt(mUpperFrequency);
        dest.writeInt(mStep);
        dest.writeInt(mStepScan);
        dest.writeByte((byte) (mHdRadioSupported ? 1 : 0));
    }
}
