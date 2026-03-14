/*
 * @file      BandQualityTunerStatus.java
 * @brief     This is the class for Lowband/Highband tuner status.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief BandQualityTunerStatus class model class for Diag/engineering mode.
 */
public class BandQualityTunerStatus implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     * field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<BandQualityTunerStatus> CREATOR = new Creator<BandQualityTunerStatus>() {
        @Override
        public BandQualityTunerStatus createFromParcel(Parcel in) {
            return new BandQualityTunerStatus(in);
        }

        @Override
        public BandQualityTunerStatus[] newArray(int size) {
            return new BandQualityTunerStatus[size];
        }
    };

    /**
     * Variable to store AntDefect.
     */
    private boolean mAntDetect;

    /**
     * Variable to store AntOver.
     */
    private boolean mAntOver;

    /**
     * Variable to store AntUnder.
     */
    private boolean mAntUnder;

    /**
     * Variable to store IfAgc.
     */
    private boolean mIfAgc;

    /**
     * Variable to store PlLock.
     */
    private boolean mPlLock;

    /**
     * Variable to store PulseBlocker.
     */
    private boolean mPulseBlocker;

    /**
     * Variable to store RfAgc.
     */
    private boolean mRfAgc;

    /**
     * Variable to store RawValue.
     */
    private int mRawValue;

    /**
     * @brief Empty constructor for BandQualityTunerStatus
     */
    public BandQualityTunerStatus() {}

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected BandQualityTunerStatus(Parcel in) {
        mAntDetect = in.readByte() != 0;
        mAntOver = in.readByte() != 0;
        mAntUnder = in.readByte() != 0;
        mIfAgc = in.readByte() != 0;
        mPlLock = in.readByte() != 0;
        mPulseBlocker = in.readByte() != 0;
        mRfAgc = in.readByte() != 0;
        mRawValue = in.readInt();
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param parcel : The Parcel in which the object should be written.
     * @param flags  : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeByte((byte) (mAntDetect ? 1 : 0));
        parcel.writeByte((byte) (mAntOver ? 1 : 0));
        parcel.writeByte((byte) (mAntUnder ? 1 : 0));
        parcel.writeByte((byte) (mIfAgc ? 1 : 0));
        parcel.writeByte((byte) (mPlLock ? 1 : 0));
        parcel.writeByte((byte) (mPulseBlocker ? 1 : 0));
        parcel.writeByte((byte) (mRfAgc ? 1 : 0));
        parcel.writeInt(mRawValue);
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     * @return int : a bitmask indicating the set of special object types marshaled
     * by this Parcelable object instance.
     * instance's marshaled representation. For example, if the object will
     * include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     * the return value of this method must include the
     * @link #CONTENTS_FILE_DESCRIPTOR} bit.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Method to get AntDetect.
     * @return boolean : Returns AntDetect.
     */
    public boolean getAntDetect() {
        return mAntDetect;
    }

    /**
     * @brief  Method to set AntDetect.
     * @param  antDetect : Value of AntDetect.
     */
    public void setAntDetect(boolean antDetect) {
        mAntDetect = antDetect;
    }

    /**
     * @brief  Method to get AntOver.
     * @return boolean : Returns AntOver.
     */
    public boolean getAntOver() {
        return mAntOver;
    }

    /**
     * @brief  Method to set AntOver.
     * @param  antOver : Value of AntOver.
     */
    public void setAntOver(boolean antOver) {
        mAntOver = antOver;
    }

    /**
     * @brief  Method to get AntUnder.
     * @return boolean : Returns AntUnder.
     */
    public boolean getAntUnder() {
        return mAntUnder;
    }

    /**
     * @brief  Method to set AntUnder.
     * @param  antUnder : Value of AntUnder.
     */
    public void setAntUnder(boolean antUnder) {
        mAntUnder = antUnder;
    }

    /**
     * @brief  Method to get IfAgc.
     * @return boolean : Returns IfAgc.
     */
    public boolean getIfAgc() {
        return mIfAgc;
    }

    /**
     * @brief  Method to set IfAgc.
     * @param  ifAgc : Value of Ifagc.
     */
    public void setIfAgc(boolean ifAgc) {
        mIfAgc = ifAgc;
    }

    /**
     * @brief  Method to get PLock.
     * @return boolean : Returns PLock.
     */
    public boolean getPlLock() {
        return mPlLock;
    }

    /**
     * @brief  Method to set PLock.
     * @param  plLock : Value of PLock.
     */
    public void setPlLock(boolean plLock) {
        mPlLock = plLock;
    }

    /**
     * @brief  Method to get PulseBlocker.
     * @return boolean : Returns PulseBlocker.
     */
    public boolean getPulseBlocker() {
        return mPulseBlocker;
    }

    /**
     * @brief  Method to set PulseBlocker.
     * @param  pulseBlocker : Value of Pulse Blocker.
     */
    public void setPulseBlocker(boolean pulseBlocker) {
        mPulseBlocker = pulseBlocker;
    }

    /**
     * @brief  Method to get RfAgc.
     * @return boolean : Returns RfAgc.
     */
    public boolean getRfAgc() {
        return mRfAgc;
    }

    /**
     * @brief  Method to set RfAgc.
     * @param  rfAgc : Value of RfAgc.
     */
    public void setRfAgc(boolean rfAgc) {
        mRfAgc = rfAgc;
    }

    /**
     * @brief  Method to get raw value.
     * @return int : Returns raw value.
     */
    public int getRawValue() {
        return mRawValue;
    }

    /**
     * @brief  Method to set raw value.
     * @param  rawValue : Raw value.
     */
    public void setRawValue(int rawValue) {
        mRawValue = rawValue;
    }

    /**
     * @brief This method will print the field in readable format.
     * @return String : BandQualityTunerStatus object in human readable format.
     */
    @Override
    public String toString() {
        return "TunerStatus{" +
                "AntDetect: " + mAntDetect +
                ", AntOver: " + mAntOver +
                ", AntUnder: " + mAntUnder +
                ", IfAgc: " + mIfAgc +
                ", PlLock: " + mPlLock + "\n" +
                ", PulseBlocker: " + mPulseBlocker +
                ", RfAgc: " + mRfAgc +
                ", raw: " + mRawValue +
                "}";
    }
}
