/**
 * @file      FmSettingInfo.java
 * @brief     This is the class for FM radio settings info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.HashSet;
import java.util.Set;

/**
 * @brief Radio FmSettingInfo class.
 */
public class FmSettingInfo implements Parcelable {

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
     * Member variable for keeping the FM deemphasis type.
     */
    private int mDeemphasis;

    /**
     * Member variable for keeping the supported Hd-radio.
     */
    private boolean mHdRadioSupported;

    /**
     * Member variable for keeping the alternative frequency supported.
     */
    private boolean mAfSupported;

    /**
     * Member variable for keeping the traffic announcement supported.
     */
    private boolean mTaSupported;

    /**
     * Member variable for keeping the PTY interrupt type supported.
     */
    private Set<Integer> mPtyInterruptTypeSupported;

    /**
     * Member variable for keeping the list sort type supported.
     */
    private int mListSortTypeSupported;

    /**
     * Member variable for keeping the dual tuner supported .
     */
    private boolean mDualTunerSupported;

    /**
     * Member variable for keeping the phase diver supported .
     */
    private boolean mPhaseDiverSupported;

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<FmSettingInfo> CREATOR = new Creator<FmSettingInfo>() {

        // Return the instances of FmSettingInfo Parcelable class.
        @Override
        public FmSettingInfo createFromParcel(Parcel in) {
            return new FmSettingInfo(in);
        }

        //Return the the size of FmSettingInfo.
        @Override
        public FmSettingInfo[] newArray(int size) {
            return new FmSettingInfo[size];
        }
    };

    /**
     * @brief Default constructor.
     */
    public FmSettingInfo() {
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected FmSettingInfo(Parcel in) {
        mBandSupported = in.readByte() != 0;
        mLowerFrequency = in.readInt();
        mUpperFrequency = in.readInt();
        mStep = in.readInt();
        mStepScan = in.readInt();
        mDeemphasis = in.readInt();
        mHdRadioSupported = in.readByte() != 0;
        mAfSupported = in.readByte() != 0;
        mTaSupported = in.readByte() != 0;
        mListSortTypeSupported = in.readInt();
        mDualTunerSupported = in.readByte() != 0;
        mPhaseDiverSupported = in.readByte() != 0;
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
     * @brief This method is called to set deemphasis type.
     * @param deemphasis : FM deemphasis type.
     */
    public void setDeemphasis(int deemphasis) {
        mDeemphasis = deemphasis;
    }

    /**
     * @brief This method is called to set hd radio supported.
     * @param hdRadioSupported : hd radio supported.
     */
    public void setHdRadioSupported(boolean hdRadioSupported) {
        mHdRadioSupported = hdRadioSupported;
    }

    /**
     * @brief This method is called to set alternative frequency supported.
     * @param afSupported : alternative frequency.
     */
    public void setAfSupported(boolean afSupported) {
        mAfSupported = afSupported;
    }

    /**
     * @brief This method is called to set
     * @param taSupported :
     */
    public void setTaSupported(boolean taSupported) {
        mTaSupported = taSupported;
    }

    /**
     * @brief This method is called to set supported traffic announcement.
     * @param ptyInterruptTypeSupported : traffic announcement supported.
     */
    public void setPtyInterruptTypeSupported(Set<Integer> ptyInterruptTypeSupported) {
        Set<Integer> ptyInterruptTypeSupportedCopy = new HashSet<>(ptyInterruptTypeSupported);
        mPtyInterruptTypeSupported = ptyInterruptTypeSupportedCopy;
    }

    /**
     * @brief This method is called to set list sort type supported.
     * @param listSortTypeSupported : supported list sort type.
     */
    public void setListSortTypeSupported(int listSortTypeSupported) {
        mListSortTypeSupported = listSortTypeSupported;
    }

    /**
     * @brief This method is called to set supported dual tuner.
     * @param mDualTunerSupported : supported dual tuner.
     */
    public void setmDualTunerSupported(boolean mDualTunerSupported) {
        this.mDualTunerSupported = mDualTunerSupported;
    }

    /**
     * @brief This method is called to set supported phase driver.
     * @param mPhaseDiverSupported : supported phase driver.
     */
    public void setmPhaseDiverSupported(boolean mPhaseDiverSupported) {
        this.mPhaseDiverSupported = mPhaseDiverSupported;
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
     * @brief  This method is to get deemphasis.
     * @return int : returns deemphasis.
     */
    public int getDeemphasis() {
        return mDeemphasis;
    }

    /**
     * @brief  This method is to get Hd radio support data.
     * @return boolean : returns hd radio supported data.
     */
    public boolean getHdRadioSupported() {
        return mHdRadioSupported;
    }

    /**
     * @brief  This method is to get alternative frequency supported.
     * @return int : returns alternative frequency supported.
     */
    public boolean getAfSupported() {
        return mAfSupported;
    }

    /**
     * @brief  This method is to get traffic announcement supported.
     * @return boolean : returns traffic announcement supported.
     */
    public boolean getTaSupported() {
        return mTaSupported;
    }

    /**
     * @brief  This method is to get PtyInterrupt type supported.
     * @return Set<Integer> : returns PtyInterrupt type supported.
     */
    public Set<Integer> getPtyInterruptTypeSupported() {
        return new HashSet<>(mPtyInterruptTypeSupported);
    }

    /**
     * @brief  This method is to get list sort type supported.
     * @return int : returns list sort type supported.
     */
    public int getListSortTypeSupported() {
        return mListSortTypeSupported;
    }

    /**
     * @brief  This method is to get dual tuner supported.
     * @return boolean : returns dual tuner supported.
     */
    public boolean getDualTunerSupported() {
        return mDualTunerSupported;
    }

    /**
     * @brief  This method is to get phase diver supported.
     * @return boolean : returns phase diver supported.
     */
    public boolean getPhaseDiverSupported() {
        return mPhaseDiverSupported;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        return "FmSettingInfo{" +
                "mBandSupported=" + mBandSupported +
                ", mLowerFrequency=" + mLowerFrequency +
                ", mUpperFrequency=" + mUpperFrequency +
                ", mStep=" + mStep +
                ", mStepScan=" + mStepScan +
                ", mDeemphasis=" + mDeemphasis +
                ", mHdRadioSupported=" + mHdRadioSupported +
                ", mAfSupported=" + mAfSupported +
                ", mTaSupported=" + mTaSupported +
                ", mPtyInterruptTypeSupported=" + mPtyInterruptTypeSupported +
                ", mListSortTypeSupported=" + mListSortTypeSupported +
                ", mDualTunerSupported=" + mDualTunerSupported +
                ", mPhaseDiverSupported=" + mPhaseDiverSupported +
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
        dest.writeInt(mDeemphasis);
        dest.writeByte((byte) (mHdRadioSupported ? 1 : 0));
        dest.writeByte((byte) (mAfSupported ? 1 : 0));
        dest.writeByte((byte) (mTaSupported ? 1 : 0));
        dest.writeInt(mListSortTypeSupported);
        dest.writeByte((byte) (mDualTunerSupported ? 1 : 0));
        dest.writeByte((byte) (mPhaseDiverSupported ? 1 : 0));
    }
}
