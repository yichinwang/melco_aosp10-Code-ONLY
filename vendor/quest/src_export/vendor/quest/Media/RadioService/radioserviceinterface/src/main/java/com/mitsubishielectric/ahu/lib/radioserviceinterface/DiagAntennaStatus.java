/**
 * @file      DiagAntennaStatus.java
 * @brief     This is the class for antenna status information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief DiagAntenaStatus class for antenna status information.
 */
public class DiagAntennaStatus implements Parcelable {
    /**
     * Member variable for keeping Antenna.
     */
    private int mAntenna;

    /**
     * Member variable for keeping AntennaStatus.
     */
    private int mAntennaStatus;

    /**
     * Member variable for keeping PhantomSupplyCurrent.
     */
    private int mPhantomSupplyCurrent;

    /**
     * Member variable for keeping PhantomSupplyVolRadioConstants.TAGe.
     */
    private int mPhantomSupplyVoltage;

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mAntenna : " + mAntenna);
        strBuffer.append(", mAntennaStatus : " + mAntennaStatus);
        strBuffer.append(", mPhantomSupplyCurrent : " + mPhantomSupplyCurrent);
        strBuffer.append(", mPhantomSupplyVoltage : " + mPhantomSupplyVoltage);
        return strBuffer.toString();
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DiagAntennaStatus(Parcel in) {
        mAntenna = in.readInt();
        mAntennaStatus = in.readInt();
        mPhantomSupplyCurrent = in.readInt();
        mPhantomSupplyVoltage = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DiagAntennaStatus> CREATOR = new Creator<DiagAntennaStatus>() {
        // Return the instances of  StationInfo Parcelable class.
        public DiagAntennaStatus createFromParcel(Parcel in) {
            return new DiagAntennaStatus(in);
        }

        //Return the the size of StationInfo.
        public DiagAntennaStatus[] newArray(int size) {
            return new DiagAntennaStatus[size];
        }
    };

    /**
     * @brief This is the parametrized constructor for DiagAntennaStatus.
     * @param antenna: antenna.
     * @param antennaStatus: antennaStatus.
     * @param phantomSupplyCurrent: phantomSupplyCurrent.
     * @param phantomSupplyVoltage: phantomSupplyVolRadioConstants.TAGe.
     */
    public DiagAntennaStatus(int antenna, int antennaStatus, int phantomSupplyCurrent,
                             int phantomSupplyVoltage) {
        mAntenna = antenna;
        mAntennaStatus = antennaStatus;
        mPhantomSupplyCurrent = phantomSupplyCurrent;
        mPhantomSupplyVoltage = phantomSupplyVoltage;
    }

    /**
     * @brief  This method is called for getting Antenna.
     * @return int: Returns Antenna.
     */
    public int getAntenna() {
        return mAntenna;
    }

    /**
     * @brief  This method is called for getting AntennaStatus.
     * @return int: Returns AntennaStatus.
     */
    public int getAntennaStatus() {
        return mAntennaStatus;
    }

    /**
     * @brief  This method is called for getting PhantomSupplyCurrent.
     * @return int: Returns PhantomSupplyCurrent.
     */
    public int getPhantomSupplyCurrent() {
        return mPhantomSupplyCurrent;
    }

    /**
     * @brief  This method is called for getting PhantomSupplyVolRadioConstants.TAGe.
     * @return int: Returns PhantomSupplyVolRadioConstants.TAGe.
     */
    public int getPhantomSupplyVoltage() {
        return mPhantomSupplyVoltage;
    }

    /**
     * @brief This method is called for setting antenna.
     * @param antenna: Antenna.
     */
    public void setmAntenna(int antenna) {
        mAntenna = antenna;
    }

    /**
     * @brief This method is called for setting antennaStatus.
     * @param antennaStatus: AntennaStatus.
     */
    public void setmAntennaStatus(int antennaStatus) {
        mAntennaStatus = antennaStatus;
    }

    /**
     * @brief This method is called for setting phantomSupplyCurrent.
     * @param phantomSupplyCurrent: PhantomSupplyCurrent.
     */
    public void setmPhantomSupplyCurrent(int phantomSupplyCurrent) {
        mPhantomSupplyCurrent = phantomSupplyCurrent;
    }

    /**
     * @brief This method is called for setting phantomSupplyVolRadioConstants.TAGe.
     * @param phantomSupplyVoltage : PhantomSupplyVolRadioConstants.TAGe.
     */
    public void setPhantomSupplyVoltage(int phantomSupplyVoltage) {
        mPhantomSupplyVoltage = phantomSupplyVoltage;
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
        dest.writeInt(mAntenna);
        dest.writeInt(mAntennaStatus);
        dest.writeInt(mPhantomSupplyCurrent);
        dest.writeInt(mPhantomSupplyVoltage);
    }
}
