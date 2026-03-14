/*
 * @file      CapabilityInfo.java
 * @brief     This is the class for Radio Capability details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is get radio capability details.
 */
public class CapabilityInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<CapabilityInfo> CREATOR = new Creator<CapabilityInfo>() {
        @Override
        public CapabilityInfo createFromParcel(Parcel in) {
            return new CapabilityInfo(in);
        }

        @Override
        public CapabilityInfo[] newArray(int size) {
            return new CapabilityInfo[size];
        }
    };

    /**
     * Member to store AdvIr.
     */
    private boolean mAdvIr;

    /**
     * Member to store ExpSmartFavs.
     */
    private boolean mExpSmartFavs;

    /**
     * Member to store Extended.
     */
    private boolean mExtended;

    /**
     * Member to store IpAuth.
     */
    private boolean mIpAuth;

    /**
     * Member to store Ir.
     */
    private boolean mIr;

    /**
     * Member to store Recording.
     */
    private boolean mRecording;

    /**
     * Member to store Slave.
     */
    private boolean mSlave;

    /**
     * Member to store MrefMode.
     */
    private boolean mMrefMode;

    /**
     * @brief  Empty constructor for CapabilityInfo
     */
    public CapabilityInfo() {

    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected CapabilityInfo(Parcel in) {
        mAdvIr = in.readByte() != 0;
        mExpSmartFavs = in.readByte() != 0;
        mExtended = in.readByte() != 0;
        mIpAuth = in.readByte() != 0;
        mIr = in.readByte() != 0;
        mRecording = in.readByte() != 0;
        mSlave = in.readByte() != 0;
        mMrefMode = in.readByte() != 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte((byte) (mAdvIr ? 1 : 0));
        dest.writeByte((byte) (mExpSmartFavs ? 1 : 0));
        dest.writeByte((byte) (mExtended ? 1 : 0));
        dest.writeByte((byte) (mIpAuth ? 1 : 0));
        dest.writeByte((byte) (mIr ? 1 : 0));
        dest.writeByte((byte) (mRecording ? 1 : 0));
        dest.writeByte((byte) (mSlave ? 1 : 0));
        dest.writeByte((byte) (mMrefMode ? 1 : 0));
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to get AdvIr.
     * @return boolean : Returns AdvIr.
     */
    public boolean getAdvIr() {
        return mAdvIr;
    }

    /**
     * @brief Method to set AdvIr.
     * @param advIr boolean : AdvIr.
     */
    public void setAdvIr(boolean advIr) {
        mAdvIr = advIr;
    }

    /**
     * @brief Method to get ExpSmartFavs.
     * @return boolean : Returns ExpSmartFavs.
     */
    public boolean getExpSmartFavs() {
        return mExpSmartFavs;
    }

    /**
     * @brief Method to set ExpSmartFavs.
     * @param expSmartFavs boolean : ExpSmartFavs.
     */
    public void setExpSmartFavs(boolean expSmartFavs) {
        mExpSmartFavs = expSmartFavs;
    }

    /**
     * @brief Method to get Extended.
     * @return boolean : Returns Extended.
     */
    public boolean getExtended() {
        return mExtended;
    }

    /**
     * @brief Method to set Extended.
     * @param extended boolean : Extended.
     */
    public void setExtended(boolean extended) {
        mExtended = extended;
    }

    /**
     * @brief Method to get IpAuth.
     * @return boolean : Returns IpAuth.
     */
    public boolean getIpAuth() {
        return mIpAuth;
    }

    /**
     * @brief Method to set IpAuth.
     * @param ipAuth boolean : IpAuth.
     */
    public void setIpAuth(boolean ipAuth) {
        mIpAuth = ipAuth;
    }

    /**
     * @brief Method to get Ir.
     * @return boolean : Returns Ir.
     */
    public boolean getIr() {
        return mIr;
    }

    /**
     * @brief Method to set Ir.
     * @param ir boolean : Ir.
     */
    public void setIr(boolean ir) {
        mIr = ir;
    }

    /**
     * @brief Method to get Recording.
     * @return boolean : Returns getRecording.
     */
    public boolean getRecording() {
        return mRecording;
    }

    /**
     * @brief Method to set Recording.
     * @param recording boolean : Recording.
     */
    public void setRecording(boolean recording) {
        mRecording = recording;
    }

    /**
     * @brief Method to get Slave.
     * @return boolean : Returns Slave.
     */
    public boolean getSlave() {
        return mSlave;
    }

    /**
     * @brief Method to set Slave.
     * @param slave boolean : Slave.
     */
    public void setSlave(boolean slave) {
        mSlave = slave;
    }

    /**
     * @brief Method to get Mref.
     * @return boolean : Returns Mref.
     */
    public boolean getMref() {
        return mMrefMode;
    }

    /**
     * @brief Method to set Mref.
     * @param mref boolean : Mref.
     */
    public void setMref(boolean mref) {
        mMrefMode = mref;
    }
}
