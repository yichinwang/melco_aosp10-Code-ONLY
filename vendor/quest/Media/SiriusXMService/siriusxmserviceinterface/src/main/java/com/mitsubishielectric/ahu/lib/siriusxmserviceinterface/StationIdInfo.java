/**
 * @file      StationIdInfo.java
 * @brief     This is the class for radio station id information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sridharan N
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief Radio StationIdInfo class
 */
public class StationIdInfo implements Parcelable {

    /**
     * Member variable for keeping the band mode.
     */
    private  int mBand;

    /**
     * Member variable for keeping the logical id.
     */
    private long mLogicalId;

    /**
     * Member variable for keeping the logical id type.
     */
    private int  mLogicalIdType;

    /**
     * Member variable for keeping the physical id.
     */
    private long mPhysicalId;

    /**
     * Member variable for keeping the physical id type.
     */
    private int mPhysicalIdType;

    /**
     * @brief This is empty constructor for StationIdInfo.
     */
    public StationIdInfo() {
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mBand : " +  mBand);
        strBuffer.append(", mLogicalId : " + mLogicalId);
        strBuffer.append(", mLogicalIdType : " + mLogicalIdType );
        strBuffer.append(", mPhysicalId : " + mPhysicalId);
        strBuffer.append(", mPhysicalIdType : " + mPhysicalIdType);
        return strBuffer.toString();
    }

    /**
     * @brief  Constructor for parcel class.
     * @param  in: object of Parcel.
     */
    protected StationIdInfo(Parcel in) {
        mBand = in.readInt();
        mLogicalId = in.readLong();
        mLogicalIdType = in.readInt();
        mPhysicalId = in.readLong();
        mPhysicalIdType = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<StationIdInfo> CREATOR = new Creator<StationIdInfo>() {
        // Return the instances of  StationIdInfo Parcelable class.
        @Override
        public StationIdInfo createFromParcel(Parcel in) {
            return new StationIdInfo(in);
        }
        //Return the the size of StationIdInfo
        @Override
        public StationIdInfo[] newArray(int size) {
            return new StationIdInfo[size];
        }
    };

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
     * @brief  Flatten this object in to a Parcel.
     * @param  parcel: The Parcel in which the object should be written.
     * @param  flags: Additional flags about how the object should be written.
     *         May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(mBand);
        parcel.writeLong(mLogicalId);
        parcel.writeInt(mLogicalIdType);
        parcel.writeLong(mPhysicalId);
        parcel.writeInt(mPhysicalIdType);
    }

    /**
     * @brief  This method is called for getting band name.
     * @return int: returns band name.
     */
    public int getBand() {
        return mBand;
    }

    /**
     * @brief  This method is called for set the band name.
     * @param  band: band name.
     */
    public void setBand (int band) {
        mBand = band;
    }

    /**
     * @brief  This method is called for getting logical id.
     * @return long: returns logical id.
     */
    public long getLogicalid() {
        return mLogicalId;
    }

    /**
     * @brief  This method is called for set the logical id.
     * @param  logicalId: Logical ID.
     */
    public void setLogicalid(long logicalId) {
        mLogicalId = logicalId;
    }

    /**
     * @brief  This method is called for getting logical id type.
     * @return int: returns logical id type.
     */
    public int getLogicalidtype() {
        return mLogicalIdType;
    }

    /**
     * @brief  This method is called for set the logical id type.
     * @param  logicalIdType: Logical ID type.
     */
    public void setLogicalidtype (int logicalIdType) {
        mLogicalIdType = logicalIdType;
    }

    /**
     * @brief  This method is called for getting physical id.
     * @return long: returns physical id.
     */
    public long getPhysicalid() {
        return mPhysicalId;
    }

    /**
     * @brief  This method is called for set the logical id.
     * @param  physicalId: Logical ID.
     */
    public void setPhysicalid (long physicalId) {
        mPhysicalId = physicalId;
    }

    /**
     * @brief  This method is called for getting physical id type.
     * @return int: returns physical id type.
     */
    public int getPhysicalidtype() {
        return mPhysicalIdType;
    }

    /**
     * @brief  This method is called for set the physical id type.
     * @param  physicalIdType: Logical ID type.
     */
    public void setPhysicalidtype (int physicalIdType) {
        mPhysicalIdType = physicalIdType;
    }
}
