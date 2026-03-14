/*
 * @file      OverlayLockStatusLB.java
 * @brief     This is the class for Overlay Lock status for lowband.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief OverlayLockStatusLB class model class for Diag/engineering mode.
 */
public class OverlayLockStatusLB implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     * field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<OverlayLockStatusLB> CREATOR = new Creator<OverlayLockStatusLB>() {
        @Override
        public OverlayLockStatusLB createFromParcel(Parcel in) {
            return new OverlayLockStatusLB(in);
        }

        @Override
        public OverlayLockStatusLB[] newArray(int size) {
            return new OverlayLockStatusLB[size];
        }
    };

    /**
     * Variable to store pipe.
     */
    private boolean mPipe;

    /**
     * Variable to store s1Tdm.
     */
    private boolean mS1Tdm;

    /**
     * Variable to store s2Tdm.
     */
    private boolean mS2Tdm;

    /**
     * Variable to store ttdm.
     */
    private boolean mTtdm;

    /**
     * Variable to store rawValue.
     */
    private int mRawValue;

    /**
     * @brief Empty constructor for OverlayLockStatusLB
     */
    public OverlayLockStatusLB() {}

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected OverlayLockStatusLB(Parcel in) {
        mPipe = in.readByte() != 0;
        mS1Tdm = in.readByte() != 0;
        mS2Tdm = in.readByte() != 0;
        mTtdm = in.readByte() != 0;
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
        parcel.writeByte((byte) (mPipe ? 1 : 0));
        parcel.writeByte((byte) (mS1Tdm ? 1 : 0));
        parcel.writeByte((byte) (mS2Tdm ? 1 : 0));
        parcel.writeByte((byte) (mTtdm ? 1 : 0));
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
     * @brief  Method to get value of pipe.
     * @return boolean : Returns value of pipe.
     */
    public boolean getPipe() {
        return mPipe;
    }

    /**
     * @brief Method to set value of pipe.
     * @param pipe : Value for pipe.
     */
    public void setPipe(boolean pipe) {
        mPipe = pipe;
    }

    /**
     * @brief  Method to get value of S1Tdm.
     * @return boolean : Returns value of S1Tdm.
     */
    public boolean getS1Tdm() {
        return mS1Tdm;
    }

    /**
     * @brief Method to set value of s1Tdm.
     * @param s1Tdm : Value for s1Tdm.
     */
    public void setS1Tdm(boolean s1Tdm) {
        mS1Tdm = s1Tdm;
    }

    /**
     * @brief  Method to get value of S2Tdm.
     * @return boolean : Returns value of S2Tdm.
     */
    public boolean getS2Tdm() {
        return mS2Tdm;
    }

    /**
     * @brief Method to set value of s2Tdm.
     * @param s2Tdm : Value for s2Tdm.
     */
    public void setS2Tdm(boolean s2Tdm) {
        mS2Tdm = s2Tdm;
    }

    /**
     * @brief  Method to get value of Ttdm.
     * @return boolean : Returns value of Ttdm.
     */
    public boolean getTtdm() {
        return mTtdm;
    }

    /**
     * @brief Method to set value of ttdm.
     * @param ttdm : Value for ttdm.
     */
    public void setTtdm(boolean ttdm) {
        mTtdm = ttdm;
    }

    /**
     * @brief  Method to get raw value.
     * @return int : Returns raw value.
     */
    public int getRawValue() {
        return mRawValue;
    }

    /**
     * @brief Method to set raw value.
     * @param rawValue : Raw value.
     */
    public void setRawValue(int rawValue) {
        mRawValue = rawValue;
    }

    /**
     * @brief This method will print the field in readable format.
     * @return String : OverlayLockStatusLB object in human readable format.
     */
    @Override
    public String toString() {
        return "OverlayLockLB{" +
                "pipe: " + mPipe +
                ", S1Tdm: " + mS1Tdm +
                ", S2Tdm: " + mS2Tdm +
                ", Ttdm: " + mTtdm +
                ", raw: " + mRawValue +
                "}";
    }
}
