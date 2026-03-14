/*
 * @file      LockStatus.java
 * @brief     This is the class for Lock status.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief LockStatus class model class for Diag/engineering mode.
 */
public class LockStatus implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     * field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<LockStatus> CREATOR = new Creator<LockStatus>() {
        @Override
        public LockStatus createFromParcel(Parcel in) {
            return new LockStatus(in);
        }

        @Override
        public LockStatus[] newArray(int size) {
            return new LockStatus[size];
        }
    };

    /**
     * Variable to store S1Qpsk.
     */
    private boolean mS1Qpsk;
    /**
     * Variable to store S1Tdm.
     */
    private boolean mS1Tdm;

    /**
     * Variable to store S2Qpsk.
     */
    private boolean mS2Qpsk;

    /**
     * Variable to store S2Tdm.
     */
    private boolean mS2Tdm;

    /**
     * Variable to store TerrMcm.
     */
    private boolean mTerrMcm;

    /**
     * Variable to store TerrTdm.
     */
    private boolean mTerrTdm;

    /**
     * Variable to store raw value.
     */
    private int mRawValue;

    /**
     * @brief Empty constructor for LockStatus
     */
    public LockStatus() {}

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected LockStatus(Parcel in) {
        mS1Qpsk = in.readByte() != 0;
        mS1Tdm = in.readByte() != 0;
        mS2Qpsk = in.readByte() != 0;
        mS2Tdm = in.readByte() != 0;
        mTerrMcm = in.readByte() != 0;
        mTerrTdm = in.readByte() != 0;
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
        parcel.writeByte((byte) (mS1Qpsk ? 1 : 0));
        parcel.writeByte((byte) (mS1Tdm ? 1 : 0));
        parcel.writeByte((byte) (mS2Qpsk ? 1 : 0));
        parcel.writeByte((byte) (mS2Tdm ? 1 : 0));
        parcel.writeByte((byte) (mTerrMcm ? 1 : 0));
        parcel.writeByte((byte) (mTerrTdm ? 1 : 0));
        parcel.writeInt(mRawValue);
    }

    /**
     * @brief  Method to get S1Qpsk.
     * @return boolean : Returns S1Qpsk.
     */
    public boolean getS1Qpsk() {
        return mS1Qpsk;
    }

    /**
     * @brief  Method to set S1Qpsk.
     * @param  s1Qpsk : Value of s1Qpsk.
     */
    public void setS1Qpsk(boolean s1Qpsk) {
        mS1Qpsk = s1Qpsk;
    }

    /**
     * @brief  Method to get S1Tdm.
     * @return boolean : Returns S1Tdm.
     */
    public boolean getS1Tdm() {
        return mS1Tdm;
    }

    /**
     * @brief  Method to set S1Tdm.
     * @param  s1Tdm : Value of s1Tdm.
     */
    public void setS1Tdm(boolean s1Tdm) {
        mS1Tdm = s1Tdm;
    }

    /**
     * @brief  Method to get S2Qpsk.
     * @return boolean : Returns S2Qpsk.
     */
    public boolean getS2Qpsk() {
        return mS2Qpsk;
    }

    /**
     * @brief  Method to set S2Qpsk.
     * @param  s2Qpsk : Value of s2Qpsk.
     */
    public void setS2Qpsk(boolean s2Qpsk) {
        mS2Qpsk = s2Qpsk;
    }

    /**
     * @brief  Method to get S2Tdm.
     * @return boolean : Returns S2Tdm.
     */
    public boolean getS2Tdm() {
        return mS2Tdm;
    }

    /**
     * @brief  Method to set S2Tdm.
     * @param  s2Tdm : Value of s2Tdm.
     */
    public void setS2Tdm(boolean s2Tdm) {
        mS2Tdm = s2Tdm;
    }

    /**
     * @brief  Method to get TerrMcm.
     * @return boolean : Returns TerrMcm.
     */
    public boolean getTerrMcm() {
        return mTerrMcm;
    }

    /**
     * @brief  Method to set TerrMcm.
     * @param  terrMcm : Value of TerrMcm.
     */
    public void setTerrMcm(boolean terrMcm) {
        mTerrMcm = terrMcm;
    }

    /**
     * @brief  Method to get Terrtdm.
     * @return boolean : Returns Terrtdm.
     */
    public boolean getTerrTdm() {
        return mTerrTdm;
    }

    /**
     * @brief  Method to set Terrtdm.
     */
    public void setTerrTdm(boolean terrTdm) {
        mTerrTdm = terrTdm;
    }

    /**
     * @brief  Method to get raw value.
     * @return boolean : Returns raw value.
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
     * @return String : LockStatus object in human readable format.
     */
    @Override
    public String toString() {
        return "LockStatus{" +
                "s1Qpsk: " + mS1Qpsk +
                ", s1Tdm: " + mS1Tdm +
                ", s2Qpsk: " + mS2Qpsk +
                ", s2Tdm: " + mS2Tdm +
                ", terrMcm: " + mTerrMcm +
                ", terrTdm: " + mTerrTdm +
                ", raw: " + mRawValue +
                "}";
    }
}
