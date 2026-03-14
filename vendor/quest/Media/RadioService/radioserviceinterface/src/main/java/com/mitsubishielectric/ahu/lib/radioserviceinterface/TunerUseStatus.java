/**
 * @file       TunerUseStatus.java
 * @brief      This class is for storing TunerUseStatus list
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Eldhose Kurien
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is for storing database values.
 */
public class TunerUseStatus implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *         field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<TunerUseStatus> CREATOR = new Creator<TunerUseStatus>() {

        // Return the instances of  PresetInfo Parcelable class.
        public TunerUseStatus createFromParcel(Parcel source) {
            return new TunerUseStatus(source);
        }

        // Return the the size of PresetInfo
        public TunerUseStatus[] newArray(int size) {
            return new TunerUseStatus[size];
        }
    };

    /**
     * Variable to keep tuner type.
     */
    private int mTunerType;

    /**
     * Variable to represent radio band.
     */
    private int mBand;

    /**
     * Variable to represent tuner use status.
     */
    private int mTunerUseStatusType;

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected TunerUseStatus(Parcel in) {
        TraceLog.entryLog();
        mBand = in.readInt();
        mTunerUseStatusType = in.readInt();
        mTunerType = in.readInt();
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for TunerUseStatus class.
     */
    public TunerUseStatus() {
        TraceLog.entryLog();
    }

    /**
     * @brief  Method to return band.
     * @return int: station band.
     */
    public int getBand() {
        return mBand;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        return "TunerUseStatus{"
                + "mBand=" + mBand
                + ", mTunerUseStatusType=" + mTunerUseStatusType
                + ", mTunerType=" + mTunerType
                + '}';
    }

    /**
     * @brief Method set current band.
     * @param band : current band.
     */
    public void setBand(int band) {
        this.mBand = band;
    }

    /**
     * @brief  Method to return type of tuner.
     * @return int : tuner type.
     */
    public int getTunerType() {
        return mTunerType;
    }

    /**
     * @brief Method set type of tuner.
     * @param type : tuner type.
     */
    public void setTunerType(int type) {
        this.mTunerType = type;
    }

    /**
     * @brief  Method to return tuner status type.
     * @return int : tuner status type.
     */
    public int getTunerStatusType() {
        return mTunerUseStatusType;
    }

    /**
     * @brief Method set tuner status type.
     * @param tunerStatusType : tuner status type.
     */
    public void setTunerStatusType(int tunerStatusType) {
        this.mTunerUseStatusType = tunerStatusType;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this
     *         Parcelable instance's marshaled representation.
     * @return int : Value zero.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest :  The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        TraceLog.entryLog();
        dest.writeInt(mBand);
        dest.writeInt(mTunerUseStatusType);
        dest.writeInt(mTunerType);
        TraceLog.exitLog();
    }
}
