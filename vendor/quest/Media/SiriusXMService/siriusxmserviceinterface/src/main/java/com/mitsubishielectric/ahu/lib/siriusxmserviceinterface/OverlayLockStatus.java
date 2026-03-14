/*
 * @file      OverlayLockStatus.java
 * @brief     This is the class for Overlay Lock status.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief OverlayLockStatus class model class for Diag/engineering mode.
 */
public class OverlayLockStatus implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     * field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<OverlayLockStatus> CREATOR = new Creator<OverlayLockStatus>() {
        @Override
        public OverlayLockStatus createFromParcel(Parcel in) {
            return new OverlayLockStatus(in);
        }

        @Override
        public OverlayLockStatus[] newArray(int size) {
            return new OverlayLockStatus[size];
        }
    };

    /**
     * Variable to store PipeA.
     */
    private boolean mPipeA;

    /**
     * Variable to store PipeB.
     */
    private boolean mPipeB;

    /**
     * Variable to store S1Atdm.
     */
    private boolean mS1Atdm;

    /**
     * Variable to store S1Btdm.
     */
    private boolean mS1Btdm;

    /**
     * Variable to store S2Atdm.
     */
    private boolean mS2Atdm;

    /**
     * Variable to store S2Btdm.
     */
    private boolean mS2Btdm;

    /**
     * Variable to store TAtdm.
     */
    private boolean mTAtdm;

    /**
     * Variable to store TBtdm.
     */
    private boolean mTBtdm;

    /**
     * Variable to store raw value.
     */
    private int mRawValue;

    /**
     * @brief Empty constructor for OverlayLockStatus
     */
    public OverlayLockStatus() {}

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected OverlayLockStatus(Parcel in) {
        mPipeA = in.readByte() != 0;
        mPipeB = in.readByte() != 0;
        mS1Atdm = in.readByte() != 0;
        mS1Btdm = in.readByte() != 0;
        mS2Atdm = in.readByte() != 0;
        mS2Btdm = in.readByte() != 0;
        mTAtdm = in.readByte() != 0;
        mTBtdm = in.readByte() != 0;
        mRawValue = in.readInt();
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
     * @brief Flatten this object in to a Parcel.
     * @param parcel : The Parcel in which the object should be written.
     * @param flags  : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeByte((byte) (mPipeA ? 1 : 0));
        parcel.writeByte((byte) (mPipeB ? 1 : 0));
        parcel.writeByte((byte) (mS1Atdm ? 1 : 0));
        parcel.writeByte((byte) (mS1Btdm ? 1 : 0));
        parcel.writeByte((byte) (mS2Atdm ? 1 : 0));
        parcel.writeByte((byte) (mS2Btdm ? 1 : 0));
        parcel.writeByte((byte) (mTAtdm ? 1 : 0));
        parcel.writeByte((byte) (mTBtdm ? 1 : 0));
        parcel.writeInt(mRawValue);
    }

    /**
     * @brief  Method to get PipeA.
     * @return boolean : Returns PipeA.
     */
    public boolean getPipeA() {
        return mPipeA;
    }

    /**
     * @brief  Method to set PipeA.
     * @param  pipeA : Value of PipeA.
     */
    public void setPipeA(boolean pipeA) {
        mPipeA = pipeA;
    }

    /**
     * @brief  Method to get PipeB.
     * @return boolean : Returns PipeB.
     */
    public boolean getPipeB() {
        return mPipeB;
    }

    /**
     * @brief  Method to set PipeB.
     * @param  pipeB : Value of PipeB.
     */
    public void setPipeB(boolean pipeB) {
        mPipeB = pipeB;
    }

    /**
     * @brief  Method to get S1Atdm.
     * @return boolean : Returns S1Atdm.
     */
    public boolean getS1Atdm() {
        return mS1Atdm;
    }

    /**
     * @brief  Method to set S1Atdm.
     * @param  s1Atdm : Value of s1Atdm.
     */
    public void setS1Atdm(boolean s1Atdm) {
        mS1Atdm = s1Atdm;
    }

    /**
     * @brief  Method to get S1ABtdm.
     * @return boolean : Returns S1Btdm.
     */
    public boolean getS1Btdm() {
        return mS1Btdm;
    }

    /**
     * @brief  Method to set S1Btdm.
     * @param  s1Btdm : Value of s1Btdm.
     */
    public void setS1Btdm(boolean s1Btdm) {
        mS1Btdm = s1Btdm;
    }

    /**
     * @brief  Method to get S2Atdm.
     * @return boolean : Returns S2Atdm.
     */
    public boolean getS2Atdm() {
        return mS2Atdm;
    }

    /**
     * @brief  Method to set S2Atdm.
     */
    public void setS2Atdm(boolean s2Atdm) {
        mS2Atdm = s2Atdm;
    }

    /**
     * @brief  Method to get S2Btdm.
     * @return boolean : Returns S2Btdm.
     */
    public boolean getS2Btdm() {
        return mS2Btdm;
    }

    /**
     * @brief  Method to set S2Btdm.
     * @param  s2Btdm : Value of s2Btdm.
     */
    public void setS2Btdm(boolean s2Btdm) {
        mS2Btdm = s2Btdm;
    }

    /**
     * @brief  Method to get TAtdm.
     * @return boolean : Returns TAtdm.
     */
    public boolean getTAtdm() {
        return mTAtdm;
    }

    /**
     * @brief  Method to set TAtdm.
     * @param  tAtdm : Value of TAtdm.
     */
    public void setTAtdm(boolean tAtdm) {
        mTAtdm = tAtdm;
    }

    /**
     * @brief  Method to get TBtdm.
     * @return boolean : Returns TBtdm.
     */
    public boolean getTBtdm() {
        return mTBtdm;
    }

    /**
     * @brief  Method to set TBtdm.
     * @param  tBtdm : Value of TBtdm.
     */
    public void setTBtdm(boolean tBtdm) {
        mTBtdm = tBtdm;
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
     * @return String : OverlayLockStatus object in human readable format.
     */
    @Override
    public String toString() {
        return "OverlayLock{" +
                "pipeA: " + mPipeA +
                ", pipeB: " + mPipeB +
                ", s1Atdm: " + mS1Atdm +
                ", s1Btdm: " + mS1Btdm +
                ", s2Atdm: " + mS2Atdm +
                ", s2Btdm: " + mS2Btdm +
                ", tAtdm: " + mTAtdm +
                ", tBtdm: " + mTBtdm +
                ", raw: " + mRawValue +
                "}";
    }
}
